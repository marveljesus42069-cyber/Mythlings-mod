package dev.mythlings.core;

/**
 * How a custom attack particle moves. Every motion is a closed-form function of age, so there is no per-tick state to synchronise.
 * Parameters (origin = spec.x/y/z, v = spec.vx/vy/vz):
 * <ul>
 * <li>DRIFT:  origin + v * (sum of drag^i); p1 = drag per tick (1 = none), p2 = gravity (blocks/tick^2, + falls), p3 = jitter amplitude.</li>
 * <li>LINE:   origin -> origin + v over the particle's life; p1 = easing (+ eases out, - eases in), p2 = arc height (parabola).</li>
 * <li>ORBIT:  circles the vertical axis through origin; p1 = start radius, p2 = start angle, p3 = angular speed (rad/tick), vx = radial speed, vy = rise per tick.</li>
 * <li>RADIAL: moves outward along angle p1 on the ground plane; vx = initial speed, p2 = drag per tick, vy = rise per tick, p3 = gravity.</li>
 * <li>INWARD: converges on the origin; p1 = start angle, p2 = start radius, p3 = total swirl (radians), vy = total height change over life.</li>
 * <li>HELIX:  travels origin -> origin + v while circling that line; p1 = radius, p2 = phase, p3 = turns over the journey.</li>
 * </ul>
 */
public enum FxMotion {
    DRIFT, LINE, ORBIT, RADIAL, INWARD, HELIX;

    private static double sumPow(double drag, int age) {
        if (age <= 0) return 0;
        if (Math.abs(1 - drag) < 1e-6) return age;
        return (1 - Math.pow(drag, age)) / (1 - drag);
    }

    /** Position of {@code s} at {@code age} ticks (0..life), written into out[0..2]. */
    public static void pos(FxSpec s, int age, double[] out) {
        double u = Math.min(1.0, age / (double) Math.max(1, s.life));
        switch (s.motion) {
            case DRIFT -> {
                double f = sumPow(s.p1, age);
                out[0] = s.x + s.vx * f; out[1] = s.y + s.vy * f - 0.5 * s.p2 * age * age; out[2] = s.z + s.vz * f;
                if (s.p3 > 0) {
                    out[0] += s.p3 * Math.sin(age * 2.9 + s.vx * 31 + s.z); out[1] += s.p3 * Math.sin(age * 3.7 + s.vy * 17 + s.x);
                    out[2] += s.p3 * Math.sin(age * 3.3 + s.vz * 23 + s.y);
                }
            }
            case LINE -> {
                double e = u;
                if (s.p1 > 0) e = 1 - Math.pow(1 - u, 1 + s.p1 * 2); else if (s.p1 < 0) e = Math.pow(u, 1 - s.p1 * 2);
                out[0] = s.x + s.vx * e; out[1] = s.y + s.vy * e + 4 * s.p2 * u * (1 - u); out[2] = s.z + s.vz * e;
            }
            case ORBIT -> {
                double r = s.p1 + s.vx * age, a = s.p2 + s.p3 * age;
                out[0] = s.x + Math.cos(a) * r; out[1] = s.y + s.vy * age; out[2] = s.z + Math.sin(a) * r;
            }
            case RADIAL -> {
                double d = s.vx * sumPow(s.p2 == 0 ? 1 : s.p2, age);
                out[0] = s.x + Math.cos(s.p1) * d; out[1] = s.y + s.vy * age - 0.5 * s.p3 * age * age; out[2] = s.z + Math.sin(s.p1) * d;
            }
            case INWARD -> {
                double r = s.p2 * Math.pow(1 - u, 1.6), a = s.p1 + s.p3 * u;
                out[0] = s.x + Math.cos(a) * r; out[1] = s.y + s.vy * u; out[2] = s.z + Math.sin(a) * r;
            }
            case HELIX -> {
                double len = Math.sqrt(s.vx * s.vx + s.vy * s.vy + s.vz * s.vz);
                double dx = len > 1e-9 ? s.vx / len : 1, dy = len > 1e-9 ? s.vy / len : 0, dz = len > 1e-9 ? s.vz / len : 0;
                // perpendicular basis
                double ux, uy, uz;
                if (Math.abs(dy) < 0.9) { ux = -dz; uy = 0; uz = dx; } else { ux = 1; uy = 0; uz = 0; }
                double ul = Math.sqrt(ux * ux + uy * uy + uz * uz); ux /= ul; uy /= ul; uz /= ul;
                double wx = dy * uz - dz * uy, wy = dz * ux - dx * uz, wz = dx * uy - dy * ux;
                double a = s.p2 + s.p3 * u * Math.PI * 2, c = Math.cos(a) * s.p1, n = Math.sin(a) * s.p1;
                out[0] = s.x + s.vx * u + ux * c + wx * n; out[1] = s.y + s.vy * u + uy * c + wy * n; out[2] = s.z + s.vz * u + uz * c + wz * n;
            }
        }
    }
}
