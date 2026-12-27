package com.example.alertsystem.ui.auth

import android.util.Log
import androidx.compose.runtime.*
import androidx.lifecycle.ViewModel
import com.example.alertsystem.core.firebase.FirebaseProvider
import com.google.android.gms.tasks.Task
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.FirebaseTooManyRequestsException
import com.google.firebase.auth.*

class AuthViewModel : ViewModel() {
    private val auth = FirebaseProvider.auth

    var loading by mutableStateOf(false)
        private set
    var error by mutableStateOf<String?>(null)
        private set

    fun clearError() { error = null }

    fun login(email: String, password: String) {
        start()
        auth.signInWithEmailAndPassword(email, password).finish()
    }

    fun register(name: String, email: String, password: String) {
        start()
        auth.createUserWithEmailAndPassword(email, password)
            .addOnSuccessListener { result ->
                val profile = UserProfileChangeRequest.Builder().setDisplayName(name).build()
                result.user?.updateProfile(profile)
            }
            .finish()
    }

    private fun start() {
        loading = true
        error = null
    }

    private fun <T> Task<T>.finish() {
        addOnCompleteListener { task ->
            loading = false
            task.exception?.let {
                Log.w("Auth", "Authentication failed", it)
                error = message(it)
            }
        }
    }

    // Order matters: WeakPassword is a subclass of InvalidCredentials
    private fun message(e: Exception) = when (e) {
        is FirebaseAuthWeakPasswordException -> "Лозинката е преслаба. Изберете подолга."
        is FirebaseAuthInvalidCredentialsException,
        is FirebaseAuthInvalidUserException -> "Погрешна е-пошта или лозинка."
        is FirebaseAuthUserCollisionException -> "Веќе постои сметка со оваа е-пошта. Најавете се."
        is FirebaseNetworkException -> "Нема интернет. Проверете ја врската и обидете се повторно."
        is FirebaseTooManyRequestsException -> "Премногу обиди. Почекајте малку."
        else -> "Нешто не е во ред. Обидете се повторно."
    }
}