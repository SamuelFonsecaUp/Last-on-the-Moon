package com.samtche.lastonthemoon.block.entity;

import com.samtche.lastonthemoon.block.SimpleMachineBlock;
import com.samtche.lastonthemoon.config.ModServerConfig;
import com.samtche.lastonthemoon.menu.MachineKind;
import com.samtche.lastonthemoon.menu.MachineMenu;
import com.samtche.lastonthemoon.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import software.bernie.geckolib.animatable.GeoBlockEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

/**
 * Tier 1 Passive Energy Generator — Cosmic Radiation Collector:
 * Does NOT depend on solar daylight; only checks open sky access (canSeeSky)
 * to generate a continuous 15 FE/t from cosmic particles and radiation.
 */
public class CosmicCollectorBlockEntity extends AbstractMachineBlockEntity implements GeoBlockEntity {
    private static final RawAnimation IDLE_ANIM = RawAnimation.begin().thenLoop("animation.cosmic_collector.idle");
    private static final RawAnimation ACTIVE_ANIM = RawAnimation.begin().thenLoop("animation.cosmic_collector.active");
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    public CosmicCollectorBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.COSMIC_COLLECTOR.get(), pos, state, 20_000, 0, 200, 0);
    }

    @Override
    public MachineKind getMachineKind() {
        return MachineKind.COSMIC_COLLECTOR;
    }

    @Override
    protected int getMachineSyncData(int index) {
        if (index == MachineMenu.DATA_STATUS && level != null) {
            return level.canSeeSky(worldPosition.above()) ? 1 : 0;
        }
        return 0;
    }

    public static void tick(Level level, BlockPos pos, BlockState state, CosmicCollectorBlockEntity be) {
        if (level.isClientSide()) {
            return;
        }
        boolean canSeeSky = level.canSeeSky(pos.above());
        if (canSeeSky) {
            be.energyStorage.addInternal(ModServerConfig.cosmicCollectorFe());
            be.setChanged();
        }
        if (state.hasProperty(SimpleMachineBlock.POWERED) && state.getValue(SimpleMachineBlock.POWERED) != canSeeSky) {
            level.setBlock(pos, state.setValue(SimpleMachineBlock.POWERED, canSeeSky), 3);
        }
        be.pushEnergyToNeighbors(level, 100);
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "cosmic_collector_controller", 5, state -> {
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
