package com.Kubmotu1.Bagnuz.presentation.howtoplay

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.Kubmotu1.Bagnuz.R
import com.Kubmotu1.Bagnuz.core.di.ServiceLocator
import com.Kubmotu1.Bagnuz.core.theme.SonarPalette
import com.Kubmotu1.Bagnuz.core.ui.GlassTile
import com.Kubmotu1.Bagnuz.core.ui.ScreenBackground
import com.Kubmotu1.Bagnuz.core.ui.SecondaryButton
import com.Kubmotu1.Bagnuz.core.ui.SectionTitle
import com.Kubmotu1.Bagnuz.core.ui.beaconColor
import com.Kubmotu1.Bagnuz.data.sample.RulesCard

@Composable
fun HowToPlayScreen(onMenu: () -> Unit) {
    val rulesViewModel: HowToPlayViewModel = viewModel(factory = ServiceLocator.factory())
    val state by rulesViewModel.state.collectAsStateWithLifecycle()

    HowToPlayContent(
        state = state,
        onSelect = { index -> rulesViewModel.select(index) },
        onMenu = onMenu
    )
}

@Composable
private fun HowToPlayContent(
    state: HowToPlayUiState,
    onSelect: (Int) -> Unit,
    onMenu: () -> Unit
) {
    ScreenBackground(
        overlay = SonarPalette.rulesOverlay,
        blob = SonarPalette.Structure.copy(alpha = 0.12f)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 16.dp)
        ) {
            Text(
                text = stringResource(R.string.htp_title),
                style = MaterialTheme.typography.headlineMedium,
                color = SonarPalette.TextPrimary,
                modifier = Modifier.padding(top = 10.dp, bottom = 12.dp)
            )

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 12.dp)
            ) {
                itemsIndexed(state.cards) { index, card ->
                    RuleTile(
                        card = card,
                        index = index,
                        expanded = state.selected == index,
                        onSelect = { onSelect(index) }
                    )
                }
                item {
                    GlassTile(modifier = Modifier.fillMaxWidth(), radius = 18.dp, alpha = 0.6f) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            SectionTitle(text = stringResource(R.string.section_survey_points))
                            Spacer(modifier = Modifier.height(8.dp))
                            state.beaconNames.forEachIndexed { index, nameRes ->
                                Text(
                                    text = stringResource(nameRes),
                                    style = MaterialTheme.typography.bodyLarge.copy(fontSize = 13.sp),
                                    color = beaconColor(index)
                                )
                            }
                        }
                    }
                }
            }

            SecondaryButton(
                text = stringResource(R.string.menu),
                onClick = onMenu,
                modifier = Modifier.fillMaxWidth(),
                spriteRes = R.drawable.icon_home,
                height = 52.dp
            )

            Spacer(modifier = Modifier.height(14.dp))
        }
    }
}

@Composable
private fun RuleTile(
    card: RulesCard,
    index: Int,
    expanded: Boolean,
    onSelect: () -> Unit
) {
    val diagramSize by animateDpAsState(
        targetValue = if (expanded) 88.dp else 56.dp,
        animationSpec = tween(260),
        label = "diagram"
    )
    GlassTile(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onSelect() },
        radius = 18.dp,
        alpha = if (expanded) 0.82f else 0.62f,
        border = if (expanded) SonarPalette.Accent else SonarPalette.SurfaceDeepest
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(card.titleRes),
                    style = MaterialTheme.typography.titleMedium,
                    color = SonarPalette.Structure
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = stringResource(card.bodyRes),
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontSize = if (expanded) 13.sp else 12.sp
                    ),
                    color = SonarPalette.TextSecondary
                )
            }
            Spacer(modifier = Modifier.size(12.dp))
            RuleDiagram(index = index, side = diagramSize)
        }
    }
}

@Composable
private fun RuleDiagram(index: Int, side: Dp) {
    Box(
        modifier = Modifier.size(side),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val mid = Offset(size.width / 2f, size.height / 2f)
            val unit = size.minDimension / 2f
            val thin = 1.5.dp.toPx()
            when (index) {
                0 -> drawCircle(
                    color = SonarPalette.Accent.copy(alpha = 0.7f),
                    radius = unit * 0.78f,
                    center = mid,
                    style = Stroke(width = thin)
                )

                1 -> {
                    drawCircle(
                        color = SonarPalette.Accent.copy(alpha = 0.7f),
                        radius = unit * 0.82f,
                        center = mid,
                        style = Stroke(width = thin)
                    )
                    drawCircle(
                        color = SonarPalette.SurfaceDeepest,
                        radius = unit * 0.42f,
                        center = mid
                    )
                }

                2 -> {
                    drawCircle(
                        color = beaconColor(0).copy(alpha = 0.75f),
                        radius = unit * 0.68f,
                        center = Offset(mid.x - unit * 0.3f, mid.y),
                        style = Stroke(width = thin)
                    )
                    drawCircle(
                        color = beaconColor(1).copy(alpha = 0.75f),
                        radius = unit * 0.68f,
                        center = Offset(mid.x + unit * 0.3f, mid.y),
                        style = Stroke(width = thin)
                    )
                }

                3 -> {
                    val arm = unit * 0.5f
                    drawLine(
                        SonarPalette.AccentWarm,
                        Offset(mid.x - arm, mid.y - arm),
                        Offset(mid.x - arm * 0.3f, mid.y - arm),
                        thin
                    )
                    drawLine(
                        SonarPalette.AccentWarm,
                        Offset(mid.x - arm, mid.y - arm),
                        Offset(mid.x - arm, mid.y - arm * 0.3f),
                        thin
                    )
                    drawLine(
                        SonarPalette.AccentWarm,
                        Offset(mid.x + arm, mid.y + arm),
                        Offset(mid.x + arm * 0.3f, mid.y + arm),
                        thin
                    )
                    drawLine(
                        SonarPalette.AccentWarm,
                        Offset(mid.x + arm, mid.y + arm),
                        Offset(mid.x + arm, mid.y + arm * 0.3f),
                        thin
                    )
                }

                else -> repeat(5) { dot ->
                    drawCircle(
                        color = SonarPalette.Accent.copy(alpha = 0.3f + dot * 0.14f),
                        radius = unit * 0.11f,
                        center = Offset(
                            size.width * (0.16f + dot * 0.17f),
                            size.height / 2f
                        )
                    )
                }
            }
        }
        when (index) {
            0 -> Image(
                painter = painterResource(R.drawable.sprite_2),
                contentDescription = null,
                modifier = Modifier.size(side * 0.46f),
                contentScale = ContentScale.Fit
            )

            3 -> Image(
                painter = painterResource(R.drawable.sprite_3),
                contentDescription = null,
                modifier = Modifier.size(side * 0.46f),
                contentScale = ContentScale.Fit
            )

            else -> Box(modifier = Modifier.size(0.dp))
        }
    }
}
