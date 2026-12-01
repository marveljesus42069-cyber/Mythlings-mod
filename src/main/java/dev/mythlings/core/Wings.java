package dev.mythlings.core;

/**
 * Mythlite Wings: a Mythlite Chestplate fused with an Elytra at a smithing table (chestplate protection plus wings) that fly much faster than an elytra. Hold forward while gliding and they accelerate along
 * your look direction up to 50 blocks/second (2.5 blocks/tick); at that speed they leave a glowing trail. Pure Java so it is unit
 * tested; the server hook is {@code dev.mythlings.item.WingsServer}.
 */
public final class Wings {
    /** Top speed in blocks per tick (2.5 = 50 blocks/second). */
    public static final double TOP = 2.5;
    /** Speed gained per tick while forward is held (reaches top speed from a normal glide in about 1.5 seconds). */
    public static final double ACCEL = 0.09;
    /** Trail speed in blocks per second. */
    public static final double TRAIL_BPS = 50.0;

    /** Next speed (blocks/tick): forward accelerates toward {@link #TOP}; otherwise the current speed is only capped. */
    public static double nextSpeed(double current, boolean forward) {
        double c = Math.max(0, current);
        return Math.min(TOP, forward ? c + ACCEL : c);
    }

    /** True when the wearer moved {@code blocksPerTick} this tick, i.e. is at trail speed (50 blocks/second, rounding tolerance). */
    public static boolean trailActive(double blocksPerTick) { return blocksPerTick * 20.0 >= TRAIL_BPS - 0.5; }

    /** Particles to place along a path of {@code length} blocks so the trail has no gaps (one every 0.6 blocks, at least one). */
    public static int trailPoints(double length) { return Math.max(1, (int) Math.ceil(length / 0.6)); }

    private Wings() {}
}
