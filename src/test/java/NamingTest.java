import dev.mythlings.core.*;
public class NamingTest {
    static int fails = 0;
    static void check(boolean ok, String m) { if (!ok) { fails++; System.out.println("FAIL " + m); } }
    public static void main(String[] a) {
        check(HealthBar.bar(100, 100).equals("\u2588".repeat(10)), "full");
        check(HealthBar.filled(1, 100) == 1, "tiny health still shows one cell");
        check(HealthBar.filled(0, 100) == 0 && HealthBar.filled(5, 0) == 0, "dead/invalid empty");
        check(HealthBar.rgb(100, 100) == 0x6CE06A && HealthBar.rgb(40, 100) == 0xFFC247 && HealthBar.rgb(10, 100) == 0xFF5252, "colours");
        for (int i = 0; i < 10; i++) check(HealthBar.bar(i * 10, 100).length() == HealthBar.CELLS, "length");
        java.util.Set<String> seen = new java.util.HashSet<>();
        for (long s = 0; s < 2000; s++) {
            String c = DragonNames.pick("cosmic_dragon", s), x = DragonNames.pick("alien_dragon", s);
            check(c != null && x != null, "named"); seen.add(c); seen.add(x);
        }
        check(seen.size() == 32, "all 32 names reachable: " + seen.size());
        check(DragonNames.pick("clodhop", 1) == null, "ordinary species unnamed");
        check(DragonNames.full("alien_dragon", "Alien Dragon", 3).endsWith(" the Alien Dragon"), "full format");
        // multi-titan planner on synthetic terrain: a wavy world with many high ranges
        dev.mythlings.core.TitanPlanner.Terrain ter = new dev.mythlings.core.TitanPlanner.Terrain() {
            public int surface(int x, int z) { return 90 + (int) (150 * Math.pow(Math.max(0, Math.sin(x / 7000.0) * Math.sin(z / 7000.0)), 0.5)); }
            public boolean isRange(int x, int y, int z) { return y >= 185; }
        };
        for (long seed = 1; seed <= 12; seed++) {
            int n = dev.mythlings.core.TitanPlanner.titanCount(seed);
            check(n >= 3 && n <= 5, "count in 3..5");
            var sites = dev.mythlings.core.TitanPlanner.findAll(seed, ter, () -> false);
            check(sites.size() >= 3 && sites.size() <= 5, "seed " + seed + " sites=" + sites.size());
            for (int i = 0; i < sites.size(); i++) {
                check(sites.get(i).distanceFromOrigin() <= dev.mythlings.core.TitanPlanner.MAX_RADIUS, "inside 100k");
                for (int j = 0; j < i; j++) check(Math.hypot(sites.get(i).x() - sites.get(j).x(), sites.get(i).z() - sites.get(j).z()) >= TitanPlanner.MIN_TITAN_GAP, "gap");
            }
            check(dev.mythlings.core.TitanPlanner.findAll(seed, ter, () -> false).equals(sites), "deterministic");
        }
        int nether = 0, end = 0, over = 0;
        for (var sp : dev.mythlings.core.Species.all()) {
            var r = dev.mythlings.core.Habitat.realmOf(sp);
            if (sp.legendary() || sp.rarity() == dev.mythlings.core.Rarity.EPIC) check(r == dev.mythlings.core.Habitat.Realm.OVERWORLD, "no epic/legendary realm species");
            if (r == dev.mythlings.core.Habitat.Realm.NETHER) nether++; else if (r == dev.mythlings.core.Habitat.Realm.END) end++; else over++;
            if (r != dev.mythlings.core.Habitat.Realm.OVERWORLD) {
                var rule = dev.mythlings.core.Habitat.ruleFor(sp).get();
                check(!rule.customOnly() && rule.tags().size() == 1 && rule.band() == dev.mythlings.core.Habitat.Band.REALM, "realm rule " + sp.id());
                check(dev.mythlings.core.Habitat.fits(rule, 18000, false, false, 40, 63), "realm fits without sky");
            }
        }
        System.out.println("realms: overworld=" + over + " nether=" + nether + " end=" + end);
        check(nether >= 40 && end >= 25, "enough nether/end species");
        System.out.println(fails == 0 ? "NamingTest passed." : fails + " failures");
        if (fails > 0) System.exit(1);
    }
}
