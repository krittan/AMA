package com.aei.academicapp.ui.theme

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aei.academicapp.NoticePushSetup
import com.aei.academicapp.PushSetup
@Composable
fun StudentApp(
    name: String,
    onLogout: () -> Unit,
    openTarget: String? = null,
    onTargetHandled: () -> Unit = {}
) {
    NoticePushSetup()
    var tab by remember { mutableStateOf("Home") }
    var openSubject by remember { mutableStateOf<FsSubject?>(null) }
    val go: (String) -> Unit = { openSubject = null; tab = it }

    LaunchedEffect(openTarget) {
        if (openTarget != null) {
            when (openTarget) {
                "material" -> go("Materials")
                "assignment" -> go("Assignments")
                else -> go("Home")
            }
            onTargetHandled()
        }
    }

    BackHandler(enabled = openSubject != null) { openSubject = null }

    when (tab) {
        "Home" -> NoticesScreen(onNavigate = go)
        "Materials" -> {
            val s = openSubject
            if (s != null) {
                ChaptersScreen(s, false, { openSubject = null }, go)
            } else {
                SubjectsListScreen(go, onOpen = { openSubject = it })
            }
        }
        "Assignments" -> StudentAssignmentsScreen(name, go)
        "AI" -> PlaceholderScreen("AI assistant", "AI", "Coming soon.", go)
        else -> PeopleTab(name, onLogout, go)
    }
}

@Composable
fun PlaceholderScreen(
    title: String,
    selected: String,
    message: String,
    onNavigate: (String) -> Unit
) {
    Scaffold(
        containerColor = Color.White,
        bottomBar = { AppBottomBar(selected, onNavigate) }
    ) { padding ->
        Column(
            Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(24.dp)
        ) {
            Text(title, fontSize = 28.sp, color = DarkText)
            Spacer(Modifier.height(8.dp))
            Text(message, fontSize = 14.sp, color = MutedText)
        }
    }
}

@Composable
fun PeopleTab(name: String, onLogout: () -> Unit, onNavigate: (String) -> Unit) {
    Scaffold(
        containerColor = Color.White,
        bottomBar = { AppBottomBar("People", onNavigate) }
    ) { padding ->
        Column(
            Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(24.dp)
        ) {
            Text("Your class", fontSize = 28.sp, color = DarkText)
            Spacer(Modifier.height(8.dp))
            Text("Signed in as $name", fontSize = 14.sp, color = MutedText)
            Spacer(Modifier.height(24.dp))
            OutlinedButton(onClick = { PushSetup.unsubscribe(); onLogout() }) { Text("Log out") }
        }
    }
}