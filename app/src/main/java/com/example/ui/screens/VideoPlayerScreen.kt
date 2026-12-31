package com.example.ui.screens

import android.annotation.SuppressLint
import android.content.Intent
import android.net.Uri
import android.view.View
import android.view.ViewGroup
import android.webkit.CookieManager
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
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
import com.example.ui.components.InkDrawingCanvas
import com.example.ui.components.InkOverlayToolbar
import com.example.ui.components.InkStroke
import com.example.ui.theme.*
import com.example.util.GoogleDriveUtils
import com.example.util.YouTubeUtils
import com.example.viewmodel.PlayerEngineMode

private val SPEED_OPTIONS = listOf(0.5f, 0.75f, 1.0f, 1.25f, 1.5f, 2.0f, 2.5f, 3.0f, 4.0f)

/**
 * Clean 3-Player Chooser Modal:
 * - Player 1: Video + PDF (auto Video-only if no PDF attached)
 * - Player 2: Song/Theater Audio Bar + Writing Pen Pad + PDF + Notes + Chat
 * - Player 3: Dedicated Full-Screen Watermark-Free PDF Highlighter (shown when PDF exists)
 */
@Composable
fun MultiPlayerSelectorModal(
    lecture: LectureEntity,
    onSelectEngine: (PlayerEngineMode) -> Unit,
    onOpenFullPdf: (String, String) -> Unit = { _, _ -> },
    onDismiss: () -> Unit
) {
    val ext = LocalSuperEduColors.current
    val hasPdf = GoogleDriveUtils.hasRemotePdf(lecture.pdfUrl)

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = if (ext.isDark) Color(0xFF10162B) else Color.White,
        title = {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = lecture.title,
                    fontFamily = DevanagariFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 17.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "अपना पसंदीदा प्लेयर चुनें (${lecture.teacherName})",
                    fontFamily = DevanagariFontFamily,
                    fontSize = 12.sp,
                    color = ElectricCyan
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                // Player 1: Video + PDF (auto Video Only if no PDF)
                PlayerChoiceCard(
                    badge = "P1",
                    title = if (hasPdf) "Video + PDF Player" else "Video Only Player",
                    subtitle = if (hasPdf) "YouTube video upar + Clean Drive PDF niche • 0.5x–4x" else "HD in-app YouTube player • 0.5x–4x • Live Chat",
                    icon = Icons.Filled.OndemandVideo,
                    colors = listOf(Color(0xFF2563EB), Color(0xFF06B6D4)),
                    tag = "player_choice_VIDEO_PLUS_PDF",
                    onClick = { onSelectEngine(PlayerEngineMode.VIDEO_PLUS_PDF) }
                )

                // Player 2: Song / Theater Audio + Writing Pen Pad
                PlayerChoiceCard(
                    badge = "P2",
                    title = "Song/Theater Audio + Write Pad",
                    subtitle = "Upar audio player suno • Niche pen se likho / PDF / Notes dekho",
                    icon = Icons.Filled.Headphones,
                    colors = listOf(Color(0xFF9333EA), Color(0xFFEC4899)),
                    tag = "player_choice_PDF_NOTES_AUDIO",
                    onClick = { onSelectEngine(PlayerEngineMode.PDF_NOTES_AUDIO) }
                )

                // Player 3: Dedicated Fullscreen Watermark-Free PDF Highlighter
                if (hasPdf) {
                    PlayerChoiceCard(
                        badge = "P3",
                        title = "Fullscreen PDF Highlighter",
                        subtitle = "Pure full-page PDF (no watermark) + Yellow/Green/Red highlighter",
                        icon = Icons.Filled.PictureAsPdf,
                        colors = listOf(Color(0xFFD97706), Color(0xFFDC2626)),
                        tag = "player_choice_FULL_PDF",
                        onClick = {
                            onDismiss()
                            onOpenFullPdf(
                                lecture.pdfTitle.ifBlank { "${lecture.title}.pdf" },
                                lecture.pdfUrl
                            )
                        }
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = ext.subtleText)
            }
        }
    )
}

