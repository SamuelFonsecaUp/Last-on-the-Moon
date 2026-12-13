package com.samtche.lastonthemoon.event;

import com.samtche.lastonthemoon.LunaDesolate;
import com.samtche.lastonthemoon.entity.AnorthositeTortoiseEntity;
import com.samtche.lastonthemoon.entity.CorruptedDrillDroneEntity;
import com.samtche.lastonthemoon.entity.LunarCrawlerEntity;
import com.samtche.lastonthemoon.entity.ResonanceCystEntity;
import com.samtche.lastonthemoon.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

/**
 * Applies contact/radiation damage to any living entity walking over Crimson Corruption blocks
 * unless they are native corruption fauna, the immune Anorthosite Tortoise, or wearing special protection.
 */
@EventBusSubscriber(modid = LunaDesolate.MODID)
public final class CorruptionHazardEvents {
    private CorruptionHazardEvents() {
    }

    @SubscribeEvent
    public static void onEntityTick(EntityTickEvent.Post event) {
        if (!(event.getEntity() instanceof LivingEntity living) || living.level().isClientSide() || !living.isAlive()) {
            return;
        }
        if (living.tickCount % 20 != 0) {
            return;
        }
        if (living instanceof LunarCrawlerEntity || living instanceof ResonanceCystEntity
                || living instanceof CorruptedDrillDroneEntity || living instanceof AnorthositeTortoiseEntity) {
            return;
        }
        if (living instanceof Player player && (player.isCreative() || player.isSpectator())) {
            return;
        }
        if (hasSpecialProtection(living)) {
            return;
        }

        BlockPos pos = living.blockPosition();
        if (isCorruptionBlock(living.level().getBlockState(pos))
                || isCorruptionBlock(living.level().getBlockState(pos.below()))) {
            living.hurt(living.damageSources().wither(), 1.5F);
        }
    }

    private static boolean hasSpecialProtection(LivingEntity entity) {
        for (EquipmentSlot slot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
            ItemStack stack = entity.getItemBySlot(slot);
            if (!stack.isEmpty() && stack.is(ResonanceCystEntity.INTERFERENCE_SHIELD_ARMOR)) {
                return true;
            }
        }
        return false;
    }

    private static boolean isCorruptionBlock(BlockState state) {
        return state.is(ModBlocks.CORRUPTED_REGOLITH.get())
                || state.is(ModBlocks.CORRUPTED_LUNAR_REGOLITH.get())
                || state.is(ModBlocks.CRIMSON_BIOMASS_BLOCK.get())
                || state.is(ModBlocks.CORRUPTED_LUNAR_BASALT.get())
                || state.is(ModBlocks.CORRUPTED_LUNAR_ICE.get())
                || state.is(ModBlocks.SPORE_GEYSER.get())
                || state.is(ModBlocks.CRYSTALLINE_CRIMSON_CLUSTER.get())
                || state.is(ModBlocks.CRIMSON_CRYSTALLINE_SPIKES.get())
                || state.is(ModBlocks.CRIMSON_SPORE_POD.get());
    }
}
