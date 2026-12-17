package com.example.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.sp
import com.example.game.Enemy
import com.example.game.EnemyType
import com.example.game.GameEngine
import com.example.game.GameScreenState
import com.example.game.PowerUpType
import com.example.game.ShipSpec
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.EmeraldShield
import com.example.ui.theme.NebulaDeep
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonMagenta
import com.example.ui.theme.NeonViolet
import com.example.ui.theme.SolarGold
import com.example.ui.theme.SpaceVoid
import com.example.ui.theme.StarlightWhite
import com.example.ui.theme.VazirmatnFamily
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

@Composable
fun GameCanvas(
    engine: GameEngine,
    screenState: GameScreenState,
    frameTick: Long,
    onDoubleTapPulse: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val textMeasurer = rememberTextMeasurer()

    val interactionModifier = if (screenState == GameScreenState.PLAYING) {
        modifier
            .pointerInput(Unit) {
                detectDragGestures { change, dragAmount ->
                    change.consume()
                    val w = size.width.toFloat().coerceAtLeast(1f)
                    val h = size.height.toFloat().coerceAtLeast(1f)
                    engine.steerByDelta(dragAmount.x / w, dragAmount.y / h)
                }
            }
            .pointerInput(Unit) {
                detectTapGestures(
                    onDoubleTap = { onDoubleTapPulse() },
                    onTap = { offset ->
                        val w = size.width.toFloat().coerceAtLeast(1f)
                        val h = size.height.toFloat().coerceAtLeast(1f)
                        engine.steerToPoint(offset.x / w, offset.y / h)
                    },
                )
            }
    } else {
        modifier
    }

    Canvas(
        modifier = interactionModifier
            .fillMaxSize()
            .onSizeChanged { newSize ->
                engine.updateViewport(newSize.width.toFloat(), newSize.height.toFloat())
            },
    ) {
        // Read frameTick so Compose invalidates draw phase at 60fps
        @Suppress("UNUSED_VARIABLE")
        val tick = frameTick

        // Deep space base gradient
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(SpaceVoid, NebulaDeep, SpaceVoid),
            ),
        )

        val scaleX = size.width / engine.worldWidth
        val scaleY = size.height / engine.worldHeight
        val scale = minOf(scaleX, scaleY)

        val shakeX = if (engine.screenShake > 0.2f) (Random.nextFloat() - 0.5f) * engine.screenShake * scale else 0f
        val shakeY = if (engine.screenShake > 0.2f) (Random.nextFloat() - 0.5f) * engine.screenShake * scale else 0f

        // Parallax starfield
        for (star in engine.stars) {
            val sx = star.xRatio * size.width
            val sy = star.y * scaleY
            drawCircle(
                color = star.color.copy(alpha = star.alpha),
                radius = star.radius * (scale * 0.75f).coerceAtLeast(1f),
                center = Offset(sx, sy),
            )
        }

        if (screenState == GameScreenState.HOME) {
            return@Canvas
        }

        // Particles
        for (p in engine.particles) {
            val alpha = (p.life / p.maxLife).coerceIn(0f, 1f)
            drawCircle(
                color = p.color.copy(alpha = alpha),
                radius = p.size * scale * alpha.coerceAtLeast(0.3f),
                center = Offset(p.x * scaleX + shakeX, p.y * scaleY + shakeY),
            )
        }

        // Shockwaves
        for (sw in engine.shockwaves) {
            drawCircle(
                color = sw.color.copy(alpha = sw.alpha),
                radius = sw.radius * scale,
                center = Offset(sw.x * scaleX + shakeX, sw.y * scaleY + shakeY),
                style = Stroke(width = sw.strokeWidth * scale),
            )
        }

        // Collectibles
        for (c in engine.collectibles) {
            val cx = c.x * scaleX + shakeX
            val cy = c.y * scaleY + shakeY
            val r = c.radius * scale
            drawCollectible(c.type, Offset(cx, cy), r, c.rotation)
        }

        // Bullets
        for (b in engine.bullets) {
            val bx = b.x * scaleX + shakeX
            val by = b.y * scaleY + shakeY
            val br = b.radius * scale
            if (b.isEnemy) {
                drawCircle(color = b.color.copy(alpha = 0.35f), radius = br * 1.8f, center = Offset(bx, by))
                drawCircle(color = b.color, radius = br, center = Offset(bx, by))
                drawCircle(color = StarlightWhite, radius = br * 0.45f, center = Offset(bx, by))
            } else {
                drawRoundRect(
                    color = b.color.copy(alpha = 0.38f),
                    topLeft = Offset(bx - br * 1.1f, by - br * 3.4f),
                    size = Size(br * 2.2f, br * 6.8f),
                    cornerRadius = CornerRadius(br, br),
                )
                drawRoundRect(
                    color = StarlightWhite,
                    topLeft = Offset(bx - br * 0.5f, by - br * 2.6f),
                    size = Size(br, br * 5.2f),
                    cornerRadius = CornerRadius(br, br),
                )
            }
        }

        // Enemies
        for (e in engine.enemies) {
            val ex = e.x * scaleX + shakeX
            val ey = e.y * scaleY + shakeY
            drawEnemy(e, Offset(ex, ey), e.radius * scale)
        }

        // Player Starfighter
        val player = engine.player
        val blinkHidden = player.invulnerableTimer > 0f && ((player.invulnerableTimer * 16f).toInt() % 2 == 0)
        val px = player.x * scaleX + shakeX
        val py = player.y * scaleY + shakeY
        val pr = player.radius * scale

        if (player.magnetTimer > 0f) {
            drawCircle(
                color = NeonViolet.copy(alpha = 0.16f),
                radius = pr * 2.3f,
                center = Offset(px, py),
                style = Stroke(width = 2.5f * scale),
            )
        }

        if (!blinkHidden) {
            drawStarfighter(
                center = Offset(px, py),
                radius = pr,
                bankAngle = player.bankAngle,
                shipSpec = engine.shipSpec,
            )
        }

        if (player.hasShield) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color.Transparent, EmeraldShield.copy(alpha = 0.34f)),
                    center = Offset(px, py),
                    radius = pr * 1.55f,
                ),
                radius = pr * 1.55f,
                center = Offset(px, py),
            )
            drawCircle(
                color = EmeraldShield.copy(alpha = 0.85f),
                radius = pr * 1.55f,
                center = Offset(px, py),
                style = Stroke(width = 3f * scale),
            )
        }

        // Floating Texts
        for (ft in engine.floatingTexts) {
            val alpha = (ft.life / ft.maxLife).coerceIn(0f, 1f)
            drawFloatingPopup(
                textMeasurer = textMeasurer,
                text = ft.text,
                center = Offset(ft.x * scaleX + shakeX, ft.y * scaleY + shakeY),
                color = ft.color.copy(alpha = alpha),
            )
        }
    }
}

