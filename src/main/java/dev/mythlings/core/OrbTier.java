package dev.mythlings.core;

public enum OrbTier {
    BASIC("basic_orb", 1.0), IMPROVED("improved_orb", 1.5), ADVANCED("advanced_orb", 2.2),
    RARE("rare_orb", 3.5), LEGENDARY("legendary_orb", 6.0), EVENT("event_orb", 4.0);
    public final String itemId; public final double multiplier;
    OrbTier(String id, double m) { this.itemId = id; this.multiplier = m; }
}
