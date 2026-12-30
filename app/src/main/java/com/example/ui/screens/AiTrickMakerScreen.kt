package com.example.ui.screens

import android.speech.tts.TextToSpeech
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ai.AiTrickCard
import com.example.ui.components.GlassCard
import com.example.ui.components.ShimmerBox
import com.example.ui.theme.*
import com.example.viewmodel.AiTrickUiState
import com.example.viewmodel.SavedTrickItem
import java.util.Locale

private val TRICK_GRADIENTS = listOf(
    listOf(Color(0xFF9333EA), Color(0xFFEC4899), Color(0xFFF59E0B)),
    listOf(Color(0xFF0284C7), Color(0xFF06B6D4), Color(0xFF10B981)),
    listOf(Color(0xFFBE123C), Color(0xFFEA580C), Color(0xFFFACC15))
)

@Composable
fun AiTrickMakerScreen(
    uiState: AiTrickUiState,
    savedTricks: List<SavedTrickItem>,
    onBack: () -> Unit,
    onGenerate: (topic: String, examTag: String, style: String) -> Unit,
    onSaveTrick: (topic: String, card: AiTrickCard) -> Unit,
    onDeleteSavedTrick: (SavedTrickItem) -> Unit
) {
    var topic by remember { mutableStateOf("राजस्थान के संभाग व प्रमुख दर्रे") }
    var examTag by remember { mutableStateOf("RPSC RAS") }
    var style by remember { mutableStateOf("Funny Hindi Trick") }
    var showSavedTab by remember { mutableStateOf(false) }

    val context = LocalContext.current
    var tts by remember { mutableStateOf<TextToSpeech?>(null) }
    DisposableEffect(context) {
        val engine = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                tts?.language = Locale("hi", "IN")
            }
        }
        tts = engine
        onDispose {
            engine.stop()
            engine.shutdown()
        }
    }

    fun speakTrick(text: String) {
        runCatching {
            tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "trick_${System.currentTimeMillis()}")
        }
    }

    val quickTopics = listOf(
        "राजस्थान के संभाग",
        "मेवाड़ वंश क्रम",
        "अरावली की चोटियाँ",
        "मौलिक अधिकार (12-35)",
        "राजस्थान की नदियाँ",
        "Sainik Maths Formulas",
        "Solar System Planets",
        "प्रमुख किले व संस्थापक"
    )
    val exams = listOf("RPSC RAS", "Sainik", "RMS / RIMC", "JNV", "Class 8–12")
    val styles = listOf("Funny Hindi Trick", "Acronym Code", "Story Method", "Rhyme / Poem")
    val ext = LocalSuperEduColors.current

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 8.dp, bottom = 168.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Top Bar
        item {
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("trick_maker_back_btn")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        "✨ AI Trick Maker",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        "Gemini Mnemonics • Shortcuts • Voice Listen",
                        style = MaterialTheme.typography.labelSmall,
                        color = ext.subtleText
                    )
                }
                FilterChip(
                    selected = showSavedTab,
                    onClick = { showSavedTab = !showSavedTab },
                    label = { Text("Saved (${savedTricks.size})", fontWeight = FontWeight.Bold) },
                    leadingIcon = {
                        Icon(
                            if (showSavedTab) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                )
            }
        }

        // Colorful Hero Banner
        item {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = Color.Transparent,
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                listOf(Color(0xFF701A75), Color(0xFFDB2777), Color(0xFFF59E0B))
                            )
                        )
                        .padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Filled.Psychology, contentDescription = null, tint = Color.White, modifier = Modifier.size(30.dp))
                    }
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(
                            "कोई भी कठिन टॉपिक लिखें — तुरंत Trick पाएं!",
                            fontFamily = DevanagariFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 15.sp,
                            color = Color.White
                        )
                        Text(
                            "3 catchy Hindi/English memory tricks with word breakdown & audio speak.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.9f)
                        )
                    }
                }
            }
        }

        if (!showSavedTab) {
            // Generator Form
            item {
                GlassCard(
                    cornerRadius = 22.dp,
                    borderColor = MagentaPulse.copy(alpha = 0.55f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = topic,
                            onValueChange = { topic = it },
                            label = { Text("Enter Topic / List to Memorize") },
                            placeholder = { Text("e.g., राजस्थान की नदियाँ, Mewar Kings, Art. 14–18") },
                            leadingIcon = { Icon(Icons.Filled.Lightbulb, contentDescription = null, tint = SaffronGold) },
                            modifier = Modifier.fillMaxWidth().testTag("trick_topic_input")
                        )

                        Text("Quick Hot Topics", style = MaterialTheme.typography.labelSmall, color = SaffronGold, fontWeight = FontWeight.Bold)
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            quickTopics.forEach { t ->
                                AssistChip(
                                    onClick = { topic = t },
                                    label = { Text(t, fontFamily = DevanagariFontFamily, fontSize = 11.sp) }
                                )
                            }
                        }

                        Text("Exam Target", style = MaterialTheme.typography.labelSmall, color = ElectricCyan, fontWeight = FontWeight.Bold)
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            exams.forEach { e ->
                                FilterChip(
                                    selected = examTag == e,
                                    onClick = { examTag = e },
                                    label = { Text(e, fontSize = 11.sp) }
                                )
                            }
                        }

                        Text("Trick Style", style = MaterialTheme.typography.labelSmall, color = EmeraldNeon, fontWeight = FontWeight.Bold)
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            styles.forEach { s ->
                                FilterChip(
                                    selected = style == s,
                                    onClick = { style = s },
                                    label = { Text(s, fontSize = 11.sp) }
                                )
                            }
                        }

                        Button(
                            onClick = { onGenerate(topic, examTag, style) },
                            enabled = uiState !is AiTrickUiState.Loading,
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MagentaPulse,
                                contentColor = Color.White
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp)
                                .testTag("generate_ai_trick_btn")
                        ) {
                            Icon(Icons.Filled.AutoAwesome, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                if (uiState is AiTrickUiState.Loading) "Creating Magic Tricks..." else "✨ Generate 3 AI Memory Tricks",
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 14.sp
                            )
                        }
                    }
                }
            }

            when (uiState) {
                AiTrickUiState.Idle -> {
                    item {
                        GlassCard(cornerRadius = 18.dp, modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Icon(Icons.Filled.TipsAndUpdates, contentDescription = null, tint = SaffronGold, modifier = Modifier.size(28.dp))
                                Text(
                                    "Upar koi bhi topic select karein ya type karein aur Gemini se instant funny Hindi trick banwayein!",
                                    fontFamily = DevanagariFontFamily,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ext.subtleText
                                )
                            }
                        }
                    }
                }
                AiTrickUiState.Loading -> {
                    items(3) {
                        ShimmerBox(modifier = Modifier.fillMaxWidth().height(140.dp))
                    }
                }
                is AiTrickUiState.Error -> {
                    item {
                        val isAppCheck = uiState.message.contains("app check", ignoreCase = true) ||
                            uiState.message.contains("token", ignoreCase = true)
                        GlassCard(cornerRadius = 18.dp, borderColor = RoseAlert, modifier = Modifier.fillMaxWidth()) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(Icons.Filled.ErrorOutline, contentDescription = null, tint = RoseAlert)
                                    Text(
                                        if (isAppCheck) "AI Security Token Not Registered" else "Could Not Generate Tricks",
                                        color = RoseAlert,
                                        fontWeight = FontWeight.ExtraBold,
                                        style = MaterialTheme.typography.titleSmall
                                    )
                                }
                                if (isAppCheck) {
                                    Text(
                                        "यह APK GitHub Debug Build से बना है, इसलिए Gemini AI चलाने के लिए Firebase Console → App Check → Debug Tokens में इस फ़ोन का Debug Token जोड़ना ज़रूरी है।",
                                        fontFamily = DevanagariFontFamily,
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.onBackground,
                                        lineHeight = 18.sp
                                    )
                                }
                                Text(
                                    uiState.message,
                                    color = ext.subtleText,
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                    }
                }
                is AiTrickUiState.Success -> {
                    items(uiState.result.cards.size) { idx ->
                        val card = uiState.result.cards[idx]
                        val grad = TRICK_GRADIENTS[idx % TRICK_GRADIENTS.size]
                        Surface(
                            shape = RoundedCornerShape(22.dp),
                            color = Color.Transparent,
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.22f)),
                            modifier = Modifier.fillMaxWidth().testTag("ai_trick_card_$idx")
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(Brush.linearGradient(grad))
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        "TRICK #${idx + 1} • ${card.title}",
                                        fontFamily = DevanagariFontFamily,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 14.sp,
                                        color = Color.White,
                                        modifier = Modifier.weight(1f)
                                    )
                                    IconButton(
                                        onClick = { speakTrick("${card.title}. ${card.shortTrick}. ${card.explanation}") }
                                    ) {
                                        Icon(Icons.Filled.VolumeUp, contentDescription = "Listen Trick", tint = Color.White)
                                    }
                                    IconButton(
                                        onClick = { onSaveTrick(uiState.result.topic, card) }
                                    ) {
                                        Icon(Icons.Filled.BookmarkAdd, contentDescription = "Save Trick", tint = Color.White)
                                    }
                                }

                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = Color.Black.copy(alpha = 0.28f),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = "\"${card.shortTrick}\"",
                                        fontFamily = DevanagariFontFamily,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 17.sp,
                                        color = Color(0xFFFEF08A),
                                        modifier = Modifier.padding(14.dp)
                                    )
                                }

                                if (card.breakdown.isNotEmpty()) {
                                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        card.breakdown.forEach { piece ->
                                            Surface(
                                                shape = RoundedCornerShape(10.dp),
                                                color = Color.White.copy(alpha = 0.2f),
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Text(
                                                    text = "• $piece",
                                                    fontFamily = DevanagariFontFamily,
                                                    fontSize = 13.sp,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = Color.White,
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                                )
                                            }
                                        }
                                    }
                                }

                                Text(
                                    card.explanation,
                                    fontFamily = DevanagariFontFamily,
                                    fontSize = 12.sp,
                                    color = Color.White.copy(alpha = 0.94f),
                                    lineHeight = 18.sp
                                )

                                if (card.examTip.isNotBlank()) {
                                    Surface(shape = RoundedCornerShape(10.dp), color = Color.White.copy(alpha = 0.16f)) {
                                        Text(
                                            "🎯 Exam Tip: ${card.examTip}",
                                            fontFamily = DevanagariFontFamily,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        } else {
            // Saved Tricks Vault
            if (savedTricks.isEmpty()) {
                item {
                    GlassCard(cornerRadius = 18.dp, modifier = Modifier.fillMaxWidth()) {
                        Text(
                            "Abhi koi saved trick nahi hai. Trick generate karke Bookmark icon dabayein!",
                            fontFamily = DevanagariFontFamily,
                            color = ext.subtleText,
                            modifier = Modifier.padding(18.dp)
                        )
                    }
                }
            } else {
                items(savedTricks.size) { idx ->
                    val item = savedTricks[idx]
                    val grad = TRICK_GRADIENTS[idx % TRICK_GRADIENTS.size]
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = Color.Transparent,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Brush.horizontalGradient(grad))
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(item.topic, fontSize = 11.sp, color = Color.White.copy(alpha = 0.85f))
                                    Text(item.title, fontFamily = DevanagariFontFamily, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp, color = Color.White)
                                }
                                IconButton(onClick = { speakTrick("${item.shortTrick}. ${item.explanation}") }) {
                                    Icon(Icons.Filled.VolumeUp, contentDescription = "Speak", tint = Color.White)
                                }
                                IconButton(onClick = { onDeleteSavedTrick(item) }) {
                                    Icon(Icons.Filled.Delete, contentDescription = "Delete", tint = Color.White)
                                }
                            }
                            Text(
                                "\"${item.shortTrick}\"",
                                fontFamily = DevanagariFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 15.sp,
                                color = Color(0xFFFEF08A)
                            )
                            Text(item.explanation, fontFamily = DevanagariFontFamily, fontSize = 12.sp, color = Color.White.copy(alpha = 0.92f))
                        }
                    }
                }
            }
        }
    }
}
