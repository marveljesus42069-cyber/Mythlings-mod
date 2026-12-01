package dev.mythlings.core;

/**
 * Element-specific choreography (pure Java, tested by FxTest). {@link FxPlanner} builds the generic effect for an ability's style;
 * this class gives every one of the 12 elements its OWN projectile body, wind-up, melee slash and impact, so a fireball, an ice
 * spear, a lightning bolt and a water orb no longer share one shape. All effects are closed-form {@link FxSpec}s.
 * Colours glide through {@link FxSpec#to} (white-hot -> flame -> smoke), sprites that travel point along their heading
 * ({@link FxSpec#align}), and the heaviest sprites "pop" when they appear.
 */
final class FxElements {
    private FxElements() {}
    private static final int SMOKE = 0x2A2622;

    /** A moving attack head plus its element-specific wake, from (x,y,z) along (dx,dy,dz) over {@code travel} ticks. */
    static void projectileBody(FxPlanner.Ctx c, double x, double y, double z, int travel) {
        double k = c.k; int steps = Math.max(3, travel);
        double len = Math.max(1e-6, Math.sqrt(c.dx * c.dx + c.dy * c.dy + c.dz * c.dz));
        double ux = c.dx / len, uy = c.dy / len, uz = c.dz / len;
        switch (c.th.type) {
            case FLAME -> {
                c.add(c.mk("flare", x, y, z, travel, c.G).to(c.P).motion(FxMotion.LINE).par(-0.2, 0, 0).vel(c.dx, c.dy, c.dz).size((float) (0.5 * k), (float) (0.8 * k)).spin(0.2f).flicker(0.35f).pop(0.3f));
                for (int i = 0; i <= steps; i++) {
                    double u = i / (double) steps, px = x + c.dx * u, py = y + c.dy * u, pz = z + c.dz * u;
                    c.add(c.mk("ember", px, py, pz, 12, c.G).to(c.S).vel(c.rr(-0.02, 0.02), c.rr(0.01, 0.06), c.rr(-0.02, 0.02)).par(0.94, -0.004, 0.02).size((float) (0.34 * k), 0.04f).delay(i).flicker(0.4f));
                    c.fill(c.mk("smoke", px, py, pz, 18, 0x6A5A50).to(SMOKE).vel(0, 0.04, 0).par(0.95, -0.002, 0.02).size((float) (0.25 * k), (float) (0.8 * k)).alpha(0.55f).delay(i + 1));
                }
            }
            case TIDE -> {
                c.add(c.mk("orb", x, y, z, travel, c.P).to(c.S).motion(FxMotion.LINE).par(-0.2, 0, 0).vel(c.dx, c.dy, c.dz).size((float) (0.55 * k), (float) (0.5 * k)).spin(0.1f).pop(0.2f));
                for (int s = 0; s < 3; s++) c.add(c.mk(s == 0 ? "bubble" : "drop", x, y, z, travel, c.S).to(c.G).motion(FxMotion.HELIX).par(0.5 * k, s * 2.094, travel * 0.5).vel(c.dx, c.dy, c.dz).size((float) (0.2 * k), 0.12f).spin(0.1f));
                for (int i = 0; i <= steps; i++) c.fill(c.mk(i % 3 == 0 ? "bubble" : "drop", x + c.dx * i / steps, y + c.dy * i / steps, z + c.dz * i / steps, 14, c.P).vel(0, 0.0, 0).par(0.9, 0.012, 0.03).size((float) (0.2 * k), 0.05f).delay(i));
            }
            case GROVE -> {
                for (int s = 0; s < 4; s++) c.add(c.mk("leaf", x, y, z, travel, s % 2 == 0 ? c.P : c.S).motion(FxMotion.HELIX).par(0.35 * k, s * 1.571, travel * 0.7).vel(c.dx, c.dy, c.dz).size((float) (0.34 * k), (float) (0.3 * k)).spin(0.35f));
                c.add(c.mk("glow", x, y, z, travel, c.G).to(c.P).motion(FxMotion.LINE).par(-0.2, 0, 0).vel(c.dx, c.dy, c.dz).size((float) (0.4 * k), (float) (0.3 * k)).alpha(0.8f));
                for (int i = 0; i <= steps; i++) c.fill(c.mk("petal", x + c.dx * i / steps, y + c.dy * i / steps, z + c.dz * i / steps, 16, i % 2 == 0 ? c.S : c.P).vel(c.rr(-0.02, 0.02), -0.02, c.rr(-0.02, 0.02)).par(0.96, 0.002, 0.03).size((float) (0.24 * k), 0.1f).spin(0.2f).delay(i));
            }
            case SPARK -> {
                int segs = Math.max(3, Math.min(10, (int) Math.round(len / 0.9))); double sl = len / segs;
                for (int i = 0; i < segs; i++) {
                    double u = (i + 0.5) / segs;
                    c.add(c.mk("bolt", x + c.dx * u, y + c.dy * u, z + c.dz * u, 5, c.G).to(c.P).motion(FxMotion.LINE).vel(ux * 0.05, uy * 0.05, uz * 0.05).size((float) (sl * 0.62), (float) (sl * 0.6)).align().flicker(0.5f).delay(Math.max(0, travel * i / segs - 1)).fade(0.05f, 0.4f));
                    c.add(c.mk("spark", x + c.dx * u, y + c.dy * u, z + c.dz * u, 8, c.G).motion(FxMotion.JAG).par(0.5 * k, 0, i).vel(c.rr(-0.4, 0.4), c.rr(-0.4, 0.4), c.rr(-0.4, 0.4)).size((float) (0.2 * k), 0.02f).delay(travel * i / segs));
                }
                c.add(c.mk("glow", x, y, z, travel, c.G).to(c.P).motion(FxMotion.LINE).par(-0.1, 0, 0).vel(c.dx, c.dy, c.dz).size((float) (0.5 * k), (float) (0.35 * k)).flicker(0.5f));
            }
            case FROST -> {
                c.add(c.mk("icicle", x, y, z, travel, c.G).to(c.P).motion(FxMotion.LINE).par(-0.2, 0, 0).vel(c.dx, c.dy, c.dz).size((float) (0.9 * k), (float) (0.85 * k)).align().pop(0.15f));
                c.add(c.mk("shard", x, y, z, travel, c.P).motion(FxMotion.HELIX).par(0.4 * k, 0, travel * 0.4).vel(c.dx, c.dy, c.dz).size((float) (0.3 * k), 0.15f).spin(0.15f));
                for (int i = 0; i <= steps; i++) c.fill(c.mk(i % 2 == 0 ? "flake" : "sparkle", x + c.dx * i / steps, y + c.dy * i / steps, z + c.dz * i / steps, 16, c.G).vel(c.rr(-0.02, 0.02), -0.02, c.rr(-0.02, 0.02)).par(0.95, 0.002, 0.02).size((float) (0.22 * k), 0.03f).spin(0.12f).delay(i));
            }
            case GALE -> {
                for (int s = 0; s < 3; s++) c.add(c.mk("slash", x, y + (s - 1) * 0.15 * k, z, travel, s == 1 ? c.G : c.P).motion(FxMotion.LINE).par(-0.15, 0, 0).vel(c.dx, c.dy, c.dz).size((float) (0.7 * k), (float) (0.55 * k)).align().alpha(0.85f).delay(s));
                for (int i = 0; i <= steps; i++) c.fill(c.mk("streak", x + c.dx * i / steps, y + c.dy * i / steps, z + c.dz * i / steps, 7, c.S).motion(FxMotion.LINE).vel(ux * 0.4, uy * 0.4, uz * 0.4).size((float) (0.45 * k), 0.05f).align().alpha(0.7f).delay(i));
            }
            case STONE -> {
                c.add(c.mk("chunk", x, y, z, travel, c.P).motion(FxMotion.LINE).par(-0.2, 0, 0).vel(c.dx, c.dy, c.dz).size((float) (0.6 * k), (float) (0.55 * k)).spin(0.3f));
                for (int i = 0; i < 5; i++) c.add(c.mk("chunk", x, y, z, travel, i % 2 == 0 ? c.S : c.P).motion(FxMotion.HELIX).par(0.55 * k, i * 1.257, travel * 0.3).vel(c.dx, c.dy, c.dz).size((float) (0.2 * k), 0.14f).spin(0.4f));
                for (int i = 0; i <= steps; i++) c.fill(c.mk("smoke", x + c.dx * i / steps, y + c.dy * i / steps, z + c.dz * i / steps, 16, FxTheme.mix(c.S, 0x8A7F70, 0.5)).vel(0, 0.015, 0).par(0.95, -0.001, 0.02).size((float) (0.25 * k), (float) (0.7 * k)).alpha(0.5f).delay(i));
            }
            case VENOM -> {
                c.add(c.mk("orb", x, y, z, travel, c.P).to(c.S).motion(FxMotion.LINE).par(-0.2, 0, 0).vel(c.dx, c.dy, c.dz).size((float) (0.5 * k), (float) (0.55 * k)).alpha(0.9f).pop(0.25f));
                for (int i = 0; i <= steps; i++) {
                    double px = x + c.dx * i / steps, py = y + c.dy * i / steps, pz = z + c.dz * i / steps;
                    c.add(c.mk("drop", px, py, pz, 16, i % 2 == 0 ? c.P : c.S).vel(c.rr(-0.02, 0.02), 0.0, c.rr(-0.02, 0.02)).par(0.94, 0.03, 0).size((float) (0.22 * k), 0.08f).delay(i));
                    c.fill(c.mk("wisp", px, py, pz, 20, c.S).to(0x2A3A18).vel(0, 0.02, 0).par(0.96, 0, 0.02).size((float) (0.3 * k), (float) (0.7 * k)).alpha(0.5f).delay(i));
                }
            }
            case SHADE -> {
                c.add(c.mk("void", x, y, z, travel, c.S).to(c.P).motion(FxMotion.LINE).par(-0.2, 0, 0).vel(c.dx, c.dy, c.dz).size((float) (0.7 * k), (float) (0.6 * k)).spin(0.15f).pop(0.2f));
                c.add(c.mk("glow", x, y, z, travel, c.G).motion(FxMotion.LINE).par(-0.2, 0, 0).vel(c.dx, c.dy, c.dz).size((float) (0.2 * k), (float) (0.15 * k)));
                for (int s = 0; s < 3; s++) c.add(c.mk(s == 0 ? "star" : "wisp", x, y, z, travel, c.P).motion(FxMotion.WAVE).par(0.5 * k, 1.5, s * 2.1).vel(c.dx, c.dy, c.dz).size((float) (0.3 * k), 0.1f).spin(0.1f));
                for (int i = 0; i <= steps; i++) c.fill(c.mk("wisp", x + c.dx * i / steps, y + c.dy * i / steps, z + c.dz * i / steps, 16, c.P).to(0x0A0614).vel(0, 0.01, 0).par(0.95, 0, 0.03).size((float) (0.3 * k), (float) (0.6 * k)).alpha(0.6f).delay(i));
            }
            case RADIANT -> {
                c.add(c.mk("star", x, y, z, travel, c.G).to(c.P).motion(FxMotion.LINE).par(-0.2, 0, 0).vel(c.dx, c.dy, c.dz).size((float) (0.6 * k), (float) (0.5 * k)).spin(0.12f).pop(0.3f));
                c.add(c.mk("rune", x, y, z, travel, c.P).motion(FxMotion.LINE).par(-0.2, 0, 0).vel(c.dx, c.dy, c.dz).size((float) (0.5 * k), (float) (0.45 * k)).spin(-0.1f).alpha(0.7f));
                for (int i = 0; i <= steps; i++) c.add(c.mk("sparkle", x + c.dx * i / steps + c.rr(-0.1, 0.1), y + c.dy * i / steps + c.rr(-0.1, 0.1), z + c.dz * i / steps + c.rr(-0.1, 0.1), 10, i % 2 == 0 ? c.G : c.P).size((float) (0.28 * k), 0.02f).delay(i).alpha(0.9f));
            }
            case GEAR -> {
                c.add(c.mk("cog", x, y, z, travel, c.P).motion(FxMotion.LINE).par(-0.2, 0, 0).vel(c.dx, c.dy, c.dz).size((float) (0.55 * k), (float) (0.5 * k)).spin(0.4f));
                c.add(c.mk("cog", x, y, z, travel, c.S).motion(FxMotion.HELIX).par(0.45 * k, 0, travel * 0.3).vel(c.dx, c.dy, c.dz).size((float) (0.25 * k), 0.2f).spin(-0.5f));
                for (int i = 0; i <= steps; i++) c.add(c.mk("spark", x + c.dx * i / steps, y + c.dy * i / steps, z + c.dz * i / steps, 8, c.G).vel(c.rr(-0.06, 0.06), c.rr(-0.02, 0.06), c.rr(-0.06, 0.06)).par(0.9, 0.01, 0).size((float) (0.2 * k), 0.02f).delay(i));
            }
            default -> {
                c.add(c.mk("glow", x, y, z, travel, c.G).to(c.P).motion(FxMotion.LINE).par(-0.2, 0, 0).vel(c.dx, c.dy, c.dz).size((float) (0.5 * k), (float) (0.4 * k)).pop(0.2f));
                c.add(c.mk("streak", x, y, z, travel, c.S).motion(FxMotion.LINE).par(-0.2, 0, 0).vel(c.dx, c.dy, c.dz).size((float) (0.6 * k), (float) (0.5 * k)).align());
                for (int i = 0; i <= steps; i++) c.fill(c.mk("sparkle", x + c.dx * i / steps, y + c.dy * i / steps, z + c.dz * i / steps, 9, c.G).size((float) (0.2 * k), 0.02f).delay(i));
            }
        }
    }

