package dev.mythlings.core;

/** Compass wording for "about N blocks north-east of here" (pure Java, CharactersTest). */
public final class Compass {
    private static final String[] DIRS = {"east", "south-east", "south", "south-west", "west", "north-west", "north", "north-east"};
    /** Minecraft: +x east, +z south. */
    public static String dir(double dx, double dz) {
        int i = (int) Math.round(Math.atan2(dz, dx) / (Math.PI / 4));
        return DIRS[((i % 8) + 8) % 8];
    }
    public static String far(double dist) { return dist < 60 ? "very close, only about " + Math.round(dist) + " blocks" : "about " + (Math.round(dist / 10) * 10) + " blocks"; }
    private Compass() {}
}
