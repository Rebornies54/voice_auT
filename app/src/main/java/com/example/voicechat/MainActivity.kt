package com.example.voicechat

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material.icons.automirrored.filled.*
import androidx.compose.material3.*
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.voicechat.ui.theme.*
import kotlinx.coroutines.delay
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.PathEffect
import kotlin.math.sin
import kotlin.math.cos
import kotlin.math.PI
import androidx.compose.material3.TopAppBar

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            var isNightMode by remember { mutableStateOf(false) }

            VoiceChatTheme(darkTheme = isNightMode) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = Color.Transparent
                ) {
                    VoiceChatScreen(
                        isNightMode = isNightMode,
                        onNightModeToggle = { isNightMode = !isNightMode }
                    )
                }
            }
        }
    }
}

@Composable
fun VoiceChatScreen(
    isNightMode: Boolean,
    onNightModeToggle: () -> Unit
) {
    var isRecording by remember { mutableStateOf(false) }
    var voiceLevel by remember { mutableStateOf(0) } // 0: silent, 1: low, 2: medium, 3: high
    var showHelp by remember { mutableStateOf(false) }

    AppBackground(isNightMode) {
        Column(Modifier.fillMaxSize()) {
            AppTopBar(
                title = "Voice Chat",
                onBack = { /* TODO */ },
                onHelp = { showHelp = true }
            )

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                VoiceAnimation(
                    isRecording = isRecording,
                    voiceLevel = voiceLevel,
                    onVoiceLevelChange = { voiceLevel = it },
                    isNightMode = isNightMode
                )
            }

            StatusText(isRecording = isRecording, voiceLevel = voiceLevel)

            AppBottomBar(
                isRecording = isRecording,
                voiceLevel = voiceLevel,
                onRecordingToggle = { isRecording = !isRecording },
                isNightMode = isNightMode,
                onNightModeToggle = onNightModeToggle
            )
        }

        if (showHelp) HelpDialog(onDismiss = { showHelp = false })
    }
}

@Composable
fun TopBar(
    onCloseClick: () -> Unit,
    onHelpClick: () -> Unit
) {
    val haptic = LocalHapticFeedback.current

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Close button - larger and more visible
        Button(
            onClick = {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                onCloseClick()
            },
            modifier = Modifier
                .height(56.dp)
                .semantics { contentDescription = "Close application" },
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF2196F3),
                contentColor = Color.White
            ),
            shape = RoundedCornerShape(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = null,
                        modifier = Modifier.size(24.dp)
                    )
                Text(
                    text = "Back",
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }

        // Title
        Text(
            text = "Voice Chat",
            color = Color.White,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold
        )

        // Help button
        Button(
            onClick = {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                onHelpClick()
            },
            modifier = Modifier
                .height(56.dp)
                .semantics { contentDescription = "Get help" },
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF2196F3),
                contentColor = Color.White
            ),
            shape = RoundedCornerShape(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Help,
                        contentDescription = null,
                        modifier = Modifier.size(24.dp)
                    )
                Text(
                    text = "Help",
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}

