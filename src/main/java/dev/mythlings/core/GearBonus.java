package dev.mythlings.core;

/**
 * Mythlite gear rules as plain numbers (no Minecraft types, so they are unit-tested offline).
 * Armor: each worn Mythlite piece cuts damage dealt BY Mythlings by 5% (full set = 20%), on top of diamond-level protection.
 * Weapons: a held Mythlite sword / axe / pickaxe / shovel / hoe deals 20% more damage TO Mythlings.
 */
public final class GearBonus {
    public static final float PER_PIECE_RESIST = 0.05f;
    public static final float WEAPON_BONUS = 0.20f;
    public static final int SET_SIZE = 4;

    /** Multiplier on damage a Mythling deals to something wearing {@code pieces} Mythlite armor pieces. */
    public static float takenMult(int pieces) {
        int p = Math.max(0, Math.min(SET_SIZE, pieces));
        return 1f - PER_PIECE_RESIST * p;
    }

    /** Multiplier on damage a Mythling takes from an attacker; {@code mythliteWeapon} = attacker holds Mythlite gear. */
    public static float dealtMult(boolean mythliteWeapon) { return mythliteWeapon ? 1f + WEAPON_BONUS : 1f; }

    private GearBonus() {}
}
