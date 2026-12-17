package com.example.alertsystem.ui

import android.content.res.Configuration
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import mk.ukim.finki.blizu.core.designsystem.FinkiDimens
import mk.ukim.finki.blizu.core.designsystem.FinkiLogo
import mk.ukim.finki.blizu.core.designsystem.FinkiPalette
import mk.ukim.finki.blizu.core.designsystem.FinkiTheme

// ───────────────────────── Мерки од дизајнот (387 × 837 px) ─────────────────────────
// Сите димензии на знакот и прстените се во „дизајн-пиксели“ и се скалираат
// според ширината на екранот, па изгледот е ист на секој уред.

private const val DESIGN_WIDTH = 387f

/** Центарот на прстените по висина: 338.5 / 837 од горе. */
private const val RING_CENTER_Y = 338.5f / 837f

/** Однос на логото на ФИНКИ (3534 × 600), ист како во FinkiLogo. */
private const val SPLASH_LOGO_ASPECT = 3534f / 600f

private class RingSpec(val radius: Float, val stroke: Float, val alpha: Float)

/** Светлите прстени, од најблискиот до најоддалечениот од знакот. */
private val LightRings = listOf(
    RingSpec(radius = 114.75f, stroke = 9f, alpha = 0.37f),
    RingSpec(radius = 151.5f, stroke = 7f, alpha = 0.25f),
    RingSpec(radius = 190.25f, stroke = 5f, alpha = 0.14f),
    RingSpec(radius = 227f, stroke = 3.5f, alpha = 0.10f),
)

private const val BADGE_RING_RADIUS = 63.75f   // сина алка (надворешен радиус 73)
private const val BADGE_RING_STROKE = 18.5f
private const val INNER_RING_RADIUS = 39.5f    // тенка алка (надворешен радиус 43)
private const val INNER_RING_STROKE = 7f

/**
 * Почетен екран на Близу: концентрични прстени, знак (рака со срце),
 * име, слоган и логото на ФИНКИ при дното.
 *
 * Користи само токени од FinkiTheme (FinkiPalette, FinkiDimens, FinkiTheme.extra,
 * MaterialTheme.typography), па ја следи светлата/темната тема.
 *
 * @param onFinished повик по [minDisplayMillis]; оставете null ако екранот го затворате
 *                   сами кога апликацијата е готова со вчитување.
 * @param animated   прстените и текстот нежно се појавуваат; со false се прикажува крајниот изглед.
 */
