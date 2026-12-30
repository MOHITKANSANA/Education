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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.local.CurrentAffairEntity
import com.example.data.local.LectureEntity
import com.example.data.local.StudyStatEntity
import com.example.ui.components.DailyTargetRing
import com.example.ui.components.GlassCard
import com.example.ui.components.bounceClick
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
    stats: StudyStatEntity,
    themeMode: AppThemeMode,
    liveLecture: LectureEntity?,
    currentAffairs: List<CurrentAffairEntity>,
    onSwitchExam: () -> Unit,
    onCycleTheme: () -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenVault: () -> Unit,
    onOpenAdmin: () -> Unit,
    onLogout: () -> Unit,
    onJoinLiveClass: (LectureEntity) -> Unit,
    onOpenMainsDialog: () -> Unit,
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
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .border(2.dp, Brush.linearGradient(listOf(SaffronGold, ElectricCyan)), CircleShape)
                                .bounceClick(onClick = onOpenAdmin)
                                .testTag("admin_avatar_button")
                        ) {
                            AsyncImage(
                                model = userPhotoUrl?.takeIf { it.isNotBlank() } ?: R.drawable.img_student_avatar,
                                contentDescription = "Champion Profile & Admin Settings",
                                placeholder = previewAvatar,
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
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                                    ) {
                                        Text(
                                            text = "${activeExam.shortBadge} ▾",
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
                            Box {
                                Icon(
                                    Icons.Outlined.Notifications,
                                    contentDescription = "Notifications",
                                    tint = MaterialTheme.colorScheme.onBackground,
                                    modifier = Modifier.size(22.dp)
                                )
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(RoseAlert)
                                        .align(Alignment.TopEnd)
                                )
                            }
                        }
                        IconButton(onClick = onOpenVault, modifier = Modifier.testTag("vault_btn")) {
                            Icon(
                                Icons.Outlined.Bookmarks,
                                contentDescription = "Saved Vault",
                                tint = MaterialTheme.colorScheme.onBackground,
                                modifier = Modifier.size(22.dp)
                            )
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
                        IconButton(onClick = onLogout, modifier = Modifier.testTag("logout_btn")) {
                            Icon(
                                Icons.Filled.Logout,
                                contentDescription = "Sign Out",
                                tint = RoseAlert,
                                modifier = Modifier.size(20.dp)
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

        // Auto-Sliding Hero Carousel
        item {
            val pagerState = rememberPagerState(pageCount = { 3 })
            LaunchedEffect(Unit) {
                while (true) {
                    delay(4800)
                    val next = (pagerState.currentPage + 1) % 3
                    pagerState.animateScrollToPage(next)
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                HorizontalPager(
                    state = pagerState,
                    contentPadding = PaddingValues(end = 10.dp),
                    pageSpacing = 12.dp
                ) { page ->
                    when (page) {
                        0 -> LiveNowHeroCard(
                            lecture = liveLecture,
                            onJoin = { liveLecture?.let(onJoinLiveClass) ?: onNavigateTab(MainTab.BATCHES) }
                        )
                        1 -> DailyMainsHeroCard(onOpenMains = onOpenMainsDialog)
                        else -> CurrentAffairsHeroCard(
                            affair = currentAffairs.firstOrNull(),
                            onToggleBookmark = { currentAffairs.firstOrNull()?.let(onToggleAffairBookmark) }
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    repeat(3) { idx ->
                        val active = pagerState.currentPage == idx
                        Box(
                            modifier = Modifier
                                .padding(horizontal = 4.dp)
                                .width(if (active) 24.dp else 8.dp)
                                .height(6.dp)
                                .clip(CircleShape)
                                .background(if (active) ElectricCyan else ext.glassBorder)
                        )
                    }
                }
            }
        }

        // Quick Admin CMS Shortcut Bar
        item {
            GlassCard(
                cornerRadius = 16.dp,
                borderColor = SaffronGold.copy(alpha = 0.4f),
                onClick = onOpenAdmin,
                modifier = Modifier.fillMaxWidth().testTag("open_admin_banner")
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(Brush.linearGradient(listOf(SaffronGold, AmberFire))),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Filled.AdminPanelSettings, contentDescription = "Admin Panel", tint = Color.White, modifier = Modifier.size(18.dp))
                        }
                        Column {
                            Text("Admin CMS & Backup Panel", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text("Manage Batches, YouTube Lectures, Students & JSON Backup (PIN: 1234)", style = MaterialTheme.typography.labelSmall, color = ext.subtleText)
                        }
                    }
                    Icon(Icons.Filled.ChevronRight, contentDescription = null, tint = SaffronGold)
                }
            }
        }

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
                BentoTile("RBSE vs NCERT Toggle", "Side-by-Side Sync", Icons.Filled.CompareArrows, MagentaPulse, CyberViolet) { onNavigateTab(MainTab.LIBRARY) }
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
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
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
private fun LiveNowHeroCard(lecture: LectureEntity?, onJoin: () -> Unit) {
    val previewHero = if (LocalInspectionMode.current) painterResource(R.drawable.img_hero_rajasthan) else null
    val pulse = rememberInfiniteTransition(label = "liveDot")
    val dotAlpha by pulse.animateFloat(0.35f, 1f, infiniteRepeatable(tween(650), RepeatMode.Reverse), label = "dot")

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(178.dp)
            .clip(RoundedCornerShape(22.dp))
            .bounceClick(onClick = onJoin)
            .testTag("hero_live_card")
    ) {
        AsyncImage(
            model = R.drawable.img_hero_rajasthan,
            contentDescription = "Live Class Banner",
            placeholder = previewHero,
            error = previewHero,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.horizontalGradient(listOf(Color(0xE60B1120), Color(0x991E1B4B), Color(0x44000000))))
                .padding(16.dp)
        ) {
            Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(shape = RoundedCornerShape(50), color = RoseAlert) {
                        Row(
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Box(modifier = Modifier.size(7.dp).clip(CircleShape).background(Color.White.copy(alpha = dotAlpha)))
                            Text("LIVE NOW", style = MaterialTheme.typography.labelSmall, color = Color.White, fontWeight = FontWeight.ExtraBold)
                        }
                    }
                    Surface(shape = RoundedCornerShape(50), color = Color.Black.copy(alpha = 0.45f)) {
                        Text(
                            if ((lecture?.liveViewers ?: 0) > 0) "${lecture?.liveViewers} watching" else (if (lecture?.isLive == true) "Classroom Live" else "Recorded Class"),
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = lecture?.chapterName ?: "हमारा राजस्थान - Chapter 1",
                        fontFamily = DevanagariFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = Color.White
                    )
                    Text(
                        text = lecture?.title ?: "स्थिति एवं विस्तार • 41 Districts Updated",
                        fontFamily = DevanagariFontFamily,
                        fontSize = 13.sp,
                        color = WarmGold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Surface(shape = RoundedCornerShape(50), color = SaffronGold) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Filled.PlayArrow, contentDescription = null, tint = Color(0xFF1F1200), modifier = Modifier.size(16.dp))
                            Text("Join Class", style = MaterialTheme.typography.labelLarge, color = Color(0xFF1F1200), fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DailyMainsHeroCard(onOpenMains: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(178.dp)
            .clip(RoundedCornerShape(22.dp))
            .background(Brush.linearGradient(listOf(DeepIndigo, Color(0xFF581C87), Color(0xFF9D174D))))
            .bounceClick(onClick = onOpenMains)
            .padding(16.dp)
    ) {
        Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween) {
            Surface(shape = RoundedCornerShape(50), color = WarmGold.copy(alpha = 0.25f)) {
                Text(
                    "Springboard Style • Daily Mains Q",
                    style = MaterialTheme.typography.labelSmall,
                    color = WarmGold,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
            Text(
                text = "आज का सवाल (50 शब्द): राजस्थान की भौगोलिक स्थिति का आर्थिक महत्व लिखें।",
                fontFamily = DevanagariFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = Color.White,
                lineHeight = 22.sp
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Surface(shape = RoundedCornerShape(50), color = EmeraldNeon) {
                    Text(
                        "Write Answer",
                        style = MaterialTheme.typography.labelLarge,
                        color = Color(0xFF052E16),
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                    )
                }
                Surface(shape = RoundedCornerShape(50), color = Color.White.copy(alpha = 0.2f)) {
                    Text(
                        "Model Answer देखें",
                        fontFamily = DevanagariFontFamily,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun CurrentAffairsHeroCard(
    affair: CurrentAffairEntity?,
    onToggleBookmark: () -> Unit
) {
    val previewCa = if (LocalInspectionMode.current) painterResource(R.drawable.img_current_affairs) else null
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(178.dp)
            .clip(RoundedCornerShape(22.dp))
    ) {
        AsyncImage(
            model = R.drawable.img_current_affairs,
            contentDescription = "Daily Current Affairs",
            placeholder = previewCa,
            error = previewCa,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(Color(0x880B1120), Color(0xE60B1120))))
                .padding(16.dp)
        ) {
            Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Surface(shape = RoundedCornerShape(50), color = ElectricCyan.copy(alpha = 0.85f)) {
                        Text("Utkarsh Style • Current Affairs", style = MaterialTheme.typography.labelSmall, color = Color.White, modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp))
                    }
                    IconButton(onClick = onToggleBookmark) {
                        Icon(
                            if (affair?.isBookmarked == true) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                            contentDescription = "Bookmark",
                            tint = if (affair?.isBookmarked == true) RoseAlert else Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = affair?.headline ?: "राजस्थान 41 जिलों के अद्यतन मानचित्र एवं सौर ऊर्जा रिकॉर्ड",
                        fontFamily = DevanagariFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = Color.White,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = affair?.summary ?: "RAS Prelims & Mains के लिए त्वरित 1-लाइन सार",
                        fontFamily = DevanagariFontFamily,
                        fontSize = 12.sp,
                        color = Color(0xFFE2E8F0),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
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
