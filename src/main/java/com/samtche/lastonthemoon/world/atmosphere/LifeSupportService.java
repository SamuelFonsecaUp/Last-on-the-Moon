package com.samtche.lastonthemoon.world.atmosphere;

/**
 * Pure, side-effect-free life-support calculations (oxygen drain, hypothermia, corruption buildup)
 * extracted from {@code PlayerOxygenHandler} for deterministic unit testing.
 */
public final class LifeSupportService {
    public static final int MAX_HYPOTHERMIA_TICKS = 200;
    public static final int MAX_CORRUPTION = 1000;

    private LifeSupportService() {
    }

    public static int computeOxygenDrainPerTick(
            boolean highActivity,
            boolean hasInterference,
            int electrostaticDust,
            long tickCount,
            boolean hasRebreather) {
        int drain = highActivity ? 2 : 1;
        if (hasInterference) {
            drain += 1;
        }
        if (electrostaticDust >= 400 && tickCount % 10 == 0) {
            drain += 1;
        }
        if (hasRebreather && tickCount % 5 == 0) {
            drain = Math.max(0, drain - 1);
        }
        return drain;
    }

    public static int computeNextHypothermia(int currentHypo, boolean heated, boolean pressurized) {
        if (pressurized) {
            return Math.max(0, currentHypo - 5);
        }
        if (heated) {
            return Math.max(0, currentHypo - 2);
        }
        return Math.min(MAX_HYPOTHERMIA_TICKS, currentHypo + 1);
    }

    public static int computeNextCorruption(int currentCorruption, int rawDelta, boolean pressurized) {
        int delta = (rawDelta == 0 || pressurized) ? (pressurized ? -18 : -6) : rawDelta;
        return Math.max(0, Math.min(MAX_CORRUPTION, currentCorruption + delta));
    }
}
