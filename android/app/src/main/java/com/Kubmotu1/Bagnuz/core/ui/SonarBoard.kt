package com.Kubmotu1.Bagnuz.core.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.Kubmotu1.Bagnuz.R
import com.Kubmotu1.Bagnuz.core.config.GameConfig
import com.Kubmotu1.Bagnuz.core.theme.SonarPalette
import com.Kubmotu1.Bagnuz.domain.model.BoardView
import com.Kubmotu1.Bagnuz.domain.model.Cell
import com.Kubmotu1.Bagnuz.domain.model.CellState
import com.Kubmotu1.Bagnuz.domain.model.CellView
import com.Kubmotu1.Bagnuz.domain.model.ProofKind
import kotlin.math.PI
import kotlin.math.sin

val BOARD_FRAME: Dp = (GameConfig.BOARD_PAD_DP + GameConfig.BOARD_BORDER_DP).dp

fun beaconColor(id: Int): Color =
    SonarPalette.beaconColors[id.coerceIn(0, SonarPalette.beaconColors.size - 1)]

@Composable
fun SonarBoard(
    board: BoardView,
    tile: Dp,
    showProof: Boolean,
    pulseToken: Int,
    pulseBeacon: Int,
    pulseDistance: Int,
    shakeToken: Int,
    interactive: Boolean,
    onCellTap: (Cell) -> Unit,
    modifier: Modifier = Modifier
) {
    val boardSize = tile * board.cols + BOARD_FRAME * 2
    val pulse = remember { Animatable(0f) }
    val shake = remember { Animatable(0f) }
    val beaconCenters = remember(board) {
        board.cells.filter { it.beaconId >= 0 }.associate { it.beaconId to it.cell }
    }

    LaunchedEffect(pulseToken) {
        if (pulseToken > 0) {
            pulse.snapTo(0f)
            pulse.animateTo(1f, tween(durationMillis = 420, easing = FastOutSlowInEasing))
        }
    }
    LaunchedEffect(shakeToken) {
        if (shakeToken > 0) {
            shake.snapTo(0f)
            shake.animateTo(1f, tween(durationMillis = 140))
        }
    }

    Surface(
        modifier = modifier
            .size(boardSize)
            .graphicsLayer {
                translationX = sin(shake.value * 3f * PI.toFloat()) * 6.dp.toPx()
            },
        shape = RoundedCornerShape(20.dp),
        color = SonarPalette.Glass.copy(alpha = 0.58f),
        border = BorderStroke(2.dp, SonarPalette.Structure.copy(alpha = 0.35f)),
        shadowElevation = 6.dp
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier.padding(BOARD_FRAME),
                verticalArrangement = Arrangement.Top
            ) {
                for (row in 0 until board.rows) {
                    Row {
                        for (col in 0 until board.cols) {
                            BoardCell(
                                view = board.cells[row * board.cols + col],
                                tile = tile,
                                showProof = showProof,
                                interactive = interactive,
                                onCellTap = onCellTap
                            )
                        }
                    }
                }
            }
            Canvas(modifier = Modifier.fillMaxSize()) {
                val framePx = BOARD_FRAME.toPx()
                val tilePx = tile.toPx()
                val thin = 1.5.dp.toPx()
                val bracket = 14.dp.toPx()
                val inset = 10.dp.toPx()
                val accent = SonarPalette.Accent

                fun centerOf(cell: Cell): Offset = Offset(
                    framePx + (cell.col + 0.5f) * tilePx,
                    framePx + (cell.row + 0.5f) * tilePx
                )

                drawLine(accent, Offset(inset, inset), Offset(inset + bracket, inset), thin)
                drawLine(accent, Offset(inset, inset), Offset(inset, inset + bracket), thin)
                drawLine(
                    accent,
                    Offset(size.width - inset, inset),
                    Offset(size.width - inset - bracket, inset),
                    thin
                )
                drawLine(
                    accent,
                    Offset(size.width - inset, inset),
                    Offset(size.width - inset, inset + bracket),
                    thin
                )
                drawLine(
                    accent,
                    Offset(inset, size.height - inset),
                    Offset(inset + bracket, size.height - inset),
                    thin
                )
                drawLine(
                    accent,
                    Offset(inset, size.height - inset),
                    Offset(inset, size.height - inset - bracket),
                    thin
                )
                drawLine(
                    accent,
                    Offset(size.width - inset, size.height - inset),
                    Offset(size.width - inset - bracket, size.height - inset),
                    thin
                )
                drawLine(
                    accent,
                    Offset(size.width - inset, size.height - inset),
                    Offset(size.width - inset, size.height - inset - bracket),
                    thin
                )

                if (showProof) {
                    board.rings.forEach { ring ->
                        drawCircle(
                            color = beaconColor(ring.beaconId).copy(alpha = 0.5f),
                            radius = ring.distance * tilePx,
                            center = centerOf(ring.cell),
                            style = Stroke(width = thin)
                        )
                    }
                    board.proof.forEach { entry ->
                        val target = centerOf(entry.cell)
                        val tone = if (entry.missed) SonarPalette.Danger else SonarPalette.AccentWarm
                        val half = tilePx * 0.44f
                        val arm = tilePx * 0.3f
                        drawLine(
                            tone,
                            Offset(target.x - half, target.y - half),
                            Offset(target.x - half + arm, target.y - half),
                            thin
                        )
                        drawLine(
                            tone,
                            Offset(target.x - half, target.y - half),
                            Offset(target.x - half, target.y - half + arm),
                            thin
                        )
                        drawLine(
                            tone,
                            Offset(target.x + half, target.y + half),
                            Offset(target.x + half - arm, target.y + half),
                            thin
                        )
                        drawLine(
                            tone,
                            Offset(target.x + half, target.y + half),
                            Offset(target.x + half, target.y + half - arm),
                            thin
                        )
                        entry.lines
                            .filter { it.kind == ProofKind.ON_BAND }
                            .forEach { line ->
                                val origin = beaconCenters[line.beaconId]
                                if (origin != null) {
                                    drawLine(
                                        beaconColor(line.beaconId).copy(alpha = 0.45f),
                                        centerOf(origin),
                                        target,
                                        1.dp.toPx()
                                    )
                                }
                            }
                    }
                }

                val source = beaconCenters[pulseBeacon]
                if (source != null && pulseDistance > 0 && pulse.value > 0f && pulse.value < 1f) {
                    drawCircle(
                        color = beaconColor(pulseBeacon).copy(alpha = 1f - pulse.value),
                        radius = pulse.value * pulseDistance * tilePx,
                        center = centerOf(source),
                        style = Stroke(width = 2.5.dp.toPx())
                    )
                }
            }
        }
    }
}

