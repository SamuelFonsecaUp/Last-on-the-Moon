package com.samtche.lastonthemoon.event;

import com.samtche.lastonthemoon.LunaDesolate;
import com.samtche.lastonthemoon.config.ModCommonConfig;
import com.samtche.lastonthemoon.world.atmosphere.LunarEnvironmentHelper;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.CandleBlock;
import net.minecraft.world.level.block.RespawnAnchorBlock;
import net.minecraft.world.level.block.TorchBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.FinalizeSpawnEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/**
 * Enforces realistic lunar vacuum restrictions on vanilla mechanics:
 * 1. No combustion (torches, campfires, candles, fire, flint & steel) in vacuum.
 * 2. Liquid water sublimates instantly outside pressurized areas.
 * 3. Elytra gliding and firework rockets are disabled in vacuum.
 * 4. Beds and respawn anchors require a pressurized module.
 * 5. Overworld vanilla mobs/animals cannot naturally spawn on the Moon.
 */
@EventBusSubscriber(modid = LunaDesolate.MODID)
public final class LunarPhysicsEvents {
    private LunarPhysicsEvents() {
    }

    // [1] Block combustion blocks in vacuum
    @SubscribeEvent
    public static void onBlockPlaced(BlockEvent.EntityPlaceEvent event) {
        if (!(event.getLevel() instanceof Level level) || !LunarEnvironmentHelper.isMoon(level)) {
            return;
        }
        BlockPos pos = event.getPos();
        if (LunarEnvironmentHelper.isPressurized(level, pos, event.getEntity())) {
            return;
        }

        BlockState placed = event.getPlacedBlock();
        Block block = placed.getBlock();
        boolean isCombustionBlock =
                block instanceof TorchBlock
                        || block instanceof CampfireBlock
                        || block instanceof CandleBlock
                        || block instanceof BaseFireBlock
                        || placed.is(BlockTags.FIRE)
                        || placed.is(BlockTags.CAMPFIRES);

        if (isCombustionBlock) {
            event.setCanceled(true);
            level.playSound(null, pos, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.7F, 1.2F);
            if (level instanceof ServerLevel serverLevel) {
                serverLevel.sendParticles(ParticleTypes.SMOKE,
                        pos.getX() + 0.5, pos.getY() + 0.4, pos.getZ() + 0.5,
                        8, 0.15, 0.15, 0.15, 0.02);
            }
            if (event.getEntity() instanceof Player player && !level.isClientSide()) {
                player.displayClientMessage(
                        Component.translatable("message.lastonthemoon.vacuum.no_combustion").withStyle(ChatFormatting.RED), true);
            }
        }
    }

    @SubscribeEvent
    public static void onFlintAndSteelUse(PlayerInteractEvent.RightClickBlock event) {
        Level level = event.getLevel();
        if (!LunarEnvironmentHelper.isMoon(level)) {
            return;
        }
        BlockPos targetPos = event.getPos().relative(event.getFace() != null ? event.getFace() : Direction.UP);
        if (LunarEnvironmentHelper.isPressurized(level, targetPos, event.getEntity())) {
            return;
        }
        if (event.getItemStack().is(Items.FLINT_AND_STEEL) || event.getItemStack().is(Items.FIRE_CHARGE)) {
            event.setCanceled(true);
            level.playSound(null, targetPos, SoundEvents.FLINTANDSTEEL_USE, SoundSource.PLAYERS, 0.6F, 0.8F);
            if (!level.isClientSide()) {
                event.getEntity().displayClientMessage(
                        Component.translatable("message.lastonthemoon.vacuum.no_ignition").withStyle(ChatFormatting.RED), true);
            }
        }
    }

    // [2] Sublimate liquid water bucket in vacuum
    @SubscribeEvent
    public static void onWaterBucketUse(PlayerInteractEvent.RightClickBlock event) {
        Level level = event.getLevel();
        if (!LunarEnvironmentHelper.isMoon(level)) {
            return;
        }
        BlockPos targetPos = event.getPos().relative(event.getFace() != null ? event.getFace() : Direction.UP);
        if (LunarEnvironmentHelper.isPressurized(level, targetPos, event.getEntity())) {
            return;
        }
        if (event.getItemStack().is(Items.WATER_BUCKET)) {
            event.setCanceled(true);
            level.playSound(null, targetPos, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.8F, 1.4F);
            if (level instanceof ServerLevel serverLevel) {
                serverLevel.sendParticles(ParticleTypes.CLOUD,
                        targetPos.getX() + 0.5, targetPos.getY() + 0.5, targetPos.getZ() + 0.5,
                        16, 0.25, 0.25, 0.25, 0.04);
            }
            if (!level.isClientSide()) {
                event.getEntity().displayClientMessage(
                        Component.translatable("message.lastonthemoon.vacuum.water_sublimated").withStyle(ChatFormatting.AQUA), true);
            }
        }
    }

