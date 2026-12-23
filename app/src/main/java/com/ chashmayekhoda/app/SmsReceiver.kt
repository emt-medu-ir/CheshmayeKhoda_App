package com.chashmayekhoda.app

import android.content.*
import android.database.ContentObserver
import android.net.Uri
import android.os.Handler
import android.provider.Telephony
import java.text.SimpleDateFormat
import java.util.Date

class SmsReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val messages = Telephony.Sms.Intents.getMessagesFromIntent(intent)
        for (sms in messages) {
            val body = sms.messageBody
            val from = sms.originatingAddress
            val time = SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(Date())
            TelegramSender.send(context, "📩 دریافتی از $from\n🕒 $time\n\n$body")
        }
    }
}

class SentSmsObserver(handler: Handler, val context: Context) : ContentObserver(handler) {
    private var lastId = -1L

    override fun onChange(selfChange: Boolean) {
        val cursor = context.contentResolver.query(
            Uri.parse("content://sms/sent"), null, null, null, "date DESC LIMIT 1"
        )
        cursor?.use {
            if (it.moveToFirst()) {
                val id = it.getLong(it.getColumnIndexOrThrow("_id"))
                if (id != lastId) {
                    lastId = id
                    val body = it.getString(it.getColumnIndexOrThrow("body"))
                    val addr = it.getString(it.getColumnIndexOrThrow("address"))
                    val time = SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(Date())
                    TelegramSender.send(context, "📤 ارسالی به $addr\n🕒 $time\n\n$body")
                }
            }
        }
    }
}
