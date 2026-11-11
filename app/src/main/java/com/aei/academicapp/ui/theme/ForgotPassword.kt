package com.aei.academicapp.ui.theme

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.FirebaseTooManyRequestsException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidUserException

@Composable
fun ForgotPasswordDialog(initialEmail: String, onDismiss: () -> Unit) {
    var email by remember { mutableStateOf(initialEmail) }
    var sending by remember { mutableStateOf(false) }
    var done by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    fun send() {
        val e = email.trim()
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(e).matches()) {
            error = "Enter a valid email address."
            return
        }
        sending = true
        error = null
        FirebaseAuth.getInstance().sendPasswordResetEmail(e)
            .addOnSuccessListener {
                sending = false
                done = true
            }
            .addOnFailureListener { ex ->
                sending = false
                error = when (ex) {
                    is FirebaseAuthInvalidUserException ->
                        "No account found for this email. Contact your department."
                    is FirebaseNetworkException ->
                        "No internet connection. Try again."
                    is FirebaseTooManyRequestsException ->
                        "Too many attempts. Please try again in a few minutes."
                    else -> "Could not send the email. Try again."
                }
            }
    }

    AlertDialog(
        onDismissRequest = { if (!sending) onDismiss() },
        title = { Text(if (done) "Check your email" else "Reset your password") },
        text = {
            if (done) {
                Text(
                    "If an account exists for ${email.trim()}, we have sent a password reset " +
                            "link to it. Open the email, tap the link and choose a new password. " +
                            "If you can't see it in a few minutes, check your spam folder.",
                    fontSize = 14.sp
                )
            } else {
                Column {
                    Text(
                        "Enter your account email and we will send you a link to set a new password.",
                        fontSize = 14.sp
                    )
                    Spacer(Modifier.height(12.dp))
                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = { Text("Email") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        modifier = Modifier.fillMaxWidth()
                    )
                    error?.let {
                        Spacer(Modifier.height(8.dp))
                        Text(it, color = MaterialTheme.colorScheme.error, fontSize = 13.sp)
                    }
                }
            }
        },
        confirmButton = {
            if (done) {
                TextButton(onClick = onDismiss) { Text("Done") }
            } else {
                TextButton(onClick = { send() }, enabled = !sending) {
                    if (sending) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text("Send reset link")
                    }
                }
            }
        },
        dismissButton = {
            if (!done) {
                TextButton(onClick = onDismiss, enabled = !sending) { Text("Cancel") }
            }
        }
    )
}