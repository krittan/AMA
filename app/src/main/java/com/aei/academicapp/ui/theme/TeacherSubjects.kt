package com.aei.academicapp.ui.theme

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore

@Composable
fun TeacherSubjectsScreen(onNavigate: (String) -> Unit, onOpen: (FsSubject) -> Unit) {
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
            ScreenHeader("TEACHER WORKSPACE", "Subjects")
            Text(
                "Tap a subject to manage its chapters and notes.",
                fontSize = 13.sp, color = MutedText
            )
            Spacer(Modifier.height(16.dp))
            SectionHeader("Your subjects", "${subjects.list.size}")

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
                EmptyCard("No subjects yet", "Add your first subject using the form below.")
            }

            subjects.list.forEach { s ->
                Surface(
                    onClick = { onOpen(s) },
                    shape = RoundedCornerShape(18.dp),
                    color = Color.White,
                    border = BorderStroke(1.dp, BorderGray),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        Modifier.padding(start = 14.dp, top = 10.dp, bottom = 10.dp, end = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            Modifier.size(46.dp).background(AppLightBlue, RoundedCornerShape(14.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                s.name.take(1).uppercase(), fontSize = 18.sp,
                                fontWeight = FontWeight.Bold, color = AppBlue
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                s.name, fontSize = 16.sp,
                                fontWeight = FontWeight.Medium, color = DarkText
                            )
                            Spacer(Modifier.height(4.dp))
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                InfoPill(s.code)
                                Text("Manage chapters ›", fontSize = 12.sp, color = AppBlue)
                            }
                        }
                        IconButton(onClick = { toDelete = s }) {
                            Icon(
                                Icons.Filled.Delete,
                                contentDescription = "Delete subject",
                                tint = MutedText
                            )
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))
            }

            Spacer(Modifier.height(16.dp))
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = SoftBg,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(16.dp)) {
                    Text(
                        "Add a subject", fontSize = 16.sp,
                        fontWeight = FontWeight.Bold, color = DarkText
                    )
                    Spacer(Modifier.height(12.dp))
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
                            it, fontSize = 13.sp,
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
                }
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}