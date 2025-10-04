package com.example.forensic
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

object CsvExporter {
  private val fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss").withZone(ZoneId.systemDefault())
  fun toCsv(findings: List<Finding>): String {
    val sb = StringBuilder("timestamp,title,detail,score\n")
    findings.forEach { sb.append("${fmt.format(Instant.ofEpochMilli(it.timestamp))},\"${it.title}\",\"${it.detail}\",${it.score}\n") }
    return sb.toString()
  }
}
