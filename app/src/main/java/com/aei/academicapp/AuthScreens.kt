package com.aei.academicapp

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val BrandBlue = Color(0xFF2563EB)

sealed interface Session {
    data object LoggedOut : Session
    data class LoggedIn(val name: String, val role: String) : Session
}

@Composable
fun RoleHomeScreen(name: String, role: String, onLogout: () -> Unit) {
    Surface(modifier = Modifier.fillMaxSize(), color = Color.White) {
        Column(
            modifier = Modifier
                .systemBarsPadding()
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Hello, $name", fontSize = 26.sp, color = Color.Black)
            Text("Signed in as: $role", fontSize = 16.sp, color = BrandBlue)
            Text(
                if (role == "teacher") "Teacher home will go here."
                else "Student home will go here.",
                color = Color.Gray
            )
            OutlinedButton(onClick = onLogout) { Text("Log out") }
        }
    }
}