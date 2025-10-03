@Composable
fun BottomBar(
    isRecording: Boolean,
    voiceLevel: Int,
    onRecordingToggle: () -> Unit,
    isNightMode: Boolean,
    onNightModeToggle: () -> Unit
) {
    val haptic = LocalHapticFeedback.current

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 32.dp, start = 16.dp, end = 16.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(Color.White.copy(alpha = 0.9f))
            .padding(16.dp)
    ) {
        // Background wave effect container
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp)
                .align(Alignment.Center),
            contentAlignment = Alignment.Center
        ) {
            // Background decorative waves
            if (isRecording) {
                CircularWaveBackground(
                    voiceLevel = voiceLevel,
                    isNightMode = isNightMode
                )
            }
        }
        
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
fun CircularWaveBackground(
    voiceLevel: Int,
    isNightMode: Boolean
) {
    // Xác định màu sắc dựa trên theme và voiceLevel
    val waveColors = if (isNightMode) {
        when (voiceLevel) {
            0 -> listOf(DarkWaveColor5.copy(alpha = 0.2f), DarkWaveColor3.copy(alpha = 0.4f), DarkWaveColor1.copy(alpha = 0.3f))
            1 -> listOf(DarkWaveColor5.copy(alpha = 0.3f), DarkWaveColor3.copy(alpha = 0.5f), DarkWaveColor1.copy(alpha = 0.4f)) 
            2 -> listOf(DarkWaveColor5.copy(alpha = 0.4f), DarkWaveColor3.copy(alpha = 0.6f), DarkWaveColor1.copy(alpha = 0.5f))
            else -> listOf(DarkWaveColor5.copy(alpha = 0.5f), DarkWaveColor3.copy(alpha = 0.7f), DarkWaveColor1.copy(alpha = 0.6f))
        }
    } else {
        when (voiceLevel) {
            0 -> listOf(WaveColor5.copy(alpha = 0.2f), WaveColor3.copy(alpha = 0.4f), WaveColor1.copy(alpha = 0.3f))
            1 -> listOf(VoiceLowColor.copy(alpha = 0.3f), VoiceLowColor.copy(alpha = 0.5f), VoiceLowColor.copy(alpha = 0.4f))
            2 -> listOf(VoiceMediumColor.copy(alpha = 0.4f), VoiceMediumColor.copy(alpha = 0.6f), VoiceMediumColor.copy(alpha = 0.5f))
            else -> listOf(VoiceHighColor.copy(alpha = 0.5f), VoiceHighColor.copy(alpha = 0.7f), VoiceHighColor.copy(alpha = 0.6f))
        }
    }
    
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        // Vẽ nhiều vòng tròn đồng tâm với hiệu ứng sóng
        for (i in 0 until 3) {
            val delayMultiplier = i * 300 // Tạo hiệu ứng lệch pha giữa các vòng
            
            val pulseScale = rememberInfiniteTransition(label = "pulse$i").animateFloat(
                initialValue = 0.1f,
                targetValue = 1.5f,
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
                initialValue = 0.8f,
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
            .offset(y = (-20).dp),  // Đặt phía trên nút để kết hợp với background
        contentAlignment = Alignment.Center
    ) {
        // Multiple circles with different animations
        for (i in 0 until 5) {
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