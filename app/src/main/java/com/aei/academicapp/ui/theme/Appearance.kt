package com.aei.academicapp.ui.theme

import android.content.Context
import android.content.SharedPreferences
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.view.HapticFeedbackConstants
import android.view.View
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

object AppPrefs {
    var themeMode by mutableStateOf("system")   // "system", "light" or "dark"
    var haptics by mutableStateOf(true)
    private var prefs: SharedPreferences? = null

    fun init(context: Context) {
        val p = context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
        prefs = p
        themeMode = p.getString("theme", "system") ?: "system"
        haptics = p.getBoolean("haptics", true)
    }

    fun updateTheme(mode: String) {
        themeMode = mode
        prefs?.edit()?.putString("theme", mode)?.apply()
    }

    fun updateHaptics(on: Boolean) {
        haptics = on
        prefs?.edit()?.putBoolean("haptics", on)?.apply()
    }
}

object Haptics {
    private fun vibratorOf(context: Context): Vibrator? =
        if (Build.VERSION.SDK_INT >= 31) {
            context.getSystemService(VibratorManager::class.java)?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }

    private fun run(view: View, timings: LongArray, amps: IntArray, fallback: Int) {
        if (!AppPrefs.haptics) return
        try {
            val v = vibratorOf(view.context)
            if (v != null && v.hasVibrator()) {
                if (Build.VERSION.SDK_INT >= 26) {
                    v.vibrate(VibrationEffect.createWaveform(timings, amps, -1))
                } else {
                    @Suppress("DEPRECATION")
                    v.vibrate(timings, -1)
                }
                return
            }
        } catch (e: Exception) {
            // fall through to the system haptics below
        }
        view.performHapticFeedback(fallback)
    }

    // One short, firm pulse at full strength
    fun tap(view: View) = run(
        view,
        longArrayOf(0, 45),
        intArrayOf(0, 255),
        HapticFeedbackConstants.VIRTUAL_KEY
    )

    // One longer, heavy pulse
    fun success(view: View) = run(
        view,
        longArrayOf(0, 90),
        intArrayOf(0, 255),
        if (Build.VERSION.SDK_INT >= 30) HapticFeedbackConstants.CONFIRM
        else HapticFeedbackConstants.LONG_PRESS
    )

    // Two quick heavy pulses
    fun error(view: View) = run(
        view,
        longArrayOf(0, 85, 70, 85),
        intArrayOf(0, 255, 0, 255),
        if (Build.VERSION.SDK_INT >= 30) HapticFeedbackConstants.REJECT
        else HapticFeedbackConstants.LONG_PRESS
    )
}

// Calls onTap after a real tap on a button or other tappable item
// (not when scrolling, and not when tapping plain text or empty space).
fun Modifier.tapHaptics(onTap: () -> Unit): Modifier = this.pointerInput(Unit) {
    awaitEachGesture {
        val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Final)
        var moved = false
        while (true) {
            val event = awaitPointerEvent(PointerEventPass.Final)
            val change = event.changes.firstOrNull { it.id == down.id } ?: break
            if ((change.position - down.position).getDistance() > viewConfiguration.touchSlop) {
                moved = true
            }
            if (!change.pressed) {
                if (change.previousPressed && !moved && change.isConsumed) onTap()
                break
            }
        }
    }
}

@Composable
fun AppearanceCard() {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = AppSurface,
        border = BorderStroke(1.dp, BorderGray),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(16.dp)) {
            Text("Theme", fontSize = 12.sp, color = MutedText)
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("system" to "System", "light" to "Light", "dark" to "Dark")
                    .forEach { (key, label) ->
                        val selected = AppPrefs.themeMode == key
                        Box(
                            Modifier
                                .clip(RoundedCornerShape(50))
                                .clickable { AppPrefs.updateTheme(key) }
                        ) {
                            Chip(
                                label,
                                if (selected) AppLightBlue else SoftBg,
                                if (selected) AppBlue else BodyText
                            )
                        }
                    }
            }

            Spacer(Modifier.height(16.dp))
            HorizontalDivider(color = BorderGray)
            Spacer(Modifier.height(8.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(
                        "Haptic feedback", fontSize = 15.sp,
                        fontWeight = FontWeight.Medium, color = DarkText
                    )
                    Text("A vibration when you tap", fontSize = 12.sp, color = MutedText)
                }
                Switch(
                    checked = AppPrefs.haptics,
                    onCheckedChange = { AppPrefs.updateHaptics(it) }
                )
            }
        }
    }
}