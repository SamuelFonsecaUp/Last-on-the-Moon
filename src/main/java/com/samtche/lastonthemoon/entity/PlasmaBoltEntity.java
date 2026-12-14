package com.samtche.lastonthemoon.entity;

import com.samtche.lastonthemoon.registry.ModEntities;
import com.samtche.lastonthemoon.registry.ModParticles;
import com.samtche.lastonthemoon.registry.ModTags;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;
import org.joml.Vector3f;

/**
 * High-velocity zero-gravity plasma bolt fired by the Plasma Pistol.
 * Travels in a straight line (ideal for lunar vacuum), deals bonus damage
 * against Crimson Corruption mobs, and sends hitmarker feedback to the shooter.
 */
public class PlasmaBoltEntity extends ThrowableProjectile {
    private static final double MAX_RANGE_SQR = 64.0 * 64.0;
    private static final int MAX_LIFETIME_TICKS = 45;
    private static final DustParticleOptions TRAIL_DUST =
            new DustParticleOptions(new Vector3f(0.18F, 0.88F, 1.00F), 0.55F);

    private float damage = 8.0F;
    private Vec3 originPos;

    public PlasmaBoltEntity(EntityType<? extends PlasmaBoltEntity> type, Level level) {
        super(type, level);
    }

    public PlasmaBoltEntity(Level level, LivingEntity shooter, float damage) {
        super(ModEntities.PLASMA_BOLT.get(), shooter, level);
        this.damage = damage;
        this.originPos = shooter.getEyePosition();
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
    }

    @Override
    public boolean isNoGravity() {
        return true;
    }

    @Override
    protected double getDefaultGravity() {
        return 0.0;
    }

    @Override
    public void tick() {
        if (originPos == null) {
            originPos = position();
        }
        super.tick();
        if (level().isClientSide()) {
            level().addParticle(TRAIL_DUST, getX(), getY(), getZ(), 0.0, 0.0, 0.0);
        } else if (tickCount > MAX_LIFETIME_TICKS || position().distanceToSqr(originPos) > MAX_RANGE_SQR) {
            discard();
        }
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        super.onHitEntity(result);
        if (level().isClientSide()) {
            return;
        }

        Entity target = result.getEntity();
        Entity owner = getOwner();
        if (target == owner) {
            return;
        }

        float finalDamage = damage;
        if (target.getType().is(ModTags.EntityTypes.CORRUPTED_MOBS)) {
            finalDamage *= 1.25F;
        }

        DamageSource source = owner instanceof LivingEntity livingOwner
                ? damageSources().mobProjectile(this, livingOwner)
                : damageSources().generic();
        boolean hurt = target.hurt(source, finalDamage);

        if (hurt && owner instanceof ServerPlayer serverPlayer) {
            PacketDistributor.sendToPlayer(serverPlayer, new com.samtche.lastonthemoon.network.ModNetwork.PlasmaHitmarkerPayload());
        }

        if (level() instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(ParticleTypes.ELECTRIC_SPARK,
                    getX(), getY(), getZ(), 8, 0.12, 0.12, 0.12, 0.06);
            serverLevel.sendParticles(ModParticles.SELENITE_SPORE.get(),
                    getX(), getY(), getZ(), 3, 0.10, 0.10, 0.10, 0.02);
            serverLevel.playSound(null, blockPosition(), SoundEvents.AMETHYST_CLUSTER_HIT,
                    SoundSource.PLAYERS, 0.55F, 1.70F);
        }
        discard();
    }

    @Override
    protected void onHitBlock(BlockHitResult result) {
        super.onHitBlock(result);
        if (!level().isClientSide() && level() instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(ParticleTypes.ELECTRIC_SPARK,
                    getX(), getY(), getZ(), 6, 0.08, 0.08, 0.08, 0.05);
            serverLevel.playSound(null, blockPosition(), SoundEvents.AMETHYST_BLOCK_HIT,
                    SoundSource.PLAYERS, 0.45F, 1.85F);
            discard();
        }
    }
}
