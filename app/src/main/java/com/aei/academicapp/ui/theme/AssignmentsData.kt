package com.aei.academicapp.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class FsAssignment(
    val id: String,
    val title: String,
    val instructions: String,
    val subjectName: String,
    val dueAt: Long,
    val fileName: String,
    val fileUrl: String,
    val createdAt: Long
)

data class FsSubmission(
    val id: String,
    val assignmentId: String,
    val studentId: String,
    val studentName: String,
    val fileName: String,
    val fileUrl: String,
    val submittedAt: Long
)

class AssignmentsHolder {
    var list by mutableStateOf<List<FsAssignment>>(emptyList())
    var loading by mutableStateOf(true)
    var error by mutableStateOf<String?>(null)
}

class SubmissionsHolder {
    var list by mutableStateOf<List<FsSubmission>>(emptyList())
    var loading by mutableStateOf(true)
    var error by mutableStateOf<String?>(null)
}

private fun millisOf(d: DocumentSnapshot, field: String): Long =
    d.getTimestamp(field, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
        ?.toDate()?.time ?: 0L

@Composable
fun rememberAssignments(createdBy: String? = null): AssignmentsHolder {
    val holder = remember(createdBy) { AssignmentsHolder() }
    DisposableEffect(createdBy) {
        val base = FirebaseFirestore.getInstance().collection("assignments")
        val query: Query =
            if (createdBy != null) base.whereEqualTo("createdBy", createdBy) else base
        val registration = query.addSnapshotListener { snap, e ->
            holder.loading = false
            if (e != null) {
                holder.error = "Could not load assignments. Check your internet."
                return@addSnapshotListener
            }
            holder.error = null
            holder.list = (snap?.documents?.map { d ->
                FsAssignment(
                    id = d.id,
                    title = d.getString("title") ?: "",
                    instructions = d.getString("instructions") ?: "",
                    subjectName = d.getString("subjectName") ?: "",
                    dueAt = millisOf(d, "dueAt"),
                    fileName = d.getString("fileName") ?: "",
                    fileUrl = d.getString("fileUrl") ?: "",
                    createdAt = millisOf(d, "createdAt")
                )
            } ?: emptyList()).sortedBy { it.dueAt }
        }
        onDispose { registration.remove() }
    }
    return holder
}

// studentId = null loads every submission (teachers only); a uid loads that student's own
@Composable
fun rememberSubmissions(studentId: String?): SubmissionsHolder {
    val holder = remember(studentId) { SubmissionsHolder() }
    DisposableEffect(studentId) {
        val base = FirebaseFirestore.getInstance().collection("submissions")
        val query: Query =
            if (studentId != null) base.whereEqualTo("studentId", studentId) else base
        val registration = query.addSnapshotListener { snap, e ->
            holder.loading = false
            if (e != null) {
                holder.error = "Could not load submissions. Check your internet."
                return@addSnapshotListener
            }
            holder.error = null
            holder.list = (snap?.documents?.map { d ->
                FsSubmission(
                    id = d.id,
                    assignmentId = d.getString("assignmentId") ?: "",
                    studentId = d.getString("studentId") ?: "",
                    studentName = d.getString("studentName") ?: "",
                    fileName = d.getString("fileName") ?: "",
                    fileUrl = d.getString("fileUrl") ?: "",
                    submittedAt = millisOf(d, "submittedAt")
                )
            } ?: emptyList()).sortedBy { it.submittedAt }
        }
        onDispose { registration.remove() }
    }
    return holder
}

fun formatDateTime(ms: Long): String =
    SimpleDateFormat("d MMM yyyy, h:mm a", Locale.getDefault()).format(Date(ms))

fun timeLeftText(dueAt: Long): String {
    val diff = dueAt - System.currentTimeMillis()
    if (diff <= 0) return "Closed"
    val mins = diff / 60000
    val days = mins / (60 * 24)
    val hours = (mins % (60 * 24)) / 60
    return when {
        days >= 1 -> "$days day" + (if (days > 1) "s" else "") + " left"
        hours >= 1 -> "$hours hour" + (if (hours > 1) "s" else "") + " left"
        else -> "${maxOf(1L, mins)} min left"
    }
}