fun DrawScope.drawStarfighter(
    center: Offset,
    radius: Float,
    bankAngle: Float,
    shipSpec: ShipSpec,
) {
    rotate(degrees = bankAngle, pivot = center) {
        // Thruster glow
        drawCircle(
            color = shipSpec.accentColor.copy(alpha = 0.25f),
            radius = radius * 1.45f,
            center = center,
        )

        // Outer wings
        val bodyPath = Path().apply {
            moveTo(center.x, center.y - radius * 1.15f)
            lineTo(center.x + radius * 1.08f, center.y + radius * 0.72f)
            lineTo(center.x + radius * 0.38f, center.y + radius * 0.45f)
            lineTo(center.x, center.y + radius * 0.92f)
            lineTo(center.x - radius * 0.38f, center.y + radius * 0.45f)
            lineTo(center.x - radius * 1.08f, center.y + radius * 0.72f)
            close()
        }
        drawPath(path = bodyPath, color = shipSpec.primaryColor)
        drawPath(path = bodyPath, color = StarlightWhite.copy(alpha = 0.7f), style = Stroke(width = radius * 0.08f))

        // Wing accents
        val wingTipLeft = Path().apply {
            moveTo(center.x - radius * 0.52f, center.y - radius * 0.05f)
            lineTo(center.x - radius * 1.05f, center.y + radius * 0.7f)
            lineTo(center.x - radius * 0.48f, center.y + radius * 0.42f)
            close()
        }
        val wingTipRight = Path().apply {
            moveTo(center.x + radius * 0.52f, center.y - radius * 0.05f)
            lineTo(center.x + radius * 1.05f, center.y + radius * 0.7f)
            lineTo(center.x + radius * 0.48f, center.y + radius * 0.42f)
            close()
        }
        drawPath(wingTipLeft, color = shipSpec.accentColor)
        drawPath(wingTipRight, color = shipSpec.accentColor)

        // Cockpit canopy
        val cockpit = Path().apply {
            moveTo(center.x, center.y - radius * 0.55f)
            lineTo(center.x + radius * 0.22f, center.y + radius * 0.08f)
            lineTo(center.x, center.y + radius * 0.3f)
            lineTo(center.x - radius * 0.22f, center.y + radius * 0.08f)
            close()
        }
        drawPath(cockpit, color = StarlightWhite)
    }
}

