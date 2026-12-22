package com.carautomation.app.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** A user-defined flow. Enabled flows run automatically when Android Auto connects. */
@Serializable
data class AutomationFlow(
    val id: Long,
    val name: String,
    val enabled: Boolean = true,
    val actions: List<FlowAction> = emptyList()
)

/** One step in a flow. */
@Serializable
sealed class FlowAction {
    abstract val label: String

    @Serializable
    @SerialName("notify")
    data class Notify(val title: String, val message: String) : FlowAction() {
        override val label get() = "Notify: $title"
    }

    @Serializable
    @SerialName("volume")
    data class SetMediaVolume(val percent: Int) : FlowAction() {
        override val label get() = "Media volume: $percent%"
    }

    @Serializable
    @SerialName("media")
    data class MediaControl(val command: MediaCommand) : FlowAction() {
        override val label get() = "Media: ${command.name.lowercase()}"
    }

    @Serializable
    @SerialName("navigate")
    data class Navigate(val destination: String) : FlowAction() {
        override val label get() = "Navigate to: $destination"
    }

    @Serializable
    @SerialName("open_app")
    data class OpenApp(val packageName: String) : FlowAction() {
        override val label get() = "Open app: $packageName"
    }

    @Serializable
    @SerialName("vibrate")
    data class Vibrate(val millis: Long) : FlowAction() {
        override val label get() = "Vibrate ${millis}ms"
    }

    @Serializable
    @SerialName("delay")
    data class Delay(val millis: Long) : FlowAction() {
        override val label get() = "Wait ${millis}ms"
    }
}

@Serializable
enum class MediaCommand { PLAY, PAUSE, NEXT, PREVIOUS }
