package com.chashmayekhoda.app

import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification

class NotifListener : NotificationListenerService() {
    override fun onNotificationPosted(sbn: StatusBarNotification) {
        val pkg = sbn.packageName ?: return
        if (pkg == packageName) return
        val title = sbn.notification.extras.getCharSequence("android.title")?.toString() ?: ""
        val text = sbn.notification.extras.getCharSequence("android.text")?.toString() ?: ""
        if (title.isNotEmpty() || text.isNotEmpty()) {
            TelegramSender.send(applicationContext, "🔔 $pkg\n$title\n$text")
        }
    }
}
