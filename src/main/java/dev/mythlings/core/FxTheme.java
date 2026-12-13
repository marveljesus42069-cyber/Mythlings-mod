package dev.mythlings.core;

import java.util.*;

/** Colours and particle "vocabulary" for each element, with per-legendary overrides so a legendary's attacks wear its own palette. */
public final class FxTheme {
    public final int primary, secondary, glow;
    public final String[] motifs;
    public final MythType type;

    private FxTheme(MythType type, int p, int s, int g, String... motifs) { this.type = type; primary = p; secondary = s; glow = g; this.motifs = motifs; }

    private static final Map<MythType, FxTheme> BY_TYPE = new EnumMap<>(MythType.class);
    private static final Map<String, int[]> SPECIES = new HashMap<>();
    static {
        BY_TYPE.put(MythType.NORMAL,  new FxTheme(MythType.NORMAL,  0xE8E0D0, 0xB9A98A, 0xFFFFFF, "glow", "spark", "wisp"));
        BY_TYPE.put(MythType.FLAME,   new FxTheme(MythType.FLAME,   0xFF7A1F, 0xFF3B1F, 0xFFE08A, "ember", "glow", "wisp"));
        BY_TYPE.put(MythType.TIDE,    new FxTheme(MythType.TIDE,    0x3FA7FF, 0x7FE8FF, 0xE6FBFF, "drop", "bubble", "glow"));
        BY_TYPE.put(MythType.GROVE,   new FxTheme(MythType.GROVE,   0x5FD35A, 0xB8F27A, 0xF4FFD0, "leaf", "glow", "spark"));
        BY_TYPE.put(MythType.SPARK,   new FxTheme(MythType.SPARK,   0xFFE94A, 0x7FD8FF, 0xFFFFFF, "arc", "spark", "glow"));
        BY_TYPE.put(MythType.FROST,   new FxTheme(MythType.FROST,   0x9FE3FF, 0xD6F4FF, 0xFFFFFF, "flake", "shard", "glow"));
        BY_TYPE.put(MythType.GALE,    new FxTheme(MythType.GALE,    0xCFEEE8, 0x8FD9C8, 0xFFFFFF, "streak", "wisp", "glow"));
        BY_TYPE.put(MythType.STONE,   new FxTheme(MythType.STONE,   0xA39A8A, 0x6F665A, 0xFFE9A0, "chunk", "wisp", "spark"));
        BY_TYPE.put(MythType.VENOM,   new FxTheme(MythType.VENOM,   0x9BE03A, 0xB34CFF, 0xEAFFC2, "bubble", "wisp", "drop"));
        BY_TYPE.put(MythType.SHADE,   new FxTheme(MythType.SHADE,   0x7A4FD0, 0xFF5FA8, 0xE0D4FF, "wisp", "glow", "star"));
        BY_TYPE.put(MythType.RADIANT, new FxTheme(MythType.RADIANT, 0xFFD24A, 0xFFF0A0, 0xFFFFFF, "star", "rune", "glow"));
        BY_TYPE.put(MythType.GEAR,    new FxTheme(MythType.GEAR,    0xC8A455, 0x8A9099, 0xFFE9B0, "cog", "spark", "plate"));
        // legendary palettes (primary, secondary, glow): same colours as their summoning particles
        SPECIES.put("auralith",   new int[]{0xFFD24A, 0xA855F7, 0xFFF6C2});
        SPECIES.put("solarith",   new int[]{0xFF4A2E, 0xFFB347, 0xFFE3C9});   // Auralith's red evolution
        SPECIES.put("lunarith",   new int[]{0x3F7BFF, 0x7FE3FF, 0xDFF4FF});   // Auralith's blue evolution
        SPECIES.put("hush",       new int[]{0x6D4FB3, 0xFF5FA8, 0xE0D4FF});
        SPECIES.put("tumbledown", new int[]{0x8A8478, 0x6FAE4A, 0xFFE9A0});
        SPECIES.put("ostinato",   new int[]{0xD9B24A, 0x7FD8FF, 0xE6FBFF});
        SPECIES.put("oomphalo",   new int[]{0x3D8FC6, 0xE8C9A0, 0x9FF3FF});
        SPECIES.put("nivalune",   new int[]{0x9FE3FF, 0xD28BFF, 0x6FFFD0});
        SPECIES.put("kilnagog",   new int[]{0xFF6A1F, 0x8A4A3A, 0xFFE08A});
        SPECIES.put("eldervine",  new int[]{0x4FAA3F, 0xFF7FB0, 0xC8FF9A});
        SPECIES.put("horologon",  new int[]{0xD9A441, 0x4A6A9F, 0x7FE8FF});
        SPECIES.put("scorvane",   new int[]{0x7DFF5A, 0xB34CFF, 0xEAFFC2});
        // planned species for the next steps (palettes ready so their attacks look right the moment they exist)
        SPECIES.put("ancient_cosmic_dragon", new int[]{0x7B5CFF, 0xFF4FD8, 0xCFF3FF});
        SPECIES.put("cosmic_dragon",         new int[]{0x4F8BFF, 0xB06BFF, 0xFFFFFF});
        SPECIES.put("drakon",                new int[]{0xFF3A2A, 0xFF9A1A, 0x17141A});
        SPECIES.put("nerox",                 new int[]{0x4FF0FF, 0xEEF3F6, 0x0E1620});
        SPECIES.put("vorthrax",              new int[]{0xC070FF, 0xFFF0A0, 0x2A2430});
        SPECIES.put("amaterasu",             new int[]{0xF2B94A, 0x8F4BFF, 0xF4F0FF});
        SPECIES.put("cheroxa",               new int[]{0x7DFF2A, 0xB03A8A, 0x2A3318});
        SPECIES.put("eclydrax",              new int[]{0x19E6FF, 0xA64BFF, 0x0C0B13});
        SPECIES.put("ruinmaw",               new int[]{0xFF4A1A, 0xFFB347, 0x2A1C1C});
        SPECIES.put("cragtyrant",            new int[]{0xFFB23A, 0x8A8E94, 0x4C5056});
        SPECIES.put("hollowstar",            new int[]{0x59F0FF, 0xFFD36A, 0x0B1030});
        SPECIES.put("biscuit",               new int[]{0xF2B84B, 0xFFE9B0, 0x4A2E14});
        SPECIES.put("mittens",               new int[]{0xFFD34D, 0xB77CFF, 0x14101F});
        SPECIES.put("blackhole",             new int[]{0xFFB347, 0xC23BFF, 0x07040F});
        SPECIES.put("alien_dragon",          new int[]{0x3CFFB0, 0xFF3CC8, 0xE8FFD8});
        SPECIES.put("mace_colossus",         new int[]{0x9AA3AD, 0xC9822B, 0xFFF1C9});
    }

