package com.aei.academicapp.ui.theme

import android.content.Context
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.provider.OpenableColumns
import java.net.HttpURLConnection
import java.net.URL
import java.util.UUID
import kotlin.concurrent.thread

object SupabaseConfig {
    const val URL = "https://vgjomyvhkmcjdggqotyw.supabase.co"
    const val KEY = "sb_publishable_QBeUJhjgZ-uyX6HPKUtdOQ_hn6X3h4n"
    const val BUCKET = "materials"
}

data class UploadedFile(val fileName: String, val fileUrl: String, val sizeBytes: Long)

private const val MAX_BYTES = 20L * 1024 * 1024

fun uploadPdf(context: Context, uri: Uri, onDone: (UploadedFile?, String?) -> Unit) {
    val main = Handler(Looper.getMainLooper())
    thread {
        try {
            var name = "notes.pdf"
            var size = -1L
            context.contentResolver.query(uri, null, null, null, null)?.use { c ->
                val n = c.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                val s = c.getColumnIndex(OpenableColumns.SIZE)
                if (c.moveToFirst()) {
                    if (n >= 0) name = c.getString(n) ?: name
                    if (s >= 0 && !c.isNull(s)) size = c.getLong(s)
                }
            }
            if (!name.lowercase().endsWith(".pdf")) {
                main.post { onDone(null, "Please choose a PDF file.") }
                return@thread
            }
            if (size > MAX_BYTES) {
                main.post { onDone(null, "The file is larger than 20 MB.") }
                return@thread
            }
            val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
            if (bytes == null) {
                main.post { onDone(null, "Could not read the file.") }
                return@thread
            }
            if (bytes.size > MAX_BYTES) {
                main.post { onDone(null, "The file is larger than 20 MB.") }
                return@thread
            }

            val objectName = UUID.randomUUID().toString() + ".pdf"
            val conn = URL(
                "${SupabaseConfig.URL}/storage/v1/object/${SupabaseConfig.BUCKET}/$objectName"
            ).openConnection() as HttpURLConnection
            conn.requestMethod = "POST"
            conn.doOutput = true
            conn.connectTimeout = 15000
            conn.readTimeout = 60000
            conn.setRequestProperty("apikey", SupabaseConfig.KEY)
            if (SupabaseConfig.KEY.startsWith("eyJ")) {
                conn.setRequestProperty("Authorization", "Bearer ${SupabaseConfig.KEY}")
            }
            conn.setRequestProperty("Content-Type", "application/pdf")
            conn.setFixedLengthStreamingMode(bytes.size)
            conn.outputStream.use { it.write(bytes) }

            val code = conn.responseCode
            if (code in 200..299) {
                val publicUrl =
                    "${SupabaseConfig.URL}/storage/v1/object/public/${SupabaseConfig.BUCKET}/$objectName"
                main.post { onDone(UploadedFile(name, publicUrl, bytes.size.toLong()), null) }
            } else {
                val body = conn.errorStream?.bufferedReader()?.readText() ?: ""
                main.post { onDone(null, "Upload failed ($code). $body".take(200)) }
            }
            conn.disconnect()
        } catch (e: Exception) {
            main.post { onDone(null, "Upload failed. Check your internet.") }
        }
    }
}