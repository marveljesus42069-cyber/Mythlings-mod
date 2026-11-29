import dev.mythlings.core.*;
import java.nio.file.*;
import java.util.*;
import java.util.regex.*;

/**
 * Which Mythlings can actually spawn in which biome, computed from the REAL tag files (datapack custom biomes + mod vanilla biomes) and the
 * Habitat rules. Catches: a species with nowhere to live, a biome nobody lives in, a biome swamped by far more species than the others.
 * Run from the repo root.
 */
public class SpawnCoverageTest {
    static void check(boolean ok, String m) { if (!ok) throw new AssertionError(m); System.out.println("ok  " + m); }
    static List<String> values(Path p) throws Exception {
        List<String> out = new ArrayList<>(); Matcher m = Pattern.compile("\"(#?[a-z_]+:[a-z_/]+)\"").matcher(Files.readString(p));
        while (m.find()) out.add(m.group(1)); return out;
    }
    public static void main(String[] a) throws Exception {
        Path dpTags = Paths.get("datapack/mythlings_worldgen/data/mythlings/tags/worldgen/biome/habitat");
        Path modTags = Paths.get("src/main/resources/data/mythlings/tags/worldgen/biome/habitat");
        Map<String, Set<String>> custom = new HashMap<>(), vanilla = new HashMap<>();      // habitat tag -> biomes
        for (String t : Habitat.allTags()) {
            String f = t.substring("habitat/".length()) + ".json";
            custom.put(t, new LinkedHashSet<>(values(dpTags.resolve(f)))); vanilla.put(t, new LinkedHashSet<>(values(modTags.resolve(f))));
        }
        Set<String> customBiomes = new TreeSet<>(custom.get(Habitat.CUSTOM_BIOMES_TAG));
        check(customBiomes.size() >= 17, customBiomes.size() + " custom biomes in the habitat registry");
        check(customBiomes.contains("mythlings:wyrmspine_range") && customBiomes.contains("mythlings:wyrmspine_foothills"), "Wyrmspine biomes are habitats");

        Map<String, Set<String>> perBiome = new TreeMap<>(); for (String b : customBiomes) perBiome.put(b, new TreeSet<>());
        Map<String, Integer> vanillaPer = new TreeMap<>();
        int homeless = 0, vanillaSpecies = 0, n = 0;
        for (Habitat.Rule r : Habitat.allRules()) {
            n++; boolean home = false;
            for (String tag : r.tags()) for (String b : custom.get(tag)) { perBiome.get(b).add(r.species().id()); home = true; }
            if (!r.customOnly()) { if (r.band() != Habitat.Band.REALM) vanillaSpecies++; for (String tag : r.tags()) for (String b : vanilla.get(tag)) { vanillaPer.merge(b, 1, Integer::sum); home = true; } }
            if (!home) { homeless++; System.out.println("   homeless: " + r.species().id()); }
        }
        check(homeless == 0, "every one of " + n + " naturally spawning species has at least one biome to live in");
        int min = Integer.MAX_VALUE, max = 0; String lo = "", hi = "";
        for (var e : perBiome.entrySet()) {
            int c = e.getValue().size();
            System.out.printf("    %-34s %4d species%n", e.getKey(), c);
            if (c < min) { min = c; lo = e.getKey(); } if (c > max) { max = c; hi = e.getKey(); }
        }
        check(min >= 40, "no empty biome: the quietest is " + lo + " with " + min + " species");
        check(max <= min * 4, "biomes are comparably populated (busiest " + hi + " " + max + " vs quietest " + lo + " " + min + ")");
        // different Mythlings inhabit different environments: no two biomes share nearly the same species list
        List<String> names = new ArrayList<>(perBiome.keySet()); double worst = 0; String pair = "";
        for (int i = 0; i < names.size(); i++) for (int j = i + 1; j < names.size(); j++) {
            Set<String> x = perBiome.get(names.get(i)), y = perBiome.get(names.get(j));
            Set<String> inter = new HashSet<>(x); inter.retainAll(y); Set<String> uni = new HashSet<>(x); uni.addAll(y);
            double jac = uni.isEmpty() ? 0 : (double) inter.size() / uni.size();
            if (jac > worst) { worst = jac; pair = names.get(i) + " / " + names.get(j); }
        }
        check(worst < 0.75, "no two biomes host nearly the same species (most similar: " + pair + ", overlap " + Math.round(worst * 100) + "%)");
        // the Titan's apex is dragon country: fire, storm and wind species
        Set<String> apex = perBiome.get("mythlings:wyrmspine_range");
        Set<MythType> types = new HashSet<>(); for (String id : apex) types.add(Species.byId(id).type());
        check(types.contains(MythType.FLAME) && types.contains(MythType.GALE) && types.contains(MythType.SPARK), "the Wyrmspine apex hosts Flame, Gale and Spark species (" + apex.size() + ")");
        // vanilla coexistence: only a minority of species touch vanilla biomes and no Epic does
        check(vanillaSpecies * 3 < n, "vanilla biomes stay mostly vanilla: " + vanillaSpecies + " of " + n + " species may spawn there");
        for (Habitat.Rule r : Habitat.allRules()) if (r.species().rarity() == Rarity.EPIC) check(r.customOnly(), "epic " + r.species().id() + " lives only in Mythlings biomes");
        System.out.println("\nSpawnCoverageTest passed.");
    }
}
