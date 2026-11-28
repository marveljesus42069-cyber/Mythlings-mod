package dev.mythlings.core;

public final class CatchCalc {
    public static final double MAX_CHANCE = 0.95;
    public static final double MIN_CHANCE = 0.01;

    /** Lower health = easier. Full health factor 1.0, near-zero health ~2.5. */
    public static double healthFactor(double hpFraction) {
        double f = Math.max(0.0, Math.min(1.0, hpFraction));
        return 1.0 + 1.5 * (1.0 - f);
    }

    public static double chance(Rarity rarity, OrbTier orb, double hpFraction, double bonus) {
        double c = rarity.baseCatchRate * orb.multiplier * healthFactor(hpFraction) * bonus;
        return Math.max(MIN_CHANCE, Math.min(MAX_CHANCE, c));
    }
    /** Same as above, also accounting for the wild Mythling's level. */
    public static double chance(Rarity rarity, OrbTier orb, double hpFraction, double bonus, int level) {
        return chance(rarity, orb, hpFraction, bonus * Levels.catchFactor(level));
    }
    private CatchCalc() {}
}
