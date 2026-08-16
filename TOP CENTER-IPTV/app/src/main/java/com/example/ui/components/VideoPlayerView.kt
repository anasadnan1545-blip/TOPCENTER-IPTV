package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AspectRatio
import androidx.compose.material.icons.filled.Audiotrack
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material.icons.filled.HighQuality
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Channel
import com.example.ui.theme.BrandCyan
import com.example.ui.theme.BrandEmerald
import com.example.ui.theme.BrandGold
import com.example.ui.theme.BrandRedLive
import com.example.ui.theme.DarkBackground
import kotlinx.coroutines.delay
import kotlin.math.sin

@Composable
fun VideoPlayerView(
    channel: Channel,
    onPreviousChannel: () -> Unit = {},
    onNextChannel: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    var isPlaying by remember { mutableStateOf(true) }
    var isFullScreen by remember { mutableStateOf(false) }
    var showControls by remember { mutableStateOf(true) }
    var selectedQuality by remember { mutableStateOf(channel.resolution) }
    var selectedAudioTrack by remember { mutableStateOf(channel.audioLanguages.firstOrNull() ?: "العربية") }
    var showQualityMenu by remember { mutableStateOf(false) }
    var showAudioMenu by remember { mutableStateOf(false) }
    var volume by remember { mutableFloatStateOf(0.85f) }
    var showVolumeSlider by remember { mutableStateOf(false) }

    // Auto-hide controls after 4 seconds of inactivity
    LaunchedEffect(showControls, isPlaying) {
        if (showControls && isPlaying) {
            delay(4000)
            showControls = false
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "stream_animation")
    val pulse by infiniteTransition.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )
    val waveOffset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(4000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "wave"
    )

    Box(
        modifier = modifier
            .testTag("video_player_container")
            .clip(RoundedCornerShape(if (isFullScreen) 0.dp else 16.dp))
            .background(DarkBackground)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) {
                showControls = !showControls
            }
    ) {
        // Stream Background Simulation with Dynamic Cinematic Wave Canvas
        Box(
            modifier = Modifier
                .fillMaxSize()
                .drawBehind {
                    // Dark luxury TV backdrop
                    drawRect(
                        brush = Brush.radialGradient(
                            colors = listOf(Color(0xFF142238), Color(0xFF080D18), Color(0xFF03050A)),
                            center = Offset(size.width / 2, size.height / 2),
                            radius = size.width * 0.8f
                        )
                    )

                    // Dynamic wave pattern
                    if (isPlaying) {
                        val centerY = size.height * 0.55f
                        val waveWidth = size.width
                        val step = 8f
                        var prevX = 0f
                        var prevY = centerY

                        for (x in 0..waveWidth.toInt() step step.toInt()) {
                            val rad = Math.toRadians((x + waveOffset * 2).toDouble())
                            val y = (centerY + sin(rad) * 22f * pulse).toFloat()
                            if (x > 0) {
                                drawLine(
                                    color = BrandCyan.copy(alpha = 0.45f),
                                    start = Offset(prevX, prevY),
                                    end = Offset(x.toFloat(), y),
                                    strokeWidth = 3f
                                )
                                drawLine(
                                    color = BrandGold.copy(alpha = 0.25f),
                                    start = Offset(prevX, prevY + 12f),
                                    end = Offset(x.toFloat(), y + 12f),
                                    strokeWidth = 2f
                                )
                            }
                            prevX = x.toFloat()
                            prevY = y
                        }
                    }
                }
        ) {
            // Live Channel Watermark & Central TV Visualizer
            Column(
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color.Black.copy(alpha = 0.6f),
                    modifier = Modifier.padding(bottom = 8.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(if (isPlaying) BrandRedLive else Color.Gray)
                        )
                        Text(
                            text = if (isPlaying) "TOP CENTER LIVE STREAM" else "PAUSED",
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        )
                        Text(
                            text = "• ${channel.resolution}",
                            color = BrandCyan,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Text(
                    text = channel.name,
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    text = channel.currentShowArabic,
                    color = BrandGold,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }

        // Top Overlay Bar: Channel Info & Badges
        AnimatedVisibility(
            visible = showControls,
            modifier = Modifier.align(Alignment.TopCenter)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color.Black.copy(alpha = 0.85f), Color.Transparent)
                        )
                    )
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = BrandRedLive
                    ) {
                        Text(
                            text = "LIVE",
                            color = Color.White,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Black,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = Color(0xFF1E293B)
                    ) {
                        Text(
                            text = "CH ${channel.number}",
                            color = BrandCyan,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }

                    Column {
                        Text(
                            text = channel.name,
                            color = Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                        Text(
                            text = "${channel.pingMs}ms • ${channel.bitrate} • 60 FPS",
                            color = BrandEmerald,
                            fontSize = 10.sp
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    // Audio track switcher
                    Box {
                        IconButton(
                            onClick = { showAudioMenu = true },
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Audiotrack,
                                contentDescription = "Audio track",
                                tint = Color.White
                            )
                        }
                        DropdownMenu(
                            expanded = showAudioMenu,
                            onDismissRequest = { showAudioMenu = false },
                            modifier = Modifier.background(Color(0xFF131B2E))
                        ) {
                            channel.audioLanguages.forEach { track ->
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            text = track,
                                            color = if (track == selectedAudioTrack) BrandCyan else Color.White,
                                            fontWeight = if (track == selectedAudioTrack) FontWeight.Bold else FontWeight.Normal
                                        )
                                    },
                                    onClick = {
                                        selectedAudioTrack = track
                                        showAudioMenu = false
                                    }
                                )
                            }
                        }
                    }

                    // Quality switcher
                    Box {
                        IconButton(
                            onClick = { showQualityMenu = true },
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.HighQuality,
                                contentDescription = "Quality",
                                tint = BrandGold
                            )
                        }
                        DropdownMenu(
                            expanded = showQualityMenu,
                            onDismissRequest = { showQualityMenu = false },
                            modifier = Modifier.background(Color(0xFF131B2E))
                        ) {
                            listOf("4K HDR (22 Mbps)", "1080p 60FPS (12 Mbps)", "720p HD (6 Mbps)", "تلقائي (Auto Adaptive)").forEach { q ->
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            text = q,
                                            color = if (q.startsWith(selectedQuality)) BrandCyan else Color.White
                                        )
                                    },
                                    onClick = {
                                        selectedQuality = q.substringBefore(" ")
                                        showQualityMenu = false
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }

        // Bottom Controls Bar: Progress, Channel Zapper, Fullscreen
        AnimatedVisibility(
            visible = showControls,
            modifier = Modifier.align(Alignment.BottomCenter)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.92f))
                        )
                    )
                    .padding(horizontal = 14.dp, vertical = 8.dp)
            ) {
                // Program EPG Progress Bar
                Column(modifier = Modifier.padding(bottom = 6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = channel.currentShowArabic,
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "التالي: ${channel.nextShowArabic}",
                            color = Color(0xFF94A3B8),
                            fontSize = 10.sp
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    LinearProgressIndicator(
                        progress = { channel.showProgress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(4.dp)
                            .clip(RoundedCornerShape(2.dp)),
                        color = BrandCyan,
                        trackColor = Color.White.copy(alpha = 0.2f),
                    )
                }

                // Control Buttons Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        // Previous Channel
                        IconButton(
                            onClick = onPreviousChannel,
                            modifier = Modifier
                                .size(38.dp)
                                .testTag("btn_prev_channel")
                        ) {
                            Icon(
                                imageVector = Icons.Default.SkipPrevious,
                                contentDescription = "Previous Channel",
                                tint = Color.White
                            )
                        }

                        // Play / Pause
                        Surface(
                            shape = CircleShape,
                            color = BrandCyan,
                            modifier = Modifier.size(40.dp)
                        ) {
                            IconButton(
                                onClick = { isPlaying = !isPlaying },
                                modifier = Modifier.testTag("btn_play_pause")
                            ) {
                                Icon(
                                    imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                    contentDescription = if (isPlaying) "Pause" else "Play",
                                    tint = Color.Black
                                )
                            }
                        }

                        // Next Channel
                        IconButton(
                            onClick = onNextChannel,
                            modifier = Modifier
                                .size(38.dp)
                                .testTag("btn_next_channel")
                        ) {
                            Icon(
                                imageVector = Icons.Default.SkipNext,
                                contentDescription = "Next Channel",
                                tint = Color.White
                            )
                        }
                    }

                    // Volume & Aspect & Fullscreen
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        // Volume toggle
                        IconButton(
                            onClick = { showVolumeSlider = !showVolumeSlider },
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                contentDescription = "Volume",
                                tint = if (showVolumeSlider) BrandCyan else Color.White
                            )
                        }

                        if (showVolumeSlider) {
                            Slider(
                                value = volume,
                                onValueChange = { volume = it },
                                modifier = Modifier.width(80.dp),
                                colors = SliderDefaults.colors(
                                    thumbColor = BrandCyan,
                                    activeTrackColor = BrandCyan
                                )
                            )
                        }

                        // Aspect ratio
                        IconButton(
                            onClick = { /* Toggle aspect ratio mode */ },
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.AspectRatio,
                                contentDescription = "Aspect Ratio",
                                tint = Color.White
                            )
                        }

                        // FullScreen Toggle
                        IconButton(
                            onClick = { isFullScreen = !isFullScreen },
                            modifier = Modifier
                                .size(36.dp)
                                .testTag("btn_fullscreen")
                        ) {
                            Icon(
                                imageVector = if (isFullScreen) Icons.Default.FullscreenExit else Icons.Default.Fullscreen,
                                contentDescription = "Fullscreen",
                                tint = BrandGold
                            )
                        }
                    }
                }
            }
        }
    }
}
