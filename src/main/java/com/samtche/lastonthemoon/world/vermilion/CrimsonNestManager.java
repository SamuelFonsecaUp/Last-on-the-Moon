package com.samtche.lastonthemoon.world.vermilion;

import com.samtche.lastonthemoon.LunaDesolate;
import com.samtche.lastonthemoon.block.entity.CrimsonPortalBlockEntity;
import com.samtche.lastonthemoon.entity.VermilionEntity;
import com.samtche.lastonthemoon.registry.ModBlocks;
import com.samtche.lastonthemoon.registry.ModEntities;
import com.samtche.lastonthemoon.registry.ModItems;
import com.samtche.lastonthemoon.registry.ModSounds;
import com.samtche.lastonthemoon.worldgen.ModWorldGen;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import org.joml.Vector3f;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 * Authoritative server-side manager for Crimson Nest instances, portals, arena gate lock,
 * boss awakening trigger, chunk forcing, and encounter recovery.
 */
@EventBusSubscriber(modid = LunaDesolate.MODID)
public final class CrimsonNestManager {
    private static final ResourceLocation NEST_TEMPLATE_ID = LunaDesolate.id("vermilion/crimson_nest");
    private static final DustParticleOptions CRIMSON_RUPTURE =
            new DustParticleOptions(new Vector3f(0.95F, 0.14F, 0.28F), 1.35F);

    private static final Set<Long> FORCED_CHUNK_KEYS = new HashSet<>();

    private CrimsonNestManager() {
    }

    public static void enterNestFromStation(ServerPlayer player, BlockPos portalPos, CrimsonPortalBlockEntity portalBe) {
        MinecraftServer server = player.getServer();
        if (server == null) {
            return;
        }
        CrimsonNestSavedData data = CrimsonNestSavedData.get(server);
        long now = player.level().getGameTime();
        if (data.isOnPortalCooldown(player.getUUID(), now)) {
            return;
        }
        ServerLevel nestLevel = server.getLevel(ModWorldGen.CRIMSON_NEST_DIMENSION);
        if (nestLevel == null) {
            player.displayClientMessage(Component.translatable("message.lastonthemoon.crimson_nest.unavailable")
                    .withStyle(ChatFormatting.RED), true);
            return;
        }

        BlockPos stationOrigin = portalBe.getStationOrigin();
        if (stationOrigin.equals(BlockPos.ZERO)) {
            stationOrigin = portalPos.offset(-8, -2, -8);
        }
        ResourceLocation stationDim = portalBe.getStationDimension();
        if (stationDim.equals(ResourceLocation.withDefaultNamespace("overworld"))
                && !player.level().dimension().location().equals(stationDim)) {
            stationDim = player.level().dimension().location();
        }
        CrimsonNestSavedData.EncounterRecord rec = data.getOrCreateEncounter(
                stationDim, stationOrigin, portalBe.getStationRotation()
        );

        ensureNestGenerated(nestLevel, rec, data);

        Vec3 spawn = Vec3.atBottomCenterOf(rec.nestOrigin.offset(CrimsonNestMarkers.NEST_PLAYER_SPAWN));
        data.setPortalCooldown(player.getUUID(), now + 60L);
        data.setPlayerEncounter(player.getUUID(), rec.id);

        player.level().playSound(null, portalPos, ModSounds.CRIMSON_PORTAL_TRAVEL.get(), SoundSource.BLOCKS, 0.75F, 0.9F);
        player.teleportTo(nestLevel, spawn.x, spawn.y, spawn.z, Set.of(), 0.0F, 0.0F);
        nestLevel.playSound(null, BlockPos.containing(spawn), ModSounds.CRIMSON_PORTAL_TRAVEL.get(), SoundSource.BLOCKS, 0.75F, 1.0F);
    }

