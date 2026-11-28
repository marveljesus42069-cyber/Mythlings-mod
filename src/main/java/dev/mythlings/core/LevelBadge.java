package dev.mythlings.core;

/**
 * Purely visual level display (no gameplay effect): a tier name + colour and a row of 8 pips that fill as the level
 * rises (1 pip per 20 levels). Pure Java so it is unit tested; the renderer only turns it into text.
 */
public final class LevelBadge {
    private LevelBadge() {}
    public static final int PIPS = 8;
    public static final char FULL = '◆', EMPTY = '◇';   // diamonds: filled / empty

    public record Tier(String name, int minLevel, int rgb) {}
    public static final Tier[] TIERS = {
        new Tier("Fresh", 1, 0xB4B4B4), new Tier("Rising", 20, 0x7CE06A), new Tier("Seasoned", 40, 0x4FC3F7),
        new Tier("Veteran", 60, 0xB388FF), new Tier("Elite", 90, 0xFF8A65), new Tier("Champion", 120, 0xFFD54F),
        new Tier("Mythic", 150, 0x38E0C6),   // Mythlite teal
    };

    public static Tier tier(int level) {
        int lv = Levels.clamp(level); Tier t = TIERS[0];
        for (Tier c : TIERS) if (lv >= c.minLevel) t = c;
        return t;
    }
    public static int filledPips(int level) { return Math.max(1, Math.min(PIPS, (Levels.clamp(level) + 19) / 20)); }
    public static String pips(int level) {
        int f = filledPips(level); StringBuilder sb = new StringBuilder();
        for (int i = 0; i < PIPS; i++) sb.append(i < f ? FULL : EMPTY);
        return sb.toString();
    }
    public static String label(int level) { return "Lv." + Levels.clamp(level); }

    /** Caught marker (visual only): a filled orb glyph when the viewing player has caught this species, an empty ring if not. */
    public static final char CAUGHT = '●', NOT_CAUGHT = '○';
    public static final int CAUGHT_RGB = 0xFFD54F, NOT_CAUGHT_RGB = 0x6E6E6E;
    public static char caughtGlyph(boolean caught) { return caught ? CAUGHT : NOT_CAUGHT; }
}
