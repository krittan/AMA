package com.aei.academicapp.ui.theme

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.os.Handler
import android.os.Looper
import androidx.core.content.FileProvider
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import kotlin.concurrent.thread

fun openPdfExternally(context: Context, url: String, onError: (String) -> Unit) {
    val main = Handler(Looper.getMainLooper())
    thread {
        try {
            val dir = File(context.cacheDir, "pdfs").apply { mkdirs() }
            val file = File(dir, url.substringAfterLast('/'))
            if (!file.exists() || file.length() == 0L) {
                val conn = URL(url).openConnection() as HttpURLConnection
                conn.connectTimeout = 15000
                conn.readTimeout = 60000
                try {
                    if (conn.responseCode !in 200..299) {
                        throw IllegalStateException("HTTP ${conn.responseCode}")
                    }
                    val tmp = File(file.path + ".tmp")
                    conn.inputStream.use { input ->
                        tmp.outputStream().use { out -> input.copyTo(out) }
                    }
                    tmp.renameTo(file)
                } finally {
                    conn.disconnect()
                }
            }
            val uri = FileProvider.getUriForFile(
                context, "${context.packageName}.fileprovider", file
            )
            main.post {
                val base = Intent(Intent.ACTION_VIEW).apply {
                    setDataAndType(uri, "application/pdf")
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                try {
                    // Try Google Drive's PDF viewer first
                    context.startActivity(
                        Intent(base).setPackage("com.google.android.apps.docs")
                    )
                } catch (e: ActivityNotFoundException) {
                    try {
                        context.startActivity(base)
                    } catch (e2: ActivityNotFoundException) {
                        onError("No PDF app found. Install Google Drive or a PDF reader.")
                    }
                }
            }
        } catch (e: Exception) {
            main.post { onError("Could not open the PDF. Check your internet.") }
        }
    }
}