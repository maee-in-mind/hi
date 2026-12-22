package com.carautomation.app.data

import android.content.Context
import com.carautomation.app.data.model.AutomationFlow
import com.carautomation.app.data.model.FlowAction
import com.carautomation.app.data.model.MediaCommand
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.serialization.json.Json
import java.io.File

/** Stores flows as JSON in app-private storage. Shared by the UI and the background service. */
class FlowStore private constructor(context: Context) {

    private val file = File(context.filesDir, "flows.json")
    private val json = Json { ignoreUnknownKeys = true; prettyPrint = true }
    private val _flows = MutableStateFlow(load())
    val flows: StateFlow<List<AutomationFlow>> = _flows.asStateFlow()

    fun enabledFlows(): List<AutomationFlow> = _flows.value.filter { it.enabled && it.actions.isNotEmpty() }

    fun add(name: String, actions: List<FlowAction>) = update { list ->
        val nextId = (list.maxOfOrNull { it.id } ?: 0L) + 1
        list + AutomationFlow(id = nextId, name = name, actions = actions)
    }

    fun setEnabled(id: Long, enabled: Boolean) = update { list ->
        list.map { if (it.id == id) it.copy(enabled = enabled) else it }
    }

    fun delete(id: Long) = update { list -> list.filterNot { it.id == id } }

    @Synchronized
    private fun update(transform: (List<AutomationFlow>) -> List<AutomationFlow>) {
        val updated = transform(_flows.value)
        file.writeText(json.encodeToString(updated))
        _flows.value = updated
    }

    private fun load(): List<AutomationFlow> {
        if (!file.exists()) return defaultFlows()
        return try {
            json.decodeFromString<List<AutomationFlow>>(file.readText())
        } catch (e: Exception) {
            emptyList()
        }
    }

    private fun defaultFlows() = listOf(
        AutomationFlow(
            id = 1,
            name = "Start driving",
            actions = listOf(
                FlowAction.SetMediaVolume(60),
                FlowAction.MediaControl(MediaCommand.PLAY),
                FlowAction.Notify("Car connected", "Drive safe!")
            )
        )
    )

    companion object {
        @Volatile private var instance: FlowStore? = null

        fun get(context: Context): FlowStore =
            instance ?: synchronized(this) {
                instance ?: FlowStore(context.applicationContext).also { instance = it }
            }
    }
}
