package dev.mythlings.core;

import java.util.Random;

/** All animation maths as pure functions (no Minecraft types), so it is unit tested and the model only applies the result. */
public final class AnimCurves {
    private AnimCurves() {}
    public static final double TAU = Math.PI * 2;

    static double clamp(double x) { return x < 0 ? 0 : Math.min(x, 1); }
    static double sm(double a, double b, double x) { double u = clamp((x - a) / (b - a)); return u * u * (3 - 2 * u); }

    /** 1 during the wind-up (ramping in), falling to 0 just after the impact frame. */
    static double wind(AnimStyle s, double t) { return sm(0, s.windup, t) * (1 - sm(s.windup, s.windup + s.rise, t)); }
    /** 0 until the impact frame, snaps up, optionally holds, then eases out by t=1. */
    static double hit(AnimStyle s, double t) { return sm(s.windup, s.windup + s.rise, t) * (1 - sm(s.windup + s.rise + s.hold, 1.0, t)); }
    /** Ramp up to the impact frame, hold, ease out over the last quarter (guard / heal). */
    static double held(AnimStyle s, double t) { return sm(0, s.windup, t) * (1 - sm(0.75, 1.0, t)); }

    /** Pose of an ability animation at progress t (0..1). Neutral at both ends. */
    public static AnimPose attack(AnimStyle s, double t) {
        t = clamp(t);
        double w = wind(s, t), h = hit(s, t), k = held(s, t);
        AnimPose p = new AnimPose();
        switch (s) {
            case LUNGE -> { p.pitch = -0.25 * w + 0.35 * h; p.forward = -2 * w + 5 * h; p.head = -0.2 * w + 0.3 * h; p.sy = -0.06 * w; }
            case BONK -> { p.head = -0.7 * w + 0.9 * h; p.pitch = -0.15 * w + 0.2 * h; p.forward = 1.5 * h; p.dy = h; }
            case SLAM -> { p.pitch = -0.55 * w + 0.6 * h; p.dy = -4 * w + 2 * h; p.flare = 0.5 * w - 0.2 * h; p.sy = 0.08 * w - 0.15 * h; p.sxz = -0.04 * w + 0.1 * h; }
            case WHIP -> { p.yaw = -0.7 * w + 1.0 * h; p.tail = -0.6 * w + 1.4 * h; p.roll = 0.1 * h; p.pitch = 0.1 * h; }
            case SPIT -> { p.head = -0.6 * w + 0.55 * h; p.pitch = -0.2 * w + 0.12 * h; p.forward = -w + 2 * h; p.sxz = 0.08 * w - 0.05 * h; }
            case BURST -> { p.sxz = 0.25 * w - 0.1 * h; p.sy = -0.18 * w + 0.1 * h; p.flare = 0.9 * h; p.roll = Math.sin(t * 70) * 0.06 * w; }
            case CHARGE -> { p.pitch = -0.4 * w + 0.45 * h; p.forward = -4 * w + 8 * h; p.head = -0.3 * w + 0.2 * h; p.tuck = 0.5 * h; p.sy = -0.1 * w; }
            case SPIN -> { p.yaw = TAU * sm(0.15, 0.85, t); p.sy = -0.08 * Math.sin(Math.PI * clamp(t)); p.roll = 0.15 * Math.sin(Math.PI * sm(0.15, 0.85, t)); }
            case BEAM -> { p.pitch = -0.35 * w + 0.1 * h; p.head = -0.5 * w + 0.3 * h; p.dy = -2 * w; p.forward = -3 * w + 3 * h; p.flare = 0.4 * w + 0.2 * h; }
            case FLARE -> { p.flare = 1.0 * w + 1.2 * h; p.dy = -2 * w; p.pitch = -0.2 * w; p.roll = Math.sin(t * 60) * 0.05 * w; }
            case CURL -> { p.sy = -0.22 * k; p.sxz = 0.12 * k; p.pitch = 0.3 * k; p.head = 0.4 * k; p.dy = 2 * k; p.flare = -0.4 * k; }
            case MEND -> { p.dy = -3 * k; p.roll = Math.sin(t * 22) * 0.1 * k; p.head = -0.3 * k; p.flare = 0.5 * k; }
            case DECREE -> { p.pitch = -0.5 * w + 0.25 * h; p.dy = -6 * w + h; p.head = -0.8 * w + 0.6 * h; p.flare = 0.9 * w + 0.5 * h;
                p.spin = TAU * sm(0, s.windup, t); p.sy = 0.08 * w; p.forward = -3 * w + 6 * h; }
            case CATACLYSM -> { p.dy = -14 * w + 3 * h; p.pitch = -0.4 * w + 0.7 * h; p.flare = 1.1 * w; p.sy = -0.2 * h;
                p.spin = 2 * TAU * sm(0, 1, t); }
            case BASTION -> { p.sxz = 0.06 * k; p.dy = 1.5 * k; p.flare = 1.0 * k; p.head = -0.2 * k; p.spin = TAU * sm(0, 1, t); }
            case MORPH -> { p.sy = -0.25 * w + 0.18 * h; p.sxz = 0.2 * w - 0.12 * h; p.dy = 3 * w - h; p.pitch = -0.2 * w + 0.15 * h;
                p.roll = Math.sin(t * 50) * 0.08 * w; p.flare = 1.2 * h; p.head = -0.3 * w + 0.4 * h; p.tail = 1.0 * h; }
            case EVOLVE -> { p.dy = -5 * w + h; p.sxz = -0.15 * w + 0.1 * h; p.sy = 0.2 * w - 0.12 * h; p.head = -0.4 * w + 0.3 * h;
                p.flare = 0.6 * w + 0.4 * h; p.spin = TAU * sm(0, s.windup, t); p.yaw = TAU * sm(0, s.windup, t); p.roll = Math.sin(t * 40) * 0.05 * w; }
            case REVERIE -> { p.dy = -5 * k; p.head = -0.5 * k; p.flare = 0.8 * k; p.roll = Math.sin(t * 18) * 0.08 * k; p.spin = TAU * sm(0, 1, t); }
        }
        return p;
    }

