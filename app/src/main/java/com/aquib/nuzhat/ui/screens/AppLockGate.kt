package com.aquib.nuzhat.ui.screens

import android.app.Activity
import android.app.KeyguardManager
import android.content.Context
import android.content.ContextWrapper
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import com.aquib.nuzhat.core.security.AppLockPreferences
import com.aquib.nuzhat.core.security.WatchmanAlert
import com.aquib.nuzhat.ui.theme.AccentCyan
import com.aquib.nuzhat.ui.theme.AccentRed
import com.aquib.nuzhat.ui.theme.DarkBackground
import com.aquib.nuzhat.ui.theme.TextPrimary
import com.aquib.nuzhat.ui.theme.TextSecondary

private tailrec fun Context.findFragmentActivity(): FragmentActivity? = when (this) {
    is FragmentActivity -> this
    is ContextWrapper -> baseContext.findFragmentActivity()
    else -> null
}

/**
 * Locks the app UI behind fingerprint/face or device PIN when App Lock is enabled
 * in Settings. Also feeds failed attempts to WatchmanAlert when Watchman is on.
 */
@Composable
fun AppLockGate(content: @Composable () -> Unit) {
    val context = LocalContext.current
    val prefs = remember { AppLockPreferences(context) }
    var locked by remember { mutableStateOf(prefs.isAppLockEnabled) }
    var failureMessage by remember { mutableStateOf<String?>(null) }
    var authRunning by remember { mutableStateOf(false) }
    var failedAttempts by remember { mutableIntStateOf(0) }
    val watchmanEnabled = remember { prefs.isWatchmanEnabled }

    if (!locked) {
        content()
        return
    }

    val credentialLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        authRunning = false
        if (result.resultCode == Activity.RESULT_OK) {
            locked = false
        } else {
            failedAttempts += 1
            if (watchmanEnabled && failedAttempts >= 3) WatchmanAlert.trigger(context)
            failureMessage = "Unlock cancelled. Tap below to try again."
        }
    }

    fun launchCredentialFallback() {
        val keyguard = context.getSystemService(Context.KEYGUARD_SERVICE) as? KeyguardManager
        val intent = keyguard?.createConfirmDeviceCredentialIntent(
            "Nuzhat Locked",
            "Verify it's you to continue"
        )
        if (intent != null) {
            try {
                credentialLauncher.launch(intent)
            } catch (_: Exception) {
                failureMessage = "Device lock screen is not available. Set a PIN/pattern/fingerprint in device settings."
            }
        } else {
            failureMessage = "Set a PIN, pattern, password or fingerprint in device settings to use App Lock."
        }
    }

    fun startAuth() {
        if (authRunning) return
        authRunning = true
        failureMessage = null
        val activity = context.findFragmentActivity()
        if (activity == null) {
            authRunning = false
            failureMessage = "App Lock needs the main activity to unlock."
            return
        }
        val allowed = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            BiometricManager.Authenticators.BIOMETRIC_STRONG or
                BiometricManager.Authenticators.DEVICE_CREDENTIAL
        } else {
            BiometricManager.Authenticators.BIOMETRIC_WEAK
        }
        if (BiometricManager.from(context).canAuthenticate(allowed) != BiometricManager.BIOMETRIC_SUCCESS) {
            authRunning = false
            launchCredentialFallback()
            return
        }
        val executor = ContextCompat.getMainExecutor(context)
        val prompt = BiometricPrompt(
            activity,
            executor,
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                    authRunning = false
                    failureMessage = errString.toString().ifBlank { "Unlock failed. Try again." }
                    if (errorCode == BiometricPrompt.ERROR_LOCKOUT ||
                        errorCode == BiometricPrompt.ERROR_LOCKOUT_PERMANENT
                    ) {
                        failedAttempts += 1
                        if (watchmanEnabled && failedAttempts >= 1) WatchmanAlert.trigger(context)
                    }
                }

                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                    authRunning = false
                    locked = false
                }

                override fun onAuthenticationFailed() {
                    failedAttempts += 1
                    failureMessage = "Not recognized. Try again."
                    if (watchmanEnabled && failedAttempts >= 3) WatchmanAlert.trigger(context)
                }
            }
        )
        val builder = BiometricPrompt.PromptInfo.Builder()
            .setTitle("Nuzhat Locked")
            .setSubtitle("Unlock to continue")
            .setAllowedAuthenticators(allowed)
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) {
            builder.setNegativeButtonText("Cancel")
        }
        try {
            prompt.authenticate(builder.build())
        } catch (_: Exception) {
            authRunning = false
            launchCredentialFallback()
        }
    }

    LaunchedEffect(Unit) {
        startAuth()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier.padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = Icons.Default.Lock,
                contentDescription = "App locked",
                tint = AccentCyan,
                modifier = Modifier.size(64.dp)
            )
            Spacer(modifier = Modifier.height(18.dp))
            Text(
                text = "NUZHAT LOCKED",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace,
                letterSpacing = 2.sp,
                color = TextPrimary
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "App Lock on hai. Fingerprint, face ya device PIN se unlock karo.",
                fontSize = 13.sp,
                color = TextSecondary,
                textAlign = TextAlign.Center
            )
            failureMessage?.let { message ->
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = message,
                    fontSize = 12.sp,
                    color = AccentRed,
                    textAlign = TextAlign.Center
                )
            }
            Spacer(modifier = Modifier.height(22.dp))
            Button(
                onClick = { startAuth() },
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = AccentCyan)
            ) {
                Text("Unlock Nuzhat", color = DarkBackground, fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(4.dp))
            TextButton(
                onClick = {
                    val intent = android.content.Intent(Settings.ACTION_SECURITY_SETTINGS).apply {
                        addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                    runCatching { context.startActivity(intent) }
                }
            ) {
                Text("Device security settings", color = TextSecondary, fontSize = 12.sp)
            }
        }
    }
}
