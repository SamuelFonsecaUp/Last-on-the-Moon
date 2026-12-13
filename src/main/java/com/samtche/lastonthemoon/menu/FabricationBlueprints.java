package com.samtche.lastonthemoon.menu;

import com.samtche.lastonthemoon.registry.ModBlocks;
import com.samtche.lastonthemoon.registry.ModItems;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.function.Supplier;

/**
 * Registry of engineering blueprints craftable at the Fabrication Bench.
 * Extensible for future Tier 2 EVA suits, weapons, and equipment.
 */
public final class FabricationBlueprints {
    public enum Category {
        ALL("Todos"),
        BUILDING("Nave & Base"),
        EQUIPMENT("Trajes & Equip.");

        private final String label;

        Category(String label) {
            this.label = label;
        }

        public String getLabel() {
            return label;
        }
    }

    public record IngredientCost(Supplier<? extends Item> item, int count) {
    }

    public record Blueprint(
            String id,
            Category category,
            Supplier<? extends Item> output,
            int outputCount,
            List<IngredientCost> ingredients
    ) {
        public ItemStack createOutput() {
            return new ItemStack(output.get(), outputCount);
        }

        public boolean canCraft(Player player) {
            if (player.isCreative()) {
                return true;
            }
            Inventory inv = player.getInventory();
            for (IngredientCost cost : ingredients) {
                if (countItem(inv, cost.item().get()) < cost.count()) {
                    return false;
                }
            }
            return true;
        }

        public void consumeAndCraft(Player player) {
            if (!canCraft(player)) {
                return;
            }
            if (!player.isCreative()) {
                Inventory inv = player.getInventory();
                for (IngredientCost cost : ingredients) {
                    removeItem(inv, cost.item().get(), cost.count());
                }
            }
            ItemStack result = createOutput();
            if (!player.getInventory().add(result)) {
                player.drop(result, false);
            }
        }
    }

