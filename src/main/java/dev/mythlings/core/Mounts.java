package dev.mythlings.core;

import java.util.*;

/**
 * Rules for riding Mythlings. Pure Java (unit tested by MountTest); the entity only asks this class what is allowed.
 * <ul>
 *   <li>Only some species are rideable ({@link MountSeats}, generated from the real models so the seat sits on the body).</li>
 *   <li>Four kinds: GROUND (walks, sprints, leaps, stomps), FLYING (takeoff, flight on stamina, landing), WATER (walks on water, surges),
 *       HOVER (skims a few blocks above any ground or water).</li>
 *   <li>Riding is gated by the owner's bond and the Mythling's level. Rarer/bigger mounts need much more bond; flying and special
 *       legendary mounts need Soulbound, which only Bond Treats can reach.</li>
 *   <li>Riding abilities unlock with bond level.</li>
 * </ul>
 */
public final class Mounts {
    private Mounts() {}

    public enum Kind { GROUND, FLYING, WATER, HOVER }

    /** Abilities a rider can use. {@code minBond} is the bond level (0 Wary .. 4 Soulbound) that unlocks it. */
    public enum RideAbility {
        SPRINT(1, "Sprint", "Hold sprint to run faster (drains stamina)."),
        LEAP(2, "Leap", "Jump to leap forward over gaps and fences."),
        STOMP(3, "Stomp", "Land a heavy jump: shockwave that pushes nearby foes."),
        TAKEOFF(1, "Takeoff", "Jump to take off (flying mounts)."),
        GLIDE(2, "Glide", "Hold jump in the air to glide and save stamina."),
        SOAR(3, "Soar", "Sprint in flight for a burst of speed."),
        SURGE(2, "Surge", "Sprint on water for a fast surge."),
        SKIM(2, "Skim", "Hover mounts keep a steady height above ground and water."),
        COMMAND_MOVE(3, "Rider command", "Use the Mythling's chosen move on the target you look at.");
        public final int minBond; public final String label, blurb;
        RideAbility(int b, String l, String d) { minBond = b; label = l; blurb = d; }
    }

    /** Everything the game needs to know about riding one species. */
    public record Profile(Kind kind, double seatY, double seatZ, int minLevel, int minBond, double speedBase, double leapPower, int staminaMax) {
        public boolean flies() { return kind == Kind.FLYING; }
    }

    public enum Result { OK, NOT_RIDEABLE, NOT_OWNER, ALREADY_RIDDEN, LEVEL_TOO_LOW, BOND_TOO_LOW, TOO_HURT, BUSY }

    /** Null when the species cannot be ridden. */
    public static Profile of(Species s) {
        MountSeats.Seat seat = MountSeats.TABLE.get(s.id());
        if (seat == null) return null;
        boolean leg = s.legendary();
        // Bond needed to climb on: common/uncommon Familiar, rare/epic Trusted, legendary Devoted. Flying/special legendary mounts: Soulbound.
        int bond = switch (s.rarity()) { case COMMON, UNCOMMON -> 1; case RARE, EPIC -> 2; case LEGENDARY, MYTHIC -> 3; };
        if (leg && seat.kind() != Kind.GROUND) bond = 4;
        if (seat.kind() == Kind.FLYING) bond = Math.max(bond, 3);
        int minLevel = switch (s.rarity()) { case COMMON -> 10; case UNCOMMON -> 15; case RARE -> 25; case EPIC -> 40; case LEGENDARY -> 70; case MYTHIC -> 70; };
        // Speed is a multiplier on the Mythling's own movement-speed attribute: heavy species stay slower than agile ones.
        double base = Math.max(1.6, Math.min(2.9, 1.5 + s.speed() / 70.0));   // QoL update: mounts are about 1.7x faster than before
        double leap = 0.5 + Math.min(0.35, s.height() * 0.08);
        int stamina = switch (seat.kind()) { case FLYING -> 1400; case HOVER -> 700; case WATER -> 900; case GROUND -> 500; };
        if (elite(s)) { base = Math.max(base, 3.3); leap = Math.max(leap, 1.1); stamina *= 3; }   // the best mounts in the game
        return new Profile(seat.kind(), seat.y(), seat.z(), minLevel, bond, base, leap, stamina);
    }

