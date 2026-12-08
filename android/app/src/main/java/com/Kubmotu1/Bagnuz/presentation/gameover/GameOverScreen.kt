package com.Kubmotu1.Bagnuz.presentation.gameover

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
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
import com.Kubmotu1.Bagnuz.core.config.GameConfig
import com.Kubmotu1.Bagnuz.core.di.ServiceLocator
import com.Kubmotu1.Bagnuz.core.theme.SonarPalette
import com.Kubmotu1.Bagnuz.core.ui.BOARD_FRAME
import com.Kubmotu1.Bagnuz.core.ui.GlassTile
import com.Kubmotu1.Bagnuz.core.ui.PrimaryButton
import com.Kubmotu1.Bagnuz.core.ui.ScreenBackground
import com.Kubmotu1.Bagnuz.core.ui.SecondaryButton
import com.Kubmotu1.Bagnuz.core.ui.SectionTitle
import com.Kubmotu1.Bagnuz.core.ui.SonarBoard
import com.Kubmotu1.Bagnuz.core.ui.StatCard
import com.Kubmotu1.Bagnuz.data.sample.SampleData
import com.Kubmotu1.Bagnuz.domain.model.ProofKind
import com.Kubmotu1.Bagnuz.domain.model.RoundOutcome
import com.Kubmotu1.Bagnuz.domain.model.RoundSummary

@Composable
fun GameOverScreen(
    summary: RoundSummary,
    onPlayAgain: (Int, Int) -> Unit,
    onMenu: () -> Unit
) {
    val resultViewModel: GameOverViewModel = viewModel(
        key = "result-${summary.level}-${summary.attempt}",
        factory = ServiceLocator.resultFactory(summary)
    )
    val state by resultViewModel.state.collectAsStateWithLifecycle()

    GameOverContent(
        state = state,
        onProof = { resultViewModel.toggleProof() },
        onPlayAgain = onPlayAgain,
        onMenu = onMenu
    )
}

private data class StatSpec(val label: String, val value: String, val accent: Color, val sprite: Int)

