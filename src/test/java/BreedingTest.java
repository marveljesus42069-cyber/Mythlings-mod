import dev.mythlings.core.*;
import java.util.Random;

public class BreedingTest {
    static void check(boolean ok, String m) { if (!ok) throw new AssertionError(m); }
    public static void main(String[] a) {
        Random r = new Random(7);
        check(Breeding.blocked(false, 4, 0, 1f) != null && Breeding.blocked(true, 1, 0, 1f) != null && Breeding.blocked(true, 4, 5, 1f) != null && Breeding.blocked(true, 4, 0, .5f) != null, "blocked reasons");
        check(Breeding.blocked(true, 2, 0, 1f) == null, "ok at Trusted");
        Ivs x = new Ivs(0, 0, 0, 0), y = new Ivs(31, 31, 31, 31);
        for (int i = 0; i < 500; i++) {
            Ivs c = Breeding.cross(x, y, r);
            for (int s = 0; s < 4; s++) check(c.get(s) >= 0 && c.get(s) <= 31, "iv range");
            check(!c.isLegacy(), "child ivs are real");
        }
        int sh = 0, sh2 = 0; for (int i = 0; i < 200000; i++) { if (Breeding.childShiny(false, false, r)) sh++; if (Breeding.childShiny(true, false, r)) sh2++; }
        check(sh2 > sh * 2, "shiny parent raises odds");
        for (MythType t : MythType.values()) {
            check(!DenRules.table(t).isEmpty(), "den table " + t);
            for (int i = 0; i < 200; i++) { var d = DenRules.roll(t, r); check(DenRules.count(d, 1, r) >= 1 && d.item().startsWith("minecraft:"), "den drop " + t); }
        }
        check(DenRules.period(160, 4) >= 1800 && DenRules.period(1, 0) > DenRules.period(100, 3), "period shrinks with level and bond");
        System.out.println("BREEDING PASSED");
    }
}
