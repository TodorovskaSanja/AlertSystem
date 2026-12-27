package com.example.alertsystem.ui.auth

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable

@Composable
fun AuthFlow(
    loading: Boolean = false,
    errorMessage: String? = null,
    onLogin: (String, String) -> Unit = { _, _ -> },
    onRegister: (String, String, String) -> Unit = { _, _, _ -> },
    onSwitchScreen: () -> Unit = {},
) {
    var registering by rememberSaveable { mutableStateOf(false) }
    fun show(register: Boolean) {
        registering = register
        onSwitchScreen()
    }

    if (registering) {
        BackHandler { show(false) }
        RegisterScreen(loading, errorMessage, onRegister, onGoToLogin = { show(false) })
    } else {
        LoginScreen(loading, errorMessage, onLogin, onGoToRegister = { show(true) })
    }
}