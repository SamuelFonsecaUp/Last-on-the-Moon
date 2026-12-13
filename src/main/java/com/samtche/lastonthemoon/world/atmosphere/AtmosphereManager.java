package com.samtche.lastonthemoon.world.atmosphere;

import com.samtche.lastonthemoon.block.entity.OxygenSealerBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;

import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Server-side registry of pressurized room volumes per dimension (B-05, B-24).
 */
public final class AtmosphereManager {
    private static final Map<ResourceKey<Level>, Map<BlockPos, Set<BlockPos>>> ACTIVE_ROOMS = new ConcurrentHashMap<>();

    private AtmosphereManager() {
    }

    public static void registerRoom(Level level, BlockPos sealerPos, Set<BlockPos> volume) {
        if (level.isClientSide()) {
            return;
        }
        ACTIVE_ROOMS.computeIfAbsent(level.dimension(), ignored -> new ConcurrentHashMap<>())
                .put(sealerPos.immutable(), Set.copyOf(volume));
    }

    public static void unregisterRoom(Level level, BlockPos sealerPos) {
        if (level.isClientSide()) {
            return;
        }
        Map<BlockPos, Set<BlockPos>> dimRooms = ACTIVE_ROOMS.get(level.dimension());
        if (dimRooms != null) {
            dimRooms.remove(sealerPos);
        }
    }

    public static boolean isPositionPressurized(Level level, BlockPos pos) {
        if (level.isClientSide()) {
            return false;
        }
        Map<BlockPos, Set<BlockPos>> dimRooms = ACTIVE_ROOMS.get(level.dimension());
        if (dimRooms == null || dimRooms.isEmpty()) {
            return false;
        }
        for (Set<BlockPos> volume : dimRooms.values()) {
            if (volume.contains(pos)) {
                return true;
            }
        }
        return false;
    }

    public static boolean isBlockInPressurizedRoom(Level level, BlockPos pos) {
        if (level.isClientSide()) {
            return false;
        }
        Map<BlockPos, Set<BlockPos>> dimRooms = ACTIVE_ROOMS.get(level.dimension());
        if (dimRooms == null || dimRooms.isEmpty()) {
            return false;
        }
        for (Set<BlockPos> volume : dimRooms.values()) {
            if (touches(volume, pos)) {
                return true;
            }
        }
        return false;
    }

    public static boolean touches(Set<BlockPos> volume, BlockPos pos) {
        if (volume.contains(pos)) {
            return true;
        }
        for (Direction dir : Direction.values()) {
            if (volume.contains(pos.relative(dir))) {
                return true;
            }
        }
        return false;
    }

    public static void feedOxygenToRoom(Level level, BlockPos pos, int mb) {
        if (level.isClientSide()) {
            return;
        }
        Map<BlockPos, Set<BlockPos>> dimRooms = ACTIVE_ROOMS.get(level.dimension());
        if (dimRooms == null) {
            return;
        }
        for (Map.Entry<BlockPos, Set<BlockPos>> entry : dimRooms.entrySet()) {
            if (touches(entry.getValue(), pos) || entry.getKey().distSqr(pos) <= 64.0) {
                if (level.getBlockEntity(entry.getKey()) instanceof OxygenSealerBlockEntity sealer) {
                    sealer.addOxygen(mb);
                    return;
                }
            }
        }
    }

    public static int getRoomCount(Level level) {
        Map<BlockPos, Set<BlockPos>> dimRooms = ACTIVE_ROOMS.get(level.dimension());
        return dimRooms == null ? 0 : dimRooms.size();
    }

    public static int getTotalVolume(Level level) {
        Map<BlockPos, Set<BlockPos>> dimRooms = ACTIVE_ROOMS.get(level.dimension());
        if (dimRooms == null) {
            return 0;
        }
        int total = 0;
        for (Set<BlockPos> volume : dimRooms.values()) {
            total += volume.size();
        }
        return total;
    }

    public static void clearRooms(ResourceKey<Level> dimension) {
        ACTIVE_ROOMS.remove(dimension);
    }

    public static void clearAllRooms() {
        ACTIVE_ROOMS.clear();
    }
}
