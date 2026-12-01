package dev.mythlings.core;

import java.util.*;

/**
 * The "identity" layer of the attack visuals (pure Java, unit tested by FxTest). {@link FxPlanner} builds the generic effect for an
 * ability's style and element; this class adds what makes a Mythling's attacks look like THAT Mythling:
 * <ul>
 * <li>a {@link Family} (dragon, cosmic, alien, armoured) that changes the particle vocabulary and adds family effects
 *     (dragon breath, galaxies and implosions, metallic barriers);</li>
 * <li>one of {@link #PATTERNS} signature patterns chosen from the species id, so even two Mythlings of the same element differ;</li>
 * <li>a hand-made ultimate finisher for every legendary (and the planned space dragons / bosses), used by the legendary-only styles.</li>
 * </ul>
 * Everything is a closed-form {@link FxSpec}, so all clients render the same thing from one small packet.
 */
public final class FxFlair {
    private FxFlair() {}
    public enum Family { NONE, DRAGON, COSMIC, ALIEN, ARMOR }
    public static final int PATTERNS = 8;

    /** Species ids that get a hand-made ultimate (the 10 legendaries plus the species planned for the next steps). */
    public static final List<String> ULTIMATES = List.of("auralith", "hush", "tumbledown", "ostinato", "oomphalo", "nivalune", "kilnagog",
            "eldervine", "horologon", "scorvane", "ancient_cosmic_dragon", "cosmic_dragon", "alien_dragon", "mace_colossus");
    private static final Set<String> COSMIC = Set.of("ancient_cosmic_dragon", "cosmic_dragon", "auralith", "hush", "ostinato");
    private static final Set<String> ALIEN = Set.of("alien_dragon", "scorvane");
    private static final Set<String> ARMOR = Set.of("mace_colossus", "tumbledown", "horologon");

    public static Family family(String sp, MythType t) {
        if (sp == null) sp = "";
        if (ALIEN.contains(sp)) return Family.ALIEN;
        if (COSMIC.contains(sp) || sp.contains("cosmic") || sp.contains("nova") || sp.contains("astro") || sp.contains("galax")) return Family.COSMIC;
        if (ARMOR.contains(sp) || sp.contains("colossus") || sp.contains("bulwark")) return Family.ARMOR;
        if (sp.contains("dragon") || sp.contains("wyrm") || sp.contains("drake") || sp.contains("titan")) return Family.DRAGON;
        return Family.NONE;
    }
    public static String[] motifs(Family f, String[] base) {
        return switch (f) {
            case COSMIC -> new String[]{"star", "galaxy", "nebula", "glow"};
            case ALIEN -> new String[]{"orb", "wisp", "drop", "glow"};
            case DRAGON -> new String[]{base[0], "scale", "flare", base[Math.min(1, base.length - 1)]};
            case ARMOR -> new String[]{"plate", "spark", "cog", "chunk"};
            default -> base;
        };
    }
    /** 0..PATTERNS-1, stable for a species id (empty id = the generic pattern 0). */
    public static int pattern(String sp) { return sp == null || sp.isEmpty() ? 0 : Math.floorMod(sp.hashCode() * 31 + sp.length(), PATTERNS); }

    // ------------------------------------------------------------------ hooks called by FxPlanner
    static void charge(FxPlanner.Ctx c) {
        FxEvent e = c.e; int T = Math.max(4, e.chargeTicks()); double x = e.ox(), y = e.oy(), z = e.oz();
        boolean big = c.tier >= 2;
        switch (c.fam) {
            case COSMIC -> { if (big) { implosion(c, x, y, z, 2.2 * c.k, T); } else absorb(c, x, y, z, T, 1.6 * c.k, "star"); }
            case ALIEN -> { absorb(c, x, y, z, T, 1.5 * c.k, "orb"); pulse(c, x, y, z, T, 0.9 * c.k); }
            case DRAGON -> { // smouldering embers leak from the jaws, a heat shimmer grows
                for (int i = 0; i < c.n(8); i++)
                    c.add(c.mk(i % 2 == 0 ? "ember" : "flare", x, y, z, Math.max(4, T - 1), i % 2 == 0 ? c.P : c.G).motion(FxMotion.INWARD)
                            .par(c.rng.nextDouble() * 6.283, c.rr(1.0, 2.2) * c.k, 1.2).vel(0, c.rr(-0.2, 0.3), 0).size(0.22f * (float) c.k, 0.04f).delay(c.rng.nextInt(Math.max(1, T / 2))).fade(0.2f, 0.2f));
                if (big) c.add(c.mk("scale", x, y, z, T, c.S).size(0.2f, (float) (1.4 * c.k)).alpha(0.5f).spin(0.05f).fade(0.2f, 0.3f));
            }
            case ARMOR -> { if (c.st == AnimStyle.SLAM || c.st == AnimStyle.BASTION || c.st == AnimStyle.CURL) absorb(c, x, y, z, T, 1.8 * c.k, "plate"); }
            default -> {
                if (big) absorb(c, x, y, z, T, 1.3 * c.k, c.motif(pattern(c.sp)));
            }
        }
    }

