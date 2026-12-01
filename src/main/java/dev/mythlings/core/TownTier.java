package dev.mythlings.core;

/**
 * Town upgrades. The town grows as the player finishes quests: the tier is computed from the number of CLAIMED town quests, so there is nothing
 * to save. Each tier unlocks things (a bigger market, the trainer's harder challenges, extra buildings that the datapack town places
 * as StructureTemplate pieces when the tier is reached). Pure Java (TownTierTest).
 */
public final class TownTier {
    private TownTier() {}
    public static final int[] NEEDED = {0, 5, 15, 35, 70};   // claimed quests for tier 0..4
    public static final String[] NAMES = {"Hamlet", "Village", "Market Town", "Bustling Town", "Grand Town"};
    /** Buildings that appear at each tier (names of the structure templates; placed by the town upgrade code). */
    public static final String[][] BUILDINGS = {
            {},
            {"market_stalls"},
            {"trainer_hall", "bakery"},
            {"stable_yard", "lantern_walk"},
            {"observatory", "grand_fountain"}};

    public static int tier(int claimedQuests) { int t = 0; for (int i = 0; i < NEEDED.length; i++) if (claimedQuests >= NEEDED[i]) t = i; return t; }
    public static String name(int tier) { return NAMES[Math.max(0, Math.min(NAMES.length - 1, tier))]; }
    public static int toNext(int claimedQuests) { int t = tier(claimedQuests); return t + 1 < NEEDED.length ? NEEDED[t + 1] - claimedQuests : 0; }
    public static boolean hasMarket(int tier) { return tier >= 1; }
    public static boolean hasTrainer(int tier) { return tier >= 2; }
}