private fun DrawScope.drawEnemy(e: Enemy, center: Offset, radius: Float) {
    val flash = e.hitFlash > 0f
    when (e.type) {
        EnemyType.METEOR -> {
            val fill = if (flash) StarlightWhite else Color(0xFF3E355C)
            val stroke = if (flash) StarlightWhite else SolarGold
            rotate(degrees = e.rotation, pivot = center) {
                val verts = e.vertices.ifEmpty { List(8) { 0.9f } }
                val path = Path()
                verts.forEachIndexed { idx, mult ->
                    val angle = (idx.toFloat() / verts.size) * 2f * PI.toFloat()
                    val r = radius * mult
                    val x = center.x + cos(angle) * r
                    val y = center.y + sin(angle) * r
                    if (idx == 0) path.moveTo(x, y) else path.lineTo(x, y)
                }
                path.close()
                drawPath(path, color = fill)
                drawPath(path, color = stroke, style = Stroke(width = radius * 0.12f))
                drawCircle(color = stroke.copy(alpha = 0.45f), radius = radius * 0.28f, center = center)
            }
        }
        EnemyType.DRONE -> {
            val primary = if (flash) StarlightWhite else NeonMagenta
            val path = Path().apply {
                moveTo(center.x, center.y + radius * 1.05f)
                lineTo(center.x + radius * 0.95f, center.y - radius * 0.25f)
                lineTo(center.x, center.y - radius * 0.8f)
                lineTo(center.x - radius * 0.95f, center.y - radius * 0.25f)
                close()
            }
            drawPath(path, color = primary.copy(alpha = 0.9f))
            drawPath(path, color = StarlightWhite.copy(alpha = 0.7f), style = Stroke(width = radius * 0.1f))
            drawCircle(color = CrimsonAlert, radius = radius * 0.26f, center = center)
        }
        EnemyType.CRUISER -> {
            val primary = if (flash) StarlightWhite else Color(0xFF8C1D4E)
            val path = Path().apply {
                moveTo(center.x, center.y + radius * 1.0f)
                lineTo(center.x + radius * 0.92f, center.y + radius * 0.25f)
                lineTo(center.x + radius * 0.75f, center.y - radius * 0.8f)
                lineTo(center.x - radius * 0.75f, center.y - radius * 0.8f)
                lineTo(center.x - radius * 0.92f, center.y + radius * 0.25f)
                close()
            }
            drawPath(path, color = primary)
            drawPath(path, color = CrimsonAlert, style = Stroke(width = radius * 0.1f))
            drawCircle(color = SolarGold, radius = radius * 0.24f, center = center)

            // Mini HP Bar
            if (e.hp < e.maxHp) {
                val barW = radius * 1.6f
                val barH = radius * 0.2f
                val left = center.x - barW * 0.5f
                val top = center.y - radius * 1.25f
                drawRoundRect(
                    color = Color.Black.copy(alpha = 0.55f),
                    topLeft = Offset(left, top),
                    size = Size(barW, barH),
                    cornerRadius = CornerRadius(barH, barH),
                )
                drawRoundRect(
                    color = CrimsonAlert,
                    topLeft = Offset(left, top),
                    size = Size(barW * (e.hp.toFloat() / e.maxHp.toFloat()).coerceIn(0f, 1f), barH),
                    cornerRadius = CornerRadius(barH, barH),
                )
            }
        }
        EnemyType.BOSS -> {
            val hullColor = if (flash) StarlightWhite else Color(0xFF2E1256)
            val rimColor = if (flash) StarlightWhite else NeonMagenta
            // Outer glow
            drawCircle(color = NeonMagenta.copy(alpha = 0.22f), radius = radius * 1.35f, center = center)
            // Main dreadnought body
            val path = Path().apply {
                moveTo(center.x, center.y + radius * 0.95f)
                lineTo(center.x + radius * 0.55f, center.y + radius * 0.55f)
                lineTo(center.x + radius * 1.15f, center.y + radius * 0.15f)
                lineTo(center.x + radius * 0.85f, center.y - radius * 0.72f)
                lineTo(center.x, center.y - radius * 0.95f)
                lineTo(center.x - radius * 0.85f, center.y - radius * 0.72f)
                lineTo(center.x - radius * 1.15f, center.y + radius * 0.15f)
                lineTo(center.x - radius * 0.55f, center.y + radius * 0.55f)
                close()
            }
            drawPath(path, color = hullColor)
            drawPath(path, color = rimColor, style = Stroke(width = radius * 0.08f))
            // Glowing core
            drawCircle(color = NeonCyan, radius = radius * 0.34f, center = center)
            drawCircle(color = StarlightWhite, radius = radius * 0.16f, center = center)
        }
    }
}

