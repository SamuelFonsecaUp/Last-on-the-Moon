package com.samtche.lastonthemoon.client.model;

import com.samtche.lastonthemoon.LunaDesolate;
import com.samtche.lastonthemoon.block.SimpleMachineBlock;
import com.samtche.lastonthemoon.block.entity.ElectrostaticSeparatorBlockEntity;
import com.samtche.lastonthemoon.client.ElectrostaticSeparatorVisuals;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

/**
 * GeckoLib model for the HD Electrostatic Separator, switching between active and off textures.
 */
public class ElectrostaticSeparatorModel extends GeoModel<ElectrostaticSeparatorBlockEntity> {
    private static final ResourceLocation MODEL =
            ResourceLocation.fromNamespaceAndPath(LunaDesolate.MODID, "geo/block/electrostatic_separator.geo.json");
    private static final ResourceLocation ANIMATION =
            ResourceLocation.fromNamespaceAndPath(LunaDesolate.MODID, "animations/block/electrostatic_separator.animation.json");

    @Override
    public ResourceLocation getModelResource(ElectrostaticSeparatorBlockEntity animatable) {
        return MODEL;
    }

    @Override
    public ResourceLocation getTextureResource(ElectrostaticSeparatorBlockEntity animatable) {
        boolean powered = animatable.getBlockState().hasProperty(SimpleMachineBlock.POWERED)
                && animatable.getBlockState().getValue(SimpleMachineBlock.POWERED);
        return powered ? ElectrostaticSeparatorVisuals.ACTIVE_TEXTURE : ElectrostaticSeparatorVisuals.OFF_TEXTURE;
    }

    @Override
    public ResourceLocation getAnimationResource(ElectrostaticSeparatorBlockEntity animatable) {
        return ANIMATION;
    }
}
