package com.carautomation.app.ui

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.carautomation.app.Notifications
import com.carautomation.app.data.FlowStore
import com.carautomation.app.engine.FlowRunner
import com.carautomation.app.service.CarMonitorService
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Notifications.createChannels(this)
        setContent { MaterialTheme { App() } }
    }
}

@Composable
private fun App() {
    var creating by remember { mutableStateOf(false) }
    if (creating) FlowBuilderScreen(onDone = { creating = false })
    else FlowListScreen(onCreate = { creating = true })
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FlowListScreen(onCreate: () -> Unit) {
    val context = LocalContext.current
    val store = remember { FlowStore.get(context) }
    val flows by store.flows.collectAsState()
    val scope = rememberCoroutineScope()
    var monitoring by remember { mutableStateOf(CarMonitorService.isEnabled(context)) }
    var log by remember { mutableStateOf<List<String>>(emptyList()) }

    // Monitoring works either way; if denied, flow notifications just won't be shown.
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) {
        CarMonitorService.setEnabled(context, true)
        monitoring = true
    }

    Scaffold(topBar = { TopAppBar(title = { Text("Car Automation") }) }) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).padding(16.dp)) {
            Card(Modifier.fillMaxWidth()) {
                Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Run flows on Android Auto connect", style = MaterialTheme.typography.titleMedium)
                        Text(
                            if (monitoring) "Monitoring is on" else "Monitoring is off",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                    Switch(checked = monitoring, onCheckedChange = { on ->
                        if (on && Build.VERSION.SDK_INT >= 33) {
                            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        } else {
                            CarMonitorService.setEnabled(context, on)
                            monitoring = on
                        }
                    })
                }
            }

            Row(
                Modifier.fillMaxWidth().padding(vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Flows", style = MaterialTheme.typography.titleLarge)
                Button(onClick = onCreate) { Text("New flow") }
            }

            LazyColumn(Modifier.weight(1f)) {
                items(flows, key = { it.id }) { flow ->
                    FlowCard(
                        flow = flow,
                        onToggle = { store.setEnabled(flow.id, it) },
                        onRun = { scope.launch { log = FlowRunner(context).run(flow) } },
                        onDelete = { store.delete(flow.id) }
                    )
                }
            }

            if (log.isNotEmpty()) {
                Text("Last run", style = MaterialTheme.typography.titleSmall)
                log.forEach { Text(it, style = MaterialTheme.typography.bodySmall) }
            }
        }
    }
}
