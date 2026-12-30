package com.example.ui.screens

import android.annotation.SuppressLint
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.data.local.ChatMessageEntity
import com.example.data.local.LectureEntity
import com.example.data.local.LectureNoteEntity
import com.example.data.local.VideoProgressEntity
import com.example.ui.components.GlassCard
import com.example.ui.components.bounceClick
import com.example.ui.theme.*
import com.example.util.YouTubeUtils
import com.example.viewmodel.PlayerEngineMode
import kotlinx.coroutines.delay

private val SPEED_STEPS = listOf(0.5f, 0.75f, 1.0f, 1.25f, 1.5f, 2.0f, 2.5f, 3.0f, 3.5f, 4.0f)
private val QUALITY_OPTIONS = listOf("360p", "480p", "720p", "1080p")

@Composable
fun MultiPlayerSelectorModal(
    lecture: LectureEntity,
    onSelectEngine: (PlayerEngineMode) -> Unit,
    onDismiss: () -> Unit
) {
    val ext = LocalSuperEduColors.current
    val ytId = remember(lecture) {
        YouTubeUtils.extractVideoId(lecture.videoUrl) ?: YouTubeUtils.extractVideoId(lecture.youtubeId)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = if (ext.isDark) ObsidianSurface else PureWhiteCard,
        shape = RoundedCornerShape(24.dp),
        title = {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Select Playback Engine", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text(lecture.title, fontFamily = DevanagariFontFamily, fontSize = 13.sp, color = ext.subtleText, maxLines = 2, overflow = TextOverflow.Ellipsis)
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                EngineOptionCard(
                    title = PlayerEngineMode.ULTRA_HD.title,
                    subtitle = PlayerEngineMode.ULTRA_HD.subtitle,
                    badge = "0.5x–4x",
                    gradient = listOf(RoyalBlue, CyberViolet),
                    icon = Icons.Filled.Speed,
                    onClick = { onSelectEngine(PlayerEngineMode.ULTRA_HD) },
                    testTag = "select_player_ultra"
                )
                EngineOptionCard(
                    title = PlayerEngineMode.DATA_SAVER.title,
                    subtitle = PlayerEngineMode.DATA_SAVER.subtitle,
                    badge = "Low Data",
                    gradient = listOf(EmeraldDark, TealGlow),
                    icon = Icons.Filled.GraphicEq,
                    onClick = { onSelectEngine(PlayerEngineMode.DATA_SAVER) },
                    testTag = "select_player_saver"
                )
                EngineOptionCard(
                    title = PlayerEngineMode.YOUTUBE_EMBED.title,
                    subtitle = if (ytId != null) "ID: $ytId • In-app no redirect • Resume sync" else "Streams directly inside classroom",
                    badge = "YT IFrame",
                    gradient = listOf(RoseAlert, AmberFire),
                    icon = Icons.Filled.SmartDisplay,
                    onClick = { onSelectEngine(PlayerEngineMode.YOUTUBE_EMBED) },
                    testTag = "select_player_youtube"
                )
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
private fun EngineOptionCard(
    title: String,
    subtitle: String,
    badge: String,
    gradient: List<Color>,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
    testTag: String
) {
    Surface(
        modifier = Modifier.fillMaxWidth().bounceClick(onClick = onClick).testTag(testTag),
        shape = RoundedCornerShape(16.dp),
        color = Color.Transparent,
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.horizontalGradient(gradient))
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier.size(40.dp).clip(RoundedCornerShape(12.dp)).background(Color.White.copy(alpha = 0.22f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = title, tint = Color.White, modifier = Modifier.size(22.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = Color.White)
                Text(subtitle, style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.88f))
            }
            Surface(shape = RoundedCornerShape(50), color = Color.Black.copy(alpha = 0.3f)) {
                Text(badge, style = MaterialTheme.typography.labelSmall, color = Color.White, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
            }
        }
    }
}

@Composable
fun VideoPlayerScreen(
    lecture: LectureEntity,
    engineMode: PlayerEngineMode,
    savedProgress: VideoProgressEntity?,
    chatMessages: List<ChatMessageEntity>,
    lectureNotes: List<LectureNoteEntity>,
    onBack: () -> Unit,
    onSwitchEngine: (PlayerEngineMode) -> Unit,
    onToggleCompleted: (Boolean) -> Unit,
    onSavePosition: (Int, Int) -> Unit,
    onSendChat: (String, String) -> Unit,
    onSaveNote: (Int, String) -> Unit,
    onDeleteNote: (LectureNoteEntity) -> Unit
) {
    val ext = LocalSuperEduColors.current
    var isPlaying by remember { mutableStateOf(true) }
    var currentSpeed by remember(lecture.id) { mutableFloatStateOf(lecture.defaultSpeed.coerceIn(0.5f, 4.0f)) }
    var showSpeedBar by remember { mutableStateOf(false) }
    var audioOnlyMode by remember { mutableStateOf(engineMode == PlayerEngineMode.DATA_SAVER) }
    var quality by remember { mutableStateOf("720p") }
    var showQualityMenu by remember { mutableStateOf(false) }
    var isFullscreen by remember { mutableStateOf(false) }
    var currentPositionSec by remember(lecture.id) { mutableIntStateOf(savedProgress?.lastPositionSec ?: 0) }
    var seekRippleText by remember { mutableStateOf<String?>(null) }
    var selectedDrawerTab by remember { mutableIntStateOf(0) } // 0=Chat, 1=Notes, 2=PDF

    val youtubeId = remember(lecture) {
        YouTubeUtils.extractVideoId(lecture.videoUrl) ?: YouTubeUtils.extractVideoId(lecture.youtubeId)
    }

    var webViewRef by remember { mutableStateOf<WebView?>(null) }

    // Save resume position periodically and on exit
    DisposableEffect(lecture.id) {
        onDispose {
            onSavePosition(currentPositionSec, lecture.durationSec)
        }
    }

    // Simulated smooth playback timer for Ultra HD / Data Saver engine (scales accurately from 0.5x to 4.0x!)
    LaunchedEffect(isPlaying, currentSpeed, engineMode, lecture.id) {
        if (engineMode != PlayerEngineMode.YOUTUBE_EMBED) {
            while (isPlaying && currentPositionSec < lecture.durationSec) {
                val delayMs = (1000f / currentSpeed).toLong().coerceAtLeast(180L)
                delay(delayMs)
                currentPositionSec = (currentPositionSec + 1).coerceAtMost(lecture.durationSec)
                if (currentPositionSec % 10 == 0) {
                    onSavePosition(currentPositionSec, lecture.durationSec)
                }
            }
        }
    }

    // Auto-clear seek ripple
    LaunchedEffect(seekRippleText) {
        if (seekRippleText != null) {
            delay(700)
            seekRippleText = null
        }
    }

    // Sync YouTube IFrame speed when changed
    LaunchedEffect(currentSpeed, engineMode) {
        if (engineMode == PlayerEngineMode.YOUTUBE_EMBED) {
            val ytSpeed = currentSpeed.coerceAtMost(2.0f)
            webViewRef?.evaluateJavascript("if(window.setYtSpeed){window.setYtSpeed($ytSpeed);}", null)
        }
    }

    fun seekBy(deltaSec: Int) {
        val target = (currentPositionSec + deltaSec).coerceIn(0, lecture.durationSec)
        currentPositionSec = target
        seekRippleText = if (deltaSec > 0) "+${deltaSec}s" else "${deltaSec}s"
        if (engineMode == PlayerEngineMode.YOUTUBE_EMBED) {
            webViewRef?.evaluateJavascript("if(window.seekYt){window.seekYt($target);}", null)
        }
        onSavePosition(target, lecture.durationSec)
    }

    fun togglePlayPause() {
        isPlaying = !isPlaying
        if (engineMode == PlayerEngineMode.YOUTUBE_EMBED) {
            val fn = if (isPlaying) "playYt" else "pauseYt"
            webViewRef?.evaluateJavascript("if(window.$fn){window.$fn();}", null)
        }
    }

    BackHandler {
        if (isFullscreen) isFullscreen = false else onBack()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        // Top mini bar (hidden in fullscreen)
        if (!isFullscreen) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("player_back_btn")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = MaterialTheme.colorScheme.onBackground)
                }
                Column(modifier = Modifier.weight(1f).padding(horizontal = 4.dp)) {
                    Text(lecture.chapterName, fontFamily = DevanagariFontFamily, fontSize = 11.sp, color = ElectricCyan, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(lecture.title, fontFamily = DevanagariFontFamily, fontSize = 14.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                // Engine quick switch chip
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (engineMode == PlayerEngineMode.YOUTUBE_EMBED) RoseAlert.copy(alpha = 0.2f) else RoyalBlue.copy(alpha = 0.2f),
                    border = BorderStroke(1.dp, if (engineMode == PlayerEngineMode.YOUTUBE_EMBED) RoseAlert else RoyalBlueLight),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clickable {
                            val next = when (engineMode) {
                                PlayerEngineMode.ULTRA_HD -> PlayerEngineMode.YOUTUBE_EMBED
                                PlayerEngineMode.YOUTUBE_EMBED -> PlayerEngineMode.DATA_SAVER
                                PlayerEngineMode.DATA_SAVER -> PlayerEngineMode.ULTRA_HD
                            }
                            onSwitchEngine(next)
                        }
                        .testTag("player_switch_engine_btn")
                ) {
                    Text(
                        text = when (engineMode) {
                            PlayerEngineMode.ULTRA_HD -> "HD 4x"
                            PlayerEngineMode.YOUTUBE_EMBED -> "YT Live"
                            PlayerEngineMode.DATA_SAVER -> "Saver"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (engineMode == PlayerEngineMode.YOUTUBE_EMBED) RoseAlert else ElectricCyan,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }
        }

        // Video Stage (16:9 or Fullscreen)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .then(if (isFullscreen) Modifier.weight(1f) else Modifier.aspectRatio(16f / 9f))
                .background(Color(0xFF050814))
                .pointerInput(Unit) {
                    detectTapGestures(
                        onDoubleTap = { offset ->
                            if (offset.x < size.width / 2f) seekBy(-10) else seekBy(10)
                        },
                        onTap = {
                            if (engineMode != PlayerEngineMode.YOUTUBE_EMBED) togglePlayPause()
                        }
                    )
                }
        ) {
            if (engineMode == PlayerEngineMode.YOUTUBE_EMBED && youtubeId != null && !audioOnlyMode) {
                YouTubeIFrameWebView(
                    videoId = youtubeId,
                    startSeconds = currentPositionSec,
                    onWebViewReady = { webViewRef = it },
                    onTimeUpdate = { sec -> currentPositionSec = sec },
                    onPlayStateChange = { playing -> isPlaying = playing },
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                // Ultra HD / Audio-Only Animated Classroom Stage
                AnimatedClassroomStage(
                    lecture = lecture,
                    isPlaying = isPlaying,
                    audioOnly = audioOnlyMode,
                    currentSpeed = currentSpeed,
                    currentPositionSec = currentPositionSec,
                    quality = quality
                )
            }

            // Double-tap seek ripple badge
            androidx.compose.animation.AnimatedVisibility(
                visible = seekRippleText != null,
                modifier = Modifier.align(Alignment.Center)
            ) {
                Surface(shape = CircleShape, color = Color.Black.copy(alpha = 0.72f)) {
                    Text(
                        text = seekRippleText.orEmpty(),
                        style = MaterialTheme.typography.headlineMedium,
                        color = EmeraldNeon,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 24.dp, vertical = 14.dp)
                    )
                }
            }

            // Top overlay chips inside video
            Row(
                modifier = Modifier.fillMaxWidth().padding(10.dp).align(Alignment.TopCenter),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (savedProgress != null && savedProgress.lastPositionSec > 5) {
                    Surface(shape = RoundedCornerShape(50), color = Color.Black.copy(alpha = 0.65f)) {
                        Text(
                            "Resumed ${YouTubeUtils.formatTimestamp(savedProgress.lastPositionSec)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = WarmGold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                } else {
                    Spacer(modifier = Modifier.width(1.dp))
                }

                // Glowing Speed Pill
                Surface(
                    shape = RoundedCornerShape(50),
                    color = EmeraldNeon.copy(alpha = 0.92f),
                    shadowElevation = 6.dp,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clickable { showSpeedBar = !showSpeedBar }
                        .testTag("speed_pill_button")
                ) {
                    val labelSpeed = if (engineMode == PlayerEngineMode.YOUTUBE_EMBED && currentSpeed > 2f) {
                        "${formatSpeed(currentSpeed)} (YT:2x)"
                    } else "${formatSpeed(currentSpeed)} ⚡"
                    Text(
                        text = labelSpeed,
                        style = MaterialTheme.typography.labelLarge,
                        color = Color(0xFF052E16),
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                    )
                }
            }

            // Bottom translucent overlay controls
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .background(Brush.verticalGradient(listOf(Color.Transparent, Color(0xD9050814))))
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { seekBy(-10) }) {
                        Icon(Icons.Filled.Replay10, contentDescription = "Rewind 10s", tint = Color.White, modifier = Modifier.size(22.dp))
                    }
                    IconButton(onClick = { togglePlayPause() }, modifier = Modifier.testTag("player_play_pause_btn")) {
                        Icon(
                            if (isPlaying) Icons.Filled.PauseCircle else Icons.Filled.PlayCircle,
                            contentDescription = if (isPlaying) "Pause" else "Play",
                            tint = EmeraldNeon,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                    IconButton(onClick = { seekBy(10) }) {
                        Icon(Icons.Filled.Forward10, contentDescription = "Forward 10s", tint = Color.White, modifier = Modifier.size(22.dp))
                    }
                    Text(
                        "${YouTubeUtils.formatTimestamp(currentPositionSec)} / ${YouTubeUtils.formatTimestamp(lecture.durationSec)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { audioOnlyMode = !audioOnlyMode }, modifier = Modifier.testTag("audio_only_toggle")) {
                        Icon(
                            if (audioOnlyMode) Icons.Filled.Headphones else Icons.Filled.OndemandVideo,
                            contentDescription = "Audio Only Mode",
                            tint = if (audioOnlyMode) SaffronGold else Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Box {
                        TextButton(onClick = { showQualityMenu = true }) {
                            Text(quality, style = MaterialTheme.typography.labelSmall, color = ElectricCyan, fontWeight = FontWeight.Bold)
                        }
                        DropdownMenu(expanded = showQualityMenu, onDismissRequest = { showQualityMenu = false }) {
                            QUALITY_OPTIONS.forEach { q ->
                                DropdownMenuItem(text = { Text(q) }, onClick = { quality = q; showQualityMenu = false })
                            }
                        }
                    }
                    IconButton(onClick = { isFullscreen = !isFullscreen }) {
                        Icon(
                            if (isFullscreen) Icons.Filled.FullscreenExit else Icons.Filled.Fullscreen,
                            contentDescription = "Toggle Fullscreen",
                            tint = Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }
        }

        // ULTRA CUSTOM PLAYBACK SPEED BAR (0.5x to 4x)
        AnimatedVisibility(visible = showSpeedBar || !isFullscreen) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(if (ext.isDark) ObsidianSurface else PureWhiteCard)
                    .padding(vertical = 8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 2.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Speed Engine (0.5x – 4x)", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
                    val modeHint = if (engineMode == PlayerEngineMode.YOUTUBE_EMBED) {
                        "YT Embed native max 2x • Switch to HD for 4x"
                    } else "Full 4x Hardware Engine Active"
                    Text(modeHint, style = MaterialTheme.typography.labelSmall, color = if (engineMode == PlayerEngineMode.YOUTUBE_EMBED) SaffronGold else EmeraldNeon)
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 12.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SPEED_STEPS.forEach { speed ->
                        val active = currentSpeed == speed
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (active) EmeraldNeon else ext.glassCardBg,
                            border = BorderStroke(1.dp, if (active) EmeraldNeon else ext.glassBorder),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .bounceClick { currentSpeed = speed }
                                .testTag("speed_btn_${speed}")
                        ) {
                            Text(
                                text = "${formatSpeed(speed)}x",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = if (active) FontWeight.ExtraBold else FontWeight.Medium,
                                color = if (active) Color(0xFF052E16) else MaterialTheme.colorScheme.onBackground,
                                modifier = Modifier.padding(horizontal = 13.dp, vertical = 7.dp)
                            )
                        }
                    }
                }
            }
        }

        if (!isFullscreen) {
            // SelectionWay-style Completion Bar
            GlassCard(
                cornerRadius = 0.dp,
                borderColor = if (lecture.isCompleted) EmeraldNeon.copy(alpha = 0.5f) else ext.glassBorder,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(
                            if (lecture.isCompleted) Icons.Filled.CheckCircle else Icons.Filled.RadioButtonUnchecked,
                            contentDescription = "Completed status",
                            tint = if (lecture.isCompleted) EmeraldNeon else ext.subtleText
                        )
                        Column {
                            Text(
                                if (lecture.isCompleted) "Class Completed! 🎉" else "Mark Class Completed",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (lecture.isCompleted) EmeraldNeon else MaterialTheme.colorScheme.onBackground
                            )
                            Text("Updates batch progress & awards +40 XP", style = MaterialTheme.typography.labelSmall, color = ext.subtleText)
                        }
                    }
                    Switch(
                        checked = lecture.isCompleted,
                        onCheckedChange = onToggleCompleted,
                        colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = EmeraldNeon),
                        modifier = Modifier.testTag("mark_completed_switch")
                    )
                }
            }

            // 3-Tab Classroom Drawer
            TabRow(
                selectedTabIndex = selectedDrawerTab,
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = RoyalBlueLight
            ) {
                Tab(selected = selectedDrawerTab == 0, onClick = { selectedDrawerTab = 0 }, text = { Text("Live Chat") })
                Tab(selected = selectedDrawerTab == 1, onClick = { selectedDrawerTab = 1 }, text = { Text("Notes") })
                Tab(selected = selectedDrawerTab == 2, onClick = { selectedDrawerTab = 2 }, text = { Text("PDF Notes") })
            }

            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                when (selectedDrawerTab) {
                    0 -> ClassroomChatTab(
                        messages = chatMessages,
                        currentTimeSec = currentPositionSec,
                        onSend = { msg -> onSendChat(msg, YouTubeUtils.formatTimestamp(currentPositionSec)) }
                    )
                    1 -> TimestampNotesTab(
                        notes = lectureNotes,
                        currentTimeSec = currentPositionSec,
                        onSaveNote = { txt -> onSaveNote(currentPositionSec, txt) },
                        onSeekTo = { sec ->
                            val diff = sec - currentPositionSec
                            seekBy(diff)
                        },
                        onDeleteNote = onDeleteNote
                    )
                    2 -> AnnotatedPdfTab(lecture = lecture)
                }
            }
        }
    }
}

private fun formatSpeed(s: Float): String = if (s == s.toInt().toFloat()) "${s.toInt()}" else "$s"

@Composable
private fun AnimatedClassroomStage(
    lecture: LectureEntity,
    isPlaying: Boolean,
    audioOnly: Boolean,
    currentSpeed: Float,
    currentPositionSec: Int,
    quality: String
) {
    val eq = rememberInfiniteTransition(label = "eqBars")
    val barAnim by eq.animateFloat(0.25f, 1f, infiniteRepeatable(tween(450), RepeatMode.Reverse), label = "bar")
    val progress = (currentPositionSec.toFloat() / lecture.durationSec.coerceAtLeast(1)).coerceIn(0f, 1f)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.linearGradient(listOf(Color(0xFF0F172A), DeepIndigo, Color(0xFF1E3A8A)))),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (audioOnly) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.Bottom, modifier = Modifier.height(42.dp)) {
                    repeat(7) { i ->
                        val h = if (isPlaying) ((12 + ((i * 17) % 28)) * if (i % 2 == 0) barAnim else (1.25f - barAnim)).dp else 8.dp
                        Box(modifier = Modifier.width(6.dp).height(h.coerceIn(6.dp, 42.dp)).clip(CircleShape).background(SaffronGold))
                    }
                }
                Text("Audio Podcast Mode • Low Data Active", style = MaterialTheme.typography.labelLarge, color = WarmGold)
            } else {
                Surface(shape = RoundedCornerShape(12.dp), color = Color.White.copy(alpha = 0.12f)) {
                    Text(
                        "${lecture.chapterName}  •  $quality",
                        fontFamily = DevanagariFontFamily,
                        fontSize = 12.sp,
                        color = ElectricCyan,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                    )
                }
                Text(
                    lecture.title,
                    fontFamily = DevanagariFontFamily,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    "Instructor: ${lecture.teacherName} • Engine: ${formatSpeed(currentSpeed)}x",
                    style = MaterialTheme.typography.labelSmall,
                    color = EmeraldNeon
                )
            }
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier.fillMaxWidth(0.75f).height(4.dp).clip(CircleShape),
                color = EmeraldNeon,
                trackColor = Color.White.copy(alpha = 0.2f)
            )
        }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
