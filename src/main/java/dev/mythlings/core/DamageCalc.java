package dev.mythlings.core;

public final class DamageCalc {
    /** Returns health points of damage. 0 if immune, otherwise at least 1. */
    public static double damage(int power, int attack, int defense, double typeMult, boolean shiny, boolean crit) {
        if (typeMult <= 0) return 0;
        double base = power * 0.07 * (attack / (double) Math.max(20, defense));
        double d = base * typeMult * (shiny ? Shiny.DAMAGE_BONUS : 1.0) * (crit ? 1.5 : 1.0);
        return Math.max(1.0, d);
    }

    /**
     * Damage a Mythling takes from a source that did NOT use our own formula (players, vanilla mobs, arrows).
     * Mythling-vs-Mythling hits already include defense in damage(), so they must not go through this.
     */
    public static double incoming(double amount, int defense, boolean shiny) {
        if (amount <= 0) return 0;
        double scaled = amount * (50.0 / Math.max(20, defense)) * (shiny ? Shiny.DEFENSE_BONUS : 1.0);
        return Math.max(0.5, scaled);
    }

    /** True if this hit knocks the Mythling out. */
    public static boolean faints(double health, double damage) { return health - damage <= 0; }

    private DamageCalc() {}
}
