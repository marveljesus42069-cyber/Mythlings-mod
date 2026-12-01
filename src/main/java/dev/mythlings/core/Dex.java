package dev.mythlings.core;

import java.util.*;

/**
 * Journal ("Pokedex") data: which species are seen (unseen ones show as silhouettes), which shinies are caught, habitat hints and the
 * progress percentage per type. Shiny catches are stored as player tags "mythlings_shiny/<id>". Pure Java (DexTest).
 */
public final class Dex {
    private Dex() {}
    public static final String SHINY_PREFIX = "mythlings_shiny/";
    public static String shinyTag(String id) { return SHINY_PREFIX + id; }

    public static Set<String> shiniesFrom(Collection<String> tags) {
        Set<String> out = new TreeSet<>();
        for (String t : tags) if (t.startsWith(SHINY_PREFIX) && Species.byId(t.substring(SHINY_PREFIX.length())) != null) out.add(t.substring(SHINY_PREFIX.length()));
        return out;
    }

    public record TypeProgress(MythType type, int caught, int total, int shinies) {
        public int percent() { return total == 0 ? 0 : (int) Math.floor(100.0 * caught / total); }
    }

    public static List<TypeProgress> byType(Set<String> caught, Set<String> shinies) {
        List<TypeProgress> out = new ArrayList<>();
        for (MythType t : MythType.values()) {
            int c = 0, total = 0, sh = 0;
            for (Species s : Species.all()) {
                if (s.type() != t) continue;
                total++;
                if (caught.contains(s.id())) c++;
                if (shinies.contains(s.id())) sh++;
            }
            out.add(new TypeProgress(t, c, total, sh));
        }
        return out;
    }

    public static int overallPercent(Set<String> caught) { int n = Species.all().size(); return n == 0 ? 0 : (int) Math.floor(100.0 * caught.size() / n); }

    /** A hint is vague on purpose ("Forests, at night") and always available, even for unseen species. */
    public static String habitatHint(Species s) {
        if (s.legendary()) return "Said to answer only at an ancient shrine.";
        Habitat.Realm realm = Habitat.realmOf(s);
        if (realm == Habitat.Realm.NETHER) return "Somewhere in the Nether.";
        if (realm == Habitat.Realm.END) return "Somewhere in the End.";
        String where = switch (s.type()) {
            case FLAME -> "warm, dry lands"; case TIDE -> "rivers, coasts and seas"; case GROVE -> "forests and meadows"; case SPARK -> "open, windy plains";
            case FROST -> "snowy and icy lands"; case GALE -> "high places and open sky"; case STONE -> "mountains and badlands"; case VENOM -> "swamps and damp woods";
            case SHADE -> "dark places and deep caves"; case RADIANT -> "bright, quiet places"; case GEAR -> "old ruins and rocky hills"; case NORMAL -> "almost anywhere";
        };
        String band = switch (Habitat.bandOf(s)) { case WATER -> ", in the water"; case CAVE -> ", underground"; case SKY -> ", flying overhead"; default -> ""; };
        String time = switch (Habitat.timeOf(s)) { case DAY -> ", by day"; case NIGHT -> ", at night"; default -> ""; };
        return capitalise(where) + band + time + ".";
    }
    private static String capitalise(String s) { return s.isEmpty() ? s : Character.toUpperCase(s.charAt(0)) + s.substring(1); }

    /** What the journal shows for one species. Unseen: silhouette and "???"; caught: everything. */
    public record Entry(String id, String name, boolean caught, boolean shiny, boolean silhouette, String hint) {}

    public static Entry entry(Species s, Set<String> caught, Set<String> shinies) {
        boolean c = caught.contains(s.id());
        return new Entry(s.id(), c ? s.displayName() : "???", c, shinies.contains(s.id()), !c, habitatHint(s));
    }

    public static String bar(int percent, int cells) {
        int filled = Math.max(0, Math.min(cells, Math.round(percent * cells / 100f)));
        return "#".repeat(filled) + "-".repeat(cells - filled);
    }
}
