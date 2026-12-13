package com.samtche.lastonthemoon.block;

import com.mojang.serialization.MapCodec;
import com.samtche.lastonthemoon.block.entity.IcicleBlockEntity;
import com.samtche.lastonthemoon.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.Fallable;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

/**
 * Sensitive hanging lunar Icicle (max 2 blocks tall).
 * Detaches and falls when support breaks, hit by projectiles, or when entities pass beneath it,
 * dealing impact damage on collision.
 */
public class IcicleBlock extends Block implements Fallable, EntityBlock {
    public static final MapCodec<IcicleBlock> CODEC = simpleCodec(IcicleBlock::new);
    public static final BooleanProperty TIP = BooleanProperty.create("tip");

    private static final VoxelShape TIP_SHAPE = Shapes.or(
            Block.box(4.0, 12.0, 4.0, 12.0, 16.0, 12.0),
            Block.box(5.5, 5.0, 5.5, 10.5, 12.0, 10.5),
            Block.box(6.5, 0.5, 6.5, 9.5, 5.0, 9.5)
    );
    private static final VoxelShape BASE_SHAPE = Shapes.or(
            Block.box(2.0, 12.0, 2.0, 14.0, 16.0, 14.0),
            Block.box(3.5, 0.0, 3.5, 12.5, 12.0, 12.5)
    );

    public IcicleBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(TIP, true));
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(TIP);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return state.getValue(TIP) ? TIP_SHAPE : BASE_SHAPE;
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        BlockPos abovePos = pos.above();
        BlockState above = level.getBlockState(abovePos);
        if (above.is(this)) {
            // Enforce maximum 2-block icicle height
            return !level.getBlockState(abovePos.above()).is(this);
        }
        return Block.canSupportCenter(level, abovePos, Direction.DOWN);
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        BlockState state = this.defaultBlockState().setValue(TIP, !level.getBlockState(pos.below()).is(this));
        return state.canSurvive(level, pos) ? state : null;
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction direction, BlockState neighborState,
                                     LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        if (direction == Direction.UP && !state.canSurvive(level, pos)) {
            level.scheduleTick(pos, this, 2);
        }
        if (direction == Direction.DOWN) {
            return state.setValue(TIP, !neighborState.is(this));
        }
        return super.updateShape(state, direction, neighborState, level, pos, neighborPos);
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (!state.canSurvive(level, pos)) {
            triggerFall(level, pos);
        }
    }

    @Override
    protected void onProjectileHit(Level level, BlockState state, BlockHitResult hit, Projectile projectile) {
        if (!level.isClientSide && level instanceof ServerLevel serverLevel) {
            triggerFall(serverLevel, hit.getBlockPos());
        }
    }

    public static void triggerFall(ServerLevel level, BlockPos pos) {
        // If there is a second icicle segment above or below, drop the whole 1-2 block column
        BlockPos top = pos;
        if (level.getBlockState(pos.above()).getBlock() instanceof IcicleBlock) {
            top = pos.above();
        }
        BlockPos cur = top;
        for (int i = 0; i < 2; i++) {
            BlockState st = level.getBlockState(cur);
            if (!(st.getBlock() instanceof IcicleBlock)) {
                break;
            }
            FallingBlockEntity falling = FallingBlockEntity.fall(level, cur, st);
            falling.setHurtsEntities(4.0F, 20);
            falling.dropItem = false;
            cur = cur.below();
        }
        level.playSound(null, pos, SoundEvents.GLASS_HIT, SoundSource.BLOCKS, 0.8F, 1.3F);
    }

    @Override
    public void onBrokenAfterFall(Level level, BlockPos pos, FallingBlockEntity fallingBlock) {
        level.playSound(null, pos, SoundEvents.GLASS_BREAK, SoundSource.BLOCKS, 0.9F, 1.2F);
        if (level instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(
                    new BlockParticleOption(ParticleTypes.BLOCK, Blocks.ICE.defaultBlockState()),
                    pos.getX() + 0.5, pos.getY() + 0.3, pos.getZ() + 0.5,
                    12, 0.25, 0.2, 0.25, 0.05
            );
        }
    }

    @Override
    public DamageSource getFallDamageSource(Entity entity) {
        return entity.damageSources().fallingStalactite(entity);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (state.getValue(TIP) && random.nextInt(8) == 0) {
            level.addParticle(
                    ParticleTypes.DRIPPING_DRIPSTONE_WATER,
                    pos.getX() + 0.5 + (random.nextDouble() - 0.5) * 0.2,
                    pos.getY() + 0.05,
                    pos.getZ() + 0.5 + (random.nextDouble() - 0.5) * 0.2,
                    0.0, 0.0, 0.0
            );
        }
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new IcicleBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (level.isClientSide || type != ModBlockEntities.ICICLE_BE.get()) {
            return null;
        }
        return (lvl, p, st, be) -> ((IcicleBlockEntity) be).serverTick((ServerLevel) lvl, p, st);
    }
}
