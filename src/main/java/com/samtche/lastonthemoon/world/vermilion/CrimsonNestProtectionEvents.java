package com.samtche.lastonthemoon.world.vermilion;

import com.samtche.lastonthemoon.LunaDesolate;
import com.samtche.lastonthemoon.worldgen.ModWorldGen;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.level.ExplosionEvent;

/**
 * Protects the Crimson Nest arena walls, gate, and portals from being mined or bypassed in survival.
 * Strictly scoped to the crimson_nest dimension so no other regions are affected.
 */
@EventBusSubscriber(modid = LunaDesolate.MODID)
public final class CrimsonNestProtectionEvents {
    private CrimsonNestProtectionEvents() {
    }

    @SubscribeEvent
    public static void onBlockBreak(BlockEvent.BreakEvent event) {
        if (!(event.getLevel() instanceof Level level) || !level.dimension().equals(ModWorldGen.CRIMSON_NEST_DIMENSION)) {
            return;
        }
        Player player = event.getPlayer();
        if (player != null && player.isCreative()) {
            return;
        }
        event.setCanceled(true);
        if (player != null) {
            player.displayClientMessage(Component.translatable("message.lastonthemoon.crimson_nest.protected")
                    .withStyle(ChatFormatting.RED), true);
        }
    }

    @SubscribeEvent
    public static void onBlockPlace(BlockEvent.EntityPlaceEvent event) {
        if (!(event.getLevel() instanceof Level level) || !level.dimension().equals(ModWorldGen.CRIMSON_NEST_DIMENSION)) {
            return;
        }
        if (event.getEntity() instanceof Player player && player.isCreative()) {
            return;
        }
        event.setCanceled(true);
    }

    @SubscribeEvent
    public static void onExplosionDetonate(ExplosionEvent.Detonate event) {
        if (event.getLevel().dimension().equals(ModWorldGen.CRIMSON_NEST_DIMENSION)) {
            event.getAffectedBlocks().clear();
        }
    }
}
