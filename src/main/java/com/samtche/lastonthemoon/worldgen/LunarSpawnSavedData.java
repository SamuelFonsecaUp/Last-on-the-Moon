package com.samtche.lastonthemoon.worldgen;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

/**
 * Persists whether the unique S.V. Brasílis crashed survey vessel has been generated
 * at world spawn, along with its exact player spawn coordinate.
 */
public class LunarSpawnSavedData extends SavedData {
    private static final String DATA_NAME = "lastonthemoon_spawn_ship";

    private boolean shipSpawned = false;
    private BlockPos spawnPos = BlockPos.ZERO;

    public LunarSpawnSavedData() {
    }

    public static LunarSpawnSavedData get(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(
                new Factory<>(LunarSpawnSavedData::new, LunarSpawnSavedData::load, null),
                DATA_NAME
        );
    }

    public static LunarSpawnSavedData load(CompoundTag tag, HolderLookup.Provider registries) {
        LunarSpawnSavedData data = new LunarSpawnSavedData();
        data.shipSpawned = tag.getBoolean("ShipSpawned");
        if (tag.contains("SpawnX")) {
            data.spawnPos = new BlockPos(tag.getInt("SpawnX"), tag.getInt("SpawnY"), tag.getInt("SpawnZ"));
        }
        return data;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        tag.putBoolean("ShipSpawned", shipSpawned);
        tag.putInt("SpawnX", spawnPos.getX());
        tag.putInt("SpawnY", spawnPos.getY());
        tag.putInt("SpawnZ", spawnPos.getZ());
        return tag;
    }

    public boolean isShipSpawned() {
        return shipSpawned;
    }

    public BlockPos getSpawnPos() {
        return spawnPos;
    }

    public void markShipSpawned(BlockPos spawnPos) {
        this.shipSpawned = true;
        this.spawnPos = spawnPos;
        setDirty();
    }
}
