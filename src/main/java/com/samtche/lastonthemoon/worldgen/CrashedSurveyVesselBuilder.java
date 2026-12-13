package com.samtche.lastonthemoon.worldgen;

import com.samtche.lastonthemoon.LunaDesolate;
import com.samtche.lastonthemoon.item.DroneBatteryItem;
import com.samtche.lastonthemoon.item.OxygenTankItem;
import com.samtche.lastonthemoon.registry.ModBlocks;
import com.samtche.lastonthemoon.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.DaylightDetectorBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.neoforged.fml.loading.FMLPaths;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/**
 * Procedural 38x19x11 builder for the unique S.V. Brasílis Crashed Survey Vessel at world spawn:
 * - Impact crater & scorched basalt/scrap bed
 * - Sloped tinted-glass cockpit with interior pilot seat & console
 * - White concrete / quartz hull with yellow hazard stripes, copper coolant pipes, and solar panels
 * - Port-side hull breach exposing glowing damaged reactor core + Starboard boarding ramp
 * - 4 stepped rear plasma thrusters + smoking top exhaust vents + fallen satellite dish
 * - Starter survival supply chest inside the cabin
 */
public final class CrashedSurveyVesselBuilder {
    private CrashedSurveyVesselBuilder() {
    }

    public static BlockPos buildAt(ServerLevel level, BlockPos origin) {
        RandomSource rand = RandomSource.create(level.getSeed() ^ 0x5642524153494C49L);

        if (tryPlaceCustomNbt(level, origin, rand)) {
            return origin.offset(0, 1, 0);
        }

        sculptImpactCrater(level, origin, rand);
        buildHullAndInterior(level, origin);
        buildCockpit(level, origin);
        buildRearThrusters(level, origin);
        buildExteriorDetails(level, origin);
        buildFallenSatelliteDish(level, origin);
        populateSupplyChest(level, origin.offset(-4, 1, 2));

        // Auto-save editable schematic to config/lastonthemoon/crashed_vessel.nbt
        Path configNbt = FMLPaths.CONFIGDIR.get().resolve(LunaDesolate.MODID).resolve("crashed_vessel.nbt");
        if (!Files.exists(configNbt)) {
            exportStructureToNbt(level, origin, configNbt);
        }

        // Spawn right on the boarding ramp facing the ship
        return origin.offset(-2, 1, 10);
    }

