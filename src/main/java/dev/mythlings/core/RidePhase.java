package dev.mythlings.core;

/**
 * The visible phase of a ridden Mythling. The server owns it and syncs it as one small int ({@link #pack}); clients derive the
 * animation from it (takeoff crouch and spring, wing beats, glide pose, landing flare), so nothing is sent per tick.
 * Pure Java (unit tested by MountTest).
 */
public enum RidePhase {
    GROUND(0), TAKEOFF(14), FLIGHT(0), GLIDE(0), LANDING(10);

    /** Fixed length in ticks for the timed phases, 0 for open-ended ones. */
    public final int ticks;
    RidePhase(int t) { ticks = t; }

    /**
     * Next phase. Only flying mounts ever leave GROUND. The mount takes off when the rider asks to go up on the ground with stamina left,
     * flies until it touches down (then flares through LANDING), may glide on request, and is forced to glide when stamina runs out
     * (it never just drops).
     */
    public static RidePhase next(RidePhase cur, boolean flies, boolean onGround, boolean wantUp, boolean wantGlide, boolean staminaLeft, int ticksInPhase) {
        if (!flies) return GROUND;
        switch (cur) {
            case GROUND:
                return onGround && wantUp && staminaLeft ? TAKEOFF : onGround ? GROUND : GLIDE;   // walked off an edge: glide, do not plummet
            case TAKEOFF:
                return ticksInPhase >= TAKEOFF.ticks ? FLIGHT : TAKEOFF;
            case FLIGHT:
                if (onGround && ticksInPhase > 6) return LANDING;
                return wantGlide || !staminaLeft ? GLIDE : FLIGHT;
            case GLIDE:
                if (onGround) return LANDING;
                return wantGlide || !staminaLeft ? GLIDE : FLIGHT;
            case LANDING:
                return ticksInPhase >= LANDING.ticks ? GROUND : LANDING;
            default: return GROUND;
        }
    }

    public boolean airborne() { return this == TAKEOFF || this == FLIGHT || this == GLIDE; }

    /** Packs phase (3 bits), sprint/boost flag (1 bit) and bond level (3 bits) into one synced int. */
    public static int pack(RidePhase p, boolean sprint, int bondLevel) {
        return p.ordinal() | (sprint ? 8 : 0) | (Math.max(0, Math.min(7, bondLevel)) << 4);
    }
    public static RidePhase phaseOf(int packed) { int o = packed & 7; return o < values().length ? values()[o] : GROUND; }
    public static boolean sprintOf(int packed) { return (packed & 8) != 0; }
    public static int bondOf(int packed) { return (packed >> 4) & 7; }
}
