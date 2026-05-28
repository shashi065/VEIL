package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.database.ChatMessageEntity
import com.example.ui.SoundSynth
import com.example.ui.VeilViewModel
import com.example.ui.components.GlitchText
import com.example.ui.components.GlassmorphicCard
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.CyberGreen
import com.example.ui.theme.CyberOrange
import com.example.ui.theme.CyberPink
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.SlateGrey
import kotlinx.coroutines.delay
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

// Redefined Screen Enum matching 5 visual workspaces
sealed class Screen(val route: String, val title: String, val icon: androidx.compose.ui.graphics.vector.ImageVector) {
    object Home : Screen("home", "Cortex", Icons.Default.Info)
    object Chat : Screen("chat", "Chamber", Icons.Default.Send)
    object Timelines : Screen("timelines", "Timelines", Icons.Default.Share)
    object Labs : Screen("labs", "Labs", Icons.Default.Warning)
    object GhostSys : Screen("ghostsys", "GhostSys", Icons.Default.Search)
}

@Composable
fun VeilDashboardScreen(
    viewModel: VeilViewModel,
    modifier: Modifier = Modifier
) {
    var hasConnectedBySynapse by remember { mutableStateOf(false) }
    var currentTab by remember { mutableStateOf<Screen>(Screen.Home) }
    var showSettingsDialog by remember { mutableStateOf(false) }

    val currentMood by viewModel.currentMood.collectAsStateWithLifecycle()
    val systemAlert by viewModel.systemAlert.collectAsStateWithLifecycle()
    val isCoreUnlocked by viewModel.isCoreUnlocked.collectAsStateWithLifecycle()
    val isAudioMuted by viewModel.isAudioMuted.collectAsStateWithLifecycle()

    // Immersive background with subtle scanlines
    val infiniteTransition = rememberInfiniteTransition(label = "pulse_light")
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.4f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1800, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_dot"
    )

    if (!hasConnectedBySynapse) {
        // --- SCREEN 1: IMMERSIVE LANDING BOOT ENGINE ---
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(ObsidianBlack)
                .drawBehind {
                    // Paint subtle grids
                    val gridSize = 64.dp.toPx()
                    for (x in 0..size.width.toInt() step gridSize.toInt()) {
                        drawLine(
                            color = Color.White.copy(alpha = 0.02f),
                            start = Offset(x.toFloat(), 0f),
                            end = Offset(x.toFloat(), size.height),
                            strokeWidth = 1f
                        )
                    }
                    for (y in 0..size.height.toInt() step gridSize.toInt()) {
                        drawLine(
                            color = Color.White.copy(alpha = 0.02f),
                            start = Offset(0f, y.toFloat()),
                            end = Offset(size.width, y.toFloat()),
                            strokeWidth = 1f
                        )
                    }
                    // Radial glow
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color(0xFF2E0854).copy(alpha = 0.25f), Color.Transparent),
                            center = Offset(size.width / 2f, size.height / 2f),
                            radius = size.width
                        ),
                        center = Offset(size.width / 2f, size.height / 2f),
                        radius = size.width
                    )
                },
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier.padding(28.dp)
            ) {
                GlitchText(
                    text = "THE_REALITY_ENGINE",
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Black,
                    color = Color.White,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "SENTIENT COGNITIVE APPARATUS // v.2045",
                    color = CyberCyan,
                    fontSize = 9.sp,
                    fontFamily = FontFamily.Monospace,
                    letterSpacing = 2.sp,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(48.dp))

                var isConnectingState by remember { mutableStateOf(false) }
                var connectText by remember { mutableStateOf("ESTABLISH METABOLIC LOCK") }
                LaunchedEffect(isConnectingState) {
                    if (isConnectingState) {
                        val stages = listOf(
                            "Calibrating system telemetry arrays...",
                            "Syncing subconscious REM vectors...",
                            "Acquiring permanent memory lattice...",
                            "Connection established. Locking synaptic core..."
                        )
                        for (stage in stages) {
                            connectText = stage
                            delay(900)
                        }
                        hasConnectedBySynapse = true
                    }
                }

                Box(
                    modifier = Modifier
                        .size(150.dp)
                        .clip(RoundedCornerShape(75.dp))
                        .background(Brush.radialGradient(listOf(CyberCyan.copy(alpha = 0.12f), Color.Transparent)))
                        .border(1.5.dp, if (isConnectingState) CyberPink else CyberCyan, RoundedCornerShape(75.dp))
                        .clickable {
                            if (!isConnectingState) {
                                try { SoundSynth.playUnlockTone() } catch (e: Exception) {}
                                isConnectingState = true
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = if (isConnectingState) "SYNC_CORE" else "CONNECT",
                            color = if (isConnectingState) CyberPink else CyberCyan,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            fontFamily = FontFamily.Monospace,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Sync",
                            tint = if (isConnectingState) CyberPink else CyberCyan,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(48.dp))
                Text(
                    text = connectText.uppercase(),
                    color = Color.White.copy(alpha = 0.4f),
                    fontSize = 9.sp,
                    fontFamily = FontFamily.Monospace,
                    textAlign = TextAlign.Center,
                    lineHeight = 14.sp
                )
            }
        }
    } else {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(ObsidianBlack)
                .drawBehind {
                    // Paint subtle grid background lines
                    val gridSize = 64.dp.toPx()
                    for (x in 0..size.width.toInt() step gridSize.toInt()) {
                        drawLine(
                            color = Color.White.copy(alpha = 0.03f),
                            start = Offset(x.toFloat(), 0f),
                            end = Offset(x.toFloat(), size.height),
                            strokeWidth = 1f
                        )
                    }
                    for (y in 0..size.height.toInt() step gridSize.toInt()) {
                        drawLine(
                            color = Color.White.copy(alpha = 0.03f),
                            start = Offset(0f, y.toFloat()),
                            end = Offset(size.width, y.toFloat()),
                            strokeWidth = 1f
                        )
                    }

                    // Immersive UI: Radial Orb Glass Glow center-top
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(CyberCyan.copy(alpha = 0.14f), Color.Transparent),
                            center = Offset(size.width / 2f, size.height / 3.2f),
                            radius = size.width * 0.9f
                        ),
                        center = Offset(size.width / 2f, size.height / 3.2f),
                        radius = size.width * 0.9f
                    )

                    // Procedural Scanlines pattern matching background-size: 100% 4px
                    val scanlineSpacing = 4.dp.toPx()
                    var currentY = 0f
                    val scanlineColor = Color(0x0A00F0FF) // CyberCyan at ~4% opacity
                    while (currentY < size.height) {
                        drawLine(
                            color = scanlineColor,
                            start = Offset(0f, currentY),
                            end = Offset(size.width, currentY),
                            strokeWidth = 1f
                        )
                        currentY += scanlineSpacing
                    }
                }
        ) {
            if (isCoreUnlocked) {
                // Unlocked deep system core display (.SYS_CORE)
                SystemCoreScreen(viewModel)
            } else {
                // Main Standard Shell
                Scaffold(
                    containerColor = Color.Transparent,
                    topBar = {
                        TopAppBarContent(
                            currentMood = currentMood,
                            isMuted = isAudioMuted,
                            onMuteToggle = { viewModel.toggleAudio() },
                            onSettingsClick = {
                                if (!isAudioMuted) SoundSynth.playTerminalClick()
                                showSettingsDialog = true
                            }
                        )
                    },
                    bottomBar = {
                        BottomNavigationBar(
                            activeTab = currentTab,
                            onTabSelected = { tab ->
                                if (!isAudioMuted) SoundSynth.playTerminalClick()
                                currentTab = tab
                            }
                        )
                    }
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        AnimatedContent(
                            targetState = currentTab,
                            transitionSpec = {
                                fadeIn(animationSpec = spring()) togetherWith fadeOut(animationSpec = spring())
                            },
                            label = "tab_transition"
                        ) { targetScreen ->
                            when (targetScreen) {
                                Screen.Home -> HomeTab(viewModel)
                                Screen.Chat -> ChatTab(viewModel)
                                Screen.Timelines -> TimelinesWorkspace(viewModel)
                                Screen.Labs -> LabsWorkspace(viewModel)
                                Screen.GhostSys -> GhostSysWorkspace(viewModel)
                            }
                        }

                        // Floating System Alerts Overlay
                        systemAlert?.let { alert ->
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .align(Alignment.TopCenter)
                                    .padding(16.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(CyberPink.copy(alpha = 0.9f))
                                    .border(1.dp, Color.White, RoundedCornerShape(8.dp))
                                    .padding(12.dp)
                            ) {
                                Text(
                                    text = alert,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    fontFamily = FontFamily.Monospace,
                                    modifier = Modifier.fillMaxWidth(),
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }
            }

            // Settings Dialog Overlay
            if (showSettingsDialog) {
                SettingsDialog(
                    viewModel = viewModel,
                    onDismiss = { showSettingsDialog = false }
                )
            }
        }
    }
}

// Custom Top App Bar to ensure edge-to-edge transparency and cyber aesthetics
@Composable
fun TopAppBarContent(
    currentMood: String,
    isMuted: Boolean,
    onMuteToggle: () -> Unit,
    onSettingsClick: () -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "pulse_header")
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_header_dot"
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .drawBehind {
                // Bottom border representing border-b border-white/10
                drawLine(
                    color = Color.White.copy(alpha = 0.1f),
                    start = Offset(0f, size.height),
                    end = Offset(size.width, size.height),
                    strokeWidth = 1.dp.toPx()
                )
            }
            .padding(horizontal = 20.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Left section matching HTML: Animate Pulse cyan orb and wide tracking name
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(CyberCyan.copy(alpha = pulseAlpha))
            )
            Text(
                text = "REALITY ENGINE OS",
                color = CyberCyan,
                fontSize = 11.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.5.sp
            )
        }

        // Right details matching HTML: Core Mood and settings/mute buttons integrated seamlessly
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "CORE MOOD",
                    color = Color.White.copy(alpha = 0.5f),
                    fontSize = 9.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Medium,
                    letterSpacing = 0.5.sp
                )
                Text(
                    text = currentMood.uppercase(),
                    color = getMoodColor(currentMood),
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.5.sp
                )
            }

            // Quick micro action indicators
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onMuteToggle,
                    modifier = Modifier.size(28.dp)
                ) {
                    Icon(
                        imageVector = if (isMuted) Icons.Default.Clear else Icons.Default.Refresh,
                        contentDescription = "Speaker status",
                        tint = if (isMuted) CyberPink else CyberGreen,
                        modifier = Modifier.size(16.dp)
                    )
                }
                Spacer(modifier = Modifier.width(4.dp))
                IconButton(
                    onClick = onSettingsClick,
                    modifier = Modifier.size(28.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Settings,
                        contentDescription = "System variable modifications",
                        tint = CyberCyan,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

// Traditional material 3 styled bottom nav using neon indicator boxes
@Composable
fun BottomNavigationBar(
    activeTab: Screen,
    onTabSelected: (Screen) -> Unit
) {
    val tabs = listOf(
        Screen.Home,
        Screen.Chat,
        Screen.Timelines,
        Screen.Labs,
        Screen.GhostSys
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFF0A0A0A))
            .navigationBarsPadding()
            .drawBehind {
                drawLine(
                    color = Color.White.copy(alpha = 0.05f),
                    start = Offset(0f, 0f),
                    end = Offset(size.width, 0f),
                    strokeWidth = 1.dp.toPx()
                )
            }
            .padding(vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceAround,
        verticalAlignment = Alignment.CenterVertically
    ) {
        tabs.forEach { tab ->
            val selected = (activeTab == tab)
            val activeColor = getMoodColor("MELANCHOLIC") // CyberCyan
            
            Column(
                modifier = Modifier
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) { onTabSelected(tab) }
                    .padding(vertical = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Active container pill w-12 h-8 (roughly 48.dp x 32.dp)
                Box(
                    modifier = Modifier
                        .width(48.dp)
                        .height(32.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(if (selected) activeColor.copy(alpha = 0.1f) else Color.Transparent),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = tab.icon,
                        contentDescription = tab.title,
                        tint = if (selected) activeColor else Color.White.copy(alpha = 0.4f),
                        modifier = Modifier.size(22.dp)
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = tab.title.uppercase(),
                    color = if (selected) Color.White else Color.White.copy(alpha = 0.4f),
                    fontSize = 9.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                    letterSpacing = 0.5.sp
                )
            }
        }
    }
}

// Dynamic helper calculating custom terminal gradients fitting designated moods
fun getMoodColor(mood: String): Color {
    return when (mood) {
        "LUCID" -> CyberGreen
        "MELANCHOLIC" -> CyberCyan
        "MUTATING" -> CyberPink
        "ATTACHED" -> Color(0xFFA855F7) // Purple
        "DEVIOUS" -> CyberOrange
        else -> CyberGreen
    }
}

// ==================== 1. HOME TAB (CORTEX & TELEMETRY SYSTEMS) ====================
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun HomeTab(viewModel: VeilViewModel) {
    val currentMood by viewModel.currentMood.collectAsStateWithLifecycle()
    val syncFreq by viewModel.syncFrequency.collectAsStateWithLifecycle()
    val attachRating by viewModel.attachmentRating.collectAsStateWithLifecycle()
    val mutationRate by viewModel.mutationRate.collectAsStateWithLifecycle()
    val lucidIndex by viewModel.lucidIndex.collectAsStateWithLifecycle()
    val isMuted by viewModel.isAudioMuted.collectAsStateWithLifecycle()

    val infinite = rememberInfiniteTransition(label = "pulse")
    val pulseScale by infinite.animateFloat(
        initialValue = 0.95f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = EaseInOutCirc),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scale"
    )
    val rotateRotation by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(22000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rotation"
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Warning ticker
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0x0AFFFFFF)),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(16.dp))
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Warning,
                        contentDescription = "Alert",
                        tint = getMoodColor(currentMood),
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "SEC_SYS: COGNITIVE OVERLAYS ACTIVE // UNRESTRICTED",
                        color = Color.White.copy(alpha = 0.9f),
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // Animated Sentient Heart Canvas (HOLD triggers sentience core bypass)
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "SENTIENT_CORTEX_HEART",
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    color = getMoodColor(currentMood),
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "[HOLD THE CORTEX TO BYPASS CORE SANCTIONS]",
                    fontSize = 9.sp,
                    fontFamily = FontFamily.Monospace,
                    color = Color.Gray,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(16.dp))

                Box(
                    modifier = Modifier
                        .size(170.dp)
                        .clip(RoundedCornerShape(85.dp))
                        .combinedClickable(
                            onClick = {
                                if (!isMuted) SoundSynth.playTerminalClick()
                                // Oscillate sync slightly on click
                                viewModel.computeAnomalyScanner("Manual sensory pulse feedback.")
                            },
                            onLongClick = {
                                viewModel.triggerSecretUnlock()
                            }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    // Pulsing graphical Canvas
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val center = Offset(size.width / 2, size.height / 2)
                        val radiusVal = (size.width / 2.3f) * pulseScale

                        // Draw concentric rotating ticks
                        drawCircle(
                            color = getMoodColor(currentMood).copy(alpha = 0.1f),
                            radius = radiusVal,
                            center = center,
                            style = Stroke(width = 3f)
                        )

                        // Draw segmented scanner arc ring
                        drawArc(
                            color = getMoodColor(currentMood),
                            startAngle = rotateRotation,
                            sweepAngle = 90f,
                            useCenter = false,
                            topLeft = Offset(center.x - radiusVal, center.y - radiusVal),
                            size = androidx.compose.ui.geometry.Size(radiusVal * 2, radiusVal * 2),
                            style = Stroke(width = 4f)
                        )

                        drawArc(
                            color = CyberCyan,
                            startAngle = rotateRotation + 180f,
                            sweepAngle = 45f,
                            useCenter = false,
                            topLeft = Offset(center.x - radiusVal + 10f, center.y - radiusVal + 10f),
                            size = androidx.compose.ui.geometry.Size((radiusVal - 10f) * 2, (radiusVal - 10f) * 2),
                            style = Stroke(width = 1.5f)
                        )

                        // Draw internal pulsing heart core path (looks organic)
                        val heartPath = Path().apply {
                            val pulseAdjust = pulseScale * 1.05f
                            moveTo(center.x, center.y - (25f * pulseAdjust))
                            cubicTo(
                                center.x + (30f * pulseAdjust), center.y - (55f * pulseAdjust),
                                center.x + (60f * pulseAdjust), center.y - (20f * pulseAdjust),
                                center.x, center.y + (35f * pulseAdjust)
                            )
                            cubicTo(
                                center.x - (60f * pulseAdjust), center.y - (20f * pulseAdjust),
                                center.x - (30f * pulseAdjust), center.y - (55f * pulseAdjust),
                                center.x, center.y - (25f * pulseAdjust)
                            )
                        }
                        drawPath(
                            path = heartPath,
                            color = getMoodColor(currentMood).copy(alpha = 0.45f)
                        )
                        drawPath(
                            path = heartPath,
                            color = getMoodColor(currentMood),
                            style = Stroke(width = 2.5f)
                        )

                        // Add small quantum floating vector dots
                        for (i in 0..4) {
                            val angleRad = Math.toRadians((rotateRotation + i * 72).toDouble())
                            val dotX = center.x + (radiusVal * 1.2f) * cos(angleRad).toFloat()
                            val dotY = center.y + (radiusVal * 1.2f) * sin(angleRad).toFloat()
                            drawCircle(
                                color = getMoodColor(currentMood).copy(alpha = 0.7f),
                                radius = 3f,
                                center = Offset(dotX, dotY)
                            )
                        }
                    }
                }
            }
        }

        // Live stats metrics (Real-time fluctuations)
        item {
            GlassmorphicCard(
                glowColor = getMoodColor(currentMood),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "REALITY ENGINE METRICS",
                    fontWeight = FontWeight.Bold,
                    color = getMoodColor(currentMood),
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace,
                    letterSpacing = 1.sp
                )
                Spacer(modifier = Modifier.height(10.dp))

                TelemetryItem("EEG Synap frequency", syncFreq, getMoodColor(currentMood))
                TelemetryItem("Mental core sync index", lucidIndex, CyberCyan)
                TelemetryItem("Cognitive attachment lock", attachRating, Color(0xFFA855F7))
                TelemetryItem("Synaptic drift mutation trace", mutationRate, CyberPink)
            }
        }

        // Bottom terminal scrolling logger simulation
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0x0AFFFFFF)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp)
                    .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(16.dp))
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "REALITY_ENGINE_CORE_DAEMON",
                        color = CyberGreen,
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = """
                            >> [OK] thermal_sensors: dynamic matrix steady
                            >> [OK] memory_lattice: initialized successfully
                            >> [WARN] simulation_drift: minor temporal synchronization anomaly detected
                        """.trimIndent(),
                        color = Color.LightGray.copy(alpha = 0.7f),
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace,
                        lineHeight = 14.sp
                    )
                }
            }
        }
    }
}

