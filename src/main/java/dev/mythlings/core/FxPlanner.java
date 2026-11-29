package dev.mythlings.core;

import java.util.*;

/**
 * Turns an {@link FxEvent} into the list of custom particles that make up an attack visual. Pure Java (unit tested by FxTest).
 * Every ability style has its own charge-up, release and accent; legendary-only styles, legendary species, Mega and MAX all add
 * extra layers, and Shiny Mythlings throw hue-shifted attacks. The result is always capped (see {@link #cap}) and thinned with
 * distance, and decoration ("filler") is dropped before the parts that make the attack readable.
 */
public final class FxPlanner {
    private FxPlanner() {}

    /** Every particle sprite kind. Each has a registered particle type "fx_<kind>" and tools/attackfx.py draws its sprites. */
    public static final String[] KINDS = {"glow", "star", "spark", "ember", "drop", "bubble", "leaf", "wisp", "cog", "arc", "ring",
            "streak", "chunk", "flake", "shard", "rune", "plate", "swirl", "flare",
            "galaxy", "nebula", "void", "scale", "crack", "orb"};
    public static final int CAP_NORMAL = 150, CAP_LEGEND = 260, CAP_ULTIMATE = 400;

    /** 1 up close, tapering to 0 beyond 72 blocks. */
    public static double lod(double dist) {
        if (dist <= 28) return 1.0;
        if (dist <= 48) return 1.0 - 0.4 * (dist - 28) / 20.0;
        if (dist <= 72) return 0.6 - 0.3 * (dist - 48) / 24.0;
        return 0.0;
    }
    public static int cap(FxEvent e) {
        AnimStyle st = AnimStyle.values()[Math.max(0, Math.min(AnimStyle.values().length - 1, e.style()))];
        if (st.legendaryOnly) return CAP_ULTIMATE;
        return (e.has(FxEvent.LEGENDARY) || e.has(FxEvent.MEGA) || e.has(FxEvent.MAX)) ? CAP_LEGEND : CAP_NORMAL;
    }

    public static List<FxSpec> plan(FxEvent e, double camDist) {
        double lod = lod(camDist);
        if (lod <= 0) return List.of();
        Ctx c = new Ctx(e);
        switch (e.phase()) {
            case FxEvent.CHARGE -> charge(c);
            case FxEvent.RELEASE -> release(c);
            default -> accent(c);
        }
        return c.finish((int) Math.max(8, cap(e) * lod));
    }

    // ------------------------------------------------------------------ context
    static final class Ctx {
        final FxEvent e; final AnimStyle st; final Random rng; final FxTheme th;
        final int P, S, G; final double k; final double cm; final int tier;
        final double dx, dy, dz, dist, hx, hz;     // origin -> target
        final List<FxSpec> ess = new ArrayList<>(), fill = new ArrayList<>();
        final FxFlair.Family fam; final String[] motifs; final String sp;

        Ctx(FxEvent e) {
            this.e = e; this.st = AnimStyle.values()[Math.max(0, Math.min(AnimStyle.values().length - 1, e.style()))];
            this.rng = new Random(e.seed() * 2654435761L + e.phase());
            FxTheme t = FxTheme.of(MythType.values()[Math.max(0, Math.min(MythType.values().length - 1, e.type()))], e.species());
            this.th = t;
            this.sp = e.species() == null ? "" : e.species();
            this.fam = FxFlair.family(sp, t.type);
            this.motifs = FxFlair.motifs(fam, t.motifs);
            int p = t.primary, s = t.secondary, g = t.glow;
            if (e.has(FxEvent.SHINY)) { p = FxTheme.hueShift(p, 38); s = FxTheme.hueShift(s, 165); }
            if (e.has(FxEvent.MEGA)) { p = FxTheme.mix(p, g, 0.35); }
            if (e.has(FxEvent.MAX)) { s = FxTheme.mix(s, 0x201030, 0.35); }
            P = p; S = s; G = g;
            double form = e.has(FxEvent.MAX) ? 1.6 : e.has(FxEvent.MEGA) ? 1.25 : 1.0;
            double sc = Math.max(0.4, Math.min(6.0, e.scale()));
            k = Math.max(0.7, Math.min(3.2, (0.6 + 0.4 * sc) * form * (e.has(FxEvent.LEGENDARY) ? 1.15 : 1.0)));
            tier = st.legendaryOnly ? 3 : (e.has(FxEvent.LEGENDARY) || e.has(FxEvent.MEGA) || e.has(FxEvent.MAX)) ? 2 : 1;
            cm = tier == 3 ? 2.2 : tier == 2 ? 1.5 : 1.0;
            dx = e.tx() - e.ox(); dy = e.ty() - e.oy(); dz = e.tz() - e.oz();
            dist = Math.sqrt(dx * dx + dy * dy + dz * dz);
            double h = Math.sqrt(dx * dx + dz * dz);
            hx = h > 1e-6 ? dx / h : 0; hz = h > 1e-6 ? dz / h : 1;
        }
        FxSpec add(FxSpec s) { ess.add(s); return s; }
        FxSpec fill(FxSpec s) { s.filler = true; fill.add(s); return s; }
        String motif(int i) { return motifs[Math.floorMod(i, motifs.length)]; }
        double rr(double a, double b) { return a + rng.nextDouble() * (b - a); }
        int n(double base) { return Math.max(1, (int) Math.round(base * cm)); }
        FxSpec mk(String kind, double x, double y, double z, int life, int color) { return new FxSpec().kind(kind).pos(x, y, z).life(life).color(color); }

