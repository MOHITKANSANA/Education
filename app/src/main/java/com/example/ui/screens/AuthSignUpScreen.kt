package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import coil.compose.AsyncImage
import com.example.R
import com.example.core.GoogleSignInButton
import com.example.core.attemptAutoSignIn
import com.example.ui.components.GlassCard
import com.example.ui.theme.*

@Composable
fun AuthSignUpScreen(
    onAuthSuccess: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val ext = LocalSuperEduColors.current
    val isInspection = LocalInspectionMode.current
    val previewCrest = if (isInspection) painterResource(R.drawable.ic_super_ras_crest) else null

    // Silent auto sign-in for returning authorized Google accounts
    LaunchedEffect(Unit) {
        if (!isInspection) {
            attemptAutoSignIn(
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
                    if (ext.isDark) listOf(Color(0xFF070B19), DeepIndigo, ObsidianCanvas)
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
            Box(
                modifier = Modifier
                    .size(96.dp)
                    .clip(RoundedCornerShape(26.dp))
                    .border(2.dp, Brush.linearGradient(listOf(SaffronGold, ElectricCyan)), RoundedCornerShape(26.dp))
            ) {
                AsyncImage(
                    model = R.drawable.ic_super_ras_crest,
                    contentDescription = "SUPER RAS RAJASTHAN Logo",
                    placeholder = previewCrest,
                    error = previewCrest,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            Text(
                text = "SUPER RAS RAJASTHAN",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "RPSC RAS • Sainik • RMS • RIMC • JNV • Class 8–12",
                style = MaterialTheme.typography.labelLarge,
                color = SaffronGold,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(14.dp))

            Surface(
                shape = RoundedCornerShape(50),
                color = EmeraldNeon.copy(alpha = 0.16f),
                border = BorderStroke(1.dp, EmeraldNeon.copy(alpha = 0.5f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        Icons.Filled.CloudDone,
                        contentDescription = null,
                        tint = EmeraldNeon,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "Firebase Cloud Sync • Gemini AI Connected",
                        style = MaterialTheme.typography.labelSmall,
                        color = EmeraldNeon,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(26.dp))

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

                    GoogleSignInButton(
                        onAuthSuccess = {
                            errorMsg = null
                            onAuthSuccess()
                        },
                        onAuthError = { msg ->
                            errorMsg = msg
                        },
                    )

                    if (errorMsg != null) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = RoseAlert.copy(alpha = 0.14f),
                            border = BorderStroke(1.dp, RoseAlert.copy(alpha = 0.45f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = errorMsg.orEmpty(),
                                style = MaterialTheme.typography.labelSmall,
                                color = RoseAlert,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(10.dp)
                            )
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
