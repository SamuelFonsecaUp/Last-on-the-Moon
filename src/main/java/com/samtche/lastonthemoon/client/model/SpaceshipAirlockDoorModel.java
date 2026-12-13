package com.samtche.lastonthemoon.client.model;

import com.samtche.lastonthemoon.LunaDesolate;
import com.samtche.lastonthemoon.block.entity.SpaceshipAirlockDoorBlockEntity;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

/**
 * GeckoLib model definition for {@code spaceship_airlock_door}.
 */
public class SpaceshipAirlockDoorModel extends GeoModel<SpaceshipAirlockDoorBlockEntity> {
    private static final ResourceLocation MODEL =
            ResourceLocation.fromNamespaceAndPath(LunaDesolate.MODID, "geo/spaceship_airlock_door.geo.json");
    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath(LunaDesolate.MODID, "textures/block/spaceship_airlock_door.png");
    private static final ResourceLocation ANIMATION =
            ResourceLocation.fromNamespaceAndPath(LunaDesolate.MODID, "animations/spaceship_airlock_door.animation.json");

    @Override
    public ResourceLocation getModelResource(SpaceshipAirlockDoorBlockEntity animatable) {
        return MODEL;
    }

    @Override
    public ResourceLocation getTextureResource(SpaceshipAirlockDoorBlockEntity animatable) {
        return TEXTURE;
    }

    @Override
    public ResourceLocation getAnimationResource(SpaceshipAirlockDoorBlockEntity animatable) {
        return ANIMATION;
    }
}
