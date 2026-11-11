package com.aei.academicapp

import android.content.Intent
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

data class PushRequest(val tab: String, val at: Long)

object PushNav {
    var request by mutableStateOf<PushRequest?>(null)

    fun fromIntent(intent: Intent?) {
        val kind = intent?.getStringExtra("kind") ?: return
        val tab = when (kind) {
            "notice" -> "Home"
            "material" -> "Materials"
            "assignment" -> "Assignments"
            else -> return
        }
        request = PushRequest(tab, System.currentTimeMillis())
        // so rotating the phone does not repeat the jump
        intent.removeExtra("kind")
        intent.removeExtra("id")
    }
}