package com.samtche.lastonthemoon.block.entity;

import com.samtche.lastonthemoon.block.OxygenSealerBlock;
import com.samtche.lastonthemoon.block.state.OxygenSealerState;
import com.samtche.lastonthemoon.config.ModServerConfig;
import com.samtche.lastonthemoon.menu.MachineKind;
import com.samtche.lastonthemoon.menu.MachineMenu;
import com.samtche.lastonthemoon.registry.ModBlockEntities;
import com.samtche.lastonthemoon.world.atmosphere.AtmosphereManager;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.animatable.GeoBlockEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.Set;

/**
 * Oxygen Sealer BlockEntity:
 * - Flood-fills up to 1500 connected non-solid blocks to verify an enclosed room.
 * - Maintains a live registry of active pressurized rooms per dimension, on the server only.
 */
public class OxygenSealerBlockEntity extends AbstractMachineBlockEntity implements GeoBlockEntity {
    private static final RawAnimation SEALED_ANIM = RawAnimation.begin().thenLoop("animation.oxygen_sealer.sealed");
    private static final RawAnimation PRESSURIZING_ANIM = RawAnimation.begin().thenLoop("animation.oxygen_sealer.pressurizing");
    private static final RawAnimation UNSEALED_ANIM = RawAnimation.begin().thenLoop("animation.oxygen_sealer.unsealed");
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    public static final int MAX_OXYGEN_MB = 10_000;
    private static final int FE_PER_TICK = 10;
    private static final int O2_PER_SECOND = 10;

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
        return AtmosphereManager.isPositionPressurized(level, pos);
    }

    public static boolean isBlockInPressurizedRoom(Level level, BlockPos pos) {
        return AtmosphereManager.isBlockInPressurizedRoom(level, pos);
    }

    public static void feedOxygenToRoom(Level level, BlockPos pos, int mb) {
        AtmosphereManager.feedOxygenToRoom(level, pos, mb);
    }

    public static void unregister(Level level, BlockPos sealerPos) {
        AtmosphereManager.unregisterRoom(level, sealerPos);
    }

    /** Forgets every room of a level, e.g. when it unloads. */
    public static void clearRooms(ResourceKey<Level> dimension) {
        AtmosphereManager.clearRooms(dimension);
    }

    /** Forgets every room, e.g. when the server stops, so none leaks into the next world of the session. */
    public static void clearAllRooms() {
        AtmosphereManager.clearAllRooms();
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

        int maxVolume = ModServerConfig.maxSealedRoomVolume();
        boolean leaked = false;
        while (!queue.isEmpty()) {
            BlockPos curr = queue.poll();
            if (visited.size() > maxVolume) {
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
                    if (visited.size() > maxVolume) {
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
            AtmosphereManager.registerRoom(level, worldPosition, visited);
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

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = super.getUpdateTag(registries);
        saveAdditional(tag, registries);
        return tag;
    }

    @Override
    public @Nullable Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "oxygen_sealer_controller", 5, state -> {
            OxygenSealerState sealerState = getBlockState().hasProperty(OxygenSealerBlock.SEALER_STATE)
                    ? getBlockState().getValue(OxygenSealerBlock.SEALER_STATE)
                    : OxygenSealerState.UNSEALED;
            return switch (sealerState) {
                case SEALED -> state.setAndContinue(SEALED_ANIM);
                case PRESSURIZING -> state.setAndContinue(PRESSURIZING_ANIM);
                case UNSEALED -> state.setAndContinue(UNSEALED_ANIM);
            };
        }));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }
}
