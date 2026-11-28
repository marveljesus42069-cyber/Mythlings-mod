package dev.mythlings.core;

public enum Rarity {
    COMMON(0.45), UNCOMMON(0.28), RARE(0.12), EPIC(0.06), LEGENDARY(0.03);
    /** Base catch rate before orb/health modifiers. */
    public final double baseCatchRate;
    Rarity(double r) { this.baseCatchRate = r; }
}
