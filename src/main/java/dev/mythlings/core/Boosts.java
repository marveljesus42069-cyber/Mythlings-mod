package dev.mythlings.core;

/**
 * Temporary battle boosts on one Mythling. Pure Java (no Minecraft types), unit tested by BoostsTest.
 * Boosts last {@link #DURATION} ticks (2 minutes). They never stack: a kind that still has more than half its time left
 * refuses a new dose, and a fresh dose only ever resets the timer to the full duration.
 */
public final class Boosts {
    public enum Kind { ATTACK, DEFENSE, SPEED, RESISTANCE, CRITICAL }
    public static final int DURATION = 2400;
    public static final double ATTACK_MULT = 1.30, DEFENSE_MULT = 1.30, TAKEN_MULT = 0.75, SPEED_CD_EXTRA = 0.5;
    public static final float BOOSTED_CRIT = 0.25f;

    private final int[] left = new int[Kind.values().length];

    public int remaining(Kind k) { return left[k.ordinal()]; }
    public boolean active(Kind k) { return left[k.ordinal()] > 0; }
    public boolean any() { for (int v : left) if (v > 0) return true; return false; }

    /** Tries to apply a dose. Returns false (nothing changes) when the boost still has more than half its time left. */
    public boolean apply(Kind k) {
        if (left[k.ordinal()] > DURATION / 2) return false;
        left[k.ordinal()] = DURATION;
        return true;
    }
    public void tick() { for (int i = 0; i < left.length; i++) if (left[i] > 0) left[i]--; }
    public void clear() { java.util.Arrays.fill(left, 0); }

    public double attackMult() { return active(Kind.ATTACK) ? ATTACK_MULT : 1.0; }
    public double defenseMult() { return active(Kind.DEFENSE) ? DEFENSE_MULT : 1.0; }
    public double takenMult() { return active(Kind.RESISTANCE) ? TAKEN_MULT : 1.0; }
    public float critChance(float base) { return active(Kind.CRITICAL) ? Math.max(base, BOOSTED_CRIT) : base; }

    public String save() { StringBuilder b = new StringBuilder(); for (int i = 0; i < left.length; i++) b.append(i == 0 ? "" : ",").append(left[i]); return b.toString(); }
    public void load(String s) {
        clear();
        if (s == null || s.isEmpty()) return;
        String[] p = s.split(",");
        for (int i = 0; i < left.length && i < p.length; i++) {
            try { left[i] = Math.max(0, Math.min(DURATION, Integer.parseInt(p[i].trim()))); } catch (NumberFormatException ignored) {}
        }
    }
}
