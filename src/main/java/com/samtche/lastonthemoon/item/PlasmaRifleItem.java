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
 * 3D Plasma Rifle ("Rifle de Plasma") powered by NeoForge Energy (60,000 FE).
 * Supports two fire modes stored in DataComponent:
 * - Automatic (0): 4-tick cooldown, 300 FE/shot, 6.5 base damage.
 * - Piercing / Overload (1): 14-tick cooldown, 1,200 FE/shot, 16.0 armor-piercing damage.
 * Hold Right-Click: Holographic ADS with ~32% zoom.
 * Hold Left-Click: Continuous fire.
 * Shift + Right-Click or Mode Key (V): Toggle fire mode.
 */
public class PlasmaRifleItem extends Item {
    public static final int MAX_ENERGY = 60_000;
    public static final int MODE_AUTO = 0;
    public static final int MODE_PIERCING = 1;

    public static final int AUTO_COOLDOWN_TICKS = 4;
    public static final int AUTO_ENERGY_PER_SHOT = 300;
    public static final float AUTO_DAMAGE = 6.5F;

    public static final int PIERCING_COOLDOWN_TICKS = 14;
    public static final int PIERCING_ENERGY_PER_SHOT = 1_200;
    public static final float PIERCING_DAMAGE = 16.0F;

    public static final double MAX_RANGE = 96.0;

    public PlasmaRifleItem(Properties properties) {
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

    public int getMode(ItemStack stack) {
        return stack.getOrDefault(ModDataComponents.PLASMA_RIFLE_MODE.get(), MODE_AUTO) == MODE_PIERCING
                ? MODE_PIERCING : MODE_AUTO;
    }

    public boolean isPiercingMode(ItemStack stack) {
        return getMode(stack) == MODE_PIERCING;
    }

    public int getShotEnergyCost(ItemStack stack) {
        return isPiercingMode(stack) ? PIERCING_ENERGY_PER_SHOT : AUTO_ENERGY_PER_SHOT;
    }

    public int getCooldownTicks(ItemStack stack) {
        return isPiercingMode(stack) ? PIERCING_COOLDOWN_TICKS : AUTO_COOLDOWN_TICKS;
    }

    public float getModeDamage(ItemStack stack) {
        return isPiercingMode(stack) ? PIERCING_DAMAGE : AUTO_DAMAGE;
    }

    public void toggleMode(ServerPlayer player, ItemStack stack) {
        int next = isPiercingMode(stack) ? MODE_AUTO : MODE_PIERCING;
        stack.set(ModDataComponents.PLASMA_RIFLE_MODE.get(), next);
        player.serverLevel().playSound(null, player.blockPosition(), SoundEvents.UI_BUTTON_CLICK.value(),
                SoundSource.PLAYERS, 0.55F, next == MODE_PIERCING ? 0.85F : 1.45F);
        String key = next == MODE_PIERCING
                ? "message.lastonthemoon.plasma_rifle.mode_piercing"
                : "message.lastonthemoon.plasma_rifle.mode_auto";
        player.displayClientMessage(Component.translatable(key)
                .withStyle(next == MODE_PIERCING ? ChatFormatting.GOLD : ChatFormatting.AQUA), true);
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
        boolean piercing = isPiercingMode(stack);
        int energyCost = piercing ? PIERCING_ENERGY_PER_SHOT : AUTO_ENERGY_PER_SHOT;
        int cooldown = piercing ? PIERCING_COOLDOWN_TICKS : AUTO_COOLDOWN_TICKS;
        float damage = piercing ? PIERCING_DAMAGE : AUTO_DAMAGE;

        if (!player.isCreative() && !consumeEnergy(stack, energyCost)) {
            player.serverLevel().playSound(null, player.blockPosition(), SoundEvents.DISPENSER_FAIL,
                    SoundSource.PLAYERS, 0.45F, 1.4F);
            player.getCooldowns().addCooldown(this, 8);
            return;
        }

        player.getCooldowns().addCooldown(this, cooldown);

        ServerLevel level = player.serverLevel();
        Vec3 eye = player.getEyePosition(1.0F);
        Vec3 look = player.getLookAngle();
        Vec3 right = look.cross(new Vec3(0.0, 1.0, 0.0));
        right = right.lengthSqr() < 1.0E-4 ? new Vec3(1.0, 0.0, 0.0) : right.normalize();

        Vec3 muzzle = ads
                ? eye.add(look.scale(0.80)).add(0.0, -0.04, 0.0)
                : eye.add(look.scale(0.80)).add(right.scale(0.24)).add(0.0, -0.10, 0.0);

        PlasmaBoltEntity bolt = new PlasmaBoltEntity(level, player, damage, MAX_RANGE, piercing);
        bolt.setPos(muzzle.x, muzzle.y, muzzle.z);
        float velocity = piercing ? 4.4F : 3.8F;
        float inaccuracy = ads ? 0.08F : (piercing ? 0.85F : 1.35F);
        bolt.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0F, velocity, inaccuracy);
        level.addFreshEntity(bolt);

        if (piercing) {
            level.playSound(null, player.blockPosition(), SoundEvents.BEACON_DEACTIVATE,
                    SoundSource.PLAYERS, 0.48F, 0.72F);
            level.playSound(null, player.blockPosition(), SoundEvents.FIREWORK_ROCKET_LAUNCH,
                    SoundSource.PLAYERS, 0.45F, 0.95F);
        } else {
            level.playSound(null, player.blockPosition(), SoundEvents.FIREWORK_ROCKET_LAUNCH,
                    SoundSource.PLAYERS, 0.34F, 1.85F);
            level.playSound(null, player.blockPosition(), SoundEvents.AMETHYST_BLOCK_RESONATE,
                    SoundSource.PLAYERS, 0.38F, 1.95F);
        }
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
        boolean piercing = isPiercingMode(stack);
        tooltip.add(Component.translatable("tooltip.lastonthemoon.plasma_pistol.energy",
                        String.format("%,d", getEnergy(stack)), String.format("%,d", MAX_ENERGY))
                .withStyle(ChatFormatting.AQUA));
        tooltip.add(Component.translatable(
                        piercing ? "tooltip.lastonthemoon.plasma_rifle.mode_piercing"
                                : "tooltip.lastonthemoon.plasma_rifle.mode_auto",
                        String.format("%.1f", getModeDamage(stack)))
                .withStyle(piercing ? ChatFormatting.GOLD : ChatFormatting.GREEN));
        tooltip.add(Component.translatable("tooltip.lastonthemoon.plasma_rifle.controls")
                .withStyle(ChatFormatting.DARK_GRAY));
    }
}
