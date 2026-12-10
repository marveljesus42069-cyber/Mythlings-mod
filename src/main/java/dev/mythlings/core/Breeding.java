package dev.mythlings.core;

import java.util.Random;

/** Pure breeding rules (BreedingTest). Two bonded, healthy, same-species Mythlings of yours that are both given a Breeding Treat produce a level-1 child. */
public final class Breeding {
    private Breeding() {}
    public static final int LOVE_TICKS = 600, COOLDOWN = 12000, MIN_BOND = 2, RANGE = 10;
    public static final double MUTATION = 0.25;

    public static boolean eligibleSpecies(Species s) { return s != null && !s.legendary() && !s.mythic(); }

    /** Why this Mythling cannot breed right now, or null when it can. */
    public static String blocked(boolean eligible, int bondLevel, int cooldown, float hpFrac) {
        if (!eligible) return "Legendary and Mythic Mythlings do not breed.";
        if (bondLevel < MIN_BOND) return "It needs a Trusted bond or better first.";
        if (cooldown > 0) return "It is still resting from the last time.";
        if (hpFrac < 0.75f) return "It needs to be healthier first.";
        return null;
    }

    /** Each stat comes from either parent; one in four stats mutates up by 1..3. */
    public static Ivs cross(Ivs a, Ivs b, Random r) {
        int[] v = new int[Ivs.STATS];
        for (int i = 0; i < Ivs.STATS; i++) {
            v[i] = r.nextBoolean() ? a.get(i) : b.get(i);
            if (r.nextDouble() < MUTATION) v[i] = Math.min(Ivs.MAX_IV, v[i] + 1 + r.nextInt(3));
        }
        return new Ivs(v[0], v[1], v[2], v[3]);
    }

    /** Shiny parents make shiny children far more likely (1 in 128 instead of 1 in 512). */
    public static boolean childShiny(boolean pa, boolean pb, Random r) {
        int odds = (pa || pb) ? Shiny.ODDS / 4 : Shiny.ODDS;
        return r.nextInt(odds) == 0;
    }
}