    private static final List<Blueprint> BLUEPRINTS = List.of(
            new Blueprint("hull_plating_white", Category.BUILDING,
                    () -> ModBlocks.HULL_PLATING_WHITE.get().asItem(), 4,
                    List.of(
                            new IngredientCost(ModItems.TITANIUM_IRON_ALLOY_INGOT, 2),
                            new IngredientCost(ModItems.REFINED_CARBON_INGOT, 2)
                    )),
            new Blueprint("hull_plating_dark", Category.BUILDING,
                    () -> ModBlocks.HULL_PLATING_DARK.get().asItem(), 4,
                    List.of(
                            new IngredientCost(ModItems.TITANIUM_IRON_ALLOY_INGOT, 2),
                            new IngredientCost(() -> ModBlocks.LUNAR_BASALT.get().asItem(), 2)
                    )),
            new Blueprint("reinforced_hull_cladding", Category.BUILDING,
                    () -> ModBlocks.REINFORCED_HULL_CLADDING.get().asItem(), 4,
                    List.of(
                            new IngredientCost(ModItems.TITANIUM_IRON_ALLOY_INGOT, 2),
                            new IngredientCost(ModItems.SCRAP_METAL, 2)
                    )),
            new Blueprint("hazard_stripe_block", Category.BUILDING,
                    () -> ModBlocks.HAZARD_STRIPE_BLOCK.get().asItem(), 4,
                    List.of(
                            new IngredientCost(ModItems.SCRAP_METAL, 2),
                            new IngredientCost(ModItems.RAW_ILMENITE, 1),
                            new IngredientCost(ModItems.REFINED_CARBON_INGOT, 1)
                    )),
            new Blueprint("industrial_grating", Category.BUILDING,
                    () -> ModBlocks.INDUSTRIAL_GRATING.get().asItem(), 4,
                    List.of(
                            new IngredientCost(ModItems.SCRAP_METAL, 3),
                            new IngredientCost(ModItems.TITANIUM_IRON_ALLOY_INGOT, 1)
                    )),
            new Blueprint("bulkhead_ribbed_pillar", Category.BUILDING,
                    () -> ModBlocks.BULKHEAD_RIBBED_PILLAR.get().asItem(), 4,
                    List.of(
                            new IngredientCost(() -> ModBlocks.REINFORCED_HULL_CLADDING.get().asItem(), 2),
                            new IngredientCost(ModItems.SCRAP_METAL, 2)
                    )),
            new Blueprint("lunar_light_panel", Category.BUILDING,
                    () -> ModBlocks.LUNAR_LIGHT_PANEL.get().asItem(), 4,
                    List.of(
                            new IngredientCost(ModItems.LUNAR_QUARTZ_CRYSTAL, 2),
                            new IngredientCost(ModItems.SILICON_INGOT, 1),
                            new IngredientCost(ModItems.SCRAP_METAL, 1)
                    )),
            new Blueprint("lunar_glass", Category.BUILDING,
                    () -> ModBlocks.LUNAR_GLASS.get().asItem(), 4,
                    List.of(
                            new IngredientCost(ModItems.LUNAR_QUARTZ_CRYSTAL, 2),
                            new IngredientCost(ModItems.SILICON_INGOT, 2)
                    )),
            new Blueprint("titanium_block", Category.BUILDING,
                    () -> ModBlocks.TITANIUM_BLOCK.get().asItem(), 1,
                    List.of(
                            new IngredientCost(ModItems.TITANIUM_INGOT, 4),
                            new IngredientCost(ModItems.TITANIUM_IRON_ALLOY_INGOT, 4)
                    )),
            // Equipment blueprints (extensible for future Tier 2 suits & gadgets)
            new Blueprint("circuit_board_t1", Category.EQUIPMENT,
                    ModItems.CIRCUIT_BOARD_T1, 1,
                    List.of(
                            new IngredientCost(ModItems.SILICON_INGOT, 1),
                            new IngredientCost(ModItems.SCRAP_METAL, 2),
                            new IngredientCost(ModItems.CRIMSON_SHARD, 1)
                    )),
            new Blueprint("cosmic_wafer", Category.EQUIPMENT,
                    ModItems.COSMIC_WAFER, 1,
                    List.of(
                            new IngredientCost(ModItems.SILICON_INGOT, 2),
                            new IngredientCost(ModItems.LUNAR_QUARTZ_CRYSTAL, 1),
                            new IngredientCost(ModItems.SCRAP_METAL, 1)
                    )),
            new Blueprint("drone_battery", Category.EQUIPMENT,
                    ModItems.DRONE_BATTERY, 1,
                    List.of(
                            new IngredientCost(ModItems.CIRCUIT_BOARD_T1, 1),
                            new IngredientCost(ModItems.REFINED_CARBON_INGOT, 2),
                            new IngredientCost(ModItems.CRIMSON_SHARD, 1)
                    ))
    );

    private FabricationBlueprints() {
    }

    public static List<Blueprint> all() {
        return BLUEPRINTS;
    }

    @Nullable
    public static Blueprint byId(String id) {
        for (Blueprint bp : BLUEPRINTS) {
            if (bp.id().equals(id)) {
                return bp;
            }
        }
        return null;
    }

    public static int countItem(Inventory inv, Item item) {
        int total = 0;
        for (int i = 0; i < inv.getContainerSize(); i++) {
            ItemStack st = inv.getItem(i);
            if (!st.isEmpty() && st.is(item)) {
                total += st.getCount();
            }
        }
        return total;
    }

    private static void removeItem(Inventory inv, Item item, int amount) {
        int remaining = amount;
        for (int i = 0; i < inv.getContainerSize() && remaining > 0; i++) {
            ItemStack st = inv.getItem(i);
            if (!st.isEmpty() && st.is(item)) {
                int take = Math.min(remaining, st.getCount());
                st.shrink(take);
                remaining -= take;
            }
        }
    }
}
