package com.samtche.lastonthemoon.baseline;

import com.samtche.lastonthemoon.LunaDesolate;
import com.samtche.lastonthemoon.registry.ModBlocks;
import com.samtche.lastonthemoon.registry.ModItems;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

/**
 * B-51, B-59: IDs removed upstream without an alias made saved worlds lose those items and blocks. The aliases must keep resolving to the replacements, both through the registry and
 * through the codecs that read chunks and inventories.
 */
class RemovedIdAliasTest {
    private static Map<String, Item> itemAliases() {
        return Map.of(
                "titanium_ingot", ModItems.TITANIUM_IRON_ALLOY_INGOT.get(),
                "circuit_board_t1", ModItems.CIRCUIT_TIER_1.get(),
                "ancient_scrap_block", ModBlocks.SCRAP_BLOCK.get().asItem(),
                "icicle", ModItems.LUNAR_ICE_SHARD.get());
    }

    @Test
    void removedItemIdsResolveToTheirReplacements() {
        itemAliases().forEach((oldId, replacement) ->
                assertSame(replacement, BuiltInRegistries.ITEM.get(LunaDesolate.id(oldId)), oldId));
    }

    @Test
    void savedStacksWithRemovedIdsLoadAsTheirReplacements() {
        itemAliases().forEach((oldId, replacement) -> {
            CompoundTag tag = new CompoundTag();
            tag.putString("id", LunaDesolate.MODID + ":" + oldId);
            tag.putInt("count", 7);
            ItemStack stack = ItemStack.CODEC.parse(NbtOps.INSTANCE, tag).getOrThrow();
            assertSame(replacement, stack.getItem(), oldId);
            assertEquals(7, stack.getCount(), oldId);
        });
    }

    @Test
    void savedAncientScrapBlocksLoadAsScrapBlock() {
        assertSame(ModBlocks.SCRAP_BLOCK.get(), BuiltInRegistries.BLOCK.get(LunaDesolate.id("ancient_scrap_block")));

        CompoundTag tag = new CompoundTag();
        tag.putString("Name", LunaDesolate.MODID + ":ancient_scrap_block");
        BlockState state = BlockState.CODEC.parse(NbtOps.INSTANCE, tag).getOrThrow();
        assertSame(ModBlocks.SCRAP_BLOCK.get(), state.getBlock());
    }
}