        /** Final safety clamp: no particle may be absurdly big, long-lived or late, whatever an effect asked for. */
        private static FxSpec sane(FxSpec f) {
            f.size0 = Math.min(f.size0, 11f); f.size1 = Math.min(f.size1, 11f); f.life = Math.min(f.life, 60); f.delay = Math.min(f.delay, 40);
            return f;
        }
        List<FxSpec> finish(int allowed) {
            ess.forEach(Ctx::sane); fill.forEach(Ctx::sane);
            List<FxSpec> out = new ArrayList<>();
            if (ess.size() >= allowed) { out.addAll(ess.subList(0, allowed)); return out; }
            out.addAll(ess);
            int room = allowed - ess.size();
            if (fill.size() <= room) out.addAll(fill);
            else { double stride = fill.size() / (double) room; for (int i = 0; i < room; i++) out.add(fill.get((int) (i * stride))); }
            return out;
        }
    }

    static double sumPow(double drag, int age) { return Math.abs(1 - drag) < 1e-6 ? age : (1 - Math.pow(drag, age)) / (1 - drag); }

    // ------------------------------------------------------------------ building blocks
    /** A bright two-layer flash: coloured halo + white-hot core. */
    static void flash(Ctx c, double x, double y, double z, double size, int life, int delay) {
        c.add(c.mk("glow", x, y, z, life, c.P).size((float) (size * 0.5), (float) (size * 1.2)).alpha(0.85f).delay(delay).fade(0.05f, 0.7f));
        c.add(c.mk("glow", x, y, z, Math.max(2, life - 2), c.G).size((float) (size * 0.3), (float) (size * 0.7)).delay(delay).fade(0.05f, 0.8f));
    }
    /** A billboard shockwave ring sprite that swells to {@code radius}. */
    static void ringSprite(Ctx c, double x, double y, double z, double radius, int life, int color, int delay) {
        c.add(c.mk("ring", x, y, z, life, color).size((float) (radius * 0.12), (float) radius).delay(delay).fade(0.04f, 0.65f).spin(0.03f));
    }
    /** A ring of particles racing outward along the ground to {@code radius}. */
    static void ringParticles(Ctx c, double x, double y, double z, double radius, int life, int count, int color, String kind, double size, int delay, boolean filler) {
        double drag = 0.88, sp = radius / sumPow(drag, life);
        for (int i = 0; i < count; i++) {
            double a = (i + c.rng.nextDouble() * 0.6) / count * Math.PI * 2;
            FxSpec s = c.mk(kind, x, y, z, life, color).motion(FxMotion.RADIAL).par(a, drag, 0).vel(sp, 0, 0).size((float) size, (float) (size * 0.25)).delay(delay).fade(0.05f, 0.5f);
            s.vy = 0.004;
            if (filler) c.fill(s); else c.add(s);
        }
    }
    /** Fibonacci-sphere burst of fragments. */
    static void sphereBurst(Ctx c, double x, double y, double z, int count, double speed, int life, double gravity, double drag, int color, boolean motifKinds, int delay, double size) {
        double ga = Math.PI * (3 - Math.sqrt(5));
        for (int i = 0; i < count; i++) {
            double yy = 1 - (i + 0.5) / count * 2, r = Math.sqrt(Math.max(0, 1 - yy * yy)), a = i * ga + c.rng.nextDouble() * 0.4;
            double sp = speed * c.rr(0.6, 1.2);
            FxSpec s = c.mk(motifKinds ? c.motif(i) : "glow", x, y, z, (int) (life * c.rr(0.75, 1.15)), i % 3 == 0 ? c.S : c.P)
                    .vel(Math.cos(a) * r * sp, yy * sp, Math.sin(a) * r * sp).par(drag, gravity, 0).size((float) (size * c.rr(0.8, 1.3)), 0.02f).delay(delay).fade(0.05f, 0.5f);
            if (i % 4 == 3) c.fill(s); else c.add(s);
        }
    }
    static void impact(Ctx c, double x, double y, double z, int delay, double strength) {
        double k = c.k * strength;
        flash(c, x, y, z, 1.0 * k, 8, delay);
        ringSprite(c, x, y, z, 1.6 * k + 0.4, 10, c.S, delay);
        ringParticles(c, x, y - 0.2, z, 1.4 * k, 10, c.n(14), c.P, "glow", 0.16 * k, delay, false);
        sphereBurst(c, x, y, z, c.n(12), 0.28 * strength, 16, 0.02, 0.9, 0, true, delay, 0.2 * k);
        for (int i = 0; i < c.n(4); i++)
            c.fill(c.mk("wisp", x, y, z, 18, FxTheme.mix(c.S, 0x303030, 0.4)).vel(c.rr(-0.06, 0.06), c.rr(0.02, 0.09), c.rr(-0.06, 0.06)).par(0.94, -0.002, 0).size(0.25f * (float) k, 0.6f * (float) k).delay(delay + 1).alpha(0.7f));
    }
    static void formExtras(Ctx c, double x, double y, double z) {
        if (c.e.has(FxEvent.MEGA)) {                         // a crown of orbiting stars
            for (int i = 0; i < 8; i++)
                c.fill(c.mk("star", x, y, z, 22, i % 2 == 0 ? c.G : c.P).motion(FxMotion.ORBIT).par(0.5 * c.k, i / 8.0 * Math.PI * 2, 0.32).vel(0.03 * c.k, 0.02, 0).size(0.2f * (float) c.k, 0.05f).spin(0.1f));
            ringSprite(c, x, y, z, 2.6 * c.k, 14, c.G, 2);
        }
        if (c.e.has(FxEvent.MAX)) {                          // heavy dust and a second, darker shockwave
            ringParticles(c, x, y - 0.3, z, 3.2 * c.k, 16, c.n(18), c.S, "wisp", 0.4 * c.k, 1, true);
            ringSprite(c, x, y - 0.2, z, 3.8 * c.k, 16, FxTheme.mix(c.S, 0x000000, 0.3), 1);
        }
        if (c.e.has(FxEvent.SHINY)) {                        // glittering sparkles
            for (int i = 0; i < 10; i++)
                c.fill(c.mk("star", x + c.rr(-0.6, 0.6) * c.k, y + c.rr(-0.4, 0.8) * c.k, z + c.rr(-0.6, 0.6) * c.k, 20, c.G).vel(0, c.rr(0.01, 0.05), 0).par(0.96, 0, 0).size(0.18f, 0.04f).spin(0.15f).delay(c.rng.nextInt(8)));
        }
    }

