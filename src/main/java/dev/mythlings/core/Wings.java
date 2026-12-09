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

    // ---- Overdrive: right-click while gliding. 5 seconds at 100 blocks/second, then a 60 second recharge (counted from activation). ----
    public static final int OVERDRIVE_TICKS = 100, OVERDRIVE_COOLDOWN_TICKS = 1200, OVERDRIVE_RAMP_TICKS = 6;
    /** Overdrive speed in blocks per tick (5.0 = 100 blocks/second). */
    public static final double OVERDRIVE_SPEED = 5.0;
    /** Speed during overdrive {@code tickInto} ticks after activation (ramps up in a few ticks so it feels like ignition), 0 once over. */
    public static double overdriveSpeed(int tickInto) {
        if (tickInto < 0 || tickInto >= OVERDRIVE_TICKS) return 0;
        return OVERDRIVE_SPEED * Math.min(1.0, (tickInto + 1) / (double) OVERDRIVE_RAMP_TICKS);
    }
    /** Waiting this long since the last Overdrive (3 minutes) stores an overcharge. */
    public static final int OVERCHARGE_IDLE_TICKS = 3600;
    public static final int OVERCHARGE_TICKS = 150;
    public static boolean overcharged(int sinceLast) { return sinceLast >= OVERCHARGE_IDLE_TICKS; }
    public static int duration(boolean charged) { return charged ? OVERCHARGE_TICKS : OVERDRIVE_TICKS; }
    public static double overdriveSpeed(int tickInto, boolean charged) {
        if (tickInto < 0 || tickInto >= duration(charged)) return 0;
        return OVERDRIVE_SPEED * Math.min(1.0, (tickInto + 1) / (double) OVERDRIVE_RAMP_TICKS);
    }
    /** Ticks left on the recharge, given ticks since activation (0 = ready). */
    public static int cooldownLeft(int sinceActivation) { return Math.max(0, OVERDRIVE_COOLDOWN_TICKS - Math.max(0, sinceActivation)); }

    private Wings() {}

    /** 10-cell boost meter: draining during Overdrive, refilling while it recharges, full when ready. */
    public static String meter(int into) {
        double f;
        if (into < 0 || into >= OVERDRIVE_COOLDOWN_TICKS) f = 1.0;
        else if (into < OVERDRIVE_TICKS) f = 1.0 - (double) into / OVERDRIVE_TICKS;
        else f = (double) (into - OVERDRIVE_TICKS) / (OVERDRIVE_COOLDOWN_TICKS - OVERDRIVE_TICKS);
        int n = (int) Math.round(f * 10);
        return "\u2590" + "\u2588".repeat(n) + "\u2591".repeat(10 - n) + "\u258C";
    }

    /** Speed (blocks/tick) allowed while the chunks ahead are not loaded yet: flying faster than the world can generate forces the server to generate
     *  chunks synchronously and freezes the game, so outrunning the loaded area is capped at 20 blocks/second until the chunks catch up. */
    public static final double UNLOADED_AHEAD_CAP = 1.0;
    public static double safeSpeed(double want, boolean chunkAheadLoaded) { return chunkAheadLoaded ? want : Math.min(want, UNLOADED_AHEAD_CAP); }
}
