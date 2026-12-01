package dev.mythlings.core;

/**
 * One custom attack particle, described as pure data. The client turns each spec into a real particle; all positions are computed
 * analytically from the particle's age by {@link FxMotion}, so every client in a multiplayer game sees exactly the same effect.
 * Motion parameters (p1..p3, vx..vz) mean different things per {@link FxMotion}; see that enum.
 */
public final class FxSpec {
    public String kind = "glow";
    public FxMotion motion = FxMotion.DRIFT;
    public int delay = 0, life = 20;
    public double x, y, z, vx, vy, vz, p1 = 1, p2 = 0, p3 = 0;
    public float size0 = 0.3f, size1 = 0.3f, alpha = 1f, fadeIn = 0.12f, fadeOut = 0.4f, spin = 0f;
    public int rgb = 0xFFFFFF;
    /** Filler specs are decoration: dropped first when the effect exceeds its particle budget or the player is far away. */
    public boolean filler = false;
    /** Fixed starting rotation (radians); NaN = derive one from the spec. Used to align ground cracks with their direction. */
    public float roll0 = Float.NaN;
    /** Second colour (-1 = none): the particle's colour glides from {@link #rgb} to this over its life (white-hot -> flame -> smoke). */
    public int rgb2 = -1;
    /** 0..1: how hard the size overshoots in its first third of life (a punchy "pop"); 0 = smooth growth. */
    public float pop = 0f;
    /** 0..1: how much the brightness flickers (fire, lightning, damaged energy). */
    public float flicker = 0f;
    /** The sprite rotates to point along its own direction of travel (bolts, icicles, slashes, streaks). */
    public boolean align = false;

    public FxSpec kind(String k) { kind = k; return this; }
    public FxSpec motion(FxMotion m) { motion = m; return this; }
    public FxSpec pos(double x, double y, double z) { this.x = x; this.y = y; this.z = z; return this; }
    public FxSpec vel(double x, double y, double z) { vx = x; vy = y; vz = z; return this; }
    public FxSpec par(double a, double b, double c) { p1 = a; p2 = b; p3 = c; return this; }
    public FxSpec size(float a, float b) { size0 = a; size1 = b; return this; }
    public FxSpec life(int n) { life = Math.max(1, n); return this; }
    public FxSpec delay(int n) { delay = Math.max(0, n); return this; }
    public FxSpec color(int c) { rgb = c & 0xFFFFFF; return this; }
    public FxSpec spin(float s) { spin = s; return this; }
    public FxSpec fade(float in, float out) { fadeIn = in; fadeOut = out; return this; }
    public FxSpec alpha(float a) { alpha = a; return this; }
    public FxSpec filler() { filler = true; return this; }
    public FxSpec roll(double r) { roll0 = (float) r; return this; }
    public FxSpec to(int c) { rgb2 = c & 0xFFFFFF; return this; }
    public FxSpec pop(float p) { pop = p; return this; }
    public FxSpec flicker(float f) { flicker = f; return this; }
    public FxSpec align() { align = true; return this; }

    /** Colour at life fraction u (0..1): a smooth blend from rgb to rgb2 when a second colour is set. */
    public int colorAt(double u) { return rgb2 < 0 ? rgb : FxTheme.mix(rgb, rgb2, u * u * (3 - 2 * u)); }
    /** Size at life fraction u: smooth size0 -> size1, with an optional overshoot ("pop") early on. */
    public float sizeAt(double u) {
        double e = u * u * (3 - 2 * u), v = size0 + (size1 - size0) * e;
        if (pop > 0) v *= 1 + pop * Math.sin(Math.PI * Math.min(1.0, u * 3.0)) * (1 - u);
        return (float) v;
    }
    /** Alpha at life fraction u including fade in/out and flicker; age/seed only matter for the flicker. */
    public float alphaAt(double u, int age) {
        double fin = fadeIn <= 0 ? 1 : Math.min(1, u / fadeIn), fout = fadeOut <= 0 ? 1 : Math.min(1, (1 - u) / fadeOut);
        double a = alpha * Math.max(0, Math.min(fin, fout));
        if (flicker > 0) a *= 1 - flicker * (0.5 + 0.5 * Math.sin(age * 2.3 + p1 * 5.0 + x * 3.0 + z * 1.7));
        return (float) Math.max(0, Math.min(1, a));
    }
}