    static void release(FxPlanner.Ctx c) {
        FxEvent e = c.e;
        boolean ranged = e.kind() == AbilityKind.RANGED.ordinal(), melee = e.kind() == AbilityKind.MELEE.ordinal(), area = e.kind() == AbilityKind.AREA.ordinal();
        double ix = ranged || melee ? e.tx() : e.ox(), iy = ranged || melee ? e.ty() : e.oy() + 0.2, iz = ranged || melee ? e.tz() : e.oz();
        if (c.e.has(FxEvent.MISS) && melee) return;
        if (ranged && c.fam == Family.DRAGON && c.st != AnimStyle.SPIT) dragonBreath(c);
        if (ranged && c.fam != Family.DRAGON && c.tier >= 2 && c.dist > 1.5) trail(c);
        if (c.st.legendaryOnly && ULTIMATES.contains(c.sp)) {
            int e0 = c.ess.size(), f0 = c.fill.size();
            ultimate(c, ix, iy, iz); ultimateExtras(c, ix, iy, iz);
            for (java.util.List<FxSpec> l : java.util.List.of(c.ess.subList(e0, c.ess.size()), c.fill.subList(f0, c.fill.size())))
                for (FxSpec f : l) {                                   // polish every ultimate layer: colour glide, punchy pop, living flicker
                    if (f.rgb2 < 0 && !f.kind.equals("chunk") && !f.kind.equals("plate")) f.to(FxTheme.mix(f.rgb, f.rgb == c.G ? c.P : c.G, 0.6));
                    if (f.size1 > 1.5f && f.pop == 0) f.pop(0.2f);
                    if ((f.kind.equals("glow") || f.kind.equals("flare") || f.kind.equals("ember")) && f.flicker == 0) f.flicker(0.15f);
                }
        }
        else if (c.st.legendaryOnly && (area || ranged)) { galaxy(c, ix, iy + 1.2, iz, 2.4 * c.k, 3); }
        if (area || (c.tier >= 2 && (ranged || melee))) crackBurst(c, ix, iy - 0.1, iz, Math.min(6.5, Math.max(2.0, (area ? e.radius() : 2.2) * (c.tier == 3 ? 1.1 : 0.8))), area ? 1 : 3);
        if (e.kind() == AbilityKind.SELF_GUARD.ordinal() && (c.fam == Family.ARMOR || c.th.type == MythType.GEAR || c.th.type == MythType.STONE))
            metalBarrier(c, e.ox(), e.oy(), e.oz(), 0.9 + 0.6 * c.k);
        if (c.fam == Family.COSMIC && (area || c.tier >= 2)) implosionRebound(c, ix, iy + 0.3, iz);
        signaturePattern(c, ix, iy, iz);
    }