@Composable
fun StatusText(isRecording: Boolean, voiceLevel: Int) {
    val statusText = when {
        !isRecording -> "Chạm mic để bắt đầu"
        voiceLevel == 0 -> "Đang lắng nghe…"
        voiceLevel == 1 -> "Giọng nhỏ"
        voiceLevel == 2 -> "Nghe rõ"
        voiceLevel == 3 -> "Rất rõ"
        else -> "Đang nghe bạn"
    }
    val statusColor = when {
        !isRecording || voiceLevel == 0 -> MaterialTheme.colorScheme.onSurface
        voiceLevel == 1 -> VoiceLowColor
        voiceLevel == 2 -> VoiceMediumColor
        else -> VoiceHighColor
    }
    GlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 12.dp)
    ) {
        Text(
            statusText,
            color = statusColor,
            style = MaterialTheme.typography.titleMedium,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
fun AppBottomBar(
    isRecording: Boolean,
    voiceLevel: Int,
    onRecordingToggle: () -> Unit,
    isNightMode: Boolean,
    onNightModeToggle: () -> Unit
) {
    val haptic = LocalHapticFeedback.current

    GlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 32.dp, start = 16.dp, end = 16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Dark mode toggle
            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                IconButton(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onNightModeToggle()
                    },
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF2196F3))
                        .semantics {
                            contentDescription = if (isNightMode) "Switch to light mode" else "Switch to dark mode"
                        }
                ) {
                    Icon(
                        imageVector = if (isNightMode) Icons.Default.LightMode else Icons.Default.DarkMode,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(32.dp)
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = if (isNightMode) "Light Mode" else "Dark Mode",
                    color = Color.Black,
                    fontSize = 16.sp,
                    textAlign = TextAlign.Center
                )
            }

            // Main recording button
            Box(
                contentAlignment = Alignment.Center
            ) {
                // Main recording button with its column
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    IconButton(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onRecordingToggle()
                        },
                        modifier = Modifier
                            .size(100.dp)
                            .clip(CircleShape)
                            .background(
                                if (isRecording) {
                                    when (voiceLevel) {
                                        0 -> Color(0xFF2196F3)
                                        1 -> VoiceLowColor
                                        2 -> VoiceMediumColor
                                        3 -> VoiceHighColor
                                        else -> Color(0xFF2196F3)
                                    }
                                } else {
                                    Color(0xFF2196F3)
                                }
                            )
                            .border(
                                width = 4.dp,
                                color = Color.White.copy(alpha = 0.5f),
                                shape = CircleShape
                            )
                            .semantics {
                                contentDescription = if (isRecording) "Stop recording" else "Start recording"
                            }
                    ) {
                        Icon(
                            imageVector = if (isRecording) Icons.Default.Mic else Icons.Default.MicNone,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(48.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = if (isRecording) "Stop" else "Record",
                        color = Color.Black,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                }
            }

            // Transcript button
            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                IconButton(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        /* Handle transcript */
                    },
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF2196F3))
                        .semantics { contentDescription = "View transcript" }
                ) {
                    Icon(
                        imageVector = Icons.Default.Description,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(32.dp)
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Transcript",
                    color = Color.Black,
                    fontSize = 16.sp,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
fun WaveAnimationEffect(
    voiceLevel: Int,
    isNightMode: Boolean
) {
    val waveColors = if (isNightMode) {
        listOf(DarkWaveColor1, DarkWaveColor2, DarkWaveColor3, DarkWaveColor4, DarkWaveColor5)
    } else {
        listOf(WaveColor1, WaveColor2, WaveColor3, WaveColor4, WaveColor5)
    }

    // Calculate amplitude based on voice level
    val baseAmplitude = when (voiceLevel) {
        0 -> 10f
        1 -> 20f
        2 -> 30f
        3 -> 40f
        else -> 10f
    }

    // Create animations for multiple concentric circles
    Box(
        modifier = Modifier
            .size(200.dp)
            .offset(y = 40.dp),  // Position under the button
        contentAlignment = Alignment.Center
    ) {
        // Multiple circles with different animations
        for (i in 0 until 3) {
            val animatedFactor = rememberInfiniteTransition(label = "wave$i").animateFloat(
                initialValue = 0f,
                targetValue = 1f,
                animationSpec = infiniteRepeatable(
                    animation = tween(
                        durationMillis = 2000 + (i * 500),
                        easing = LinearEasing
                    ),
                    repeatMode = RepeatMode.Restart
                ),
                label = "waveFactor$i"
            )

            val animatedScale = rememberInfiniteTransition(label = "scale$i").animateFloat(
                initialValue = 0.4f,
                targetValue = 1.2f,
                animationSpec = infiniteRepeatable(
                    animation = tween(
                        durationMillis = 2000 + (i * 500),
                        easing = EaseInOut
                    ),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "scaleWave$i"
            )

            val animatedAlpha = rememberInfiniteTransition(label = "alpha$i").animateFloat(
                initialValue = 0.7f,
                targetValue = 0f,
                animationSpec = infiniteRepeatable(
                    animation = tween(
                        durationMillis = 2000 + (i * 500),
                        easing = EaseOutQuart
                    ),
                    repeatMode = RepeatMode.Restart
                ),
                label = "alphaWave$i"
            )

            // Draw the circle with wave effect
            Canvas(
                modifier = Modifier
                    .size(200.dp)
                    .scale(animatedScale.value)
                    .alpha(animatedAlpha.value)
                    .graphicsLayer {
                        rotationZ = animatedFactor.value * 360 // Rotation for more effect
                    }
            ) {
                val radius = size.minDimension / 2 * animatedScale.value
                val centerX = size.width / 2
                val centerY = size.height / 2

                // Create a circular wave path with sinusoidal disturbance
                val path = Path()
                val numPoints = 50
                val amplitude = baseAmplitude * (1 + (voiceLevel * 0.2f))

                for (j in 0 until numPoints) {
                    val angle = (j * 2 * PI / numPoints).toFloat()
                    val waveHeight = amplitude * sin((angle * 6) + (animatedFactor.value * 2 * PI)).toFloat()
                    val r = radius + waveHeight

                    val x = centerX + r * cos(angle)
                    val y = centerY + r * sin(angle)

                    if (j == 0) {
                        path.moveTo(x, y)
                    } else {
                        path.lineTo(x, y)
                    }
                }
                path.close()

                // Draw the path with a gradient color
                drawPath(
                    path = path,
                    color = waveColors[i % waveColors.size].copy(alpha = animatedAlpha.value),
                    style = Stroke(
                        width = 8f * voiceLevel.coerceAtLeast(1),
                        cap = StrokeCap.Round
                    )
                )
            }
        }
    }
}

@Composable
fun VoiceAnimation(
    isRecording: Boolean,
    voiceLevel: Int,
    onVoiceLevelChange: (Int) -> Unit,
    isNightMode: Boolean
) {
    // Auto-simulate voice levels when recording
    LaunchedEffect(isRecording) {
        if (isRecording) {
            while (isRecording) {
                // Simulate random voice levels
                val randomLevel = (0..3).random()
                onVoiceLevelChange(randomLevel)
                delay(300 + (0..700).random().toLong()) // Random delay for simulation
            }
        } else {
            onVoiceLevelChange(0) // Silent when not recording
        }
    }

    // Breathing animation for the main circle - slower and gentler for elderly users
    val infiniteTransition = rememberInfiniteTransition(label = "breath")
    val breathScale by infiniteTransition.animateFloat(
        initialValue = 0.95f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(3000, easing = EaseInOut), // Slower animation
            repeatMode = RepeatMode.Reverse
        ),
        label = "breath_scale"
    )

    // Soft rotation for a more vibrant effect
    val rotation by rememberInfiniteTransition(label = "rotation").animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(30000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rotation_angle"
    )

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxWidth()
            .padding(32.dp)
    ) {
        // Luminous background with glow effect when recording is active
        if (isRecording && voiceLevel > 0) {
            Box(
                modifier = Modifier
                    .size(220.dp)
                    .blur(radius = 24.dp)
                    .background(
                        brush = Brush.radialGradient(
                            colors = when (voiceLevel) {
                                1 -> listOf(VoiceLowColor.copy(alpha = 0.25f), Color.Transparent)
                                2 -> listOf(VoiceMediumColor.copy(alpha = 0.3f), Color.Transparent)
                                3 -> listOf(VoiceHighColor.copy(alpha = 0.35f), Color.Transparent)
                                else -> listOf(Color(0xFF2196F3).copy(alpha = 0.2f), Color.Transparent)
                            },
                            radius = 220f
                        )
                    )
            )
        }

        // Background wave effects around the main circle
        if (isRecording) {
            CircularWaveBackground(
                voiceLevel = voiceLevel,
                isNightMode = isNightMode
            )
            
            // Additional wave animation effect
            WaveAnimationEffect(
                voiceLevel = voiceLevel,
                isNightMode = isNightMode
            )
        }

        // Voice level visualization container
        Box(
            modifier = Modifier
                .size(220.dp)
                .scale(breathScale)
                .clip(CircleShape)
                .background(
                    brush = if (isRecording && voiceLevel > 0) {
                        Brush.radialGradient(
                            colors = when (voiceLevel) {
                                1 -> listOf(
                                    VoiceLowColor.copy(alpha = 0.2f),
                                    Color.White.copy(alpha = 0.9f)
                                )
                                2 -> listOf(
                                    VoiceMediumColor.copy(alpha = 0.3f),
                                    Color.White.copy(alpha = 0.9f)
                                )
                                3 -> listOf(
                                    VoiceHighColor.copy(alpha = 0.4f),
                                    Color.White.copy(alpha = 0.9f)
                                )
                                else -> listOf(
                                    Color(0xFF2196F3).copy(alpha = 0.1f),
                                    Color.White.copy(alpha = 0.9f)
                                )
                            }
                        )
                    } else {
                        Brush.radialGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.9f),
                                Color.White.copy(alpha = 0.9f)
                            )
                        )
                    }
                )
                .border(
                    width = 8.dp,
                    brush = Brush.linearGradient(
                        colors = when {
                            !isRecording -> listOf(
                                Color(0xFF2196F3).copy(alpha = 0.7f),
                                Color(0xFF2196F3).copy(alpha = 0.3f)
                            )
                            voiceLevel == 0 -> listOf(
                                Color(0xFF2196F3).copy(alpha = 0.7f),
                                Color(0xFF2196F3).copy(alpha = 0.3f)
                            )
                            voiceLevel == 1 -> listOf(
                                VoiceLowColor,
                                VoiceLowColor.copy(alpha = 0.5f)
                            )
                            voiceLevel == 2 -> listOf(
                                VoiceMediumColor,
                                VoiceMediumColor.copy(alpha = 0.5f)
                            )
                            voiceLevel == 3 -> listOf(
                                VoiceHighColor,
                                VoiceHighColor.copy(alpha = 0.5f)
                            )
                            else -> listOf(
                                Color(0xFF2196F3).copy(alpha = 0.7f),
                                Color(0xFF2196F3).copy(alpha = 0.3f)
                            )
                        }
                    ),
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            // Simplified voice visualization - more intuitive for elderly users
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                // Icon showing mic status
                Icon(
                    imageVector = when {
                        !isRecording -> Icons.Default.MicOff
                        voiceLevel == 0 -> Icons.Default.Mic
                        else -> Icons.Default.Mic
                    },
                    contentDescription = null,
                    tint = when {
                        !isRecording -> Color.Black.copy(alpha = 0.6f)
                        voiceLevel == 0 -> Color.Black
                        voiceLevel == 1 -> VoiceLowColor
                        voiceLevel == 2 -> VoiceMediumColor
                        voiceLevel == 3 -> VoiceHighColor
                        else -> Color.Black
                    },
                    modifier = Modifier.size(64.dp)
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Visual voice level indicator - simpler for elderly users
                if (isRecording) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.semantics {
                            contentDescription = "Voice level $voiceLevel of 3"
                        }
                    ) {
                        for (i in 1..3) {
                            // Bar with pulsation animation for active voice level
                            val pulsate = rememberInfiniteTransition(label = "pulse$i").animateFloat(
                                initialValue = 0.7f,
                                targetValue = 1f,
                                animationSpec = infiniteRepeatable(
                                    animation = tween(700, easing = EaseInOut),
                                    repeatMode = RepeatMode.Reverse
                                ),
                                label = "pulseValue$i"
                            )

                            val activeScale = if (i <= voiceLevel) pulsate.value else 1f
                            val baseHeight = 40.dp * activeScale

                            Box(
                                modifier = Modifier
                                    .width(20.dp)
                                    .height(baseHeight)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(
                                        brush = if (i <= voiceLevel) {
                                            Brush.verticalGradient(
                                                colors = when (i) {
                                                    1 -> listOf(VoiceLowColor, VoiceLowColor.copy(alpha = 0.7f))
                                                    2 -> listOf(VoiceMediumColor, VoiceMediumColor.copy(alpha = 0.7f))
                                                    3 -> listOf(VoiceHighColor, VoiceHighColor.copy(alpha = 0.7f))
                                                    else -> listOf(Color(0xFF2196F3), Color(0xFF2196F3).copy(alpha = 0.7f))
                                                }
                                            )
                                        } else {
                                            Brush.verticalGradient(
                                                colors = listOf(
                                                    Color.Black.copy(alpha = 0.2f),
                                                    Color.Black.copy(alpha = 0.2f)
                                                )
                                            )
                                        }
                                    )
                            )
                        }
                    }
                } else {
                    Text(
                        text = "Tap to start",
                        color = Color.Black,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}

@Composable
fun HelpDialog(onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "How to Use Voice Chat",
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "This app helps you record and send voice messages.",
                    style = MaterialTheme.typography.bodyLarge
                )

                    HorizontalDivider()

                Text(
                    text = "1. Tap the large microphone button to start recording",
                    style = MaterialTheme.typography.bodyLarge
                )

                Text(
                    text = "2. Speak clearly into your device",
                    style = MaterialTheme.typography.bodyLarge
                )

                Text(
                    text = "3. The colored bars show how well your voice is being heard",
                    style = MaterialTheme.typography.bodyLarge
                )

                Text(
                    text = "4. Tap the microphone button again to stop recording",
                    style = MaterialTheme.typography.bodyLarge
                )

                Text(
                    text = "5. Tap the transcript button to see what was recorded",
                    style = MaterialTheme.typography.bodyLarge
                )

                    HorizontalDivider()

                Text(
                    text = "You can also switch between light and dark mode using the sun/moon button.",
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Got it",
                    style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            }
        },
        containerColor = Color.White,
        titleContentColor = Color.Black,
        textContentColor = Color.Black,
        shape = RoundedCornerShape(24.dp)
    )
}