    /** The element's signature flourish, scaled by radius R around (x, ground y, z). Used by area attacks and ultimates. */
    static void signature(Ctx c, double x, double y, double z, double R, int delay) {
        switch (c.th.type) {
            case STONE -> {
                for (int i = 0; i < c.n(14); i++) {
                    double a = c.rng.nextDouble() * Math.PI * 2, sp = c.rr(0.08, 0.2) * R / 3 + 0.05;
                    c.add(c.mk("chunk", x + Math.cos(a) * R * 0.3, y, z + Math.sin(a) * R * 0.3, 26, i % 2 == 0 ? c.P : c.S).vel(Math.cos(a) * sp, c.rr(0.35, 0.6), Math.sin(a) * sp).par(0.97, 0.045, 0).size((float) (0.22 * c.k), 0.14f).spin((float) c.rr(-0.3, 0.3)).delay(delay).fade(0.02f, 0.2f));
                }
            }
            case FLAME -> {
                for (int p = 0; p < c.n(6); p++) {
                    double a = p / (double) c.n(6) * Math.PI * 2, r = R * 0.65;
                    for (int j = 0; j < 6; j++)
                        c.add(c.mk(j % 2 == 0 ? "ember" : "glow", x + Math.cos(a) * r, y + 0.2, z + Math.sin(a) * r, 16 + j * 2, j < 2 ? c.G : j < 4 ? c.P : c.S).vel(0, 0.14 + j * 0.02, 0).par(0.97, 0, 0.05).size((float) (0.4 * c.k), 0.08f).delay(delay + j).fade(0.1f, 0.5f));
                }
            }
            case TIDE -> {
                for (int i = 0; i < c.n(20); i++) {
                    double a = i / (double) c.n(20) * Math.PI * 2, sp = R / 9.0;
                    c.add(c.mk(i % 3 == 0 ? "bubble" : "drop", x, y + 0.2, z, 24, i % 2 == 0 ? c.P : c.S).vel(Math.cos(a) * sp, c.rr(0.25, 0.4), Math.sin(a) * sp).par(0.96, 0.03, 0).size(0.22f * (float) c.k, 0.1f).delay(delay).fade(0.02f, 0.3f));
                }
            }
            case GALE -> {
                for (int arm = 0; arm < 3; arm++)
                    for (int j = 0; j < c.n(8); j++)
                        c.add(c.mk(j % 2 == 0 ? "streak" : "wisp", x, y + 0.1, z, 22, j % 2 == 0 ? c.P : c.S).motion(FxMotion.ORBIT).par(0.3, arm * 2.094 + j * 0.2, 0.45).vel(R * 0.025, 0.1, 0).size(0.32f * (float) c.k, 0.1f).spin(0.2f).delay(delay + j).fade(0.1f, 0.4f).alpha(0.8f));
            }
            case FROST -> {
                for (int i = 0; i < c.n(10); i++) {
                    double a = i / (double) c.n(10) * Math.PI * 2, r = R * c.rr(0.3, 0.8);
                    c.add(c.mk("shard", x + Math.cos(a) * r, y, z + Math.sin(a) * r, 22, i % 2 == 0 ? c.P : c.G).vel(0, 0.2, 0).par(0.93, 0.0, 0).size(0.4f * (float) c.k, 0.15f).delay(delay + i % 4).fade(0.05f, 0.35f));
                    c.fill(c.mk("flake", x + Math.cos(a) * r, y + 1.5, z + Math.sin(a) * r, 26, c.G).vel(0, -0.03, 0).par(0.98, 0, 0.04).size(0.2f, 0.12f).spin(0.1f).delay(delay + 3));
                }
            }
            case SPARK -> {
                for (int b = 0; b < c.n(6); b++) {
                    double a = b / (double) c.n(6) * Math.PI * 2 + c.rng.nextDouble() * 0.3;
                    for (int j = 0; j < 6; j++) {
                        double r0 = R * j / 6.0;
                        c.add(c.mk("arc", x + Math.cos(a) * r0, y + 0.3, z + Math.sin(a) * r0, 5, j % 2 == 0 ? c.P : c.G).vel(Math.cos(a) * R / 6.0, 0, Math.sin(a) * R / 6.0).par(1, 0, 0.12).size(0.35f * (float) c.k, 0.3f * (float) c.k).delay(delay + j / 2).spin((float) c.rr(-1, 1)));
                    }
                }
            }
            case RADIANT -> {
                for (int i = 0; i < c.n(12); i++) {
                    double a = i / (double) c.n(12) * Math.PI * 2;
                    for (int j = 0; j < 4; j++)
                        c.add(c.mk(j == 3 ? "star" : "glow", x, y + 0.5, z, 12, j % 2 == 0 ? c.G : c.P).motion(FxMotion.LINE).par(1, 0.0, 0).vel(Math.cos(a) * R * (0.5 + j * 0.17), 0.1 * j, Math.sin(a) * R * (0.5 + j * 0.17)).size(0.18f * (float) c.k, 0.05f).delay(delay + j));
                }
                for (int i = 0; i < c.n(10); i++)
                    c.add(c.mk("rune", x, y + 0.15, z, 24, c.G).motion(FxMotion.ORBIT).par(R * 0.7, i / (double) c.n(10) * Math.PI * 2, 0.12).vel(0, 0.01, 0).size(0.3f * (float) c.k, 0.2f).delay(delay).fade(0.1f, 0.3f));
            }
            case SHADE -> {
                for (int i = 0; i < c.n(18); i++) {
                    double a = i / (double) c.n(18) * Math.PI * 2;
                    c.add(c.mk(i % 3 == 0 ? "star" : "wisp", x, y + 0.6, z, 18, i % 2 == 0 ? c.P : c.S).motion(FxMotion.INWARD).par(a, R, 2.4).vel(0, 0.4, 0).size(0.35f * (float) c.k, 0.05f).spin(0.1f).delay(delay).fade(0.1f, 0.3f));
                }
                ringSprite(c, x, y + 0.3, z, R * 1.1, 16, c.S, delay + 16);
            }
            case VENOM -> {
                for (int i = 0; i < c.n(14); i++) {
                    double a = c.rng.nextDouble() * Math.PI * 2, r = R * c.rr(0.1, 0.8);
                    c.add(c.mk(i % 2 == 0 ? "wisp" : "bubble", x + Math.cos(a) * r, y + 0.2, z + Math.sin(a) * r, 38, i % 2 == 0 ? c.P : c.S).vel(c.rr(-0.02, 0.02), c.rr(0.02, 0.06), c.rr(-0.02, 0.02)).par(0.96, -0.001, 0.02).size(0.4f * (float) c.k, 0.8f * (float) c.k).delay(delay + i % 5).alpha(0.65f).fade(0.15f, 0.5f));
                }
            }
            case GROVE -> {
                for (int i = 0; i < c.n(16); i++)
                    c.add(c.mk(i % 3 == 0 ? "glow" : "leaf", x, y + 0.2, z, 30, i % 2 == 0 ? c.P : c.S).motion(FxMotion.ORBIT).par(0.4, i * 0.7, 0.28).vel(R * 0.02, 0.07, 0).size(0.28f * (float) c.k, 0.14f).spin(0.2f).delay(delay + i % 6).fade(0.1f, 0.3f));
            }
            case GEAR -> {
                for (int i = 0; i < c.n(10); i++) {
                    double a = i / (double) c.n(10) * Math.PI * 2;
                    c.add(c.mk("cog", x, y + 0.4, z, 22, i % 2 == 0 ? c.P : c.S).motion(FxMotion.RADIAL).par(a, 0.9, 0.0).vel(R / 7.5, 0.01, 0).size(0.3f * (float) c.k, 0.2f).spin(0.35f).delay(delay).fade(0.05f, 0.3f));
                    c.fill(c.mk("spark", x, y + 0.4, z, 12, c.G).motion(FxMotion.RADIAL).par(a + 0.15, 0.88, 0.0).vel(R / 5.0, 0.03, 0).size(0.18f, 0.02f).delay(delay));
                }
            }
            default -> ringParticles(c, x, y, z, R, 16, c.n(16), c.P, "wisp", 0.35 * c.k, delay, true);
        }
    }

