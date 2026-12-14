package com.samtche.lastonthemoon.network;

import com.samtche.lastonthemoon.LunaDesolate;
import com.samtche.lastonthemoon.item.BasicEvaChestplateItem;
import com.samtche.lastonthemoon.item.ExtractionClawItem;
import com.samtche.lastonthemoon.menu.FabricationBenchMenu;
import com.samtche.lastonthemoon.menu.FabricationBlueprints;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

/**
 * Handles custom C2S network payloads for Last on the Moon.
 */
@EventBusSubscriber(modid = LunaDesolate.MODID)
public final class ModNetwork {
    private ModNetwork() {
    }

    @SubscribeEvent
    public static void registerPayloads(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar("1");
        registrar.playToServer(
                OpenSuitMenuPayload.TYPE,
                OpenSuitMenuPayload.STREAM_CODEC,
                ModNetwork::handleOpenSuitMenu
        );
        registrar.playToServer(
                CraftBlueprintPayload.TYPE,
                CraftBlueprintPayload.STREAM_CODEC,
                ModNetwork::handleCraftBlueprint
        );
        registrar.playToServer(
                ClawLaserPayload.TYPE,
                ClawLaserPayload.STREAM_CODEC,
                ModNetwork::handleClawLaser
        );
    }

    private static void handleClawLaser(ClawLaserPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer serverPlayer) {
                ExtractionClawItem.setLaserActive(serverPlayer, payload.active());
            }
        });
    }

    private static void handleCraftBlueprint(CraftBlueprintPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer serverPlayer
                    && serverPlayer.containerMenu instanceof FabricationBenchMenu) {
                FabricationBlueprints.Blueprint bp = FabricationBlueprints.byId(payload.blueprintId());
                if (bp != null && bp.canCraft(serverPlayer)) {
                    bp.consumeAndCraft(serverPlayer);
                    serverPlayer.level().playSound(null, serverPlayer.blockPosition(),
                            SoundEvents.UI_STONECUTTER_TAKE_RESULT, SoundSource.BLOCKS, 0.8F, 1.1F);
                }
            }
        });
    }

    private static void handleOpenSuitMenu(OpenSuitMenuPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer serverPlayer) {
                ItemStack chest = serverPlayer.getItemBySlot(EquipmentSlot.CHEST);
                if (!chest.isEmpty() && chest.getItem() instanceof BasicEvaChestplateItem) {
                    BasicEvaChestplateItem.openSuitMenu(serverPlayer, chest, true, EquipmentSlot.CHEST.getIndex());
                }
            }
        });
    }

    public record OpenSuitMenuPayload() implements CustomPacketPayload {
        public static final Type<OpenSuitMenuPayload> TYPE =
                new Type<>(ResourceLocation.fromNamespaceAndPath(LunaDesolate.MODID, "open_suit_menu"));

        public static final StreamCodec<ByteBuf, OpenSuitMenuPayload> STREAM_CODEC =
                StreamCodec.unit(new OpenSuitMenuPayload());

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    public record CraftBlueprintPayload(String blueprintId) implements CustomPacketPayload {
        public static final Type<CraftBlueprintPayload> TYPE =
                new Type<>(ResourceLocation.fromNamespaceAndPath(LunaDesolate.MODID, "craft_blueprint"));

        public static final StreamCodec<ByteBuf, CraftBlueprintPayload> STREAM_CODEC =
                StreamCodec.composite(
                        ByteBufCodecs.STRING_UTF8,
                        CraftBlueprintPayload::blueprintId,
                        CraftBlueprintPayload::new
                );

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    public record ClawLaserPayload(boolean active) implements CustomPacketPayload {
        public static final Type<ClawLaserPayload> TYPE =
                new Type<>(ResourceLocation.fromNamespaceAndPath(LunaDesolate.MODID, "claw_laser"));

        public static final StreamCodec<ByteBuf, ClawLaserPayload> STREAM_CODEC =
                StreamCodec.composite(
                        ByteBufCodecs.BOOL,
                        ClawLaserPayload::active,
                        ClawLaserPayload::new
                );

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }
}
