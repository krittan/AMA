package com.aei.academicapp.ui.theme

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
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
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore

data class FsSubject(val id: String, val name: String, val code: String)

class SubjectsHolder {
    var list by mutableStateOf<List<FsSubject>>(emptyList())
    var loading by mutableStateOf(true)
    var error by mutableStateOf<String?>(null)
}

@Composable
fun rememberSubjects(): SubjectsHolder {
    val holder = remember { SubjectsHolder() }
    DisposableEffect(Unit) {
        val registration = FirebaseFirestore.getInstance()
            .collection("subjects")
            .orderBy("name")
            .addSnapshotListener { snap, e ->
                holder.loading = false
                if (e != null) {
                    holder.error = "Could not load subjects. Check your internet."
                    return@addSnapshotListener
                }
                holder.error = null
                holder.list = snap?.documents?.map { d ->
                    FsSubject(d.id, d.getString("name") ?: "", d.getString("code") ?: "")
                } ?: emptyList()
            }
        onDispose { registration.remove() }
    }
    return holder
}

@Composable
fun FsSubjectCard(
    s: FsSubject,
    onClick: (() -> Unit)? = null,
    trailing: @Composable (() -> Unit)? = null
) {
    val clickModifier =
        if (onClick != null) Modifier.clip(RoundedCornerShape(16.dp)).clickable { onClick() }
        else Modifier
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = Color.White,
        border = BorderStroke(1.dp, BorderGray),
        modifier = Modifier.fillMaxWidth().then(clickModifier)
    ) {
        Row(
            Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                Modifier
                    .size(40.dp)
                    .background(AppLightBlue, RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    s.name.take(1).uppercase(),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = AppBlue
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(s.name, fontSize = 15.sp, fontWeight = FontWeight.Medium, color = DarkText)
                Text(s.code, fontSize = 12.sp, color = MutedText)
            }
            trailing?.invoke()
        }
    }
}

@Composable
fun SubjectsListScreen(onNavigate: (String) -> Unit, onOpen: (FsSubject) -> Unit) {
    val subjects = rememberSubjects()

    Scaffold(
        containerColor = Color.White,
        bottomBar = { AppBottomBar("Materials", onNavigate) }
    ) { padding ->
        Column(
            Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
        ) {
            Spacer(Modifier.height(12.dp))
            Text("STUDY MATERIALS", fontSize = 11.sp, color = MutedText)
            Text("Your subjects", fontSize = 30.sp, color = DarkText)
            Spacer(Modifier.height(16.dp))

            subjects.error?.let {
                Text(it, color = MaterialTheme.colorScheme.error, fontSize = 13.sp)
                Spacer(Modifier.height(12.dp))
            }

            if (subjects.loading) {
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.CenterHorizontally),
                    color = AppBlue
                )
            } else if (subjects.list.isEmpty() && subjects.error == null) {
                Text(
                    "No subjects yet. Your teachers will add them here.",
                    fontSize = 13.sp,
                    color = MutedText,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp)
                )
            }

            subjects.list.forEach { s ->
                FsSubjectCard(s, onClick = { onOpen(s) })
                Spacer(Modifier.height(12.dp))
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
fun ManageSubjectsScreen(onNavigate: (String) -> Unit, onOpen: (FsSubject) -> Unit) {
    val subjects = rememberSubjects()
    var name by remember { mutableStateOf("") }
    var code by remember { mutableStateOf("") }
    var saving by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf<String?>(null) }
    var statusIsError by remember { mutableStateOf(false) }
    var toDelete by remember { mutableStateOf<FsSubject?>(null) }

    fun addSubject() {
        val n = name.trim()
        val c = code.trim().uppercase()
        if (n.isBlank() || c.isBlank()) {
            status = "Enter a subject name and a code."
            statusIsError = true
            return
        }
        if (subjects.list.any { it.code.equals(c, ignoreCase = true) }) {
            status = "A subject with this code already exists."
            statusIsError = true
            return
        }
        saving = true
        status = null
        FirebaseFirestore.getInstance().collection("subjects")
            .add(
                hashMapOf<String, Any>(
                    "name" to n,
                    "code" to c,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            .addOnSuccessListener {
                saving = false
                statusIsError = false
                status = "Subject added."
                name = ""
                code = ""
            }
            .addOnFailureListener {
                saving = false
                statusIsError = true
                status = "Could not add the subject. Check your internet."
            }
    }

    toDelete?.let { s ->
        AlertDialog(
            onDismissRequest = { toDelete = null },
            title = { Text("Delete subject?") },
            text = { Text("${s.name} will be removed from every student's list.") },
            confirmButton = {
                TextButton(onClick = {
                    FirebaseFirestore.getInstance().collection("subjects")
                        .document(s.id).delete()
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
        bottomBar = { TeacherBottomBar("Materials", onNavigate) }
    ) { padding ->
        Column(
            Modifier
                .padding(padding)
                .fillMaxSize()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
        ) {
            Spacer(Modifier.height(12.dp))
            Text("TEACHER WORKSPACE", fontSize = 11.sp, color = MutedText)
            Text("Manage subjects", fontSize = 30.sp, color = DarkText)
            Text("Tap a subject to manage its chapters.", fontSize = 12.sp, color = MutedText)
            Spacer(Modifier.height(16.dp))

            subjects.error?.let {
                Text(it, color = MaterialTheme.colorScheme.error, fontSize = 13.sp)
                Spacer(Modifier.height(12.dp))
            }

            if (subjects.loading) {
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.CenterHorizontally),
                    color = AppBlue
                )
            }

            subjects.list.forEach { s ->
                FsSubjectCard(s, onClick = { onOpen(s) }) {
                    IconButton(onClick = { toDelete = s }) {
                        Icon(Icons.Filled.Delete, contentDescription = "Delete", tint = MutedText)
                    }
                }
                Spacer(Modifier.height(10.dp))
            }

            Spacer(Modifier.height(12.dp))
            Text("Add subject", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = DarkText)
            Spacer(Modifier.height(8.dp))

            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Subject name") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(10.dp))
            OutlinedTextField(
                value = code,
                onValueChange = { code = it },
                label = { Text("Subject code (e.g. CS 101)") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )

            status?.let {
                Spacer(Modifier.height(8.dp))
                Text(
                    it,
                    fontSize = 13.sp,
                    color = if (statusIsError) MaterialTheme.colorScheme.error else AppBlue
                )
            }

            Spacer(Modifier.height(12.dp))
            Button(
                onClick = { addSubject() },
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
                    Text("Add subject", fontSize = 15.sp)
                }
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}