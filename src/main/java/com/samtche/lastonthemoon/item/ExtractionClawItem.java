package com.samtche.lastonthemoon.item;

import com.samtche.lastonthemoon.LunaDesolate;
import com.samtche.lastonthemoon.registry.ModItems;
import com.samtche.lastonthemoon.registry.ModParticles;
import com.samtche.lastonthemoon.registry.ModTags;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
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

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;

/**
 * Tiered Extraction Claw (Tier 1 to Tier 6).
 * Right-click is locked; holding Left-click fires a 3D laser beam that harvests
 * blocks belonging to the claw's tier tag without vanilla breaking or swing animations.
 * Upgrading on the future Upgrade Bench swaps to the next tier item (new skin + improved attributes).
 */
@EventBusSubscriber(modid = LunaDesolate.MODID)
public class ExtractionClawItem extends DiggerItem {
    public enum ClawTier implements Tier {
        TIER_1(1, 220, 5.0F, 4.5, 1.5F, 10, BlockTags.INCORRECT_FOR_STONE_TOOL,
                ModTags.Blocks.CLAW_TIER_1_MINEABLE, 0.15F, 0.90F, 1.00F,
                () -> ModItems.EXTRACTION_CLAW_TIER2.get()),
        TIER_2(2, 450, 7.0F, 5.0, 2.5F, 12, BlockTags.INCORRECT_FOR_IRON_TOOL,
                ModTags.Blocks.CLAW_TIER_2_MINEABLE, 0.22F, 0.55F, 1.00F,
                () -> ModItems.EXTRACTION_CLAW_TIER3.get()),
        TIER_3(3, 850, 9.5F, 5.5, 3.5F, 14, BlockTags.INCORRECT_FOR_IRON_TOOL,
                ModTags.Blocks.CLAW_TIER_3_MINEABLE, 1.00F, 0.78F, 0.18F,
                () -> ModItems.EXTRACTION_CLAW_TIER4.get()),
        TIER_4(4, 1400, 12.0F, 6.0, 4.5F, 16, BlockTags.INCORRECT_FOR_DIAMOND_TOOL,
                ModTags.Blocks.CLAW_TIER_4_MINEABLE, 0.15F, 1.00F, 0.65F,
                () -> ModItems.EXTRACTION_CLAW_TIER5.get()),
        TIER_5(5, 2200, 15.0F, 6.5, 5.5F, 18, BlockTags.INCORRECT_FOR_DIAMOND_TOOL,
                ModTags.Blocks.CLAW_TIER_5_MINEABLE, 0.75F, 0.30F, 1.00F,
                () -> ModItems.EXTRACTION_CLAW_TIER6.get()),
        TIER_6(6, 3600, 19.0F, 7.5, 7.0F, 22, BlockTags.INCORRECT_FOR_NETHERITE_TOOL,
                ModTags.Blocks.CLAW_TIER_6_MINEABLE, 1.00F, 0.22F, 0.35F,
                null);

        private final int level;
        private final int uses;
        private final float speed;
        private final double laserRange;
        private final float attackDamageBonus;
        private final int enchantmentValue;
        private final TagKey<Block> incorrectBlocks;
        private final TagKey<Block> mineableTag;
        private final float laserR;
        private final float laserG;
        private final float laserB;
        private final Supplier<ExtractionClawItem> nextTierSupplier;

        ClawTier(int level, int uses, float speed, double laserRange, float attackDamageBonus,
                 int enchantmentValue, TagKey<Block> incorrectBlocks, TagKey<Block> mineableTag,
                 float laserR, float laserG, float laserB,
                 Supplier<ExtractionClawItem> nextTierSupplier) {
            this.level = level;
            this.uses = uses;
            this.speed = speed;
            this.laserRange = laserRange;
            this.attackDamageBonus = attackDamageBonus;
            this.enchantmentValue = enchantmentValue;
            this.incorrectBlocks = incorrectBlocks;
            this.mineableTag = mineableTag;
            this.laserR = laserR;
            this.laserG = laserG;
            this.laserB = laserB;
            this.nextTierSupplier = nextTierSupplier;
        }

        public int tierLevel() {
            return level;
        }

        public double laserRange() {
            return laserRange;
        }

        public TagKey<Block> mineableTag() {
            return mineableTag;
        }

        public float laserR() {
            return laserR;
        }

        public float laserG() {
            return laserG;
        }

        public float laserB() {
            return laserB;
        }

        public Optional<ExtractionClawItem> nextTier() {
            return nextTierSupplier == null ? Optional.empty() : Optional.of(nextTierSupplier.get());
        }

        @Override
        public int getUses() {
            return uses;
        }

        @Override
        public float getSpeed() {
            return speed;
        }

