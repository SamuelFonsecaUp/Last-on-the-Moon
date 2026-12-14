package com.samtche.lastonthemoon.item;

import com.samtche.lastonthemoon.registry.ModItems;
import com.samtche.lastonthemoon.registry.ModParticles;
import com.samtche.lastonthemoon.registry.ModTags;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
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
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.level.BlockEvent;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Tier 1 Extraction Claw: the player's first mechanical lunar extraction tool.
 * Does not break blocks traditionally with left-click; instead:
 * - Left-click emits a weak selenite-spore laser pulse.
 * - Hold Right-click fires the extraction laser to harvest Tier 1 primary rocks & ores
 *   (lunar regolith, lunar basalt, cobblestone, lunar iron, lunar graphite/carbon, lunar quartz, scrap).
 */
public class ExtractionClawItem extends DiggerItem {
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

    private static final double LASER_RANGE = 4.5;
    private static final Map<UUID, LaserMiningState> MINING_STATES = new ConcurrentHashMap<>();

    public ExtractionClawItem(Properties properties) {
        super(TIER_1_CLAW, ModTags.Blocks.CLAW_TIER_1_MINEABLE,
                properties.attributes(DiggerItem.createAttributes(TIER_1_CLAW, 1.5F, -2.6F)));
    }

    /**
     * Disable traditional left-click block breaking; extraction is done via the right-click laser.
     */
    @Override
    public boolean canAttackBlock(BlockState state, Level level, BlockPos pos, Player player) {
        return false;
    }

    /**
     * Left-click fires a weak laser pulse with Selene Moth spores without breaking blocks.
     */
    @Override
    public boolean onEntitySwing(ItemStack stack, LivingEntity entity, InteractionHand hand) {
        if (entity instanceof Player player) {
            Level level = player.level();
            Vec3 eye = player.getEyePosition(1.0F);
            Vec3 look = player.getLookAngle();
            Vec3 start = computeEmitterStart(eye, look);
            Vec3 end = eye.add(look.scale(LASER_RANGE));
            BlockHitResult hit = level.clip(new ClipContext(
                    eye, end, ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, player));
            Vec3 impact = hit.getType() == HitResult.Type.BLOCK ? hit.getLocation() : end;

            if (level.isClientSide()) {
                spawnBeamSporesClient(level, start, impact);
            } else if (level instanceof ServerLevel serverLevel) {
                spawnBeamSporesServer(serverLevel, start, impact);
                level.playSound(null, player.blockPosition(), SoundEvents.AMETHYST_BLOCK_CHIME,
                        SoundSource.PLAYERS, 0.22F, 1.85F);
            }
        }
        return true;
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity entity) {
        return 72000;
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.NONE;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        player.startUsingItem(hand);
        if (!level.isClientSide()) {
            level.playSound(null, player.blockPosition(), SoundEvents.BEACON_ACTIVATE,
                    SoundSource.PLAYERS, 0.25F, 1.85F);
        }
        return InteractionResultHolder.consume(stack);
    }

    @Override
    public void onUseTick(Level level, LivingEntity livingEntity, ItemStack stack, int remainingUseTicks) {
        if (!(livingEntity instanceof Player player)) {
            return;
        }

        Vec3 eye = player.getEyePosition(1.0F);
        Vec3 look = player.getLookAngle();
        Vec3 start = computeEmitterStart(eye, look);
        Vec3 end = eye.add(look.scale(LASER_RANGE));

        BlockHitResult hit = level.clip(new ClipContext(
                eye, end, ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, player));
        Vec3 impact = hit.getType() == HitResult.Type.BLOCK ? hit.getLocation() : end;

        if (level.isClientSide()) {
            if (remainingUseTicks % 2 == 0) {
                spawnBeamSporesClient(level, start, impact);
            }
            return;
        }

        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }
        if (remainingUseTicks % 2 == 0) {
            spawnBeamSporesServer(serverLevel, start, impact);
        }

        if (hit.getType() != HitResult.Type.BLOCK) {
            clearMiningProgress(player);
            return;
        }

        BlockPos targetPos = hit.getBlockPos();
        BlockState targetState = serverLevel.getBlockState(targetPos);
        if (targetState.isAir() || !targetState.is(ModTags.Blocks.CLAW_TIER_1_MINEABLE)) {
            clearMiningProgress(player);
            return;
        }

        float destroySpeed = targetState.getDestroySpeed(serverLevel, targetPos);
        if (destroySpeed < 0.0F) {
            clearMiningProgress(player);
            return;
        }

        int requiredTicks = Math.max(8, Math.round(destroySpeed * 9.0F));
        LaserMiningState state = MINING_STATES.get(player.getUUID());
        if (state == null || !state.pos.equals(targetPos)) {
            state = new LaserMiningState(targetPos.immutable(), 0);
            MINING_STATES.put(player.getUUID(), state);
        }

