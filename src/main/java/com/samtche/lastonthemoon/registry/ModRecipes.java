package com.samtche.lastonthemoon.registry;

import com.samtche.lastonthemoon.LunaDesolate;
import com.samtche.lastonthemoon.recipe.AlloySmeltingRecipe;
import com.samtche.lastonthemoon.recipe.UpgradeBenchRecipe;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Registers custom RecipeTypes and RecipeSerializers for Last on the Moon.
 */
public final class ModRecipes {
    public static final DeferredRegister<RecipeType<?>> RECIPE_TYPES =
            DeferredRegister.create(Registries.RECIPE_TYPE, LunaDesolate.MODID);
    public static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS =
            DeferredRegister.create(Registries.RECIPE_SERIALIZER, LunaDesolate.MODID);

    public static final DeferredHolder<RecipeType<?>, RecipeType<AlloySmeltingRecipe>> ALLOY_SMELTING_TYPE =
            RECIPE_TYPES.register("alloy_smelting", () -> new RecipeType<>() {
                @Override
                public String toString() {
                    return LunaDesolate.MODID + ":alloy_smelting";
                }
            });

    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<AlloySmeltingRecipe>> ALLOY_SMELTING_SERIALIZER =
            SERIALIZERS.register("alloy_smelting", AlloySmeltingRecipe.Serializer::new);

    public static final DeferredHolder<RecipeType<?>, RecipeType<UpgradeBenchRecipe>> UPGRADE_BENCH_TYPE =
            RECIPE_TYPES.register("upgrade_bench", () -> new RecipeType<>() {
                @Override
                public String toString() {
                    return LunaDesolate.MODID + ":upgrade_bench";
                }
            });

    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<UpgradeBenchRecipe>> UPGRADE_BENCH_SERIALIZER =
            SERIALIZERS.register("upgrade_bench", UpgradeBenchRecipe.Serializer::new);

    private ModRecipes() {
    }

    public static void register(IEventBus modEventBus) {
        RECIPE_TYPES.register(modEventBus);
        SERIALIZERS.register(modEventBus);
    }
}
