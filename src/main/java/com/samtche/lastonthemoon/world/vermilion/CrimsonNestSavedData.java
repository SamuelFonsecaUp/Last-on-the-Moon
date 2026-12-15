package com.samtche.lastonthemoon.world.vermilion;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.saveddata.SavedData;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Persistent server-side state for all Selene-07 / Crimson Nest boss encounters.
 */
public class CrimsonNestSavedData extends SavedData {
    private static final String DATA_NAME = "lastonthemoon_crimson_nest";

    public static final class EncounterRecord {
        public final int id;
        public final ResourceLocation stationDimension;
        public final BlockPos stationOrigin;
        public final Rotation stationRotation;
        public final BlockPos nestOrigin;
        public boolean structureGenerated;
        public boolean gateUnlocked;
        public boolean bossSpawned;
        public boolean bossDefeated;
        public boolean rewardClaimed;
        @Nullable
        public UUID activeBossUuid;
        public int emptyTicks;

        public EncounterRecord(int id, ResourceLocation stationDimension, BlockPos stationOrigin,
                               Rotation stationRotation, BlockPos nestOrigin) {
            this.id = id;
            this.stationDimension = stationDimension;
            this.stationOrigin = stationOrigin;
            this.stationRotation = stationRotation;
            this.nestOrigin = nestOrigin;
        }
    }

    private int nextEncounterId = 0;
    private final Map<Integer, EncounterRecord> encounters = new HashMap<>();
    private final Map<String, Integer> stationKeyToId = new HashMap<>();
    private final Map<UUID, Integer> playerLastEncounter = new HashMap<>();
    private final Map<UUID, Long> portalCooldownUntil = new HashMap<>();

