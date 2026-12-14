package com.samtche.lastonthemoon.recipe;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.samtche.lastonthemoon.registry.ModDataComponents;
import com.samtche.lastonthemoon.registry.ModRecipes;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;

/**
 * Data-driven Upgrade Bench recipe: combines a base item, a circuit/component, and an upgrade material
 * using FE energy while preserving relevant DataComponents (proportional durability, name, enchantments, charges).
 */
public record UpgradeBenchRecipe(
        Ingredient base,
        Ingredient circuit,
        Ingredient material,
        ItemStack result,
        int energyPerTick,
        int processTime
) implements Recipe<UpgradeBenchRecipe.UpgradeBenchInput> {

    @Override
    public boolean matches(UpgradeBenchInput input, Level level) {
        return base.test(input.base())
                && circuit.test(input.circuit())
                && material.test(input.material());
    }

    @Override
    public ItemStack assemble(UpgradeBenchInput input, HolderLookup.Provider registries) {
        ItemStack out = result.copy();
        ItemStack baseStack = input.base();
        if (baseStack.isEmpty()) {
            return out;
        }

        // Preserve proportional durability when upgrading tools/armor
        if (baseStack.isDamageableItem() && out.isDamageableItem() && baseStack.getMaxDamage() > 0) {
            float damageRatio = (float) baseStack.getDamageValue() / (float) baseStack.getMaxDamage();
            int newDamage = Math.min(out.getMaxDamage() - 1, Math.round(damageRatio * out.getMaxDamage()));
            out.setDamageValue(Math.max(0, newDamage));
        }

        // Preserve custom name, enchantments, repair cost, and mod charge components
        if (baseStack.has(DataComponents.CUSTOM_NAME)) {
            out.set(DataComponents.CUSTOM_NAME, baseStack.get(DataComponents.CUSTOM_NAME));
        }
        if (baseStack.isEnchanted()) {
            out.set(DataComponents.ENCHANTMENTS, baseStack.get(DataComponents.ENCHANTMENTS));
        }
        if (baseStack.has(DataComponents.REPAIR_COST)) {
            out.set(DataComponents.REPAIR_COST, baseStack.get(DataComponents.REPAIR_COST));
        }
        if (baseStack.has(ModDataComponents.OXYGEN_CHARGE.get())) {
            out.set(ModDataComponents.OXYGEN_CHARGE.get(), baseStack.get(ModDataComponents.OXYGEN_CHARGE.get()));
        }
        if (baseStack.has(ModDataComponents.ENERGY_CHARGE.get())) {
            out.set(ModDataComponents.ENERGY_CHARGE.get(), baseStack.get(ModDataComponents.ENERGY_CHARGE.get()));
        }
        return out;
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return true;
    }

    @Override
    public ItemStack getResultItem(HolderLookup.Provider registries) {
        return result.copy();
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return ModRecipes.UPGRADE_BENCH_SERIALIZER.get();
    }

    @Override
    public RecipeType<?> getType() {
        return ModRecipes.UPGRADE_BENCH_TYPE.get();
    }

    public record UpgradeBenchInput(ItemStack base, ItemStack circuit, ItemStack material) implements RecipeInput {
        @Override
        public ItemStack getItem(int index) {
            return switch (index) {
                case 0 -> base;
                case 1 -> circuit;
                case 2 -> material;
                default -> ItemStack.EMPTY;
            };
        }

        @Override
        public int size() {
            return 3;
        }
    }

    public static class Serializer implements RecipeSerializer<UpgradeBenchRecipe> {
        public static final MapCodec<UpgradeBenchRecipe> CODEC = RecordCodecBuilder.mapCodec(inst -> inst.group(
                Ingredient.CODEC_NONEMPTY.fieldOf("base").forGetter(UpgradeBenchRecipe::base),
                Ingredient.CODEC_NONEMPTY.fieldOf("circuit").forGetter(UpgradeBenchRecipe::circuit),
                Ingredient.CODEC_NONEMPTY.fieldOf("material").forGetter(UpgradeBenchRecipe::material),
                ItemStack.STRICT_CODEC.fieldOf("result").forGetter(UpgradeBenchRecipe::result),
                Codec.INT.optionalFieldOf("energy_per_tick", 40).forGetter(UpgradeBenchRecipe::energyPerTick),
                Codec.INT.optionalFieldOf("process_time", 120).forGetter(UpgradeBenchRecipe::processTime)
        ).apply(inst, UpgradeBenchRecipe::new));

        public static final StreamCodec<RegistryFriendlyByteBuf, UpgradeBenchRecipe> STREAM_CODEC = StreamCodec.composite(
                Ingredient.CONTENTS_STREAM_CODEC, UpgradeBenchRecipe::base,
                Ingredient.CONTENTS_STREAM_CODEC, UpgradeBenchRecipe::circuit,
                Ingredient.CONTENTS_STREAM_CODEC, UpgradeBenchRecipe::material,
                ItemStack.STREAM_CODEC, UpgradeBenchRecipe::result,
                ByteBufCodecs.VAR_INT, UpgradeBenchRecipe::energyPerTick,
                ByteBufCodecs.VAR_INT, UpgradeBenchRecipe::processTime,
                UpgradeBenchRecipe::new
        );

        @Override
        public MapCodec<UpgradeBenchRecipe> codec() {
            return CODEC;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, UpgradeBenchRecipe> streamCodec() {
            return STREAM_CODEC;
        }
    }
}
