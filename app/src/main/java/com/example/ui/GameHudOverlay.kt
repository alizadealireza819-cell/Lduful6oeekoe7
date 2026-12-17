package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.game.HudSnapshot
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.EmeraldShield
import com.example.ui.theme.HullSurface
import com.example.ui.theme.MistGray
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonMagenta
import com.example.ui.theme.NeonViolet
import com.example.ui.theme.OutlineCosmic
import com.example.ui.theme.SolarGold
import com.example.ui.theme.SpaceVoid
import com.example.ui.theme.StarlightWhite

@Composable
fun GameHudOverlay(
    hud: HudSnapshot,
    onPauseClick: () -> Unit,
    onPulseClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = 16.dp, vertical = 12.dp),
    ) {
        // Top HUD Strip
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                // Score & Combo Card
                Surface(
                    color = HullSurface.copy(alpha = 0.82f),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, OutlineCosmic),
                    modifier = Modifier.testTag("score_hud"),
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text(
                                text = "${hud.score}",
                                style = MaterialTheme.typography.headlineSmall.copy(
                                    fontFamily = MaterialTheme.typography.labelMedium.fontFamily,
                                ),
                                color = StarlightWhite,
                            )
                            if (hud.combo > 1) {
                                Surface(
                                    color = SolarGold.copy(alpha = 0.2f),
                                    shape = RoundedCornerShape(8.dp),
                                ) {
                                    Text(
                                        text = "x${hud.combo}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = SolarGold,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                    )
                                }
                            }
                        }
                        if (hud.combo > 1) {
                            Spacer(modifier = Modifier.height(4.dp))
                            LinearProgressIndicator(
                                progress = { hud.comboProgress },
                                modifier = Modifier
                                    .width(72.dp)
                                    .height(3.dp)
                                    .clip(CircleShape),
                                color = SolarGold,
                                trackColor = SpaceVoid,
                            )
                        }
                    }
                }

                // Wave & Stars Pill
                Surface(
                    color = HullSurface.copy(alpha = 0.82f),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, OutlineCosmic),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Text(
                            text = "${stringResource(R.string.wave_label)} ${hud.wave}",
                            style = MaterialTheme.typography.labelLarge,
                            color = NeonCyan,
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Star,
                                contentDescription = null,
                                tint = SolarGold,
                                modifier = Modifier.size(16.dp),
                            )
                            Text(
                                text = "${hud.runStars}",
                                style = MaterialTheme.typography.labelMedium,
                                color = SolarGold,
                            )
                        }
                    }
                }

                // Pause Button (48dp+ touch target)
                FilledIconButton(
                    onClick = onPauseClick,
                    colors = IconButtonDefaults.filledIconButtonColors(
                        containerColor = HullSurface.copy(alpha = 0.88f),
                        contentColor = StarlightWhite,
                    ),
                    modifier = Modifier.testTag("pause_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Pause,
                        contentDescription = stringResource(R.string.cd_pause_game),
                    )
                }
            }

            // Hull Hearts + Active Powerups Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    repeat(hud.maxHp) { index ->
                        val active = index < hud.hp
                        Icon(
                            imageVector = if (active) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                            contentDescription = null,
                            tint = if (active) CrimsonAlert else MistGray.copy(alpha = 0.4f),
                            modifier = Modifier.size(20.dp),
                        )
                    }
                    if (hud.hasShield) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.Rounded.Shield,
                            contentDescription = null,
                            tint = EmeraldShield,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (hud.tripleShotTimer > 0f) {
                        PowerUpTimerBadge(
                            label = "3x",
                            seconds = hud.tripleShotTimer.toInt() + 1,
                            color = NeonCyan,
                        )
                    }
                    if (hud.magnetTimer > 0f) {
                        PowerUpTimerBadge(
                            label = "مگنت",
                            seconds = hud.magnetTimer.toInt() + 1,
                            color = NeonViolet,
                        )
                    }
                }
            }

            // Boss HP Bar
            AnimatedVisibility(
                visible = hud.bossHpFraction != null,
                enter = fadeIn(),
                exit = fadeOut(),
            ) {
                Surface(
                    color = HullSurface.copy(alpha = 0.88f),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, NeonMagenta),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)) {
                        Text(
                            text = "فرمانده مدار",
                            style = MaterialTheme.typography.labelLarge,
                            color = NeonMagenta,
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        LinearProgressIndicator(
                            progress = { hud.bossHpFraction ?: 0f },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(7.dp)
                                .clip(CircleShape),
                            color = NeonMagenta,
                            trackColor = SpaceVoid,
                        )
                    }
                }
            }
        }

        // Boss Incoming Alert Banner
        AnimatedVisibility(
            visible = hud.bossWarningTimer > 0f,
            enter = fadeIn() + scaleIn(),
            exit = fadeOut() + scaleOut(),
            modifier = Modifier.align(Alignment.Center),
        ) {
            Surface(
                color = CrimsonAlert.copy(alpha = 0.22f),
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.5.dp, CrimsonAlert),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Warning,
                        contentDescription = null,
                        tint = SolarGold,
                    )
                    Text(
                        text = stringResource(R.string.boss_warning),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = StarlightWhite,
                    )
                }
            }
        }

        // Bottom Plasma Pulse Bomb Button
        val pulseReady = hud.pulseCharge >= 1f
        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(bottom = 8.dp),
        ) {
            Surface(
                onClick = { if (pulseReady) onPulseClick() },
                enabled = pulseReady,
                shape = CircleShape,
                color = if (pulseReady) NeonCyan.copy(alpha = 0.24f) else HullSurface.copy(alpha = 0.72f),
                border = BorderStroke(
                    width = if (pulseReady) 2.dp else 1.dp,
                    brush = Brush.linearGradient(
                        if (pulseReady) listOf(NeonCyan, NeonMagenta) else listOf(OutlineCosmic, OutlineCosmic),
                    ),
                ),
                modifier = Modifier
                    .size(64.dp)
                    .testTag("pulse_bomb_button"),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(
                        progress = { hud.pulseCharge },
                        modifier = Modifier.size(56.dp),
                        color = if (pulseReady) NeonCyan else NeonMagenta,
                        trackColor = SpaceVoid.copy(alpha = 0.5f),
                        strokeWidth = 3.5.dp,
                    )
                    Icon(
                        imageVector = Icons.Rounded.Bolt,
                        contentDescription = stringResource(R.string.cd_pulse_bomb),
                        tint = if (pulseReady) StarlightWhite else MistGray,
                        modifier = Modifier
                            .size(28.dp)
                            .background(
                                color = if (pulseReady) NeonCyan.copy(alpha = 0.22f) else SpaceVoid.copy(alpha = 0.0f),
                                shape = CircleShape,
                            ),
                    )
                }
            }
        }
    }
}

@Composable
private fun PowerUpTimerBadge(
    label: String,
    seconds: Int,
    color: androidx.compose.ui.graphics.Color,
) {
    Surface(
        color = color.copy(alpha = 0.18f),
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, color.copy(alpha = 0.7f)),
    ) {
        Text(
            text = "$label ${seconds}s",
            style = MaterialTheme.typography.labelMedium,
            color = color,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
        )
    }
}
