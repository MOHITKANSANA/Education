package com.example.core

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.pm.PackageManager
import android.os.Build
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.NoCredentialException
import androidx.lifecycle.lifecycleScope
import com.example.ui.theme.AmberFire
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.SaffronGold
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential.Companion.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.auth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.security.MessageDigest

private const val AUTH_TAG = "Auth"

// Safely unwrap ContextWrapper (e.g., Compose dialogs/sheets) to host Activity
tailrec fun Context?.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

private fun resolveDefaultWebClientId(context: Context): String? {
    val resId = context.resources.getIdentifier("default_web_client_id", "string", context.packageName)
    if (resId == 0) return null
    return try {
        context.getString(resId).takeIf { it.isNotBlank() }
    } catch (_: Exception) {
        null
    }
}

fun readAppSigningSha1(context: Context): String? = runCatching {
    val pm = context.packageManager
    val sigBytes = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
        val info = pm.getPackageInfo(context.packageName, PackageManager.GET_SIGNING_CERTIFICATES)
        val signingInfo = info.signingInfo ?: return null
        val certs = if (signingInfo.hasMultipleSigners()) signingInfo.apkContentsSigners else signingInfo.signingCertificateHistory
        certs.firstOrNull()?.toByteArray()
    } else {
        @Suppress("DEPRECATION")
        val info = pm.getPackageInfo(context.packageName, PackageManager.GET_SIGNATURES)
        @Suppress("DEPRECATION")
        info.signatures?.firstOrNull()?.toByteArray()
    } ?: return null
    MessageDigest.getInstance("SHA-1").digest(sigBytes)
        .joinToString(":") { "%02X".format(it) }
}.getOrNull()

private fun formatFriendlyAuthError(
    context: Context,
    error: Throwable,
    primaryError: Throwable? = null,
    clientId: String? = null,
): String {
    val typeTag = (error as? GetCredentialException)?.type ?: error::class.java.simpleName
    val raw = error.localizedMessage ?: error.message ?: "Unknown error"
    val primaryLine = primaryError?.let {
        val pType = (it as? GetCredentialException)?.type ?: it::class.java.simpleName
        val pMsg = it.localizedMessage ?: it.message ?: "Unknown"
        "\nPrimary: [$pType] $pMsg"
    }.orEmpty()
    val sha1 = readAppSigningSha1(context) ?: "unknown"
    val expected = "58:77:01:5E:1D:81:15:C3:19:C0:84:71:F7:5C:68:2D:C6:C6:4B:79"
    val mismatchHint = if (!sha1.equals("unknown", ignoreCase = true) && !sha1.equals(expected, ignoreCase = true)) {
        "\n⚠️ APK SHA-1 ALAG HAI! Firebase me neeche wala SHA-1 add karein ya debug.keystore.base64 ke saath APK rebuild karein."
    } else {
        "\nFirebase Authentication → Sign-in method → Google ON rakhein aur Android SHA-1 check karein."
    }
    val lower = raw.lowercase()
    val header = when {
        error is NoCredentialException || "no credentials" in lower ->
            "Google Sign-In blocked / No credentials available.$mismatchHint"
        "28444" in raw || "developer" in lower || "10:" in raw || "sha" in lower || "reauth" in lower ->
            "OAuth / SHA-1 mismatch!$mismatchHint"
        "network" in lower || "unable to resolve host" in lower ->
            "Internet connection check karein aur dubara try karein."
        "app check" in lower || "attestation" in lower ->
            "Firebase App Check blocked sign-in."
        else ->
            "Sign-In Error:$mismatchHint"
    }
    val cidHint = clientId?.take(18)?.let { "\nClient: $it..." }.orEmpty()
    return "$header$primaryLine\nError: [$typeTag] $raw\nPkg: ${context.packageName}\nSHA-1: $sha1$cidHint"
}

private fun isPureUserDismiss(error: GetCredentialCancellationException): Boolean {
    val msg = (error.message ?: "").lowercase()
    if (msg.isBlank()) return false
    return ("cancelled by the user" in msg || "canceled by the user" in msg || "user cancel" in msg) &&
        "28444" !in msg && "developer" !in msg && "reauth" !in msg && "sha" !in msg && "16" !in msg
}

/**
 * Resolves the sharpest HTTPS Google profile photo from FirebaseUser or providerData.
 */
