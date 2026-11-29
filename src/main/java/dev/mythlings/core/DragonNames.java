package dev.mythlings.core;

/** Personal names for the two space dragons. Deterministic from a seed so tests and saves agree. */
public final class DragonNames {
    private DragonNames() {}
    public static final String[] COSMIC = {"Astralyth", "Nebulorn", "Vesperax", "Quasaryn", "Orionael", "Stellavar",
        "Cometh", "Galaxiel", "Lyranthos", "Solenara", "Pulsarok", "Andromeda", "Zenithra", "Aurorax", "Celestine", "Novaryn"};
    public static final String[] ALIEN = {"Xylothrax", "Zorvaag", "Vrynth", "Quorlax", "Ixzarith", "Nyxxal", "Thraxul", "Ooglyth",
        "Xenomaw", "Vorpaxis", "Kzyrrak", "Skrellix", "Ylorgon", "Zhaarun", "Mnemox", "Umbraxa"};

    /** @return the personal name pool for a species id, or null if the species gets no personal name. */
    public static String[] poolFor(String speciesId) {
        return switch (speciesId) { case "cosmic_dragon" -> COSMIC; case "alien_dragon" -> ALIEN; default -> null; };
    }
    public static String pick(String speciesId, long seed) {
        String[] p = poolFor(speciesId);
        return p == null ? null : p[(int) Math.floorMod(seed * 0x9E3779B97F4A7C15L >>> 17, (long) p.length)];
    }
    /** e.g. "Astralyth the Cosmic Dragon". */
    public static String full(String speciesId, String speciesName, long seed) {
        String n = pick(speciesId, seed);
        return n == null ? speciesName : n + " the " + speciesName;
    }
}
