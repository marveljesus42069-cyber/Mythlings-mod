import dev.mythlings.core.Rarity;
import dev.mythlings.core.SpawnScaling;

public class SpawnScalingTest {
    static int fails = 0;
    static void check(boolean c, String m) { if (!c) { fails++; System.out.println("FAIL " + m); } }
    public static void main(String[] a) {
        int prev = 0;
        for (int d = 0; d <= 30000; d += 1000) { int l = SpawnScaling.centre(d, 0, 0, Rarity.COMMON); check(l >= prev, "monotone in distance at " + d); prev = l; }
        check(SpawnScaling.centre(0, 0, 0, Rarity.COMMON) <= 6, "fresh spawn is gentle");
        check(SpawnScaling.centre(0, 0, 100, Rarity.COMMON) > SpawnScaling.centre(0, 0, 0, Rarity.COMMON), "age raises level");
        check(SpawnScaling.centre(0, 40, 0, Rarity.COMMON) > SpawnScaling.centre(0, 0, 0, Rarity.COMMON), "strong players raise level");
        check(SpawnScaling.centre(5000, 10, 10, Rarity.EPIC) > SpawnScaling.centre(5000, 10, 10, Rarity.COMMON), "rarity bonus");
        for (Rarity r : Rarity.values()) for (double p : new double[]{0, 50, 100, 500}) {
            int c = SpawnScaling.centre(1e9, p, 1_000_000, r); check(c >= 1 && c <= 100, "clamped " + r + " " + p);
            for (double roll : new double[]{0, 0.5, 0.999999}) { int l = SpawnScaling.roll(c, roll); check(l >= 1 && l <= 100, "roll clamped"); }
        }
        check(SpawnScaling.roll(1, 0) >= 1, "low centre never below 1");
        System.out.println(fails == 0 ? "SpawnScalingTest passed" : fails + " FAILURES");
        if (fails > 0) System.exit(1);
    }
}
