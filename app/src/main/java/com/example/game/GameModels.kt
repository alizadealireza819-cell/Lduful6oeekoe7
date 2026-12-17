package com.example.game

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.EmeraldShield
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonMagenta
import com.example.ui.theme.NeonViolet
import com.example.ui.theme.SolarGold

enum class GameScreenState {
    HOME,
    PLAYING,
    PAUSED,
    GAME_OVER,
}

data class ShipSpec(
    val id: Int,
    val name: String,
    val tagline: String,
    val primaryColor: Color,
    val accentColor: Color,
    val unlockCostStars: Int,
    val fireIntervalMultiplier: Float,
    val magnetBonusRadius: Float,
)

object ShipCatalog {
    val ships = listOf(
        ShipSpec(
            id = 0,
            name = "صاعقه فیروزه‌ای",
            tagline = "متعادل و سریع با لیزر دوقلو",
            primaryColor = NeonCyan,
            accentColor = NeonMagenta,
            unlockCostStars = 0,
            fireIntervalMultiplier = 1.0f,
            magnetBonusRadius = 0f,
        ),
        ShipSpec(
            id = 1,
            name = "ققنوس سرخ",
            tagline = "شلیک پلاسمای پرسرعت (+۱۸٪ نرخ آتش)",
            primaryColor = CrimsonAlert,
            accentColor = SolarGold,
            unlockCostStars = 25,
            fireIntervalMultiplier = 0.82f,
            magnetBonusRadius = 12f,
        ),
        ShipSpec(
            id = 2,
            name = "شبح طلایی",
            tagline = "جذب مغناطیسی گسترده و شارژ سریع‌تر پلاسما",
            primaryColor = SolarGold,
            accentColor = NeonCyan,
            unlockCostStars = 60,
            fireIntervalMultiplier = 0.88f,
            magnetBonusRadius = 55f,
        ),
    )

    fun byId(id: Int): ShipSpec = ships.firstOrNull { it.id == id } ?: ships.first()
}

enum class EnemyType {
    METEOR,
    DRONE,
    CRUISER,
    BOSS,
}

enum class PowerUpType(val color: Color, val label: String) {
    STAR(SolarGold, "ستاره"),
    SHIELD(EmeraldShield, "سپر محافظ"),
    TRIPLE_SHOT(NeonCyan, "شلیک سه‌گانه"),
    MAGNET(NeonViolet, "آهنربا"),
    REPAIR(CrimsonAlert, "تعمیر بدنه"),
}

data class StarfieldPoint(
    val xRatio: Float,
    var y: Float,
    val speed: Float,
    val radius: Float,
    val alpha: Float,
    val color: Color,
)

data class PlayerState(
    var x: Float = 300f,
    var y: Float = 820f,
    val radius: Float = 26f,
    var bankAngle: Float = 0f,
    var hp: Int = 3,
    val maxHp: Int = 3,
    var hasShield: Boolean = false,
    var invulnerableTimer: Float = 0f,
    var tripleShotTimer: Float = 0f,
    var magnetTimer: Float = 0f,
    var fireCooldown: Float = 0f,
    var pulseCharge: Float = 0.35f, // 0f..1f
)

data class Bullet(
    val id: Long,
    var x: Float,
    var y: Float,
    val vx: Float,
    val vy: Float,
    val radius: Float,
    val isEnemy: Boolean,
    val color: Color,
    val damage: Int = 1,
)

data class Enemy(
    val id: Long,
    val type: EnemyType,
    var x: Float,
    var y: Float,
    var vx: Float,
    var vy: Float,
    val radius: Float,
    var hp: Int,
    val maxHp: Int,
    var rotation: Float = 0f,
    val rotationSpeed: Float = 0f,
    var age: Float = 0f,
    var shootCooldown: Float = 1.6f,
    var hitFlash: Float = 0f,
    val vertices: List<Float> = emptyList(), // radial multipliers for jagged meteors
)

data class Collectible(
    val id: Long,
    val type: PowerUpType,
    var x: Float,
    var y: Float,
    var vx: Float,
    var vy: Float,
    val radius: Float = 16f,
    var rotation: Float = 0f,
)

data class Particle(
    var x: Float,
    var y: Float,
    var vx: Float,
    var vy: Float,
    var life: Float,
    val maxLife: Float,
    val size: Float,
    val color: Color,
)

data class Shockwave(
    val x: Float,
    val y: Float,
    var radius: Float,
    val maxRadius: Float,
    var alpha: Float,
    val color: Color,
    val strokeWidth: Float = 8f,
)

data class FloatingText(
    val id: Long,
    val text: String,
    var x: Float,
    var y: Float,
    var life: Float,
    val maxLife: Float,
    val color: Color,
)

data class HudSnapshot(
    val score: Int = 0,
    val wave: Int = 1,
    val combo: Int = 1,
    val comboProgress: Float = 0f,
    val hp: Int = 3,
    val maxHp: Int = 3,
    val hasShield: Boolean = false,
    val tripleShotTimer: Float = 0f,
    val magnetTimer: Float = 0f,
    val pulseCharge: Float = 0.35f,
    val runStars: Int = 0,
    val bossHpFraction: Float? = null,
    val bossWarningTimer: Float = 0f,
)