    /** What each element does where an attack lands (on top of the common flash and shockwave). {@code s} = strength multiplier. */
    static void impact(FxPlanner.Ctx c, double x, double y, double z, int delay, double s) {
        double k = c.k * s;
        c.add(c.mk("shock", x, y - 0.15, z, 12, c.S).to(c.P).size((float) (0.3 * k), (float) (2.0 * k + 0.5)).delay(delay).fade(0.03f, 0.7f).alpha(0.8f).pop(0.2f));
        switch (c.th.type) {
            case FLAME -> {
                c.add(c.mk("flare", x, y, z, 12, c.G).to(c.S).size((float) (0.5 * k), (float) (1.9 * k)).delay(delay).spin(0.08f).flicker(0.3f).pop(0.3f));
                for (int i = 0; i < c.n(9); i++) c.add(c.mk(i % 2 == 0 ? "ember" : "flare", x, y, z, 20, c.G).to(c.S).vel(c.rr(-0.12, 0.12), c.rr(0.1, 0.3), c.rr(-0.12, 0.12)).par(0.95, 0.012, 0.02).size((float) (0.3 * k), 0.04f).delay(delay).flicker(0.4f));
                for (int i = 0; i < c.n(5); i++) c.fill(c.mk("smoke", x, y + 0.2, z, 26, 0x5A4C44).to(SMOKE).vel(c.rr(-0.05, 0.05), c.rr(0.05, 0.12), c.rr(-0.05, 0.05)).par(0.95, -0.003, 0.02).size((float) (0.4 * k), (float) (1.3 * k)).alpha(0.6f).delay(delay + 2));
            }
            case TIDE -> {
                for (int i = 0; i < c.n(14); i++) { double a = i / (double) c.n(14) * Math.PI * 2;                          // a crown of splash
                    c.add(c.mk("drop", x, y - 0.1, z, 20, i % 2 == 0 ? c.P : c.G).motion(FxMotion.BOUNCE).par(0.95, 0.035, -0.4).vel(Math.cos(a) * 0.12, 0.28 + c.rr(0, 0.1), Math.sin(a) * 0.12).size((float) (0.26 * k), 0.1f).delay(delay)); }
                for (int i = 0; i < c.n(5); i++) c.fill(c.mk("bubble", x + c.rr(-0.4, 0.4), y, z + c.rr(-0.4, 0.4), 22, c.S).vel(0, c.rr(0.03, 0.08), 0).par(0.96, 0, 0.02).size(0.22f * (float) k, 0.4f * (float) k).delay(delay + 2));
            }
            case GROVE -> {
                for (int i = 0; i < c.n(12); i++) c.add(c.mk(i % 3 == 0 ? "sparkle" : "petal", x, y, z, 24, i % 2 == 0 ? c.P : c.S).motion(FxMotion.BOUNCE).par(0.94, 0.012, -0.5).vel(c.rr(-0.14, 0.14), c.rr(0.08, 0.22), c.rr(-0.14, 0.14)).size((float) (0.3 * k), 0.1f).spin(0.25f).delay(delay));
                c.add(c.mk("glow", x, y, z, 12, c.G).to(c.P).size((float) (0.4 * k), (float) (1.6 * k)).alpha(0.6f).delay(delay).fade(0.05f, 0.7f));
            }
            case SPARK -> {
                for (int i = 0; i < c.n(7); i++) { double a = c.rng.nextDouble() * Math.PI * 2, e = c.rr(-0.5, 0.9), hx = Math.cos(a), hz = Math.sin(a);
                    c.add(c.mk("bolt", x, y, z, 6, c.G).to(c.P).motion(FxMotion.JAG).par(0.25, 0, i).vel(hx * 1.8 * k, e * 1.4 * k, hz * 1.8 * k).size((float) (0.9 * k), (float) (0.6 * k)).align().flicker(0.5f).delay(delay + i % 3)); }
                c.add(c.mk("sparkle", x, y, z, 10, c.G).size((float) (0.4 * k), (float) (1.6 * k)).delay(delay).spin(0.2f));
            }
            case FROST -> {
                for (int i = 0; i < c.n(10); i++) { double a = i / (double) c.n(10) * Math.PI * 2;
                    c.add(c.mk("icicle", x, y, z, 20, i % 2 == 0 ? c.G : c.P).motion(FxMotion.BOUNCE).par(0.96, 0.03, -0.4).vel(Math.cos(a) * 0.14, 0.2 + c.rr(0, 0.12), Math.sin(a) * 0.14).size((float) (0.45 * k), (float) (0.3 * k)).align().delay(delay)); }
                for (int i = 0; i < c.n(6); i++) c.fill(c.mk("flake", x + c.rr(-0.5, 0.5), y + 0.8, z + c.rr(-0.5, 0.5), 28, c.G).vel(0, -0.03, 0).par(0.99, 0, 0.03).size(0.2f, 0.15f).spin(0.1f).delay(delay + 3));
            }
            case GALE -> {
                for (int a = 0; a < 3; a++) c.add(c.mk("slash", x, y, z, 10, a == 1 ? c.G : c.P).motion(FxMotion.RADIAL).par(a * 2.094 + c.rr(0, 1), 0.88, 0).vel(0.3 * k, 0.01, 0).size((float) (0.8 * k), (float) (0.4 * k)).align().delay(delay).alpha(0.85f));
                for (int i = 0; i < c.n(5); i++) c.fill(c.mk("swirl", x, y + 0.1, z, 14, c.S).size((float) (0.5 * k), (float) (1.8 * k)).spin(0.2f).alpha(0.5f).delay(delay + i));
            }
            case STONE -> {
                for (int i = 0; i < c.n(10); i++) { double a = i / (double) c.n(10) * Math.PI * 2;
                    c.add(c.mk("chunk", x, y - 0.2, z, 22, i % 2 == 0 ? c.P : c.S).motion(FxMotion.BOUNCE).par(0.96, 0.05, -0.3).vel(Math.cos(a) * 0.1, 0.3 + c.rr(0, 0.15), Math.sin(a) * 0.1).size((float) (0.3 * k), 0.14f).spin((float) c.rr(-0.3, 0.3)).delay(delay)); }
                c.add(c.mk("crack", x, y - 0.3, z, 16, c.G).size((float) (0.9 * k), (float) (0.8 * k)).alpha(0.8f).delay(delay).roll(c.rr(0, 6.28)).fade(0.05f, 0.6f));
                for (int i = 0; i < c.n(4); i++) c.fill(c.mk("smoke", x, y, z, 24, 0x7A6F60).vel(c.rr(-0.05, 0.05), 0.05, c.rr(-0.05, 0.05)).par(0.95, -0.002, 0).size((float) (0.4 * k), (float) (1.3 * k)).alpha(0.55f).delay(delay + 1));
            }
            case VENOM -> {
                for (int i = 0; i < c.n(10); i++) { double a = c.rng.nextDouble() * Math.PI * 2;
                    c.add(c.mk("drop", x, y, z, 22, i % 2 == 0 ? c.P : c.S).motion(FxMotion.BOUNCE).par(0.95, 0.03, -0.4).vel(Math.cos(a) * 0.1, 0.24 + c.rr(0, 0.1), Math.sin(a) * 0.1).size((float) (0.25 * k), 0.08f).delay(delay)); }
                for (int i = 0; i < c.n(5); i++) c.add(c.mk("bubble", x + c.rr(-0.6, 0.6), y - 0.2, z + c.rr(-0.6, 0.6), 36, c.S).vel(0, c.rr(0.02, 0.06), 0).par(0.97, 0, 0.02).size(0.25f * (float) k, 0.5f * (float) k).alpha(0.7f).delay(delay + i));
                c.fill(c.mk("wisp", x, y, z, 34, c.P).to(0x243016).size((float) (0.6 * k), (float) (2.0 * k)).alpha(0.55f).delay(delay + 1).fade(0.1f, 0.6f));
            }
            case SHADE -> {
                c.add(c.mk("void", x, y, z, 14, c.S).to(c.P).size((float) (1.2 * k), (float) (0.2 * k)).spin(0.2f).alpha(0.9f).delay(delay).fade(0.05f, 0.6f));
                for (int i = 0; i < c.n(10); i++) { double a = i / (double) c.n(10) * Math.PI * 2;
                    c.add(c.mk(i % 3 == 0 ? "star" : "wisp", x, y, z, 18, i % 2 == 0 ? c.P : c.S).motion(FxMotion.INWARD).par(a, 1.6 * k, 2.6).vel(0, 0.2, 0).size((float) (0.3 * k), 0.05f).delay(delay).spin(0.1f)); }
            }
            case RADIANT -> {
                c.add(c.mk("flare", x, y, z, 12, c.G).to(c.P).size((float) (0.5 * k), (float) (2.2 * k)).spin(0.1f).pop(0.3f).delay(delay));
                for (int i = 0; i < c.n(10); i++) { double a = i / (double) c.n(10) * Math.PI * 2;
                    c.add(c.mk(i % 2 == 0 ? "sparkle" : "star", x, y, z, 16, i % 2 == 0 ? c.G : c.P).motion(FxMotion.RADIAL).par(a, 0.88, 0.001).vel(0.28 * k, 0.02, 0).size((float) (0.3 * k), 0.04f).spin(0.2f).delay(delay)); }
            }
            case GEAR -> {
                for (int i = 0; i < c.n(7); i++) { double a = c.rng.nextDouble() * Math.PI * 2;
                    c.add(c.mk(i % 2 == 0 ? "cog" : "plate", x, y, z, 22, i % 2 == 0 ? c.P : c.S).motion(FxMotion.BOUNCE).par(0.96, 0.05, -0.3).vel(Math.cos(a) * 0.12, 0.25 + c.rr(0, 0.1), Math.sin(a) * 0.12).size((float) (0.3 * k), 0.15f).spin(0.4f).delay(delay)); }
                for (int i = 0; i < c.n(10); i++) c.add(c.mk("spark", x, y, z, 12, c.G).motion(FxMotion.BOUNCE).par(0.93, 0.03, -0.3).vel(c.rr(-0.2, 0.2), c.rr(0.1, 0.3), c.rr(-0.2, 0.2)).size((float) (0.2 * k), 0.02f).delay(delay));
            }
            default -> {
                for (int i = 0; i < c.n(8); i++) c.add(c.mk("sparkle", x, y, z, 14, c.G).vel(c.rr(-0.12, 0.12), c.rr(0.02, 0.15), c.rr(-0.12, 0.12)).par(0.92, 0.0, 0).size((float) (0.28 * k), 0.03f).delay(delay));
            }
        }
    }

