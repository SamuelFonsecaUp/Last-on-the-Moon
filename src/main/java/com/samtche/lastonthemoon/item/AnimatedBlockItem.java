package com.samtche.lastonthemoon.item;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.Block;
import software.bernie.geckolib.animatable.GeoItem;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.util.GeckoLibUtil;

/**
 * BlockItem implementing GeoItem so HD GeckoLib blocks render their actual 3D model
 * in inventory slots, creative tabs, hotbar, and in hand.
 */
public class AnimatedBlockItem extends BlockItem implements GeoItem {
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    private final ResourceLocation modelLocation;
    private final ResourceLocation textureLocation;
    private final ResourceLocation glowLocation;
    private final ResourceLocation animationLocation;
    private final float guiScale;

    public AnimatedBlockItem(Block block, Properties properties,
                             ResourceLocation modelLocation,
                             ResourceLocation textureLocation,
                             ResourceLocation glowLocation,
                             ResourceLocation animationLocation,
                             float guiScale) {
        super(block, properties);
        this.modelLocation = modelLocation;
        this.textureLocation = textureLocation;
        this.glowLocation = glowLocation;
        this.animationLocation = animationLocation;
        this.guiScale = guiScale;
    }

    public ResourceLocation getModelLocation() {
        return modelLocation;
    }

    public ResourceLocation getTextureLocation() {
        return textureLocation;
    }

    public ResourceLocation getGlowLocation() {
        return glowLocation;
    }

    public ResourceLocation getAnimationLocation() {
        return animationLocation;
    }

    public float getGuiScale() {
        return guiScale;
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }
}
