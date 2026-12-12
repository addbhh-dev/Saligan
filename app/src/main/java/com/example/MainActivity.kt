package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import com.example.data.SaliganAppContainer
import com.example.data.local.AppSettingsEntity
import com.example.notifications.InactivityReminderScheduler
import com.example.ui.SaliganApp
import com.example.ui.theme.SaliganTheme
import com.example.ui.theme.TextSizePreference
import com.example.ui.theme.ThemePreference
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    private val appContainer by lazy { SaliganAppContainer(applicationContext) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        InactivityReminderScheduler.createChannel(applicationContext)

        setContent {
            val settings by appContainer.repository.observeSettings()
                .collectAsStateWithLifecycle(initialValue = AppSettingsEntity())
            val themePref = runCatching { ThemePreference.valueOf(settings.themePreference) }
                .getOrDefault(ThemePreference.DARK)
            val textSizePref = runCatching { TextSizePreference.valueOf(settings.textSizePreference) }
                .getOrDefault(TextSizePreference.MEDIUM)

            SaliganTheme(
                themePreference = themePref,
                textSizePreference = textSizePref
            ) {
                SaliganApp(container = appContainer)
            }
        }
    }

    override fun onResume() {
        super.onResume()
        InactivityReminderScheduler.cancelShownNotification(applicationContext)
        lifecycleScope.launch {
            appContainer.repository.recordAppOpened()
            val settings = appContainer.repository.getSettingsOnce()
            if (settings.reminderEnabled) {
                InactivityReminderScheduler.schedulePeriodicCheck(applicationContext)
            }
        }
    }
}
