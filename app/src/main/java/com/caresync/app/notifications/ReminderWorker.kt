package com.caresync.app.notifications

import android.Manifest
import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.caresync.app.R
import com.caresync.app.data.CareSyncRepository
import com.caresync.app.domain.CycleCalculator
import java.time.LocalDate
import java.util.concurrent.TimeUnit

class ReminderWorker(
    private val appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val repository = CareSyncRepository(appContext)
        val profile = repository.profile.value
        if (!profile.remindersEnabled || !profile.onboardingCompleted) {
            return Result.success()
        }

        val today = LocalDate.now()
        val snapshot = CycleCalculator.snapshotForDate(profile, today)

        val notification = buildReminderMessage(
            partnerName = profile.partnerName,
            discreet = profile.discreetMode,
            daysUntilPeriod = snapshot.daysUntilNextPeriod,
            daysUntilPms = snapshot.daysUntilPms,
            upcomingDate = profile.importantDates
                .map { it to CycleCalculator.daysUntilImportantDate(it, today) }
                .firstOrNull { (_, days) -> days == 0 || days == 1 || days == 3 }
        )

        if (notification != null) {
            showNotification(notification.first, notification.second)
        }

        return Result.success()
    }

    private fun buildReminderMessage(
        partnerName: String,
        discreet: Boolean,
        daysUntilPeriod: Int,
        daysUntilPms: Int,
        upcomingDate: Pair<com.caresync.app.domain.ImportantDate, Int>?
    ): Pair<String, String>? {
        if (upcomingDate != null) {
            val (date, days) = upcomingDate
            val timing = when (days) {
                0 -> "today"
                1 -> "tomorrow"
                else -> "in $days days"
            }
            return "Important date coming up" to "${date.title} is $timing. You've got time to make it special."
        }

        return when {
            daysUntilPeriod == 2 -> {
                if (discreet) {
                    "Heads up for $partnerName" to "Low-battery rest days likely start in 2 days — great time to grab her favorite snacks."
                } else {
                    "Period starts in ~2 days" to "Good time to pre-stock $partnerName's Comfort Kit and keep plans light."
                }
            }
            daysUntilPms == 1 -> {
                if (discreet) {
                    "Extra-kindness window tomorrow" to "Lead with patience and warmth for $partnerName this week."
                } else {
                    "PMS window starts tomorrow" to "Lead with extra reassurance and low-pressure plans for $partnerName."
                }
            }
            else -> null
        }
    }

    @SuppressLint("MissingPermission")
    private fun showNotification(title: String, body: String) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                appContext,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) return
        }

        val manager = appContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channel = NotificationChannel(
            CHANNEL_ID,
            "CareSync Gentle Reminders",
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = "Discreet heads-up reminders for upcoming phases and important dates."
        }
        manager.createNotificationChannel(channel)

        val builder = NotificationCompat.Builder(appContext, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)

        NotificationManagerCompat.from(appContext).notify(NOTIFICATION_ID, builder.build())
    }

    companion object {
        private const val CHANNEL_ID = "caresync_reminders"
        private const val NOTIFICATION_ID = 4021
        private const val WORK_NAME = "caresync_daily_reminder"

        fun scheduleDaily(context: Context, enabled: Boolean) {
            val workManager = WorkManager.getInstance(context.applicationContext)
            if (!enabled) {
                workManager.cancelUniqueWork(WORK_NAME)
                return
            }

            val request = PeriodicWorkRequestBuilder<ReminderWorker>(24, TimeUnit.HOURS).build()
            workManager.enqueueUniquePeriodicWork(
                WORK_NAME,
                ExistingPeriodicWorkPolicy.KEEP,
                request
            )
        }
    }
}
