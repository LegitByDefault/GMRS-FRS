package com.gmrsfrs

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.gmrsfrs.reference.Channel
import com.gmrsfrs.reference.ChannelPlan

private enum class AppSection { HOME, RADIO, GMRS, FRS, CPS }

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { GmrsFrsApp() }
    }
}

@Composable
private fun GmrsFrsApp() {
    var section by remember { mutableStateOf(AppSection.HOME) }
    MaterialTheme {
        Scaffold(
            bottomBar = {
                NavigationBar {
                    listOf(AppSection.HOME, AppSection.RADIO, AppSection.GMRS, AppSection.FRS, AppSection.CPS).forEach { item ->
                        NavigationBarItem(
                            selected = section == item,
                            onClick = { section = item },
                            icon = {},
                            label = { Text(item.name) }
                        )
                    }
                }
            }
        ) { padding ->
            Surface(modifier = Modifier.fillMaxSize().padding(padding)) {
                when (section) {
                    AppSection.RADIO -> com.gmrsfrs.radio.RadioSimulatorScreen()
                    AppSection.HOME -> HomeScreen(
                        onGmrs = { section = AppSection.GMRS },
                        onFrs = { section = AppSection.FRS },
                        onCps = { section = AppSection.CPS },
                        onRadio = { section = AppSection.RADIO }
                    )
                    AppSection.GMRS -> ChannelScreen("GMRS", ChannelPlan.gmrs)
                    AppSection.FRS -> ChannelScreen("FRS", ChannelPlan.frs)
                    AppSection.CPS -> CpsLandingScreen()
                }
            }
        }
    }
}

@Composable
private fun HomeScreen(onGmrs: () -> Unit, onFrs: () -> Unit, onCps: () -> Unit, onRadio: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("GMRS / FRS", style = MaterialTheme.typography.headlineLarge)
        Text("Radio communications reference, programming education, and simulation.")
        Button(onClick = onRadio, modifier = Modifier.fillMaxWidth()) { Text("Radio simulator") }
        Button(onClick = onGmrs, modifier = Modifier.fillMaxWidth()) { Text("GMRS channel reference") }
        Button(onClick = onFrs, modifier = Modifier.fillMaxWidth()) { Text("FRS channel reference") }
        Button(onClick = onCps, modifier = Modifier.fillMaxWidth()) { Text("CPS workspace") }
        Text("Initial development build", style = MaterialTheme.typography.labelMedium)
    }
}

@Composable
private fun ChannelScreen(title: String, channels: List<Channel>) {
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("$title channel plan", style = MaterialTheme.typography.headlineMedium)
        Text(
            if (title == "FRS") "22 simplex channels · ERP limits vary by channel group"
            else "30 GMRS allocations · station permissions and power vary by channel",
            style = MaterialTheme.typography.bodyMedium
        )
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(channels) { channel -> ChannelCard(channel, title == "FRS") }
        }
    }
}

@Composable
private fun ChannelCard(channel: Channel, isFrs: Boolean) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("CH ${channel.number}", style = MaterialTheme.typography.titleMedium)
            Text("${"%.4f".format(channel.rxMHz)} MHz")
            if (!isFrs && channel.repeaterTxMHz != null) {
                Text("Repeater transmit: ${"%.4f".format(channel.repeaterTxMHz)} MHz")
            }
            Text(
                if (isFrs) "FRS maximum ERP: ${channel.maximumFrsErpWatts} W"
                else if (channel.maximumGmrsPowerWatts == null) "GMRS main-channel limits are station-specific: 50 W mobile/repeater/base; 15 W fixed (§95.1767)"
                else "GMRS category: ${channel.channelClass.name.replace('_', ' ')} · Max ${channel.maximumGmrsPowerWatts} W ${channel.gmrsPowerUnit}"
            )
            if (!isFrs) {
                Text("Permitted station types: ${channel.gmrsTransmitStationTypes.joinToString { it.name.lowercase() }}")
            }
        }
    }
}

@Composable
private fun CpsLandingScreen() {
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Universal CPS", style = MaterialTheme.typography.headlineMedium)
        Text("Landscape programming workspace foundation")
        Text("Planned grid: Location · RX · TX · Duplex · Offset · Tone Mode · TX/RX CTCSS · TX/RX DCS · Polarity · Bandwidth · Power · Scan · Comment")
        Text("Radio-profile and FCC-rule validation will be applied separately.")
    }
}
