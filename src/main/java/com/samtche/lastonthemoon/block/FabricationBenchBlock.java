package com.samtche.lastonthemoon.block;

import com.mojang.serialization.MapCodec;
import com.samtche.lastonthemoon.block.entity.FabricationBenchBlockEntity;
import com.samtche.lastonthemoon.menu.FabricationBenchMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

/**
 * 3x2x1 multiblock Aerospace Fabrication Station ("Estação de Fabricação").
 * Master block is at {@code HALF == LOWER && PART_X == 1} (bottom-center).
 * Validates all 6 block positions on placement so it never overlaps existing blocks.
 */
public class FabricationBenchBlock extends HorizontalDirectionalBlock implements EntityBlock {
    public static final MapCodec<FabricationBenchBlock> CODEC = simpleCodec(FabricationBenchBlock::new);
    public static final EnumProperty<DoubleBlockHalf> HALF = BlockStateProperties.DOUBLE_BLOCK_HALF;
    public static final IntegerProperty PART_X = IntegerProperty.create("part_x", 0, 2);

    private static final Component TITLE = Component.translatable("block.lastonthemoon.fabrication_bench");
    private static final VoxelShape UPPER_SHAPE = Block.box(0.0, 0.0, 0.0, 16.0, 15.0, 16.0);

    public FabricationBenchBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(FACING, Direction.NORTH)
                .setValue(HALF, DoubleBlockHalf.LOWER)
                .setValue(PART_X, 1));
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, HALF, PART_X);
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.ENTITYBLOCK_ANIMATED;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return state.getValue(HALF) == DoubleBlockHalf.UPPER ? UPPER_SHAPE : Shapes.block();
    }

    @Override
    public @Nullable BlockState getStateForPlacement(BlockPlaceContext context) {
        Level level = context.getLevel();
        BlockPos centerPos = context.getClickedPos();
        if (centerPos.getY() >= level.getMaxBuildHeight() - 1) {
            return null;
        }
        Direction facing = context.getHorizontalDirection().getOpposite();
        Direction leftDir = facing.getCounterClockWise();
        Direction rightDir = facing.getClockWise();

        BlockPos[] footprint = new BlockPos[] {
                centerPos.relative(leftDir),
                centerPos,
                centerPos.relative(rightDir),
                centerPos.relative(leftDir).above(),
                centerPos.above(),
                centerPos.relative(rightDir).above()
        };
        for (BlockPos p : footprint) {
            if (!level.isInWorldBounds(p) || !level.getBlockState(p).canBeReplaced(context)) {
                return null;
            }
        }
        return this.defaultBlockState()
                .setValue(FACING, facing)
                .setValue(HALF, DoubleBlockHalf.LOWER)
                .setValue(PART_X, 1);
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state,
                            @Nullable LivingEntity placer, ItemStack stack) {
        if (level.isClientSide()) {
            return;
        }
        Direction facing = state.getValue(FACING);
        for (int px = 0; px <= 2; px++) {
            BlockPos colPos = posForPartX(pos, facing, px);
            if (px != 1) {
                level.setBlock(colPos, state.setValue(HALF, DoubleBlockHalf.LOWER).setValue(PART_X, px), Block.UPDATE_ALL);
            }
            level.setBlock(colPos.above(), state.setValue(HALF, DoubleBlockHalf.UPPER).setValue(PART_X, px), Block.UPDATE_ALL);
        }
    }

    @Override
    public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        if (!level.isClientSide()) {
            BlockPos masterPos = getMasterPos(pos, state);
            if (player.isCreative()) {
                removeAllParts(level, masterPos, state.getValue(FACING), pos);
            } else if (!pos.equals(masterPos)) {
                // Trigger loot drop from master block, then clean up remaining parts
                level.destroyBlock(masterPos, true, player);
            }
        }
        return super.playerWillDestroy(level, pos, state, player);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock()) && !level.isClientSide()) {
            BlockPos masterPos = getMasterPos(pos, state);
            removeAllParts(level, masterPos, state.getValue(FACING), pos);
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }

    private static BlockPos getMasterPos(BlockPos pos, BlockState state) {
        Direction facing = state.getValue(FACING);
        int px = state.getValue(PART_X);
        BlockPos center = posForPartX(pos, facing, 1 - (px - 1));
        // Simpler: if px == 0 (left), move 1 toward right (clockWise); if px == 2 (right), move 1 toward left (counterClockWise)
        if (px == 0) {
            center = pos.relative(facing.getClockWise());
        } else if (px == 2) {
            center = pos.relative(facing.getCounterClockWise());
        } else {
            center = pos;
        }
        return state.getValue(HALF) == DoubleBlockHalf.UPPER ? center.below() : center;
    }

    private static BlockPos posForPartX(BlockPos masterLowerPos, Direction facing, int targetPartX) {
        return switch (targetPartX) {
            case 0 -> masterLowerPos.relative(facing.getCounterClockWise());
            case 2 -> masterLowerPos.relative(facing.getClockWise());
            default -> masterLowerPos;
        };
    }

    private static void removeAllParts(Level level, BlockPos masterPos, Direction facing, BlockPos skipPos) {
        for (int px = 0; px <= 2; px++) {
            BlockPos lower = posForPartX(masterPos, facing, px);
            BlockPos upper = lower.above();
            if (!lower.equals(skipPos) && level.getBlockState(lower).getBlock() instanceof FabricationBenchBlock) {
                level.setBlock(lower, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL | Block.UPDATE_SUPPRESS_DROPS);
            }
            if (!upper.equals(skipPos) && level.getBlockState(upper).getBlock() instanceof FabricationBenchBlock) {
                level.setBlock(upper, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL | Block.UPDATE_SUPPRESS_DROPS);
            }
        }
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos,
                                               Player player, BlockHitResult hit) {
        if (!level.isClientSide()) {
            BlockPos masterPos = getMasterPos(pos, state);
            MenuProvider provider = new SimpleMenuProvider(
                    (id, inv, p) -> new FabricationBenchMenu(id, inv, ContainerLevelAccess.create(level, masterPos), masterPos),
                    TITLE
            );
            player.openMenu(provider, masterPos);
        }
        return InteractionResult.sidedSuccess(level.isClientSide());
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        if (state.getValue(HALF) == DoubleBlockHalf.LOWER && state.getValue(PART_X) == 1) {
            return new FabricationBenchBlockEntity(pos, state);
        }
        return null;
    }
}
