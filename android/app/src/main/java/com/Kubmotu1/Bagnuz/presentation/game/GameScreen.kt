package com.Kubmotu1.Bagnuz.presentation.game

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.Kubmotu1.Bagnuz.R
import com.Kubmotu1.Bagnuz.core.config.GameConfig
import com.Kubmotu1.Bagnuz.core.di.ServiceLocator
import com.Kubmotu1.Bagnuz.core.theme.SonarPalette
import com.Kubmotu1.Bagnuz.core.ui.BOARD_FRAME
import com.Kubmotu1.Bagnuz.core.ui.BeaconChip
import com.Kubmotu1.Bagnuz.core.ui.HintLine
import com.Kubmotu1.Bagnuz.core.ui.PrimaryButton
import com.Kubmotu1.Bagnuz.core.ui.ProbeGauge
import com.Kubmotu1.Bagnuz.core.ui.ScreenBackground
import com.Kubmotu1.Bagnuz.core.ui.SecondaryButton
import com.Kubmotu1.Bagnuz.core.ui.SonarBoard
import com.Kubmotu1.Bagnuz.core.ui.beaconColor
import com.Kubmotu1.Bagnuz.domain.model.Cell
import com.Kubmotu1.Bagnuz.domain.model.RoundSummary
import com.Kubmotu1.Bagnuz.presentation.dialog.PauseDialog

@Composable
fun GameScreen(
    level: Int,
    attempt: Int,
    onFinished: (RoundSummary) -> Unit,
    onMenu: () -> Unit
) {
    val gameViewModel: GameViewModel = viewModel(
        key = "round-$level-$attempt",
        factory = ServiceLocator.roundFactory(level, attempt)
    )
    val state by gameViewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        gameViewModel.events.collect { summary ->
            onFinished(summary)
        }
    }

    DisposableEffect(Unit) {
        gameViewModel.resume()
        onDispose { gameViewModel.pause() }
    }

    GameContent(
        state = state,
        onCellTap = { cell -> gameViewModel.onCellTap(cell) },
        onChipTap = { id -> gameViewModel.onChipTap(id) },
        onMode = { mode -> gameViewModel.setMode(mode) },
        onDeepScan = { gameViewModel.armDeepScan() },
        onProof = { gameViewModel.toggleProof() },
        onPause = { gameViewModel.openPause() },
        onResume = { gameViewModel.closePause() },
        onMenu = onMenu
    )
}

