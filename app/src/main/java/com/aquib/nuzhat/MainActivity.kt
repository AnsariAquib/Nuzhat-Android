package com.aquib.nuzhat

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.fragment.app.FragmentActivity
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
import com.aquib.nuzhat.core.security.NfcTapReader
import com.aquib.nuzhat.core.service.NuzhatService
import com.aquib.nuzhat.data.repository.SettingsRepository
import com.aquib.nuzhat.ui.NuzhatNavigation
import com.aquib.nuzhat.ui.screens.AppLockGate
import com.aquib.nuzhat.ui.theme.AppTheme
import com.aquib.nuzhat.ui.theme.NuzhatTheme
import com.aquib.nuzhat.ui.theme.enableNuzhatEdgeToEdge
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : FragmentActivity() {

    @Inject lateinit var settingsRepository: SettingsRepository

    private lateinit var nfcTapReader: NfcTapReader

    override fun onCreate(savedInstanceState: Bundle?) {
        enableNuzhatEdgeToEdge(isDarkTheme = true)
        super.onCreate(savedInstanceState)
        nfcTapReader = NfcTapReader(this)

        // Start foreground assistant service only if RECORD_AUDIO permission is granted
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) {
            NuzhatService.start(this)
        }

        setContent {
            val config by settingsRepository.llmConfig.collectAsState(
                initial = com.aquib.nuzhat.data.models.LLMConfig()
            )

            NuzhatTheme(isDarkTheme = config.isDarkMode) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = AppTheme.colors.background
                ) {
                    AppLockGate {
                        NuzhatNavigation()
                    }
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        if (::nfcTapReader.isInitialized) nfcTapReader.enable()
    }

    override fun onPause() {
        if (::nfcTapReader.isInitialized) nfcTapReader.disable()
        super.onPause()
    }

    override fun onDestroy() {
        super.onDestroy()
        // We want the foreground service to continue running even if UI is destroyed
        // to maintain wake word tracking, but we can stop it if the user wants full quit.
        // For production autonomous helper, we keep the service running in background.
    }
}

