package com.example.game

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.SoundEngine
import com.example.data.GamePreferencesRepository
import com.example.data.PlayerStats
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface GameUiEvent {
    data class Haptic(val heavy: Boolean) : GameUiEvent
}

data class LastRunSummary(
    val score: Int = 0,
    val wave: Int = 1,
    val starsEarned: Int = 0,
    val isNewRecord: Boolean = false,
)

class GameViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = GamePreferencesRepository(application.applicationContext)
    private val soundEngine = SoundEngine()

    val playerStats: StateFlow<PlayerStats> = repository.playerStats.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = PlayerStats(),
    )

    var screenState by mutableStateOf(GameScreenState.HOME)
        private set

    var hud by mutableStateOf(HudSnapshot())
        private set

    var lastRun by mutableStateOf(LastRunSummary())
        private set

    var isHangarOpen by mutableStateOf(false)
        private set

    // Incremented every frame to trigger smooth Canvas redraws
    var frameTick by mutableLongStateOf(0L)
        private set

    private val _events = MutableSharedFlow<GameUiEvent>(extraBufferCapacity = 8)
    val events = _events.asSharedFlow()

    val engine = GameEngine(
        soundEngine = soundEngine,
        onHapticEvent = { heavy ->
            if (playerStats.value.hapticsEnabled) {
                _events.tryEmit(GameUiEvent.Haptic(heavy))
            }
        },
        onGameOver = { finalScore, finalWave, starsEarned ->
            val previousBest = playerStats.value.highScore
            val isNewRecord = finalScore > previousBest && finalScore > 0
            lastRun = LastRunSummary(
                score = finalScore,
                wave = finalWave,
                starsEarned = starsEarned,
                isNewRecord = isNewRecord,
            )
            viewModelScope.launch {
                repository.recordRunResult(
                    score = finalScore,
                    wave = finalWave,
                    starsEarned = starsEarned,
                )
            }
            screenState = GameScreenState.GAME_OVER
        },
    )

    init {
        viewModelScope.launch {
            playerStats.collect { stats ->
                soundEngine.isEnabled = stats.soundEnabled
            }
        }
    }

    fun startNewGame() {
        isHangarOpen = false
        val selectedShip = ShipCatalog.byId(playerStats.value.selectedShipId)
        engine.startNewGame(selectedShip)
        hud = engine.snapshot()
        screenState = GameScreenState.PLAYING
    }

    fun pauseGame() {
        if (screenState == GameScreenState.PLAYING) {
            screenState = GameScreenState.PAUSED
        }
    }

    fun resumeGame() {
        if (screenState == GameScreenState.PAUSED) {
            screenState = GameScreenState.PLAYING
        }
    }

    fun returnToMenu() {
        screenState = GameScreenState.HOME
    }

    fun openHangar() {
        isHangarOpen = true
    }

    fun closeHangar() {
        isHangarOpen = false
    }

    fun selectOrUnlockShip(ship: ShipSpec) {
        viewModelScope.launch {
            val stats = playerStats.value
            if (stats.unlockedShipIds.contains(ship.id)) {
                repository.selectShip(ship.id)
            } else {
                repository.unlockAndSelectShip(ship.id, ship.unlockCostStars)
            }
        }
    }

    fun toggleSound() {
        viewModelScope.launch {
            repository.setSoundEnabled(!playerStats.value.soundEnabled)
        }
    }

    fun toggleHaptics() {
        viewModelScope.launch {
            repository.setHapticsEnabled(!playerStats.value.hapticsEnabled)
        }
    }

    fun triggerPulseBomb() {
        if (engine.triggerPulseBomb()) {
            hud = engine.snapshot()
        }
    }

    fun onFrame(dtSeconds: Float) {
        when (screenState) {
            GameScreenState.PLAYING -> {
                hud = engine.step(dtSeconds)
            }
            GameScreenState.HOME, GameScreenState.GAME_OVER -> {
                engine.updateIdleBackground(dtSeconds)
            }
            GameScreenState.PAUSED -> {
                // Frozen during pause
            }
        }
        frameTick++
    }

    override fun onCleared() {
        soundEngine.release()
        super.onCleared()
    }
}
