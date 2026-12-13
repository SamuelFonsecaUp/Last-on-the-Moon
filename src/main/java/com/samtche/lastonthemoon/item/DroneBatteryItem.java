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
 * Portable energy cell storing RF/FE charge via a DataComponent.
 * Powers EVA suit modules and early-game machinery.
 */
public class DroneBatteryItem extends Item {
    private static final int BAR_COLOR = 0xFACC15;
    private final int maxEnergy;

    public DroneBatteryItem(Properties properties, int maxEnergy) {
        super(properties.stacksTo(1));
        this.maxEnergy = maxEnergy;
    }

    public int getMaxEnergy() {
        return maxEnergy;
    }

    public int getEnergy(ItemStack stack) {
        return Mth.clamp(stack.getOrDefault(ModDataComponents.ENERGY_CHARGE.get(), maxEnergy), 0, maxEnergy);
    }

    public void setEnergy(ItemStack stack, int amount) {
        stack.set(ModDataComponents.ENERGY_CHARGE.get(), Mth.clamp(amount, 0, maxEnergy));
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
    public boolean isBarVisible(ItemStack stack) {
        return true;
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        return Math.round(13.0F * getEnergy(stack) / (float) maxEnergy);
    }

    @Override
    public int getBarColor(ItemStack stack) {
        return BAR_COLOR;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltipComponents, TooltipFlag tooltipFlag) {
        tooltipComponents.add(Component.translatable("tooltip.lastonthemoon.energy_charge", getEnergy(stack), maxEnergy)
                .withStyle(ChatFormatting.YELLOW));
    }
}
