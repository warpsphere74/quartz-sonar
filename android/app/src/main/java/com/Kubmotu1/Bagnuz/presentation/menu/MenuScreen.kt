package com.Kubmotu1.Bagnuz.presentation.menu

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.Kubmotu1.Bagnuz.R
import com.Kubmotu1.Bagnuz.core.di.ServiceLocator
import com.Kubmotu1.Bagnuz.core.theme.SonarPalette
import com.Kubmotu1.Bagnuz.core.ui.GlassTile
import com.Kubmotu1.Bagnuz.core.ui.HintLine
import com.Kubmotu1.Bagnuz.core.ui.PrimaryButton
import com.Kubmotu1.Bagnuz.core.ui.ScreenBackground
import com.Kubmotu1.Bagnuz.core.ui.SecondaryButton
import com.Kubmotu1.Bagnuz.core.ui.StatCard

@Composable
fun MenuScreen(
    onPlay: (Int, Int) -> Unit,
    onHowToPlay: () -> Unit
) {
    val menuViewModel: MenuViewModel = viewModel(factory = ServiceLocator.factory())
    val state by menuViewModel.state.collectAsStateWithLifecycle()

    DisposableEffect(Unit) {
        menuViewModel.refresh()
        onDispose { }
    }

    MenuContent(state = state, onPlay = onPlay, onHowToPlay = onHowToPlay)
}

private data class StatSpec(val label: String, val value: String, val accent: Color)

@Composable
private fun MenuContent(
    state: MenuUiState,
    onPlay: (Int, Int) -> Unit,
    onHowToPlay: () -> Unit
) {
    var entered by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        entered = true
    }

    val rowAAlpha by animateFloatAsState(
        targetValue = if (entered) 1f else 0f,
        animationSpec = tween(320, delayMillis = 70),
        label = "rowA"
    )
    val rowBAlpha by animateFloatAsState(
        targetValue = if (entered) 1f else 0f,
        animationSpec = tween(320, delayMillis = 140),
        label = "rowB"
    )
    val rowCAlpha by animateFloatAsState(
        targetValue = if (entered) 1f else 0f,
        animationSpec = tween(320, delayMillis = 210),
        label = "rowC"
    )

    val sheltersSpec = StatSpec(
        label = stringResource(R.string.stat_shelters),
        value = state.sheltersLogged.toString(),
        accent = SonarPalette.AccentWarm
    )
    val cleanSpec = StatSpec(
        label = stringResource(R.string.stat_clean_reads),
        value = state.cleanReads.toString(),
        accent = SonarPalette.Accent
    )
    val accuracySpec = StatSpec(
        label = stringResource(R.string.stat_accuracy),
        value = stringResource(R.string.percent_fmt, state.accuracy),
        accent = SonarPalette.Structure
    )
    val statRow = listOfNotNull(
        if (state.sheltersLogged > 0) sheltersSpec else null,
        if (state.cleanReads > 0) cleanSpec else null,
        if (state.accuracy > 0) accuracySpec else null
    )

    ScreenBackground(overlay = SonarPalette.menuOverlay) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 16.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(72.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.menu_title),
                        style = MaterialTheme.typography.headlineMedium,
                        color = SonarPalette.TextPrimary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = stringResource(R.string.menu_subtitle),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 10.sp,
                            letterSpacing = 4.sp
                        ),
                        color = SonarPalette.TextSecondary
                    )
                }
                GlassTile(modifier = Modifier.size(44.dp), radius = 14.dp) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(R.drawable.icon_home),
                            contentDescription = null,
                            modifier = Modifier.size(24.dp),
                            contentScale = ContentScale.Fit
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(168.dp)
                    .alpha(rowAAlpha)
            ) {
                PrimaryButton(
                    text = stringResource(R.string.play),
                    onClick = { onPlay(state.level, state.attempt) },
                    modifier = Modifier
                        .weight(0.62f)
                        .fillMaxHeight(),
                    iconRes = R.drawable.ic_play,
                    height = 168.dp,
                    overlay = {
                        Image(
                            painter = painterResource(R.drawable.sprite_5),
                            contentDescription = stringResource(R.string.cd_gauge),
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(end = 10.dp, bottom = 10.dp)
                                .size(64.dp),
                            contentScale = ContentScale.Fit,
                            alpha = 0.85f
                        )
                        Text(
                            text = stringResource(
                                R.string.menu_level_fmt,
                                state.level,
                                state.shelterCount
                            ),
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = SonarPalette.TextInverse.copy(alpha = 0.85f),
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(start = 16.dp, bottom = 16.dp)
                        )
                    }
                )

                Spacer(modifier = Modifier.size(12.dp))

                Column(
                    modifier = Modifier
                        .weight(0.38f)
                        .fillMaxHeight()
                ) {
                    StatCard(
                        label = stringResource(R.string.stat_best_level),
                        value = state.bestLevel.toString(),
                        accent = SonarPalette.Accent,
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                    )
                    if (state.bestScore > 0) {
                        Spacer(modifier = Modifier.height(12.dp))
                        StatCard(
                            label = stringResource(R.string.stat_best_score),
                            value = state.bestScore.toString(),
                            accent = SonarPalette.Structure,
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                        )
                    }
                }
            }

            if (statRow.size >= 2) {
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(92.dp)
                        .alpha(rowBAlpha),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    statRow.forEach { spec ->
                        StatCard(
                            label = spec.label,
                            value = spec.value,
                            accent = spec.accent,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            SecondaryButton(
                text = stringResource(R.string.how_to_play),
                onClick = onHowToPlay,
                modifier = Modifier
                    .fillMaxWidth()
                    .alpha(rowCAlpha),
                iconRes = R.drawable.ic_info,
                height = 76.dp,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            )

            Spacer(modifier = Modifier.weight(1f))

            HintLine(
                text = stringResource(R.string.menu_footer),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp)
            )
        }
    }
}
