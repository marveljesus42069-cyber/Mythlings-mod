package dev.mythlings.client;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.*;
import net.minecraft.core.particles.SimpleParticleType;

/**
 * Glowing animated particle used for the legendaries' motes and shockwave rings. Fullbright, fades out, cycles through its 4 frames.
 * A ring grows several times its size over its life (an expanding shockwave); a mote drifts and shrinks.
 */
public class MythParticle extends SingleQuadParticle {
    private final SpriteSet sprites;
    private final boolean ring;
    private final float baseSize;

    MythParticle(ClientLevel level, double x, double y, double z, double vx, double vy, double vz, SpriteSet sprites, boolean ring) {
        super(level, x, y, z, vx, vy, vz, sprites.first());
        this.sprites = sprites; this.ring = ring;
        this.xd = vx; this.yd = vy; this.zd = vz;
        this.lifetime = ring ? 22 : 24 + random.nextInt(16);
        this.baseSize = ring ? 0.5f : 0.12f + random.nextFloat() * 0.08f;
        this.quadSize = baseSize;
        this.friction = ring ? 1.0f : 0.94f;
        this.gravity = 0.0f;
        this.hasPhysics = false;
        setSpriteFromAge(sprites);
    }

    @Override public void tick() {
        super.tick();
        float u = age / (float) lifetime;
        quadSize = ring ? baseSize * (1.0f + 7.0f * u) : baseSize * (1.0f - 0.5f * u);
        this.alpha = ring ? 1.0f - u : (u < 0.8f ? 1.0f : (1.0f - u) * 5f);
        setSpriteFromAge(sprites);
    }

    @Override protected int getLightCoords(float partialTick) { return 0xF000F0; }   // fullbright
    @Override public SingleQuadParticle.Layer getLayer() { return SingleQuadParticle.Layer.TRANSLUCENT; }

    public record Provider(SpriteSet sprites, boolean ring) implements ParticleProvider<SimpleParticleType> {
        @Override public Particle createParticle(SimpleParticleType type, ClientLevel level, double x, double y, double z, double vx, double vy, double vz, net.minecraft.util.RandomSource rnd) {
            return new MythParticle(level, x, y, z, vx, vy, vz, sprites, ring);
        }
    }
}
