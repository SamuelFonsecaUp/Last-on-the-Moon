package com.samtche.lastonthemoon.client.model;

import com.samtche.lastonthemoon.LunaDesolate;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.model.BakedModelWrapper;
import net.neoforged.neoforge.client.model.data.ModelData;
import net.neoforged.neoforge.client.model.data.ModelProperty;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Arrays;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Dynamic baked model for {@code hull_plating_white} that resolves 47-tile 2D connected textures
 * per face directly in the chunk mesher without requiring external CTM mods.
 */
public class HullPlatingBakedModel extends BakedModelWrapper<BakedModel> {
    public static final ModelProperty<Long> FACE_CTM_INDICES = new ModelProperty<>();

    private static final int CTM_TILE_COUNT = 47;
    private static final int[] MASK_TO_INDEX = new int[256];

    static {
        int idx = 0;
        for (int n = 0; n <= 1; n++) {
            for (int e = 0; e <= 1; e++) {
                for (int s = 0; s <= 1; s++) {
                    for (int w = 0; w <= 1; w++) {
                        int maxNe = (n == 1 && e == 1) ? 1 : 0;
                        int maxSe = (s == 1 && e == 1) ? 1 : 0;
                        int maxSw = (s == 1 && w == 1) ? 1 : 0;
                        int maxNw = (n == 1 && w == 1) ? 1 : 0;
                        for (int ne = 0; ne <= maxNe; ne++) {
                            for (int se = 0; se <= maxSe; se++) {
                                for (int sw = 0; sw <= maxSw; sw++) {
                                    for (int nw = 0; nw <= maxNw; nw++) {
                                        int mask = (n) | (ne << 1) | (e << 2) | (se << 3)
                                                | (s << 4) | (sw << 5) | (w << 6) | (nw << 7);
                                        MASK_TO_INDEX[mask] = idx++;
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    private final Block targetBlock;
    private final String textureFolder;
    private volatile Map<Direction, List<BakedQuad>[]> quadCache;

    public HullPlatingBakedModel(BakedModel originalModel, Block targetBlock, String textureFolder) {
        super(originalModel);
        this.targetBlock = targetBlock;
        this.textureFolder = textureFolder;
    }

    @Override
    public @NotNull ModelData getModelData(@NotNull BlockAndTintGetter level, @NotNull BlockPos pos,
                                           @NotNull BlockState state, @NotNull ModelData modelData) {
        long packed = 0L;
        for (Direction side : Direction.values()) {
            long idx = computeCtmIndex(level, pos, side, state) & 0x3FL;
            packed |= (idx << (side.ordinal() * 6));
        }
        return modelData.derive().with(FACE_CTM_INDICES, packed).build();
    }

    @Override
    public @NotNull List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction side,
                                             @NotNull RandomSource rand, @NotNull ModelData extraData,
                                             @Nullable RenderType renderType) {
        if (side == null) {
            return Collections.emptyList();
        }
        Long packed = extraData.get(FACE_CTM_INDICES);
        if (packed == null) {
            return super.getQuads(state, side, rand, extraData, renderType);
        }
        Map<Direction, List<BakedQuad>[]> cache = getOrBuildCache(state, rand, extraData, renderType);
        List<BakedQuad>[] byIndex = cache.get(side);
        if (byIndex == null) {
            return super.getQuads(state, side, rand, extraData, renderType);
        }
        int ctmIdx = (int) ((packed >>> (side.ordinal() * 6)) & 0x3FL);
        if (ctmIdx < 0 || ctmIdx >= CTM_TILE_COUNT) {
            ctmIdx = 0;
        }
        return byIndex[ctmIdx];
    }

    @SuppressWarnings("unchecked")
    private Map<Direction, List<BakedQuad>[]> getOrBuildCache(@Nullable BlockState state, RandomSource rand,
                                                              ModelData extraData, @Nullable RenderType renderType) {
        Map<Direction, List<BakedQuad>[]> existing = this.quadCache;
        if (existing != null) {
            return existing;
        }
        synchronized (this) {
            if (this.quadCache != null) {
                return this.quadCache;
            }
            var atlas = Minecraft.getInstance().getTextureAtlas(TextureAtlas.LOCATION_BLOCKS);
            TextureAtlasSprite[] ctmSprites = new TextureAtlasSprite[CTM_TILE_COUNT];
            for (int i = 0; i < CTM_TILE_COUNT; i++) {
                ctmSprites[i] = atlas.apply(ResourceLocation.fromNamespaceAndPath(
                        LunaDesolate.MODID, "block/" + textureFolder + "/ctm_" + i));
            }

            Map<Direction, List<BakedQuad>[]> built = new EnumMap<>(Direction.class);
            for (Direction dir : Direction.values()) {
                List<BakedQuad> baseQuads = originalModel.getQuads(state, dir, rand, extraData, renderType);
                List<BakedQuad>[] variants = new List[CTM_TILE_COUNT];
                if (baseQuads.isEmpty()) {
                    Arrays.fill(variants, baseQuads);
                } else {
                    for (int i = 0; i < CTM_TILE_COUNT; i++) {
                        TextureAtlasSprite target = ctmSprites[i];
                        BakedQuad[] remapped = new BakedQuad[baseQuads.size()];
                        for (int q = 0; q < baseQuads.size(); q++) {
                            remapped[q] = remapQuad(baseQuads.get(q), target);
                        }
                        variants[i] = List.of(remapped);
                    }
                }
                built.put(dir, variants);
            }
            this.quadCache = built;
            return built;
        }
    }

    private static BakedQuad remapQuad(BakedQuad original, TextureAtlasSprite targetSprite) {
        TextureAtlasSprite origSprite = original.getSprite();
        float uSpan = origSprite.getU1() - origSprite.getU0();
        float vSpan = origSprite.getV1() - origSprite.getV0();
        if (uSpan == 0.0F || vSpan == 0.0F) {
            return original;
        }
        int[] vertices = Arrays.copyOf(original.getVertices(), original.getVertices().length);
        for (int i = 0; i < 4; i++) {
            int offset = i * 8;
            float u = Float.intBitsToFloat(vertices[offset + 4]);
            float v = Float.intBitsToFloat(vertices[offset + 5]);
            float normU = (u - origSprite.getU0()) / uSpan;
            float normV = (v - origSprite.getV0()) / vSpan;
            vertices[offset + 4] = Float.floatToRawIntBits(targetSprite.getU(normU));
            vertices[offset + 5] = Float.floatToRawIntBits(targetSprite.getV(normV));
        }
        return new BakedQuad(
                vertices,
                original.getTintIndex(),
                original.getDirection(),
                targetSprite,
                original.isShade(),
                original.hasAmbientOcclusion()
        );
    }

    private int computeCtmIndex(BlockAndTintGetter level, BlockPos pos, Direction side, BlockState selfState) {
        Direction up;
        Direction right;
        switch (side) {
            case UP -> {
                up = Direction.NORTH;
                right = Direction.EAST;
            }
            case DOWN -> {
                up = Direction.SOUTH;
                right = Direction.EAST;
            }
            case NORTH -> {
                up = Direction.UP;
                right = Direction.WEST;
            }
            case SOUTH -> {
                up = Direction.UP;
                right = Direction.EAST;
            }
            case WEST -> {
                up = Direction.UP;
                right = Direction.SOUTH;
            }
            case EAST -> {
                up = Direction.UP;
                right = Direction.NORTH;
            }
            default -> {
                return 0;
            }
        }
        Direction down = up.getOpposite();
        Direction left = right.getOpposite();

        boolean n = isConnected(level, pos, side, selfState, pos.relative(up));
        boolean e = isConnected(level, pos, side, selfState, pos.relative(right));
        boolean s = isConnected(level, pos, side, selfState, pos.relative(down));
        boolean w = isConnected(level, pos, side, selfState, pos.relative(left));

        boolean ne = n && e && isConnected(level, pos, side, selfState, pos.relative(up).relative(right));
        boolean se = s && e && isConnected(level, pos, side, selfState, pos.relative(down).relative(right));
        boolean sw = s && w && isConnected(level, pos, side, selfState, pos.relative(down).relative(left));
        boolean nw = n && w && isConnected(level, pos, side, selfState, pos.relative(up).relative(left));

        int mask = (n ? 1 : 0)
                | (ne ? 2 : 0)
                | (e ? 4 : 0)
                | (se ? 8 : 0)
                | (s ? 16 : 0)
                | (sw ? 32 : 0)
                | (w ? 64 : 0)
                | (nw ? 128 : 0);
        return MASK_TO_INDEX[mask];
    }

    private boolean isConnected(BlockAndTintGetter level, BlockPos pos, Direction side,
                                BlockState selfState, BlockPos neighborPos) {
        BlockState neighborState = level.getBlockState(neighborPos);
        if (neighborState.is(targetBlock)) {
            return true;
        }
        try {
            BlockState appearance = neighborState.getAppearance(level, neighborPos, side, selfState, pos);
            return appearance.is(targetBlock);
        } catch (Exception ignored) {
            return false;
        }
    }
}
