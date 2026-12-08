package com.Kubmotu1.Bagnuz.presentation.splash

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.Stroke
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
import com.Kubmotu1.Bagnuz.core.di.ServiceLocator
import com.Kubmotu1.Bagnuz.core.theme.SonarPalette
import com.Kubmotu1.Bagnuz.core.ui.ScreenBackground

@Composable
fun SplashScreen(onFinished: () -> Unit) {
    val splashViewModel: SplashViewModel = viewModel(factory = ServiceLocator.factory())
    val finished by splashViewModel.finished.collectAsStateWithLifecycle()
    var consumed by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(finished) {
        if (finished && !consumed) {
            consumed = true
            onFinished()
        }
    }

    SplashContent()
}

@Composable
private fun SplashContent() {
    var entered by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        entered = true
    }

    val transition = rememberInfiniteTransition(label = "splashLoops")
    val ringPhase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2400, easing = LinearEasing)),
        label = "ringPhase"
    )
    val speckPhase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(5200, easing = LinearEasing)),
        label = "speckPhase"
    )
    val loadingAlpha by transition.animateFloat(
        initialValue = 0.45f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1100, easing = LinearEasing), RepeatMode.Reverse),
        label = "loadingAlpha"
    )
    val dotPhase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 4f,
        animationSpec = infiniteRepeatable(tween(2800, easing = LinearEasing)),
        label = "dotPhase"
    )
    val logoScale by animateFloatAsState(
        targetValue = if (entered) 1f else 0.84f,
        animationSpec = spring(dampingRatio = 0.6f, stiffness = Spring.StiffnessLow),
        label = "logoScale"
    )
    val titleAlpha by animateFloatAsState(
        targetValue = if (entered) 1f else 0f,
        animationSpec = tween(560, delayMillis = 180),
        label = "titleAlpha"
    )

    ScreenBackground(
        overlay = SonarPalette.splashOverlay,
        blob = SonarPalette.Accent.copy(alpha = 0.22f)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val origin = Offset(size.width / 2f, size.height * 0.4f)
            listOf(90.dp.toPx(), 150.dp.toPx(), 210.dp.toPx()).forEachIndexed { index, radius ->
                val local = (ringPhase + index * 0.33f) % 1f
                val scale = 0.92f + local * 0.14f
                val fade = (0.55f - index * 0.18f) * (1f - local)
                drawCircle(
                    color = SonarPalette.Accent.copy(alpha = fade.coerceAtLeast(0f)),
                    radius = radius * scale,
                    center = origin,
                    style = Stroke(width = 1.5.dp.toPx())
                )
            }
            repeat(12) { index ->
                val travel = (speckPhase + index / 12f) % 1f
                val x = size.width * (0.1f + 0.8f * (((index * 37) % 100) / 100f))
                val y = size.height * (1f - travel)
                drawCircle(
                    color = SonarPalette.Halo.copy(alpha = 0.25f * (1f - travel)),
                    radius = 2.dp.toPx(),
                    center = Offset(x, y)
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Surface(
                modifier = Modifier
                    .size(168.dp)
                    .graphicsLayer {
                        scaleX = logoScale
                        scaleY = logoScale
                    },
                shape = CircleShape,
                color = SonarPalette.SplashMid.copy(alpha = 0.72f),
                border = BorderStroke(1.5.dp, SonarPalette.Accent)
            ) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(R.drawable.logo),
                        contentDescription = stringResource(R.string.cd_logo),
                        modifier = Modifier.size(132.dp),
                        contentScale = ContentScale.Fit
                    )
                }
            }

            Spacer(modifier = Modifier.height(30.dp))

            Text(
                text = stringResource(R.string.splash_title),
                style = MaterialTheme.typography.displayLarge,
                color = SonarPalette.TextInverse,
                textAlign = TextAlign.Center,
                modifier = Modifier.alpha(titleAlpha)
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = stringResource(R.string.splash_subtitle),
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 12.sp,
                    letterSpacing = 6.sp
                ),
                color = SonarPalette.TextOnDeep,
                textAlign = TextAlign.Center,
                modifier = Modifier.alpha(titleAlpha)
            )

            Spacer(modifier = Modifier.height(38.dp))

            LinearProgressIndicator(
                modifier = Modifier
                    .width(184.dp)
                    .height(4.dp),
                color = SonarPalette.Accent,
                trackColor = SonarPalette.SplashMid,
                strokeCap = androidx.compose.ui.graphics.StrokeCap.Round
            )

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = stringResource(R.string.splash_loading),
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 11.sp,
                    letterSpacing = 5.sp
                ),
                color = SonarPalette.TextOnDeep,
                modifier = Modifier.alpha(loadingAlpha)
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .safeDrawingPadding()
                .padding(bottom = 36.dp)
                .align(Alignment.BottomCenter),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = stringResource(R.string.splash_calibrating),
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 10.sp,
                    letterSpacing = 4.sp,
                    fontWeight = FontWeight.Medium
                ),
                color = SonarPalette.TextOnDeep.copy(alpha = 0.8f)
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.Center) {
                repeat(4) { index ->
                    val lit = dotPhase.toInt() % 4 == index
                    Box(
                        modifier = Modifier
                            .padding(horizontal = 5.dp)
                            .size(6.dp)
                            .background(
                                color = if (lit) {
                                    SonarPalette.Accent
                                } else {
                                    SonarPalette.Accent.copy(alpha = 0.25f)
                                },
                                shape = RoundedCornerShape(3.dp)
                            )
                    )
                }
            }
        }
    }
}
