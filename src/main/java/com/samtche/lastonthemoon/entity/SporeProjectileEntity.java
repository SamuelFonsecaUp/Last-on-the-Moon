package com.samtche.lastonthemoon.entity;

import com.samtche.lastonthemoon.registry.ModEntities;
import com.samtche.lastonthemoon.registry.ModParticles;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;

/**
 * Damaging bioluminescent spore orb fired by a rooted Spore Lure.
 */
public class SporeProjectileEntity extends ThrowableProjectile {
    public SporeProjectileEntity(EntityType<? extends ThrowableProjectile> type, Level level) {
        super(type, level);
    }

    public SporeProjectileEntity(Level level, LivingEntity shooter) {
        super(ModEntities.SPORE_PROJECTILE.get(), shooter, level);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
    }

    @Override
    protected double getDefaultGravity() {
        return 0.015D;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide) {
            for (int i = 0; i < 2; i++) {
                this.level().addParticle(
                        i == 0 ? ModParticles.SELENITE_SPORE.get() : ParticleTypes.GLOW,
                        this.getX() + (this.random.nextDouble() - 0.5) * 0.16,
                        this.getY() + (this.random.nextDouble() - 0.5) * 0.16,
                        this.getZ() + (this.random.nextDouble() - 0.5) * 0.16,
                        0.0, 0.008, 0.0
                );
            }
        } else if (this.tickCount > 80) {
            this.discard();
        }
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        super.onHitEntity(result);
        Entity target = result.getEntity();
        if (target instanceof SporeLureEntity) {
            return;
        }
        if (target.hurt(this.damageSources().mobProjectile(this, this.getOwner() instanceof LivingEntity l ? l : null), 4.5F)) {
            if (target instanceof LivingEntity living) {
                living.addEffect(new MobEffectInstance(MobEffects.POISON, 60, 0));
                living.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 50, 0));
            }
        }
    }

    @Override
    protected void onHit(HitResult result) {
        super.onHit(result);
        if (!this.level().isClientSide) {
            if (this.level() instanceof ServerLevel serverLevel) {
                serverLevel.sendParticles(ModParticles.SELENITE_SPORE.get(),
                        this.getX(), this.getY(), this.getZ(),
                        10, 0.25, 0.25, 0.25, 0.04);
            }
            this.discard();
        }
    }
}
