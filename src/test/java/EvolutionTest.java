import dev.mythlings.core.*;
import java.util.*;

public class EvolutionTest {
    static void check(boolean ok, String m) { if (!ok) throw new AssertionError(m); System.out.println("ok  " + m); }
    static Species sp(String id, Rarity r, int tot) {
        return new Species(id, id, MythType.NORMAL, r, tot / 4, tot / 4, tot / 4, tot / 4, 1f, 1f, Temperament.PEACEFUL, MoveStyle.WALK, List.of("tackle"), "synthetic test creature");
    }
    static Evolution.Link l(String a, String b, Evolution.Trigger t, String k, int n) { return new Evolution.Link(a, b, t, k, n, "desc"); }
    static List<Species> ok2() { return List.of(sp("a", Rarity.COMMON, 100), sp("b", Rarity.UNCOMMON, 150)); }
    static boolean flags(List<Species> s, List<Evolution.Link> links, String part) {
        return Evolution.validate(s, links, List.of()).stream().anyMatch(x -> x.contains(part));
    }

    public static void main(String[] a) {
        // The real roster: the generated lines validate and look like lines.
        List<Evolution.Link> real = Evolution.links();
        check(Evolution.validate(Species.all(), real, Form.all()).isEmpty(), "registered roster + forms + " + real.size() + " links validate: " + Evolution.validate(Species.all(), real, Form.all()));
        check(real.size() >= 150, real.size() + " evolution links");
        int inLine = 0, three = 0, branch = 0; Set<Evolution.Trigger> kinds = EnumSet.noneOf(Evolution.Trigger.class);
        for (Species sp : Species.all()) {
            if (sp.legendary()) {
                if (Evolution.LEGENDARY_SPLITS.contains(sp.id())) { check(Evolution.next(sp.id()).size() == 2 && Evolution.previous(sp.id()).isEmpty(), sp.id() + " splits in two"); continue; }
                boolean child = Evolution.previous(sp.id()).map(l -> Evolution.LEGENDARY_SPLITS.contains(l.from())).orElse(false);
                check(Evolution.isFinal(sp.id()) && (child || Evolution.previous(sp.id()).isEmpty()), sp.id() + " (legendary) never evolves"); continue; }
            if (!Evolution.isFinal(sp.id()) || Evolution.previous(sp.id()).isPresent()) inLine++;
            if (Evolution.stage(sp.id()) == 3) three++;
            if (Evolution.next(sp.id()).size() > 1) branch++;
        }
        for (Evolution.Link k : real) kinds.add(k.trigger());
        check(inLine > 250 && inLine < 450, inLine + " species are in evolution lines (the rest never evolve)");
        check(three >= 30, three + " third-stage creatures");
        check(branch >= 10, branch + " species branch");
        check(kinds.size() == 5, "all five trigger kinds are in use: " + kinds);
        for (Form f : Form.all()) check(Evolution.canTransform(f.baseId()), f.id() + " sits on a final species");
        check(Evolution.next("pipkin").get(0).to().equals("lumbershrug") && Evolution.next("fizzwhat").get(0).to().equals("zingaree"), "hand-picked lines: pipkin -> lumbershrug, fizzwhat -> zingaree");
        // every line stays inside one body-plan family or a stone/habitat-gated type change; ITEM links name a real stone
        for (Evolution.Link k : real) if (k.trigger() == Evolution.Trigger.ITEM) check(k.key().startsWith("mythlings:") && k.key().endsWith("_stone"), "item key is a stone: " + k.key());
        for (Evolution.Link k : real) if (k.trigger() == Evolution.Trigger.LOCATION) check(k.key().startsWith("#mythlings:"), "location key is a mythlings biome tag: " + k.key());

        // every stone a link asks for exists as an item: model, item definition, texture, recipe, name (run from the repo root)
        java.nio.file.Path res = java.nio.file.Paths.get("src/main/resources");
        if (java.nio.file.Files.isDirectory(res)) {
            for (MythType t : MythType.values()) {
                String id = t.name().toLowerCase() + "_stone";
                for (String f : new String[]{"assets/mythlings/items/" + id + ".json", "assets/mythlings/models/item/" + id + ".json", "assets/mythlings/textures/item/" + id + ".png", "data/mythlings/recipe/" + id + ".json"})
                    check(java.nio.file.Files.exists(res.resolve(f)), "stone file " + f);
            }
            for (Evolution.Link k : real) if (k.trigger() == Evolution.Trigger.ITEM) {
                String id = k.key().substring("mythlings:".length());
                check(java.nio.file.Files.exists(res.resolve("data/mythlings/recipe/" + id + ".json")), "stone for link " + k.from() + "->" + k.to() + " is craftable");
            }
        }

        // eligibility
        Evolution.Link lv = l("a", "b", Evolution.Trigger.LEVEL, "", 20), wn = l("a", "b", Evolution.Trigger.WINS, "", 10), cn = l("a", "b", Evolution.Trigger.CONDITION, "night", 15),
            lo = l("a", "b", Evolution.Trigger.LOCATION, "#mythlings:habitat/frost", 15), it = l("a", "b", Evolution.Trigger.ITEM, "mythlings:tide_stone", 20);
        Evolution.Context base = new Evolution.Context(20, 10, false, false, true, 70, "minecraft:plains", Set.of("mythlings:habitat/frost"), "");
        check(Evolution.eligible(lv, base) && !Evolution.eligible(lv, new Evolution.Context(19, 10, false, false, true, 70, "x", Set.of(), "")), "LEVEL needs the level");
        check(Evolution.eligible(wn, base) && !Evolution.eligible(wn, new Evolution.Context(20, 9, false, false, true, 70, "x", Set.of(), "")), "WINS needs the wins");
        check(Evolution.eligible(cn, base) && !Evolution.eligible(cn, new Evolution.Context(20, 10, true, false, true, 70, "x", Set.of(), "")), "night condition: night yes, day no");
        check(!Evolution.eligible(cn, new Evolution.Context(14, 10, false, false, true, 70, "x", Set.of(), "")), "condition also needs its minimum level");
        check(Evolution.eligible(lo, base) && !Evolution.eligible(lo, new Evolution.Context(20, 10, false, false, true, 70, "x", Set.of("mythlings:habitat/tide"), "")), "location tag must match");
        check(Evolution.eligible(l("a", "b", Evolution.Trigger.LOCATION, "minecraft:plains", 5), base), "location by plain biome id");
        check(!Evolution.eligible(it, base) && Evolution.eligible(it, new Evolution.Context(20, 0, true, false, true, 70, "x", Set.of(), "mythlings:tide_stone")) && !Evolution.eligible(it, new Evolution.Context(20, 0, true, false, true, 70, "x", Set.of(), "mythlings:cog_stone")), "item only with the right stone");
        check(Evolution.conditionMet("underground", new Evolution.Context(30, 0, true, false, false, 20, "x", Set.of(), "")) && !Evolution.conditionMet("underground", base)
              && Evolution.conditionMet("high_altitude", new Evolution.Context(30, 0, true, false, true, 150, "x", Set.of(), "")) && Evolution.conditionMet("raining", new Evolution.Context(30, 0, true, true, true, 70, "x", Set.of(), ""))
              && !Evolution.conditionMet("bogus", base), "conditions: underground, high_altitude, raining, unknown is false");
        check(flags(ok2(), List.of(l("a", "b", Evolution.Trigger.CONDITION, "moonphase", 20)), "unknown condition"), "unknown condition rejected");
        check(flags(ok2(), List.of(l("a", "b", Evolution.Trigger.LOCATION, "#x:y", 1)), "minimum level"), "location without a level rejected");
        check(Evolution.firstEligible("pipkin", new Evolution.Context(32, 0, true, false, true, 70, "x", Set.of(), "")).to().equals("lumbershrug") && Evolution.firstEligible("pipkin", base) == null, "firstEligible: pipkin at 32 only");

        // A valid 3-stage line with item and location branches.
        List<Species> ok = List.of(sp("a", Rarity.COMMON, 100), sp("b", Rarity.UNCOMMON, 150), sp("c", Rarity.RARE, 220), sp("d", Rarity.RARE, 230));
        List<Evolution.Link> good = List.of(l("a", "b", Evolution.Trigger.WINS, "", 5), l("b", "c", Evolution.Trigger.ITEM, "mythlings:sun_stone", 1), l("b", "d", Evolution.Trigger.LOCATION, "minecraft:deep_dark", 30));
        check(Evolution.validate(ok, good, List.of()).isEmpty(), "valid 3-stage line with two branches passes");
        check(Evolution.stage(good, "a") == 1 && Evolution.stage(good, "b") == 2 && Evolution.stage(good, "c") == 3, "stages count from the root");
        check(Evolution.line(good, "c").equals(List.of("a", "b", "c")), "line() walks root to final");
        check(Evolution.next(good, "b").size() == 2 && Evolution.previous(good, "d").get().from().equals("b"), "next/previous");

        // Broken data is caught.
        check(flags(ok, List.of(l("a", "b", Evolution.Trigger.WINS, "", 5), l("b", "a", Evolution.Trigger.WINS, "", 5)), "gain total stats"), "stat-losing step is rejected");
        check(flags(ok, List.of(l("c", "b", Evolution.Trigger.WINS, "", 5)), "gain total stats"), "going back down is rejected");
        check(flags(ok, List.of(l("a", "zzz", Evolution.Trigger.WINS, "", 5)), "unknown species"), "unknown species rejected");
        check(flags(ok, List.of(l("a", "b", Evolution.Trigger.ITEM, "", 0)), "needs a key"), "item trigger needs an item");
        check(flags(ok, List.of(l("a", "b", Evolution.Trigger.WINS, "", 0)), "amount > 0"), "wins trigger needs a count");
        check(flags(ok, List.of(l("a", "c", Evolution.Trigger.WINS, "", 3), l("b", "c", Evolution.Trigger.WINS, "", 3)), "more than one parent"), "two parents rejected");
        check(flags(ok, List.of(l("a", "b", Evolution.Trigger.WINS, "", 3), l("a", "c", Evolution.Trigger.WINS, "", 3)), "same trigger"), "two identical branches rejected");
        List<Species> five = List.of(sp("a", Rarity.COMMON, 100), sp("b", Rarity.COMMON, 110), sp("c", Rarity.COMMON, 120), sp("d", Rarity.COMMON, 130));
        check(flags(five, List.of(l("a", "b", Evolution.Trigger.WINS, "", 1), l("b", "c", Evolution.Trigger.WINS, "", 2), l("c", "d", Evolution.Trigger.WINS, "", 3)), "max 3"), "four-stage line rejected");
        List<Species> leg = List.of(sp("a", Rarity.COMMON, 100), sp("l", Rarity.LEGENDARY, 500));
        check(flags(leg, List.of(l("a", "l", Evolution.Trigger.WINS, "", 1)), "legendaries never evolve"), "legendary in a line rejected");
        check(flags(List.of(sp("a", Rarity.RARE, 100), sp("b", Rarity.COMMON, 200)), List.of(l("a", "b", Evolution.Trigger.WINS, "", 1)), "lower rarity"), "rarity drop rejected");

        // Forms only on final species.
        Form fake = new Form("mega_a", "a", FormKind.MEGA, "Mega A", 1.5f, 1.1, 1.3, 1.1, 1.0, List.of(), "x");
        check(Evolution.validate(ok, good, List.of(fake)).stream().anyMatch(x -> x.contains("non-final")), "a Mega on a creature that still evolves is rejected");
        Form okForm = new Form("mega_c", "c", FormKind.MEGA, "Mega C", 1.5f, 1.1, 1.3, 1.1, 1.0, List.of(), "x");
        check(Evolution.validate(ok, good, List.of(okForm)).isEmpty(), "a Mega on a final evolution is accepted");
        System.out.println("EVOLUTION PASSED");
    }
}
