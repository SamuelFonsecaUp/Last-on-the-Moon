package com.samtche.lastonthemoon.event;

import com.samtche.lastonthemoon.LunaDesolate;
import com.samtche.lastonthemoon.worldgen.CrashedSurveyVesselBuilder;
import com.samtche.lastonthemoon.worldgen.LunarSpawnSavedData;
import com.samtche.lastonthemoon.worldgen.ModWorldGen;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.RandomState;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.level.LevelEvent;

/**
 * Generates the unique S.V. Brasílis crashed survey vessel once at world spawn (0, y, 0)
 * in lunar worlds and places first-time players at its boarding ramp.
 */
@EventBusSubscriber(modid = LunaDesolate.MODID)
public final class LunarSpawnEvents {
    private static final String SPAWNED_TAG = "lastonthemoon_spawned_at_ship";

    private LunarSpawnEvents() {
    }

    @SubscribeEvent
    public static void onLevelLoad(LevelEvent.Load event) {
        if (!(event.getLevel() instanceof ServerLevel serverLevel)) {
            return;
        }
        if (!serverLevel.dimension().equals(Level.OVERWORLD)) {
            return;
        }
        if (!serverLevel.dimensionType().effectsLocation().equals(ModWorldGen.LUNAR_SKY_EFFECTS)) {
            return;
        }

        LunarSpawnSavedData data = LunarSpawnSavedData.get(serverLevel);
        if (!data.isShipSpawned()) {
            BlockPos site = findFlatLunarPlains(serverLevel);
            serverLevel.getChunk(site.getX() >> 4, site.getZ() >> 4);
            int surfaceY = Math.max(56, serverLevel.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, site.getX(), site.getZ()));
            BlockPos shipOrigin = new BlockPos(site.getX(), surfaceY, site.getZ());
            BlockPos spawnPos = CrashedSurveyVesselBuilder.buildAt(serverLevel, shipOrigin);
            serverLevel.setDefaultSpawnPos(spawnPos, 180.0F);
            data.markShipSpawned(spawnPos);
            LunaDesolate.LOGGER.info("Generated unique S.V. Brasílis in flat lunar plains at {} (spawn: {})", shipOrigin, spawnPos);
        }
    }

    /**
     * Searches outward from (0, 0) for a flat, non-corrupted LUNAR_SURFACE_BIOME plain
     * at least 1,000 blocks away from any LUNAR_CORRUPTED_WASTES_BIOME.
     */
    private static BlockPos findFlatLunarPlains(ServerLevel level) {
        ChunkGenerator generator = level.getChunkSource().getGenerator();
        RandomState randomState = level.getChunkSource().randomState();
        BlockPos fallback = null;

        for (int radius = 0; radius <= 3200; radius += 48) {
            for (int dx = -radius; dx <= radius; dx += 48) {
                for (int dz = -radius; dz <= radius; dz += 48) {
                    if (radius > 0 && Math.abs(dx) != radius && Math.abs(dz) != radius) {
                        continue;
                    }
                    if (!level.getBiome(new BlockPos(dx, 64, dz)).is(ModWorldGen.LUNAR_SURFACE_BIOME)) {
                        continue;
                    }
                    int cy = generator.getBaseHeight(dx, dz, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, level, randomState);
                    if (cy < 56 || cy > 78) {
                        continue;
                    }
                    int minY = cy;
                    int maxY = cy;
                    int[][] corners = {{-20, -10}, {20, -10}, {-20, 10}, {20, 10}};
                    for (int[] c : corners) {
                        int h = generator.getBaseHeight(dx + c[0], dz + c[1],
                                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, level, randomState);
                        minY = Math.min(minY, h);
                        maxY = Math.max(maxY, h);
                    }
                    if (maxY - minY <= 5) {
                        BlockPos candidate = new BlockPos(dx, cy, dz);
                        if (fallback == null) {
                            fallback = candidate;
                        }
                        if (isFarFromCorruption(level, dx, dz, 1000)) {
                            return candidate;
                        }
                    }
                }
            }
        }
        return fallback != null ? fallback : new BlockPos(0, 64, 0);
    }

    private static boolean isFarFromCorruption(ServerLevel level, int centerX, int centerZ, int minDistance) {
        int step = 128;
        int minDistSq = minDistance * minDistance;
        for (int ox = -minDistance; ox <= minDistance; ox += step) {
            for (int oz = -minDistance; oz <= minDistance; oz += step) {
                if (ox * ox + oz * oz > minDistSq) {
                    continue;
                }
                if (level.getBiome(new BlockPos(centerX + ox, 64, centerZ + oz))
                        .is(ModWorldGen.LUNAR_CORRUPTED_WASTES_BIOME)) {
                    return false;
                }
            }
        }
        return true;
    }

    @SubscribeEvent
    public static void onPlayerLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        ServerLevel level = player.serverLevel();
        if (!level.dimension().equals(Level.OVERWORLD)
                || !level.dimensionType().effectsLocation().equals(ModWorldGen.LUNAR_SKY_EFFECTS)) {
            return;
        }

        if (!player.getPersistentData().getBoolean(SPAWNED_TAG)) {
            LunarSpawnSavedData data = LunarSpawnSavedData.get(level);
            if (data.isShipSpawned()) {
                BlockPos sp = data.getSpawnPos();
                player.teleportTo(level, sp.getX() + 0.5, sp.getY() + 0.2, sp.getZ() + 0.5, 180.0F, 0.0F);
                player.setRespawnPosition(level.dimension(), sp, 180.0F, true, false);
            }
            player.getPersistentData().putBoolean(SPAWNED_TAG, true);
        }
    }
}
