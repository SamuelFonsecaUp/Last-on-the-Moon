package com.samtche.lastonthemoon.world.vermilion;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/**
 * Relative marker coordinates from Vermilion_Encounter_MKII/markers.json,
 * with rotation-aware transformation helpers.
 */
public final class CrimsonNestMarkers {
    private CrimsonNestMarkers() {
    }

    // selene07_entrance (17 x 8 x 17)
    public static final int ENTRY_SIZE_X = 17;
    public static final int ENTRY_SIZE_Y = 8;
    public static final int ENTRY_SIZE_Z = 17;
    public static final BlockPos ENTRY_PORTAL_MIN = new BlockPos(7, 1, 8);
    public static final BlockPos ENTRY_PORTAL_MAX = new BlockPos(9, 4, 8);
    public static final BlockPos ENTRY_ARRIVAL = new BlockPos(8, 1, 5);
    public static final BlockPos ENTRY_OUTSIDE = new BlockPos(8, 1, 0);

    // crimson_nest (45 x 20 x 45)
    public static final int NEST_SIZE_X = 45;
    public static final int NEST_SIZE_Y = 20;
    public static final int NEST_SIZE_Z = 45;
    public static final BlockPos NEST_RETURN_PORTAL_MIN = new BlockPos(20, 1, 2);
    public static final BlockPos NEST_RETURN_PORTAL_MAX = new BlockPos(24, 5, 2);
    public static final BlockPos NEST_PLAYER_SPAWN = new BlockPos(22, 1, 6);
    public static final BlockPos NEST_ARENA_TRIGGER_MIN = new BlockPos(19, 1, 14);
    public static final BlockPos NEST_ARENA_TRIGGER_MAX = new BlockPos(25, 6, 14);
    public static final BlockPos NEST_BOSS_SPAWN = new BlockPos(22, 1, 25);
    public static final BlockPos NEST_SAFE_EXIT = new BlockPos(22, 1, 6);
    public static final BlockPos NEST_ARENA_MIN = new BlockPos(6, 1, 12);
    public static final BlockPos NEST_ARENA_MAX = new BlockPos(38, 15, 38);
    public static final BlockPos NEST_REWARD_POS = new BlockPos(22, 1, 34);
    public static final BlockPos NEST_GATE_MIN = new BlockPos(18, 1, 12);
    public static final BlockPos NEST_GATE_MAX = new BlockPos(26, 6, 12);
    public static final BlockPos NEST_KEY_INTERACTION = new BlockPos(22, 2, 12);

    public static final List<BlockPos> NEST_EMERGENCE_POINTS = List.of(
            new BlockPos(14, 1, 23),
            new BlockPos(30, 1, 23),
            new BlockPos(22, 1, 16),
            new BlockPos(22, 1, 32)
    );

    public static BlockPos transform(BlockPos origin, Rotation rotation, BlockPos local) {
        BlockPos rotated = StructureTemplate.transform(local, Mirror.NONE, rotation, BlockPos.ZERO);
        return origin.offset(rotated);
    }

    public static Vec3 transformCenter(BlockPos origin, Rotation rotation, BlockPos local) {
        BlockPos world = transform(origin, rotation, local);
        return Vec3.atBottomCenterOf(world);
    }

    public static BoundingBox transformBox(BlockPos origin, Rotation rotation, BlockPos localMin, BlockPos localMax) {
        BlockPos a = transform(origin, rotation, localMin);
        BlockPos b = transform(origin, rotation, localMax);
        return BoundingBox.fromCorners(a, b);
    }

    public static AABB toAABB(BoundingBox box) {
        return new AABB(box.minX(), box.minY(), box.minZ(), box.maxX() + 1.0, box.maxY() + 1.0, box.maxZ() + 1.0);
    }

    public static boolean isInsideLocalBox(BlockPos local, BlockPos min, BlockPos max) {
        return local.getX() >= min.getX() && local.getX() <= max.getX()
                && local.getY() >= min.getY() && local.getY() <= max.getY()
                && local.getZ() >= min.getZ() && local.getZ() <= max.getZ();
    }
}
