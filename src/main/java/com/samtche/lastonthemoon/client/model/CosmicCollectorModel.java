package com.samtche.lastonthemoon.client.model;

import com.samtche.lastonthemoon.LunaDesolate;
import com.samtche.lastonthemoon.block.SimpleMachineBlock;
import com.samtche.lastonthemoon.block.entity.CosmicCollectorBlockEntity;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

/**
 * GeckoLib model for the HD Cosmic Collector, switching between active and off textures.
 */
public class CosmicCollectorModel extends GeoModel<CosmicCollectorBlockEntity> {
    private static final ResourceLocation MODEL =
            ResourceLocation.fromNamespaceAndPath(LunaDesolate.MODID, "geo/block/cosmic_collector.geo.json");
    private static final ResourceLocation ANIMATION =
            ResourceLocation.fromNamespaceAndPath(LunaDesolate.MODID, "animations/block/cosmic_collector.animation.json");
    private static final ResourceLocation ACTIVE_TEXTURE =
            ResourceLocation.fromNamespaceAndPath(LunaDesolate.MODID, "textures/block/cosmic_collector.png");
    private static final ResourceLocation OFF_TEXTURE =
            ResourceLocation.fromNamespaceAndPath(LunaDesolate.MODID, "textures/block/cosmic_collector_off.png");

    @Override
    public ResourceLocation getModelResource(CosmicCollectorBlockEntity animatable) {
        return MODEL;
    }

    @Override
    public ResourceLocation getTextureResource(CosmicCollectorBlockEntity animatable) {
        boolean powered = animatable.getBlockState().hasProperty(SimpleMachineBlock.POWERED)
                && animatable.getBlockState().getValue(SimpleMachineBlock.POWERED);
        return powered ? ACTIVE_TEXTURE : OFF_TEXTURE;
    }

    @Override
    public ResourceLocation getAnimationResource(CosmicCollectorBlockEntity animatable) {
        return ANIMATION;
    }
}
