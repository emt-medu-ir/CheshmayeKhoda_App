package com.chashmayekhoda.app

import android.content.*
import android.telephony.TelephonyManager
import java.text.SimpleDateFormat
import java.util.Date

class CallReceiver : BroadcastReceiver() {
    companion object {
        var callStartTime: Long = 0
        var incomingNumber: String? = null
        var wasOutgoing = false
        var lastState: Int = TelephonyManager.CALL_STATE_IDLE
    }

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_NEW_OUTGOING_CALL) {
            wasOutgoing = true
            incomingNumber = intent.getStringExtra(Intent.EXTRA_PHONE_NUMBER)
            return
        }

        val stateStr = intent.getStringExtra(TelephonyManager.EXTRA_STATE) ?: return
        val number = intent.getStringExtra(TelephonyManager.EXTRA_INCOMING_NUMBER) ?: incomingNumber

        val state = when (stateStr) {
            TelephonyManager.EXTRA_STATE_RINGING -> TelephonyManager.CALL_STATE_RINGING
            TelephonyManager.EXTRA_STATE_OFFHOOK -> TelephonyManager.CALL_STATE_OFFHOOK
            TelephonyManager.EXTRA_STATE_IDLE -> TelephonyManager.CALL_STATE_IDLE
            else -> return
        }

        when (state) {
            TelephonyManager.CALL_STATE_RINGING -> {
                incomingNumber = number
                wasOutgoing = false
                lastState = state
            }
            TelephonyManager.CALL_STATE_OFFHOOK -> {
                if (lastState == TelephonyManager.CALL_STATE_RINGING) {
                    wasOutgoing = false
                } else if (lastState == TelephonyManager.CALL_STATE_IDLE) {
                    wasOutgoing = true
                }
                callStartTime = System.currentTimeMillis()
                lastState = state
            }
            TelephonyManager.CALL_STATE_IDLE -> {
                if (callStartTime != 0L) {
                    val duration = (System.currentTimeMillis() - callStartTime) / 1000
                    val time = SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(Date())
                    val type = if (wasOutgoing) "📞 تماس خروجی" else "📲 تماس ورودی"
                    val num = incomingNumber ?: "ناشناس"
                    TelegramSender.send(context,
                        "$type\nشماره: $num\n🕒 $time\n⏱ مدت: ${duration}s")
                    callStartTime = 0
                    incomingNumber = null
                }
                lastState = state
            }
        }
    }
}
