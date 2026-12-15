package com.samtche.lastonthemoon.entity;

import com.samtche.lastonthemoon.registry.ModSounds;
import com.samtche.lastonthemoon.world.vermilion.CrimsonNestManager;
import com.samtche.lastonthemoon.world.vermilion.CrimsonNestMarkers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.entity.PartEntity;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.PlayState;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

import java.util.ArrayList;
import java.util.List;

/**
 * Vermilion — The Crimson Burrower: 10-segment boss with 3 phases, segmented hitboxes,
 * underground burrow/emerge, mandibular bite, charge dash, crimson resonance eruptions,
 * and exposed core vulnerability window.
 */
public class VermilionEntity extends Monster implements GeoEntity {
    public static final int STATE_IDLE = 0;
    public static final int STATE_EMERGE = 1;
    public static final int STATE_BURROW = 2;
    public static final int STATE_BITE = 3;
    public static final int STATE_CHARGE = 4;
    public static final int STATE_RESONANCE = 5;
    public static final int STATE_EXPOSE_CORE = 6;

    private static final EntityDataAccessor<Integer> ACTION_STATE =
            SynchedEntityData.defineId(VermilionEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> ACTION_TICK =
            SynchedEntityData.defineId(VermilionEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> SUBMERGED =
            SynchedEntityData.defineId(VermilionEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> PHASE =
            SynchedEntityData.defineId(VermilionEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<BlockPos> EMERGE_TARGET =
            SynchedEntityData.defineId(VermilionEntity.class, EntityDataSerializers.BLOCK_POS);

    private static final RawAnimation ANIM_IDLE = RawAnimation.begin().thenLoop("animation.vermilion.idle");
    private static final RawAnimation ANIM_SLITHER = RawAnimation.begin().thenLoop("animation.vermilion.slither");
    private static final RawAnimation ANIM_EMERGE = RawAnimation.begin().thenPlay("animation.vermilion.emerge");
    private static final RawAnimation ANIM_BURROW = RawAnimation.begin().thenPlayAndHold("animation.vermilion.burrow");
    private static final RawAnimation ANIM_BITE = RawAnimation.begin().thenPlay("animation.vermilion.bite");
    private static final RawAnimation ANIM_CHARGE = RawAnimation.begin().thenPlay("animation.vermilion.charge");
    private static final RawAnimation ANIM_RESONANCE = RawAnimation.begin().thenPlay("animation.vermilion.resonance");
    private static final RawAnimation ANIM_HURT = RawAnimation.begin().thenPlay("animation.vermilion.hurt");
    private static final RawAnimation ANIM_DEATH = RawAnimation.begin().thenPlayAndHold("animation.vermilion.death");
    private static final RawAnimation ANIM_EXPOSE_CORE = RawAnimation.begin().thenPlayAndHold("animation.vermilion.expose_core");

    private static final DustParticleOptions CRIMSON_SPARK =
            new DustParticleOptions(new Vector3f(0.96F, 0.14F, 0.28F), 1.3F);

    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    private final ServerBossEvent bossEvent = new ServerBossEvent(
            Component.translatable("entity.lastonthemoon.vermilion"),
            BossEvent.BossBarColor.RED,
            BossEvent.BossBarOverlay.NOTCHED_10
    );

    private final VermilionPartEntity headPart;
    private final VermilionPartEntity[] bodyParts;
    private final VermilionPartEntity[] allParts;
    private final Vec3[] segmentTrail = new Vec3[12];

    private int encounterId = -1;
    private BlockPos nestOrigin = BlockPos.ZERO;
    private int attackCooldown = 30;
    private int submergedTicks = 0;
    private Vec3 chargeDirection = Vec3.ZERO;
    private final List<BlockPos> pendingEruptions = new ArrayList<>();

    public VermilionEntity(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        this.xpReward = 150;
        this.headPart = new VermilionPartEntity(this, "head", 1.7F, 1.8F, true);
        this.bodyParts = new VermilionPartEntity[10];
        for (int i = 0; i < 10; i++) {
            float scale = 1.6F - (i * 0.08F);
            this.bodyParts[i] = new VermilionPartEntity(this, "segment_" + (i + 1), scale, scale, i == 0);
        }
        this.allParts = new VermilionPartEntity[11];
        this.allParts[0] = this.headPart;
        System.arraycopy(this.bodyParts, 0, this.allParts, 1, 10);
        this.setId(ENTITY_COUNTER.getAndAdd(this.allParts.length + 1) + 1);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 240.0)
                .add(Attributes.ARMOR, 8.0)
                .add(Attributes.MOVEMENT_SPEED, 0.28)
                .add(Attributes.ATTACK_DAMAGE, 8.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.85)
                .add(Attributes.FOLLOW_RANGE, 44.0);
    }

    @Override
    public void setId(int id) {
        super.setId(id);
        for (int i = 0; i < this.allParts.length; i++) {
            this.allParts[i].setId(id + i + 1);
        }
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(ACTION_STATE, STATE_IDLE);
        builder.define(ACTION_TICK, 0);
        builder.define(SUBMERGED, false);
        builder.define(PHASE, 1);
        builder.define(EMERGE_TARGET, BlockPos.ZERO);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 28.0F));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, false));
    }

    public void bindToEncounter(int encounterId, BlockPos nestOrigin) {
        this.encounterId = encounterId;
        this.nestOrigin = nestOrigin;
    }

    public int getEncounterId() {
        return encounterId;
    }

    public void triggerEmergeIntro() {
        setActionState(STATE_EMERGE);
        setSubmerged(false);
    }

    public int getActionState() {
        return this.entityData.get(ACTION_STATE);
    }

    private void setActionState(int state) {
        this.entityData.set(ACTION_STATE, state);
        this.entityData.set(ACTION_TICK, 0);
    }

    public int getActionTick() {
        return this.entityData.get(ACTION_TICK);
    }

    public boolean isSubmerged() {
        return this.entityData.get(SUBMERGED);
    }

    public BlockPos getEmergeTarget() {
        return this.entityData.get(EMERGE_TARGET);
    }

    private void setSubmerged(boolean submerged) {
        this.entityData.set(SUBMERGED, submerged);
        this.noPhysics = submerged;
        this.setNoGravity(submerged);
        if (submerged) {
            this.setDeltaMovement(Vec3.ZERO);
            this.resetFallDistance();
        }
    }

    public int getPhase() {
        return this.entityData.get(PHASE);
    }

    public boolean isCoreExposed() {
        return getActionState() == STATE_EXPOSE_CORE;
    }

    @Override
    public boolean isMultipartEntity() {
        return true;
    }

    @Override
    public PartEntity<?>[] getParts() {
        return this.allParts;
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public boolean removeWhenFarAway(double distanceToClosestPlayer) {
        return false;
    }

    @Override
    public boolean canChangeDimensions(Level oldLevel, Level newLevel) {
        return false;
    }

    @Override
    public void startSeenByPlayer(ServerPlayer player) {
        super.startSeenByPlayer(player);
        this.bossEvent.addPlayer(player);
    }

    @Override
    public void stopSeenByPlayer(ServerPlayer player) {
        super.stopSeenByPlayer(player);
        this.bossEvent.removePlayer(player);
    }

    @Override
    public void aiStep() {
        super.aiStep();
        updateSegmentPositions();
        if (this.level().isClientSide()) {
            spawnClientParticles();
        }
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (!(this.level() instanceof ServerLevel serverLevel)) {
            return;
        }
        this.bossEvent.setProgress(this.getHealth() / this.getMaxHealth());

        float hpFrac = this.getHealth() / this.getMaxHealth();
        int newPhase = hpFrac <= 0.30F ? 3 : (hpFrac <= 0.70F ? 2 : 1);
        if (newPhase != getPhase()) {
            this.entityData.set(PHASE, newPhase);
            serverLevel.playSound(null, this.blockPosition(), ModSounds.VERMILION_ROAR.get(), SoundSource.HOSTILE, 1.3F, 0.95F);
        }

        if (this.isDeadOrDying()) {
            return;
        }

        int state = getActionState();
        int tick = getActionTick() + 1;
        this.entityData.set(ACTION_TICK, tick);

        if (isSubmerged()) {
            handleSubmergedMovement(serverLevel);
            return;
        }

        LivingEntity target = this.getTarget();
        if (state != STATE_IDLE) {
            tickActiveAttack(serverLevel, state, tick, target);
            return;
        }

        if (target != null && target.isAlive()) {
            this.getLookControl().setLookAt(target, 30.0F, 30.0F);
            double distSqr = this.distanceToSqr(target);
            if (distSqr > 14.0) {
                this.getNavigation().moveTo(target, 1.05);
            } else {
                this.getNavigation().stop();
            }

            if (attackCooldown > 0) {
                attackCooldown--;
            } else {
                chooseNextAttack(serverLevel, target, distSqr);
            }
        }
    }

    private void chooseNextAttack(ServerLevel level, LivingEntity target, double distSqr) {
        int phase = getPhase();
        float roll = this.random.nextFloat();

        if (distSqr <= 22.0 && roll < 0.45F) {
            setActionState(STATE_BITE);
            level.playSound(null, this.blockPosition(), ModSounds.VERMILION_BITE.get(), SoundSource.HOSTILE, 1.1F, 0.85F);
            return;
        }

        if (phase >= 2 && roll < 0.35F) {
            setActionState(STATE_RESONANCE);
            prepareEruptions(level, target);
            level.playSound(null, this.blockPosition(), ModSounds.VERMILION_RESONANCE.get(), SoundSource.HOSTILE, 1.2F, 0.7F);
            return;
        }

        if (roll < 0.72F) {
            Vec3 delta = target.position().subtract(this.position());
            Vec3 horiz = new Vec3(delta.x, 0.0, delta.z);
            this.chargeDirection = horiz.lengthSqr() > 0.001 ? horiz.normalize() : this.getLookAngle();
            setActionState(STATE_CHARGE);
            level.playSound(null, this.blockPosition(), ModSounds.VERMILION_ROAR.get(), SoundSource.HOSTILE, 1.1F, 1.05F);
        } else {
            setActionState(STATE_BURROW);
            level.playSound(null, this.blockPosition(), ModSounds.VERMILION_BURROW.get(), SoundSource.HOSTILE, 1.1F, 0.85F);
        }
    }

    private void tickActiveAttack(ServerLevel level, int state, int tick, @Nullable LivingEntity target) {
        this.getNavigation().stop();
        switch (state) {
            case STATE_EMERGE -> {
                if (tick == 1) {
                    level.playSound(null, this.blockPosition(), ModSounds.VERMILION_EMERGE.get(), SoundSource.HOSTILE, 1.2F, 0.85F);
                    level.sendParticles(ParticleTypes.EXPLOSION, this.getX(), this.getY() + 0.5, this.getZ(), 5, 1.2, 0.4, 1.2, 0.02);
                }
                if (tick == 14) {
                    damagePlayersInRadius(level, this.position(), 4.5, 9.0F);
                }
                if (tick >= 32) {
                    setActionState(STATE_IDLE);
                    attackCooldown = 25;
                }
            }
            case STATE_BURROW -> {
                this.resetFallDistance();
                if (tick >= 26) {
                    BlockPos emergePos = pickEmergencePoint(target);
                    this.entityData.set(EMERGE_TARGET, emergePos);
                    this.moveTo(emergePos.getX() + 0.5, emergePos.getY(), emergePos.getZ() + 0.5, this.getYRot(), 0.0F);
                    setSubmerged(true);
                    submergedTicks = 45;
                }
            }
            case STATE_BITE -> {
                if (target != null) {
                    this.getLookControl().setLookAt(target, 45.0F, 45.0F);
                }
                if (tick == 12) {
                    Vec3 snapPos = this.position().add(this.getLookAngle().scale(2.4));
                    damagePlayersInRadius(level, snapPos, 3.2, 11.0F);
                    level.sendParticles(CRIMSON_SPARK, snapPos.x, snapPos.y + 1.0, snapPos.z, 16, 0.7, 0.5, 0.7, 0.05);
                }
                if (tick >= 22) {
                    setActionState(STATE_IDLE);
                    attackCooldown = getPhase() == 3 ? 16 : 24;
                }
            }
            case STATE_CHARGE -> {
                if (tick >= 15 && tick <= 28) {
                    this.setDeltaMovement(chargeDirection.x * 0.88, this.getDeltaMovement().y, chargeDirection.z * 0.88);
                    this.setYRot((float) (Mth.atan2(chargeDirection.z, chargeDirection.x) * Mth.RAD_TO_DEG) - 90.0F);
                    if (tick % 3 == 0) {
                        damagePlayersInRadius(level, this.position(), 2.8, 10.0F);
                    }
                }
                if (tick >= 36) {
                    this.setDeltaMovement(Vec3.ZERO);
                    setActionState(STATE_IDLE);
                    attackCooldown = getPhase() == 3 ? 18 : 28;
                }
            }
            case STATE_RESONANCE -> {
                if (tick < 23 && tick % 4 == 0) {
                    for (BlockPos ep : pendingEruptions) {
                        level.sendParticles(CRIMSON_SPARK, ep.getX() + 0.5, ep.getY() + 0.15, ep.getZ() + 0.5, 6, 0.8, 0.1, 0.8, 0.02);
                    }
                }
                if (tick == 23) {
                    for (BlockPos ep : pendingEruptions) {
                        Vec3 center = Vec3.atBottomCenterOf(ep);
                        damagePlayersInRadius(level, center, 2.6, 12.0F);
                        level.sendParticles(ParticleTypes.EXPLOSION, center.x, center.y + 0.8, center.z, 3, 0.4, 0.6, 0.4, 0.02);
                        level.sendParticles(CRIMSON_SPARK, center.x, center.y + 1.2, center.z, 24, 0.6, 1.2, 0.6, 0.08);
                    }
                    level.playSound(null, this.blockPosition(), ModSounds.CORRUPTED_GATE_UNLOCK.get(), SoundSource.HOSTILE, 1.2F, 0.7F);
                }
                if (tick >= 40) {
                    pendingEruptions.clear();
                    if (getPhase() == 3) {
                        setActionState(STATE_EXPOSE_CORE);
                    } else {
                        setActionState(STATE_IDLE);
                        attackCooldown = 30;
                    }
                }
            }
            case STATE_EXPOSE_CORE -> {
                if (tick % 6 == 0) {
                    level.sendParticles(CRIMSON_SPARK, this.headPart.getX(), this.headPart.getY() + 0.6, this.headPart.getZ(), 6, 0.4, 0.4, 0.4, 0.03);
                }
                if (tick >= 70) {
                    setActionState(STATE_IDLE);
                    attackCooldown = 20;
                }
            }
            default -> setActionState(STATE_IDLE);
        }
    }

    private void handleSubmergedMovement(ServerLevel level) {
        this.setDeltaMovement(Vec3.ZERO);
        this.resetFallDistance();
        submergedTicks--;
        BlockPos emergePos = getEmergeTarget();
        if (emergePos.equals(BlockPos.ZERO)) {
            emergePos = this.blockPosition();
        }
        if (submergedTicks % 5 == 0) {
            level.playSound(null, emergePos, ModSounds.VERMILION_BURROW.get(), SoundSource.HOSTILE, 0.7F, 0.72F);
            level.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE,
                    emergePos.getX() + 0.5, emergePos.getY() + 0.2, emergePos.getZ() + 0.5,
                    4, 0.6, 0.1, 0.6, 0.02);
        }
        if (submergedTicks <= 0) {
            LivingEntity target = this.getTarget();
            float yaw = this.getYRot();
            if (target != null) {
                double dx = target.getX() - (emergePos.getX() + 0.5);
                double dz = target.getZ() - (emergePos.getZ() + 0.5);
                yaw = (float) (Mth.atan2(dz, dx) * Mth.RAD_TO_DEG) - 90.0F;
            }
            this.moveTo(emergePos.getX() + 0.5, emergePos.getY(), emergePos.getZ() + 0.5, yaw, 0.0F);
            this.setYRot(yaw);
            this.yBodyRot = yaw;
            this.yHeadRot = yaw;
            setSubmerged(false);
            setActionState(STATE_EMERGE);
        }
    }

    private BlockPos pickEmergencePoint(@Nullable LivingEntity target) {
        if (!nestOrigin.equals(BlockPos.ZERO)) {
            BlockPos local = CrimsonNestMarkers.NEST_EMERGENCE_POINTS.get(this.random.nextInt(CrimsonNestMarkers.NEST_EMERGENCE_POINTS.size()));
            return nestOrigin.offset(local);
        }
        if (target != null) {
            double angle = this.random.nextDouble() * Math.PI * 2.0;
            double dist = 5.0 + this.random.nextDouble() * 4.0;
            int tx = Mth.floor(target.getX() + Math.cos(angle) * dist);
            int tz = Mth.floor(target.getZ() + Math.sin(angle) * dist);
            int ty = target.blockPosition().getY();
            BlockPos candidate = new BlockPos(tx, ty, tz);
            // Snap down/up up to 4 blocks to find solid ground
            for (int dy = 3; dy >= -4; dy--) {
                BlockPos check = candidate.offset(0, dy, 0);
                if (this.level().getBlockState(check.below()).isSolid() && this.level().isEmptyBlock(check)) {
                    return check;
                }
            }
            return target.blockPosition();
        }
        return this.blockPosition();
    }

    private void prepareEruptions(ServerLevel level, LivingEntity target) {
        pendingEruptions.clear();
        for (Player p : level.getEntitiesOfClass(Player.class, this.getBoundingBox().inflate(28.0))) {
            if (!p.isSpectator()) {
                pendingEruptions.add(p.blockPosition());
            }
        }
        if (pendingEruptions.isEmpty()) {
            pendingEruptions.add(target.blockPosition());
        }
    }

    private void damagePlayersInRadius(ServerLevel level, Vec3 center, double radius, float damage) {
        AABB box = new AABB(center.x - radius, center.y - 1.5, center.z - radius,
                center.x + radius, center.y + 3.0, center.z + radius);
        for (Player player : level.getEntitiesOfClass(Player.class, box)) {
            if (!player.isSpectator() && player.isAlive()) {
                player.hurt(this.damageSources().mobAttack(this), damage);
            }
        }
    }

    @Override
    public boolean isInvulnerableTo(DamageSource source) {
        if (source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            return false;
        }
        if (source.is(DamageTypes.IN_WALL) || source.is(DamageTypes.CRAMMING)
                || source.is(DamageTypes.FALL) || source.is(DamageTypes.DROWN)) {
            return true;
        }
        if (isSubmerged() || getActionState() == STATE_BURROW) {
            return true;
        }
        return super.isInvulnerableTo(source);
    }

    public boolean hurtFromPart(VermilionPartEntity part, DamageSource source, float amount) {
        if (isInvulnerableTo(source)) {
            return false;
        }
        float adjusted = (isCoreExposed() && part.isWeakPoint) ? amount * 1.5F : amount;
        return super.hurt(source, adjusted);
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (isInvulnerableTo(source)) {
            return false;
        }
        boolean hit = super.hurt(source, amount);
        if (hit && !this.level().isClientSide()) {
            this.triggerAnim("hurt", "hurt");
        }
        return hit;
    }

    @Override
    public void die(DamageSource damageSource) {
        super.die(damageSource);
        if (this.level() instanceof ServerLevel serverLevel) {
            this.bossEvent.setProgress(0.0F);
            this.bossEvent.removeAllPlayers();
            CrimsonNestManager.onVermilionDefeated(serverLevel, this);
        }
    }

    private void updateSegmentPositions() {
        double yawRad = this.yBodyRot * Mth.DEG_TO_RAD;
        double forwardX = -Math.sin(yawRad);
        double forwardZ = Math.cos(yawRad);

        Vec3 headPos = this.position().add(forwardX * 1.15, 0.4, forwardZ * 1.15);
        this.headPart.setPos(headPos);

        if (segmentTrail[0] == null) {
            for (int i = 0; i < segmentTrail.length; i++) {
                segmentTrail[i] = this.position().add(-forwardX * (i * 0.78), 0.25, -forwardZ * (i * 0.78));
            }
        }
        segmentTrail[0] = this.position();
        for (int i = 1; i < segmentTrail.length; i++) {
            Vec3 prev = segmentTrail[i - 1];
            Vec3 cur = segmentTrail[i];
            Vec3 dir = cur.subtract(prev);
            double dist = dir.length();
            if (dist > 0.001) {
                segmentTrail[i] = prev.add(dir.scale(0.78 / dist));
            }
        }
        for (int i = 0; i < this.bodyParts.length; i++) {
            this.bodyParts[i].setPos(segmentTrail[i + 1]);
        }
    }

    private void spawnClientParticles() {
        if (isSubmerged()) {
            BlockPos target = getEmergeTarget();
            double cx = (target.equals(BlockPos.ZERO) ? this.getX() : target.getX() + 0.5);
            double cy = (target.equals(BlockPos.ZERO) ? this.getY() : target.getY()) + 0.12;
            double cz = (target.equals(BlockPos.ZERO) ? this.getZ() : target.getZ() + 0.5);
            double radius = 2.4;
            for (int i = 0; i < 6; i++) {
                double angle = (this.tickCount * 0.25) + (i * Math.PI / 3.0);
                double px = cx + Math.cos(angle) * radius;
                double pz = cz + Math.sin(angle) * radius;
                this.level().addParticle(CRIMSON_SPARK, px, cy, pz, 0.0, 0.08, 0.0);
            }
            this.level().addParticle(CRIMSON_SPARK,
                    cx + (this.random.nextDouble() - 0.5) * 1.1,
                    cy + 0.2,
                    cz + (this.random.nextDouble() - 0.5) * 1.1,
                    0.0, 0.14, 0.0);
        } else if (getActionState() == STATE_RESONANCE) {
            this.level().addParticle(CRIMSON_SPARK,
                    this.getX() + (this.random.nextDouble() - 0.5) * 2.0,
                    this.getY() + 0.4,
                    this.getZ() + (this.random.nextDouble() - 0.5) * 2.0,
                    0.0, 0.06, 0.0);
        }
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("EncounterId", encounterId);
        tag.putLong("NestOrigin", nestOrigin.asLong());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.encounterId = tag.contains("EncounterId") ? tag.getInt("EncounterId") : -1;
        this.nestOrigin = tag.contains("NestOrigin") ? BlockPos.of(tag.getLong("NestOrigin")) : BlockPos.ZERO;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return ModSounds.VERMILION_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.VERMILION_DEATH.get();
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "locomotion", 4, state -> {
            if (this.isDeadOrDying()) {
                return state.setAndContinue(ANIM_DEATH);
            }
            int action = getActionState();
            if (action == STATE_EMERGE || action == STATE_BURROW || action == STATE_RESONANCE) {
                return PlayState.STOP;
            }
            return state.setAndContinue(state.isMoving() ? ANIM_SLITHER : ANIM_IDLE);
        }));
        controllers.add(new AnimationController<>(this, "action", 2, state -> {
            if (this.isDeadOrDying()) {
                return PlayState.STOP;
            }
            return switch (getActionState()) {
                case STATE_EMERGE -> state.setAndContinue(ANIM_EMERGE);
                case STATE_BURROW -> state.setAndContinue(ANIM_BURROW);
                case STATE_BITE -> state.setAndContinue(ANIM_BITE);
                case STATE_CHARGE -> state.setAndContinue(ANIM_CHARGE);
                case STATE_RESONANCE -> state.setAndContinue(ANIM_RESONANCE);
                case STATE_EXPOSE_CORE -> state.setAndContinue(ANIM_EXPOSE_CORE);
                default -> PlayState.STOP;
            };
        }));
        controllers.add(new AnimationController<>(this, "hurt", 2, state -> PlayState.STOP)
                .triggerableAnim("hurt", ANIM_HURT));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }
}
