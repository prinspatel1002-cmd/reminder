package com.example.remainder

import android.R
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.media.RingtoneManager
import androidx.core.app.NotificationCompat
import androidx.work.Worker
import androidx.work.WorkerParameters

class ReminderWorker(context: Context, params: WorkerParameters) : Worker(context, params) {
    override fun doWork(): Result {
        val title = getInputData().getString("title")

        // 🔔 Notification sound
        val soundUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)

        // 📱 Open app when clicked
        val intent = Intent(getApplicationContext(), MainActivity::class.java)
        val pendingIntent = PendingIntent.getActivity(
            getApplicationContext(),
            0,
            intent,
            PendingIntent.FLAG_IMMUTABLE
        )

        // 🔥 Notification design
        val builder =
            NotificationCompat.Builder(getApplicationContext(), "reminder_channel")
                .setSmallIcon(R.drawable.ic_dialog_info)
                .setContentTitle("Reminder 🔔")
                .setContentText(title)
                .setStyle(
                    NotificationCompat.BigTextStyle()
                        .bigText("Reminder: " + title + "\nDon't forget this task!")
                )
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setSound(soundUri)
                .setVibrate(longArrayOf(0, 500, 1000))
                .setContentIntent(pendingIntent)
                .setAutoCancel(true)

        val manager =
            getApplicationContext().getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        manager.notify(System.currentTimeMillis().toInt(), builder.build())

        return Result.success()
    }
}