fun resolveBestGooglePhotoUrl(user: FirebaseUser?): String? {
    if (user == null) return null
    val raw = user.photoUrl?.toString()?.takeIf { it.isNotBlank() }
        ?: user.providerData.firstOrNull { it.providerId == "google.com" && it.photoUrl != null }?.photoUrl?.toString()
        ?: user.providerData.firstOrNull { it.photoUrl != null }?.photoUrl?.toString()
        ?: return null
    val httpsUrl = if (raw.startsWith("http://")) "https://${raw.removePrefix("http://")}" else raw
    return if (httpsUrl.contains("googleusercontent.com") && httpsUrl.contains("=s96-c")) {
        httpsUrl.replace("=s96-c", "=s256-c")
    } else {
        httpsUrl
    }
}

// 1. Silent Auto Sign-In on Startup (returns Job so interactive clicks can cancel it and avoid overlap)
fun attemptAutoSignIn(
    context: Context,
    credentialManager: CredentialManager,
    onAuthSuccess: (FirebaseUser) -> Unit,
    onUnauthenticated: () -> Unit,
    scope: CoroutineScope,
): Job? {
    if (FirebaseApp.getApps(context).isEmpty()) {
        onUnauthenticated()
        return null
    }
    val existing = runCatching { Firebase.auth.currentUser }.getOrNull()
    if (existing != null) {
        onAuthSuccess(existing)
        return null
    }
    val activity = context.findActivity() ?: run {
        onUnauthenticated()
        return null
    }
    val clientId = resolveDefaultWebClientId(context) ?: run {
        onUnauthenticated()
        return null
    }
    val googleIdOption = GetGoogleIdOption.Builder()
        .setFilterByAuthorizedAccounts(true)
        .setServerClientId(clientId)
        .setAutoSelectEnabled(true)
        .build()
    val request = GetCredentialRequest.Builder()
        .addCredentialOption(googleIdOption)
        .build()

    return scope.launch {
        try {
            val cred = credentialManager.getCredential(activity, request).credential
            if (cred is CustomCredential && cred.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val token = GoogleIdTokenCredential.createFrom(cred.data).idToken
                val user = withContext(NonCancellable) {
                    val result = Firebase.auth
                        .signInWithCredential(GoogleAuthProvider.getCredential(token, null))
                        .await()
                    result.user ?: Firebase.auth.currentUser
                }
                if (user != null) {
                    onAuthSuccess(user)
                } else {
                    onUnauthenticated()
                }
            } else {
                onUnauthenticated()
            }
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            onUnauthenticated()
        }
    }
}

// 2. Interactive Google Sign-In Flow using Activity lifecycleScope (survives recomposition) + full diagnostics
fun onGoogleSignInClicked(
    context: Context,
    credentialManager: CredentialManager,
    onAuthSuccess: (FirebaseUser) -> Unit,
    onAuthError: (String) -> Unit,
    onStatusUpdate: (String) -> Unit = {},
    scope: CoroutineScope,
    onAuthCancelled: (String?) -> Unit = {},
) {
    if (FirebaseApp.getApps(context).isEmpty()) {
        onAuthError("इस APK में Firebase config (app/google-services.json) नहीं है। GitHub पर latest code push करके नया APK build करें।")
        return
    }
    val existing = runCatching { Firebase.auth.currentUser }.getOrNull()
    if (existing != null) {
        onAuthSuccess(existing)
        return
    }
    val activity = context.findActivity() ?: run {
        onAuthError("Unable to launch Google Sign-In without an Activity context")
        return
    }
    val clientId = resolveDefaultWebClientId(context) ?: run {
        onAuthError("Google Sign-In client ID missing (default_web_client_id). Rebuild APK with app/google-services.json.")
        return
    }

    // Use Activity's lifecycleScope so recomposition or dialog transition cannot cancel sign-in mid-flight
    val launchScope = (activity as? ComponentActivity)?.lifecycleScope ?: scope

    val primaryRequest = GetCredentialRequest.Builder()
        .addCredentialOption(
            GetSignInWithGoogleOption.Builder(serverClientId = clientId).build()
        )
        .build()

    val fallbackRequest = GetCredentialRequest.Builder()
        .addCredentialOption(
            GetGoogleIdOption.Builder()
                .setFilterByAuthorizedAccounts(false)
                .setServerClientId(clientId)
                .setAutoSelectEnabled(false)
                .build()
        )
        .build()

    launchScope.launch {
        var primaryError: Throwable? = null
        try {
            onStatusUpdate("Google account picker khul raha hai...")
            val cred = try {
                credentialManager.getCredential(activity, primaryRequest).credential
            } catch (e: GetCredentialCancellationException) {
                if (isPureUserDismiss(e)) {
                    throw e
                }
                primaryError = e
                Log.w(AUTH_TAG, "Primary SignInWithGoogleOption returned cancel/error (${e.message}), trying fallback")
                onStatusUpdate("Trying alternate Google Sign-In...")
                credentialManager.getCredential(activity, fallbackRequest).credential
            } catch (e: GetCredentialException) {
                primaryError = e
                Log.w(AUTH_TAG, "Primary SignInWithGoogleOption failed (${e.type}: ${e.message}), trying fallback")
                onStatusUpdate("Trying alternate Google Sign-In...")
                credentialManager.getCredential(activity, fallbackRequest).credential
            }

            onStatusUpdate("Google ID mil gaya, Firebase verify ho raha hai...")
            if (cred is CustomCredential && cred.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val googleCred = GoogleIdTokenCredential.createFrom(cred.data)
                val token = googleCred.idToken
                val user = withContext(NonCancellable) {
                    val result = Firebase.auth
                        .signInWithCredential(GoogleAuthProvider.getCredential(token, null))
                        .await()
                    result.user ?: Firebase.auth.currentUser
                }
                if (user != null) {
                    onStatusUpdate("Login successful! Opening Home...")
                    onAuthSuccess(user)
                } else {
                    onAuthError("Firebase ne sign-in accept kiya par user session null aaya. App restart karke try karein.")
                }
            } else {
                onAuthError("Unexpected credential type: ${cred.type}")
            }
        } catch (e: GetCredentialCancellationException) {
            Log.w(AUTH_TAG, "Google Sign-In cancelled: ${e.type} / ${e.message}", e)
            val detail = if (isPureUserDismiss(e) && primaryError == null) {
                "Sign-in cancel hua (${e.message}). Dubara try karein."
            } else {
                formatFriendlyAuthError(context, e, primaryError, clientId)
            }
            onAuthCancelled(detail)
        } catch (e: CancellationException) {
            Log.w(AUTH_TAG, "Sign-in coroutine cancelled", e)
            onAuthCancelled("Sign-in process beech me ruk gaya. Dubara try karein.")
        } catch (e: Exception) {
            Log.e(AUTH_TAG, "Google Sign-In failed", e)
            onAuthError(formatFriendlyAuthError(context, e, primaryError, clientId))
        }
    }
}

