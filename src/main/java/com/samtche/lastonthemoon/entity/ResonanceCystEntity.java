package com.samtche.lastonthemoon.entity;

import com.samtche.lastonthemoon.LunaDesolate;
import com.samtche.lastonthemoon.registry.ModAttachments;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.phys.AABB;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.PlayState;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

import java.util.List;

/**
 * Semi-static sentinel anchored to corrupted lunar ground.
 * Emits sonic interference pulses when unprotected players approach,
 * scrambling their oxygen HUD and alerting nearby corruption mobs.
 */
public class ResonanceCystEntity extends Monster implements GeoEntity {
    public static final TagKey<Item> INTERFERENCE_SHIELD_ARMOR = TagKey.create(
            Registries.ITEM,
            ResourceLocation.fromNamespaceAndPath(LunaDesolate.MODID, "interference_shield_armor")
    );

    private static final RawAnimation IDLE_ANIM = RawAnimation.begin().thenLoop("animation.resonance_cyst.idle");
    private static final RawAnimation MOVE_ANIM = RawAnimation.begin().thenLoop("animation.resonance_cyst.move");
    private static final RawAnimation PULSE_ANIM = RawAnimation.begin().thenPlay("animation.resonance_cyst.pulse");

    private static final double PULSE_RADIUS = 12.0;
    private static final double ALERT_RADIUS = 24.0;
    private static final int PULSE_INTERVAL_TICKS = 40;

    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    public ResonanceCystEntity(EntityType<? extends Monster> entityType, Level level) {
        super(entityType, level);
        this.xpReward = 15;
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "ambient", 0, state -> state.setAndContinue(IDLE_ANIM)));
        controllers.add(new AnimationController<>(this, "tendrils", 6, state ->
                state.isMoving() ? state.setAndContinue(MOVE_ANIM) : PlayState.STOP));
        controllers.add(new AnimationController<>(this, "pulseController", 2, state -> PlayState.STOP)
                .triggerableAnim("pulse", PULSE_ANIM));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 55.0)
                .add(Attributes.MOVEMENT_SPEED, 0.12)
                .add(Attributes.ATTACK_DAMAGE, 4.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.85)
                .add(Attributes.ARMOR, 8.0)
                .add(Attributes.FOLLOW_RANGE, 20.0);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(1, new FloatGoal(this));
        goalSelector.addGoal(2, new MeleeAttackGoal(this, 0.9, false));
        goalSelector.addGoal(3, new WaterAvoidingRandomStrollGoal(this, 0.7));
        goalSelector.addGoal(4, new LookAtPlayerGoal(this, Player.class, 12.0F));

        targetSelector.addGoal(1, new HurtByTargetGoal(this));
        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide() || !isAlive()) {
            return;
        }
        if (tickCount % PULSE_INTERVAL_TICKS != 0) {
            return;
        }

        AABB pulseBox = getBoundingBox().inflate(PULSE_RADIUS);
        List<Player> players = level().getEntitiesOfClass(Player.class, pulseBox,
                p -> p.isAlive() && !p.isCreative() && !p.isSpectator());

        if (players.isEmpty()) {
            return;
        }

        Player targetPlayer = null;
        for (Player player : players) {
            if (!hasTier2Protection(player)) {
                player.setData(ModAttachments.SONIC_INTERFERENCE, 60);
                if (targetPlayer == null) {
                    targetPlayer = player;
                }
            }
        }
        triggerAnim("pulseController", "pulse");

        if (targetPlayer != null && level() instanceof ServerLevel serverLevel) {
            emitSonicPulse(serverLevel);
            alertNearbyCorruptionMobs(serverLevel, targetPlayer);
        }
    }

    private void emitSonicPulse(ServerLevel serverLevel) {
        playSound(SoundEvents.SCULK_SENSOR_HIT, 1.1F, 0.7F);
        serverLevel.sendParticles(ParticleTypes.SCULK_SOUL, getX(), getY() + 1.2, getZ(), 10, 0.8, 0.4, 0.8, 0.04);
        serverLevel.sendParticles(ParticleTypes.END_ROD, getX(), getY() + 1.5, getZ(), 8, 1.2, 0.3, 1.2, 0.03);
    }

    private void alertNearbyCorruptionMobs(ServerLevel serverLevel, Player target) {
        AABB alertBox = getBoundingBox().inflate(ALERT_RADIUS);
        List<LunarCrawlerEntity> crawlers = serverLevel.getEntitiesOfClass(LunarCrawlerEntity.class, alertBox);
        for (LunarCrawlerEntity crawler : crawlers) {
            if (crawler.getTarget() == null) {
                crawler.setTarget(target);
            }
            crawler.getNavigation().moveTo(target, 1.15);
        }
    }

    private boolean hasTier2Protection(Player player) {
        ItemStack chest = player.getItemBySlot(EquipmentSlot.CHEST);
        ItemStack head = player.getItemBySlot(EquipmentSlot.HEAD);
        return chest.is(INTERFERENCE_SHIELD_ARMOR) && head.is(INTERFERENCE_SHIELD_ARMOR);
    }

    public static boolean checkCystSpawnRules(EntityType<ResonanceCystEntity> type, ServerLevelAccessor level,
                                              MobSpawnType spawnType, BlockPos pos, RandomSource random) {
        return checkMonsterSpawnRules(type, level, spawnType, pos, random);
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.AMETHYST_BLOCK_CHIME;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return SoundEvents.AMETHYST_BLOCK_BREAK;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.GLASS_BREAK;
    }
}