    // ------------------------------------------------------------------ the eight species signatures
    static void signaturePattern(FxPlanner.Ctx c, double x, double y, double z) {
        int pat = pattern(c.sp); if (c.sp.isEmpty() && c.tier < 2) return;     // anonymous/test species: generic only
        double k = c.k, s = c.tier == 3 ? 1.4 : c.tier == 2 ? 1.1 : 0.8; int d = c.e.kind() == AbilityKind.RANGED.ordinal() ? 3 : 1;
        int N = Math.max(4, c.n(6 * s));
        switch (pat) {
            case 0 -> { for (int arm = 0; arm < 2; arm++) for (int j = 0; j < N; j++)           // two-armed spiral flung outward
                c.fill(c.mk(c.motif(j), x, y + 0.2, z, 20, arm == 0 ? c.P : c.S).motion(FxMotion.ORBIT).par(0.25, arm * Math.PI + j * 0.22, 0.34).vel(0.05 * s * k, 0.01, 0).size(0.2f * (float) k, 0.05f).spin(0.1f).delay(d + j / 2).fade(0.1f, 0.4f)); }
            case 1 -> { for (int j = 0; j < N + 2; j++) { double a = j / (double) (N + 2) * Math.PI * 2;      // crown of rays rising from the rim
                c.fill(c.mk("flare", x + Math.cos(a) * 0.9 * k, y, z + Math.sin(a) * 0.9 * k, 14, j % 2 == 0 ? c.G : c.P).vel(Math.cos(a) * 0.01, 0.12 * s, Math.sin(a) * 0.01).par(0.96, 0, 0).size(0.12f, (float) (0.5 * k * s)).delay(d + j % 3).fade(0.1f, 0.5f).alpha(0.85f)); } }
            case 2 -> { for (int arm = 0; arm < 4; arm++) { double a = arm * Math.PI / 2 + 0.78;               // a four-pointed cross of light
                c.fill(c.mk("streak", x, y + 0.3, z, 9, arm % 2 == 0 ? c.G : c.P).motion(FxMotion.LINE).par(0.5, 0, 0).vel(Math.cos(a) * 2.4 * k * s, 0, Math.sin(a) * 2.4 * k * s).size((float) (0.5 * k), 0.1f).delay(d)); }
                c.fill(c.mk("star", x, y + 0.3, z, 12, c.G).size(0.2f, (float) (1.2 * k * s)).spin(0.2f).delay(d)); }
            case 3 -> { for (int j = 0; j < N + 2; j++) { double a = j / (double) (N + 2) * Math.PI * 2, r = 1.4 * k * s;   // pillars of light around the target
                for (int h = 0; h < 3; h++) c.fill(c.mk("glow", x + Math.cos(a) * r, y + h * 0.5 * k, z + Math.sin(a) * r, 12, h == 2 ? c.G : c.P).size(0.25f * (float) k, 0.08f).vel(0, 0.04, 0).par(0.96, 0, 0).delay(d + h + j % 3).fade(0.15f, 0.4f)); } }
            case 4 -> { for (int j = 0; j < 5; j++) c.fill(c.mk("orb", x, y + 0.4, z, 18, j % 2 == 0 ? c.P : c.S).motion(FxMotion.INWARD)          // satellites that collapse onto the target
                .par(j * 1.2566, 2.2 * k * s, 3.5).vel(0, 0.1, 0).size(0.28f * (float) k, 0.04f).delay(d).fade(0.1f, 0.2f)); }
            case 5 -> { for (int j = 0; j < N; j++) { double a = c.rr(0, 6.283), r = c.rr(0.3, 1.8) * k;      // comet shower from above
                c.fill(c.mk(j % 2 == 0 ? "streak" : "glow", x + Math.cos(a) * r - 1.5, y + 5, z + Math.sin(a) * r, 8, j % 2 == 0 ? c.G : c.S).motion(FxMotion.LINE).par(-0.4, 0, 0).vel(1.5, -5, 0).size(0.35f * (float) k, 0.08f).delay(d + j).alpha(0.9f)); } }
            case 6 -> { for (int layer = 0; layer < 3; layer++) for (int j = 0; j < 6; j++) { double a = j / 6.0 * Math.PI * 2 + layer * 0.35;   // petal bloom
                c.fill(c.mk(c.motif(j), x, y + 0.2 + layer * 0.12, z, 16, layer == 1 ? c.S : c.P).motion(FxMotion.RADIAL).par(a, 0.86 - layer * 0.02, 0.0).vel(0.22 + layer * 0.05, 0.02, 0).size(0.3f * (float) k, 0.08f).spin(0.08f).delay(d + layer * 2)); } }
            default -> { for (int j = 0; j < 3; j++) FxPlanner.ringSprite(c, x, y + 0.15, z, (1.2 + j * 0.9) * k * s, 10 + j * 2, j % 2 == 0 ? c.P : c.G, d + j * 3);   // pulsing lattice of rings
                for (int j = 0; j < 8; j++) { double a = j / 8.0 * Math.PI * 2; c.fill(c.mk("spark", x + Math.cos(a) * 1.6 * k, y + 0.2, z + Math.sin(a) * 1.6 * k, 10, c.G).size(0.2f * (float) k, 0.03f).delay(d + 2)); } }
        }
    }

    // ------------------------------------------------------------------ family effects
    /** Dragon breath: a widening cone of fire-like energy with a roaring core, animated trails and a huge ground impact. */
    static void dragonBreath(FxPlanner.Ctx c) {
        FxEvent e = c.e; double x = e.ox(), y = e.oy(), z = e.oz();
        double len = Math.max(2.5, Math.min(e.range() + 1.5, Math.max(c.dist, 3.0)));
        double ux = c.dx / Math.max(1e-6, c.dist), uy = c.dy / Math.max(1e-6, c.dist), uz = c.dz / Math.max(1e-6, c.dist);
        double ex = x + ux * len, ey = y + uy * len, ez = z + uz * len;
        int hold = c.tier == 3 ? 15 : 11, rows = c.tier == 3 ? 12 : 8;
        for (int i = 0; i < rows; i++) {
            double u = (i + 1) / (double) rows, px = x + ux * len * u, py = y + uy * len * u, pz = z + uz * len * u, w = (0.25 + 1.3 * u) * c.k;
            c.add(c.mk("flare", px, py, pz, hold, FxTheme.mix(c.P, c.S, u)).size((float) (w * 0.7), (float) (w * 1.5)).alpha(0.6f).delay((int) (u * 4)).fade(0.1f, 0.6f).spin(0.05f));
            c.add(c.mk("glow", px, py, pz, hold - 2, c.G).size((float) (w * 0.35), (float) (w * 0.8)).delay((int) (u * 4)).fade(0.1f, 0.6f));
            for (int j = 0; j < 2; j++) c.fill(c.mk(j == 0 ? c.motif(i) : "ember", px + c.rr(-w, w) * 0.5, py + c.rr(-w, w) * 0.4, pz + c.rr(-w, w) * 0.5, 12, j == 0 ? c.S : c.P)
                    .vel(ux * 0.15 + c.rr(-0.04, 0.04), c.rr(0.0, 0.07), uz * 0.15 + c.rr(-0.04, 0.04)).par(0.93, 0.0, 0.03).size((float) (0.3 * c.k), 0.03f).delay((int) (u * 4) + j));
        }
        for (int j = 0; j < 3; j++)                       // three twisting strands of scales race down the cone
            for (int i = 0; i < 6; i++) c.add(c.mk("scale", x, y, z, 7, j % 2 == 0 ? c.S : c.P).motion(FxMotion.HELIX).par(0.55 * c.k, j * 2.094, len / 2.0)
                    .vel(ex - x, ey - y, ez - z).size((float) (0.22 * c.k), 0.08f).spin(0.15f).delay(i * 2).fade(0.05f, 0.2f));
        crackBurst(c, ex, ey - 0.3, ez, 3.4 * c.k * (c.tier == 3 ? 1.4 : 1.0), 4);
        FxPlanner.ringSprite(c, ex, ey, ez, 3.2 * c.k, 14, c.S, 4);
    }

