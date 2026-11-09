package com.aei.academicapp.ui.theme

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class OwnNotice(
    val id: String,
    val subject: String,
    val title: String,
    val date: String,
    val time: String,
    val room: String,
    val createdAt: Long
)

@Composable
fun TeacherNoticesTab(teacherName: String, onNavigate: (String) -> Unit) {
    var creating by remember { mutableStateOf(false) }
    BackHandler(enabled = creating) { creating = false }

    if (creating) {
        CreateNoticeScreen(teacherName, onNavigate, onPublished = { creating = false })
    } else {
        TeacherNoticeList(onNavigate, onNew = { creating = true })
    }
}

@Composable
private fun TeacherNoticeList(onNavigate: (String) -> Unit, onNew: () -> Unit) {
    var notices by remember { mutableStateOf<List<OwnNotice>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    var toDelete by remember { mutableStateOf<OwnNotice?>(null) }
    val uid = FirebaseAuth.getInstance().currentUser?.uid

    DisposableEffect(uid) {
        if (uid == null) {
            loading = false
            return@DisposableEffect onDispose { }
        }
        val registration = FirebaseFirestore.getInstance()
            .collection("notices")
            .whereEqualTo("createdBy", uid)
            .addSnapshotListener { snap, e ->
                loading = false
                if (e != null) {
                    error = "Could not load your notices. Check your internet."
                    return@addSnapshotListener
                }
                error = null
                notices = (snap?.documents?.map { d ->
                    OwnNotice(
                        id = d.id,
                        subject = d.getString("subject") ?: "",
                        title = d.getString("title") ?: "",
                        date = d.getString("date") ?: "",
                        time = d.getString("time") ?: "",
                        room = d.getString("room") ?: "",
                        createdAt = d.getTimestamp(
                            "createdAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        )?.toDate()?.time ?: 0L
                    )
                } ?: emptyList()).sortedByDescending { it.createdAt }
            }
        onDispose { registration.remove() }
    }

    toDelete?.let { n ->
        AlertDialog(
            onDismissRequest = { toDelete = null },
            title = { Text("Delete notice?") },
            text = { Text("\"${n.title}\" will be removed from every student's list.") },
            confirmButton = {
                TextButton(onClick = {
                    FirebaseFirestore.getInstance().collection("notices")
                        .document(n.id).delete()
                    toDelete = null
                }) { Text("Delete") }
            },
            dismissButton = {
                TextButton(onClick = { toDelete = null }) { Text("Cancel") }
            }
        )
    }

    val fmt = remember { SimpleDateFormat("d MMM, h:mm a", Locale.getDefault()) }

    Scaffold(
        containerColor = Color.White,
        bottomBar = { TeacherBottomBar("Notices", onNavigate) }
    ) { padding ->
        Column(
            Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
        ) {
            Spacer(Modifier.height(12.dp))
            Text("TEACHER WORKSPACE", fontSize = 11.sp, color = MutedText)
            Text("Notices", fontSize = 30.sp, color = DarkText)
            Spacer(Modifier.height(12.dp))

            Button(
                onClick = onNew,
                colors = ButtonDefaults.buttonColors(containerColor = AppBlue),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().height(52.dp)
            ) { Text("+ New notice", fontSize = 15.sp) }

            Spacer(Modifier.height(20.dp))
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Posted by you", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = DarkText)
                Text("${notices.size} notices", fontSize = 12.sp, color = MutedText)
            }
            Spacer(Modifier.height(12.dp))

            error?.let {
                Text(it, color = MaterialTheme.colorScheme.error, fontSize = 13.sp)
                Spacer(Modifier.height(12.dp))
            }

            if (loading) {
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.CenterHorizontally),
                    color = AppBlue
                )
            } else if (notices.isEmpty() && error == null) {
                Text(
                    "You haven't posted any notices yet.",
                    fontSize = 13.sp,
                    color = MutedText,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp)
                )
            }

            notices.forEach { n ->
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color.White,
                    border = BorderStroke(1.dp, BorderGray),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        Modifier.padding(start = 16.dp, top = 12.dp, bottom = 12.dp, end = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(n.subject, fontSize = 12.sp, color = AppBlue)
                            Spacer(Modifier.height(4.dp))
                            Text(
                                n.title, fontSize = 16.sp,
                                fontWeight = FontWeight.Bold, color = DarkText
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                buildString {
                                    append(n.date)
                                    if (n.time.isNotBlank()) append(" · ${n.time}")
                                    if (n.room.isNotBlank()) append(" · Room ${n.room}")
                                },
                                fontSize = 11.sp, color = MutedText
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                "Posted " + fmt.format(Date(n.createdAt)),
                                fontSize = 11.sp, color = MutedText
                            )
                        }
                        IconButton(onClick = { toDelete = n }) {
                            Icon(
                                Icons.Filled.Delete,
                                contentDescription = "Delete notice",
                                tint = MutedText
                            )
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}