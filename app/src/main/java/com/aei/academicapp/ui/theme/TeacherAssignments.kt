package com.aei.academicapp.ui.theme

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@Composable
fun TeacherAssignmentsTab(teacherName: String, onNavigate: (String) -> Unit) {
    val uid = FirebaseAuth.getInstance().currentUser?.uid
    val assignments = rememberAssignments(createdBy = uid)
    val subs = rememberSubmissions(null)
    var creating by remember { mutableStateOf(false) }
    var selectedId by remember { mutableStateOf<String?>(null) }

    BackHandler(enabled = creating || selectedId != null) {
        creating = false
        selectedId = null
    }

    val selected = assignments.list.firstOrNull { it.id == selectedId }
    when {
        creating -> AssignmentCreateForm(
            teacherName = teacherName,
            onNavigate = onNavigate,
            onDone = { creating = false }
        )
        selected != null -> AssignmentDetailView(
            a = selected,
            submissions = subs.list.filter { it.assignmentId == selected.id },
            onBack = { selectedId = null },
            onNavigate = onNavigate
        )
        else -> AssignmentListView(
            assignments = assignments,
            subs = subs,
            onNew = { creating = true },
            onOpen = { selectedId = it },
            onNavigate = onNavigate
        )
    }
}

@Composable
private fun AssignmentListView(
    assignments: AssignmentsHolder,
    subs: SubmissionsHolder,
    onNew: () -> Unit,
    onOpen: (String) -> Unit,
    onNavigate: (String) -> Unit
) {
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
            ScreenHeader("TEACHER WORKSPACE", "Assignments") {
                AddPill("+ New") { onNew() }
            }
            SectionHeader("Posted by you", "${assignments.list.size}")

            assignments.error?.let {
                Text(it, color = MaterialTheme.colorScheme.error, fontSize = 13.sp)
                Spacer(Modifier.height(12.dp))
            }

            if (assignments.loading) {
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.CenterHorizontally),
                    color = AppBlue
                )
            } else if (assignments.list.isEmpty() && assignments.error == null) {
                EmptyCard(
                    "No assignments yet",
                    "Tap + New to set your first task with a due date."
                )
            }

            assignments.list.sortedByDescending { it.createdAt }.forEach { a ->
                val count = subs.list.count { it.assignmentId == a.id }
                val closed = a.dueAt < System.currentTimeMillis()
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
                            if (closed) Chip("Closed", AlertRedBg, AlertRed)
                            else Chip(timeLeftText(a.dueAt), SoftBg, BodyText)
                        }
                        Spacer(Modifier.height(10.dp))
                        Text(
                            a.title, fontSize = 17.sp,
                            fontWeight = FontWeight.Bold, color = DarkText
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "Due " + formatDateTime(a.dueAt),
                            fontSize = 12.sp, color = MutedText
                        )
                        Spacer(Modifier.height(12.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            InfoPill("$count submitted")
                            Spacer(Modifier.weight(1f))
                            Text("View ›", fontSize = 12.sp, color = AppBlue)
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
private fun AssignmentDetailView(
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
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = AppLightBlue,
                    modifier = Modifier.weight(1f).fillMaxHeight()
                ) {
                    Column(Modifier.padding(14.dp)) {
                        Text(
                            "SUBMITTED", fontSize = 10.sp,
                            letterSpacing = 0.8.sp, color = AppBlue
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            "${submissions.size}", fontSize = 34.sp,
                            fontWeight = FontWeight.SemiBold, color = AppBlue
                        )
                        Text(
                            if (submissions.size == 1) "student" else "students",
                            fontSize = 13.sp, color = BodyText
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
                SectionHeader("Attachment")
                Surface(
                    onClick = { openPdfExternally(context, a.fileUrl) { msg -> status = msg } },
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
                                a.fileName, fontSize = 14.sp, color = DarkText,
                                maxLines = 1, overflow = TextOverflow.Ellipsis
                            )
                            Text("Tap to open", fontSize = 12.sp, color = MutedText)
                        }
                        Text("Open", fontSize = 13.sp, color = AppBlue)
                    }
                }
            }

            Spacer(Modifier.height(20.dp))
            SectionHeader("Submissions", "${submissions.size}")

            if (submissions.isEmpty()) {
                EmptyCard(
                    "No submissions yet",
                    "When students upload their work, it will show up here."
                )
            }

            submissions.sortedByDescending { it.submittedAt }.forEach { s ->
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
                        InitialsAvatar(s.studentName)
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
                        AddPill("Open") {
                            openPdfExternally(context, s.fileUrl) { msg -> status = msg }
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
            }

            status?.let {
                Spacer(Modifier.height(10.dp))
                Text(it, fontSize = 13.sp, color = AlertRed)
            }

            Spacer(Modifier.height(28.dp))
            OutlinedButton(
                onClick = { confirmDelete = true },
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, AlertRed),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = AlertRed),
                modifier = Modifier.fillMaxWidth().height(50.dp)
            ) { Text("Delete assignment") }
            Spacer(Modifier.height(24.dp))
        }
    }
}

