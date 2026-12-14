package com.samtche.lastonthemoon.block.entity;

import com.samtche.lastonthemoon.block.CrimsonRtgBlock;
import com.samtche.lastonthemoon.config.ModServerConfig;
import com.samtche.lastonthemoon.menu.MachineKind;
import com.samtche.lastonthemoon.menu.MachineMenu;
import com.samtche.lastonthemoon.registry.ModBlockEntities;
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
 * Tier 3 Underground Generator — Crimson Crystal RTG:
 * Consumes unstable crimson_shard to generate 160 FE/t continuously without needing sky access.
 */
public class CrimsonRtgGeneratorBlockEntity extends AbstractMachineBlockEntity implements GeoBlockEntity {
    private static final RawAnimation IDLE_ANIM = RawAnimation.begin().thenLoop("animation.crimson_rtg.idle");
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    private static final int FE_PER_TICK = 160;
    private static final int BURN_TIME_PER_SHARD = 300;

    private int burnTicks = 0;

    public CrimsonRtgGeneratorBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.CRIMSON_RTG_GENERATOR.get(), pos, state, 100_000, 0, 800, 1);
    }

    public int getBurnTicks() {
        return burnTicks;
    }

    @Override
    public MachineKind getMachineKind() {
        return MachineKind.CRIMSON_RTG_GENERATOR;
    }

    @Override
    protected int getMachineSyncData(int index) {
        return switch (index) {
            case MachineMenu.DATA_PROGRESS -> burnTicks;
            case MachineMenu.DATA_MAX_PROGRESS -> BURN_TIME_PER_SHARD;
            default -> 0;
        };
    }

    public static void tick(Level level, BlockPos pos, BlockState state, CrimsonRtgGeneratorBlockEntity be) {
        if (level.isClientSide()) {
            return;
        }
        if (be.burnTicks <= 0 && be.energyStorage.getEnergyStored() < be.energyStorage.getMaxEnergyStored()) {
            ItemStack fuel = be.itemHandler.getStackInSlot(0);
            if (fuel.is(ModItems.CRIMSON_SHARD.get())) {
                be.itemHandler.extractItem(0, 1, false);
                be.burnTicks = BURN_TIME_PER_SHARD;
                be.setChanged();
            }
        }
        if (be.burnTicks > 0) {
            be.burnTicks--;
            be.energyStorage.addInternal(ModServerConfig.crimsonRtgFe());
            be.setChanged();
        }
        boolean isLit = be.burnTicks > 0;
        if (state.hasProperty(CrimsonRtgBlock.LIT)
                && state.getValue(CrimsonRtgBlock.LIT) != isLit) {
            level.setBlock(pos, state.setValue(com.samtche.lastonthemoon.block.CrimsonRtgBlock.LIT, isLit), 3);
        }
        be.pushEnergyToNeighbors(level, 500);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("BurnTicks", burnTicks);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        burnTicks = tag.getInt("BurnTicks");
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
        controllers.add(new AnimationController<>(this, "crimson_rtg_controller", 5, state ->
                state.setAndContinue(IDLE_ANIM)));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }
}
