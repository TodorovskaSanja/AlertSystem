package com.example.alertsystem.ui.alarm

import android.media.AudioAttributes
import android.speech.tts.TextToSpeech
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.DirectionsWalk
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import java.util.Locale
import mk.ukim.finki.blizu.core.designsystem.*

data class AlarmInfo(
    val title: String,
    val message: String,
    val icon: String,
    val time: String,
    val snoozeMinutes: Int = 5,
)

@Composable
fun AlarmScreen(
    alarm: AlarmInfo,
    onConfirm: () -> Unit,
    onSnooze: () -> Unit,
    onDone: () -> Unit,
    onVoiceReady: () -> Unit = {}
) {
    var result by rememberSaveable { mutableStateOf<String?>(null) }
    BackHandler { } // only the buttons close the alarm

    LaunchedEffect(result) {
        if (result != null) {
            delay(2500)
            onDone()
        }
    }

    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        val message = result
        if (message != null) {
            Column(
                Modifier.fillMaxSize().padding(FinkiDimens.Space6),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Icon(
                    Icons.Rounded.CheckCircle, contentDescription = null,
                    tint = FinkiTheme.extra.statusOk, modifier = Modifier.size(120.dp),
                )
                Spacer(Modifier.height(FinkiDimens.Space5))
                Text(
                    message,
                    style = MaterialTheme.typography.displaySmall,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.semantics { liveRegion = LiveRegionMode.Assertive },
                )
            }
        } else {
            AlarmContent(
                alarm,
                onConfirm = {
                    onConfirm()
                    result = "Потврдено"
                },
                onSnooze = {
                    onSnooze()
                    result = "Ќе ве потсетиме за ${alarm.snoozeMinutes} минути"
                },
                onVoiceReady = onVoiceReady
            )
        }
    }
}

@Composable
private fun AlarmContent(alarm: AlarmInfo, onConfirm: () -> Unit, onSnooze: () -> Unit, onVoiceReady: () -> Unit) {
    val speak = rememberSpeaker("${alarm.title}. ${alarm.message}")
    LaunchedEffect(speak) {
        if (speak != null) {
            onVoiceReady() // stop the ringtone so the voice is heard
            while (true) {
                speak()
                delay(15_000)
            }
        }
    }
    val icon = when (alarm.icon) {
        "medication" -> Icons.Rounded.Medication
        "water" -> Icons.Rounded.LocalDrink
        "meal" -> Icons.Rounded.Restaurant
        "walk" -> Icons.AutoMirrored.Rounded.DirectionsWalk
        else -> Icons.Rounded.Notifications
    }
    val big = Modifier.fillMaxWidth()

    Column(Modifier.fillMaxSize().systemBarsPadding().padding(FinkiDimens.Space5)) {
        Column(
            Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(FinkiDimens.Space4),
        ) {
            Text("БЛИЗУ", style = MaterialTheme.typography.titleLarge)
            Text(
                alarm.title,
                style = MaterialTheme.typography.displaySmall,
                textAlign = TextAlign.Center,
                modifier = Modifier.semantics { heading() },
            )
            Box(
                Modifier
                    .size(144.dp)
                    .background(FinkiTheme.extra.statusOkBg, RoundedCornerShape(FinkiDimens.RadiusLg)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(icon, null, tint = FinkiPalette.Blue, modifier = Modifier.size(88.dp))
            }
            Text(
                alarm.time,
                style = MaterialTheme.typography.displayLarge.copy(fontSize = 64.sp, lineHeight = 72.sp),
                color = MaterialTheme.colorScheme.tertiary,
            )
            if (alarm.message.isNotBlank()) {
                Text(alarm.message, style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center)
            }
            FinkiOutlinedButton(
                text = if (speak != null) "Прочитај повторно" else "Гласот не е достапен",
                onClick = { speak?.invoke() },
                enabled = speak != null,
                icon = Icons.Rounded.VolumeUp,
                modifier = big,
            )
        }

        Spacer(Modifier.height(FinkiDimens.Space4))
        FinkiSecondaryButton(
            text = "Потврди",
            onClick = onConfirm,
            icon = Icons.Rounded.Check,
            modifier = big.heightIn(min = 96.dp),
        )
        Spacer(Modifier.height(FinkiDimens.Space4))
        Button(
            onClick = onSnooze,
            modifier = big.heightIn(min = FinkiDimens.TargetLarge),
            shape = RoundedCornerShape(FinkiDimens.RadiusMd),
            border = BorderStroke(2.dp, FinkiTheme.extra.border),
            colors = ButtonDefaults.buttonColors(
                containerColor = FinkiTheme.extra.statusUnknownBg,
                contentColor = MaterialTheme.colorScheme.onSurface,
            ),
        ) {
            Icon(Icons.Rounded.Schedule, null, Modifier.size(FinkiDimens.IconMd))
            Spacer(Modifier.width(FinkiDimens.Space2))
            Text("Одложи ${alarm.snoozeMinutes} минути", style = MaterialTheme.typography.labelLarge)
        }
    }
}

// Reads the text once. Returns null if there is no Macedonian voice
@Composable
private fun rememberSpeaker(text: String): (() -> Unit)? {
    if (LocalInspectionMode.current) return null
    val context = LocalContext.current
    var speak by remember { mutableStateOf<(() -> Unit)?>(null) }

    DisposableEffect(text) {
        var tts: TextToSpeech? = null
        tts = TextToSpeech(context) { status ->
            val engine = tts ?: return@TextToSpeech
            if (status == TextToSpeech.SUCCESS &&
                engine.setLanguage(Locale("mk", "MK")) >= TextToSpeech.LANG_AVAILABLE
            ) {
                engine.setAudioAttributes(
                    AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_ALARM).build()
                )
                val say = { engine.speak(text, TextToSpeech.QUEUE_FLUSH, null, "alarm"); Unit }
                speak = say
            }
        }
        onDispose { tts?.shutdown() }
    }
    return speak
}

@Preview(widthDp = 411, heightDp = 915)
@Composable
private fun AlarmPreview() = FinkiTheme {
    AlarmScreen(
        AlarmInfo("Утринска терапија", "Ве молиме земете ја вашата утринска терапија.", "medication", "09:00"),
        {}, {}, {},
    )
}