    // ------------------------------------------------------------------ charge-up (phase 0)
    static void charge(Ctx c) {
        FxEvent e = c.e; int T = Math.max(4, e.chargeTicks());
        double x = e.ox(), y = e.oy(), z = e.oz();
        switch (c.st) {
            case SPIT, BEAM, DECREE -> {                      // an energy orb swells at the mouth while energy is drawn in
                c.add(c.mk("glow", x, y, z, T + 2, c.P).size(0.08f, (float) (0.55 * c.k * (c.tier == 3 ? 1.5 : 1))).alpha(0.8f).fade(0.1f, 0.15f));
                c.add(c.mk("glow", x, y, z, T + 2, c.G).size(0.04f, (float) (0.3 * c.k * (c.tier == 3 ? 1.5 : 1))).fade(0.1f, 0.15f));
                gather(c, x, y, z, T, c.n(Math.min(30, T * 1.1)), 1.1 * c.k);
                if (c.st == AnimStyle.DECREE) runeCircle(c, x, y - 0.3 * c.k, z, T, 1.3 * c.k);
            }
            case SLAM, CATACLYSM -> {                         // ground glows and cracks, dust is pulled up; ultimates call down a column of light
                double gy = y - 0.5 * Math.max(0.4, e.scale());
                for (int i = 0; i < c.n(18); i++) {
                    double a = c.rng.nextDouble() * Math.PI * 2;
                    c.add(c.mk(c.motif(i), x, gy, z, T, i % 2 == 0 ? c.P : c.S).motion(FxMotion.INWARD).par(a, c.rr(1.4, 2.6) * c.k, 2.0).vel(0, 0.25, 0).size(0.22f * (float) c.k, 0.03f).delay(c.rng.nextInt(Math.max(1, T / 2))).fade(0.15f, 0.2f));
                }
                ringSprite(c, x, gy, z, 2.4 * c.k, T, c.S, 0);
                if (c.st == AnimStyle.CATACLYSM) {
                    for (int i = 0; i < 14; i++)
                        c.add(c.mk("glow", x, y + i * 0.45 * c.k, z, T, i % 2 == 0 ? c.G : c.P).size(0.1f, (float) (0.5 * c.k)).delay(i).alpha(0.7f).fade(0.2f, 0.2f));
                    c.add(c.mk("swirl", x, y + 4.5 * c.k, z, T, c.P).size(0.3f, (float) (2.4 * c.k)).spin(0.08f).fade(0.2f, 0.2f));
                    runeCircle(c, x, gy + 0.1, z, T, 2.0 * c.k);
                }
            }
            case SPIN -> {
                for (int ring = 0; ring < 2; ring++)
                    for (int i = 0; i < c.n(10); i++)
                        c.add(c.mk(ring == 0 ? "streak" : c.motif(i), x, y + (ring - 0.5) * 0.6 * c.k, z, T, ring == 0 ? c.P : c.S).motion(FxMotion.ORBIT).par(0.9 * c.k, i / (double) c.n(10) * Math.PI * 2, 0.55 * (ring == 0 ? 1 : -1)).vel(0, 0, 0).size(0.22f * (float) c.k, 0.1f).spin(0.3f).fade(0.1f, 0.2f));
            }
            case BURST, FLARE -> {                            // contracting pulses, then inflation
                for (int i = 0; i < 3; i++) ringSprite3(c, x, y, z, 2.2 * c.k, 0.3 * c.k, Math.max(3, T / 2), c.P, i * Math.max(1, T / 4));
                gather(c, x, y, z, T, c.n(Math.min(24, T)), 1.4 * c.k);
            }
            case CURL, BASTION -> {                           // armour plates spiral in and lock into place
                double rEnd = 0.7 + 0.5 * c.k;
                for (int i = 0; i < c.n(10); i++)
                    c.add(c.mk("plate", x, y, z, T, i % 2 == 0 ? c.P : c.S).motion(FxMotion.ORBIT).par(2.6 * c.k, i / (double) c.n(10) * Math.PI * 2, 0.22).vel(-(2.6 * c.k - rEnd) / T, 0, 0).size(0.3f * (float) c.k, 0.3f * (float) c.k).spin(0.12f).fade(0.15f, 0.1f));
            }
            case MEND, REVERIE -> {
                for (int i = 0; i < c.n(8); i++)
                    c.add(c.mk(i % 2 == 0 ? c.motif(1) : "glow", x, y - 0.4 * c.k, z, T, i % 2 == 0 ? c.G : healColor(c)).motion(FxMotion.ORBIT).par(0.9 * c.k, i * 0.8, 0.2).vel(-0.004, 0.03, 0).size(0.2f * (float) c.k, 0.06f).spin(0.1f).delay(i).fade(0.2f, 0.3f));
            }
            default -> {                                      // physical moves: a quick shimmer and speed lines, kept light
                gather(c, x, y, z, T, c.n(Math.min(12, T)), 1.0 * c.k);
                for (int i = 0; i < c.n(5); i++)
                    c.fill(c.mk("streak", x - c.hx * 0.8 * c.k, y + c.rr(-0.3, 0.3), z - c.hz * 0.8 * c.k, 6, c.G).vel(-c.hx * 0.12, 0, -c.hz * 0.12).par(0.9, 0, 0).size(0.3f * (float) c.k, 0.05f).delay(c.rng.nextInt(T)).alpha(0.7f));
            }
        }
        if (c.tier >= 2 && c.st != AnimStyle.CATACLYSM && c.st != AnimStyle.DECREE) runeCircle(c, x, y - 0.5 * c.k, z, T, 1.2 * c.k);
        if (c.e.has(FxEvent.SHINY)) formExtras(c, x, y, z);
        FxFlair.charge(c);
    }
    static int healColor(Ctx c) { return FxTheme.mix(c.P, 0x7CFF9A, 0.55); }
    static void gather(Ctx c, double x, double y, double z, int T, int count, double r0) {
        for (int i = 0; i < count; i++) {
            double a = c.rng.nextDouble() * Math.PI * 2;
            c.add(c.mk(c.motif(i), x, y, z, Math.max(4, T - 2), i % 3 == 0 ? c.G : i % 2 == 0 ? c.P : c.S).motion(FxMotion.INWARD)
                    .par(a, r0 * c.rr(0.7, 1.3), c.rr(1.2, 2.6)).vel(0, c.rr(-0.3, 0.3), 0).size((float) (0.2 * c.k), 0.03f)
                    .delay(c.rng.nextInt(Math.max(1, T / 2))).fade(0.2f, 0.2f).spin((float) c.rr(-0.2, 0.2)));
        }
    }
    static void runeCircle(Ctx c, double x, double y, double z, int T, double r) {
        for (int i = 0; i < c.n(8); i++)
            c.add(c.mk("rune", x, y, z, T, i % 2 == 0 ? c.G : c.P).motion(FxMotion.ORBIT).par(r, i / (double) c.n(8) * Math.PI * 2, 0.16).vel(0, 0.004, 0).size(0.22f * (float) c.k, 0.18f * (float) c.k).fade(0.2f, 0.2f));
        ringSprite(c, x, y, z, r * 1.15, T, c.P, 0);
    }
    /** A ring sprite that SHRINKS from r0 to r1 (an energy-absorption pulse). */
    static void ringSprite3(Ctx c, double x, double y, double z, double r0, double r1, int life, int color, int delay) {
        c.add(c.mk("ring", x, y, z, life, color).size((float) r0, (float) r1).delay(delay).fade(0.1f, 0.3f).spin(-0.05f));
    }

