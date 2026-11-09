package com.aei.academicapp.ui.theme

import android.os.Handler
import android.os.Looper
import com.google.firebase.auth.FirebaseAuth
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import kotlin.concurrent.thread

fun sendPush(kind: String, id: String, onDone: (Boolean, String?) -> Unit) {
    val main = Handler(Looper.getMainLooper())
    val user = FirebaseAuth.getInstance().currentUser
    if (user == null) {
        onDone(false, "Not signed in.")
        return
    }
    user.getIdToken(false)
        .addOnSuccessListener { result ->
            val token = result.token
            if (token == null) {
                onDone(false, "No login token.")
                return@addOnSuccessListener
            }
            thread {
                try {
                    val bytes = JSONObject()
                        .put("kind", kind)
                        .put("id", id)
                        .put("idToken", token)
                        .toString()
                        .toByteArray()
                    val conn = URL("${SupabaseConfig.URL}/functions/v1/send-notice-push")
                        .openConnection() as HttpURLConnection
                    conn.requestMethod = "POST"
                    conn.doOutput = true
                    conn.connectTimeout = 15000
                    conn.readTimeout = 30000
                    conn.setRequestProperty("Content-Type", "application/json")
                    conn.setRequestProperty("apikey", SupabaseConfig.KEY)
                    if (SupabaseConfig.KEY.startsWith("eyJ")) {
                        conn.setRequestProperty("Authorization", "Bearer ${SupabaseConfig.KEY}")
                    }
                    conn.setFixedLengthStreamingMode(bytes.size)
                    conn.outputStream.use { it.write(bytes) }

                    val code = conn.responseCode
                    val text = (if (code in 200..299) conn.inputStream else conn.errorStream)
                        ?.bufferedReader()?.readText() ?: ""
                    conn.disconnect()

                    if (code in 200..299) {
                        main.post { onDone(true, null) }
                    } else {
                        main.post { onDone(false, "($code) ${text.take(160)}") }
                    }
                } catch (e: Exception) {
                    main.post { onDone(false, "Network error. ${e.message ?: ""}".take(120)) }
                }
            }
        }
        .addOnFailureListener { onDone(false, "Could not get your login token.") }
}