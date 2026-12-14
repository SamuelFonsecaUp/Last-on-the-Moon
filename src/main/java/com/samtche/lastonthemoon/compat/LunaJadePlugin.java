package com.samtche.lastonthemoon.compat;

import com.samtche.lastonthemoon.LunaDesolate;
import com.samtche.lastonthemoon.block.SimpleMachineBlock;
import com.samtche.lastonthemoon.block.entity.ElectrolyzerBlockEntity;
import com.samtche.lastonthemoon.block.entity.OxygenSealerBlockEntity;
import com.samtche.lastonthemoon.client.ModClientConfig;
import com.samtche.lastonthemoon.item.BasicEvaChestplateItem;
import com.samtche.lastonthemoon.registry.ModItems;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.IWailaClientRegistration;
import snownee.jade.api.IWailaPlugin;
import snownee.jade.api.WailaPlugin;
import snownee.jade.api.config.IPluginConfig;

/**
 * Integrates Jade with the EVA Suit:
 * - Hides Jade's HUD unless the player wears the EVA helmet and has the Tactical Scanner Module installed.
 * - Adds O2 & sealing telemetry to Last on the Moon machines.
 */
@WailaPlugin
public class LunaJadePlugin implements IWailaPlugin {
    public static final ResourceLocation MACHINE_TELEMETRY_UID =
            ResourceLocation.fromNamespaceAndPath(LunaDesolate.MODID, "machine_telemetry");

    @Override
    public void registerClient(IWailaClientRegistration registration) {
        registration.addBeforeRenderCallback((box, rect, guiGraphics, accessor) -> {
            if (!ModClientConfig.requireScannerForJade()) {
                return false;
            }
            Player player = Minecraft.getInstance().player;
            if (player == null) {
                return true;
            }
            boolean hasHelmet = player.getItemBySlot(EquipmentSlot.HEAD).is(ModItems.BASIC_EVA_HELMET.get());
            ItemStack chest = player.getItemBySlot(EquipmentSlot.CHEST);
            boolean hasModule = chest.is(ModItems.BASIC_EVA_CHESTPLATE.get())
                    && BasicEvaChestplateItem.hasModule(chest, ModItems.SCANNER_MODULE.get());
            return !(hasHelmet && hasModule);
        });

        registration.registerBlockComponent(new IBlockComponentProvider() {
            @Override
            public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
                if (accessor.getBlockEntity() instanceof OxygenSealerBlockEntity sealer) {
                    if (sealer.isSealed()) {
                        tooltip.add(Component.translatable("jade.lastonthemoon.sealer.sealed", sealer.getSealedVolume())
                                .withStyle(ChatFormatting.GREEN));
                    } else {
                        tooltip.add(Component.translatable("jade.lastonthemoon.sealer.leak")
                                .withStyle(ChatFormatting.RED));
                    }
                    tooltip.add(Component.translatable("jade.lastonthemoon.oxygen", sealer.getOxygenMb())
                            .withStyle(ChatFormatting.AQUA));
                } else if (accessor.getBlockEntity() instanceof ElectrolyzerBlockEntity elec) {
                    tooltip.add(Component.translatable("jade.lastonthemoon.oxygen", elec.getOxygenMb())
                            .withStyle(ChatFormatting.AQUA));
                }
            }

            @Override
            public ResourceLocation getUid() {
                return MACHINE_TELEMETRY_UID;
            }
        }, SimpleMachineBlock.class);
    }
}