private fun YouTubeIFrameWebView(
    videoId: String,
    startSeconds: Int,
    onWebViewReady: (WebView) -> Unit,
    onTimeUpdate: (Int) -> Unit,
    onPlayStateChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val html = remember(videoId) {
        """
        <!DOCTYPE html>
        <html>
        <head>
          <meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=no">
          <style>
            html, body { margin:0; padding:0; width:100%; height:100%; background:#050814; overflow:hidden; }
            #player { width:100%; height:100%; }
          </style>
        </head>
        <body>
          <div id="player"></div>
          <script>
            var tag = document.createElement('script');
            tag.src = "https://www.youtube.com/iframe_api";
            var firstScriptTag = document.getElementsByTagName('script')[0];
            firstScriptTag.parentNode.insertBefore(tag, firstScriptTag);
            var player;
            function onYouTubeIframeAPIReady() {
              player = new YT.Player('player', {
                videoId: '$videoId',
                playerVars: {
                  'playsinline': 1,
                  'rel': 0,
                  'modestbranding': 1,
                  'start': $startSeconds,
                  'autoplay': 1
                },
                events: {
                  'onStateChange': function(e) {
                    if (window.AndroidBridge) {
                      window.AndroidBridge.onState(e.data === 1);
                    }
                  }
                }
              });
              setInterval(function() {
                if (player && player.getCurrentTime && window.AndroidBridge) {
                  window.AndroidBridge.onTime(Math.floor(player.getCurrentTime()));
                }
              }, 1000);
            }
            window.playYt = function() { if(player && player.playVideo) player.playVideo(); };
            window.pauseYt = function() { if(player && player.pauseVideo) player.pauseVideo(); };
            window.seekYt = function(sec) { if(player && player.seekTo) player.seekTo(sec, true); };
            window.setYtSpeed = function(rate) { if(player && player.setPlaybackRate) player.setPlaybackRate(rate); };
          </script>
        </body>
        </html>
        """.trimIndent()
    }

    AndroidView(
        factory = { context ->
            WebView(context).apply {
                settings.javaScriptEnabled = true
                settings.domStorageEnabled = true
                settings.mediaPlaybackRequiresUserGesture = false
                settings.mixedContentMode = WebSettings.MIXED_CONTENT_ALWAYS_ALLOW
                webChromeClient = WebChromeClient()
                webViewClient = WebViewClient()
                addJavascriptInterface(object {
                    @JavascriptInterface
                    fun onTime(sec: Int) {
                        post { onTimeUpdate(sec) }
                    }
                    @JavascriptInterface
                    fun onState(playing: Boolean) {
                        post { onPlayStateChange(playing) }
                    }
                }, "AndroidBridge")
                loadDataWithBaseURL("https://www.youtube.com", html, "text/html", "UTF-8", null)
                onWebViewReady(this)
            }
        },
        update = { },
        modifier = modifier
    )
}