    /** Streaming trail of the family's glyph behind a heavy projectile (adds to the planner's own trail). */
    static void trail(FxPlanner.Ctx c) {
        FxEvent e = c.e; double x = e.ox(), y = e.oy(), z = e.oz(); int n = (int) Math.max(3, Math.min(10, c.dist / 1.4));
        for (int i = 0; i < n; i++) { double u = i / (double) n;
            c.fill(c.mk(c.motif(i + 1), x + c.dx * u, y + c.dy * u, z + c.dz * u, 12, i % 2 == 0 ? c.G : c.S).vel(0, 0.02, 0).par(0.95, 0, 0.03).size(0.26f * (float) c.k, 0.03f).delay(i).spin(0.12f).alpha(0.8f)); }
    }

    /** A spinning galaxy: sprite, two spiral star arms, nebula puffs. */
    static void galaxy(FxPlanner.Ctx c, double x, double y, double z, double R, int delay) {
        c.add(c.mk("galaxy", x, y, z, 26, c.P).size((float) (R * 0.5), (float) (R * 1.6)).spin(0.12f).alpha(0.85f).delay(delay).fade(0.12f, 0.45f));
        c.add(c.mk("nebula", x, y, z, 28, c.S).size((float) (R * 0.6), (float) (R * 2.0)).spin(-0.04f).alpha(0.5f).delay(delay).fade(0.15f, 0.5f));
        for (int arm = 0; arm < 2; arm++) for (int j = 0; j < c.n(9); j++)
            c.add(c.mk(j % 3 == 0 ? "star" : "glow", x, y, z, 24, arm == 0 ? c.G : c.P).motion(FxMotion.ORBIT).par(0.2, arm * Math.PI + j * 0.38, 0.22).vel(R * 0.03, 0.0, 0).size(0.2f * (float) c.k, 0.04f).spin(0.1f).delay(delay + j / 2).fade(0.1f, 0.35f));
    }

    /** Space distortion: nested rings shrink into a growing void, then flash. T = ticks the pull lasts. */
    static void implosion(FxPlanner.Ctx c, double x, double y, double z, double R, int T) {
        for (int i = 0; i < 3; i++) FxPlanner.ringSprite3(c, x, y, z, R * (1.4 - i * 0.2), R * 0.1, Math.max(4, T - 1), i == 1 ? c.G : c.P, i * Math.max(1, T / 6));
        c.add(c.mk("void", x, y, z, T + 1, c.G).size(0.05f, (float) (R * 0.55)).alpha(0.9f).spin(0.08f).fade(0.1f, 0.1f));
        absorb(c, x, y, z, T, R, c.motif(1));
    }
    /** The rebound after an implosion: flash, rings and a star burst. */
    static void implosionRebound(FxPlanner.Ctx c, double x, double y, double z) {
        c.add(c.mk("void", x, y, z, 12, c.G).size((float) (0.9 * c.k), 0.1f).alpha(0.8f).spin(0.1f).fade(0.05f, 0.5f));
        FxPlanner.ringSprite(c, x, y, z, 3.0 * c.k, 14, c.P, 3);
        for (int i = 0; i < c.n(8); i++) { double a = i / (double) c.n(8) * Math.PI * 2;
            c.fill(c.mk("star", x, y, z, 14, i % 2 == 0 ? c.G : c.S).motion(FxMotion.RADIAL).par(a, 0.88, 0).vel(0.34 * c.k, 0.01, 0).size(0.22f * (float) c.k, 0.03f).spin(0.18f).delay(3)); }
    }
    static void absorb(FxPlanner.Ctx c, double x, double y, double z, int T, double r0, String kind) {
        for (int i = 0; i < c.n(Math.min(18, T)); i++)
            c.add(c.mk(kind, x, y, z, Math.max(4, T - 2), i % 3 == 0 ? c.G : i % 2 == 0 ? c.P : c.S).motion(FxMotion.INWARD).par(c.rr(0, 6.283), r0 * c.rr(0.7, 1.3), c.rr(1.5, 3.0)).vel(0, c.rr(-0.3, 0.3), 0)
                    .size((float) (0.22 * c.k), 0.03f).delay(c.rng.nextInt(Math.max(1, T / 2))).fade(0.2f, 0.2f).spin((float) c.rr(-0.2, 0.2)));
    }
    static void pulse(FxPlanner.Ctx c, double x, double y, double z, int T, double r) {
        for (int i = 0; i < 2; i++) c.add(c.mk("orb", x, y, z, Math.max(4, T / 2), i == 0 ? c.P : c.G).size((float) (r * 0.3), (float) (r * 0.9)).alpha(0.6f).delay(i * Math.max(1, T / 3)).fade(0.1f, 0.6f));
    }