    /** Wind-up that is unique to the element: it plays around the attacker (x,y,z) for T ticks. */
    static void charge(FxPlanner.Ctx c, double x, double y, double z, int T) {
        double k = c.k;
        switch (c.th.type) {
            case FLAME -> { for (int i = 0; i < c.n(8); i++) c.add(c.mk("ember", x + c.rr(-0.5, 0.5) * k, y - 0.4 * k, z + c.rr(-0.5, 0.5) * k, Math.max(6, T / 2), c.G).to(c.S).vel(0, c.rr(0.03, 0.08), 0).par(0.97, 0, 0.02).size((float) (0.3 * k), 0.04f).delay(c.rng.nextInt(Math.max(1, T / 2))).flicker(0.4f)); }
            case TIDE -> { for (int i = 0; i < c.n(7); i++) c.add(c.mk(i % 2 == 0 ? "bubble" : "drop", x, y - 0.3 * k, z, T, c.P).motion(FxMotion.ORBIT).par(0.5 * k, i * 0.9, 0.3).vel(0.01, 0.025, 0).size((float) (0.22 * k), 0.08f).delay(i).fade(0.2f, 0.3f)); }
            case GROVE -> { for (int i = 0; i < c.n(7); i++) c.add(c.mk(i % 2 == 0 ? "leaf" : "petal", x, y - 0.5 * k, z, T, c.P).motion(FxMotion.ORBIT).par(0.8 * k, i * 0.9, 0.18).vel(-0.01, 0.04, 0).size((float) (0.24 * k), 0.08f).spin(0.15f).delay(i).fade(0.2f, 0.3f)); }
            case SPARK -> { for (int i = 0; i < c.n(6); i++) c.add(c.mk("bolt", x + c.rr(-0.4, 0.4) * k, y + c.rr(-0.4, 0.4) * k, z + c.rr(-0.4, 0.4) * k, 4, c.G).to(c.P).motion(FxMotion.JAG).par(0.12, 0, i).vel(c.rr(-0.7, 0.7), c.rr(-0.5, 0.7), c.rr(-0.7, 0.7)).size((float) (0.6 * k), (float) (0.4 * k)).align().flicker(0.5f).delay(c.rng.nextInt(Math.max(1, T))).fade(0.05f, 0.4f)); }
            case FROST -> { for (int i = 0; i < c.n(8); i++) c.add(c.mk(i % 2 == 0 ? "flake" : "sparkle", x + c.rr(-1, 1) * k, y + 1.2 * k, z + c.rr(-1, 1) * k, T, c.G).motion(FxMotion.INWARD).par(c.rr(0, 6.28), 1.2 * k, 1.2).vel(0, -1.1 * k, 0).size((float) (0.22 * k), 0.04f).spin(0.1f).delay(c.rng.nextInt(Math.max(1, T / 2))).fade(0.2f, 0.2f)); }
            case GALE -> { for (int i = 0; i < c.n(6); i++) c.add(c.mk(i % 2 == 0 ? "slash" : "streak", x, y - 0.2 * k, z, T, c.P).motion(FxMotion.ORBIT).par(1.0 * k, i * 1.05, 0.5).vel(-0.01, 0.01, 0).size((float) (0.5 * k), 0.15f).align().alpha(0.8f).delay(i).fade(0.2f, 0.3f)); }
            case STONE -> { for (int i = 0; i < c.n(7); i++) c.add(c.mk("chunk", x + c.rr(-1, 1) * k, y - 0.6 * k, z + c.rr(-1, 1) * k, T, c.P).motion(FxMotion.INWARD).par(c.rr(0, 6.28), 1.0 * k, 0.8).vel(0, 1.0 * k, 0).size((float) (0.26 * k), 0.12f).spin(0.2f).delay(c.rng.nextInt(Math.max(1, T / 2))).fade(0.2f, 0.2f)); }
            case VENOM -> { for (int i = 0; i < c.n(6); i++) c.add(c.mk(i % 2 == 0 ? "bubble" : "drop", x + c.rr(-0.5, 0.5) * k, y - 0.4 * k, z + c.rr(-0.5, 0.5) * k, T, c.P).vel(0, c.rr(0.02, 0.05), 0).par(0.97, 0, 0.03).size((float) (0.24 * k), 0.4f * (float) k).alpha(0.7f).delay(c.rng.nextInt(Math.max(1, T / 2))).fade(0.2f, 0.3f)); }
            case SHADE -> { c.add(c.mk("void", x, y, z, T, c.S).to(c.P).size(0.05f, (float) (0.8 * k)).spin(0.1f).alpha(0.85f).fade(0.1f, 0.1f)); for (int i = 0; i < c.n(7); i++) c.add(c.mk("wisp", x, y, z, T, c.P).to(0x0A0614).motion(FxMotion.INWARD).par(c.rr(0, 6.28), 1.4 * k, 2.4).vel(0, c.rr(-0.2, 0.3), 0).size((float) (0.3 * k), 0.05f).delay(c.rng.nextInt(Math.max(1, T / 2))).fade(0.2f, 0.2f)); }
            case RADIANT -> { for (int i = 0; i < c.n(6); i++) c.add(c.mk("sparkle", x, y - 0.5 * k, z, T, c.G).motion(FxMotion.ORBIT).par(0.8 * k, i * 1.05, 0.25).vel(-0.008, 0.05, 0).size((float) (0.3 * k), 0.05f).delay(i).fade(0.2f, 0.3f)); }
            case GEAR -> { for (int i = 0; i < c.n(5); i++) c.add(c.mk("cog", x, y, z, T, i % 2 == 0 ? c.P : c.S).motion(FxMotion.ORBIT).par(0.9 * k, i * 1.26, 0.25 * (i % 2 == 0 ? 1 : -1)).vel(0, 0, 0).size((float) (0.26 * k), 0.2f).spin(0.3f).fade(0.2f, 0.2f)); }
            default -> { }
        }
    }

