package com.example.ui.screens

import android.content.Context
import android.content.Intent
import android.media.MediaPlayer
import android.media.PlaybackParams
import android.net.Uri
import android.os.Build
import android.provider.OpenableColumns
import android.view.ViewGroup
import android.widget.VideoView
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.ui.components.GlassCard
import com.example.ui.theme.*
import com.example.util.YouTubeUtils
import kotlinx.coroutines.delay

private val TRIAL_SPEED_OPTIONS = listOf(0.75f, 1.0f, 1.25f, 1.5f, 2.0f, 2.5f, 3.0f, 4.0f)

private data class GalleryVideoItem(
    val uri: Uri,
    val title: String,
    val sizeLabel: String,
    val mimeType: String
)

private fun resolveVideoMeta(context: Context, uri: Uri): GalleryVideoItem {
    var name = "Gallery_Video.mp4"
    var sizeBytes = 0L
    runCatching {
        context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE), null, null, null)?.use { c ->
            if (c.moveToFirst()) {
                val nIdx = c.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                val sIdx = c.getColumnIndex(OpenableColumns.SIZE)
                if (nIdx >= 0) name = c.getString(nIdx) ?: name
                if (sIdx >= 0) sizeBytes = c.getLong(sIdx)
            }
        }
    }
    val sizeLabel = if (sizeBytes > 0L) {
        val mb = sizeBytes / (1024.0 * 1024.0)
        String.format("%.1f MB", mb)
    } else {
        "Local Video"
    }
    val mime = runCatching { context.contentResolver.getType(uri) }.getOrNull().orEmpty().ifBlank { "video/*" }
    return GalleryVideoItem(uri = uri, title = name, sizeLabel = sizeLabel, mimeType = mime)
}

/**
 * Admin-Only Gallery Video Trial Player (Zero-permission Android Photo Picker).
 * Plays local device videos natively with 0 watermark, 0 ads, and up to 4.0x playback speed.
 */
