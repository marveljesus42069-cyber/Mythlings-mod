import dev.mythlings.core.*;
import java.util.*;
public class DexTest {
    static void check(boolean ok, String m) { if (!ok) throw new AssertionError(m); }
    public static void main(String[] a) {
        Set<String> caught = new TreeSet<>(List.of("pipkin", "snorbo")), shiny = Dex.shiniesFrom(List.of(Dex.shinyTag("pipkin"), "x", Dex.SHINY_PREFIX + "nope"));
        check(shiny.equals(Set.of("pipkin")), "shiny tags");
        var e = Dex.entry(Species.byId("pipkin"), caught, shiny);
        check(e.caught() && e.shiny() && !e.silhouette() && e.name().equals("Pipkin"), "caught entry");
        var u = Dex.entry(Species.byId("fizzwhat"), caught, shiny);
        check(!u.caught() && u.silhouette() && u.name().equals("???") && !u.hint().isEmpty(), "unseen is a silhouette with a hint");
        int total = 0; for (var tp : Dex.byType(caught, shiny)) { total += tp.total(); check(tp.percent() >= 0 && tp.percent() <= 100, "percent"); }
        check(total == Species.all().size(), "types cover the roster");
        check(Dex.byType(caught, shiny).stream().filter(t -> t.shinies() > 0).count() == 1, "one type has a shiny");
        check(Dex.overallPercent(new TreeSet<>()) == 0 && Dex.overallPercent(caught) == 2 * 100 / Species.all().size(), "overall percent");
        for (Species s : Species.all()) { String h = Dex.habitatHint(s); check(h.endsWith(".") && h.length() > 8, s.id() + " hint " + h); }
        check(Dex.bar(50, 10).equals("#####-----") && Dex.bar(0, 4).equals("----") && Dex.bar(100, 4).equals("####"), "bar");
        // giants
        Species r = Species.byId("ruinmaw"), p = Species.byId("pipkin");
        check(GiantFx.isGiant(r, 1) && !GiantFx.isGiant(p, 1), "giants");
        check(GiantFx.shake(p, 1, 2, 0.3, 0) == 0, "small ones do not shake");
        check(GiantFx.shake(r, 1, 5, 0.0, 0) == 0, "standing giants do not shake");
        double near = GiantFx.shake(r, 1, 5, 0.2, 0), far = GiantFx.shake(r, 1, 30, 0.2, 0), off = GiantFx.shake(r, 1, 5, 0.2, 0.5), gone = GiantFx.shake(r, 1, 80, 0.2, 0);
        check(near > far && far > 0 && off < near * 0.05 && gone == 0 && near <= 2.0, "shake falls off and pulses: " + near + " " + far + " " + off);
        check(GiantFx.roarPitch(r, 1) < GiantFx.roarPitch(Species.byId("pipkin"), 1) + 1e-9 && GiantFx.roarPitch(r, 1) >= 0.5f, "pitch");
        check(GiantFx.shouldRoar(true, false, 300) && !GiantFx.shouldRoar(true, true, 300) && !GiantFx.shouldRoar(true, false, 10), "roar timing");
        System.out.println("DexTest passed");
    }
}
