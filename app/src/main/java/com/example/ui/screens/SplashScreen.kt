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
import androidx.compose.ui.graphics.drawscope.Stroke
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
    val emblemScale = remember { Animatable(0.35f) }
    val emblemRotation = remember { Animatable(-24f) }
    val titleAlpha = remember { Animatable(0f) }
    val titleOffset = remember { Animatable(36f) }
    val exitZoom = remember { Animatable(1f) }
    val exitAlpha = remember { Animatable(1f) }

    val statusText by remember {
        derivedStateOf {
            when {
                progress.value < 0.35f -> "Loading Royal Rajasthan Engine..."
                progress.value < 0.72f -> "Syncing 50 Facts, Red-Pen AI & Lectures..."
                else -> "पधारो म्हारे देस • Ready!"
            }
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "royalSplash")
    val drift by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(4200, easing = LinearEasing), RepeatMode.Reverse),
        label = "drift"
    )
    val mandalaAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(18000, easing = LinearEasing), RepeatMode.Restart),
        label = "mandala"
    )
    val sweepX by infiniteTransition.animateFloat(
        initialValue = -220f,
        targetValue = 380f,
        animationSpec = infiniteRepeatable(tween(1800, easing = FastOutSlowInEasing), RepeatMode.Restart),
        label = "sweep"
    )

    LaunchedEffect(Unit) {
        emblemScale.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow))
        emblemRotation.animateTo(0f, spring(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessVeryLow))
    }

    LaunchedEffect(Unit) {
        delay(180)
        titleAlpha.animateTo(1f, tween(650))
    }

    LaunchedEffect(Unit) {
        delay(180)
        titleOffset.animateTo(0f, tween(650, easing = FastOutSlowInEasing))
    }

    LaunchedEffect(Unit) {
        progress.animateTo(1f, tween(2500, easing = FastOutSlowInEasing))
        delay(180)
        exitZoom.animateTo(1.14f, tween(260, easing = FastOutSlowInEasing))
        exitAlpha.animateTo(0f, tween(240))
        onFinished()
    }

    val previewBg = if (LocalInspectionMode.current) painterResource(R.drawable.img_raj_hero_jaipur) else null
    val previewCrest = if (LocalInspectionMode.current) painterResource(R.drawable.ic_super_ras_crest) else null

    Box(
        modifier = Modifier
            .fillMaxSize()
            .scale(exitZoom.value)
            .alpha(exitAlpha.value)
            .background(
                Brush.verticalGradient(listOf(Color(0xFF1A0918), Color(0xFF450A1F), Color(0xFF1A0918)))
            )
    ) {
        // Brand-new AI-generated Jaipur Hawa Mahal twilight backdrop
        AsyncImage(
            model = R.drawable.img_raj_hero_jaipur,
            contentDescription = "SUPER RAS RAJASTHAN Backdrop",
            placeholder = previewBg,
            error = previewBg,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize().alpha(0.32f)
        )

        // Royal gradient wash + drifting gold dust
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xCC1A0918), Color(0x993B0A1F), Color(0xEE1A0918))
                    )
                )
        )

        Canvas(modifier = Modifier.fillMaxSize()) {
            val pts = listOf(
                0.14f to 0.22f, 0.84f to 0.18f, 0.26f to 0.44f, 0.76f to 0.39f,
                0.12f to 0.65f, 0.88f to 0.61f, 0.50f to 0.13f, 0.62f to 0.53f
            )
            pts.forEachIndexed { idx, (xf, yf) ->
                val dy = if (idx % 2 == 0) drift * 28f else -drift * 24f
                val color = if (idx % 2 == 0) WarmGold else SaffronGold
                drawCircle(
                    color = color.copy(alpha = 0.48f),
                    radius = (3 + (idx % 3) * 2).dp.toPx(),
                    center = Offset(size.width * xf, size.height * yf + dy)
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
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = WarmGold.copy(alpha = titleAlpha.value)
            )

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.size(220.dp)) {
                    // Rotating Golden Mandala Ring
                    Canvas(modifier = Modifier.size(214.dp).rotate(mandalaAngle)) {
                        val r = size.minDimension / 2f - 4.dp.toPx()
                        drawCircle(
                            color = WarmGold.copy(alpha = 0.35f),
                            radius = r,
                            style = Stroke(width = 1.5.dp.toPx())
                        )
                        for (i in 0 until 12) {
                            val angle = Math.toRadians((i * 30).toDouble())
                            val px = center.x + (r * kotlin.math.cos(angle)).toFloat()
                            val py = center.y + (r * kotlin.math.sin(angle)).toFloat()
                            drawCircle(color = if (i % 2 == 0) SaffronGold else ElectricCyan, radius = 3.5.dp.toPx(), center = Offset(px, py))
                        }
                    }
                    // Pulsing Outer Halo
                    Box(
                        modifier = Modifier
                            .size((162f + drift * 20f).dp)
                            .alpha(0.45f - drift * 0.2f)
                            .clip(CircleShape)
                            .border(
                                width = 2.dp,
                                brush = Brush.linearGradient(listOf(SaffronGold, Color.Transparent, ElectricCyan)),
                                shape = CircleShape
                            )
                    )
                    // Main Animated Royal Crest
                    Box(
                        modifier = Modifier
                            .size(146.dp)
                            .scale(emblemScale.value)
                            .rotate(emblemRotation.value)
                            .clip(CircleShape)
                            .border(
                                width = 3.dp,
                                brush = Brush.linearGradient(listOf(WarmGold, SaffronGold, Color(0xFFEC4899))),
                                shape = CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        AsyncImage(
                            model = R.drawable.ic_super_ras_crest,
                            contentDescription = "SUPER RAS RAJASTHAN Royal Crest",
                            placeholder = previewCrest,
                            error = previewCrest,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.linearGradient(
                                        colors = listOf(Color.Transparent, WarmGold.copy(alpha = 0.4f), Color.Transparent),
                                        start = Offset(sweepX, 0f),
                                        end = Offset(sweepX + 90f, 180f)
                                    )
                                )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(22.dp))

                Text(
                    text = "SUPER RAS RAJASTHAN",
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontSize = 27.sp,
                        letterSpacing = (1.8f - titleAlpha.value * 0.6f).sp,
                        fontWeight = FontWeight.ExtraBold
                    ),
                    color = Color.White,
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
                    textAlign = TextAlign.Center,
                    modifier = Modifier.alpha(titleAlpha.value)
                )

                Spacer(modifier = Modifier.height(10.dp))

                Box(
                    modifier = Modifier
                        .width((200 * titleAlpha.value).dp)
                        .height(3.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.horizontalGradient(listOf(Color.Transparent, SaffronGold, WarmGold, Color(0xFFEC4899), Color.Transparent))
                        )
                )
            }

            Column(
                modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.80f)
                        .height(8.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.16f))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(progress.value)
                            .clip(CircleShape)
                            .background(
                                Brush.horizontalGradient(listOf(Color(0xFFEC4899), SaffronGold, WarmGold))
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
