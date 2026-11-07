package com.aei.academicapp.ui.theme

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

data class NoticeItem(
    val course: String,
    val isNew: Boolean,
    val title: String,
    val message: String,
    val date: String,
    val time: String,
    val room: String,
    val author: String,
    val createdAt: Long = 0L
)

private fun startOfToday(): Long {
    val c = Calendar.getInstance()
    c.set(Calendar.HOUR_OF_DAY, 0)
    c.set(Calendar.MINUTE, 0)
    c.set(Calendar.SECOND, 0)
    c.set(Calendar.MILLISECOND, 0)
    return c.timeInMillis
}

@Composable
fun NoticesScreen(onNavigate: (String) -> Unit = {}) {
    var notices by remember { mutableStateOf<List<NoticeItem>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    var filter by remember { mutableStateOf("All") }

    DisposableEffect(Unit) {
        val fmt = SimpleDateFormat("d MMM, h:mm a", Locale.getDefault())
        val registration = FirebaseFirestore.getInstance()
            .collection("notices")
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snap, e ->
                loading = false
                if (e != null) {
                    error = "Could not load notices. Check your internet."
                    return@addSnapshotListener
                }
                error = null
                notices = snap?.documents?.map { d ->
                    val created = d.getTimestamp("createdAt")?.toDate()?.time
                        ?: System.currentTimeMillis()
                    NoticeItem(
                        course = d.getString("subject") ?: "",
                        isNew = System.currentTimeMillis() - created < 24L * 60 * 60 * 1000,
                        title = d.getString("title") ?: "",
                        message = d.getString("message") ?: "",
                        date = d.getString("date") ?: "",
                        time = d.getString("time") ?: "",
                        room = d.getString("room") ?: "",
                        author = (d.getString("createdByName") ?: "Teacher") +
                                " · " + fmt.format(Date(created)),
                        createdAt = created
                    )
                } ?: emptyList()
            }
        onDispose { registration.remove() }
    }

    val visible = when (filter) {
        "Today" -> notices.filter { it.createdAt >= startOfToday() }
        "This week" -> notices.filter {
            it.createdAt >= System.currentTimeMillis() - 7L * 24 * 60 * 60 * 1000
        }
        else -> notices
    }
    val newCount = visible.count { it.isNew }
    val todayText = SimpleDateFormat("EEEE, d MMMM", Locale.getDefault())
        .format(Date()).uppercase()

    Scaffold(
        containerColor = Color.White,
        bottomBar = { AppBottomBar("Home", onNavigate) }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
        ) {
            Spacer(Modifier.height(12.dp))

            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(todayText, fontSize = 11.sp, color = MutedText)
                    Text("Notices", fontSize = 30.sp, color = DarkText)
                }
                Surface(
                    shape = CircleShape,
                    color = Color.White,
                    border = BorderStroke(1.dp, BorderGray),
                    modifier = Modifier.size(40.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            Icons.Filled.Notifications, "Notifications",
                            tint = DarkText, modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("All", "Today", "This week").forEach { f ->
                    val selected = filter == f
                    Box(
                        Modifier
                            .clip(RoundedCornerShape(50))
                            .clickable { filter = f }
                    ) {
                        Chip(
                            f,
                            if (selected) AppLightBlue else SoftBg,
                            if (selected) AppBlue else BodyText
                        )
                    }
                }
            }

            Spacer(Modifier.height(20.dp))

            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Class updates", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = DarkText)
                if (newCount > 0) Text("$newCount new", fontSize = 12.sp, color = AppBlue)
            }

            Spacer(Modifier.height(12.dp))

            error?.let {
                Text(it, color = MaterialTheme.colorScheme.error, fontSize = 13.sp)
                Spacer(Modifier.height(12.dp))
            }

            if (loading) {
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.CenterHorizontally),
                    color = AppBlue
                )
            } else if (visible.isEmpty() && error == null) {
                Text(
                    "No notices yet. New notices from your teachers will appear here.",
                    fontSize = 13.sp,
                    color = MutedText,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp)
                )
            }

            visible.forEach { notice ->
                NoticeCard(notice)
                Spacer(Modifier.height(12.dp))
            }

            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
fun NoticeCard(n: NoticeItem) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = Color.White,
        border = BorderStroke(1.dp, BorderGray),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(n.course, fontSize = 12.sp, color = AppBlue)
                if (n.isNew) Chip("New", AppLightBlue, AppBlue)
            }
            Spacer(Modifier.height(8.dp))
            Text(n.title, fontSize = 17.sp, fontWeight = FontWeight.Bold, color = DarkText)
            if (n.message.isNotBlank()) {
                Spacer(Modifier.height(6.dp))
                Text(n.message, fontSize = 13.sp, color = BodyText)
            }
            Spacer(Modifier.height(10.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.DateRange, null, tint = MutedText, modifier = Modifier.size(14.dp))
                Spacer(Modifier.width(4.dp))
                Text(n.date, fontSize = 11.sp, color = MutedText)
                Spacer(Modifier.width(12.dp))
                Text(n.time, fontSize = 11.sp, color = MutedText)
                if (n.room.isNotBlank()) {
                    Spacer(Modifier.width(12.dp))
                    Text("Room ${n.room}", fontSize = 11.sp, color = MutedText)
                }
            }
            Spacer(Modifier.height(8.dp))
            Text(n.author, fontSize = 11.sp, color = MutedText)
        }
    }
}