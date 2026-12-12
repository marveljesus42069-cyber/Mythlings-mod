package dev.mythlings.core;

import java.util.*;

/** The four Mythics are woken with a Relic: right-click the ground with it. Pure data (tested by MythicTest). Crafted 3x3: M E M / E X E / M E M
 *  with M = Mythlite Ingot, E = Legendary Essence, X = the gate item below. */
public final class MythicRelics {
    private MythicRelics() {}
    public record Relic(String species, String itemId, String gate, String omen) {}
    private static final Map<String, Relic> BY = new LinkedHashMap<>();
    private static void add(String sp, String gate, String omen) { BY.put(sp, new Relic(sp, sp + "_relic", gate, omen)); }
    static {
        add("drakon",    "minecraft:dragon_head",   "The air gets hot. Something with a stinger is arriving, and it is excited about it.");
        add("nerox",     "minecraft:conduit",       "The ground sweats. Something enormous is surfacing through the earth, and it is grinning.");
        add("vorthrax",  "minecraft:nether_star",   "Violet light cracks the sky. No one named what is coming, so it came anyway.");
        add("amaterasu", "minecraft:totem_of_undying", "Dawn arrives early, and it has nine tails.");
        add("eclydrax",  "minecraft:end_crystal",   "The stars above the shrine go out one by one. Something is folding the sky shut from the far side.");
        add("cheroxa",   "minecraft:spider_eye",    "The grass goes grey, then glows. Something with too many heads is climbing out of the mud.");
    }
    public static Collection<Relic> all() { return Collections.unmodifiableCollection(BY.values()); }
    public static Optional<Relic> forSpecies(String id) { return Optional.ofNullable(BY.get(id)); }
}
