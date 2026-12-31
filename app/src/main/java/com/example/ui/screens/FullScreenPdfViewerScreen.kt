package com.example.ui.screens

import android.annotation.SuppressLint
import android.content.Intent
import android.net.Uri
import android.view.View
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.BorderColor
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.ui.components.InkDrawingCanvas
import com.example.ui.components.InkOverlayToolbar
import com.example.ui.components.InkStroke
import com.example.util.GoogleDriveUtils

/**
 * Player 3: Dedicated Full-Screen Watermark-Free PDF Viewer with Interactive Highlighter Pen!
 * - Zero video box, zero pop-out Google Drive watermark chrome
 * - Supports Scroll/Zoom mode OR Highlight/Draw mode directly on top of the PDF page
 */
@SuppressLint("SetJavaScriptEnabled")
@Composable
fun FullScreenPdfViewerScreen(
    title: String,
    pdfUrl: String,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val embedUrl = remember(pdfUrl) { GoogleDriveUtils.toEmbedPdfUrl(pdfUrl) }
    var isLoading by remember { mutableStateOf(true) }
    var highlightMode by remember { mutableStateOf(false) }
    var isHighlighter by remember { mutableStateOf(true) }
    val palette = remember {
        listOf(
            Color(0xFFFDE047) to "Yellow",
            Color(0xFF4ADE80) to "Green",
            Color(0xFFF472B6) to "Pink",
            Color(0xFF38BDF8) to "Blue",
            Color(0xFFEF4444) to "Red Pen"
        )
    }
    var activeColor by remember { mutableStateOf(Color(0xFFFDE047)) }
    val strokes = remember { mutableStateListOf<InkStroke>() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0B1020))
            .windowInsetsPadding(WindowInsets.systemBars)
    ) {
        // Slim clean top header
        Surface(
            color = Color(0xFF11172D),
            tonalElevation = 4.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("pdf_back_btn")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                }
                Icon(
                    Icons.Default.PictureAsPdf,
                    contentDescription = null,
                    tint = Color(0xFFFB7185),
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.width(8.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title.ifBlank { "PDF Document" },
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (highlightMode) "Highlighter Active • Draw on page" else "Clean Full-Page PDF • Zero Watermark",
                        color = if (highlightMode) Color(0xFFFDE047) else Color(0xFF94A3B8),
                        fontSize = 10.sp,
                        maxLines = 1
                    )
                }
                // Highlight vs Scroll toggle
                IconButton(
                    onClick = { highlightMode = !highlightMode },
                    modifier = Modifier
                        .testTag("pdf_highlight_toggle")
                        .border(
                            width = 1.dp,
                            color = if (highlightMode) Color(0xFFFDE047) else Color.White.copy(alpha = 0.2f),
                            shape = RoundedCornerShape(12.dp)
                        )
                ) {
                    Icon(
                        if (highlightMode) Icons.Default.TouchApp else Icons.Default.BorderColor,
                        contentDescription = if (highlightMode) "Switch to Scroll" else "Highlight PDF",
                        tint = if (highlightMode) Color(0xFFFDE047) else Color.White
                    )
                }
                IconButton(
                    onClick = {
                        val openUrl = GoogleDriveUtils.toCleanOpenUrl(pdfUrl) ?: pdfUrl
                        runCatching {
                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(openUrl)))
                        }
                    }
                ) {
                    Icon(Icons.Default.OpenInNew, contentDescription = "Open externally", tint = Color(0xFF94A3B8))
                }
            }
        }

        // Highlighter toolbar when active
        AnimatedVisibility(visible = highlightMode) {
            InkOverlayToolbar(
                activeColor = activeColor,
                isHighlighter = isHighlighter,
                colors = palette,
                strokeWidth = if (isHighlighter) 28f else 7f,
                canUndo = strokes.isNotEmpty(),
                onColorChange = { activeColor = it },
                onToggleHighlighter = { isHighlighter = it },
                onStrokeWidthChange = {},
                onUndo = { if (strokes.isNotEmpty()) strokes.removeAt(strokes.lastIndex) },
                onClear = { strokes.clear() },
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
            )
        }

        // Fullscreen PDF + Interactive Highlighter Overlay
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
                                override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
                                    // Keep student inside the watermark-free reader!
                                    val u = request?.url?.toString().orEmpty()
                                    if (u.contains("drive.google.com/file") && u.contains("/view")) return true
                                    return false
                                }

                                override fun onPageFinished(view: WebView?, url: String?) {
                                    isLoading = false
                                    // Hide Google Drive pop-out button / header chrome / watermark overlay
                                    view?.evaluateJavascript(
                                        """
                                        (function() {
                                            var style = document.createElement('style');
                                            style.innerHTML = '.ndfHFb-c4YZDc-Wrql6b, .ndfHFb-c4YZDc-to915-LgbsSe, [aria-label*="Pop-out"], [aria-label*="Open in new"], [data-tooltip*="Pop-out"], .drive-viewer-toolstrip, .ndfHFb-c4YZDc-q77w5e { display: none !important; opacity: 0 !important; pointer-events: none !important; } body { background: #ffffff !important; }';
                                            document.head && document.head.appendChild(style);
                                            setInterval(function() {
                                                var btns = document.querySelectorAll('.ndfHFb-c4YZDc-Wrql6b, [aria-label*="Pop-out"], [aria-label*="Open in new"]');
                                                for (var i = 0; i < btns.length; i++) { btns[i].style.display = 'none'; }
                                            }, 700);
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
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        text = "Invalid or missing PDF link.",
                        color = Color(0xFF94A3B8),
                        fontSize = 14.sp
                    )
                }
            }

            // Interactive Highlighter/Pen layer right over the PDF
            InkDrawingCanvas(
                strokes = strokes,
                activeColor = activeColor,
                strokeWidth = if (isHighlighter) 30f else 6f,
                alpha = if (isHighlighter) 0.36f else 0.95f,
                enabled = highlightMode,
                showNotebookLines = false,
                modifier = Modifier.fillMaxSize()
            )

            // Floating mini badge when scrolling with existing highlights
            if (!highlightMode && strokes.isNotEmpty()) {
                AssistChip(
                    onClick = { highlightMode = true },
                    label = { Text("${strokes.size} highlights", color = Color(0xFFFDE047), fontSize = 11.sp) },
                    leadingIcon = { Icon(Icons.Default.BorderColor, null, tint = Color(0xFFFDE047), modifier = Modifier.size(14.dp)) },
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(16.dp)
                )
            }

            if (isLoading && embedUrl != null) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0x880B1020)),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(color = Color(0xFF38BDF8))
                        Spacer(Modifier.height(10.dp))
                        Text("Loading clean PDF...", color = Color.White, fontSize = 13.sp)
                    }
                }
            }
        }
    }
}
