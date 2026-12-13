package com.samtche.lastonthemoon.world.atmosphere;

import com.samtche.lastonthemoon.block.entity.OxygenSealerBlockEntity;
import com.samtche.lastonthemoon.worldgen.ModWorldGen;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

/**
 * Centralized helper for checking whether a level is the Lunar dimension
 * and whether a specific position is inside an active pressurized Oxygen Sealer volume.
 */
public final class LunarEnvironmentHelper {
    private LunarEnvironmentHelper() {
    }

    public static boolean isMoon(Level level) {
        return level != null && level.dimensionType().effectsLocation().equals(ModWorldGen.LUNAR_SKY_EFFECTS);
    }

    /**
     * Returns true if the position is inside a sealed, pressurized O2 volume (or not on the Moon).
     */
    public static boolean isPressurized(Level level, BlockPos pos) {
        if (!isMoon(level)) {
            return true;
        }
        return OxygenSealerBlockEntity.isPositionPressurized(level, pos);
    }
}