    public static void returnToStation(ServerPlayer player, int encounterId) {
        MinecraftServer server = player.getServer();
        if (server == null) {
            return;
        }
        CrimsonNestSavedData data = CrimsonNestSavedData.get(server);
        long now = player.level().getGameTime();
        if (data.isOnPortalCooldown(player.getUUID(), now)) {
            return;
        }

        CrimsonNestSavedData.EncounterRecord rec = encounterId >= 0
                ? data.getEncounter(encounterId)
                : data.getPlayerEncounter(player.getUUID());
        if (rec == null) {
            rec = data.findEncounterAtNestPos(player.blockPosition());
        }

        ServerLevel targetLevel = server.overworld();
        Vec3 targetPos = Vec3.atBottomCenterOf(targetLevel.getSharedSpawnPos());
        if (rec != null) {
            ResourceKey<Level> dimKey = ResourceKey.create(Registries.DIMENSION, rec.stationDimension);
            ServerLevel resolved = server.getLevel(dimKey);
            if (resolved != null) {
                targetLevel = resolved;
            }
            targetPos = CrimsonNestMarkers.transformCenter(rec.stationOrigin, rec.stationRotation, CrimsonNestMarkers.ENTRY_ARRIVAL);
        }

        data.setPortalCooldown(player.getUUID(), now + 60L);
        player.level().playSound(null, player.blockPosition(), ModSounds.CRIMSON_PORTAL_TRAVEL.get(), SoundSource.BLOCKS, 0.75F, 0.95F);
        player.teleportTo(targetLevel, targetPos.x, targetPos.y, targetPos.z, Set.of(), player.getYRot(), player.getXRot());
        targetLevel.playSound(null, BlockPos.containing(targetPos), ModSounds.CRIMSON_PORTAL_TRAVEL.get(), SoundSource.BLOCKS, 0.75F, 1.05F);
    }

    public static void tryUnlockGate(ServerPlayer player, BlockPos clickedPos, ItemStack heldStack) {
        MinecraftServer server = player.getServer();
        if (server == null) {
            return;
        }
        CrimsonNestSavedData data = CrimsonNestSavedData.get(server);
        CrimsonNestSavedData.EncounterRecord rec = data.findEncounterAtNestPos(clickedPos);
        if (rec == null) {
            player.displayClientMessage(Component.translatable("message.lastonthemoon.corrupted_gate.no_encounter")
                    .withStyle(ChatFormatting.RED), true);
            return;
        }

        if (rec.gateUnlocked) {
            openGateBlocks(player.serverLevel(), rec);
            player.displayClientMessage(Component.translatable("message.lastonthemoon.corrupted_gate.already_unlocked")
                    .withStyle(ChatFormatting.GREEN), true);
            return;
        }

        if (!heldStack.is(ModItems.CORRUPTED_KEY.get())) {
            player.level().playSound(null, clickedPos, ModSounds.CORRUPTED_GATE_LOCKED.get(), SoundSource.BLOCKS, 0.7F, 0.8F);
            player.displayClientMessage(Component.translatable("message.lastonthemoon.corrupted_gate.requires_key")
                    .withStyle(ChatFormatting.RED), true);
            return;
        }

        // Valid key: unlock, consume 1, rupture effects
        rec.gateUnlocked = true;
        data.setDirty();
        if (!player.isCreative()) {
            heldStack.shrink(1);
        }
        openGateBlocks(player.serverLevel(), rec);
        player.level().playSound(null, clickedPos, ModSounds.CORRUPTED_GATE_UNLOCK.get(), SoundSource.BLOCKS, 1.0F, 0.85F);

        for (ServerPlayer participant : getPlayersInNest(player.serverLevel(), rec)) {
            participant.displayClientMessage(Component.translatable("message.lastonthemoon.corrupted_gate.unlocked")
                    .withStyle(ChatFormatting.GOLD), true);
        }
    }

