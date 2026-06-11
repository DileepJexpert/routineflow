package com.dosemate.app.reminders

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
import com.dosemate.app.MainActivity
import com.dosemate.app.R
import com.dosemate.app.data.DoseLog
import com.dosemate.app.data.Medication
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

object NotificationHelper {

    private const val CHANNEL_ID = "med_reminders"

    fun createChannel(context: Context) {
        val channel = NotificationChannel(
            CHANNEL_ID,
            context.getString(R.string.notification_channel_name),
            NotificationManager.IMPORTANCE_HIGH
        )
        channel.description = context.getString(R.string.notification_channel_desc)
        context.getSystemService(NotificationManager::class.java)
            .createNotificationChannel(channel)
    }

    fun notificationId(medicationId: Long, minuteOfDay: Int): Int =
        (medicationId * 1441 + minuteOfDay).toInt()

    fun showDoseReminder(
        context: Context,
        medication: Medication,
        epochDay: Long,
        minuteOfDay: Int
    ) {
        createChannel(context)
        val time = LocalTime.of(minuteOfDay / 60, minuteOfDay % 60)
            .format(DateTimeFormatter.ofLocalizedTime(FormatStyle.SHORT))
        val id = notificationId(medication.id, minuteOfDay)

        val contentIntent = PendingIntent.getActivity(
            context,
            id,
            Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(context.getString(R.string.notification_title, medication.name))
            .setContentText(
                context.getString(R.string.notification_text, medication.dosage, time)
            )
            .setContentIntent(contentIntent)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .addAction(
                0,
                context.getString(R.string.mark_taken),
                actionIntent(context, medication.id, epochDay, minuteOfDay, DoseLog.STATUS_TAKEN)
            )
            .addAction(
                0,
                context.getString(R.string.mark_skipped),
                actionIntent(context, medication.id, epochDay, minuteOfDay, DoseLog.STATUS_SKIPPED)
            )
            .build()

        if (Build.VERSION.SDK_INT < 33 ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
            PackageManager.PERMISSION_GRANTED
        ) {
            NotificationManagerCompat.from(context).notify(id, notification)
        }
    }

    private fun actionIntent(
        context: Context,
        medicationId: Long,
        epochDay: Long,
        minuteOfDay: Int,
        status: String
    ): PendingIntent {
        val requestCode = notificationId(medicationId, minuteOfDay) * 2 +
            if (status == DoseLog.STATUS_TAKEN) 0 else 1
        return PendingIntent.getBroadcast(
            context,
            requestCode,
            Intent(context, DoseActionReceiver::class.java)
                .putExtra(DoseActionReceiver.EXTRA_MEDICATION_ID, medicationId)
                .putExtra(DoseActionReceiver.EXTRA_EPOCH_DAY, epochDay)
                .putExtra(DoseActionReceiver.EXTRA_MINUTE_OF_DAY, minuteOfDay)
                .putExtra(DoseActionReceiver.EXTRA_STATUS, status),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }
}
