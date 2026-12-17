package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.R
import com.example.data.PlayerStats
import com.example.game.LastRunSummary
import com.example.game.ShipCatalog
import com.example.game.ShipSpec
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.EmeraldShield
import com.example.ui.theme.HullSurface
import com.example.ui.theme.HullSurfaceElevated
import com.example.ui.theme.MistGray
import com.example.ui.theme.NebulaDeep
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonMagenta
import com.example.ui.theme.OutlineCosmic
import com.example.ui.theme.SolarGold
import com.example.ui.theme.SpaceVoid
import com.example.ui.theme.StarlightWhite

@Composable
fun HomeMenuOverlay(
    stats: PlayerStats,
    onStartGame: () -> Unit,
    onOpenHangar: () -> Unit,
    onToggleSound: () -> Unit,
    onToggleHaptics: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val selectedShip = ShipCatalog.byId(stats.selectedShipId)

    Box(modifier = modifier.fillMaxSize()) {
        // Generated cosmic nebula illustration layered transparently over the live starfield
        Image(
            painter = painterResource(id = R.drawable.img_space_backdrop),
            contentDescription = stringResource(R.string.cd_hero_backdrop),
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .alpha(0.45f),
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            SpaceVoid.copy(alpha = 0.55f),
                            Color.Transparent,
                            SpaceVoid.copy(alpha = 0.88f),
                        ),
                    ),
                ),
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 24.dp, vertical = 20.dp)
                .widthIn(max = 540.dp)
                .align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            // Top Controls Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    color = HullSurface.copy(alpha = 0.84f),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, OutlineCosmic),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Star,
                            contentDescription = null,
                            tint = SolarGold,
                            modifier = Modifier.size(18.dp),
                        )
                        Text(
                            text = "${stats.totalStars}",
                            style = MaterialTheme.typography.titleMedium,
                            color = SolarGold,
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(
                        color = HullSurface.copy(alpha = 0.84f),
                        shape = CircleShape,
                        border = BorderStroke(1.dp, OutlineCosmic),
                    ) {
                        IconButton(
                            onClick = onToggleSound,
                            modifier = Modifier.testTag("sound_toggle_button"),
                        ) {
                            Icon(
                                imageVector = if (stats.soundEnabled) Icons.AutoMirrored.Rounded.VolumeUp else Icons.AutoMirrored.Rounded.VolumeOff,
                                contentDescription = stringResource(R.string.cd_sound_toggle),
                                tint = if (stats.soundEnabled) NeonCyan else MistGray,
                            )
                        }
                    }

                    Surface(
                        color = HullSurface.copy(alpha = 0.84f),
                        shape = CircleShape,
                        border = BorderStroke(1.dp, OutlineCosmic),
                    ) {
                        IconButton(
                            onClick = onToggleHaptics,
                            modifier = Modifier.testTag("haptics_toggle_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Vibration,
                                contentDescription = stringResource(R.string.cd_haptics_toggle),
                                tint = if (stats.hapticsEnabled) NeonMagenta else MistGray,
                            )
                        }
                    }
                }
            }

            // Hero Center: Title + Selected Starfighter Showcase
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.displayLarge,
                    color = StarlightWhite,
                    textAlign = TextAlign.Center,
                )
                Text(
                    text = stringResource(R.string.game_subtitle),
                    style = MaterialTheme.typography.titleMedium,
                    color = NeonCyan,
                    textAlign = TextAlign.Center,
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Glowing Ship Showcase Circle
                Surface(
                    color = HullSurface.copy(alpha = 0.6f),
                    shape = CircleShape,
                    border = BorderStroke(1.5.dp, selectedShip.primaryColor.copy(alpha = 0.7f)),
                    modifier = Modifier.size(132.dp),
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawStarfighter(
                            center = Offset(size.width / 2f, size.height / 2f + 4f),
                            radius = size.minDimension * 0.28f,
                            bankAngle = -10f,
                            shipSpec = selectedShip,
                        )
                    }
                }

                Text(
                    text = selectedShip.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = StarlightWhite,
                )
            }

            // Bottom Stats + Action Buttons
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    StatCard(
                        label = stringResource(R.string.best_score),
                        value = "${stats.highScore}",
                        accent = NeonCyan,
                        modifier = Modifier.weight(1f),
                    )
                    StatCard(
                        label = stringResource(R.string.best_wave),
                        value = "${stats.bestWave}",
                        accent = NeonMagenta,
                        modifier = Modifier.weight(1f),
                    )
                }

                Button(
                    onClick = onStartGame,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = NeonCyan,
                        contentColor = SpaceVoid,
                    ),
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(58.dp)
                        .testTag("start_game_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(26.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.play_now),
                        style = MaterialTheme.typography.titleLarge,
                    )
                }

                FilledTonalButton(
                    onClick = onOpenHangar,
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = HullSurfaceElevated,
                        contentColor = StarlightWhite,
                    ),
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("open_hangar_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.RocketLaunch,
                        contentDescription = stringResource(R.string.cd_ship_hangar),
                        tint = SolarGold,
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.hangar_title),
                        style = MaterialTheme.typography.titleMedium,
                    )
                }

                Text(
                    text = stringResource(R.string.how_to_play_tip),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MistGray,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

@Composable
private fun StatCard(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        color = HullSurface.copy(alpha = 0.85f),
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, OutlineCosmic),
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                color = MistGray,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontFamily = MaterialTheme.typography.labelMedium.fontFamily,
                ),
                color = accent,
            )
        }
    }
}