        state.ticks++;
        if (state.ticks % 3 == 0) {
            serverLevel.sendParticles(ModParticles.SELENITE_SPORE.get(),
                    impact.x, impact.y, impact.z, 2, 0.08, 0.08, 0.08, 0.015);
            serverLevel.sendParticles(ParticleTypes.ELECTRIC_SPARK,
                    impact.x, impact.y, impact.z, 1, 0.06, 0.06, 0.06, 0.02);
        }

        if (state.ticks >= requiredTicks) {
            MINING_STATES.remove(player.getUUID());
            breakBlockWithLaser(serverLevel, player, targetPos, targetState, stack);
        }
    }

    @Override
    public void releaseUsing(ItemStack stack, Level level, LivingEntity livingEntity, int timeCharged) {
        if (!level.isClientSide() && livingEntity instanceof Player player) {
            clearMiningProgress(player);
        }
    }

    private static void clearMiningProgress(Player player) {
        MINING_STATES.remove(player.getUUID());
    }

    private static void breakBlockWithLaser(ServerLevel serverLevel, Player player,
                                            BlockPos targetPos, BlockState targetState, ItemStack stack) {
        if (player instanceof ServerPlayer serverPlayer) {
            if (serverPlayer.blockActionRestricted(serverLevel, targetPos, serverPlayer.gameMode.getGameModeForPlayer())) {
                return;
            }
            BlockEvent.BreakEvent breakEvent = new BlockEvent.BreakEvent(serverLevel, targetPos, targetState, serverPlayer);
            NeoForge.EVENT_BUS.post(breakEvent);
            if (breakEvent.isCanceled()) {
                return;
            }
        }

        BlockEntity blockEntity = serverLevel.getBlockEntity(targetPos);
        boolean isCreative = player.getAbilities().instabuild;
        boolean removed = targetState.onDestroyedByPlayer(
                serverLevel, targetPos, player, !isCreative, serverLevel.getFluidState(targetPos));
        if (!removed) {
            return;
        }

        targetState.getBlock().destroy(serverLevel, targetPos, targetState);
        if (!isCreative) {
            targetState.getBlock().playerDestroy(serverLevel, player, targetPos, targetState, blockEntity, stack);
            EquipmentSlot slot = player.getUsedItemHand() == InteractionHand.MAIN_HAND
                    ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND;
            stack.hurtAndBreak(1, player, slot);
        }
        serverLevel.levelEvent(2001, targetPos, Block.getId(targetState));
        serverLevel.sendParticles(
                ModParticles.SELENITE_SPORE.get(),
                targetPos.getX() + 0.5, targetPos.getY() + 0.5, targetPos.getZ() + 0.5,
                10, 0.25, 0.25, 0.25, 0.03
        );
    }

    private static Vec3 computeEmitterStart(Vec3 eye, Vec3 look) {
        Vec3 right = look.cross(new Vec3(0, 1, 0));
        if (right.lengthSqr() < 0.001) {
            right = new Vec3(1, 0, 0);
        } else {
            right = right.normalize();
        }
        return eye.add(look.scale(0.55)).add(right.scale(0.22)).add(0, -0.16, 0);
    }

    private static void spawnBeamSporesClient(Level level, Vec3 start, Vec3 end) {
        Vec3 diff = end.subtract(start);
        int steps = 7;
        for (int i = 0; i <= steps; i++) {
            double t = i / (double) steps;
            Vec3 p = start.add(diff.scale(t));
            level.addParticle(ModParticles.SELENITE_SPORE.get(),
                    p.x, p.y, p.z,
                    (level.random.nextDouble() - 0.5) * 0.015,
                    0.01,
                    (level.random.nextDouble() - 0.5) * 0.015);
        }
    }

    private static void spawnBeamSporesServer(ServerLevel level, Vec3 start, Vec3 end) {
        Vec3 diff = end.subtract(start);
        int steps = 6;
        for (int i = 0; i <= steps; i += 2) {
            double t = i / (double) steps;
            Vec3 p = start.add(diff.scale(t));
            level.sendParticles(ModParticles.SELENITE_SPORE.get(),
                    p.x, p.y, p.z, 1, 0.02, 0.02, 0.02, 0.005);
        }
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.lastonthemoon.extraction_claw_tier1.desc")
                .withStyle(ChatFormatting.AQUA));
        tooltip.add(Component.translatable("tooltip.lastonthemoon.extraction_claw_tier1.beam")
                .withStyle(ChatFormatting.GRAY));
    }

    private static final class LaserMiningState {
        final BlockPos pos;
        int ticks;

        LaserMiningState(BlockPos pos, int ticks) {
            this.pos = pos;
            this.ticks = ticks;
        }
    }
}
