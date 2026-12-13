package com.samtche.lastonthemoon.event;

import com.samtche.lastonthemoon.LunaDesolate;
import com.samtche.lastonthemoon.config.ModServerConfig;
import com.samtche.lastonthemoon.world.atmosphere.LunarEnvironmentHelper;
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

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        if (player.level().isClientSide()) {
            return;
        }

        boolean isOnMoon = LunarEnvironmentHelper.isMoon(player.level());
        AttributeModifier gravityMod = new AttributeModifier(
                LUNAR_GRAVITY_ID,
                ModServerConfig.lunarGravityDelta(),
                AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL
        );
        AttributeModifier safeFallMod = new AttributeModifier(
                LUNAR_SAFE_FALL_ID,
                ModServerConfig.lunarSafeFallBonus(),
                AttributeModifier.Operation.ADD_VALUE
        );
        syncModifier(player.getAttribute(Attributes.GRAVITY), LUNAR_GRAVITY_ID, gravityMod, isOnMoon);
        syncModifier(player.getAttribute(Attributes.SAFE_FALL_DISTANCE), LUNAR_SAFE_FALL_ID, safeFallMod, isOnMoon);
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
