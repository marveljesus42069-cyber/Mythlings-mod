package dev.mythlings.core;

/** Visual-only health bar shown in the nameplate above a Mythling. Pure Java (tested by NamingTest). */
public final class HealthBar {
    private HealthBar() {}
    public static final int CELLS = 10;
    public static final char FULL = '\u2588', EMPTY = '\u2591';   // full block / light shade

    public static int filled(float health, float max) {
        if (!(max > 0f) || !(health > 0f)) return 0;
        return Math.max(1, Math.min(CELLS, Math.round(CELLS * Math.min(1f, health / max))));
    }
    public static String bar(float health, float max) {
        int f = filled(health, max); StringBuilder sb = new StringBuilder();
        for (int i = 0; i < CELLS; i++) sb.append(i < f ? FULL : EMPTY);
        return sb.toString();
    }
    /** Green above 60%, amber above 30%, red below. */
    public static int rgb(float health, float max) {
        float fr = max > 0f ? health / max : 0f;
        return fr > 0.6f ? 0x6CE06A : fr > 0.3f ? 0xFFC247 : 0xFF5252;
    }
}
