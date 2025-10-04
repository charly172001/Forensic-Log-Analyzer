package com.example.forensic

import android.content.ContentResolver
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContracts
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.core.content.FileProvider
import com.example.forensic.databinding.ActivityMainBinding
import java.io.BufferedReader
import java.io.File
import java.io.InputStreamReader

class MainActivity : ComponentActivity() {
    private lateinit var b: ActivityMainBinding
    private val adapter = FindingsAdapter()
    private var findings: List<Finding> = emptyList()

    private val openDoc = registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) handleOpen(uri)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityMainBinding.inflate(layoutInflater)
        setContentView(b.root)

        b.recycler.layoutManager = LinearLayoutManager(this)
        b.recycler.adapter = adapter
        setEmpty(true)

        b.btnOpen.setOnClickListener { openDoc.launch(arrayOf("application/json", "text/plain")) }
        b.btnExport.setOnClickListener {
            if (findings.isEmpty()) return@setOnClickListener
            shareCsv(CsvExporter.toCsv(findings))
        }
    }

    private fun handleOpen(uri: Uri) {
        contentResolver.takePersistableUriPermissionIfPossible(uri)
        val json = readTextFromUri(contentResolver, uri) ?: return
        val events = LogParser.parse(json)
        findings = Analyzer.analyze(events)
        adapter.submitList(findings)
        setEmpty(findings.isEmpty())
    }

    private fun setEmpty(empty: Boolean) {
        b.emptyView.visibility = if (empty) View.VISIBLE else View.GONE
        b.recycler.visibility = if (empty) View.GONE else View.VISIBLE
    }

    private fun shareCsv(csv: String) {
        val f = File(cacheDir, "findings.csv").apply { writeText(csv) }
        val uri = FileProvider.getUriForFile(this, "${packageName}.provider", f)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/csv"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        startActivity(Intent.createChooser(intent, "Share Findings"))
    }

    private fun readTextFromUri(cr: ContentResolver, uri: Uri): String? =
        try { cr.openInputStream(uri).use { BufferedReader(InputStreamReader(it)).readText() } } catch (_: Exception) { null }

    private fun ContentResolver.takePersistableUriPermissionIfPossible(uri: Uri) {
        try { takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION) } catch (_: Exception) { }
    }
}