@Composable
fun BlizuSplashScreen(
    modifier: Modifier = Modifier,
    onFinished: (() -> Unit)? = null,
    minDisplayMillis: Long = 2500L,
    animated: Boolean = true,
    appName: String = "Близу",
    tagline: String = "Тука сме за Вас.",
) {
    val currentOnFinished by rememberUpdatedState(onFinished)
    LaunchedEffect(Unit) {
        if (currentOnFinished != null) {
            delay(minDisplayMillis)
            currentOnFinished?.invoke()
        }
    }

    // 0 = знак, 1..4 = прстени (од внатре кон надвор), последниот = текст и лого
    val reveal = remember { List(5) { Animatable(if (animated) 0f else 1f) } }
    val textReveal = remember { Animatable(if (animated) 0f else 1f) }
    LaunchedEffect(animated) {
        if (animated) {
            coroutineScope {
                reveal.forEachIndexed { i, a ->
                    launch {
                        delay(i * 110L)
                        a.animateTo(1f, tween(650))
                    }
                }
                launch {
                    delay(450)
                    textReveal.animateTo(1f, tween(700))
                }
            }
        }
    }

    val x = FinkiTheme.extra
    val ringColor = FinkiPalette.Blue
    val innerRingColor = FinkiPalette.Steel
    val iconColor = MaterialTheme.colorScheme.tertiary // Indigo (светла) / светла сина (темна)

    // Иконата (рака со срце) е нацртана во координати на зголемена скица (1 единица = 0.1 дизајн-пиксел).
    val heart = remember {
        Path().apply {
            moveTo(395f, 325f); lineTo(300f, 235f)
            quadraticTo(285f, 215f, 292f, 200f)
            quadraticTo(300f, 163f, 340f, 163f)
            quadraticTo(378f, 163f, 395f, 205f)
            quadraticTo(412f, 163f, 452f, 163f)
            quadraticTo(490f, 165f, 498f, 200f)
            quadraticTo(502f, 215f, 490f, 235f)
            close()
        }
    }
    val cuff = remember {
        Path().apply {
            moveTo(105f, 355f); lineTo(185f, 355f); lineTo(185f, 537f); lineTo(105f, 537f); close()
        }
    }
    val handTop = remember {
        Path().apply {
            moveTo(190f, 350f); lineTo(235f, 350f); lineTo(380f, 402f)
            quadraticTo(412f, 415f, 408f, 435f)
            quadraticTo(400f, 448f, 385f, 447f)
        }
    }
    val handBottom = remember {
        Path().apply {
            moveTo(292f, 437f)
            quadraticTo(310f, 445f, 340f, 448f)
            lineTo(480f, 460f)
            quadraticTo(515f, 470f, 505f, 497f)
            quadraticTo(500f, 508f, 480f, 512f)
            lineTo(350f, 553f); lineTo(195f, 512f)
        }
    }

    Surface(modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        BoxWithConstraints(Modifier.fillMaxSize()) {
            val u = maxWidth / DESIGN_WIDTH // dp по еден дизајн-пиксел

            // ── Прстени + знак ──
            Canvas(Modifier.fillMaxSize()) {
                val s = size.width / DESIGN_WIDTH
                val center = Offset(size.width / 2f, size.height * RING_CENTER_Y)

                LightRings.forEachIndexed { i, ring ->
                    val p = reveal[i + 1].value
                    drawCircle(
                        color = ringColor.copy(alpha = ring.alpha * p),
                        radius = ring.radius * s * (0.9f + 0.1f * p),
                        center = center,
                        style = Stroke(width = ring.stroke * s),
                    )
                }

                val m = reveal[0].value
                drawCircle(
                    color = ringColor.copy(alpha = m),
                    radius = BADGE_RING_RADIUS * s,
                    center = center,
                    style = Stroke(width = BADGE_RING_STROKE * s),
                )
                drawCircle(
                    color = innerRingColor.copy(alpha = m),
                    radius = INNER_RING_RADIUS * s,
                    center = center,
                    style = Stroke(width = INNER_RING_STROKE * s),
                )

                withTransform({
                    translate(center.x - 30.5f * s, center.y - 34.5f * s)
                    scale(s / 10f, s / 10f, pivot = Offset.Zero)
                }) {
                    val style = Stroke(width = 40f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                    val c = iconColor.copy(alpha = m)
                    drawPath(heart, c, style = style)
                    drawPath(cuff, c, style = style)
                    drawPath(handTop, c, style = style)
                    drawPath(handBottom, c, style = style)
                }
            }

            // ── Име, слоган и лого (прикачени на дното, како во дизајнот) ──
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = u * 58f - FinkiDimens.Space3) // 58px од дното до логото; 12dp е плочката
                    .graphicsLayer { alpha = textReveal.value },
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = appName,
                    style = MaterialTheme.typography.displaySmall,
                    color = MaterialTheme.colorScheme.onBackground,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.semantics { heading() },
                )
                Spacer(Modifier.height(FinkiDimens.Space2))
                Text(
                    text = tagline,
                    style = MaterialTheme.typography.bodyLarge,
                    color = x.inkMuted,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(u * 74f - FinkiDimens.Space3))
                FinkiLogo(
                    imageModifier = Modifier
                        .width(u * 255f) // логото е 66% од ширината на екранот
                        .aspectRatio(SPLASH_LOGO_ASPECT),
                )
            }
        }
    }
}


@Preview(name = "Близу splash – светла", widthDp = 387, heightDp = 837)
@Preview(
    name = "Близу splash – темна",
    widthDp = 387,
    heightDp = 837,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Composable
private fun BlizuSplashScreenPreview() = FinkiTheme { BlizuSplashScreen(animated = false) }