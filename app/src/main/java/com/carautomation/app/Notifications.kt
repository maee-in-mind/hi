package com.carautomation.app

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context

object Notifications {
    const val MONITOR_CHANNEL = "car_monitor"
    const val FLOW_CHANNEL = "flow_output"

    fun createChannels(context: Context) {
        val manager = context.getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(
            NotificationChannel(MONITOR_CHANNEL, "Android Auto monitor", NotificationManager.IMPORTANCE_LOW)
        )
        manager.createNotificationChannel(
            NotificationChannel(FLOW_CHANNEL, "Flow notifications", NotificationManager.IMPORTANCE_HIGH)
        )
    }
}