    /** Hit reaction. h = 1 right after being hit, falling to 0. */
    public static AnimPose hurt(double h) {
        h = clamp(h);
        AnimPose p = new AnimPose();
        p.forward = -2 * h; p.head = -0.4 * h; p.pitch = -0.12 * h; p.sy = -0.1 * h; p.roll = Math.sin(h * Math.PI * 3) * 0.15 * h;
        return p;
    }

    /** Running lean and jump/fall squash-and-stretch. speed is 0..1 (see model); vy in blocks/tick. */
    public static AnimPose locomotion(double speed, boolean airborne, double vy, MoveStyle style) {
        AnimPose p = new AnimPose();
        if (airborne) {
            if (vy > 0.05) { p.sy = 0.12; p.sxz = -0.05; p.tuck = 0.7; p.pitch = -0.1; }
            else { p.sy = 0.05; p.tuck = -0.3; p.flare = 0.3; p.pitch = 0.08; }
            return p;
        }
        if (style != MoveStyle.HOP) p.pitch = 0.18 * sm(0.5, 1.0, speed) + (style == MoveStyle.FLOAT ? 0.06 * speed : 0);
        return p;
    }

    // ---------------- Capture ----------------
    /** Body pose while being captured. tick counts from the moment the orb hit. Neutral before the start and after a break-out ends. */
    public static AnimPose capture(CaptureSeq seq, double tick) {
        AnimPose p = new AnimPose();
        if (tick <= 0) return p;
        final double tiny = -0.96;
        if (tick < CaptureSeq.ABSORB) {                       // spins and shrinks into the orb
            double k = sm(0, CaptureSeq.ABSORB, tick);
            p.sxz = p.sy = tiny * k; p.yaw = 2 * TAU * k; p.dy = -6 * k; p.flare = -0.5 * k;
            return p;
        }
        double after = tick - CaptureSeq.ABSORB, held = seq.shakes() * CaptureSeq.SHAKE;
        if (after < held || seq.success()) {                  // inside the orb: gone (the orb shakes, the creature is not drawn big)
            p.sxz = p.sy = tiny; p.dy = -6; p.roll = Math.sin(after / CaptureSeq.SHAKE * TAU) * 0.3;
            return p;
        }
        double k = sm(0, CaptureSeq.BREAK, after - held);     // failure: pops back out with overshoot
        double pop = (1 - k) * tiny + 0.14 * Math.sin(Math.PI * k);
        p.sxz = p.sy = pop; p.dy = -6 * (1 - k); p.yaw = TAU * k; p.flare = 0.8 * Math.sin(Math.PI * k);
        return p;
    }

