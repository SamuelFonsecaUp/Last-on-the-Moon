package com.samtche.lastonthemoon.event;

import com.samtche.lastonthemoon.LunaDesolate;
import com.samtche.lastonthemoon.block.entity.OxygenSealerBlockEntity;
import com.samtche.lastonthemoon.item.BasicEvaChestplateItem;
import com.samtche.lastonthemoon.item.DroneBatteryItem;
import com.samtche.lastonthemoon.item.OxygenTankItem;
import com.samtche.lastonthemoon.registry.ModAttachments;
import com.samtche.lastonthemoon.registry.ModBlocks;
import com.samtche.lastonthemoon.registry.ModItems;
import com.samtche.lastonthemoon.worldgen.ModWorldGen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingFallEvent;
import net.neoforged.neoforge.event.entity.living.LivingKnockBackEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/**
 * Handles lunar oxygen consumption, EVA suit chestplate tank/battery drain,
 * active module effects, and vacuum suffocation.
 */
@EventBusSubscriber(modid = LunaDesolate.MODID)
public final class PlayerOxygenHandler {
    private static final int MAX_LUNG_OXYGEN = 6000;

    private PlayerOxygenHandler() {
    }

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        if (player.level().isClientSide()) {
            return;
        }

        // Decay sonic interference
        int interference = player.getData(ModAttachments.SONIC_INTERFERENCE);
        if (interference > 0) {
            player.setData(ModAttachments.SONIC_INTERFERENCE, interference - 1);
        }

        ItemStack chest = player.getItemBySlot(EquipmentSlot.CHEST);
        boolean wearingSuit = !chest.isEmpty() && chest.getItem() instanceof BasicEvaChestplateItem;

        // Active powered modules
        if (wearingSuit) {
            handlePoweredModules(player, chest);
        }

        boolean isOnMoon = player.level().dimensionType().effectsLocation().equals(ModWorldGen.LUNAR_SKY_EFFECTS);
        if (!isOnMoon) {
            player.setData(ModAttachments.IN_PRESSURIZED_AREA, false);
            return;
        }

        // Check pressurized OxygenSealer volume every 10 ticks
        boolean pressurized = player.getData(ModAttachments.IN_PRESSURIZED_AREA);
        if (player.tickCount % 10 == 0) {
            pressurized = OxygenSealerBlockEntity.isPositionPressurized(player.level(), player.blockPosition());
            player.setData(ModAttachments.IN_PRESSURIZED_AREA, pressurized);
            if (!pressurized && !player.isCreative() && !player.isSpectator() && isNearOxygenFern(player)) {
                int lung = player.getData(ModAttachments.PLAYER_OXYGEN);
                if (lung < MAX_LUNG_OXYGEN) {
                    player.setData(ModAttachments.PLAYER_OXYGEN, Math.min(MAX_LUNG_OXYGEN, lung + 12));
                }
            }
        }

        if (player.isCreative() || player.isSpectator()) {
            return;
        }

        handleCorruptionExposure(player, pressurized, wearingSuit, chest);

        if (pressurized) {
            // Pressurized base: refill lung O2 & suit tank, clear electrostatic dust & hypothermia
            int lung = player.getData(ModAttachments.PLAYER_OXYGEN);
            if (lung < MAX_LUNG_OXYGEN) {
                player.setData(ModAttachments.PLAYER_OXYGEN, Math.min(MAX_LUNG_OXYGEN, lung + 10));
            }
            if (wearingSuit) {
                ItemStack tankStack = BasicEvaChestplateItem.getSlotStack(chest, BasicEvaChestplateItem.SLOT_OXYGEN);
                if (!tankStack.isEmpty() && tankStack.getItem() instanceof OxygenTankItem tank && !tank.isInfinite()) {
                    int cur = tank.getOxygen(tankStack);
                    if (cur < tank.getMaxOxygen()) {
                        tank.setOxygen(tankStack, Math.min(tank.getMaxOxygen(), cur + 10));
                        BasicEvaChestplateItem.setSlotStack(chest, BasicEvaChestplateItem.SLOT_OXYGEN, tankStack);
                    }
                }
            }
            if (player.getData(ModAttachments.ELECTROSTATIC_DUST) > 0) {
                player.setData(ModAttachments.ELECTROSTATIC_DUST, 0);
            }
            int hypo = player.getData(ModAttachments.HYPOTHERMIA_TICKS);
            if (hypo > 0) {
                player.setData(ModAttachments.HYPOTHERMIA_TICKS, Math.max(0, hypo - 5));
            }
            return;
        }

