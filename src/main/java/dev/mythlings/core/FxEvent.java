package dev.mythlings.core;

/**
 * A compact, network-friendly description of one attack visual. The server sends one of these per phase of an attack; each client
 * expands it into particles with {@link FxPlanner}. Pure data (no Minecraft types).
 * phase: CHARGE (wind-up, lasts chargeTicks), RELEASE (the attack lands), ACCENT (small bonus burst, e.g. a super-effective hit).
 */
public record FxEvent(int phase, int style, int kind, int type, int flags, String species, float scale, float power,
                      float range, float radius, int chargeTicks, int seed,
                      double ox, double oy, double oz, double tx, double ty, double tz) {
    public static final int CHARGE = 0, RELEASE = 1, ACCENT = 2;
    /** Non-attack phases (see FxCosmetics). */
    public static final int EVOLVE = 3, CAPTURE_START = 4, CAPTURE_CLICK = 5, CAPTURE_WIN = 6, CAPTURE_FAIL = 7, LEVELUP = 8, FORM_MEGA = 9, FORM_MAX = 10, FORM_END = 11, REVIVE = 12, HEART = 13, POOF = 14;
    public static final int SHINY = 1, MEGA = 2, MAX = 4, LEGENDARY = 8, CRIT = 16, MISS = 32, SUPER = 64;

    public boolean has(int flag) { return (flags & flag) != 0; }

    /** Compact text form used on the wire (species ids never contain '|'). */
    public String encode() {
        return phase + "|" + style + "|" + kind + "|" + type + "|" + flags + "|" + (species == null ? "" : species) + "|" + scale + "|" + power + "|" + range + "|" + radius
                + "|" + chargeTicks + "|" + seed + "|" + ox + "|" + oy + "|" + oz + "|" + tx + "|" + ty + "|" + tz;
    }
    /** Inverse of {@link #encode()}; returns null for malformed input (a bad packet must never crash the client). */
    public static FxEvent decode(String s) {
        try {
            String[] p = s.split("\\|", -1);
            if (p.length != 18) return null;
            return new FxEvent(Integer.parseInt(p[0]), Integer.parseInt(p[1]), Integer.parseInt(p[2]), Integer.parseInt(p[3]), Integer.parseInt(p[4]), p[5],
                    Float.parseFloat(p[6]), Float.parseFloat(p[7]), Float.parseFloat(p[8]), Float.parseFloat(p[9]), Integer.parseInt(p[10]), Integer.parseInt(p[11]),
                    Double.parseDouble(p[12]), Double.parseDouble(p[13]), Double.parseDouble(p[14]), Double.parseDouble(p[15]), Double.parseDouble(p[16]), Double.parseDouble(p[17]));
        } catch (RuntimeException ex) { return null; }
    }
}
