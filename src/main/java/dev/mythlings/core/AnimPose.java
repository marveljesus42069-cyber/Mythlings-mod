package dev.mythlings.core;

/**
 * Whole-body pose offsets produced by the animation curves. Plain numbers so it can be unit tested.
 * Angles in radians, distances in model pixels (1/16 block). Conventions (Minecraft model space):
 *  pitch +  = lean forward / nose down;  dy + = DOWN;  forward + = toward the front;  sy/sxz are scale DELTAS (0 = unchanged).
 */
public final class AnimPose {
    public double pitch, yaw, roll, dy, forward, sy, sxz, head, headYaw, flare, tail, spin, tuck;

    public AnimPose add(AnimPose o) {
        pitch += o.pitch; yaw += o.yaw; roll += o.roll; dy += o.dy; forward += o.forward; sy += o.sy; sxz += o.sxz;
        head += o.head; headYaw += o.headYaw; flare += o.flare; tail += o.tail; spin += o.spin; tuck += o.tuck;
        return this;
    }
    public double[] asArray() { return new double[]{pitch, yaw, roll, dy, forward, sy, sxz, head, headYaw, flare, tail, spin, tuck}; }
    /** Which entries of asArray() are angles that wrap at 2*PI (a whole turn looks identical to none). */
    public static boolean isWrapping(int i) { return i == 1 || i == 11; }
}
