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
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

@Composable
fun LoginScreen(onLoggedIn: (name: String, role: String) -> Unit) {
    val view = LocalView.current
    var isStudent by remember { mutableStateOf(true) }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var showReset by remember { mutableStateOf(false) }

    fun fail(message: String) {
        loading = false
        error = message
        Haptics.error(view)
    }

    fun signIn() {
        if (email.isBlank() || password.isBlank()) {
            error = "Enter your email and password"
            Haptics.error(view)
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
                    fail("Sign-in failed. Try again.")
                    return@addOnSuccessListener
                }
                FirebaseFirestore.getInstance()
                    .collection("users").document(uid).get()
                    .addOnSuccessListener { doc ->
                        val role = doc.getString("role") ?: ""
                        val name = doc.getString("name") ?: ""
                        if (!doc.exists() || (role != "student" && role != "teacher")) {
                            auth.signOut()
                            fail("Your account has no role set. Contact your department.")
                        } else if (role != wantedRole) {
                            auth.signOut()
                            fail("This is a $role account. Select \"$role\" to continue.")
                        } else {
                            loading = false
                            Haptics.success(view)
                            onLoggedIn(name, role)
                        }
                    }
                    .addOnFailureListener {
                        auth.signOut()
                        fail("Could not load your profile. Check your internet.")
                    }
            }
            .addOnFailureListener {
                fail("Could not sign in. Check your email, password and internet.")
            }
    }

    if (showReset) {
        ForgotPasswordDialog(initialEmail = email, onDismiss = { showReset = false })
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppBg)
            .systemBarsPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            HeaderLogo()
            Spacer(Modifier.width(12.dp))
            Text("Academic Management App", fontSize = 18.sp, color = DarkText)
        }

        Spacer(Modifier.height(16.dp))

        CampusPhoto()

        Spacer(Modifier.height(24.dp))

        Text(
            "Your class.\nAll in one place.",
            fontSize = 32.sp, lineHeight = 38.sp, color = DarkText
        )
        Spacer(Modifier.height(8.dp))
        Text("A little less admin. A lot more learning.", color = AppGray, fontSize = 14.sp)

        Spacer(Modifier.height(24.dp))

        Text("I'm joining as a", fontSize = 13.sp, color = DarkText)
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            RoleButton("Student", isStudent, Modifier.weight(1f)) { isStudent = true }
            RoleButton("Teacher", !isStudent, Modifier.weight(1f)) { isStudent = false }
        }

        Spacer(Modifier.height(20.dp))

        Text("Email", fontSize = 13.sp, color = DarkText)
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            placeholder = { Text("") },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(16.dp))

        Text("Password", fontSize = 13.sp, color = DarkText)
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
                    color = MaterialTheme.colorScheme.onPrimary,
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
            "Your classes will be ready when you sign in.",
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
        onClick = onClick,
        modifier = modifier.height(52.dp),
        shape = RoundedCornerShape(14.dp),
        color = if (selected) AppLightBlue else AppSurface,
        border = BorderStroke(1.dp, if (selected) AppBlue else BorderGray)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Text(label, color = if (selected) AppBlue else DarkText)
            if (selected) {
                Spacer(Modifier.width(6.dp))
                Icon(
                    Icons.Filled.CheckCircle, null,
                    tint = AppBlue, modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}