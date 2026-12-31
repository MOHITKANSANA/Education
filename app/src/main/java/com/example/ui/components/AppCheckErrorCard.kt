package com.example.ui.components

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Key
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.getAppCheckDebugToken
import com.example.ui.theme.*

private const val FIREBASE_APPCHECK_URL =
    "https://console.firebase.google.com/project/gen-lang-client-0643892220/appcheck/apps"

@Composable
fun AiErrorBannerCard(
    message: String,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val ext = LocalSuperEduColors.current
    val isAppCheck = remember(message) {
        message.contains("app check", ignoreCase = true) ||
            message.contains("token", ignoreCase = true) ||
            message.contains("attestation", ignoreCase = true)
    }
    val debugToken = remember(isAppCheck) {
        if (isAppCheck) getAppCheckDebugToken(context) else null
    }
    var copied by remember { mutableStateOf(false) }

    GlassCard(
        cornerRadius = 18.dp,
        borderColor = if (isAppCheck) SaffronGold else RoseAlert,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    if (isAppCheck) Icons.Filled.Key else Icons.Filled.ErrorOutline,
                    contentDescription = null,
                    tint = if (isAppCheck) SaffronGold else RoseAlert
                )
                Text(
                    text = if (isAppCheck) "AI Setup: Add Debug Token" else "AI Request Failed",
                    color = if (isAppCheck) SaffronGold else RoseAlert,
                    fontWeight = FontWeight.ExtraBold,
                    style = MaterialTheme.typography.titleSmall
                )
            }

            if (isAppCheck) {
                Text(
                    "GitHub Debug APK par Gemini AI chalane ke liye neeche ka token copy karein → Firebase Console → App Check → Apps → (⋮) Manage debug tokens → Add debug token me paste karke Save karein, phir app restart karein.",
                    fontFamily = DevanagariFontFamily,
                    fontSize = 12.sp,
                    lineHeight = 18.sp,
                    color = MaterialTheme.colorScheme.onBackground
                )

                if (!debugToken.isNullOrBlank()) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFF0F172A),
                        border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = debugToken,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = ElectricCyan,
                            modifier = Modifier.padding(12.dp)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                clipboard.setText(AnnotatedString(debugToken))
                                copied = true
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (copied) EmeraldNeon else SaffronGold,
                                contentColor = Color(0xFF1A1000)
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f).testTag("copy_appcheck_token_btn")
                        ) {
                            Icon(
                                if (copied) Icons.Filled.Check else Icons.Filled.ContentCopy,
                                contentDescription = "Copy Debug Token",
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                if (copied) "Copied!" else "Copy Token",
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 12.sp
                            )
                        }
                        OutlinedButton(
                            onClick = {
                                runCatching {
                                    context.startActivity(
                                        Intent(Intent.ACTION_VIEW, Uri.parse(FIREBASE_APPCHECK_URL))
                                    )
                                }
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f).testTag("open_firebase_appcheck_btn")
                        ) {
                            Icon(
                                Icons.AutoMirrored.Filled.OpenInNew,
                                contentDescription = "Open Firebase Console",
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Open Console", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                } else {
                    Text(
                        "Token abhi generate nahi hua. Ek baar network ke saath AI button dabayein, ya Release build (Play Integrity/reCAPTCHA) use karein.",
                        fontFamily = DevanagariFontFamily,
                        fontSize = 12.sp,
                        color = ext.subtleText
                    )
                    OutlinedButton(
                        onClick = {
                            runCatching {
                                context.startActivity(
                                    Intent(Intent.ACTION_VIEW, Uri.parse(FIREBASE_APPCHECK_URL))
                                )
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(
                            Icons.AutoMirrored.Filled.OpenInNew,
                            contentDescription = "Open Firebase Console",
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Open Firebase App Check Console", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            Text(
                message,
                color = ext.subtleText,
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}
