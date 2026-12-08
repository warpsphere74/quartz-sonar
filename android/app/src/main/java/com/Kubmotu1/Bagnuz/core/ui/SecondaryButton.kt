package com.Kubmotu1.Bagnuz.core.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.Kubmotu1.Bagnuz.core.theme.SonarPalette

@Composable
fun SecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    iconRes: Int = 0,
    spriteRes: Int = 0,
    enabled: Boolean = true,
    height: Dp = 48.dp,
    radius: Dp = 18.dp,
    accent: Color = SonarPalette.Accent,
    style: TextStyle = MaterialTheme.typography.titleMedium
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.height(height),
        enabled = enabled,
        shape = RoundedCornerShape(radius),
        border = BorderStroke(1.5.dp, if (enabled) accent else SonarPalette.SurfaceDeep),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = SonarPalette.Glass.copy(alpha = 0.5f),
            contentColor = SonarPalette.Structure,
            disabledContainerColor = SonarPalette.Glass.copy(alpha = 0.25f),
            disabledContentColor = SonarPalette.SurfaceDeepest
        )
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (spriteRes != 0) {
                Image(
                    painter = painterResource(spriteRes),
                    contentDescription = null,
                    modifier = Modifier.size(24.dp),
                    contentScale = ContentScale.Fit
                )
                Spacer(modifier = Modifier.size(8.dp))
            } else if (iconRes != 0) {
                Icon(
                    painter = painterResource(iconRes),
                    contentDescription = null,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.size(8.dp))
            }
            Text(text = text, style = style)
        }
    }
}
