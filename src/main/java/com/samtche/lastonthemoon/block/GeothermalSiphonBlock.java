package com.samtche.lastonthemoon.block;

import com.mojang.serialization.MapCodec;
import com.samtche.lastonthemoon.block.entity.GeothermalSiphonBlockEntity;
import com.samtche.lastonthemoon.registry.ModBlockEntities;
import com.samtche.lastonthemoon.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

/**
 * Cave-tier geothermal turbine that harvests continuous 24/7 FE power
 * when placed directly above a {@code geothermal_vent}.
 */
public class GeothermalSiphonBlock extends BaseEntityBlock {
    public static final MapCodec<GeothermalSiphonBlock> CODEC = simpleCodec(GeothermalSiphonBlock::new);
    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    public static final BooleanProperty LIT = BlockStateProperties.LIT;

    private static final VoxelShape SHAPE = Shapes.or(
            Block.box(0, 0, 0, 16, 3, 16),
            Block.box(1, 3, 1, 15, 11.5, 15),
            Block.box(3, 11, 3, 13, 15.5, 13)
    );

    public GeothermalSiphonBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any()
                .setValue(FACING, Direction.NORTH)
                .setValue(LIT, false));
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, LIT);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        boolean overVent = context.getLevel().getBlockState(context.getClickedPos().below())
                .is(ModBlocks.GEOTHERMAL_VENT.get());
        return defaultBlockState()
                .setValue(FACING, context.getHorizontalDirection().getOpposite())
                .setValue(LIT, overVent);
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    protected BlockState mirror(BlockState state, Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(FACING)));
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (!state.getValue(LIT)) {
            return;
        }
        if (random.nextFloat() < 0.45F) {
            double x = pos.getX() + 0.5 + (random.nextDouble() - 0.5) * 0.25;
            double y = pos.getY() + 1.02;
            double z = pos.getZ() + 0.5 + (random.nextDouble() - 0.5) * 0.25;
            level.addParticle(ParticleTypes.CLOUD, x, y, z, 0.0, 0.045, 0.0);
        }
        if (random.nextFloat() < 0.2F) {
            double x = pos.getX() + 0.5 + (random.nextDouble() - 0.5) * 0.35;
            double y = pos.getY() + 0.98;
            double z = pos.getZ() + 0.5 + (random.nextDouble() - 0.5) * 0.35;
            level.addParticle(ParticleTypes.GLOW, x, y, z, 0.0, 0.03, 0.0);
        }
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof GeothermalSiphonBlockEntity siphon) {
            String status = state.getValue(LIT)
                    ? GeothermalSiphonBlockEntity.GENERATION_RATE + " FE/t"
                    : "Inactive (Place on Geothermal Vent)";
            player.displayClientMessage(
                    Component.literal(String.format("Geothermal Siphon: %,d / %,d FE (%s)",
                            siphon.getEnergyStorage().getEnergyStored(),
                            siphon.getEnergyStorage().getMaxEnergyStored(),
                            status)),
                    true);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new GeothermalSiphonBlockEntity(pos, state);
    }

    @Override
    public @Nullable <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (level.isClientSide) {
            return null;
        }
        return createTickerHelper(type, ModBlockEntities.GEOTHERMAL_SIPHON.get(), GeothermalSiphonBlockEntity::serverTick);
    }
}
