package dev.mythlings.core;

import java.util.*;

/**
 * The town market: trade spare items for orbs and potions. Offers are fixed (no stock to track) and the market gets more goods as the
 * town tier grows (see {@link TownTier}). Prices are in items the player has plenty of: ordinary drops and Mythlite. Pure Java (MarketTest).
 * {@code give} and {@code get} are registry paths of Mythlings items or "minecraft:..." ids.
 */
public final class Market {
    private Market() {}
    public record Offer(String id, String give, int giveCount, String get, int getCount, int minTier) {
        public String line() { return giveCount + " x " + give.replace("minecraft:", "") + "  ->  " + getCount + " x " + get; }
    }
    private static final List<Offer> OFFERS = new ArrayList<>();
    private static void o(String id, String give, int gc, String get, int c, int tier) { OFFERS.add(new Offer(id, give, gc, get, c, tier)); }
    public static List<Offer> all() { return Collections.unmodifiableList(OFFERS); }
    public static Offer byId(String id) { for (Offer x : OFFERS) if (x.id.equals(id)) return x; return null; }
    static {
        o("berry",    "minecraft:sweet_berries", 8,  "healing_berry", 4, 0);
        o("basic",    "minecraft:iron_nugget",   12, "basic_orb", 4, 0);
        o("minor",    "minecraft:glow_berries",  6,  "minor_healing_potion", 2, 0);
        o("burn",     "minecraft:water_bucket",  1,  "burn_cure", 1, 0);
        o("poison",   "minecraft:honey_bottle",  1,  "poison_cure", 1, 0);
        o("improved", "minecraft:gold_nugget",   12, "improved_orb", 3, 1);
        o("greater",  "minecraft:golden_carrot", 4,  "greater_healing_potion", 1, 1);
        o("treat",    "minecraft:wheat",         16, "bond_treat", 2, 1);
        o("advanced", "minecraft:amethyst_shard", 8, "advanced_orb", 2, 2);
        o("remedy",   "minecraft:glistering_melon_slice", 4, "full_status_remedy", 1, 2);
        o("attack",   "minecraft:blaze_powder",  4,  "attack_boost", 1, 2);
        o("defense",  "minecraft:turtle_scute",  2,  "defense_boost", 1, 2);
        o("rare",     "mythlings:mythlite_ingot", 4, "rare_orb", 1, 3);
        o("supreme",  "mythlings:mythlite_ingot", 3, "supreme_healing_potion", 1, 3);
        o("gourmet",  "minecraft:cake",          1,  "gourmet_bond_treat", 1, 3);
        o("revive",   "minecraft:phantom_membrane", 3, "revive_feather", 1, 4);
    }
    public static List<Offer> available(int tier) { List<Offer> l = new ArrayList<>(); for (Offer x : OFFERS) if (x.minTier <= tier) l.add(x); return l; }

    /** How many times the player can make this trade right now given the count of the item they hold. */
    public static int times(Offer o, int have) { return have / o.giveCount; }
}
