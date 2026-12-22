package com.carautomation.app.engine

import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.media.AudioManager
import android.net.Uri
import android.os.SystemClock
import android.os.VibrationEffect
import android.os.Vibrator
import android.view.KeyEvent
import androidx.core.app.NotificationCompat
import com.carautomation.app.Notifications
import com.carautomation.app.data.model.AutomationFlow
import com.carautomation.app.data.model.FlowAction
import com.carautomation.app.data.model.MediaCommand
import kotlinx.coroutines.delay

/** Runs a flow's actions in order and returns one log line per action. */
class FlowRunner(private val context: Context) {

    suspend fun run(flow: AutomationFlow): List<String> =
        flow.actions.map { action ->
            val result = try {
                execute(action)
            } catch (e: Exception) {
                "failed: ${e.message ?: e.javaClass.simpleName}"
            }
            "${action.label} -> $result"
        }

    private suspend fun execute(action: FlowAction): String = when (action) {
        is FlowAction.Notify -> {
            val manager = context.getSystemService(NotificationManager::class.java)
            val notification = NotificationCompat.Builder(context, Notifications.FLOW_CHANNEL)
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle(action.title)
                .setContentText(action.message)
                .setAutoCancel(true)
                .build()
            manager.notify(SystemClock.uptimeMillis().toInt(), notification)
            "ok"
        }

        is FlowAction.SetMediaVolume -> {
            val audio = context.getSystemService(AudioManager::class.java)
            val max = audio.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
            val target = (max * action.percent.coerceIn(0, 100)) / 100
            audio.setStreamVolume(AudioManager.STREAM_MUSIC, target, 0)
            "ok"
        }

        is FlowAction.MediaControl -> {
            val keyCode = when (action.command) {
                MediaCommand.PLAY -> KeyEvent.KEYCODE_MEDIA_PLAY
                MediaCommand.PAUSE -> KeyEvent.KEYCODE_MEDIA_PAUSE
                MediaCommand.NEXT -> KeyEvent.KEYCODE_MEDIA_NEXT
                MediaCommand.PREVIOUS -> KeyEvent.KEYCODE_MEDIA_PREVIOUS
            }
            val audio = context.getSystemService(AudioManager::class.java)
            audio.dispatchMediaKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, keyCode))
            audio.dispatchMediaKeyEvent(KeyEvent(KeyEvent.ACTION_UP, keyCode))
            "ok"
        }

        is FlowAction.Navigate -> {
            val uri = Uri.parse("google.navigation:q=" + Uri.encode(action.destination))
            startActivity(Intent(Intent.ACTION_VIEW, uri))
        }

        is FlowAction.OpenApp -> {
            val intent = context.packageManager.getLaunchIntentForPackage(action.packageName)
                ?: return "app not installed"
            startActivity(intent)
        }

        is FlowAction.Vibrate -> {
            val vibrator = context.getSystemService(Vibrator::class.java)
            vibrator.vibrate(VibrationEffect.createOneShot(action.millis, VibrationEffect.DEFAULT_AMPLITUDE))
            "ok"
        }

        is FlowAction.Delay -> {
            delay(action.millis)
            "ok"
        }
    }

    // Android may block activity launches from the background; the error is reported in the log.
    private fun startActivity(intent: Intent): String {
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(intent)
        return "launched"
    }
}
