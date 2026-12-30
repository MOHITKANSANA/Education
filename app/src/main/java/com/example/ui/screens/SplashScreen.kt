package com.example.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.ui.theme.*
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(onFinished: () -> Unit) {
    val progress = remember { Animatable(0f) }
    val emblemScale = remember { Animatable(0.45f) }
    val emblemRotation = remember { Animatable(-18f) }
    val titleAlpha = remember { Animatable(0f) }
    val titleOffset = remember { Animatable(32f) }
    val exitZoom = remember { Animatable(1f) }
    val exitAlpha = remember { Animatable(1f) }

    val statusText by remember {
        derivedStateOf {
            when {
                progress.value < 0.36f -> "Loading Smart Engine..."
                progress.value < 0.78f -> "Syncing Notes & Speed Player..."
                else -> "Ready!"
            }
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "splashParticles")
    val drift by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(4200, easing = LinearEasing), RepeatMode.Reverse),
        label = "drift"
    )
    val sweepX by infiniteTransition.animateFloat(
        initialValue = -220f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(1900, easing = FastOutSlowInEasing), RepeatMode.Restart),
        label = "sweep"
    )

    LaunchedEffect(Unit) {
        emblemScale.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow))
        emblemRotation.animateTo(0f, spring(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessVeryLow))
    }

    LaunchedEffect(Unit) {
        delay(220)
        titleAlpha.animateTo(1f, tween(650))
    }

    LaunchedEffect(Unit) {
        delay(220)
        titleOffset.animateTo(0f, tween(650, easing = FastOutSlowInEasing))
    }

    LaunchedEffect(Unit) {
        progress.animateTo(1f, tween(2500, easing = FastOutSlowInEasing))
        delay(180)
        exitZoom.animateTo(1.16f, tween(280, easing = FastOutSlowInEasing))
        exitAlpha.animateTo(0f, tween(260))
        onFinished()
    }

    val previewBg = if (LocalInspectionMode.current) painterResource(R.drawable.img_splash_bg) else null
    val previewCrest = if (LocalInspectionMode.current) painterResource(R.drawable.ic_superedu_crest) else null

    Box(
        modifier = Modifier
            .fillMaxSize()
            .scale(exitZoom.value)
            .alpha(exitAlpha.value)
            .background(
                Brush.verticalGradient(listOf(Color(0xFF070B19), DeepIndigo, Color(0xFF0B1120)))
            )
    ) {
        // Atmospheric Rajasthan Aravalli & glowing arch artwork
        AsyncImage(
            model = R.drawable.img_splash_bg,
            contentDescription = "SuperEdu Splash Backdrop",
            placeholder = previewBg,
            error = previewBg,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize().alpha(0.75f)
        )

        // Drifting luminous particles
        Canvas(modifier = Modifier.fillMaxSize()) {
            val pts = listOf(
                0.15f to 0.22f, 0.82f to 0.18f, 0.28f to 0.44f, 0.74f to 0.39f,
                0.12f to 0.65f, 0.88f to 0.61f, 0.50f to 0.14f, 0.62f to 0.53f
            )
            pts.forEachIndexed { idx, (xf, yf) ->
                val dy = if (idx % 2 == 0) drift * 28f else -drift * 24f
                val color = if (idx % 3 == 0) SaffronGold else ElectricCyan
                drawCircle(
                    color = color.copy(alpha = 0.42f),
                    radius = (3 + (idx % 3) * 2).dp.toPx(),
                    center = Offset(size.width * xf, size.height * yf + dy)
                )
            }
        }

        // Center Crest & Typography
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 28.dp, vertical = 40.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Spacer(modifier = Modifier.height(24.dp))

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.size(186.dp)) {
                    Box(
                        modifier = Modifier
                            .size((154f + drift * 24f).dp)
                            .alpha(0.45f - drift * 0.2f)
                            .clip(CircleShape)
                            .border(
                                width = 1.5.dp,
                                brush = Brush.linearGradient(listOf(ElectricCyan, Color.Transparent, SaffronGold)),
                                shape = CircleShape
                            )
                    )
                    Box(
                        modifier = Modifier
                            .size((138f + (1f - drift) * 14f).dp)
                            .alpha(0.55f)
                            .clip(CircleShape)
                            .border(
                                width = 1.dp,
                                color = WarmGold.copy(alpha = 0.55f),
                                shape = CircleShape
                            )
                    )
                    Box(
                        modifier = Modifier
                            .size(134.dp)
                            .scale(emblemScale.value)
                            .rotate(emblemRotation.value)
                            .clip(RoundedCornerShape(32.dp))
                            .border(
                                width = 2.dp,
                                brush = Brush.linearGradient(listOf(SaffronGold, ElectricCyan, RoyalBlueLight)),
                                shape = RoundedCornerShape(32.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        AsyncImage(
                            model = R.drawable.ic_superedu_crest,
                            contentDescription = "SuperEdu PRO MAX Emblem",
                            placeholder = previewCrest,
                            error = previewCrest,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        // Golden light sweep beam across emblem
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.linearGradient(
                                        colors = listOf(Color.Transparent, WarmGold.copy(alpha = 0.35f), Color.Transparent),
                                        start = Offset(sweepX, 0f),
                                        end = Offset(sweepX + 90f, 180f)
                                    )
                                )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(22.dp))

                Text(
                    text = "SuperEdu PRO MAX",
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontSize = 31.sp,
                        letterSpacing = (1.5f - titleAlpha.value * 0.8f).sp
                    ),
                    color = Color.White,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .offset(y = titleOffset.value.dp)
                        .alpha(titleAlpha.value)
                )

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "RPSC RAS • Sainik • RMS • RIMC • JNV • Class 8–12",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFFCBD5E1),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.alpha(titleAlpha.value)
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Glowing cyan underline
                Box(
                    modifier = Modifier
                        .width((180 * titleAlpha.value).dp)
                        .height(3.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.horizontalGradient(listOf(Color.Transparent, ElectricCyan, SaffronGold, Color.Transparent))
                        )
                )
            }

            // Bottom pill progress bar
            Column(
                modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.78f)
                        .height(8.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.14f))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(progress.value)
                            .clip(CircleShape)
                            .background(
                                Brush.horizontalGradient(listOf(RoyalBlue, ElectricCyan, SaffronGold))
                            )
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = statusText,
                        style = MaterialTheme.typography.labelLarge,
                        color = WarmGold
                    )
                    Text(
                        text = "${(progress.value * 100).toInt()}%",
                        style = MaterialTheme.typography.labelLarge,
                        color = ElectricCyan,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
        }
    }
}
