package com.chashmayekhoda.app

import android.app.*
import android.content.Intent
import android.os.IBinder
import androidx.core.app.NotificationCompat
import okhttp3.*
import org.json.JSONObject
import java.util.concurrent.TimeUnit

class CommandPollingService : Service() {
    private val client = OkHttpClient.Builder()
        .readTimeout(40, TimeUnit.SECONDS)
        .build()
    private var lastUpdateId = 0L
    private var running = true

    override fun onCreate() {
        super.onCreate()
        val channelId = "polling"
        val nm = getSystemService(NotificationManager::class.java)
        nm.createNotificationChannel(NotificationChannel(
            channelId, "Command Polling", NotificationManager.IMPORTANCE_LOW))
        val notif = NotificationCompat.Builder(this, channelId)
            .setContentTitle("چشمای خدا")
            .setContentText("در حال گوش دادن به دستورات...")
            .setSmallIcon(android.R.drawable.ic_menu_manage)
            .build()
        startForeground(2001, notif)
        Thread { pollLoop() }.start()
    }

    private fun pollLoop() {
        while (running) {
            try {
                val url = "https://api.telegram.org/bot${TelegramConfig.TOKEN}/getUpdates?offset=${lastUpdateId + 1}&timeout=30"
                val req = Request.Builder().url(url).build()
                client.newCall(req).execute().use { resp ->
                    val body = resp.body?.string() ?: return@use
                    val arr = JSONObject(body).optJSONArray("result") ?: return@use
                    for (i in 0 until arr.length()) {
                        val upd = arr.getJSONObject(i)
                        lastUpdateId = upd.getLong("update_id")
                        val msg = upd.optJSONObject("message") ?: continue
                        val chatId = msg.getJSONObject("chat").getLong("id").toString()
                        if (chatId != TelegramConfig.CHAT_ID) continue
                        val text = msg.optString("text")
                        handleCommand(text)
                    }
                }
            } catch (e: Exception) {
                Thread.sleep(5000)
            }
        }
    }

    private fun handleCommand(cmd: String) {
        when (cmd.trim()) {
            "/photo" -> CameraCommand.capture(applicationContext)
            "/ping" -> TelegramSender.send(applicationContext, "🏓 pong")
            "/status" -> TelegramSender.send(applicationContext, "✅ فعال")
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null
    override fun onDestroy() { running = false; super.onDestroy() }
}