@Composable
private fun PlayerChoiceCard(
    badge: String,
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    colors: List<Color>,
    tag: String,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = Color.Transparent,
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.2f)),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag(tag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.horizontalGradient(colors))
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color.White.copy(alpha = 0.22f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(24.dp))
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Surface(shape = RoundedCornerShape(6.dp), color = Color.Black.copy(alpha = 0.28f)) {
                        Text(badge, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, color = WarmGold, modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp))
                    }
                    Text(title, fontSize = 13.5.sp, fontWeight = FontWeight.ExtraBold, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                Text(subtitle, fontSize = 11.sp, color = Color.White.copy(alpha = 0.9f), lineHeight = 14.sp)
            }
            Icon(Icons.Filled.ChevronRight, contentDescription = null, tint = Color.White)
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
    onOpenFullPdf: (String, String) -> Unit = { _, _ -> },
    onToggleCompleted: (Boolean) -> Unit,
    onSavePosition: (Int, Int) -> Unit,
    onSendChat: (String, String) -> Unit,
    onSaveNote: (Int, String) -> Unit,
    onDeleteNote: (LectureNoteEntity) -> Unit
) {
    BackHandler { onBack() }

    val ext = LocalSuperEduColors.current
    val hasPdf = GoogleDriveUtils.hasRemotePdf(lecture.pdfUrl)
    val videoId = remember(lecture.youtubeId, lecture.videoUrl) {
        lecture.youtubeId.takeIf { it.isNotBlank() } ?: YouTubeUtils.extractVideoId(lecture.videoUrl)
    }

    var isPlaying by remember { mutableStateOf(true) }
    var isMuted by remember { mutableStateOf(false) }
    var isFullscreen by remember { mutableStateOf(false) }
    var showSpeedRow by remember { mutableStateOf(false) }
    var speed by remember(lecture.id) { mutableFloatStateOf(lecture.defaultSpeed.coerceIn(0.5f, 4.0f)) }
    var currentPosSec by remember(lecture.id) { mutableIntStateOf(savedProgress?.lastPositionSec ?: 0) }
    var totalDurationSec by remember(lecture.id) { mutableIntStateOf(lecture.durationSec.coerceAtLeast(0)) }
    var isCompleted by remember(lecture.id, lecture.isCompleted) { mutableStateOf(lecture.isCompleted) }
    var playerErrorText by remember { mutableStateOf<String?>(null) }
    var ytState by remember(lecture.id) { mutableIntStateOf(-1) }

    // Reference to active WebView so Seek / Play / Pause / 4x Speed work immediately
    var webViewRef by remember { mutableStateOf<WebView?>(null) }

    // Periodically save position
    LaunchedEffect(currentPosSec, totalDurationSec) {
        if (currentPosSec > 0 && currentPosSec % 5 == 0) {
            onSavePosition(currentPosSec, totalDurationSec.coerceAtLeast(60))
        }
    }

    fun sendJs(script: String) {
        webViewRef?.evaluateJavascript(script, null)
    }

    fun applySpeed(newSpeed: Float) {
        speed = newSpeed
        sendJs("window.setSuperRasSpeed && window.setSuperRasSpeed($newSpeed);")
    }

    fun togglePlayPause() {
        val next = !isPlaying
        isPlaying = next
        if (next) sendJs("window.playSuperRas && window.playSuperRas();")
        else sendJs("window.pauseSuperRas && window.pauseSuperRas();")
    }

    fun seekToSec(target: Int) {
        val clamped = target.coerceIn(0, totalDurationSec.coerceAtLeast(target))
        currentPosSec = clamped
        sendJs("window.seekSuperRas && window.seekSuperRas($clamped);")
    }

    fun toggleMute() {
        val next = !isMuted
        isMuted = next
        sendJs("window.muteSuperRas && window.muteSuperRas($next);")
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(if (ext.isDark) ObsidianCanvas else SoftIceCanvas)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        // Header + 2-Player Switcher Pills (+ Player 3 Fullscreen PDF chip if attached)
        if (!isFullscreen) {
            Surface(
                color = if (ext.isDark) Color(0xFF0F172A) else Color.White,
                tonalElevation = 4.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 6.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = onBack, modifier = Modifier.testTag("player_back_btn")) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = lecture.title,
                                fontFamily = DevanagariFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${lecture.teacherName} • ${if (engineMode == PlayerEngineMode.VIDEO_PLUS_PDF) (if (hasPdf) "P1 Video+PDF" else "P1 Video Only") else "P2 Audio Studio"}",
                                fontSize = 11.sp,
                                color = ElectricCyan,
                                maxLines = 1
                            )
                        }
                        IconButton(
                            onClick = {
                                val next = !isCompleted
                                isCompleted = next
                                onToggleCompleted(next)
                            },
                            modifier = Modifier.testTag("mark_complete_btn")
                        ) {
                            Icon(
                                if (isCompleted) Icons.Filled.CheckCircle else Icons.Filled.RadioButtonUnchecked,
                                contentDescription = "Mark Complete",
                                tint = if (isCompleted) EmeraldNeon else ext.subtleText
                            )
                        }
                    }

                    // Exact 2 video players + optional P3 Fullscreen PDF chip
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = engineMode == PlayerEngineMode.VIDEO_PLUS_PDF,
                            onClick = { onSwitchEngine(PlayerEngineMode.VIDEO_PLUS_PDF) },
                            label = { Text(if (hasPdf) "P1 Video+PDF" else "P1 Video", fontSize = 12.sp, fontWeight = FontWeight.Bold) },
                            leadingIcon = { Icon(Icons.Filled.OndemandVideo, null, Modifier.size(16.dp)) },
                            modifier = Modifier.heightIn(min = 40.dp).testTag("switch_p1")
                        )
                        FilterChip(
                            selected = engineMode == PlayerEngineMode.PDF_NOTES_AUDIO,
                            onClick = { onSwitchEngine(PlayerEngineMode.PDF_NOTES_AUDIO) },
                            label = { Text("P2 Audio + Write", fontSize = 12.sp, fontWeight = FontWeight.Bold) },
                            leadingIcon = { Icon(Icons.Filled.Headphones, null, Modifier.size(16.dp)) },
                            modifier = Modifier.heightIn(min = 40.dp).testTag("switch_p2")
                        )
                        if (hasPdf) {
                            AssistChip(
                                onClick = {
                                    onOpenFullPdf(
                                        lecture.pdfTitle.ifBlank { "${lecture.title}.pdf" },
                                        lecture.pdfUrl
                                    )
                                },
                                label = { Text("P3 Full PDF", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = SaffronGold) },
                                leadingIcon = { Icon(Icons.Filled.BorderColor, null, Modifier.size(15.dp), tint = SaffronGold) },
                                modifier = Modifier.heightIn(min = 40.dp).testTag("open_p3_pdf_btn")
                            )
                        }
                    }
                }
            }
        }

        // Video WebView stays mounted in P1 (16:9 or full) and minimized 1dp in P2 (audio theater mode!)
        val isAudioMode = engineMode == PlayerEngineMode.PDF_NOTES_AUDIO && !isFullscreen

        if (videoId != null) {
            Box(
                modifier = if (isAudioMode) {
                    Modifier.size(2.dp).alpha(0.01f) // keeps audio alive continuously without taking screen space
                } else if (isFullscreen) {
                    Modifier.fillMaxWidth().weight(1f).background(Color.Black)
                } else {
                    Modifier.fillMaxWidth().aspectRatio(16f / 9f).background(Color.Black)
                }
            ) {
                YouTubeSuperRasWebView(
                    videoId = videoId,
                    initialStartSec = savedProgress?.lastPositionSec ?: 0,
                    isAudioMode = isAudioMode,
                    onWebViewReady = { wv -> webViewRef = wv },
                    onDurationDetected = { dur ->
                        if (dur > 0 && dur != totalDurationSec) {
                            totalDurationSec = dur
                        }
                    },
                    onTimeUpdate = { sec ->
                        currentPosSec = sec
                    },
                    onStateChange = { state ->
                        ytState = state
                        if (state == 1) { isPlaying = true; playerErrorText = null }
                        else if (state == 2) isPlaying = false
                        else if (state == 0) isPlaying = false
                    },
                    onError = { err ->
                        playerErrorText = err
                    },
                    modifier = Modifier.fillMaxSize()
                )

                // Watermark-Free Native Shield (blocks YouTube tap chrome, covers corner watermark & pause cards without cropping slides)
                if (!isAudioMode && playerErrorText == null) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .clickable(
                                indication = null,
                                interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
                            ) { togglePlayPause() }
                    ) {
                        // Subtle top edge gradient softens brief YouTube title flash on load
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopCenter)
                                .fillMaxWidth()
                                .height(34.dp)
                                .background(
                                    Brush.verticalGradient(
                                        listOf(Color(0xDD000000), Color.Transparent)
                                    )
                                )
                        )

                        // Subtle bottom edge gradient + SUPER RAS badge cleanly masks YouTube corner watermark
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .fillMaxWidth()
                                .height(34.dp)
                                .background(
                                    Brush.verticalGradient(
                                        listOf(Color.Transparent, Color(0xEC000000))
                                    )
                                )
                        )
                        Surface(
                            shape = RoundedCornerShape(topStart = 10.dp),
                            color = Color(0xFF0A0F1F),
                            border = BorderStroke(1.dp, SaffronGold.copy(alpha = 0.5f)),
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(0.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(7.dp)
                                        .clip(CircleShape)
                                        .background(SaffronGold)
                                )
                                Text(
                                    text = "SUPER RAS HD",
                                    color = Color.White,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    letterSpacing = 0.6.sp
                                )
                            }
                        }

                        // Native Pause / Replay Glass Cover (completely hides YouTube 'More videos' / 'Watch on YouTube' overlay!)
                        if (ytState == 2 || ytState == 0) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(Color(0xCC060914)),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Surface(
                                        shape = CircleShape,
                                        color = SaffronGold,
                                        shadowElevation = 8.dp,
                                        modifier = Modifier.size(58.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = if (ytState == 0) Icons.Filled.Replay else Icons.Filled.PlayArrow,
                                                contentDescription = if (ytState == 0) "Replay" else "Resume",
                                                tint = Color(0xFF1F1200),
                                                modifier = Modifier.size(34.dp)
                                            )
                                        }
                                    }
                                    Text(
                                        text = if (ytState == 0) "Class Complete • Tap to Replay" else "PAUSED • Tap to Resume",
                                        color = Color.White,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }

                // Subtle in-app error notice (NO redirect to YouTube!)
                if (!isAudioMode && playerErrorText != null) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color(0xE60B1020))
                            .padding(16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Filled.PlayCircleOutline, null, tint = SaffronGold, modifier = Modifier.size(36.dp))
                            Text(playerErrorText.orEmpty(), color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            Button(
                                onClick = {
                                    playerErrorText = null
                                    sendJs("window.reloadSuperRas && window.reloadSuperRas();")
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = SaffronGold, contentColor = Color(0xFF1F1200))
                            ) {
                                Text("Retry In-App", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        } else if (!isAudioMode) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .background(Color(0xFF0F172A)),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Filled.PictureAsPdf, null, tint = RoseAlert, modifier = Modifier.size(36.dp))
                    Text("No YouTube video attached to this item.", color = Color.White, fontSize = 13.sp)
                    if (hasPdf) {
                        Button(onClick = { onOpenFullPdf(lecture.pdfTitle, lecture.pdfUrl) }) {
                            Text("Open Fullscreen PDF (Player 3)")
                        }
                    }
                }
            }
        }

        // Animated Song / Theater Bar (for Player 2) OR Sleek Native Control Bar (for Player 1)
        if (videoId != null) {
            if (isAudioMode) {
                TheaterSongAudioBar(
                    title = lecture.title,
                    teacher = lecture.teacherName,
                    isPlaying = isPlaying,
                    isMuted = isMuted,
                    speed = speed,
                    currentSec = currentPosSec,
                    totalSec = totalDurationSec,
                    showSpeedRow = showSpeedRow,
                    onTogglePlay = ::togglePlayPause,
                    onSeekBack10 = { seekToSec(currentPosSec - 10) },
                    onSeekFwd10 = { seekToSec(currentPosSec + 10) },
                    onSeekTo = ::seekToSec,
                    onToggleMute = ::toggleMute,
                    onToggleSpeedRow = { showSpeedRow = !showSpeedRow },
                    onSelectSpeed = { applySpeed(it); showSpeedRow = false }
                )
            } else {
                NativeVideoControlsStrip(
                    isPlaying = isPlaying,
                    isMuted = isMuted,
                    isFullscreen = isFullscreen,
                    speed = speed,
                    currentSec = currentPosSec,
                    totalSec = totalDurationSec,
                    showSpeedRow = showSpeedRow,
                    onTogglePlay = ::togglePlayPause,
                    onSeekBack10 = { seekToSec(currentPosSec - 10) },
                    onSeekFwd10 = { seekToSec(currentPosSec + 10) },
                    onSeekTo = ::seekToSec,
                    onToggleMute = ::toggleMute,
                    onToggleFullscreen = { isFullscreen = !isFullscreen },
                    onToggleSpeedRow = { showSpeedRow = !showSpeedRow },
                    onSelectSpeed = { applySpeed(it); showSpeedRow = false }
                )
            }
        }

        // Bottom Workspace
        if (!isFullscreen) {
            if (isAudioMode) {
                // Player 2 Studio: Write Pad (default!) + PDF + Notes + Live Chat
                Player2TheaterWorkspace(
                    lecture = lecture,
                    hasPdf = hasPdf,
                    currentPosSec = currentPosSec,
                    lectureNotes = lectureNotes,
                    chatMessages = chatMessages,
                    onOpenFullPdf = onOpenFullPdf,
                    onSaveNote = onSaveNote,
                    onDeleteNote = onDeleteNote,
                    onSendChat = onSendChat,
                    onJumpToSec = ::seekToSec,
                    modifier = Modifier.weight(1f).fillMaxWidth()
                )
            } else {
                // Player 1: Clean PDF directly below video (if exists), else Notes & Live Chat cleanly!
                Player1BelowVideoWorkspace(
                    lecture = lecture,
                    hasPdf = hasPdf,
                    currentPosSec = currentPosSec,
                    lectureNotes = lectureNotes,
                    chatMessages = chatMessages,
                    onOpenFullPdf = onOpenFullPdf,
                    onSaveNote = onSaveNote,
                    onDeleteNote = onDeleteNote,
                    onSendChat = onSendChat,
                    onJumpToSec = ::seekToSec,
                    modifier = Modifier.weight(1f).fillMaxWidth()
                )
            }
        }
    }
}

