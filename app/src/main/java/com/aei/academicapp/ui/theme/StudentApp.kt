package com.aei.academicapp.ui.theme

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun StudentApp(name: String, onLogout: () -> Unit) {
    var tab by remember { mutableStateOf("Home") }
    val go: (String) -> Unit = { tab = it }

    when (tab) {
        "Home" -> NoticesScreen(onNavigate = go)
        "Materials" -> SubjectsListScreen(go)
        "Assignments" -> AssignmentsScreen(onNavigate = go)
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
            OutlinedButton(onClick = onLogout) { Text("Log out") }
        }
    }
}