    /** The Mythic mounts (everything but Vorthrax): much faster, three times the stamina, higher speed cap. */
    public static boolean elite(Species s) { return s.mythic() && !s.id().equals("vorthrax"); }
    public static double speedCap(Species s, Kind k) { return elite(s) ? speedCap(k) * 1.9 : speedCap(k); }

    public static boolean rideable(Species s) { return MountSeats.TABLE.containsKey(s.id()); }

    public static List<String> rideableIds() { return List.copyOf(MountSeats.TABLE.keySet()); }

    /** Can this player get on right now? Wild Mythlings are never rideable: only the owner's own Mythling. */
    public static Result canMount(Species s, boolean isOwner, boolean owned, boolean alreadyRidden, boolean busy,
                                  int level, int bondLevel, double hpFraction) {
        Profile p = of(s);
        if (p == null) return Result.NOT_RIDEABLE;
        if (!owned || !isOwner) return Result.NOT_OWNER;
        if (alreadyRidden) return Result.ALREADY_RIDDEN;
        if (busy) return Result.BUSY;
        if (level < p.minLevel()) return Result.LEVEL_TOO_LOW;
        if (bondLevel < p.minBond()) return Result.BOND_TOO_LOW;
        if (hpFraction < 0.25) return Result.TOO_HURT;
        return Result.OK;
    }

    /** Short player-facing reason for a refused mount attempt. */
    public static String message(Result r, Species s) {
        Profile p = of(s);
        return switch (r) {
            case OK -> "";
            case NOT_RIDEABLE -> s.displayName() + " is not big enough to ride.";
            case NOT_OWNER -> s.displayName() + " only carries its own trainer.";
            case ALREADY_RIDDEN -> s.displayName() + " already has a rider.";
            case BUSY -> s.displayName() + " is busy.";
            case LEVEL_TOO_LOW -> s.displayName() + " must reach level " + p.minLevel() + " before it can carry you.";
            case BOND_TOO_LOW -> s.displayName() + " does not trust you enough yet (needs bond: " + bondName(p.minBond()) + ").";
            case TOO_HURT -> s.displayName() + " is too hurt to carry you.";
        };
    }

    public static String bondName(int level) { return new String[]{"Wary", "Familiar", "Trusted", "Devoted", "Soulbound"}[Math.max(0, Math.min(4, level))]; }

    /** Abilities the rider has at this bond level (kind-appropriate ones only). */
    public static EnumSet<RideAbility> abilities(Species s, int bondLevel) {
        EnumSet<RideAbility> out = EnumSet.noneOf(RideAbility.class);
        Profile p = of(s);
        if (p == null) return out;
        for (RideAbility a : RideAbility.values()) {
            if (bondLevel < a.minBond || !fits(p.kind(), a)) continue;
            out.add(a);
        }
        return out;
    }

    private static boolean fits(Kind k, RideAbility a) {
        return switch (a) {
            case SPRINT, LEAP, STOMP -> k == Kind.GROUND;
            case TAKEOFF, GLIDE, SOAR -> k == Kind.FLYING;
            case SURGE -> k == Kind.WATER;
            case SKIM -> k == Kind.HOVER;
            case COMMAND_MOVE -> true;
        };
    }

    /** Speed multiplier applied to the Mythling's movement attribute while ridden. Bond makes it a little faster; sprinting a lot. */
    public static double speedFactor(Profile p, int bondLevel, boolean sprinting, boolean sprintUnlocked, boolean staminaLeft) {
        double f = p.speedBase() * 1.25 * (0.85 + 0.05 * Math.max(0, Math.min(4, bondLevel)));   // walking 25% faster than before
        if (sprinting && sprintUnlocked && staminaLeft) f *= p.kind() == Kind.FLYING ? 2.1 : 2.3;   // sprint/surge much faster
        return f;
    }

    /** Stamina pool for this mount at this bond level: +10% per bond level (Soulbound mounts last 40% longer). */
    public static int staminaFor(Profile p, int bondLevel) { return (int) Math.round(p.staminaMax() * (1.0 + 0.1 * Math.max(0, Math.min(4, bondLevel)))); }

