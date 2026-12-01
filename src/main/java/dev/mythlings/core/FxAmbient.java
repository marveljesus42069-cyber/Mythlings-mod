package dev.mythlings.core;

import java.util.*;

/**
 * Idle auras for special Mythlings (legendary, shiny, Mega, MAX), built from the custom particle kinds. Called once per client tick
 * per visible special Mythling; most ticks return nothing. Positions are RELATIVE to the Mythling's feet. Pure Java (FxTest).
 */
public final class FxAmbient {
    private FxAmbient() {}
    public static final int SHINY = FxEvent.SHINY, MEGA = FxEvent.MEGA, MAX = FxEvent.MAX, LEGENDARY = FxEvent.LEGENDARY;

    public static List<FxSpec> plan(MythType type, String species, int flags, double w, double h, int tick, long seed) {
        if ((flags & (SHINY | MEGA | MAX | LEGENDARY)) == 0) return List.of();
        Random r = new Random(seed * 31 + tick);
        FxTheme th = FxTheme.of(type, species);
        int P = th.primary, S = th.secondary, G = th.glow;
        if ((flags & SHINY) != 0) { P = FxTheme.hueShift(P, 38); S = FxTheme.hueShift(S, 165); }
        FxFlair.Family fam = FxFlair.family(species, type);
        String[] motifs = FxFlair.motifs(fam, th.motifs);
        double rad = Math.max(0.3, w * 0.6);
        List<FxSpec> out = new ArrayList<>();
        boolean form = (flags & (MEGA | MAX)) != 0, leg = (flags & LEGENDARY) != 0, shiny = (flags & SHINY) != 0;

        if (leg || form) {                                       // an aura of the element rising off the body
            if (r.nextInt(2) == 0) out.add(new FxSpec().kind(motifs[r.nextInt(motifs.length)]).color(r.nextBoolean() ? P : S).to(G)
                    .pos((r.nextDouble() - 0.5) * 2 * rad, r.nextDouble() * h, (r.nextDouble() - 0.5) * 2 * rad).vel(0, 0.015 + r.nextDouble() * 0.03, 0).par(0.97, 0, 0.01)
                    .life(22 + r.nextInt(12)).size((float) (0.16 + 0.08 * Math.min(2, h)), 0.02f).spin((float) (r.nextDouble() - 0.5) * 0.2f).fade(0.2f, 0.4f).alpha(0.9f));
        }
        if ((flags & MEGA) != 0) {                               // a tight orbiting swirl of light
            double a = tick * 0.35;
            out.add(new FxSpec().kind("sparkle").color(G).to(P).motion(FxMotion.ORBIT).par(rad, a, 0.2).vel(0, 0.02, 0).pos(0, (tick % 20) / 20.0 * h, 0).life(14).size(0.24f, 0.04f).fade(0.1f, 0.4f));
        }
        if ((flags & MAX) != 0) {                                // heavy dust at the feet and a dark pulse
            if (r.nextInt(3) == 0) out.add(new FxSpec().kind("smoke").color(FxTheme.mix(S, 0x777777, 0.5)).to(0x222222).pos((r.nextDouble() - 0.5) * 2.2 * rad, 0.1, (r.nextDouble() - 0.5) * 2.2 * rad).vel(0, 0.015, 0).par(0.96, 0, 0.01).life(28).size(0.3f, (float) (0.5 + 0.3 * h)).alpha(0.55f).fade(0.2f, 0.5f));
            if (tick % 24 == 0) out.add(new FxSpec().kind("shock").color(S).to(P).pos(0, 0.1, 0).life(18).size(0.3f, (float) (rad * 3.2)).alpha(0.6f).fade(0.05f, 0.7f));
        }
        if (leg) {
            if (r.nextInt(3) == 0) out.add(new FxSpec().kind(fam == FxFlair.Family.COSMIC ? "star" : "sparkle").color(G).to(P).motion(FxMotion.ORBIT).par(rad * 1.2, r.nextDouble() * 6.28, 0.14).vel(0, 0.012, 0).pos(0, r.nextDouble() * h, 0).life(30).size(0.22f, 0.04f).spin(0.1f).fade(0.2f, 0.4f));
            if (tick % 30 == 0) out.add(new FxSpec().kind("ring").color(P).to(S).pos(0, h * 0.5, 0).life(26).size((float) (rad * 0.5), (float) (rad * 3.0)).alpha(0.5f).fade(0.1f, 0.7f).spin(0.02f));
        }
        if (shiny && r.nextInt(leg || form ? 4 : 9) == 0)        // a glint somewhere on the body
            out.add(new FxSpec().kind("sparkle").color(0xFFFFFF).to(G).pos((r.nextDouble() - 0.5) * 2 * rad, r.nextDouble() * h, (r.nextDouble() - 0.5) * 2 * rad).vel(0, 0.008, 0).life(16).size(0.22f, 0.05f).spin(0.1f).fade(0.2f, 0.5f).pop(0.3f));
        return out;
    }
}
