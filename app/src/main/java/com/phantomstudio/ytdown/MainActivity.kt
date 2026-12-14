package com.phantomstudio.ytdown

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
import androidx.navigation.compose.rememberNavController
import com.phantomstudio.ytdown.ui.navigation.MainAppNavigation
import com.phantomstudio.ytdown.ui.theme.ThemeMode
import com.phantomstudio.ytdown.ui.theme.ThemePreferences
import com.phantomstudio.ytdown.ui.theme.YTDownloaderTheme

class MainActivity : ComponentActivity() {

    private var sharedLink by mutableStateOf("")

    // Theme resolved when the window was created. WebView reports
    // prefers-color-scheme from the activity theme, so a mode change needs a
    // recreate for sites like m.youtube.com to follow the in-app theme.
    private var appliedDarkTheme: Boolean? = null

    private val requestNotificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        // Notification permission granted/denied handle
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        val dark = resolveDarkTheme()
        appliedDarkTheme = dark
        setTheme(if (dark) R.style.Theme_YTDownloader else R.style.Theme_YTDownloader_Light)
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = if (dark) {
                SystemBarStyle.dark(Color.TRANSPARENT)
            } else {
                SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
            },
            navigationBarStyle = if (dark) {
                SystemBarStyle.dark(Color.TRANSPARENT)
            } else {
                SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
            }
        )
        handleIncomingIntent(intent)
        checkPermissions()

        setContent {
            val themeMode by ThemePreferences.mode.collectAsState()
            val dark = when (themeMode) {
                ThemeMode.SYSTEM -> isSystemInDarkTheme()
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
            }
            LaunchedEffect(dark) {
                if (dark != appliedDarkTheme) {
                    ThemePreferences.markBrowserThemeDirty()
                    recreate()
                }
            }
            YTDownloaderTheme(themeMode = themeMode) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val navController = rememberNavController()
                    MainAppNavigation(
                        navController = navController,
                        sharedUrl = sharedLink
                    )
                }
            }
        }
    }

    private fun resolveDarkTheme(): Boolean = when (ThemePreferences.mode.value) {
        ThemeMode.SYSTEM -> {
            val nightMode = resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK
            nightMode == Configuration.UI_MODE_NIGHT_YES
        }
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleIncomingIntent(intent)
    }

    private fun handleIncomingIntent(intent: Intent?) {
        if (intent?.action == Intent.ACTION_SEND && intent.type == "text/plain") {
            val text = intent.getStringExtra(Intent.EXTRA_TEXT) ?: ""
            if (text.isNotBlank()) {
                sharedLink = text
            }
        }
    }

    private fun checkPermissions() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                requestNotificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }
}