    public static CrimsonNestSavedData get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(
                new Factory<>(CrimsonNestSavedData::new, CrimsonNestSavedData::load),
                DATA_NAME
        );
    }

    private static String stationKey(ResourceLocation dim, BlockPos origin) {
        return dim + "@" + origin.getX() + "," + origin.getY() + "," + origin.getZ();
    }

    public EncounterRecord getOrCreateEncounter(ResourceLocation dim, BlockPos stationOrigin, Rotation rotation) {
        String key = stationKey(dim, stationOrigin);
        Integer existingId = stationKeyToId.get(key);
        if (existingId != null && encounters.containsKey(existingId)) {
            return encounters.get(existingId);
        }
        int id = nextEncounterId++;
        int gridX = (id % 16) * 256;
        int gridZ = (id / 16) * 256;
        BlockPos nestOrigin = new BlockPos(gridX, 64, gridZ);
        EncounterRecord record = new EncounterRecord(id, dim, stationOrigin, rotation, nestOrigin);
        encounters.put(id, record);
        stationKeyToId.put(key, id);
        setDirty();
        return record;
    }

    @Nullable
    public EncounterRecord getEncounter(int id) {
        return encounters.get(id);
    }

    @Nullable
    public EncounterRecord findEncounterAtNestPos(BlockPos pos) {
        for (EncounterRecord rec : encounters.values()) {
            if (pos.getX() >= rec.nestOrigin.getX() && pos.getX() < rec.nestOrigin.getX() + CrimsonNestMarkers.NEST_SIZE_X
                    && pos.getY() >= rec.nestOrigin.getY() - 2 && pos.getY() <= rec.nestOrigin.getY() + CrimsonNestMarkers.NEST_SIZE_Y + 2
                    && pos.getZ() >= rec.nestOrigin.getZ() && pos.getZ() < rec.nestOrigin.getZ() + CrimsonNestMarkers.NEST_SIZE_Z) {
                return rec;
            }
        }
        return null;
    }

    public Map<Integer, EncounterRecord> getEncounters() {
        return encounters;
    }

    public void setPlayerEncounter(UUID playerId, int encounterId) {
        playerLastEncounter.put(playerId, encounterId);
        setDirty();
    }

    @Nullable
    public EncounterRecord getPlayerEncounter(UUID playerId) {
        Integer id = playerLastEncounter.get(playerId);
        return id != null ? encounters.get(id) : null;
    }

    public boolean isOnPortalCooldown(UUID playerId, long gameTime) {
        return portalCooldownUntil.getOrDefault(playerId, 0L) > gameTime;
    }

    public void setPortalCooldown(UUID playerId, long untilTick) {
        portalCooldownUntil.put(playerId, untilTick);
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        tag.putInt("NextEncounterId", nextEncounterId);
        ListTag list = new ListTag();
        for (EncounterRecord rec : encounters.values()) {
            CompoundTag eTag = new CompoundTag();
            eTag.putInt("Id", rec.id);
            eTag.putString("StationDim", rec.stationDimension.toString());
            eTag.putLong("StationOrigin", rec.stationOrigin.asLong());
            eTag.putString("StationRotation", rec.stationRotation.name());
            eTag.putLong("NestOrigin", rec.nestOrigin.asLong());
            eTag.putBoolean("StructureGenerated", rec.structureGenerated);
            eTag.putBoolean("GateUnlocked", rec.gateUnlocked);
            eTag.putBoolean("BossSpawned", rec.bossSpawned);
            eTag.putBoolean("BossDefeated", rec.bossDefeated);
            eTag.putBoolean("RewardClaimed", rec.rewardClaimed);
            if (rec.activeBossUuid != null) {
                eTag.putUUID("ActiveBossUuid", rec.activeBossUuid);
            }
            list.add(eTag);
        }
        tag.put("Encounters", list);

        ListTag playerList = new ListTag();
        for (Map.Entry<UUID, Integer> entry : playerLastEncounter.entrySet()) {
            CompoundTag pTag = new CompoundTag();
            pTag.putUUID("Player", entry.getKey());
            pTag.putInt("EncounterId", entry.getValue());
            playerList.add(pTag);
        }
        tag.put("PlayerEncounters", playerList);
        return tag;
    }

    public static CrimsonNestSavedData load(CompoundTag tag, HolderLookup.Provider registries) {
        CrimsonNestSavedData data = new CrimsonNestSavedData();
        data.nextEncounterId = tag.getInt("NextEncounterId");
        ListTag list = tag.getList("Encounters", Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size(); i++) {
            CompoundTag eTag = list.getCompound(i);
            int id = eTag.getInt("Id");
            ResourceLocation dim = ResourceLocation.tryParse(eTag.getString("StationDim"));
            if (dim == null) {
                dim = ResourceLocation.withDefaultNamespace("overworld");
            }
            BlockPos stationOrigin = BlockPos.of(eTag.getLong("StationOrigin"));
            Rotation rot = Rotation.NONE;
            try {
                rot = Rotation.valueOf(eTag.getString("StationRotation"));
            } catch (IllegalArgumentException ignored) {
            }
            BlockPos nestOrigin = BlockPos.of(eTag.getLong("NestOrigin"));
            EncounterRecord rec = new EncounterRecord(id, dim, stationOrigin, rot, nestOrigin);
            rec.structureGenerated = eTag.getBoolean("StructureGenerated");
            rec.gateUnlocked = eTag.getBoolean("GateUnlocked");
            rec.bossSpawned = eTag.getBoolean("BossSpawned");
            rec.bossDefeated = eTag.getBoolean("BossDefeated");
            rec.rewardClaimed = eTag.getBoolean("RewardClaimed");
            if (eTag.hasUUID("ActiveBossUuid")) {
                rec.activeBossUuid = eTag.getUUID("ActiveBossUuid");
            }
            data.encounters.put(id, rec);
            data.stationKeyToId.put(stationKey(dim, stationOrigin), id);
        }
        ListTag playerList = tag.getList("PlayerEncounters", Tag.TAG_COMPOUND);
        for (int i = 0; i < playerList.size(); i++) {
            CompoundTag pTag = playerList.getCompound(i);
            if (pTag.hasUUID("Player")) {
                data.playerLastEncounter.put(pTag.getUUID("Player"), pTag.getInt("EncounterId"));
            }
        }
        return data;
    }
}
