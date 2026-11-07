package com.aei.academicapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.aei.academicapp.ui.theme.AcademicManagementAppTheme
import com.aei.academicapp.ui.theme.LoginScreen
import com.aei.academicapp.ui.theme.StudentApp
import com.aei.academicapp.ui.theme.TeacherApp
import com.google.firebase.auth.FirebaseAuth

class MainActivity : ComponentActivity() {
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
        setContent {
            AcademicManagementAppTheme(darkTheme = false, dynamicColor = false) {
                AppRoot()
            }
        }
    }
}

@Composable
fun AppRoot() {
    var session by remember { mutableStateOf<Session>(Session.LoggedOut) }

    val logout = {
        FirebaseAuth.getInstance().signOut()
        session = Session.LoggedOut
    }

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