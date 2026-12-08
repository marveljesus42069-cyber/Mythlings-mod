package dev.mythlings.core;

/**
 * Wild Mythling level scaling with progression. Pure Java (SpawnScalingTest). The level range grows with distance from world spawn,
 * with the average level of nearby players and slowly with world age (days), so a fresh world is gentle and a long one is not trivial.
 */
public final class SpawnScaling {
    private SpawnScaling() {}

    public static final int MIN_LEVEL = 1, MAX_LEVEL = 100;
    public static final int FULL_DISTANCE = 20_000;            // distance at which the distance term is at its maximum
    public static final int FULL_DAYS = 120;                   // world age (days) at which the day term is at its maximum

    /** Centre level of the wild spawn. distance in blocks from world spawn, playerAvg = mean level of Mythlings owned by nearby players (0 if none). */
    public static int centre(double distance, double playerAvg, long days, Rarity rarity) {
        double dist = 28 * Math.min(1.0, Math.max(0, distance) / FULL_DISTANCE);       // 0..28
        double age = 12 * Math.min(1.0, Math.max(0, days) / (double) FULL_DAYS);       // 0..12
        double base = 4 + dist + age;                                                  // 4..44 without a player
        double followed = playerAvg > 0 ? 0.6 * base + 0.4 * (playerAvg - 3) : base;   // pull toward the players' level, a little below it
        double r = followed + rarityBonus(rarity);
        return clamp((int) Math.round(r));
    }

    static int rarityBonus(Rarity r) {
        if (r == null) return 0;
        switch (r.name()) { case "UNCOMMON": return 3; case "RARE": return 7; case "EPIC": return 12; case "LEGENDARY": return 20; case "MYTHIC": return 28; default: return 0; }
    }

    /** Level for one spawn: centre +-spread (spread widens with the centre), `roll` in [0,1). Never outside 1..100. */
    public static int roll(int centre, double roll) {
        int spread = 2 + centre / 10;
        return clamp(centre - spread + (int) Math.floor(roll * (2 * spread + 1)));
    }

    static int clamp(int l) { return Math.max(MIN_LEVEL, Math.min(MAX_LEVEL, l)); }
}