@Composable
fun HangarDialog(
    stats: PlayerStats,
    onSelectShip: (ShipSpec) -> Unit,
    onClose: () -> Unit,
) {
    BackHandler { onClose() }

    Dialog(onDismissRequest = onClose) {
        Surface(
            color = NebulaDeep,
            shape = RoundedCornerShape(24.dp),
            border = BorderStroke(1.5.dp, OutlineCosmic),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(R.string.hangar_title),
                        style = MaterialTheme.typography.headlineSmall,
                        color = StarlightWhite,
                    )
                    IconButton(
                        onClick = onClose,
                        modifier = Modifier.testTag("close_hangar_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = stringResource(R.string.cd_close_dialog),
                            tint = MistGray,
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Star,
                        contentDescription = null,
                        tint = SolarGold,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = "${stringResource(R.string.total_stars)}: ${stats.totalStars}",
                        style = MaterialTheme.typography.bodyLarge,
                        color = SolarGold,
                    )
                }

                ShipCatalog.ships.forEach { ship ->
                    val unlocked = stats.unlockedShipIds.contains(ship.id)
                    val selected = stats.selectedShipId == ship.id
                    val canAfford = stats.totalStars >= ship.unlockCostStars

                    Surface(
                        onClick = {
                            if (unlocked || canAfford) {
                                onSelectShip(ship)
                            }
                        },
                        enabled = unlocked || canAfford,
                        color = if (selected) HullSurfaceElevated else HullSurface,
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(
                            width = if (selected) 2.dp else 1.dp,
                            color = if (selected) ship.primaryColor else OutlineCosmic,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("ship_card_${ship.id}"),
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Canvas(modifier = Modifier.size(48.dp)) {
                                drawStarfighter(
                                    center = Offset(size.width / 2f, size.height / 2f),
                                    radius = size.minDimension * 0.36f,
                                    bankAngle = 0f,
                                    shipSpec = ship,
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = ship.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = StarlightWhite,
                                )
                                Text(
                                    text = ship.tagline,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MistGray,
                                )
                            }
                            when {
                                selected -> {
                                    Icon(
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = null,
                                        tint = EmeraldShield,
                                    )
                                }
                                unlocked -> {
                                    Text(
                                        text = "انتخاب",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = NeonCyan,
                                    )
                                }
                                else -> {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Lock,
                                            contentDescription = null,
                                            tint = if (canAfford) SolarGold else MistGray,
                                            modifier = Modifier.size(16.dp),
                                        )
                                        Text(
                                            text = "${ship.unlockCostStars}",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = if (canAfford) SolarGold else MistGray,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PauseOverlay(
    soundEnabled: Boolean,
    onResume: () -> Unit,
    onRestart: () -> Unit,
    onToggleSound: () -> Unit,
    onBackToMenu: () -> Unit,
) {
    BackHandler { onResume() }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(SpaceVoid.copy(alpha = 0.78f))
            .padding(24.dp),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            color = NebulaDeep,
            shape = RoundedCornerShape(24.dp),
            border = BorderStroke(1.5.dp, OutlineCosmic),
            modifier = Modifier.widthIn(max = 380.dp).fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = stringResource(R.string.paused_title),
                    style = MaterialTheme.typography.headlineLarge,
                    color = StarlightWhite,
                )
                Spacer(modifier = Modifier.height(4.dp))

                Button(
                    onClick = onResume,
                    colors = ButtonDefaults.buttonColors(containerColor = NeonCyan, contentColor = SpaceVoid),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth().height(52.dp).testTag("resume_button"),
                ) {
                    Icon(imageVector = Icons.Rounded.PlayArrow, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(stringResource(R.string.resume_game), style = MaterialTheme.typography.titleMedium)
                }

                FilledTonalButton(
                    onClick = onRestart,
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = HullSurfaceElevated,
                        contentColor = StarlightWhite,
                    ),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth().height(50.dp).testTag("restart_from_pause_button"),
                ) {
                    Icon(imageVector = Icons.Rounded.Refresh, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(stringResource(R.string.restart_game), style = MaterialTheme.typography.titleMedium)
                }

                OutlinedButton(
                    onClick = onToggleSound,
                    border = BorderStroke(1.dp, OutlineCosmic),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("pause_sound_button"),
                ) {
                    Icon(
                        imageVector = if (soundEnabled) Icons.AutoMirrored.Rounded.VolumeUp else Icons.AutoMirrored.Rounded.VolumeOff,
                        contentDescription = null,
                        tint = NeonCyan,
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(if (soundEnabled) R.string.sound_on else R.string.sound_off),
                        color = StarlightWhite,
                    )
                }

                OutlinedButton(
                    onClick = onBackToMenu,
                    border = BorderStroke(1.dp, OutlineCosmic),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("menu_from_pause_button"),
                ) {
                    Icon(imageVector = Icons.Rounded.Home, contentDescription = null, tint = MistGray)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(stringResource(R.string.back_to_menu), color = MistGray)
                }
            }
        }
    }
}

@Composable
fun GameOverOverlay(
    summary: LastRunSummary,
    highScore: Int,
    onPlayAgain: () -> Unit,
    onBackToMenu: () -> Unit,
) {
    BackHandler { onBackToMenu() }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(SpaceVoid.copy(alpha = 0.82f))
            .padding(24.dp),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            color = NebulaDeep,
            shape = RoundedCornerShape(26.dp),
            border = BorderStroke(1.5.dp, if (summary.isNewRecord) SolarGold else CrimsonAlert.copy(alpha = 0.7f)),
            modifier = Modifier.widthIn(max = 400.dp).fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                if (summary.isNewRecord) {
                    Surface(
                        color = SolarGold.copy(alpha = 0.2f),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, SolarGold),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = SolarGold, modifier = Modifier.size(18.dp))
                            Text(
                                text = stringResource(R.string.new_record_badge),
                                style = MaterialTheme.typography.labelLarge,
                                color = SolarGold,
                            )
                        }
                    }
                }

                Text(
                    text = stringResource(R.string.game_over_title),
                    style = MaterialTheme.typography.headlineLarge,
                    color = StarlightWhite,
                )

                Text(
                    text = "${summary.score}",
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontFamily = MaterialTheme.typography.labelMedium.fontFamily,
                        fontWeight = FontWeight.Bold,
                    ),
                    color = NeonCyan,
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    StatCard(
                        label = stringResource(R.string.wave_label),
                        value = "${summary.wave}",
                        accent = NeonMagenta,
                        modifier = Modifier.weight(1f),
                    )
                    StatCard(
                        label = stringResource(R.string.best_score),
                        value = "$highScore",
                        accent = NeonCyan,
                        modifier = Modifier.weight(1f),
                    )
                    StatCard(
                        label = "ستاره",
                        value = "+${summary.starsEarned}",
                        accent = SolarGold,
                        modifier = Modifier.weight(1f),
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                Button(
                    onClick = onPlayAgain,
                    colors = ButtonDefaults.buttonColors(containerColor = NeonCyan, contentColor = SpaceVoid),
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.fillMaxWidth().height(54.dp).testTag("play_again_button"),
                ) {
                    Icon(imageVector = Icons.Rounded.Refresh, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(stringResource(R.string.restart_game), style = MaterialTheme.typography.titleLarge)
                }

                OutlinedButton(
                    onClick = onBackToMenu,
                    border = BorderStroke(1.dp, OutlineCosmic),
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("back_to_menu_button"),
                ) {
                    Icon(imageVector = Icons.Rounded.Home, contentDescription = null, tint = MistGray)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(stringResource(R.string.back_to_menu), color = MistGray)
                }
            }
        }
    }
}
