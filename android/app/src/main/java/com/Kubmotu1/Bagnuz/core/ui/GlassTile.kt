package com.Kubmotu1.Bagnuz.core.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.Kubmotu1.Bagnuz.core.theme.SonarPalette

@Composable
fun GlassTile(
    modifier: Modifier = Modifier,
    radius: Dp = 18.dp,
    alpha: Float = 0.72f,
    border: Color = SonarPalette.SurfaceDeepest,
    elevation: Dp = 2.dp,
    content: @Composable BoxScope.() -> Unit
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(radius),
        color = SonarPalette.Glass.copy(alpha = alpha),
        border = BorderStroke(1.dp, border),
        shadowElevation = elevation
    ) {
        Box(content = content)
    }
}
