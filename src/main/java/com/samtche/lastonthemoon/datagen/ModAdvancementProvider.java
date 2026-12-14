package com.samtche.lastonthemoon.datagen;

import com.samtche.lastonthemoon.LunaDesolate;
import com.samtche.lastonthemoon.registry.ModBlocks;
import com.samtche.lastonthemoon.registry.ModEntities;
import com.samtche.lastonthemoon.registry.ModItems;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.AdvancementType;
import net.minecraft.advancements.critereon.EntityPredicate;
import net.minecraft.advancements.critereon.InventoryChangeTrigger;
import net.minecraft.advancements.critereon.KilledTrigger;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.PackOutput;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.SpawnEggItem;
import net.neoforged.neoforge.common.data.AdvancementProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;

/**
 * Generates the core survival progression advancement tree for Last on the Moon.
 */
public class ModAdvancementProvider extends AdvancementProvider {
    public ModAdvancementProvider(
            PackOutput output,
            CompletableFuture<HolderLookup.Provider> registries,
            ExistingFileHelper existingFileHelper) {
        super(output, registries, existingFileHelper, List.of(new LunarStoryGenerator()));
    }

    private static final class LunarStoryGenerator implements AdvancementGenerator {
        @Override
        public void generate(
                HolderLookup.Provider registries,
                Consumer<AdvancementHolder> saver,
                ExistingFileHelper existingFileHelper) {
            AdvancementHolder root = Advancement.Builder.advancement()
                    .display(
                            ModItems.BASIC_EVA_HELMET.get(),
                            Component.translatable("advancement.lastonthemoon.root.title"),
                            Component.translatable("advancement.lastonthemoon.root.desc"),
                            ResourceLocation.fromNamespaceAndPath(LunaDesolate.MODID, "textures/block/lunar_regolith.png"),
                            AdvancementType.TASK,
                            true,
                            true,
                            false
                    )
                    .addCriterion("has_regolith", InventoryChangeTrigger.TriggerInstance.hasItems(ModBlocks.LUNAR_REGOLITH.get()))
                    .save(saver, ResourceLocation.fromNamespaceAndPath(LunaDesolate.MODID, "story/root"), existingFileHelper);

            AdvancementHolder sealedRoom = Advancement.Builder.advancement()
                    .parent(root)
                    .display(
                            ModBlocks.OXYGEN_SEALER.get(),
                            Component.translatable("advancement.lastonthemoon.sealed_room.title"),
                            Component.translatable("advancement.lastonthemoon.sealed_room.desc"),
                            null,
                            AdvancementType.TASK,
                            true,
                            true,
                            false
                    )
                    .addCriterion("has_sealer", InventoryChangeTrigger.TriggerInstance.hasItems(ModBlocks.OXYGEN_SEALER.get()))
                    .save(saver, ResourceLocation.fromNamespaceAndPath(LunaDesolate.MODID, "story/sealed_room"), existingFileHelper);

            AdvancementHolder lunarPower = Advancement.Builder.advancement()
                    .parent(sealedRoom)
                    .display(
                            ModBlocks.LUNAR_PANEL.get(),
                            Component.translatable("advancement.lastonthemoon.lunar_power.title"),
                            Component.translatable("advancement.lastonthemoon.lunar_power.desc"),
                            null,
                            AdvancementType.TASK,
                            true,
                            true,
                            false
                    )
                    .addCriterion("has_panel", InventoryChangeTrigger.TriggerInstance.hasItems(ModBlocks.LUNAR_PANEL.get()))
                    .save(saver, ResourceLocation.fromNamespaceAndPath(LunaDesolate.MODID, "story/lunar_power"), existingFileHelper);

            AdvancementHolder alloySmelter = Advancement.Builder.advancement()
                    .parent(lunarPower)
                    .display(
                            ModItems.TITANIUM_IRON_ALLOY_INGOT.get(),
                            Component.translatable("advancement.lastonthemoon.alloy_smelter.title"),
                            Component.translatable("advancement.lastonthemoon.alloy_smelter.desc"),
                            null,
                            AdvancementType.GOAL,
                            true,
                            true,
                            false
                    )
                    .addCriterion("has_alloy", InventoryChangeTrigger.TriggerInstance.hasItems(ModItems.TITANIUM_IRON_ALLOY_INGOT.get()))
                    .save(saver, ResourceLocation.fromNamespaceAndPath(LunaDesolate.MODID, "story/alloy_smelter"), existingFileHelper);

            Advancement.Builder.advancement()
                    .parent(alloySmelter)
                    .display(
                            ModItems.CRIMSON_SHARD.get(),
                            Component.translatable("advancement.lastonthemoon.crimson_wastes.title"),
                            Component.translatable("advancement.lastonthemoon.crimson_wastes.desc"),
                            null,
                            AdvancementType.CHALLENGE,
                            true,
                            true,
                            false
                    )
                    .addCriterion("has_crimson_shard", InventoryChangeTrigger.TriggerInstance.hasItems(ModItems.CRIMSON_SHARD.get()))
                    .save(saver, ResourceLocation.fromNamespaceAndPath(LunaDesolate.MODID, "story/crimson_wastes"), existingFileHelper);

            // Collection advancement for every registered item & block item in the mod
            Set<Item> seenItems = new HashSet<>();
            for (var entry : ModItems.ITEMS.getEntries()) {
                Item item = entry.get();
                if (item instanceof SpawnEggItem || !seenItems.add(item)) {
                    continue;
                }
                String path = BuiltInRegistries.ITEM.getKey(item).getPath();
                Advancement.Builder.advancement()
                        .parent(root)
                        .display(
                                item,
                                Component.translatable("advancement.lastonthemoon.collect.title", item.getDescription()),
                                Component.translatable("advancement.lastonthemoon.collect.desc", item.getDescription()),
                                null,
                                AdvancementType.TASK,
                                true,
                                true,
                                false
                        )
                        .addCriterion("has_" + path, InventoryChangeTrigger.TriggerInstance.hasItems(item))
                        .save(saver, ResourceLocation.fromNamespaceAndPath(LunaDesolate.MODID, "collection/" + path), existingFileHelper);
            }

            // Combat advancement for every living entity in the mod
            for (var entry : ModEntities.ENTITY_TYPES.getEntries()) {
                EntityType<?> entityType = entry.get();
                if (entityType == ModEntities.SPORE_PROJECTILE.get() || entityType == ModEntities.PLASMA_BOLT.get()) {
                    continue;
                }
                String path = BuiltInRegistries.ENTITY_TYPE.getKey(entityType).getPath();
                Item icon = SpawnEggItem.byId(entityType);
                if (icon == null) {
                    icon = Items.IRON_SWORD;
                }
                Advancement.Builder.advancement()
                        .parent(root)
                        .display(
                                icon,
                                Component.translatable("advancement.lastonthemoon.kill.title", entityType.getDescription()),
                                Component.translatable("advancement.lastonthemoon.kill.desc", entityType.getDescription()),
                                null,
                                AdvancementType.CHALLENGE,
                                true,
                                true,
                                false
                        )
                        .addCriterion("kill_" + path, KilledTrigger.TriggerInstance.playerKilledEntity(
                                EntityPredicate.Builder.entity().of(entityType)))
                        .save(saver, ResourceLocation.fromNamespaceAndPath(LunaDesolate.MODID, "combat/" + path), existingFileHelper);
            }
        }
    }
}
