package com.satveer.hisabsample

import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private data class UiStrings(
    val greeting: String,
    val totalLabel: String,
    val amountHint: String,
    val addBtn: String,
    val exportPdfBtn: String,
    val toggleBtn: String,
    val emptyListMsg: String,
    val pdfTitle: String,
    val pdfTotal: String,
    val pdfDatePrefix: String,
    val pdfExportedToast: String,
    val pdfErrorToast: String
)

private fun stringsFor(isHindi: Boolean): UiStrings = if (isHindi) {
    UiStrings(
        greeting = "हैलो रोहित",
        totalLabel = "कुल जोड़",
        amountHint = "रकम दर्ज करें",
        addBtn = "जोड़ें",
        exportPdfBtn = "PDF एक्सपोर्ट",
        toggleBtn = "EN",
        emptyListMsg = "अभी कोई एंट्री नहीं है।",
        pdfTitle = "हिसाब सूची (Hisab List)",
        pdfTotal = "कुल जोड़",
        pdfDatePrefix = "दिनांक",
        pdfExportedToast = "PDF तैयार है — शेयर चुनें",
        pdfErrorToast = "PDF बनाने में समस्या आई"
    )
} else {
    UiStrings(
        greeting = "Hello Rohit",
        totalLabel = "Total",
        amountHint = "Enter amount",
        addBtn = "Add",
        exportPdfBtn = "Export PDF",
        toggleBtn = "हिन्दी",
        emptyListMsg = "No entries yet.",
        pdfTitle = "Hisab List",
        pdfTotal = "Total",
        pdfDatePrefix = "Date",
        pdfExportedToast = "PDF ready — choose app to share",
        pdfErrorToast = "Failed to generate PDF"
    )
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                var isHindi by remember { mutableStateOf(true) }
                var input by remember { mutableStateOf("") }
                val entries = remember { mutableStateListOf<Double>() }
                val context = LocalContext.current
                val s = stringsFor(isHindi)
                val total = entries.sum()

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(s.greeting, style = MaterialTheme.typography.headlineMedium)
                        OutlinedButton(onClick = { isHindi = !isHindi }) {
                            Text(s.toggleBtn)
                        }
                    }

                    Text(
                        "${s.totalLabel}: ₹${"%.2f".format(total)}",
                        style = MaterialTheme.typography.titleLarge
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = input,
                            onValueChange = { input = it },
                            label = { Text(s.amountHint) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(1f)
                        )
                        Button(onClick = {
                            input.toDoubleOrNull()?.let {
                                entries.add(it)
                                input = ""
                            }
                        }) {
                            Text(s.addBtn)
                        }
                    }

                    Button(
                        onClick = {
                            exportEntriesPdf(
                                context = context,
                                entries = entries.toList(),
                                total = total,
                                strings = s
                            )
                        },
                        enabled = entries.isNotEmpty(),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(s.exportPdfBtn)
                    }

                    if (entries.isEmpty()) {
                        Text(s.emptyListMsg, style = MaterialTheme.typography.bodyMedium)
                    } else {
                        LazyColumn(modifier = Modifier.weight(1f)) {
                            items(entries.mapIndexed { i, v -> i + 1 to v }) { (idx, value) ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 6.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("$idx.")
                                    Text("₹${"%.2f".format(value)}")
                                }
                                HorizontalDivider()
                            }
                        }
                    }
                }
            }
        }
    }
}
