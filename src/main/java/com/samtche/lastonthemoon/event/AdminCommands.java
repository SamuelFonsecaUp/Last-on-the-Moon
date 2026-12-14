package com.samtche.lastonthemoon.event;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.samtche.lastonthemoon.LunaDesolate;
import com.samtche.lastonthemoon.config.ModServerConfig;
import com.samtche.lastonthemoon.registry.ModAttachments;
import com.samtche.lastonthemoon.world.atmosphere.AtmosphereManager;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

/**
 * Admin and debug commands for oxygen, corruption, and sealed room telemetry.
 */
@EventBusSubscriber(modid = LunaDesolate.MODID)
public final class AdminCommands {
    private AdminCommands() {
    }

    @SubscribeEvent
    public static void onRegisterCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register(
                Commands.literal("lotm_admin")
                        .requires(src -> src.hasPermission(2))
                        .then(Commands.literal("oxygen")
                                .then(Commands.argument("target", EntityArgument.player())
                                        .then(Commands.argument("ticks", IntegerArgumentType.integer(0, 72000))
                                                .executes(ctx -> {
                                                    ServerPlayer target = EntityArgument.getPlayer(ctx, "target");
                                                    int ticks = Math.min(ModServerConfig.maxLungOxygen(),
                                                            IntegerArgumentType.getInteger(ctx, "ticks"));
                                                    target.setData(ModAttachments.PLAYER_OXYGEN, ticks);
                                                    ctx.getSource().sendSuccess(() -> Component.translatable(
                                                            "command.lastonthemoon.oxygen_set",
                                                            target.getDisplayName(), ticks), true);
                                                    return 1;
                                                }))))
                        .then(Commands.literal("corruption")
                                .then(Commands.argument("target", EntityArgument.player())
                                        .then(Commands.argument("value", IntegerArgumentType.integer(0, 1000))
                                                .executes(ctx -> {
                                                    ServerPlayer target = EntityArgument.getPlayer(ctx, "target");
                                                    int value = IntegerArgumentType.getInteger(ctx, "value");
                                                    target.setData(ModAttachments.PLAYER_CORRUPTION, value);
                                                    ctx.getSource().sendSuccess(() -> Component.translatable(
                                                            "command.lastonthemoon.corruption_set",
                                                            target.getDisplayName(), value), true);
                                                    return 1;
                                                }))))
                        .then(Commands.literal("atmosphere")
                                .executes(ctx -> {
                                    var level = ctx.getSource().getLevel();
                                    int rooms = AtmosphereManager.getRoomCount(level);
                                    int volume = AtmosphereManager.getTotalVolume(level);
                                    ctx.getSource().sendSuccess(() -> Component.translatable(
                                            "command.lastonthemoon.atmosphere_info",
                                            rooms, volume), false);
                                    return 1;
                                }))
        );
    }
}
