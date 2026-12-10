package com.example.notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import androidx.work.CoroutineWorker
import com.example.MainActivity
import com.example.R
import com.example.data.local.SaliganDatabase
import com.example.data.repository.ReminderFrequency
import com.example.data.repository.SaliganRepository
import com.example.domain.ExamCountdown
import java.util.Calendar
import java.util.concurrent.TimeUnit

object InactivityReminderScheduler {
    const val CHANNEL_ID = "saligan_inactivity_reminders"
    const val NOTIFICATION_ID = 4201
    private const val UNIQUE_WORK_NAME = "saligan_inactivity_check"

    fun createChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Study Reminders",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Offline reminders when you have been away from Saligan."
            }
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(channel)
        }
    }

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun schedulePeriodicCheck(context: Context) {
        createChannel(context)
        val request = PeriodicWorkRequestBuilder<InactivityReminderWorker>(1, TimeUnit.HOURS)
            .build()
        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            UNIQUE_WORK_NAME,
            ExistingPeriodicWorkPolicy.UPDATE,
            request
        )
    }

    fun cancelPeriodicCheck(context: Context) {
        WorkManager.getInstance(context).cancelUniqueWork(UNIQUE_WORK_NAME)
    }

    fun cancelShownNotification(context: Context) {
        NotificationManagerCompat.from(context).cancel(NOTIFICATION_ID)
    }

    fun buildFriendlyMessage(
        daysAway: Int,
        daysUntilExam: Int,
        weakAreaTitle: String,
        seed: Long = System.currentTimeMillis()
    ): Pair<String, String> {
        val awayLabel = if (daysAway <= 1) "a little while" else "$daysAway days"
        val variant = (seed / 1000L).toInt().mod(3)
        val title = when (variant) {
            0 -> "$daysUntilExam days until the BLEPT"
            1 -> "Time for a quick Saligan review"
            else -> "Keep your Social Studies momentum"
        }
        val body = when (variant) {
            0 -> if (daysAway >= 1) {
                "$awayLabel since your last review. $weakAreaTitle is a good place to restart."
            } else {
                "Your $weakAreaTitle review is ready whenever you have 10 minutes ($daysUntilExam days to exam)."
            }
            1 -> "$weakAreaTitle needs attention — $daysUntilExam days left until March 21, 2027."
            else -> "It has been $awayLabel since your last session. Try a short $weakAreaTitle drill today ($daysUntilExam days to exam)."
        }
        return title to body
    }

    fun showReminderNotification(
        context: Context,
        daysAway: Int,
        daysUntilExam: Int,
        weakAreaTitle: String
    ): Boolean {
        if (!hasNotificationPermission(context)) return false
        createChannel(context)

        val (title, body) = buildFriendlyMessage(
            daysAway = daysAway,
            daysUntilExam = daysUntilExam,
            weakAreaTitle = weakAreaTitle
        )

        val launchIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra("open_route", "home")
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            1001,
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_saligan_notification)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, notification)
        return true
    }
}

class InactivityReminderWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val db = SaliganDatabase.getInstance(applicationContext)
        val repository = SaliganRepository(db.saliganDao())
        val settings = repository.getSettingsOnce()

        if (!settings.reminderEnabled) {
            return Result.success()
        }

        val now = System.currentTimeMillis()
        val dayMs = TimeUnit.DAYS.toMillis(1)
        val elapsedSinceOpen = now - settings.lastOpenedAt
        val requiredAwayMs = settings.reminderAwayDays * dayMs

        if (elapsedSinceOpen < requiredAwayMs) {
            return Result.success()
        }

        val cal = Calendar.getInstance().apply { timeInMillis = now }
        val scheduledToday = Calendar.getInstance().apply {
            timeInMillis = now
            set(Calendar.HOUR_OF_DAY, settings.reminderHour)
            set(Calendar.MINUTE, settings.reminderMinute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        // Wait until the chosen reminder time of day has arrived
        if (now < scheduledToday.timeInMillis) {
            return Result.success()
        }

        val freq = runCatching { ReminderFrequency.valueOf(settings.reminderFrequency) }
            .getOrDefault(ReminderFrequency.ONCE)

        val alreadyNotifiedThisAbsence = settings.lastNotifiedAt >= settings.lastOpenedAt
        val shouldFire = when (freq) {
            ReminderFrequency.ONCE -> !alreadyNotifiedThisAbsence
            ReminderFrequency.EVERY_2_DAYS -> {
                !alreadyNotifiedThisAbsence || (now - settings.lastNotifiedAt >= 2 * dayMs)
            }
        }

        // Also avoid firing multiple times on the same calendar day
        val notifiedToday = if (settings.lastNotifiedAt > 0L) {
            val prev = Calendar.getInstance().apply { timeInMillis = settings.lastNotifiedAt }
            prev.get(Calendar.YEAR) == cal.get(Calendar.YEAR) &&
                prev.get(Calendar.DAY_OF_YEAR) == cal.get(Calendar.DAY_OF_YEAR)
        } else false

        if (shouldFire && !notifiedToday) {
            val daysAway = TimeUnit.MILLISECONDS.toDays(elapsedSinceOpen).toInt().coerceAtLeast(1)
            val daysUntilExam = ExamCountdown.daysUntilExam(now)
            val weakArea = repository.computeTopWeakAreaOnce()?.domain?.shortTitle ?: "Social Studies"

            val shown = InactivityReminderScheduler.showReminderNotification(
                context = applicationContext,
                daysAway = daysAway,
                daysUntilExam = daysUntilExam,
                weakAreaTitle = weakArea
            )
            if (shown) {
                repository.markNotificationSent(now)
            }
        }

        return Result.success()
    }
}