    public static FxTheme of(MythType t, String species) {
        FxTheme base = BY_TYPE.get(t);
        int[] c = species == null ? null : SPECIES.get(species);
        return c == null ? base : new FxTheme(t, c[0], c[1], c[2], base.motifs);
    }
    public static boolean hasSpeciesPalette(String species) { return SPECIES.containsKey(species); }

    /** Rotates a colour's hue (degrees); used so shiny Mythlings throw differently coloured attacks. */
    public static int hueShift(int rgb, double deg) {
        double r = ((rgb >> 16) & 255) / 255.0, g = ((rgb >> 8) & 255) / 255.0, b = (rgb & 255) / 255.0;
        double max = Math.max(r, Math.max(g, b)), min = Math.min(r, Math.min(g, b)), d = max - min, h;
        if (d == 0) h = 0; else if (max == r) h = ((g - b) / d) % 6; else if (max == g) h = (b - r) / d + 2; else h = (r - g) / d + 4;
        h = ((h * 60 + deg) % 360 + 360) % 360;
        double s = max == 0 ? 0 : d / max, v = max, c = v * s, x = c * (1 - Math.abs((h / 60) % 2 - 1)), m = v - c, rr, gg, bb;
        if (h < 60) { rr = c; gg = x; bb = 0; } else if (h < 120) { rr = x; gg = c; bb = 0; } else if (h < 180) { rr = 0; gg = c; bb = x; }
        else if (h < 240) { rr = 0; gg = x; bb = c; } else if (h < 300) { rr = x; gg = 0; bb = c; } else { rr = c; gg = 0; bb = x; }
        return ((int) Math.round((rr + m) * 255) << 16) | ((int) Math.round((gg + m) * 255) << 8) | (int) Math.round((bb + m) * 255);
    }
    public static int mix(int a, int b, double t) {
        t = Math.max(0, Math.min(1, t));
        int r = (int) Math.round(((a >> 16) & 255) * (1 - t) + ((b >> 16) & 255) * t), g = (int) Math.round(((a >> 8) & 255) * (1 - t) + ((b >> 8) & 255) * t),
            bl = (int) Math.round((a & 255) * (1 - t) + (b & 255) * t);
        return (r << 16) | (g << 8) | bl;
    }
}
