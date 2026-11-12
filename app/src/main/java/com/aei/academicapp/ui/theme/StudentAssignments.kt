package com.aei.academicapp.ui.theme

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

val UrgentBg = Color(0xFFFFF4E5)
val UrgentFg = Color(0xFF9A5B00)

@Composable
fun StudentAssignmentsScreen(studentName: String, onNavigate: (String) -> Unit) {
    val uid = FirebaseAuth.getInstance().currentUser?.uid ?: ""
    val assignments = rememberAssignments()
    val subs = rememberSubmissions(uid)
    var selectedId by remember { mutableStateOf<String?>(null) }
    var filter by remember { mutableStateOf("To do") }

    BackHandler(enabled = selectedId != null) { selectedId = null }

    val selected = assignments.list.firstOrNull { it.id == selectedId }
    if (selected != null) {
        StudentAssignmentDetail(
            a = selected,
            sub = subs.list.firstOrNull { it.assignmentId == selected.id },
            uid = uid,
            studentName = studentName,
            onBack = { selectedId = null },
            onNavigate = onNavigate
        )
    } else {
        StudentAssignmentList(
            assignments = assignments,
            subs = subs,
            filter = filter,
            onFilter = { filter = it },
            onOpen = { selectedId = it },
            onNavigate = onNavigate
        )
    }
}

