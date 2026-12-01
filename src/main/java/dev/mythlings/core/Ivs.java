package dev.mythlings.core;

import java.util.Random;

/**
 * Individual values (IVs): four hidden 0..31 numbers per Mythling (HP, Attack, Defense, Speed).
 * Pure Java (no Minecraft types), unit tested by IvTest.
 *
 * Perfect odds: each stat rolls 31 with probability P31 = (1/1024)^(1/4), so all four being 31 is EXACTLY 1 in 1024.
 * Otherwise the stat is uniform 0..30. Every stat is rolled independently, so two shinies of the same species and the same
 * level (even both max level 160) almost always differ in their stats.
 * Each IV point moves the stat by +/-0.65% around the middle (15.5), so IV 0 = -10% and IV 31 = +10% of the base stat.
 */
public final class Ivs {
    public static final int MAX_IV = 31, STATS = 4;
    public static final int PERFECT_ODDS = 1024;
    /** Chance that ONE stat rolls 31. P31^4 == 1/1024 exactly. */
    public static final double P31 = Math.pow(1.0 / PERFECT_ODDS, 1.0 / STATS);
    public static final double SPREAD = 0.10;               // +/-10% at the extremes

    public static final int HP = 0, ATK = 1, DEF = 2, SPD = 3;
    public static final String[] NAMES = {"HP", "Attack", "Defense", "Speed"};

    private final int[] v = new int[STATS];
    private boolean legacy;                                     // old save / no IVs yet: every multiplier is exactly 1.0

    public Ivs() { java.util.Arrays.fill(v, MAX_IV / 2); legacy = true; }
    public Ivs(int hp, int atk, int def, int spd) { legacy = false; set(HP, hp); set(ATK, atk); set(DEF, def); set(SPD, spd); }

    /** Older Mythlings have no IVs: they keep their exact old stats (x1.0). */
    public static Ivs neutral() { return new Ivs(); }

    /** Rolls a fresh set. rolls = 8 uniform 0..1 numbers (2 per stat) so the caller can seed it however it likes. */
    public static Ivs roll(Random rng) {
        Ivs o = new Ivs(); o.legacy = false;
        for (int i = 0; i < STATS; i++) {
            double r = rng.nextDouble();
            o.v[i] = r < P31 ? MAX_IV : rng.nextInt(MAX_IV);       // nextInt(31) = 0..30
        }
        return o;
    }

    /** Deterministic roll from a long seed (used for tests and for wild spawns tied to a UUID). */
    public static Ivs roll(long seed) { return roll(new Random(seed)); }

    public int get(int stat) { return v[stat]; }
    public final void set(int stat, int value) { v[stat] = Math.max(0, Math.min(MAX_IV, value)); }
    public int total() { int t = 0; for (int x : v) t += x; return t; }
    public boolean perfect() { if (legacy) return false; for (int x : v) if (x != MAX_IV) return false; return true; }
    public boolean zero() { for (int x : v) if (x != 0) return false; return true; }

    /** Multiplier for one stat: 0.90 at IV 0 .. 1.10 at IV 31. */
    public boolean isLegacy() { return legacy; }
    public double mult(int stat) { if (legacy) return 1.0; return 1.0 + SPREAD * ((v[stat] - MAX_IV / 2.0) / (MAX_IV / 2.0)); }
    public int apply(int stat, int base) { return Math.max(1, (int) Math.round(base * mult(stat))); }

    /** Overall quality 0..100 (the percent shown in the scanner and party screen). */
    public int percent() { return (int) Math.round(100.0 * total() / (MAX_IV * STATS)); }

    public String grade() {
        if (perfect()) return "Perfect";
        int p = percent();
        return p >= 90 ? "Superb" : p >= 75 ? "Great" : p >= 55 ? "Good" : p >= 35 ? "Average" : "Poor";
    }

    /** Compact tag value: "31,12,0,27". */
    public String save() { if (legacy) return ""; return v[0] + "," + v[1] + "," + v[2] + "," + v[3]; }
    public static Ivs load(String s) {
        if (s == null || s.isEmpty()) return neutral();
        String[] p = s.split(",");
        if (p.length != STATS) return neutral();
        try { return new Ivs(Integer.parseInt(p[0].trim()), Integer.parseInt(p[1].trim()), Integer.parseInt(p[2].trim()), Integer.parseInt(p[3].trim())); }
        catch (NumberFormatException e) { return neutral(); }
    }
    public Ivs copy() { return legacy ? neutral() : new Ivs(v[0], v[1], v[2], v[3]); }
    @Override public boolean equals(Object o) { return o instanceof Ivs i && java.util.Arrays.equals(v, i.v); }
    @Override public int hashCode() { return java.util.Arrays.hashCode(v); }
    @Override public String toString() { return save(); }
}