        // Thermal Stress (Cold of Dark Lunar Craters)
        boolean heated = false;
        if (wearingSuit) {
            ItemStack batStack = BasicEvaChestplateItem.getSlotStack(chest, BasicEvaChestplateItem.SLOT_ENERGY);
            if (!batStack.isEmpty() && batStack.getItem() instanceof DroneBatteryItem battery) {
                if (battery.getEnergy(batStack) > 0) {
                    heated = true;
                    if (player.tickCount % 40 == 0 && battery.consumeEnergy(batStack, 1)) {
                        BasicEvaChestplateItem.setSlotStack(chest, BasicEvaChestplateItem.SLOT_ENERGY, batStack);
                    }
                }
            }
        }
        int hypo = player.getData(ModAttachments.HYPOTHERMIA_TICKS);
        if (heated) {
            if (hypo > 0) {
                player.setData(ModAttachments.HYPOTHERMIA_TICKS, Math.max(0, hypo - 2));
            }
        } else {
            int nextHypo = Math.min(200, hypo + 1);
            player.setData(ModAttachments.HYPOTHERMIA_TICKS, nextHypo);
            if (nextHypo >= 160 && player.tickCount % 40 == 0) {
                player.hurt(player.damageSources().freeze(), 1.0F);
            }
        }

        // Abrasive Electrostatic Regolith Dust accumulation
        int dust = player.getData(ModAttachments.ELECTROSTATIC_DUST);
        if (player.tickCount % 20 == 0 && player.onGround() && player.getDeltaMovement().horizontalDistanceSqr() > 0.002) {
            BlockState below = player.level().getBlockState(player.blockPosition().below());
            if (below.is(ModBlocks.LUNAR_REGOLITH.get()) || below.is(ModBlocks.CORRUPTED_LUNAR_REGOLITH.get())) {
                dust = Math.min(1000, dust + 2);
                player.setData(ModAttachments.ELECTROSTATIC_DUST, dust);
            }
        }

        // Calculate O2 drain
        int drain = (player.isSprinting() || player.swinging || !player.onGround()) ? 2 : 1;
        if (interference > 0) {
            drain += 1;
        }
        if (dust >= 400 && player.tickCount % 10 == 0) {
            drain += 1;
        }
        if (wearingSuit && BasicEvaChestplateItem.hasModule(chest, ModItems.REBREATHER_MODULE.get())) {
            // 20% reduction
            if (player.tickCount % 5 == 0) {
                drain = Math.max(0, drain - 1);
            }
        }

