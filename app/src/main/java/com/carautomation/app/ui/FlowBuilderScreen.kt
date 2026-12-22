package com.carautomation.app.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.carautomation.app.data.FlowStore
import com.carautomation.app.data.model.FlowAction
import com.carautomation.app.data.model.MediaCommand

/** Each action type: a button label, a hint for the parameter field, and a parser. */
private class ActionType(val name: String, val hint: String?, val build: (String) -> FlowAction?)

private val actionTypes = listOf(
    ActionType("Notify", "Message text") { FlowAction.Notify("Car Automation", it.ifBlank { "Flow ran" }) },
    ActionType("Volume", "Percent 0-100") { it.toIntOrNull()?.let(FlowAction::SetMediaVolume) },
    ActionType("Play", null) { FlowAction.MediaControl(MediaCommand.PLAY) },
    ActionType("Pause", null) { FlowAction.MediaControl(MediaCommand.PAUSE) },
    ActionType("Next track", null) { FlowAction.MediaControl(MediaCommand.NEXT) },
    ActionType("Navigate", "Destination, e.g. Home") { it.takeIf(String::isNotBlank)?.let(FlowAction::Navigate) },
    ActionType("Open app", "Package, e.g. com.spotify.music") { it.takeIf(String::isNotBlank)?.let(FlowAction::OpenApp) },
    ActionType("Vibrate", "Milliseconds") { it.toLongOrNull()?.let(FlowAction::Vibrate) },
    ActionType("Wait", "Milliseconds") { it.toLongOrNull()?.let(FlowAction::Delay) }
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FlowBuilderScreen(onDone: () -> Unit) {
    val store = FlowStore.get(LocalContext.current)
    var name by remember { mutableStateOf("") }
    var param by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    val actions = remember { mutableStateListOf<FlowAction>() }

    Scaffold(topBar = { TopAppBar(title = { Text("New flow") }) }) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).padding(16.dp).verticalScroll(rememberScrollState())
        ) {
            OutlinedTextField(name, { name = it }, label = { Text("Flow name") }, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(16.dp))

            Text("Actions (run in order)", style = MaterialTheme.typography.titleMedium)
            if (actions.isEmpty()) Text("None yet", style = MaterialTheme.typography.bodySmall)
            actions.forEachIndexed { i, action ->
                Row {
                    Text("${i + 1}. ${action.label}", Modifier.weight(1f).padding(top = 12.dp))
                    TextButton(onClick = { actions.removeAt(i) }) { Text("Remove") }
                }
            }
            Spacer(Modifier.height(16.dp))

            OutlinedTextField(
                param, { param = it },
                label = { Text("Parameter for the action you add") },
                modifier = Modifier.fillMaxWidth()
            )
            error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            actionTypes.forEach { type ->
                OutlinedButton(
                    onClick = {
                        val action = type.build(param.trim())
                        if (action == null) {
                            error = "${type.name} needs: ${type.hint}"
                        } else {
                            actions.add(action); param = ""; error = null
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) { Text(if (type.hint != null) "Add ${type.name} (${type.hint})" else "Add ${type.name}") }
            }
            Spacer(Modifier.height(16.dp))

            Row {
                TextButton(onClick = onDone) { Text("Cancel") }
                Spacer(Modifier.weight(1f))
                Button(
                    enabled = name.isNotBlank() && actions.isNotEmpty(),
                    onClick = { store.add(name.trim(), actions.toList()); onDone() }
                ) { Text("Save") }
            }
        }
    }
}