@Composable
private fun NativeVideoControlsStrip(
    isPlaying: Boolean,
    isMuted: Boolean,
    isFullscreen: Boolean,
    speed: Float,
    currentSec: Int,
    totalSec: Int,
    showSpeedRow: Boolean,
    onTogglePlay: () -> Unit,
    onSeekBack10: () -> Unit,
    onSeekFwd10: () -> Unit,
    onSeekTo: (Int) -> Unit,
    onToggleMute: () -> Unit,
    onToggleFullscreen: () -> Unit,
    onToggleSpeedRow: () -> Unit,
    onSelectSpeed: (Float) -> Unit
) {
    Surface(
        color = Color(0xFF0E1426),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 4.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = YouTubeUtils.formatTimestamp(currentSec),
                    color = ElectricCyan,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
                Slider(
                    value = if (totalSec > 0) currentSec.toFloat().coerceIn(0f, totalSec.toFloat()) else 0f,
                    onValueChange = { onSeekTo(it.toInt()) },
                    valueRange = 0f..(totalSec.coerceAtLeast(1).toFloat()),
                    enabled = totalSec > 0,
                    colors = SliderDefaults.colors(
                        thumbColor = SaffronGold,
                        activeTrackColor = ElectricCyan,
                        inactiveTrackColor = Color.White.copy(alpha = 0.2f)
                    ),
                    modifier = Modifier.weight(1f).padding(horizontal = 6.dp).height(26.dp)
                )
                Text(
                    text = if (totalSec > 0) YouTubeUtils.formatTimestamp(totalSec) else "--:--",
                    color = Color(0xFF94A3B8),
                    fontSize = 11.sp
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onTogglePlay) {
                        Icon(
                            if (isPlaying) Icons.Filled.PauseCircle else Icons.Filled.PlayCircle,
                            contentDescription = "Play/Pause",
                            tint = SaffronGold,
                            modifier = Modifier.size(30.dp)
                        )
                    }
                    IconButton(onClick = onSeekBack10) {
                        Icon(Icons.Filled.Replay10, contentDescription = "Back 10s", tint = Color.White)
                    }
                    IconButton(onClick = onSeekFwd10) {
                        Icon(Icons.Filled.Forward10, contentDescription = "Forward 10s", tint = Color.White)
                    }
                    IconButton(onClick = onToggleMute) {
                        Icon(
                            if (isMuted) Icons.Filled.VolumeOff else Icons.Filled.VolumeUp,
                            contentDescription = "Mute",
                            tint = Color.White
                        )
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (speed > 2f) Color(0xFFEC4899) else ElectricCyan.copy(alpha = 0.2f),
                        border = BorderStroke(1.dp, if (speed > 2f) Color(0xFFF472B6) else ElectricCyan),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clickable(onClick = onToggleSpeedRow)
                            .testTag("speed_picker_btn")
                    ) {
                        Text(
                            text = "${speed}x",
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                    IconButton(onClick = onToggleFullscreen) {
                        Icon(
                            if (isFullscreen) Icons.Filled.FullscreenExit else Icons.Filled.Fullscreen,
                            contentDescription = "Fullscreen",
                            tint = Color.White
                        )
                    }
                }
            }
            AnimatedVisibility(visible = showSpeedRow) {
                SpeedSelectorRow(activeSpeed = speed, onSelectSpeed = onSelectSpeed)
            }
        }
    }
}