        if (drain > 0) {
            int remainingDrain = drain;
            // 1. Drain from chestplate's dedicated oxygen_slot first
            if (wearingSuit) {
                remainingDrain = drainFromSuitSlot(chest, remainingDrain);
            }
            // 2. Drain from inventory tanks
            if (remainingDrain > 0) {
                remainingDrain = drainFromInventory(player, remainingDrain);
            }
            // 3. Drain from player's lung reserve
            if (remainingDrain > 0) {
                int lung = player.getData(ModAttachments.PLAYER_OXYGEN);
                int newLung = Math.max(0, lung - remainingDrain);
                player.setData(ModAttachments.PLAYER_OXYGEN, newLung);
                if (newLung == 0 && player.tickCount % 20 == 0) {
                    player.hurt(player.damageSources().drown(), 2.0F);
                }
            } else {
                // Refill lung reserve slowly if tank is supplying O2
                int lung = player.getData(ModAttachments.PLAYER_OXYGEN);
                if (lung < MAX_LUNG_OXYGEN && player.tickCount % 2 == 0) {
                    player.setData(ModAttachments.PLAYER_OXYGEN, Math.min(MAX_LUNG_OXYGEN, lung + 2));
                }
            }
        }
    }

    private static int drainFromSuitSlot(ItemStack chest, int amount) {
        ItemStack tankStack = BasicEvaChestplateItem.getSlotStack(chest, BasicEvaChestplateItem.SLOT_OXYGEN);
        if (tankStack.isEmpty() || !(tankStack.getItem() instanceof OxygenTankItem tank)) {
            return amount;
        }
        int current = tank.getOxygen(tankStack);
        if (current <= 0) {
            return amount;
        }
        int used = Math.min(current, amount);
        tank.setOxygen(tankStack, current - used);
        BasicEvaChestplateItem.setSlotStack(chest, BasicEvaChestplateItem.SLOT_OXYGEN, tankStack);
        return amount - used;
    }

    private static int drainFromInventory(Player player, int amount) {
        int remaining = amount;
        for (int i = 0; i < player.getInventory().getContainerSize() && remaining > 0; i++) {
            ItemStack stack = player.getInventory().getItem(i);
            if (stack.getItem() instanceof OxygenTankItem tank) {
                int current = tank.getOxygen(stack);
                if (current > 0) {
                    int used = Math.min(current, remaining);
                    tank.setOxygen(stack, current - used);
                    remaining -= used;
                }
            }
        }
        return remaining;
    }

    private static void handlePoweredModules(Player player, ItemStack chest) {
        boolean hasLamp = BasicEvaChestplateItem.hasModule(chest, ModItems.VISOR_LAMP_MODULE.get());
        boolean hasPing = BasicEvaChestplateItem.hasModule(chest, ModItems.SEISMIC_PING_MODULE.get());
        if (!hasLamp && !hasPing) {
            return;
        }

        ItemStack batStack = BasicEvaChestplateItem.getSlotStack(chest, BasicEvaChestplateItem.SLOT_ENERGY);
        if (batStack.isEmpty() || !(batStack.getItem() instanceof DroneBatteryItem battery)) {
            return;
        }

        if (hasLamp && player.tickCount % 10 == 0 && battery.consumeEnergy(batStack, 1)) {
            BasicEvaChestplateItem.setSlotStack(chest, BasicEvaChestplateItem.SLOT_ENERGY, batStack);
            player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 240, 0, true, false, false));
        }

        if (hasPing && player.tickCount % 100 == 0 && battery.consumeEnergy(batStack, 10)) {
            BasicEvaChestplateItem.setSlotStack(chest, BasicEvaChestplateItem.SLOT_ENERGY, batStack);
            int hits = countNearbyResources(player);
            if (hits > 0) {
                player.level().playSound(null, player.blockPosition(), SoundEvents.AMETHYST_BLOCK_CHIME,
                        SoundSource.PLAYERS, 0.7F, 1.4F);
                player.displayClientMessage(Component.translatable("message.lastonthemoon.seismic_ping", hits), true);
            }
        }
    }

    private static int countNearbyResources(Player player) {
        BlockPos center = player.blockPosition();
        int count = 0;
        for (int dx = -8; dx <= 8; dx++) {
            for (int dy = -4; dy <= 4; dy++) {
                for (int dz = -8; dz <= 8; dz++) {
                    BlockState state = player.level().getBlockState(center.offset(dx, dy, dz));
                    if (state.is(ModBlocks.LUNAR_ICE.get())
                            || state.is(ModBlocks.ANCIENT_SCRAP_BLOCK.get())
                            || state.is(ModBlocks.LUNAR_QUARTZ_ORE.get())
                            || state.is(ModBlocks.LUNAR_CARBON_ORE.get())
                            || state.is(ModBlocks.LUNAR_ILMENITE_ORE.get())
                            || state.is(ModBlocks.HELIUM3_ORE.get())) {
                        count++;
                    }
                }
            }
        }
        return count;
    }

    @SubscribeEvent
    public static void onLivingFall(LivingFallEvent event) {
        if (!(event.getEntity() instanceof Player player)) {
            return;
        }
        ItemStack chest = player.getItemBySlot(EquipmentSlot.CHEST);
        if (BasicEvaChestplateItem.hasModule(chest, ModItems.GRAV_DAMPER_MODULE.get())) {
            ItemStack batStack = BasicEvaChestplateItem.getSlotStack(chest, BasicEvaChestplateItem.SLOT_ENERGY);
            if (!batStack.isEmpty() && batStack.getItem() instanceof DroneBatteryItem battery
                    && battery.consumeEnergy(batStack, 5)) {
                BasicEvaChestplateItem.setSlotStack(chest, BasicEvaChestplateItem.SLOT_ENERGY, batStack);
                event.setDamageMultiplier(event.getDamageMultiplier() * 0.4F);
            }
        }
    }

    @SubscribeEvent
    public static void onLivingKnockBack(LivingKnockBackEvent event) {
        if (!(event.getEntity() instanceof Player player)) {
            return;
        }
        ItemStack chest = player.getItemBySlot(EquipmentSlot.CHEST);
        if (BasicEvaChestplateItem.hasModule(chest, ModItems.GRAV_DAMPER_MODULE.get())) {
            event.setStrength(event.getStrength() * 0.5F);
        }
    }

    /**
     * Returns the player's corruption tolerance threshold (0..1000 = 0%..100%)
     * based on equipped EVA suit / armor pieces and modules.
     */
    public static int getArmorCorruptionLimit(Player player) {
        int limit = 200; // Unarmored base: 20%
        ItemStack head = player.getItemBySlot(EquipmentSlot.HEAD);
        ItemStack chest = player.getItemBySlot(EquipmentSlot.CHEST);
        ItemStack legs = player.getItemBySlot(EquipmentSlot.LEGS);
        ItemStack feet = player.getItemBySlot(EquipmentSlot.FEET);

        limit += head.is(ModItems.BASIC_EVA_HELMET.get()) ? 150 : (head.getItem() instanceof ArmorItem ? 50 : 0);
        limit += chest.is(ModItems.BASIC_EVA_CHESTPLATE.get()) ? 250 : (chest.getItem() instanceof ArmorItem ? 70 : 0);
        limit += legs.is(ModItems.BASIC_EVA_LEGGINGS.get()) ? 150 : (legs.getItem() instanceof ArmorItem ? 50 : 0);
        limit += feet.is(ModItems.BASIC_EVA_BOOTS.get()) ? 150 : (feet.getItem() instanceof ArmorItem ? 40 : 0);

        if (chest.is(ModItems.BASIC_EVA_CHESTPLATE.get())
                && BasicEvaChestplateItem.hasModule(chest, ModItems.REBREATHER_MODULE.get())) {
            limit += 50;
        }
        return Math.min(1000, limit);
    }

    private static boolean isNearOxygenFern(Player player) {
        BlockPos center = player.blockPosition();
        for (BlockPos p : BlockPos.betweenClosed(center.offset(-4, -2, -4), center.offset(4, 2, 4))) {
            if (player.level().getBlockState(p).is(ModBlocks.OXYGEN_FERN.get())) {
                return true;
            }
        }
        return false;
    }

    private static void handleCorruptionExposure(Player player, boolean pressurized,
                                                 boolean wearingSuit, ItemStack chest) {
        int corruption = player.getData(ModAttachments.PLAYER_CORRUPTION);
        int limit = getArmorCorruptionLimit(player);

        if (player.tickCount % 10 == 0) {
            int delta = 0;
            BlockPos center = player.blockPosition();
            int blockExposure = 0;
            for (int dx = -3; dx <= 3; dx++) {
                for (int dy = -2; dy <= 2; dy++) {
                    for (int dz = -3; dz <= 3; dz++) {
                        Block b = player.level().getBlockState(center.offset(dx, dy, dz)).getBlock();
                        if (b == ModBlocks.SPORE_GEYSER.get()) {
                            blockExposure = Math.max(blockExposure, 18);
                        } else if (b == ModBlocks.CRIMSON_BIOMASS_BLOCK.get()
                                || b == ModBlocks.CORRUPTED_HIVE_PILLAR.get()
                                || b == ModBlocks.CRYSTALLINE_CRIMSON_CLUSTER.get()
                                || b == ModBlocks.CRIMSON_SPORE_POD.get()
                                || b == ModBlocks.PULSING_SPORE_CAP.get()) {
                            blockExposure = Math.max(blockExposure, 10);
                        } else if (b == ModBlocks.CORRUPTED_REGOLITH.get()
                                || b == ModBlocks.CORRUPTED_LUNAR_REGOLITH.get()
                                || b == ModBlocks.CORRUPTED_LUNAR_BASALT.get()
                                || b == ModBlocks.INFESTED_ANORTHOSITE.get()
                                || b == ModBlocks.CORRUPTED_LUNAR_ICE.get()
                                || b == ModBlocks.CRIMSON_VEIN_MESH.get()) {
                            blockExposure = Math.max(blockExposure, 6);
                        }
                    }
                }
            }
            delta += blockExposure;

            // Corrupted mobs nearby
            AABB box = player.getBoundingBox().inflate(5.0);
            for (LivingEntity mob : player.level().getEntitiesOfClass(LivingEntity.class, box)) {
                if (mob == player) {
                    continue;
                }
                String cls = mob.getClass().getSimpleName();
                if (cls.equals("LunarCrawlerEntity") || cls.equals("ResonanceCystEntity")
                        || cls.equals("CorruptedDrillDroneEntity")) {
                    delta += 8;
                    break;
                }
            }

            // Carrying corrupted items in inventory gives subtle buildup
            for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
                ItemStack stack = player.getInventory().getItem(i);
                if (!stack.isEmpty() && (stack.is(ModItems.CRIMSON_SHARD.get())
                        || stack.is(ModBlocks.CRIMSON_BIOMASS_BLOCK.get().asItem())
                        || stack.is(ModBlocks.CRYSTALLINE_CRIMSON_CLUSTER.get().asItem()))) {
                    delta += 2;
                    break;
                }
            }

            if (delta == 0 || pressurized) {
                delta = pressurized ? -18 : -6;
            }
            int next = Math.max(0, Math.min(1000, corruption + delta));
            if (next != corruption) {
                player.setData(ModAttachments.PLAYER_CORRUPTION, next);
                corruption = next;
            }
        }

        // Exceeding armor tolerance: very slow periodic damage (0.5 heart every 4 seconds)
        if (corruption > limit && player.tickCount % 80 == 0) {
            player.hurt(player.damageSources().magic(), 1.0F);
        }
    }
}