@Composable
fun CircularWaveBackground(
    voiceLevel: Int,
    isNightMode: Boolean
) {
    // Xác định màu sắc dựa trên theme và voiceLevel
    val waveColors = if (isNightMode) {
        when (voiceLevel) {
            0 -> listOf(DarkWaveColor5.copy(alpha = 0.1f), DarkWaveColor3.copy(alpha = 0.2f), DarkWaveColor1.copy(alpha = 0.15f))
            1 -> listOf(DarkWaveColor5.copy(alpha = 0.15f), DarkWaveColor3.copy(alpha = 0.25f), DarkWaveColor1.copy(alpha = 0.2f)) 
            2 -> listOf(DarkWaveColor5.copy(alpha = 0.2f), DarkWaveColor3.copy(alpha = 0.3f), DarkWaveColor1.copy(alpha = 0.25f))
            else -> listOf(DarkWaveColor5.copy(alpha = 0.25f), DarkWaveColor3.copy(alpha = 0.35f), DarkWaveColor1.copy(alpha = 0.3f))
        }
    } else {
        when (voiceLevel) {
            0 -> listOf(WaveColor5.copy(alpha = 0.1f), WaveColor3.copy(alpha = 0.2f), WaveColor1.copy(alpha = 0.15f))
            1 -> listOf(VoiceLowColor.copy(alpha = 0.15f), VoiceLowColor.copy(alpha = 0.25f), VoiceLowColor.copy(alpha = 0.2f))
            2 -> listOf(VoiceMediumColor.copy(alpha = 0.2f), VoiceMediumColor.copy(alpha = 0.3f), VoiceMediumColor.copy(alpha = 0.25f))
            else -> listOf(VoiceHighColor.copy(alpha = 0.25f), VoiceHighColor.copy(alpha = 0.35f), VoiceHighColor.copy(alpha = 0.3f))
        }
    }
    
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        // Vẽ ít vòng tròn đồng tâm với hiệu ứng sóng nhẹ nhàng
        for (i in 0 until 2) {
            val delayMultiplier = i * 300 // Tạo hiệu ứng lệch pha giữa các vòng
            
            val pulseScale = rememberInfiniteTransition(label = "pulse$i").animateFloat(
                initialValue = 0.3f,
                targetValue = 1.2f,
                animationSpec = infiniteRepeatable(
                    animation = tween(
                        durationMillis = 2000 + delayMultiplier,
                        easing = EaseOutQuart
                    ),
                    repeatMode = RepeatMode.Restart
                ),
                label = "pulseScale$i"
            )
            
            val pulseAlpha = rememberInfiniteTransition(label = "alpha$i").animateFloat(
                initialValue = 0.4f,
                targetValue = 0f,
                animationSpec = infiniteRepeatable(
                    animation = tween(
                        durationMillis = 2000 + delayMultiplier,
                        easing = EaseOutQuart
                    ),
                    repeatMode = RepeatMode.Restart
                ),
                label = "pulseAlpha$i"
            )
            
            val rotationAngle = rememberInfiniteTransition(label = "rotation$i").animateFloat(
                initialValue = 0f,
                targetValue = 360f,
                animationSpec = infiniteRepeatable(
                    animation = tween(
                        durationMillis = 10000 + (i * 2000),
                        easing = LinearEasing
                    ),
                    repeatMode = RepeatMode.Restart
                ),
                label = "rotationAngle$i"
            )
            
            // Vẽ vòng tròn với hiệu ứng sóng
            Canvas(
                modifier = Modifier
                    .size(250.dp)
                    .scale(pulseScale.value)
                    .alpha(pulseAlpha.value)
                    .graphicsLayer {
                        rotationZ = rotationAngle.value
                    }
            ) {
                val radius = size.minDimension / 2 * 0.8f
                val centerX = size.width / 2
                val centerY = size.height / 2
                
                // Tạo đường path hình sóng hình tròn
                val path = Path()
                val numPoints = 50
                val baseWaveHeight = 5f + (voiceLevel * 2f)
                val numWaves = 6 + voiceLevel // Số lượng sóng nhỏ trên đường viền
                
                for (j in 0 until numPoints) {
                    val angle = (j * 2 * PI / numPoints).toFloat()
                    val waveHeight = baseWaveHeight * sin((angle * numWaves) + rotationAngle.value * (PI / 180f)).toFloat()
                    val r = radius + waveHeight
                    
                    val x = centerX + r * cos(angle)
                    val y = centerY + r * sin(angle)
                    
                    if (j == 0) {
                        path.moveTo(x, y)
                    } else {
                        path.lineTo(x, y)
                    }
                }
                path.close()
                
                // Vẽ đường path với màu từ danh sách màu
                drawPath(
                    path = path,
                    color = waveColors[i % waveColors.size],
                    style = Stroke(
                        width = 4f + (voiceLevel * 0.5f),
                        cap = StrokeCap.Round,
                        pathEffect = if (i % 2 == 0) {
                            PathEffect.dashPathEffect(
                                intervals = floatArrayOf(5f, 5f),
                                phase = rotationAngle.value * 0.2f
                            )
                        } else null
                    )
                )
            }
        }
        
        // Thêm hiệu ứng lấp lánh tỏa ra
        if (voiceLevel > 1) {
            Box(
                modifier = Modifier
                    .size(300.dp)
                    .alpha(0.4f)
            ) {
                repeat(8) { index ->
                    val shimmerAlpha = rememberInfiniteTransition(label = "shimmer$index").animateFloat(
                        initialValue = 0f,
                        targetValue = 0.7f,
                        animationSpec = infiniteRepeatable(
                            animation = tween(
                                durationMillis = 1000 + (index * 100),
                                easing = EaseInOut
                            ),
                            repeatMode = RepeatMode.Reverse
                        ),
                        label = "shimmerAlpha$index"
                    )
                    
                    val angle = (index * 45f) * (PI / 180f)
                    val distance = 120f
                    
                    val x = cos(angle).toFloat() * distance
                    val y = sin(angle).toFloat() * distance
                    
                    Canvas(
                        modifier = Modifier
                            .size(20.dp)
                            .alpha(shimmerAlpha.value)
                            .align(Alignment.Center)
                            .offset(x = x.dp, y = y.dp)
                    ) {
                        drawCircle(
                            color = when(voiceLevel) {
                                2 -> VoiceMediumColor
                                3 -> VoiceHighColor
                                else -> VoiceLowColor
                            },
                            radius = 10f + (voiceLevel * 2f),
                            center = Offset(size.width / 2, size.height / 2),
                            alpha = shimmerAlpha.value
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AppBackground(isNight: Boolean, content: @Composable () -> Unit) {
    Box(
        Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = if (isNight) listOf(DarkGradientStart, DarkGradientEnd)
                    else listOf(GradientStart, GradientEnd)
                )
            )
    ) {
        // radial glow rất nhẹ ở trung tâm
        Box(
            Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = if (isNight)
                            listOf(Color(0x332148FF), Color.Transparent)
                        else
                            listOf(Color(0x33AECBFF), Color.Transparent),
                        radius = 900f
                    )
                )
        )
        content()
    }
}

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Surface(
        modifier = modifier,
        color = Color.White.copy(alpha = 0.7f),
        tonalElevation = 0.dp,
        shadowElevation = 8.dp,
        shape = RoundedCornerShape(24.dp)
    ) { Box(Modifier.padding(16.dp)) { content() } }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppTopBar(title: String, onBack: () -> Unit, onHelp: () -> Unit) {
    TopAppBar(
        title = { Text(title, style = MaterialTheme.typography.titleLarge) },
        navigationIcon = {
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, null) }
        },
        actions = {
            IconButton(onClick = onHelp) { Icon(Icons.AutoMirrored.Filled.Help, null) }
        }
    )
}