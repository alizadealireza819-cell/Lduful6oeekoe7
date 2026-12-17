package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.game.GameScreenState
import com.example.game.GameUiEvent
import com.example.game.GameViewModel
import com.example.ui.GameCanvas
import com.example.ui.GameHudOverlay
import com.example.ui.GameOverOverlay
import com.example.ui.HangarDialog
import com.example.ui.HomeMenuOverlay
import com.example.ui.PauseOverlay
import com.example.ui.theme.NeonOrbitTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            NeonOrbitTheme {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    NeonOrbitApp()
                }
            }
        }
    }
}

@Composable
fun NeonOrbitApp(
    gameViewModel: GameViewModel = viewModel(),
) {
    val stats by gameViewModel.playerStats.collectAsStateWithLifecycle()
    val hapticFeedback = LocalHapticFeedback.current
    val lifecycleOwner = LocalLifecycleOwner.current

    // Auto-pause if app goes into background while playing
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_PAUSE) {
                gameViewModel.pauseGame()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    // Haptic events from collisions / plasma pulse
    LaunchedEffect(Unit) {
        gameViewModel.events.collect { event ->
            when (event) {
                is GameUiEvent.Haptic -> {
                    val type = if (event.heavy) HapticFeedbackType.LongPress else HapticFeedbackType.TextHandleMove
                    hapticFeedback.performHapticFeedback(type)
                }
            }
        }
    }

    // 60fps Game Loop synchronized to Compose frame clock
    LaunchedEffect(Unit) {
        var lastNanos = 0L
        while (true) {
            withFrameNanos { frameNanos ->
                if (lastNanos != 0L) {
                    val dt = (frameNanos - lastNanos) / 1_000_000_000f
                    gameViewModel.onFrame(dt)
                }
                lastNanos = frameNanos
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        GameCanvas(
            engine = gameViewModel.engine,
            screenState = gameViewModel.screenState,
            frameTick = gameViewModel.frameTick,
            onDoubleTapPulse = { gameViewModel.triggerPulseBomb() },
        )

        when (gameViewModel.screenState) {
            GameScreenState.HOME -> {
                HomeMenuOverlay(
                    stats = stats,
                    onStartGame = { gameViewModel.startNewGame() },
                    onOpenHangar = { gameViewModel.openHangar() },
                    onToggleSound = { gameViewModel.toggleSound() },
                    onToggleHaptics = { gameViewModel.toggleHaptics() },
                )
            }
            GameScreenState.PLAYING -> {
                GameHudOverlay(
                    hud = gameViewModel.hud,
                    onPauseClick = { gameViewModel.pauseGame() },
                    onPulseClick = { gameViewModel.triggerPulseBomb() },
                )
            }
            GameScreenState.PAUSED -> {
                GameHudOverlay(
                    hud = gameViewModel.hud,
                    onPauseClick = { gameViewModel.pauseGame() },
                    onPulseClick = { gameViewModel.triggerPulseBomb() },
                )
                PauseOverlay(
                    soundEnabled = stats.soundEnabled,
                    onResume = { gameViewModel.resumeGame() },
                    onRestart = { gameViewModel.startNewGame() },
                    onToggleSound = { gameViewModel.toggleSound() },
                    onBackToMenu = { gameViewModel.returnToMenu() },
                )
            }
            GameScreenState.GAME_OVER -> {
                GameOverOverlay(
                    summary = gameViewModel.lastRun,
                    highScore = stats.highScore,
                    onPlayAgain = { gameViewModel.startNewGame() },
                    onBackToMenu = { gameViewModel.returnToMenu() },
                )
            }
        }

        if (gameViewModel.isHangarOpen) {
            HangarDialog(
                stats = stats,
                onSelectShip = { ship -> gameViewModel.selectOrUnlockShip(ship) },
                onClose = { gameViewModel.closeHangar() },
            )
        }
    }
}
