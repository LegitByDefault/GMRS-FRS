package com.gmrsfrs.reference

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ChannelPlanTest {
    @Test fun gmrsContainsThirtyChannels() {
        assertEquals(30, ChannelPlan.gmrs.size)
    }

    @Test fun frsContainsTwentyTwoChannels() {
        assertEquals((1..22).toList(), ChannelPlan.frs.map { it.number })
    }

    @Test fun frsChannelsAreSimplex() {
        assertTrue(ChannelPlan.frs.all { it.rxMHz == it.txMHz })
    }

    @Test fun gmrsRepeaterPairUses462ReceiveAnd467Transmit() {
        val channel = ChannelPlan.gmrs.first { it.number == 15 }
        assertEquals(462.5500, channel.rxMHz, 0.00001)
        assertEquals(462.5500, channel.txMHz, 0.00001)
        val input = ChannelPlan.gmrs.first { it.number == 23 }
        assertEquals(467.5500, input.rxMHz, 0.00001)
        assertTrue(input.gmrsRepeaterPair)
    }

    @Test fun gmrs467InterstitialIsHandheldOnly() {
        val channel = ChannelPlan.gmrs.first { it.number == 8 }
        assertTrue(ChannelPlan.canGmrsStationTransmit(channel, StationType.HANDHELD))
        assertFalse(ChannelPlan.canGmrsStationTransmit(channel, StationType.BASE))
    }

    @Test fun gmrsMainChannelPowerIsStationSpecific() {
        val downlink = ChannelPlan.gmrs.first { it.number == 15 }
        val uplink = ChannelPlan.gmrs.first { it.number == 23 }
        assertEquals(null, downlink.maximumGmrsPowerWatts)
        assertEquals(null, uplink.maximumGmrsPowerWatts)
        assertTrue(ChannelPlan.canGmrsStationTransmit(downlink, StationType.HANDHELD))
        assertFalse(ChannelPlan.canGmrsStationTransmit(downlink, StationType.CONTROL))
    }

    @Test fun frsPowerLimitsMatchChannelGroups() {
        assertEquals(2.0, ChannelPlan.maximumFrsErp(1)!!, 0.0)
        assertEquals(0.5, ChannelPlan.maximumFrsErp(8)!!, 0.0)
        assertEquals(2.0, ChannelPlan.maximumFrsErp(22)!!, 0.0)
    }
}