@Composable
private fun ClassroomChatTab(
    messages: List<ChatMessageEntity>,
    currentTimeSec: Int,
    onSend: (String) -> Unit
) {
    var draft by remember { mutableStateOf("") }
    val listState = rememberLazyListState()
    val ext = LocalSuperEduColors.current

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) listState.animateScrollToItem(messages.size - 1)
    }

    Column(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            state = listState,
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(messages, key = { it.id }) { msg ->
                GlassCard(
                    cornerRadius = 14.dp,
                    borderColor = if (msg.isTeacher) SaffronGold.copy(alpha = 0.55f) else ext.glassBorder,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text(msg.senderName, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = if (msg.isTeacher) SaffronGold else ElectricCyan)
                                if (msg.isTeacher) {
                                    Surface(shape = RoundedCornerShape(4.dp), color = SaffronGold) {
                                        Text("TEACHER", style = MaterialTheme.typography.labelSmall, color = Color(0xFF1F1200), fontWeight = FontWeight.ExtraBold, modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp))
                                    }
                                }
                            }
                            Text(msg.timestampLabel, style = MaterialTheme.typography.labelSmall, color = ext.subtleText)
                        }
                        Text(msg.message, fontFamily = DevanagariFontFamily, fontSize = 13.sp, color = MaterialTheme.colorScheme.onBackground)
                    }
                }
            }
        }
        // Quick emoji reaction bar
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("🔥 Super", "👏 Clear", "❤️ Best Sir", "💡 Note", "🙋 Doubt").forEach { reaction ->
                Surface(
                    shape = RoundedCornerShape(50),
                    color = ext.glassCardBg,
                    border = BorderStroke(1.dp, ext.glassBorder),
                    modifier = Modifier.minimumInteractiveComponentSize().clickable { onSend(reaction) }
                ) {
                    Text(reaction, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
                }
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = draft,
                onValueChange = { draft = it },
                placeholder = { Text("Ask live at ${YouTubeUtils.formatTimestamp(currentTimeSec)}...") },
                singleLine = true,
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier.weight(1f).testTag("chat_input")
            )
            FilledIconButton(
                onClick = {
                    if (draft.isNotBlank()) {
                        onSend(draft)
                        draft = ""
                    }
                },
                colors = IconButtonDefaults.filledIconButtonColors(containerColor = RoyalBlue),
                modifier = Modifier.testTag("chat_send_btn")
            ) {
                Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send Chat", tint = Color.White)
            }
        }
    }
}

