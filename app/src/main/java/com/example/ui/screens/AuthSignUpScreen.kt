package com.example.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.*
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import com.example.R
import com.example.core.GoogleSignInButton
import com.example.core.attemptAutoSignIn
import com.example.core.readAppSigningSha1
import com.example.ui.components.GlassCard
import com.example.ui.theme.*
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun AuthSignUpScreen(
    firebaseReady: Boolean = true,
    onAuthSuccess: (FirebaseUser) -> Unit,
    onTestLogin: (String) -> Unit = {},
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    var statusMsg by remember { mutableStateOf<String?>(null) }
    var autoSignInJob by remember { mutableStateOf<kotlinx.coroutines.Job?>(null) }

    val ext = LocalSuperEduColors.current
    val isInspection = LocalInspectionMode.current

    val infinite = rememberInfiniteTransition(label = "authLogo")
    val ringAngle by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(22000, easing = LinearEasing), RepeatMode.Restart),
        label = "authRing"
    )
    val glowPulse by infinite.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(tween(2200, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "authPulse"
    )
    val shimmerX by infinite.animateFloat(
        initialValue = -160f,
        targetValue = 320f,
        animationSpec = infiniteRepeatable(tween(2400, easing = FastOutSlowInEasing), RepeatMode.Restart),
        label = "authShimmer"
    )

    // Silent auto sign-in for returning authorized Google accounts
    LaunchedEffect(firebaseReady) {
        if (!isInspection && firebaseReady) {
            val existing = runCatching { Firebase.auth.currentUser }.getOrNull()
            if (existing != null) {
                onAuthSuccess(existing)
                return@LaunchedEffect
            }
            autoSignInJob = attemptAutoSignIn(
                context = context,
                credentialManager = credentialManager,
                onAuthSuccess = onAuthSuccess,
                onUnauthenticated = {},
                scope = scope,
            )
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    if (ext.isDark) listOf(Color(0xFF14071B), DeepIndigo, ObsidianCanvas)
                    else listOf(Color(0xFFE0E7FF), SoftIceCanvas, SoftIceCanvas)
                )
            )
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 520.dp)
                .align(Alignment.Center)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Animated Royal Crest Emblem
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(146.dp)
            ) {
                Canvas(
                    modifier = Modifier
                        .size(142.dp)
                        .rotate(ringAngle)
                ) {
                    val r = size.minDimension / 2f - 4.dp.toPx()
                    drawCircle(
                        brush = Brush.sweepGradient(listOf(WarmGold, SaffronGold, ElectricCyan, MagentaPulse, WarmGold)),
                        radius = r,
                        style = Stroke(width = 1.6.dp.toPx()),
                        alpha = 0.55f
                    )
                    for (i in 0 until 12) {
                        val a = Math.toRadians((i * 30).toDouble())
                        val px = center.x + (r * cos(a)).toFloat()
                        val py = center.y + (r * sin(a)).toFloat()
                        drawCircle(
                            color = if (i % 2 == 0) WarmGold else ElectricCyan,
                            radius = 2.6.dp.toPx(),
                            center = Offset(px, py)
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .size(116.dp)
                        .scale(glowPulse)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                listOf(SaffronGold.copy(alpha = 0.42f), Color.Transparent)
                            )
                        )
                )
                Box(
                    modifier = Modifier
                        .size(106.dp)
                        .clip(CircleShape)
                        .border(
                            2.5.dp,
                            Brush.linearGradient(listOf(WarmGold, SaffronGold, ElectricCyan)),
                            CircleShape
                        )
                ) {
                    Image(
                        painter = painterResource(R.drawable.ic_super_ras_logo_v2),
                        contentDescription = "SUPER RAS RAJASTHAN Logo",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(
                                        Color.Transparent,
                                        WarmGold.copy(alpha = 0.34f),
                                        Color.Transparent
                                    ),
                                    start = Offset(shimmerX, 0f),
                                    end = Offset(shimmerX + 70f, 130f)
                                )
                            )
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "SUPER RAS RAJASTHAN",
                style = TextStyle(
                    brush = Brush.horizontalGradient(listOf(WarmGold, Color.White, SaffronGold)),
                    fontSize = 26.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 1.2.sp
                ),
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "RPSC RAS • Sainik • RMS • RIMC • JNV • Class\u00A08–12",
                style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.5.sp),
                color = SaffronGold,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(14.dp))

            val statusColor = if (firebaseReady) EmeraldNeon else SaffronGold
            val statusIcon = if (firebaseReady) Icons.Filled.CloudDone else Icons.Filled.WarningAmber
            val statusLabel = if (firebaseReady) {
                "Firebase Cloud Sync • Gemini AI Connected"
            } else {
                "Firebase Config Missing in This APK Build"
            }

            Surface(
                shape = RoundedCornerShape(50),
                color = statusColor.copy(alpha = 0.16f),
                border = BorderStroke(1.dp, statusColor.copy(alpha = 0.5f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        statusIcon,
                        contentDescription = null,
                        tint = statusColor,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = statusLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = statusColor,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            GlassCard(cornerRadius = 24.dp, modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(22.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "अपने Google अकाउंट से जुड़ें",
                            fontFamily = DevanagariFontFamily,
                            fontSize = 19.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "आपके नोट्स, XP स्ट्रीक, वीडियो प्रोग्रेस और बुकमार्क Firebase Cloud में सुरक्षित सिंक रहेंगे।",
                            fontFamily = DevanagariFontFamily,
                            fontSize = 13.sp,
                            color = ext.subtleText,
                            textAlign = TextAlign.Center
                        )
                    }

                    if (!firebaseReady) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = SaffronGold.copy(alpha = 0.14f),
                            border = BorderStroke(1.dp, SaffronGold.copy(alpha = 0.55f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "इस APK में app/google-services.json नहीं है। Google Sign-In और Cloud Sync चालू करने के लिए GitHub पर app/google-services.json या GOOGLE_SERVICES_JSON Secret जोड़कर APK फिर से बिल्ड करें।",
                                fontFamily = DevanagariFontFamily,
                                fontSize = 12.sp,
                                color = WarmGold,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }

                    GoogleSignInButton(
                        onBeforeLaunch = {
                            autoSignInJob?.cancel()
                            autoSignInJob = null
                            errorMsg = null
                        },
                        onStatusUpdate = { status ->
                            statusMsg = status
                        },
                        onAuthSuccess = { signedInUser ->
                            errorMsg = null
                            statusMsg = null
                            onAuthSuccess(signedInUser)
                        },
                        onAuthError = { msg ->
                            statusMsg = null
                            errorMsg = msg
                        },
                    )

                    if (!statusMsg.isNullOrBlank()) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = ElectricCyan.copy(alpha = 0.14f),
                            border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.45f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = statusMsg.orEmpty(),
                                fontFamily = DevanagariFontFamily,
                                fontSize = 12.sp,
                                color = ElectricCyan,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }

                    if (!errorMsg.isNullOrBlank()) {
                        val clipboard = LocalClipboardManager.current
                        val appSha1 = remember(context) { readAppSigningSha1(context) }
                        var shaCopied by remember(errorMsg) { mutableStateOf(false) }
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = RoseAlert.copy(alpha = 0.16f),
                            border = BorderStroke(1.dp, RoseAlert.copy(alpha = 0.55f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = errorMsg.orEmpty(),
                                    fontFamily = DevanagariFontFamily,
                                    fontSize = 11.5.sp,
                                    lineHeight = 16.sp,
                                    color = RoseAlert,
                                    textAlign = TextAlign.Center
                                )
                                if (!appSha1.isNullOrBlank()) {
                                    TextButton(
                                        onClick = {
                                            clipboard.setText(AnnotatedString(appSha1))
                                            shaCopied = true
                                        },
                                        colors = ButtonDefaults.textButtonColors(contentColor = WarmGold)
                                    ) {
                                        Icon(
                                            Icons.Filled.ContentCopy,
                                            contentDescription = "Copy SHA-1",
                                            modifier = Modifier.size(15.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = if (shaCopied) "SHA-1 Copied!" else "Copy APK SHA-1",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            Icons.Filled.Security,
                            contentDescription = null,
                            tint = ElectricCyan,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = "Secured by Firebase Authentication & Cloud Firestore",
                            style = MaterialTheme.typography.labelSmall,
                            color = ext.subtleText
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Testing / Admin Quick Login Card (Name + Password: Learnx27)
            var testName by remember { mutableStateOf("") }
            var testPassword by remember { mutableStateOf("") }
            var showTestPw by remember { mutableStateOf(false) }
            var testLoginErr by remember { mutableStateOf<String?>(null) }

            GlassCard(
                cornerRadius = 22.dp,
                borderColor = SaffronGold.copy(alpha = 0.55f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Filled.Key, contentDescription = null, tint = SaffronGold, modifier = Modifier.size(18.dp))
                        Text(
                            text = "Test / Admin Login",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 15.sp,
                            color = WarmGold
                        )
                    }
                    Text(
                        text = "सिर्फ टेस्टिंग व एडमिन चेक के लिए (अपना नाम और पासवर्ड डालें)",
                        fontFamily = DevanagariFontFamily,
                        fontSize = 11.5.sp,
                        color = ext.subtleText,
                        textAlign = TextAlign.Center
                    )
                    OutlinedTextField(
                        value = testName,
                        onValueChange = { testName = it; testLoginErr = null },
                        label = { Text("Your Name") },
                        leadingIcon = { Icon(Icons.Filled.Person, null, modifier = Modifier.size(18.dp)) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = testPassword,
                        onValueChange = { testPassword = it; testLoginErr = null },
                        label = { Text("Testing Password") },
                        leadingIcon = { Icon(Icons.Filled.Key, null, modifier = Modifier.size(18.dp)) },
                        trailingIcon = {
                            IconButton(onClick = { showTestPw = !showTestPw }) {
                                Icon(
                                    if (showTestPw) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                    contentDescription = "Toggle password visibility"
                                )
                            }
                        },
                        visualTransformation = if (showTestPw) VisualTransformation.None else PasswordVisualTransformation(),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (!testLoginErr.isNullOrBlank()) {
                        Text(
                            text = testLoginErr.orEmpty(),
                            color = RoseAlert,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Button(
                        onClick = {
                            val cleanName = testName.trim()
                            when {
                                cleanName.isEmpty() -> testLoginErr = "Please enter your name."
                                testPassword.trim() != "Learnx27" -> testLoginErr = "Incorrect password."
                                else -> {
                                    testLoginErr = null
                                    onTestLogin(cleanName)
                                }
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SaffronGold,
                            contentColor = Color(0xFF1F1200)
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Text("Enter App (Testing)", fontWeight = FontWeight.ExtraBold)
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(EmeraldNeon))
                Text(
                    text = "Works offline with Room cache • Auto-syncs when online",
                    style = MaterialTheme.typography.labelSmall,
                    color = ext.subtleText
                )
            }
        }
    }
}