    private static void openGateBlocks(ServerLevel level, CrimsonNestSavedData.EncounterRecord rec) {
        for (int x = CrimsonNestMarkers.NEST_GATE_MIN.getX(); x <= CrimsonNestMarkers.NEST_GATE_MAX.getX(); x++) {
            for (int y = CrimsonNestMarkers.NEST_GATE_MIN.getY(); y <= CrimsonNestMarkers.NEST_GATE_MAX.getY(); y++) {
                for (int z = CrimsonNestMarkers.NEST_GATE_MIN.getZ(); z <= CrimsonNestMarkers.NEST_GATE_MAX.getZ(); z++) {
                    BlockPos worldPos = rec.nestOrigin.offset(x, y, z);
                    if (level.getBlockState(worldPos).is(ModBlocks.CORRUPTED_ARENA_GATE.get())) {
                        level.setBlock(worldPos, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
                        level.sendParticles(CRIMSON_RUPTURE, worldPos.getX() + 0.5, worldPos.getY() + 0.5,
                                worldPos.getZ() + 0.5, 6, 0.35, 0.35, 0.35, 0.04);
                    }
                }
            }
        }
    }

    public static void ensureNestGenerated(ServerLevel nestLevel, CrimsonNestSavedData.EncounterRecord rec, CrimsonNestSavedData data) {
        if (rec.structureGenerated) {
            return;
        }
        Optional<StructureTemplate> opt = nestLevel.getStructureManager().get(NEST_TEMPLATE_ID);
        if (opt.isEmpty()) {
            LunaDesolate.LOGGER.error("Missing structure template {}", NEST_TEMPLATE_ID);
            return;
        }
        StructureTemplate template = opt.get();
        // Force chunks for the 45x45 nest during placement
        int minCx = rec.nestOrigin.getX() >> 4;
        int maxCx = (rec.nestOrigin.getX() + CrimsonNestMarkers.NEST_SIZE_X) >> 4;
        int minCz = rec.nestOrigin.getZ() >> 4;
        int maxCz = (rec.nestOrigin.getZ() + CrimsonNestMarkers.NEST_SIZE_Z) >> 4;
        for (int cx = minCx; cx <= maxCx; cx++) {
            for (int cz = minCz; cz <= maxCz; cz++) {
                nestLevel.getChunk(cx, cz);
            }
        }

        // Place blocks using StructurePlaceSettings + VermilionTemplateRemapper
        net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings settings =
                new net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings()
                        .addProcessor(new VermilionTemplateRemapper(true, rec.gateUnlocked));
        template.placeInWorld(nestLevel, rec.nestOrigin, rec.nestOrigin, settings, nestLevel.getRandom(),
                Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);

        for (int lx = CrimsonNestMarkers.NEST_RETURN_PORTAL_MIN.getX(); lx <= CrimsonNestMarkers.NEST_RETURN_PORTAL_MAX.getX(); lx++) {
            for (int ly = CrimsonNestMarkers.NEST_RETURN_PORTAL_MIN.getY(); ly <= CrimsonNestMarkers.NEST_RETURN_PORTAL_MAX.getY(); ly++) {
                for (int lz = CrimsonNestMarkers.NEST_RETURN_PORTAL_MIN.getZ(); lz <= CrimsonNestMarkers.NEST_RETURN_PORTAL_MAX.getZ(); lz++) {
                    BlockPos worldPos = rec.nestOrigin.offset(lx, ly, lz);
                    if (nestLevel.getBlockEntity(worldPos) instanceof CrimsonPortalBlockEntity portalBe) {
                        portalBe.configureAsReturnPortal(rec.id);
                    }
                }
            }
        }
        rec.structureGenerated = true;
        data.setDirty();
    }

    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event) {
        MinecraftServer server = event.getServer();
        ServerLevel nestLevel = server.getLevel(ModWorldGen.CRIMSON_NEST_DIMENSION);
        if (nestLevel == null) {
            return;
        }
        CrimsonNestSavedData data = CrimsonNestSavedData.get(server);
        if (data.getEncounters().isEmpty()) {
            return;
        }

        Set<Long> desiredForced = new HashSet<>();
        for (CrimsonNestSavedData.EncounterRecord rec : data.getEncounters().values()) {
            if (!rec.structureGenerated) {
                continue;
            }
            List<ServerPlayer> players = getPlayersInNest(nestLevel, rec);
            if (!players.isEmpty()) {
                rec.emptyTicks = 0;
                int minCx = rec.nestOrigin.getX() >> 4;
                int maxCx = (rec.nestOrigin.getX() + CrimsonNestMarkers.NEST_SIZE_X) >> 4;
                int minCz = rec.nestOrigin.getZ() >> 4;
                int maxCz = (rec.nestOrigin.getZ() + CrimsonNestMarkers.NEST_SIZE_Z) >> 4;
                for (int cx = minCx; cx <= maxCx; cx++) {
                    for (int cz = minCz; cz <= maxCz; cz++) {
                        desiredForced.add(ChunkPos.asLong(cx, cz));
                    }
                }

                // Trigger Vermilion only if gate is unlocked, not defeated, and not yet spawned
                if (rec.gateUnlocked && !rec.bossDefeated && !rec.bossSpawned) {
                    AABB triggerBox = CrimsonNestMarkers.toAABB(BoundingBox.fromCorners(
                            rec.nestOrigin.offset(CrimsonNestMarkers.NEST_ARENA_TRIGGER_MIN),
                            rec.nestOrigin.offset(CrimsonNestMarkers.NEST_ARENA_TRIGGER_MAX)
                    ));
                    boolean triggered = players.stream().anyMatch(p -> !p.isSpectator() && p.getBoundingBox().intersects(triggerBox));
                    if (triggered) {
                        spawnVermilion(nestLevel, rec, data);
                    }
                }

                // Enforce single boss per encounter
                enforceSingleBoss(nestLevel, rec, data);
            } else if (rec.bossSpawned && !rec.bossDefeated) {
                rec.emptyTicks++;
                if (rec.emptyTicks > 100) {
                    resetEncounterAfterAbandon(nestLevel, rec, data);
                }
            }
        }

        updateForcedChunks(nestLevel, desiredForced);
    }