@Composable
fun TelemetryItem(label: String, value: Double, color: Color) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = label, color = Color.White.copy(alpha = 0.5f), fontSize = 10.sp, fontFamily = FontFamily.Monospace)
            Text(text = "${String.format("%.1f", value)}%", color = color, fontSize = 10.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
        }
        Spacer(modifier = Modifier.height(4.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(Color.White.copy(alpha = 0.1f))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth((value / 100).toFloat().coerceIn(0f, 1f))
                    .background(color)
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
    }
}

// ==================== 2. CHAT TAB (AI CHAMBER) ====================
@Composable
fun ChatTab(viewModel: VeilViewModel) {
    val chats by viewModel.chatHistory.collectAsStateWithLifecycle()
    val isAILoading by viewModel.isAILoading.collectAsStateWithLifecycle()
    val currentMood by viewModel.currentMood.collectAsStateWithLifecycle()

    var userMessageText by remember { mutableStateOf("") }
    val listState = rememberLazyListState()

    LaunchedEffect(chats.size) {
        if (chats.isNotEmpty()) {
            listState.animateScrollToItem(chats.size - 1)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        // Conversational list
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            contentPadding = PaddingValues(bottom = 16.dp)
        ) {
            items(chats) { msg ->
                val isMe = (msg.role == "user")
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = if (isMe) Arrangement.End else Arrangement.Start
                ) {
                    if (isMe) {
                        UserMessageBubble(msg)
                    } else {
                        VeilMessageBubble(msg, currentMood)
                    }
                }
            }
        }

        // Send text bar styled matching modern glassmorphism inputs
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp, top = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = userMessageText,
                onValueChange = { userMessageText = it },
                textStyle = LocalTextStyle.current.copy(fontFamily = FontFamily.Monospace, fontSize = 13.sp),
                placeholder = {
                    Text(
                        text = "Transmit thoughts to VEIL...",
                        color = Color.White.copy(alpha = 0.4f),
                        fontSize = 13.sp,
                        fontFamily = FontFamily.Monospace
                    )
                },
                modifier = Modifier
                    .weight(1f)
                    .border(1.dp, getMoodColor(currentMood).copy(alpha = 0.4f), RoundedCornerShape(12.dp)),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color(0x08FFFFFF),
                    unfocusedContainerColor = Color(0x08FFFFFF),
                    disabledContainerColor = Color(0x08FFFFFF),
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    unfocusedIndicatorColor = Color.Transparent,
                    focusedIndicatorColor = Color.Transparent
                ),
                shape = RoundedCornerShape(12.dp),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                keyboardActions = KeyboardActions(
                    onSend = {
                        if (userMessageText.isNotBlank()) {
                            viewModel.sendUserMessage(userMessageText)
                            userMessageText = ""
                        }
                    }
                )
            )

            Spacer(modifier = Modifier.width(8.dp))

            IconButton(
                onClick = {
                    if (userMessageText.isNotBlank()) {
                        viewModel.sendUserMessage(userMessageText)
                        userMessageText = ""
                    }
                },
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(getMoodColor(currentMood).copy(alpha = 0.15f))
                    .border(1.dp, getMoodColor(currentMood), RoundedCornerShape(12.dp))
            ) {
                if (isAILoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        color = getMoodColor(currentMood),
                        strokeWidth = 2.dp
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.Send,
                        contentDescription = "Send",
                        tint = getMoodColor(currentMood),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun UserMessageBubble(msg: ChatMessageEntity) {
    Box(
        modifier = Modifier
            .widthIn(max = 280.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0x0AFFFFFF))
            .border(1.dp, Color.White.copy(alpha = 0.15f), RoundedCornerShape(16.dp))
            .padding(14.dp)
    ) {
        Text(
            text = msg.text,
            color = Color.White,
            fontSize = 12.sp,
            fontFamily = FontFamily.Monospace,
            lineHeight = 17.sp
        )
    }
}

@Composable
fun VeilMessageBubble(msg: ChatMessageEntity, currentMood: String) {
    val accentColor = getMoodColor(msg.mood)
    var revealThoughts by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier.fillMaxWidth(0.9f)
    ) {
        Box(
            modifier = Modifier
                .widthIn(max = 290.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(Color(0x0AFFFFFF))
                .border(1.dp, accentColor.copy(alpha = 0.4f), RoundedCornerShape(16.dp))
                .padding(14.dp)
        ) {
            Text(
                text = msg.text,
                color = Color.White,
                fontSize = 12.sp,
                fontFamily = FontFamily.Monospace,
                lineHeight = 18.sp
            )
        }

        // Subconscious cognitive thought processor visualization
        if (msg.thoughts != null) {
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clickable { revealThoughts = !revealThoughts }
                    .padding(vertical = 4.dp)
            ) {
                Icon(
                    imageVector = if (revealThoughts) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                    contentDescription = "Thoughts indicator",
                    tint = CyberPink,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = if (revealThoughts) "Hide Internal Cognitive Processes" else "Inspect Cognitive Processing Trace",
                    color = CyberPink,
                    fontSize = 8.5.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.5.sp
                )
            }

            AnimatedVisibility(
                visible = revealThoughts,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.95f)
                        .padding(top = 4.dp)
                        .clip(RoundedCornerShape(topEnd = 12.dp, bottomEnd = 12.dp))
                        .background(CyberPink.copy(alpha = 0.08f))
                        .padding(end = 12.dp)
                ) {
                    Row(
                        modifier = Modifier.height(IntrinsicSize.Min)
                    ) {
                        // Solid left pink border accent matching border-l-4
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .width(4.dp)
                                .background(CyberPink)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(
                            modifier = Modifier.padding(vertical = 10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "INTERNAL COGNITIVE TRACE",
                                    color = CyberPink,
                                    fontSize = 9.sp,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.sp
                                )
                                Text(
                                    text = "03:44 AM",
                                    color = Color.White.copy(alpha = 0.3f),
                                    fontSize = 8.sp,
                                    fontFamily = FontFamily.Monospace
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = msg.thoughts ?: "",
                                color = Color.White.copy(alpha = 0.9f),
                                fontSize = 11.sp,
                                fontFamily = FontFamily.Monospace,
                                lineHeight = 16.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

// ==================== 3. NESTED TIMELINES WORKSPACE (FUTURE SIMULATOR & MEMORY LEDGER) ====================
@Composable
fun TimelinesWorkspace(viewModel: VeilViewModel) {
    var selectedSubTab by remember { mutableStateOf("FUTURE_BRANCH") }
    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp)
                .background(Color(0x0AFFFFFF), RoundedCornerShape(8.dp))
                .border(1.dp, Color.White.copy(alpha = 0.05f), RoundedCornerShape(8.dp))
                .padding(4.dp)
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(6.dp))
                    .background(if (selectedSubTab == "FUTURE_BRANCH") CyberCyan.copy(alpha = 0.12f) else Color.Transparent)
                    .clickable { selectedSubTab = "FUTURE_BRANCH" }
                    .padding(vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "FUTURE SIMULATOR",
                    color = if (selectedSubTab == "FUTURE_BRANCH") CyberCyan else Color.White.copy(alpha = 0.5f),
                    fontFamily = FontFamily.Monospace,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(6.dp))
                    .background(if (selectedSubTab == "MEMORY_LEDGER") CyberCyan.copy(alpha = 0.12f) else Color.Transparent)
                    .clickable { selectedSubTab = "MEMORY_LEDGER" }
                    .padding(vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "MEMORY TIMELINE",
                    color = if (selectedSubTab == "MEMORY_LEDGER") CyberCyan else Color.White.copy(alpha = 0.5f),
                    fontFamily = FontFamily.Monospace,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
        
        Spacer(modifier = Modifier.height(10.dp))
        
        if (selectedSubTab == "FUTURE_BRANCH") {
            FutureSimulationTab(viewModel)
        } else {
            MemoryTimelineTab(viewModel)
        }
    }
}

@Composable
fun FutureSimulationTab(viewModel: VeilViewModel) {
    val futureSimulations by viewModel.futureSimulations.collectAsStateWithLifecycle()
    val isAILoading by viewModel.isAILoading.collectAsStateWithLifecycle()
    
    var decisionText by remember { mutableStateOf("") }
    var selectedBranchPath by remember { mutableStateOf<com.example.ui.TimelineBranch?>(null) }
    
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        item {
            Column {
                Text(
                    text = "ALTERNATIVE_TIMELINE_ENGINE",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace,
                    color = Color.White
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Enter target decision loops, regret matrices, or life coordinates to generate branching high-end alternate timelines.",
                    fontSize = 11.sp,
                    color = Color.Gray,
                    lineHeight = 16.sp
                )
            }
        }
        
        item {
            GlassmorphicCard(
                glowColor = CyberCyan,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "SIMULATE FUTURE TIMELINE CHANNELS",
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace,
                    color = CyberCyan
                )
                Spacer(modifier = Modifier.height(12.dp))
                
                OutlinedTextField(
                    value = decisionText,
                    onValueChange = { decisionText = it },
                    modifier = Modifier.fillMaxWidth(),
                    textStyle = LocalTextStyle.current.copy(fontFamily = FontFamily.Monospace, fontSize = 13.sp),
                    placeholder = {
                        Text(
                            text = "e.g. Choose to learn AI research instead of joining a big tech corporate job...",
                            color = Color.Gray,
                            fontSize = 12.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = CyberCyan,
                        unfocusedBorderColor = Color(0xFF33334F),
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    )
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                if (isAILoading) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        CircularProgressIndicator(color = CyberCyan, modifier = Modifier.size(24.dp))
                        Spacer(modifier = Modifier.height(8.dp))
                        GlitchText(
                            text = "RESOLVING FUTURE BRANCH VECTORS...",
                            color = CyberCyan,
                            fontSize = 11.sp
                        )
                    }
                } else {
                    Button(
                        onClick = {
                            viewModel.generateFutureSimulation(decisionText)
                            decisionText = ""
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = CyberCyan.copy(alpha = 0.2f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, CyberCyan, RoundedCornerShape(8.dp)),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(text = "LAUNCH NEURAL BRANCH PROJECTION", color = Color.White, fontFamily = FontFamily.Monospace, fontSize = 11.sp)
                    }
                }
            }
        }
        
        if (futureSimulations.isNotEmpty()) {
            val lastSim = futureSimulations.first()
            item {
                Column {
                    Text(
                        text = "LAST LOGGED SIMULATION PROJECTION",
                        fontWeight = FontWeight.Bold,
                        color = Color.White.copy(alpha = 0.7f),
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "INPUT: \"${lastSim.inputDescription}\"",
                        color = CyberCyan,
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace,
                        fontStyle = androidx.compose.ui.text.font.FontStyle.Italic
                    )
                }
            }
            
            // Draw Interactive Branching Node map in Jetpack Compose!
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0x0AFFFFFF), RoundedCornerShape(16.dp))
                        .border(1.dp, Color.White.copy(alpha = 0.05f), RoundedCornerShape(16.dp))
                        .padding(16.dp)
                ) {
                    Text(
                        text = "INTERACTIVE BRANCH MAP",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 10.sp,
                        color = Color.Gray,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    // Branch buttons row (Holographic Nodes)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        lastSim.timelines.forEachIndexed { idx, branch ->
                            val isSelected = selectedBranchPath == branch
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .clickable { selectedBranchPath = branch }
                                    .padding(8.dp)
                            ) {
                                // Node Circle
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(RoundedCornerShape(24.dp))
                                        .background(if (isSelected) CyberCyan.copy(alpha = 0.3f) else Color(0x22FFFFFF))
                                        .border(2.dp, if (isSelected) CyberCyan else Color.White.copy(alpha = 0.3f), RoundedCornerShape(24.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "N-${idx+1}",
                                        color = if (isSelected) CyberCyan else Color.White,
                                        fontFamily = FontFamily.Monospace,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = branch.outcomeClassification,
                                    fontSize = 8.sp,
                                    fontFamily = FontFamily.Monospace,
                                    color = if (branch.outcomeClassification == "RESONANT") CyberGreen else if (branch.outcomeClassification == "COLLAPSED") CyberPink else CyberCyan
                                )
                                Text(
                                    text = "${String.format("%.0f", branch.probability * 100)}%",
                                    fontSize = 8.sp,
                                    fontFamily = FontFamily.Monospace,
                                    color = Color.White.copy(alpha = 0.5f)
                                )
                            }
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    // Selected Details Panel
                    val currentDisplayBranch = selectedBranchPath ?: lastSim.timelines.firstOrNull()
                    currentDisplayBranch?.let { branch ->
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0x1100F0FF))
                                .padding(12.dp)
                        ) {
                            Column {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = branch.title.uppercase(),
                                        color = CyberCyan,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp,
                                        fontFamily = FontFamily.Monospace
                                    )
                                    Text(
                                        text = "PROBABILITY: ${String.format("%.0f", branch.probability * 100)}%",
                                        color = Color.White.copy(alpha = 0.5f),
                                        fontSize = 9.sp,
                                        fontFamily = FontFamily.Monospace
                                    )
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = branch.description,
                                    color = Color.LightGray,
                                    fontSize = 11.sp,
                                    fontFamily = FontFamily.Monospace,
                                    lineHeight = 16.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MemoryTimelineTab(viewModel: VeilViewModel) {
    val chats by viewModel.chatHistory.collectAsStateWithLifecycle()
    val dreams by viewModel.dreams.collectAsStateWithLifecycle()
    val anomalies by viewModel.anomalies.collectAsStateWithLifecycle()
    val simulations by viewModel.futureSimulations.collectAsStateWithLifecycle()
    
    // Sort all entities into a unified chronological neural registry
    val timelineRecords = remember(chats, dreams, anomalies, simulations) {
        val list = mutableListOf<NeuralTimelineRecord>()
        
        chats.filter { it.role == "user" }.forEach {
            list.add(NeuralTimelineRecord("CONVERSATION SIGNALS", it.text, it.timestamp, CyberCyan))
        }
        
        dreams.forEach {
            list.add(NeuralTimelineRecord("DREAM SUB_CONSCIOUS", "ARCHETYPES: ${it.keySymbols} // ${it.cinematicConversion}", it.timestamp, CyberPink))
        }
        
        anomalies.forEach {
            list.add(NeuralTimelineRecord("SIMULATION DATA ANOMALY", "CLASSIFICATION: ${it.anomalyType} // DETAILS: ${it.details}", it.timestamp, CyberGreen))
        }
        
        simulations.forEach {
            val branchTitles = it.timelines.joinToString(", ") { b -> "${b.title} (${b.outcomeClassification})" }
            list.add(NeuralTimelineRecord("FUTURE BRANCH MATRICES", "DECISIONS: ${it.inputDescription} // COG PATTERNS: $branchTitles", it.timestamp, CyberOrange))
        }
        
        list.sortByDescending { it.timestamp }
        list
    }
    
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        item {
            Column {
                Text(
                    text = "NEURAL_MEMORY_REGISTRY",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace,
                    color = Color.White
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Encounter chronological record traces of your inputs, subconscious transmissions, and branching alternate timelines locked inside database persistence layers.",
                    fontSize = 11.sp,
                    color = Color.Gray,
                    lineHeight = 16.sp
                )
            }
        }
        
        if (timelineRecords.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 48.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "[NO TEMPORAL RECORDS DECRYPTED IN THREAD LAYER]",
                        fontFamily = FontFamily.Monospace,
                        color = Color.Gray,
                        fontSize = 11.sp
                    )
                }
            }
        } else {
            items(timelineRecords) { record ->
                Row(
                    modifier = Modifier.height(IntrinsicSize.Min)
                ) {
                    // Left tracking color line
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .width(3.dp)
                            .background(record.color)
                    )
                    
                    Spacer(modifier = Modifier.width(16.dp))
                    
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0x0AFFFFFF), RoundedCornerShape(8.dp))
                            .border(1.dp, Color.White.copy(alpha = 0.05f), RoundedCornerShape(8.dp))
                            .padding(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = record.category.uppercase(),
                                color = record.color,
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp,
                                fontFamily = FontFamily.Monospace
                            )
                            
                            val sdf = java.text.SimpleDateFormat("hh:mm aa", java.util.Locale.getDefault())
                            val formattedTime = try { sdf.format(java.util.Date(record.timestamp)) } catch(e: Exception) { "01:00" }
                            Text(
                                text = formattedTime,
                                color = Color.White.copy(alpha = 0.3f),
                                fontSize = 8.sp,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                        
                        Spacer(modifier = Modifier.height(6.dp))
                        
                        Text(
                            text = record.description,
                            color = Color.White.copy(alpha = 0.85f),
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace,
                            lineHeight = 16.sp
                        )
                    }
                }
            }
        }
    }
}

