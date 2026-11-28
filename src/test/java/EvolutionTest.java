import dev.mythlings.core.*;
import java.util.*;

public class EvolutionTest {
    static void check(boolean ok, String m) { if (!ok) throw new AssertionError(m); System.out.println("ok  " + m); }
    static Species sp(String id, Rarity r, int tot) {
        return new Species(id, id, MythType.NORMAL, r, tot / 4, tot / 4, tot / 4, tot / 4, 1f, 1f, Temperament.PEACEFUL, MoveStyle.WALK, List.of("tackle"), "synthetic test creature");
    }
    static Evolution.Link l(String a, String b, Evolution.Trigger t, String k, int n) { return new Evolution.Link(a, b, t, k, n, "desc"); }
    static boolean flags(List<Species> s, List<Evolution.Link> links, String part) {
        return Evolution.validate(s, links, List.of()).stream().anyMatch(x -> x.contains(part));
    }

    public static void main(String[] a) {
        // The real roster is valid and (for now) has no evolutions: every species is final.
        check(Evolution.validate(Species.all(), Evolution.links(), Form.all()).isEmpty(), "registered roster + forms validate: " + Evolution.validate(Species.all(), Evolution.links(), Form.all()));
        for (Species s : Species.all()) check(Evolution.isFinal(s.id()) && Evolution.stage(s.id()) == 1 && Evolution.canTransform(s.id()), s.id() + " is a final, one-stage creature");
        for (Form f : Form.all()) check(Evolution.canTransform(f.baseId()), f.id() + " sits on a final species");

        // A valid 3-stage line with item and location branches.
        List<Species> ok = List.of(sp("a", Rarity.COMMON, 100), sp("b", Rarity.UNCOMMON, 150), sp("c", Rarity.RARE, 220), sp("d", Rarity.RARE, 230));
        List<Evolution.Link> good = List.of(l("a", "b", Evolution.Trigger.WINS, "", 5), l("b", "c", Evolution.Trigger.ITEM, "mythlings:sun_stone", 1), l("b", "d", Evolution.Trigger.LOCATION, "minecraft:deep_dark", 1));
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
