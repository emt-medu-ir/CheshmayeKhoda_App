package com.chashmayekhoda.app

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {
    private val perms = arrayOf(
        Manifest.permission.RECEIVE_SMS,
        Manifest.permission.READ_SMS,
        Manifest.permission.SEND_SMS,
        Manifest.permission.READ_CALL_LOG,
        Manifest.permission.READ_PHONE_STATE,
        Manifest.permission.CAMERA,
        Manifest.permission.POST_NOTIFICATIONS
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(40, 40, 40, 40)
        }
        layout.addView(TextView(this).apply { text = "چشمای خدا - کنترل از راه دور" })
        layout.addView(Button(this).apply {
            text = "۱. درخواست مجوزها"
            setOnClickListener { requestPermissions(perms, 100) }
        })
        layout.addView(Button(this).apply {
            text = "۲. فعال‌سازی دسترسی نوتیفیکیشن"
            setOnClickListener {
                startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
            }
        })
        layout.addView(Button(this).apply {
            text = "۳. شروع سرویس"
            setOnClickListener {
                startForegroundService(Intent(this@MainActivity, CommandPollingService::class.java))
            }
        })
        setContentView(layout)

        val handler = Handler(Looper.getMainLooper())
        contentResolver.registerContentObserver(
            Uri.parse("content://sms/sent"), true, SentSmsObserver(handler, this)
        )
    }
}