        @Override
        public float getAttackDamageBonus() {
            return attackDamageBonus;
        }

        @Override
        public TagKey<Block> getIncorrectBlocksForDrops() {
            return incorrectBlocks;
        }

        @Override
        public int getEnchantmentValue() {
            return enchantmentValue;
        }

        @Override
        public Ingredient getRepairIngredient() {
            return Ingredient.of(ModItems.SCRAP_METAL.get());
        }
    }

    private static final Map<UUID, LaserMiningState> ACTIVE_LASERS = new ConcurrentHashMap<>();
    private final ClawTier clawTier;

    public ExtractionClawItem(ClawTier clawTier, Properties properties) {
        super(clawTier, clawTier.mineableTag(),
                properties.attributes(DiggerItem.createAttributes(clawTier, clawTier.getAttackDamageBonus(), -2.6F)));
        this.clawTier = clawTier;
    }

    public ClawTier getClawTier() {
        return clawTier;
    }

    /**
     * Returns all blocks currently harvestable by this claw tier (for Upgrade Bench preview).
     */
    public List<Block> getMineableBlocks() {
        List<Block> result = new ArrayList<>();
        for (Holder<Block> holder : BuiltInRegistries.BLOCK.getTagOrEmpty(clawTier.mineableTag())) {
            result.add(holder.value());
        }
        return result;
    }

    public Optional<ExtractionClawItem> getNextTier() {
        return clawTier.nextTier();
    }

    /**
     * Prevent the item from bobbing down/up when durability changes after breaking a block.
     */
    @Override
    public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
        return slotChanged;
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
     * Right-click is locked for the Extraction Claw.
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
        if (player.getMainHandItem().getItem() instanceof ExtractionClawItem) {
            boolean isNew = !ACTIVE_LASERS.containsKey(player.getUUID());
            ACTIVE_LASERS.computeIfAbsent(player.getUUID(), id -> new LaserMiningState());
            if (isNew) {
                player.serverLevel().playSound(null, player.blockPosition(), SoundEvents.BEACON_ACTIVATE,
                        SoundSource.PLAYERS, 0.16F, 1.95F);
            }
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
            if (!(stack.getItem() instanceof ExtractionClawItem clawItem)) {
                it.remove();
                continue;
            }
            tickPlayerLaser(player, stack, clawItem, entry.getValue());
        }
    }

    private static void tickPlayerLaser(ServerPlayer player, ItemStack stack,
                                        ExtractionClawItem clawItem, LaserMiningState state) {
        ServerLevel serverLevel = player.serverLevel();
        ClawTier tier = clawItem.getClawTier();
        Vec3 eye = player.getEyePosition(1.0F);
        Vec3 look = player.getLookAngle();
        Vec3 end = eye.add(look.scale(tier.laserRange()));

        BlockHitResult hit = serverLevel.clip(new ClipContext(
                eye, end, ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, player));

        state.soundCooldown++;
        if (state.soundCooldown % 5 == 1) {
            serverLevel.playSound(null, player.blockPosition(), SoundEvents.GUARDIAN_ATTACK,
                    SoundSource.PLAYERS, 0.14F, 1.65F + tier.tierLevel() * 0.08F);
        }

        if (hit.getType() != HitResult.Type.BLOCK) {
            state.resetTarget();
            return;
        }

        BlockPos targetPos = hit.getBlockPos();
        BlockState targetState = serverLevel.getBlockState(targetPos);
        if (targetState.isAir() || !targetState.is(tier.mineableTag())) {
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
        int requiredTicks = Math.max(4, Math.round((destroySpeed * 45.0F) / tier.getSpeed()));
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
        serverLevel.playSound(null, targetPos, SoundEvents.AMETHYST_BLOCK_CHIME,
                SoundSource.PLAYERS, 0.28F, 1.55F);
        serverLevel.sendParticles(
                ModParticles.SELENITE_SPORE.get(),
                targetPos.getX() + 0.5, targetPos.getY() + 0.5, targetPos.getZ() + 0.5,
                4, 0.18, 0.18, 0.18, 0.02
        );
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        String keyPrefix = "tooltip.lastonthemoon.extraction_claw_tier" + clawTier.tierLevel();
        tooltip.add(Component.translatable(keyPrefix + ".desc").withStyle(ChatFormatting.AQUA));
        tooltip.add(Component.translatable("tooltip.lastonthemoon.extraction_claw.stats",
                        clawTier.tierLevel(),
                        String.format("%.1f", clawTier.getSpeed()),
                        String.format("%.1f", clawTier.laserRange()),
                        clawTier.getUses())
                .withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("tooltip.lastonthemoon.extraction_claw.beam")
                .withStyle(ChatFormatting.DARK_GRAY));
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
