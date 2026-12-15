package com.samtche.lastonthemoon.registry;

import com.samtche.lastonthemoon.LunaDesolate;
import com.samtche.lastonthemoon.block.entity.AlloySmelterBlockEntity;
import com.samtche.lastonthemoon.block.entity.CosmicCollectorBlockEntity;
import com.samtche.lastonthemoon.block.entity.CrimsonRtgGeneratorBlockEntity;
import com.samtche.lastonthemoon.block.entity.ElectrolyzerBlockEntity;
import com.samtche.lastonthemoon.block.entity.ElectrostaticSeparatorBlockEntity;
import com.samtche.lastonthemoon.block.entity.HydrogenGeneratorBlockEntity;
import com.samtche.lastonthemoon.block.entity.HydroponicPlanterBlockEntity;
import com.samtche.lastonthemoon.block.entity.OxygenSealerBlockEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Registers all BlockEntityTypes for Last on the Moon machines and generators.
 */
public final class ModBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, LunaDesolate.MODID);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<OxygenSealerBlockEntity>> OXYGEN_SEALER =
            BLOCK_ENTITIES.register("oxygen_sealer", () -> BlockEntityType.Builder
                    .of(OxygenSealerBlockEntity::new, ModBlocks.OXYGEN_SEALER.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<AlloySmelterBlockEntity>> ALLOY_SMELTER =
            BLOCK_ENTITIES.register("alloy_smelter", () -> BlockEntityType.Builder
                    .of(AlloySmelterBlockEntity::new, ModBlocks.ALLOY_SMELTER.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ElectrolyzerBlockEntity>> ELECTROLYZER =
            BLOCK_ENTITIES.register("electrolyzer", () -> BlockEntityType.Builder
                    .of(ElectrolyzerBlockEntity::new, ModBlocks.ELECTROLYZER.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ElectrostaticSeparatorBlockEntity>> ELECTROSTATIC_SEPARATOR =
            BLOCK_ENTITIES.register("electrostatic_separator", () -> BlockEntityType.Builder
                    .of(ElectrostaticSeparatorBlockEntity::new, ModBlocks.ELECTROSTATIC_SEPARATOR.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<HydroponicPlanterBlockEntity>> HYDROPONIC_PLANTER =
            BLOCK_ENTITIES.register("hydroponic_planter", () -> BlockEntityType.Builder
                    .of(HydroponicPlanterBlockEntity::new, ModBlocks.HYDROPONIC_PLANTER.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CosmicCollectorBlockEntity>> COSMIC_COLLECTOR =
            BLOCK_ENTITIES.register("cosmic_collector", () -> BlockEntityType.Builder
                    .of(CosmicCollectorBlockEntity::new, ModBlocks.COSMIC_COLLECTOR.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<HydrogenGeneratorBlockEntity>> HYDROGEN_GENERATOR =
            BLOCK_ENTITIES.register("hydrogen_generator", () -> BlockEntityType.Builder
                    .of(HydrogenGeneratorBlockEntity::new, ModBlocks.HYDROGEN_GENERATOR.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CrimsonRtgGeneratorBlockEntity>> CRIMSON_RTG_GENERATOR =
            BLOCK_ENTITIES.register("crimson_rtg_generator", () -> BlockEntityType.Builder
                    .of(CrimsonRtgGeneratorBlockEntity::new, ModBlocks.CRIMSON_RTG_GENERATOR.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<com.samtche.lastonthemoon.block.entity.LunarPanelBlockEntity>> LUNAR_PANEL =
            BLOCK_ENTITIES.register("lunar_panel", () -> BlockEntityType.Builder
                    .of(com.samtche.lastonthemoon.block.entity.LunarPanelBlockEntity::new, ModBlocks.LUNAR_PANEL.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<com.samtche.lastonthemoon.block.entity.GeothermalSiphonBlockEntity>> GEOTHERMAL_SIPHON =
            BLOCK_ENTITIES.register("geothermal_siphon", () -> BlockEntityType.Builder
                    .of(com.samtche.lastonthemoon.block.entity.GeothermalSiphonBlockEntity::new, ModBlocks.GEOTHERMAL_SIPHON.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<com.samtche.lastonthemoon.block.entity.SpaceshipAirlockDoorBlockEntity>> SPACESHIP_AIRLOCK_DOOR =
            BLOCK_ENTITIES.register("spaceship_airlock_door", () -> BlockEntityType.Builder
                    .of(com.samtche.lastonthemoon.block.entity.SpaceshipAirlockDoorBlockEntity::new, ModBlocks.SPACESHIP_AIRLOCK_DOOR.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<com.samtche.lastonthemoon.block.entity.EmergencyLockerBlockEntity>> EMERGENCY_LOCKER =
            BLOCK_ENTITIES.register("emergency_locker", () -> BlockEntityType.Builder
                    .of(com.samtche.lastonthemoon.block.entity.EmergencyLockerBlockEntity::new, ModBlocks.EMERGENCY_LOCKER.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<com.samtche.lastonthemoon.block.entity.IcicleBlockEntity>> ICICLE_BE =
            BLOCK_ENTITIES.register("icicle", () -> BlockEntityType.Builder
                    .of(com.samtche.lastonthemoon.block.entity.IcicleBlockEntity::new, ModBlocks.ICICLE.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<com.samtche.lastonthemoon.block.entity.UpgradeBenchBlockEntity>> UPGRADE_BENCH =
            BLOCK_ENTITIES.register("upgrade_bench", () -> BlockEntityType.Builder
                    .of(com.samtche.lastonthemoon.block.entity.UpgradeBenchBlockEntity::new, ModBlocks.UPGRADE_BENCH.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<com.samtche.lastonthemoon.block.entity.FabricationBenchBlockEntity>> FABRICATION_BENCH =
            BLOCK_ENTITIES.register("fabrication_bench", () -> BlockEntityType.Builder
                    .of(com.samtche.lastonthemoon.block.entity.FabricationBenchBlockEntity::new, ModBlocks.FABRICATION_BENCH.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<com.samtche.lastonthemoon.block.entity.CrimsonPortalBlockEntity>> CRIMSON_PORTAL =
            BLOCK_ENTITIES.register("crimson_portal", () -> BlockEntityType.Builder
                    .of(com.samtche.lastonthemoon.block.entity.CrimsonPortalBlockEntity::new, ModBlocks.CRIMSON_RESONANCE_PORTAL.get()).build(null));

    private ModBlockEntities() {
    }

    public static void register(IEventBus modEventBus) {
        BLOCK_ENTITIES.register(modEventBus);
    }
}