    private static void spawnVermilion(ServerLevel level, CrimsonNestSavedData.EncounterRecord rec, CrimsonNestSavedData data) {
        BlockPos spawnPos = rec.nestOrigin.offset(CrimsonNestMarkers.NEST_BOSS_SPAWN);
        VermilionEntity boss = ModEntities.VERMILION.get().create(level);
        if (boss == null) {
            return;
        }
        boss.moveTo(spawnPos.getX() + 0.5, spawnPos.getY(), spawnPos.getZ() + 0.5, 180.0F, 0.0F);
        boss.bindToEncounter(rec.id, rec.nestOrigin);
        boss.finalizeSpawn(level, level.getCurrentDifficultyAt(spawnPos), MobSpawnType.TRIGGERED, null);
        boss.triggerEmergeIntro();
        level.addFreshEntity(boss);

        rec.bossSpawned = true;
        rec.activeBossUuid = boss.getUUID();
        data.setDirty();

        level.playSound(null, spawnPos, ModSounds.VERMILION_ROAR.get(), SoundSource.HOSTILE, 1.4F, 0.85F);
        level.sendParticles(ParticleTypes.EXPLOSION, spawnPos.getX() + 0.5, spawnPos.getY() + 1.0, spawnPos.getZ() + 0.5, 6, 1.2, 0.5, 1.2, 0.02);
        for (ServerPlayer p : getPlayersInNest(level, rec)) {
            p.displayClientMessage(Component.translatable("message.lastonthemoon.vermilion.awakened")
                    .withStyle(ChatFormatting.DARK_RED, ChatFormatting.BOLD), true);
        }
    }

    private static void enforceSingleBoss(ServerLevel level, CrimsonNestSavedData.EncounterRecord rec, CrimsonNestSavedData data) {
        AABB bounds = getNestAABB(rec);
        List<VermilionEntity> bosses = level.getEntitiesOfClass(VermilionEntity.class, bounds);
        if (bosses.size() > 1) {
            for (VermilionEntity b : bosses) {
                if (rec.activeBossUuid == null || !b.getUUID().equals(rec.activeBossUuid)) {
                    b.discard();
                }
            }
        } else if (bosses.size() == 1 && rec.activeBossUuid == null) {
            rec.activeBossUuid = bosses.get(0).getUUID();
            data.setDirty();
        }
    }

