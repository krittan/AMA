package com.aei.academicapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.aei.academicapp.ui.theme.AcademicManagementAppTheme
import com.aei.academicapp.ui.theme.AppBlue
import com.aei.academicapp.ui.theme.LoginScreen
import com.aei.academicapp.ui.theme.StudentApp
import com.aei.academicapp.ui.theme.TeacherApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import android.content.Intent
class MainActivity : ComponentActivity() {
    private var openTarget by mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(
                android.graphics.Color.TRANSPARENT,
                android.graphics.Color.TRANSPARENT
            ),
            navigationBarStyle = SystemBarStyle.light(
                android.graphics.Color.TRANSPARENT,
                android.graphics.Color.TRANSPARENT
            )
        )
        openTarget = intent?.getStringExtra("kind")
        setContent {
            AcademicManagementAppTheme(darkTheme = false, dynamicColor = false) {
                AppRoot(
                    openTarget = openTarget,
                    onTargetHandled = { openTarget = null }
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        openTarget = intent.getStringExtra("kind")
    }
}

@Composable
fun AppRoot(openTarget: String? = null, onTargetHandled: () -> Unit = {}) {
    var session by remember { mutableStateOf<Session>(Session.LoggedOut) }
    var checking by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        val auth = FirebaseAuth.getInstance()
        val user = auth.currentUser
        if (user == null) {
            checking = false
            return@LaunchedEffect
        }
        FirebaseFirestore.getInstance().collection("users").document(user.uid).get()
            .addOnSuccessListener { doc ->
                val role = doc.getString("role") ?: ""
                if (doc.exists() && (role == "student" || role == "teacher")) {
                    session = Session.LoggedIn(doc.getString("name") ?: "", role)
                } else {
                    auth.signOut()
                }
                checking = false
            }
            .addOnFailureListener {
                checking = false
            }
    }

    val logout = {
        FirebaseAuth.getInstance().signOut()
        session = Session.LoggedOut
    }

    if (checking) {
        Box(
            Modifier.fillMaxSize().background(Color.White),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(color = AppBlue)
        }
    } else {
        when (val s = session) {
            is Session.LoggedOut -> LoginScreen(
                onLoggedIn = { name, role -> session = Session.LoggedIn(name, role) }
            )
            is Session.LoggedIn -> {
                if (s.role == "student") {
                    StudentApp(
                        name = s.name,
                        onLogout = logout,
                        openTarget = openTarget,
                        onTargetHandled = onTargetHandled
                    )
                } else {
                    TeacherApp(name = s.name, onLogout = logout)
                }
            }
        }
    }
}