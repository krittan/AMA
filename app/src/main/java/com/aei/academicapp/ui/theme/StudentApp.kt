package com.aei.academicapp.ui.theme

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.*
import com.aei.academicapp.NoticePushSetup
import com.aei.academicapp.PushNav
import com.aei.academicapp.PushSetup

@Composable
fun StudentApp(name: String, onLogout: () -> Unit) {
    NoticePushSetup()

    var tab by remember { mutableStateOf("Home") }
    var openSubject by remember { mutableStateOf<FsSubject?>(null) }
    var showNotices by remember { mutableStateOf(false) }
    val go: (String) -> Unit = { openSubject = null; showNotices = false; tab = it }

    val pushRequest = PushNav.request
    LaunchedEffect(pushRequest) {
        if (pushRequest != null) {
            if (System.currentTimeMillis() - pushRequest.at < 120_000) {
                openSubject = null
                showNotices = false
                tab = pushRequest.tab
            }
            PushNav.request = null
        }
    }

    BackHandler(enabled = showNotices) { showNotices = false }
    BackHandler(enabled = tab == "Materials" && openSubject != null) { openSubject = null }

    when (tab) {
        "Home" -> {
            if (showNotices) {
                NoticesScreen(onNavigate = go, onBack = { showNotices = false })
            } else {
                StudentHomeScreen(name, go, onSeeNotices = { showNotices = true })
            }
        }
        "Materials" -> {
            val s = openSubject
            if (s != null) {
                ChaptersScreen(
                    subject = s,
                    isTeacher = false,
                    onBack = { openSubject = null },
                    onNavigate = go
                )
            } else {
                StudentSubjectsScreen(go, onOpen = { openSubject = it })
            }
        }
        "Assignments" -> StudentAssignmentsScreen(name, go)
        "AI" -> StudentAiScreen(go)
        else -> StudentProfileScreen(
            name = name,
            onLogout = {
                PushSetup.unsubscribe()
                onLogout()
            },
            onNavigate = go
        )
    }
}