package com.Kubmotu1.Bagnuz.core.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import com.Kubmotu1.Bagnuz.core.theme.SonarPalette

@Composable
fun HintLine(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = SonarPalette.TextSecondary
) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelSmall,
        color = color,
        textAlign = TextAlign.Center,
        modifier = modifier
    )
}
