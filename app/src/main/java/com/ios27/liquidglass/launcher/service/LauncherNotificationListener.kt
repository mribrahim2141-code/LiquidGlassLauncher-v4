package com.ios27.liquidglass.launcher.service

import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import com.ios27.liquidglass.launcher.data.NotificationItem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

object NotificationStore {
    private val _notifications = MutableStateFlow<List<NotificationItem>>(emptyList())
    val notifications: StateFlow<List<NotificationItem>> = _notifications.asStateFlow()

    var activeService: LauncherNotificationListener? = null

    fun updateList(items: List<NotificationItem>) {
        _notifications.value = items
    }

    fun dismiss(key: String) {
        activeService?.cancelNotification(key)
        _notifications.value = _notifications.value.filterNot { it.key == key }
    }

    fun clearAll() {
        activeService?.cancelAllNotifications()
        _notifications.value = emptyList()
    }
}

class LauncherNotificationListener : NotificationListenerService() {

    override fun onListenerConnected() {
        super.onListenerConnected()
        NotificationStore.activeService = this
        refreshNotifications()
    }

    override fun onListenerDisconnected() {
        super.onListenerDisconnected()
        NotificationStore.activeService = null
    }

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        refreshNotifications()
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification?) {
        refreshNotifications()
    }

    private fun refreshNotifications() {
        val list = runCatching { activeNotifications }.getOrNull() ?: return
        val pm = packageManager
        val mapped = list
            .filter { !it.isOngoing }
            .sortedByDescending { it.postTime }
            .take(30)
            .mapNotNull { sbn ->
                val extras = sbn.notification.extras
                val title = extras.getCharSequence("android.title")?.toString().orEmpty()
                val text = extras.getCharSequence("android.text")?.toString().orEmpty()
                if (title.isBlank() && text.isBlank()) return@mapNotNull null
                val appName = runCatching {
                    val ai = pm.getApplicationInfo(sbn.packageName, 0)
                    pm.getApplicationLabel(ai).toString()
                }.getOrDefault(sbn.packageName)
                NotificationItem(
                    key = sbn.key,
                    packageName = sbn.packageName,
                    appName = appName,
                    title = title,
                    text = text,
                    timestamp = sbn.postTime
                )
            }
        NotificationStore.updateList(mapped)
    }
}
