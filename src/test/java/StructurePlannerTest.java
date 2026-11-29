import dev.mythlings.core.StructurePlanner;
import dev.mythlings.core.StructurePlanner.*;
import java.util.*;

public class StructurePlannerTest {
    static int fails = 0;
    static void check(boolean c, String m) { if (!c) { fails++; System.out.println("FAIL " + m); } }
    static Placeable land(long seed, int pct) {            // pct% of 16x16 cells are valid
        return (x, z) -> { long h = (Math.floorDiv(x, 16) * 73856093L) ^ (Math.floorDiv(z, 16) * 19349663L) ^ seed * 83492791L; h = (h ^ (h >>> 13)) * 0x9E3779B97F4A7C15L; return Math.floorMod(h >>> 20, 100L) < pct; };
    }
    public static void main(String[] args) {
        String[] types = {"mythlings:shrine_forge", "mythlings:monolith", "mythlings:wyrm_ribcage"};
        for (long seed = 1; seed <= 60; seed++) for (String type : types) {
            int have = (int) (seed % 5);                                       // 0..4 natural structures already
            List<Pos> found = new ArrayList<>();
            for (int i = 0; i < have; i++) found.add(new Pos(3000 + i * 1500, -2000 + i * 900));
            Placeable p = land(seed, 35);
            List<Pos> add = StructurePlanner.plan(seed, type, found, StructurePlanner.MIN_PER_TYPE, p);
            List<Pos> all = new ArrayList<>(found); all.addAll(add);
            check(StructurePlanner.distinct(all) >= StructurePlanner.MIN_PER_TYPE, "seed " + seed + " " + type + " reaches 6 (have " + have + ", added " + add.size() + ")");
            for (Pos q : add) check(p.ok(q.x(), q.z()), "placed on valid ground");
            check(add.equals(StructurePlanner.plan(seed, type, found, StructurePlanner.MIN_PER_TYPE, p)), "deterministic");
            for (Pos q : add) check(Math.hypot(q.x(), q.z()) < 12_000, "near the spawn region: " + q);
        }
        List<Pos> six = new ArrayList<>(); for (int i = 0; i < 6; i++) six.add(new Pos(i * 1000, 0));
        check(StructurePlanner.plan(5, "x", six, 6, (x, z) -> true).isEmpty(), "nothing added when 6 exist");
        check(StructurePlanner.distinct(List.of(new Pos(0, 0), new Pos(100, 0), new Pos(1000, 0))) == 2, "close duplicates count once");
        check(StructurePlanner.plan(5, "x", List.of(), 6, (x, z) -> false).isEmpty(), "no valid ground, no crash");
        int spc = StructurePlanner.spacingFor(5000, 12); check(spc >= 8 && spc < 200, "spacing " + spc);
        System.out.println(fails == 0 ? "StructurePlannerTest passed" : fails + " FAILURES");
        if (fails > 0) System.exit(1);
    }
}