    // ---------------- Swimming and flying ----------------
    /** In water: lean into a horizontal swimming posture, kick/paddle the limbs, sway the tail and bob on the surface. */
    public static AnimPose swim(double age, double speed) {
        AnimPose p = new AnimPose(); double sp = clamp(speed);
        p.pitch = 0.18 + 0.3 * sp + 0.05 * Math.sin(age * 0.25);
        p.tail = Math.sin(age * (0.25 + 0.3 * sp)) * (0.5 + 0.5 * sp);
        p.tuck = Math.sin(age * (0.3 + 0.3 * sp)) * (0.4 + 0.5 * sp);
        p.roll = Math.sin(age * 0.17) * 0.07; p.dy = 1.0 + Math.sin(age * 0.1) * 1.2;
        return p;
    }

    /** Hovering/flying species: float up and down, bank gently, lean into forward flight and keep the wings beating. */
    public static AnimPose fly(double age, double speed) {
        AnimPose p = new AnimPose(); double sp = clamp(speed);
        p.dy = -1.5 + Math.sin(age * 0.12) * 1.5; p.pitch = 0.1 + 0.3 * sp; p.roll = Math.sin(age * 0.07) * (0.06 + 0.08 * sp);
        p.flare = 0.15 + 0.15 * Math.sin(age * 0.9) * (0.5 + sp); p.tail = Math.sin(age * 0.2) * 0.3; p.tuck = 0.6;
        return p;
    }

    // ---------------- Idle personality ----------------
    /** A fixed fingerprint per species so no two creatures breathe, glance or fidget the same way. */
    public record Personality(float breathRate, float breathAmp, int glanceEvery, float glanceAmp, int fidget, float phase) {
        public static Personality of(String id, boolean legendary) {
            Random r = new Random(id.hashCode() * 2654435761L);
            float rate = (legendary ? 0.045f : 0.08f) + r.nextFloat() * (legendary ? 0.03f : 0.06f);
            float amp = (legendary ? 0.015f : 0.025f) + r.nextFloat() * (legendary ? 0.02f : 0.03f);
            int every = (legendary ? 160 : 90) + r.nextInt(legendary ? 120 : 110);
            float glance = 0.35f + r.nextFloat() * 0.6f;
            return new Personality(rate, amp, every, glance, r.nextInt(4), r.nextFloat() * 6.28f);
        }
    }

    public static AnimPose idle(Personality q, double age) {
        AnimPose p = new AnimPose();
        double breath = Math.sin(age * q.breathRate() + q.phase());
        p.sy = q.breathAmp() * breath; p.sxz = -q.breathAmp() * 0.4 * breath;
        p.head = 0.04 * Math.sin(age * q.breathRate() * 0.5 + q.phase());
        double c = (age + q.phase() * 40) % q.glanceEvery();
        double bump = c < 36 ? Math.sin(Math.PI * c / 36) : 0;
        long cycle = (long) ((age + q.phase() * 40) / q.glanceEvery());
        double dir = (cycle % 2 == 0) ? 1 : -1;
        p.headYaw = q.glanceAmp() * bump * dir;
        switch (q.fidget()) {
            case 0 -> p.tail = 0.4 * bump * dir;                       // tail twitch while glancing
            case 1 -> p.roll = 0.08 * bump * dir;                      // tilts its whole body
            case 2 -> p.roll = 0.05 * Math.sin(age * 0.05 + q.phase()); // weight shift
            default -> p.dy = 0.35 * Math.max(0, Math.sin(age * 0.6) * bump);  // little shudder
        }
        return p;
    }

