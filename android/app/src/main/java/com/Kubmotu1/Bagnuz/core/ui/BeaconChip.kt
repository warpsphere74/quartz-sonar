package com.Kubmotu1.Bagnuz.core.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.Kubmotu1.Bagnuz.core.theme.SonarPalette

@Composable
fun BeaconChip(
    tag: String,
    reading: String,
    accent: Color,
    active: Boolean,
    description: String,
    state: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .height(48.dp)
            .clickable { onClick() }
            .semantics {
                contentDescription = description
                stateDescription = state
            },
        shape = RoundedCornerShape(12.dp),
        color = if (active) accent.copy(alpha = 0.16f) else SonarPalette.Glass.copy(alpha = 0.42f),
        border = BorderStroke(1.5.dp, if (active) accent else SonarPalette.SurfaceDeepest)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 6.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = tag,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = if (active) accent else SonarPalette.TextSecondary
                )
                Text(
                    text = reading,
                    style = MaterialTheme.typography.titleSmall.copy(fontSize = 14.sp),
                    color = if (active) SonarPalette.TextPrimary else SonarPalette.TextSecondary.copy(alpha = 0.6f)
                )
            }
        }
    }
}
