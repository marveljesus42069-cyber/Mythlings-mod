package dev.mythlings.core;

import java.util.*;

/** Pure rules for Mythling Dens: a Mythling told to stay next to a Den block gathers goods of its type. Level and bond make it faster (DenTest). */
public final class DenRules {
    private DenRules() {}
    public record Drop(String item, int weight, int min, int max) {}
    private static final Map<MythType, List<Drop>> T = new EnumMap<>(MythType.class);
    private static void t(MythType ty, Drop... d) { T.put(ty, List.of(d)); }
    private static Drop d(String i, int w, int lo, int hi) { return new Drop("minecraft:" + i, w, lo, hi); }
    static {
        t(MythType.NORMAL, d("bread", 4, 1, 2), d("wheat", 5, 2, 4), d("apple", 3, 1, 2), d("leather", 2, 1, 2));
        t(MythType.FLAME, d("charcoal", 5, 2, 4), d("coal", 4, 1, 3), d("blaze_powder", 2, 1, 2), d("magma_cream", 1, 1, 1));
        t(MythType.TIDE, d("kelp", 4, 2, 4), d("cod", 4, 1, 3), d("salmon", 3, 1, 2), d("prismarine_shard", 2, 1, 2), d("nautilus_shell", 1, 1, 1));
        t(MythType.GROVE, d("wheat", 4, 2, 4), d("carrot", 4, 1, 3), d("potato", 4, 1, 3), d("sweet_berries", 3, 2, 4), d("bone_meal", 3, 2, 4));
        t(MythType.SPARK, d("redstone", 5, 2, 4), d("glowstone_dust", 3, 1, 3), d("copper_ingot", 3, 1, 2));
        t(MythType.FROST, d("snowball", 5, 3, 6), d("ice", 3, 1, 3), d("blue_ice", 1, 1, 1));
        t(MythType.GALE, d("feather", 5, 2, 4), d("string", 4, 1, 3), d("arrow", 3, 2, 4), d("phantom_membrane", 1, 1, 1));
        t(MythType.STONE, d("coal", 4, 1, 3), d("raw_iron", 3, 1, 2), d("raw_copper", 3, 1, 3), d("flint", 3, 1, 2), d("lapis_lazuli", 2, 1, 3));
        t(MythType.VENOM, d("spider_eye", 4, 1, 3), d("slime_ball", 3, 1, 2), d("poisonous_potato", 3, 1, 2), d("fermented_spider_eye", 1, 1, 1));
        t(MythType.SHADE, d("ink_sac", 4, 1, 3), d("bone", 4, 1, 3), d("ender_pearl", 1, 1, 1));
        t(MythType.RADIANT, d("glowstone_dust", 4, 1, 3), d("gold_nugget", 4, 2, 5), d("amethyst_shard", 3, 1, 3), d("gold_ingot", 1, 1, 1));
        t(MythType.GEAR, d("iron_nugget", 5, 2, 5), d("redstone", 3, 1, 3), d("copper_ingot", 3, 1, 2), d("iron_ingot", 2, 1, 1));
    }
    public static List<Drop> table(MythType t) { return T.getOrDefault(t, T.get(MythType.NORMAL)); }

    /** Ticks between deliveries: 5 minutes at level 1, faster with level and bond, never under 1.5 minutes. */
    public static int period(int level, int bondLevel) {
        return Math.max(1800, 6000 - level * 20 - bondLevel * 300);
    }

    public static Drop roll(MythType t, Random r) {
        List<Drop> l = table(t); int total = 0; for (Drop d : l) total += d.weight();
        int k = r.nextInt(total);
        for (Drop d : l) { k -= d.weight(); if (k < 0) return d; }
        return l.get(0);
    }
    /** Amount delivered: the drop's range, plus one extra at level 60+ and another at 120+. */
    public static int count(Drop d, int level, Random r) {
        return d.min() + r.nextInt(d.max() - d.min() + 1) + (level >= 60 ? 1 : 0) + (level >= 120 ? 1 : 0);
    }
}
