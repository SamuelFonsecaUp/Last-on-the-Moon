package com.samtche.lastonthemoon.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.core.particles.SimpleParticleType;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

/**
 * Animated 16-frame pressurized red-orange steam jet particle for corrupted geysers.
 */
@OnlyIn(Dist.CLIENT)
public class CorruptedGeyserSteamParticle extends TextureSheetParticle {
    private final SpriteSet sprites;

    protected CorruptedGeyserSteamParticle(ClientLevel level, double x, double y, double z,
                                           double xd, double yd, double zd, SpriteSet sprites) {
        super(level, x, y, z, xd, yd, zd);
        this.sprites = sprites;
        this.xd = xd;
        this.yd = yd;
        this.zd = zd;
        this.gravity = -0.025F;
        this.friction = 0.95F;
        this.lifetime = 26 + this.random.nextInt(12);
        this.quadSize = 0.18F + this.random.nextFloat() * 0.10F;
        this.setSpriteFromAge(this.sprites);
    }

    @Override
    public void tick() {
        super.tick();
        this.setSpriteFromAge(this.sprites);
        this.quadSize *= 1.022F;
        this.xd += (this.random.nextFloat() - 0.5F) * 0.005F;
        this.zd += (this.random.nextFloat() - 0.5F) * 0.005F;
    }

    @Override
    public int getLightColor(float partialTick) {
        return LightTexture.FULL_BRIGHT;
    }

    @Override
    public ParticleRenderType getRenderType() {
        return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
    }

    @OnlyIn(Dist.CLIENT)
    public static class Provider implements ParticleProvider<SimpleParticleType> {
        private final SpriteSet sprites;

        public Provider(SpriteSet sprites) {
            this.sprites = sprites;
        }

        @Override
        public Particle createParticle(SimpleParticleType type, ClientLevel level,
                                       double x, double y, double z,
                                       double xd, double yd, double zd) {
            return new CorruptedGeyserSteamParticle(level, x, y, z, xd, yd, zd, this.sprites);
        }
    }
}
