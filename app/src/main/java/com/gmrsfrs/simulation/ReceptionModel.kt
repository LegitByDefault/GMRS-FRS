package com.gmrsfrs.simulation

import kotlin.math.log10
import kotlin.math.max
import kotlin.math.min

/**
 * Deterministic first-pass propagation model for training scenarios.
 * It is an educational approximation, not a coverage prediction tool.
 */
data class LinkConditions(
    val distanceKm: Double,
    val frequencyMHz: Double,
    val txPowerWatts: Double,
    val txAntennaGainDbi: Double = 0.0,
    val rxAntennaGainDbi: Double = 0.0,
    val obstructionLossDb: Double = 0.0,
    val fadingLossDb: Double = 0.0,
    val receiverNoiseFloorDbm: Double = -118.0
)

data class ReceptionResult(
    val estimatedRssiDbm: Double,
    val quality: ReceptionQuality,
    val intelligibility: Float,
    val dropoutProbability: Float,
    val audioNoise: Float
)

enum class ReceptionQuality { CLEAR, USABLE, WEAK, MARGINAL, UNUSABLE }

object ReceptionModel {
    fun evaluate(link: LinkConditions): ReceptionResult {
        val distanceMeters = max(1.0, link.distanceKm * 1000.0)
        val frequencyHz = link.frequencyMHz * 1_000_000.0
        val freeSpaceLoss = 20.0 * log10(distanceMeters) +
            20.0 * log10(frequencyHz) - 147.55
        val txDbm = 10.0 * log10(max(0.001, link.txPowerWatts) * 1000.0)
        val rssi = txDbm + link.txAntennaGainDbi + link.rxAntennaGainDbi -
            freeSpaceLoss - link.obstructionLossDb - link.fadingLossDb

        val margin = rssi - link.receiverNoiseFloorDbm
        val quality = when {
            margin >= 35.0 -> ReceptionQuality.CLEAR
            margin >= 22.0 -> ReceptionQuality.USABLE
            margin >= 12.0 -> ReceptionQuality.WEAK
            margin >= 3.0 -> ReceptionQuality.MARGINAL
            else -> ReceptionQuality.UNUSABLE
        }

        val intelligibility = min(1.0, max(0.0, (margin - 2.0) / 30.0)).toFloat()
        val dropout = min(0.98, max(0.0, (20.0 - margin) / 24.0)).toFloat()
        val noise = min(1.0, max(0.0, (30.0 - margin) / 30.0)).toFloat()

        return ReceptionResult(rssi, quality, intelligibility, dropout, noise)
    }
}