@Composable
private fun TimestampNotesTab(
    notes: List<LectureNoteEntity>,
    currentTimeSec: Int,
    onSaveNote: (String) -> Unit,
    onSeekTo: (Int) -> Unit,
    onDeleteNote: (LectureNoteEntity) -> Unit
) {
    var draft by remember { mutableStateOf("") }
    val ext = LocalSuperEduColors.current

    Column(modifier = Modifier.fillMaxSize().padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = draft,
                onValueChange = { draft = it },
                label = { Text("Note stamped [${YouTubeUtils.formatTimestamp(currentTimeSec)}]") },
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.weight(1f).testTag("timestamp_note_input")
            )
            Button(
                onClick = {
                    if (draft.isNotBlank()) {
                        onSaveNote(draft)
                        draft = ""
                    }
                },
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.height(52.dp).testTag("save_note_btn")
            ) {
                Text("Save")
            }
        }
        if (notes.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("No notes yet. Save your first timestamped note above!", style = MaterialTheme.typography.bodyMedium, color = ext.subtleText)
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(notes, key = { it.id }) { note ->
                    GlassCard(cornerRadius = 14.dp, modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = EmeraldNeon.copy(alpha = 0.2f),
                                    modifier = Modifier.minimumInteractiveComponentSize().clickable { onSeekTo(note.timestampSec) }
                                ) {
                                    Text(
                                        "[${YouTubeUtils.formatTimestamp(note.timestampSec)}] Jump ▸",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = EmeraldNeon,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                                Text(note.content, fontFamily = DevanagariFontFamily, fontSize = 14.sp)
                            }
                            IconButton(onClick = { onDeleteNote(note) }) {
                                Icon(Icons.Filled.DeleteOutline, contentDescription = "Delete Note", tint = RoseAlert, modifier = Modifier.size(20.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AnnotatedPdfTab(lecture: LectureEntity) {
    var highlightColor by remember { mutableStateOf(SaffronGold) }
    var zoom by remember { mutableFloatStateOf(1f) }
    var downloadProgress by remember { mutableFloatStateOf(0f) }
    var isDownloading by remember { mutableStateOf(false) }
    val ext = LocalSuperEduColors.current

    LaunchedEffect(isDownloading) {
        if (isDownloading) {
            downloadProgress = 0f
            while (downloadProgress < 1f) {
                delay(70)
                downloadProgress = (downloadProgress + 0.08f).coerceAtMost(1f)
            }
            isDownloading = false
        }
    }

    Column(modifier = Modifier.fillMaxSize().padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(lecture.pdfTitle, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("Highlighter:", style = MaterialTheme.typography.labelSmall, color = ext.subtleText)
                    listOf(SaffronGold, EmeraldNeon, MagentaPulse).forEach { col ->
                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .size(22.dp)
                                .clip(CircleShape)
                                .background(col.copy(alpha = if (highlightColor == col) 1f else 0.45f))
                                .clickable { highlightColor = col }
                        )
                    }
                }
            }
            // Animated circular offline download button
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(RoyalBlue.copy(alpha = 0.2f))
                    .clickable { if (downloadProgress < 1f) isDownloading = true },
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize().padding(4.dp)) {
                    drawArc(
                        color = EmeraldNeon,
                        startAngle = -90f,
                        sweepAngle = downloadProgress * 360f,
                        useCenter = false,
                        style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                    )
                }
                Icon(
                    if (downloadProgress >= 1f) Icons.Filled.Check else Icons.Filled.Download,
                    contentDescription = "Offline PDF Download",
                    tint = if (downloadProgress >= 1f) EmeraldNeon else ElectricCyan,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        // Slide preview card with highlighter overlay
        GlassCard(cornerRadius = 18.dp, modifier = Modifier.fillMaxWidth().weight(1f)) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFFFEFCE8))
                    .padding((16 * zoom).coerceIn(10f, 24f).dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    "HANDWRITTEN CLASS SLIDE • ${lecture.chapterName}",
                    fontFamily = DevanagariFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = (13 * zoom).coerceIn(11f, 17f).sp,
                    color = Color(0xFF1E3A8A)
                )
                Box(modifier = Modifier.fillMaxWidth().background(highlightColor.copy(alpha = 0.35f), RoundedCornerShape(6.dp)).padding(8.dp)) {
                    Text(
                        "• राजस्थान का कुल क्षेत्रफल: 3,42,239 वर्ग किमी (भारत का 10.41%)\n• अंतर्राष्ट्रीय सीमा (रेडक्लिफ): 1,070 किमी",
                        fontFamily = DevanagariFontFamily,
                        fontSize = (13 * zoom).coerceIn(11f, 18f).sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF0F172A)
                    )
                }
                Text(
                    "• अक्षांशीय विस्तार: 23°3' N से 30°12' N (7°9' अंतर)\n• देशांतरीय विस्तार: 69°30' E से 78°17' E (8°47' अंतर)\n• उत्तर से दक्षिण: 826 किमी | पूर्व से पश्चिम: 869 किमी",
                    fontFamily = DevanagariFontFamily,
                    fontSize = (12 * zoom).coerceIn(10f, 16f).sp,
                    color = Color(0xFF334155)
                )
                Spacer(modifier = Modifier.weight(1f))
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Zoom", style = MaterialTheme.typography.labelSmall, color = Color(0xFF475569))
                    Slider(value = zoom, onValueChange = { zoom = it }, valueRange = 0.85f..1.35f, modifier = Modifier.weight(1f))
                }
            }
        }
    }
}
