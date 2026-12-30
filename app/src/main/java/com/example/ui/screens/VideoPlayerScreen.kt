package com.example.ui.screens

import android.annotation.SuppressLint
import android.content.Intent
import android.net.Uri
import android.view.View
import android.webkit.CookieManager
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.*
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import coil.compose.AsyncImage
import com.example.data.local.ChatMessageEntity
import com.example.data.local.LectureEntity
import com.example.data.local.LectureNoteEntity
import com.example.data.local.VideoProgressEntity
import com.example.ui.components.GlassCard
import com.example.ui.components.bounceClick
import com.example.ui.theme.*
import com.example.util.GoogleDriveUtils
import com.example.util.YouTubeUtils
import com.example.viewmodel.PlayerEngineMode
import kotlinx.coroutines.delay

private val SPEED_STEPS = listOf(0.5f, 0.75f, 1.0f, 1.25f, 1.5f, 2.0f, 2.5f, 3.0f, 3.5f, 4.0f)

@Composable
fun MultiPlayerSelectorModal(
    lecture: LectureEntity,
    onSelectEngine: (PlayerEngineMode) -> Unit,
    onDismiss: () -> Unit
) {
    val ext = LocalSuperEduColors.current
    val hasDrivePdf = GoogleDriveUtils.hasRemotePdf(lecture.pdfUrl)

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = if (ext.isDark) Color(0xFF0F172A) else PureWhiteCard,
        shape = RoundedCornerShape(28.dp),
        title = {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Brush.linearGradient(listOf(RoyalBlue, MagentaPulse))),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Filled.VideoLibrary, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                    }
                    Text("Choose Player Style", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold)
                }
                Text(
                    lecture.title,
                    fontFamily = DevanagariFontFamily,
                    fontSize = 13.sp,
                    color = ext.subtleText,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                EngineOptionCard(
                    title = PlayerEngineMode.VIDEO_PLUS_PDF.title,
                    subtitle = if (hasDrivePdf) "Video top + Clean Google Drive PDF below" else "Split Video + Study Notes Panel",
                    badge = "P1 • Split",
                    gradient = listOf(Color(0xFF1D4ED8), Color(0xFF06B6D4)),
                    icon = Icons.Filled.VerticalSplit,
                    onClick = { onSelectEngine(PlayerEngineMode.VIDEO_PLUS_PDF) },
                    testTag = "select_player_video_pdf"
                )
                EngineOptionCard(
                    title = PlayerEngineMode.VIDEO_ONLY.title,
                    subtitle = "Distraction-free cinema mode • 0.5x–4x speed",
                    badge = "P2 • Cinema",
                    gradient = listOf(Color(0xFFB45309), Color(0xFFEA580C)),
                    icon = Icons.Filled.OndemandVideo,
                    onClick = { onSelectEngine(PlayerEngineMode.VIDEO_ONLY) },
                    testTag = "select_player_video_only"
                )
                EngineOptionCard(
                    title = PlayerEngineMode.PDF_NOTES_AUDIO.title,
                    subtitle = "Thin animated Audio Bar + PDF + Notes Studio",
                    badge = "P3 • Studio",
                    gradient = listOf(Color(0xFF7C3AED), Color(0xFFEC4899)),
                    icon = Icons.Filled.GraphicEq,
                    onClick = { onSelectEngine(PlayerEngineMode.PDF_NOTES_AUDIO) },
                    testTag = "select_player_audio_studio"
                )
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        }
    )
}

