package com.samtche.lastonthemoon.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

/**
 * Tiered electronic circuit board (Tier I to Tier V) for aerospace machines,
 * oxygen systems, power generators, and endgame lunar technology.
 */
public class CircuitItem extends Item {
    private final int tier;

    public CircuitItem(int tier, Properties properties) {
        super(properties);
        this.tier = tier;
    }

    public int getTier() {
        return tier;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        String roman = switch (tier) {
            case 1 -> "I";
            case 2 -> "II";
            case 3 -> "III";
            case 4 -> "IV";
            case 5 -> "V";
            default -> String.valueOf(tier);
        };
        ChatFormatting color = switch (tier) {
            case 1 -> ChatFormatting.GREEN;
            case 2 -> ChatFormatting.AQUA;
            case 3 -> ChatFormatting.GOLD;
            case 4 -> ChatFormatting.DARK_AQUA;
            case 5 -> ChatFormatting.LIGHT_PURPLE;
            default -> ChatFormatting.GRAY;
        };
        tooltip.add(Component.translatable("tooltip.lastonthemoon.tech_tier", roman).withStyle(color));
        tooltip.add(Component.translatable("tooltip.lastonthemoon.circuit_tier_" + tier).withStyle(ChatFormatting.GRAY));
    }
}
