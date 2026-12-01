package dev.mythlings.core;

/**
 * The non-attack effects (evolution, capture, level-up, forms, revive, bond hearts, spawn/release puffs), built with the same
 * custom particle pipeline as attacks: the server sends ONE small packet, every client expands it identically. Pure Java (FxTest).
 * Positions: (ox,oy,oz) is the Mythling's feet; scale = its height. Phases are the FxEvent constants EVOLVE..POOF.
 */
final class FxCosmetics {
    private FxCosmetics() {}

    static void plan(FxPlanner.Ctx c) {
        FxEvent e = c.e; double x = e.ox(), y = e.oy(), z = e.oz(), h = Math.max(0.5, e.scale()), k = c.k, cy = y + h * 0.5;
        switch (e.phase()) {
            case FxEvent.EVOLVE -> {                                   // cocoon of light, spiral rise, burst, rings of the new element
                for (int arm = 0; arm < 3; arm++) for (int j = 0; j < 14; j++)
                    c.add(c.mk(j % 3 == 0 ? "sparkle" : c.motif(j), x, y, z, 30, arm % 2 == 0 ? c.G : c.P).to(c.S).motion(FxMotion.ORBIT).par(0.9 * k + 0.2, arm * 2.094 + j * 0.2, 0.3).vel(-0.012 * k, h / 22.0, 0).size((float) (0.3 * k), 0.05f).spin(0.12f).delay(j).fade(0.1f, 0.3f));
                c.add(c.mk("glow", x, cy, z, 26, c.G).to(c.P).size((float) (h * 0.4), (float) (h * 1.5)).alpha(0.7f).fade(0.2f, 0.3f).pop(0.2f));
                FxPlanner.flash(c, x, cy, z, 2.5 * k, 10, 24);
                FxPlanner.ringSprite(c, x, y + 0.1, z, 3.6 * k, 16, c.G, 24); FxPlanner.ringSprite(c, x, y + 0.1, z, 2.4 * k, 14, c.P, 27);
                c.add(c.mk("shock", x, y + 0.1, z, 14, c.S).to(c.P).size((float) k, (float) (4.4 * k)).delay(24).alpha(0.8f).fade(0.03f, 0.7f));
                FxPlanner.sphereBurst(c, x, cy, z, c.n(22), 0.34, 22, 0.012, 0.94, 0, true, 24, 0.24 * k);
                for (int i = 0; i < c.n(10); i++) c.add(c.mk("star", x + c.rr(-0.6, 0.6) * k, y, z + c.rr(-0.6, 0.6) * k, 26, c.G).vel(0, c.rr(0.08, 0.2), 0).par(0.97, 0, 0.01).size((float) (0.3 * k), 0.04f).spin(0.15f).delay(24 + i % 4));
            }
            case FxEvent.CAPTURE_START -> {                            // the orb's beam of light draws the creature in
                for (int i = 0; i < c.n(24); i++) c.add(c.mk(i % 2 == 0 ? "sparkle" : "rune", x, cy, z, 18, i % 3 == 0 ? c.G : c.P).to(c.S).motion(FxMotion.INWARD).par(c.rr(0, 6.28), c.rr(0.8, 1.6) * k, 2.4).vel(0, c.rr(-0.4, 0.4), 0).size((float) (0.26 * k), 0.04f).delay(c.rng.nextInt(10)).fade(0.1f, 0.2f).spin(0.15f));
                FxPlanner.ringSprite3(c, x, cy, z, 2.0 * k, 0.2 * k, 14, c.G, 0); FxPlanner.ringSprite3(c, x, cy, z, 1.4 * k, 0.15 * k, 12, c.P, 4);
                c.add(c.mk("glow", x, cy, z, 16, c.G).to(c.P).size((float) (h * 1.2), 0.1f).alpha(0.8f).fade(0.1f, 0.2f));
            }
            case FxEvent.CAPTURE_CLICK -> {                            // a shake ends in a tight "click"
                c.add(c.mk("sparkle", x, y + 0.3, z, 8, c.G).size(0.2f, (float) (0.9 * k)).spin(0.3f).pop(0.3f));
                for (int i = 0; i < 6; i++) { double a = i / 6.0 * Math.PI * 2; c.add(c.mk("spark", x, y + 0.3, z, 8, c.P).motion(FxMotion.RADIAL).par(a, 0.85, 0).vel(0.18, 0.01, 0).size(0.16f, 0.02f)); }
            }
            case FxEvent.CAPTURE_WIN -> {                              // gotcha: fireworks of stars + hearts
                FxPlanner.flash(c, x, cy, z, 1.6 * k, 10, 0); FxPlanner.ringSprite(c, x, cy, z, 3.0 * k, 14, c.G, 0);
                for (int i = 0; i < c.n(20); i++) { double a = i * 2.399963, yy = c.rr(-0.6, 1.0);
                    c.add(c.mk(i % 3 == 0 ? "heart" : i % 3 == 1 ? "star" : "sparkle", x, cy, z, 28, i % 2 == 0 ? c.G : c.P).to(c.S).motion(FxMotion.BOUNCE).par(0.95, 0.018, -h * 0.5).vel(Math.cos(a) * 0.16, 0.2 + yy * 0.1, Math.sin(a) * 0.16).size((float) (0.3 * k), 0.06f).spin(0.15f).delay(i % 4)); }
                for (int i = 0; i < 3; i++) FxPlanner.ringSprite(c, x, y + i * 0.5, z, 1.6 * k, 12, c.G, i * 3);
            }
            case FxEvent.CAPTURE_FAIL -> {                             // the orb bursts open, creature shakes it off in a puff of smoke
                FxPlanner.flash(c, x, cy, z, 1.2 * k, 6, 0);
                for (int i = 0; i < c.n(10); i++) c.add(c.mk("smoke", x, cy, z, 24, 0x8A8A92).to(0x303038).vel(c.rr(-0.1, 0.1), c.rr(0.02, 0.1), c.rr(-0.1, 0.1)).par(0.94, -0.002, 0.02).size((float) (0.4 * k), (float) (1.4 * k)).alpha(0.7f).delay(i % 3));
                for (int i = 0; i < c.n(10); i++) c.add(c.mk("spark", x, cy, z, 12, c.G).motion(FxMotion.BOUNCE).par(0.93, 0.03, -h * 0.5).vel(c.rr(-0.2, 0.2), c.rr(0.1, 0.3), c.rr(-0.2, 0.2)).size(0.18f, 0.02f));
            }
            case FxEvent.LEVELUP -> {                                  // a rising column of stars
                for (int j = 0; j < 18; j++) { double a = j * 0.7;
                    c.add(c.mk(j % 3 == 0 ? "star" : "sparkle", x, y, z, 24, j % 2 == 0 ? c.G : c.P).motion(FxMotion.ORBIT).par(0.55 * k, a, 0.28).vel(0, h / 20.0, 0).size((float) (0.28 * k), 0.05f).spin(0.12f).delay(j / 2).fade(0.1f, 0.3f)); }
                FxPlanner.ringSprite(c, x, y + 0.1, z, 1.8 * k, 12, c.G, 0); FxPlanner.ringSprite(c, x, y + h, z, 1.2 * k, 12, c.P, 8);
                FxPlanner.flash(c, x, cy, z, 1.0 * k, 8, 0);
            }
            case FxEvent.FORM_MEGA -> {                                // spiral of light, crown of stars, flare
                for (int arm = 0; arm < 2; arm++) for (int j = 0; j < 24; j++)
                    c.add(c.mk(j % 4 == 0 ? "star" : "sparkle", x, y, z, 26, arm == 0 ? c.G : c.P).to(c.S).motion(FxMotion.ORBIT).par(0.8 * k, arm * Math.PI + j * 0.45, 0.3).vel(0.004, h / 20.0, 0).size((float) (0.3 * k), 0.05f).spin(0.15f).delay(j / 2).fade(0.1f, 0.3f));
                c.add(c.mk("flare", x, cy, z, 20, c.G).to(c.P).size(0.3f, (float) (h * 2.4)).spin(0.06f).alpha(0.85f).delay(6).fade(0.1f, 0.5f));
                FxPlanner.flash(c, x, cy, z, 2.2 * k, 10, 10); FxPlanner.ringSprite(c, x, y + 0.1, z, 4.0 * k, 16, c.G, 10);
                FxPlanner.sphereBurst(c, x, cy, z, c.n(20), 0.3, 20, 0.0, 0.93, 0, true, 10, 0.24 * k);
            }
            case FxEvent.FORM_MAX -> {                                 // dark shockwave, rock-hard dust, towering flare
                c.add(c.mk("shock", x, y + 0.1, z, 18, c.S).to(FxTheme.mix(c.S, 0x000000, 0.5)).size((float) k, (float) (6.0 * k)).alpha(0.9f).fade(0.03f, 0.7f));
                FxPlanner.ringSprite(c, x, y + 0.1, z, 5.5 * k, 18, c.G, 3); FxPlanner.ringSprite(c, x, y + 0.1, z, 3.2 * k, 14, c.P, 0);
                for (int i = 0; i < c.n(26); i++) { double a = i / (double) c.n(26) * Math.PI * 2;
                    c.add(c.mk(i % 2 == 0 ? "smoke" : "chunk", x, y + 0.2, z, 30, FxTheme.mix(c.S, 0x555555, 0.4)).motion(FxMotion.RADIAL).par(a, 0.9, 0.0).vel(0.42 * k, 0.02, 0).size((float) (0.4 * k), (float) (1.2 * k)).alpha(0.7f).spin(0.1f)); }
                c.add(c.mk("flare", x, cy, z, 22, c.G).to(c.P).size(0.5f, (float) (h * 3.0)).spin(0.05f).alpha(0.9f).pop(0.3f));
                FxPlanner.flash(c, x, cy, z, 3.0 * k, 12, 2);
                FlairBridge.crack(c, x, y, z, 5.0 * k);
            }
            case FxEvent.FORM_END -> {                                 // light drains away
                for (int i = 0; i < c.n(18); i++) c.add(c.mk(i % 2 == 0 ? "sparkle" : "glow", x + c.rr(-0.6, 0.6) * k, y + c.rr(0, h), z + c.rr(-0.6, 0.6) * k, 20, c.G).to(c.S).vel(0, c.rr(0.02, 0.08), 0).par(0.95, 0, 0.02).size((float) (0.26 * k), 0.02f).delay(i % 6));
                FxPlanner.ringSprite3(c, x, cy, z, 2.4 * k, 0.4 * k, 14, c.P, 0);
            }
            case FxEvent.REVIVE -> {                                   // soft green-gold lift
                int hc = FxPlanner.healColor(c);
                for (int j = 0; j < 16; j++) c.add(c.mk(j % 3 == 0 ? "heart" : "sparkle", x, y, z, 28, j % 2 == 0 ? hc : c.G).motion(FxMotion.ORBIT).par(0.5 * k, j * 0.8, 0.2).vel(0.004, h / 26.0, 0).size((float) (0.26 * k), 0.05f).spin(0.1f).delay(j / 2).fade(0.15f, 0.3f));
                FxPlanner.ringSprite(c, x, y + 0.1, z, 2.0 * k, 16, hc, 0); FxPlanner.flash(c, x, cy, z, 1.2 * k, 10, 4);
            }
            case FxEvent.HEART -> {                                    // bond: a few floating hearts and glints
                for (int i = 0; i < 5; i++) c.add(c.mk(i < 3 ? "heart" : "sparkle", x + c.rr(-0.35, 0.35) * k, y + h + 0.1, z + c.rr(-0.35, 0.35) * k, 26, i < 3 ? 0xFF6F9A : c.G).to(i < 3 ? 0xFFB3C9 : c.P).vel(c.rr(-0.015, 0.015), c.rr(0.03, 0.06), c.rr(-0.015, 0.015)).par(0.97, 0, 0.01).size(i < 3 ? 0.28f : 0.2f, i < 3 ? 0.18f : 0.03f).delay(i * 2).pop(0.3f).fade(0.1f, 0.4f));
            }
            default -> {                                               // POOF: spawn / release / dismiss puff with a bright pop
                for (int i = 0; i < c.n(10); i++) c.add(c.mk("smoke", x, cy, z, 18, FxTheme.mix(c.G, 0xFFFFFF, 0.5)).to(c.P).vel(c.rr(-0.08, 0.08), c.rr(0.0, 0.07), c.rr(-0.08, 0.08)).par(0.92, 0, 0.01).size((float) (0.3 * k), (float) (1.0 * k)).alpha(0.7f));
                for (int i = 0; i < c.n(8); i++) c.add(c.mk("sparkle", x, cy, z, 14, c.G).vel(c.rr(-0.1, 0.1), c.rr(0.02, 0.12), c.rr(-0.1, 0.1)).par(0.93, 0, 0).size((float) (0.24 * k), 0.03f));
                FxPlanner.flash(c, x, cy, z, 0.9 * k, 6, 0);
            }
        }
    }
    /** Tiny indirection so FORM_MAX can reuse FxFlair's ground cracks without widening its visibility. */
    static final class FlairBridge { static void crack(FxPlanner.Ctx c, double x, double y, double z, double R) { FxFlair.crackBurst(c, x, y, z, Math.min(6.5, R), 3); } }
}
