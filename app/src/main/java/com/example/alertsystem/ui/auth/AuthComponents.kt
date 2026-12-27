package com.example.alertsystem.ui.auth

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.autofill.ContentType
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.input.*
import androidx.compose.ui.text.style.TextAlign
import mk.ukim.finki.blizu.core.designsystem.*

@Composable
fun AuthLayout(
    title: String,
    subtitle: String,
    content: @Composable ColumnScope.() -> Unit,
) {
    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(
            Modifier
                .fillMaxSize()
                .systemBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
        ) {
            Column(
                Modifier.fillMaxWidth().padding(FinkiDimens.Space5),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(FinkiDimens.Space4),
            ) {
                BlizuMark(Modifier.size(FinkiDimens.TargetLarge))
                Text(
                    title,
                    style = MaterialTheme.typography.displaySmall,
                    color = MaterialTheme.colorScheme.primary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.semantics { heading() },
                )
                Text(
                    subtitle,
                    style = MaterialTheme.typography.bodyLarge,
                    color = FinkiTheme.extra.inkMuted,
                    textAlign = TextAlign.Center,
                )
                content()
            }
            FinkiFooter()
        }
    }
}

@Composable
fun AuthTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    autofill: ContentType,
    error: String?,
    modifier: Modifier = Modifier,
    keyboardType: KeyboardType = KeyboardType.Text,
    imeAction: ImeAction = ImeAction.Next,
    onDone: () -> Unit = {},
    visualTransformation: VisualTransformation = VisualTransformation.None,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        textStyle = MaterialTheme.typography.bodyLarge,
        singleLine = true,
        isError = error != null,
        supportingText = error?.let {
            { Text(it, style = MaterialTheme.typography.bodySmall) }
        },
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType, imeAction = imeAction),
        keyboardActions = KeyboardActions(onDone = { onDone() }),
        visualTransformation = visualTransformation,
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = FinkiDimens.TargetLarge)
            .semantics { contentType = autofill },
    )
}

@Composable
fun PasswordField(
    value: String,
    onValueChange: (String) -> Unit,
    autofill: ContentType,
    error: String?,
    onDone: () -> Unit,
) {
    var visible by rememberSaveable { mutableStateOf(false) }
    Column {
        AuthTextField(
            value, onValueChange, "Лозинка", autofill, error,
            keyboardType = KeyboardType.Password,
            imeAction = ImeAction.Done,
            onDone = onDone,
            visualTransformation =
                if (visible) VisualTransformation.None else PasswordVisualTransformation(),
        )
        TextButton(
            onClick = { visible = !visible },
            modifier = Modifier.heightIn(min = FinkiDimens.TargetMin),
        ) {
            Icon(
                if (visible) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                contentDescription = null,
            )
            Spacer(Modifier.width(FinkiDimens.Space2))
            Text(if (visible) "Сокриј лозинка" else "Прикажи лозинка")
        }
    }
}

// Error from the server: icon and text, announced by TalkBack
@Composable
fun FormError(message: String) {
    Row(
        Modifier.fillMaxWidth().semantics(mergeDescendants = true) {
            liveRegion = LiveRegionMode.Polite
        },
        horizontalArrangement = Arrangement.spacedBy(FinkiDimens.Space2),
    ) {
        Icon(Icons.Rounded.Warning, contentDescription = null, tint = MaterialTheme.colorScheme.error)
        Text(message, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
    }
}