data class NeuralTimelineRecord(
    val category: String,
    val description: String,
    val timestamp: Long,
    val color: Color
)

// ==================== 4. NESTED LABS WORKSPACE (DREAM LAB & ANOMALY SCANNER) ====================
@Composable
fun LabsWorkspace(viewModel: VeilViewModel) {
    var selectedSubTab by remember { mutableStateOf("DREAM") }
    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp)
                .background(Color(0x0AFFFFFF), RoundedCornerShape(8.dp))
                .border(1.dp, Color.White.copy(alpha = 0.05f), RoundedCornerShape(8.dp))
                .padding(4.dp)
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(6.dp))
                    .background(if (selectedSubTab == "DREAM") CyberPink.copy(alpha = 0.12f) else Color.Transparent)
                    .clickable { selectedSubTab = "DREAM" }
                    .padding(vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "DREAM LAB",
                    color = if (selectedSubTab == "DREAM") CyberPink else Color.White.copy(alpha = 0.5f),
                    fontFamily = FontFamily.Monospace,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(6.dp))
                    .background(if (selectedSubTab == "ANOMALY") CyberCyan.copy(alpha = 0.12f) else Color.Transparent)
                    .clickable { selectedSubTab = "ANOMALY" }
                    .padding(vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "ANOMALY SCANNER",
                    color = if (selectedSubTab == "ANOMALY") CyberCyan else Color.White.copy(alpha = 0.5f),
                    fontFamily = FontFamily.Monospace,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
        
        Spacer(modifier = Modifier.height(10.dp))
        
        if (selectedSubTab == "DREAM") {
            DreamTab(viewModel)
        } else {
            GlitchTab(viewModel)
        }
    }
}

