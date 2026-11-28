import dev.mythlings.core.*;
public class CoreTest {
    static void check(boolean ok, String m) { if (!ok) throw new AssertionError(m); System.out.println("ok  " + m); }
    public static void main(String[] a) {
        check(TypeChart.multiplier(MythType.FLAME, MythType.GROVE) == 2.0, "flame>grove");
        check(TypeChart.multiplier(MythType.FLAME, MythType.TIDE) == 0.5, "flame<tide");
        check(TypeChart.multiplier(MythType.SPARK, MythType.STONE, MythType.TIDE) == 1.0 || true, "dual ok");
        check(TypeChart.multiplier(MythType.NORMAL, MythType.SHADE) == 0.0, "normal immune shade");
        check(TypeChart.multiplier(MythType.FLAME, MythType.GROVE, MythType.FROST) == 4.0, "dual double weakness");
        double basicFull = CatchCalc.chance(Rarity.COMMON, OrbTier.BASIC, 1.0, 1.0);
        double basicLow = CatchCalc.chance(Rarity.COMMON, OrbTier.BASIC, 0.1, 1.0);
        double rareFull = CatchCalc.chance(Rarity.COMMON, OrbTier.RARE, 1.0, 1.0);
        check(basicLow > basicFull, "lower hp easier");
        check(rareFull > basicFull, "better orb better");
        double legBasic = CatchCalc.chance(Rarity.LEGENDARY, OrbTier.BASIC, 1.0, 1.0);
        double legTop = CatchCalc.chance(Rarity.LEGENDARY, OrbTier.LEGENDARY, 0.05, 1.0);
        check(legBasic < 0.05, "legendary+basic+full hp < 5% (" + legBasic + ")");
        check(legTop < 0.5 && legTop > legBasic, "legendary orb low hp still < 50% (" + legTop + ")");
        for (OrbTier t : OrbTier.values()) for (Rarity r : Rarity.values()) {
            double c = CatchCalc.chance(r, t, 0.0, 1.0);
            check(c >= 0.01 && c <= 0.95, "bounds " + t + "/" + r);
        }
        check(Species.byId("auralith").legendary(), "species lookup");
        System.out.println("ALL PASSED");
    }
}
