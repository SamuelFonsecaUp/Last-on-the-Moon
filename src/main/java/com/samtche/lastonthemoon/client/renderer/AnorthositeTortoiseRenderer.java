package com.samtche.lastonthemoon.client.renderer;

import com.samtche.lastonthemoon.client.model.LunarGeoModel;
import com.samtche.lastonthemoon.entity.AnorthositeTortoiseEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.core.BlockPos;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

/**
 * GeckoLib renderer for the Anorthosite Crawler (Tartaruga de Anortosito)
 * with emissive cyan eyes & glowing dorsal quartz crystals.
 */
public class AnorthositeTortoiseRenderer extends GeoEntityRenderer<AnorthositeTortoiseEntity> {
    public AnorthositeTortoiseRenderer(EntityRendererProvider.Context context) {
        super(context, new LunarGeoModel<>("anorthosite_tortoise", true));
        this.shadowRadius = 1.15F;
        this.withScale(1.15F);
        addRenderLayer(new LunarEmissiveGeoLayer<>(this, "anorthosite_tortoise"));
    }

    @Override
    protected int getBlockLightLevel(AnorthositeTortoiseEntity entity, BlockPos pos) {
        return Math.max(super.getBlockLightLevel(entity, pos), entity.hasCrystals() ? 6 : 2);
    }
}
