package com.samtche.lastonthemoon.entity;

import com.samtche.lastonthemoon.registry.ModBlocks;
import com.samtche.lastonthemoon.registry.ModParticles;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;

import java.util.EnumSet;

/**
 * Rooted bioluminescent mushroom turret/mimic of the Subterranean Lunar Forest.
 * Anchored permanently in the ground and fires damaging spore projectiles at nearby targets.
 */
public class SporeLureEntity extends Monster {
    private static final EntityDataAccessor<Boolean> DATA_AWAKE =
            SynchedEntityData.defineId(SporeLureEntity.class, EntityDataSerializers.BOOLEAN);

    public SporeLureEntity(EntityType<? extends Monster> entityType, Level level) {
        super(entityType, level);
        this.xpReward = 7;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 20.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0D)
                .add(Attributes.ATTACK_DAMAGE, 4.5D)
                .add(Attributes.FOLLOW_RANGE, 14.0D);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_AWAKE, false);
    }

    public boolean isAwake() {
        return this.entityData.get(DATA_AWAKE);
    }

    public void setAwake(boolean awake) {
        this.entityData.set(DATA_AWAKE, awake);
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public void push(double x, double y, double z) {
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new RangedSporeAttackGoal(this));
        this.goalSelector.addGoal(2, new LookAtPlayerGoal(this, Player.class, 12.0F));

        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Override
    public void tick() {
        super.tick();
        // Keep anchored in place on X/Z
        this.setDeltaMovement(0.0D, Math.min(0.0D, this.getDeltaMovement().y), 0.0D);
        if (!this.level().isClientSide) {
            LivingEntity target = this.getTarget();
            boolean shouldAwake = target != null && target.isAlive() && this.distanceToSqr(target) <= 196.0D;
            if (shouldAwake != isAwake()) {
                setAwake(shouldAwake);
            }
        }
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (this.level().isClientSide && this.tickCount % 7 == 0) {
            this.level().addParticle(
                    this.random.nextBoolean() ? ModParticles.SELENITE_SPORE.get() : ParticleTypes.GLOW,
                    this.getX() + (this.random.nextDouble() - 0.5) * 0.9,
                    this.getY() + 0.75 + this.random.nextDouble() * 0.4,
                    this.getZ() + (this.random.nextDouble() - 0.5) * 0.9,
                    0.0, 0.018, 0.0
            );
        }
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.SHROOMLIGHT_STEP;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return SoundEvents.SHULKER_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.SHROOMLIGHT_BREAK;
    }

    public static boolean checkSporeLureSpawnRules(EntityType<SporeLureEntity> type, ServerLevelAccessor level,
                                                   MobSpawnType spawnType, BlockPos pos, RandomSource random) {
        if (level.getDifficulty() == Difficulty.PEACEFUL) {
            return false;
        }
        if (level.getMaxLocalRawBrightness(pos) > 8) {
            return false;
        }
        BlockState below = level.getBlockState(pos.below());
        return (below.is(ModBlocks.LUNAR_MOSS.get()) || below.is(ModBlocks.SELENITE_SOIL.get())
                || below.is(ModBlocks.LUNAR_BASALT.get()))
                && checkMobSpawnRules(type, level, spawnType, pos, random);
    }

    private static class RangedSporeAttackGoal extends Goal {
        private final SporeLureEntity mob;
        private int fireCooldown = 20;

        RangedSporeAttackGoal(SporeLureEntity mob) {
            this.mob = mob;
            this.setFlags(EnumSet.of(Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            LivingEntity target = mob.getTarget();
            return target != null && target.isAlive() && mob.distanceToSqr(target) <= 196.0D;
        }

        @Override
        public void tick() {
            LivingEntity target = mob.getTarget();
            if (target == null) return;

            mob.getLookControl().setLookAt(target, 30.0F, 30.0F);
            if (fireCooldown > 0) {
                fireCooldown--;
                return;
            }
            if (mob.hasLineOfSight(target)) {
                fireSpore(target);
                fireCooldown = 45;
            }
        }

        private void fireSpore(LivingEntity target) {
            SporeProjectileEntity proj = new SporeProjectileEntity(mob.level(), mob);
            proj.setPos(mob.getX(), mob.getY() + 0.92D, mob.getZ());
            double dx = target.getX() - mob.getX();
            double dy = target.getEyeY() - 0.3D - proj.getY();
            double dz = target.getZ() - mob.getZ();
            double horiz = Math.sqrt(dx * dx + dz * dz);
            proj.shoot(dx, dy + horiz * 0.08D, dz, 0.95F, 2.5F);
            mob.playSound(SoundEvents.LLAMA_SPIT, 0.85F, 1.3F);
            mob.level().addFreshEntity(proj);
        }
    }
}
