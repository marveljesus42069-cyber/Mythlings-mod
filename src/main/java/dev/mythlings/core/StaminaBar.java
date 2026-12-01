package dev.mythlings.core;

/**
 * Text stamina bar shown in the action bar while riding (the real HUD draw API of 26.2 could not be checked offline, and the action bar
 * needs none). Pure Java (StaminaBarTest): cells, colour and when to show it.
 */
public final class StaminaBar {
    private StaminaBar() {}
    public static final int CELLS = 20;

    public static String bar(double fraction) {
        int n = (int) Math.round(Math.max(0, Math.min(1, fraction)) * CELLS);
        return "▮".repeat(n) + "▯".repeat(CELLS - n);   // filled / empty rectangle
    }

    /** 0xRRGGBB: green when plenty, yellow at half, red when nearly empty. */
    public static int rgb(double fraction) { return fraction > 0.5 ? 0x55FF55 : fraction > 0.25 ? 0xFFDD33 : 0xFF5555; }

    /** Show while it is not full, in the air, or just after it filled up (so the bar does not vanish mid-sprint). */
    public static boolean show(double fraction, boolean airborne, int ticksSinceNotFull) { return fraction < 0.999 || airborne || ticksSinceNotFull < 40; }

    public static String label(double fraction, boolean flying) { return (flying ? "Flight " : "Stamina ") + Math.round(fraction * 100) + "%"; }
}