    // ---------------- Pivoted transform ----------------
    /**
     * Minecraft draws a part as: translate(t) * Rz*Ry*Rx * Scale * point. To rotate/scale the body about a pivot P (body centre,
     * not the model origin 24px above the feet) and also move it by d, the part's translation must be t = P + d - R*S*P.
     */
    public static double[] originFor(double[] pivot, double xr, double yr, double zr, double sx, double sy, double sz, double[] d) {
        double x = pivot[0] * sx, y = pivot[1] * sy, z = pivot[2] * sz;
        double c = Math.cos(xr), s = Math.sin(xr);                    // Rx
        double y1 = y * c - z * s, z1 = y * s + z * c; y = y1; z = z1;
        c = Math.cos(yr); s = Math.sin(yr);                           // Ry
        double x2 = x * c + z * s, z2 = -x * s + z * c; x = x2; z = z2;
        c = Math.cos(zr); s = Math.sin(zr);                           // Rz
        double x3 = x * c - y * s, y3 = x * s + y * c; x = x3; y = y3;
        return new double[]{pivot[0] + d[0] - x, pivot[1] + d[1] - y, pivot[2] + d[2] - z};
    }

    /**
     * Extra pose while a Mythling is being ridden. {@code t} = progress through a timed phase (0..1), {@code climb} = vertical speed in
     * blocks/tick, {@code speed} = 0..1 horizontal speed. Takeoff crouches then springs up with wings flung wide, flight leans into
     * climbs and dives with legs tucked, glide holds the wings out, landing flares (nose up, wings back) and settles.
     */
    public static AnimPose ride(RidePhase phase, boolean sprint, double t, double climb, double speed, double age) {
        AnimPose p = new AnimPose();
        t = Math.max(0, Math.min(1, t));
        switch (phase) {
            case GROUND -> {
                double sp = Math.max(0, Math.min(1, speed));
                // trot: body rocks, bobs and sways with the stride
                p.dy = -0.5 * Math.abs(Math.sin(age * 0.6)) * sp; p.roll = Math.sin(age * 0.3) * 0.035 * sp; p.pitch = 0.03 * Math.sin(age * 0.6) * sp; p.tail = 0.12 * sp;
                if (sprint) {   // gallop: leans into the run, bounds off the ground, stretches and squashes, tail streams behind
                    p.pitch = 0.20 + 0.07 * Math.sin(age * 0.9) * sp; p.tail = 0.40;
                    p.dy = -1.0 * Math.abs(Math.sin(age * 0.9)) * sp - 0.3 * sp; p.sy = 0.035 * Math.sin(age * 1.8) * sp; p.roll = Math.sin(age * 0.45) * 0.05 * sp;
                }
            }
            case TAKEOFF -> {
                double crouch = t < 0.35 ? Math.sin(t / 0.35 * Math.PI / 2) : Math.cos((t - 0.35) / 0.65 * Math.PI / 2);   // down, then back up
                p.dy = 2.5 * (t < 0.35 ? crouch : 0) - 2.0 * (t >= 0.35 ? (1 - crouch) : 0);                           // sink, then lift off
                p.pitch = t < 0.35 ? 0.2 * crouch : -0.3 * (1 - crouch);
                p.flare = 0.3 + 0.7 * t; p.tuck = 0.2 * t; p.sy = t < 0.35 ? -0.06 * crouch : 0.05 * (1 - crouch);
            }
            case FLIGHT -> {
                double c = Math.max(-1, Math.min(1, climb / 0.4));
                p.pitch = -0.45 * c; p.roll = Math.sin(age * 0.07) * 0.05; p.flare = 0.35 + 0.12 * Math.sin(age * 0.5);
                p.tuck = 0.7; p.tail = Math.sin(age * 0.12) * 0.15; p.dy = -Math.sin(age * 0.18) * 0.6;
            }
            case GLIDE -> { p.pitch = 0.12 + 0.2 * Math.max(0, -climb / 0.1); p.flare = 0.95; p.tuck = 0.55; p.roll = Math.sin(age * 0.05) * 0.08; }
            case LANDING -> { p.pitch = -0.4 * (1 - t); p.flare = 0.9 * (1 - t) + 0.1; p.tuck = -0.25 * (1 - t); p.dy = 1.5 * Math.sin(t * Math.PI); p.sy = -0.04 * Math.sin(t * Math.PI); }
        }
        return p;
    }
}
