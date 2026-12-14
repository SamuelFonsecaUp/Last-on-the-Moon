package com.samtche.lastonthemoon.client;

import com.samtche.lastonthemoon.LunaDesolate;
import com.samtche.lastonthemoon.registry.ModAttachments;
import com.samtche.lastonthemoon.worldgen.ModWorldGen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.Sound;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.client.sounds.WeighedSoundEvents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.sound.PlaySoundEvent;
import org.jetbrains.annotations.Nullable;

/**
 * Hard Sci-Fi Vacuum Acoustics:
 * When the player is on the Moon outside a pressurized room, world/ambient/block/hostile sounds
 * are attenuated and muffled (conducted weakly through suit/ground), while UI and internal suit alerts stay crisp.
 */
@EventBusSubscriber(modid = LunaDesolate.MODID, value = Dist.CLIENT)
public final class VacuumAcousticsHandler {
    private VacuumAcousticsHandler() {
    }

    @SubscribeEvent
    public static void onPlaySound(PlaySoundEvent event) {
        if (!ModClientConfig.vacuumAcoustics()) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        Player player = mc.player;
        SoundInstance original = event.getSound();
        if (player == null || original == null) {
            return;
        }
        boolean isOnMoon = com.samtche.lastonthemoon.world.atmosphere.LunarEnvironmentHelper.isMoon(player.level());
        if (!isOnMoon || player.getData(ModAttachments.IN_PRESSURIZED_AREA)) {
            return;
        }

        SoundSource source = original.getSource();
        if (source == SoundSource.MASTER || source == SoundSource.MUSIC
                || source == SoundSource.VOICE || source == SoundSource.PLAYERS) {
            return;
        }
        event.setSound(new MuffledVacuumSound(original));
    }

    private static final class MuffledVacuumSound implements SoundInstance {
        private final SoundInstance delegate;

        private MuffledVacuumSound(SoundInstance delegate) {
            this.delegate = delegate;
        }

        @Override
        public ResourceLocation getLocation() {
            return delegate.getLocation();
        }

        @Nullable
        @Override
        public WeighedSoundEvents resolve(SoundManager manager) {
            return delegate.resolve(manager);
        }

        @Override
        public Sound getSound() {
            return delegate.getSound();
        }

        @Override
        public SoundSource getSource() {
            return delegate.getSource();
        }

        @Override
        public boolean isLooping() {
            return delegate.isLooping();
        }

        @Override
        public boolean isRelative() {
            return delegate.isRelative();
        }

        @Override
        public int getDelay() {
            return delegate.getDelay();
        }

        @Override
        public float getVolume() {
            return delegate.getVolume() * 0.18F;
        }

        @Override
        public float getPitch() {
            return delegate.getPitch() * 0.72F;
        }

        @Override
        public double getX() {
            return delegate.getX();
        }

        @Override
        public double getY() {
            return delegate.getY();
        }

        @Override
        public double getZ() {
            return delegate.getZ();
        }

        @Override
        public Attenuation getAttenuation() {
            return delegate.getAttenuation();
        }
    }
}
