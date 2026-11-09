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
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.firestore.FirebaseFirestore
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val DangerRed = Color(0xFFB3261E)
private val DangerBg = Color(0xFFFDECEC)

@Composable
fun TeacherAssignmentDetailScreen(
    a: FsAssignment,
    submissions: List<FsSubmission>,
    onBack: () -> Unit,
    onNavigate: (String) -> Unit
) {
    val context = LocalContext.current
    var confirmDelete by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf<String?>(null) }
    val closed = a.dueAt < System.currentTimeMillis()
    val dateText = SimpleDateFormat("d MMM yyyy", Locale.getDefault()).format(Date(a.dueAt))
    val timeText = SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date(a.dueAt))

    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text("Delete assignment?") },
            text = { Text("\"${a.title}\" and all student submissions for it will be removed.") },
            confirmButton = {
                TextButton(onClick = {
                    val db = FirebaseFirestore.getInstance()
                    submissions.forEach { db.collection("submissions").document(it.id).delete() }
                    db.collection("assignments").document(a.id).delete()
                    confirmDelete = false
                }) { Text("Delete") }
            },
            dismissButton = {
                TextButton(onClick = { confirmDelete = false }) { Text("Cancel") }
            }
        )
    }

    Scaffold(
        containerColor = Color.White,
        bottomBar = { TeacherBottomBar("Assignments", onNavigate) }
    ) { padding ->
        Column(
            Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
        ) {
            Spacer(Modifier.height(12.dp))

            // Back
            Row(
                Modifier
                    .clip(RoundedCornerShape(50))
                    .clickable { onBack() }
                    .padding(end = 12.dp, top = 4.dp, bottom = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    Modifier.size(32.dp).background(SoftBg, CircleShape),
                    contentAlignment = Alignment.Center
                ) { Text("←", fontSize = 16.sp, color = DarkText) }
                Spacer(Modifier.width(8.dp))
                Text("Assignments", fontSize = 14.sp, color = DarkText)
            }

            Spacer(Modifier.height(16.dp))

            // Title block
            if (a.subjectName.isNotBlank()) {
                Chip(a.subjectName, AppLightBlue, AppBlue)
                Spacer(Modifier.height(10.dp))
            }
            Text(a.title, fontSize = 28.sp, lineHeight = 34.sp, color = DarkText)
            Spacer(Modifier.height(18.dp))

            // Due and submitted cards
            Row(
                Modifier.height(IntrinsicSize.Min),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = SoftBg,
                    modifier = Modifier.weight(1f).fillMaxHeight()
                ) {
                    Column(Modifier.padding(14.dp)) {
                        Text("DUE", fontSize = 10.sp, letterSpacing = 0.8.sp, color = MutedText)
                        Spacer(Modifier.height(6.dp))
                        Text(dateText, fontSize = 16.sp, fontWeight = FontWeight.Medium, color = DarkText)
                        Text(timeText, fontSize = 13.sp, color = MutedText)
                        Spacer(Modifier.height(10.dp))
                        if (closed) Chip("Closed", DangerBg, DangerRed)
                        else Chip(timeLeftText(a.dueAt), AppLightBlue, AppBlue)
                    }
                }
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = AppLightBlue,
                    modifier = Modifier.weight(1f).fillMaxHeight()
                ) {
                    Column(Modifier.padding(14.dp)) {
                        Text("SUBMITTED", fontSize = 10.sp, letterSpacing = 0.8.sp, color = AppBlue)
                        Spacer(Modifier.height(6.dp))
                        Text(
                            "${submissions.size}",
                            fontSize = 34.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = AppBlue
                        )
                        Text(
                            if (submissions.size == 1) "student" else "students",
                            fontSize = 13.sp,
                            color = BodyText
                        )
                    }
                }
            }

            // Instructions
            if (a.instructions.isNotBlank()) {
                Spacer(Modifier.height(20.dp))
                SectionTitle("Instructions")
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = SoftBg,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        a.instructions,
                        fontSize = 14.sp,
                        lineHeight = 20.sp,
                        color = BodyText,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }

            // Attachment
            if (a.fileUrl.isNotBlank()) {
                Spacer(Modifier.height(20.dp))
                SectionTitle("Attachment")
                Surface(
                    onClick = {
                        openPdfExternally(context, a.fileUrl) { msg -> status = msg }
                    },
                    shape = RoundedCornerShape(16.dp),
                    color = Color.White,
                    border = BorderStroke(1.dp, BorderGray),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            Modifier
                                .size(40.dp)
                                .background(AppLightBlue, RoundedCornerShape(10.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("PDF", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = AppBlue)
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                a.fileName, fontSize = 14.sp, color = DarkText,
                                maxLines = 1, overflow = TextOverflow.Ellipsis
                            )
                            Text("Tap to open", fontSize = 12.sp, color = MutedText)
                        }
                        Text("Open", fontSize = 13.sp, color = AppBlue)
                    }
                }
            }

            // Submissions
            Spacer(Modifier.height(20.dp))
            SectionTitle("Submissions", "${submissions.size}")

            if (submissions.isEmpty()) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = SoftBg,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        Modifier.padding(20.dp).fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("No submissions yet", fontSize = 14.sp, fontWeight = FontWeight.Medium, color = DarkText)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "When students upload their work, it will show up here.",
                            fontSize = 12.sp,
                            color = MutedText,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            submissions.sortedByDescending { it.submittedAt }.forEach { s ->
                val initials = s.studentName.split(" ")
                    .filter { it.isNotBlank() }
                    .take(2)
                    .joinToString("") { it.first().uppercase() }
                    .ifBlank { "S" }
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color.White,
                    border = BorderStroke(1.dp, BorderGray),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            Modifier.size(40.dp).background(AppLightBlue, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(initials, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = AppBlue)
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                s.studentName.ifBlank { "Student" },
                                fontSize = 15.sp, fontWeight = FontWeight.Medium, color = DarkText
                            )
                            Text(
                                "Submitted " + formatDateTime(s.submittedAt),
                                fontSize = 11.sp, color = MutedText
                            )
                        }
                        Surface(
                            onClick = {
                                openPdfExternally(context, s.fileUrl) { msg -> status = msg }
                            },
                            shape = RoundedCornerShape(50),
                            color = AppBlue
                        ) {
                            Text(
                                "Open",
                                fontSize = 12.sp,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                            )
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
            }

            status?.let {
                Spacer(Modifier.height(10.dp))
                Text(it, fontSize = 13.sp, color = DangerRed)
            }

            Spacer(Modifier.height(28.dp))
            OutlinedButton(
                onClick = { confirmDelete = true },
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, DangerRed),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = DangerRed),
                modifier = Modifier.fillMaxWidth().height(50.dp)
            ) { Text("Delete assignment") }
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun SectionTitle(title: String, count: String? = null) {
    Row(
        Modifier.fillMaxWidth().padding(bottom = 10.dp),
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