package com.samtche.lastonthemoon.entity;

import com.samtche.lastonthemoon.registry.ModBlocks;
import com.samtche.lastonthemoon.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import org.joml.Vector3f;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

/**
 * Anorthosite Crawler (Tartaruga de Anortosito):
 * Rare passive lunar silica-grazer immune to Crimson Corruption.
 * Retracts into its armored shell when threatened, and can be brushed to harvest raw_lunar_quartz.
 */
public class AnorthositeTortoiseEntity extends PathfinderMob implements GeoEntity {
    private static final EntityDataAccessor<Boolean> RETRACTED =
            SynchedEntityData.defineId(AnorthositeTortoiseEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> HAS_CRYSTALS =
            SynchedEntityData.defineId(AnorthositeTortoiseEntity.class, EntityDataSerializers.BOOLEAN);

    private static final RawAnimation IDLE_ANIM = RawAnimation.begin().thenLoop("animation.anorthosite_tortoise.idle");
    private static final RawAnimation WALK_ANIM = RawAnimation.begin().thenLoop("animation.anorthosite_tortoise.walk");
    private static final RawAnimation RETRACT_ANIM = RawAnimation.begin().thenLoop("animation.anorthosite_tortoise.retract");

    private static final DustParticleOptions BLUE_CRYSTAL_PARTICLE =
            new DustParticleOptions(new Vector3f(0.25F, 0.82F, 1.0F), 0.75F);

    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    private int retractedTicks = 0;
    private int crystalRegrowTicks = 0;

    public AnorthositeTortoiseEntity(EntityType<? extends PathfinderMob> entityType, Level level) {
        super(entityType, level);
        this.xpReward = 8;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return PathfinderMob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 45.0)
                .add(Attributes.MOVEMENT_SPEED, 0.10)
                .add(Attributes.ARMOR, 12.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.85)
                .add(Attributes.FOLLOW_RANGE, 16.0);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(RETRACTED, false);
        builder.define(HAS_CRYSTALS, true);
    }

    public boolean isRetracted() {
        return entityData.get(RETRACTED);
    }

    public void setRetracted(boolean retracted) {
        entityData.set(RETRACTED, retracted);
    }

    public boolean hasCrystals() {
        return entityData.get(HAS_CRYSTALS);
    }

