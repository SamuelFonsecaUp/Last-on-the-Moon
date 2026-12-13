package com.samtche.lastonthemoon.client.renderer;

import com.samtche.lastonthemoon.client.model.LunarGeoModel;
import com.samtche.lastonthemoon.entity.LunarCrawlerEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.core.BlockPos;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

/**
 * GeckoLib renderer for the Lunar Crawler at 1.4x scale with fullbright emissive glow layer.
 */
public class LunarCrawlerRenderer extends GeoEntityRenderer<LunarCrawlerEntity> {
    public LunarCrawlerRenderer(EntityRendererProvider.Context context) {
        super(context, new LunarGeoModel<>("lunar_crawler", true));
        this.shadowRadius = 1.15F;
        this.withScale(1.4F);
        addRenderLayer(new LunarEmissiveGeoLayer<>(this, "lunar_crawler"));
    }

    @Override
    protected int getBlockLightLevel(LunarCrawlerEntity entity, BlockPos pos) {
        return Math.max(super.getBlockLightLevel(entity, pos), 7);
    }
}
