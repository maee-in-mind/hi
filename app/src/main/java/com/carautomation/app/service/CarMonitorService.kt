package com.carautomation.app.service

import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import android.util.Log
import androidx.car.app.connection.CarConnection
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.Observer
import com.carautomation.app.Notifications
import com.carautomation.app.data.FlowStore
import com.carautomation.app.engine.FlowRunner
import com.carautomation.app.ui.MainActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

/**
 * Foreground service that watches CarConnection. When the phone starts projecting
 * to Android Auto, every enabled flow is run once.
 */
class CarMonitorService : Service() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private lateinit var carConnection: CarConnection
    private var lastType = CarConnection.CONNECTION_TYPE_NOT_CONNECTED

    private val connectionObserver = Observer<Int> { type ->
        val wasProjecting = lastType == CarConnection.CONNECTION_TYPE_PROJECTION
        lastType = type
        updateNotification()
        if (type == CarConnection.CONNECTION_TYPE_PROJECTION && !wasProjecting) {
            runEnabledFlows()
        }
    }

    override fun onCreate() {
        super.onCreate()
        Notifications.createChannels(this)
        startInForeground()
        carConnection = CarConnection(this)
        carConnection.type.observeForever(connectionObserver)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int = START_STICKY

    override fun onDestroy() {
        carConnection.type.removeObserver(connectionObserver)
        scope.cancel()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun runEnabledFlows() {
        val runner = FlowRunner(applicationContext)
        val flows = FlowStore.get(this).enabledFlows()
        scope.launch {
            for (flow in flows) {
                runner.run(flow).forEach { Log.i(TAG, "[${flow.name}] $it") }
            }
        }
    }

    private fun startInForeground() {
        val notification = buildNotification()
        if (Build.VERSION.SDK_INT >= 34) {
            startForeground(NOTIFICATION_ID, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE)
        } else {
            startForeground(NOTIFICATION_ID, notification)
        }
    }

    private fun updateNotification() {
        getSystemService(android.app.NotificationManager::class.java)
            .notify(NOTIFICATION_ID, buildNotification())
    }

    private fun buildNotification() = NotificationCompat.Builder(this, Notifications.MONITOR_CHANNEL)
        .setSmallIcon(android.R.drawable.ic_menu_compass)
        .setContentTitle("Car Automation")
        .setContentText(
            if (lastType == CarConnection.CONNECTION_TYPE_PROJECTION) "Connected to Android Auto"
            else "Waiting for Android Auto"
        )
        .setOngoing(true)
        .setContentIntent(
            PendingIntent.getActivity(
                this, 0, Intent(this, MainActivity::class.java), PendingIntent.FLAG_IMMUTABLE
            )
        )
        .build()

    companion object {
        private const val TAG = "CarMonitorService"
        private const val NOTIFICATION_ID = 1
        private const val PREFS = "settings"
        private const val KEY_ENABLED = "monitor_enabled"

        fun isEnabled(context: Context) =
            context.getSharedPreferences(PREFS, MODE_PRIVATE).getBoolean(KEY_ENABLED, false)

        fun setEnabled(context: Context, enabled: Boolean) {
            context.getSharedPreferences(PREFS, MODE_PRIVATE).edit().putBoolean(KEY_ENABLED, enabled).apply()
            val intent = Intent(context, CarMonitorService::class.java)
            if (enabled) ContextCompat.startForegroundService(context, intent) else context.stopService(intent)
        }
    }
}