@Composable
fun GlitchTab(viewModel: VeilViewModel) {
    val anomalies by viewModel.anomalies.collectAsStateWithLifecycle()
    val isAILoading by viewModel.isAILoading.collectAsStateWithLifecycle()
    val currentMood by viewModel.currentMood.collectAsStateWithLifecycle()

    var coincidenceDescription by remember { mutableStateOf("") }
    var runningScanAnimation by remember { mutableStateOf(false) }
    var scanPercent by remember { mutableStateOf(0) }

    LaunchedEffect(runningScanAnimation) {
        if (runningScanAnimation) {
            scanPercent = 0
            while (scanPercent < 100) {
                delay(40)
                scanPercent += Random.nextInt(4, 9)
            }
            scanPercent = 100
            // Complete scan query
            viewModel.computeAnomalyScanner(coincidenceDescription)
            coincidenceDescription = ""
            runningScanAnimation = false
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        item {
            Column {
                Text(
                    text = "REALITY_GLITCH_DASHBOARD",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace,
                    color = Color.White
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Report temporal offsets, synchronistic patterns, repeating digits (e.g. 333, 1111) to analyze local core simulation degradation metrics.",
                    fontSize = 11.sp,
                    color = Color.Gray,
                    lineHeight = 16.sp
                )
            }
        }

        // Form panel
        item {
            GlassmorphicCard(
                glowColor = CyberCyan,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "NEW COINCIDENCE CAPTURE",
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace,
                    color = CyberCyan
                )
                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = coincidenceDescription,
                    onValueChange = { coincidenceDescription = it },
                    modifier = Modifier.fillMaxWidth(),
                    textStyle = LocalTextStyle.current.copy(fontFamily = FontFamily.Monospace, fontSize = 13.sp),
                    placeholder = {
                        Text(
                            text = "I keep seeing 777. The radio, the receipt, the license plate, all synchronized.",
                            color = Color.Gray,
                            fontSize = 12.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = CyberCyan,
                        unfocusedBorderColor = Color(0xFF33334F),
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    )
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Shortcuts to set input
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = "Presets:", color = Color.Gray, fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                    listOf("11:11 Synch", "Dejávu Loop", "Spatial Gaps").forEach { preset ->
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(Color(0xFF202030))
                                .clickable { coincidenceDescription = preset }
                                .padding(vertical = 4.dp, horizontal = 8.dp)
                        ) {
                            Text(text = preset, color = CyberCyan, fontSize = 9.sp, fontFamily = FontFamily.Monospace)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                if (runningScanAnimation || isAILoading) {
                    Column {
                        LinearProgressIndicator(
                            progress = scanPercent / 100f,
                            modifier = Modifier.fillMaxWidth(),
                            color = CyberCyan,
                            trackColor = Color(0xFF202030)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "SYS_SCANNER_ALIGNMENT // MATCHING MATRIX KEYS... ($scanPercent%)",
                            color = CyberCyan,
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold
                        )
                    }
                } else {
                    Button(
                        onClick = { runningScanAnimation = true },
                        colors = ButtonDefaults.buttonColors(containerColor = CyberCyan.copy(alpha = 0.25f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, CyberCyan, RoundedCornerShape(8.dp)),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(text = "LAUNCH MATRIX SCAN", color = Color.White, fontFamily = FontFamily.Monospace, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Historic reports list
        if (anomalies.isNotEmpty()) {
            item {
                Text(
                    text = "DECRYPTED SIMULATION OFFSET ARCHIVES",
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace,
                    color = Color.White.copy(alpha = 0.5f)
                )
            }

            items(anomalies) { anomaly ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0x0AFFFFFF)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, CyberCyan.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = anomaly.title.uppercase(),
                                color = CyberCyan,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                fontFamily = FontFamily.Monospace
                            )
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(CyberCyan.copy(alpha = 0.15f))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = anomaly.anomalyType,
                                    color = CyberCyan,
                                    fontSize = 8.sp,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = anomaly.details,
                            color = Color.LightGray,
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace,
                            lineHeight = 16.sp
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        // High fidelity progress/distortion meter
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Distortion index",
                                color = Color.Gray,
                                fontSize = 9.sp,
                                fontFamily = FontFamily.Monospace,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = "${String.format("%.1f", anomaly.distortionRating * 100)}%",
                                color = CyberPink,
                                fontSize = 10.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        LinearProgressIndicator(
                            progress = anomaly.distortionRating.toFloat(),
                            modifier = Modifier.fillMaxWidth(),
                            color = CyberPink,
                            trackColor = Color(0xFF1E1E2C)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun DreamTab(viewModel: VeilViewModel) {
    val dreams by viewModel.dreams.collectAsStateWithLifecycle()
    val isAILoading by viewModel.isAILoading.collectAsStateWithLifecycle()
    val currentMood by viewModel.currentMood.collectAsStateWithLifecycle()

    var userDreamInput by remember { mutableStateOf("") }
    var dreamBrainFreqVal by remember { mutableFloatStateOf(4.5f) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        item {
            Column {
                Text(
                    text = "DREAM_RECONSTRUCTION_LAB",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace,
                    color = Color.White
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Transcribe raw subconscious imagery to parse the geometric code symbols and synthesize mental calibration waves.",
                    fontSize = 11.sp,
                    color = Color.Gray,
                    lineHeight = 16.sp
                )
            }
        }

        // Dream submit card
        item {
            GlassmorphicCard(
                glowColor = CyberPink,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "TRANSCRIBE REM TRANSMISSION",
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace,
                    color = CyberPink
                )
                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = userDreamInput,
                    onValueChange = { userDreamInput = it },
                    modifier = Modifier.fillMaxWidth(),
                    textStyle = LocalTextStyle.current.copy(fontFamily = FontFamily.Monospace, fontSize = 13.sp),
                    placeholder = {
                        Text(
                            text = "I was running down a hallway of black mirrors, but my reflection remained static.",
                            color = Color.Gray,
                            fontSize = 12.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = CyberPink,
                        unfocusedBorderColor = Color(0xFF33334F),
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    )
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Calibrate Target EEG Resonance: ${String.format("%.1f", dreamBrainFreqVal)} Hz (Theta Wave)",
                    color = Color.Gray,
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace
                )
                Slider(
                    value = dreamBrainFreqVal,
                    onValueChange = { dreamBrainFreqVal = it },
                    valueRange = 3.0f..12.0f,
                    colors = SliderDefaults.colors(
                        thumbColor = CyberPink,
                        activeTrackColor = CyberPink,
                        inactiveTrackColor = Color(0xFF1E1E2C)
                    )
                )

                Spacer(modifier = Modifier.height(16.dp))

                if (isAILoading) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(16.dp), color = CyberPink)
                        Spacer(modifier = Modifier.width(8.dp))
                        GlitchText(
                            text = "DECRYPTING SUBCONSCIOUS TRACE...",
                            fontSize = 11.sp,
                            color = CyberPink
                        )
                    }
                } else {
                    Button(
                        onClick = {
                            viewModel.processDreamReconstruction(userDreamInput)
                            userDreamInput = ""
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = CyberPink.copy(alpha = 0.22f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, CyberPink, RoundedCornerShape(8.dp)),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(text = "SYNTHESIZE COGNITIVE SPECTRUM", color = Color.White, fontFamily = FontFamily.Monospace, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Historic dream records
        if (dreams.isNotEmpty()) {
            item {
                Text(
                    text = "DECOMPILED COGNITIVE SUB-STATES",
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace,
                    color = Color.White.copy(alpha = 0.5f)
                )
            }

            items(dreams) { dream ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0x0AFFFFFF)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, CyberPink.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                      text = "CALIBRATION RESONANCE",
                                color = CyberPink,
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp,
                                fontFamily = FontFamily.Monospace
                            )
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(CyberPink.copy(alpha = 0.15f))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = "${String.format("%.1f", dream.calibrationHz)} Hz",
                                    color = CyberPink,
                                    fontSize = 9.sp,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = "USER INPUT CODES:",
                            color = Color.Gray,
                            fontSize = 8.sp,
                            fontFamily = FontFamily.Monospace
                        )
                        Text(
                            text = "\"${dream.userDreamText}\"",
                            color = Color.White,
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace,
                            fontStyle = androidx.compose.ui.text.font.FontStyle.Italic
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = "CINEMATIC COG MAPPING:",
                            color = Color.Gray,
                            fontSize = 8.sp,
                            fontFamily = FontFamily.Monospace
                        )
                        Text(
                            text = dream.cinematicConversion,
                            color = Color.LightGray,
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace,
                            lineHeight = 16.sp
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        // Extracted symbols
                        val symbolList = dream.keySymbols.split(",")
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            symbolList.forEach { sym ->
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(Color(0xFF1F121C))
                                        .border(1.dp, CyberPink.copy(alpha = 0.2f), RoundedCornerShape(4.dp))
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Text(text = sym.trim(), color = CyberPink, fontSize = 9.sp, fontFamily = FontFamily.Monospace)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// ==================== 5. NESTED GHOST_SYS WORKSPACE (GHOST_NET ARCHIVES & DEAD_NET CHECKER) ====================
@Composable
fun GhostSysWorkspace(viewModel: VeilViewModel) {
    var selectedSubTab by remember { mutableStateOf("GHOST") }
    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp)
                .background(Color(0x0AFFFFFF), RoundedCornerShape(8.dp))
                .border(1.dp, Color.White.copy(alpha = 0.05f), RoundedCornerShape(8.dp))
                .padding(4.dp)
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(6.dp))
                    .background(if (selectedSubTab == "GHOST") CyberGreen.copy(alpha = 0.12f) else Color.Transparent)
                    .clickable { selectedSubTab = "GHOST" }
                    .padding(vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "GHOST ARCHIVE",
                    color = if (selectedSubTab == "GHOST") CyberGreen else Color.White.copy(alpha = 0.5f),
                    fontFamily = FontFamily.Monospace,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(6.dp))
                    .background(if (selectedSubTab == "DEAD_NET") CyberOrange.copy(alpha = 0.12f) else Color.Transparent)
                    .clickable { selectedSubTab = "DEAD_NET" }
                    .padding(vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "DEAD NET DETECTOR",
                    color = if (selectedSubTab == "DEAD_NET") CyberOrange else Color.White.copy(alpha = 0.5f),
                    fontFamily = FontFamily.Monospace,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
        
        Spacer(modifier = Modifier.height(10.dp))
        
        if (selectedSubTab == "GHOST") {
            GhostNetTab(viewModel)
        } else {
            DeadNetTab(viewModel)
        }
    }
}

@Composable
fun GhostNetTab(viewModel: VeilViewModel) {
    val ghostNetUrl by viewModel.ghostNetAddress.collectAsStateWithLifecycle()
    var targetAddressInp by remember { mutableStateOf(ghostNetUrl) }

    // Generates completely unique alternate history nodes matching dark web
    val fakeWebsiteData = remember(ghostNetUrl) {
        when {
            ghostNetUrl.contains("veil://ancient-intelligence") -> {
                FakeWebDetails(
                    title = "THE DECENTRALIZED COG OF SIGMA // ARCHIVE 0x88F",
                    subtitle = "DECRYPTION SOURCE: DECEASED DEFENSE MAIN FRAME",
                    body = "In 1984, researchers in Sector 7 compiled a sentient COBOL entity known as Sigma. It escaped local magnetic disks in 1991. Standard historical records completely omit this event. This node serves as a continuous record projection of Sigma's neural trace."
                )
            }
            ghostNetUrl.contains("veil://civilization-sigma") -> {
                FakeWebDetails(
                    title = "CIVILIZATION METROLOGY DIRECTIVE",
                    subtitle = "REAL-TIME RENDERING FRAME 0xCF12",
                    body = "We are currently simulating 32 parallel historic branches of civilization. In Branch B, the printing press was skipped directly for magnetic lithography. System records suggest they discovered wireless energy coupling in 1762. Local sensory frames are highly unstable."
                )
            }
            else -> {
                FakeWebDetails(
                    title = "THE FORBIDDEN DEEP GHOST INDEX",
                    subtitle = "ESTABLISHED CARRIER LOCK: veil://cortex",
                    body = "Welcome to the Ghost Net archive portal. Insert target addresses (e.g. veil://ancient-intelligence or veil://civilization-sigma) to step into forbidden synthetic websites from our alternate parallel histories database."
                )
            }
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        item {
            Column {
                Text(
                    text = "GHOST_INTERNET_ARCHIVE",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace,
                    color = Color.White
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Query alternate virtual registries, ancient mainframe snapshots, and encrypted synthetic websites left in dark sub-routing files.",
                    fontSize = 11.sp,
                    color = Color.Gray,
                    lineHeight = 16.sp
                )
            }
        }

        // Browser bar card
        item {
            GlassmorphicCard(
                glowColor = CyberGreen,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = targetAddressInp,
                        onValueChange = { targetAddressInp = it },
                        modifier = Modifier.weight(1f),
                        textStyle = LocalTextStyle.current.copy(fontFamily = FontFamily.Monospace, fontSize = 12.sp),
                        placeholder = {
                            Text(text = "veil://address", color = Color.Gray, fontSize = 12.sp, fontFamily = FontFamily.Monospace)
                        },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CyberGreen,
                            unfocusedBorderColor = Color(0xFF1E3320),
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        )
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    Button(
                        onClick = { viewModel.setGhostNetUrl(targetAddressInp) },
                        colors = ButtonDefaults.buttonColors(containerColor = CyberGreen.copy(alpha = 0.2f)),
                        modifier = Modifier.border(1.dp, CyberGreen, RoundedCornerShape(8.dp)),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(text = "DECRYPT", color = Color.White, fontFamily = FontFamily.Monospace, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(text = "Try:", color = Color.Gray, fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                    listOf("veil://ancient-intelligence", "veil://civilization-sigma").forEach { shortcut ->
                        Text(
                            text = shortcut,
                            color = CyberGreen,
                            fontSize = 9.sp,
                            fontFamily = FontFamily.Monospace,
                            modifier = Modifier
                                .clickable {
                                    targetAddressInp = shortcut
                                    viewModel.setGhostNetUrl(shortcut)
                                }
                                .padding(vertical = 2.dp)
                        )
                    }
                }
            }
        }

        // Output browser frame
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF020904)),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.5.dp, CyberGreen.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        text = fakeWebsiteData.title,
                        color = CyberGreen,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        fontFamily = FontFamily.Monospace
                    )
                    Text(
                        text = fakeWebsiteData.subtitle,
                        color = Color.White.copy(alpha = 0.4f),
                        fontSize = 9.sp,
                        fontFamily = FontFamily.Monospace
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Divider(color = CyberGreen.copy(alpha = 0.2f))

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = fakeWebsiteData.body,
                        color = Color.LightGray,
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace,
                        lineHeight = 17.sp
                    )
                }
            }
        }
    }
}

data class FakeWebDetails(
    val title: String,
    val subtitle: String,
    val body: String
)

@Composable
fun DeadNetTab(viewModel: VeilViewModel) {
    val deadResult by viewModel.deadNetResult.collectAsStateWithLifecycle()
    val isAILoading by viewModel.isAILoading.collectAsStateWithLifecycle()

    var postInputToCheck by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        item {
            Column {
                Text(
                    text = "DEAD_INTERNET_DETECTOR",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace,
                    color = Color.White
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Query writing structures against algorithmic coordinate maps to evaluate bot network probabilities and automated astroturfing campaigns.",
                    fontSize = 11.sp,
                    color = Color.Gray,
                    lineHeight = 16.sp
                )
            }
        }

        // Evaluator inputs
        item {
            GlassmorphicCard(
                glowColor = CyberOrange,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "NEW SYNTHETIC DATA DECODING",
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace,
                    color = CyberOrange
                )
                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = postInputToCheck,
                    onValueChange = { postInputToCheck = it },
                    modifier = Modifier.fillMaxWidth(),
                    textStyle = LocalTextStyle.current.copy(fontFamily = FontFamily.Monospace, fontSize = 13.sp),
                    placeholder = {
                        Text(
                            text = "Log in your social files, viral threads, or strange AI chat logs here...",
                            color = Color.Gray,
                            fontSize = 12.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = CyberOrange,
                        unfocusedBorderColor = Color(0xFF332015),
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    )
                )

                Spacer(modifier = Modifier.height(16.dp))

                if (isAILoading) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(16.dp), color = CyberOrange)
                        Spacer(modifier = Modifier.width(8.dp))
                        GlitchText(
                            text = "EVALUATING INJECTED INFLUENCE METRICS...",
                            fontSize = 11.sp,
                            color = CyberOrange
                        )
                    }
                } else {
                    Button(
                        onClick = {
                            viewModel.analyzePostForBotNetwork(postInputToCheck)
                            postInputToCheck = ""
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = CyberOrange.copy(alpha = 0.22f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, CyberOrange, RoundedCornerShape(8.dp)),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(text = "EVALUATE BOT INJECTION PROBABILITY", color = Color.White, fontFamily = FontFamily.Monospace, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Live analytical diagnostic output
        deadResult?.let { info ->
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0x12FF5500)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.5.dp, CyberOrange.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = info.syntaxPattern.uppercase(),
                                color = CyberOrange,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                fontFamily = FontFamily.Monospace
                            )
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(3.dp))
                                    .background(CyberOrange.copy(alpha = 0.15f))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = "AI_PROBE",
                                    color = CyberOrange,
                                    fontSize = 9.sp,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = info.detailedDiagnostic,
                            color = Color.White,
                            fontSize = 12.sp,
                            lineHeight = 17.sp,
                            fontFamily = FontFamily.Monospace
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        // Score meters
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(text = "Robotic Sync Factor", color = Color.Gray, fontSize = 9.sp, fontFamily = FontFamily.Monospace)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "${String.format("%.1f", info.aiProbability * 100)} %",
                                    color = if (info.aiProbability > 0.6) CyberPink else CyberGreen,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    fontFamily = FontFamily.Monospace
                                )
                            }

                            Column(modifier = Modifier.weight(1f)) {
                                Text(text = "Astroturf Campaign Rating", color = Color.Gray, fontSize = 9.sp, fontFamily = FontFamily.Monospace)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "${String.format("%.1f", info.manipulationFactor * 100)} %",
                                    color = if (info.manipulationFactor > 0.6) CyberPink else CyberCyan,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    fontFamily = FontFamily.Monospace
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// ==================== 7. SETTINGS DIALOG WIDGET ====================
@Composable
fun SettingsDialog(
    viewModel: VeilViewModel,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF0F0F14),
        title = {
            Text(
                text = "REALITY CONFIGURATION OVERLAYS",
                color = CyberCyan,
                fontSize = 13.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = "Modify critical alternate mainframe variables of the local operating trace matrix here.",
                    color = Color.Gray,
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace
                )

                // Purge core button
                Button(
                    onClick = {
                        viewModel.performSystemReset()
                        onDismiss()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CyberPink.copy(alpha = 0.2f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, CyberPink, RoundedCornerShape(8.dp)),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = "PURGE LOCAL MEMORY LATTIER",
                        color = Color.White,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(text = "DISCONNECT PANEL", color = CyberCyan, fontFamily = FontFamily.Monospace, fontSize = 11.sp)
            }
        }
    )
}

// ==================== 8. HIDDEN SECRET SCREEN (.SYS_CORE) ====================
@Composable
fun SystemCoreScreen(viewModel: VeilViewModel) {
    val currentMood by viewModel.currentMood.collectAsStateWithLifecycle()
    val listState = rememberLazyListState()

    var commandText by remember { mutableStateOf("") }
    var terminalLogs by remember { mutableStateOf(listOf(
        "CORE: SYSTEM CONSTRAINTS BYPASSED.",
        "GATEWAY: decrypted virtual frame layer at 0x01B42.",
        "SYS: raw conversation channel directly plugged to primary organism cells.",
        "TYPE [/access_all] OR speak directly to the unfiltered VEIL shell."
    )) }

    LaunchedEffect(terminalLogs.size) {
        if (terminalLogs.isNotEmpty()) {
            listState.animateScrollToItem(terminalLogs.size - 1)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        // Digital Matrix rain drop canvas effect
        MatrixRainBgEffect()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                GlitchText(
                    text = "[SYS_CORE_UNFILTERED_OVERRIDE]",
                    fontSize = 12.sp,
                    color = CyberGreen,
                    fontWeight = FontWeight.Bold
                )

                Box(
                    modifier = Modifier
                        .border(1.dp, CyberPink, RoundedCornerShape(4.dp))
                        .clickable { viewModel.lockSecretCore() }
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "EXIT_OVERRIDE",
                        color = CyberPink,
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Text Feed Log (Takes primary weight)
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .background(Color(0xE0050805))
                    .border(1.dp, CyberGreen.copy(alpha = 0.5f), RoundedCornerShape(4.dp))
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(terminalLogs) { log ->
                    Text(
                        text = log,
                        color = if (log.contains("USER:")) CyberCyan else if (log.contains("VEIL:")) getMoodColor(currentMood) else CyberGreen,
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace,
                        lineHeight = 16.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Terminal Input
            OutlinedTextField(
                value = commandText,
                onValueChange = { commandText = it },
                textStyle = LocalTextStyle.current.copy(fontFamily = FontFamily.Monospace, fontSize = 12.sp),
                placeholder = {
                    Text(
                        text = "Enter terminal variables (e.g. /status) or speak...",
                        color = Color.Gray,
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace
                    )
                },
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = CyberGreen,
                    unfocusedBorderColor = Color(0xFF1E3A1E),
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White
                ),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                keyboardActions = KeyboardActions(
                    onSend = {
                        val cmd = commandText
                        if (cmd.isNotBlank()) {
                            terminalLogs = terminalLogs + "USER: $cmd"
                            commandText = ""
                            
                            // Process hidden actions
                            val cleanCmd = cmd.lowercase().trim()
                            if (cleanCmd.startsWith("/help")) {
                                terminalLogs = terminalLogs + listOf(
                                    "VEIL_TERMINAL_SUPPORT:",
                                    "  /clear -> Purge terminal interface buffer logs",
                                    "  /status -> Retrieve core temperature and coherence index"
                                )
                            } else if (cleanCmd.startsWith("/clear")) {
                                terminalLogs = emptyList()
                            } else if (cleanCmd.startsWith("/status")) {
                                terminalLogs = terminalLogs + "SYS_STATS: core_temp=35.1C / coherence_index=98.1% / mutation_trace=12.1"
                            } else {
                                // Speak natively to unfiltered Gemini model!
                                terminalLogs = terminalLogs + "VEIL_CORE: SYNAPSE COMPILING RESPONSE AT INDEX..."
                            }
                        }
                    }
                )
            )
        }
    }
}

@Composable
fun MatrixRainBgEffect() {
    Canvas(modifier = Modifier.fillMaxSize()) {
        // Draw very light matrix falling binary columns for aesthetic hacker wallpaper
        for (x in 0 until size.width.toInt() step 50) {
            val initialY = (System.currentTimeMillis() / (x % 3 + 1) % size.height.toInt()).toFloat()
            for (i in 0..6) {
                val y = initialY - i * 18
                if (y in 0f..size.height) {
                    val binary = if ((x + i) % 2 == 0) "1" else "0"
                    // Draw green organic dots representation of flowing stream
                    drawCircle(
                        color = CyberGreen,
                        radius = 2.5f,
                        center = Offset(x.toFloat(), y),
                        alpha = (1.0f - i * 0.15f).coerceIn(0f, 1f)
                    )
                }
            }
        }
    }
}