@Composable
private fun BoardCell(
    view: CellView,
    tile: Dp,
    showProof: Boolean,
    interactive: Boolean,
    onCellTap: (Cell) -> Unit
) {
    val description = stringResource(R.string.cd_cell_fmt, view.cell.label)
    val stateLabel = when {
        view.state == CellState.BEACON -> stringResource(R.string.sd_beacon)
        view.state == CellState.SHELTER -> stringResource(R.string.sd_shelter)
        view.state == CellState.MISS -> stringResource(R.string.sd_miss)
        view.state == CellState.COLD -> stringResource(R.string.sd_cold)
        view.bands.size >= 2 -> stringResource(R.string.sd_crossed)
        view.bands.isNotEmpty() -> stringResource(R.string.sd_band)
        else -> stringResource(R.string.sd_unknown)
    }
    val shape = RoundedCornerShape(10.dp)
    val base = when (view.state) {
        CellState.COLD -> SonarPalette.SurfaceDeepest.copy(alpha = 0.5f)
        CellState.MISS -> SonarPalette.Danger.copy(alpha = 0.12f)
        CellState.SHELTER -> SonarPalette.Accent.copy(alpha = 0.22f)
        CellState.BEACON -> beaconColor(view.beaconId).copy(alpha = 0.18f)
        else -> SonarPalette.Glass.copy(alpha = 0.5f)
    }
    val outline = when {
        view.state == CellState.BEACON -> beaconColor(view.beaconId)
        view.state == CellState.SHELTER -> SonarPalette.Structure
        view.state == CellState.REVEALED -> SonarPalette.Danger
        view.highlight -> SonarPalette.Accent
        else -> SonarPalette.SurfaceDeep
    }
    val outlineWidth = when {
        view.state == CellState.BEACON -> 1.5.dp
        view.state == CellState.REVEALED -> 1.5.dp
        view.highlight -> 1.5.dp
        else -> 1.dp
    }

    Box(
        modifier = Modifier
            .size(tile)
            .padding(1.dp)
            .clip(shape)
            .background(base)
            .then(
                if (interactive) Modifier.clickable { onCellTap(view.cell) } else Modifier
            )
            .border(outlineWidth, outline, shape)
            .semantics {
                contentDescription = description
                stateDescription = stateLabel
            },
        contentAlignment = Alignment.Center
    ) {
        view.bands.forEach { id ->
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(beaconColor(id).copy(alpha = 0.16f))
            )
        }
        if (view.highlight) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(SonarPalette.Halo.copy(alpha = 0.18f))
            )
        }
        when (view.state) {
            CellState.BEACON -> Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Image(
                    painter = painterResource(R.drawable.sprite_2),
                    contentDescription = stringResource(R.string.cd_beacon_fmt, view.beaconId + 1),
                    modifier = Modifier.size(tile * 0.62f),
                    contentScale = ContentScale.Fit
                )
                if (view.reading >= 0) {
                    Text(
                        text = stringResource(R.string.plain_fmt, view.reading),
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        color = beaconColor(view.beaconId)
                    )
                }
            }

            CellState.SHELTER -> {
                Image(
                    painter = painterResource(R.drawable.sprite_1),
                    contentDescription = stringResource(R.string.cd_shelter),
                    modifier = Modifier.size(tile * 0.74f),
                    contentScale = ContentScale.Fit
                )
                if (showProof) {
                    Image(
                        painter = painterResource(R.drawable.sprite_3),
                        contentDescription = stringResource(R.string.cd_marker),
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .size(tile * 0.3f),
                        contentScale = ContentScale.Fit
                    )
                }
            }

            CellState.COLD -> Image(
                painter = painterResource(R.drawable.sprite_4),
                contentDescription = stringResource(R.string.cd_frost),
                modifier = Modifier.size(tile * 0.58f),
                contentScale = ContentScale.Fit,
                alpha = 0.5f
            )

            CellState.MISS -> Icon(
                painter = painterResource(R.drawable.ic_close),
                contentDescription = null,
                tint = SonarPalette.Danger,
                modifier = Modifier.size(tile * 0.42f)
            )

            CellState.REVEALED -> Image(
                painter = painterResource(R.drawable.sprite_1),
                contentDescription = stringResource(R.string.cd_shelter),
                modifier = Modifier.size(tile * 0.66f),
                contentScale = ContentScale.Fit,
                alpha = 0.45f
            )

            else -> Box(modifier = Modifier.size(0.dp))
        }
    }
}