    /** Hard cap on blocks per tick so fast mounts never outrun chunk loading: ground 1.6 (32 b/s), water 1.6, hover 1.7, flying 2.0. */
    public static double speedCap(Kind k) { return switch (k) { case GROUND -> 1.6; case WATER -> 1.6; case HOVER -> 1.7; case FLYING -> 2.0; }; }

    /**
     * Stamina: drains while sprinting/surging/boosting/flying hard, refills when calm. Flying mounts drain slowly just to stay up
     * (gliding drains less) and must land when it hits 0; they never fall instantly, they glide down.
     */
    public static final class Stamina {
        private final int max; private int cur; private int regenDelay;
        public static final int DELAY = 12, GROUND_REGEN = 5, AIR_REGEN = 2;
        public Stamina(int max) { this.max = max; this.cur = max; }
        public int current() { return cur; }
        public int max() { return max; }
        public double fraction() { return max == 0 ? 0 : (double) cur / max; }
        public boolean any() { return cur > 0; }
        public void restore() { cur = max; regenDelay = 0; }
        /** @param use ticks-worth of drain this tick (0 = resting). */
        public void tick(int use, boolean onGroundOrWater) { tick(use, onGroundOrWater, false); }
        /** @param resting standing still: recovers 50% faster. */
        public void tick(int use, boolean onGroundOrWater, boolean resting) {
            if (use > 0) { cur = Math.max(0, cur - use); regenDelay = DELAY; return; }
            if (regenDelay > 0) { regenDelay--; return; }
            int r = onGroundOrWater ? GROUND_REGEN : AIR_REGEN;
            cur = Math.min(max, cur + (resting ? r + r / 2 : r));
        }
    }

    /** Flight tuning shared by the entity and the tests. */
    public static final class Flight {
        private Flight() {}
        public static final double MAX_CLIMB = 0.6, MAX_DESCENT = 0.8, GLIDE_FALL = 0.04, ACCEL = 0.16;
        /** Vertical speed from the rider's look pitch (degrees, negative = looking up) and forward input. */
        public static double vertical(double pitchDeg, double forward, boolean ascendKey, boolean descendKey, boolean gliding) {
            double v = 0;
            if (forward > 0) v = -Math.sin(Math.toRadians(pitchDeg)) * 0.8;
            if (ascendKey) v += 0.4;
            if (descendKey) v -= 0.4;
            if (gliding && v <= 0) v = Math.max(v, -GLIDE_FALL);
            return Math.max(-MAX_DESCENT, Math.min(MAX_CLIMB, v));
        }
        public static final double HOVER_SINK = 0.10;
        /** Letting go of every key must bring the mount down gently (otherwise it hovers until it runs out of stamina). */
        public static double settle(double v, boolean ascendKey, double forward) {
            return !ascendKey && forward <= 0 ? Math.min(v, -HOVER_SINK) : v;
        }
        /** Stamina cost per tick of the current flight action. */
        public static int drain(boolean boosting, boolean gliding, boolean climbing) {
            if (gliding) return 0;
            int d = 1;
            if (climbing) d += 1;
            if (boosting) d += 2;
            return d;
        }
    }

    /** Lerp-free smooth turning: rotate {@code cur} toward {@code target} by at most {@code maxStep} degrees (wraps at 180). */
    public static float turnToward(float cur, float target, float maxStep) {
        float d = target - cur;
        while (d > 180f) d -= 360f;
        while (d < -180f) d += 360f;
        if (d > maxStep) d = maxStep;
        if (d < -maxStep) d = -maxStep;
        return cur + d;
    }

    /** Max turn per tick: big heavy mounts turn slowly, light ones quickly. */
    public static float turnRate(Profile p, Species s) { return (float) Math.max(7.0, Math.min(20.0, 22.0 - s.height() * 2.2)) * (p.flies() ? 0.85f : 1f); }

    /** Where the rider sits, relative to the mount's feet in its own (yaw-rotated) frame. */
    public static double[] seat(Profile p, float scale) { return new double[]{0, p.seatY() * scale, p.seatZ() * scale}; }
}
