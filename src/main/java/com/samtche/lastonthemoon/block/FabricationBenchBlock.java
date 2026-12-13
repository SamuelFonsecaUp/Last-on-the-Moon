package com.samtche.lastonthemoon.block;

import com.samtche.lastonthemoon.menu.FabricationBenchMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/**
 * Engineering Fabrication Bench that opens a Blueprint pre-craft GUI
 * for spaceship/industrial blocks and EVA equipment.
 */
public class FabricationBenchBlock extends Block {
    private static final Component TITLE = Component.translatable("block.lastonthemoon.fabrication_bench");

    public FabricationBenchBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos,
                                             Player player, BlockHitResult hit) {
        if (!level.isClientSide) {
            MenuProvider provider = new SimpleMenuProvider(
                    (id, inv, p) -> new FabricationBenchMenu(id, inv, ContainerLevelAccess.create(level, pos)),
                    TITLE
            );
            player.openMenu(provider);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
