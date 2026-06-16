package com.itmbu.itmleadcell.receiver

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import android.telephony.TelephonyManager
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.itmbu.itmleadcell.R
import com.itmbu.itmleadcell.ViewLeadActivity
import com.itmbu.itmleadcell.service.IncomingCallService

class IncomingCallRece : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {

        if (intent.action == "android.intent.action.PHONE_STATE") {

            val state = intent.getStringExtra(TelephonyManager.EXTRA_STATE)

            if (state == TelephonyManager.EXTRA_STATE_RINGING) {

                val incomingNumber = intent.getStringExtra(TelephonyManager.EXTRA_INCOMING_NUMBER)

                Log.e("CALL_RECEIVER", "Incoming Number: $incomingNumber")

                incomingNumber?.let {

                    // Match lead
                    checkLeadAndShowNotification(context, it)
                }
            }
        }
    }

    private fun checkLeadAndShowNotification(
        context: Context,
        mobileNumber: String
    ) {

        // Example:
        // Replace with SQLite/API/Firebase lookup

        val leadName = "Demo Customer"

        showIncomingLeadNotification(
            context,
            mobileNumber,
            leadName
        )
    }

    private fun showIncomingLeadNotification(
        context: Context,
        number: String,
        leadName: String
    ) {

        val channelId = "incoming_lead_channel"

        val notificationManager =
            context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        // Android 8+
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {

            val channel = NotificationChannel(
                channelId,
                "Incoming Lead",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {

                lockscreenVisibility = Notification.VISIBILITY_PUBLIC
                setBypassDnd(true)
                enableVibration(true)
            }

            channel.lockscreenVisibility = Notification.VISIBILITY_PUBLIC

            notificationManager.createNotificationChannel(channel)
        }

        // Open Lead Screen
        val intent = Intent(context, ViewLeadActivity::class.java).apply {

            putExtra("mobile_number", number)

            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
        }

        val pendingIntent = PendingIntent.getActivity(
            context,
            100,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

//        val notification = NotificationCompat.Builder(context, channelId)
//            .setSmallIcon(R.drawable.ic_launcher_foreground)
//            .setContentTitle("Incoming Lead Call")
//            .setContentText("$leadName ($number)")
//            .setPriority(NotificationCompat.PRIORITY_MAX)
//            .setCategory(NotificationCompat.CATEGORY_CALL)
//            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
//            .setAutoCancel(true)
//            .setOngoing(true)
//            .setFullScreenIntent(pendingIntent, true)
//            .setContentIntent(pendingIntent)
//            .build()
//
//        notificationManager.notify(101, notification)

        val serviceIntent = Intent(context, IncomingCallService::class.java)

        serviceIntent.putExtra("number", number)
        serviceIntent.putExtra("lead_name", leadName)

        ContextCompat.startForegroundService(context, serviceIntent)
    }
}