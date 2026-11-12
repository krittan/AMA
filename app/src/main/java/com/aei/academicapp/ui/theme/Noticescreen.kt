package com.aei.academicapp.ui.theme

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

data class NoticeItem(
    val id: String,
    val course: String,
    val isNew: Boolean,
    val title: String,
    val message: String,
    val date: String,
    val time: String,
    val room: String,
    val authorName: String,
    val createdAt: Long
)

class NoticesHolder {
    var list by mutableStateOf<List<NoticeItem>>(emptyList())
    var loading by mutableStateOf(true)
    var error by mutableStateOf<String?>(null)
}

@Composable
fun rememberNotices(): NoticesHolder {
    val holder = remember { NoticesHolder() }
    DisposableEffect(Unit) {
        val registration = FirebaseFirestore.getInstance()
            .collection("notices")
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snap, e ->
                holder.loading = false
                if (e != null) {
                    holder.error = "Could not load notices. Check your internet."
                    return@addSnapshotListener
                }
                holder.error = null
                val now = System.currentTimeMillis()
                holder.list = snap?.documents?.map { d ->
                    val created = d.getTimestamp(
                        "createdAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )?.toDate()?.time ?: now
                    NoticeItem(
                        id = d.id,
                        course = d.getString("subject") ?: "",
                        isNew = now - created < 24L * 60 * 60 * 1000,
                        title = d.getString("title") ?: "",
                        message = d.getString("message") ?: "",
                        date = d.getString("date") ?: "",
                        time = d.getString("time") ?: "",
                        room = d.getString("room") ?: "",
                        authorName = d.getString("createdByName") ?: "Teacher",
                        createdAt = created
                    )
                } ?: emptyList()
            }
        onDispose { registration.remove() }
    }
    return holder
}

private fun startOfToday(): Long {
    val c = Calendar.getInstance()
    c.set(Calendar.HOUR_OF_DAY, 0)
    c.set(Calendar.MINUTE, 0)
    c.set(Calendar.SECOND, 0)
    c.set(Calendar.MILLISECOND, 0)
    return c.timeInMillis
}

@Composable
fun NoticesScreen(onNavigate: (String) -> Unit = {}, onBack: (() -> Unit)? = null) {
    val notices = rememberNotices()
    var filter by remember { mutableStateOf("All") }
    val weekAgo = System.currentTimeMillis() - 7L * 24 * 60 * 60 * 1000
    val visible = when (filter) {
        "Today" -> notices.list.filter { it.createdAt >= startOfToday() }
        "This week" -> notices.list.filter { it.createdAt >= weekAgo }
        else -> notices.list
    }
    val todayText = SimpleDateFormat("EEEE, d MMMM", Locale.getDefault())
        .format(Date()).uppercase()

    Scaffold(
        containerColor = Color.White,
        bottomBar = { AppBottomBar("Home", onNavigate) }
    ) { padding ->
        Column(
            Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
        ) {
            if (onBack != null) {
                Spacer(Modifier.height(12.dp))
                BackPill("Home", onBack)
            }
            ScreenHeader(todayText, "Notices")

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
            SectionHeader("Class updates", "${visible.size}")

            notices.error?.let {
                Text(it, color = MaterialTheme.colorScheme.error, fontSize = 13.sp)
                Spacer(Modifier.height(12.dp))
            }

            if (notices.loading) {
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.CenterHorizontally),
                    color = AppBlue
                )
            } else if (visible.isEmpty() && notices.error == null) {
                EmptyCard(
                    "No notices here",
                    "New notices from your teachers will appear here."
                )
            }

            visible.forEach { n ->
                NoticeCard(n)
                Spacer(Modifier.height(12.dp))
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
fun NoticeCard(n: NoticeItem) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = Color.White,
        border = BorderStroke(1.dp, BorderGray),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (n.course.isNotBlank()) Chip(n.course, AppLightBlue, AppBlue)
                Spacer(Modifier.weight(1f))
                if (n.isNew) Chip("New", AppBlue, Color.White)
            }
            Spacer(Modifier.height(10.dp))
            Text(n.title, fontSize = 17.sp, fontWeight = FontWeight.Bold, color = DarkText)
            if (n.message.isNotBlank()) {
                Spacer(Modifier.height(6.dp))
                Text(
                    n.message, fontSize = 13.sp, lineHeight = 18.sp,
                    color = BodyText, maxLines = 3
                )
            }
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (n.date.isNotBlank()) InfoPill(n.date)
                if (n.time.isNotBlank()) InfoPill(n.time)
                if (n.room.isNotBlank()) InfoPill("Room ${n.room}")
            }
            Spacer(Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                InitialsAvatar(n.authorName, 26.dp, 9.sp)
                Spacer(Modifier.width(8.dp))
                Text(
                    n.authorName + " · " + timeAgo(n.createdAt),
                    fontSize = 11.sp, color = MutedText
                )
            }
        }
    }
}