package com.samtche.lastonthemoon.item;

import com.samtche.lastonthemoon.LunaDesolate;
import com.samtche.lastonthemoon.registry.ModItems;
import com.samtche.lastonthemoon.registry.ModParticles;
import com.samtche.lastonthemoon.registry.ModTags;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DiggerItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Tier 1 Extraction Claw: the player's first mechanical lunar extraction tool.
 * Right-click is locked; holding Left-click fires a 3D laser beam that harvests
 * Tier 1 primary rocks & ores (lunar regolith, lunar basalt, cobblestone,
 * lunar iron, lunar graphite/carbon, lunar quartz, scrap) without vanilla
 * breaking or swing animations.
 */
@EventBusSubscriber(modid = LunaDesolate.MODID)
public class ExtractionClawItem extends DiggerItem {
    public static final double LASER_RANGE = 4.5;

    public static final Tier TIER_1_CLAW = new Tier() {
        @Override
        public int getUses() {
            return 220;
        }

        @Override
        public float getSpeed() {
            return 5.0F;
        }

        @Override
        public float getAttackDamageBonus() {
            return 1.5F;
        }

        @Override
        public TagKey<Block> getIncorrectBlocksForDrops() {
            return BlockTags.INCORRECT_FOR_STONE_TOOL;
        }

        @Override
        public int getEnchantmentValue() {
            return 10;
        }

        @Override
        public Ingredient getRepairIngredient() {
            return Ingredient.of(ModItems.SCRAP_METAL.get());
        }
    };

    private static final Map<UUID, LaserMiningState> ACTIVE_LASERS = new ConcurrentHashMap<>();

    public ExtractionClawItem(Properties properties) {
        super(TIER_1_CLAW, ModTags.Blocks.CLAW_TIER_1_MINEABLE,
                properties.attributes(DiggerItem.createAttributes(TIER_1_CLAW, 1.5F, -2.6F)));
    }

    /**
     * Disable traditional left-click block breaking; extraction is handled by the laser beam.
     */
    @Override
    public boolean canAttackBlock(BlockState state, Level level, BlockPos pos, Player player) {
        return false;
    }

    /**
     * Suppress the vanilla arm-swing animation on left-click.
     */
    @Override
    public boolean onEntitySwing(ItemStack stack, LivingEntity entity, InteractionHand hand) {
        return true;
    }

    /**
     * Right-click is locked for the Tier 1 Extraction Claw.
     */
    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        return InteractionResultHolder.pass(player.getItemInHand(hand));
    }

    public static void setLaserActive(ServerPlayer player, boolean active) {
        if (!active) {
            ACTIVE_LASERS.remove(player.getUUID());
            return;
        }
        if (player.getMainHandItem().is(ModItems.EXTRACTION_CLAW_TIER1.get())) {
            ACTIVE_LASERS.computeIfAbsent(player.getUUID(), id -> new LaserMiningState());
        }
    }

    @SubscribeEvent
    public static void onPlayerLoggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        ACTIVE_LASERS.remove(event.getEntity().getUUID());
    }

    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event) {
        if (ACTIVE_LASERS.isEmpty()) {
            return;
        }
        MinecraftServer server = event.getServer();
        Iterator<Map.Entry<UUID, LaserMiningState>> it = ACTIVE_LASERS.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<UUID, LaserMiningState> entry = it.next();
            ServerPlayer player = server.getPlayerList().getPlayer(entry.getKey());
            if (player == null || !player.isAlive() || player.isRemoved()) {
                it.remove();
                continue;
            }
            ItemStack stack = player.getMainHandItem();
            if (!stack.is(ModItems.EXTRACTION_CLAW_TIER1.get())) {
                it.remove();
                continue;
            }
            tickPlayerLaser(player, stack, entry.getValue());
        }
    }

    private static void tickPlayerLaser(ServerPlayer player, ItemStack stack, LaserMiningState state) {
        ServerLevel serverLevel = player.serverLevel();
        Vec3 eye = player.getEyePosition(1.0F);
        Vec3 look = player.getLookAngle();
        Vec3 end = eye.add(look.scale(LASER_RANGE));

        BlockHitResult hit = serverLevel.clip(new ClipContext(
                eye, end, ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, player));

        state.soundCooldown++;
        if (state.soundCooldown % 10 == 1) {
            serverLevel.playSound(null, player.blockPosition(), SoundEvents.BEACON_AMBIENT,
                    SoundSource.PLAYERS, 0.18F, 1.85F);
        }

        if (hit.getType() != HitResult.Type.BLOCK) {
            state.resetTarget();
            return;
        }

        BlockPos targetPos = hit.getBlockPos();
        BlockState targetState = serverLevel.getBlockState(targetPos);
        if (targetState.isAir() || !targetState.is(ModTags.Blocks.CLAW_TIER_1_MINEABLE)) {
            state.resetTarget();
            return;
        }

        float destroySpeed = targetState.getDestroySpeed(serverLevel, targetPos);
        if (destroySpeed < 0.0F) {
            state.resetTarget();
            return;
        }

        if (!targetPos.equals(state.pos)) {
            state.pos = targetPos.immutable();
            state.ticks = 0;
        }

        state.ticks++;
        int requiredTicks = Math.max(8, Math.round(destroySpeed * 9.0F));
        if (state.ticks >= requiredTicks) {
            state.resetTarget();
            breakBlockWithLaser(serverLevel, player, targetPos, targetState, stack);
        }
    }

    private static void breakBlockWithLaser(ServerLevel serverLevel, ServerPlayer player,
                                            BlockPos targetPos, BlockState targetState, ItemStack stack) {
        if (player.blockActionRestricted(serverLevel, targetPos, player.gameMode.getGameModeForPlayer())) {
            return;
        }
        BlockEvent.BreakEvent breakEvent = new BlockEvent.BreakEvent(serverLevel, targetPos, targetState, player);
        NeoForge.EVENT_BUS.post(breakEvent);
        if (breakEvent.isCanceled()) {
            return;
        }

        BlockEntity blockEntity = serverLevel.getBlockEntity(targetPos);
        boolean isCreative = player.isCreative();
        boolean removed = targetState.onDestroyedByPlayer(
                serverLevel, targetPos, player, !isCreative, serverLevel.getFluidState(targetPos));
        if (!removed) {
            return;
        }

        targetState.getBlock().destroy(serverLevel, targetPos, targetState);
        if (!isCreative) {
            targetState.getBlock().playerDestroy(serverLevel, player, targetPos, targetState, blockEntity, stack);
            stack.hurtAndBreak(1, player, EquipmentSlot.MAINHAND);
        }
        serverLevel.playSound(null, targetPos,
                targetState.getSoundType(serverLevel, targetPos, player).getBreakSound(),
                SoundSource.BLOCKS, 0.75F, 1.0F);
        serverLevel.sendParticles(
                ModParticles.SELENITE_SPORE.get(),
                targetPos.getX() + 0.5, targetPos.getY() + 0.5, targetPos.getZ() + 0.5,
                4, 0.18, 0.18, 0.18, 0.02
        );
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.lastonthemoon.extraction_claw_tier1.desc")
                .withStyle(ChatFormatting.AQUA));
        tooltip.add(Component.translatable("tooltip.lastonthemoon.extraction_claw_tier1.beam")
                .withStyle(ChatFormatting.GRAY));
    }

    private static final class LaserMiningState {
        BlockPos pos;
        int ticks;
        int soundCooldown;

        void resetTarget() {
            this.pos = null;
            this.ticks = 0;
        }
    }
}
