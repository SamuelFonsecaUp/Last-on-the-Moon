package com.samtche.lastonthemoon.block.entity;

import com.samtche.lastonthemoon.block.OxygenSealerBlock;
import com.samtche.lastonthemoon.block.state.OxygenSealerState;
import com.samtche.lastonthemoon.menu.MachineKind;
import com.samtche.lastonthemoon.menu.MachineMenu;
import com.samtche.lastonthemoon.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayDeque;
import java.util.Collections;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Oxygen Sealer BlockEntity:
 * - Flood-fills up to 1500 connected non-solid blocks to verify an enclosed room.
 * - Maintains a live registry of active pressurized rooms per dimension, on the server only.
 */
public class OxygenSealerBlockEntity extends AbstractMachineBlockEntity {
    public static final int MAX_OXYGEN_MB = 10_000;
    private static final int MAX_VOLUME = 1500;
    private static final int FE_PER_TICK = 10;
    private static final int O2_PER_SECOND = 10;

    /**
     * Sealed rooms per dimension: sealer position to the air volume it keeps. Server side only (B-05).
     * Cleared when a level unloads or the server stops ({@code SealedRoomLifecycleEvents}) and when a sealer
     * leaves the level ({@link #setRemoved}), so rooms never outlive their sealer or leak into another world.
     */
    private static final Map<ResourceKey<Level>, Map<BlockPos, Set<BlockPos>>> ACTIVE_ROOMS = new ConcurrentHashMap<>();

    private int oxygenMb = 2000;
    private boolean sealed = false;
    private int sealedVolume = 0;
    /** Not saved: a sealer that was just placed or loaded scans on its first tick and registers its room again. */
    private boolean scanOnNextTick = true;

