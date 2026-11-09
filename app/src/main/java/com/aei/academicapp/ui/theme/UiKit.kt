package com.aei.academicapp.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

val AlertRed = Color(0xFFB3261E)
val AlertRedBg = Color(0xFFFDECEC)

@Composable
fun ScreenHeader(
    eyebrow: String,
    title: String,
    trailing: (@Composable () -> Unit)? = null
) {
    Row(
        Modifier.fillMaxWidth().padding(top = 16.dp, bottom = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(eyebrow, fontSize = 11.sp, letterSpacing = 1.sp, color = MutedText)
            Spacer(Modifier.height(2.dp))
            Text(title, fontSize = 30.sp, lineHeight = 36.sp, color = DarkText)
        }
        trailing?.invoke()
    }
}

@Composable
fun AddPill(label: String, onClick: () -> Unit) {
    Surface(onClick = onClick, shape = RoundedCornerShape(50), color = AppBlue) {
        Text(
            label,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            color = Color.White,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
        )
    }
}

@Composable
fun BackPill(label: String, onClick: () -> Unit) {
    Row(
        Modifier
            .clip(RoundedCornerShape(50))
            .clickable { onClick() }
            .padding(end = 12.dp, top = 4.dp, bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier.size(32.dp).background(SoftBg, CircleShape),
            contentAlignment = Alignment.Center
        ) { Text("←", fontSize = 16.sp, color = DarkText) }
        Spacer(Modifier.width(8.dp))
        Text(label, fontSize = 14.sp, color = DarkText)
    }
}

@Composable
fun InitialsAvatar(name: String, size: Dp = 40.dp, fontSize: TextUnit = 13.sp) {
    val initials = name.split(" ")
        .filter { it.isNotBlank() }
        .take(2)
        .joinToString("") { it.first().uppercase() }
        .ifBlank { "?" }
    Box(
        Modifier.size(size).background(AppLightBlue, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Text(initials, fontSize = fontSize, fontWeight = FontWeight.Bold, color = AppBlue)
    }
}

@Composable
fun SectionHeader(title: String, count: String? = null) {
    Row(
        Modifier.fillMaxWidth().padding(top = 8.dp, bottom = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            title,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = DarkText,
            modifier = Modifier.weight(1f)
        )
        if (count != null) Chip(count, AppLightBlue, AppBlue)
    }
}

@Composable
fun InfoPill(text: String) {
    Surface(shape = RoundedCornerShape(50), color = SoftBg) {
        Text(
            text,
            fontSize = 11.sp,
            color = BodyText,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun EmptyCard(title: String, subtitle: String) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = SoftBg,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            Modifier.padding(20.dp).fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(title, fontSize = 14.sp, fontWeight = FontWeight.Medium, color = DarkText)
            Spacer(Modifier.height(4.dp))
            Text(subtitle, fontSize = 12.sp, color = MutedText, textAlign = TextAlign.Center)
        }
    }
}

fun timeAgo(ms: Long): String {
    if (ms <= 0L) return ""
    val mins = (System.currentTimeMillis() - ms) / 60000
    return when {
        mins < 1 -> "just now"
        mins < 60 -> "$mins min ago"
        mins < 60 * 24 -> "${mins / 60} h ago"
        mins < 60 * 24 * 7 -> "${mins / (60 * 24)} d ago"
        else -> formatDateTime(ms)
    }
}