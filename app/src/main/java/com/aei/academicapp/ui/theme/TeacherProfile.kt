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
fun TeacherProfileScreen(name: String, onLogout: () -> Unit, onNavigate: (String) -> Unit) {
    var confirm by remember { mutableStateOf(false) }
    val email = FirebaseAuth.getInstance().currentUser?.email ?: ""

    if (confirm) {
        AlertDialog(
            onDismissRequest = { confirm = false },
            title = { Text("Log out?") },
            text = { Text("You will need to sign in again.") },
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
        bottomBar = { TeacherBottomBar("Profile", onNavigate) }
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
                    Chip("Teacher", AppLightBlue, AppBlue)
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
                    DetailRow("Email", email.ifBlank { "Not available" })
                    HorizontalDivider(color = BorderGray)
                    DetailRow("Role", "Teacher")
                    HorizontalDivider(color = BorderGray)
                    DetailRow(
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
private fun DetailRow(label: String, value: String) {
    Column(Modifier.fillMaxWidth().padding(vertical = 12.dp)) {
        Text(label, fontSize = 11.sp, color = MutedText)
        Spacer(Modifier.height(2.dp))
        Text(value, fontSize = 14.sp, color = DarkText)
    }
}