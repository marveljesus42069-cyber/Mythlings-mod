package dev.mythlings.core;

/** Pure rule for Mythic shrine placement: about 1 chunk in 600 holds one, for one of the four Mythics. */
public final class ShrineRule {
    private ShrineRule() {}
    public static final String[] SPECIES = {"drakon", "nerox", "vorthrax", "amaterasu", "cheroxa", "eclydrax"};
    /** Index into SPECIES for the shrine in this chunk, or -1. */
    public static int shrineFor(int cx, int cz) {
        long h = cx * 341873128712L + cz * 132897987541L; h ^= h >>> 29; h *= 0x9E3779B97F4A7C15L; h ^= h >>> 32;
        if (Math.floorMod(h, 600L) != 0) return -1;
        return (int) Math.floorMod(h >>> 8, (long) SPECIES.length);
    }
}
