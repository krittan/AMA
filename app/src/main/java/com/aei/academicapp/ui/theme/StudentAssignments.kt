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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore

private val MissedBg = Color(0xFFFDECEC)
private val MissedFg = Color(0xFFB3261E)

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
            Spacer(Modifier.height(12.dp))
            Text("YOUR WORK", fontSize = 11.sp, color = MutedText)
            Text("Assignments", fontSize = 30.sp, color = DarkText)
            Spacer(Modifier.height(16.dp))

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
                Text(
                    when (filter) {
                        "To do" -> "Nothing to do right now."
                        "Submitted" -> "You haven't submitted anything yet."
                        else -> "You haven't missed any deadlines."
                    },
                    fontSize = 13.sp,
                    color = MutedText,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp)
                )
            }

            shown.forEach { a ->
                val status = statusOf(a)
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color.White,
                    border = BorderStroke(1.dp, BorderGray),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { onOpen(a.id) }
                ) {
                    Column(Modifier.padding(16.dp)) {
                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(a.subjectName, fontSize = 12.sp, color = AppBlue)
                            when (status) {
                                "Submitted" -> Chip("Submitted", AppLightBlue, AppBlue)
                                "Missed" -> Chip("Missed", MissedBg, MissedFg)
                                else -> Chip(timeLeftText(a.dueAt), SoftBg, BodyText)
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(
                            a.title, fontSize = 17.sp,
                            fontWeight = FontWeight.Bold, color = DarkText
                        )
                        Spacer(Modifier.height(6.dp))
                        Text("Due " + formatDateTime(a.dueAt), fontSize = 12.sp, color = MutedText)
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
            Spacer(Modifier.height(8.dp))
            TextButton(onClick = onBack) { Text("← Assignments") }

            Text(a.subjectName, fontSize = 12.sp, color = AppBlue)
            Spacer(Modifier.height(4.dp))
            Text(a.title, fontSize = 26.sp, color = DarkText)
            Spacer(Modifier.height(12.dp))

            Surface(shape = RoundedCornerShape(14.dp), color = SoftBg, modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(14.dp)) {
                    Text("DUE", fontSize = 10.sp, color = MutedText)
                    Text(formatDateTime(a.dueAt), fontSize = 15.sp, color = DarkText)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        timeLeftText(a.dueAt), fontSize = 12.sp,
                        color = if (closed) MissedFg else AppBlue
                    )
                }
            }

            if (a.instructions.isNotBlank()) {
                Spacer(Modifier.height(16.dp))
                Text("Instructions", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = DarkText)
                Spacer(Modifier.height(6.dp))
                Text(a.instructions, fontSize = 14.sp, color = BodyText)
            }

            if (a.fileUrl.isNotBlank()) {
                Spacer(Modifier.height(16.dp))
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(AppLightBlue)
                        .clickable {
                            openPdfExternally(context, a.fileUrl) { msg ->
                                statusIsError = true
                                status = msg
                            }
                        }
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("PDF", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = AppBlue)
                    Spacer(Modifier.width(12.dp))
                    Text(
                        "Assignment file: " + a.fileName,
                        fontSize = 14.sp, color = AppBlue, modifier = Modifier.weight(1f)
                    )
                }
            }

            Spacer(Modifier.height(20.dp))
            Text("Your work", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = DarkText)
            Spacer(Modifier.height(8.dp))

            if (sub != null) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color.White,
                    border = BorderStroke(1.dp, AppBlue),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(Modifier.padding(14.dp)) {
                        Text("Submitted", fontSize = 12.sp, color = AppBlue)
                        Spacer(Modifier.height(4.dp))
                        Text(sub.fileName, fontSize = 14.sp, color = DarkText)
                        Text(
                            formatDateTime(sub.submittedAt),
                            fontSize = 12.sp, color = MutedText
                        )
                        Spacer(Modifier.height(8.dp))
                        TextButton(onClick = {
                            openPdfExternally(context, sub.fileUrl) { msg ->
                                statusIsError = true
                                status = msg
                            }
                        }) { Text("Open my file") }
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
                        Text(if (sub == null) "Upload PDF and submit" else "Replace my file", fontSize = 15.sp)
                    }
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    "PDF only, up to 20 MB. You can replace your file until the deadline.",
                    fontSize = 11.sp, color = MutedText
                )
            } else if (sub == null) {
                Text(
                    "The deadline has passed. Submissions are closed.",
                    fontSize = 13.sp, color = MissedFg
                )
            }

            status?.let {
                Spacer(Modifier.height(10.dp))
                Text(
                    it, fontSize = 13.sp,
                    color = if (statusIsError) MaterialTheme.colorScheme.error else AppBlue
                )
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}