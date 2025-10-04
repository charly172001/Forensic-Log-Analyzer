package com.example.forensic
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types

object LogParser {
    private val moshi = Moshi.Builder().build()
    private val listType = Types.newParameterizedType(List::class.java, LogEvent::class.java)
    private val adapter = moshi.adapter<List<LogEvent>>(listType)
    fun parse(json: String): List<LogEvent> = adapter.fromJson(json).orEmpty()
}
