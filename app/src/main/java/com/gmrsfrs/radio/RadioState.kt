package com.gmrsfrs.radio

enum class RadioService { GMRS, FRS }

enum class RadioActivity {
    IDLE,
    SCANNING,
    RECEIVING,
    TRANSMITTING,
    MENU
}

data class RadioDisplayState(
    val service: RadioService,
    val channel: Int,
    val channelName: String,
    val rxFrequencyMHz: Double,
    val txFrequencyMHz: Double,
    val activity: RadioActivity = RadioActivity.IDLE,
    val batteryPercent: Int = 100,
    val signalPercent: Int = 0,
    val toneLabel: String? = null,
    val scanEnabled: Boolean = false,
    val keypadLocked: Boolean = false,
    val highPower: Boolean = false
) {
    val backlightLevel: Float
        get() = when (activity) {
            RadioActivity.RECEIVING, RadioActivity.TRANSMITTING,
            RadioActivity.MENU -> 1.0f
            RadioActivity.IDLE, RadioActivity.SCANNING -> 0.18f
        }
}
