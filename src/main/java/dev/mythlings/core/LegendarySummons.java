package dev.mythlings.core;

import java.util.*;

/**
 * What it takes to wake a legendary. Pure data (tested by SummonTest); the Minecraft side only reads it.
 *
 * <p>One Legendary Summoning Orb per legendary, crafted like this (3x3, shaped):
 * <pre>  M G M
 *  E S E       M = Mythlite Ingot, G = a rare vanilla item (gate), E = Essence of the legendary's type, S = the legendary's Sigil
 *  M G M</pre>
 * <ul>
 *   <li><b>Sigil</b> (one per legendary) - found in structures: buried in a vault beneath another legendary's altar (the legendaries form a
 *       chain, so finding one altar leads you to the next) and, rarely, in the ordinary ruins, labs, sanctuaries, temples and wyrm ribcages.</li>
 *   <li><b>Essence</b> (one per type) - dropped by powerful wild Mythlings (Epic often, Rare rarely) and by defeated legendaries.</li>
 *   <li><b>Gate</b> - a rare vanilla item that makes the player explore the wider game too.</li>
 *   <li><b>Mythlite</b> - mined from the new ore.</li>
 * </ul>
 */
public final class LegendarySummons {
    private LegendarySummons() {}

    /** @param gate vanilla item id, @param lootTable datapack chest tables (path under chests/) the sigil can also turn up in */
    public record Recipe(String species, String orbId, String sigilId, String essenceId, MythType type, String gate, int gateCount, int mythlite,
                         String sigilHint) {}

    /** The order the shrines point at each other: the vault under shrine N holds the sigil of shrine N+1 (wrapping around). */
    public static final List<String> CHAIN = List.of("auralith", "hush", "tumbledown", "ostinato", "oomphalo", "nivalune", "kilnagog", "eldervine", "horologon", "scorvane");

    private static final Map<String, Recipe> BY_SPECIES = new LinkedHashMap<>();
    private static void add(String sp, String gate, String hint) {
        MythType t = Species.byId(sp).type();
        BY_SPECIES.put(sp, new Recipe(sp, sp + "_summoning_orb", sp + "_sigil", t.name().toLowerCase() + "_essence", t, gate, 2, 4, hint));
    }
    static {
        add("auralith",   "minecraft:golden_apple",      "Sealed in a Lullabloom sanctuary, and in a vault beneath the altar of Scorvane.");
        add("hush",       "minecraft:echo_shard",        "Hidden in Hushwood temples, and in a vault beneath the altar of Auralith.");
        add("tumbledown", "minecraft:netherite_scrap",   "Lost among old ruins, and in a vault beneath the altar of Hush.");
        add("ostinato",   "minecraft:breeze_rod",        "Left in Tinkerwaste labs, and in a vault beneath the altar of Tumbledown.");
        add("oomphalo",   "minecraft:heart_of_the_sea",  "Washed into coastal ruins, and in a vault beneath the altar of Ostinato.");
        add("nivalune",   "minecraft:dragon_breath",     "Frozen in far-off ruins, and in a vault beneath the altar of Oomphalo.");
        add("kilnagog",   "minecraft:ghast_tear",        "Carried in the wyrm ribcages, and in a vault beneath the altar of Nivalune.");
        add("eldervine",  "minecraft:wither_rose",       "Rooted in old ruins, and in a vault beneath the altar of Kilnagog.");
        add("horologon",  "minecraft:shulker_shell",     "Wound into Tinkerwaste labs, and in a vault beneath the altar of Eldervine.");
        add("scorvane",   "minecraft:ominous_bottle",    "Buried in Hushwood temples, and in a vault beneath the altar of Horologon.");
    }

    public static Optional<Recipe> forSpecies(String id) { return Optional.ofNullable(BY_SPECIES.get(id)); }
    public static Collection<Recipe> all() { return Collections.unmodifiableCollection(BY_SPECIES.values()); }

    /** Species whose sigil is held in the vault under the altar of {@code species}. */
    public static String nextInChain(String species) {
        int i = CHAIN.indexOf(species);
        return CHAIN.get((i + 1) % CHAIN.size());
    }

    /** Datapack chest tables (path under chests/) that may hold sigils, with the species they can hold. Vault tables are separate: see {@link #vaultTable}. */
    public static final Map<String, List<String>> SIGIL_TABLES = new LinkedHashMap<>();
    static {
        SIGIL_TABLES.put("chests/ruins",     List.of("tumbledown", "eldervine", "nivalune", "oomphalo"));
        SIGIL_TABLES.put("chests/lab",       List.of("horologon", "ostinato"));
        SIGIL_TABLES.put("chests/sanctuary", List.of("auralith"));
        SIGIL_TABLES.put("chests/temple",    List.of("hush", "scorvane"));
        SIGIL_TABLES.put("chests/wyrm",      List.of("kilnagog"));
    }

    /** Loot table path of the vault chest buried under a legendary's altar (datapack: vanilla loot only; the mod adds the sigil). */
    public static String vaultTable(String species) { return "chests/vault_" + species; }

    /** Chance that a defeated wild Mythling of this rarity drops one Essence of its type. */
    public static double essenceChance(Rarity r) {
        return switch (r) { case EPIC -> 0.35; case RARE -> 0.08; default -> 0.0; };
    }
    /** Does this type have an essence (every type that has a legendary). */
    public static boolean hasEssence(MythType t) { return BY_SPECIES.values().stream().anyMatch(r -> r.type() == t); }

    /** Rewards for defeating a wild summoned legendary (the capture path gives none of these - you get the legendary instead). */
    public static final int REWARD_ESSENCE_MIN = 2, REWARD_ESSENCE_MAX = 4, REWARD_MYTHLITE_MIN = 5, REWARD_MYTHLITE_MAX = 12;
    public static final double REWARD_SIGIL_CHANCE = 0.25;   // a sigil of the next legendary in the chain
}
