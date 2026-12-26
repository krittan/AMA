package com.aei.academicapp.ui.theme

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.auth.FirebaseAuth

@Composable
fun StudentProfileScreen(name: String, onLogout: () -> Unit, onNavigate: (String) -> Unit) {
    var confirm by remember { mutableStateOf(false) }
    val email = FirebaseAuth.getInstance().currentUser?.email ?: ""

    if (confirm) {
        AlertDialog(
            onDismissRequest = { confirm = false },
            title = { Text("Log out?") },
            text = {
                Text("You will stop getting notifications on this phone until you sign in again.")
            },
            confirmButton = {
                TextButton(onClick = {
                    confirm = false
                    onLogout()
                }) { Text("Log out") }
            },
            dismissButton = {
                TextButton(onClick = { confirm = false }) { Text("Cancel") }
            }
        )
    }

    Scaffold(
        containerColor = AppBg,
        bottomBar = { AppBottomBar("Profile", onNavigate) }
    ) { padding ->
        Column(
            Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
        ) {
            ScreenHeader("ACCOUNT", "Profile")

            Surface(
                shape = RoundedCornerShape(24.dp),
                color = SoftBg,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    Modifier.padding(24.dp).fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    InitialsAvatar(name, 88.dp, 30.sp)
                    Spacer(Modifier.height(14.dp))
                    Text(name, fontSize = 22.sp, fontWeight = FontWeight.SemiBold, color = DarkText)
                    Spacer(Modifier.height(8.dp))
                    Chip("Student", AppLightBlue, AppBlue)
                }
            }

            Spacer(Modifier.height(20.dp))
            SectionHeader("Account details")
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = AppSurface,
                border = BorderStroke(1.dp, BorderGray),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(horizontal = 16.dp, vertical = 6.dp)) {
                    StudentDetailRow("Email", email.ifBlank { "Not available" })
                    HorizontalDivider(color = BorderGray)
                    StudentDetailRow("Role", "Student")
                    HorizontalDivider(color = BorderGray)
                    StudentDetailRow(
                        "Department",
                        "Computer Engineering, Assam Engineering Institute"
                    )
                }
            }
            Spacer(Modifier.height(20.dp))
            SectionHeader("Preferences")
            AppearanceCard()
            Spacer(Modifier.height(24.dp))
            OutlinedButton(
                onClick = { confirm = true },
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, AlertRed),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = AlertRed),
                modifier = Modifier.fillMaxWidth().height(52.dp)
            ) { Text("Log out", fontSize = 15.sp) }
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun StudentDetailRow(label: String, value: String) {
    Column(Modifier.fillMaxWidth().padding(vertical = 12.dp)) {
        Text(label, fontSize = 11.sp, color = MutedText)
        Spacer(Modifier.height(2.dp))
        Text(value, fontSize = 14.sp, color = DarkText)
    }
}

@Composable
fun StudentAiScreen(onNavigate: (String) -> Unit) {
    Scaffold(
        containerColor = AppBg,
        bottomBar = { AppBottomBar("AI", onNavigate) }
    ) { padding ->
        Column(
            Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
        ) {
            ScreenHeader("STUDY ASSISTANT", "AI assistant") {
                Chip("Coming soon", UrgentBg, UrgentFg)
            }

            Surface(
                shape = RoundedCornerShape(24.dp),
                color = AppLightBlue,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(20.dp)) {
                    Text(
                        "Study smarter with your own notes",
                        fontSize = 18.sp, fontWeight = FontWeight.SemiBold, color = AppBlue
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "Soon you will be able to open any PDF from your teachers and ask " +
                                "questions about it, right here in the app.",
                        fontSize = 14.sp, lineHeight = 20.sp, color = BodyText
                    )
                }
            }

            Spacer(Modifier.height(20.dp))
            SectionHeader("What it will do")
            listOf(
                "Summarize" to "Get the key points of a chapter in a few lines",
                "Generate questions" to "Practice with exam-style questions from your notes",
                "Ask anything" to "Get answers taken only from your class material"
            ).forEach { (title, text) ->
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = AppSurface,
                    border = BorderStroke(1.dp, BorderGray),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(Modifier.padding(14.dp)) {
                        Text(title, fontSize = 15.sp, fontWeight = FontWeight.Medium, color = DarkText)
                        Spacer(Modifier.height(2.dp))
                        Text(text, fontSize = 13.sp, color = MutedText)
                    }
                }
                Spacer(Modifier.height(8.dp))
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}