package com.example.forensic
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class LogEvent(
    val ts: Long,
    val user: String? = null,
    val event: String,
    val ip: String? = null,
    val status: String? = null,
    val meta: Map<String, Any?>? = null
)
