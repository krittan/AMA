package com.aei.academicapp.ui.theme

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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore

data class FsChapter(val id: String, val title: String, val order: Long)

@Composable
fun ChaptersScreen(
    subject: FsSubject,
    isTeacher: Boolean,
    onBack: () -> Unit,
    onNavigate: (String) -> Unit
) {
    var chapters by remember { mutableStateOf<List<FsChapter>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    var title by remember { mutableStateOf("") }
    var saving by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf<String?>(null) }
    var statusIsError by remember { mutableStateOf(false) }
    var toDelete by remember { mutableStateOf<FsChapter?>(null) }

    DisposableEffect(subject.id) {
        val registration = FirebaseFirestore.getInstance()
            .collection("chapters")
            .whereEqualTo("subjectId", subject.id)
            .addSnapshotListener { snap, e ->
                loading = false
                if (e != null) {
                    error = "Could not load chapters. Check your internet."
                    return@addSnapshotListener
                }
                error = null
                chapters = (snap?.documents?.map { d ->
                    FsChapter(
                        d.id,
                        d.getString("title") ?: "",
                        d.getLong("order") ?: 0L
                    )
                } ?: emptyList()).sortedBy { it.order }
            }
        onDispose { registration.remove() }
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

    toDelete?.let { c ->
        AlertDialog(
            onDismissRequest = { toDelete = null },
            title = { Text("Delete chapter?") },
            text = { Text("\"${c.title}\" will be removed for everyone.") },
            confirmButton = {
                TextButton(onClick = {
                    FirebaseFirestore.getInstance().collection("chapters")
                        .document(c.id).delete()
                    toDelete = null
                }) { Text("Delete") }
            },
            dismissButton = {
                TextButton(onClick = { toDelete = null }) { Text("Cancel") }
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
                Surface(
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
                            Text("Notes coming soon", fontSize = 12.sp, color = MutedText)
                        }
                        if (isTeacher) {
                            IconButton(onClick = { toDelete = c }) {
                                Icon(
                                    Icons.Filled.Delete,
                                    contentDescription = "Delete",
                                    tint = MutedText
                                )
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
                status?.let {
                    Spacer(Modifier.height(8.dp))
                    Text(
                        it, fontSize = 13.sp,
                        color = if (statusIsError) MaterialTheme.colorScheme.error else AppBlue
                    )
                }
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