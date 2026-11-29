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
}