    public static boolean exportStructureToNbt(ServerLevel level, BlockPos origin, Path targetFile) {
        try {
            Files.createDirectories(targetFile.getParent());
            BlockPos minCorner = origin.offset(-23, -4, -13);
            Vec3i size = new Vec3i(46, 19, 27);
            StructureTemplate template = new StructureTemplate();
            template.fillFromWorld(level, minCorner, size, true, Blocks.STRUCTURE_VOID);
            CompoundTag tag = template.save(new CompoundTag());
            NbtIo.writeCompressed(tag, targetFile);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public static boolean tryPlaceCustomNbt(ServerLevel level, BlockPos origin, RandomSource rand) {
        try {
            StructureTemplate template = null;
            Path configNbt = FMLPaths.CONFIGDIR.get().resolve(LunaDesolate.MODID).resolve("crashed_vessel.nbt");
            if (Files.exists(configNbt)) {
                CompoundTag tag = NbtIo.readCompressed(configNbt, NbtAccounter.unlimitedHeap());
                template = new StructureTemplate();
                template.load(level.holderLookup(Registries.BLOCK), tag);
            } else {
                template = level.getStructureManager()
                        .get(ResourceLocation.fromNamespaceAndPath(LunaDesolate.MODID, "crashed_vessel"))
                        .orElse(null);
            }
            if (template == null) {
                return false;
            }
            Vec3i size = template.getSize();
            BlockPos placePos = origin.offset(-size.getX() / 2, -1, -size.getZ() / 2);
            StructurePlaceSettings settings = new StructurePlaceSettings().setIgnoreEntities(false);
            boolean placed = template.placeInWorld(level, placePos, placePos, settings, rand, 2);
            if (placed) {
                for (StructureTemplate.StructureBlockInfo info : template.filterBlocks(placePos, settings, Blocks.CHEST)) {
                    if (level.getBlockEntity(info.pos()) instanceof ChestBlockEntity chest) {
                        addMissingStarterTools(chest);
                    }
                }
            }
            return placed;
        } catch (Exception e) {
            return false;
        }
    }

    private static void sculptImpactCrater(ServerLevel level, BlockPos origin, RandomSource rand) {
        for (int dx = -23; dx <= 22; dx++) {
            for (int dz = -13; dz <= 13; dz++) {
                double nx = dx / 22.0;
                double nz = dz / 12.5;
                double dist = Math.sqrt(nx * nx + nz * nz);
                if (dist > 1.15) {
                    continue;
                }

                // Clear air above the crater & ship volume
                for (int dy = 0; dy <= 14; dy++) {
                    set(level, origin.offset(dx, dy, dz), Blocks.AIR.defaultBlockState());
                }

                // Crater depression inside, slight rim outside
                int floorY = dist < 0.78 ? -1 : (dist < 0.98 ? 0 : 1);
                for (int dy = -4; dy <= floorY; dy++) {
                    BlockState ground;
                    if (dy == floorY && dist < 0.85 && rand.nextFloat() < 0.28F) {
                        float r = rand.nextFloat();
                        ground = r < 0.50F
                                ? ModBlocks.SCRAP_BLOCK.get().defaultBlockState()
                                : Blocks.POLISHED_DEEPSLATE.defaultBlockState();
                    } else if (dy <= -2 || rand.nextFloat() < 0.45F) {
                        ground = ModBlocks.LUNAR_BASALT.get().defaultBlockState();
                    } else {
                        ground = ModBlocks.LUNAR_REGOLITH.get().defaultBlockState();
                    }
                    set(level, origin.offset(dx, dy, dz), ground);
                }
            }
        }
    }

    private static void buildHullAndInterior(ServerLevel level, BlockPos origin) {
        BlockState hullWhite = ModBlocks.HULL_PLATING_WHITE.get().defaultBlockState();
        BlockState hullGray = ModBlocks.REINFORCED_HULL_CLADDING.get().defaultBlockState();
        BlockState hullDark = ModBlocks.HULL_PLATING_DARK.get().defaultBlockState();
        BlockState hazard = ModBlocks.HAZARD_STRIPE_BLOCK.get().defaultBlockState();
        BlockState grating = ModBlocks.INDUSTRIAL_GRATING.get().defaultBlockState();
        BlockState pillarY = ModBlocks.BULKHEAD_RIBBED_PILLAR.get().defaultBlockState()
                .setValue(RotatedPillarBlock.AXIS, Direction.Axis.Y);
        BlockState lightPanel = ModBlocks.LUNAR_LIGHT_PANEL.get().defaultBlockState();
        BlockState lunarGlass = ModBlocks.LUNAR_GLASS.get().defaultBlockState();
        BlockState iron = ModBlocks.TITANIUM_BLOCK.get().defaultBlockState();

        // Main fuselage: X = -9..+7 (17 blocks), widening at rear X = +1..+7
        for (int x = -9; x <= 7; x++) {
            int halfW = (x >= 1) ? 8 : 5;
            int roofH = (x >= 1) ? 7 : 6;
            boolean isHazardBand = (x == -5 || x == -4);

            for (int z = -halfW; z <= halfW; z++) {
                int absZ = Math.abs(z);

                // Floor (Y = 0) with industrial grating walkway along center
                if (absZ <= halfW - 1) {
                    BlockState floor = (absZ <= 1) ? grating : ((absZ == 2) ? hullGray : hullDark);
                    set(level, origin.offset(x, 0, z), floor);
                }

                // Side walls & chamfered fuselage profile using Framed Slopes on upper shoulders
                for (int y = 1; y <= roofH; y++) {
                    boolean isOuterWall = (absZ == halfW && y >= 2 && y <= roofH - 2)
                            || (absZ == halfW - 1 && (y == 1 || y == roofH - 1))
                            || (y == roofH && absZ <= halfW - 2);

                    if (isOuterWall) {
                        BlockState block = isHazardBand ? hazard : hullWhite;
                        if (y == 1 || (absZ == halfW && y == 2)) {
                            block = hullDark;
                        } else if (y == roofH - 1 && absZ == halfW - 1) {
                            Direction slopeDir = z < 0 ? Direction.SOUTH : Direction.NORTH;
                            setFramed(level, origin.offset(x, y, z), "framed_slope", slopeDir, "bottom",
                                    isHazardBand ? hazard : hullWhite, hullWhite);
                            continue;
                        } else if (y == roofH && absZ == halfW - 2) {
                            setFramed(level, origin.offset(x, y, z), "framed_slab", Direction.NORTH, "bottom",
                                    hullGray, hullGray);
                            continue;
                        }
                        set(level, origin.offset(x, y, z), block);
                    } else if (absZ < halfW && y < roofH) {
                        set(level, origin.offset(x, y, z), Blocks.AIR.defaultBlockState());
                    }
                }
            }
        }

        // Landing skids under fuselage
        for (int x : new int[]{-6, 3}) {
            for (int z : new int[]{-3, 3}) {
                set(level, origin.offset(x, -1, z), iron);
            }
        }

        // Interior bulkheads, ribbed pillars, fabrication bench & LED ceiling lighting
        for (int z = -3; z <= 3; z++) {
            if (Math.abs(z) >= 2) {
                for (int y = 1; y <= 4; y++) {
                    set(level, origin.offset(0, y, z), (Math.abs(z) == 2) ? pillarY : hullGray);
                }
            }
        }
        set(level, origin.offset(-3, 5, 0), lightPanel);
        set(level, origin.offset(3, 6, 0), lightPanel);
        set(level, origin.offset(-4, 1, -2), ModBlocks.FABRICATION_BENCH.get().defaultBlockState());

        // Starboard Boarding Airlock & Framed Stairs (Z = +5..+8, X = -3..-1)
        for (int x = -3; x <= -1; x++) {
            for (int y = 1; y <= 3; y++) {
                boolean isDoorway = (x == -2 && (y == 1 || y == 2));
                BlockState frameBlock = isDoorway
                        ? Blocks.AIR.defaultBlockState()
                        : ((y == 2) ? lunarGlass : ((y == 3) ? hazard : hullGray));
                set(level, origin.offset(x, y, 5), frameBlock);
                if (isDoorway) {
                    set(level, origin.offset(x, y, 4), Blocks.AIR.defaultBlockState());
                }
            }
            setFramed(level, origin.offset(x, 0, 6), "framed_slab", Direction.NORTH, "top",
                    hullGray, hullGray);
            setFramed(level, origin.offset(x, 0, 7), "framed_stairs", Direction.NORTH, "bottom",
                    hullGray, Blocks.QUARTZ_STAIRS.defaultBlockState().setValue(StairBlock.FACING, Direction.NORTH));
            setFramed(level, origin.offset(x, -1, 8), "framed_stairs", Direction.NORTH, "bottom",
                    hullDark, Blocks.QUARTZ_STAIRS.defaultBlockState().setValue(StairBlock.FACING, Direction.NORTH));
        }

        // Port-Side Contained Reactor Inspection Breach (sealed inner bulkhead + grating, no open hole)
        for (int x = -1; x <= 1; x++) {
            for (int y = 2; y <= 3; y++) {
                set(level, origin.offset(x, y, -3), hullGray);
                set(level, origin.offset(x, y, -5), grating);
            }
        }
        set(level, origin.offset(0, 2, -4), Blocks.REDSTONE_BLOCK.defaultBlockState());
        set(level, origin.offset(-1, 2, -4), Blocks.MAGMA_BLOCK.defaultBlockState());
        set(level, origin.offset(1, 2, -4), Blocks.COPPER_BLOCK.defaultBlockState());
        set(level, origin.offset(0, 3, -4), ModBlocks.SCRAP_BLOCK.get().defaultBlockState());
        set(level, origin.offset(-1, 3, -4), lunarGlass);
        set(level, origin.offset(1, 3, -4), lunarGlass);
    }

    private static void buildCockpit(ServerLevel level, BlockPos origin) {
        BlockState white = ModBlocks.HULL_PLATING_WHITE.get().defaultBlockState();
        BlockState gray = ModBlocks.REINFORCED_HULL_CLADDING.get().defaultBlockState();
        BlockState glass = ModBlocks.LUNAR_GLASS.get().defaultBlockState();

        // Tapered nose X = -19..-10
        for (int x = -19; x <= -10; x++) {
            int progress = x + 19; // 0 at tip, 9 at bulkhead
            int halfW = Math.min(4, 1 + progress / 2);
            int maxH = Math.min(5, 2 + progress / 2);

            for (int z = -halfW; z <= halfW; z++) {
                int absZ = Math.abs(z);
                set(level, origin.offset(x, 0, z), gray);

                for (int y = 1; y <= maxH; y++) {
                    boolean edge = (absZ == halfW || y == maxH);
                    if (edge) {
                        boolean isCanopy = (x >= -17 && x <= -11) && y >= 2 && absZ <= halfW;
                        if (isCanopy && (y >= 2 && (y == maxH || absZ == halfW))) {
                            set(level, origin.offset(x, y, z), glass);
                        } else if (y == maxH && x >= -14) {
                            setFramed(level, origin.offset(x, y, z), "framed_slope", Direction.EAST, "bottom",
                                    white, white);
                        } else {
                            set(level, origin.offset(x, y, z), white);
                        }
                    } else {
                        set(level, origin.offset(x, y, z), Blocks.AIR.defaultBlockState());
                    }
                }
            }
        }

        // Pilot seat & navigation console
        setFramed(level, origin.offset(-13, 1, 0), "framed_stairs", Direction.WEST, "bottom",
                ModBlocks.HULL_PLATING_DARK.get().defaultBlockState(),
                Blocks.QUARTZ_STAIRS.defaultBlockState().setValue(StairBlock.FACING, Direction.WEST));
        set(level, origin.offset(-15, 1, 0), Blocks.DAYLIGHT_DETECTOR.defaultBlockState());
        set(level, origin.offset(-15, 1, -1), Blocks.REDSTONE_LAMP.defaultBlockState());
        set(level, origin.offset(-15, 1, 1), Blocks.REDSTONE_LAMP.defaultBlockState());
    }

    private static void buildRearThrusters(ServerLevel level, BlockPos origin) {
        BlockState dark = Blocks.POLISHED_DEEPSLATE.defaultBlockState();
        BlockState iron = Blocks.IRON_BLOCK.defaultBlockState();
        BlockState hull = ModBlocks.REINFORCED_HULL_CLADDING.get().defaultBlockState();
        BlockState furnace = Blocks.BLAST_FURNACE.defaultBlockState()
                .setValue(HorizontalDirectionalBlock.FACING, Direction.EAST);

        // Rear engine block X = +8..+13
        for (int x = 8; x <= 13; x++) {
            int halfW = (x <= 10) ? 9 : 8;
            for (int z = -halfW; z <= halfW; z++) {
                int absZ = Math.abs(z);
                for (int y = 0; y <= 7; y++) {
                    if (y == 7 && absZ > 6) {
                        continue;
                    }
                    BlockState mat = (absZ >= halfW - 1 || y == 0 || y == 7) ? dark : hull;
                    if (x == 9 && y == 7 && absZ <= 5) {
                        mat = iron;
                    }
                    set(level, origin.offset(x, y, z), mat);
                }
            }
        }

        // 4 Stepped Thruster Nozzles at X = +14..+18 (2 upper, 2 lower, port & starboard)
        int[][] thrusterCenters = {
                {2, -5}, {2, 5},
                {5, -5}, {5, 5}
        };
        for (int[] tc : thrusterCenters) {
            int cy = tc[0];
            int cz = tc[1];
            for (int dy = -1; dy <= 1; dy++) {
                for (int dz = -1; dz <= 1; dz++) {
                    boolean corner = Math.abs(dy) == 1 && Math.abs(dz) == 1;
                    set(level, origin.offset(14, cy + dy, cz + dz), corner ? dark : iron);
                    set(level, origin.offset(15, cy + dy, cz + dz), dark);
                    if (!corner) {
                        set(level, origin.offset(16, cy + dy, cz + dz),
                                (dy == 0 && dz == 0) ? furnace : dark);
                        if (dy != 0 || dz != 0) {
                            set(level, origin.offset(17, cy + dy, cz + dz), dark);
                            set(level, origin.offset(18, cy + dy, cz + dz), Blocks.POLISHED_DEEPSLATE_SLAB.defaultBlockState());
                        } else {
                            set(level, origin.offset(17, cy, cz), Blocks.AIR.defaultBlockState());
                        }
                    }
                }
            }
        }
    }

    private static void buildExteriorDetails(ServerLevel level, BlockPos origin) {
        // Dorsal solar panels (Daylight Sensors)
        for (int x = -2; x <= 0; x++) {
            for (int z = -2; z <= 2; z++) {
                set(level, origin.offset(x, 7, z),
                        Blocks.DAYLIGHT_DETECTOR.defaultBlockState().setValue(DaylightDetectorBlock.INVERTED, true));
            }
        }
        // Wing solar pods on rear hull
        for (int z : new int[]{-5, -4, 4, 5}) {
            for (int x = 3; x <= 5; x++) {
                set(level, origin.offset(x, 8, z),
                        Blocks.DAYLIGHT_DETECTOR.defaultBlockState().setValue(DaylightDetectorBlock.INVERTED, true));
            }
        }

        // Copper coolant pipes along top spine
        for (int x = 1; x <= 8; x++) {
            set(level, origin.offset(x, 7, -1), Blocks.COPPER_BLOCK.defaultBlockState());
            set(level, origin.offset(x, 7, 1), Blocks.COPPER_BLOCK.defaultBlockState());
        }

        // Angled solar wings on top-mid section (Iron Blocks + Quartz Slabs)
        for (int z : new int[]{-3, 3}) {
            set(level, origin.offset(1, 7, z), Blocks.IRON_BARS.defaultBlockState());
            set(level, origin.offset(1, 8, z), Blocks.IRON_BLOCK.defaultBlockState());
            set(level, origin.offset(2, 8, z), Blocks.QUARTZ_SLAB.defaultBlockState().setValue(SlabBlock.TYPE, SlabType.TOP));
        }

        // Smoking damaged engine vents on rear roof (X = +10..+11)
        for (int z : new int[]{-2, 2}) {
            set(level, origin.offset(10, 8, z), Blocks.MAGMA_BLOCK.defaultBlockState());
            set(level, origin.offset(10, 9, z),
                    Blocks.CAMPFIRE.defaultBlockState().setValue(CampfireBlock.LIT, true));
        }
    }

    private static void buildFallenSatelliteDish(ServerLevel level, BlockPos origin) {
        BlockPos dishBase = origin.offset(-16, 1, 9);
        set(level, dishBase, Blocks.IRON_BLOCK.defaultBlockState());
        set(level, dishBase.above(), Blocks.IRON_BARS.defaultBlockState());
        set(level, dishBase.above(2), Blocks.QUARTZ_SLAB.defaultBlockState());
        set(level, dishBase.above(2).east(), Blocks.QUARTZ_STAIRS.defaultBlockState()
                .setValue(StairBlock.FACING, Direction.WEST).setValue(StairBlock.HALF, Half.TOP));
        set(level, dishBase.above(2).west(), Blocks.QUARTZ_STAIRS.defaultBlockState()
                .setValue(StairBlock.FACING, Direction.EAST).setValue(StairBlock.HALF, Half.TOP));
        set(level, dishBase.above(3), Blocks.LIGHTNING_ROD.defaultBlockState());
    }

    /**
     * What the supply chest of the vessel holds, in slot order. The stone pickaxe was added for B-58
     * (decision D21): the Moon has no vanilla wood or stone, and basalt and ores need a pickaxe.
     */
    public static List<ItemStack> starterKit() {
        ItemStack tank = new ItemStack(ModItems.OXYGEN_TANK_BASIC.get());
        if (tank.getItem() instanceof OxygenTankItem tankItem) {
            tankItem.setOxygen(tank, tankItem.getMaxOxygen());
        }
        ItemStack battery = new ItemStack(ModItems.DRONE_BATTERY.get());
        if (battery.getItem() instanceof DroneBatteryItem batItem) {
            batItem.setEnergy(battery, batItem.getMaxEnergy());
        }
        return List.of(
                new ItemStack(ModItems.BASIC_EVA_HELMET.get()),
                new ItemStack(ModItems.BASIC_EVA_CHESTPLATE.get()),
                new ItemStack(ModItems.BASIC_EVA_LEGGINGS.get()),
                new ItemStack(ModItems.BASIC_EVA_BOOTS.get()),
                tank,
                battery,
                new ItemStack(Items.COOKED_BEEF, 12),
                new ItemStack(Items.TORCH, 16),
                new ItemStack(Items.STONE_PICKAXE));
    }

    private static void populateSupplyChest(ServerLevel level, BlockPos pos) {
        set(level, pos, Blocks.CHEST.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, Direction.NORTH));
        if (level.getBlockEntity(pos) instanceof ChestBlockEntity chest) {
            List<ItemStack> kit = starterKit();
            for (int slot = 0; slot < kit.size(); slot++) {
                chest.setItem(slot, kit.get(slot));
            }
        }
    }

    /**
     * Vessels placed from a template exported by an older version carry an older supply chest: give it the
     * starter pickaxe if it has none (B-58).
     */
    private static void addMissingStarterTools(ChestBlockEntity chest) {
        for (int slot = 0; slot < chest.getContainerSize(); slot++) {
            if (chest.getItem(slot).is(ItemTags.PICKAXES)) {
                return;
            }
        }
        for (int slot = 0; slot < chest.getContainerSize(); slot++) {
            if (chest.getItem(slot).isEmpty()) {
                chest.setItem(slot, new ItemStack(Items.STONE_PICKAXE));
                return;
            }
        }
    }

    private static void set(ServerLevel level, BlockPos pos, BlockState state) {
        level.setBlock(pos, state, 2);
    }

    private static void setFramed(ServerLevel level, BlockPos pos, String framedName,
                                  Direction facing, String halfOrType,
                                  BlockState camoState, BlockState fallback) {
        Block framedBlock = BuiltInRegistries.BLOCK
                .getOptional(ResourceLocation.fromNamespaceAndPath("framedblocks", framedName))
                .orElse(null);
        if (framedBlock == null) {
            set(level, pos, fallback);
            return;
        }
        BlockState state = framedBlock.defaultBlockState();
        if (state.hasProperty(BlockStateProperties.HORIZONTAL_FACING)) {
            state = state.setValue(BlockStateProperties.HORIZONTAL_FACING, facing);
        }
        for (Property<?> prop : state.getProperties()) {
            if (prop.getName().equals("type") || prop.getName().equals("half")) {
                state = setPropertyByName(state, prop, halfOrType);
            }
        }
        set(level, pos, state);
        applyFramedCamo(level, pos, camoState);
    }

    private static <T extends Comparable<T>> BlockState setPropertyByName(BlockState state, Property<T> prop, String val) {
        return prop.getValue(val).map(v -> state.setValue(prop, v)).orElse(state);
    }

    private static void applyFramedCamo(ServerLevel level, BlockPos pos, BlockState camoState) {
        try {
            BlockEntity be = level.getBlockEntity(pos);
            if (be == null) return;
            Class<?> fbContent = Class.forName("xfacthd.framedblocks.common.FBContent");
            Object holder = fbContent.getField("FACTORY_BLOCK").get(null);
            Object factory = holder.getClass().getMethod("get").invoke(holder);
            Class<?> containerCls = Class.forName("xfacthd.framedblocks.api.camo.block.SimpleBlockCamoContainer");
            Class<?> factoryCls = Class.forName("xfacthd.framedblocks.api.camo.block.SimpleBlockCamoContainerFactory");
            Object container = containerCls.getConstructor(BlockState.class, factoryCls).newInstance(camoState, factory);
            Class<?> camoBase = Class.forName("xfacthd.framedblocks.api.camo.CamoContainer");
            be.getClass().getMethod("setCamo", camoBase, boolean.class).invoke(be, container, false);
        } catch (Throwable ignored) {
            // Fallback gracefully if FramedBlocks API changes or is absent
        }
    }
}
