package com.samtche.lastonthemoon.network;

import com.samtche.lastonthemoon.LunaDesolate;
import com.samtche.lastonthemoon.block.entity.FabricationBenchBlockEntity;
import com.samtche.lastonthemoon.item.BasicEvaChestplateItem;
import com.samtche.lastonthemoon.item.ExtractionClawItem;
import com.samtche.lastonthemoon.item.PlasmaPistolItem;
import com.samtche.lastonthemoon.item.PlasmaRifleItem;
import com.samtche.lastonthemoon.menu.FabricationBenchMenu;
import com.samtche.lastonthemoon.menu.FabricationBlueprints;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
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
        registrar.playToServer(
                PlasmaPistolFirePayload.TYPE,
                PlasmaPistolFirePayload.STREAM_CODEC,
                ModNetwork::handlePlasmaPistolFire
        );
        registrar.playToClient(
                PlasmaHitmarkerPayload.TYPE,
                PlasmaHitmarkerPayload.STREAM_CODEC,
                ModNetwork::handlePlasmaHitmarker
        );
        registrar.playToServer(
                PlasmaRifleFirePayload.TYPE,
                PlasmaRifleFirePayload.STREAM_CODEC,
                ModNetwork::handlePlasmaRifleFire
        );
        registrar.playToServer(
                ToggleRifleModePayload.TYPE,
                ToggleRifleModePayload.STREAM_CODEC,
                ModNetwork::handleToggleRifleMode
        );
        registrar.playToServer(
                SelectBlueprintPayload.TYPE,
                SelectBlueprintPayload.STREAM_CODEC,
                ModNetwork::handleSelectBlueprint
        );
    }

    private static void handleSelectBlueprint(SelectBlueprintPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer serverPlayer
                    && serverPlayer.blockPosition().distSqr(payload.pos()) <= 100.0
                    && serverPlayer.level().getBlockEntity(payload.pos()) instanceof FabricationBenchBlockEntity be) {
                be.setSelectedBlueprintId(payload.blueprintId());
            }
        });
    }

    private static void handlePlasmaRifleFire(PlasmaRifleFirePayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer serverPlayer) {
                ItemStack stack = serverPlayer.getMainHandItem();
                if (stack.getItem() instanceof PlasmaRifleItem rifle) {
                    rifle.fireServer(serverPlayer, stack, payload.ads());
                }
            }
        });
    }

    private static void handleToggleRifleMode(ToggleRifleModePayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer serverPlayer) {
                ItemStack stack = serverPlayer.getMainHandItem();
                if (stack.getItem() instanceof PlasmaRifleItem rifle) {
                    rifle.toggleMode(serverPlayer, stack);
                }
            }
        });
    }

    private static Runnable clientHitmarkerHandler = () -> {};

    public static void setClientHitmarkerHandler(Runnable handler) {
        clientHitmarkerHandler = handler;
    }

    private static void handlePlasmaHitmarker(PlasmaHitmarkerPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> clientHitmarkerHandler.run());
    }

    private static void handlePlasmaPistolFire(PlasmaPistolFirePayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer serverPlayer) {
                ItemStack stack = serverPlayer.getMainHandItem();
                if (stack.getItem() instanceof PlasmaPistolItem pistol) {
                    pistol.fireServer(serverPlayer, stack, payload.ads());
                }
            }
        });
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

    public record PlasmaPistolFirePayload(boolean ads) implements CustomPacketPayload {
        public static final Type<PlasmaPistolFirePayload> TYPE =
                new Type<>(ResourceLocation.fromNamespaceAndPath(LunaDesolate.MODID, "plasma_pistol_fire"));

        public static final StreamCodec<ByteBuf, PlasmaPistolFirePayload> STREAM_CODEC =
                StreamCodec.composite(
                        ByteBufCodecs.BOOL,
                        PlasmaPistolFirePayload::ads,
                        PlasmaPistolFirePayload::new
                );

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    public record PlasmaHitmarkerPayload() implements CustomPacketPayload {
        public static final Type<PlasmaHitmarkerPayload> TYPE =
                new Type<>(ResourceLocation.fromNamespaceAndPath(LunaDesolate.MODID, "plasma_hitmarker"));

        public static final StreamCodec<ByteBuf, PlasmaHitmarkerPayload> STREAM_CODEC =
                StreamCodec.unit(new PlasmaHitmarkerPayload());

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    public record PlasmaRifleFirePayload(boolean ads) implements CustomPacketPayload {
        public static final Type<PlasmaRifleFirePayload> TYPE =
                new Type<>(ResourceLocation.fromNamespaceAndPath(LunaDesolate.MODID, "plasma_rifle_fire"));

        public static final StreamCodec<ByteBuf, PlasmaRifleFirePayload> STREAM_CODEC =
                StreamCodec.composite(
                        ByteBufCodecs.BOOL,
                        PlasmaRifleFirePayload::ads,
                        PlasmaRifleFirePayload::new
                );

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    public record ToggleRifleModePayload() implements CustomPacketPayload {
        public static final Type<ToggleRifleModePayload> TYPE =
                new Type<>(ResourceLocation.fromNamespaceAndPath(LunaDesolate.MODID, "toggle_rifle_mode"));

        public static final StreamCodec<ByteBuf, ToggleRifleModePayload> STREAM_CODEC =
                StreamCodec.unit(new ToggleRifleModePayload());

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    public record SelectBlueprintPayload(BlockPos pos, String blueprintId) implements CustomPacketPayload {
        public static final Type<SelectBlueprintPayload> TYPE =
                new Type<>(ResourceLocation.fromNamespaceAndPath(LunaDesolate.MODID, "select_blueprint"));

        public static final StreamCodec<ByteBuf, SelectBlueprintPayload> STREAM_CODEC =
                StreamCodec.composite(
                        BlockPos.STREAM_CODEC,
                        SelectBlueprintPayload::pos,
                        ByteBufCodecs.STRING_UTF8,
                        SelectBlueprintPayload::blueprintId,
                        SelectBlueprintPayload::new
                );

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }
}
