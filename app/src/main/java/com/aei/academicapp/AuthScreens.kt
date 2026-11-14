package com.aei.academicapp

sealed interface Session {
    data object LoggedOut : Session
    data class LoggedIn(val name: String, val role: String) : Session
}