    /** Ground impact: cracks race outward along the ground in glowing lines, with debris kicked up. */
    static void crackBurst(FxPlanner.Ctx c, double x, double y, double z, double R, int delay) {
        int lines = Math.max(5, Math.min(10, c.n(6))), pts = 5;
        for (int l = 0; l < lines; l++) { double a = l / (double) lines * Math.PI * 2 + c.rng.nextDouble() * 0.4;
            for (int j = 1; j <= pts; j++) { double r = R * j / pts, jit = c.rr(-0.25, 0.25);
                FxSpec s = c.mk(j % 2 == 0 ? "crack" : "glow", x + Math.cos(a + jit * 0.2) * r, y + 0.05, z + Math.sin(a + jit * 0.2) * r, 14 + j, j < 3 ? c.G : c.P)
                        .size((float) (0.5 * c.k * (1.1 - 0.12 * j)), (float) (0.3 * c.k)).alpha(0.9f).spin((float) (a * 0.0)).delay(delay + j).fade(0.05f, 0.6f);
                s.roll(a); c.add(s); } }
        for (int i = 0; i < c.n(6); i++) { double a = c.rr(0, 6.283), r = c.rr(0.2, 0.9) * R;
            c.fill(c.mk("chunk", x + Math.cos(a) * r, y, z + Math.sin(a) * r, 20, FxTheme.mix(c.S, 0x555555, 0.5)).vel(c.rr(-0.04, 0.04), c.rr(0.2, 0.35), c.rr(-0.04, 0.04)).par(0.97, 0.035, 0).size(0.2f * (float) c.k, 0.1f).spin((float) c.rr(-0.3, 0.3)).delay(delay + 1)); }
    }

    /** A hemisphere of metallic plates with glowing seams that locks into place around the guard. */
    static void metalBarrier(FxPlanner.Ctx c, double x, double y, double z, double r) {
        int rings = 3; int hold = 26;
        for (int lat = 0; lat < rings; lat++) { double phi = (lat + 0.5) / rings * Math.PI / 2, rr = r * Math.cos(phi), hh = r * Math.sin(phi) * 0.9 - 0.2 * c.k; int cnt = Math.max(4, (int) (9 * Math.cos(phi)));
            for (int j = 0; j < cnt; j++) { double a = j / (double) cnt * Math.PI * 2 + lat * 0.4;
                c.add(c.mk("plate", x + Math.cos(a) * rr, y + hh, z + Math.sin(a) * rr, hold, (j + lat) % 2 == 0 ? c.P : FxTheme.mix(c.P, 0xFFFFFF, 0.35)).size(0.32f * (float) c.k, 0.3f * (float) c.k).spin(0f).delay(lat * 2 + j % 3).fade(0.2f, 0.3f).alpha(0.95f));
                c.fill(c.mk("glow", x + Math.cos(a + 0.3) * rr, y + hh, z + Math.sin(a + 0.3) * rr, hold - 2, c.G).size(0.14f * (float) c.k, 0.1f).delay(lat * 2 + j % 3 + 2).alpha(0.8f).fade(0.2f, 0.4f)); } }
        c.add(c.mk("plate", x, y + r * 0.95 - 0.2 * c.k, z, hold, c.P).size(0.4f * (float) c.k, 0.38f * (float) c.k).spin(0.02f).delay(6).fade(0.2f, 0.3f));
        FxPlanner.ringSprite(c, x, y - 0.4 * c.k, z, r * 2.8, 14, c.G, 8);
    }


