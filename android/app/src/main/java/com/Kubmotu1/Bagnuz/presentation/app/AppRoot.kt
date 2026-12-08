package com.Kubmotu1.Bagnuz.presentation.app

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.Kubmotu1.Bagnuz.core.di.ServiceLocator
import com.Kubmotu1.Bagnuz.core.navigation.Screen
import com.Kubmotu1.Bagnuz.presentation.game.GameScreen
import com.Kubmotu1.Bagnuz.presentation.gameover.GameOverScreen
import com.Kubmotu1.Bagnuz.presentation.howtoplay.HowToPlayScreen
import com.Kubmotu1.Bagnuz.presentation.menu.MenuScreen
import com.Kubmotu1.Bagnuz.presentation.splash.SplashScreen

@Composable
fun AppRoot() {
    val appViewModel: AppViewModel = viewModel(factory = ServiceLocator.factory())
    val screen by appViewModel.screen.collectAsStateWithLifecycle()
    val context = LocalContext.current

    BackHandler(enabled = true) {
        if (!appViewModel.back()) {
            context.hostActivity()?.finish()
        }
    }

    AnimatedContent(
        targetState = screen,
        transitionSpec = {
            when (targetState) {
                is Screen.Game -> slideInHorizontally { full -> full / 5 } + fadeIn(tween(320)) togetherWith
                    fadeOut(tween(220))

                is Screen.GameOver -> fadeIn(tween(380)) + scaleIn(initialScale = 0.96f) togetherWith
                    fadeOut(tween(240))

                else -> fadeIn(tween(420)) togetherWith fadeOut(tween(280))
            }
        },
        modifier = Modifier.fillMaxSize(),
        label = "rootScreen"
    ) { target ->
        Box(modifier = Modifier.fillMaxSize()) {
            when (target) {
                is Screen.Splash -> SplashScreen(onFinished = { appViewModel.toMenu() })

                is Screen.Menu -> MenuScreen(
                    onPlay = { level, attempt -> appViewModel.openRound(level, attempt) },
                    onHowToPlay = { appViewModel.openHowToPlay() }
                )

                is Screen.HowToPlay -> HowToPlayScreen(onMenu = { appViewModel.toMenu() })

                is Screen.Game -> GameScreen(
                    level = target.level,
                    attempt = target.attempt,
                    onFinished = { summary -> appViewModel.finishRound(summary) },
                    onMenu = { appViewModel.toMenu() }
                )

                is Screen.GameOver -> GameOverScreen(
                    summary = target.summary,
                    onPlayAgain = { level, attempt -> appViewModel.openRound(level, attempt) },
                    onMenu = { appViewModel.toMenu() }
                )
            }
        }
    }
}

private tailrec fun Context.hostActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.hostActivity()
    else -> null
}
