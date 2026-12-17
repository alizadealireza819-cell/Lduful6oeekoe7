package com.example

import com.example.audio.SoundEngine
import com.example.game.Bullet
import com.example.game.GameEngine
import com.example.game.ShipCatalog
import com.example.ui.theme.CrimsonAlert
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class GameEngineTest {

    @Test
    fun `startNewGame resets state and spawns enemies over time`() {
        val sound = SoundEngine().apply { isEnabled = false }
        val engine = GameEngine(
            soundEngine = sound,
            onHapticEvent = {},
            onGameOver = { _, _, _ -> },
        )
        engine.startNewGame(ShipCatalog.ships.first())

        assertEquals(3, engine.player.hp)
        assertEquals(1, engine.wave)
        assertEquals(0, engine.score)

        repeat(60) {
            engine.step(0.016f)
        }

        assertTrue("Expected player auto-fire bullets", engine.bullets.any { !it.isEnemy })
        assertTrue("Expected enemies to spawn", engine.enemies.isNotEmpty())
        sound.release()
    }

    @Test
    fun `steerByDelta clamps player inside playfield bounds`() {
        val sound = SoundEngine().apply { isEnabled = false }
        val engine = GameEngine(
            soundEngine = sound,
            onHapticEvent = {},
            onGameOver = { _, _, _ -> },
        )
        engine.startNewGame(ShipCatalog.ships.first())

        engine.steerByDelta(-5f, -5f)
        assertTrue(engine.player.x >= engine.player.radius + 14f)
        assertTrue(engine.player.y >= engine.worldHeight * 0.28f)

        engine.steerByDelta(5f, 5f)
        assertTrue(engine.player.x <= engine.worldWidth - engine.player.radius - 14f)
        assertTrue(engine.player.y <= engine.worldHeight - engine.player.radius - 26f)
        sound.release()
    }

    @Test
    fun `triggerPulseBomb clears enemy bullets when fully charged`() {
        val sound = SoundEngine().apply { isEnabled = false }
        val engine = GameEngine(
            soundEngine = sound,
            onHapticEvent = {},
            onGameOver = { _, _, _ -> },
        )
        engine.startNewGame(ShipCatalog.ships.first())

        assertFalse("Should not trigger when not full", engine.triggerPulseBomb())

        engine.bullets.add(Bullet(999L, 200f, 300f, 0f, 100f, 6f, true, CrimsonAlert))
        engine.player.pulseCharge = 1f

        assertTrue(engine.triggerPulseBomb())
        assertEquals(0f, engine.player.pulseCharge, 0.001f)
        assertTrue("Expected enemy bullets cleared", engine.bullets.none { it.isEnemy })
        sound.release()
    }
}
