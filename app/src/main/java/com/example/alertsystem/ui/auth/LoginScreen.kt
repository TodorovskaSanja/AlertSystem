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
fun LoginScreen(
    loading: Boolean,
    errorMessage: String?,
    onLogin: (email: String, password: String) -> Unit,
    onGoToRegister: () -> Unit,
) {
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var emailError by rememberSaveable { mutableStateOf<String?>(null) }
    var passwordError by rememberSaveable { mutableStateOf<String?>(null) }

    fun submit() {
        if (loading) return
        emailError = if (Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches()) null
        else "Внесете точна е-пошта, на пр. ime@mail.com"
        passwordError = if (password.isNotEmpty()) null else "Внесете лозинка"
        if (emailError == null && passwordError == null) onLogin(email.trim(), password)
    }

    AuthLayout("Добредојдовте", "Најавете се за да продолжите") {
        AuthTextField(
            email, { email = it; emailError = null }, "Е-пошта",
            ContentType.EmailAddress, emailError, keyboardType = KeyboardType.Email,
        )
        PasswordField(
            password, { password = it; passwordError = null },
            ContentType.Password, passwordError, ::submit,
        )
        errorMessage?.let { FormError(it) }
        FinkiPrimaryButton(
            text = if (loading) "Се најавува…" else "Најави се",
            onClick = ::submit,
            enabled = !loading,
            modifier = Modifier.fillMaxWidth().heightIn(min = FinkiDimens.TargetLarge),
        )
        FinkiOutlinedButton(
            text = "Немам сметка – регистрација",
            onClick = onGoToRegister,
            enabled = !loading,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Preview(widthDp = 360, heightDp = 800)
@Composable
private fun LoginPreview() = FinkiTheme { LoginScreen(false, null, { _, _ -> }, {}) }