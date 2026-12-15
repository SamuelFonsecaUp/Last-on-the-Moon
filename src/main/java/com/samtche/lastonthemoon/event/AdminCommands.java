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
                        .then(Commands.literal("vermilion")
                                .then(Commands.literal("status")
                                        .executes(ctx -> {
                                            var data = com.samtche.lastonthemoon.world.vermilion.CrimsonNestSavedData.get(ctx.getSource().getServer());
                                            int total = data.getEncounters().size();
                                            long unlocked = data.getEncounters().values().stream().filter(r -> r.gateUnlocked).count();
                                            long defeated = data.getEncounters().values().stream().filter(r -> r.bossDefeated).count();
                                            ctx.getSource().sendSuccess(() -> Component.translatable(
                                                    "command.lastonthemoon.vermilion_status",
                                                    total, unlocked, defeated), false);
                                            return 1;
                                        }))
                                .then(Commands.literal("reset")
                                        .then(Commands.argument("encounter_id", IntegerArgumentType.integer(0))
                                                .executes(ctx -> {
                                                    int id = IntegerArgumentType.getInteger(ctx, "encounter_id");
                                                    var data = com.samtche.lastonthemoon.world.vermilion.CrimsonNestSavedData.get(ctx.getSource().getServer());
                                                    var rec = data.getEncounter(id);
                                                    if (rec == null) {
                                                        ctx.getSource().sendFailure(Component.translatable("command.lastonthemoon.vermilion_not_found", id));
                                                        return 0;
                                                    }
                                                    rec.bossSpawned = false;
                                                    rec.bossDefeated = false;
                                                    rec.activeBossUuid = null;
                                                    data.setDirty();
                                                    ctx.getSource().sendSuccess(() -> Component.translatable(
                                                            "command.lastonthemoon.vermilion_reset", id), true);
                                                    return 1;
                                                }))))
        );
    }
}
