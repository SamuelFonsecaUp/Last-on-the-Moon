package com.samtche.lastonthemoon.atmosphere;

import com.samtche.lastonthemoon.world.atmosphere.LifeSupportService;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class LifeSupportServiceTest {
    @Test
    void baseOxygenDrainMatchesBaseline() {
        assertEquals(1, LifeSupportService.computeOxygenDrainPerTick(false, false, 0, 1, false));
        assertEquals(2, LifeSupportService.computeOxygenDrainPerTick(true, false, 0, 1, false));
        assertEquals(3, LifeSupportService.computeOxygenDrainPerTick(true, true, 0, 1, false));
        // High electrostatic dust adds 1 every 10 ticks
        assertEquals(2, LifeSupportService.computeOxygenDrainPerTick(false, false, 400, 10, false));
        // Rebreather reduces 1 every 5 ticks
        assertEquals(0, LifeSupportService.computeOxygenDrainPerTick(false, false, 0, 5, true));
    }

    @Test
    void hypothermiaClampsAndRecovers() {
        assertEquals(1, LifeSupportService.computeNextHypothermia(0, false, false));
        assertEquals(200, LifeSupportService.computeNextHypothermia(200, false, false));
        assertEquals(8, LifeSupportService.computeNextHypothermia(10, true, false));
        assertEquals(5, LifeSupportService.computeNextHypothermia(10, false, true));
        assertEquals(0, LifeSupportService.computeNextHypothermia(2, false, true));
    }

    @Test
    void corruptionBuildsAndDecaysInPressurizedRoom() {
        assertEquals(50, LifeSupportService.computeNextCorruption(40, 10, false));
        assertEquals(34, LifeSupportService.computeNextCorruption(40, 0, false));
        assertEquals(22, LifeSupportService.computeNextCorruption(40, 10, true));
        assertEquals(1000, LifeSupportService.computeNextCorruption(995, 20, false));
        assertEquals(0, LifeSupportService.computeNextCorruption(5, 0, true));
    }
}
