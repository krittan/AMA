package com.aei.academicapp.ui.theme

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.auth.FirebaseAuth
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@Composable
fun StudentHomeScreen(name: String, onNavigate: (String) -> Unit, onSeeNotices: () -> Unit) {
    val uid = FirebaseAuth.getInstance().currentUser?.uid ?: ""
    val notices = rememberNotices()
    val assignments = rememberAssignments()
    val subs = rememberSubmissions(uid)
    val subjects = rememberSubjects()

    val now = System.currentTimeMillis()
    val submittedIds = subs.list.map { it.assignmentId }.toSet()
    val todo = assignments.list
        .filter { it.id !in submittedIds && it.dueAt > now }
        .sortedBy { it.dueAt }
    val newNotices = notices.list.count { it.isNew }

    val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
    val greeting = when {
        hour < 12 -> "Good morning"
        hour < 17 -> "Good afternoon"
        else -> "Good evening"
    }
    val firstName = name.trim().split(" ").firstOrNull().orEmpty().ifBlank { "there" }
    val dateText = SimpleDateFormat("EEEE, d MMMM", Locale.getDefault())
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
            ScreenHeader(dateText, "$greeting,\n$firstName") {
                Box(Modifier.clip(CircleShape).clickable { onNavigate("People") }) {
                    InitialsAvatar(name, 46.dp, 15.sp)
                }
            }

            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StudentStatTile("To do", todo.size, Modifier.weight(1f)) {
                    onNavigate("Assignments")
                }
                StudentStatTile("New notices", newNotices, Modifier.weight(1f)) {
                    onSeeNotices()
                }
                StudentStatTile("Subjects", subjects.list.size, Modifier.weight(1f)) {
                    onNavigate("Materials")
                }
            }

            Spacer(Modifier.height(20.dp))
            SectionHeader("Due soon")
            if (todo.isEmpty()) {
                EmptyCard(
                    "You're all caught up",
                    "New assignments from your teachers will show up here."
                )
            }
            todo.take(3).forEach { a ->
                val urgent = a.dueAt - now < 24L * 60 * 60 * 1000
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
                        if (urgent) Chip(timeLeftText(a.dueAt), UrgentBg, UrgentFg)
                        else Chip(timeLeftText(a.dueAt), AppLightBlue, AppBlue)
                    }
                }
                Spacer(Modifier.height(8.dp))
            }

            Spacer(Modifier.height(12.dp))
            Row(
                Modifier.fillMaxWidth().padding(top = 8.dp, bottom = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Latest notices", fontSize = 16.sp,
                    fontWeight = FontWeight.Bold, color = DarkText,
                    modifier = Modifier.weight(1f)
                )
                TextButton(onClick = onSeeNotices) { Text("See all ›") }
            }
            if (notices.list.isEmpty() && !notices.loading) {
                EmptyCard(
                    "No notices yet",
                    "New notices from your teachers will appear here."
                )
            }
            notices.list.take(3).forEach { n ->
                NoticeCard(n)
                Spacer(Modifier.height(12.dp))
            }

            Spacer(Modifier.height(8.dp))
            SectionHeader("Continue learning")
            Surface(
                onClick = { onNavigate("Materials") },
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
                        Text("M", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = AppBlue)
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            "Study materials", fontSize = 15.sp,
                            fontWeight = FontWeight.Medium, color = DarkText
                        )
                        Text(
                            "Open your subjects, chapters and PDF notes",
                            fontSize = 12.sp, color = MutedText
                        )
                    }
                    Text("›", fontSize = 22.sp, color = MutedText)
                }
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun StudentStatTile(label: String, value: Int, modifier: Modifier, onClick: () -> Unit) {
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