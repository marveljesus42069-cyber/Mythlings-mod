import dev.mythlings.core.*;
import java.util.*;

/** IV rules: exact 1/1024 perfect odds, independence (two max-level shinies differ), persistence, stat effect. */
public class IvTest {
    static int checks = 0, fails = 0;
    static void check(boolean ok, String what) { checks++; if (!ok) { fails++; System.out.println("FAIL: " + what); } }

    public static void main(String[] a) {
        // 1. Analytic: P31^4 is exactly 1/1024 (to float precision).
        double p4 = Math.pow(Ivs.P31, 4);
        check(Math.abs(p4 - 1.0 / 1024) < 1e-15, "P31^4 == 1/1024, got " + p4);

        // 2. Empirical: 4,000,000 rolls, perfect count within 5 sigma of 3906.25.
        Random rng = new Random(20261130L);
        int n = 4_000_000, perfect = 0; long sum = 0;
        int[] hist = new int[32];
        for (int i = 0; i < n; i++) { Ivs x = Ivs.roll(rng); if (x.perfect()) perfect++; sum += x.total(); hist[x.get(Ivs.ATK)]++; }
        double exp = n / 1024.0, sigma = Math.sqrt(exp * (1 - 1 / 1024.0));
        check(Math.abs(perfect - exp) < 5 * sigma, "perfect count " + perfect + " vs expected " + exp);
        // 31 per stat ~ 17.7%, every value 0..30 ~ 2.7%
        check(Math.abs(hist[31] / (double) n - Ivs.P31) < 0.002, "P(31) per stat");
        check(Math.abs(hist[0] / (double) n - (1 - Ivs.P31) / 31) < 0.002, "P(0) per stat");
        for (int i = 0; i < 32; i++) check(hist[i] > 0, "value " + i + " occurs");

        // 3. Two shinies at the same species + max level 160 differ in stats nearly always.
        Species s = Species.all().iterator().next();
        int differ = 0, pairs = 50_000;
        for (int i = 0; i < pairs; i++) {
            Ivs x = Ivs.roll(rng), y = Ivs.roll(rng);
            int ax = Levels.scaled(x.apply(Ivs.ATK, s.attack()), Levels.MAX), ay = Levels.scaled(y.apply(Ivs.ATK, s.attack()), Levels.MAX);
            if (!x.equals(y) || ax != ay) differ++;
        }
        check(differ > pairs * 0.999, "pairs that differ: " + differ + "/" + pairs);

        // 4. Stat effect: IV 0 = 0.90x, IV 31 = 1.10x, middle ~ 1.0x. Perfect beats zero on every stat.
        Ivs lo = new Ivs(0, 0, 0, 0), hi = new Ivs(31, 31, 31, 31);
        check(Math.abs(lo.mult(0) - 0.90) < 1e-9 && Math.abs(hi.mult(0) - 1.10) < 1e-9, "mult extremes");
        check(hi.apply(Ivs.HP, 100) == 110 && lo.apply(Ivs.HP, 100) == 90, "apply 100 -> 90/110");
        check(hi.perfect() && !lo.perfect() && lo.zero(), "perfect/zero flags");
        check(hi.percent() == 100 && lo.percent() == 0 && hi.grade().equals("Perfect"), "percent/grade");

        // 5. Save / load round trip, bad input falls back to neutral (old saves).
        for (int i = 0; i < 1000; i++) { Ivs x = Ivs.roll(rng); check(Ivs.load(x.save()).equals(x), "round trip " + x); }
        check(Ivs.load("").equals(Ivs.neutral()) && Ivs.load("1,2,3").equals(Ivs.neutral()) && Ivs.load("a,b,c,d").equals(Ivs.neutral()), "bad input -> neutral");
        check(new Ivs(99, -4, 31, 0).get(0) == 31 && new Ivs(99, -4, 31, 0).get(1) == 0, "clamped");

        check(Ivs.neutral().isLegacy() && Ivs.neutral().mult(0) == 1.0 && Ivs.neutral().apply(Ivs.ATK, 77) == 77 && Ivs.neutral().save().isEmpty() && !Ivs.neutral().perfect(), "legacy = exactly x1.0");

        // 6. Seeded roll is deterministic.
        check(Ivs.roll(42L).equals(Ivs.roll(42L)), "seeded deterministic");

        System.out.println("IvTest: " + checks + " checks, " + fails + " failures (perfect " + perfect + "/" + n + " ~ 1 in " + (perfect == 0 ? 0 : n / perfect) + ")");
        if (fails > 0) System.exit(1);
    }
}
