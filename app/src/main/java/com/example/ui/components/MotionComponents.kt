package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.*
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.outlined.LibraryBooks
import androidx.compose.material.icons.filled.LibraryBooks
import androidx.compose.material.icons.outlined.PlayLesson
import androidx.compose.material.icons.filled.PlayLesson
import androidx.compose.material.icons.outlined.Quiz
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.outlined.AccountTree
import androidx.compose.material.icons.filled.AccountTree
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*
import com.example.viewmodel.MainTab
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

fun Modifier.bounceClick(scaleDown: Float = 0.96f, onClick: () -> Unit): Modifier = composed {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) scaleDown else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMediumLow),
        label = "bounceScale"
    )
    this
        .scale(scale)
        .clickable(
            interactionSource = interactionSource,
            indication = null,
            onClick = onClick
        )
}

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 20.dp,
    borderColor: Color = LocalSuperEduColors.current.glassBorder,
    backgroundColor: Color = LocalSuperEduColors.current.glassCardBg,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    val baseModifier = if (onClick != null) {
        modifier.bounceClick(onClick = onClick)
    } else modifier

    Surface(
        modifier = baseModifier,
        shape = shape,
        color = backgroundColor,
        border = BorderStroke(1.dp, borderColor),
        tonalElevation = if (LocalSuperEduColors.current.isDark) 0.dp else 3.dp
    ) {
        Column(content = content)
    }
}

@Composable
fun ShimmerBox(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 14.dp
) {
    val ext = LocalSuperEduColors.current
    val transition = rememberInfiniteTransition(label = "shimmer")
    val shift by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1000f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmerShift"
    )
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(cornerRadius))
            .background(
                Brush.linearGradient(
                    colors = listOf(ext.shimmerBase, ext.shimmerHighlight, ext.shimmerBase),
                    start = Offset(shift - 300f, 0f),
                    end = Offset(shift, 200f)
                )
            )
    )
}

@Composable
fun DailyTargetRing(
    completedMinutes: Int,
    goalMinutes: Int,
    modifier: Modifier = Modifier,
    size: Dp = 54.dp
) {
    val progress = (completedMinutes.toFloat() / goalMinutes.coerceAtLeast(1)).coerceIn(0f, 1f)
    val animatedSweep by animateFloatAsState(
        targetValue = progress * 360f,
        animationSpec = tween(durationMillis = 850, easing = FastOutSlowInEasing),
        label = "ringSweep"
    )
    val trackColor = LocalSuperEduColors.current.glassBorder

    Box(modifier = modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize().padding(3.dp)) {
            val strokeWidth = 6.dp.toPx()
            drawArc(
                color = trackColor,
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
                size = Size(this.size.width, this.size.height)
            )
            drawArc(
                brush = Brush.sweepGradient(listOf(RoyalBlue, ElectricCyan, EmeraldNeon, RoyalBlue)),
                startAngle = -90f,
                sweepAngle = animatedSweep,
                useCenter = false,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
                size = Size(this.size.width, this.size.height)
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "${(progress * 100).toInt()}%",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onBackground
            )
        }
    }
}

private data class ConfettiParticle(
    val xFrac: Float,
    val yStart: Float,
    val vx: Float,
    val vy: Float,
    val radius: Float,
    val color: Color,
    val angle: Float
)

@Composable
fun ConfettiOverlay(
    burstId: Int,
    modifier: Modifier = Modifier
) {
    if (burstId == 0) return

    val colors = remember {
        listOf(SaffronGold, EmeraldNeon, RoyalBlueLight, MagentaPulse, ElectricCyan, AmberFire, Color.White)
    }
    val particles = remember(burstId) {
        val rng = Random(burstId * 1337)
        List(58) {
            val a = rng.nextFloat() * 6.283f
            ConfettiParticle(
                xFrac = 0.5f + (rng.nextFloat() - 0.5f) * 0.25f,
                yStart = 0.35f + (rng.nextFloat() - 0.5f) * 0.1f,
                vx = cos(a) * (160f + rng.nextFloat() * 440f),
                vy = sin(a) * (200f + rng.nextFloat() * 480f) - 260f,
                radius = 5f + rng.nextFloat() * 9f,
                color = colors[it % colors.size],
                angle = rng.nextFloat() * 360f
            )
        }
    }

    val progress = remember(burstId) { Animatable(0f) }
    LaunchedEffect(burstId) {
        progress.snapTo(0f)
        progress.animateTo(1f, animationSpec = tween(durationMillis = 1350, easing = FastOutSlowInEasing))
    }

    if (progress.value < 1f) {
        Canvas(modifier = modifier.fillMaxSize()) {
            val t = progress.value
            val alpha = (1f - t * t).coerceIn(0f, 1f)
            particles.forEach { p ->
                val px = size.width * p.xFrac + p.vx * t
                val py = size.height * p.yStart + p.vy * t + 650f * t * t
                drawCircle(
                    color = p.color.copy(alpha = alpha),
                    radius = p.radius,
                    center = Offset(px, py)
                )
            }
        }
    }
}

