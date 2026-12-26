package com.aei.academicapp.ui.theme

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import android.widget.Toast
import androidx.compose.ui.platform.LocalContext

@Composable
fun TeacherApp(name: String, onLogout: () -> Unit) {
    var tab by remember { mutableStateOf("Home") }
    var openSubject by remember { mutableStateOf<FsSubject?>(null) }
    val go: (String) -> Unit = { openSubject = null; tab = it }

    BackHandler(enabled = openSubject != null) { openSubject = null }

    when (tab) {
        "Assignments" -> TeacherAssignmentsTab(name, go)
        "Notices" -> TeacherNoticesTab(name, go)
        "Materials" -> {
            val s = openSubject
            if (s != null) {
                ChaptersScreen(s, true, { openSubject = null }, go)
            } else {
                TeacherSubjectsScreen(go, onOpen = { openSubject = it })
            }
        }
        "Profile" -> TeacherProfileScreen(name, onLogout, go)
        "Home" -> TeacherHomeScreen(name, go)
        else -> TeacherPlaceholder(tab, name, go)
    }
}

@Composable
fun TeacherBottomBar(selected: String, onSelect: (String) -> Unit) {
    NavigationBar(containerColor = AppBg) {
        val items = listOf(
            "Home" to Icons.Filled.Home,
            "Materials" to Icons.Filled.Menu,
            "Assignments" to Icons.Filled.Check,
            "Notices" to Icons.Filled.Notifications,
            "Profile" to Icons.Filled.Person
        )
        items.forEach { (label, icon) ->
            NavigationBarItem(
                selected = label == selected,
                onClick = { onSelect(label) },
                icon = { Icon(icon, contentDescription = label) },
                label = { Text(label, fontSize = 10.sp, maxLines = 1, softWrap = false) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = AppBlue,
                    selectedTextColor = AppBlue,
                    indicatorColor = AppLightBlue,
                    unselectedIconColor = MutedText,
                    unselectedTextColor = MutedText
                )
            )
        }
    }
}

@Composable
fun TeacherPlaceholder(tab: String, name: String, onNavigate: (String) -> Unit) {
    Scaffold(
        containerColor = AppBg,
        bottomBar = { TeacherBottomBar(tab, onNavigate) }
    ) { padding ->
        Column(
            Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(24.dp)
        ) {
            Text(
                if (tab == "Home") "Hello, $name" else tab,
                fontSize = 28.sp, color = DarkText
            )
            Spacer(Modifier.height(8.dp))
            Text(
                "Coming soon. Use the Notices tab to post a notice.",
                fontSize = 14.sp, color = MutedText
            )
        }
    }
}

@Composable
fun TeacherProfileTab(name: String, onLogout: () -> Unit, onNavigate: (String) -> Unit) {
    Scaffold(
        containerColor = AppBg,
        bottomBar = { TeacherBottomBar("Profile", onNavigate) }
    ) { padding ->
        Column(
            Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(24.dp)
        ) {
            Text(name, fontSize = 28.sp, color = DarkText)
            Spacer(Modifier.height(4.dp))
            Text("Teacher", fontSize = 14.sp, color = AppBlue)
            Spacer(Modifier.height(24.dp))
            OutlinedButton(onClick = onLogout) { Text("Log out") }
        }
    }
}

@Composable
fun CreateNoticeScreen(
    teacherName: String,
    onNavigate: (String) -> Unit,
    onPublished: () -> Unit = {}
) {
    val context = LocalContext.current
    var title by remember { mutableStateOf("") }
    var subject by remember { mutableStateOf("") }
    var room by remember { mutableStateOf("") }
    var date by remember {
        mutableStateOf(SimpleDateFormat("d MMM yyyy", Locale.getDefault()).format(Date()))
    }
    var time by remember { mutableStateOf("10:00 AM") }
    var message by remember { mutableStateOf("") }
    var saving by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf<String?>(null) }
    var statusIsError by remember { mutableStateOf(false) }

    fun publish() {
        if (title.isBlank() || subject.isBlank()) {
            status = "Enter a title and a subject."
            statusIsError = true
            return
        }
        saving = true
        status = null
        val data = hashMapOf<String, Any>(
            "title" to title.trim(),
            "subject" to subject.trim(),
            "room" to room.trim(),
            "date" to date.trim(),
            "time" to time.trim(),
            "message" to message.trim(),
            "createdBy" to (FirebaseAuth.getInstance().currentUser?.uid ?: ""),
            "createdByName" to teacherName,
            "createdAt" to FieldValue.serverTimestamp()
        )
        FirebaseFirestore.getInstance().collection("notices").add(data)
            .addOnSuccessListener { ref ->
                saving = false
                statusIsError = false
                status = "Notice published."
                title = ""
                room = ""
                message = ""
                sendPush("notice", ref.id) { ok, err ->
                    Toast.makeText(
                        context,
                        if (ok) "Notice published and students notified."
                        else "Notice published, but the push failed: $err",
                        Toast.LENGTH_LONG
                    ).show()
                }
                onPublished()
            }
            .addOnFailureListener {
                saving = false
                statusIsError = true
                status = "Could not publish. Check your internet."
            }
    }

    Scaffold(
        containerColor = AppBg,
        bottomBar = { TeacherBottomBar("Notices", onNavigate) }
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
            Spacer(Modifier.height(8.dp))
            Text("TEACHER WORKSPACE", fontSize = 11.sp, color = MutedText)
            Text("Create notice", fontSize = 30.sp, color = DarkText)

            OutlinedTextField(
                value = title, onValueChange = { title = it },
                label = { Text("Title") }, singleLine = true,
                shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = subject, onValueChange = { subject = it },
                label = { Text("Subject (e.g. Python Programming)") }, singleLine = true,
                shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()
            )
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = room, onValueChange = { room = it },
                    label = { Text("Room no.") }, singleLine = true,
                    shape = RoundedCornerShape(12.dp), modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = time, onValueChange = { time = it },
                    label = { Text("Time") }, singleLine = true,
                    shape = RoundedCornerShape(12.dp), modifier = Modifier.weight(1f)
                )
            }
            OutlinedTextField(
                value = date, onValueChange = { date = it },
                label = { Text("Date") }, singleLine = true,
                shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = message, onValueChange = { message = it },
                label = { Text("Message") }, minLines = 3,
                shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()
            )

            status?.let {
                Text(
                    it, fontSize = 13.sp,
                    color = if (statusIsError) MaterialTheme.colorScheme.error else AppBlue
                )
            }

            Button(
                onClick = { publish() },
                enabled = !saving,
                colors = ButtonDefaults.buttonColors(containerColor = AppBlue),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().height(52.dp)
            ) {
                if (saving) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(22.dp), color = AppSurface, strokeWidth = 2.dp
                    )
                } else {
                    Text("Publish notice", fontSize = 15.sp)
                }
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}