package dev.mythlings.core;

/**
 * The capture animation, as pure timing data. A thrown orb that connects: the Mythling is ABSORBed (spins and shrinks into
 * the orb), the orb SHAKEs 1-3 times (clicking each time), then either settles (success: 3 shakes + click) or the Mythling
 * BREAKs out (failure after 1-3 shakes, the 3-shake failure being the "so close!" one).
 * The server owns the outcome; clients only need (startTick, code) to play the same animation from the game clock.
 */
public record CaptureSeq(boolean success, int shakes) {
    public static final int ABSORB = 14, SHAKE = 16, SETTLE = 12, BREAK = 14;

    public static CaptureSeq plan(boolean success, double r) {
        r = Math.max(0, Math.min(0.999999, r));
        return new CaptureSeq(success, success ? 3 : 1 + (int) (r * 3));
    }
    public int total() { return ABSORB + shakes * SHAKE + (success ? SETTLE : BREAK); }
    /** Tick at which shake i (0-based) makes its "click". */
    public int clickTick(int i) { return ABSORB + (i + 1) * SHAKE - 2; }
    /** Tick at which the final outcome happens (settle flash or break-out). */
    public int outcomeTick() { return ABSORB + shakes * SHAKE; }

    public int encode() { return shakes * 2 + (success ? 1 : 0); }
    public static CaptureSeq decode(int code) { return new CaptureSeq((code & 1) == 1, Math.max(1, Math.min(3, code >> 1))); }
}
