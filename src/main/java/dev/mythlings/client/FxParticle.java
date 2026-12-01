package dev.mythlings.client;

import dev.mythlings.core.FxAlign;
import dev.mythlings.core.FxMotion;
import dev.mythlings.core.FxSpec;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.*;
import net.minecraft.core.particles.SimpleParticleType;

/**
 * One custom attack particle. Its position, size, fade and spin are all computed from its {@link FxSpec} and age (no per-tick state),
 * it is fullbright (except rock and armour plates), and it is counted so FxPlayer can enforce a global particle limit.
 */
public class FxParticle extends SingleQuadParticle {
    static int alive = 0;
    private final FxSpec spec; private final SpriteSet sprites; private final double[] tmp = new double[3];
    private final boolean lit;
    private boolean counted;

    FxParticle(ClientLevel level, FxSpec s, SpriteSet sprites) {
        super(level, s.x, s.y, s.z, 0, 0, 0, sprites.first());
        this.spec = s; this.sprites = sprites;
        this.lifetime = Math.max(1, s.life); this.hasPhysics = false; this.gravity = 0f; this.friction = 1f;
        this.xd = 0; this.yd = 0; this.zd = 0;
        this.quadSize = s.size0; this.alpha = 0f;
        this.rCol = ((s.rgb >> 16) & 255) / 255f; this.gCol = ((s.rgb >> 8) & 255) / 255f; this.bCol = (s.rgb & 255) / 255f;
        this.lit = !(s.kind.equals("chunk") || s.kind.equals("plate"));
        this.roll = (float) ((s.p1 * 7.0 + s.x * 3.0) % 6.283);
        if (!Float.isNaN(s.roll0)) this.roll = s.roll0;
        if (s.align) { float r = headingRoll(0); if (!Float.isNaN(r)) this.roll = r; }
        this.oRoll = this.roll;
        alive++; counted = true;
        setSpriteFromAge(sprites);
    }

    @Override public void tick() {
        this.xo = x; this.yo = y; this.zo = z; this.oRoll = roll;
        if (++age >= lifetime) { remove(); return; }
        FxMotion.pos(spec, age, tmp);
        setPos(tmp[0], tmp[1], tmp[2]);
        float u = age / (float) lifetime;
        quadSize = spec.sizeAt(u);
        alpha = spec.alphaAt(u, age);
        if (spec.rgb2 >= 0) { int c = spec.colorAt(u); rCol = ((c >> 16) & 255) / 255f; gCol = ((c >> 8) & 255) / 255f; bCol = (c & 255) / 255f; }
        if (spec.align) { float r = headingRoll(age); if (!Float.isNaN(r)) roll = r; } else roll += spec.spin;
        setSpriteFromAge(sprites);
    }

    /** Roll that makes the sprite point along its own direction of travel as seen from the local player's camera (see core/FxAlign). */
    private float headingRoll(int a) {
        net.minecraft.client.player.LocalPlayer p = net.minecraft.client.Minecraft.getInstance().player;
        if (p == null) return Float.NaN;
        double[] p0 = new double[3], p1 = new double[3];
        FxMotion.pos(spec, Math.max(0, a - 1), p0); FxMotion.pos(spec, Math.min(spec.life, a + 1), p1);
        return FxAlign.roll(p1[0] - p0[0], p1[1] - p0[1], p1[2] - p0[2], p.getYRot(), p.getXRot());
    }

    @Override public void remove() { super.remove(); if (counted) { counted = false; alive = Math.max(0, alive - 1); } }
    @Override protected int getLightCoords(float partialTick) { return lit ? 0xF000F0 : super.getLightCoords(partialTick); }
    @Override public SingleQuadParticle.Layer getLayer() { return SingleQuadParticle.Layer.TRANSLUCENT; }

    /** Used by the particle engine; the spec to build is handed over through {@link FxPlayer#next}. */
    public record Provider(SpriteSet sprites) implements ParticleProvider<SimpleParticleType> {
        @Override public Particle createParticle(SimpleParticleType type, ClientLevel level, double x, double y, double z, double vx, double vy, double vz, net.minecraft.util.RandomSource rnd) {
            FxSpec s = FxPlayer.next;
            if (s == null) s = new FxSpec().pos(x, y, z).life(12).size(0.2f, 0.02f).vel(vx, vy, vz).par(0.92, 0, 0);   // e.g. spawned by /particle: a small fading glow
            return new FxParticle(level, s, sprites);
        }
    }
}
