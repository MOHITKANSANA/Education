package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.ui.components.GlassCard
import com.example.ui.components.bounceClick
import com.example.ui.theme.*

@Composable
fun AuthSignUpScreen(
    onSignUpSubmit: (name: String, mobile: String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var mobile by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val ext = LocalSuperEduColors.current
    val previewCrest = if (LocalInspectionMode.current) painterResource(R.drawable.ic_superedu_crest) else null
    val isFormValid = name.trim().length >= 2 && mobile.length == 10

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
                    .size(92.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .border(2.dp, Brush.linearGradient(listOf(SaffronGold, ElectricCyan)), RoundedCornerShape(24.dp))
            ) {
                AsyncImage(
                    model = R.drawable.ic_superedu_crest,
                    contentDescription = "SuperEdu Logo",
                    placeholder = previewCrest,
                    error = previewCrest,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            Text(
                text = "SuperEdu PRO MAX",
                style = MaterialTheme.typography.headlineLarge,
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
                    Icon(Icons.Filled.CloudOff, contentDescription = null, tint = EmeraldNeon, modifier = Modifier.size(15.dp))
                    Text(
                        text = "Local DB Login • Firebase sync coming later",
                        style = MaterialTheme.typography.labelSmall,
                        color = EmeraldNeon,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            GlassCard(cornerRadius = 24.dp, modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "अपना अकाउंट बनाएं / लॉगिन करें",
                            fontFamily = DevanagariFontFamily,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "बस अपना नाम और 10 अंकों का मोबाइल नंबर डालें — OTP की ज़रूरत नहीं।",
                            fontFamily = DevanagariFontFamily,
                            fontSize = 12.sp,
                            color = ext.subtleText
                        )
                    }

                    OutlinedTextField(
                        value = name,
                        onValueChange = {
                            name = it
                            errorMsg = null
                        },
                        label = { Text("पूरा नाम (Full Name)") },
                        placeholder = { Text("e.g., Mohit Kansana") },
                        leadingIcon = { Icon(Icons.Filled.Person, contentDescription = "Name", tint = ElectricCyan) },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth().testTag("auth_name_input")
                    )

                    OutlinedTextField(
                        value = mobile,
                        onValueChange = { input ->
                            val digits = input.filter { it.isDigit() }.take(10)
                            mobile = digits
                            errorMsg = null
                        },
                        label = { Text("मोबाइल नंबर (Mobile Number)") },
                        placeholder = { Text("10-digit mobile number") },
                        leadingIcon = { Icon(Icons.Filled.PhoneAndroid, contentDescription = "Mobile", tint = SaffronGold) },
                        prefix = { Text("+91 ", fontWeight = FontWeight.Bold) },
                        supportingText = {
                            Text("${mobile.length}/10 digits • Saved securely on device")
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth().testTag("auth_mobile_input")
                    )

                    if (errorMsg != null) {
                        Text(
                            text = errorMsg.orEmpty(),
                            style = MaterialTheme.typography.labelSmall,
                            color = RoseAlert
                        )
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .background(
                                if (isFormValid) Brush.horizontalGradient(listOf(SaffronGold, AmberFire))
                                else Brush.horizontalGradient(listOf(Color(0xFF475569), Color(0xFF334155)))
                            )
                            .bounceClick {
                                when {
                                    name.trim().length < 2 -> errorMsg = "कृपया अपना पूरा नाम लिखें (कम से कम 2 अक्षर)"
                                    mobile.length != 10 -> errorMsg = "कृपया सही 10 अंकों का मोबाइल नंबर डालें"
                                    else -> onSignUpSubmit(name.trim(), mobile)
                                }
                            }
                            .testTag("auth_submit_btn"),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Filled.VerifiedUser, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                            Text(
                                text = "आगे बढ़ें (Continue)",
                                fontFamily = DevanagariFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = Color.White
                            )
                            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(EmeraldNeon))
                Text(
                    text = "Data stored in Room Local Database on your phone",
                    style = MaterialTheme.typography.labelSmall,
                    color = ext.subtleText
                )
            }
        }
    }
}
