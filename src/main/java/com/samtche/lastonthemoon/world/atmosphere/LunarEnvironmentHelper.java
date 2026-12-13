package com.samtche.lastonthemoon.world.atmosphere;

import com.samtche.lastonthemoon.block.entity.OxygenSealerBlockEntity;
import com.samtche.lastonthemoon.registry.ModAttachments;
import com.samtche.lastonthemoon.registry.ModTags;
import com.samtche.lastonthemoon.worldgen.ModWorldGen;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

/**
 * Centralized helper for checking whether a level is the Lunar dimension
 * and whether a specific position is inside an active pressurized Oxygen Sealer volume.
 */
public final class LunarEnvironmentHelper {
    private LunarEnvironmentHelper() {
    }

    public static boolean isMoon(Level level) {
        return level != null && (level.dimensionType().effectsLocation().equals(ModWorldGen.LUNAR_SKY_EFFECTS)
                || level.dimensionTypeRegistration().is(ModTags.DimensionTypes.VACUUM));
    }

    /**
     * Returns true if the position is inside a sealed, pressurized O2 volume (or not on the Moon).
     * Same as {@link #isPressurized(Level, BlockPos, Entity)} without an acting entity.
     */
    public static boolean isPressurized(Level level, BlockPos pos) {
        return isPressurized(level, pos, null);
    }

    /**
     * Returns true if the position is inside a sealed, pressurized O2 volume (or not on the Moon).
     *
     * <p>Only the server knows the rooms. On the client (B-05) the answer is the acting player's synced
     * {@code in_pressurized_area} state, so local predictions (elytra, beds, buckets, torches) match what
     * the server decides around the player; without a player the client assumes pressurized and leaves the
     * decision to the server.
     */
    public static boolean isPressurized(Level level, BlockPos pos, @Nullable Entity actor) {
        if (!isMoon(level)) {
            return true;
        }
        if (level.isClientSide()) {
            return !(actor instanceof Player player) || player.getData(ModAttachments.IN_PRESSURIZED_AREA);
        }
        return OxygenSealerBlockEntity.isPositionPressurized(level, pos);
    }
}
