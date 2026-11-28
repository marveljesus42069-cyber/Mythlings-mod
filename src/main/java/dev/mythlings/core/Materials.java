package dev.mythlings.core;

import java.util.List;

/**
 * Mythlite material family as plain data (no Minecraft types) so tests can check every material has its texture, model,
 * animation, loot/recipe and language entry. Mythlite is the ore that Mega Cores and MAX Crystals are made from:
 * transformations are gated by this material (and other late-game drops), NOT by Mythling level.
 */
public enum Materials {
    MYTHLITE_ORE("mythlite_ore", true, true),
    DEEPSLATE_MYTHLITE_ORE("deepslate_mythlite_ore", true, true),
    RAW_MYTHLITE("raw_mythlite", false, false),
    RAW_MYTHLITE_BLOCK("raw_mythlite_block", true, false),
    MYTHLITE_INGOT("mythlite_ingot", false, false),
    MYTHLITE_BLOCK("mythlite_block", true, false);

    public final String id; public final boolean block, ore;
    Materials(String id, boolean block, boolean ore) { this.id = id; this.block = block; this.ore = ore; }

    public static List<Materials> all() { return List.of(values()); }
}