    /** A slash arc for melee hits: crescent blades sweep through the target, colour and claws per element. */
    static void melee(FxPlanner.Ctx c, double x, double y, double z, double base, double reach) {
        double k = c.k; boolean claws = c.th.type == MythType.SHADE || c.th.type == MythType.VENOM || c.th.type == MythType.NORMAL || c.th.type == MythType.GROVE;
        int blades = c.tier >= 2 ? 3 : 2;
        for (int b = 0; b < blades; b++) {
            double a0 = base + (b % 2 == 0 ? -1 : 1) * 0.9, a1 = base + (b % 2 == 0 ? 1 : -1) * 0.9, r = reach * 0.85;
            double px = x + Math.cos(a0) * r, pz = z + Math.sin(a0) * r, qx = x + Math.cos(a1) * r, qz = z + Math.sin(a1) * r;
            c.add(c.mk(claws && b == 0 ? "claw" : "slash", px, y + (b - 1) * 0.25 * k, pz, 6, b == 0 ? c.G : c.P).to(c.S).motion(FxMotion.LINE).par(0.4, 0.15 * k, 0).vel(qx - px, 0, qz - pz).size((float) (0.95 * k), (float) (0.8 * k)).align().delay(b * 2).fade(0.05f, 0.5f).pop(0.15f));
        }
    }
}
