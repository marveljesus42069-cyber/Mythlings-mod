import dev.mythlings.core.*;
import java.nio.file.*;
import java.util.*;

/** Spawn rules + legendary sites + datapack coupling. Run from the repo root (see README). */
public class HabitatTest {
    static void check(boolean ok, String m) { if (!ok) throw new AssertionError(m); System.out.println("ok  " + m); }

    public static void main(String[] a) throws Exception {
        List<Habitat.Rule> rules = Habitat.allRules();
        int legendary = 0, total = Species.all().size();
        for (Species s : Species.all()) if (s.legendary()) legendary++;
        check(rules.size() == total - legendary, "every non-legendary species has a spawn rule (" + rules.size() + " of " + total + ")");
        check(Habitat.ruleFor(Species.byId("auralith")).isEmpty(), "legendaries have no natural spawn rule");

        // stable: same input -> same rule, twice
        for (Species s : Species.all()) check(Habitat.ruleFor(s).equals(Habitat.ruleFor(s)), "stable rule " + s.id()) ;

        // rarity ordering and tag validity
        Set<String> known = new HashSet<>(Habitat.allTags());
        Map<Rarity, Integer> weights = new EnumMap<>(Rarity.class);
        int vanillaAccess = 0, customOnly = 0; Map<Habitat.Band, Integer> bands = new EnumMap<>(Habitat.Band.class); Map<Habitat.Time, Integer> times = new EnumMap<>(Habitat.Time.class);
        for (Habitat.Rule r : rules) {
            for (String t : r.tags()) if (!known.contains(t)) throw new AssertionError("unknown tag " + t + " on " + r.species().id());
            weights.merge(r.species().rarity(), r.weight(), Integer::sum);
            if (r.customOnly()) customOnly++; else vanillaAccess++;
            bands.merge(r.band(), 1, Integer::sum); times.merge(r.time(), 1, Integer::sum);
            if (r.species().rarity() == Rarity.EPIC && !r.customOnly()) throw new AssertionError("epic in vanilla biomes: " + r.species().id());
            if (r.weight() < 1 || r.minGroup() < 1 || r.maxGroup() < r.minGroup()) throw new AssertionError("bad weight/group " + r.species().id());
        }
        check(Habitat.baseWeight(Rarity.COMMON) > Habitat.baseWeight(Rarity.UNCOMMON) && Habitat.baseWeight(Rarity.UNCOMMON) > Habitat.baseWeight(Rarity.RARE)
              && Habitat.baseWeight(Rarity.RARE) > Habitat.baseWeight(Rarity.EPIC) && Habitat.baseWeight(Rarity.EPIC) > 0, "rarer species spawn less often");
        check(vanillaAccess > 0 && customOnly > vanillaAccess, "most species live only in Mythlings biomes (" + vanillaAccess + " also in vanilla, " + customOnly + " custom only)");
        check(bands.getOrDefault(Habitat.Band.WATER, 0) > 20 && bands.getOrDefault(Habitat.Band.CAVE, 0) > 20 && bands.getOrDefault(Habitat.Band.SURFACE, 0) > 200, "bands in use: " + bands);
        check(times.getOrDefault(Habitat.Time.NIGHT, 0) > 20 && times.getOrDefault(Habitat.Time.DAY, 0) > 20, "times in use: " + times);

        // every type has common species available (a biome never spawns nothing)
        for (MythType t : MythType.values()) {
            long n = rules.stream().filter(r -> r.species().type() == t && r.tags().contains(Habitat.tagFor(t)) && r.species().rarity() == Rarity.COMMON).count();
            check(n > 0, t + ": has common species in its own habitat (" + n + ")");
        }

        // placement predicate
        Habitat.Rule surface = rules.stream().filter(r -> r.band() == Habitat.Band.SURFACE && r.time() == Habitat.Time.ANY).findFirst().orElseThrow();
        check(Habitat.fits(surface, 6000, true, false, 70, 63) && !Habitat.fits(surface, 6000, false, false, 20, 63) && !Habitat.fits(surface, 6000, true, true, 63, 63), "surface rule: sky yes, cave no, water no");
        Habitat.Rule night = rules.stream().filter(r -> r.time() == Habitat.Time.NIGHT && r.band() == Habitat.Band.SURFACE).findFirst().orElseThrow();
        check(Habitat.fits(night, 18000, true, false, 70, 63) && !Habitat.fits(night, 6000, true, false, 70, 63), "night species only at night");
        Habitat.Rule cave = rules.stream().filter(r -> r.band() == Habitat.Band.CAVE && r.time() == Habitat.Time.ANY).findFirst().orElseThrow();
        check(Habitat.fits(cave, 6000, false, false, 20, 63) && !Habitat.fits(cave, 6000, true, false, 70, 63) && !Habitat.fits(cave, 6000, false, false, 60, 63), "cave species need dark depth");
        Habitat.Rule wat = rules.stream().filter(r -> r.band() == Habitat.Band.WATER && r.time() == Habitat.Time.ANY).findFirst().orElseThrow();
        check(Habitat.fits(wat, 6000, true, true, 60, 63) && !Habitat.fits(wat, 6000, true, false, 70, 63), "water species need water");
        check(Habitat.fits(surface, 24000 + 6000, true, false, 70, 63), "day time wraps around 24000");

        // legendary sites
        check(LegendarySites.all().size() == 10, "10 legendary sites");
        Set<String> structures = new HashSet<>(), altars = new HashSet<>();
        for (LegendarySites.Site s : LegendarySites.all()) {
            Species sp = Species.byId(s.species());
            check(sp != null && sp.legendary(), s.species() + " is a legendary species");
            check(structures.add(s.structure()) && altars.add(s.altar()), s.species() + ": own structure and altar block");
            check(s.useRadius() >= 8, s.species() + ": orb use radius is sensible");
        }
        for (Species s : Species.all()) if (s.legendary() && !s.mythic() && !s.id().equals("blackhole") && !s.id().equals("mittens") && !s.id().equals("biscuit") && Evolution.previous(s.id()).isEmpty()) check(LegendarySites.forSpecies(s.id()).isPresent(), s.id() + " has a shrine");

        // datapack coupling (skipped if the datapack folder is absent, e.g. tests run on a stripped checkout)
        Path dp = Paths.get("datapack/mythlings_worldgen/data/mythlings/tags/worldgen/biome/habitat");
        if (Files.isDirectory(dp)) {
            for (String t : Habitat.allTags()) {
                String f = t.substring("habitat/".length()) + ".json";
                check(Files.exists(dp.resolve(f)), "datapack has tag " + t);
                check(Files.exists(Paths.get("src/main/resources/data/mythlings/tags/worldgen/biome/habitat/" + f)), "mod has tag " + t);
            }
        }
        System.out.println("\nHabitatTest passed.");
    }
}
