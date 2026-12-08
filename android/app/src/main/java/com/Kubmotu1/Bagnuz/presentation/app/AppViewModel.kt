package com.Kubmotu1.Bagnuz.presentation.app

import androidx.lifecycle.ViewModel
import com.Kubmotu1.Bagnuz.core.navigation.Screen
import com.Kubmotu1.Bagnuz.domain.model.RoundSummary
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class AppViewModel : ViewModel() {

    private val _screen = MutableStateFlow<Screen>(Screen.Splash)
    val screen: StateFlow<Screen> = _screen.asStateFlow()

    private val backStack = mutableListOf<Screen>()

    fun toMenu() {
        backStack.clear()
        _screen.value = Screen.Menu
    }

    fun openRound(level: Int, attempt: Int) {
        backStack.clear()
        backStack.add(Screen.Menu)
        _screen.value = Screen.Game(level, attempt)
    }

    fun finishRound(summary: RoundSummary) {
        backStack.clear()
        backStack.add(Screen.Menu)
        _screen.value = Screen.GameOver(summary)
    }

    fun openHowToPlay() {
        backStack.add(_screen.value)
        _screen.value = Screen.HowToPlay
    }

    fun back(): Boolean {
        if (_screen.value is Screen.Splash) return true
        if (backStack.isEmpty()) return false
        val previous = backStack.removeAt(backStack.lastIndex)
        _screen.value = previous
        return true
    }
}
