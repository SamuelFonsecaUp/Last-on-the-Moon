package com.samtche.lastonthemoon.client.model;

import com.samtche.lastonthemoon.LunaDesolate;
import com.samtche.lastonthemoon.block.OxygenSealerBlock;
import com.samtche.lastonthemoon.block.entity.OxygenSealerBlockEntity;
import com.samtche.lastonthemoon.block.state.OxygenSealerState;
import com.samtche.lastonthemoon.client.OxygenSealerVisuals;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

/**
 * GeckoLib model for the HD Oxygen Sealer, selecting texture by SEALER_STATE.
 */
public class OxygenSealerModel extends GeoModel<OxygenSealerBlockEntity> {
    private static final ResourceLocation MODEL =
            ResourceLocation.fromNamespaceAndPath(LunaDesolate.MODID, "geo/block/oxygen_sealer.geo.json");
    private static final ResourceLocation ANIMATION =
            ResourceLocation.fromNamespaceAndPath(LunaDesolate.MODID, "animations/block/oxygen_sealer.animation.json");

    @Override
    public ResourceLocation getModelResource(OxygenSealerBlockEntity animatable) {
        return MODEL;
    }

    @Override
    public ResourceLocation getTextureResource(OxygenSealerBlockEntity animatable) {
        OxygenSealerState state = animatable.getBlockState().hasProperty(OxygenSealerBlock.SEALER_STATE)
                ? animatable.getBlockState().getValue(OxygenSealerBlock.SEALER_STATE)
                : OxygenSealerState.UNSEALED;
        return OxygenSealerVisuals.textureFor(state);
    }

    @Override
    public ResourceLocation getAnimationResource(OxygenSealerBlockEntity animatable) {
        return ANIMATION;
    }
}