@Composable
private fun TheaterSongAudioBar(
    title: String,
    teacher: String,
    isPlaying: Boolean,
    isMuted: Boolean,
    speed: Float,
    currentSec: Int,
    totalSec: Int,
    showSpeedRow: Boolean,
    onTogglePlay: () -> Unit,
    onSeekBack10: () -> Unit,
    onSeekFwd10: () -> Unit,
    onSeekTo: (Int) -> Unit,
    onToggleMute: () -> Unit,
    onToggleSpeedRow: () -> Unit,
    onSelectSpeed: (Float) -> Unit
) {
    val eqAnim = rememberInfiniteTransition(label = "eq")
    val bar1 by eqAnim.animateFloat(0.25f, 1f, infiniteRepeatable(tween(420), RepeatMode.Reverse), label = "b1")
    val bar2 by eqAnim.animateFloat(0.8f, 0.2f, infiniteRepeatable(tween(520), RepeatMode.Reverse), label = "b2")
    val bar3 by eqAnim.animateFloat(0.3f, 0.9f, infiniteRepeatable(tween(370), RepeatMode.Reverse), label = "b3")

    Surface(
        shape = RoundedCornerShape(bottomStart = 20.dp, bottomEnd = 20.dp),
        color = Color.Transparent,
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.linearGradient(
                    listOf(Color(0xFF31104C), Color(0xFF581C87), Color(0xFF0E7490))
                )
            )
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                // Mini animated music equalizer badge
                Row(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.White.copy(alpha = 0.16f)),
                    horizontalArrangement = Arrangement.spacedBy(3.dp, Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.Bottom
                ) {
                    val mult = if (isPlaying) 1f else 0.25f
                    Box(Modifier.width(4.dp).height((24 * bar1 * mult + 4).dp).clip(CircleShape).background(SaffronGold))
                    Box(Modifier.width(4.dp).height((24 * bar2 * mult + 4).dp).clip(CircleShape).background(ElectricCyan))
                    Box(Modifier.width(4.dp).height((24 * bar3 * mult + 4).dp).clip(CircleShape).background(Color(0xFFF472B6)))
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text("THEATER AUDIO • $teacher", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = SaffronGold)
                    Text(
                        text = title,
                        fontFamily = DevanagariFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.5.sp,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                IconButton(onClick = onTogglePlay) {
                    Icon(
                        if (isPlaying) Icons.Filled.PauseCircle else Icons.Filled.PlayCircle,
                        contentDescription = "Play/Pause",
                        tint = SaffronGold,
                        modifier = Modifier.size(36.dp)
                    )
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Text(YouTubeUtils.formatTimestamp(currentSec), color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                Slider(
                    value = if (totalSec > 0) currentSec.toFloat().coerceIn(0f, totalSec.toFloat()) else 0f,
                    onValueChange = { onSeekTo(it.toInt()) },
                    valueRange = 0f..(totalSec.coerceAtLeast(1).toFloat()),
                    enabled = totalSec > 0,
                    colors = SliderDefaults.colors(
                        thumbColor = WarmGold,
                        activeTrackColor = Color(0xFFF472B6),
                        inactiveTrackColor = Color.White.copy(alpha = 0.25f)
                    ),
                    modifier = Modifier.weight(1f).padding(horizontal = 6.dp).height(24.dp)
                )
                Text(if (totalSec > 0) YouTubeUtils.formatTimestamp(totalSec) else "--:--", color = Color.White.copy(alpha = 0.8f), fontSize = 10.sp)
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onSeekBack10) {
                        Icon(Icons.Filled.Replay10, contentDescription = "-10s", tint = Color.White)
                    }
                    IconButton(onClick = onSeekFwd10) {
                        Icon(Icons.Filled.Forward10, contentDescription = "+10s", tint = Color.White)
                    }
                    IconButton(onClick = onToggleMute) {
                        Icon(if (isMuted) Icons.Filled.VolumeOff else Icons.Filled.VolumeUp, contentDescription = "Mute", tint = Color.White)
                    }
                }
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = Color.Black.copy(alpha = 0.3f),
                    border = BorderStroke(1.dp, WarmGold),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clickable(onClick = onToggleSpeedRow)
                ) {
                    Text(
                        text = "Speed ${speed}x ▾",
                        color = WarmGold,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }
            AnimatedVisibility(visible = showSpeedRow) {
                SpeedSelectorRow(activeSpeed = speed, onSelectSpeed = onSelectSpeed)
            }
        }
    }
}