@Composable
private fun GameContent(
    state: GameUiState,
    onCellTap: (Cell) -> Unit,
    onChipTap: (Int) -> Unit,
    onMode: (Mode) -> Unit,
    onDeepScan: () -> Unit,
    onProof: () -> Unit,
    onPause: () -> Unit,
    onResume: () -> Unit,
    onMenu: () -> Unit
) {
    val activeLabel = stringResource(R.string.sd_active)
    val inactiveLabel = stringResource(R.string.sd_inactive)
    val usedLabel = stringResource(R.string.sd_already_used)
    val alreadyReadLabel = stringResource(R.string.sd_already_read)
    val unknownLabel = stringResource(R.string.sd_unknown)

    ScreenBackground(overlay = SonarPalette.gameOverlay) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(72.dp),
                shape = RoundedCornerShape(bottomStart = 18.dp, bottomEnd = 18.dp),
                color = SonarPalette.Glass.copy(alpha = 0.66f),
                border = BorderStroke(1.dp, SonarPalette.SurfaceDeepest)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onPause,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Image(
                            painter = painterResource(R.drawable.icon_pause),
                            contentDescription = stringResource(R.string.cd_pause),
                            modifier = Modifier.size(24.dp),
                            contentScale = ContentScale.Fit
                        )
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = stringResource(R.string.level_fmt, state.level),
                            style = MaterialTheme.typography.titleMedium.copy(fontSize = 16.sp),
                            color = SonarPalette.TextPrimary
                        )
                        Text(
                            text = stringResource(R.string.seed_fmt, state.seed),
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 10.sp,
                                letterSpacing = 1.sp
                            ),
                            color = SonarPalette.TextSecondary
                        )
                    }
                    ProbeGauge(
                        value = stringResource(
                            R.string.probe_fmt,
                            state.probesLeft,
                            state.probesTotal
                        ),
                        label = stringResource(R.string.stat_probes),
                        description = stringResource(
                            R.string.cd_probes_fmt,
                            state.probesLeft,
                            state.probesTotal
                        ),
                        iconRes = R.drawable.ic_probe,
                        low = state.probesLeft in 3..4,
                        critical = state.probesLeft <= 2
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .padding(horizontal = 16.dp),
                contentAlignment = Alignment.Center
            ) {
                if (!state.hasReadings) {
                    HintLine(
                        text = stringResource(R.string.readout_empty),
                        modifier = Modifier.fillMaxWidth()
                    )
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        state.beacons.forEach { beacon ->
                            val reading = when {
                                beacon.area >= 0 && beacon.reading < 0 -> stringResource(
                                    R.string.beacon_area_fmt,
                                    beacon.area
                                )

                                beacon.reading >= 0 -> stringResource(
                                    R.string.beacon_reading_fmt,
                                    beacon.reading
                                )

                                else -> stringResource(R.string.beacon_unknown)
                            }
                            BeaconChip(
                                tag = stringResource(R.string.beacon_tag_fmt, beacon.id + 1),
                                reading = reading,
                                accent = beaconColor(beacon.id),
                                active = beacon.reading >= 0,
                                description = stringResource(
                                    R.string.cd_beacon_fmt,
                                    beacon.id + 1
                                ),
                                state = if (beacon.enabled) unknownLabel else alreadyReadLabel,
                                onClick = { onChipTap(beacon.id) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.TopCenter
            ) {
                val boardMax = minOf(
                    maxWidth - 32.dp,
                    GameConfig.BOARD_MAX_DP.dp,
                    maxHeight
                )
                val units = ((boardMax - BOARD_FRAME * 2).value / GameConfig.COLS)
                    .toInt()
                    .coerceAtLeast(8)
                SonarBoard(
                    board = state.board,
                    tile = units.dp,
                    showProof = state.showProof,
                    pulseToken = state.pulseToken,
                    pulseBeacon = state.pulseBeacon,
                    pulseDistance = state.pulseDistance,
                    shakeToken = state.shakeToken,
                    interactive = state.phase != Phase.FINISHED,
                    onCellTap = onCellTap
                )
            }

            Spacer(modifier = Modifier.height(172.dp))
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .safeDrawingPadding()
                .padding(horizontal = 16.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            AnimatedVisibility(
                visible = state.toast != null,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = SonarPalette.Structure.copy(alpha = 0.92f)
                ) {
                    Text(
                        text = when (state.toast) {
                            ToastKind.CLEAN_READ -> stringResource(R.string.toast_clean_read)
                            ToastKind.COLD_RETURN -> stringResource(R.string.toast_cold_return)
                            else -> stringResource(R.string.toast_refused)
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = SonarPalette.TextInverse,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            HintLine(
                text = when {
                    state.driftWarning -> stringResource(R.string.drift_warning)
                    state.deepScanArmed -> stringResource(R.string.hint_deep_scan)
                    state.mode == Mode.MARK -> stringResource(R.string.hint_mark)
                    else -> stringResource(R.string.hint_pulse)
                },
                modifier = Modifier.fillMaxWidth(),
                color = if (state.driftWarning) SonarPalette.Danger else SonarPalette.TextSecondary
            )

            Spacer(modifier = Modifier.height(8.dp))

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                color = SonarPalette.Glass.copy(alpha = 0.9f),
                border = BorderStroke(1.dp, SonarPalette.SurfaceDeepest),
                shadowElevation = 10.dp
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        ModeButton(
                            text = stringResource(R.string.pulse),
                            active = state.mode == Mode.PULSE,
                            accent = SonarPalette.Accent,
                            stateLabel = if (state.mode == Mode.PULSE) activeLabel else inactiveLabel,
                            onClick = { onMode(Mode.PULSE) },
                            modifier = Modifier.weight(1f)
                        )
                        ModeButton(
                            text = stringResource(R.string.mark),
                            active = state.mode == Mode.MARK,
                            accent = SonarPalette.AccentWarm,
                            stateLabel = if (state.mode == Mode.MARK) activeLabel else inactiveLabel,
                            onClick = { onMode(Mode.MARK) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        SecondaryButton(
                            text = stringResource(R.string.deep_scan),
                            onClick = onDeepScan,
                            modifier = Modifier
                                .weight(1f)
                                .semantics {
                                    stateDescription =
                                        if (state.deepScanUsed) usedLabel else activeLabel
                                },
                            enabled = !state.deepScanUsed,
                            height = 48.dp,
                            radius = 14.dp,
                            style = MaterialTheme.typography.titleSmall.copy(fontSize = 12.sp)
                        )
                        SecondaryButton(
                            text = if (state.showProof) {
                                stringResource(R.string.hide_proof)
                            } else {
                                stringResource(R.string.explain)
                            },
                            onClick = onProof,
                            modifier = Modifier
                                .weight(1f)
                                .semantics {
                                    stateDescription =
                                        if (state.showProof) activeLabel else inactiveLabel
                                },
                            height = 48.dp,
                            radius = 14.dp,
                            style = MaterialTheme.typography.titleSmall.copy(fontSize = 12.sp)
                        )
                        SecondaryButton(
                            text = stringResource(R.string.menu),
                            onClick = onMenu,
                            modifier = Modifier.weight(1f),
                            height = 48.dp,
                            radius = 14.dp,
                            style = MaterialTheme.typography.titleSmall.copy(fontSize = 12.sp)
                        )
                    }
                }
            }
        }

        if (state.pauseOpen) {
            PauseDialog(onResume = onResume, onMenu = onMenu)
        }
    }
}

@Composable
private fun ModeButton(
    text: String,
    active: Boolean,
    accent: Color,
    stateLabel: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (active) {
        PrimaryButton(
            text = text,
            onClick = onClick,
            modifier = modifier.semantics { stateDescription = stateLabel },
            height = 48.dp,
            radius = 14.dp,
            style = MaterialTheme.typography.titleMedium.copy(
                fontSize = 15.sp,
                fontWeight = FontWeight.Black
            ),
            gradient = listOf(accent, SonarPalette.Structure)
        )
    } else {
        SecondaryButton(
            text = text,
            onClick = onClick,
            modifier = modifier.semantics { stateDescription = stateLabel },
            height = 48.dp,
            radius = 14.dp,
            accent = accent,
            style = MaterialTheme.typography.titleMedium.copy(fontSize = 15.sp)
        )
    }
}
