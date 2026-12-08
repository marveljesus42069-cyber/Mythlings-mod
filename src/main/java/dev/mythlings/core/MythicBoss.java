package dev.mythlings.core;

/** Pure phase logic for wild Mythic boss fights: HP thresholds, enrage timer, drops. */
public final class MythicBoss {
    private MythicBoss() {}
    public static final double[] THRESHOLDS = {0.75, 0.50, 0.25};
    public static final int ENRAGE_TICKS = 20 * 60 * 4;   // 4 minutes of fighting
    public static final int ADDS_PER_PHASE = 2;

    /** Phase 0..3 from the HP fraction (0 = fresh, 3 = last stand). */
    public static int phase(double hpFraction) {
        int p = 0;
        for (double t : THRESHOLDS) if (hpFraction <= t) p++;
        return p;
    }
    public static boolean enraged(int fightTicks) { return fightTicks >= ENRAGE_TICKS; }
    /** Damage multiplier the boss deals: grows per phase, and again when enraged. */
    public static double damageMult(int phase, boolean enraged) { return 1.0 + 0.15 * phase + (enraged ? 0.5 : 0); }
    /** Guaranteed Mega Core / MAX Crystal counts on defeat. */
    public static int megaCores(Species s) { return s.mythic() ? 1 + (s.id().hashCode() & 1) : 0; }
    public static int maxCrystals(Species s) { return s.mythic() ? 1 : 0; }
}
