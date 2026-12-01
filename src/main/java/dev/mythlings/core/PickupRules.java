package dev.mythlings.core;

/**
 * Rules for picking a Mythling up with an empty hand and carrying it. Pure Java (PickupTest); the entity/event code only asks this class.
 * <ul>
 *   <li>Small ones ride on your shoulder, medium ones are carried in your arms. Big ones, mounts, legendaries and Titan-scale giants never.</li>
 *   <li>Your own Mythlings can be picked up any time (unless busy: in an orb capture, charging a move, ridden).</li>
 *   <li>Wild ones need enough friendliness (temperament + bond points); in the middle band it is a chance, below it they are startled.</li>
 *   <li>Mythlings owned by someone else are never picked up.</li>
 * </ul>
 */
public final class PickupRules {
    private PickupRules() {}

    public enum Size { SMALL, MEDIUM, BIG, MOUNT, TITAN }
    public enum Carry { NONE, SHOULDER, ARMS }
    public enum Result { OK, TOO_BIG, MOUNT, TITAN, LEGENDARY, NOT_YOURS, BUSY, ALREADY_CARRYING, STARTLED }

    public static final double SMALL_MAX = 0.95, MEDIUM_MAX = 1.6, TITAN_MIN = 3.0;
    public static final int WILD_SURE = 50, WILD_MAYBE = 25;

    /** Size class from the species and the active form's scale (a Mega form of a small species is no longer small). */
    public static Size size(Species s, double formScale) {
        if (Mounts.rideable(s)) return Size.MOUNT;
        double h = Math.max(s.height(), s.width()) * Math.max(1.0, formScale);
        if (h >= TITAN_MIN) return Size.TITAN;
        if (h <= SMALL_MAX) return Size.SMALL;
        if (h <= MEDIUM_MAX) return Size.MEDIUM;
        return Size.BIG;
    }

    public static Carry carry(Size s) { return s == Size.SMALL ? Carry.SHOULDER : s == Size.MEDIUM ? Carry.ARMS : Carry.NONE; }

    /** 0..100+: how much a wild Mythling trusts a stranger. Temperament sets the base, bond points (treats) add up to +50. */
    public static int friendliness(Temperament t, int bondPoints, boolean recentlyHurt) {
        int base = switch (t) { case PEACEFUL -> 60; case CURIOUS -> 50; case NEUTRAL -> 30; case SHY -> 20; case TERRITORIAL -> 5; case AGGRESSIVE -> 0; };
        int v = base + Math.min(50, Math.max(0, bondPoints) / 4);
        return recentlyHurt ? Math.max(0, v - 60) : v;
    }

    /**
     * @param roll uniform 0..1 (only used for wild Mythlings in the middle band; pass any value otherwise)
     * @param owned owned by anyone; isOwner owned by THIS player
     */
    public static Result check(Species s, double formScale, boolean owned, boolean isOwner, boolean busy, boolean playerAlreadyCarrying,
                               int bondPoints, boolean recentlyHurt, double roll) {
        if (owned && !isOwner) return Result.NOT_YOURS;
        Size sz = size(s, formScale);
        if (sz == Size.TITAN) return Result.TITAN;
        if (sz == Size.MOUNT) return Result.MOUNT;
        if (s.legendary()) return Result.LEGENDARY;
        if (sz == Size.BIG) return Result.TOO_BIG;
        if (busy) return Result.BUSY;
        if (playerAlreadyCarrying) return Result.ALREADY_CARRYING;
        if (isOwner) return Result.OK;
        int f = friendliness(s.temperament(), bondPoints, recentlyHurt);
        if (f >= WILD_SURE) return Result.OK;
        if (f < WILD_MAYBE) return Result.STARTLED;
        double chance = (f - WILD_MAYBE) / (double) (WILD_SURE - WILD_MAYBE);
        return roll < chance ? Result.OK : Result.STARTLED;
    }

    /** True when a startled wild Mythling should turn on the player (territorial/aggressive) instead of just hopping away. */
    public static boolean startleAttacks(Temperament t) { return t.hostile; }

    public static String message(Result r, Species s) {
        String n = s.displayName();
        return switch (r) {
            case OK -> "You pick up " + n + ".";
            case TOO_BIG -> n + " is too big to carry.";
            case MOUNT -> n + " is a mount: ride it instead.";
            case TITAN -> n + " is far too huge to lift.";
            case LEGENDARY -> n + " is not something you can simply pick up.";
            case NOT_YOURS -> n + " belongs to another trainer.";
            case BUSY -> n + " is busy right now.";
            case ALREADY_CARRYING -> "Your arms are full. Put your Mythling down first.";
            case STARTLED -> n + " got startled!";
        };
    }

    /** How far in front of the player (blocks) a carried Mythling is set down on the ground; sneak-click in the air uses the same. */
    public static final double PUT_DOWN_DISTANCE = 1.2;
}
