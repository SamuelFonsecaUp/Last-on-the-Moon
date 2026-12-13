package com.samtche.lastonthemoon.event;

import com.samtche.lastonthemoon.LunaDesolate;
import com.samtche.lastonthemoon.worldgen.ModWorldGen;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/**
 * Applies low lunar gravity and increased safe fall distance when the player
 * is on the Moon dimension.
 */
@EventBusSubscriber(modid = LunaDesolate.MODID)
public final class LunarGravityHandler {
    private static final ResourceLocation LUNAR_GRAVITY_ID =
            ResourceLocation.fromNamespaceAndPath(LunaDesolate.MODID, "lunar_gravity");
    private static final ResourceLocation LUNAR_SAFE_FALL_ID =
            ResourceLocation.fromNamespaceAndPath(LunaDesolate.MODID, "lunar_safe_fall");

    private static final AttributeModifier LUNAR_GRAVITY_MODIFIER = new AttributeModifier(
            LUNAR_GRAVITY_ID,
            -0.65,
            AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL
    );
    private static final AttributeModifier LUNAR_SAFE_FALL_MODIFIER = new AttributeModifier(
            LUNAR_SAFE_FALL_ID,
            5.0,
            AttributeModifier.Operation.ADD_VALUE
    );

    private LunarGravityHandler() {
    }

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        if (player.level().isClientSide()) {
            return;
        }

        boolean isOnMoon = player.level().dimensionType().effectsLocation().equals(ModWorldGen.LUNAR_SKY_EFFECTS);
        syncModifier(player.getAttribute(Attributes.GRAVITY), LUNAR_GRAVITY_ID, LUNAR_GRAVITY_MODIFIER, isOnMoon);
        syncModifier(player.getAttribute(Attributes.SAFE_FALL_DISTANCE), LUNAR_SAFE_FALL_ID, LUNAR_SAFE_FALL_MODIFIER, isOnMoon);
    }

    private static void syncModifier(AttributeInstance instance, ResourceLocation id,
                                     AttributeModifier modifier, boolean shouldApply) {
        if (instance == null) {
            return;
        }
        boolean hasModifier = instance.hasModifier(id);
        if (shouldApply && !hasModifier) {
            instance.addTransientModifier(modifier);
        } else if (!shouldApply && hasModifier) {
            instance.removeModifier(id);
        }
    }
}