    // ------------------------------------------------------------------ release (phase 1)
    static void release(Ctx c) {
        FxEvent e = c.e; double x = e.ox(), y = e.oy(), z = e.oz(), tx = e.tx(), ty = e.ty(), tz = e.tz();
        switch (AbilityKind.values()[Math.max(0, Math.min(AbilityKind.values().length - 1, e.kind()))]) {
            case MELEE -> melee(c);
            case RANGED -> { if (c.st == AnimStyle.BEAM || c.st == AnimStyle.DECREE) beam(c); else projectile(c); }
            case AREA -> area(c);
            case SELF_GUARD -> guard(c);
            case HEAL -> mend(c);
        }
        if (e.kind() != AbilityKind.RANGED.ordinal() && e.kind() != AbilityKind.MELEE.ordinal()) formExtras(c, x, y + 0.4, z);
        else formExtras(c, tx, ty, tz);
        FxFlair.release(c);
    }

    static void melee(Ctx c) {
        FxEvent e = c.e; double x = e.ox(), y = e.oy(), z = e.oz();
        double reach = Math.max(1.2, Math.min(3.4, c.dist > 0.3 ? c.dist : e.range()));
        int N = c.n(12), passes = c.tier >= 2 ? 2 : 1;
        double base = Math.atan2(c.hz, c.hx);
        for (int pass = 0; pass < passes; pass++) {
            double flip = pass == 0 ? 1 : -1;
            for (int i = 0; i < N; i++) {
                double u = i / (double) (N - 1), a = base + flip * (-1.25 + 2.5 * u), taper = Math.sin(Math.PI * u);
                double r = reach * (0.75 + 0.25 * taper), px = x + Math.cos(a) * r, pz = z + Math.sin(a) * r, py = y + (u - 0.5) * 0.9 * c.k * flip;
                c.add(c.mk("glow", px, py, pz, 6, c.P).size((float) (0.12 + 0.3 * taper) * (float) c.k, 0.04f).delay(i / 2 + pass * 3).alpha(0.9f).fade(0.05f, 0.7f));
                c.add(c.mk(i % 3 == 0 ? "streak" : "glow", px, py, pz, 5, c.G).size((float) (0.07 + 0.16 * taper) * (float) c.k, 0.02f).delay(i / 2 + pass * 3));
                if (i % 2 == 0) c.fill(c.mk(c.motif(i), px, py, pz, 12, i % 4 == 0 ? c.S : c.P).vel(Math.cos(a) * 0.1, 0.02, Math.sin(a) * 0.1).par(0.9, 0.01, 0).size(0.14f * (float) c.k, 0.02f).delay(i / 2 + pass * 3 + 1));
            }
        }
        if (!e.has(FxEvent.MISS)) impact(c, e.tx(), e.ty(), e.tz(), N / 2 + 1, c.tier >= 2 ? 1.2 : 0.9);
        else for (int i = 0; i < c.n(5); i++) c.fill(c.mk("wisp", e.tx(), e.ty() - 0.4, e.tz(), 12, c.S).vel(c.rr(-0.04, 0.04), 0.03, c.rr(-0.04, 0.04)).par(0.94, 0, 0).size(0.15f, 0.4f).alpha(0.5f).delay(4));
        if (c.st == AnimStyle.CHARGE) for (int i = 0; i < c.n(10); i++)     // dash: a streak of afterimages
            c.add(c.mk("glow", x - c.hx * i * 0.28, y, z - c.hz * i * 0.28, 8, i % 2 == 0 ? c.P : c.S).size(0.3f * (float) c.k, 0.02f).alpha(0.7f).delay(i / 2));
        if (c.tier == 3) { ringSprite(c, e.tx(), e.ty(), e.tz(), 3.2 * c.k, 14, c.G, N / 2); signature(c, e.tx(), e.ty() - 0.8, e.tz(), 2.6 * c.k, N / 2 + 1); }
    }

