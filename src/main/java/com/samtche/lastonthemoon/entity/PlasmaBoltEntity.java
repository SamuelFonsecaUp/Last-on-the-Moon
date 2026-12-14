package com.samtche.lastonthemoon.entity;

import com.samtche.lastonthemoon.network.ModNetwork;
import com.samtche.lastonthemoon.registry.ModEntities;
import com.samtche.lastonthemoon.registry.ModParticles;
import com.samtche.lastonthemoon.registry.ModTags;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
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

import java.util.HashSet;
import java.util.Set;

/**
 * High-velocity zero-gravity plasma bolt fired by the Plasma Pistol and Plasma Rifle.
 * Travels in a straight line (ideal for lunar vacuum), supports standard and armor-piercing
 * modes, deals bonus damage against Crimson Corruption mobs, and sends hitmarker feedback.
 */
public class PlasmaBoltEntity extends ThrowableProjectile {
    private static final EntityDataAccessor<Boolean> DATA_PIERCING =
            SynchedEntityData.defineId(PlasmaBoltEntity.class, EntityDataSerializers.BOOLEAN);

    private static final int MAX_LIFETIME_TICKS = 55;
    private static final DustParticleOptions CYAN_TRAIL =
            new DustParticleOptions(new Vector3f(0.18F, 0.88F, 1.00F), 0.55F);
    private static final DustParticleOptions PIERCING_TRAIL =
            new DustParticleOptions(new Vector3f(0.95F, 0.98F, 1.00F), 0.85F);

    private float damage = 8.0F;
    private double maxRangeSqr = 64.0 * 64.0;
    private Vec3 originPos;
    private int remainingPierces = 0;
    private final Set<Integer> hitEntityIds = new HashSet<>();

    public PlasmaBoltEntity(EntityType<? extends PlasmaBoltEntity> type, Level level) {
        super(type, level);
    }

    public PlasmaBoltEntity(Level level, LivingEntity shooter, float damage) {
        this(level, shooter, damage, 64.0, false);
    }

    public PlasmaBoltEntity(Level level, LivingEntity shooter, float damage, double maxRange, boolean piercing) {
        super(ModEntities.PLASMA_BOLT.get(), shooter, level);
        this.damage = damage;
        this.maxRangeSqr = maxRange * maxRange;
        this.originPos = shooter.getEyePosition();
        this.entityData.set(DATA_PIERCING, piercing);
        this.remainingPierces = piercing ? 2 : 0;
    }

    public boolean isPiercing() {
        return this.entityData.get(DATA_PIERCING);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(DATA_PIERCING, false);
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
            if (isPiercing()) {
                level().addParticle(PIERCING_TRAIL, getX(), getY(), getZ(), 0.0, 0.0, 0.0);
                level().addParticle(CYAN_TRAIL, getX(), getY(), getZ(), 0.0, 0.0, 0.0);
            } else {
                level().addParticle(CYAN_TRAIL, getX(), getY(), getZ(), 0.0, 0.0, 0.0);
            }
        } else if (tickCount > MAX_LIFETIME_TICKS || position().distanceToSqr(originPos) > maxRangeSqr) {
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
        if (target == owner || !hitEntityIds.add(target.getId())) {
            return;
        }

        float finalDamage = damage;
        if (target.getType().is(ModTags.EntityTypes.CORRUPTED_MOBS)) {
            finalDamage *= 1.25F;
        }

        boolean piercing = isPiercing();
        DamageSource source;
        if (piercing) {
            // Armor-bypassing damage against heavy targets like Anorthosite Tortoise & robotic boss
            source = owner instanceof LivingEntity livingOwner
                    ? damageSources().indirectMagic(this, livingOwner)
                    : damageSources().magic();
        } else {
            source = owner instanceof LivingEntity livingOwner
                    ? damageSources().mobProjectile(this, livingOwner)
                    : damageSources().generic();
        }

        boolean hurt = target.hurt(source, finalDamage);

        if (hurt && owner instanceof ServerPlayer serverPlayer) {
            PacketDistributor.sendToPlayer(serverPlayer, new ModNetwork.PlasmaHitmarkerPayload());
        }

        if (level() instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(ParticleTypes.ELECTRIC_SPARK,
                    getX(), getY(), getZ(), piercing ? 14 : 8, 0.14, 0.14, 0.14, 0.07);
            serverLevel.sendParticles(ModParticles.SELENITE_SPORE.get(),
                    getX(), getY(), getZ(), piercing ? 6 : 3, 0.12, 0.12, 0.12, 0.03);
            serverLevel.playSound(null, blockPosition(), SoundEvents.AMETHYST_CLUSTER_HIT,
                    SoundSource.PLAYERS, piercing ? 0.70F : 0.55F, piercing ? 1.35F : 1.70F);
        }

        if (remainingPierces > 0) {
            remainingPierces--;
        } else {
            discard();
        }
    }

    @Override
    protected void onHitBlock(BlockHitResult result) {
        super.onHitBlock(result);
        if (!level().isClientSide() && level() instanceof ServerLevel serverLevel) {
            boolean piercing = isPiercing();
            serverLevel.sendParticles(ParticleTypes.ELECTRIC_SPARK,
                    getX(), getY(), getZ(), piercing ? 12 : 6, 0.10, 0.10, 0.10, 0.06);
            serverLevel.playSound(null, blockPosition(), SoundEvents.AMETHYST_BLOCK_HIT,
                    SoundSource.PLAYERS, 0.45F, piercing ? 1.45F : 1.85F);
            discard();
        }
    }
}
