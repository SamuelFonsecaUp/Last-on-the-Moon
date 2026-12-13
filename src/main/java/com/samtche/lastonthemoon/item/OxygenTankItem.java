package com.samtche.lastonthemoon.item;

import com.samtche.lastonthemoon.registry.ModDataComponents;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

/**
 * Portable oxygen tank storing O2 charge in ticks using a DataComponent.
 * Supports Tiers 1–4 (finite capacity) and Tier 5 (Eternal Lunar-Filament Filter).
 */
public class OxygenTankItem extends Item {
    private static final int BAR_COLOR = 0x38BDF8;
    private final int maxOxygen;
    private final int tier;
    private final boolean infinite;

    public OxygenTankItem(Properties properties, int maxOxygen) {
        this(properties, maxOxygen, 1, false);
    }

    public OxygenTankItem(Properties properties, int maxOxygen, int tier, boolean infinite) {
        super(properties.stacksTo(1));
        this.maxOxygen = maxOxygen;
        this.tier = tier;
        this.infinite = infinite;
    }

    public int getMaxOxygen() {
        return maxOxygen;
    }

    public int getTier() {
        return tier;
    }

    public boolean isInfinite() {
        return infinite;
    }

    public int getOxygen(ItemStack stack) {
        if (infinite) {
            return maxOxygen;
        }
        return Mth.clamp(stack.getOrDefault(ModDataComponents.OXYGEN_CHARGE.get(), 0), 0, maxOxygen);
    }

    public void setOxygen(ItemStack stack, int amount) {
        if (infinite) {
            return;
        }
        stack.set(ModDataComponents.OXYGEN_CHARGE.get(), Mth.clamp(amount, 0, maxOxygen));
    }

    public ItemStack createFullStack() {
        ItemStack stack = new ItemStack(this);
        setOxygen(stack, maxOxygen);
        return stack;
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return infinite || super.isFoil(stack);
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return !infinite;
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        return Math.round(13.0F * getOxygen(stack) / (float) maxOxygen);
    }

    @Override
    public int getBarColor(ItemStack stack) {
        return BAR_COLOR;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltipComponents, TooltipFlag tooltipFlag) {
        if (infinite) {
            tooltipComponents.add(Component.translatable("tooltip.lastonthemoon.oxygen_eternal")
                    .withStyle(ChatFormatting.LIGHT_PURPLE, ChatFormatting.BOLD));
        } else {
            int current = getOxygen(stack);
            tooltipComponents.add(Component.translatable("tooltip.lastonthemoon.oxygen_charge", current, maxOxygen)
                    .withStyle(ChatFormatting.AQUA));
        }
    }
}