    private static void resetEncounterAfterAbandon(ServerLevel level, CrimsonNestSavedData.EncounterRecord rec, CrimsonNestSavedData data) {
        AABB bounds = getNestAABB(rec);
        for (VermilionEntity boss : level.getEntitiesOfClass(VermilionEntity.class, bounds)) {
            boss.discard();
        }
        rec.bossSpawned = false;
        rec.activeBossUuid = null;
        rec.emptyTicks = 0;
        // NOTE: rec.gateUnlocked stays TRUE so players never need a second key after disconnect/death!
        data.setDirty();
    }

    public static void onVermilionDefeated(ServerLevel level, VermilionEntity boss) {
        MinecraftServer server = level.getServer();
        CrimsonNestSavedData data = CrimsonNestSavedData.get(server);
        CrimsonNestSavedData.EncounterRecord rec = boss.getEncounterId() >= 0
                ? data.getEncounter(boss.getEncounterId())
                : data.findEncounterAtNestPos(boss.blockPosition());
        if (rec == null) {
            return;
        }
        rec.bossDefeated = true;
        rec.activeBossUuid = null;

        if (!rec.rewardClaimed) {
            rec.rewardClaimed = true;
            BlockPos rewardPos = rec.nestOrigin.offset(CrimsonNestMarkers.NEST_REWARD_POS);
            level.setBlock(rewardPos, Blocks.CHEST.defaultBlockState(), Block.UPDATE_ALL);
            if (level.getBlockEntity(rewardPos) instanceof ChestBlockEntity chest) {
                chest.setItem(10, new ItemStack(ModItems.CRIMSON_RESONANCE_CORE.get(), 1));
                chest.setItem(12, new ItemStack(ModItems.STABILIZED_CRIMSON_CRYSTAL.get(), 4));
                chest.setItem(14, new ItemStack(ModItems.VERMILION_CARAPACE_FRAGMENT.get(), 3));
                chest.setItem(16, new ItemStack(ModItems.CRYSTALLIZED_MANDIBLE.get(), 2));
            }
            level.sendParticles(CRIMSON_RUPTURE, rewardPos.getX() + 0.5, rewardPos.getY() + 1.0, rewardPos.getZ() + 0.5, 24, 0.7, 0.7, 0.7, 0.05);
        }
        data.setDirty();

        for (ServerPlayer p : getPlayersInNest(level, rec)) {
            p.displayClientMessage(Component.translatable("message.lastonthemoon.vermilion.defeated")
                    .withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD), false);
        }
    }

    public static boolean isInsideNestStructure(BlockPos pos) {
        return pos.getY() >= 60 && pos.getY() <= 90;
    }

    private static List<ServerPlayer> getPlayersInNest(ServerLevel level, CrimsonNestSavedData.EncounterRecord rec) {
        AABB bounds = getNestAABB(rec);
        return level.getPlayers(p -> bounds.contains(p.position()));
    }

    private static AABB getNestAABB(CrimsonNestSavedData.EncounterRecord rec) {
        return new AABB(
                rec.nestOrigin.getX() - 4.0, rec.nestOrigin.getY() - 4.0, rec.nestOrigin.getZ() - 4.0,
                rec.nestOrigin.getX() + CrimsonNestMarkers.NEST_SIZE_X + 4.0,
                rec.nestOrigin.getY() + CrimsonNestMarkers.NEST_SIZE_Y + 8.0,
                rec.nestOrigin.getZ() + CrimsonNestMarkers.NEST_SIZE_Z + 4.0
        );
    }

    private static void updateForcedChunks(ServerLevel level, Set<Long> desired) {
        for (Long oldKey : FORCED_CHUNK_KEYS) {
            if (!desired.contains(oldKey)) {
                ChunkPos cp = new ChunkPos(oldKey);
                level.setChunkForced(cp.x, cp.z, false);
            }
        }
        for (Long newKey : desired) {
            if (!FORCED_CHUNK_KEYS.contains(newKey)) {
                ChunkPos cp = new ChunkPos(newKey);
                level.setChunkForced(cp.x, cp.z, true);
            }
        }
        FORCED_CHUNK_KEYS.clear();
        FORCED_CHUNK_KEYS.addAll(desired);
    }
}
