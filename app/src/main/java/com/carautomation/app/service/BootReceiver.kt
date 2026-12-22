package com.carautomation.app.service

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/** Restarts monitoring after a reboot if the user had it turned on. */
class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED && CarMonitorService.isEnabled(context)) {
            CarMonitorService.setEnabled(context, true)
        }
    }
}