@Composable
private fun SpeedSelectorRow(
    activeSpeed: Float,
    onSelectSpeed: (Float) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        SPEED_OPTIONS.forEach { sp ->
            val selected = activeSpeed == sp
            FilterChip(
                selected = selected,
                onClick = { onSelectSpeed(sp) },
                label = {
                    Text(
                        text = if (sp == sp.toInt().toFloat()) "${sp.toInt()}x" else "${sp}x",
                        fontSize = 11.sp,
                        fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Medium
                    )
                },
                modifier = Modifier.heightIn(min = 36.dp)
            )
        }
    }
}

@Composable
private fun Player1BelowVideoWorkspace(
    lecture: LectureEntity,
    hasPdf: Boolean,
    currentPosSec: Int,
    lectureNotes: List<LectureNoteEntity>,
    chatMessages: List<ChatMessageEntity>,
    onOpenFullPdf: (String, String) -> Unit,
    onSaveNote: (Int, String) -> Unit,
    onDeleteNote: (LectureNoteEntity) -> Unit,
    onSendChat: (String, String) -> Unit,
    onJumpToSec: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val tabs = remember(hasPdf) {
        if (hasPdf) listOf("PDF Notes", "My Notes", "Live Chat") else listOf("My Notes", "Live Chat")
    }
    var activeTab by remember(hasPdf) { mutableIntStateOf(0) }

    Column(modifier = modifier) {
        TabRow(selectedTabIndex = activeTab) {
            tabs.forEachIndexed { idx, label ->
                Tab(
                    selected = activeTab == idx,
                    onClick = { activeTab = idx },
                    text = { Text(label, fontSize = 12.sp, fontWeight = FontWeight.Bold) }
                )
            }
        }
        val activeLabel = tabs[activeTab.coerceIn(0, tabs.lastIndex)]
        when (activeLabel) {
            "PDF Notes" -> CleanEmbeddedPdfPane(
                title = lecture.pdfTitle,
                pdfUrl = lecture.pdfUrl,
                onOpenFullPdf = onOpenFullPdf,
                modifier = Modifier.weight(1f).fillMaxWidth()
            )
            "My Notes" -> TimestampNotesPane(
                currentPosSec = currentPosSec,
                notes = lectureNotes,
                onSaveNote = onSaveNote,
                onDeleteNote = onDeleteNote,
                onJumpToSec = onJumpToSec,
                modifier = Modifier.weight(1f).fillMaxWidth()
            )
            else -> LiveChatPane(
                currentPosSec = currentPosSec,
                messages = chatMessages,
                onSendChat = onSendChat,
                modifier = Modifier.weight(1f).fillMaxWidth()
            )
        }
    }
}

