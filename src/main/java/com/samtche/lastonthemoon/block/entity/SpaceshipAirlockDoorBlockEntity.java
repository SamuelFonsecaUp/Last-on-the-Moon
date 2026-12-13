package com.samtche.lastonthemoon.block.entity;

import com.samtche.lastonthemoon.block.SpaceshipAirlockDoorBlock;
import com.samtche.lastonthemoon.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import software.bernie.geckolib.animatable.GeoBlockEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

/**
 * GeckoLib BlockEntity for {@code spaceship_airlock_door}:
 * handles smooth split-leaf sliding animations toggled by right-click or redstone.
 */
public class SpaceshipAirlockDoorBlockEntity extends BlockEntity implements GeoBlockEntity {
    private static final RawAnimation OPEN_ANIM = RawAnimation.begin().thenPlayAndHold("animation.spaceship_airlock_door.open");
    private static final RawAnimation CLOSE_ANIM = RawAnimation.begin().thenPlayAndHold("animation.spaceship_airlock_door.close");

    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    public SpaceshipAirlockDoorBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.SPACESHIP_AIRLOCK_DOOR.get(), pos, state);
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "door_controller", 2, state -> {
            BlockState blockState = getBlockState();
            boolean isOpen = blockState.hasProperty(SpaceshipAirlockDoorBlock.OPEN)
                    && blockState.getValue(SpaceshipAirlockDoorBlock.OPEN);
            return state.setAndContinue(isOpen ? OPEN_ANIM : CLOSE_ANIM);
        }));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }
}
