package com.samtche.lastonthemoon.entity;

import com.samtche.lastonthemoon.item.OxygenTankItem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomFlyingGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.animal.FlyingAnimal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Snowball;
import net.minecraft.world.entity.projectile.ThrownPotion;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

import java.util.EnumSet;
import java.util.List;

/**
 * Corrupted Drill Drone: Bee-like hovering mining probe with fast swoop attacks,
 * tactical retreat, swarm alert, oxygen tank depressurization on hit, and pickaxe/water weaknesses.
 */
public class CorruptedDrillDroneEntity extends Monster implements FlyingAnimal, GeoEntity {
    private static final EntityDataAccessor<Boolean> CHARGING =
            SynchedEntityData.defineId(CorruptedDrillDroneEntity.class, EntityDataSerializers.BOOLEAN);

    private static final RawAnimation HOVER_ANIM = RawAnimation.begin().thenLoop("animation.corrupted_drill_drone.hover");
    private static final RawAnimation CHARGE_ANIM = RawAnimation.begin().thenLoop("animation.corrupted_drill_drone.charge");

    private static final DustParticleOptions RED_SPARK =
            new DustParticleOptions(new Vector3f(1.0F, 0.22F, 0.28F), 0.85F);

    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    private int retreatTicks = 0;

    public CorruptedDrillDroneEntity(EntityType<? extends Monster> entityType, Level level) {
        super(entityType, level);
        this.moveControl = new FlyingMoveControl(this, 20, true);
        this.setNoGravity(true);
        this.xpReward = 12;
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "flight", 3, state ->
                state.setAndContinue(isCharging() ? CHARGE_ANIM : HOVER_ANIM)));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 18.0)
                .add(Attributes.ARMOR, 4.0)
                .add(Attributes.FLYING_SPEED, 0.65)
                .add(Attributes.MOVEMENT_SPEED, 0.30)
                .add(Attributes.ATTACK_DAMAGE, 4.0)
                .add(Attributes.FOLLOW_RANGE, 24.0);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(CHARGING, false);
    }

    public boolean isCharging() {
        return entityData.get(CHARGING);
    }

    public void setCharging(boolean charging) {
        entityData.set(CHARGING, charging);
    }

    @Override
    protected PathNavigation createNavigation(Level level) {
        FlyingPathNavigation nav = new FlyingPathNavigation(this, level);
        nav.setCanOpenDoors(false);
        nav.setCanFloat(true);
        nav.setCanPassDoors(true);
        return nav;
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(0, new AvoidEntityGoal<>(this, AnorthositeTortoiseEntity.class, 10.0F, 1.15, 1.35));
        goalSelector.addGoal(1, new SwoopAttackGoal(this));
        goalSelector.addGoal(2, new WaterAvoidingRandomFlyingGoal(this, 0.9));
        goalSelector.addGoal(3, new LookAtPlayerGoal(this, Player.class, 12.0F));

        targetSelector.addGoal(1, new HurtByTargetGoal(this));
        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Override
    public boolean isFlying() {
        return !onGround();
    }

    @Override
    public boolean causeFallDamage(float fallDistance, float multiplier, DamageSource source) {
        return false;
    }

    @Override
    protected void checkFallDamage(double y, boolean onGround, BlockState state, BlockPos pos) {
    }

    @Override
    public void tick() {
        super.tick();
        if (retreatTicks > 0) {
            retreatTicks--;
        }

        if (level().isClientSide()) {
            // Thruster red spark particles below the drone
            if (tickCount % 3 == 0) {
                level().addParticle(RED_SPARK,
                        getX() + (random.nextDouble() - 0.5) * 0.6,
                        getY() - 0.1,
                        getZ() + (random.nextDouble() - 0.5) * 0.6,
                        0.0, -0.05, 0.0);
            }

            // Red spark particles dripping/flinging off the spinning front drill
            float yawRad = (float) Math.toRadians(this.yBodyRot);
            double fwdX = -Math.sin(yawRad);
            double fwdZ = Math.cos(yawRad);
            double drillX = getX() + fwdX * 0.95 + (random.nextDouble() - 0.5) * 0.25;
            double drillY = getY() + 0.55 + (random.nextDouble() - 0.5) * 0.2;
            double drillZ = getZ() + fwdZ * 0.95 + (random.nextDouble() - 0.5) * 0.25;

            int sparkCount = isCharging() ? 2 : 1;
            if (isCharging() || tickCount % 2 == 0) {
                for (int i = 0; i < sparkCount; i++) {
                    level().addParticle(RED_SPARK,
                            drillX, drillY, drillZ,
                            (random.nextDouble() - 0.5) * 0.06,
                            -0.06 - random.nextDouble() * 0.04,
                            (random.nextDouble() - 0.5) * 0.06);
                }
            }
        } else {
            // Maintain 1.5 - 2.5 block hover height when idle
            if (getTarget() == null && tickCount % 10 == 0) {
                BlockPos below1 = blockPosition().below();
                BlockPos below2 = below1.below();
                if (!level().isEmptyBlock(below1) || !level().isEmptyBlock(below2)) {
                    setDeltaMovement(getDeltaMovement().add(0.0, 0.08, 0.0));
                }
            }
        }
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        float modified = amount;

        // Weakness 1: Pickaxes deal 1.75x impact damage
        if (source.getEntity() instanceof LivingEntity attacker) {
            if (attacker.getMainHandItem().is(ItemTags.PICKAXES)) {
                modified *= 1.75F;
            }
        }

        // Weakness 2: Snowballs / Splash water overheat the thrusters
        if (source.getDirectEntity() instanceof Snowball || source.getDirectEntity() instanceof ThrownPotion) {
            modified += 6.0F;
            if (level() instanceof ServerLevel serverLevel) {
                serverLevel.sendParticles(ParticleTypes.SMOKE, getX(), getY() + 0.5, getZ(), 12, 0.4, 0.4, 0.4, 0.05);
            }
        }

        boolean result = super.hurt(source, modified);
        if (result && !level().isClientSide() && source.getEntity() instanceof LivingEntity attacker) {
            alertNearbyDrones(attacker);
        }
        return result;
    }

    private void alertNearbyDrones(LivingEntity target) {
        playSound(SoundEvents.NOTE_BLOCK_PLING.value(), 1.0F, 1.8F);
        AABB box = getBoundingBox().inflate(16.0);
        List<CorruptedDrillDroneEntity> nearby = level().getEntitiesOfClass(CorruptedDrillDroneEntity.class, box);
        for (CorruptedDrillDroneEntity drone : nearby) {
            if (drone.getTarget() == null) {
                drone.setTarget(target);
            }
        }
    }

    @Override
    public boolean doHurtTarget(Entity target) {
        boolean hit = super.doHurtTarget(target);
        if (hit && target instanceof Player player) {
            // Light slowness (2s) + oxygen tank depressurization burst
            player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 0));
            drainOxygenBurst(player, 240);
        }
        // Tactical retreat after strike (or miss)
        triggerTacticalRetreat(target);
        return hit;
    }

    private void drainOxygenBurst(Player player, int amount) {
        int remaining = amount;

        // B-36: Drain from the equipped EVA suit's active oxygen tank slot first
        ItemStack chest = player.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.CHEST);
        if (!chest.isEmpty() && chest.getItem() instanceof com.samtche.lastonthemoon.item.BasicEvaChestplateItem) {
            ItemStack suitTank = com.samtche.lastonthemoon.item.BasicEvaChestplateItem.getSlotStack(
                    chest, com.samtche.lastonthemoon.item.BasicEvaChestplateItem.SLOT_OXYGEN);
            if (!suitTank.isEmpty() && suitTank.getItem() instanceof OxygenTankItem tank && !tank.isInfinite()) {
                int current = tank.getOxygen(suitTank);
                if (current > 0) {
                    int drained = Math.min(current, remaining);
                    tank.setOxygen(suitTank, current - drained);
                    com.samtche.lastonthemoon.item.BasicEvaChestplateItem.setSlotStack(
                            chest, com.samtche.lastonthemoon.item.BasicEvaChestplateItem.SLOT_OXYGEN, suitTank);
                    remaining -= drained;
                }
            }
        }

        if (remaining <= 0) {
            return;
        }
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack stack = player.getInventory().getItem(i);
            if (stack.getItem() instanceof OxygenTankItem tank && !tank.isInfinite()) {
                int current = tank.getOxygen(stack);
                if (current > 0) {
                    int drained = Math.min(current, remaining);
                    tank.setOxygen(stack, current - drained);
                    remaining -= drained;
                    if (remaining <= 0) {
                        break;
                    }
                }
            }
        }
    }

    private void triggerTacticalRetreat(Entity target) {
        retreatTicks = 35;
        setCharging(false);
        Vec3 away = position().subtract(target.position()).normalize();
        Vec3 side = new Vec3(-away.z, 0.0, away.x).scale(random.nextBoolean() ? 0.55 : -0.55);
        setDeltaMovement(away.x * 0.55 + side.x, 0.42, away.z * 0.55 + side.z);
    }

    public static boolean checkDroneSpawnRules(EntityType<CorruptedDrillDroneEntity> type, ServerLevelAccessor level,
                                               MobSpawnType spawnType, BlockPos pos, RandomSource random) {
        return checkMonsterSpawnRules(type, level, spawnType, pos, random);
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.BEE_LOOP;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return SoundEvents.IRON_GOLEM_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.GENERIC_EXPLODE.value();
    }

    /**
     * Bee-style swoop attack: locks on, dashes in a straight line to drill-strike,
     * then retreats upward & sideways before the next swoop.
     */
    private static class SwoopAttackGoal extends Goal {
        private final CorruptedDrillDroneEntity drone;
        private int swoopCooldown;

        SwoopAttackGoal(CorruptedDrillDroneEntity drone) {
            this.drone = drone;
            setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            LivingEntity target = drone.getTarget();
            return target != null && target.isAlive();
        }

        @Override
        public void start() {
            swoopCooldown = 0;
        }

        @Override
        public void stop() {
            drone.setCharging(false);
        }

        @Override
        public void tick() {
            LivingEntity target = drone.getTarget();
            if (target == null) {
                return;
            }
            drone.getLookControl().setLookAt(target, 30.0F, 30.0F);

            if (drone.retreatTicks > 0) {
                drone.setCharging(false);
                return;
            }

            double distSq = drone.distanceToSqr(target);
            if (distSq <= 3.2) {
                if (swoopCooldown <= 0) {
                    drone.doHurtTarget(target);
                    swoopCooldown = 20;
                }
            } else {
                drone.setCharging(true);
                Vec3 dir = target.position().add(0.0, target.getEyeHeight() * 0.6, 0.0)
                        .subtract(drone.position())
                        .normalize();
                drone.setDeltaMovement(dir.scale(0.46));
            }
            if (swoopCooldown > 0) {
                swoopCooldown--;
            }
        }
    }
}
