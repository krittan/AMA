package com.aei.academicapp.ui.theme

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@Composable
private fun rememberOwnNoticeCount(uid: String?): Int {
    var count by remember(uid) { mutableStateOf(0) }
    DisposableEffect(uid) {
        if (uid == null) return@DisposableEffect onDispose { }
        val registration = FirebaseFirestore.getInstance()
            .collection("notices")
            .whereEqualTo("createdBy", uid)
            .addSnapshotListener { snap, _ -> count = snap?.size() ?: 0 }
        onDispose { registration.remove() }
    }
    return count
}

@Composable
fun TeacherHomeScreen(name: String, onNavigate: (String) -> Unit) {
    val uid = FirebaseAuth.getInstance().currentUser?.uid
    val assignments = rememberAssignments(createdBy = uid)
    val subs = rememberSubmissions(null)
    val subjects = rememberSubjects()
    val noticeCount = rememberOwnNoticeCount(uid)

    val now = System.currentTimeMillis()
    val myIds = assignments.list.map { it.id }.toSet()
    val titleById = assignments.list.associate { it.id to it.title }
    val recent = subs.list
        .filter { it.assignmentId in myIds }
        .sortedByDescending { it.submittedAt }
        .take(5)
    val upcoming = assignments.list.filter { it.dueAt > now }.sortedBy { it.dueAt }.take(3)

    val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
    val greeting = when {
        hour < 12 -> "Good morning"
        hour < 17 -> "Good afternoon"
        else -> "Good evening"
    }
    val firstName = name.trim().split(" ").firstOrNull().orEmpty().ifBlank { "teacher" }
    val dateText = SimpleDateFormat("EEEE, d MMMM", Locale.getDefault())
        .format(Date()).uppercase()

    Scaffold(
        containerColor = Color.White,
        bottomBar = { TeacherBottomBar("Home", onNavigate) }
    ) { padding ->
        Column(
            Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
        ) {
            ScreenHeader(dateText, "$greeting,\n$firstName") {
                Box(Modifier.clip(CircleShape).clickable { onNavigate("People") }) {
                    InitialsAvatar(name, 46.dp, 15.sp)
                }
            }

            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StatCard("Notices", noticeCount, Modifier.weight(1f)) { onNavigate("Notices") }
                StatCard("Assignments", assignments.list.size, Modifier.weight(1f)) {
                    onNavigate("Assignments")
                }
                StatCard("Subjects", subjects.list.size, Modifier.weight(1f)) {
                    onNavigate("Materials")
                }
            }

            Spacer(Modifier.height(20.dp))
            SectionHeader("Quick actions")
            ActionRow(
                Icons.Filled.Notifications, "Post a notice",
                "Tell students about a class change"
            ) { onNavigate("Notices") }
            Spacer(Modifier.height(10.dp))
            ActionRow(
                Icons.Filled.Check, "New assignment",
                "Set a task with a due date"
            ) { onNavigate("Assignments") }
            Spacer(Modifier.height(10.dp))
            ActionRow(
                Icons.Filled.Menu, "Notes and chapters",
                "Upload PDFs for your subjects"
            ) { onNavigate("Materials") }

            Spacer(Modifier.height(20.dp))
            SectionHeader("Recent submissions")
            if (recent.isEmpty()) {
                EmptyCard(
                    "No submissions yet",
                    "When students upload their work, it will show up here."
                )
            }
            recent.forEach { s ->
                Surface(
                    onClick = { onNavigate("Assignments") },
                    shape = RoundedCornerShape(16.dp),
                    color = Color.White,
                    border = BorderStroke(1.dp, BorderGray),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        InitialsAvatar(s.studentName)
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                s.studentName.ifBlank { "Student" },
                                fontSize = 14.sp, fontWeight = FontWeight.Medium, color = DarkText
                            )
                            Text(
                                titleById[s.assignmentId] ?: "",
                                fontSize = 12.sp, color = MutedText, maxLines = 1
                            )
                        }
                        Text(timeAgo(s.submittedAt), fontSize = 11.sp, color = MutedText)
                    }
                }
                Spacer(Modifier.height(8.dp))
            }

            Spacer(Modifier.height(12.dp))
            SectionHeader("Upcoming deadlines")
            if (upcoming.isEmpty()) {
                EmptyCard(
                    "No open deadlines",
                    "Assignments you post will appear here until they close."
                )
            }
            upcoming.forEach { a ->
                Surface(
                    onClick = { onNavigate("Assignments") },
                    shape = RoundedCornerShape(16.dp),
                    color = Color.White,
                    border = BorderStroke(1.dp, BorderGray),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(
                                a.title, fontSize = 15.sp,
                                fontWeight = FontWeight.Medium, color = DarkText, maxLines = 1
                            )
                            Text(
                                a.subjectName + " · " + formatDateTime(a.dueAt),
                                fontSize = 12.sp, color = MutedText, maxLines = 1
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        Chip(timeLeftText(a.dueAt), AppLightBlue, AppBlue)
                    }
                }
                Spacer(Modifier.height(8.dp))
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun StatCard(label: String, value: Int, modifier: Modifier, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = AppLightBlue,
        modifier = modifier
    ) {
        Column(Modifier.padding(14.dp)) {
            Text("$value", fontSize = 28.sp, fontWeight = FontWeight.SemiBold, color = AppBlue)
            Text(label, fontSize = 12.sp, color = BodyText, maxLines = 1)
        }
    }
}

@Composable
private fun ActionRow(icon: ImageVector, title: String, subtitle: String, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = Color.White,
        border = BorderStroke(1.dp, BorderGray),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                Modifier.size(42.dp).background(AppLightBlue, RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = AppBlue, modifier = Modifier.size(20.dp))
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(title, fontSize = 15.sp, fontWeight = FontWeight.Medium, color = DarkText)
                Text(subtitle, fontSize = 12.sp, color = MutedText)
            }
            Text("›", fontSize = 22.sp, color = MutedText)
        }
    }
}