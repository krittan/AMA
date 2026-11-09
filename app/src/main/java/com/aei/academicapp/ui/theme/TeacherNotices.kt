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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore

data class OwnNotice(
    val id: String,
    val subject: String,
    val title: String,
    val message: String,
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
                        message = d.getString("message") ?: "",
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
            ScreenHeader("TEACHER WORKSPACE", "Notices") {
                AddPill("+ New") { onNew() }
            }
            SectionHeader("Posted by you", "${notices.size}")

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
                EmptyCard(
                    "No notices yet",
                    "Tap + New to post your first notice to students."
                )
            }

            notices.forEach { n ->
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = Color.White,
                    border = BorderStroke(1.dp, BorderGray),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        Modifier.padding(start = 16.dp, top = 8.dp, end = 4.dp, bottom = 16.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (n.subject.isNotBlank()) Chip(n.subject, AppLightBlue, AppBlue)
                            Spacer(Modifier.weight(1f))
                            Text(timeAgo(n.createdAt), fontSize = 11.sp, color = MutedText)
                            IconButton(onClick = { toDelete = n }) {
                                Icon(
                                    Icons.Filled.Delete,
                                    contentDescription = "Delete notice",
                                    tint = MutedText
                                )
                            }
                        }
                        Column(Modifier.padding(end = 12.dp)) {
                            Text(
                                n.title, fontSize = 17.sp,
                                fontWeight = FontWeight.Bold, color = DarkText
                            )
                            if (n.message.isNotBlank()) {
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    n.message, fontSize = 13.sp, lineHeight = 18.sp,
                                    color = BodyText, maxLines = 2
                                )
                            }
                            Spacer(Modifier.height(10.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                if (n.date.isNotBlank()) InfoPill(n.date)
                                if (n.time.isNotBlank()) InfoPill(n.time)
                                if (n.room.isNotBlank()) InfoPill("Room ${n.room}")
                            }
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}