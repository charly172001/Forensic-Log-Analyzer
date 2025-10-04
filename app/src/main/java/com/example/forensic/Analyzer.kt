package com.example.forensic

import java.util.ArrayDeque
import java.util.Calendar
import kotlin.math.abs

object Analyzer {

    private fun normalizeTs(events: List<LogEvent>): List<LogEvent> =
        events.map { e ->
            val tsMs = if (e.ts < 1_000_000_000_000L) e.ts * 1000 else e.ts
            if (tsMs == e.ts) e else e.copy(ts = tsMs)
        }

    fun analyze(eventsRaw: List<LogEvent>): List<Finding> {
        val events = normalizeTs(eventsRaw).sortedBy { it.ts }
        val findings = mutableListOf<Finding>()
        if (events.isEmpty()) return findings

        // -------- R1: >=5 failed logins from same IP within 2 minutes --------
        val byIp = events.groupBy { it.ip ?: "unknown" }
        byIp.forEach { (ip, evts) ->
            val failed = evts.filter { it.event == "login" && it.status == "failed" }
            val window = ArrayDeque<LogEvent>()
            for (e in failed) {
                window.addLast(e)
                while (window.isNotEmpty() && (e.ts - window.first.ts) > 120_000) {
                    window.removeFirst()
                }
                if (window.size >= 5) {
                    findings += Finding(
                        e.ts,
                        "Multiple failed logins",
                        "Detected ${window.size} failed logins within 2min from IP $ip",
                        80
                    )
                }
            }
        }

        // -------- R2: Access in unusual hours (2–4 AM) --------
        events.forEach { e ->
            val cal = Calendar.getInstance().apply { timeInMillis = e.ts }
            val hour = cal.get(Calendar.HOUR_OF_DAY)
            if (hour in 2..4) {
                findings += Finding(
                    e.ts,
                    "Access at unusual hour",
                    "Event '${e.event}' around ${hour}:00",
                    40
                )
            }
        }

        // -------- R3: File access shortly after successful login --------
        // If a user downloads/reads a file within 5 minutes of a successful login.
        val byUser = events.groupBy { it.user ?: "unknown" }
        byUser.forEach { (user, evts) ->
            val loginsOk = evts.filter { it.event == "login" && it.status == "success" }
            val fileOps  = evts.filter { it.event == "file_access" || it.event == "download" || it.event == "file_download" }
            for (f in fileOps) {
                val nearLogin = loginsOk.any { ok -> f.ts - ok.ts in 0..(5 * 60 * 1000) }
                if (nearLogin) {
                    findings += Finding(
                        f.ts,
                        "Sensitive file access soon after login",
                        "User $user accessed a file within 5 min of login",
                        60
                    )
                }
            }
        }

        // -------- R4: Same user logging in from multiple IPs within 10 minutes --------
        byUser.forEach { (user, evts) ->
            val okLogins = evts.filter { it.event == "login" && it.status == "success" && !it.ip.isNullOrBlank() }
            for (i in okLogins.indices) {
                for (j in i + 1 until okLogins.size) {
                    val a = okLogins[i]; val b = okLogins[j]
                    val dt = abs(a.ts - b.ts)
                    if (dt <= 10 * 60 * 1000 && a.ip != b.ip) {
                        findings += Finding(
                            maxOf(a.ts, b.ts),
                            "Multiple-IP logins",
                            "User $user logged in from ${a.ip} and ${b.ip} within 10 min",
                            70
                        )
                    }
                }
            }
        }

        // -------- R5: Geographic impossibility (same user, different countries) --------
        byUser.forEach { (user, evts) ->
            val okLogins = evts.filter { it.event == "login" && it.status == "success" && !it.ip.isNullOrBlank() }
            val ipGroups = okLogins.groupBy { it.ip }
            if (ipGroups.size > 1) {
                // Check for impossible travel patterns (simplified: different IP ranges)
                val ipRanges = ipGroups.keys.mapNotNull { ip ->
                    val parts = ip?.split(".")
                    if (parts?.size == 4) "${parts[0]}.${parts[1]}" else null
                }.distinct()
                
                if (ipRanges.size > 1) {
                    val latestLogin = okLogins.maxByOrNull { it.ts }
                    if (latestLogin != null) {
                        findings += Finding(
                            latestLogin.ts,
                            "Impossible travel pattern",
                            "User $user logged in from different network ranges: ${ipRanges.joinToString(", ")}",
                            75
                        )
                    }
                }
            }
        }

        // -------- R6: Privilege escalation pattern --------
        byUser.forEach { (user, evts) ->
            val adminEvents = evts.filter { 
                it.event.contains("admin") || it.event.contains("privilege") || 
                it.event.contains("elevate") || it.status == "admin_access"
            }
            if (adminEvents.isNotEmpty()) {
                val firstAdmin = adminEvents.minByOrNull { it.ts }
                val recentLogins = evts.filter { 
                    it.event == "login" && it.status == "success" && 
                    it.ts <= (firstAdmin?.ts ?: Long.MAX_VALUE) &&
                    it.ts >= (firstAdmin?.ts ?: 0) - (30 * 60 * 1000) // 30 minutes before
                }
                
                if (recentLogins.isNotEmpty() && firstAdmin != null) {
                    findings += Finding(
                        firstAdmin.ts,
                        "Privilege escalation detected",
                        "User $user gained admin access shortly after login",
                        85
                    )
                }
            }
        }

        // -------- R7: Data exfiltration pattern --------
        byUser.forEach { (user, evts) ->
            val fileAccesses = evts.filter { 
                it.event == "file_access" || it.event == "download" || it.event == "export"
            }
            val largeDownloads = fileAccesses.filter { event ->
                // Check meta field for file and action information
                val file = event.meta?.get("file") as? String
                val action = event.meta?.get("action") as? String
                file?.contains("large") == true || file?.contains("bulk") == true ||
                action == "bulk_download" || action == "export_all"
            }
            
            if (largeDownloads.isNotEmpty()) {
                val totalDownloads = fileAccesses.size
                if (totalDownloads >= 10) { // Threshold for suspicious activity
                    findings += Finding(
                        largeDownloads.maxByOrNull { it.ts }?.ts ?: 0,
                        "Potential data exfiltration",
                        "User $user accessed $totalDownloads files, including large downloads",
                        90
                    )
                }
            }
        }

        // -------- R8: Session hijacking indicators --------
        events.forEach { event ->
            if (event.event == "login" && event.status == "success") {
                val suspiciousEvents = events.filter { other ->
                    other.ts > event.ts && other.ts <= event.ts + (15 * 60 * 1000) && // 15 min window
                    other.user != event.user && 
                    other.ip == event.ip &&
                    (other.event == "file_access" || other.event == "sensitive_action")
                }
                
                if (suspiciousEvents.isNotEmpty()) {
                    findings += Finding(
                        suspiciousEvents.first().ts,
                        "Potential session hijacking",
                        "Different user performed actions from same IP shortly after login",
                        95
                    )
                }
            }
        }

        return findings
            .distinctBy { it.timestamp.toString() + "|" + it.title + "|" + it.detail } // dedupe
            .sortedByDescending { it.timestamp }
    }
}
