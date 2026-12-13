package com.samtche.lastonthemoon.entity;

import com.samtche.lastonthemoon.registry.ModAttachments;
import com.samtche.lastonthemoon.registry.ModBlocks;
import com.samtche.lastonthemoon.registry.ModEntities;
import com.samtche.lastonthemoon.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.FlyingAnimal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;
import java.util.List;

/**
 * Passive bioluminescent flying moth native to the Subterranean Lunar Forest.
 * Pollinates lunar moss & selenite flora, releasing cyan oxygen-restoring spores.
 */
public class SeleneMothEntity extends Animal implements FlyingAnimal {
    private static final int MAX_LUNG_OXYGEN = 6000;

    public SeleneMothEntity(EntityType<? extends Animal> entityType, Level level) {
        super(entityType, level);
        this.moveControl = new FlyingMoveControl(this, 20, true);
        this.setNoGravity(true);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Animal.createLivingAttributes()
                .add(Attributes.MAX_HEALTH, 8.0D)
                .add(Attributes.FLYING_SPEED, 0.55F)
                .add(Attributes.MOVEMENT_SPEED, 0.25F)
                .add(Attributes.FOLLOW_RANGE, 16.0D);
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
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new PanicGoal(this, 1.4D));
        this.goalSelector.addGoal(2, new BreedGoal(this, 1.0D));
        this.goalSelector.addGoal(3, new TemptGoal(this, 1.15D, Ingredient.of(ModItems.LUNAR_QUARTZ_CRYSTAL.get()), false));
        this.goalSelector.addGoal(4, new PollinateLunarFloraGoal(this));
        this.goalSelector.addGoal(5, new WaterAvoidingRandomFlyingGoal(this, 1.0D));
        this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 6.0F));
        this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));
    }

    @Override
    public boolean isFood(ItemStack stack) {
        return stack.is(ModItems.LUNAR_QUARTZ_CRYSTAL.get());
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
        return ModEntities.SELENE_MOTH.get().create(level);
    }

    @Override
    public boolean isFlying() {
        return !this.onGround();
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
        if (!this.level().isClientSide && this.getDeltaMovement().lengthSqr() < 0.002) {
            double bob = Math.sin(this.tickCount * 0.14) * 0.012;
            this.setDeltaMovement(this.getDeltaMovement().x, bob, this.getDeltaMovement().z);
        }
    }

    public float getWingFlapAngle(float ageInTicks) {
        float speed = this.onGround() ? 0.08F : 0.65F;
        float amplitude = this.onGround() ? 0.06F : 0.55F;
        return net.minecraft.util.Mth.sin(ageInTicks * speed) * amplitude;
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (this.level().isClientSide && !this.onGround()) {
            float prevSin = net.minecraft.util.Mth.sin((this.tickCount - 1) * 0.65F);
            float currSin = net.minecraft.util.Mth.sin(this.tickCount * 0.65F);

            if (prevSin >= 0.0F && currSin < 0.0F) {
                float yawRad = this.yBodyRot * net.minecraft.util.Mth.DEG_TO_RAD;
                double rightX = Math.cos(yawRad);
                double rightZ = Math.sin(yawRad);

                for (int side : new int[]{-1, 1}) {
                    double wingOffset = side * (0.38 + this.random.nextDouble() * 0.14);
                    double px = this.getX() + rightX * wingOffset;
                    double py = this.getY() + 0.32 + (this.random.nextDouble() - 0.5) * 0.08;
                    double pz = this.getZ() + rightZ * wingOffset;

                    double vx = rightX * side * 0.025 + (this.random.nextDouble() - 0.5) * 0.015;
                    double vy = -0.02 - this.random.nextDouble() * 0.015;
                    double vz = rightZ * side * 0.025 + (this.random.nextDouble() - 0.5) * 0.015;

                    this.level().addParticle(
                            com.samtche.lastonthemoon.registry.ModParticles.SELENITE_SPORE.get(),
                            px, py, pz, vx, vy, vz
                    );
                }
            }
        }
    }

    @Nullable
    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.ALLAY_AMBIENT_WITHOUT_ITEM;
    }

    @Override
    protected float getSoundVolume() {
        return 0.35F;
    }

    public static boolean checkMothSpawnRules(EntityType<SeleneMothEntity> type, LevelAccessor level,
                                              MobSpawnType spawnType, BlockPos pos, RandomSource random) {
        BlockState below = level.getBlockState(pos.below());
        return below.is(ModBlocks.LUNAR_MOSS.get())
                || below.is(ModBlocks.SELENITE_SOIL.get())
                || level.getMaxLocalRawBrightness(pos) >= 4;
    }

    private static class PollinateLunarFloraGoal extends Goal {
        private final SeleneMothEntity moth;
        private BlockPos targetPos;
        private int hoverTicks;
        private int cooldown;

        PollinateLunarFloraGoal(SeleneMothEntity moth) {
            this.moth = moth;
            this.setFlags(EnumSet.of(Flag.MOVE));
        }

        @Override
        public boolean canUse() {
            if (cooldown > 0) {
                cooldown--;
                return false;
            }
            targetPos = findNearbyFlora();
            return targetPos != null;
        }

        @Override
        public boolean canContinueToUse() {
            return targetPos != null && hoverTicks < 60 && moth.level().isLoaded(targetPos);
        }

        @Override
        public void start() {
            hoverTicks = 0;
            if (targetPos != null) {
                moth.getNavigation().moveTo(targetPos.getX() + 0.5, targetPos.getY() + 1.1, targetPos.getZ() + 0.5, 1.1D);
            }
        }

        @Override
        public void stop() {
            targetPos = null;
            hoverTicks = 0;
            cooldown = 160;
        }

        @Override
        public void tick() {
            if (targetPos == null) return;
            Vec3 center = Vec3.atCenterOf(targetPos).add(0, 0.9, 0);
            if (moth.position().distanceToSqr(center) > 2.2) {
                if (moth.tickCount % 10 == 0) {
                    moth.getNavigation().moveTo(center.x, center.y, center.z, 1.1D);
                }
                return;
            }

            hoverTicks++;
            if (moth.level() instanceof ServerLevel serverLevel) {
                if (hoverTicks % 8 == 0) {
                    serverLevel.sendParticles(ParticleTypes.GLOW,
                            moth.getX(), moth.getY() + 0.2, moth.getZ(),
                            3, 0.25, 0.2, 0.25, 0.01);
                }
                if (hoverTicks == 60) {
                    // Restore +40 ticks of oxygen to nearby players
                    List<Player> players = serverLevel.getEntitiesOfClass(
                            Player.class, moth.getBoundingBox().inflate(5.0D));
                    for (Player player : players) {
                        int cur = player.getData(ModAttachments.PLAYER_OXYGEN);
                        player.setData(ModAttachments.PLAYER_OXYGEN, Math.min(MAX_LUNG_OXYGEN, cur + 40));
                    }
                    // Apply bonemeal-like growth to nearby bonemealable flora
                    BlockPos origin = moth.blockPosition();
                    for (BlockPos p : BlockPos.betweenClosed(origin.offset(-4, -2, -4), origin.offset(4, 2, 4))) {
                        BlockState st = serverLevel.getBlockState(p);
                        if (st.getBlock() instanceof BonemealableBlock bonemealable
                                && bonemealable.isValidBonemealTarget(serverLevel, p, st)
                                && serverLevel.random.nextInt(4) == 0) {
                            bonemealable.performBonemeal(serverLevel, serverLevel.random, p, st);
                            break;
                        }
                    }
                }
            }
        }

        @Nullable
        private BlockPos findNearbyFlora() {
            BlockPos origin = moth.blockPosition();
            for (int i = 0; i < 18; i++) {
                BlockPos check = origin.offset(
                        moth.random.nextInt(21) - 10,
                        moth.random.nextInt(9) - 4,
                        moth.random.nextInt(21) - 10
                );
                BlockState st = moth.level().getBlockState(check);
                if (st.is(ModBlocks.LUNAR_MOSS.get())
                        || st.is(ModBlocks.SELENITE_SOIL.get())
                        || st.is(ModBlocks.LUNAR_LEAVES.get())) {
                    return check;
                }
            }
            return null;
        }
    }
}