@Composable
private fun Player2TheaterWorkspace(
    lecture: LectureEntity,
    hasPdf: Boolean,
    currentPosSec: Int,
    lectureNotes: List<LectureNoteEntity>,
    chatMessages: List<ChatMessageEntity>,
    onOpenFullPdf: (String, String) -> Unit,
    onSaveNote: (Int, String) -> Unit,
    onDeleteNote: (LectureNoteEntity) -> Unit,
    onSendChat: (String, String) -> Unit,
    onJumpToSec: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    // Write Pad is always front-and-center in Player 2 Theater Mode!
    val tabs = remember(hasPdf) {
        if (hasPdf) listOf("✍ Write Pad", "PDF", "Notes", "Chat") else listOf("✍ Write Pad", "Notes", "Chat")
    }
    var activeTab by remember(hasPdf) { mutableIntStateOf(0) }

    // Retain student strokes while listening
    val strokes = remember(lecture.id) { mutableStateListOf<InkStroke>() }
    var penColor by remember { mutableStateOf(Color(0xFFFDE047)) }
    var isHighlighter by remember { mutableStateOf(false) }
    val palette = remember {
        listOf(
            Color(0xFFFDE047) to "Yellow",
            Color(0xFF38BDF8) to "Cyan",
            Color(0xFF4ADE80) to "Green",
            Color(0xFFFB7185) to "Pink",
            Color.White to "White"
        )
    }

    Column(modifier = modifier) {
        TabRow(selectedTabIndex = activeTab) {
            tabs.forEachIndexed { idx, label ->
                Tab(
                    selected = activeTab == idx,
                    onClick = { activeTab = idx },
                    text = { Text(label, fontSize = 11.5.sp, fontWeight = FontWeight.Bold, maxLines = 1) }
                )
            }
        }
        val activeLabel = tabs[activeTab.coerceIn(0, tabs.lastIndex)]
        when (activeLabel) {
            "✍ Write Pad" -> {
                Column(modifier = Modifier.weight(1f).fillMaxWidth().background(Color(0xFF0C1224))) {
                    InkOverlayToolbar(
                        activeColor = penColor,
                        isHighlighter = isHighlighter,
                        colors = palette,
                        strokeWidth = if (isHighlighter) 26f else 6f,
                        canUndo = strokes.isNotEmpty(),
                        onColorChange = { penColor = it },
                        onToggleHighlighter = { isHighlighter = it },
                        onStrokeWidthChange = {},
                        onUndo = { if (strokes.isNotEmpty()) strokes.removeAt(strokes.lastIndex) },
                        onClear = { strokes.clear() },
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(16.dp))
                            .background(Color(0xFF0F172A))
                    ) {
                        if (strokes.isEmpty()) {
                            Text(
                                text = "Upar lecture sunte rahiye aur yaha finger/stylus se likhiye...",
                                color = Color.White.copy(alpha = 0.28f),
                                fontSize = 13.sp,
                                modifier = Modifier.align(Alignment.Center).padding(24.dp)
                            )
                        }
                        InkDrawingCanvas(
                            strokes = strokes,
                            activeColor = penColor,
                            strokeWidth = if (isHighlighter) 26f else 6f,
                            alpha = if (isHighlighter) 0.38f else 0.96f,
                            enabled = true,
                            showNotebookLines = true,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                }
            }
            "PDF" -> CleanEmbeddedPdfPane(
                title = lecture.pdfTitle,
                pdfUrl = lecture.pdfUrl,
                onOpenFullPdf = onOpenFullPdf,
                modifier = Modifier.weight(1f).fillMaxWidth()
            )
            "Notes" -> TimestampNotesPane(
                currentPosSec = currentPosSec,
                notes = lectureNotes,
                onSaveNote = onSaveNote,
                onDeleteNote = onDeleteNote,
                onJumpToSec = onJumpToSec,
                modifier = Modifier.weight(1f).fillMaxWidth()
            )
            else -> LiveChatPane(
                currentPosSec = currentPosSec,
                messages = chatMessages,
                onSendChat = onSendChat,
                modifier = Modifier.weight(1f).fillMaxWidth()
            )
        }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
private fun CleanEmbeddedPdfPane(
    title: String,
    pdfUrl: String,
    onOpenFullPdf: (String, String) -> Unit,
    modifier: Modifier = Modifier
) {
    val embedUrl = remember(pdfUrl) { GoogleDriveUtils.toEmbedPdfUrl(pdfUrl) }
    var isLoading by remember { mutableStateOf(true) }

    Column(modifier = modifier.background(Color(0xFF0B1020))) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF131A31))
                .padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.weight(1f)) {
                Icon(Icons.Filled.PictureAsPdf, null, tint = RoseAlert, modifier = Modifier.size(18.dp))
                Text(
                    text = title.ifBlank { "Lecture_Notes.pdf" },
                    color = Color.White,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            FilledTonalButton(
                onClick = { onOpenFullPdf(title.ifBlank { "Lecture_Notes.pdf" }, pdfUrl) },
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                modifier = Modifier.height(34.dp).testTag("expand_pdf_p3_btn")
            ) {
                Icon(Icons.Filled.BorderColor, null, Modifier.size(14.dp))
                Spacer(Modifier.width(4.dp))
                Text("Full Highlighter", fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
        }
        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            if (embedUrl != null) {
                AndroidView(
                    factory = { ctx ->
                        WebView(ctx).apply {
                            setLayerType(View.LAYER_TYPE_HARDWARE, null)
                            setBackgroundColor(android.graphics.Color.WHITE)
                            settings.javaScriptEnabled = true
                            settings.domStorageEnabled = true
                            settings.useWideViewPort = true
                            settings.loadWithOverviewMode = true
                            settings.builtInZoomControls = true
                            settings.displayZoomControls = false
                            settings.mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
                            settings.userAgentString = settings.userAgentString.replace("; wv", "")
                            webChromeClient = WebChromeClient()
                            webViewClient = object : WebViewClient() {
                                override fun onPageFinished(view: WebView?, url: String?) {
                                    isLoading = false
                                    view?.evaluateJavascript(
                                        """
                                        (function() {
                                            var style = document.createElement('style');
                                            style.innerHTML = '.ndfHFb-c4YZDc-Wrql6b, .ndfHFb-c4YZDc-to915-LgbsSe, [aria-label*="Pop-out"], [aria-label*="Open in new"], .drive-viewer-toolstrip, .ndfHFb-c4YZDc-q77w5e { display: none !important; opacity: 0 !important; pointer-events: none !important; }';
                                            document.head && document.head.appendChild(style);
                                        })();
                                        """.trimIndent(),
                                        null
                                    )
                                }
                            }
                            loadUrl(embedUrl)
                        }
                    },
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No PDF attached.", color = Color(0xFF94A3B8))
                }
            }
            if (isLoading && embedUrl != null) {
                Box(Modifier.fillMaxSize().background(Color(0x550B1020)), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = ElectricCyan)
                }
            }
        }
    }
}