// 3. Sign-Out Flow (clears Credential Manager inside NonCancellable before Firebase signOut)
fun signOutGoogle(
    credentialManager: CredentialManager,
    scope: CoroutineScope,
    onSignOutComplete: () -> Unit = {},
) {
    scope.launch {
        withContext(NonCancellable) {
            try {
                credentialManager.clearCredentialState(ClearCredentialStateRequest())
            } catch (e: Exception) {
                Log.w(AUTH_TAG, "Failed to clear credential state: ${e.message}")
            } finally {
                runCatching { Firebase.auth.signOut() }
                onSignOutComplete()
            }
        }
    }
}

@Composable
fun GoogleSignInButton(
    onAuthSuccess: (FirebaseUser) -> Unit,
    onAuthError: (String) -> Unit,
    onStatusUpdate: (String?) -> Unit = {},
    onBeforeLaunch: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    var isLoading by remember { mutableStateOf(false) }

    Button(
        onClick = {
            if (!isLoading) {
                onBeforeLaunch()
                isLoading = true
                onStatusUpdate("Starting Google Sign-In...")
                onGoogleSignInClicked(
                    context = context,
                    credentialManager = credentialManager,
                    onAuthSuccess = { user ->
                        isLoading = false
                        onStatusUpdate(null)
                        onAuthSuccess(user)
                    },
                    onAuthError = { msg ->
                        isLoading = false
                        onStatusUpdate(null)
                        onAuthError(msg)
                    },
                    onStatusUpdate = { status ->
                        onStatusUpdate(status)
                    },
                    scope = scope,
                    onAuthCancelled = { reason ->
                        isLoading = false
                        onStatusUpdate(null)
                        if (!reason.isNullOrBlank()) {
                            onAuthError(reason)
                        }
                    },
                )
            }
        },
        enabled = !isLoading,
        shape = RoundedCornerShape(18.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Color.White,
            contentColor = Color(0xFF0F172A),
            disabledContainerColor = Color(0xFFE2E8F0),
            disabledContentColor = Color(0xFF475569),
        ),
        border = BorderStroke(1.dp, Color(0xFFCBD5E1)),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .testTag("google_sign_in_button"),
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.size(22.dp),
                color = SaffronGold,
                strokeWidth = 2.5.dp,
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = "Signing in...",
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
            )
        } else {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(Brush.linearGradient(listOf(SaffronGold, AmberFire, ElectricCyan))),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "G",
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 16.sp,
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = "Sign in with Google",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = Color(0xFF0F172A),
            )
        }
    }
}
