package com.example.myapplication // Make sure this matches your actual package name!

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.outlined.HourglassEmpty
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

// --- Premium Color Palette ---
val DeepBlack = Color(0xFF0D0D0D)
val SurfaceGray = Color(0xFF1A1A1A)
val PremiumGold = Color(0xFFD4AF37)
val TextWhite = Color(0xFFF5F5F5)
val TextGray = Color(0xFF888888)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(
                colorScheme = darkColorScheme(
                    background = DeepBlack,
                    surface = SurfaceGray,
                    primary = PremiumGold,
                    onBackground = TextWhite
                )
            ) {
                MainScreen()
            }
        }
    }
}

// --- Main Navigation Screen ---
@Composable
fun MainScreen() {
    var selectedTab by remember { mutableIntStateOf(0) }

    Scaffold(
        bottomBar = {
            NavigationBar(
                containerColor = DeepBlack,
                contentColor = TextGray,
                tonalElevation = 0.dp
            ) {
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    icon = { Icon(Icons.Outlined.Timer, contentDescription = "Stopwatch") },
                    label = { Text("Stopwatch", fontWeight = FontWeight.Light) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = PremiumGold,
                        selectedTextColor = PremiumGold,
                        unselectedIconColor = TextGray,
                        indicatorColor = DeepBlack
                    )
                )
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    icon = { Icon(Icons.Outlined.HourglassEmpty, contentDescription = "Timer") },
                    label = { Text("Timer", fontWeight = FontWeight.Light) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = PremiumGold,
                        selectedTextColor = PremiumGold,
                        unselectedIconColor = TextGray,
                        indicatorColor = DeepBlack
                    )
                )
            }
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(DeepBlack)
                .padding(paddingValues)
        ) {
            if (selectedTab == 0) {
                StopwatchView()
            } else {
                TimerView()
            }
        }
    }
}

// --- Stopwatch Component ---
@Composable
fun StopwatchView() {
    var timeMillis by remember { mutableLongStateOf(0L) }
    var isRunning by remember { mutableStateOf(false) }

    LaunchedEffect(isRunning) {
        while (isRunning) {
            delay(10L)
            timeMillis += 10L
        }
    }

    val minutes = (timeMillis / 1000) / 60
    val seconds = (timeMillis / 1000) % 60
    val milliseconds = (timeMillis % 1000) / 10

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = String.format("%02d:%02d", minutes, seconds),
            fontSize = 80.sp,
            fontWeight = FontWeight.Light,
            color = TextWhite
        )
        Text(
            text = String.format("%02d", milliseconds),
            fontSize = 32.sp,
            fontWeight = FontWeight.Light,
            color = PremiumGold
        )

        Spacer(modifier = Modifier.height(80.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(32.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ControlButton(
                icon = Icons.Default.Refresh,
                color = SurfaceGray,
                iconColor = TextWhite,
                onClick = {
                    isRunning = false
                    timeMillis = 0L
                }
            )
            ControlButton(
                icon = if (isRunning) Icons.Default.Stop else Icons.Default.PlayArrow,
                color = PremiumGold,
                iconColor = DeepBlack,
                size = 80.dp,
                onClick = { isRunning = !isRunning }
            )
        }
    }
}

// --- Timer Component ---
@Composable
fun TimerView() {
    var totalTime by remember { mutableLongStateOf(60000L) } // Default 1 Minute
    var timeLeft by remember { mutableLongStateOf(60000L) }
    var isRunning by remember { mutableStateOf(false) }

    LaunchedEffect(isRunning) {
        while (isRunning && timeLeft > 0) {
            delay(100L)
            timeLeft -= 100L
        }
        if (timeLeft <= 0) {
            isRunning = false
        }
    }

    val progress by animateFloatAsState(
        targetValue = if (totalTime > 0) timeLeft.toFloat() / totalTime.toFloat() else 1f,
        label = "progress"
    )

    val minutes = (timeLeft / 1000) / 60
    val seconds = (timeLeft / 1000) % 60

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.size(280.dp)
        ) {
            // Minimalist Progress Circle
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawArc(
                    color = SurfaceGray,
                    startAngle = -90f,
                    sweepAngle = 360f,
                    useCenter = false,
                    style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round)
                )
                drawArc(
                    color = PremiumGold,
                    startAngle = -90f,
                    sweepAngle = 360f * progress,
                    useCenter = false,
                    style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round)
                )
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = String.format("%02d:%02d", minutes, seconds),
                    fontSize = 64.sp,
                    fontWeight = FontWeight.ExtraLight,
                    color = TextWhite
                )
            }
        }

        Spacer(modifier = Modifier.height(40.dp))

        // Time Presets
        if (!isRunning && timeLeft == totalTime) {
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                PresetButton("+1m") { totalTime += 60000L; timeLeft = totalTime }
                PresetButton("+5m") { totalTime += 300000L; timeLeft = totalTime }
                PresetButton("Reset") { totalTime = 60000L; timeLeft = totalTime }
            }
        } else {
            Spacer(modifier = Modifier.height(48.dp)) // Maintain layout height to prevent jumping
        }

        Spacer(modifier = Modifier.height(40.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(32.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ControlButton(
                icon = Icons.Default.Refresh,
                color = SurfaceGray,
                iconColor = TextWhite,
                onClick = {
                    isRunning = false
                    timeLeft = totalTime
                }
            )
            ControlButton(
                icon = if (isRunning) Icons.Default.Stop else Icons.Default.PlayArrow,
                color = PremiumGold,
                iconColor = DeepBlack,
                size = 80.dp,
                onClick = { if (timeLeft > 0) isRunning = !isRunning }
            )
        }
    }
}

// --- Reusable UI Elements ---
@Composable
fun ControlButton(
    icon: ImageVector,
    color: Color,
    iconColor: Color,
    size: Dp = 64.dp,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(color)
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = iconColor,
            modifier = Modifier.size(size / 2)
        )
    }
}

@Composable
fun PresetButton(label: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(CircleShape)
            .background(SurfaceGray)
            .clickable { onClick() }
            .padding(horizontal = 20.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = TextWhite,
            fontWeight = FontWeight.Light,
            fontSize = 16.sp
        )
    }
}