package com.aei.academicapp.ui.theme

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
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
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore

data class FsChapter(val id: String, val title: String, val order: Long)

data class FsMaterial(
    val id: String,
    val chapterId: String,
    val fileName: String,
    val fileUrl: String,
    val sizeBytes: Long,
    val createdAt: Long
)

private fun sizeText(b: Long): String =
    if (b >= 1024L * 1024L) "%.1f MB".format(b / 1048576.0)
    else "${maxOf(1L, b / 1024L)} KB"

private fun openFile(context: Context, url: String) {
    try {
        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
    } catch (e: Exception) {
        // no app can open the link
    }
}

@Composable
fun ChaptersScreen(
    subject: FsSubject,
    isTeacher: Boolean,
    onBack: () -> Unit,
    onNavigate: (String) -> Unit
) {
    val context = LocalContext.current
    var chapters by remember { mutableStateOf<List<FsChapter>>(emptyList()) }
    var materials by remember { mutableStateOf<List<FsMaterial>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    var title by remember { mutableStateOf("") }
    var saving by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf<String?>(null) }
    var statusIsError by remember { mutableStateOf(false) }
    var chapterToDelete by remember { mutableStateOf<FsChapter?>(null) }
    var materialToDelete by remember { mutableStateOf<FsMaterial?>(null) }
    var pendingChapter by remember { mutableStateOf<FsChapter?>(null) }
    var uploadingChapterId by remember { mutableStateOf<String?>(null) }

    DisposableEffect(subject.id) {
        val db = FirebaseFirestore.getInstance()
        val r1 = db.collection("chapters")
            .whereEqualTo("subjectId", subject.id)
            .addSnapshotListener { snap, e ->
                loading = false
                if (e != null) {
                    error = "Could not load chapters. Check your internet."
                    return@addSnapshotListener
                }
                error = null
                chapters = (snap?.documents?.map { d ->
                    FsChapter(d.id, d.getString("title") ?: "", d.getLong("order") ?: 0L)
                } ?: emptyList()).sortedBy { it.order }
            }
        val r2 = db.collection("materials")
            .whereEqualTo("subjectId", subject.id)
            .addSnapshotListener { snap, e ->
                if (e != null) return@addSnapshotListener
                materials = (snap?.documents?.map { d ->
                    FsMaterial(
                        id = d.id,
                        chapterId = d.getString("chapterId") ?: "",
                        fileName = d.getString("fileName") ?: "",
                        fileUrl = d.getString("fileUrl") ?: "",
                        sizeBytes = d.getLong("sizeBytes") ?: 0L,
                        createdAt = d.getTimestamp("createdAt")?.toDate()?.time ?: 0L
                    )
                } ?: emptyList()).sortedBy { it.createdAt }
            }
        onDispose {
            r1.remove()
            r2.remove()
        }
    }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        val ch = pendingChapter
        pendingChapter = null
        if (uri != null && ch != null) {
            uploadingChapterId = ch.id
            status = null
            uploadPdf(context, uri) { file, err ->
                if (file == null) {
                    uploadingChapterId = null
                    statusIsError = true
                    status = err ?: "Upload failed."
                } else {
                    FirebaseFirestore.getInstance().collection("materials")
                        .add(
                            hashMapOf<String, Any>(
                                "subjectId" to subject.id,
                                "chapterId" to ch.id,
                                "fileName" to file.fileName,
                                "fileUrl" to file.fileUrl,
                                "sizeBytes" to file.sizeBytes,
                                "uploadedBy" to (FirebaseAuth.getInstance().currentUser?.uid ?: ""),
                                "createdAt" to FieldValue.serverTimestamp()
                            )
                        )
                        .addOnSuccessListener { ref ->
                            uploadingChapterId = null
                            statusIsError = false
                            status = "Uploaded ${file.fileName}."
                            sendPush("material", ref.id) { ok, err ->
                                if (ok) {
                                    statusIsError = false
                                    status = "Uploaded ${file.fileName}. Students notified."
                                } else {
                                    statusIsError = true
                                    status = "Uploaded, but the push failed: $err"
                                }
                            }
                        }
                        .addOnFailureListener {
                            uploadingChapterId = null
                            statusIsError = true
                            status = "The file uploaded but could not be saved. Try again."
                        }
                }
            }
        }
    }

    fun addChapter() {
        val t = title.trim()
        if (t.isBlank()) {
            status = "Enter a chapter title."
            statusIsError = true
            return
        }
        saving = true
        status = null
        val nextOrder = (chapters.maxOfOrNull { it.order } ?: 0L) + 1L
        FirebaseFirestore.getInstance().collection("chapters")
            .add(
                hashMapOf<String, Any>(
                    "subjectId" to subject.id,
                    "title" to t,
                    "order" to nextOrder,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            .addOnSuccessListener {
                saving = false
                statusIsError = false
                status = "Chapter added."
                title = ""
            }
            .addOnFailureListener {
                saving = false
                statusIsError = true
                status = "Could not add the chapter. Check your internet."
            }
    }

    chapterToDelete?.let { c ->
        AlertDialog(
            onDismissRequest = { chapterToDelete = null },
            title = { Text("Delete chapter?") },
            text = { Text("\"${c.title}\" and its notes will be removed for everyone.") },
            confirmButton = {
                TextButton(onClick = {
                    val db = FirebaseFirestore.getInstance()
                    materials.filter { it.chapterId == c.id }.forEach {
                        db.collection("materials").document(it.id).delete()
                    }
                    db.collection("chapters").document(c.id).delete()
                    chapterToDelete = null
                }) { Text("Delete") }
            },
            dismissButton = {
                TextButton(onClick = { chapterToDelete = null }) { Text("Cancel") }
            }
        )
    }

    materialToDelete?.let { m ->
        AlertDialog(
            onDismissRequest = { materialToDelete = null },
            title = { Text("Remove this file?") },
            text = { Text("\"${m.fileName}\" will disappear from the chapter.") },
            confirmButton = {
                TextButton(onClick = {
                    FirebaseFirestore.getInstance().collection("materials")
                        .document(m.id).delete()
                    materialToDelete = null
                }) { Text("Remove") }
            },
            dismissButton = {
                TextButton(onClick = { materialToDelete = null }) { Text("Cancel") }
            }
        )
    }
    Scaffold(
        containerColor = Color.White,
        bottomBar = {
            if (isTeacher) TeacherBottomBar("Materials", onNavigate)
            else AppBottomBar("Materials", onNavigate)
        }
    ) { padding ->
        Column(
            Modifier
                .padding(padding)
                .fillMaxSize()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
        ) {
            Spacer(Modifier.height(8.dp))
            Row(
                Modifier.clickable { onBack() }.padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = DarkText
                )
                Spacer(Modifier.width(6.dp))
                Text("Subjects", fontSize = 14.sp, color = DarkText)
            }

            Text(subject.name, fontSize = 28.sp, color = DarkText)
            Text(subject.code, fontSize = 12.sp, color = MutedText)
            Spacer(Modifier.height(16.dp))
            Text("Chapters", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = DarkText)

            status?.let {
                Spacer(Modifier.height(6.dp))
                Text(
                    it, fontSize = 13.sp,
                    color = if (statusIsError) MaterialTheme.colorScheme.error else AppBlue
                )
            }
            Spacer(Modifier.height(10.dp))

            error?.let {
                Text(it, color = MaterialTheme.colorScheme.error, fontSize = 13.sp)
                Spacer(Modifier.height(10.dp))
            }

            if (loading) {
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.CenterHorizontally),
                    color = AppBlue
                )
            } else if (chapters.isEmpty() && error == null) {
                Text(
                    if (isTeacher) "No chapters yet. Add the first one below."
                    else "No chapters yet. Your teacher will add them here.",
                    fontSize = 13.sp,
                    color = MutedText,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp)
                )
            }

            chapters.forEachIndexed { index, c ->
                val files = materials.filter { it.chapterId == c.id }
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color.White,
                    border = BorderStroke(1.dp, BorderGray),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                Modifier
                                    .size(36.dp)
                                    .background(AppLightBlue, RoundedCornerShape(10.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    "%02d".format(index + 1),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = AppBlue
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(
                                    c.title, fontSize = 15.sp,
                                    fontWeight = FontWeight.Medium, color = DarkText
                                )
                                Text(
                                    if (files.isEmpty()) "No notes yet"
                                    else "${files.size} file" + if (files.size > 1) "s" else "",
                                    fontSize = 12.sp, color = MutedText
                                )
                            }
                            if (isTeacher) {
                                IconButton(onClick = { chapterToDelete = c }) {
                                    Icon(
                                        Icons.Filled.Delete,
                                        contentDescription = "Delete chapter",
                                        tint = MutedText
                                    )
                                }
                            }
                        }

                        files.forEach { m ->
                            Spacer(Modifier.height(10.dp))
                            Row(
                                Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(SoftBg)
                                    .clickable { openPdfExternally(context, m.fileUrl) { msg -> statusIsError = true; status = msg } }
                                    .padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    Modifier
                                        .size(36.dp)
                                        .background(AppLightBlue, RoundedCornerShape(8.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        "PDF", fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold, color = AppBlue
                                    )
                                }
                                Spacer(Modifier.width(12.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(
                                        m.fileName, fontSize = 14.sp, color = DarkText,
                                        maxLines = 1, overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        "PDF · ${sizeText(m.sizeBytes)}",
                                        fontSize = 12.sp, color = MutedText
                                    )
                                }
                                if (isTeacher) {
                                    IconButton(onClick = { materialToDelete = m }) {
                                        Icon(
                                            Icons.Filled.Delete,
                                            contentDescription = "Remove file",
                                            tint = MutedText
                                        )
                                    }
                                }
                            }
                        }

                        if (isTeacher) {
                            Spacer(Modifier.height(10.dp))
                            OutlinedButton(
                                onClick = {
                                    pendingChapter = c
                                    picker.launch(arrayOf("application/pdf"))
                                },
                                enabled = uploadingChapterId == null,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                if (uploadingChapterId == c.id) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(18.dp),
                                        color = AppBlue,
                                        strokeWidth = 2.dp
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Text("Uploading…")
                                } else {
                                    Text("Upload PDF")
                                }
                            }
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))
            }

            if (isTeacher) {
                Spacer(Modifier.height(12.dp))
                Text("Add chapter", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = DarkText)
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Chapter title") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(12.dp))
                Button(
                    onClick = { addChapter() },
                    enabled = !saving,
                    colors = ButtonDefaults.buttonColors(containerColor = AppBlue),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().height(52.dp)
                ) {
                    if (saving) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(22.dp),
                            color = Color.White,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text("Add chapter", fontSize = 15.sp)
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}