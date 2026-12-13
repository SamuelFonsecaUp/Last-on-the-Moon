package com.samtche.lastonthemoon.recipe;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.samtche.lastonthemoon.registry.ModRecipes;
import net.minecraft.core.HolderLookup;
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
 * Data-driven two-input alloy smelting recipe (used for Silicon Ingot + Slag).
 */
public record AlloySmeltingRecipe(
        Ingredient inputA,
        Ingredient inputB,
        ItemStack result,
        ItemStack byproduct,
        int energyPerTick,
        int processTime
) implements Recipe<AlloySmeltingRecipe.AlloyInput> {

    @Override
    public boolean matches(AlloyInput input, Level level) {
        if (level.isClientSide()) {
            return false;
        }
        ItemStack a = input.getItem(0);
        ItemStack b = input.getItem(1);
        return (inputA.test(a) && inputB.test(b)) || (inputA.test(b) && inputB.test(a));
    }

    @Override
    public ItemStack assemble(AlloyInput input, HolderLookup.Provider registries) {
        return result.copy();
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
        return ModRecipes.ALLOY_SMELTING_SERIALIZER.get();
    }

    @Override
    public RecipeType<?> getType() {
        return ModRecipes.ALLOY_SMELTING_TYPE.get();
    }

    public record AlloyInput(ItemStack slotA, ItemStack slotB) implements RecipeInput {
        @Override
        public ItemStack getItem(int index) {
            return index == 0 ? slotA : slotB;
        }

        @Override
        public int size() {
            return 2;
        }
    }

    public static class Serializer implements RecipeSerializer<AlloySmeltingRecipe> {
        public static final MapCodec<AlloySmeltingRecipe> CODEC = RecordCodecBuilder.mapCodec(inst -> inst.group(
                Ingredient.CODEC_NONEMPTY.fieldOf("input_a").forGetter(AlloySmeltingRecipe::inputA),
                Ingredient.CODEC_NONEMPTY.fieldOf("input_b").forGetter(AlloySmeltingRecipe::inputB),
                ItemStack.STRICT_CODEC.fieldOf("result").forGetter(AlloySmeltingRecipe::result),
                ItemStack.OPTIONAL_CODEC.optionalFieldOf("byproduct", ItemStack.EMPTY).forGetter(AlloySmeltingRecipe::byproduct),
                Codec.INT.optionalFieldOf("energy_per_tick", 40).forGetter(AlloySmeltingRecipe::energyPerTick),
                Codec.INT.optionalFieldOf("process_time", 160).forGetter(AlloySmeltingRecipe::processTime)
        ).apply(inst, AlloySmeltingRecipe::new));

        public static final StreamCodec<RegistryFriendlyByteBuf, AlloySmeltingRecipe> STREAM_CODEC = StreamCodec.composite(
                Ingredient.CONTENTS_STREAM_CODEC, AlloySmeltingRecipe::inputA,
                Ingredient.CONTENTS_STREAM_CODEC, AlloySmeltingRecipe::inputB,
                ItemStack.STREAM_CODEC, AlloySmeltingRecipe::result,
                ItemStack.OPTIONAL_STREAM_CODEC, AlloySmeltingRecipe::byproduct,
                ByteBufCodecs.VAR_INT, AlloySmeltingRecipe::energyPerTick,
                ByteBufCodecs.VAR_INT, AlloySmeltingRecipe::processTime,
                AlloySmeltingRecipe::new
        );

        @Override
        public MapCodec<AlloySmeltingRecipe> codec() {
            return CODEC;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, AlloySmeltingRecipe> streamCodec() {
            return STREAM_CODEC;
        }
    }
}
