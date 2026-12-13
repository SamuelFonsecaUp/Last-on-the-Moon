package com.samtche.lastonthemoon.registry;

import com.mojang.serialization.Codec;
import com.samtche.lastonthemoon.LunaDesolate;
import net.minecraft.network.codec.ByteBufCodecs;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

/**
 * Registers Data Attachments for persistent/synced player state.
 */
public final class ModAttachments {
    public static final DeferredRegister<AttachmentType<?>> ATTACHMENT_TYPES =
            DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, LunaDesolate.MODID);

    /**
     * Remaining ticks of sonic HUD interference caused by Resonance Cysts or corruption.
     */
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Integer>> SONIC_INTERFERENCE =
            ATTACHMENT_TYPES.register("sonic_interference", () -> AttachmentType.builder(() -> 0)
                    .serialize(Codec.INT)
                    .sync(ByteBufCodecs.VAR_INT)
                    .build());

    /**
     * Player's internal lung/emergency oxygen reserve in ticks (default 6000 = 5 minutes).
     */
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Integer>> PLAYER_OXYGEN =
            ATTACHMENT_TYPES.register("player_oxygen", () -> AttachmentType.builder(() -> 6000)
                    .serialize(Codec.INT)
                    .sync(ByteBufCodecs.VAR_INT)
                    .build());

    /**
     * Whether the player is currently inside an active pressurized Oxygen Sealer volume.
     */
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Boolean>> IN_PRESSURIZED_AREA =
            ATTACHMENT_TYPES.register("in_pressurized_area", () -> AttachmentType.builder(() -> false)
                    .serialize(Codec.BOOL)
                    .sync(ByteBufCodecs.BOOL)
                    .build());

    /**
     * Abrasive lunar regolith electrostatic dust accumulated on the EVA suit (0..1000).
     */
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Integer>> ELECTROSTATIC_DUST =
            ATTACHMENT_TYPES.register("electrostatic_dust", () -> AttachmentType.builder(() -> 0)
                    .serialize(Codec.INT)
                    .sync(ByteBufCodecs.VAR_INT)
                    .build());

    /**
     * Hypothermia buildup in lunar vacuum when suit thermal heating has no power (0..200).
     */
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Integer>> HYPOTHERMIA_TICKS =
            ATTACHMENT_TYPES.register("hypothermia_ticks", () -> AttachmentType.builder(() -> 0)
                    .serialize(Codec.INT)
                    .sync(ByteBufCodecs.VAR_INT)
                    .build());

    /**
     * Accumulated crimson corruption exposure on the player (0..1000 = 0.0%..100.0%).
     */
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Integer>> PLAYER_CORRUPTION =
            ATTACHMENT_TYPES.register("player_corruption", () -> AttachmentType.builder(() -> 0)
                    .serialize(Codec.INT)
                    .sync(ByteBufCodecs.VAR_INT)
                    .build());

    private ModAttachments() {
    }

    public static void register(IEventBus modEventBus) {
        ATTACHMENT_TYPES.register(modEventBus);
    }
}
