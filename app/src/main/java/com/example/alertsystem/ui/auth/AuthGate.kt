package com.example.alertsystem.ui.auth

import androidx.compose.runtime.*
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.alertsystem.core.firebase.FirebaseProvider
import com.google.firebase.auth.FirebaseAuth

// Shows the app only to a signed-in user
@Composable
fun AuthGate(viewModel: AuthViewModel = viewModel(), content: @Composable () -> Unit) {
    val auth = FirebaseProvider.auth
    var signedIn by remember { mutableStateOf(auth.currentUser != null) }

    DisposableEffect(auth) {
        val listener = FirebaseAuth.AuthStateListener { signedIn = it.currentUser != null }
        auth.addAuthStateListener(listener)
        onDispose { auth.removeAuthStateListener(listener) }
    }

    if (signedIn) {
        content()
    } else {
        AuthFlow(
            loading = viewModel.loading,
            errorMessage = viewModel.error,
            onLogin = viewModel::login,
            onRegister = viewModel::register,
            onSwitchScreen = viewModel::clearError,
        )
    }
}