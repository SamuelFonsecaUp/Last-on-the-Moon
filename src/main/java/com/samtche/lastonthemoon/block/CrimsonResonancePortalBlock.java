package com.samtche.lastonthemoon.block;

import com.samtche.lastonthemoon.block.entity.CrimsonPortalBlockEntity;
import com.samtche.lastonthemoon.registry.ModSounds;
import com.samtche.lastonthemoon.world.vermilion.CrimsonNestManager;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;

/**
 * Crimson Resonance Portal: connects Selene-07 lunar stations to their isolated Crimson Nest encounter.
 */
public class CrimsonResonancePortalBlock extends Block implements EntityBlock {
    public static final EnumProperty<Direction.Axis> AXIS = BlockStateProperties.HORIZONTAL_AXIS;
    private static final VoxelShape X_AXIS_AABB = Block.box(0.0, 0.0, 6.0, 16.0, 16.0, 10.0);
    private static final VoxelShape Z_AXIS_AABB = Block.box(6.0, 0.0, 0.0, 10.0, 16.0, 16.0);
    private static final DustParticleOptions CRIMSON_PARTICLE =
            new DustParticleOptions(new Vector3f(0.92F, 0.12F, 0.24F), 0.9F);

    public CrimsonResonancePortalBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(AXIS, Direction.Axis.X));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(AXIS);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return state.getValue(AXIS) == Direction.Axis.Z ? Z_AXIS_AABB : X_AXIS_AABB;
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        return switch (rotation) {
            case CLOCKWISE_90, COUNTERCLOCKWISE_90 -> state.getValue(AXIS) == Direction.Axis.X
                    ? state.setValue(AXIS, Direction.Axis.Z)
                    : state.setValue(AXIS, Direction.Axis.X);
            default -> state;
        };
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new CrimsonPortalBlockEntity(pos, state);
    }

    @Override
    protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        if (level.isClientSide() || !(entity instanceof ServerPlayer player)) {
            return;
        }
        if (player.isPassenger() || player.isVehicle()) {
            return;
        }
        BlockEntity be = level.getBlockEntity(pos);
        if (be instanceof CrimsonPortalBlockEntity portalBe) {
            if (portalBe.isReturnPortal()) {
                CrimsonNestManager.returnToStation(player, portalBe.getEncounterId());
            } else {
                CrimsonNestManager.enterNestFromStation(player, pos, portalBe);
            }
        }
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (random.nextInt(140) == 0) {
            level.playLocalSound(
                    pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5,
                    ModSounds.CRIMSON_PORTAL_HUM.get(), SoundSource.BLOCKS,
                    0.28F, 0.72F + random.nextFloat() * 0.16F, false
            );
        }
        for (int i = 0; i < 2; i++) {
            double px = pos.getX() + random.nextDouble();
            double py = pos.getY() + random.nextDouble();
            double pz = pos.getZ() + random.nextDouble();
            double vx = (random.nextDouble() - 0.5) * 0.04;
            double vy = (random.nextDouble() - 0.3) * 0.04;
            double vz = (random.nextDouble() - 0.5) * 0.04;
            level.addParticle(CRIMSON_PARTICLE, px, py, pz, vx, vy, vz);
        }
    }
}
