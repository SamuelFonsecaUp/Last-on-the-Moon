package com.samtche.lastonthemoon.block.entity;

import com.samtche.lastonthemoon.block.SimpleMachineBlock;
import com.samtche.lastonthemoon.item.OxygenTankItem;
import com.samtche.lastonthemoon.menu.MachineKind;
import com.samtche.lastonthemoon.menu.MachineMenu;
import com.samtche.lastonthemoon.registry.ModBlockEntities;
import com.samtche.lastonthemoon.registry.ModBlocks;
import com.samtche.lastonthemoon.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.animatable.GeoBlockEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

/**
 * Stage 1 O2 Production — Lunar Electrolyzer:
 * Consumes 60 FE/t to split lunar_ice / lunar_ice_shard / distilled_water_cell
 * into O2 (up to 10,000 mB, recharging OxygenTanks & feeding OxygenSealers) + Hydrogen Cell byproduct.
 */
public class ElectrolyzerBlockEntity extends AbstractMachineBlockEntity implements GeoBlockEntity {
    private static final RawAnimation IDLE_ANIM = RawAnimation.begin().thenLoop("animation.electrolyzer.idle");
    private static final RawAnimation ACTIVE_ANIM = RawAnimation.begin().thenLoop("animation.electrolyzer.active");
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    public static final int SLOT_INPUT = 0;
    public static final int SLOT_TANK = 1;
    public static final int SLOT_HYDROGEN_OUT = 2;
    public static final int MAX_OXYGEN_MB = 10_000;
    private static final int FE_PER_TICK = 60;
    private static final int PROCESS_TIME = 100;

    private int progress = 0;
    private int oxygenMb = 0;

    public ElectrolyzerBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.ELECTROLYZER.get(), pos, state, 30_000, 600, 0, 3);
    }

    public int getOxygenMb() {
        return oxygenMb;
    }

    public int getProgress() {
        return progress;
    }

    @Override
    public MachineKind getMachineKind() {
        return MachineKind.ELECTROLYZER;
    }

    @Override
    protected int getMachineSyncData(int index) {
        return switch (index) {
            case MachineMenu.DATA_OXYGEN -> oxygenMb;
            case MachineMenu.DATA_MAX_OXYGEN -> MAX_OXYGEN_MB;
            case MachineMenu.DATA_PROGRESS -> progress;
            case MachineMenu.DATA_MAX_PROGRESS -> PROCESS_TIME;
            default -> 0;
        };
    }

    public static void tick(Level level, BlockPos pos, BlockState state, ElectrolyzerBlockEntity be) {
        if (level.isClientSide()) {
            return;
        }

        // Recharge OxygenTankItem in SLOT_TANK
        if (be.oxygenMb >= 20) {
            ItemStack tankStack = be.itemHandler.getStackInSlot(SLOT_TANK);
            if (!tankStack.isEmpty() && tankStack.getItem() instanceof OxygenTankItem tank && !tank.isInfinite()) {
                int current = tank.getOxygen(tankStack);
                if (current < tank.getMaxOxygen()) {
                    int add = Math.min(20, tank.getMaxOxygen() - current);
                    tank.setOxygen(tankStack, current + add);
                    be.oxygenMb -= add;
                    be.setChanged();
                }
            }
        }

        // Push O2 to sealed room / OxygenSealer
        if (be.oxygenMb >= 20 && level.getGameTime() % 10 == 0) {
            OxygenSealerBlockEntity.feedOxygenToRoom(level, pos, 20);
            be.oxygenMb -= 20;
            be.setChanged();
        }

        ItemStack input = be.itemHandler.getStackInSlot(SLOT_INPUT);
        int o2Yield = getOxygenYield(input);
        if (o2Yield <= 0 || be.oxygenMb + o2Yield > MAX_OXYGEN_MB) {
            be.progress = 0;
            return;
        }
        if (!com.samtche.lastonthemoon.config.ModServerConfig.ventExcessByproducts()) {
            ItemStack hOut = be.itemHandler.getStackInSlot(SLOT_HYDROGEN_OUT);
            if (!hOut.isEmpty() && (!hOut.is(ModItems.HYDROGEN_CELL.get()) || hOut.getCount() >= hOut.getMaxStackSize())) {
                return;
            }
        }

        if (be.energyStorage.getEnergyStored() >= FE_PER_TICK) {
            be.energyStorage.extractInternal(FE_PER_TICK);
            be.progress++;
            if (be.progress >= PROCESS_TIME) {
                be.progress = 0;
                be.itemHandler.extractItem(SLOT_INPUT, 1, false);
                be.oxygenMb = Math.min(MAX_OXYGEN_MB, be.oxygenMb + o2Yield);

                ItemStack hOut = be.itemHandler.getStackInSlot(SLOT_HYDROGEN_OUT);
                if (hOut.isEmpty()) {
                    be.itemHandler.setStackInSlot(SLOT_HYDROGEN_OUT, new ItemStack(ModItems.HYDROGEN_CELL.get()));
                } else if (hOut.is(ModItems.HYDROGEN_CELL.get()) && hOut.getCount() < hOut.getMaxStackSize()) {
                    hOut.grow(1);
                }
            }
            be.setChanged();
        }

        if (level.getGameTime() % 10 == 0) {
            level.sendBlockUpdated(pos, state, state, 2);
        }
    }

    private static int getOxygenYield(ItemStack stack) {
        if (stack.isEmpty()) {
            return 0;
        }
        if (stack.is(ModBlocks.LUNAR_ICE.get().asItem())) {
            return 1000;
        }
        if (stack.is(ModItems.LUNAR_ICE_SHARD.get())) {
            return 400;
        }
        if (stack.is(ModItems.DISTILLED_WATER_CELL.get())) {
            return 1200;
        }
        return 0;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("Progress", progress);
        tag.putInt("OxygenMb", oxygenMb);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        progress = tag.getInt("Progress");
        oxygenMb = tag.getInt("OxygenMb");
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
        controllers.add(new AnimationController<>(this, "electrolyzer_controller", 5, state -> {
            boolean powered = getBlockState().hasProperty(SimpleMachineBlock.POWERED)
                    && getBlockState().getValue(SimpleMachineBlock.POWERED);
            return state.setAndContinue(powered ? ACTIVE_ANIM : IDLE_ANIM);
        }));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }
}
