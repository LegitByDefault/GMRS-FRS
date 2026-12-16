package com.gmrsfrs.reference

enum class Service { GMRS, FRS }
enum class ChannelClass { MAIN_462, INTERSTITIAL_462, MAIN_467_REPEATER_INPUT, INTERSTITIAL_467 }
enum class StationType { HANDHELD, MOBILE, BASE, FIXED, REPEATER, CONTROL }

data class Channel(
    val number: Int,
    val rxMHz: Double,
    val txMHz: Double,
    val channelClass: ChannelClass,
    val frsChannelNumber: Int? = null,
    val gmrsTransmitStationTypes: Set<StationType>,
    val gmrsRepeaterPair: Boolean = false,
    val repeaterTxMHz: Double? = null,
    val maximumGmrsPowerWatts: Double?,
    val gmrsPowerUnit: String,
    val maximumFrsErpWatts: Double? = null
)

object ChannelPlan {
    private val interstitial462 = listOf(462.5625, 462.5875, 462.6125, 462.6375, 462.6625, 462.6875, 462.7125)
    private val interstitial467 = listOf(467.5625, 467.5875, 467.6125, 467.6375, 467.6625, 467.6875, 467.7125)
    private val main462 = listOf(462.5500, 462.5750, 462.6000, 462.6250, 462.6500, 462.6750, 462.7000, 462.7250)
    private val main467 = listOf(467.5500, 467.5750, 467.6000, 467.6250, 467.6500, 467.6750, 467.7000, 467.7250)

    /**
     * GMRS allocation: 30 channels. RX/TX values are shown from a handheld
     * perspective. Repeater-input channels receive on 462 MHz and transmit
     * on the paired 467 MHz frequency. The 467 MHz main channels are not
     * ordinary simplex channels for handheld operation.
     */
    val gmrs: List<Channel> = buildList {
        interstitial462.forEachIndexed { index, frequency ->
            add(Channel(
                number = index + 1,
                rxMHz = frequency,
                txMHz = frequency,
                channelClass = ChannelClass.INTERSTITIAL_462,
                frsChannelNumber = index + 1,
                gmrsTransmitStationTypes = setOf(StationType.HANDHELD, StationType.MOBILE, StationType.BASE),
                maximumGmrsPowerWatts = 5.0,
                gmrsPowerUnit = "ERP",
                maximumFrsErpWatts = 2.0
            ))
        }
        interstitial467.forEachIndexed { index, frequency ->
            add(Channel(
                number = index + 8,
                rxMHz = frequency,
                txMHz = frequency,
                channelClass = ChannelClass.INTERSTITIAL_467,
                frsChannelNumber = index + 8,
                gmrsTransmitStationTypes = setOf(StationType.HANDHELD),
                maximumGmrsPowerWatts = 0.5,
                gmrsPowerUnit = "ERP",
                maximumFrsErpWatts = 0.5
            ))
        }
        main462.forEachIndexed { index, frequency ->
            val pair = main467[index]
            add(Channel(
                number = index + 15,
                rxMHz = frequency,
                txMHz = frequency,
                channelClass = ChannelClass.MAIN_462,
                frsChannelNumber = index + 15,
                gmrsTransmitStationTypes = setOf(
                    StationType.HANDHELD, StationType.MOBILE, StationType.BASE,
                    StationType.FIXED, StationType.REPEATER
                ),
                gmrsRepeaterPair = true,
                repeaterTxMHz = pair,
                maximumGmrsPowerWatts = null,
                gmrsPowerUnit = "transmitter output",
                maximumFrsErpWatts = 2.0
            ))
            add(Channel(
                number = index + 23,
                rxMHz = pair,
                txMHz = pair,
                channelClass = ChannelClass.MAIN_467_REPEATER_INPUT,
                gmrsTransmitStationTypes = setOf(
                    StationType.HANDHELD, StationType.MOBILE,
                    StationType.CONTROL, StationType.FIXED
                ),
                gmrsRepeaterPair = true,
                maximumGmrsPowerWatts = null,
                gmrsPowerUnit = "transmitter output"
            ))
        }
    }

    /** FRS has 22 shared channels. FRS radios are simplex-only. */
    val frs: List<Channel> = gmrs.filter { it.frsChannelNumber != null }
        .sortedBy { it.frsChannelNumber }
        .map { gmrsChannel ->
            val channelNumber = requireNotNull(gmrsChannel.frsChannelNumber)
            val frequency = gmrsChannel.rxMHz
            gmrsChannel.copy(
                number = channelNumber,
                rxMHz = frequency,
                txMHz = frequency,
                gmrsTransmitStationTypes = emptySet(),
                gmrsRepeaterPair = false,
                maximumGmrsPowerWatts = 0.0,
                gmrsPowerUnit = "not applicable"
            )
        }

    fun canGmrsStationTransmit(channel: Channel, stationType: StationType): Boolean =
        stationType in channel.gmrsTransmitStationTypes

    fun maximumFrsErp(channelNumber: Int): Double? =
        frs.firstOrNull { it.number == channelNumber }?.maximumFrsErpWatts

    init {
        check(gmrs.size == 30) { "GMRS allocation must contain 30 channels." }
        check(frs.size == 22) { "FRS allocation must contain 22 channels." }
        check(frs.map { it.number } == (1..22).toList())
    }
}
