package com.example.game

import androidx.compose.ui.graphics.Color
import com.example.audio.SoundEngine
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.EmeraldShield
import com.example.ui.theme.MistGray
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonCyanSoft
import com.example.ui.theme.NeonMagenta
import com.example.ui.theme.NeonViolet
import com.example.ui.theme.SolarGold
import com.example.ui.theme.StarlightWhite
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.min
import kotlin.math.sin
import kotlin.random.Random

/**
 * Pure Kotlin 60fps 2D arcade physics & combat simulation engine.
 * Operates in virtual playfield height = 1000f, width = 1000f * aspectRatio.
 */
class GameEngine(
    private val soundEngine: SoundEngine,
    private val onHapticEvent: (heavy: Boolean) -> Unit,
    private val onGameOver: (score: Int, wave: Int, starsEarned: Int) -> Unit,
) {
    var worldWidth: Float = 560f
        private set
    val worldHeight: Float = 1000f

    var shipSpec: ShipSpec = ShipCatalog.ships.first()
        private set

    val stars = mutableListOf<StarfieldPoint>()
    val player = PlayerState()
    val bullets = mutableListOf<Bullet>()
    val enemies = mutableListOf<Enemy>()
    val collectibles = mutableListOf<Collectible>()
    val particles = mutableListOf<Particle>()
    val shockwaves = mutableListOf<Shockwave>()
    val floatingTexts = mutableListOf<FloatingText>()

    var screenShake: Float = 0f
        private set
    var score: Int = 0
        private set
    var wave: Int = 1
        private set
    var runStars: Int = 0
        private set
    var combo: Int = 1
        private set
    private var comboTimer: Float = 0f
    private val maxComboDuration = 2.5f

    private var waveKills: Int = 0
    private var waveTargetKills: Int = 10
    private var spawnTimer: Float = 0.6f
    private var bossWarningTimer: Float = 0f
    private var bossActive: Boolean = false
    private var nextId: Long = 1L
    private var thrusterEmitTimer: Float = 0f
    private var targetX: Float? = null
    private var targetY: Float? = null
    private var isEnded: Boolean = false

    init {
        initStarfield()
    }

    fun updateViewport(widthPx: Float, heightPx: Float) {
        if (widthPx <= 0f || heightPx <= 0f) return
        val aspect = (widthPx / heightPx).coerceIn(0.42f, 1.8f)
        val newWidth = worldHeight * aspect
        if (kotlin.math.abs(newWidth - worldWidth) > 2f) {
            val xRatio = (player.x / worldWidth).coerceIn(0.08f, 0.92f)
            worldWidth = newWidth
            player.x = (xRatio * worldWidth).coerceIn(player.radius + 10f, worldWidth - player.radius - 10f)
        }
    }

    private fun initStarfield() {
        stars.clear()
        val colors = listOf(StarlightWhite, NeonCyanSoft, MistGray, SolarGold)
        repeat(72) { idx ->
            val layer = idx % 3
            stars.add(
                StarfieldPoint(
                    xRatio = Random.nextFloat(),
                    y = Random.nextFloat() * worldHeight,
                    speed = when (layer) {
                        0 -> 38f
                        1 -> 85f
                        else -> 165f
                    },
                    radius = when (layer) {
                        0 -> 1.2f
                        1 -> 2.1f
                        else -> 3.0f
                    },
                    alpha = when (layer) {
                        0 -> 0.35f
                        1 -> 0.65f
                        else -> 0.9f
                    },
                    color = colors[idx % colors.size],
                ),
            )
        }
    }

    fun startNewGame(selectedShip: ShipSpec) {
        shipSpec = selectedShip
        bullets.clear()
        enemies.clear()
        collectibles.clear()
        particles.clear()
        shockwaves.clear()
        floatingTexts.clear()

        player.x = worldWidth * 0.5f
        player.y = worldHeight * 0.82f
        player.bankAngle = 0f
        player.hp = player.maxHp
        player.hasShield = false
        player.invulnerableTimer = 1.2f
        player.tripleShotTimer = 0f
        player.magnetTimer = 0f
        player.fireCooldown = 0f
        player.pulseCharge = if (selectedShip.id == 2) 0.5f else 0.35f

        targetX = null
        targetY = null
        score = 0
        wave = 1
        runStars = 0
        combo = 1
        comboTimer = 0f
        waveKills = 0
        waveTargetKills = 10
        spawnTimer = 0.5f
        bossWarningTimer = 0f
        bossActive = false
        screenShake = 0f
        isEnded = false
    }

    fun updateIdleBackground(dt: Float) {
        val clampedDt = dt.coerceIn(0f, 0.033f)
        for (star in stars) {
            star.y += star.speed * clampedDt
            if (star.y > worldHeight) {
                star.y -= worldHeight
            }
        }
    }

    fun steerByDelta(dxNorm: Float, dyNorm: Float) {
        val dx = dxNorm * worldWidth
        val dy = dyNorm * worldHeight
        val oldX = player.x
        player.x = (player.x + dx).coerceIn(player.radius + 14f, worldWidth - player.radius - 14f)
        player.y = (player.y + dy).coerceIn(worldHeight * 0.28f, worldHeight - player.radius - 26f)
        val velocityBank = ((player.x - oldX) * 1.4f).coerceIn(-22f, 22f)
        player.bankAngle = player.bankAngle * 0.65f + velocityBank * 0.35f
        targetX = null
        targetY = null
    }

    fun steerToPoint(xNorm: Float, yNorm: Float) {
        targetX = (xNorm * worldWidth).coerceIn(player.radius + 14f, worldWidth - player.radius - 14f)
        targetY = (yNorm * worldHeight).coerceIn(worldHeight * 0.28f, worldHeight - player.radius - 26f)
    }

    fun triggerPulseBomb(): Boolean {
        if (isEnded || player.pulseCharge < 1f) return false
        player.pulseCharge = 0f
        screenShake = 18f
        soundEngine.playPulseBomb()
        onHapticEvent(true)

        shockwaves.add(
            Shockwave(
                x = player.x,
                y = player.y,
                radius = 24f,
                maxRadius = maxOf(worldWidth, worldHeight) * 1.1f,
                alpha = 1f,
                color = NeonCyan,
                strokeWidth = 14f,
            ),
        )
        shockwaves.add(
            Shockwave(
                x = player.x,
                y = player.y,
                radius = 12f,
                maxRadius = maxOf(worldWidth, worldHeight) * 0.85f,
                alpha = 0.85f,
                color = NeonMagenta,
                strokeWidth = 8f,
            ),
        )

        // Vaporize all enemy bullets
        val bulletIter = bullets.iterator()
        while (bulletIter.hasNext()) {
            val b = bulletIter.next()
            if (b.isEnemy) {
                spawnBurst(b.x, b.y, NeonMagenta, 5, 130f)
                bulletIter.remove()
            }
        }

        // Massive pulse damage to all enemies
        val enemyIter = enemies.iterator()
        while (enemyIter.hasNext()) {
            val e = enemyIter.next()
            e.hp -= 6
            e.hitFlash = 0.2f
            if (e.hp <= 0) {
                handleEnemyDestroyed(e)
                enemyIter.remove()
            } else {
                spawnBurst(e.x, e.y, NeonCyan, 8, 180f)
            }
        }

        addFloatingText("موج پلاسما!", player.x, player.y - 45f, NeonCyan)
        return true
    }

    fun step(rawDt: Float): HudSnapshot {
        val dt = rawDt.coerceIn(0f, 0.033f)

        // Update parallax starfield
        updateIdleBackground(dt)

        if (isEnded) {
            updateParticlesAndEffects(dt)
            return snapshot()
        }

        // Screen shake decay
        if (screenShake > 0f) {
            screenShake = (screenShake - dt * 42f).coerceAtLeast(0f)
        }

        // Smooth touch target steering if active
        val tx = targetX
        val ty = targetY
        if (tx != null && ty != null) {
            val dx = tx - player.x
            val dy = ty - player.y
            val lerp = min(1f, dt * 14f)
            player.x += dx * lerp
            player.y += dy * lerp
            player.bankAngle = (dx * 0.35f).coerceIn(-22f, 22f)
        } else {
            player.bankAngle *= (1f - min(1f, dt * 8f))
        }

        // Timers
        if (player.invulnerableTimer > 0f) player.invulnerableTimer = (player.invulnerableTimer - dt).coerceAtLeast(0f)
        if (player.tripleShotTimer > 0f) player.tripleShotTimer = (player.tripleShotTimer - dt).coerceAtLeast(0f)
        if (player.magnetTimer > 0f) player.magnetTimer = (player.magnetTimer - dt).coerceAtLeast(0f)
        if (bossWarningTimer > 0f) bossWarningTimer = (bossWarningTimer - dt).coerceAtLeast(0f)

        if (combo > 1) {
            comboTimer -= dt
            if (comboTimer <= 0f) {
                combo = 1
                comboTimer = 0f
            }
        }

        // Emit ship thruster particles
        thrusterEmitTimer -= dt
        if (thrusterEmitTimer <= 0f) {
            thrusterEmitTimer = 0.025f
            particles.add(
                Particle(
                    x = player.x + Random.nextFloat() * 12f - 6f,
                    y = player.y + player.radius * 0.9f,
                    vx = Random.nextFloat() * 24f - 12f,
                    vy = 140f + Random.nextFloat() * 70f,
                    life = 0.28f,
                    maxLife = 0.28f,
                    size = 4.2f,
                    color = if (Random.nextBoolean()) shipSpec.primaryColor else shipSpec.accentColor,
                ),
            )
        }

        // Auto-fire player weapons
        player.fireCooldown -= dt
        if (player.fireCooldown <= 0f) {
            val baseInterval = if (player.tripleShotTimer > 0f) 0.14f else 0.165f
            player.fireCooldown = baseInterval * shipSpec.fireIntervalMultiplier
            firePlayerWeapons()
        }

        // Wave spawning logic
        updateSpawning(dt)

        // Update bullets
        updateBullets(dt)

        // Update enemies & enemy collisions
        updateEnemies(dt)

        // Update collectibles (stars & powerups)
        updateCollectibles(dt)

        // Update particles, shockwaves, floating texts
        updateParticlesAndEffects(dt)

        return snapshot()
    }

    private fun firePlayerWeapons() {
        val bulletColor = shipSpec.primaryColor
        if (player.tripleShotTimer > 0f) {
            bullets.add(Bullet(nextId++, player.x, player.y - 24f, 0f, -920f, 5.5f, false, bulletColor))
            bullets.add(Bullet(nextId++, player.x - 14f, player.y - 16f, -155f, -890f, 5f, false, shipSpec.accentColor))
            bullets.add(Bullet(nextId++, player.x + 14f, player.y - 16f, 155f, -890f, 5f, false, shipSpec.accentColor))
        } else {
            bullets.add(Bullet(nextId++, player.x - 11f, player.y - 18f, 0f, -900f, 4.8f, false, bulletColor))
            bullets.add(Bullet(nextId++, player.x + 11f, player.y - 18f, 0f, -900f, 4.8f, false, bulletColor))
        }
        soundEngine.playLaser()
    }

    private fun updateSpawning(dt: Float) {
        if (bossActive) return

        if (wave % 4 == 0 && enemies.none { it.type == EnemyType.BOSS }) {
            // Spawn Wave Boss once wave starts!
            spawnBoss()
            return
        }

        spawnTimer -= dt
        if (spawnTimer <= 0f) {
            val maxConcurrent = (5 + wave * 2).coerceAtMost(18)
            if (enemies.size < maxConcurrent) {
                spawnWaveEnemy()
            }
            val baseDelay = (1.15f - wave * 0.065f).coerceAtLeast(0.36f)
            spawnTimer = baseDelay + Random.nextFloat() * 0.3f
        }
    }

    private fun spawnWaveEnemy() {
        val roll = Random.nextFloat()
        val margin = 40f
        val x = margin + Random.nextFloat() * (worldWidth - margin * 2f)

        when {
            wave >= 2 && roll > 0.78f -> {
                // Heavy Cruiser
                val hp = 3 + (wave / 2)
                enemies.add(
                    Enemy(
                        id = nextId++,
                        type = EnemyType.CRUISER,
                        x = x,
                        y = -48f,
                        vx = (Random.nextFloat() - 0.5f) * 45f,
                        vy = 95f + wave * 8f,
                        radius = 30f,
                        hp = hp,
                        maxHp = hp,
                        shootCooldown = 1.6f,
                    ),
                )
            }
            roll > 0.42f -> {
                // Agile Drone
                val hp = 1 + (wave / 5)
                enemies.add(
                    Enemy(
                        id = nextId++,
                        type = EnemyType.DRONE,
                        x = x,
                        y = -32f,
                        vx = (Random.nextFloat() - 0.5f) * 90f,
                        vy = 165f + wave * 12f,
                        radius = 21f,
                        hp = hp,
                        maxHp = hp,
                        shootCooldown = 1.9f - (wave * 0.06f).coerceAtMost(0.7f),
                    ),
                )
            }
            else -> {
                // Jagged Meteor
                val hp = 1 + (wave / 3)
                val verts = List(8) { 0.76f + Random.nextFloat() * 0.38f }
                enemies.add(
                    Enemy(
                        id = nextId++,
                        type = EnemyType.METEOR,
                        x = x,
                        y = -36f,
                        vx = (Random.nextFloat() - 0.5f) * 75f,
                        vy = 145f + wave * 11f,
                        radius = 24f + Random.nextFloat() * 8f,
                        hp = hp,
                        maxHp = hp,
                        rotationSpeed = (Random.nextFloat() - 0.5f) * 180f,
                        vertices = verts,
                    ),
                )
            }
        }
    }

    private fun spawnBoss() {
        bossActive = true
        bossWarningTimer = 2.6f
        soundEngine.playBossWarning()
        val bossHp = 28 + wave * 6
        enemies.add(
            Enemy(
                id = nextId++,
                type = EnemyType.BOSS,
                x = worldWidth * 0.5f,
                y = -85f,
                vx = 115f,
                vy = 95f,
                radius = 58f,
                hp = bossHp,
                maxHp = bossHp,
                shootCooldown = 1.5f,
            ),
        )
    }

    private fun updateBullets(dt: Float) {
        val iter = bullets.iterator()
        while (iter.hasNext()) {
            val b = iter.next()
            b.x += b.vx * dt
            b.y += b.vy * dt

            if (b.y < -40f || b.y > worldHeight + 40f || b.x < -40f || b.x > worldWidth + 40f) {
                iter.remove()
                continue
            }

            if (b.isEnemy) {
                val dist = hypot(b.x - player.x, b.y - player.y)
                if (dist < b.radius + player.radius * 0.72f) {
                    iter.remove()
                    damagePlayer()
                }
            } else {
                var hit = false
                val enemyIter = enemies.iterator()
                while (enemyIter.hasNext()) {
                    val e = enemyIter.next()
                    val dist = hypot(b.x - e.x, b.y - e.y)
                    if (dist < b.radius + e.radius) {
                        e.hp -= b.damage
                        e.hitFlash = 0.08f
                        spawnBurst(b.x, b.y, b.color, 4, 140f)
                        hit = true
                        if (e.hp <= 0) {
                            handleEnemyDestroyed(e)
                            enemyIter.remove()
                        }
                        break
                    }
                }
                if (hit) iter.remove()
            }
        }
    }

    private fun updateEnemies(dt: Float) {
        val iter = enemies.iterator()
        while (iter.hasNext()) {
            val e = iter.next()
            e.age += dt
            e.rotation += e.rotationSpeed * dt
            if (e.hitFlash > 0f) e.hitFlash = (e.hitFlash - dt).coerceAtLeast(0f)

            when (e.type) {
                EnemyType.METEOR -> {
                    e.x += e.vx * dt
                    e.y += e.vy * dt
                    if (e.x < e.radius || e.x > worldWidth - e.radius) e.vx = -e.vx
                }
                EnemyType.DRONE -> {
                    e.x += (e.vx + sin(e.age * 4.2f) * 95f) * dt
                    e.y += e.vy * dt
                    e.x = e.x.coerceIn(e.radius + 8f, worldWidth - e.radius - 8f)
                    if (wave >= 3 && e.y in 60f..(worldHeight * 0.55f)) {
                        e.shootCooldown -= dt
                        if (e.shootCooldown <= 0f) {
                            e.shootCooldown = 2.4f
                            fireEnemyAimedShot(e, 300f)
                        }
                    }
                }
                EnemyType.CRUISER -> {
                    e.x += e.vx * dt
                    e.y += e.vy * dt
                    if (e.x < e.radius + 10f || e.x > worldWidth - e.radius - 10f) e.vx = -e.vx
                    if (e.y in 60f..(worldHeight * 0.6f)) {
                        e.shootCooldown -= dt
                        if (e.shootCooldown <= 0f) {
                            e.shootCooldown = 1.95f
                            fireEnemyAimedShot(e, 330f)
                        }
                    }
                }
                EnemyType.BOSS -> {
                    if (e.y < 165f) {
                        e.y += e.vy * dt
                    } else {
                        e.x += e.vx * dt
                        if (e.x < e.radius + 20f || e.x > worldWidth - e.radius - 20f) {
                            e.vx = -e.vx
                        }
                        e.shootCooldown -= dt
                        if (e.shootCooldown <= 0f) {
                            e.shootCooldown = 1.15f
                            fireBossSpread(e)
                        }
                    }
                }
            }

            if (e.type != EnemyType.BOSS && e.y > worldHeight + e.radius + 24f) {
                iter.remove()
                continue
            }

            // Player collision check
            val dist = hypot(e.x - player.x, e.y - player.y)
            if (dist < e.radius * 0.85f + player.radius * 0.78f) {
                damagePlayer()
                if (e.type != EnemyType.BOSS) {
                    spawnBurst(e.x, e.y, NeonMagenta, 14, 220f)
                    iter.remove()
                }
            }
        }
    }

    private fun fireEnemyAimedShot(enemy: Enemy, speed: Float) {
        val dx = player.x - enemy.x
        val dy = player.y - enemy.y
        val len = hypot(dx, dy).coerceAtLeast(1f)
        bullets.add(
            Bullet(
                id = nextId++,
                x = enemy.x,
                y = enemy.y + enemy.radius * 0.7f,
                vx = (dx / len) * speed,
                vy = (dy / len) * speed,
                radius = 6f,
                isEnemy = true,
                color = CrimsonAlert,
            ),
        )
    }

    private fun fireBossSpread(boss: Enemy) {
        val angles = listOf(-0.32f, 0f, 0.32f)
        val speed = 340f
        for (a in angles) {
            val rad = PI.toFloat() / 2f + a
            bullets.add(
                Bullet(
                    id = nextId++,
                    x = boss.x,
                    y = boss.y + boss.radius * 0.75f,
                    vx = cos(rad) * speed,
                    vy = sin(rad) * speed,
                    radius = 7f,
                    isEnemy = true,
                    color = NeonMagenta,
                ),
            )
        }
    }

    private fun handleEnemyDestroyed(e: Enemy) {
        val isBoss = e.type == EnemyType.BOSS
        soundEngine.playExplosion(heavy = isBoss || e.type == EnemyType.CRUISER)
        screenShake = maxOf(screenShake, if (isBoss) 20f else if (e.type == EnemyType.CRUISER) 8f else 4f)

        val burstColor = when (e.type) {
            EnemyType.METEOR -> SolarGold
            EnemyType.DRONE -> NeonMagenta
            EnemyType.CRUISER -> CrimsonAlert
            EnemyType.BOSS -> NeonCyan
        }
        spawnBurst(e.x, e.y, burstColor, if (isBoss) 38 else 15, if (isBoss) 340f else 220f)
        if (isBoss || e.type == EnemyType.CRUISER) {
            shockwaves.add(
                Shockwave(
                    x = e.x,
                    y = e.y,
                    radius = 15f,
                    maxRadius = if (isBoss) 240f else 110f,
                    alpha = 0.9f,
                    color = burstColor,
                    strokeWidth = 6f,
                ),
            )
        }

        // Combo & Scoring
        comboTimer = maxComboDuration
        val basePoints = when (e.type) {
            EnemyType.METEOR -> 50
            EnemyType.DRONE -> 80
            EnemyType.CRUISER -> 180
            EnemyType.BOSS -> 1200
        }
        val gained = basePoints * combo
        score += gained
        combo = (combo + 1).coerceAtMost(5)
        val chargeGain = if (shipSpec.id == 2) 0.085f else 0.065f
        player.pulseCharge = (player.pulseCharge + chargeGain).coerceAtMost(1f)

        addFloatingText("+$gained", e.x, e.y, if (combo >= 4) SolarGold else StarlightWhite)

        // Drops
        if (isBoss) {
            bossActive = false
            repeat(7) { idx ->
                val angle = (idx / 7f) * 2f * PI.toFloat()
                collectibles.add(
                    Collectible(
                        id = nextId++,
                        type = PowerUpType.STAR,
                        x = e.x + cos(angle) * 28f,
                        y = e.y + sin(angle) * 28f,
                        vx = cos(angle) * 70f,
                        vy = 90f,
                    ),
                )
            }
            collectibles.add(
                Collectible(
                    id = nextId++,
                    type = PowerUpType.SHIELD,
                    x = e.x,
                    y = e.y,
                    vx = 0f,
                    vy = 115f,
                ),
            )
            advanceWave()
        } else {
            spawnDropIfRolled(e)
            waveKills++
            if (waveKills >= waveTargetKills) {
                advanceWave()
            }
        }
    }

    private fun spawnDropIfRolled(e: Enemy) {
        val roll = Random.nextFloat()
        when {
            e.type == EnemyType.CRUISER || roll < 0.34f -> {
                collectibles.add(
                    Collectible(
                        id = nextId++,
                        type = PowerUpType.STAR,
                        x = e.x,
                        y = e.y,
                        vx = (Random.nextFloat() - 0.5f) * 45f,
                        vy = 120f,
                    ),
                )
            }
            roll > 0.90f -> {
                val powerChoices = buildList {
                    add(PowerUpType.TRIPLE_SHOT)
                    add(PowerUpType.MAGNET)
                    if (!player.hasShield) add(PowerUpType.SHIELD)
                    if (player.hp < player.maxHp) add(PowerUpType.REPAIR)
                }
                val chosen = powerChoices[Random.nextInt(powerChoices.size)]
                collectibles.add(
                    Collectible(
                        id = nextId++,
                        type = chosen,
                        x = e.x,
                        y = e.y,
                        vx = 0f,
                        vy = 125f,
                    ),
                )
            }
        }
    }

    private fun advanceWave() {
        wave++
        waveKills = 0
        waveTargetKills = 10 + wave * 3
        addFloatingText("موج $wave", worldWidth * 0.5f, worldHeight * 0.38f, NeonCyan)
    }

    private fun updateCollectibles(dt: Float) {
        val magnetRadius = (if (player.magnetTimer > 0f) 460f else 105f) + shipSpec.magnetBonusRadius
        val iter = collectibles.iterator()
        while (iter.hasNext()) {
            val c = iter.next()
            c.rotation += 130f * dt

            val dx = player.x - c.x
            val dy = player.y - c.y
            val dist = hypot(dx, dy)

            if ((c.type == PowerUpType.STAR || player.magnetTimer > 0f) && dist < magnetRadius && dist > 1f) {
                val pull = if (player.magnetTimer > 0f) 520f else 310f
                c.x += (dx / dist) * pull * dt
                c.y += (dy / dist) * pull * dt
            } else {
                c.x += c.vx * dt
                c.y += c.vy * dt
            }

            if (c.y > worldHeight + 40f) {
                iter.remove()
                continue
            }

            if (dist < c.radius + player.radius + 8f) {
                applyCollectible(c)
                iter.remove()
            }
        }
    }

    private fun applyCollectible(c: Collectible) {
        when (c.type) {
            PowerUpType.STAR -> {
                runStars++
                score += 25 * combo
                player.pulseCharge = (player.pulseCharge + 0.08f).coerceAtMost(1f)
                soundEngine.playStarPickup()
                spawnBurst(c.x, c.y, SolarGold, 6, 130f)
            }
            PowerUpType.SHIELD -> {
                player.hasShield = true
                soundEngine.playPowerUp()
                addFloatingText(c.type.label, c.x, c.y - 16f, EmeraldShield)
                spawnBurst(c.x, c.y, EmeraldShield, 12, 180f)
            }
            PowerUpType.TRIPLE_SHOT -> {
                player.tripleShotTimer = 8.5f
                soundEngine.playPowerUp()
                addFloatingText(c.type.label, c.x, c.y - 16f, NeonCyan)
                spawnBurst(c.x, c.y, NeonCyan, 12, 180f)
            }
            PowerUpType.MAGNET -> {
                player.magnetTimer = 9.0f
                soundEngine.playPowerUp()
                addFloatingText(c.type.label, c.x, c.y - 16f, NeonViolet)
                spawnBurst(c.x, c.y, NeonViolet, 12, 180f)
            }
            PowerUpType.REPAIR -> {
                player.hp = (player.hp + 1).coerceAtMost(player.maxHp)
                soundEngine.playPowerUp()
                addFloatingText(c.type.label, c.x, c.y - 16f, CrimsonAlert)
                spawnBurst(c.x, c.y, CrimsonAlert, 12, 180f)
            }
        }
    }

    private fun damagePlayer() {
        if (player.invulnerableTimer > 0f || isEnded) return

        if (player.hasShield) {
            player.hasShield = false
            player.invulnerableTimer = 1.1f
            screenShake = 10f
            soundEngine.playDamage()
            onHapticEvent(false)
            shockwaves.add(
                Shockwave(
                    x = player.x,
                    y = player.y,
                    radius = 28f,
                    maxRadius = 110f,
                    alpha = 0.9f,
                    color = EmeraldShield,
                ),
            )
            addFloatingText("سپر شکست!", player.x, player.y - 26f, EmeraldShield)
            return
        }

        player.hp--
        player.invulnerableTimer = 1.4f
        combo = 1
        comboTimer = 0f
        screenShake = 15f
        soundEngine.playDamage()
        onHapticEvent(true)
        spawnBurst(player.x, player.y, CrimsonAlert, 18, 250f)

        if (player.hp <= 0) {
            isEnded = true
            soundEngine.playExplosion(heavy = true)
            spawnBurst(player.x, player.y, SolarGold, 36, 320f)
            shockwaves.add(
                Shockwave(
                    x = player.x,
                    y = player.y,
                    radius = 18f,
                    maxRadius = 210f,
                    alpha = 1f,
                    color = CrimsonAlert,
                    strokeWidth = 10f,
                ),
            )
            onGameOver(score, wave, runStars)
        }
    }

    private fun updateParticlesAndEffects(dt: Float) {
        val pIter = particles.iterator()
        while (pIter.hasNext()) {
            val p = pIter.next()
            p.x += p.vx * dt
            p.y += p.vy * dt
            p.life -= dt
            if (p.life <= 0f) pIter.remove()
        }

        val sIter = shockwaves.iterator()
        while (sIter.hasNext()) {
            val s = sIter.next()
            s.radius += (s.maxRadius * 2.2f) * dt
            s.alpha = (1f - s.radius / s.maxRadius).coerceIn(0f, 1f)
            if (s.radius >= s.maxRadius) sIter.remove()
        }

        val fIter = floatingTexts.iterator()
        while (fIter.hasNext()) {
            val f = fIter.next()
            f.y -= 48f * dt
            f.life -= dt
            if (f.life <= 0f) fIter.remove()
        }
    }

    private fun spawnBurst(x: Float, y: Float, color: Color, count: Int, speed: Float) {
        repeat(count) {
            val angle = Random.nextFloat() * 2f * PI.toFloat()
            val spd = speed * (0.35f + Random.nextFloat() * 0.75f)
            val life = 0.28f + Random.nextFloat() * 0.35f
            particles.add(
                Particle(
                    x = x,
                    y = y,
                    vx = cos(angle) * spd,
                    vy = sin(angle) * spd,
                    life = life,
                    maxLife = life,
                    size = 2.5f + Random.nextFloat() * 4.5f,
                    color = color,
                ),
            )
        }
    }

    private fun addFloatingText(text: String, x: Float, y: Float, color: Color) {
        floatingTexts.add(
            FloatingText(
                id = nextId++,
                text = text,
                x = x.coerceIn(48f, worldWidth - 48f),
                y = y.coerceIn(90f, worldHeight - 90f),
                life = 0.85f,
                maxLife = 0.85f,
                color = color,
            ),
        )
    }

    fun snapshot(): HudSnapshot {
        val boss = enemies.firstOrNull { it.type == EnemyType.BOSS }
        return HudSnapshot(
            score = score,
            wave = wave,
            combo = combo,
            comboProgress = if (combo > 1) (comboTimer / maxComboDuration).coerceIn(0f, 1f) else 0f,
            hp = player.hp,
            maxHp = player.maxHp,
            hasShield = player.hasShield,
            tripleShotTimer = player.tripleShotTimer,
            magnetTimer = player.magnetTimer,
            pulseCharge = player.pulseCharge,
            runStars = runStars,
            bossHpFraction = boss?.let { (it.hp.toFloat() / it.maxHp.toFloat()).coerceIn(0f, 1f) },
            bossWarningTimer = bossWarningTimer,
        )
    }
}