@Composable
private fun TimestampNotesPane(
    currentPosSec: Int,
    notes: List<LectureNoteEntity>,
    onSaveNote: (Int, String) -> Unit,
    onDeleteNote: (LectureNoteEntity) -> Unit,
    onJumpToSec: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    var noteText by remember { mutableStateOf("") }
    Column(modifier = modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = noteText,
                onValueChange = { noteText = it },
                placeholder = { Text("Note at ${YouTubeUtils.formatTimestamp(currentPosSec)}...", fontSize = 12.sp) },
                modifier = Modifier.weight(1f),
                singleLine = true
            )
            Button(
                onClick = {
                    if (noteText.isNotBlank()) {
                        onSaveNote(currentPosSec, noteText.trim())
                        noteText = ""
                    }
                },
                modifier = Modifier.height(50.dp)
            ) {
                Icon(Icons.Filled.Add, contentDescription = "Save Note")
            }
        }
        LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(notes, key = { it.id }) { n ->
                GlassCard(cornerRadius = 12.dp, modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AssistChip(
                            onClick = { onJumpToSec(n.timestampSec) },
                            label = { Text(YouTubeUtils.formatTimestamp(n.timestampSec), fontSize = 10.sp) }
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(n.content, fontSize = 13.sp, modifier = Modifier.weight(1f))
                        IconButton(onClick = { onDeleteNote(n) }) {
                            Icon(Icons.Filled.DeleteOutline, contentDescription = "Delete Note", tint = RoseAlert, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LiveChatPane(
    currentPosSec: Int,
    messages: List<ChatMessageEntity>,
    onSendChat: (String, String) -> Unit,
    modifier: Modifier = Modifier
) {
    var msgText by remember { mutableStateOf("") }
    Column(modifier = modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            items(messages, key = { it.id }) { m ->
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)) {
                        Text("${m.senderName} • ${m.timestampLabel}", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = ElectricCyan)
                        Text(m.message, fontSize = 13.sp)
                    }
                }
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = msgText,
                onValueChange = { msgText = it },
                placeholder = { Text("Ask doubt in live chat...", fontSize = 12.sp) },
                modifier = Modifier.weight(1f),
                singleLine = true
            )
            IconButton(
                onClick = {
                    if (msgText.isNotBlank()) {
                        onSendChat(msgText.trim(), YouTubeUtils.formatTimestamp(currentPosSec))
                        msgText = ""
                    }
                },
                modifier = Modifier
                    .background(ElectricCyan, CircleShape)
                    .size(48.dp)
            ) {
                Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send", tint = Color(0xFF06202B))
            }
        }
    }
}

private class YouTubeJsBridge(
    private val onDuration: (Int) -> Unit,
    private val onTime: (Int) -> Unit,
    private val onState: (Int) -> Unit,
    private val onErr: (String) -> Unit
) {
    @JavascriptInterface
    fun reportDuration(sec: Int) { onDuration(sec) }

    @JavascriptInterface
    fun reportTime(sec: Int) { onTime(sec) }

    @JavascriptInterface
    fun reportState(state: Int) { onState(state) }

    @JavascriptInterface
    fun reportError(code: Int) {
        val msg = when (code) {
            101, 150 -> "Video owner disabled embed. Try another lecture URL or unlisted video."
            100 -> "Video unavailable or private."
            else -> "Playback error ($code). Tap Retry."
        }
        onErr(msg)
    }
}

/**
 * Watermark-Free, Zero-Redirect, In-App YouTube IFrame Player with:
 * - Auto-detected real duration + live currentTime polling (500ms)
 * - True up to 4.0x speed via HTML5 <video>.playbackRate override interval
 * - Blocks leaving the app to youtube.com / youtu.be ("Watch on YouTube")
 */
@SuppressLint("SetJavaScriptEnabled")
@Composable
private fun YouTubeSuperRasWebView(
    videoId: String,
    initialStartSec: Int,
    isAudioMode: Boolean,
    onWebViewReady: (WebView) -> Unit,
    onDurationDetected: (Int) -> Unit,
    onTimeUpdate: (Int) -> Unit,
    onStateChange: (Int) -> Unit,
    onError: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val baseOrigin = "https://gen-lang-client-0643892220.firebaseapp.com"
    val safeId = remember(videoId) { videoId.replace(Regex("[^A-Za-z0-9_-]"), "") }

    val htmlContent = remember(safeId, initialStartSec) {
        """
        <!DOCTYPE html>
        <html>
        <head>
          <meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=no, viewport-fit=cover">
          <style>
            * { margin:0; padding:0; box-sizing:border-box; }
            html, body { width:100%; height:100%; background:#000; overflow:hidden; }
            #player, #player iframe, iframe { width:100vw; height:100vh; display:block; border:0; background:#000; visibility:visible; opacity:1; }
            /* Hide YouTube popout logo/watermark edge */
            .ytp-watermark, .ytp-youtube-button, .ytp-title, .ytp-pause-overlay { display:none !important; opacity:0 !important; pointer-events:none !important; }
          </style>
        </head>
        <body>
          <div id="player"></div>
          <script>
            var player = null;
            var targetSpeed = 1.0;
            var tag = document.createElement('script');
            tag.src = "https://www.youtube.com/iframe_api";
            var firstScriptTag = document.getElementsByTagName('script')[0];
            firstScriptTag.parentNode.insertBefore(tag, firstScriptTag);

            function forceVideoVisible() {
              try {
                var iframes = document.querySelectorAll('iframe');
                for (var i = 0; i < iframes.length; i++) {
                  iframes[i].style.width = '100vw';
                  iframes[i].style.height = '100vh';
                  iframes[i].style.display = 'block';
                  iframes[i].style.visibility = 'visible';
                  iframes[i].style.opacity = '1';
                }
                var vids = document.querySelectorAll('video');
                for (var j = 0; j < vids.length; j++) {
                  vids[j].style.visibility = 'visible';
                  vids[j].style.opacity = '1';
                }
                window.dispatchEvent(new Event('resize'));
              } catch(e) {}
            }

            function applyHtml5Speed(rate) {
              try {
                var vids = document.querySelectorAll('video');
                for (var i = 0; i < vids.length; i++) {
                  if (Math.abs(vids[i].playbackRate - rate) > 0.05) {
                    vids[i].playbackRate = rate;
                  }
                }
              } catch(e) {}
            }

            window.onYouTubeIframeAPIReady = function() {
              player = new YT.Player('player', {
                host: 'https://www.youtube-nocookie.com',
                width: '100%',
                height: '100%',
                videoId: '$safeId',
                playerVars: {
                  autoplay: 1,
                  controls: 0,
                  modestbranding: 1,
                  showinfo: 0,
                  rel: 0,
                  iv_load_policy: 3,
                  fs: 0,
                  disablekb: 1,
                  playsinline: 1,
                  cc_load_policy: 0,
                  start: $initialStartSec,
                  origin: '$baseOrigin'
                },
                events: {
                  onReady: function(ev) {
                    try {
                      forceVideoVisible();
                      ev.target.playVideo();
                      var d = Math.floor(ev.target.getDuration() || 0);
                      if (d > 0) AndroidBridge.reportDuration(d);
                    } catch(e) {}
                  },
                  onStateChange: function(ev) {
                    try {
                      AndroidBridge.reportState(ev.data);
                      if (ev.data === 1) forceVideoVisible();
                      var d = Math.floor(player.getDuration() || 0);
                      if (d > 0) AndroidBridge.reportDuration(d);
                      if (targetSpeed > 2.0) applyHtml5Speed(targetSpeed);
                    } catch(e) {}
                  },
                  onError: function(ev) {
                    try { AndroidBridge.reportError(ev.data); } catch(e) {}
                  }
                }
              });
            };

            setInterval(function() {
              try {
                if (player && player.getCurrentTime) {
                  var t = Math.floor(player.getCurrentTime() || 0);
                  var d = Math.floor(player.getDuration() || 0);
                  if (d > 0) AndroidBridge.reportDuration(d);
                  AndroidBridge.reportTime(t);
                }
                if (targetSpeed > 2.0) applyHtml5Speed(targetSpeed);
              } catch(e) {}
            }, 500);

            window.forceVideoSurfaceRefresh = forceVideoVisible;
            window.playSuperRas = function() { try { player && player.playVideo(); forceVideoVisible(); } catch(e) {} };
            window.pauseSuperRas = function() { try { player && player.pauseVideo(); } catch(e) {} };
            window.seekSuperRas = function(sec) { try { player && player.seekTo(sec, true); } catch(e) {} };
            window.muteSuperRas = function(m) { try { if (!player) return; if (m) player.mute(); else player.unMute(); } catch(e) {} };
            window.setSuperRasSpeed = function(rate) {
              targetSpeed = rate;
              try {
                if (player && player.setPlaybackRate) player.setPlaybackRate(Math.min(2.0, rate));
              } catch(e) {}
              applyHtml5Speed(rate);
            };
            window.reloadSuperRas = function() {
              try { player && player.loadVideoById('$safeId'); forceVideoVisible(); } catch(e) {}
            };
          </script>
        </body>
        </html>
        """.trimIndent()
    }

    val currentOnDur by rememberUpdatedState(onDurationDetected)
    val currentOnTime by rememberUpdatedState(onTimeUpdate)
    val currentOnState by rememberUpdatedState(onStateChange)
    val currentOnErr by rememberUpdatedState(onError)

    val webView = remember(safeId) {
        WebView(context).apply {
            // Do NOT force LAYER_TYPE_HARDWARE — causes black video/audio-only surface drop on Android/ColorOS WebViews
            setLayerType(View.LAYER_TYPE_NONE, null)
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
            isFocusable = true
            isFocusableInTouchMode = true
            overScrollMode = View.OVER_SCROLL_NEVER
            setBackgroundColor(android.graphics.Color.BLACK)
            CookieManager.getInstance().setAcceptThirdPartyCookies(this, true)
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.useWideViewPort = true
            settings.loadWithOverviewMode = true
            settings.allowContentAccess = true
            settings.cacheMode = WebSettings.LOAD_DEFAULT
            settings.javaScriptCanOpenWindowsAutomatically = false
            settings.mediaPlaybackRequiresUserGesture = false
            settings.mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
            settings.userAgentString = settings.userAgentString.replace("; wv", "")
            webChromeClient = WebChromeClient()
            webViewClient = object : WebViewClient() {
                override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
                    val host = request?.url?.host.orEmpty().lowercase()
                    // Block leaving app to YouTube ("Watch on YouTube")!
                    if (host.contains("youtube.com") || host.contains("youtu.be") || host.contains("m.youtube.com")) {
                        return true
                    }
                    return false
                }
            }
            addJavascriptInterface(
                YouTubeJsBridge(
                    onDuration = { sec -> post { currentOnDur(sec) } },
                    onTime = { sec -> post { currentOnTime(sec) } },
                    onState = { st -> post { currentOnState(st) } },
                    onErr = { msg -> post { currentOnErr(msg) } }
                ),
                "AndroidBridge"
            )
            loadDataWithBaseURL(baseOrigin, htmlContent, "text/html", "UTF-8", null)
        }
    }

    LaunchedEffect(webView) {
        onWebViewReady(webView)
    }

    LaunchedEffect(isAudioMode, webView) {
        if (!isAudioMode) {
            webView.post {
                webView.requestLayout()
                webView.invalidate()
                webView.evaluateJavascript("window.forceVideoSurfaceRefresh && window.forceVideoSurfaceRefresh();", null)
            }
        }
    }

    DisposableEffect(webView) {
        onDispose {
            runCatching {
                webView.loadUrl("about:blank")
                webView.destroy()
            }
        }
    }

    AndroidView(
        factory = { webView },
        update = { wv ->
            wv.requestLayout()
            wv.invalidate()
        },
        modifier = modifier
    )
}