    /** A finishing layer unique to each ultimate, built from the v2 sprites (shock rings, sparkles, bolts, smoke, petals, hearts). */
    static void ultimateExtras(FxPlanner.Ctx c, double x, double y, double z) {
        double k = c.k; int d = c.e.kind() == AbilityKind.RANGED.ordinal() ? 3 : 1;
        c.add(c.mk("shock", x, y + 0.1, z, 16, c.S).to(c.P).size((float) (0.6 * k), (float) (6.5 * k)).delay(d + 1).alpha(0.8f).fade(0.03f, 0.7f));
        for (int i = 0; i < 14; i++) c.add(c.mk("sparkle", x + c.rr(-2, 2) * k, y + c.rr(0.2, 2.5) * k, z + c.rr(-2, 2) * k, 22, c.G).vel(0, c.rr(0.02, 0.09), 0).par(0.96, 0, 0.01).size((float) (0.3 * k), 0.03f).spin(0.1f).delay(d + i % 6).pop(0.3f));
        switch (c.sp) {
            case "auralith" -> { c.add(c.mk("flare", x, y + 2.5 * k, z, 20, c.G).to(c.P).size(0.4f, (float) (5.5 * k)).spin(0.04f).delay(d).alpha(0.8f)); }
            case "hush", "ancient_cosmic_dragon", "cosmic_dragon" -> { for (int i = 0; i < 8; i++) c.add(c.mk("void", x, y + 1.5, z, 16, c.S).to(c.P).size((float) (0.2 * k), (float) ((1.0 + i * 0.4) * k)).spin(0.08f * (i % 2 == 0 ? 1 : -1)).alpha(0.5f).delay(d + i).fade(0.1f, 0.6f)); }
            case "tumbledown", "mace_colossus" -> { for (int i = 0; i < 10; i++) { double a = i / 10.0 * Math.PI * 2; c.add(c.mk("smoke", x, y, z, 28, 0x7A6F60).to(0x2A2622).motion(FxMotion.RADIAL).par(a, 0.92, 0).vel(0.4 * k, 0.03, 0).size((float) (0.5 * k), (float) (1.6 * k)).alpha(0.6f).delay(d + 2)); } }
            case "ostinato", "horologon" -> { for (int i = 0; i < 12; i++) { double a = i / 12.0 * Math.PI * 2; c.add(c.mk("rune", x + Math.cos(a) * 3.2 * k, y + 0.2, z + Math.sin(a) * 3.2 * k, 18, c.G).size(0.4f * (float) k, 0.2f).spin(0.1f).delay(d + i / 2).fade(0.1f, 0.4f)); } }
            case "oomphalo" -> { for (int i = 0; i < 10; i++) { double a = i / 10.0 * Math.PI * 2; c.add(c.mk("drop", x, y, z, 24, c.P).motion(FxMotion.BOUNCE).par(0.95, 0.04, -0.3).vel(Math.cos(a) * 0.2, 0.5, Math.sin(a) * 0.2).size((float) (0.35 * k), 0.12f).delay(d + 2)); } }
            case "nivalune", "scorvane" -> { for (int i = 0; i < 8; i++) { double a = i / 8.0 * Math.PI * 2; c.add(c.mk("icicle", x + Math.cos(a) * 2.0 * k, y, z + Math.sin(a) * 2.0 * k, 18, c.G).vel(0, 0.14, 0).par(0.95, 0, 0).size((float) (0.9 * k), (float) (0.6 * k)).roll(Math.PI / 2).delay(d + i % 4)); } }
            case "kilnagog" -> { for (int i = 0; i < 8; i++) c.add(c.mk("smoke", x + c.rr(-1.5, 1.5), y + 0.5, z + c.rr(-1.5, 1.5), 34, 0x5A4C44).to(0x1A1614).vel(0, c.rr(0.06, 0.14), 0).par(0.96, -0.002, 0.02).size((float) (0.6 * k), (float) (2.2 * k)).alpha(0.6f).delay(d + 2 + i % 4)); }
            case "eldervine" -> { for (int i = 0; i < 16; i++) c.add(c.mk("petal", x + c.rr(-2.5, 2.5), y + 3, z + c.rr(-2.5, 2.5), 30, i % 2 == 0 ? c.P : c.S).vel(c.rr(-0.04, 0.04), -0.06, c.rr(-0.04, 0.04)).par(0.99, 0, 0.05).size(0.3f * (float) k, 0.2f).spin(0.2f).delay(d + 6 + i % 6)); }
            case "alien_dragon" -> { for (int i = 0; i < 6; i++) c.add(c.mk("bolt", x, y + 1, z, 6, c.G).to(c.P).motion(FxMotion.JAG).par(0.4, 0, i).vel(c.rr(-3, 3), c.rr(0, 3), c.rr(-3, 3)).size((float) (1.2 * k), (float) (0.8 * k)).align().flicker(0.5f).delay(d + i)); }
            default -> { }
        }
    }

