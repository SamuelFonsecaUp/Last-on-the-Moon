package com.samtche.lastonthemoon.client.renderer;

import com.samtche.lastonthemoon.client.model.LunarGeoModel;
import com.samtche.lastonthemoon.entity.ResonanceCystEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.core.BlockPos;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

/**
 * GeckoLib renderer for the Resonance Cyst at 1.5x scale with fullbright emissive glow layer.
 */
public class ResonanceCystRenderer extends GeoEntityRenderer<ResonanceCystEntity> {
    public ResonanceCystRenderer(EntityRendererProvider.Context context) {
        super(context, new LunarGeoModel<>("resonance_cyst", false));
        this.shadowRadius = 1.35F;
        this.withScale(1.5F);
        addRenderLayer(new LunarEmissiveGeoLayer<>(this, "resonance_cyst"));
    }

    @Override
    protected int getBlockLightLevel(ResonanceCystEntity entity, BlockPos pos) {
        return Math.max(super.getBlockLightLevel(entity, pos), 12);
    }
}
