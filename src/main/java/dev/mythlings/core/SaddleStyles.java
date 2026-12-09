package dev.mythlings.core;

/** Mount saddle cosmetics: a trail that follows a ridden Mythling. Chosen at the Mount Stable; stored as an entity tag "saddle_<id>". */
public final class SaddleStyles {
    private SaddleStyles() {}
    public static final String[] IDS = {"none", "ember", "tide", "shade", "dawn", "spark", "frost"};
    public static final String PREFIX = "saddle_";
    public static String next(String current) {
        for (int i = 0; i < IDS.length; i++) if (IDS[i].equals(current)) return IDS[(i + 1) % IDS.length];
        return IDS[1];
    }
    public static String label(String id) { return id.substring(0, 1).toUpperCase() + id.substring(1); }
}
