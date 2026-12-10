package dev.mythlings.core;

/**
 * Trust between a player and one Mythling (0..1000 points, five bond levels). Pure Java, unit tested by BondTest.
 * Bond grows slowly just by keeping the Mythling close (this alone can only reach Trusted), and faster with Bond Treats
 * (one per cooldown, so treats cannot be spammed). Devoted and Soulbound can only be reached with treats, so they take real
 * effort. Higher bond levels unlock riding abilities (see riding, later).
 */
public final class Bond {
    public static final int MAX = 1000, TREAT_COOLDOWN = 2400;
    private static final int[] THRESHOLDS = {0, 100, 300, 600, 1000};
    private static final String[] NAMES = {"Wary", "Familiar", "Trusted", "Devoted", "Soulbound"};
    /** Passive growth stops at this many points: the rest needs treats. */
    public static final int PASSIVE_CAP = 300;

    private int points, treatCooldown;

    public int points() { return points; }
    public int treatCooldown() { return treatCooldown; }
    public int level() { int l = 0; for (int i = 0; i < THRESHOLDS.length; i++) if (points >= THRESHOLDS[i]) l = i; return l; }
    public String levelName() { return NAMES[level()]; }
    /** Points still needed for the next level, 0 at the top. */
    public int toNext() { int l = level(); return l + 1 < THRESHOLDS.length ? THRESHOLDS[l + 1] - points : 0; }

    public void add(int n) { points = Math.max(0, Math.min(MAX, points + n)); }
    /** Slow growth for staying close to the owner. Never passes PASSIVE_CAP. */
    public void addPassive() { if (points < PASSIVE_CAP) points++; }
    /** Gives a treat. False (nothing changes) while the Mythling is still full from the last one or is already Soulbound. */
    public boolean feed(int gain) {
        if (treatCooldown > 0 || points >= MAX) return false;
        add(gain); treatCooldown = TREAT_COOLDOWN; return true;
    }
    /** Better treats: gain plus a shorter wait before the next one. */
    public boolean feed(int gain, int cooldown) {
        if (treatCooldown > 0 || points >= MAX) return false;
        add(gain); treatCooldown = Math.max(1, Math.min(TREAT_COOLDOWN, cooldown)); return true;
    }
    public void tick() { if (treatCooldown > 0) treatCooldown--; }

    public String save() { return points + "," + treatCooldown; }
    public void load(String s) {
        points = 0; treatCooldown = 0;
        if (s == null || s.isEmpty()) return;
        String[] p = s.split(",");
        try {
            points = Math.max(0, Math.min(MAX, Integer.parseInt(p[0].trim())));
            if (p.length > 1) treatCooldown = Math.max(0, Math.min(TREAT_COOLDOWN, Integer.parseInt(p[1].trim())));
        } catch (NumberFormatException ignored) { points = 0; treatCooldown = 0; }
    }
}