private fun defaultDueMillis(): Long {
    val c = Calendar.getInstance()
    c.add(Calendar.DAY_OF_YEAR, 1)
    c.set(Calendar.HOUR_OF_DAY, 23)
    c.set(Calendar.MINUTE, 59)
    c.set(Calendar.SECOND, 0)
    c.set(Calendar.MILLISECOND, 0)
    return c.timeInMillis
}

@Composable
private fun AssignmentCreateForm(
    teacherName: String,
    onNavigate: (String) -> Unit,
    onDone: () -> Unit
) {
    val context = LocalContext.current
    val subjects = rememberSubjects()
    var title by remember { mutableStateOf("") }
    var instructions by remember { mutableStateOf("") }
    var chosen by remember { mutableStateOf<FsSubject?>(null) }
    var menuOpen by remember { mutableStateOf(false) }
    var dueMillis by remember { mutableStateOf(defaultDueMillis()) }
    var attachName by remember { mutableStateOf("") }
    var attachUrl by remember { mutableStateOf("") }
    var attaching by remember { mutableStateOf(false) }
    var saving by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf<String?>(null) }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            attaching = true
            status = null
            uploadPdf(context, uri) { file, err ->
                attaching = false
                if (file != null) {
                    attachName = file.fileName
                    attachUrl = file.fileUrl
                } else {
                    status = err ?: "Upload failed."
                }
            }
        }
    }

    fun pickDate() {
        val c = Calendar.getInstance().apply { timeInMillis = dueMillis }
        android.app.DatePickerDialog(
            context,
            { _, y, m, d ->
                val n = Calendar.getInstance().apply {
                    timeInMillis = dueMillis
                    set(Calendar.YEAR, y)
                    set(Calendar.MONTH, m)
                    set(Calendar.DAY_OF_MONTH, d)
                }
                dueMillis = n.timeInMillis
            },
            c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    fun pickTime() {
        val c = Calendar.getInstance().apply { timeInMillis = dueMillis }
        android.app.TimePickerDialog(
            context,
            { _, h, min ->
                val n = Calendar.getInstance().apply {
                    timeInMillis = dueMillis
                    set(Calendar.HOUR_OF_DAY, h)
                    set(Calendar.MINUTE, min)
                    set(Calendar.SECOND, 0)
                    set(Calendar.MILLISECOND, 0)
                }
                dueMillis = n.timeInMillis
            },
            c.get(Calendar.HOUR_OF_DAY), c.get(Calendar.MINUTE), false
        ).show()
    }

    fun publish() {
        val subject = chosen
        if (title.isBlank()) {
            status = "Enter a title."
        } else if (subject == null) {
            status = "Choose a subject."
        } else if (dueMillis <= System.currentTimeMillis()) {
            status = "Pick a due date and time in the future."
        } else {
            saving = true
            status = null
            FirebaseFirestore.getInstance().collection("assignments")
                .add(
                    hashMapOf<String, Any>(
                        "title" to title.trim(),
                        "instructions" to instructions.trim(),
                        "subjectId" to subject.id,
                        "subjectName" to subject.name,
                        "dueAt" to Timestamp(Date(dueMillis)),
                        "fileName" to attachName,
                        "fileUrl" to attachUrl,
                        "createdBy" to (FirebaseAuth.getInstance().currentUser?.uid ?: ""),
                        "createdByName" to teacherName,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
                .addOnSuccessListener { ref ->
                    saving = false
                    sendPush("assignment", ref.id) { _, _ -> }
                    onDone()
                }
                .addOnFailureListener {
                    saving = false
                    status = "Could not publish. Check your internet."
                }
        }
    }

    Scaffold(
        containerColor = Color.White,
        bottomBar = { TeacherBottomBar("Assignments", onNavigate) }
    ) { padding ->
        Column(
            Modifier
                .padding(padding)
                .fillMaxSize()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Spacer(Modifier.height(4.dp))
            BackPill("Assignments", onDone)
            Text("New assignment", fontSize = 30.sp, color = DarkText)

            OutlinedTextField(
                value = title, onValueChange = { title = it },
                label = { Text("Title") }, singleLine = true,
                shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()
            )

            Box {
                OutlinedButton(
                    onClick = { menuOpen = true },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().height(56.dp)
                ) {
                    Text(
                        chosen?.name ?: "Choose subject",
                        modifier = Modifier.weight(1f),
                        textAlign = TextAlign.Start
                    )
                    Text("▾")
                }
                DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                    subjects.list.forEach { s ->
                        DropdownMenuItem(
                            text = { Text(s.name) },
                            onClick = {
                                chosen = s
                                menuOpen = false
                            }
                        )
                    }
                }
            }
            if (subjects.list.isEmpty() && !subjects.loading) {
                Text(
                    "No subjects yet. Add one in the Materials tab first.",
                    fontSize = 12.sp, color = MutedText
                )
            }

            OutlinedTextField(
                value = instructions, onValueChange = { instructions = it },
                label = { Text("Instructions") }, minLines = 3,
                shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()
            )

            Text("Due date and time", fontSize = 13.sp, color = MutedText)
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedButton(
                    onClick = { pickDate() },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f).height(52.dp)
                ) {
                    Text(
                        SimpleDateFormat("d MMM yyyy", Locale.getDefault())
                            .format(Date(dueMillis))
                    )
                }
                OutlinedButton(
                    onClick = { pickTime() },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f).height(52.dp)
                ) {
                    Text(
                        SimpleDateFormat("h:mm a", Locale.getDefault())
                            .format(Date(dueMillis))
                    )
                }
            }

            OutlinedButton(
                onClick = { picker.launch(arrayOf("application/pdf")) },
                enabled = !attaching,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().height(52.dp)
            ) {
                if (attaching) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp), color = AppBlue, strokeWidth = 2.dp
                    )
                    Spacer(Modifier.width(8.dp))
                    Text("Uploading…")
                } else {
                    Text(
                        if (attachName.isBlank()) "Attach PDF (optional)"
                        else "Attached: $attachName (tap to change)",
                        maxLines = 1, overflow = TextOverflow.Ellipsis
                    )
                }
            }

            status?.let {
                Text(it, fontSize = 13.sp, color = MaterialTheme.colorScheme.error)
            }

            Button(
                onClick = { publish() },
                enabled = !saving && !attaching,
                colors = ButtonDefaults.buttonColors(containerColor = AppBlue),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().height(52.dp)
            ) {
                if (saving) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(22.dp), color = Color.White, strokeWidth = 2.dp
                    )
                } else {
                    Text("Post assignment", fontSize = 15.sp)
                }
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}