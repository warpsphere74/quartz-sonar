package com.Kubmotu1.Bagnuz.core.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.Kubmotu1.Bagnuz.core.theme.SonarPalette

@Composable
fun SectionTitle(
    text: String,
    modifier: Modifier = Modifier,
    accent: Color = SonarPalette.Accent
) {
    Column(modifier = modifier) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = SonarPalette.TextSecondary
        )
        Spacer(modifier = Modifier.height(4.dp))
        Spacer(
            modifier = Modifier
                .width(34.dp)
                .height(2.dp)
                .background(accent, RoundedCornerShape(1.dp))
        )
    }
}