    // ------------------------------------------------------------------ ultimates (one per legendary)
    static void ultimate(FxPlanner.Ctx c, double x, double y, double z) {
        double k = c.k; int d = c.e.kind() == AbilityKind.RANGED.ordinal() ? 3 : 1;
        switch (c.sp) {
            case "auralith" -> { for (int i = 0; i < 16; i++) { double a = i / 16.0 * Math.PI * 2;           // a rising sun: long rays plus a halo
                c.add(c.mk("streak", x, y + 0.6, z, 12, i % 2 == 0 ? c.G : c.P).motion(FxMotion.LINE).par(0.6, 0, 0).vel(Math.cos(a) * 4.5 * k, 0.4, Math.sin(a) * 4.5 * k).size((float) (0.9 * k), 0.15f).delay(d)); }
                c.add(c.mk("flare", x, y + 1.5, z, 18, c.G).size(0.3f, (float) (4.0 * k)).spin(0.05f).delay(d).fade(0.1f, 0.5f)); }
            case "hush" -> { implosion(c, x, y + 0.8, z, 3.0 * k, 12); implosionRebound(c, x, y + 0.8, z); }
            case "tumbledown" -> { crackBurst(c, x, y, z, 6.0, d); for (int i = 0; i < 8; i++) { double a = i / 8.0 * Math.PI * 2;
                c.add(c.mk("chunk", x + Math.cos(a) * 2.2, y, z + Math.sin(a) * 2.2, 26, i % 2 == 0 ? c.P : c.S).vel(0, 0.5, 0).par(0.97, 0.05, 0).size(0.5f * (float) k, 0.3f).spin(0.15f).delay(d + 2)); } }
            case "ostinato" -> { for (int i = 0; i < 4; i++) { FxPlanner.ringSprite(c, x, y + 0.2, z, (1.6 + i * 1.5) * k, 12, i % 2 == 0 ? c.P : c.G, d + i * 4);
                for (int j = 0; j < 6; j++) { double a = j / 6.0 * Math.PI * 2 + i; c.add(c.mk("rune", x + Math.cos(a) * (1.6 + i * 1.5), y + 0.5, z + Math.sin(a) * (1.6 + i * 1.5), 12, c.G).vel(0, 0.05, 0).par(0.95, 0, 0).size(0.35f * (float) k, 0.1f).delay(d + i * 4).fade(0.1f, 0.4f)); } } }
            case "oomphalo" -> { for (int arm = 0; arm < 3; arm++) for (int j = 0; j < 12; j++)
                c.add(c.mk(j % 3 == 0 ? "bubble" : "drop", x, y, z, 24, arm % 2 == 0 ? c.P : c.S).motion(FxMotion.ORBIT).par(0.5 + j * 0.05, arm * 2.094 + j * 0.3, 0.3).vel(0.03, 0.16, 0).size(0.4f * (float) k, 0.12f).delay(d + j / 2).fade(0.1f, 0.3f));
                for (int i = 0; i < 3; i++) FxPlanner.ringSprite(c, x, y + 0.2, z, (2.0 + i * 1.6) * k, 14, c.P, d + i * 3); }
            case "nivalune" -> { for (int band = 0; band < 3; band++) for (int j = 0; j < 8; j++)           // aurora curtains
                c.add(c.mk("glow", x + (band - 1) * 1.6 * k, y + j * 0.5 * k, z + Math.sin(j * 0.7 + band) * 0.8, 22, band == 0 ? c.P : band == 1 ? c.G : c.S).vel(0, 0.02, 0).par(0.97, 0, 0.03).size(0.8f * (float) k, 0.3f).alpha(0.55f).delay(d + j).fade(0.2f, 0.5f));
                for (int i = 0; i < 8; i++) c.fill(c.mk("flake", x + c.rr(-3, 3), y + 5, z + c.rr(-3, 3), 24, c.G).vel(0, -0.2, 0).par(0.99, 0, 0.04).size(0.3f, 0.2f).spin(0.1f).delay(d + i)); }
            case "kilnagog" -> { for (int i = 0; i < 7; i++) { double a = i / 7.0 * Math.PI * 2, r = i == 0 ? 0 : 1.8 * k;                // eruption: columns of fire, falling lava
                for (int j = 0; j < 6; j++) c.add(c.mk(j % 2 == 0 ? "ember" : "flare", x + Math.cos(a) * r, y + 0.2, z + Math.sin(a) * r, 18, j < 2 ? c.G : j < 4 ? c.P : c.S).vel(0, 0.22 + j * 0.03, 0).par(0.97, 0.0, 0.05).size(0.5f * (float) k, 0.1f).delay(d + j + i % 3).fade(0.1f, 0.4f)); }
                for (int i = 0; i < 10; i++) c.fill(c.mk("ember", x, y + 1, z, 26, c.S).vel(c.rr(-0.2, 0.2), c.rr(0.3, 0.55), c.rr(-0.2, 0.2)).par(0.98, 0.05, 0).size(0.3f * (float) k, 0.1f).delay(d + 2)); }
            case "eldervine" -> { for (int arm = 0; arm < 3; arm++) for (int j = 0; j < 10; j++)             // vine spirals blooming into petals
                c.add(c.mk(j == 9 ? "glow" : "leaf", x, y, z, 24, arm % 2 == 0 ? c.P : c.S).motion(FxMotion.ORBIT).par(0.3, arm * 2.094 + j * 0.45, 0.25).vel(0.06, 0.11, 0).size(0.4f * (float) k, 0.15f).spin(0.15f).delay(d + j).fade(0.1f, 0.3f));
                for (int j = 0; j < 12; j++) { double a = j / 12.0 * Math.PI * 2; c.fill(c.mk("star", x, y + 2.5, z, 16, c.G).motion(FxMotion.RADIAL).par(a, 0.9, 0.001).vel(0.25, 0.0, 0.0).size(0.3f * (float) k, 0.05f).delay(d + 8)); } }
            case "horologon" -> { for (int i = 0; i < 12; i++) { double a = i / 12.0 * Math.PI * 2 - Math.PI / 2;      // a clock face: twelve ticks and a sweeping hand
                c.add(c.mk("cog", x + Math.cos(a) * 2.6 * k, y + 0.3, z + Math.sin(a) * 2.6 * k, 20, i % 3 == 0 ? c.G : c.P).size(0.35f * (float) k, 0.2f).spin(0.2f).delay(d + i / 2).fade(0.1f, 0.3f)); }
                for (int j = 1; j <= 8; j++) c.add(c.mk("glow", x, y + 0.3, z, 14, c.S).motion(FxMotion.ORBIT).par(j * 0.35 * k, 0, 0.45).vel(0, 0, 0).size(0.25f * (float) k, 0.1f).delay(d).fade(0.05f, 0.5f));
                FxPlanner.ringSprite(c, x, y + 0.3, z, 5.5 * k, 16, c.P, d); }
            case "scorvane" -> { for (int i = 0; i < 9; i++) { double a = i / 9.0 * Math.PI * 2;                      // crystal spikes erupt, venom mist drifts
                for (int j = 0; j < 4; j++) c.add(c.mk("shard", x + Math.cos(a) * (1.0 + i % 3 * 0.8) * k, y + j * 0.4, z + Math.sin(a) * (1.0 + i % 3 * 0.8) * k, 16, j % 2 == 0 ? c.P : c.S).vel(0, 0.05, 0).par(0.97, 0, 0).size(0.5f * (float) k, 0.3f).delay(d + j).fade(0.05f, 0.4f)); }
                for (int i = 0; i < 6; i++) c.fill(c.mk("wisp", x + c.rr(-2, 2), y + 0.2, z + c.rr(-2, 2), 30, c.G).vel(0, 0.03, 0).par(0.97, 0, 0.02).size(0.6f * (float) k, 1.2f * (float) k).alpha(0.5f).delay(d + 2)); }
            case "ancient_cosmic_dragon" -> { implosion(c, x, y + 1.5, z, 4.0 * k, 12); galaxy(c, x, y + 2.5, z, 4.5 * k, 8);
                for (int i = 0; i < 10; i++) c.add(c.mk(i % 2 == 0 ? "streak" : "star", x + c.rr(-3, 3) - 2, y + 9, z + c.rr(-3, 3), 14, i % 2 == 0 ? c.G : c.S).motion(FxMotion.LINE).par(-0.4, 0, 0).vel(2, -9, 0).size(0.6f * (float) k, 0.1f).delay(d + 8 + i));
                FxPlanner.ringSprite(c, x, y + 0.3, z, 7.0 * k, 18, c.G, d + 10); }
            case "cosmic_dragon" -> { galaxy(c, x, y + 1.5, z, 3.0 * k, d + 2); for (int i = 0; i < 12; i++) { double a = i / 12.0 * Math.PI * 2;
                c.add(c.mk("star", x, y + 1, z, 14, i % 2 == 0 ? c.G : c.P).motion(FxMotion.RADIAL).par(a, 0.9, 0).vel(0.4 * k, 0.0, 0).size(0.35f * (float) k, 0.05f).spin(0.2f).delay(d + 4)); } }
            case "alien_dragon" -> { for (int i = 0; i < 3; i++) c.add(c.mk("orb", x + c.rr(-1, 1), y + 1 + i * 0.6, z + c.rr(-1, 1), 20, i % 2 == 0 ? c.P : c.S).size(0.3f, (float) (1.8 * k)).alpha(0.6f).delay(d + i * 2).fade(0.1f, 0.5f));
                for (int arm = 0; arm < 4; arm++) for (int j = 0; j < 7; j++) c.add(c.mk("wisp", x, y + 0.5, z, 20, arm % 2 == 0 ? c.G : c.P).motion(FxMotion.ORBIT).par(0.2, arm * 1.571 + j * 0.5, -0.3).vel(0.1 * k, 0.05, 0).size(0.35f * (float) k, 0.1f).delay(d + j).fade(0.1f, 0.4f)); }
            case "mace_colossus" -> { metalBarrier(c, x, y, z, 2.6 * k); crackBurst(c, x, y, z, 7.0, d + 2); FxPlanner.ringSprite(c, x, y + 0.2, z, 8.0 * k, 18, c.G, d + 3); }
            default -> galaxy(c, x, y + 1.2, z, 2.4 * k, d);
        }
    }
}
