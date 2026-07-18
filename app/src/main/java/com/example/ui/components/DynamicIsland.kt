package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BatteryAlert
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CallEnd
import androidx.compose.material.icons.filled.Message
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.rounded.BatteryFull
import androidx.compose.material.icons.rounded.Circle
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.ui.CallStatus
import com.example.ui.DynamicIslandViewModel
import com.example.ui.IslandType

@Composable
fun DynamicIsland(
    viewModel: DynamicIslandViewModel,
    modifier: Modifier = Modifier
) {
    val activeType by viewModel.activeType.collectAsState()
    val isExpanded by viewModel.isExpanded.collectAsState()
    val isEnabled by viewModel.isEnabled.collectAsState()
    val scaleFactor by viewModel.scaleFactor.collectAsState()

    if (!isEnabled) return

    // iOS spring dynamics for bouncy expansions
    val springSpec = spring<Dp>(
        dampingRatio = Spring.DampingRatioLowBouncy,
        stiffness = Spring.StiffnessMediumLow
    )

    // Calculate dimensions based on state
    val targetWidth = when (activeType) {
        IslandType.IDLE -> 110.dp
        IslandType.MUSIC -> if (isExpanded) 310.dp else 190.dp
        IslandType.TIMER -> if (isExpanded) 280.dp else 145.dp
        IslandType.CALL -> if (isExpanded) 320.dp else 180.dp
        IslandType.NOTIFICATION -> if (isExpanded) 315.dp else 170.dp
        IslandType.CHARGING -> if (isExpanded) 290.dp else 260.dp
        IslandType.ASSISTANT -> if (isExpanded) 310.dp else 140.dp
    } * scaleFactor

    val targetHeight = when (activeType) {
        IslandType.IDLE -> 32.dp
        IslandType.MUSIC -> if (isExpanded) 195.dp else 32.dp
        IslandType.TIMER -> if (isExpanded) 125.dp else 32.dp
        IslandType.CALL -> if (isExpanded) 165.dp else 32.dp
        IslandType.NOTIFICATION -> if (isExpanded) 120.dp else 32.dp
        IslandType.CHARGING -> if (isExpanded) 75.dp else 36.dp
        IslandType.ASSISTANT -> if (isExpanded) 180.dp else 32.dp
    } * scaleFactor

    val targetCornerRadius = when {
        activeType == IslandType.IDLE -> 24.dp
        isExpanded -> 32.dp
        else -> 20.dp
    } * scaleFactor

    val widthAnim by animateDpAsState(targetValue = targetWidth, animationSpec = springSpec, label = "width")
    val heightAnim by animateDpAsState(targetValue = targetHeight, animationSpec = springSpec, label = "height")
    val cornerAnim by animateDpAsState(targetValue = targetCornerRadius, animationSpec = springSpec, label = "corner")

    Box(
        modifier = modifier
            .width(widthAnim)
            .height(heightAnim)
            .shadow(
                elevation = 16.dp,
                shape = RoundedCornerShape(cornerAnim),
                ambientColor = Color.Black,
                spotColor = Color(0x7F21F3FF) // Subtle neon cyan glow
            )
            .background(Color.Black, shape = RoundedCornerShape(cornerAnim))
            .border(0.8.dp, Color(0xFF202025), shape = RoundedCornerShape(cornerAnim))
            .clip(RoundedCornerShape(cornerAnim))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null // Silent iOS tap without ripple overlay
            ) {
                viewModel.toggleExpansion()
            },
        contentAlignment = Alignment.Center
    ) {
        // Render content based on type
        when (activeType) {
            IslandType.IDLE -> IdleContent()
            IslandType.MUSIC -> MusicContent(viewModel = viewModel, isExpanded = isExpanded)
            IslandType.TIMER -> TimerContent(viewModel = viewModel, isExpanded = isExpanded)
            IslandType.CALL -> CallContent(viewModel = viewModel, isExpanded = isExpanded)
            IslandType.NOTIFICATION -> NotificationContent(viewModel = viewModel, isExpanded = isExpanded)
            IslandType.CHARGING -> ChargingContent(viewModel = viewModel, isExpanded = isExpanded)
            IslandType.ASSISTANT -> AssistantContent(viewModel = viewModel, isExpanded = isExpanded)
        }
    }
}