@Composable
private fun GameOverContent(
    state: GameOverUiState,
    onProof: () -> Unit,
    onPlayAgain: (Int, Int) -> Unit,
    onMenu: () -> Unit
) {
    val summary = state.summary
    val cleared = summary.outcome == RoundOutcome.ALL_LOGGED
    var entered by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        entered = true
    }

    val headlineScale by animateFloatAsState(
        targetValue = if (entered) 1f else 0.82f,
        animationSpec = spring(dampingRatio = 0.55f, stiffness = Spring.StiffnessLow),
        label = "headline"
    )
    val shownScore by animateIntAsState(
        targetValue = if (entered) summary.score else 0,
        animationSpec = tween(900),
        label = "score"
    )

    val rankLabel = stringResource(SampleData.rankNameRes(summary.rank))
    val statRow = listOfNotNull(
        if (summary.marksMade > 0) {
            StatSpec(
                label = stringResource(R.string.stat_accuracy),
                value = stringResource(R.string.percent_fmt, state.accuracy),
                accent = SonarPalette.Structure,
                sprite = 0
            )
        } else {
            null
        },
        if (summary.pulsesUsed > 0) {
            StatSpec(
                label = stringResource(R.string.stat_pulses),
                value = summary.pulsesUsed.toString(),
                accent = SonarPalette.Accent,
                sprite = 0
            )
        } else {
            null
        },
        StatSpec(
            label = stringResource(R.string.stat_rank),
            value = rankLabel,
            accent = SonarPalette.AccentWarm,
            sprite = R.drawable.sprite_5
        )
    )

    ScreenBackground(
        overlay = if (cleared) SonarPalette.winOverlay else SonarPalette.lossOverlay,
        blob = if (cleared) {
            SonarPalette.AccentWarm.copy(alpha = 0.14f)
        } else {
            SonarPalette.Structure.copy(alpha = 0.1f)
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 16.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    modifier = Modifier.size(72.dp),
                    shape = CircleShape,
                    color = SonarPalette.Glass.copy(alpha = 0.7f),
                    border = BorderStroke(
                        1.5.dp,
                        if (cleared) SonarPalette.Accent else SonarPalette.SurfaceDeepest
                    )
                ) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(
                                if (cleared) R.drawable.sprite_1 else R.drawable.sprite_4
                            ),
                            contentDescription = null,
                            modifier = Modifier.size(46.dp),
                            contentScale = ContentScale.Fit
                        )
                    }
                }
                Spacer(modifier = Modifier.size(14.dp))
                Text(
                    text = when (summary.outcome) {
                        RoundOutcome.ALL_LOGGED -> stringResource(R.string.result_all_logged)
                        RoundOutcome.PROBES_SPENT -> stringResource(R.string.result_probes_spent)
                        RoundOutcome.ABANDONED -> stringResource(R.string.result_abandoned)
                    },
                    style = MaterialTheme.typography.displaySmall.copy(fontSize = 24.sp),
                    color = SonarPalette.TextPrimary,
                    modifier = Modifier
                        .weight(1f)
                        .graphicsLayer {
                            scaleX = headlineScale
                            scaleY = headlineScale
                        }
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            GlassTile(modifier = Modifier.fillMaxWidth(), radius = 20.dp, alpha = 0.78f) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            text = shownScore.toString(),
                            style = MaterialTheme.typography.displayLarge.copy(fontSize = 40.sp),
                            color = SonarPalette.Structure
                        )
                        Spacer(modifier = Modifier.weight(1f))
                        SectionTitle(
                            text = stringResource(R.string.section_breakdown),
                            modifier = Modifier.padding(bottom = 6.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = stringResource(R.string.score_shelters_fmt, summary.sheltersFound),
                        style = MaterialTheme.typography.bodyLarge,
                        color = SonarPalette.TextSecondary
                    )
                    if (summary.cleanReads > 0) {
                        Text(
                            text = stringResource(R.string.score_clean_fmt, summary.cleanReads),
                            style = MaterialTheme.typography.bodyLarge,
                            color = SonarPalette.TextSecondary
                        )
                    }
                    if (summary.probesLeft > 0) {
                        Text(
                            text = stringResource(R.string.score_probes_fmt, summary.probesLeft),
                            style = MaterialTheme.typography.bodyLarge,
                            color = SonarPalette.TextSecondary
                        )
                    }
                }
            }

            if (statRow.size >= 2) {
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(96.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    statRow.forEach { spec ->
                        StatCard(
                            label = spec.label,
                            value = spec.value,
                            accent = spec.accent,
                            spriteRes = spec.sprite,
                            spriteDescription = if (spec.sprite == 0) null else {
                                stringResource(R.string.cd_gauge)
                            },
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SectionTitle(
                    text = stringResource(R.string.section_proof),
                    modifier = Modifier.weight(1f)
                )
                SecondaryButton(
                    text = if (state.showProof) {
                        stringResource(R.string.hide_proof)
                    } else {
                        stringResource(R.string.show_proof)
                    },
                    onClick = onProof,
                    height = 48.dp,
                    radius = 14.dp,
                    style = MaterialTheme.typography.titleSmall.copy(fontSize = 12.sp)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.TopCenter
                ) {
                    val boardMax = minOf(maxWidth, maxHeight)
                    val units = ((boardMax - BOARD_FRAME * 2).value / GameConfig.COLS)
                        .toInt()
                        .coerceAtLeast(8)
                    SonarBoard(
                        board = summary.board,
                        tile = units.dp,
                        showProof = state.showProof,
                        pulseToken = 0,
                        pulseBeacon = -1,
                        pulseDistance = 0,
                        shakeToken = 0,
                        interactive = false,
                        onCellTap = { }
                    )
                }

                if (state.showProof) {
                    summary.board.proof.take(1).forEach { entry ->
                        Text(
                            text = stringResource(R.string.proof_cell_fmt, entry.cell.label),
                            style = MaterialTheme.typography.labelSmall,
                            color = SonarPalette.Structure,
                            textAlign = TextAlign.Center
                        )
                        entry.lines.take(2).forEach { line ->
                            Text(
                                text = when (line.kind) {
                                    ProofKind.ON_BAND -> stringResource(
                                        R.string.proof_on_band_fmt,
                                        line.beaconId + 1,
                                        line.distance
                                    )

                                    ProofKind.CLEARS -> stringResource(
                                        R.string.proof_clears_fmt,
                                        line.beaconId + 1,
                                        line.distance
                                    )

                                    ProofKind.MISSED -> stringResource(R.string.proof_missed)
                                },
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                color = SonarPalette.TextSecondary,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            PrimaryButton(
                text = stringResource(R.string.play_again),
                onClick = { onPlayAgain(state.nextLevel, state.nextAttempt) },
                modifier = Modifier.fillMaxWidth(),
                iconRes = R.drawable.ic_refresh,
                height = 60.dp,
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Black
                )
            )

            Spacer(modifier = Modifier.height(10.dp))

            SecondaryButton(
                text = stringResource(R.string.menu),
                onClick = onMenu,
                modifier = Modifier.fillMaxWidth(),
                spriteRes = R.drawable.icon_home,
                height = 48.dp
            )

            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}