    // Extra protection: water flowing out of a pressurized room into vacuum sublimates
    @SubscribeEvent
    public static void onWaterNeighborNotify(BlockEvent.NeighborNotifyEvent event) {
        if (!(event.getLevel() instanceof ServerLevel serverLevel) || !LunarEnvironmentHelper.isMoon(serverLevel)) {
            return;
        }
        BlockPos pos = event.getPos();
        FluidState fluid = serverLevel.getFluidState(pos);
        if ((fluid.is(Fluids.WATER) || fluid.is(Fluids.FLOWING_WATER))
                && !LunarEnvironmentHelper.isPressurized(serverLevel, pos)) {
            serverLevel.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
            serverLevel.sendParticles(ParticleTypes.CLOUD,
                    pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5,
                    6, 0.2, 0.2, 0.2, 0.02);
        }
    }

    // [4] Disable Elytra gliding & firework rockets in vacuum
    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        Level level = player.level();
        if (!LunarEnvironmentHelper.isMoon(level)) {
            return;
        }
        if (player.isFallFlying() && !LunarEnvironmentHelper.isPressurized(level, player.blockPosition(), player)) {
            player.stopFallFlying();
            if (!level.isClientSide() && player.tickCount % 20 == 0) {
                player.displayClientMessage(
                        Component.translatable("message.lastonthemoon.vacuum.no_elytra").withStyle(ChatFormatting.YELLOW), true);
            }
        }
    }

    @SubscribeEvent
    public static void onFireworkRocketUse(PlayerInteractEvent.RightClickItem event) {
        Level level = event.getLevel();
        if (!LunarEnvironmentHelper.isMoon(level)) {
            return;
        }
        if (event.getItemStack().is(Items.FIREWORK_ROCKET)
                && !LunarEnvironmentHelper.isPressurized(level, event.getEntity().blockPosition(), event.getEntity())) {
            event.setCanceled(true);
            if (!level.isClientSide()) {
                event.getEntity().displayClientMessage(
                        Component.translatable("message.lastonthemoon.vacuum.no_firework").withStyle(ChatFormatting.RED), true);
            }
        }
    }

    // [5] Block beds and respawn anchors outside pressurized rooms
    @SubscribeEvent
    public static void onBedOrAnchorInteract(PlayerInteractEvent.RightClickBlock event) {
        Level level = event.getLevel();
        if (!LunarEnvironmentHelper.isMoon(level)) {
            return;
        }
        BlockPos pos = event.getPos();
        BlockState state = level.getBlockState(pos);
        if ((state.getBlock() instanceof BedBlock || state.getBlock() instanceof RespawnAnchorBlock)
                && !LunarEnvironmentHelper.isPressurized(level, pos, event.getEntity())) {
            event.setCanceled(true);
            if (!level.isClientSide()) {
                event.getEntity().displayClientMessage(
                        Component.translatable("message.lastonthemoon.vacuum.pressurize_bed").withStyle(ChatFormatting.RED), true);
            }
        }
    }

    // [6] Block vanilla Overworld mob/animal natural spawns on the Moon
    @SubscribeEvent
    public static void onEntityNaturalSpawn(FinalizeSpawnEvent event) {
        if (!(event.getLevel() instanceof ServerLevel level) || !LunarEnvironmentHelper.isMoon(level)) {
            return;
        }
        EntityType<?> type = event.getEntity().getType();
        String namespace = EntityType.getKey(type).getNamespace();
        if (!LunaDesolate.MODID.equals(namespace)) {
            if (!ModCommonConfig.blockVanillaMoonSpawns()) {
                return;
            }
            MobCategory category = type.getCategory();
            if (category == MobCategory.MONSTER
                    || category == MobCategory.CREATURE
                    || category == MobCategory.AMBIENT
                    || category == MobCategory.UNDERGROUND_WATER_CREATURE
                    || category == MobCategory.WATER_CREATURE) {
                event.setSpawnCancelled(true);
            }
        } else {
            MobSpawnType reason = event.getSpawnType();
            if ((reason == MobSpawnType.NATURAL || reason == MobSpawnType.CHUNK_GENERATION)
                    && level.random.nextInt(3) != 0) {
                event.setSpawnCancelled(true);
            }
        }
    }
}
