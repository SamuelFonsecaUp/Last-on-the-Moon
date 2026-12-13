package com.samtche.lastonthemoon.block;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.samtche.lastonthemoon.registry.ModBlocks;
import com.samtche.lastonthemoon.registry.ModItems;
import com.samtche.lastonthemoon.registry.ModParticles;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.joml.Vector3f;

/**
 * Alien crimson corruption flora/crystal cross-block with optional spore particles or contact spike damage.
 */
public class CrimsonPlantBlock extends BushBlock {
    public static final MapCodec<CrimsonPlantBlock> CODEC = RecordCodecBuilder.mapCodec(inst -> inst.group(
            propertiesCodec(),
            Codec.BOOL.optionalFieldOf("emit_spores", false).forGetter(b -> b.emitSpores),
            Codec.BOOL.optionalFieldOf("contact_damage", false).forGetter(b -> b.contactDamage)
    ).apply(inst, CrimsonPlantBlock::new));

    private static final DustParticleOptions CRIMSON_SPORE =
            new DustParticleOptions(new Vector3f(0.95F, 0.22F, 0.14F), 0.9F);
    private static final DustParticleOptions LIGHT_RED_DRIP =
            new DustParticleOptions(new Vector3f(1.0F, 0.30F, 0.30F), 0.72F);

    private final boolean emitSpores;
    private final boolean contactDamage;

    public CrimsonPlantBlock(Properties properties, boolean emitSpores, boolean contactDamage) {
        super(properties);
        this.emitSpores = emitSpores;
        this.contactDamage = contactDamage;
    }

    @Override
    protected MapCodec<? extends BushBlock> codec() {
        return CODEC;
    }

    @Override
    protected boolean mayPlaceOn(BlockState state, BlockGetter level, BlockPos pos) {
        return state.is(ModBlocks.CORRUPTED_REGOLITH.get())
                || state.is(ModBlocks.CORRUPTED_LUNAR_REGOLITH.get())
                || state.is(ModBlocks.CRIMSON_BIOMASS_BLOCK.get())
                || state.is(ModBlocks.CORRUPTED_LUNAR_BASALT.get())
                || state.is(ModBlocks.INFESTED_ANORTHOSITE.get())
                || state.is(ModBlocks.LUNAR_REGOLITH.get())
                || state.is(ModBlocks.LUNAR_BASALT.get());
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (this == ModBlocks.PULSING_SPORE_CAP.get()) {
            if (random.nextInt(14) == 0) {
                double x = pos.getX() + 0.28 + random.nextDouble() * 0.44;
                double y = pos.getY() + 0.24;
                double z = pos.getZ() + 0.28 + random.nextDouble() * 0.44;
                level.addParticle(LIGHT_RED_DRIP, x, y, z, 0.0, -0.02, 0.0);
            }
            if (random.nextInt(8) == 0) {
                double x = pos.getX() + 0.5 + (random.nextDouble() - 0.5) * 0.7;
                double y = pos.getY() + 0.35 + random.nextDouble() * 0.35;
                double z = pos.getZ() + 0.5 + (random.nextDouble() - 0.5) * 0.7;
                level.addParticle(ModParticles.SPORE_SMOKE.get(), x, y, z,
                        (random.nextDouble() - 0.5) * 0.015,
                        0.01 + random.nextDouble() * 0.012,
                        (random.nextDouble() - 0.5) * 0.015);
            }
            return;
        }
        if (emitSpores && random.nextInt(8) == 0) {
            double x = pos.getX() + 0.5 + (random.nextDouble() - 0.5) * 0.7;
            double y = pos.getY() + 0.35 + random.nextDouble() * 0.4;
            double z = pos.getZ() + 0.5 + (random.nextDouble() - 0.5) * 0.7;
            level.addParticle(ModParticles.SPORE_SMOKE.get(), x, y, z,
                    (random.nextDouble() - 0.5) * 0.015,
                    0.01 + random.nextDouble() * 0.012,
                    (random.nextDouble() - 0.5) * 0.015);
        }
    }

    @Override
    protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        if (!level.isClientSide() && entity instanceof LivingEntity living) {
            if (emitSpores && level.random.nextInt(6) == 0) {
                level.addParticle(CRIMSON_SPORE, entity.getX(), entity.getY() + 0.2, entity.getZ(), 0.0, 0.05, 0.0);
            }
            if (contactDamage && !living.getItemBySlot(EquipmentSlot.FEET).is(ModItems.BASIC_EVA_BOOTS.get())) {
                living.hurt(level.damageSources().cactus(), 1.0F);
            }
        }
    }
}
