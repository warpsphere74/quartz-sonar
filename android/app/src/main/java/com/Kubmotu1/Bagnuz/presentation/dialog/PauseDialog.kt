package com.Kubmotu1.Bagnuz.presentation.dialog

import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.Kubmotu1.Bagnuz.R
import com.Kubmotu1.Bagnuz.core.theme.SonarPalette
import com.Kubmotu1.Bagnuz.core.ui.PrimaryButton
import com.Kubmotu1.Bagnuz.core.ui.SecondaryButton

@Composable
fun PauseDialog(
    onResume: () -> Unit,
    onMenu: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onResume,
        shape = RoundedCornerShape(22.dp),
        containerColor = SonarPalette.Background,
        title = {
            Text(
                text = stringResource(R.string.pause_title),
                style = MaterialTheme.typography.headlineMedium,
                color = SonarPalette.Structure
            )
        },
        text = {
            Text(
                text = stringResource(R.string.pause_body),
                style = MaterialTheme.typography.bodyLarge,
                color = SonarPalette.TextSecondary
            )
        },
        confirmButton = {
            PrimaryButton(
                text = stringResource(R.string.resume),
                onClick = onResume,
                modifier = Modifier.width(132.dp),
                height = 48.dp,
                radius = 16.dp,
                style = MaterialTheme.typography.titleMedium
            )
        },
        dismissButton = {
            SecondaryButton(
                text = stringResource(R.string.menu),
                onClick = onMenu,
                modifier = Modifier.width(110.dp),
                height = 48.dp,
                radius = 16.dp
            )
        }
    )
}
