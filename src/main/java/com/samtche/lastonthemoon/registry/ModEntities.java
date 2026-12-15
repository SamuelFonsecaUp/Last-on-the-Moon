package com.samtche.lastonthemoon.registry;

import com.samtche.lastonthemoon.LunaDesolate;
import com.samtche.lastonthemoon.entity.AnorthositeTortoiseEntity;
import com.samtche.lastonthemoon.entity.CorruptedDrillDroneEntity;
import com.samtche.lastonthemoon.entity.LunarCrawlerEntity;
import com.samtche.lastonthemoon.entity.ResonanceCystEntity;
import com.samtche.lastonthemoon.entity.SeleneMothEntity;
import com.samtche.lastonthemoon.entity.SeleniteWeaverEntity;
import com.samtche.lastonthemoon.entity.SporeLureEntity;
import com.samtche.lastonthemoon.entity.SporeProjectileEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Registers all entities for Last on the Moon.
 */
public final class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES =
            DeferredRegister.create(Registries.ENTITY_TYPE, LunaDesolate.MODID);

    public static final DeferredHolder<EntityType<?>, EntityType<LunarCrawlerEntity>> LUNAR_CRAWLER =
            ENTITY_TYPES.register("lunar_crawler", () -> EntityType.Builder
                    .of(LunarCrawlerEntity::new, MobCategory.MONSTER)
                    .sized(1.9F, 1.35F)
                    .clientTrackingRange(8)
                    .build("lunar_crawler"));

    public static final DeferredHolder<EntityType<?>, EntityType<ResonanceCystEntity>> RESONANCE_CYST =
            ENTITY_TYPES.register("resonance_cyst", () -> EntityType.Builder
                    .of(ResonanceCystEntity::new, MobCategory.MONSTER)
                    .sized(2.0F, 3.2F)
                    .clientTrackingRange(8)
                    .build("resonance_cyst"));

    public static final DeferredHolder<EntityType<?>, EntityType<CorruptedDrillDroneEntity>> CORRUPTED_DRILL_DRONE =
            ENTITY_TYPES.register("corrupted_drill_drone", () -> EntityType.Builder
                    .of(CorruptedDrillDroneEntity::new, MobCategory.MONSTER)
                    .sized(1.26F, 1.38F)
                    .clientTrackingRange(8)
                    .build("corrupted_drill_drone"));

    public static final DeferredHolder<EntityType<?>, EntityType<AnorthositeTortoiseEntity>> ANORTHOSITE_TORTOISE =
            ENTITY_TYPES.register("anorthosite_tortoise", () -> EntityType.Builder
                    .of(AnorthositeTortoiseEntity::new, MobCategory.CREATURE)
                    .sized(1.8F, 1.25F)
                    .clientTrackingRange(8)
                    .build("anorthosite_tortoise"));

    public static final DeferredHolder<EntityType<?>, EntityType<SeleneMothEntity>> SELENE_MOTH =
            ENTITY_TYPES.register("selene_moth", () -> EntityType.Builder
                    .of(SeleneMothEntity::new, MobCategory.AMBIENT)
                    .sized(0.7F, 0.6F)
                    .clientTrackingRange(8)
                    .build("selene_moth"));

    public static final DeferredHolder<EntityType<?>, EntityType<SeleniteWeaverEntity>> SELENITE_WEAVER =
            ENTITY_TYPES.register("selenite_weaver", () -> EntityType.Builder
                    .of(SeleniteWeaverEntity::new, MobCategory.MONSTER)
                    .sized(1.15F, 0.8F)
                    .clientTrackingRange(10)
                    .build("selenite_weaver"));

    public static final DeferredHolder<EntityType<?>, EntityType<SporeLureEntity>> SPORE_LURE =
            ENTITY_TYPES.register("spore_lure", () -> EntityType.Builder
                    .of(SporeLureEntity::new, MobCategory.MONSTER)
                    .sized(0.95F, 1.15F)
                    .clientTrackingRange(10)
                    .build("spore_lure"));

    public static final DeferredHolder<EntityType<?>, EntityType<com.samtche.lastonthemoon.entity.VermilionEntity>> VERMILION =
            ENTITY_TYPES.register("vermilion", () -> EntityType.Builder
                    .of(com.samtche.lastonthemoon.entity.VermilionEntity::new, MobCategory.MONSTER)
                    .sized(2.1F, 2.8F)
                    .clientTrackingRange(12)
                    .build("vermilion"));

    public static final DeferredHolder<EntityType<?>, EntityType<SporeProjectileEntity>> SPORE_PROJECTILE =
            ENTITY_TYPES.register("spore_projectile", () -> EntityType.Builder
                    .<SporeProjectileEntity>of(SporeProjectileEntity::new, MobCategory.MISC)
                    .sized(0.35F, 0.35F)
                    .clientTrackingRange(6)
                    .updateInterval(10)
                    .build("spore_projectile"));

    public static final DeferredHolder<EntityType<?>, EntityType<com.samtche.lastonthemoon.entity.PlasmaBoltEntity>> PLASMA_BOLT =
            ENTITY_TYPES.register("plasma_bolt", () -> EntityType.Builder
                    .<com.samtche.lastonthemoon.entity.PlasmaBoltEntity>of(com.samtche.lastonthemoon.entity.PlasmaBoltEntity::new, MobCategory.MISC)
                    .sized(0.25F, 0.25F)
                    .clientTrackingRange(8)
                    .updateInterval(2)
                    .build("plasma_bolt"));

    private ModEntities() {
    }

    public static void register(IEventBus modEventBus) {
        ENTITY_TYPES.register(modEventBus);
    }
}
