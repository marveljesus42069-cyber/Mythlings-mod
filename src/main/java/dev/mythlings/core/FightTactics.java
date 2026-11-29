package dev.mythlings.core;

import java.util.*;

/**
 * Decisions for an owned Mythling in a fight, kept free of Minecraft types so they can be tested (FightTacticsTest).
 * The entity goal asks: who do I hit ({@link #priority}), should I back off ({@link #stance}), may this hit land on an ally
 * ({@link #friendlyFireRisk}) and how many of us should commit ({@link #commit}).
 */
public final class FightTactics {
    private FightTactics() {}

    public enum Stance { ATTACK, GUARD, HEAL, RETREAT }

    /** A candidate enemy as the AI sees it. */
    public record Foe(String id, double distance, double hpFraction, boolean targetsOwner, boolean targetsMe, boolean ranged, double danger) {}

    public static final double RETREAT_HP = 0.20, CAUTION_HP = 0.40;

    /**
     * What to do this tick. Low HP: heal if a heal move is ready, else guard if ready, else retreat toward the owner (RETREAT only when
     * the owner is close enough to protect it; with no owner near it keeps fighting, because running away alone is worse).
     */
    public static Stance stance(double selfHp, boolean healReady, boolean guardReady, double ownerDistance, boolean foeAdjacent) {
        if (selfHp <= CAUTION_HP && healReady) return Stance.HEAL;
        if (selfHp <= CAUTION_HP && guardReady && foeAdjacent) return Stance.GUARD;
        if (selfHp <= RETREAT_HP && ownerDistance <= 12) return Stance.RETREAT;
        return Stance.ATTACK;
    }

    /** Higher is more urgent. Threats to the owner first, then to me, then dangerous and nearly dead foes, then nearest. */
    public static double priority(Foe f) {
        double s = 0;
        if (f.targetsOwner()) s += 100;
        if (f.targetsMe()) s += 60;
        s += Math.min(f.danger(), 10) * 3;                      // danger 0..10
        s += (1 - Math.max(0, Math.min(1, f.hpFraction()))) * 25; // finish weak foes
        s -= Math.min(f.distance(), 32) * 1.5;                   // nearer is better
        if (f.ranged() && f.distance() > 4) s += 8;               // shooters are worth closing on
        return s;
    }

    /** Best foe, or empty. Ties break toward the nearer, then the lexicographically smaller id (deterministic). */
    public static Optional<Foe> pickTarget(Collection<Foe> foes) {
        return foes.stream().max(Comparator.comparingDouble(FightTactics::priority)
                .thenComparing(Comparator.comparingDouble(Foe::distance).reversed())
                .thenComparing(Comparator.comparing(Foe::id).reversed()));
    }

    /**
     * Would an area/ranged move aimed at (tx,tz) with radius r hit an ally standing at (ax,az)? allies are {x,z} pairs.
     * For RANGED moves (r = 0) the line from the user to the target is tested with a 1.2 block margin.
     */
    public static boolean friendlyFireRisk(double ux, double uz, double tx, double tz, double radius, List<double[]> allies) {
        for (double[] a : allies) {
            if (radius > 0) { if (Math.hypot(a[0] - tx, a[1] - tz) <= radius + 0.5) return true; }
            else if (segDist(ux, uz, tx, tz, a[0], a[1]) <= 1.2) return true;
        }
        return false;
    }
    private static double segDist(double x1, double z1, double x2, double z2, double px, double pz) {
        double dx = x2 - x1, dz = z2 - z1, l2 = dx * dx + dz * dz;
        if (l2 == 0) return Math.hypot(px - x1, pz - z1);
        double t = Math.max(0, Math.min(1, ((px - x1) * dx + (pz - z1) * dz) / l2));
        return Math.hypot(px - (x1 + t * dx), pz - (z1 + t * dz));
    }

    /**
     * Group tactics: of `n` allies fighting one foe, how many close to melee. Ranged and low-HP allies hold back, so the foe is not
     * swarmed to death by one side while the others idle; at least one always engages. `slot` is this ally's index (0 = first).
     */
    public static boolean commit(int slot, int n, boolean ranged, double selfHp) {
        if (selfHp <= CAUTION_HP) return false;
        if (ranged) return false;
        int melee = Math.max(1, (n + 1) / 2);
        return slot < melee;
    }
}
