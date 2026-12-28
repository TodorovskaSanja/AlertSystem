package com.example.alertsystem.ui.components

import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp

// One-line text that shrinks its font until it fits, instead of wrapping.
@Composable
fun FitText(
    text: String,
    modifier: Modifier = Modifier,
    style: TextStyle = LocalTextStyle.current,
    color: Color = Color.Unspecified,
    fontWeight: FontWeight? = null,
    textAlign: TextAlign? = null,
    minFontSize: TextUnit = 14.sp,
) {
    var scaled by remember(text, style) { mutableStateOf(style) }
    var ready by remember(text, style) { mutableStateOf(false) }

    Text(
        text = text,
        modifier = modifier.drawWithContent { if (ready) drawContent() },  // hide the in-between sizes
        style = scaled,
        color = color,
        fontWeight = fontWeight,
        textAlign = textAlign,
        maxLines = 1,
        softWrap = false,
        onTextLayout = { result ->
            if (result.didOverflowWidth && scaled.fontSize.value * 0.92f >= minFontSize.value) {
                scaled = scaled.copy(
                    fontSize = scaled.fontSize * 0.92f,
                    lineHeight = if (scaled.lineHeight.isSp) scaled.lineHeight * 0.92f else scaled.lineHeight,
                )
            } else {
                ready = true
            }
        },
    )
}