// 1. IDLE/COLLAPSED STATE
@Composable
fun IdleContent() {
    Row(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Camera cutout notch circle representation
        Box(
            modifier = Modifier
                .size(11.dp)
                .background(Color(0xFF0F1115), shape = CircleShape)
        )

        Spacer(modifier = Modifier.width(4.dp))

        // Tiny green indicator representing active dynamic state
        Box(
            modifier = Modifier
                .size(8.dp)
                .background(Color(0xFF10E39F), shape = CircleShape)
        )
    }
}

// 2. MUSIC COMPONENT
@Composable
fun MusicContent(viewModel: DynamicIslandViewModel, isExpanded: Boolean) {
    val musicState by viewModel.musicState.collectAsState()

    AnimatedVisibility(
        visible = !isExpanded,
        enter = fadeIn(),
        exit = fadeOut()
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Album artwork
            Box(
                modifier = Modifier
                    .size(20.dp)
                    .background(Color.DarkGray, shape = RoundedCornerShape(4.dp))
                    .clip(RoundedCornerShape(4.dp))
            ) {
                musicState.coverResId?.let { resId ->
                    Image(
                        painter = painterResource(id = resId),
                        contentDescription = "Cover Art",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                }
            }

            // Waveform visualizer
            InteractiveWaveform(
                isPlaying = musicState.isPlaying,
                barCount = 10,
                color = Color(0xFFFF528E) // Pink neon
            )
        }
    }

    AnimatedVisibility(
        visible = isExpanded,
        enter = fadeIn(),
        exit = fadeOut()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Header Row (Art + Info)
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .background(Color.DarkGray, shape = RoundedCornerShape(10.dp))
                        .clip(RoundedCornerShape(10.dp))
                ) {
                    musicState.coverResId?.let { resId ->
                        Image(
                            painter = painterResource(id = resId),
                            contentDescription = "Cover Art Large",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = musicState.title,
                        color = Color.White,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = musicState.artist,
                        color = Color(0xFFA0A5B0),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                // Pulser in header
                InteractiveWaveform(
                    isPlaying = musicState.isPlaying,
                    barCount = 7,
                    color = Color(0xFFFF528E)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Seekbar progress row
            Column(modifier = Modifier.fillMaxWidth()) {
                val progress = if (musicState.durationSeconds > 0) {
                    musicState.positionSeconds.toFloat() / musicState.durationSeconds.toFloat()
                } else {
                    0f
                }

                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .clip(CircleShape),
                    color = Color(0xFFFF528E),
                    trackColor = Color(0xFF22252A),
                )

                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = formatTime(musicState.positionSeconds),
                        color = Color(0xFF707580),
                        fontSize = 10.sp
                    )
                    Text(
                        text = formatTime(musicState.durationSeconds),
                        color = Color(0xFF707580),
                        fontSize = 10.sp
                    )
                }
            }

            // Playback controls row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { viewModel.prevSong() }) {
                    Icon(
                        imageVector = Icons.Default.SkipPrevious,
                        contentDescription = "Previous Song",
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }

                IconButton(
                    onClick = { viewModel.togglePlayMusic() },
                    modifier = Modifier
                        .background(Color.White, shape = CircleShape)
                        .size(38.dp)
                ) {
                    Icon(
                        imageVector = if (musicState.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                        contentDescription = "Play/Pause",
                        tint = Color.Black,
                        modifier = Modifier.size(22.dp)
                    )
                }

                IconButton(onClick = { viewModel.nextSong() }) {
                    Icon(
                        imageVector = Icons.Default.SkipNext,
                        contentDescription = "Next Song",
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }
    }
}

// 3. TIMER COMPONENT
@Composable
fun TimerContent(viewModel: DynamicIslandViewModel, isExpanded: Boolean) {
    val timerState by viewModel.timerState.collectAsState()

    AnimatedVisibility(
        visible = !isExpanded,
        enter = fadeIn(),
        exit = fadeOut()
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Timer,
                contentDescription = "Timer",
                tint = Color(0xFFFFA500), // Orange
                modifier = Modifier.size(16.dp)
            )

            Text(
                text = formatTime(timerState.remainingSeconds),
                color = Color(0xFFFFA500),
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }

    AnimatedVisibility(
        visible = isExpanded,
        enter = fadeIn(),
        exit = fadeOut()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Timer,
                        contentDescription = "Timer Large",
                        tint = Color(0xFFFFA500),
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Countdown",
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Text(
                    text = formatTime(timerState.remainingSeconds),
                    color = Color(0xFFFFA500),
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Black
                )
            }

            val progress = if (timerState.initialSeconds > 0) {
                timerState.remainingSeconds.toFloat() / timerState.initialSeconds.toFloat()
            } else {
                0f
            }

            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(CircleShape),
                color = Color(0xFFFFA500),
                trackColor = Color(0xFF22252A),
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                IconButton(
                    onClick = { viewModel.toggleTimer() },
                    modifier = Modifier
                        .background(Color(0x30FFA500), CircleShape)
                        .height(32.dp)
                        .width(72.dp)
                ) {
                    Text(
                        text = if (timerState.isRunning) "Pause" else "Resume",
                        color = Color(0xFFFFA500),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                IconButton(
                    onClick = { viewModel.stopTimer() },
                    modifier = Modifier
                        .background(Color(0x20FF3B30), CircleShape)
                        .height(32.dp)
                        .width(72.dp)
                ) {
                    Text(
                        text = "Reset",
                        color = Color(0xFFFF3B30),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

// 4. CALL COMPONENT
@Composable
fun CallContent(viewModel: DynamicIslandViewModel, isExpanded: Boolean) {
    val callState by viewModel.callState.collectAsState()

    AnimatedVisibility(
        visible = !isExpanded,
        enter = fadeIn(),
        exit = fadeOut()
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(16.dp)
                        .background(Color.DarkGray, CircleShape)
                        .clip(CircleShape)
                ) {
                    callState.avatarResId?.let { resId ->
                        Image(
                            painter = painterResource(id = resId),
                            contentDescription = "Caller Avatar Small",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    }
                }
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = callState.callerName,
                    color = Color.White,
                    fontSize = 11.sp,
                    maxLines = 1,
                    fontWeight = FontWeight.Medium
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Call,
                    contentDescription = "Active call indicator",
                    tint = Color(0xFF10E39F),
                    modifier = Modifier.size(12.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = if (callState.status == CallStatus.ONGOING) formatTime(callState.durationSeconds) else "Incoming",
                    color = Color(0xFF10E39F),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }

    AnimatedVisibility(
        visible = isExpanded,
        enter = fadeIn(),
        exit = fadeOut()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .background(Color.DarkGray, CircleShape)
                        .clip(CircleShape)
                ) {
                    callState.avatarResId?.let { resId ->
                        Image(
                            painter = painterResource(id = resId),
                            contentDescription = "Caller Avatar Large",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = callState.callerName,
                        color = Color.White,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = callState.callerTitle,
                        color = Color(0xFFA0A5B0),
                        fontSize = 11.sp
                    )
                }

                Text(
                    text = "iPhone",
                    color = Color(0xFF707580),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            if (callState.status == CallStatus.INCOMING) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    IconButton(
                        onClick = { viewModel.declineCall() },
                        modifier = Modifier
                            .background(Color(0xFFFF3B30), CircleShape)
                            .size(36.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.CallEnd,
                            contentDescription = "Decline Call",
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    IconButton(
                        onClick = { viewModel.answerCall() },
                        modifier = Modifier
                            .background(Color(0xFF34C759), CircleShape)
                            .size(36.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Call,
                            contentDescription = "Accept Call",
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Call Ongoing: ${formatTime(callState.durationSeconds)}",
                        color = Color(0xFF34C759),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )

                    IconButton(
                        onClick = { viewModel.declineCall() },
                        modifier = Modifier
                            .background(Color(0xFFFF3B30), CircleShape)
                            .size(34.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.CallEnd,
                            contentDescription = "End Call",
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}

// 5. NOTIFICATION COMPONENT
@Composable
fun NotificationContent(viewModel: DynamicIslandViewModel, isExpanded: Boolean) {
    val notifState by viewModel.notificationState.collectAsState()

    AnimatedVisibility(
        visible = !isExpanded,
        enter = fadeIn(),
        exit = fadeOut()
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Message,
                contentDescription = "Message Notification",
                tint = Color(0xFF21F3FF), // Neon cyan
                modifier = Modifier.size(15.dp)
            )

            Text(
                text = "New Message",
                color = Color.White,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }

    AnimatedVisibility(
        visible = isExpanded,
        enter = fadeIn(),
        exit = fadeOut()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Message,
                    contentDescription = "Message App Icon",
                    tint = Color(0xFF21F3FF),
                    modifier = Modifier.size(20.dp)
                )

                Spacer(modifier = Modifier.width(8.dp))

                Text(
                    text = notifState.appName,
                    color = Color(0xFF21F3FF),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.weight(1f))

                Text(
                    text = notifState.timeString,
                    color = Color(0xFF707580),
                    fontSize = 10.sp
                )
            }

            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = notifState.sender,
                    color = Color.White,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = notifState.message,
                    color = Color(0xFFD2D6DF),
                    fontSize = 11.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

// 6. CHARGING COMPONENT
@Composable
fun ChargingContent(viewModel: DynamicIslandViewModel, isExpanded: Boolean) {
    val chargeState by viewModel.chargingState.collectAsState()

    Row(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Default.BatteryChargingFull,
                contentDescription = "Charging icon",
                tint = Color(0xFF34C759),
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Charging",
                color = Color(0xFF34C759),
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Text(
            text = "${chargeState.percentage}%",
            color = Color.White,
            fontSize = 15.sp,
            fontWeight = FontWeight.Black
        )
    }
}

// 7. ASSISTANT COMPONENT (GEMINI)
@Composable
fun AssistantContent(viewModel: DynamicIslandViewModel, isExpanded: Boolean) {
    val assistantState by viewModel.assistantState.collectAsState()

    AnimatedVisibility(
        visible = !isExpanded,
        enter = fadeIn(),
        exit = fadeOut()
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.AutoAwesome,
                contentDescription = "Smart assistant Icon",
                tint = Color(0xFF9D4EDD), // Bright neon purple
                modifier = Modifier.size(15.dp)
            )

            Text(
                text = if (assistantState.isThinking) "Thinking..." else "Island AI",
                color = Color(0xFFC77DFF),
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }

    AnimatedVisibility(
        visible = isExpanded,
        enter = fadeIn(),
        exit = fadeOut()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Header Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = "Assistant Large",
                        tint = Color(0xFF9D4EDD),
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Island AI Assistant",
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                if (assistantState.isThinking) {
                    AssistantWaveform(modifier = Modifier.padding(end = 4.dp))
                } else {
                    Icon(
                        imageVector = Icons.Rounded.Star,
                        contentDescription = "Active Star",
                        tint = Color(0xFFFFD166),
                        modifier = Modifier.size(14.dp)
                    )
                }
            }

            // User Prompt Capsule
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF1E1030), RoundedCornerShape(8.dp))
                    .padding(vertical = 4.dp, horizontal = 8.dp)
            ) {
                Text(
                    text = "\"${assistantState.query}\"",
                    color = Color(0xFFE2C9FF),
                    fontSize = 10.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // AI Reply content
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(68.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                if (assistantState.isThinking) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        CircularProgressIndicator(
                            color = Color(0xFF9D4EDD),
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Synthesizing dynamic answer...",
                            color = Color(0xFFA0A5B0),
                            fontSize = 11.sp
                        )
                    }
                } else {
                    Text(
                        text = assistantState.replyText,
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        lineHeight = 16.sp,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

// Time formatter helper: converts seconds to MM:SS
private fun formatTime(seconds: Int): String {
    val m = seconds / 60
    val s = seconds % 60
    return String.format("%02d:%02d", m, s)
}
