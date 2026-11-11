package com.aei.academicapp.ui.theme

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

val AppGray = Color(0xFF6B7280)

@Composable
fun LoginScreen(onLoggedIn: (name: String, role: String) -> Unit) {
    var isStudent by remember { mutableStateOf(true) }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var showReset by remember { mutableStateOf(false) }

    fun signIn() {
        if (email.isBlank() || password.isBlank()) {
            error = "Enter your email and password"
            return
        }
        loading = true
        error = null
        val wantedRole = if (isStudent) "student" else "teacher"
        val auth = FirebaseAuth.getInstance()
        auth.signInWithEmailAndPassword(email.trim(), password)
            .addOnSuccessListener { result ->
                val uid = result.user?.uid
                if (uid == null) {
                    loading = false
                    error = "Sign-in failed. Try again."
                    return@addOnSuccessListener
                }
                FirebaseFirestore.getInstance()
                    .collection("users").document(uid).get()
                    .addOnSuccessListener { doc ->
                        loading = false
                        val role = doc.getString("role")
                        val name = doc.getString("name") ?: ""
                        if (!doc.exists() || (role != "student" && role != "teacher")) {
                            auth.signOut()
                            error = "Your account has no role set. Contact your department."
                        } else if (role != wantedRole) {
                            auth.signOut()
                            error = "This is a $role account. Select \"$role\" to continue."
                        } else {
                            onLoggedIn(name, role)
                        }
                    }
                    .addOnFailureListener {
                        loading = false
                        auth.signOut()
                        error = "Could not load your profile. Check your internet."
                    }
            }
            .addOnFailureListener {
                loading = false
                error = "Could not sign in. Check your email, password and internet."
            }
    }
    if (showReset) {
        ForgotPasswordDialog(initialEmail = email, onDismiss = { showReset = false })
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .systemBarsPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        // Logo + app name
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .size(36.dp)
                    .background(AppBlue, RoundedCornerShape(8.dp))
            )
            Spacer(Modifier.width(12.dp))
            Text("Academic Management App", fontSize = 18.sp)
        }

        Spacer(Modifier.height(16.dp))

        // Campus image placeholder (replace later with your exported image)
        Box(
            Modifier
                .fillMaxWidth()
                .height(160.dp)
                .background(Color(0xFFD1D5DB), RoundedCornerShape(20.dp))
        )

        Spacer(Modifier.height(24.dp))

        Text("Your class.\nAll in one place.", fontSize = 32.sp, lineHeight = 38.sp)
        Spacer(Modifier.height(8.dp))
        Text("A little less admin. A lot more learning.", color = AppGray, fontSize = 14.sp)

        Spacer(Modifier.height(24.dp))

        Text("I'm joining as a", fontSize = 13.sp)
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            RoleButton("Student", isStudent, Modifier.weight(1f)) { isStudent = true }
            RoleButton("Teacher", !isStudent, Modifier.weight(1f)) { isStudent = false }
        }

        Spacer(Modifier.height(20.dp))

        Text("Email", fontSize = 13.sp)
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            placeholder = { Text("you@example.edu") },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(16.dp))

        Text("Password", fontSize = 13.sp)
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            visualTransformation = if (showPassword) VisualTransformation.None
            else PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            trailingIcon = {
                TextButton(onClick = { showPassword = !showPassword }) {
                    Text(if (showPassword) "Hide" else "Show")
                }
            },
            modifier = Modifier.fillMaxWidth()
        )

        Text(
            "Forgot password?",
            color = AppBlue,
            fontSize = 13.sp,
            textAlign = TextAlign.End,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp)
                .clickable { showReset = true }
        )

        error?.let {
            Text(it, color = MaterialTheme.colorScheme.error, fontSize = 13.sp)
            Spacer(Modifier.height(8.dp))
        }

        Button(
            onClick = { signIn() },
            enabled = !loading,
            colors = ButtonDefaults.buttonColors(containerColor = AppBlue),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
        ) {
            if (loading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(22.dp),
                    color = Color.White,
                    strokeWidth = 2.dp
                )
            } else {
                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(if (isStudent) "Continue as student" else "Continue as teacher")
            }
        }

        Spacer(Modifier.height(16.dp))

        Text(
            "Use your Assam Engineering Institute, Department of Computer Engineering account.\nYour classes will be ready when you sign in.",
            color = AppGray,
            fontSize = 12.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
fun RoleButton(label: String, selected: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Surface(
        modifier = modifier
            .height(52.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(14.dp),
        color = if (selected) AppLightBlue else Color.White,
        border = BorderStroke(1.dp, if (selected) AppBlue else Color(0xFFE5E7EB))
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Text(label, color = if (selected) AppBlue else Color.Black)
            if (selected) {
                Spacer(Modifier.width(6.dp))
                Icon(Icons.Filled.CheckCircle, null, tint = AppBlue, modifier = Modifier.size(16.dp))
            }
        }
    }
}