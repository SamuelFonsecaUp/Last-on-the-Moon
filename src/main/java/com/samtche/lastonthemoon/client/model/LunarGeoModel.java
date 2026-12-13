package com.samtche.lastonthemoon.client.model;

import com.samtche.lastonthemoon.LunaDesolate;
import com.samtche.lastonthemoon.entity.AnorthositeTortoiseEntity;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.constant.DataTickets;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.model.data.EntityModelData;

/**
 * Shared GeckoLib GeoModel for Last on the Moon entities with optional head-look tracking.
 */
public class LunarGeoModel<T extends GeoEntity> extends GeoModel<T> {
    private final ResourceLocation modelResource;
    private final ResourceLocation textureResource;
    private final ResourceLocation animationResource;
    private final boolean trackHead;

    public LunarGeoModel(String entityId, boolean trackHead) {
        this.modelResource = ResourceLocation.fromNamespaceAndPath(LunaDesolate.MODID, "geo/" + entityId + ".geo.json");
        this.textureResource = ResourceLocation.fromNamespaceAndPath(LunaDesolate.MODID, "textures/entity/" + entityId + ".png");
        this.animationResource = ResourceLocation.fromNamespaceAndPath(LunaDesolate.MODID, "animations/" + entityId + ".animation.json");
        this.trackHead = trackHead;
    }

    @Override
    public ResourceLocation getModelResource(T animatable) {
        return modelResource;
    }

    @Override
    public ResourceLocation getTextureResource(T animatable) {
        return textureResource;
    }

    @Override
    public ResourceLocation getAnimationResource(T animatable) {
        return animationResource;
    }

    @Override
    public void setCustomAnimations(T animatable, long instanceId, AnimationState<T> animationState) {
        if (animatable instanceof AnorthositeTortoiseEntity tortoise) {
            GeoBone crystals = getAnimationProcessor().getBone("crystals");
            if (crystals != null) {
                crystals.setHidden(!tortoise.hasCrystals());
            }
        }
        if (!trackHead) {
            return;
        }
        GeoBone head = getAnimationProcessor().getBone("head");
        if (head != null) {
            EntityModelData entityData = animationState.getData(DataTickets.ENTITY_MODEL_DATA);
            if (entityData != null) {
                head.setRotX(entityData.headPitch() * Mth.DEG_TO_RAD * 0.65F);
                head.setRotY(entityData.netHeadYaw() * Mth.DEG_TO_RAD * 0.65F);
            }
        }
    }
}
