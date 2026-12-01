package dev.mythlings.core;

/**
 * Screen-space rotation for particles that must point along their own travel (bolts, icicles, slashes, streaks).
 * A billboard particle can only roll around the camera's view axis, so we project the world-space direction onto the camera's
 * right/up plane (built from the player's yaw and pitch) and return the angle of that projection. Sprites are drawn pointing
 * along +X. If a particle appears to point the wrong way round in game, flip {@link #SIGN} (the one place the handedness lives).
 */
public final class FxAlign {
    private FxAlign() {}
    /** +1 = positive roll turns the sprite counter-clockwise on screen (the expected Minecraft convention). */
    public static final double SIGN = 1.0;

    /** Roll (radians) that makes a +X-pointing sprite follow world direction (vx,vy,vz); NaN when the direction is (nearly) zero or along the view axis. */
    public static float roll(double vx, double vy, double vz, double yawDeg, double pitchDeg) {
        double yaw = Math.toRadians(yawDeg), pit = Math.toRadians(pitchDeg);
        double fx = -Math.sin(yaw) * Math.cos(pit), fy = -Math.sin(pit), fz = Math.cos(yaw) * Math.cos(pit);   // view direction
        double rx = -Math.cos(yaw), ry = 0, rz = -Math.sin(yaw);                                              // screen right
        double ux = ry * fz - rz * fy, uy = rz * fx - rx * fz, uz = rx * fy - ry * fx;                         // screen up = right x forward
        double sx = vx * rx + vy * ry + vz * rz, sy = vx * ux + vy * uy + vz * uz;
        if (Math.hypot(sx, sy) < 1e-7) return Float.NaN;
        return (float) (SIGN * Math.atan2(sy, sx));
    }
}
