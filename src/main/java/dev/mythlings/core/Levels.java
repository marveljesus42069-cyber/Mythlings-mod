package dev.mythlings.core;

/**
 * Level system, levels 1..160. Pure Java (no Minecraft types), unit tested by LevelTest.
 *
 * Balance anchor: LEVEL 50 = the stats written in Species.java (multiplier 1.0), so existing balance and older saves
 * (which have no level and load as level 50) behave exactly as before. Level 1 is ~0.51x, level 160 is 2.1x.
 */
public final class Levels {
    private Levels() {}
    public static final int MIN = 1, MAX = 160, LEGACY_LEVEL = 50;

    public static int clamp(int level) { return Math.max(MIN, Math.min(MAX, level)); }

    /** XP needed to go from `level` to `level + 1`. 0 at the cap. Early levels fly by; the last stretch is a real grind. */
    public static int xpToNext(int level) {
        if (level >= MAX) return 0;
        level = clamp(level);
        return (int) Math.round(30 + 4.0 * level + 0.02 * level * level);
    }

    /** Total XP from level 1 to reach `level`. */
    public static long totalXpTo(int level) {
        long sum = 0;
        for (int l = MIN; l < clamp(level); l++) sum += xpToNext(l);
        return sum;
    }

    /** Multiplier on HP / attack / defence. 1.0 at level 50. */
    public static double statMult(int level) { return 0.5 + 0.5 * clamp(level) / 50.0; }
    /** Speed grows far more gently so high levels do not become unplayably fast. */
    public static double speedMult(int level) { return 1.0 + (statMult(level) - 1.0) * 0.3; }
    public static int scaled(int base, int level) { return Math.max(1, (int) Math.round(base * statMult(level))); }

    public record Progress(int level, int xp, int levelsGained) {}

    /** Adds XP, rolling over into as many levels as it covers. At the cap, XP stays at 0. */
    public static Progress addXp(int level, int xp, long gain) {
        int lv = clamp(level); long cur = Math.max(0, xp) + Math.max(0, gain); int gained = 0;
        while (lv < MAX) {
            int need = xpToNext(lv);
            if (cur < need) break;
            cur -= need; lv++; gained++;
        }
        if (lv >= MAX) cur = 0;
        return new Progress(lv, (int) cur, gained);
    }

    private static double rarityXpMult(Rarity r) {
        return switch (r) { case COMMON -> 1.0; case UNCOMMON -> 1.3; case RARE -> 1.8; case EPIC -> 2.5; case LEGENDARY -> 5.0; case MYTHIC -> 8.0; };
    }

    /** XP for defeating a wild Mythling. Beating something above your level pays more; farming far weaker foes pays little. */
    public static int xpForDefeat(int foeLevel, Rarity foeRarity, int myLevel, boolean foeShiny) {
        double base = (18 + 3.0 * clamp(foeLevel)) * rarityXpMult(foeRarity);
        double ratio = (2.0 * clamp(foeLevel) + 10) / (clamp(foeLevel) + clamp(myLevel) + 10);
        double gap = Math.max(0.1, Math.min(3.0, Math.pow(ratio, 1.5)));
        return Math.max(1, (int) Math.round(base * gap * (foeShiny ? 1.5 : 1.0)));
    }

    /** Small XP for killing a non-Mythling (vanilla mob), by its max health. Capped so grinding zombies never levels a high-level Mythling. */
    public static int xpForVanillaKill(double maxHealth) { return (int) Math.max(1, Math.min(40, 3 + maxHealth / 4.0)); }

    /** Level of a freshly spawned wild Mythling. r is a uniform random 0..1. Legendaries are always well above ordinary spawns. */
    public static int wildLevel(Rarity rarity, double r) {
        int lo, hi;
        switch (rarity) {
            case COMMON -> { lo = 2; hi = 22; } case UNCOMMON -> { lo = 8; hi = 38; } case RARE -> { lo = 20; hi = 58; }
            case EPIC -> { lo = 35; hi = 80; } default -> { lo = 90; hi = 120; }
        }
        r = Math.max(0, Math.min(0.999999, r));
        return lo + (int) (r * (hi - lo + 1));
    }

    /** Higher-level wild Mythlings are harder to catch: 1.0 at level 1 down to 0.6 at level 160. */
    public static double catchFactor(int level) { return 1.0 - 0.4 * (clamp(level) - 1) / (MAX - 1.0); }
}
