package com.samtche.lastonthemoon.registry;

import com.samtche.lastonthemoon.LunaDesolate;
import com.samtche.lastonthemoon.block.BioluminescentLunarMossBlock;
import com.samtche.lastonthemoon.block.ConnectedBlock;
import com.samtche.lastonthemoon.block.CorruptedRegolithBlock;
import com.samtche.lastonthemoon.block.CrimsonPlantBlock;
import com.samtche.lastonthemoon.block.CrimsonVeinMeshBlock;
import com.samtche.lastonthemoon.block.GeothermalVentBlock;
import com.samtche.lastonthemoon.block.LunarGlassBlock;
import com.samtche.lastonthemoon.block.AlloySmelterBlock;
import com.samtche.lastonthemoon.block.CorruptedAnorthositeBlock;
import com.samtche.lastonthemoon.block.FabricationBenchBlock;
import com.samtche.lastonthemoon.block.CrimsonRtgBlock;
import com.samtche.lastonthemoon.block.Helium3OreBlock;
import com.samtche.lastonthemoon.block.HydrogenGeneratorBlock;
import com.samtche.lastonthemoon.block.LunarRegolithBlock;
import com.samtche.lastonthemoon.block.OxygenSealerBlock;
import com.samtche.lastonthemoon.block.SimpleMachineBlock;
import com.samtche.lastonthemoon.block.SporeGeyserBlock;
import com.samtche.lastonthemoon.block.entity.AlloySmelterBlockEntity;
import com.samtche.lastonthemoon.block.entity.CosmicCollectorBlockEntity;
import com.samtche.lastonthemoon.block.entity.CrimsonRtgGeneratorBlockEntity;
import com.samtche.lastonthemoon.block.entity.ElectrolyzerBlockEntity;
import com.samtche.lastonthemoon.block.entity.ElectrostaticSeparatorBlockEntity;
import com.samtche.lastonthemoon.block.entity.HydrogenGeneratorBlockEntity;
import com.samtche.lastonthemoon.block.entity.HydroponicPlanterBlockEntity;
import com.samtche.lastonthemoon.block.entity.OxygenSealerBlockEntity;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DropExperienceBlock;
import net.minecraft.world.level.block.HalfTransparentBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

/**
 * Registers all blocks and their corresponding BlockItems for Last on the Moon.
 */
public final class ModBlocks {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(LunaDesolate.MODID);