    public OxygenSealerBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.OXYGEN_SEALER.get(), pos, state, 20_000, 500, 0, 1);
    }

    public int getOxygenMb() {
        return oxygenMb;
    }

    public int addOxygen(int mb) {
        int added = Math.min(mb, MAX_OXYGEN_MB - oxygenMb);
        if (added > 0) {
            oxygenMb += added;
            setChanged();
        }
        return added;
    }

    public boolean isSealed() {
        return sealed;
    }

    public int getSealedVolume() {
        return sealedVolume;
    }

    @Override
    public MachineKind getMachineKind() {
        return MachineKind.OXYGEN_SEALER;
    }

    @Override
    protected int getMachineSyncData(int index) {
        return switch (index) {
            case MachineMenu.DATA_OXYGEN -> oxygenMb;
            case MachineMenu.DATA_MAX_OXYGEN -> MAX_OXYGEN_MB;
            case MachineMenu.DATA_STATUS -> sealed ? sealedVolume : 0;
            default -> 0;
        };
    }

    /**
     * Whether the air at {@code pos} is part of a sealed room. Server only: the client does not know the
     * rooms (it used to read this map across threads in singleplayer, B-05) and always gets {@code false}.
     */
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

    /**
     * Whether the block at {@code pos} sits in a sealed room: its own position or one of its six neighbors is
     * part of the room's air. Solid blocks such as machines are never part of the volume themselves, so
     * asking {@link #isPositionPressurized} for them is always false (B-04). Server only.
     */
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

    private static boolean touches(Set<BlockPos> volume, BlockPos pos) {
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

    /**
     * Adds oxygen to the sealer of the room the block at {@code pos} sits in (same rule as
     * {@link #isBlockInPressurizedRoom}), or of a sealed room whose sealer is within 8 blocks.
     */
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

    public static void unregister(Level level, BlockPos sealerPos) {
        Map<BlockPos, Set<BlockPos>> dimRooms = ACTIVE_ROOMS.get(level.dimension());
        if (dimRooms != null) {
            dimRooms.remove(sealerPos);
        }
    }

    /** Forgets every room of a level, e.g. when it unloads. */
    public static void clearRooms(ResourceKey<Level> dimension) {
        ACTIVE_ROOMS.remove(dimension);
    }

    /** Forgets every room, e.g. when the server stops, so none leaks into the next world of the session. */
    public static void clearAllRooms() {
        ACTIVE_ROOMS.clear();
    }

    /** Called when the block is broken or replaced and when its chunk unloads. */
    @Override
    public void setRemoved() {
        super.setRemoved();
        if (level != null && !level.isClientSide()) {
            unregister(level, worldPosition);
        }
    }

    public static void tick(Level level, BlockPos pos, BlockState state, OxygenSealerBlockEntity be) {
        if (level.isClientSide()) {
            return;
        }
        if (be.scanOnNextTick || level.getGameTime() % 20 == 0) {
            be.scanOnNextTick = false;
            be.updateSealStatus(level);
        }
        if (be.sealed) {
            if (be.energyStorage.getEnergyStored() >= FE_PER_TICK && be.oxygenMb > 0) {
                be.energyStorage.extractInternal(FE_PER_TICK);
                if (level.getGameTime() % 20 == 0) {
                    be.oxygenMb = Math.max(0, be.oxygenMb - O2_PER_SECOND);
                }
                be.setChanged();
            } else {
                be.sealed = false;
                be.sealedVolume = 0;
                unregister(level, pos);
            }
        }
        OxygenSealerState targetState = be.sealed
                ? OxygenSealerState.SEALED
                : (be.energyStorage.getEnergyStored() >= FE_PER_TICK && be.oxygenMb > 0
                        ? OxygenSealerState.PRESSURIZING
                        : OxygenSealerState.UNSEALED);
        if (state.hasProperty(OxygenSealerBlock.SEALER_STATE)
                && state.getValue(OxygenSealerBlock.SEALER_STATE) != targetState) {
            level.setBlock(pos, state.setValue(OxygenSealerBlock.SEALER_STATE, targetState), 3);
        }
    }

    private void updateSealStatus(Level level) {
        if (energyStorage.getEnergyStored() < FE_PER_TICK || oxygenMb <= 0) {
            sealed = false;
            sealedVolume = 0;
            unregister(level, worldPosition);
            return;
        }

        Set<BlockPos> visited = new HashSet<>();
        ArrayDeque<BlockPos> queue = new ArrayDeque<>();
        for (Direction dir : Direction.values()) {
            BlockPos start = worldPosition.relative(dir);
            if (!level.getBlockState(start).isCollisionShapeFullBlock(level, start)) {
                queue.add(start);
                visited.add(start);
            }
        }

        if (visited.isEmpty()) {
            sealed = false;
            sealedVolume = 0;
            unregister(level, worldPosition);
            return;
        }

        boolean leaked = false;
        while (!queue.isEmpty()) {
            BlockPos curr = queue.poll();
            if (visited.size() > MAX_VOLUME) {
                leaked = true;
                break;
            }
            for (Direction dir : Direction.values()) {
                BlockPos next = curr.relative(dir);
                if (visited.contains(next) || next.equals(worldPosition)) {
                    continue;
                }
                BlockState nextState = level.getBlockState(next);
                if (!nextState.isCollisionShapeFullBlock(level, next)) {
                    visited.add(next);
                    queue.add(next);
                    if (visited.size() > MAX_VOLUME) {
                        leaked = true;
                        break;
                    }
                }
            }
            if (leaked) {
                break;
            }
        }

        if (leaked) {
            sealed = false;
            sealedVolume = 0;
            unregister(level, worldPosition);
        } else {
            sealed = true;
            sealedVolume = visited.size();
            ACTIVE_ROOMS
                    .computeIfAbsent(level.dimension(), k -> new ConcurrentHashMap<>())
                    .put(worldPosition, Collections.unmodifiableSet(visited));
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("OxygenMb", oxygenMb);
        tag.putBoolean("Sealed", sealed);
        tag.putInt("SealedVolume", sealedVolume);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        oxygenMb = tag.getInt("OxygenMb");
        sealed = tag.getBoolean("Sealed");
        sealedVolume = tag.getInt("SealedVolume");
    }
}
