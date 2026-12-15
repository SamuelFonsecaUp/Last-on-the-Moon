package com.samtche.lastonthemoon.event;

import com.samtche.lastonthemoon.LunaDesolate;
import com.samtche.lastonthemoon.entity.AnorthositeTortoiseEntity;
import com.samtche.lastonthemoon.entity.CorruptedDrillDroneEntity;
import com.samtche.lastonthemoon.entity.LunarCrawlerEntity;
import com.samtche.lastonthemoon.entity.ResonanceCystEntity;
import com.samtche.lastonthemoon.entity.SeleneMothEntity;
import com.samtche.lastonthemoon.entity.SeleniteWeaverEntity;
import com.samtche.lastonthemoon.entity.SporeLureEntity;
import com.samtche.lastonthemoon.registry.ModEntities;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent;

/**
 * Registers entity attributes and spawn placements on the mod event bus.
 */
@EventBusSubscriber(modid = LunaDesolate.MODID)
public final class ModEntityEvents {
    private ModEntityEvents() {
    }

    @SubscribeEvent
    public static void registerAttributes(EntityAttributeCreationEvent event) {
        event.put(ModEntities.LUNAR_CRAWLER.get(), LunarCrawlerEntity.createAttributes().build());
        event.put(ModEntities.RESONANCE_CYST.get(), ResonanceCystEntity.createAttributes().build());
        event.put(ModEntities.CORRUPTED_DRILL_DRONE.get(), CorruptedDrillDroneEntity.createAttributes().build());
        event.put(ModEntities.ANORTHOSITE_TORTOISE.get(), AnorthositeTortoiseEntity.createAttributes().build());
        event.put(ModEntities.SELENE_MOTH.get(), SeleneMothEntity.createAttributes().build());
        event.put(ModEntities.SELENITE_WEAVER.get(), SeleniteWeaverEntity.createAttributes().build());
        event.put(ModEntities.SPORE_LURE.get(), SporeLureEntity.createAttributes().build());
        event.put(ModEntities.VERMILION.get(), com.samtche.lastonthemoon.entity.VermilionEntity.createAttributes().build());
    }

    @SubscribeEvent
    public static void registerSpawnPlacements(RegisterSpawnPlacementsEvent event) {
        event.register(
                ModEntities.LUNAR_CRAWLER.get(),
                SpawnPlacementTypes.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                LunarCrawlerEntity::checkLunarSpawnRules,
                RegisterSpawnPlacementsEvent.Operation.REPLACE
        );
        event.register(
                ModEntities.RESONANCE_CYST.get(),
                SpawnPlacementTypes.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                ResonanceCystEntity::checkCystSpawnRules,
                RegisterSpawnPlacementsEvent.Operation.REPLACE
        );
        event.register(
                ModEntities.CORRUPTED_DRILL_DRONE.get(),
                SpawnPlacementTypes.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                CorruptedDrillDroneEntity::checkDroneSpawnRules,
                RegisterSpawnPlacementsEvent.Operation.REPLACE
        );
        event.register(
                ModEntities.ANORTHOSITE_TORTOISE.get(),
                SpawnPlacementTypes.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                AnorthositeTortoiseEntity::checkTortoiseSpawnRules,
                RegisterSpawnPlacementsEvent.Operation.REPLACE
        );
        event.register(
                ModEntities.SELENE_MOTH.get(),
                SpawnPlacementTypes.NO_RESTRICTIONS,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                SeleneMothEntity::checkMothSpawnRules,
                RegisterSpawnPlacementsEvent.Operation.REPLACE
        );
        event.register(
                ModEntities.SELENITE_WEAVER.get(),
                SpawnPlacementTypes.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                SeleniteWeaverEntity::checkWeaverSpawnRules,
                RegisterSpawnPlacementsEvent.Operation.REPLACE
        );
        event.register(
                ModEntities.SPORE_LURE.get(),
                SpawnPlacementTypes.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                SporeLureEntity::checkSporeLureSpawnRules,
                RegisterSpawnPlacementsEvent.Operation.REPLACE
        );
    }
}
