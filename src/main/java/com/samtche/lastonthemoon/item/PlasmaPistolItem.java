package com.samtche.lastonthemoon.item;

import com.samtche.lastonthemoon.entity.PlasmaBoltEntity;
import com.samtche.lastonthemoon.registry.ModDataComponents;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/**
 * 3D Plasma Pistol ("Pistola de Plasma") powered by NeoForge Energy (20,000 FE).
 * - Hold Right-Click: Aim Down Sights (ADS) with holographic reticle & camera zoom.
 * - Left-Click: Fires high-velocity zero-gravity plasma bolts (400 FE/shot).
 * - Blocks traditional block breaking on left-click.
 */
public class PlasmaPistolItem extends Item {
    public static final int MAX_ENERGY = 20_000;
    public static final int ENERGY_PER_SHOT = 400;
    public static final float BASE_DAMAGE = 8.0F;
    public static final int COOLDOWN_TICKS = 14;

    public PlasmaPistolItem(Properties properties) {
        super(properties.stacksTo(1));
    }

    public int getMaxEnergy() {
        return MAX_ENERGY;
    }

    public int getEnergy(ItemStack stack) {
        return Mth.clamp(stack.getOrDefault(ModDataComponents.ENERGY_CHARGE.get(), MAX_ENERGY), 0, MAX_ENERGY);
    }

    public void setEnergy(ItemStack stack, int amount) {
        stack.set(ModDataComponents.ENERGY_CHARGE.get(), Mth.clamp(amount, 0, MAX_ENERGY));
    }

    public boolean consumeEnergy(ItemStack stack, int amount) {
        int current = getEnergy(stack);
        if (current < amount) {
            return false;
        }
        setEnergy(stack, current - amount);
        return true;
    }

    @Override
    public boolean canAttackBlock(BlockState state, Level level, BlockPos pos, Player player) {
        return false;
    }

    @Override
    public boolean onEntitySwing(ItemStack stack, LivingEntity entity, InteractionHand hand) {
        return true;
    }

    @Override
    public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
        return slotChanged;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        return InteractionResultHolder.pass(player.getItemInHand(hand));
    }

    public void fireServer(ServerPlayer player, ItemStack stack, boolean ads) {
        if (player.getCooldowns().isOnCooldown(this)) {
            return;
        }
        if (!player.isCreative() && !consumeEnergy(stack, ENERGY_PER_SHOT)) {
            player.serverLevel().playSound(null, player.blockPosition(), SoundEvents.DISPENSER_FAIL,
                    SoundSource.PLAYERS, 0.45F, 1.5F);
            player.getCooldowns().addCooldown(this, 8);
            return;
        }

        player.getCooldowns().addCooldown(this, COOLDOWN_TICKS);

        ServerLevel level = player.serverLevel();
        Vec3 eye = player.getEyePosition(1.0F);
        Vec3 look = player.getLookAngle();
        Vec3 right = look.cross(new Vec3(0.0, 1.0, 0.0));
        right = right.lengthSqr() < 1.0E-4 ? new Vec3(1.0, 0.0, 0.0) : right.normalize();

        Vec3 muzzle = ads
                ? eye.add(look.scale(0.65)).add(0.0, -0.05, 0.0)
                : eye.add(look.scale(0.65)).add(right.scale(0.22)).add(0.0, -0.10, 0.0);

        PlasmaBoltEntity bolt = new PlasmaBoltEntity(level, player, BASE_DAMAGE);
        bolt.setPos(muzzle.x, muzzle.y, muzzle.z);
        float inaccuracy = ads ? 0.15F : 1.40F;
        bolt.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0F, 3.2F, inaccuracy);
        level.addFreshEntity(bolt);

        level.playSound(null, player.blockPosition(), SoundEvents.FIREWORK_ROCKET_LAUNCH,
                SoundSource.PLAYERS, 0.38F, 1.90F);
        level.playSound(null, player.blockPosition(), SoundEvents.AMETHYST_BLOCK_RESONATE,
                SoundSource.PLAYERS, 0.45F, 1.80F);
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return true;
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        return Math.round(13.0F * getEnergy(stack) / (float) MAX_ENERGY);
    }

    @Override
    public int getBarColor(ItemStack stack) {
        float ratio = getEnergy(stack) / (float) MAX_ENERGY;
        return ratio < 0.20F ? 0xF5A623 : 0x2BE0FF;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.lastonthemoon.plasma_pistol.energy",
                        String.format("%,d", getEnergy(stack)), String.format("%,d", MAX_ENERGY))
                .withStyle(ChatFormatting.AQUA));
        tooltip.add(Component.translatable("tooltip.lastonthemoon.plasma_pistol.damage",
                        String.format("%.1f", BASE_DAMAGE))
                .withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("tooltip.lastonthemoon.plasma_pistol.controls")
                .withStyle(ChatFormatting.DARK_GRAY));
    }
}
