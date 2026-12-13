package com.samtche.lastonthemoon.client.renderer;

import com.samtche.lastonthemoon.client.model.LunarGeoModel;
import com.samtche.lastonthemoon.entity.CorruptedDrillDroneEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.core.BlockPos;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

/**
 * GeckoLib renderer for the Corrupted Drill Drone at 1.1x scale with fullbright emissive glow layer.
 */
public class CorruptedDrillDroneRenderer extends GeoEntityRenderer<CorruptedDrillDroneEntity> {
    public CorruptedDrillDroneRenderer(EntityRendererProvider.Context context) {
        super(context, new LunarGeoModel<>("corrupted_drill_drone", false));
        this.shadowRadius = 0.72F;
        this.withScale(1.1F);
        addRenderLayer(new LunarEmissiveGeoLayer<>(this, "corrupted_drill_drone"));
    }

    @Override
    protected int getBlockLightLevel(CorruptedDrillDroneEntity entity, BlockPos pos) {
        return Math.max(super.getBlockLightLevel(entity, pos), 12);
    }
}
