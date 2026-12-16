package com.gmrsfrs.radio

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.gmrsfrs.reference.ChannelPlan

private enum class SideKeyAction(val label: String) {
    MONITOR("Monitor"), SCAN("Scan"), HIGH_LOW("Power"), TONE("Tone")
}

@Composable
fun RadioSimulatorScreen() {
    var service by remember { mutableStateOf(RadioService.GMRS) }
    val channelList = if (service == RadioService.GMRS) ChannelPlan.gmrs.filter { it.number <= 22 } else ChannelPlan.frs
    var channelIndex by remember { mutableStateOf(14) }
    var activity by remember { mutableStateOf(RadioActivity.IDLE) }
    var repeaterMode by remember { mutableStateOf(false) }
    var scanEnabled by remember { mutableStateOf(false) }
    var monitorEnabled by remember { mutableStateOf(false) }
    var highPower by remember { mutableStateOf(true) }
    var menuOpen by remember { mutableStateOf(false) }
    var sideOne by remember { mutableStateOf(SideKeyAction.MONITOR) }
    var sideTwo by remember { mutableStateOf(SideKeyAction.SCAN) }

    val safeIndex = channelIndex.coerceIn(0, channelList.lastIndex)
    val channel = channelList[safeIndex]
    val txFrequency = if (service == RadioService.GMRS && repeaterMode && channel.repeaterTxMHz != null) channel.repeaterTxMHz else channel.txMHz
    val backlight = if (activity == RadioActivity.RECEIVING || activity == RadioActivity.TRANSMITTING || activity == RadioActivity.MENU) 1f else 0.22f

    Surface(modifier = Modifier.fillMaxSize(), color = Color(0xFF171A1D)) {
        Column(
            modifier = Modifier.fillMaxSize().padding(horizontal = 18.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = {
                    service = RadioService.GMRS
                    channelIndex = 14
                    repeaterMode = false
                    activity = RadioActivity.IDLE
                }) { Text("GMRS") }
                Button(onClick = {
                    service = RadioService.FRS
                    channelIndex = 0
                    repeaterMode = false
                    activity = RadioActivity.IDLE
                }) { Text("FRS") }
            }

            Box(
                modifier = Modifier.fillMaxWidth(0.88f)
                    .border(3.dp, Color(0xFF51575C), RoundedCornerShape(24.dp))
                    .background(Color(0xFF30363B), RoundedCornerShape(24.dp))
                    .padding(14.dp)
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                    Text(if (service == RadioService.GMRS) "GMRS • SIMULATED HANDHELD" else "FRS • SIMULATED HANDHELD", color = Color.LightGray, style = MaterialTheme.typography.labelSmall)
                    Spacer(Modifier.height(10.dp))
                    Column(
                        modifier = Modifier.fillMaxWidth()
                            .background(Color(0xFF101A17).copy(alpha = 0.55f + backlight * 0.45f), RoundedCornerShape(8.dp))
                            .border(2.dp, Color(0xFF66736C), RoundedCornerShape(8.dp))
                            .padding(14.dp)
                    ) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(if (activity == RadioActivity.TRANSMITTING) "TX" else if (activity == RadioActivity.RECEIVING) "RX" else if (scanEnabled) "SCAN" else "STBY", color = Color(0xFF9BE7A9))
                            Text("BAT  ▮▮▮▮", color = Color(0xFF9BE7A9))
                            Text(if (highPower && service == RadioService.GMRS) "HI" else "LO", color = Color(0xFF9BE7A9))
                        }
                        Spacer(Modifier.height(8.dp))
                        Text("CH \${channel.number.toString().padStart(2, '0')}", color = Color(0xFFB6F4C0), style = MaterialTheme.typography.headlineLarge)
                        Text("RX  \${"%.4f".format(channel.rxMHz)} MHz", color = Color(0xFFB6F4C0))
                        Text("TX  \${"%.4f".format(txFrequency)} MHz", color = Color(0xFFB6F4C0))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(if (repeaterMode && service == RadioService.GMRS) "RPT" else "SIMPLEX", color = Color(0xFFB6F4C0))
                            Text(if (monitorEnabled) "MON" else "SQL", color = Color(0xFFB6F4C0))
                            Text(if (activity == RadioActivity.RECEIVING) "RSSI ▰▰▰" else "RSSI ▰", color = Color(0xFFB6F4C0))
                        }
                        if (menuOpen) {
                            Spacer(Modifier.height(8.dp))
                            Text("MENU  •  \${if (service == RadioService.GMRS) "Repeater / Power / Tones / Scan" else "Codes / Scan / Call Tone"}", color = Color(0xFFFFE08A))
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                        RadioControl("▲", "Channel up") { channelIndex = (safeIndex + 1) % channelList.size }
                        RadioControl("MENU", "Menu") {
                            menuOpen = !menuOpen
                            activity = if (menuOpen) RadioActivity.MENU else RadioActivity.IDLE
                        }
                        RadioControl("▼", "Channel down") { channelIndex = (safeIndex - 1 + channelList.size) % channelList.size }
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                        RadioControl("SCAN", "Scan") {
                            scanEnabled = !scanEnabled
                            activity = if (scanEnabled) RadioActivity.SCANNING else RadioActivity.IDLE
                        }
                        RadioControl("MON", "Monitor") { monitorEnabled = !monitorEnabled }
                        RadioControl("PTT", "Push to talk") {
                            activity = if (activity == RadioActivity.TRANSMITTING) RadioActivity.IDLE else RadioActivity.TRANSMITTING
                            if (activity == RadioActivity.TRANSMITTING) scanEnabled = false
                        }
                    }
                    if (service == RadioService.GMRS) {
                        Spacer(Modifier.height(8.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                            RadioControl("SIDE 1", sideOne.label) {
                                when (sideOne) {
                                    SideKeyAction.MONITOR -> monitorEnabled = !monitorEnabled
                                    SideKeyAction.SCAN -> { scanEnabled = !scanEnabled; activity = if (scanEnabled) RadioActivity.SCANNING else RadioActivity.IDLE }
                                    SideKeyAction.HIGH_LOW -> highPower = !highPower
                                    SideKeyAction.TONE -> menuOpen = true
                                }
                            }
                            RadioControl("SIDE 2", sideTwo.label) {
                                when (sideTwo) {
                                    SideKeyAction.MONITOR -> monitorEnabled = !monitorEnabled
                                    SideKeyAction.SCAN -> { scanEnabled = !scanEnabled; activity = if (scanEnabled) RadioActivity.SCANNING else RadioActivity.IDLE }
                                    SideKeyAction.HIGH_LOW -> highPower = !highPower
                                    SideKeyAction.TONE -> menuOpen = true
                                }
                            }
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                            Button(onClick = { sideOne = SideKeyAction.entries[(sideOne.ordinal + 1) % SideKeyAction.entries.size] }) { Text("Assign S1") }
                            Button(onClick = { sideTwo = SideKeyAction.entries[(sideTwo.ordinal + 1) % SideKeyAction.entries.size] }) { Text("Assign S2") }
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                            Button(onClick = { repeaterMode = !repeaterMode }) {
                                Text(if (repeaterMode) "Repeater: ON" else "Repeater: OFF")
                            }
                            Spacer(Modifier.width(8.dp))
                            Button(onClick = { highPower = !highPower }) { Text(if (highPower) "High power" else "Low power") }
                        }
                    }
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = {
                    activity = if (activity == RadioActivity.RECEIVING) RadioActivity.IDLE else RadioActivity.RECEIVING
                    if (activity == RadioActivity.RECEIVING) scanEnabled = false
                }) { Text(if (activity == RadioActivity.RECEIVING) "End RX" else "Simulate RX") }
                Button(onClick = { activity = RadioActivity.IDLE; menuOpen = false }) { Text("Standby") }
            }
            Text("Interactive control mock-up. RF transmission and reception are simulated; no radio hardware is accessed.", color = Color.LightGray, style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
private fun RadioControl(label: String, description: String, onClick: () -> Unit) {
    Button(onClick = onClick, modifier = Modifier.padding(2.dp)) {
        Text(label, style = MaterialTheme.typography.labelMedium)
    }
}
