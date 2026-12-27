package com.example.alertsystem.ui.auth

import android.util.Patterns
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.autofill.ContentType
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import mk.ukim.finki.blizu.core.designsystem.*

@Composable
fun RegisterScreen(
    loading: Boolean,
    errorMessage: String?,
    onRegister: (name: String, email: String, password: String) -> Unit,
    onGoToLogin: () -> Unit,
) {
    var name by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var nameError by rememberSaveable { mutableStateOf<String?>(null) }
    var emailError by rememberSaveable { mutableStateOf<String?>(null) }
    var passwordError by rememberSaveable { mutableStateOf<String?>(null) }

    fun submit() {
        if (loading) return
        nameError = if (name.isNotBlank()) null else "Внесете го вашето име"
        emailError = if (Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches()) null
        else "Внесете точна е-пошта, на пр. ime@mail.com"
        passwordError = if (password.length >= 6) null else "Лозинката мора да има барем 6 знаци"
        if (nameError == null && emailError == null && passwordError == null) {
            onRegister(name.trim(), email.trim(), password)
        }
    }

    AuthLayout("Нова сметка", "Пополнете ги трите полиња") {
        AuthTextField(
            name, { name = it; nameError = null }, "Име и презиме",
            ContentType.PersonFullName, nameError,
        )
        AuthTextField(
            email, { email = it; emailError = null }, "Е-пошта",
            ContentType.EmailAddress, emailError, keyboardType = KeyboardType.Email,
        )
        PasswordField(
            password, { password = it; passwordError = null },
            ContentType.NewPassword, passwordError, ::submit,
        )
        errorMessage?.let { FormError(it) }
        FinkiPrimaryButton(
            text = if (loading) "Се креира сметка…" else "Регистрирај се",
            onClick = ::submit,
            enabled = !loading,
            modifier = Modifier.fillMaxWidth().heightIn(min = FinkiDimens.TargetLarge),
        )
        FinkiOutlinedButton(
            text = "Веќе имам сметка",
            onClick = onGoToLogin,
            enabled = !loading,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Preview(widthDp = 360, heightDp = 800)
@Composable
private fun RegisterPreview() = FinkiTheme { RegisterScreen(false, null, { _, _, _ -> }, {}) }