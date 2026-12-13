package com.samtche.lastonthemoon.event;

import com.mojang.brigadier.CommandDispatcher;
import com.samtche.lastonthemoon.LunaDesolate;
import com.samtche.lastonthemoon.worldgen.CrashedSurveyVesselBuilder;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

import java.nio.file.Path;

/**
 * Registers utility commands for exporting the crashed spaceship schematic after editing.
 */
@EventBusSubscriber(modid = LunaDesolate.MODID)
public final class ModCommands {
    private ModCommands() {
    }

    @SubscribeEvent
    public static void onRegisterCommands(RegisterCommandsEvent event) {
        CommandDispatcher<CommandSourceStack> dispatcher = event.getDispatcher();
        dispatcher.register(Commands.literal("lastonthemoon")
                .requires(src -> src.hasPermission(2))
                .then(Commands.literal("load_vessel")
                        .executes(ctx -> {
                            ServerLevel level = ctx.getSource().getLevel();
                            BlockPos origin = BlockPos.containing(ctx.getSource().getPosition());
                            boolean loaded = CrashedSurveyVesselBuilder.tryPlaceCustomNbt(level, origin, level.random);
                            if (!loaded) {
                                CrashedSurveyVesselBuilder.buildAt(level, origin);
                            }
                            ctx.getSource().sendSuccess(() -> Component.literal(
                                    "Nave posicionada em " + origin.toShortString()
                                            + "! Edite e depois use /lastonthemoon export_vessel para salvar."), true);
                            return 1;
                        }))
                .then(Commands.literal("export_vessel")
                        .executes(ctx -> {
                            ServerLevel level = ctx.getSource().getLevel();
                            BlockPos origin = BlockPos.containing(ctx.getSource().getPosition());
                            Path out = FMLPaths.CONFIGDIR.get().resolve(LunaDesolate.MODID).resolve("crashed_vessel.nbt");
                            boolean ok = CrashedSurveyVesselBuilder.exportStructureToNbt(level, origin, out);
                            if (ok) {
                                ctx.getSource().sendSuccess(() -> Component.literal(
                                        "Schematic da nave salva em: " + out.toAbsolutePath()), true);
                                return 1;
                            }
                            ctx.getSource().sendFailure(Component.literal("Falha ao salvar crashed_vessel.nbt"));
                            return 0;
                        })));
    }
}
