package com.itmbu.itmleadcell.service

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.app.Service.START_NOT_STICKY
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat.startForeground
import androidx.core.content.ContextCompat.getSystemService
import com.itmbu.itmleadcell.R
import com.itmbu.itmleadcell.SearchLeadActivity
import com.itmbu.itmleadcell.ViewLeadActivity

class IncomingCallService : Service() {

    override fun onStartCommand(
        intent: Intent?,
        flags: Int,
        startId: Int
    ): Int {

        val number = intent?.getStringExtra("number") ?: ""
        val leadName = intent?.getStringExtra("lead_name") ?: ""

        showNotification(number, leadName)

        return START_NOT_STICKY
    }

    private fun showNotification(
        number: String,
        leadName: String
    ) {

        val channelId = "incoming_call_channel"

        val manager =
            getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {

            val channel = NotificationChannel(
                channelId,
                "Incoming Call",
                NotificationManager.IMPORTANCE_HIGH
            )

            manager.createNotificationChannel(channel)
        }

        val openIntent = Intent(this, SearchLeadActivity::class.java).apply {

            putExtra("mobile", number)

            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }

        val pendingIntent = PendingIntent.getActivity(
            this,
            101,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(this, channelId)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle("Incoming Lead")
            .setContentText("$leadName ($number)")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_CALL)
            .setFullScreenIntent(pendingIntent, true)
            .setContentIntent(pendingIntent)
            .build()

        startForeground(11, notification)
    }

    override fun onBind(intent: Intent?): IBinder? = null
}