    static void projectile(Ctx c) {
        FxEvent e = c.e; double x = e.ox(), y = e.oy(), z = e.oz();
        double dist = Math.max(1.0, c.dist); int travel = (int) Math.max(3, Math.min(16, Math.round(dist / 1.5)));
        // muzzle flash
        flash(c, x, y, z, 0.7 * c.k, 6, 0);
        // the projectile: halo + white core, travelling together
        c.add(c.mk("glow", x, y, z, travel, c.P).motion(FxMotion.LINE).par(-0.2, 0, 0).vel(c.dx, c.dy, c.dz).size((float) (0.45 * c.k), (float) (0.4 * c.k)).alpha(0.9f).fade(0.02f, 0.02f));
        c.add(c.mk(c.motif(0), x, y, z, travel, c.G).motion(FxMotion.LINE).par(-0.2, 0, 0).vel(c.dx, c.dy, c.dz).size((float) (0.28 * c.k), (float) (0.24 * c.k)).fade(0.02f, 0.02f).spin(0.25f));
        for (int s = 0; s < (c.tier >= 2 ? 4 : 2); s++)         // corkscrew of element fragments
            c.add(c.mk(c.motif(s + 1), x, y, z, travel, s % 2 == 0 ? c.S : c.P).motion(FxMotion.HELIX).par(0.38 * c.k, s * Math.PI * 2 / (c.tier >= 2 ? 4 : 2), travel * 0.45).vel(c.dx, c.dy, c.dz).size((float) (0.16 * c.k), 0.1f).spin(0.2f).fade(0.05f, 0.05f));
        // energy trail that follows the projectile
        for (int i = 0; i <= travel; i++) {
            double u = i / (double) travel, eu = 1 - Math.pow(1 - u, 1.4);
            double px = x + c.dx * eu, py = y + c.dy * eu, pz = z + c.dz * eu;
            c.add(c.mk("glow", px, py, pz, 9, c.P).vel(c.rr(-0.015, 0.015), c.rr(-0.015, 0.015), c.rr(-0.015, 0.015)).par(0.92, 0, 0).size((float) (0.3 * c.k), 0.02f).alpha(0.7f).delay(i).fade(0.05f, 0.8f));
            c.fill(c.mk(c.motif(i), px, py, pz, 12, i % 2 == 0 ? c.S : c.G).vel(c.rr(-0.05, 0.05), c.rr(-0.03, 0.06), c.rr(-0.05, 0.05)).par(0.9, 0.003, 0).size((float) (0.16 * c.k), 0.02f).delay(i));
        }
        impact(c, e.tx(), e.ty(), e.tz(), travel, c.tier >= 2 ? 1.3 : 1.0);
    }