    // Terrain & Ice
    public static final DeferredBlock<Block> LUNAR_REGOLITH = registerBlock(
            "lunar_regolith",
            () -> new LunarRegolithBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_LIGHT_GRAY)
                    .strength(0.6F, 1.5F)
                    .sound(SoundType.SAND))
    );

    public static final DeferredBlock<Block> LUNAR_BASALT = registerBlock(
            "lunar_basalt",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.TERRACOTTA_BLACK)
                    .strength(2.2F, 7.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.BASALT))
    );

    public static final DeferredBlock<Block> LUNAR_ICE = registerBlock(
            "lunar_ice",
            () -> new LunarGlassBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_BLUE)
                    .strength(0.9F)
                    .friction(0.98F)
                    .noOcclusion()
                    .isViewBlocking((state, level, pos) -> false)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.GLASS))
    );

    // Corrupted Terrain Variants
    public static final DeferredBlock<Block> CORRUPTED_LUNAR_REGOLITH = registerBlock(
            "corrupted_lunar_regolith",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_RED)
                    .strength(0.8F)
                    .sound(SoundType.NYLIUM))
    );

    public static final DeferredBlock<Block> CORRUPTED_LUNAR_BASALT = registerBlock(
            "corrupted_lunar_basalt",
            () -> new RotatedPillarBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_RED)
                    .strength(2.2F, 6.0F)
                    .lightLevel(state -> 2)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.BASALT))
    );

    public static final DeferredBlock<Block> CORRUPTED_LUNAR_ICE = registerBlock(
            "corrupted_lunar_ice",
            () -> new LunarGlassBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_RED)
                    .strength(1.1F)
                    .friction(0.96F)
                    .noOcclusion()
                    .isViewBlocking((state, level, pos) -> false)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.GLASS))
    );

    // Lunar Ores (Hard Sci-Fi Chain)
    public static final DeferredBlock<Block> LUNAR_QUARTZ_ORE = registerBlock(
            "lunar_quartz_ore",
            () -> new DropExperienceBlock(UniformInt.of(2, 5), BlockBehaviour.Properties.of()
                    .mapColor(MapColor.TERRACOTTA_BLACK)
                    .strength(3.0F, 7.0F)
                    .requiresCorrectToolForDrops()
                    .lightLevel(state -> 4)
                    .sound(SoundType.BASALT))
    );

    public static final DeferredBlock<Block> LUNAR_CARBON_ORE = registerBlock(
            "lunar_carbon_ore",
            () -> new DropExperienceBlock(UniformInt.of(1, 3), BlockBehaviour.Properties.of()
                    .mapColor(MapColor.TERRACOTTA_BLACK)
                    .strength(2.6F, 6.5F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.BASALT))
    );

    public static final DeferredBlock<Block> LUNAR_ILMENITE_ORE = registerBlock(
            "lunar_ilmenite_ore",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.TERRACOTTA_BLACK)
                    .strength(3.2F, 7.5F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.BASALT))
    );

    public static final DeferredBlock<Block> LUNAR_IRON_ORE = registerBlock(
            "lunar_iron_ore",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.TERRACOTTA_BLACK)
                    .strength(3.0F, 7.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.BASALT))
    );

    public static final DeferredBlock<Block> HELIUM3_ORE = registerBlock(
            "helium3_ore",
            () -> new Helium3OreBlock(UniformInt.of(4, 8), BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_LIGHT_GREEN)
                    .strength(3.8F, 9.0F)
                    .requiresCorrectToolForDrops()
                    .lightLevel(state -> 11)
                    .emissiveRendering((state, level, pos) -> true)
                    .sound(SoundType.BASALT))
    );

    // Building, Industrial & Ruin Blocks
    public static final DeferredBlock<Block> LUNAR_COBBLESTONE = registerBlock(
            "lunar_cobblestone",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_GRAY)
                    .strength(2.0F, 6.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.STONE))
    );

    public static final DeferredBlock<Block> POLISHED_LUNAR_BASALT = registerBlock(
            "polished_lunar_basalt",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_GRAY)
                    .strength(2.0F, 6.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.BASALT))
    );

    public static final DeferredBlock<Block> LUNAR_BASALT_BRICKS = registerBlock(
            "lunar_basalt_bricks",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_GRAY)
                    .strength(2.0F, 6.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.STONE))
    );

    public static final DeferredBlock<Block> CRACKED_LUNAR_BASALT_BRICKS = registerBlock(
            "cracked_lunar_basalt_bricks",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_GRAY)
                    .strength(1.8F, 5.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.STONE))
    );

    public static final DeferredBlock<Block> TITANIUM_BLOCK = registerBlock(
            "titanium_block",
            () -> new ConnectedBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL)
                    .strength(5.0F, 10.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.METAL))
    );

    public static final DeferredBlock<Block> HULL_PLATING_WHITE = registerBlock(
            "hull_plating_white",
            () -> new com.samtche.lastonthemoon.block.HullPlatingBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.SNOW)
                    .strength(4.0F, 9.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.METAL))
    );

    public static final DeferredBlock<Block> HULL_PLATING_DARK = registerBlock(
            "hull_plating_dark",
            () -> new com.samtche.lastonthemoon.block.HullPlatingBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_BLACK)
                    .strength(4.5F, 10.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.NETHERITE_BLOCK))
    );

    public static final DeferredBlock<Block> REINFORCED_HULL_CLADDING = registerBlock(
            "reinforced_hull_cladding",
            () -> new com.samtche.lastonthemoon.block.HullPlatingBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_GRAY)
                    .strength(5.5F, 12.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.NETHERITE_BLOCK))
    );

    public static final DeferredBlock<Block> HAZARD_STRIPE_BLOCK = registerBlock(
            "hazard_stripe_block",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_YELLOW)
                    .strength(3.5F, 7.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.METAL))
    );

    public static final DeferredBlock<Block> INDUSTRIAL_GRATING = registerBlock(
            "industrial_grating",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL)
                    .strength(3.0F, 6.0F)
                    .noOcclusion()
                    .isViewBlocking((state, level, pos) -> false)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.METAL))
    );

    public static final DeferredBlock<Block> BULKHEAD_RIBBED_PILLAR = registerBlock(
            "bulkhead_ribbed_pillar",
            () -> new RotatedPillarBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL)
                    .strength(4.0F, 8.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.METAL))
    );

    public static final DeferredBlock<Block> LUNAR_LIGHT_PANEL = registerBlock(
            "lunar_light_panel",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_CYAN)
                    .strength(2.5F, 5.0F)
                    .lightLevel(state -> 15)
                    .requiresCorrectToolForDrops()
                    .noOcclusion()
                    .sound(SoundType.METAL))
    );

    public static final DeferredBlock<Block> FABRICATION_BENCH = registerAnimatedBlock(
            "fabrication_bench",
            () -> new FabricationBenchBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL)
                    .strength(3.5F, 8.0F)
                    .lightLevel(state -> 6)
                    .requiresCorrectToolForDrops()
                    .noOcclusion()
                    .sound(SoundType.METAL)),
            LunaDesolate.id("geo/fabrication_bench.geo.json"),
            LunaDesolate.id("textures/block/fabrication_bench_model.png"),
            LunaDesolate.id("textures/block/fabrication_bench_model_emissive.png"),
            LunaDesolate.id("animations/fabrication_bench.animation.json"),
            0.42F
    );

    public static final DeferredBlock<Block> UPGRADE_BENCH = registerAnimatedBlock(
            "upgrade_bench",
            () -> new com.samtche.lastonthemoon.block.UpgradeBenchBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL)
                    .strength(3.5F, 8.0F)
                    .lightLevel(state -> state.getValue(com.samtche.lastonthemoon.block.UpgradeBenchBlock.LIT) ? 10 : 4)
                    .requiresCorrectToolForDrops()
                    .noOcclusion()
                    .sound(SoundType.METAL)),
            LunaDesolate.id("geo/block/upgrade_bench.geo.json"),
            LunaDesolate.id("textures/block/upgrade_bench.png"),
            LunaDesolate.id("textures/block/upgrade_bench_glowmask.png"),
            LunaDesolate.id("animations/block/upgrade_bench.animation.json"),
            1.0F
    );

    public static final DeferredBlock<Block> LUNAR_PANEL = registerBlock(
            "lunar_panel",
            () -> new com.samtche.lastonthemoon.block.LunarPanelBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.SNOW)
                    .strength(4.0F, 8.0F)
                    .requiresCorrectToolForDrops()
                    .noOcclusion()
                    .sound(SoundType.METAL))
    );

    public static final DeferredBlock<Block> GEOTHERMAL_SIPHON = registerBlock(
            "geothermal_siphon",
            () -> new com.samtche.lastonthemoon.block.GeothermalSiphonBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL)
                    .strength(4.0F, 9.0F)
                    .requiresCorrectToolForDrops()
                    .noOcclusion()
                    .lightLevel(state -> state.getValue(com.samtche.lastonthemoon.block.GeothermalSiphonBlock.LIT) ? 7 : 0)
                    .sound(SoundType.METAL))
    );

    public static final DeferredBlock<Block> SPACESHIP_AIRLOCK_DOOR = registerAnimatedBlock(
            "spaceship_airlock_door",
            () -> new com.samtche.lastonthemoon.block.SpaceshipAirlockDoorBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL)
                    .strength(5.0F, 10.0F)
                    .requiresCorrectToolForDrops()
                    .noOcclusion()
                    .sound(SoundType.METAL)),
            LunaDesolate.id("geo/spaceship_airlock_door.geo.json"),
            LunaDesolate.id("textures/block/spaceship_airlock_door.png"),
            LunaDesolate.id("textures/block/spaceship_airlock_door_glowmask.png"),
            LunaDesolate.id("animations/spaceship_airlock_door.animation.json"),
            0.55F
    );

    public static final DeferredBlock<Block> EMERGENCY_LOCKER = registerAnimatedBlock(
            "emergency_locker",
            () -> new com.samtche.lastonthemoon.block.EmergencyLockerBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_ORANGE)
                    .strength(4.5F, 10.0F)
                    .requiresCorrectToolForDrops()
                    .noOcclusion()
                    .sound(SoundType.NETHERITE_BLOCK)),
            LunaDesolate.id("geo/emergency_locker.geo.json"),
            LunaDesolate.id("textures/block/emergency_locker.png"),
            LunaDesolate.id("textures/block/emergency_locker_glowmask.png"),
            LunaDesolate.id("animations/emergency_locker.animation.json"),
            0.55F
    );

    public static final DeferredBlock<Block> SCRAP_BLOCK = registerBlock(
            "scrap_block",
            () -> new com.samtche.lastonthemoon.block.ScrapBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL)
                    .strength(3.0F, 6.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.CHAIN))
    );

    public static final DeferredBlock<Block> LUNAR_GLASS = registerBlock(
            "lunar_glass",
            () -> new LunarGlassBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.NONE)
                    .strength(1.2F, 4.0F)
                    .noOcclusion()
                    .isViewBlocking((state, level, pos) -> false)
                    .sound(SoundType.GLASS))
    );

    // Lunar Hidden Forest Blocks
    public static final DeferredBlock<Block> LUNAR_LOG = registerBlock(
            "lunar_log",
            () -> new RotatedPillarBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.QUARTZ)
                    .strength(2.0F)
                    .sound(SoundType.WOOD))
    );

    public static final DeferredBlock<Block> LUNAR_LEAVES = registerBlock(
            "lunar_leaves",
            () -> new LeavesBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_CYAN)
                    .strength(0.2F)
                    .noOcclusion()
                    .lightLevel(state -> 7)
                    .isSuffocating((state, level, pos) -> false)
                    .isViewBlocking((state, level, pos) -> false)
                    .sound(SoundType.AZALEA_LEAVES))
    );

    public static final DeferredBlock<Block> LUNAR_MOSS = registerBlock(
            "lunar_moss",
            () -> new BioluminescentLunarMossBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_CYAN)
                    .strength(0.6F)
                    .lightLevel(state -> 7)
                    .sound(SoundType.MOSS))
    );

    public static final DeferredBlock<Block> OXYGEN_FERN = registerBlock(
            "oxygen_fern",
            () -> new com.samtche.lastonthemoon.block.OxygenFernBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_LIGHT_GREEN)
                    .noCollission()
                    .instabreak()
                    .sound(SoundType.GRASS)
                    .offsetType(BlockBehaviour.OffsetType.XZ)
                    .lightLevel(state -> 6)
                    .pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY))
    );

    public static final DeferredBlock<Block> SPORE_LANTERN_MUSHROOM = registerBlock(
            "spore_lantern_mushroom",
            () -> new com.samtche.lastonthemoon.block.SporeLanternMushroomBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_CYAN)
                    .noOcclusion()
                    .instabreak()
                    .sound(SoundType.SHROOMLIGHT)
                    .lightLevel(state -> 14)
                    .pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY))
    );
    public static final DeferredBlock<Block> GLOWING_SELENITE_VINES = registerBlock(
            "glowing_selenite_vines",
            () -> new com.samtche.lastonthemoon.block.GlowingSeleniteVinesBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_CYAN)
                    .noCollission()
                    .randomTicks()
                    .instabreak()
                    .sound(SoundType.VINE)
                    .lightLevel(state -> 11)
                    .pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY))
    );
    public static final DeferredBlock<Block> GLOWING_SELENITE_VINES_PLANT = BLOCKS.register(
            "glowing_selenite_vines_plant",
            () -> new com.samtche.lastonthemoon.block.GlowingSeleniteVinesPlantBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_CYAN)
                    .noCollission()
                    .instabreak()
                    .sound(SoundType.VINE)
                    .lightLevel(state -> 11)
                    .pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY))
    );
    public static final DeferredBlock<Block> THERMAL_BERRY_BUSH = registerBlock(
            "thermal_berry_bush",
            () -> new com.samtche.lastonthemoon.block.ThermalBerryBushBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.PLANT)
                    .noCollission()
                    .noOcclusion()
                    .instabreak()
                    .sound(SoundType.SWEET_BERRY_BUSH)
                    .lightLevel(state -> 10)
                    .pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY))
    );
    public static final DeferredBlock<Block> ICICLE = BLOCKS.register(
            "icicle",
            () -> new com.samtche.lastonthemoon.block.IcicleBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.ICE)
                    .strength(0.6F)
                    .noOcclusion()
                    .sound(SoundType.GLASS)
                    .lightLevel(state -> 4)
                    .pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY))
    );
    public static final DeferredBlock<Block> SELENITE_SOIL = registerBlock(
            "selenite_soil",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.DIRT)
                    .strength(0.7F)
                    .lightLevel(state -> 4)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.ROOTED_DIRT))
    );
    public static final DeferredBlock<Block> GEOTHERMAL_VENT = registerBlock(
            "geothermal_vent",
            () -> new GeothermalVentBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_BLACK)
                    .strength(2.5F, 6.0F)
                    .lightLevel(state -> 12)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.BASALT))
    );

    // Machines & Power Generators (Hard Sci-Fi Chain)
    private static BlockBehaviour.Properties machineProps(int light) {
        int poweredLight = Math.max(light, 9);
        return BlockBehaviour.Properties.of()
                .mapColor(MapColor.METAL)
                .strength(3.5F, 8.0F)
                .requiresCorrectToolForDrops()
                .lightLevel(state -> state.hasProperty(com.samtche.lastonthemoon.block.SimpleMachineBlock.POWERED)
                        && state.getValue(com.samtche.lastonthemoon.block.SimpleMachineBlock.POWERED) ? poweredLight : 0)
                .sound(SoundType.METAL);
    }

    public static final DeferredBlock<Block> OXYGEN_SEALER = registerAnimatedBlock(
            "oxygen_sealer",
            () -> new OxygenSealerBlock(machineProps(6).noOcclusion()),
            LunaDesolate.id("geo/block/oxygen_sealer.geo.json"),
            LunaDesolate.id("textures/block/oxygen_sealer.png"),
            LunaDesolate.id("textures/block/oxygen_sealer_glowmask.png"),
            LunaDesolate.id("animations/block/oxygen_sealer.animation.json"),
            1.0F
    );
    public static final DeferredBlock<Block> ALLOY_SMELTER = registerAnimatedBlock(
            "alloy_smelter",
            () -> new AlloySmelterBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL)
                    .strength(3.5F, 8.0F)
                    .requiresCorrectToolForDrops()
                    .noOcclusion()
                    .lightLevel(state -> state.hasProperty(AlloySmelterBlock.LIT) && state.getValue(AlloySmelterBlock.LIT)
                            ? 12
                            : (state.hasProperty(SimpleMachineBlock.POWERED)
                                    && state.getValue(SimpleMachineBlock.POWERED) ? 5 : 0))
                    .sound(SoundType.METAL)),
            LunaDesolate.id("geo/block/alloy_smelter.geo.json"),
            LunaDesolate.id("textures/block/alloy_smelter.png"),
            LunaDesolate.id("textures/block/alloy_smelter_glowmask.png"),
            LunaDesolate.id("animations/block/alloy_smelter.animation.json"),
            1.0F
    );
    public static final DeferredBlock<Block> ELECTROLYZER = registerAnimatedBlock(
            "electrolyzer",
            () -> new com.samtche.lastonthemoon.block.ElectrolyzerBlock(machineProps(4).noOcclusion()),
            LunaDesolate.id("geo/block/electrolyzer.geo.json"),
            LunaDesolate.id("textures/block/electrolyzer.png"),
            LunaDesolate.id("textures/block/electrolyzer_glowmask.png"),
            LunaDesolate.id("animations/block/electrolyzer.animation.json"),
            1.0F
    );
    public static final DeferredBlock<Block> ELECTROSTATIC_SEPARATOR = registerAnimatedBlock(
            "electrostatic_separator",
            () -> new com.samtche.lastonthemoon.block.ElectrostaticSeparatorBlock(machineProps(4).noOcclusion()),
            LunaDesolate.id("geo/block/electrostatic_separator.geo.json"),
            LunaDesolate.id("textures/block/electrostatic_separator.png"),
            LunaDesolate.id("textures/block/electrostatic_separator_glowmask.png"),
            LunaDesolate.id("animations/block/electrostatic_separator.animation.json"),
            1.0F
    );
    public static final DeferredBlock<Block> HYDROPONIC_PLANTER = registerBlock(
            "hydroponic_planter",
            () -> new SimpleMachineBlock(machineProps(10), HydroponicPlanterBlockEntity::new)
    );
    public static final DeferredBlock<Block> COSMIC_COLLECTOR = registerAnimatedBlock(
            "cosmic_collector",
            () -> new com.samtche.lastonthemoon.block.CosmicCollectorBlock(machineProps(3).noOcclusion()),
            LunaDesolate.id("geo/block/cosmic_collector.geo.json"),
            LunaDesolate.id("textures/block/cosmic_collector.png"),
            LunaDesolate.id("textures/block/cosmic_collector_glowmask.png"),
            LunaDesolate.id("animations/block/cosmic_collector.animation.json"),
            1.0F
    );
    public static final DeferredBlock<Block> HYDROGEN_GENERATOR = registerAnimatedBlock(
            "hydrogen_generator",
            () -> new HydrogenGeneratorBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL)
                    .strength(3.5F, 8.0F)
                    .requiresCorrectToolForDrops()
                    .noOcclusion()
                    .lightLevel(state -> state.hasProperty(HydrogenGeneratorBlock.LIT) && state.getValue(HydrogenGeneratorBlock.LIT)
                            ? 10
                            : (state.hasProperty(SimpleMachineBlock.POWERED)
                                    && state.getValue(SimpleMachineBlock.POWERED) ? 5 : 0))
                    .sound(SoundType.METAL)),
            LunaDesolate.id("geo/block/hydrogen_generator.geo.json"),
            LunaDesolate.id("textures/block/hydrogen_generator.png"),
            LunaDesolate.id("textures/block/hydrogen_generator_glowmask.png"),
            LunaDesolate.id("animations/block/hydrogen_generator.animation.json"),
            1.0F
    );
    public static final DeferredBlock<Block> CRIMSON_RTG_GENERATOR = registerAnimatedBlock(
            "crimson_rtg_generator",
            () -> new CrimsonRtgBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL)
                    .strength(3.5F, 8.0F)
                    .requiresCorrectToolForDrops()
                    .noOcclusion()
                    .lightLevel(state -> state.hasProperty(CrimsonRtgBlock.LIT) && state.getValue(CrimsonRtgBlock.LIT)
                            ? 12
                            : (state.hasProperty(SimpleMachineBlock.POWERED)
                                    && state.getValue(SimpleMachineBlock.POWERED) ? 5 : 0))
                    .sound(SoundType.METAL)),
            LunaDesolate.id("geo/block/crimson_rtg.geo.json"),
            LunaDesolate.id("textures/block/crimson_rtg.png"),
            LunaDesolate.id("textures/block/crimson_rtg_glowmask.png"),
            LunaDesolate.id("animations/block/crimson_rtg.animation.json"),
            1.0F
    );

    // Crimson Corruption Biome Expansion (12 new blocks + corrupted_lunar_basalt = 13)
    public static final DeferredBlock<Block> CORRUPTED_REGOLITH = registerBlock(
            "corrupted_regolith",
            () -> new CorruptedRegolithBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_RED)
                    .strength(0.6F)
                    .randomTicks()
                    .requiresCorrectToolForDrops()
                    .lightLevel(state -> 3)
                    .sound(SoundType.NYLIUM))
    );
    public static final DeferredBlock<Block> CRIMSON_BIOMASS_BLOCK = registerBlock(
            "crimson_biomass_block",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.CRIMSON_NYLIUM)
                    .strength(1.0F)
                    .lightLevel(state -> 3)
                    .sound(SoundType.NETHER_WART))
    );
    public static final DeferredBlock<Block> INFESTED_ANORTHOSITE = registerBlock(
            "infested_anorthosite",
            () -> new CorruptedAnorthositeBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.QUARTZ)
                    .strength(2.4F, 7.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.STONE))
    );
    public static final DeferredBlock<Block> SPORE_TENDRIL = registerBlock(
            "spore_tendril",
            () -> new CrimsonPlantBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_RED)
                    .noCollission()
                    .instabreak()
                    .noOcclusion()
                    .sound(SoundType.NETHER_SPROUTS), false, false)
    );
    public static final DeferredBlock<Block> CRIMSON_SPORE_POD = registerBlock(
            "crimson_spore_pod",
            () -> new CrimsonPlantBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_ORANGE)
                    .noCollission()
                    .instabreak()
                    .noOcclusion()
                    .lightLevel(state -> 11)
                    .sound(SoundType.NETHER_SPROUTS), true, false)
    );
    public static final DeferredBlock<Block> PULSING_SPORE_CAP = registerBlock(
            "pulsing_spore_cap",
            () -> new CrimsonPlantBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_RED)
                    .noCollission()
                    .instabreak()
                    .noOcclusion()
                    .lightLevel(state -> 9)
                    .sound(SoundType.FUNGUS), true, false)
    );
    public static final DeferredBlock<Block> CRIMSON_VEIN_MESH = registerBlock(
            "crimson_vein_mesh",
            () -> new CrimsonVeinMeshBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_RED)
                    .noCollission()
                    .strength(0.2F)
                    .noOcclusion()
                    .replaceable()
                    .ignitedByLava()
                    .pushReaction(PushReaction.DESTROY)
                    .lightLevel(state -> 3)
                    .sound(SoundType.SCULK_VEIN))
    );
    public static final DeferredBlock<Block> CRIMSON_CRYSTALLINE_SPIKES = registerBlock(
            "crimson_crystalline_spikes",
            () -> new CrimsonPlantBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_RED)
                    .noCollission()
                    .instabreak()
                    .noOcclusion()
                    .lightLevel(state -> 4)
                    .sound(SoundType.AMETHYST), false, true)
    );
    public static final DeferredBlock<Block> CRYSTALLINE_CRIMSON_CLUSTER = BLOCKS.register(
            "crystalline_crimson_cluster",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_RED)
                    .strength(2.0F, 4.0F)
                    .noOcclusion()
                    .lightLevel(state -> 10)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.AMETHYST))
    );
    public static final DeferredBlock<Block> CORRUPTED_HIVE_PILLAR = registerBlock(
            "corrupted_hive_pillar",
            () -> new RotatedPillarBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.CRIMSON_STEM)
                    .strength(1.8F, 4.0F)
                    .noOcclusion()
                    .lightLevel(state -> 5)
                    .sound(SoundType.NETHER_WART))
    );
    public static final DeferredBlock<Block> SPORE_GEYSER = registerBlock(
            "spore_geyser",
            () -> new SporeGeyserBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_RED)
                    .strength(1.6F, 4.0F)
                    .noOcclusion()
                    .lightLevel(state -> 5)
                    .sound(SoundType.NETHER_WART))
    );

    public static final DeferredBlock<Block> CRIMSON_RESONANCE_PORTAL = BLOCKS.register(
            "crimson_resonance_portal",
            () -> new com.samtche.lastonthemoon.block.CrimsonResonancePortalBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_RED)
                    .noCollission()
                    .strength(-1.0F, 3600000.0F)
                    .noOcclusion()
                    .lightLevel(state -> 11)
                    .sound(SoundType.GLASS))
    );

    public static final DeferredBlock<Block> CORRUPTED_ARENA_GATE = BLOCKS.register(
            "corrupted_arena_gate",
            () -> new com.samtche.lastonthemoon.block.CorruptedArenaGateBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.CRIMSON_NYLIUM)
                    .strength(-1.0F, 3600000.0F)
                    .lightLevel(state -> 7)
                    .sound(SoundType.AMETHYST))
    );

    static {
        // B-51: removed upstream in f557971 without an alias. Old saves read it as scrap_block.
        // The block item of the same name is aliased in ModItems.
        BLOCKS.addAlias(LunaDesolate.id("ancient_scrap_block"), SCRAP_BLOCK.getId());
        // B-61: the fossilized rib was removed upstream in 05ef2ae. Ribs already generated in the corrupted
        // wastes become bone blocks: same pillar axis, same sound, no corruption effect, instead of holes.
        BLOCKS.addAlias(LunaDesolate.id("corrupted_fossilized_rib"), ResourceLocation.withDefaultNamespace("bone_block"));
    }

    private ModBlocks() {
    }

    private static <T extends Block> DeferredBlock<T> registerBlock(String name, Supplier<T> blockSupplier) {
        DeferredBlock<T> block = BLOCKS.register(name, blockSupplier);
        ModItems.ITEMS.registerSimpleBlockItem(name, block);
        return block;
    }

    private static <T extends Block> DeferredBlock<T> registerAnimatedBlock(
            String name, Supplier<T> blockSupplier,
            ResourceLocation geo, ResourceLocation tex, ResourceLocation glow, ResourceLocation anim, float guiScale) {
        DeferredBlock<T> block = BLOCKS.register(name, blockSupplier);
        ModItems.ITEMS.register(name, () -> new com.samtche.lastonthemoon.item.AnimatedBlockItem(
                block.get(), new net.minecraft.world.item.Item.Properties(),
                geo, tex, glow, anim, guiScale));
        return block;
    }

    public static void register(IEventBus modEventBus) {
        BLOCKS.register(modEventBus);
    }
}