@Composable
private fun EngineOptionCard(
    title: String,
    subtitle: String,
    badge: String,
    gradient: List<Color>,
    icon: ImageVector,
    onClick: () -> Unit,
    testTag: String
) {
    Surface(
        modifier = Modifier.fillMaxWidth().bounceClick(onClick = onClick).testTag(testTag),
        shape = RoundedCornerShape(18.dp),
        color = Color.Transparent,
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.22f))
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
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(13.dp))
                    .background(Color.White.copy(alpha = 0.24f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = title, tint = Color.White, modifier = Modifier.size(23.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.ExtraBold, color = Color.White)
                Text(subtitle, style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.9f), maxLines = 2)
            }
            Surface(shape = RoundedCornerShape(50), color = Color.Black.copy(alpha = 0.28f)) {
                Text(
                    badge,
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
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
    var currentPositionSec by remember(lecture.id) { mutableIntStateOf(savedProgress?.lastPositionSec ?: 0) }
    var showSpeedRow by remember { mutableStateOf(false) }
    var pdfExpanded by remember { mutableStateOf(false) }
    var studioSubTab by remember { mutableIntStateOf(0) } // 0=PDF, 1=Notes, 2=Chat

    val context = LocalContext.current
    val ytId = remember(lecture) {
        YouTubeUtils.extractVideoId(lecture.videoUrl) ?: YouTubeUtils.extractVideoId(lecture.youtubeId)
    }
    val openPdfUrl = remember(lecture.pdfUrl) { GoogleDriveUtils.toCleanOpenUrl(lecture.pdfUrl) }
    var webViewRef by remember { mutableStateOf<WebView?>(null) }
    val totalDur = lecture.durationSec.coerceAtLeast(60)

    LaunchedEffect(isPlaying, currentSpeed, ytId) {
        if (ytId == null) {
            while (isPlaying && currentPositionSec < totalDur) {
                delay((1000L / currentSpeed.coerceAtLeast(0.5f)).toLong())
                currentPositionSec = (currentPositionSec + 1).coerceAtMost(totalDur)
            }
        }
    }

    LaunchedEffect(currentPositionSec) {
        if (currentPositionSec > 0 && currentPositionSec % 10 == 0) {
            onSavePosition(currentPositionSec, totalDur)
        }
    }

    BackHandler {
        onSavePosition(currentPositionSec, totalDur)
        onBack()
    }

    fun applySpeed(speed: Float) {
        currentSpeed = speed
        webViewRef?.evaluateJavascript("if(window.setPlaybackRateSafe){window.setPlaybackRateSafe($speed);}", null)
    }

    fun seekTo(sec: Int) {
        val clamped = sec.coerceIn(0, totalDur)
        currentPositionSec = clamped
        webViewRef?.evaluateJavascript("if(window.seekToSafe){window.seekToSafe($clamped);}", null)
    }

    fun togglePlayPause() {
        isPlaying = !isPlaying
        webViewRef?.evaluateJavascript(
            if (isPlaying) "if(window.playSafe){window.playSafe();}" else "if(window.pauseSafe){window.pauseSafe();}",
            null
        )
    }

    val headerGradient = when (engineMode) {
        PlayerEngineMode.VIDEO_PLUS_PDF -> listOf(Color(0xFF0F2B6B), Color(0xFF0891B2))
        PlayerEngineMode.VIDEO_ONLY -> listOf(Color(0xFF1F1608), Color(0xFF9A3412))
        PlayerEngineMode.PDF_NOTES_AUDIO -> listOf(Color(0xFF4C1D95), Color(0xFFBE185D))
    }
    val accentColor = when (engineMode) {
        PlayerEngineMode.VIDEO_PLUS_PDF -> ElectricCyan
        PlayerEngineMode.VIDEO_ONLY -> SaffronGold
        PlayerEngineMode.PDF_NOTES_AUDIO -> Color(0xFFF472B6)
    }

    val backgroundBrush = when (engineMode) {
        PlayerEngineMode.VIDEO_PLUS_PDF -> Brush.verticalGradient(
            if (ext.isDark) listOf(Color(0xFF061126), ObsidianCanvas) else listOf(Color(0xFFE0F2FE), SoftIceCanvas)
        )
        PlayerEngineMode.VIDEO_ONLY -> Brush.verticalGradient(
            listOf(Color(0xFF05050A), Color(0xFF120C06), Color(0xFF05050A))
        )
        PlayerEngineMode.PDF_NOTES_AUDIO -> Brush.verticalGradient(
            if (ext.isDark) listOf(Color(0xFF160826), Color(0xFF0D0B1E)) else listOf(Color(0xFFFDF2F8), Color(0xFFF5F3FF))
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundBrush)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        // Vibrant Adaptive Header + Player Switcher Pills
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.horizontalGradient(headerGradient))
                .padding(horizontal = 8.dp, vertical = 8.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        IconButton(onClick = { onSavePosition(currentPositionSec, totalDur); onBack() }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                        }
                        Column {
                            Text(
                                lecture.title,
                                fontFamily = DevanagariFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                "${lecture.teacherName} • ${engineMode.shortLabel}",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.85f)
                            )
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (ytId != null) {
                            IconButton(
                                onClick = {
                                    runCatching {
                                        context.startActivity(
                                            Intent(Intent.ACTION_VIEW, Uri.parse("https://www.youtube.com/watch?v=$ytId"))
                                        )
                                    }
                                }
                            ) {
                                Icon(
                                    Icons.AutoMirrored.Filled.OpenInNew,
                                    contentDescription = "Open in YouTube",
                                    tint = Color.White
                                )
                            }
                        }
                        IconButton(onClick = { onToggleCompleted(!lecture.isCompleted) }) {
                            Icon(
                                if (lecture.isCompleted) Icons.Filled.CheckCircle else Icons.Filled.RadioButtonUnchecked,
                                contentDescription = "Mark Completed",
                                tint = if (lecture.isCompleted) EmeraldNeon else Color.White
                            )
                        }
                    }
                }

                // Smooth 3-Player Switcher Pills
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PlayerEngineMode.entries.forEach { mode ->
                        val active = mode == engineMode
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .bounceClick { onSwitchEngine(mode) }
                                .testTag("switch_${mode.name.lowercase()}"),
                            shape = RoundedCornerShape(50),
                            color = if (active) Color.White else Color.White.copy(alpha = 0.16f),
                            border = BorderStroke(1.dp, if (active) Color.White else Color.White.copy(alpha = 0.3f))
                        ) {
                            Text(
                                mode.shortLabel,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (active) headerGradient.first() else Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 7.dp)
                            )
                        }
                    }
                }
            }
        }

        // Render the 3 Completely Distinct Animated Players
        AnimatedContent(
            targetState = engineMode,
            transitionSpec = { fadeIn(tween(260)) togetherWith fadeOut(tween(200)) },
            modifier = Modifier.weight(1f).fillMaxWidth(),
            label = "playerModeTransition"
        ) { mode ->
            when (mode) {
                // =========================================================
                // PLAYER 1: SPLIT VIDEO (TOP) + GOOGLE DRIVE PDF (BELOW)
                // =========================================================
                PlayerEngineMode.VIDEO_PLUS_PDF -> {
                    Column(modifier = Modifier.fillMaxSize()) {
                        AnimatedVisibility(visible = !pdfExpanded) {
                            Column {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .aspectRatio(16f / 9f)
                                        .background(Color.Black)
                                ) {
                                    YouTubeOrCinemaSurface(
                                        ytId = ytId,
                                        lecture = lecture,
                                        currentSpeed = currentSpeed,
                                        currentPositionSec = currentPositionSec,
                                        totalDur = totalDur,
                                        isPlaying = isPlaying,
                                        accentColor = ElectricCyan,
                                        onWebViewReady = { webViewRef = it },
                                        onTimeUpdate = { currentPositionSec = it },
                                        onPlayStateChange = { isPlaying = it }
                                    )
                                }
                                CompactTransportStrip(
                                    isPlaying = isPlaying,
                                    currentPositionSec = currentPositionSec,
                                    totalDur = totalDur,
                                    currentSpeed = currentSpeed,
                                    accentColor = ElectricCyan,
                                    showSpeedRow = showSpeedRow,
                                    onTogglePlay = ::togglePlayPause,
                                    onSeek = ::seekTo,
                                    onToggleSpeedRow = { showSpeedRow = !showSpeedRow },
                                    onSelectSpeed = ::applySpeed
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp),
                                    horizontalArrangement = Arrangement.End
                                ) {
                                    AssistChip(
                                        onClick = { onToggleCompleted(!lecture.isCompleted) },
                                        leadingIcon = {
                                            Icon(
                                                if (lecture.isCompleted) Icons.Filled.CheckCircle else Icons.Filled.EmojiEvents,
                                                contentDescription = null,
                                                tint = if (lecture.isCompleted) EmeraldNeon else SaffronGold,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        },
                                        label = {
                                            Text(
                                                if (lecture.isCompleted) "Completed ✓" else "Mark Class Complete (+40 XP)",
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    )
                                }
                            }
                        }

                        // Single clean PDF toolbar directly beneath the video (no duplicate header!)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Filled.PictureAsPdf, contentDescription = null, tint = RoseAlert, modifier = Modifier.size(18.dp))
                                Text(
                                    lecture.pdfTitle.ifBlank { "Class Notes PDF" },
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (openPdfUrl != null) {
                                    TextButton(
                                        onClick = {
                                            runCatching {
                                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(openPdfUrl)))
                                            }
                                        },
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                                    ) {
                                        Icon(
                                            Icons.AutoMirrored.Filled.OpenInNew,
                                            contentDescription = "Open PDF externally",
                                            tint = ElectricCyan,
                                            modifier = Modifier.size(15.dp)
                                        )
                                        Spacer(modifier = Modifier.width(3.dp))
                                        Text("Open", color = ElectricCyan, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                                TextButton(
                                    onClick = { pdfExpanded = !pdfExpanded },
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                                ) {
                                    Icon(
                                        if (pdfExpanded) Icons.Filled.FullscreenExit else Icons.Filled.Fullscreen,
                                        contentDescription = "Toggle PDF Fullscreen",
                                        tint = ElectricCyan,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(3.dp))
                                    Text(if (pdfExpanded) "Video" else "Expand", color = ElectricCyan, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }

                        Box(modifier = Modifier.weight(1f).fillMaxWidth().padding(start = 12.dp, end = 12.dp, bottom = 8.dp)) {
                            GoogleDrivePdfViewer(
                                lecture = lecture,
                                accentColor = ElectricCyan,
                                showInlineHeader = false,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }
                }

                // =========================================================
                // PLAYER 2: VIDEO ONLY — PURE CINEMA THEATER MODE
                // =========================================================
                PlayerEngineMode.VIDEO_ONLY -> {
                    Column(
                        modifier = Modifier.fillMaxSize().padding(14.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Spacer(modifier = Modifier.height(4.dp))

                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Surface(
                                shape = RoundedCornerShape(24.dp),
                                color = Color.Black,
                                border = BorderStroke(1.5.dp, Brush.horizontalGradient(listOf(SaffronGold, AmberFire))),
                                modifier = Modifier.fillMaxWidth().aspectRatio(16f / 9f)
                            ) {
                                YouTubeOrCinemaSurface(
                                    ytId = ytId,
                                    lecture = lecture,
                                    currentSpeed = currentSpeed,
                                    currentPositionSec = currentPositionSec,
                                    totalDur = totalDur,
                                    isPlaying = isPlaying,
                                    accentColor = SaffronGold,
                                    onWebViewReady = { webViewRef = it },
                                    onTimeUpdate = { currentPositionSec = it },
                                    onPlayStateChange = { isPlaying = it }
                                )
                            }

                            // Minimal Saffron Cinema Control Deck
                            Surface(
                                shape = RoundedCornerShape(22.dp),
                                color = Color(0xFF1A140C),
                                border = BorderStroke(1.dp, SaffronGold.copy(alpha = 0.35f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text(
                                        lecture.chapterName,
                                        fontFamily = DevanagariFontFamily,
                                        color = WarmGold,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp
                                    )
                                    Text(
                                        lecture.title,
                                        fontFamily = DevanagariFontFamily,
                                        color = Color.White,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 17.sp
                                    )
                                    Slider(
                                        value = currentPositionSec.toFloat(),
                                        onValueChange = { seekTo(it.toInt()) },
                                        valueRange = 0f..totalDur.toFloat(),
                                        colors = SliderDefaults.colors(
                                            thumbColor = SaffronGold,
                                            activeTrackColor = SaffronGold,
                                            inactiveTrackColor = Color.White.copy(alpha = 0.16f)
                                        )
                                    )
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(YouTubeUtils.formatTimestamp(currentPositionSec), color = WarmGold, fontSize = 12.sp)
                                        Text(YouTubeUtils.formatTimestamp(totalDur), color = Color.White.copy(alpha = 0.6f), fontSize = 12.sp)
                                    }
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceEvenly,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        IconButton(onClick = { seekTo(currentPositionSec - 15) }) {
                                            Icon(Icons.Filled.Replay10, contentDescription = "Back 15s", tint = Color.White, modifier = Modifier.size(30.dp))
                                        }
                                        FilledIconButton(
                                            onClick = ::togglePlayPause,
                                            colors = IconButtonDefaults.filledIconButtonColors(containerColor = SaffronGold),
                                            modifier = Modifier.size(62.dp)
                                        ) {
                                            Icon(
                                                if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                                contentDescription = "Play/Pause",
                                                tint = Color(0xFF1F1200),
                                                modifier = Modifier.size(34.dp)
                                            )
                                        }
                                        IconButton(onClick = { seekTo(currentPositionSec + 15) }) {
                                            Icon(Icons.Filled.Forward10, contentDescription = "Forward 15s", tint = Color.White, modifier = Modifier.size(30.dp))
                                        }
                                    }
                                    // Speed Chips
                                    Row(
                                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        SPEED_STEPS.forEach { spd ->
                                            val sel = spd == currentSpeed
                                            FilterChip(
                                                selected = sel,
                                                onClick = { applySpeed(spd) },
                                                label = { Text("${spd}x", fontWeight = FontWeight.Bold, fontSize = 11.sp) },
                                                colors = FilterChipDefaults.filterChipColors(
                                                    selectedContainerColor = SaffronGold,
                                                    selectedLabelColor = Color(0xFF1F1200),
                                                    labelColor = Color.White
                                                )
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        Button(
                            onClick = { onToggleCompleted(!lecture.isCompleted) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (lecture.isCompleted) EmeraldNeon else SaffronGold,
                                contentColor = Color(0xFF0A0A0A)
                            ),
                            shape = RoundedCornerShape(18.dp),
                            modifier = Modifier.fillMaxWidth().height(54.dp)
                        ) {
                            Icon(
                                if (lecture.isCompleted) Icons.Filled.CheckCircle else Icons.Filled.EmojiEvents,
                                contentDescription = null
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                if (lecture.isCompleted) "Class Completed (+40 XP Earned)" else "Mark Class Complete (+40 XP)",
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                }

                // =========================================================
                // PLAYER 3: PDF + NOTES + THIN ANIMATED AUDIO BAR AT TOP
                // =========================================================
                PlayerEngineMode.PDF_NOTES_AUDIO -> {
                    Column(modifier = Modifier.fillMaxSize()) {
                        // Ultra-thin colorful animated Audio-Only bar!
                        ThinAnimatedAudioBar(
                            isPlaying = isPlaying,
                            currentPositionSec = currentPositionSec,
                            totalDur = totalDur,
                            currentSpeed = currentSpeed,
                            onTogglePlay = ::togglePlayPause,
                            onCycleSpeed = {
                                val nextIdx = (SPEED_STEPS.indexOf(currentSpeed) + 1) % SPEED_STEPS.size
                                applySpeed(SPEED_STEPS[nextIdx])
                            },
                            onSeek = ::seekTo
                        )

                        // Tiny hidden WebView so real YouTube audio keeps playing in background
                        if (ytId != null) {
                            Box(modifier = Modifier.size(1.dp)) {
                                YouTubeIFrameWebView(
                                    youtubeId = ytId,
                                    startSeconds = currentPositionSec,
                                    onWebViewReady = { webViewRef = it },
                                    onTimeUpdate = { currentPositionSec = it },
                                    onPlayStateChange = { isPlaying = it },
                                    modifier = Modifier.size(1.dp)
                                )
                            }
                        }

                        // Vibrant Studio Tabs: PDF | Notes | Live Chat
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf("Drive PDF", "Notes (${lectureNotes.size})", "Live Chat").forEachIndexed { idx, label ->
                                val active = studioSubTab == idx
                                Surface(
                                    modifier = Modifier.weight(1f).bounceClick { studioSubTab = idx },
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (active) Color(0xFFEC4899) else ext.glassCardBg,
                                    border = BorderStroke(1.dp, if (active) Color(0xFFF472B6) else ext.glassBorder)
                                ) {
                                    Text(
                                        label,
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = if (active) Color.White else MaterialTheme.colorScheme.onBackground,
                                        modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }

                        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                            when (studioSubTab) {
                                0 -> Box(modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp, vertical = 4.dp)) {
                                    GoogleDrivePdfViewer(
                                        lecture = lecture,
                                        accentColor = Color(0xFFEC4899),
                                        showInlineHeader = true,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                                1 -> TimestampNotesTab(
                                    notes = lectureNotes,
                                    currentTimeSec = currentPositionSec,
                                    onSaveNote = { onSaveNote(currentPositionSec, it) },
                                    onSeekTo = ::seekTo,
                                    onDeleteNote = onDeleteNote
                                )
                                else -> ClassroomChatTab(
                                    messages = chatMessages,
                                    currentTimeSec = currentPositionSec,
                                    onSend = { onSendChat(it, YouTubeUtils.formatTimestamp(currentPositionSec)) }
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
private fun ThinAnimatedAudioBar(
    isPlaying: Boolean,
    currentPositionSec: Int,
    totalDur: Int,
    currentSpeed: Float,
    onTogglePlay: () -> Unit,
    onCycleSpeed: () -> Unit,
    onSeek: (Int) -> Unit
) {
    val eqTransition = rememberInfiniteTransition(label = "eqBars")
    val bars = (0 until 7).map { i ->
        eqTransition.animateFloat(
            initialValue = 0.25f,
            targetValue = 1.0f,
            animationSpec = infiniteRepeatable(
                animation = tween(320 + i * 85, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "bar$i"
        ).value
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 6.dp),
        shape = RoundedCornerShape(18.dp),
        color = Color.Transparent,
        border = BorderStroke(1.dp, Color(0xFFF472B6).copy(alpha = 0.65f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.horizontalGradient(listOf(Color(0xFF581C87), Color(0xFFBE185D), Color(0xFF065F46))))
                .padding(horizontal = 10.dp, vertical = 6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IconButton(
                    onClick = onTogglePlay,
                    modifier = Modifier.size(36.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.2f))
                ) {
                    Icon(
                        if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                        contentDescription = "Audio Play/Pause",
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }

                // Thin animated colorful equalizer wave
                Row(
                    modifier = Modifier.height(22.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    bars.forEachIndexed { idx, value ->
                        val h = if (isPlaying) (6f + value * 16f).dp else 5.dp
                        val col = when (idx % 3) {
                            0 -> Color(0xFFFDE047)
                            1 -> Color(0xFF67E8F9)
                            else -> Color(0xFFF9A8D4)
                        }
                        Box(
                            modifier = Modifier
                                .width(3.dp)
                                .height(h)
                                .clip(RoundedCornerShape(50))
                                .background(col)
                        )
                    }
                }

                Column(modifier = Modifier.weight(1f)) {
                    LinearProgressIndicator(
                        progress = { (currentPositionSec.toFloat() / totalDur.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f) },
                        color = Color(0xFFFDE047),
                        trackColor = Color.White.copy(alpha = 0.24f),
                        modifier = Modifier.fillMaxWidth().height(4.dp).clip(RoundedCornerShape(50))
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(top = 2.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            "Audio Mode • ${YouTubeUtils.formatTimestamp(currentPositionSec)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            fontSize = 10.sp
                        )
                        Text(
                            YouTubeUtils.formatTimestamp(totalDur),
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.8f),
                            fontSize = 10.sp
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color.Black.copy(alpha = 0.35f),
                    modifier = Modifier.minimumInteractiveComponentSize().clickable(onClick = onCycleSpeed)
                ) {
                    Text(
                        "${currentSpeed}x",
                        color = Color(0xFFFDE047),
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 11.sp,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
                IconButton(onClick = { onSeek(currentPositionSec + 15) }, modifier = Modifier.size(32.dp)) {
                    Icon(Icons.Filled.Forward10, contentDescription = "Skip 15s", tint = Color.White, modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}

@Composable
private fun CompactTransportStrip(
    isPlaying: Boolean,
    currentPositionSec: Int,
    totalDur: Int,
    currentSpeed: Float,
    accentColor: Color,
    showSpeedRow: Boolean,
    onTogglePlay: () -> Unit,
    onSeek: (Int) -> Unit,
    onToggleSpeedRow: () -> Unit,
    onSelectSpeed: (Float) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFF0B1120))
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            IconButton(onClick = onTogglePlay) {
                Icon(
                    if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                    contentDescription = "Play/Pause",
                    tint = accentColor
                )
            }
            Text(YouTubeUtils.formatTimestamp(currentPositionSec), color = Color.White, fontSize = 11.sp)
            Slider(
                value = currentPositionSec.toFloat(),
                onValueChange = { onSeek(it.toInt()) },
                valueRange = 0f..totalDur.toFloat(),
                colors = SliderDefaults.colors(thumbColor = accentColor, activeTrackColor = accentColor),
                modifier = Modifier.weight(1f).height(26.dp)
            )
            Text(YouTubeUtils.formatTimestamp(totalDur), color = Color.White.copy(alpha = 0.7f), fontSize = 11.sp)
            Surface(
                shape = RoundedCornerShape(50),
                color = accentColor.copy(alpha = 0.22f),
                modifier = Modifier.minimumInteractiveComponentSize().clickable(onClick = onToggleSpeedRow)
            ) {
                Text(
                    "${currentSpeed}x",
                    color = accentColor,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }
        AnimatedVisibility(visible = showSpeedRow) {
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(bottom = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                SPEED_STEPS.forEach { spd ->
                    FilterChip(
                        selected = spd == currentSpeed,
                        onClick = { onSelectSpeed(spd) },
                        label = { Text("${spd}x", fontSize = 11.sp) }
                    )
                }
            }
        }
    }
}

@Composable
private fun YouTubeOrCinemaSurface(
    ytId: String?,
    lecture: LectureEntity,
    currentSpeed: Float,
    currentPositionSec: Int,
    totalDur: Int,
    isPlaying: Boolean,
    accentColor: Color,
    onWebViewReady: (WebView) -> Unit,
    onTimeUpdate: (Int) -> Unit,
    onPlayStateChange: (Boolean) -> Unit
) {
    if (ytId != null) {
        YouTubeIFrameWebView(
            youtubeId = ytId,
            startSeconds = currentPositionSec,
            onWebViewReady = onWebViewReady,
            onTimeUpdate = onTimeUpdate,
            onPlayStateChange = onPlayStateChange,
            modifier = Modifier.fillMaxSize()
        )
    } else {
        // Sleek fallback card when admin hasn't pasted a YouTube link yet
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.radialGradient(listOf(accentColor.copy(alpha = 0.35f), Color(0xFF090D1F)))),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.padding(20.dp)
            ) {
                Icon(
                    if (isPlaying) Icons.Filled.PlayCircleFilled else Icons.Filled.PauseCircleFilled,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(54.dp)
                )
                Text(
                    lecture.title,
                    fontFamily = DevanagariFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = Color.White,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    "Admin Panel से YouTube Link डालते ही असली वीडियो यहाँ चलेगा • Speed ${currentSpeed}x",
                    fontFamily = DevanagariFontFamily,
                    fontSize = 11.sp,
                    color = Color.White.copy(alpha = 0.8f)
                )
            }
        }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
private fun GoogleDrivePdfViewer(
    lecture: LectureEntity,
    accentColor: Color,
    showInlineHeader: Boolean = true,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val embedUrl = remember(lecture.pdfUrl) { GoogleDriveUtils.toEmbedPdfUrl(lecture.pdfUrl) }
    val openUrl = remember(lecture.pdfUrl) { GoogleDriveUtils.toCleanOpenUrl(lecture.pdfUrl) }
    var isLoadingPdf by remember(embedUrl) { mutableStateOf(true) }

    if (embedUrl != null) {
        Surface(
            modifier = modifier,
            shape = RoundedCornerShape(18.dp),
            color = Color.White,
            border = BorderStroke(1.5.dp, accentColor.copy(alpha = 0.55f))
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                if (showInlineHeader) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(accentColor.copy(alpha = 0.14f))
                            .padding(horizontal = 12.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Filled.PictureAsPdf, contentDescription = null, tint = Color(0xFFDC2626), modifier = Modifier.size(16.dp))
                            Text(
                                lecture.pdfTitle.ifBlank { "Class Notes PDF" },
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF0F172A),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        if (openUrl != null) {
                            TextButton(
                                onClick = {
                                    runCatching {
                                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(openUrl)))
                                    }
                                },
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                            ) {
                                Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = "Open Drive PDF", tint = Color(0xFF1D4ED8), modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Open", fontSize = 11.sp, color = Color(0xFF1D4ED8), fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
                Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                    AndroidView(
                        factory = { ctx ->
                            WebView(ctx).apply {
                                setLayerType(View.LAYER_TYPE_HARDWARE, null)
                                CookieManager.getInstance().setAcceptCookie(true)
                                CookieManager.getInstance().setAcceptThirdPartyCookies(this, true)
                                settings.javaScriptEnabled = true
                                settings.domStorageEnabled = true
                                settings.builtInZoomControls = true
                                settings.displayZoomControls = false
                                settings.loadWithOverviewMode = true
                                settings.useWideViewPort = true
                                settings.mixedContentMode = WebSettings.MIXED_CONTENT_ALWAYS_ALLOW
                                webChromeClient = WebChromeClient()
                                webViewClient = object : WebViewClient() {
                                    override fun onPageFinished(view: WebView?, url: String?) {
                                        super.onPageFinished(view, url)
                                        isLoadingPdf = false
                                        // Hide Drive pop-out overlay button so PDF stays clean inside app
                                        val hideChromeJs = """
                                            (function(){
                                              var css = '.ndfHFb-c4YZDc-Wrql6b, .ndfHFb-c4YZDc-GSQQnc-LgbsSe, [aria-label*="Pop-out"], [data-tooltip*="Pop-out"], .drive-viewer-popout-button { display: none !important; opacity: 0 !important; pointer-events: none !important; }';
                                              var style = document.getElementById('clean-pdf-style') || document.createElement('style');
                                              style.id = 'clean-pdf-style';
                                              style.innerHTML = css;
                                              document.head && document.head.appendChild(style);
                                            })();
                                        """.trimIndent()
                                        view?.evaluateJavascript(hideChromeJs, null)
                                        view?.postDelayed({ view.evaluateJavascript(hideChromeJs, null) }, 1200L)
                                    }
                                }
                                loadUrl(embedUrl)
                            }
                        },
                        update = { webView ->
                            if (webView.url != embedUrl) {
                                isLoadingPdf = true
                                webView.loadUrl(embedUrl)
                            }
                        },
                        onRelease = { wv ->
                            wv.stopLoading()
                            wv.destroy()
                        },
                        modifier = Modifier.fillMaxSize()
                    )
                    if (isLoadingPdf) {
                        Box(
                            modifier = Modifier.fillMaxSize().background(Color(0xF5FFFFFF)),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                CircularProgressIndicator(color = accentColor, modifier = Modifier.size(30.dp), strokeWidth = 3.dp)
                                Text(
                                    "Loading Clean PDF Notes...",
                                    fontSize = 12.sp,
                                    color = Color(0xFF334155),
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
            }
        }
    } else {
        GlassCard(cornerRadius = 18.dp, borderColor = accentColor.copy(alpha = 0.45f), modifier = modifier) {
            Column(
                modifier = Modifier.fillMaxSize().padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(Icons.Filled.PictureAsPdf, contentDescription = null, tint = accentColor, modifier = Modifier.size(48.dp))
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    "Google Drive PDF अभी नहीं जुड़ी है",
                    fontFamily = DevanagariFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    "Admin Panel → YT Lectures में जाकर Google Drive PDF का Share Link (Anyone with link can view) पेस्ट करें। बिना वॉटरमार्क साफ़ PDF सीधे यहीं खुलेगी!",
                    fontFamily = DevanagariFontFamily,
                    fontSize = 13.sp,
                    color = LocalSuperEduColors.current.subtleText
                )
            }
        }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
private fun YouTubeIFrameWebView(
    youtubeId: String,
    startSeconds: Int,
    onWebViewReady: (WebView) -> Unit,
    onTimeUpdate: (Int) -> Unit,
    onPlayStateChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val safeId = remember(youtubeId) { youtubeId.replace(Regex("[^A-Za-z0-9_\\-]"), "") }
    val thumbUrl = remember(safeId) { "https://img.youtube.com/vi/$safeId/hqdefault.jpg" }
    var embedFailed by remember(safeId) { mutableStateOf(false) }
    var playerReady by remember(safeId) { mutableStateOf(false) }

    key(safeId) {
        val html = remember(safeId) {
            val start = startSeconds.coerceAtLeast(0)
            """
            <!DOCTYPE html>
            <html>
            <head>
              <meta charset="utf-8">
              <meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=no">
              <meta name="referrer" content="strict-origin-when-cross-origin">
              <style>
                html, body { margin:0; padding:0; background:#000; width:100%; height:100%; overflow:hidden; }
                #ytplayer, iframe { position:absolute; top:0; left:0; width:100%; height:100%; border:0; display:block; }
              </style>
            </head>
            <body>
              <div id="ytplayer"></div>
              <script src="https://www.youtube.com/iframe_api"></script>
              <script>
                var player = null;
                var timerId = null;
                function startPolling() {
                  if (timerId) clearInterval(timerId);
                  timerId = setInterval(function() {
                    try {
                      if (player && player.getCurrentTime && window.AndroidBridge) {
                        var t = Math.floor(player.getCurrentTime());
                        if (!isNaN(t) && t >= 0) window.AndroidBridge.onTime(t);
                      }
                    } catch (err) {}
                  }, 1000);
                }
                function onYouTubeIframeAPIReady() {
                  try {
                    player = new YT.Player('ytplayer', {
                      videoId: '$safeId',
                      width: '100%',
                      height: '100%',
                      playerVars: {
                        'autoplay': 1,
                        'playsinline': 1,
                        'rel': 0,
                        'modestbranding': 1,
                        'controls': 1,
                        'fs': 1,
                        'iv_load_policy': 3,
                        'enablejsapi': 1,
                        'start': $start,
                        'origin': 'https://www.youtube.com'
                      },
                      events: {
                        'onReady': function(e) {
                          if (window.AndroidBridge) window.AndroidBridge.onReady();
                          try { e.target.playVideo(); } catch (err) {}
                          startPolling();
                        },
                        'onStateChange': function(e) {
                          if (window.AndroidBridge) {
                            if (e.data === 1) window.AndroidBridge.onReady();
                            window.AndroidBridge.onState(e.data === 1);
                          }
                        },
                        'onError': function(e) {
                          var code = e.data;
                          if (window.AndroidBridge && (code === 2 || code === 5 || code === 100 || code === 101 || code === 150 || code === 152 || code === 153)) {
                            window.AndroidBridge.onEmbedError(code);
                          }
                        }
                      }
                    });
                  } catch (err) {
                    if (window.AndroidBridge) window.AndroidBridge.onEmbedError(999);
                  }
                }
                window.playSafe = function() { try { if (player && player.playVideo) player.playVideo(); } catch (e) {} };
                window.pauseSafe = function() { try { if (player && player.pauseVideo) player.pauseVideo(); } catch (e) {} };
                window.seekToSafe = function(sec) { try { if (player && player.seekTo) player.seekTo(sec, true); } catch (e) {} };
                window.setPlaybackRateSafe = function(rate) { try { if (player && player.setPlaybackRate) player.setPlaybackRate(rate); } catch (e) {} };
              </script>
            </body>
            </html>
            """.trimIndent()
        }

        Box(modifier = modifier.background(Color.Black)) {
            // Crisp YouTube thumbnail backdrop so user never sees a stark black box while loading
            if (!playerReady || embedFailed) {
                AsyncImage(
                    model = thumbUrl,
                    contentDescription = "Video Thumbnail",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.42f)))
            }

            if (!embedFailed) {
                AndroidView(
                    factory = { ctx ->
                        WebView(ctx).apply {
                            setBackgroundColor(android.graphics.Color.TRANSPARENT)
                            setLayerType(View.LAYER_TYPE_HARDWARE, null)
                            CookieManager.getInstance().setAcceptCookie(true)
                            CookieManager.getInstance().setAcceptThirdPartyCookies(this, true)
                            settings.javaScriptEnabled = true
                            settings.domStorageEnabled = true
                            settings.loadWithOverviewMode = true
                            settings.useWideViewPort = true
                            settings.mediaPlaybackRequiresUserGesture = false
                            settings.mixedContentMode = WebSettings.MIXED_CONTENT_ALWAYS_ALLOW
                            webChromeClient = object : WebChromeClient() {}
                            webViewClient = object : WebViewClient() {
                                override fun shouldOverrideUrlLoading(view: WebView?, request: android.webkit.WebResourceRequest?): Boolean {
                                    val u = request?.url?.toString().orEmpty()
                                    return if (u.startsWith("https://www.youtube.com") || u.startsWith("https://m.youtube.com") || u.startsWith("https://youtu.be")) {
                                        false
                                    } else {
                                        runCatching { ctx.startActivity(Intent(Intent.ACTION_VIEW, request?.url)) }
                                        true
                                    }
                                }
                            }
                            addJavascriptInterface(object {
                                @JavascriptInterface
                                fun onReady() { post { playerReady = true } }
                                @JavascriptInterface
                                fun onTime(sec: Int) { post { playerReady = true; onTimeUpdate(sec) } }
                                @JavascriptInterface
                                fun onState(playing: Boolean) { post { playerReady = true; onPlayStateChange(playing) } }
                                @JavascriptInterface
                                fun onEmbedError(@Suppress("UNUSED_PARAMETER") code: Int) { post { embedFailed = true } }
                            }, "AndroidBridge")
                            loadDataWithBaseURL("https://www.youtube.com", html, "text/html", "UTF-8", null)
                            onWebViewReady(this)
                        }
                    },
                    update = { },
                    onRelease = { wv ->
                        wv.stopLoading()
                        wv.destroy()
                    },
                    modifier = Modifier.fillMaxSize()
                )
            }

            if (!playerReady && !embedFailed) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = SaffronGold, modifier = Modifier.size(36.dp), strokeWidth = 3.dp)
                }
            }

            // Crisp fallback overlay when uploader restricts embedding (Error 101/150/152/153)
            if (embedFailed) {
                Box(
                    modifier = Modifier.fillMaxSize().background(Color(0xB80B0F19)),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Filled.PlayCircleFilled, contentDescription = null, tint = RoseAlert, modifier = Modifier.size(48.dp))
                        Text("This video plays best in YouTube", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        Button(
                            onClick = {
                                runCatching {
                                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://www.youtube.com/watch?v=$safeId")))
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = RoseAlert)
                        ) {
                            Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Watch on YouTube", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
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
        if (messages.isEmpty()) {
            Box(
                modifier = Modifier.weight(1f).fillMaxWidth().padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    "No messages yet — ask your first doubt below!",
                    style = MaterialTheme.typography.bodyMedium,
                    color = ext.subtleText
                )
            }
        } else {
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
                                Text(msg.senderName, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = if (msg.isTeacher) SaffronGold else ElectricCyan)
                                Text(msg.timestampLabel, style = MaterialTheme.typography.labelSmall, color = ext.subtleText)
                            }
                            Text(msg.message, fontFamily = DevanagariFontFamily, fontSize = 13.sp, color = MaterialTheme.colorScheme.onBackground)
                        }
                    }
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
                placeholder = { Text("Ask at ${YouTubeUtils.formatTimestamp(currentTimeSec)}...") },
                singleLine = true,
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier.weight(1f)
            )
            FilledIconButton(
                onClick = {
                    if (draft.isNotBlank()) {
                        onSend(draft)
                        draft = ""
                    }
                },
                colors = IconButtonDefaults.filledIconButtonColors(containerColor = Color(0xFFEC4899))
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
                label = { Text("Note [${YouTubeUtils.formatTimestamp(currentTimeSec)}]") },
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
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEC4899)),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.height(52.dp).testTag("save_note_btn")
            ) {
                Text("Save", color = Color.White, fontWeight = FontWeight.Bold)
            }
        }
        if (notes.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Save your first timestamped note above!", style = MaterialTheme.typography.bodyMedium, color = ext.subtleText)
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
