package dev.mythlings.core;

/**
 * The visual "shape" of an ability: how the body winds up, strikes and recovers. Pure data, no Minecraft types.
 * t runs 0..1 over {@code ticks}; the ability's effect lands at {@code windup} (the impact frame), so a player can read
 * the telegraph and dodge. Hold styles (guard/heal) ramp up to {@code windup}, hold, then ease out.
 * Legendary-only styles are never used by ordinary species' abilities (checked in AnimTest).
 */
public enum AnimStyle {
    //          ticks windup rise  hold  telegraph legendaryOnly holdStyle
    LUNGE(      12, 0.40, 0.08, 0.00, false, false, false),   // quick forward thrust
    BONK(       16, 0.45, 0.12, 0.00, false, false, false),   // head rears back, slams down
    SLAM(       26, 0.55, 0.07, 0.00, true,  false, false),   // rears up, crashes down and squashes
    WHIP(       16, 0.35, 0.14, 0.00, false, false, false),   // body twist, tail/limb lash
    SPIT(       18, 0.50, 0.08, 0.00, true,  false, false),   // cheeks puff, head jerks forward
    BURST(      24, 0.60, 0.07, 0.00, true,  false, false),   // inflates and shudders, then pops outward
    CHARGE(     20, 0.45, 0.08, 0.00, false, false, false),   // crouches back, dashes forward
    SPIN(       22, 0.30, 0.20, 0.00, false, false, false),   // full body whirl
    BEAM(       30, 0.60, 0.08, 0.15, true,  false, false),   // stands tall, braces, holds the shot
    FLARE(      24, 0.50, 0.08, 0.00, true,  false, false),   // spreads wings/arms wide and shudders
    CURL(       40, 0.25, 0.00, 0.00, false, false, true),    // hunker down (guard)
    MEND(       50, 0.30, 0.00, 0.00, false, false, true),    // gentle rise and sway (heal)
    // ---- Legendary exclusives ----
    DECREE(     40, 0.65, 0.06, 0.10, true,  true,  false),   // rises to full height, rings spin up, delivers judgement
    CATACLYSM(  44, 0.62, 0.06, 0.00, true,  true,  false),   // leaps high, comes down like a falling sky
    BASTION(    60, 0.25, 0.00, 0.00, true,  true,  true),    // slow majestic guard, plates/wings spread
    REVERIE(    70, 0.30, 0.00, 0.00, true,  true,  true),    // floats upward, bathed in a slow turn
    // ---- Transformation animations (not tied to abilities; played when a form starts/ends or when evolving) ----
    MORPH(      36, 0.50, 0.10, 0.00, true,  false, false),   // crouches and inflates, then bursts into the new body with limbs spread
    EVOLVE(     50, 0.60, 0.10, 0.00, true,  false, false);   // rises and spins in a cocoon of light, snaps out into the next stage

    public final int ticks; public final double windup, rise, hold;
    public final boolean telegraph, legendaryOnly, holdStyle;

    AnimStyle(int ticks, double windup, double rise, double hold, boolean telegraph, boolean legendaryOnly, boolean holdStyle) {
        this.ticks = ticks; this.windup = windup; this.rise = rise; this.hold = hold;
        this.telegraph = telegraph; this.legendaryOnly = legendaryOnly; this.holdStyle = holdStyle;
    }

    /** Server tick (counted from the start of the animation) at which the ability's effect is applied. */
    public int impactTick() { return Math.max(1, (int) Math.round(ticks * windup)); }
}