@Composable
fun AdminGalleryVideoScreen(
    isAdmin: Boolean,
    skipPasswordGate: Boolean = false,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val ext = LocalSuperEduColors.current

    var isUnlocked by remember(skipPasswordGate) { mutableStateOf(skipPasswordGate) }
    var passwordInput by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }
    var passwordError by remember { mutableStateOf(false) }

    val trialVideos = remember { mutableStateListOf<GalleryVideoItem>() }
    var activeVideo by remember { mutableStateOf<GalleryVideoItem?>(null) }

    var videoViewRef by remember { mutableStateOf<VideoView?>(null) }
    var mediaPlayerRef by remember { mutableStateOf<MediaPlayer?>(null) }

    var isPlaying by remember { mutableStateOf(false) }
    var isMuted by remember { mutableStateOf(false) }
    var isFullscreen by remember { mutableStateOf(false) }
    var showSpeedRow by remember { mutableStateOf(false) }
    var speed by remember { mutableFloatStateOf(1.0f) }
    var currentMs by remember { mutableIntStateOf(0) }
    var durationMs by remember { mutableIntStateOf(0) }
    var resolutionLabel by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    BackHandler {
        if (isFullscreen) isFullscreen = false else onBack()
    }

    val videoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }
            val meta = resolveVideoMeta(context, uri)
            if (trialVideos.none { it.uri == uri }) {
                trialVideos.add(0, meta)
            }
            activeVideo = meta
            errorMsg = null
            currentMs = 0
            durationMs = 0
            resolutionLabel = ""
            isPlaying = true
        }
    }

    // Live playback position ticker
    LaunchedEffect(activeVideo, isPlaying, videoViewRef) {
        while (activeVideo != null) {
            val vv = videoViewRef
            if (vv != null) {
                runCatching {
                    val pos = vv.currentPosition
                    val dur = vv.duration
                    if (dur > 0) durationMs = dur
                    if (pos >= 0) currentMs = pos
                    isPlaying = vv.isPlaying
                }
            }
            delay(350)
        }
    }

    fun applySpeed(newSpeed: Float) {
        speed = newSpeed
        val mp = mediaPlayerRef ?: return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            runCatching {
                val params = (mp.playbackParams ?: PlaybackParams()).setSpeed(newSpeed)
                mp.playbackParams = params
                if (!isPlaying) {
                    mp.pause()
                }
            }
        }
    }

    fun applyMute(muted: Boolean) {
        isMuted = muted
        val mp = mediaPlayerRef ?: return
        runCatching {
            val vol = if (muted) 0f else 1f
            mp.setVolume(vol, vol)
        }
    }

    fun togglePlayPause() {
        val vv = videoViewRef ?: return
        runCatching {
            if (vv.isPlaying) {
                vv.pause()
                isPlaying = false
            } else {
                vv.start()
                isPlaying = true
            }
        }
    }

    fun seekToMs(targetMs: Int) {
        val vv = videoViewRef ?: return
        val clamped = targetMs.coerceIn(0, durationMs.coerceAtLeast(targetMs))
        currentMs = clamped
        runCatching { vv.seekTo(clamped) }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(if (isFullscreen) Color.Black else MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        // Top Header (hidden during fullscreen)
        if (!isFullscreen) {
            Surface(
                color = if (ext.isDark) Color(0xFF0F172A) else Color.White,
                tonalElevation = 4.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        IconButton(onClick = onBack, modifier = Modifier.testTag("gallery_trial_back_btn")) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                        }
                        Column {
                            Text(
                                "Gallery Video Player",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                "Admin-Only Trial • Watermark-Free Native Player",
                                style = MaterialTheme.typography.labelSmall,
                                color = SaffronGold
                            )
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = SaffronGold.copy(alpha = 0.18f),
                        border = BorderStroke(1.dp, SaffronGold.copy(alpha = 0.6f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.Filled.VerifiedUser, null, tint = SaffronGold, modifier = Modifier.size(13.dp))
                            Text("ADMIN", fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, color = SaffronGold)
                        }
                    }
                }
            }
        }

        // Strict Admin-Only Guard
        if (!isAdmin) {
            Box(modifier = Modifier.fillMaxSize().padding(28.dp), contentAlignment = Alignment.Center) {
                GlassCard(cornerRadius = 24.dp, borderColor = RoseAlert.copy(alpha = 0.6f)) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(Icons.Filled.Lock, contentDescription = null, tint = RoseAlert, modifier = Modifier.size(46.dp))
                        Text("Admin Access Only", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold)
                        Text(
                            "Ye Gallery Video Trial page sirf Admin testing ke liye reserved hai.",
                            style = MaterialTheme.typography.bodySmall,
                            color = ext.subtleText
                        )
                        Button(onClick = onBack) { Text("Go Back") }
                    }
                }
            }
            return@Column
        }

        // Optional Password Gate when opened directly from Sidebar
        if (!isUnlocked) {
            Column(
                modifier = Modifier.fillMaxSize().padding(28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(CircleShape)
                        .background(Brush.linearGradient(listOf(SaffronGold, AmberFire))),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Filled.VideoLibrary, contentDescription = null, tint = Color.White, modifier = Modifier.size(38.dp))
                }
                Spacer(Modifier.height(14.dp))
                Text("Admin Trial Gate", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold)
                Text(
                    "Gallery video trial player kholne ke liye Admin password daalein",
                    style = MaterialTheme.typography.bodySmall,
                    color = ext.subtleText
                )
                Spacer(Modifier.height(18.dp))
                OutlinedTextField(
                    value = passwordInput,
                    onValueChange = { passwordInput = it; passwordError = false },
                    label = { Text("Admin Password") },
                    leadingIcon = { Icon(Icons.Filled.Key, null, tint = SaffronGold) },
                    trailingIcon = {
                        IconButton(onClick = { showPassword = !showPassword }) {
                            Icon(
                                if (showPassword) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                contentDescription = "Toggle password visibility"
                            )
                        }
                    },
                    visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                    isError = passwordError,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().widthIn(max = 360.dp).testTag("gallery_trial_pwd_input")
                )
                if (passwordError) {
                    Text(
                        "Incorrect password. Please try again.",
                        color = RoseAlert,
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.padding(top = 6.dp)
                    )
                }
                Spacer(Modifier.height(16.dp))
                Button(
                    onClick = {
                        if (passwordInput.trim() == "Learnx27") {
                            isUnlocked = true
                            passwordError = false
                        } else {
                            passwordError = true
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = SaffronGold, contentColor = Color(0xFF1F1200)),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().widthIn(max = 360.dp).height(50.dp).testTag("gallery_trial_unlock_btn")
                ) {
                    Icon(Icons.Filled.LockOpen, null, Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Open Gallery Video Trial", fontWeight = FontWeight.ExtraBold)
                }
            }
            return@Column
        }

        // Video Player Surface (when a video is selected)
        val current = activeVideo
        if (current != null) {
            Box(
                modifier = if (isFullscreen) {
                    Modifier.fillMaxWidth().weight(1f).background(Color.Black)
                } else {
                    Modifier.fillMaxWidth().aspectRatio(16f / 9f).background(Color.Black)
                }
            ) {
                key(current.uri.toString()) {
                    DisposableEffect(current.uri) {
                        onDispose {
                            runCatching {
                                videoViewRef?.stopPlayback()
                            }
                            videoViewRef = null
                            mediaPlayerRef = null
                        }
                    }
                    AndroidView(
                        factory = { ctx ->
                            VideoView(ctx).apply {
                                layoutParams = ViewGroup.LayoutParams(
                                    ViewGroup.LayoutParams.MATCH_PARENT,
                                    ViewGroup.LayoutParams.MATCH_PARENT
                                )
                                setOnPreparedListener { mp ->
                                    mediaPlayerRef = mp
                                    durationMs = mp.duration.coerceAtLeast(0)
                                    resolutionLabel = "${mp.videoWidth}x${mp.videoHeight}"
                                    errorMsg = null
                                    val vol = if (isMuted) 0f else 1f
                                    runCatching { mp.setVolume(vol, vol) }
                                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && speed != 1.0f) {
                                        runCatching {
                                            mp.playbackParams = (mp.playbackParams ?: PlaybackParams()).setSpeed(speed)
                                        }
                                    }
                                    start()
                                    isPlaying = true
                                }
                                setOnCompletionListener {
                                    isPlaying = false
                                }
                                setOnErrorListener { _, what, extra ->
                                    errorMsg = "Video codec/playback error ($what/$extra). Try MP4 (H.264)."
                                    isPlaying = false
                                    true
                                }
                                setVideoURI(current.uri)
                                requestFocus()
                                videoViewRef = this
                            }
                        },
                        modifier = Modifier.fillMaxSize()
                    )
                }

                // Tap surface to Play/Pause (clean native player, ZERO watermarks!)
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clickable(
                            indication = null,
                            interactionSource = remember { MutableInteractionSource() }
                        ) { togglePlayPause() }
                )

                // Tiny brand pill in top-left during non-fullscreen
                if (!isFullscreen) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color(0xAA0F172A),
                        modifier = Modifier.align(Alignment.TopStart).padding(10.dp)
                    ) {
                        Text(
                            "LOCAL • NO WATERMARK",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = EmeraldNeon,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }

                if (errorMsg != null) {
                    Box(
                        modifier = Modifier.fillMaxSize().background(Color(0xE60B1020)).padding(16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Filled.ErrorOutline, null, tint = RoseAlert, modifier = Modifier.size(34.dp))
                            Text(errorMsg.orEmpty(), color = Color.White, fontSize = 12.sp)
                            Button(onClick = {
                                videoPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly)
                                )
                            }) {
                                Text("Choose Another Video")
                            }
                        }
                    }
                }
            }

            // Sleek Native Controls Strip
            Surface(color = Color(0xFF0A0F1F), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                        Text(
                            YouTubeUtils.formatTimestamp(currentMs / 1000),
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Slider(
                            value = if (durationMs > 0) currentMs.toFloat().coerceIn(0f, durationMs.toFloat()) else 0f,
                            onValueChange = { seekToMs(it.toInt()) },
                            valueRange = 0f..(durationMs.coerceAtLeast(1).toFloat()),
                            enabled = durationMs > 0,
                            colors = SliderDefaults.colors(
                                thumbColor = SaffronGold,
                                activeTrackColor = ElectricCyan,
                                inactiveTrackColor = Color.White.copy(alpha = 0.25f)
                            ),
                            modifier = Modifier.weight(1f).padding(horizontal = 8.dp).height(26.dp)
                        )
                        Text(
                            if (durationMs > 0) YouTubeUtils.formatTimestamp(durationMs / 1000) else "--:--",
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
                            IconButton(onClick = ::togglePlayPause, modifier = Modifier.testTag("gallery_play_pause_btn")) {
                                Icon(
                                    if (isPlaying) Icons.Filled.PauseCircle else Icons.Filled.PlayCircle,
                                    contentDescription = "Play/Pause",
                                    tint = SaffronGold,
                                    modifier = Modifier.size(30.dp)
                                )
                            }
                            IconButton(onClick = { seekToMs(currentMs - 10_000) }) {
                                Icon(Icons.Filled.Replay10, contentDescription = "Back 10s", tint = Color.White)
                            }
                            IconButton(onClick = { seekToMs(currentMs + 10_000) }) {
                                Icon(Icons.Filled.Forward10, contentDescription = "Forward 10s", tint = Color.White)
                            }
                            IconButton(onClick = { applyMute(!isMuted) }) {
                                Icon(
                                    if (isMuted) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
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
                                    .clickable { showSpeedRow = !showSpeedRow }
                                    .testTag("gallery_speed_btn")
                            ) {
                                Text(
                                    "${speed}x",
                                    color = Color.White,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                            IconButton(onClick = { isFullscreen = !isFullscreen }) {
                                Icon(
                                    if (isFullscreen) Icons.Filled.FullscreenExit else Icons.Filled.Fullscreen,
                                    contentDescription = "Fullscreen",
                                    tint = Color.White
                                )
                            }
                        }
                    }
                    AnimatedVisibility(visible = showSpeedRow) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState())
                                .padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            TRIAL_SPEED_OPTIONS.forEach { sp ->
                                val selected = speed == sp
                                FilterChip(
                                    selected = selected,
                                    onClick = { applySpeed(sp); showSpeedRow = false },
                                    label = {
                                        Text(
                                            if (sp == sp.toInt().toFloat()) "${sp.toInt()}x" else "${sp}x",
                                            fontSize = 11.sp,
                                            fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Medium
                                        )
                                    },
                                    modifier = Modifier.heightIn(min = 36.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Scrollable controls, Picker button & Trial Playlist (hidden in fullscreen)
        if (!isFullscreen) {
            LazyColumn(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = Color.Transparent,
                        border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Brush.linearGradient(listOf(Color(0xFF1E3A8A), Color(0xFF0E7490), Color(0xFF4C1D95))))
                                .padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Icon(Icons.Filled.VideoFile, null, tint = SaffronGold, modifier = Modifier.size(30.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        "Pick Video from Gallery",
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 16.sp,
                                        color = Color.White
                                    )
                                    Text(
                                        "Admin Trial Mode • Zero watermark • Zero ads • Up to 4x speed",
                                        fontSize = 11.sp,
                                        color = Color.White.copy(alpha = 0.88f)
                                    )
                                }
                            }
                            Button(
                                onClick = {
                                    videoPickerLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly)
                                    )
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = SaffronGold, contentColor = Color(0xFF1F1200)),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("pick_gallery_video_btn")
                            ) {
                                Icon(Icons.Filled.AddCircle, null, Modifier.size(20.dp))
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    if (activeVideo == null) "Select Gallery Video" else "Select Another Video",
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }
                    }
                }

                if (current != null) {
                    item {
                        GlassCard(cornerRadius = 18.dp, borderColor = EmeraldNeon.copy(alpha = 0.45f)) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text("Now Playing (Trial)", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = EmeraldNeon)
                                Text(
                                    current.title,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 14.sp,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    buildString {
                                        append(current.sizeLabel)
                                        if (resolutionLabel.isNotBlank()) append(" • $resolutionLabel")
                                        if (durationMs > 0) append(" • ${YouTubeUtils.formatTimestamp(durationMs / 1000)}")
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ext.subtleText
                                )
                            }
                        }
                    }
                }

                if (trialVideos.isNotEmpty()) {
                    item {
                        Text(
                            "Trial Queue (${trialVideos.size})",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                    items(trialVideos, key = { it.uri.toString() }) { item ->
                        val isSelected = activeVideo?.uri == item.uri
                        GlassCard(
                            cornerRadius = 14.dp,
                            borderColor = if (isSelected) SaffronGold else ext.glassBorder,
                            modifier = Modifier.fillMaxWidth().clickable {
                                activeVideo = item
                                errorMsg = null
                                currentMs = 0
                                durationMs = 0
                                resolutionLabel = ""
                                isPlaying = true
                            }
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    if (isSelected) Icons.Filled.PlayCircle else Icons.Filled.Movie,
                                    contentDescription = null,
                                    tint = if (isSelected) SaffronGold else ElectricCyan,
                                    modifier = Modifier.size(28.dp)
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        item.title,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        "${item.sizeLabel} • ${item.mimeType}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = ext.subtleText
                                    )
                                }
                                IconButton(
                                    onClick = {
                                        trialVideos.remove(item)
                                        if (activeVideo?.uri == item.uri) {
                                            activeVideo = trialVideos.firstOrNull()
                                        }
                                    }
                                ) {
                                    Icon(Icons.Filled.DeleteOutline, contentDescription = "Remove", tint = RoseAlert)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
