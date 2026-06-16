package com.itmbu.itmleadcell.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.telephony.TelephonyManager
import com.itmbu.itmleadcell.obj.CallRecorderManager

class CallReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {

        if (intent.action == TelephonyManager.ACTION_PHONE_STATE_CHANGED) {

            val state = intent.getStringExtra(TelephonyManager.EXTRA_STATE)

            when (state) {

                TelephonyManager.EXTRA_STATE_OFFHOOK -> {
                    // Call started
                    CallRecorderManager.start(context)
                }

                TelephonyManager.EXTRA_STATE_IDLE -> {
                    // Call ended
                    val filePath = CallRecorderManager.stop()

                    filePath?.let {
                        uploadToServer(context, it)
                    }
                }
            }
        }
    }

    private fun uploadToServer(context: Context, it: String) {

    }
}