private fun DrawScope.drawCollectible(
    type: PowerUpType,
    center: Offset,
    radius: Float,
    rotation: Float,
) {
    drawCircle(color = type.color.copy(alpha = 0.22f), radius = radius * 1.5f, center = center)
    when (type) {
        PowerUpType.STAR -> {
            rotate(degrees = rotation, pivot = center) {
                val starPath = Path()
                for (i in 0 until 10) {
                    val r = if (i % 2 == 0) radius * 1.05f else radius * 0.45f
                    val angle = (i * PI / 5.0 - PI / 2.0).toFloat()
                    val x = center.x + cos(angle) * r
                    val y = center.y + sin(angle) * r
                    if (i == 0) starPath.moveTo(x, y) else starPath.lineTo(x, y)
                }
                starPath.close()
                drawPath(starPath, color = SolarGold)
                drawPath(starPath, color = StarlightWhite.copy(alpha = 0.7f), style = Stroke(width = radius * 0.1f))
            }
        }
        PowerUpType.SHIELD -> {
            drawCircle(color = EmeraldShield, radius = radius * 0.9f, center = center, style = Stroke(width = radius * 0.22f))
            drawCircle(color = StarlightWhite, radius = radius * 0.36f, center = center)
        }
        PowerUpType.TRIPLE_SHOT -> {
            drawCircle(color = NeonCyan, radius = radius * 0.95f, center = center, style = Stroke(width = radius * 0.16f))
            for (dx in listOf(-0.4f, 0f, 0.4f)) {
                drawLine(
                    color = StarlightWhite,
                    start = Offset(center.x + radius * dx, center.y + radius * 0.38f),
                    end = Offset(center.x + radius * dx, center.y - radius * 0.42f),
                    strokeWidth = radius * 0.18f,
                    cap = StrokeCap.Round,
                )
            }
        }
        PowerUpType.MAGNET -> {
            drawCircle(color = NeonViolet, radius = radius * 0.95f, center = center, style = Stroke(width = radius * 0.18f))
            drawCircle(color = StarlightWhite, radius = radius * 0.42f, center = center, style = Stroke(width = radius * 0.14f))
        }
        PowerUpType.REPAIR -> {
            drawCircle(color = CrimsonAlert, radius = radius * 0.95f, center = center, style = Stroke(width = radius * 0.16f))
            drawLine(
                color = StarlightWhite,
                start = Offset(center.x - radius * 0.42f, center.y),
                end = Offset(center.x + radius * 0.42f, center.y),
                strokeWidth = radius * 0.22f,
                cap = StrokeCap.Round,
            )
            drawLine(
                color = StarlightWhite,
                start = Offset(center.x, center.y - radius * 0.42f),
                end = Offset(center.x, center.y + radius * 0.42f),
                strokeWidth = radius * 0.22f,
                cap = StrokeCap.Round,
            )
        }
    }
}

private fun DrawScope.drawFloatingPopup(
    textMeasurer: TextMeasurer,
    text: String,
    center: Offset,
    color: Color,
) {
    val result = textMeasurer.measure(
        text = text,
        style = TextStyle(
            fontFamily = VazirmatnFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            color = color,
        ),
    )
    drawText(
        textLayoutResult = result,
        topLeft = Offset(center.x - result.size.width / 2f, center.y - result.size.height / 2f),
    )
}
