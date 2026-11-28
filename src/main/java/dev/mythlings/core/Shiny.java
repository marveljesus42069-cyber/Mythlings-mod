package dev.mythlings.core;

/** Shiny rules in one place so they are unit tested. */
public final class Shiny {
    public static final int ODDS = 512;                 // 1 in 512 per natural/commanded spawn
    public static final double DAMAGE_BONUS = 1.10;     // shinies hit 10% harder (see DamageCalc)
    public static final double DEFENSE_BONUS = 0.95;    // and take 5% less from outside attackers

    public static boolean roll(double r01) { return r01 < 1.0 / ODDS; }
    private Shiny() {}
}
