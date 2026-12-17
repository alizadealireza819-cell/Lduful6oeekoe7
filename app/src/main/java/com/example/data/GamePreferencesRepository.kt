package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.gameDataStore: DataStore<Preferences> by preferencesDataStore(name = "neon_orbit_prefs")

data class PlayerStats(
    val highScore: Int = 0,
    val bestWave: Int = 1,
    val totalStars: Int = 0,
    val selectedShipId: Int = 0,
    val unlockedShipIds: Set<Int> = setOf(0),
    val soundEnabled: Boolean = true,
    val hapticsEnabled: Boolean = true,
)

class GamePreferencesRepository(private val context: Context) {

    private object Keys {
        val HIGH_SCORE = intPreferencesKey("high_score")
        val BEST_WAVE = intPreferencesKey("best_wave")
        val TOTAL_STARS = intPreferencesKey("total_stars")
        val SELECTED_SHIP = intPreferencesKey("selected_ship")
        val UNLOCKED_SHIPS = stringSetPreferencesKey("unlocked_ships")
        val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
        val HAPTICS_ENABLED = booleanPreferencesKey("haptics_enabled")
    }

    val playerStats: Flow<PlayerStats> = context.gameDataStore.data.map { prefs ->
        val unlocked = prefs[Keys.UNLOCKED_SHIPS]
            ?.mapNotNull { it.toIntOrNull() }
            ?.toSet()
            ?.ifEmpty { setOf(0) }
            ?: setOf(0)

        PlayerStats(
            highScore = prefs[Keys.HIGH_SCORE] ?: 0,
            bestWave = prefs[Keys.BEST_WAVE] ?: 1,
            totalStars = prefs[Keys.TOTAL_STARS] ?: 0,
            selectedShipId = prefs[Keys.SELECTED_SHIP] ?: 0,
            unlockedShipIds = unlocked + 0,
            soundEnabled = prefs[Keys.SOUND_ENABLED] ?: true,
            hapticsEnabled = prefs[Keys.HAPTICS_ENABLED] ?: true,
        )
    }

    suspend fun recordRunResult(score: Int, wave: Int, starsEarned: Int) {
        context.gameDataStore.edit { prefs ->
            val currentHigh = prefs[Keys.HIGH_SCORE] ?: 0
            if (score > currentHigh) {
                prefs[Keys.HIGH_SCORE] = score
            }
            val currentBestWave = prefs[Keys.BEST_WAVE] ?: 1
            if (wave > currentBestWave) {
                prefs[Keys.BEST_WAVE] = wave
            }
            val currentStars = prefs[Keys.TOTAL_STARS] ?: 0
            prefs[Keys.TOTAL_STARS] = currentStars + starsEarned
        }
    }

    suspend fun setSoundEnabled(enabled: Boolean) {
        context.gameDataStore.edit { prefs ->
            prefs[Keys.SOUND_ENABLED] = enabled
        }
    }

    suspend fun setHapticsEnabled(enabled: Boolean) {
        context.gameDataStore.edit { prefs ->
            prefs[Keys.HAPTICS_ENABLED] = enabled
        }
    }

    suspend fun selectShip(shipId: Int) {
        context.gameDataStore.edit { prefs ->
            prefs[Keys.SELECTED_SHIP] = shipId
        }
    }

    suspend fun unlockAndSelectShip(shipId: Int, cost: Int): Boolean {
        var success = false
        context.gameDataStore.edit { prefs ->
            val currentStars = prefs[Keys.TOTAL_STARS] ?: 0
            val unlocked = (prefs[Keys.UNLOCKED_SHIPS] ?: setOf("0")).toMutableSet()
            if (unlocked.contains(shipId.toString())) {
                prefs[Keys.SELECTED_SHIP] = shipId
                success = true
            } else if (currentStars >= cost) {
                prefs[Keys.TOTAL_STARS] = currentStars - cost
                unlocked.add(shipId.toString())
                prefs[Keys.UNLOCKED_SHIPS] = unlocked
                prefs[Keys.SELECTED_SHIP] = shipId
                success = true
            }
        }
        return success
    }
}
