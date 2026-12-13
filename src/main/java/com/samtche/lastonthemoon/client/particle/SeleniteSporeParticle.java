package com.samtche.lastonthemoon.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.core.particles.SimpleParticleType;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

/**
 * Fullbright bioluminescent cyan spore shed by Selene Moths on each wing downstroke.
 */
@OnlyIn(Dist.CLIENT)
public class SeleniteSporeParticle extends TextureSheetParticle {
    protected SeleniteSporeParticle(ClientLevel level, double x, double y, double z,
                                    double xd, double yd, double zd, SpriteSet sprites) {
        super(level, x, y, z, xd, yd, zd);
        this.friction = 0.92F;
        this.gravity = -0.015F;
        this.xd = xd;
        this.yd = yd;
        this.zd = zd;
        this.quadSize = 0.09F + this.random.nextFloat() * 0.05F;
        this.lifetime = 22 + this.random.nextInt(14);
        this.setSpriteFromAge(sprites);
    }

    @Override
    public void tick() {
        super.tick();
        float lifeRatio = (float) this.age / (float) this.lifetime;
        this.alpha = 1.0F - (lifeRatio * lifeRatio);
        this.quadSize *= 0.97F;
    }

    @Override
    public int getLightColor(float partialTick) {
        return 15728880; // Fullbright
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
            return new SeleniteSporeParticle(level, x, y, z, xd, yd, zd, this.sprites);
        }
    }
}
