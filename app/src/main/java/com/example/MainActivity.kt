package com.example

import android.content.Intent
import android.content.res.Configuration
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import com.example.data.SaliganAppContainer
import com.example.media.VideoPlaybackService
import com.example.notifications.InactivityReminderScheduler
import com.example.ui.SaliganApp
import com.example.ui.theme.LocalIsSaliganDark
import com.example.ui.theme.SaliganTheme
import com.example.ui.theme.TextSizePreference
import com.example.ui.theme.ThemePreference
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking

class MainActivity : ComponentActivity() {
    private val appContainer by lazy { SaliganAppContainer(applicationContext) }
    private var requestedOpenRoute by mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        configureAppCheck(this, intent)

        val initialSettings = runBlocking(Dispatchers.IO) {
            appContainer.repository.getSettingsOnce()
        }
        val initialThemePref = runCatching { ThemePreference.valueOf(initialSettings.themePreference) }
            .getOrDefault(ThemePreference.DARK)
        val initialIsDark = when (initialThemePref) {
            ThemePreference.DARK -> true
            ThemePreference.LIGHT -> false
            ThemePreference.SYSTEM ->
                (resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES
        }

        applyWindowTheme(initialIsDark)
        InactivityReminderScheduler.createChannel(applicationContext)
        requestedOpenRoute = intent?.getStringExtra(VideoPlaybackService.EXTRA_OPEN_ROUTE)

        setContent {
            val settings by appContainer.repository.observeSettings()
                .collectAsStateWithLifecycle(initialValue = initialSettings)
            val themePref = runCatching { ThemePreference.valueOf(settings.themePreference) }
                .getOrDefault(ThemePreference.DARK)
            val textSizePref = runCatching { TextSizePreference.valueOf(settings.textSizePreference) }
                .getOrDefault(TextSizePreference.MEDIUM)

            SaliganTheme(
                themePreference = themePref,
                textSizePreference = textSizePref
            ) {
                val isDark = LocalIsSaliganDark.current
                LaunchedEffect(isDark) {
                    applyWindowTheme(isDark)
                }
                SaliganApp(
                    container = appContainer,
                    requestedOpenRoute = requestedOpenRoute,
                    onConsumeOpenRoute = { requestedOpenRoute = null }
                )
            }
        }
    }

    private fun applyWindowTheme(isDark: Boolean) {
        window.decorView.setBackgroundColor(
            if (isDark) 0xFF060C1A.toInt() else 0xFFF6F8FC.toInt()
        )
        val style = if (isDark) {
            SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        } else {
            SystemBarStyle.light(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT)
        }
        enableEdgeToEdge(
            statusBarStyle = style,
            navigationBarStyle = style
        )
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        requestedOpenRoute = intent.getStringExtra(VideoPlaybackService.EXTRA_OPEN_ROUTE)
    }

    override fun onResume() {
        super.onResume()
        InactivityReminderScheduler.cancelShownNotification(applicationContext)
        lifecycleScope.launch {
            appContainer.streakPetStore.refreshForToday()
            appContainer.repository.recordAppOpened()
            val settings = appContainer.repository.getSettingsOnce()
            if (settings.reminderEnabled) {
                InactivityReminderScheduler.schedulePeriodicCheck(applicationContext)
            }
        }
    }
}
