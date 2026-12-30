package com.example.ui.screens

import androidx.compose.animation.animateColor
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.R
import com.example.data.ai.RajasthanVisualInsight
import com.example.data.local.CurrentAffairEntity
import com.example.data.local.LectureEntity
import com.example.data.local.RajasthanFactsSeed
import com.example.data.local.RajasthanSlideEntity
import com.example.data.local.StudyStatEntity
import com.example.ui.components.DailyTargetRing
import com.example.ui.components.GlassCard
import com.example.ui.components.RajasthanVisualStudioCard
import com.example.ui.components.SmartImage
import com.example.ui.components.bounceClick
import com.example.ui.components.defaultRajasthanInsight
import com.example.ui.theme.*
import com.example.viewmodel.ExamOption
import com.example.viewmodel.MainTab
import com.example.viewmodel.ToolDestination
import kotlinx.coroutines.delay

@Composable
fun HomeDashboardScreen(
    userName: String,
    userPhotoUrl: String? = null,
    cloudSyncLabel: String = "Cloud Synced",
    activeExam: ExamOption,
    selectedExams: List<ExamOption> = listOf(activeExam),
    notificationCount: Int = 0,
    stats: StudyStatEntity,
    themeMode: AppThemeMode,
    liveLecture: LectureEntity?,
    rajasthanSlides: List<RajasthanSlideEntity> = emptyList(),
    rajVisualInsight: RajasthanVisualInsight = defaultRajasthanInsight(),
    rajVisualLoading: Boolean = false,
    rajVisualError: String? = null,
    currentAffairs: List<CurrentAffairEntity>,
    onOpenDrawer: () -> Unit = {},
    onSwitchExam: () -> Unit,
    onCycleTheme: () -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenVault: () -> Unit,
    onOpenAdmin: () -> Unit,
    onLogout: () -> Unit,
    onJoinLiveClass: (LectureEntity) -> Unit,
    onOpenMainsDialog: () -> Unit,
    onOpenMainsEval: () -> Unit = {},
    onSelectRajTopic: (String) -> Unit = {},
    onRefreshRajVisual: (String) -> Unit = {},
    onToggleAffairBookmark: (CurrentAffairEntity) -> Unit,
    onNavigateTab: (MainTab) -> Unit,
    onNavigateTool: (ToolDestination) -> Unit,
    onOpenOmr: () -> Unit
) {
    val ext = LocalSuperEduColors.current
    val previewAvatar = if (LocalInspectionMode.current) painterResource(R.drawable.img_student_avatar) else null

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 148.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Sticky-feeling Glass Top Header
        item {
            GlassCard(cornerRadius = 22.dp) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        IconButton(onClick = onOpenDrawer, modifier = Modifier.testTag("open_sidebar_btn")) {
                            Icon(
                                Icons.Filled.Menu,
                                contentDescription = "Open Sidebar Menu",
                                tint = MaterialTheme.colorScheme.onBackground,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .border(2.dp, Brush.linearGradient(listOf(SaffronGold, ElectricCyan)), CircleShape)
                                .bounceClick(onClick = onOpenDrawer)
                                .testTag("student_avatar_button")
                        ) {
                            val context = LocalContext.current
                            val avatarData = userPhotoUrl?.takeIf { it.isNotBlank() } ?: R.drawable.img_student_avatar
                            AsyncImage(
                                model = remember(avatarData) {
                                    ImageRequest.Builder(context)
                                        .data(avatarData)
                                        .crossfade(true)
                                        .build()
                                },
                                contentDescription = "Student Profile",
                                placeholder = previewAvatar ?: painterResource(R.drawable.img_student_avatar),
                                error = painterResource(R.drawable.img_student_avatar),
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        Column {
                            Text(
                                text = "नमस्ते, ${userName.ifBlank { "Student" }}!",
                                fontFamily = DevanagariFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = MaterialTheme.colorScheme.onBackground,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.padding(top = 2.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = Color(activeExam.colorStart).copy(alpha = 0.2f),
                                    border = BorderStroke(1.dp, Color(activeExam.colorStart).copy(alpha = 0.6f)),
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .bounceClick(onClick = onSwitchExam)
                                        .testTag("active_exam_pill")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                                    ) {
                                        val pillLabel = if (selectedExams.size > 1) {
                                            "${activeExam.shortBadge} +${selectedExams.size - 1} ▾"
                                        } else {
                                            "${activeExam.shortBadge} ▾"
                                        }
                                        Text(
                                            text = pillLabel,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (ext.isDark) WarmGold else Color(activeExam.colorEnd),
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = EmeraldNeon.copy(alpha = 0.16f)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                                    ) {
                                        Icon(
                                            Icons.Filled.CloudDone,
                                            contentDescription = cloudSyncLabel,
                                            tint = EmeraldNeon,
                                            modifier = Modifier.size(11.dp)
                                        )
                                        Text(
                                            text = cloudSyncLabel,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = EmeraldNeon,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = onOpenNotifications, modifier = Modifier.testTag("notifications_btn")) {
                            BadgedBox(
                                badge = {
                                    if (notificationCount > 0) {
                                        Badge(containerColor = RoseAlert) {
                                            Text(
                                                if (notificationCount > 9) "9+" else "$notificationCount",
                                                color = Color.White,
                                                fontSize = 9.sp
                                            )
                                        }
                                    }
                                }
                            ) {
                                Icon(
                                    Icons.Outlined.Notifications,
                                    contentDescription = "Notifications",
                                    tint = MaterialTheme.colorScheme.onBackground,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                        IconButton(onClick = onCycleTheme, modifier = Modifier.testTag("theme_toggle_btn")) {
                            val icon = when (themeMode) {
                                AppThemeMode.DARK -> Icons.Filled.DarkMode
                                AppThemeMode.LIGHT -> Icons.Filled.LightMode
                                AppThemeMode.SYSTEM -> Icons.Filled.BrightnessAuto
                            }
                            Icon(
                                icon,
                                contentDescription = "Toggle Theme (${themeMode.label})",
                                tint = SaffronGold,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }
            }
        }

        // Gamified Daily Progress Strip
        item {
            GlassCard(cornerRadius = 20.dp) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    // Streak
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        val flamePulse = rememberInfiniteTransition(label = "flame")
                        val fColor by flamePulse.animateColor(
                            initialValue = SaffronGold,
                            targetValue = AmberFire,
                            animationSpec = infiniteRepeatable(tween(900), RepeatMode.Reverse),
                            label = "flameCol"
                        )
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(fColor.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Filled.LocalFireDepartment, contentDescription = "Streak", tint = fColor, modifier = Modifier.size(24.dp))
                        }
                        Column {
                            Text(
                                text = "Day ${stats.streakDays} Streak",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text("Keep going!", style = MaterialTheme.typography.labelSmall, color = ext.subtleText)
                        }
                    }

                    // Daily Target Ring (3 Hours/Day)
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        DailyTargetRing(completedMinutes = stats.todayMinutes, goalMinutes = stats.dailyGoalMinutes, size = 48.dp)
                        Column {
                            Text(
                                text = "${stats.todayMinutes}/${stats.dailyGoalMinutes}m",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text("Daily Goal", style = MaterialTheme.typography.labelSmall, color = ext.subtleText)
                        }
                    }

                    // XP Badge
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = SaffronGold.copy(alpha = 0.18f),
                        border = BorderStroke(1.dp, SaffronGold.copy(alpha = 0.5f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.Filled.MonetizationOn, contentDescription = "XP", tint = WarmGold, modifier = Modifier.size(16.dp))
                            Text(
                                text = "+${stats.xpPoints} XP",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (ext.isDark) WarmGold else Color(0xFFB45309)
                            )
                        }
                    }
                }
            }
        }

        // Unstoppable Continuous 10-Second 50-Fact Rajasthan Heritage & GK Slider
        item {
            val effectiveSlides = remember(rajasthanSlides) {
                rajasthanSlides.ifEmpty { RajasthanFactsSeed.all50Slides() }
            }
            Rajasthan50FactSlider(slides = effectiveSlides)
        }

        // Admin CMS link now lives cleanly inside the slide-out Navigation Sidebar!

        // Bento-Grid Feature Hub Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Super Hub",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "10 Power Tools",
                    style = MaterialTheme.typography.labelLarge,
                    color = ElectricCyan
                )
            }
        }

        // 2-Column Bento Grid
        item {
            val tiles = listOf(
                BentoTile("My Batches & Khazana", "Live • Recorded • Archive", Icons.Filled.PlayCircleFilled, RoyalBlue, DeepIndigo) { onNavigateTab(MainTab.BATCHES) },
                BentoTile("Digital E-Library", "PDFs • Audio • Mind Maps", Icons.Filled.MenuBook, EmeraldNeon, TealGlow) { onNavigateTab(MainTab.LIBRARY) },
                BentoTile("AI Test Generator", "Gemini Smart MCQs", Icons.Filled.AutoAwesome, CyberViolet, MagentaPulse) { onNavigateTool(ToolDestination.AI_TEST_GEN) },
                BentoTile("Speed Maths Workout", "+, −, ×, x², x³, √", Icons.Filled.Bolt, SaffronGold, AmberFire) { onNavigateTool(ToolDestination.SPEED_MATHS) },
                BentoTile("PYQ Vocab Booster", "Flip + Audio Speak", Icons.Filled.RecordVoiceOver, ElectricCyan, RoyalBlue) { onNavigateTool(ToolDestination.VOCAB) },
                BentoTile("Challenger Drill (1v1)", "Live Quiz Battle", Icons.Filled.SportsEsports, GradientRose, CyberViolet) { onNavigateTool(ToolDestination.CHALLENGER) },
                BentoTile("Rank Calculator", "Score • Cut-off • Graph", Icons.Filled.BarChart, RoyalBlueLight, RoyalBlue) { onNavigateTool(ToolDestination.RANK_CALC) },
                BentoTile("Custom Course Builder", "Pick Chapters & Teachers", Icons.Filled.Extension, TealGlow, EmeraldDark) { onNavigateTool(ToolDestination.COURSE_BUILDER) },
                BentoTile("OMR Practice Simulator", "Ink-pen Bubble Sheet", Icons.Filled.GridOn, AmberFire, GradientOrangeRed) { onOpenOmr() },
                BentoTile("Red-Pen Mains AI", "Upload Copy • Get Marks", Icons.Filled.EditNote, Color(0xFFDC2626), Color(0xFF9D174D)) { onOpenMainsEval() }
            )
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                tiles.chunked(2).forEach { pair ->
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        pair.forEach { tile ->
                            BentoCard(tile = tile, modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }

        // Dynamic Gemini Rajasthan Flowchart & Pie Chart Visual Studio
        item {
            RajasthanVisualStudioCard(
                insight = rajVisualInsight,
                isLoading = rajVisualLoading,
                errorMessage = rajVisualError,
                onSelectTopic = onSelectRajTopic,
                onRefresh = onRefreshRajVisual
            )
        }

        // Daily Current Affairs Feed
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Daily Current Affairs",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
                TextButton(onClick = onOpenVault) {
                    Text("Saved Vault", color = SaffronGold)
                }
            }
        }

        items(currentAffairs.size) { index ->
            val affair = currentAffairs[index]
            GlassCard(cornerRadius = 18.dp, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (affair.imageUrl.isNotBlank()) {
                        SmartImage(
                            model = affair.imageUrl,
                            contentDescription = affair.headline,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(160.dp)
                                .clip(RoundedCornerShape(14.dp))
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = if (affair.category == "Rajasthan") SaffronGold.copy(alpha = 0.22f) else RoyalBlue.copy(alpha = 0.22f)
                            ) {
                                Text(
                                    affair.category,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (affair.category == "Rajasthan") SaffronGold else RoyalBlueLight,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                            Surface(shape = RoundedCornerShape(50), color = EmeraldNeon.copy(alpha = 0.16f)) {
                                Text(affair.tag, style = MaterialTheme.typography.labelSmall, color = EmeraldNeon, modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp))
                            }
                        }
                        IconButton(onClick = { onToggleAffairBookmark(affair) }) {
                            Icon(
                                imageVector = if (affair.isBookmarked) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                                contentDescription = "Bookmark Current Affair",
                                tint = if (affair.isBookmarked) RoseAlert else ext.subtleText,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    Text(
                        text = affair.headline,
                        fontFamily = DevanagariFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = affair.summary,
                        fontFamily = DevanagariFontFamily,
                        fontSize = 13.sp,
                        color = ext.subtleText
                    )
                    Text(
                        text = affair.date,
                        style = MaterialTheme.typography.labelSmall,
                        color = ElectricCyan
                    )
                }
            }
        }
    }
}

@Composable
private fun Rajasthan50FactSlider(slides: List<RajasthanSlideEntity>) {
    val safeSlides = slides.ifEmpty { return }
    val virtualCount = Int.MAX_VALUE
    val startIndex = remember(safeSlides.size) { (virtualCount / 2) - ((virtualCount / 2) % safeSlides.size) }
    val pagerState = rememberPagerState(initialPage = startIndex, pageCount = { virtualCount })
    val ext = LocalSuperEduColors.current

    // Unstoppable continuous 10-second loop across all 50 Rajasthan slides
    LaunchedEffect(safeSlides.size) {
        while (true) {
            delay(10_000L)
            val next = pagerState.currentPage + 1
            pagerState.animateScrollToPage(
                page = next,
                animationSpec = tween(durationMillis = 850, easing = FastOutSlowInEasing)
            )
        }
    }

    val currentLogicalIndex = pagerState.currentPage % safeSlides.size
    val kenBurns = rememberInfiniteTransition(label = "rajKenBurns")
    val bgScale by kenBurns.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(tween(9500, easing = LinearEasing), RepeatMode.Reverse),
        label = "bgScale"
    )

    // Smooth 10-second countdown progress bar synced to slide index
    val progressAnim = remember { Animatable(0f) }
    LaunchedEffect(pagerState.currentPage) {
        progressAnim.snapTo(0f)
        progressAnim.animateTo(1f, animationSpec = tween(10_000, easing = LinearEasing))
    }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        HorizontalPager(
            state = pagerState,
            pageSpacing = 12.dp,
            modifier = Modifier.fillMaxWidth().testTag("rajasthan_50_slider")
        ) { page ->
            val slide = safeSlides[page % safeSlides.size]
            val heroDrawable = when (slide.imageSlot % 4) {
                0 -> R.drawable.img_raj_hero_jaipur
                1 -> R.drawable.img_raj_hero_thar
                2 -> R.drawable.img_raj_hero_udaipur
                else -> R.drawable.img_raj_hero_kumbhalgarh
            }
            val overlayGrad = when (slide.imageSlot % 4) {
                0 -> listOf(Color(0xD9450A0A), Color(0x8C7C2D12), Color(0x40000000))
                1 -> listOf(Color(0xD9431407), Color(0x80B45309), Color(0x38000000))
                2 -> listOf(Color(0xD90F172A), Color(0x8C1E3A8A), Color(0x38000000))
                else -> listOf(Color(0xD9064E3B), Color(0x80155E75), Color(0x38000000))
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(216.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .border(1.5.dp, SaffronGold.copy(alpha = 0.65f), RoundedCornerShape(24.dp))
            ) {
                if (slide.imageUrl.isNotBlank()) {
                    SmartImage(
                        model = slide.imageUrl,
                        contentDescription = slide.title,
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer {
                                scaleX = bgScale
                                scaleY = bgScale
                            }
                    )
                } else {
                    AsyncImage(
                        model = heroDrawable,
                        contentDescription = slide.title,
                        placeholder = painterResource(heroDrawable),
                        error = painterResource(heroDrawable),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer {
                                scaleX = bgScale
                                scaleY = bgScale
                            }
                    )
                }

                // Rich royal gradient overlay for crystal-clear Hindi/English readability
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Brush.horizontalGradient(overlayGrad))
                        .padding(16.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                Surface(shape = RoundedCornerShape(50), color = SaffronGold) {
                                    Text(
                                        text = slide.category.uppercase(),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color(0xFF1F1200),
                                        fontWeight = FontWeight.ExtraBold,
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                                    )
                                }
                                if (slide.statBadge.isNotBlank()) {
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = Color.Black.copy(alpha = 0.55f),
                                        border = BorderStroke(1.dp, WarmGold.copy(alpha = 0.5f))
                                    ) {
                                        Text(
                                            text = slide.statBadge,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = WarmGold,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            }
                            Surface(shape = RoundedCornerShape(50), color = Color.Black.copy(alpha = 0.52f)) {
                                Text(
                                    text = "${(page % safeSlides.size) + 1} / ${safeSlides.size}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                            Text(
                                text = slide.title,
                                fontFamily = DevanagariFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 18.sp,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = slide.factText,
                                fontFamily = DevanagariFontFamily,
                                fontSize = 13.sp,
                                lineHeight = 18.sp,
                                color = Color(0xFFFDF8F0),
                                maxLines = 3,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "SUPER RAS • राजस्थान दर्शन",
                                    fontFamily = DevanagariFontFamily,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = WarmGold
                                )
                                LinearProgressIndicator(
                                    progress = { progressAnim.value },
                                    color = SaffronGold,
                                    trackColor = Color.White.copy(alpha = 0.25f),
                                    modifier = Modifier.weight(1f).height(3.dp).clip(CircleShape)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Compact dot window showing active position inside the 50 facts
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            val windowCount = minOf(10, safeSlides.size)
            val activeDot = currentLogicalIndex % windowCount
            repeat(windowCount) { idx ->
                val active = idx == activeDot
                Box(
                    modifier = Modifier
                        .padding(horizontal = 3.dp)
                        .width(if (active) 22.dp else 6.dp)
                        .height(5.dp)
                        .clip(CircleShape)
                        .background(if (active) SaffronGold else ext.glassBorder)
                )
            }
        }
    }
}

private data class BentoTile(
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val colorStart: Color,
    val colorEnd: Color,
    val onClick: () -> Unit
)

@Composable
private fun BentoCard(tile: BentoTile, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier
            .height(98.dp)
            .bounceClick(onClick = tile.onClick)
            .testTag("bento_${tile.title.lowercase().replace(" ", "_").take(16)}"),
        shape = RoundedCornerShape(20.dp),
        color = Color.Transparent,
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f))
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.linearGradient(listOf(tile.colorStart, tile.colorEnd)))
                .padding(13.dp)
        ) {
            Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color.White.copy(alpha = 0.22f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(tile.icon, contentDescription = tile.title, tint = Color.White, modifier = Modifier.size(19.dp))
                }
                Column {
                    Text(
                        text = tile.title,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = tile.subtitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.85f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}