@Composable
fun FloatingDoubtFab(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val pulse = rememberInfiniteTransition(label = "doubtPulse")
    val scale by pulse.animateFloat(
        initialValue = 1f,
        targetValue = 1.045f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseScale"
    )
    val glowAlpha by pulse.animateFloat(
        initialValue = 0.35f,
        targetValue = 0.72f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glowAlpha"
    )

    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .scale(scale)
            .clip(RoundedCornerShape(50))
            .background(
                Brush.horizontalGradient(listOf(AmberFire, MagentaPulse))
            )
            .bounceClick(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 9.dp)
            .heightIn(min = 24.dp)
            .testTag("floating_doubt_button"),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(20.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = glowAlpha * 0.45f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.AutoAwesome,
                    contentDescription = "Ask Doubt AI",
                    tint = Color.White,
                    modifier = Modifier.size(13.dp)
                )
            }
            Text(
                text = "Doubt AI",
                fontWeight = FontWeight.ExtraBold,
                fontSize = 12.sp,
                color = Color.White
            )
        }
    }
}

@Composable
fun FloatingPillBottomNav(
    selectedTab: MainTab,
    onSelectTab: (MainTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = LocalSuperEduColors.current
    val items = remember {
        listOf(
            Triple(MainTab.HOME, Icons.Filled.Home, Icons.Outlined.Home),
            Triple(MainTab.BATCHES, Icons.Filled.PlayLesson, Icons.Outlined.PlayLesson),
            Triple(MainTab.TOOLS, Icons.Filled.AccountTree, Icons.Outlined.AccountTree),
            Triple(MainTab.LIBRARY, Icons.Filled.LibraryBooks, Icons.Outlined.LibraryBooks),
            Triple(MainTab.TESTS, Icons.Filled.Quiz, Icons.Outlined.Quiz)
        )
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 8.dp),
        shape = RoundedCornerShape(32.dp),
        color = ext.navBarBg,
        border = BorderStroke(1.dp, ext.glassBorder),
        shadowElevation = 12.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            items.forEach { (tab, filledIcon, outlinedIcon) ->
                val isSelected = selectedTab == tab
                val bgBrush = if (isSelected) {
                    Brush.horizontalGradient(listOf(RoyalBlue, CyberViolet))
                } else {
                    Brush.horizontalGradient(listOf(Color.Transparent, Color.Transparent))
                }
                Row(
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(bgBrush)
                        .clickable { onSelectTab(tab) }
                        .padding(horizontal = if (isSelected) 14.dp else 10.dp, vertical = 10.dp)
                        .testTag("nav_${tab.name.lowercase()}"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = if (isSelected) filledIcon else outlinedIcon,
                        contentDescription = tab.label,
                        tint = if (isSelected) Color.White else ext.subtleText,
                        modifier = Modifier.size(21.dp)
                    )
                    AnimatedVisibility(
                        visible = isSelected,
                        enter = fadeIn(tween(180)),
                        exit = fadeOut(tween(120))
                    ) {
                        Text(
                            text = tab.label,
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun StatusToastBanner(
    message: String?,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = message != null,
        enter = fadeIn(tween(200)),
        exit = fadeOut(tween(200)),
        modifier = modifier
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = Color(0xEE0F172A),
            border = BorderStroke(1.dp, SaffronGold.copy(alpha = 0.6f)),
            shadowElevation = 10.dp
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.AutoAwesome,
                    contentDescription = null,
                    tint = SaffronGold,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = message.orEmpty(),
                    style = MaterialTheme.typography.labelLarge,
                    color = Color.White
                )
            }
        }
    }
}
