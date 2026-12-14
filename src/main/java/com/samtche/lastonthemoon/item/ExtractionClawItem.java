package com.samtche.lastonthemoon.item;

import com.samtche.lastonthemoon.registry.ModItems;
import com.samtche.lastonthemoon.registry.ModParticles;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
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
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/**
 * Tier 1 Extraction Claw: the player's first powered mechanical lunar mining tool.
 * Harvests Tier 1 ores (lunar iron, graphite/carbon, lunar quartz, scrap) and emits
 * a weak cyan laser beam with Selene Moth spores ({@code selenite_spore}) when triggered.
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

    public ExtractionClawItem(Properties properties) {
        super(TIER_1_CLAW, BlockTags.MINEABLE_WITH_PICKAXE,
                properties.attributes(DiggerItem.createAttributes(TIER_1_CLAW, 1.5F, -2.6F)));
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity entity) {
        return 72000;
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.BOW;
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
        Vec3 right = look.cross(new Vec3(0, 1, 0)).normalize();
        if (right.lengthSqr() < 0.001) {
            right = new Vec3(1, 0, 0);
        }
        // Start beam from the center emitter between the claw pincers
        Vec3 start = eye.add(look.scale(0.55)).add(right.scale(0.22)).add(0, -0.16, 0);
        Vec3 end = eye.add(look.scale(LASER_RANGE));

        BlockHitResult hit = level.clip(new ClipContext(
                eye, end, ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, player));
        Vec3 impact = hit.getType() == HitResult.Type.BLOCK ? hit.getLocation() : end;

        if (level.isClientSide()) {
            // Local weak beam preview with Selene Moth spores
            if (remainingUseTicks % 2 == 0) {
                spawnBeamSporesClient(level, start, impact);
            }
            return;
        }

        if (level instanceof ServerLevel serverLevel && remainingUseTicks % 2 == 0) {
            spawnBeamSporesServer(serverLevel, start, impact);
        }

        // Weak extraction pulse: lightly damages nearby entities in the beam or chips soft/Tier-1 blocks
        if (remainingUseTicks % 10 == 0) {
            if (hit.getType() == HitResult.Type.BLOCK) {
                BlockPos targetPos = hit.getBlockPos();
                BlockState targetState = level.getBlockState(targetPos);
                if (!targetState.isAir() && targetState.getDestroySpeed(level, targetPos) >= 0.0F
                        && isCorrectToolForDrops(stack, targetState)) {
                    level.playSound(null, targetPos, SoundEvents.AMETHYST_BLOCK_CHIME,
                            SoundSource.BLOCKS, 0.2F, 1.9F);
                }
            }
            if (remainingUseTicks % 20 == 0) {
                EquipmentSlot slot = player.getUsedItemHand() == InteractionHand.MAIN_HAND
                        ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND;
                stack.hurtAndBreak(1, player, slot);
            }
        }
    }

    @Override
    public boolean mineBlock(ItemStack stack, Level level, BlockState state, BlockPos pos, LivingEntity miningEntity) {
        if (level instanceof ServerLevel serverLevel && state.getDestroySpeed(level, pos) != 0.0F) {
            serverLevel.sendParticles(
                    ModParticles.SELENITE_SPORE.get(),
                    pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5,
                    6, 0.25, 0.25, 0.25, 0.02
            );
        }
        return super.mineBlock(stack, level, state, pos, miningEntity);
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
}
