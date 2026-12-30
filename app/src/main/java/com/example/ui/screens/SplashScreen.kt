package com.example.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.cos
import kotlin.math.sin

private data class SparkSeed(
    val xFrac: Float,
    val baseY: Float,
    val speed: Float,
    val radiusDp: Float,
    val isGold: Boolean,
    val phase: Float,
)

@Composable
fun SplashScreen(
    isReturningUser: Boolean = false,
    onFinished: () -> Unit,
) {
    val progress = remember { Animatable(0f) }
    val emblemScale = remember { Animatable(0.22f) }
    val emblemTiltY = remember { Animatable(72f) }
    val emblemAlpha = remember { Animatable(0f) }
    val haloExpand = remember { Animatable(0.55f) }
    val titleAlpha = remember { Animatable(0f) }
    val titleOffset = remember { Animatable(42f) }
    val badgeAlpha = remember { Animatable(0f) }
    val exitZoom = remember { Animatable(1f) }
    val exitAlpha = remember { Animatable(1f) }

    val statusText by remember {
        derivedStateOf {
            when {
                progress.value < 0.34f -> "Loading Royal Rajasthan Engine..."
                progress.value < 0.72f -> "Syncing 50 Facts, Red-Pen AI & Lectures..."
                else -> "पधारो म्हारे देस • Ready!"
            }
        }
    }

    val sparks = remember {
        listOf(
            SparkSeed(0.10f, 0.84f, 0.28f, 3.0f, true, 0.0f),
            SparkSeed(0.19f, 0.62f, 0.22f, 2.2f, false, 0.4f),
            SparkSeed(0.28f, 0.90f, 0.35f, 3.6f, true, 0.2f),
            SparkSeed(0.39f, 0.74f, 0.19f, 2.0f, true, 0.7f),
            SparkSeed(0.52f, 0.88f, 0.30f, 2.8f, false, 0.5f),
            SparkSeed(0.64f, 0.68f, 0.25f, 3.4f, true, 0.1f),
            SparkSeed(0.75f, 0.86f, 0.33f, 2.4f, true, 0.8f),
            SparkSeed(0.84f, 0.58f, 0.21f, 3.2f, false, 0.3f),
            SparkSeed(0.91f, 0.80f, 0.27f, 2.6f, true, 0.6f),
            SparkSeed(0.14f, 0.36f, 0.18f, 2.5f, true, 0.9f),
            SparkSeed(0.86f, 0.30f, 0.20f, 2.8f, false, 0.15f),
            SparkSeed(0.48f, 0.22f, 0.16f, 2.2f, true, 0.55f),
        )
    }

    val infiniteTransition = rememberInfiniteTransition(label = "royalSplash")
    val outerMandala by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(16000, easing = LinearEasing), RepeatMode.Restart),
        label = "outerMandala"
    )
    val innerMandala by infiniteTransition.animateFloat(
        initialValue = 360f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(tween(11000, easing = LinearEasing), RepeatMode.Restart),
        label = "innerMandala"
    )
    val breathe by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1800, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "breathe"
    )
    val sparkClock by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(3800, easing = LinearEasing), RepeatMode.Restart),
        label = "sparkClock"
    )
    val sweepX by infiniteTransition.animateFloat(
        initialValue = -260f,
        targetValue = 440f,
        animationSpec = infiniteRepeatable(tween(1650, easing = FastOutSlowInEasing), RepeatMode.Restart),
        label = "sweep"
    )
    val bgZoom by infiniteTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.12f,
        animationSpec = infiniteRepeatable(tween(4200, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "bgZoom"
    )

    LaunchedEffect(Unit) {
        launch { emblemAlpha.animateTo(1f, tween(340)) }
        launch {
            emblemScale.animateTo(
                1f,
                spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow)
            )
        }
        launch {
            emblemTiltY.animateTo(
                0f,
                spring(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessVeryLow)
            )
        }
        launch {
            haloExpand.animateTo(
                1f,
                tween(850, easing = FastOutSlowInEasing)
            )
        }
        launch {
            delay(220)
            titleAlpha.animateTo(1f, tween(620))
        }
        launch {
            delay(220)
            titleOffset.animateTo(0f, tween(620, easing = FastOutSlowInEasing))
        }
        launch {
            delay(420)
            badgeAlpha.animateTo(1f, tween(520))
        }
    }

    LaunchedEffect(Unit) {
        val totalMs = if (isReturningUser) 1150 else 2350
        progress.animateTo(1f, tween(totalMs, easing = FastOutSlowInEasing))
        delay(if (isReturningUser) 90 else 160)
        launch { exitZoom.animateTo(1.14f, tween(260, easing = FastOutSlowInEasing)) }
        exitAlpha.animateTo(0f, tween(220))
        onFinished()
    }

    val density = LocalDensity.current.density

    Box(
        modifier = Modifier
            .fillMaxSize()
            .scale(exitZoom.value)
            .alpha(exitAlpha.value)
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF140519), Color(0xFF3E0A21), Color(0xFF140519))
                )
            )
    ) {
        // Instant-rendering Jaipur Hawa Mahal backdrop with gentle Ken Burns zoom
        Image(
            painter = painterResource(R.drawable.img_raj_hero_jaipur),
            contentDescription = "SUPER RAS RAJASTHAN Backdrop",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .scale(bgZoom)
                .alpha(0.30f)
        )

        // Rich twilight vignette wash
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            Color(0x55F59E0B),
                            Color(0xBB3B0A1F),
                            Color(0xF0140519),
                        )
                    )
                )
        )

        // Rising twinkling golden spark particles
        Canvas(modifier = Modifier.fillMaxSize()) {
            sparks.forEach { s ->
                val cycle = (sparkClock + s.phase) % 1f
                val y = size.height * (s.baseY - cycle * s.speed * 1.4f)
                val x = size.width * s.xFrac + sin(cycle * Math.PI * 2.0).toFloat() * 14f
                val twinkle = sin(cycle * Math.PI).toFloat().coerceIn(0f, 1f)
                val c = if (s.isGold) WarmGold else ElectricCyan
                drawCircle(
                    color = c.copy(alpha = 0.65f * twinkle),
                    radius = s.radiusDp.dp.toPx() * (0.7f + 0.5f * twinkle),
                    center = Offset(x, y)
                )
                drawCircle(
                    color = Color.White.copy(alpha = 0.55f * twinkle),
                    radius = (s.radiusDp * 0.42f).dp.toPx(),
                    center = Offset(x, y)
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 28.dp, vertical = 40.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "॥ जय जय राजस्थान ॥",
                fontFamily = DevanagariFontFamily,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.2.sp,
                color = WarmGold.copy(alpha = titleAlpha.value)
            )

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.size(260.dp)
                ) {
                    // Radial breathing royal aura behind crest
                    Box(
                        modifier = Modifier
                            .size((210f + breathe * 34f).dp)
                            .scale(haloExpand.value)
                            .clip(CircleShape)
                            .background(
                                Brush.radialGradient(
                                    colors = listOf(
                                        WarmGold.copy(alpha = 0.38f + breathe * 0.14f),
                                        Color(0xFFEC4899).copy(alpha = 0.16f),
                                        Color.Transparent
                                    )
                                )
                            )
                    )

                    // Outer clockwise 24-jewel filigree mandala ring
                    Canvas(
                        modifier = Modifier
                            .size(248.dp)
                            .scale(haloExpand.value)
                            .rotate(outerMandala)
                    ) {
                        val r = size.minDimension / 2f - 6.dp.toPx()
                        drawCircle(
                            brush = Brush.sweepGradient(
                                listOf(WarmGold, Color.Transparent, SaffronGold, ElectricCyan, Color.Transparent, WarmGold)
                            ),
                            radius = r,
                            style = Stroke(
                                width = 1.8.dp.toPx(),
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(18f, 10f), 0f)
                            )
                        )
                        for (i in 0 until 24) {
                            val angle = Math.toRadians((i * 15).toDouble())
                            val px = center.x + ((r + 2.dp.toPx()) * cos(angle)).toFloat()
                            val py = center.y + ((r + 2.dp.toPx()) * sin(angle)).toFloat()
                            val isMajor = i % 3 == 0
                            drawCircle(
                                color = when {
                                    i % 6 == 0 -> WarmGold
                                    i % 2 == 0 -> SaffronGold.copy(alpha = 0.85f)
                                    else -> ElectricCyan.copy(alpha = 0.7f)
                                },
                                radius = (if (isMajor) 3.4f else 1.8f).dp.toPx(),
                                center = Offset(px, py)
                            )
                        }
                    }

                    // Inner counter-clockwise royal sunburst ring
                    Canvas(
                        modifier = Modifier
                            .size(204.dp)
                            .scale(haloExpand.value)
                            .rotate(innerMandala)
                    ) {
                        val r = size.minDimension / 2f - 4.dp.toPx()
                        drawCircle(
                            color = WarmGold.copy(alpha = 0.42f),
                            radius = r,
                            style = Stroke(width = 1.2.dp.toPx())
                        )
                        for (i in 0 until 12) {
                            val angle = Math.toRadians((i * 30).toDouble())
                            val inner = r - 7.dp.toPx()
                            val outer = r + 3.dp.toPx()
                            val start = Offset(
                                center.x + (inner * cos(angle)).toFloat(),
                                center.y + (inner * sin(angle)).toFloat()
                            )
                            val end = Offset(
                                center.x + (outer * cos(angle)).toFloat(),
                                center.y + (outer * sin(angle)).toFloat()
                            )
                            drawLine(
                                color = if (i % 2 == 0) WarmGold else ElectricCyan,
                                start = start,
                                end = end,
                                strokeWidth = 2.dp.toPx()
                            )
                        }
                    }

                    // Main 3D-entering Royal Crest Emblem with double metallic sheen
                    Box(
                        modifier = Modifier
                            .size(156.dp)
                            .graphicsLayer {
                                alpha = emblemAlpha.value
                                val floatScale = 1f + breathe * 0.032f
                                scaleX = emblemScale.value * floatScale
                                scaleY = emblemScale.value * floatScale
                                rotationY = emblemTiltY.value
                                translationY = -breathe * 6f
                                cameraDistance = 12f * density
                            }
                            .clip(CircleShape)
                            .border(
                                width = 3.5.dp,
                                brush = Brush.linearGradient(
                                    listOf(WarmGold, Color.White, SaffronGold, Color(0xFFEC4899), WarmGold)
                                ),
                                shape = CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(R.drawable.ic_super_ras_logo_v2),
                            contentDescription = "SUPER RAS RAJASTHAN Royal Crest",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        // Primary broad diagonal metallic gleam
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.linearGradient(
                                        colors = listOf(
                                            Color.Transparent,
                                            WarmGold.copy(alpha = 0.42f),
                                            Color.White.copy(alpha = 0.35f),
                                            Color.Transparent
                                        ),
                                        start = Offset(sweepX, 0f),
                                        end = Offset(sweepX + 95f, 190f)
                                    )
                                )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                Text(
                    text = "SUPER RAS RAJASTHAN",
                    style = TextStyle(
                        brush = Brush.horizontalGradient(
                            listOf(WarmGold, Color.White, SaffronGold, Color(0xFFFDE68A))
                        ),
                        fontSize = 27.sp,
                        letterSpacing = (2.6f - titleAlpha.value * 1.1f).sp,
                        fontWeight = FontWeight.ExtraBold
                    ),
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .offset(y = titleOffset.value.dp)
                        .alpha(titleAlpha.value)
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "RPSC RAS • Sainik • RMS • RIMC • JNV • Class 8–12",
                    style = MaterialTheme.typography.bodyMedium,
                    color = WarmGold,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.alpha(badgeAlpha.value)
                )

                Spacer(modifier = Modifier.height(12.dp))

                Box(
                    modifier = Modifier
                        .width((215 * titleAlpha.value).dp)
                        .height(3.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    Color.Transparent,
                                    SaffronGold,
                                    WarmGold,
                                    Color(0xFFEC4899),
                                    Color.Transparent
                                )
                            )
                        )
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxWidth(0.82f)
                        .height(12.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    val barW = maxWidth
                    // Track
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(7.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.16f))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth(progress.value.coerceIn(0.02f, 1f))
                                .clip(CircleShape)
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(Color(0xFFEC4899), SaffronGold, WarmGold)
                                    )
                                )
                        )
                    }
                    // Glowing leading orb
                    Box(
                        modifier = Modifier
                            .offset(x = (barW - 12.dp) * progress.value.coerceIn(0f, 1f))
                            .size(12.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.radialGradient(listOf(Color.White, WarmGold, Color.Transparent))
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
                        fontFamily = DevanagariFontFamily,
                        fontSize = 13.sp,
                        color = WarmGold,
                        fontWeight = FontWeight.SemiBold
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