@Composable
private fun StudentAssignmentList(
    assignments: AssignmentsHolder,
    subs: SubmissionsHolder,
    filter: String,
    onFilter: (String) -> Unit,
    onOpen: (String) -> Unit,
    onNavigate: (String) -> Unit
) {
    val now = System.currentTimeMillis()
    val submittedIds = subs.list.map { it.assignmentId }.toSet()
    fun statusOf(a: FsAssignment): String = when {
        a.id in submittedIds -> "Submitted"
        a.dueAt < now -> "Missed"
        else -> "To do"
    }
    val groups = assignments.list.groupBy { statusOf(it) }
    val shown = (groups[filter] ?: emptyList()).let { list ->
        if (filter == "To do") list.sortedBy { it.dueAt } else list.sortedByDescending { it.dueAt }
    }

    Scaffold(
        containerColor = Color.White,
        bottomBar = { AppBottomBar("Assignments", onNavigate) }
    ) { padding ->
        Column(
            Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
        ) {
            ScreenHeader("YOUR WORK", "Assignments")

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("To do", "Submitted", "Missed").forEach { f ->
                    val selected = filter == f
                    Box(
                        Modifier
                            .clip(RoundedCornerShape(50))
                            .clickable { onFilter(f) }
                    ) {
                        Chip(
                            "$f · ${groups[f]?.size ?: 0}",
                            if (selected) AppLightBlue else SoftBg,
                            if (selected) AppBlue else BodyText
                        )
                    }
                }
            }
            Spacer(Modifier.height(16.dp))

            assignments.error?.let {
                Text(it, color = MaterialTheme.colorScheme.error, fontSize = 13.sp)
                Spacer(Modifier.height(12.dp))
            }

            if (assignments.loading) {
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.CenterHorizontally),
                    color = AppBlue
                )
            } else if (shown.isEmpty() && assignments.error == null) {
                when (filter) {
                    "To do" -> EmptyCard("Nothing to do right now", "New assignments will appear here.")
                    "Submitted" -> EmptyCard("Nothing submitted yet", "Your submitted work will be listed here.")
                    else -> EmptyCard("No missed deadlines", "Keep it up!")
                }
            }

            shown.forEach { a ->
                val status = statusOf(a)
                val urgent = status == "To do" && a.dueAt - now < 24L * 60 * 60 * 1000
                Surface(
                    onClick = { onOpen(a.id) },
                    shape = RoundedCornerShape(18.dp),
                    color = Color.White,
                    border = BorderStroke(1.dp, BorderGray),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (a.subjectName.isNotBlank()) {
                                Chip(a.subjectName, AppLightBlue, AppBlue)
                            }
                            Spacer(Modifier.weight(1f))
                            when {
                                status == "Submitted" -> Chip("✓ Submitted", AppLightBlue, AppBlue)
                                status == "Missed" -> Chip("Missed", AlertRedBg, AlertRed)
                                urgent -> Chip(timeLeftText(a.dueAt), UrgentBg, UrgentFg)
                                else -> Chip(timeLeftText(a.dueAt), SoftBg, BodyText)
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        Text(
                            a.title, fontSize = 17.sp,
                            fontWeight = FontWeight.Bold, color = DarkText
                        )
                        Spacer(Modifier.height(4.dp))
                        Text("Due " + formatDateTime(a.dueAt), fontSize = 12.sp, color = MutedText)
                        Spacer(Modifier.height(10.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Spacer(Modifier.weight(1f))
                            Text("Open ›", fontSize = 12.sp, color = AppBlue)
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun StudentAssignmentDetail(
    a: FsAssignment,
    sub: FsSubmission?,
    uid: String,
    studentName: String,
    onBack: () -> Unit,
    onNavigate: (String) -> Unit
) {
    val context = LocalContext.current
    var uploading by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf<String?>(null) }
    var statusIsError by remember { mutableStateOf(false) }
    val closed = a.dueAt < System.currentTimeMillis()
    val dateText = SimpleDateFormat("d MMM yyyy", Locale.getDefault()).format(Date(a.dueAt))
    val timeText = SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date(a.dueAt))

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            if (System.currentTimeMillis() > a.dueAt) {
                statusIsError = true
                status = "The deadline has passed. Submissions are closed."
            } else {
                uploading = true
                status = null
                uploadPdf(context, uri) { file, err ->
                    if (file == null) {
                        uploading = false
                        statusIsError = true
                        status = err ?: "Upload failed."
                    } else {
                        FirebaseFirestore.getInstance().collection("submissions")
                            .document("${a.id}_$uid")
                            .set(
                                hashMapOf<String, Any>(
                                    "assignmentId" to a.id,
                                    "studentId" to uid,
                                    "studentName" to studentName,
                                    "fileName" to file.fileName,
                                    "fileUrl" to file.fileUrl,
                                    "sizeBytes" to file.sizeBytes,
                                    "submittedAt" to FieldValue.serverTimestamp()
                                )
                            )
                            .addOnSuccessListener {
                                uploading = false
                                statusIsError = false
                                status = "Submitted. Your teacher can see your file now."
                            }
                            .addOnFailureListener {
                                uploading = false
                                statusIsError = true
                                status = "Could not submit. The deadline may have passed."
                            }
                    }
                }
            }
        }
    }

    Scaffold(
        containerColor = Color.White,
        bottomBar = { AppBottomBar("Assignments", onNavigate) }
    ) { padding ->
        Column(
            Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
        ) {
            Spacer(Modifier.height(12.dp))
            BackPill("Assignments", onBack)
            Spacer(Modifier.height(16.dp))

            if (a.subjectName.isNotBlank()) {
                Chip(a.subjectName, AppLightBlue, AppBlue)
                Spacer(Modifier.height(10.dp))
            }
            Text(a.title, fontSize = 28.sp, lineHeight = 34.sp, color = DarkText)
            Spacer(Modifier.height(18.dp))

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
                        Text(
                            dateText, fontSize = 16.sp,
                            fontWeight = FontWeight.Medium, color = DarkText
                        )
                        Text(timeText, fontSize = 13.sp, color = MutedText)
                        Spacer(Modifier.height(10.dp))
                        if (closed) Chip("Closed", AlertRedBg, AlertRed)
                        else Chip(timeLeftText(a.dueAt), AppLightBlue, AppBlue)
                    }
                }
                val statusBg = when {
                    sub != null -> AppLightBlue
                    closed -> AlertRedBg
                    else -> SoftBg
                }
                val statusFg = when {
                    sub != null -> AppBlue
                    closed -> AlertRed
                    else -> DarkText
                }
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = statusBg,
                    modifier = Modifier.weight(1f).fillMaxHeight()
                ) {
                    Column(Modifier.padding(14.dp)) {
                        Text(
                            "STATUS", fontSize = 10.sp,
                            letterSpacing = 0.8.sp, color = statusFg
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            when {
                                sub != null -> "Submitted"
                                closed -> "Missed"
                                else -> "Not submitted"
                            },
                            fontSize = 16.sp, fontWeight = FontWeight.Medium, color = statusFg
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            when {
                                sub != null -> formatDateTime(sub.submittedAt)
                                closed -> "Deadline passed"
                                else -> "Upload before the deadline"
                            },
                            fontSize = 12.sp, color = statusFg
                        )
                    }
                }
            }

            if (a.instructions.isNotBlank()) {
                Spacer(Modifier.height(20.dp))
                SectionHeader("Instructions")
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = SoftBg,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        a.instructions, fontSize = 14.sp, lineHeight = 20.sp,
                        color = BodyText, modifier = Modifier.padding(14.dp)
                    )
                }
            }

            if (a.fileUrl.isNotBlank()) {
                Spacer(Modifier.height(20.dp))
                SectionHeader("Assignment file")
                FileCard(a.fileName, "Tap to open") {
                    openPdfExternally(context, a.fileUrl) { msg ->
                        statusIsError = true
                        status = msg
                    }
                }
            }

            Spacer(Modifier.height(20.dp))
            SectionHeader("Your work")

            if (sub != null) {
                FileCard(sub.fileName, "Submitted " + formatDateTime(sub.submittedAt)) {
                    openPdfExternally(context, sub.fileUrl) { msg ->
                        statusIsError = true
                        status = msg
                    }
                }
                Spacer(Modifier.height(12.dp))
            }

            if (!closed) {
                Button(
                    onClick = { picker.launch(arrayOf("application/pdf")) },
                    enabled = !uploading,
                    colors = ButtonDefaults.buttonColors(containerColor = AppBlue),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().height(52.dp)
                ) {
                    if (uploading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(22.dp),
                            color = Color.White,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text(
                            if (sub == null) "Upload PDF and submit" else "Replace my file",
                            fontSize = 15.sp
                        )
                    }
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    "PDF only, up to 20 MB. You can replace your file until the deadline.",
                    fontSize = 11.sp, color = MutedText
                )
            } else if (sub == null) {
                EmptyCard(
                    "Submissions are closed",
                    "The deadline has passed, so you can't upload anymore."
                )
            }

            status?.let {
                Spacer(Modifier.height(10.dp))
                Text(
                    it, fontSize = 13.sp,
                    color = if (statusIsError) AlertRed else AppBlue
                )
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun FileCard(fileName: String, subtitle: String, onOpen: () -> Unit) {
    Surface(
        onClick = onOpen,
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
                Modifier.size(40.dp).background(AppLightBlue, RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text("PDF", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = AppBlue)
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    fileName, fontSize = 14.sp, color = DarkText,
                    maxLines = 1, overflow = TextOverflow.Ellipsis
                )
                Text(subtitle, fontSize = 12.sp, color = MutedText)
            }
            Text("Open", fontSize = 13.sp, color = AppBlue)
        }
    }
}