    static void beam(Ctx c) {
        FxEvent e = c.e; double x = e.ox(), y = e.oy(), z = e.oz();
        double len = Math.max(1.5, Math.min(e.range() + 1.5, c.dist)); double ux = c.dx / Math.max(1e-6, c.dist), uy = c.dy / Math.max(1e-6, c.dist), uz = c.dz / Math.max(1e-6, c.dist);
        double ex = x + ux * len, ey = y + uy * len, ez = z + uz * len;
        int hold = c.tier == 3 ? 16 : 11, segs = (int) Math.min(34, Math.max(4, Math.ceil(len / 0.5)));
        double wScale = c.tier == 3 ? 1.5 : 1.0;
        flash(c, x, y, z, 1.0 * c.k * wScale, 8, 0);
        for (int i = 0; i < segs; i++) {
            double u = i / (double) (segs - 1), px = x + ux * len * u, py = y + uy * len * u, pz = z + uz * len * u; int d = (int) (u * 3);
            c.add(c.mk("glow", px, py, pz, hold, c.P).size((float) (0.5 * c.k * wScale), (float) (0.16 * c.k * wScale)).alpha(0.55f).delay(d).fade(0.1f, 0.5f));     // outer layer
            c.add(c.mk("glow", px, py, pz, hold - 1, c.G).size((float) (0.26 * c.k * wScale), (float) (0.08 * c.k * wScale)).delay(d).fade(0.1f, 0.5f));               // animated white core
            if (i % 3 == 0) c.fill(c.mk(c.motif(i), px, py, pz, hold, c.S).vel(c.rr(-0.03, 0.03), c.rr(0.0, 0.05), c.rr(-0.03, 0.03)).par(0.92, 0, 0).size((float) (0.2 * c.k), 0.02f).delay(d + 1));
        }
        for (int strand = 0; strand < (c.tier == 3 ? 3 : 2); strand++)            // helical energy strands racing down the beam
            for (int j = 0; j < 7; j++)
                c.add(c.mk(c.motif(strand + j), x, y, z, 6, strand % 2 == 0 ? c.S : c.P).motion(FxMotion.HELIX).par(0.45 * c.k * wScale, strand * Math.PI * 2 / 3.0, len / 2.0).vel(ex - x, ey - y, ez - z).size((float) (0.2 * c.k), 0.08f).spin(0.2f).delay(j * 2).fade(0.05f, 0.2f));
        impact(c, ex, ey, ez, 3, c.tier == 3 ? 1.8 : 1.2);
        if (c.tier == 3) { ringSprite(c, ex, ey, ez, 4.0 * c.k, 16, c.G, 4); signature(c, ex, ey - 0.6, ez, 3.0 * c.k, 4); }
    }

    static void area(Ctx c) {
        FxEvent e = c.e; double x = e.ox(), y = e.oy() + 0.15, z = e.oz(), R = Math.max(2.0, e.radius());
        flash(c, x, y + 0.5, z, 1.4 * c.k, 8, 0);
        ringSprite(c, x, y, z, R * 1.15, 14, c.P, 0);
        ringParticles(c, x, y, z, R, 14, (int) Math.max(18, Math.min(72, R * 8 * c.cm)), c.P, "glow", 0.22 * c.k, 0, false);
        ringParticles(c, x, y, z, R * 0.85, 12, (int) Math.max(12, Math.min(48, R * 5 * c.cm)), c.G, "spark", 0.13 * c.k, 0, false);
        if (c.tier >= 2) { ringSprite(c, x, y, z, R * 1.35, 16, c.S, 4); ringParticles(c, x, y, z, R * 1.2, 16, (int) Math.min(56, R * 6 * c.cm), c.S, "glow", 0.18 * c.k, 4, false); }
        if (c.tier == 3) { ringSprite(c, x, y, z, R * 1.7, 18, c.G, 8); c.add(c.mk("swirl", x, y + 0.2, z, 22, c.P).size((float) (R * 0.3), (float) (R * 1.0)).spin(0.12f).alpha(0.7f).fade(0.1f, 0.5f)); }
        for (int i = 0; i < c.n(8); i++) {                      // dust columns thrown up at the rim
            double a = i / (double) c.n(8) * Math.PI * 2;
            c.fill(c.mk("wisp", x + Math.cos(a) * R * 0.7, y, z + Math.sin(a) * R * 0.7, 18, FxTheme.mix(c.S, 0x555555, 0.5)).vel(0, 0.12, 0).par(0.95, 0, 0.02).size(0.3f * (float) c.k, 0.7f * (float) c.k).delay(3).alpha(0.6f));
        }
        signature(c, x, y, z, R, 1);
    }

