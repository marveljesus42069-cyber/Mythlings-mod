package dev.mythlings.core;

/**
 * "Giants feel big": camera shake strength and roar timing for very large Mythlings (Ruinmaw, Cragtyrant, Hollowstar and other
 * Titan-scale ones, plus Mega/MAX forms). Pure Java (GiantFxTest): the client asks for a shake amplitude, the server for roar sounds.
 */
public final class GiantFx {
    private GiantFx() {}
    public static final double MIN_HEIGHT = 3.0, MAX_RANGE = 40.0;
    public static final int ROAR_COOLDOWN = 240;

    public static boolean isGiant(Species s, double formScale) { return Math.max(s.height(), s.width()) * Math.max(1.0, formScale) >= MIN_HEIGHT; }

    /** Shake range in blocks: bigger giants shake from further away. */
    public static double range(Species s, double formScale) { return Math.min(MAX_RANGE, 10.0 + 4.0 * Math.max(s.height(), s.width()) * Math.max(1.0, formScale)); }

    /**
     * Camera shake amplitude in degrees for one giant. Stronger on each footstep (stepPhase 0..1, peaks at 0), fades with distance,
     * is zero when the giant is not walking.
     */
    public static double shake(Species s, double formScale, double distance, double horizontalSpeed, double stepPhase) {
        if (!isGiant(s, formScale) || horizontalSpeed < 0.02) return 0;
        double range = range(s, formScale);
        if (distance >= range) return 0;
        double falloff = 1.0 - distance / range;
        double thump = Math.pow(Math.max(0, Math.cos(stepPhase * Math.PI)), 6);   // sharp pulse at the footfall
        double size = Math.min(1.5, Math.max(Math.max(s.height(), s.width()) * Math.max(1.0, formScale) / 6.0, 0.4));
        return Math.min(2.0, 1.6 * falloff * falloff * thump * size * Math.min(1.0, horizontalSpeed / 0.15));
    }

    /** Footstep period in ticks: heavier giants step slower. */
    public static int stepTicks(Species s, double formScale) { return (int) Math.round(8 + 2.5 * Math.max(s.height(), s.width()) * Math.max(1.0, formScale)); }

    /** Pitch of the roar: bigger is deeper (0.5..1.0). */
    public static float roarPitch(Species s, double formScale) { return (float) Math.max(0.5, 1.1 - 0.08 * Math.max(s.height(), s.width()) * Math.max(1.0, formScale)); }

    /** Should a giant roar now? When it notices a target for the first time, and at most once per cooldown. */
    public static boolean shouldRoar(boolean hasTarget, boolean hadTarget, int ticksSinceRoar) { return hasTarget && !hadTarget && ticksSinceRoar >= ROAR_COOLDOWN; }
}
