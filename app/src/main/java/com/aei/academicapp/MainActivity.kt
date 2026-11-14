package com.aei.academicapp

import android.content.Intent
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
import androidx.compose.ui.platform.LocalView
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.aei.academicapp.ui.theme.AcademicManagementAppTheme
import com.aei.academicapp.ui.theme.AppBg
import com.aei.academicapp.ui.theme.AppBlue
import com.aei.academicapp.ui.theme.AppPrefs
import com.aei.academicapp.ui.theme.Haptics
import com.aei.academicapp.ui.theme.Intro
import com.aei.academicapp.ui.theme.LoginScreen
import com.aei.academicapp.ui.theme.LogoIntroOverlay
import com.aei.academicapp.ui.theme.StudentApp
import com.aei.academicapp.ui.theme.TeacherApp
import com.aei.academicapp.ui.theme.tapHaptics
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        val splash = installSplashScreen()
        // Remove the system splash instantly; our own animated overlay takes over
        splash.setOnExitAnimationListener { it.remove() }

        super.onCreate(savedInstanceState)
        AppPrefs.init(applicationContext)
        if (savedInstanceState == null) PushNav.fromIntent(intent)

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
        setContent {
            AcademicManagementAppTheme {
                AppRoot()
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        PushNav.fromIntent(intent)
    }
}

@Composable
fun AppRoot() {
    val view = LocalView.current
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

    // Already signed in: skip the travelling-logo animation
    LaunchedEffect(session) {
        if (session is Session.LoggedIn) Intro.done = true
    }

    val logout = {
        FirebaseAuth.getInstance().signOut()
        session = Session.LoggedOut
    }

    Box(
        Modifier
            .fillMaxSize()
            .background(AppBg)
            .tapHaptics { Haptics.tap(view) }
    ) {
        if (checking) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = AppBlue)
            }
        } else {
            when (val s = session) {
                is Session.LoggedOut -> LoginScreen(
                    onLoggedIn = { name, role -> session = Session.LoggedIn(name, role) }
                )
                is Session.LoggedIn -> {
                    if (s.role == "student") {
                        StudentApp(name = s.name, onLogout = logout)
                    } else {
                        TeacherApp(name = s.name, onLogout = logout)
                    }
                }
            }
        }
        LogoIntroOverlay()
    }
}