    static void guard(Ctx c) {
        FxEvent e = c.e; double x = e.ox(), y = e.oy(), z = e.oz(), r = 0.7 + 0.5 * c.k;
        flash(c, x, y, z, 0.9 * c.k, 6, 0);
        int plates = c.n(10), layers = c.st == AnimStyle.BASTION ? 2 : 1;
        for (int l = 0; l < layers; l++)
            for (int i = 0; i < plates; i++)
                c.add(c.mk("plate", x, y + (l == 0 ? -0.1 : 0.55) * c.k, z, 26, i % 2 == 0 ? c.P : FxTheme.mix(c.P, 0xFFFFFF, 0.3)).motion(FxMotion.ORBIT).par(r + l * 0.2, i / (double) plates * Math.PI * 2, 0.16 * (l == 0 ? 1 : -1)).vel(0, 0, 0).size(0.3f * (float) c.k, 0.28f * (float) c.k).spin(0.04f).fade(0.15f, 0.25f));
        for (int i = 0; i < c.n(14); i++)                         // glowing hex-edge energy between the plates
            c.add(c.mk("glow", x, y, z, 24, c.G).motion(FxMotion.ORBIT).par(r, i / (double) c.n(14) * Math.PI * 2, 0.16).vel(0, 0, 0).size(0.14f * (float) c.k, 0.1f).alpha(0.8f).fade(0.15f, 0.3f));
        ringSprite(c, x, y, z, r * 2.4, 16, c.P, 10);              // the defensive shockwave as the barrier locks
        ringParticles(c, x, y - 0.4 * c.k, z, r * 2.6, 14, c.n(20), c.G, "spark", 0.12 * c.k, 10, false);
        if (c.tier >= 2) signature(c, x, y - 0.5 * c.k, z, 1.8 * c.k, 8);
    }

    static void mend(Ctx c) {
        FxEvent e = c.e; double x = e.ox(), y = e.oy(), z = e.oz(); int hc = healColor(c);
        flash(c, x, y, z, 0.8 * c.k, 8, 0);
        for (int strand = 0; strand < 3; strand++)
            for (int j = 0; j < c.n(7); j++)
                c.add(c.mk(j % 2 == 0 ? c.motif(1) : "star", x, y - 0.6 * c.k, z, 30, j % 2 == 0 ? hc : c.G).motion(FxMotion.ORBIT).par(0.7 * c.k, strand * 2.094 + j * 0.3, 0.2).vel(-0.004, 0.05, 0).size(0.22f * (float) c.k, 0.05f).spin(0.1f).delay(j * 2).fade(0.15f, 0.3f));
        ringParticles(c, x, y - 0.6 * c.k, z, 1.8 * c.k, 22, c.n(16), hc, "glow", 0.14 * c.k, 0, false);
        ringSprite(c, x, y - 0.5 * c.k, z, 1.6 * c.k, 20, hc, 0);
        for (int i = 0; i < c.n(6); i++) c.fill(c.mk("flare", x, y + c.rr(0, 0.8) * c.k, z, 12, c.G).size(0.1f, (float) (0.5 * c.k)).delay(i * 3).spin(0.1f).alpha(0.8f));
        if (c.tier == 3) { runeCircle(c, x, y - 0.7 * c.k, z, 30, 1.9 * c.k); c.add(c.mk("swirl", x, y + 0.8 * c.k, z, 36, hc).size(0.2f, (float) (1.6 * c.k)).spin(0.06f).alpha(0.6f).fade(0.2f, 0.4f)); }
    }

    // ------------------------------------------------------------------ accent (phase 2): bonus burst on special hits
    static void accent(Ctx c) {
        FxEvent e = c.e; double x = e.tx(), y = e.ty(), z = e.tz();
        boolean crit = e.has(FxEvent.CRIT), sup = e.has(FxEvent.SUPER);
        int col = crit ? 0xFFE066 : c.G;
        flash(c, x, y, z, (sup ? 1.2 : 0.8) * c.k, 6, 0);
        for (int i = 0; i < c.n(crit ? 12 : 8); i++) {
            double a = i / (double) c.n(crit ? 12 : 8) * Math.PI * 2;
            c.add(c.mk(i % 2 == 0 ? "star" : "spark", x, y, z, 12, i % 2 == 0 ? col : c.P).motion(FxMotion.RADIAL).par(a, 0.86, 0).vel(0.32 * c.k, 0.01, 0).size(0.2f * (float) c.k, 0.03f).spin(0.2f).fade(0.05f, 0.4f));
        }
        if (sup) { ringSprite(c, x, y, z, 2.2 * c.k, 12, c.S, 0); sphereBurst(c, x, y, z, c.n(8), 0.2, 14, 0.015, 0.9, 0, true, 0, 0.18 * c.k); }
        if (crit) c.add(c.mk("flare", x, y, z, 9, 0xFFE066).size(0.2f, (float) (1.1 * c.k)).spin(0.2f).alpha(0.9f));
    }
}