    public void setHasCrystals(boolean hasCrystals) {
        entityData.set(HAS_CRYSTALS, hasCrystals);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(1, new WaterAvoidingRandomStrollGoal(this, 0.85) {
            @Override
            public boolean canUse() {
                return !isRetracted() && super.canUse();
            }
        });
        goalSelector.addGoal(2, new LookAtPlayerGoal(this, Player.class, 8.0F));
        goalSelector.addGoal(3, new RandomLookAroundGoal(this));
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "main", 4, state -> {
            if (isRetracted()) {
                state.setControllerSpeed(1.0F);
                return state.setAndContinue(RETRACT_ANIM);
            }
            boolean walking = state.isMoving()
                    || getDeltaMovement().horizontalDistanceSqr() > 1.0E-5
                    || walkAnimation.speed() > 0.015F;
            state.setControllerSpeed(walking ? 0.70F : 1.0F);
            return state.setAndContinue(walking ? WALK_ANIM : IDLE_ANIM);
        }));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide()) {
            if (hasCrystals() && !isRetracted() && tickCount % 6 == 0) {
                double px = getX() + (random.nextDouble() - 0.5) * 1.1;
                double py = getY() + 0.95 + random.nextDouble() * 0.45;
                double pz = getZ() + (random.nextDouble() - 0.5) * 1.1;
                level().addParticle(BLUE_CRYSTAL_PARTICLE, px, py, pz, 0.0, 0.025, 0.0);
            }
            return;
        }
        if (retractedTicks > 0) {
            retractedTicks--;
            getNavigation().stop();
            if (retractedTicks == 0) {
                setRetracted(false);
            }
        }
        if (!hasCrystals()) {
            crystalRegrowTicks++;
            if (crystalRegrowTicks >= 2400) {
                crystalRegrowTicks = 0;
                setHasCrystals(true);
            }
        }
        // Repel nearby corrupted mobs every 10 ticks
        if (tickCount % 10 == 0) {
            for (net.minecraft.world.entity.monster.Monster mob : level().getEntitiesOfClass(
                    net.minecraft.world.entity.monster.Monster.class, getBoundingBox().inflate(9.0))) {
                if (mob instanceof LunarCrawlerEntity || mob instanceof CorruptedDrillDroneEntity) {
                    if (mob.getTarget() != null && mob.getTarget().distanceToSqr(this) < 100.0) {
                        mob.setTarget(null);
                    }
                }
            }
        }
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack held = player.getItemInHand(hand);
        if ((held.is(Items.BRUSH) || held.is(Items.SHEARS)) && hasCrystals()) {
            if (!level().isClientSide()) {
                setHasCrystals(false);
                crystalRegrowTicks = 0;
                int count = 1 + random.nextInt(2);
                spawnAtLocation(new ItemStack(ModItems.RAW_LUNAR_QUARTZ.get(), count));
                if (random.nextFloat() < 0.20F) {
                    spawnAtLocation(new ItemStack(ModItems.LUNAR_QUARTZ_CRYSTAL.get(), 1));
                }
                held.hurtAndBreak(1, player, player.getEquipmentSlotForItem(held));
                playSound(SoundEvents.BRUSH_GENERIC, 1.0F, 1.1F);
                playSound(SoundEvents.AMETHYST_BLOCK_CHIME, 0.8F, 1.2F);
                if (level() instanceof ServerLevel serverLevel) {
                    serverLevel.sendParticles(ParticleTypes.SNOWFLAKE, getX(), getY() + 1.1, getZ(),
                            10, 0.4, 0.25, 0.4, 0.02);
                }
            }
            return InteractionResult.sidedSuccess(level().isClientSide());
        }
        return super.mobInteract(player, hand);
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        // Immune to Crimson Corruption spikes/cactus and poison/wither
        if (source.is(DamageTypes.CACTUS) || source.is(DamageTypes.WITHER)
                || source.is(DamageTypes.MAGIC) || source.is(DamageTypeTags.IS_FREEZING)) {
            return false;
        }
        float finalAmount = isRetracted() ? amount * 0.25F : amount;
        boolean damaged = super.hurt(source, finalAmount);
        if (damaged && !level().isClientSide()) {
            setRetracted(true);
            retractedTicks = 120;
            playSound(SoundEvents.SHIELD_BLOCK, 0.8F, 0.7F);
        }
        return damaged;
    }

    @Override
    public boolean canBeAffected(MobEffectInstance effect) {
        if (effect.getEffect() == MobEffects.POISON || effect.getEffect() == MobEffects.WITHER) {
            return false;
        }
        return super.canBeAffected(effect);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("HasCrystals", hasCrystals());
        tag.putInt("CrystalRegrow", crystalRegrowTicks);
        tag.putInt("RetractedTicks", retractedTicks);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("HasCrystals")) {
            setHasCrystals(tag.getBoolean("HasCrystals"));
        }
        crystalRegrowTicks = tag.getInt("CrystalRegrow");
        retractedTicks = tag.getInt("RetractedTicks");
        setRetracted(retractedTicks > 0);
    }

    public static boolean checkTortoiseSpawnRules(EntityType<AnorthositeTortoiseEntity> type,
                                                  ServerLevelAccessor level, MobSpawnType spawnType,
                                                  BlockPos pos, RandomSource random) {
        BlockState below = level.getBlockState(pos.below());
        boolean validGround = below.is(ModBlocks.LUNAR_REGOLITH.get())
                || below.is(ModBlocks.CORRUPTED_REGOLITH.get())
                || below.is(ModBlocks.INFESTED_ANORTHOSITE.get())
                || below.is(ModBlocks.LUNAR_BASALT.get());
        return validGround && random.nextInt(12) == 0;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.TURTLE_AMBIENT_LAND;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.TURTLE_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.TURTLE_DEATH;
    }
}
