package com.samtche.lastonthemoon.client.model;

import com.samtche.lastonthemoon.LunaDesolate;
import com.samtche.lastonthemoon.block.SimpleMachineBlock;
import com.samtche.lastonthemoon.block.entity.ElectrolyzerBlockEntity;
import com.samtche.lastonthemoon.client.ElectrolyzerVisuals;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.model.GeoModel;

/**
 * GeckoLib model for the HD Electrolyzer, switching between active and off textures
 * and scaling the internal orange/blue liquid tank bones.
 */
public class ElectrolyzerModel extends GeoModel<ElectrolyzerBlockEntity> {
    private static final ResourceLocation MODEL =
            ResourceLocation.fromNamespaceAndPath(LunaDesolate.MODID, "geo/block/electrolyzer.geo.json");
    private static final ResourceLocation ANIMATION =
            ResourceLocation.fromNamespaceAndPath(LunaDesolate.MODID, "animations/block/electrolyzer.animation.json");

    @Override
    public ResourceLocation getModelResource(ElectrolyzerBlockEntity animatable) {
        return MODEL;
    }

    @Override
    public ResourceLocation getTextureResource(ElectrolyzerBlockEntity animatable) {
        boolean powered = animatable.getBlockState().hasProperty(SimpleMachineBlock.POWERED)
                && animatable.getBlockState().getValue(SimpleMachineBlock.POWERED);
        return powered ? ElectrolyzerVisuals.ACTIVE_TEXTURE : ElectrolyzerVisuals.OFF_TEXTURE;
    }

    @Override
    public ResourceLocation getAnimationResource(ElectrolyzerBlockEntity animatable) {
        return ANIMATION;
    }

    @Override
    public void setCustomAnimations(ElectrolyzerBlockEntity animatable, long instanceId,
                                    AnimationState<ElectrolyzerBlockEntity> animationState) {
        super.setCustomAnimations(animatable, instanceId, animationState);
        float energyFrac = ElectrolyzerVisuals.fraction(
                animatable.getEnergyStorage().getEnergyStored(),
                animatable.getEnergyStorage().getMaxEnergyStored());
        float oxygenFrac = ElectrolyzerVisuals.fraction(
                animatable.getOxygenMb(),
                ElectrolyzerBlockEntity.MAX_OXYGEN_MB);
        ElectrolyzerVisuals.applyFill(this, energyFrac, oxygenFrac);
    }
}
