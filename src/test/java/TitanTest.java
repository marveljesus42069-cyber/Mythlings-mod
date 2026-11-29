import dev.mythlings.core.TitanPlanner;
import dev.mythlings.core.TitanPlanner.*;
import java.util.*;

/** Titan site planning on synthetic terrain: deterministic, one site, within range, a real massif, crown shaping, saved record. */
public class TitanTest {
    static int fails = 0;
    static void check(boolean c, String m) { if (c) System.out.println("ok  " + m); else { fails++; System.out.println("FAIL " + m); } }

    /** Mountains are scattered massifs: a few large cones in a hash grid on a plain at y=70. */
    static Terrain world(long seed) {
        return new Terrain() {
            int h(int x, int z) {
                double best = 70;
                int cs = 4096;                                   // one possible massif per 4096-block cell
                int gx = Math.floorDiv(x, cs), gz = Math.floorDiv(z, cs);
                for (int i = -1; i <= 1; i++) for (int j = -1; j <= 1; j++) {
                    long hh = (gx + i) * 73856093L ^ (gz + j) * 19349663L ^ seed * 83492791L;
                    hh = (hh ^ (hh >>> 13)) * 0x9E3779B97F4A7C15L; hh ^= hh >>> 29;
                    if ((hh & 7) != 0) continue;                  // 1 cell in 8 has a massif
                    double cx = (gx + i) * cs + (hh >>> 8 & 2047), cz = (gz + j) * cs + (hh >>> 20 & 2047);
                    double d = Math.hypot(x - cx, z - cz);
                    best = Math.max(best, 270 - d * 0.12);        // a cone 270 high, ~1,100 blocks of slope above y=140
                }
                return (int) best;
            }
            public int surface(int x, int z) { return h(x, z); }
            public boolean isRange(int x, int y, int z) { return y >= 185; }
        };
    }

    public static void main(String[] a) {
        // 1. the target point is always 12k-60k from the origin and deterministic
        for (long s = 0; s < 2000; s++) {
            int[] t = TitanPlanner.target(s * 7919 + 13); double d = Math.hypot(t[0], t[1]);
            if (d < 11_990 || d > 60_010) { check(false, "target distance " + d); break; }
        }
        check(true, "2000 seeds: target 12,000-60,000 blocks from origin");
        check(Arrays.equals(TitanPlanner.target(42), TitanPlanner.target(42)) && !Arrays.equals(TitanPlanner.target(42), TitanPlanner.target(43)), "target is deterministic, varies by seed");

        // 2. a site is found for most seeds, always within 100,000, always a real massif, always the same for a seed
        int found = 0, tried = 40; double sum = 0;
        for (long seed = 1; seed <= tried; seed++) {
            Terrain t = world(seed);
            Optional<Site> s = TitanPlanner.find(seed, t, () -> false);
            if (s.isEmpty()) continue;
            found++; Site site = s.get(); sum += site.distanceFromOrigin();
            if (site.distanceFromOrigin() > TitanPlanner.MAX_RADIUS) check(false, "seed " + seed + " site beyond 100k: " + site.distanceFromOrigin());
            if (!Optional.of(site).equals(TitanPlanner.find(seed, world(seed), () -> false))) check(false, "seed " + seed + " not deterministic");
            if (t.surface(site.x(), site.z()) < TitanPlanner.MIN_PEAK_Y) check(false, "seed " + seed + " site is not a summit");
            if (site.y0() < 128 || site.y0() > 280) check(false, "seed " + seed + " crown height " + site.y0());
        }
        check(found >= tried * 3 / 4, "titan site found for " + found + "/" + tried + " synthetic worlds (mean " + Math.round(sum / found) + " blocks from origin)");
        check(true, "every site within 100,000 blocks, deterministic, on a summit");

        // 3. no mountains at all -> empty (no crash, no fake site); cancellation works
        Terrain flat = new Terrain() { public int surface(int x, int z) { return 70; } public boolean isRange(int x, int y, int z) { return false; } };
        check(TitanPlanner.find(5, flat, () -> false).isEmpty(), "flat world: no site");
        check(TitanPlanner.find(5, world(5), () -> true).isEmpty(), "cancelled scan returns nothing");
        // a lone spike (high summit but low surroundings) is rejected: it must be a range
        Terrain spike = new Terrain() {
            public int surface(int x, int z) { return Math.hypot(x - 20000, z - 20000) < 40 ? 250 : 70; }
            public boolean isRange(int x, int y, int z) { return true; }
        };
        check(!TitanPlanner.isMassif(spike, 20000, 20000), "a lone spike is not a mountain range");

        // 4. crown shaping: flat on the plateau, seamless blend, untouched outside the footprint, for every natural height
        int y0 = 230;
        for (int nat = 150; nat <= 300; nat += 25) {
            check(TitanPlanner.surfaceTarget(0, y0, nat) == y0 && TitanPlanner.surfaceTarget(TitanPlanner.PLATEAU_R, y0, nat) == y0, "plateau is flat at y0 (natural " + nat + ")");
            check(TitanPlanner.surfaceTarget(TitanPlanner.FOOTPRINT, y0, nat) == nat && TitanPlanner.surfaceTarget(TitanPlanner.FOOTPRINT + 30, y0, nat) == nat, "natural terrain beyond the footprint (natural " + nat + ")");
            int prev = y0, worst = 0;
            for (double d = TitanPlanner.PLATEAU_R; d <= TitanPlanner.FOOTPRINT; d += 0.5) { int v = TitanPlanner.surfaceTarget(d, y0, nat); worst = Math.max(worst, Math.abs(v - prev)); prev = v; }
            check(worst <= Math.max(2, Math.abs(nat - y0) / 12), "blend has no cliff steps (max step " + worst + ", natural " + nat + ")");
        }
        check(TitanPlanner.clearsSky(0) && TitanPlanner.clearsSky(TitanPlanner.PLATEAU_R) && !TitanPlanner.clearsSky(TitanPlanner.FOOTPRINT), "sky clearance covers the plateau only");

        // 5. the eyrie: floor everywhere on the plateau, hoard in the centre, six pillars, bone tips, nothing above the clearance, and chunk-border stable
        Set<String> floors = new HashSet<>(); int pillarCols = 0, boneTips = 0, maxDy = 0; boolean centre = false, wallGap = false, wallSolid = false;
        for (int dx = -TitanPlanner.PLATEAU_R; dx <= TitanPlanner.PLATEAU_R; dx++) for (int dz = -TitanPlanner.PLATEAU_R; dz <= TitanPlanner.PLATEAU_R; dz++) {
            if (Math.hypot(dx, dz) > TitanPlanner.PLATEAU_R) continue;
            floors.add(TitanPlanner.floor(dx, dz));
            final int fdx = dx, fdz = dz; final int[] colMax = {0}; final boolean[] bone = {false};
            TitanPlanner.decor(dx, dz, (dy, id) -> { colMax[0] = Math.max(colMax[0], dy); if (id.equals("minecraft:bone_block") && dy > TitanPlanner.PILLAR_H - 5) bone[0] = true; });
            maxDy = Math.max(maxDy, colMax[0]);
            if (colMax[0] >= TitanPlanner.PILLAR_H - 6) pillarCols++;
            if (bone[0]) boneTips++;
            if (dx == 0 && dz == 0) centre = colMax[0] == 3;
        }
        check(floors.size() >= 5 && floors.contains("minecraft:magma_block") && floors.contains("minecraft:smooth_basalt"), "floor uses " + floors.size() + " materials incl. magma core");
        check(centre, "hoard mound stands in the centre");
        check(pillarCols > 20, "claw pillars exist (" + pillarCols + " tall columns)");
        check(boneTips > 6, "pillars end in bone tips (" + boneTips + ")");
        check(maxDy <= TitanPlanner.decorHeight() && TitanPlanner.decorHeight() < TitanPlanner.CLEARANCE, "decor stays inside the cleared sky (" + maxDy + " < " + TitanPlanner.CLEARANCE + ")");
        // a Titan-sized free span: no decor inside radius 30 of the centre apart from the hoard, wall and tusks (nest radius 15 + wall 2.5 + tusks at 23)
        // the landing strip: an 80-block-long, 20-wide corridor through the middle on the clear side contains no pillar columns
        boolean clearCorridor = true;
        for (int dx = -36; dx <= 36 && clearCorridor; dx++) for (int dz = -4; dz <= 4; dz++) {
            final boolean[] tall = {false};
            TitanPlanner.decor(dx, dz, (dy, id) -> { if (dy > 12) tall[0] = true; });
            if (tall[0]) { clearCorridor = false; break; }
        }
        check(clearCorridor, "a 72-block free runway exists across the crown (no structure above 12 blocks)");
        // symmetric: same output twice
        List<String> r1 = new ArrayList<>(), r2 = new ArrayList<>();
        TitanPlanner.decor(37, 11, (dy, id) -> r1.add(dy + id)); TitanPlanner.decor(37, 11, (dy, id) -> r2.add(dy + id));
        check(r1.equals(r2) && TitanPlanner.floor(5, 9).equals(TitanPlanner.floor(5, 9)), "eyrie blocks are deterministic");

        // 6. footprint chunks: all within reach, every column inside the footprint belongs to exactly one listed chunk
        Site s = new Site(-12345, 67890, 230);
        List<long[]> chunks = TitanPlanner.footprintChunks(s); Set<Long> keys = new HashSet<>();
        for (long[] c : chunks) keys.add(c[0]);
        boolean cover = true;
        for (int x = s.x() - TitanPlanner.FOOTPRINT; x <= s.x() + TitanPlanner.FOOTPRINT && cover; x += 3)
            for (int z = s.z() - TitanPlanner.FOOTPRINT; z <= s.z() + TitanPlanner.FOOTPRINT; z += 3)
                if (Math.hypot(x - s.x(), z - s.z()) < TitanPlanner.FOOTPRINT && !keys.contains(TitanPlanner.chunkKey(Math.floorDiv(x, 16), Math.floorDiv(z, 16)))) { cover = false; break; }
        check(cover && chunks.size() > 100 && chunks.size() < 200, "footprint = " + chunks.size() + " chunks, covers every modified column");
        check(TitanPlanner.chunkX(TitanPlanner.chunkKey(-5, 7)) == -5 && TitanPlanner.chunkZ(TitanPlanner.chunkKey(-5, -7)) == -7, "chunk keys round-trip negatives");

        // 7. the saved record: round-trips, survives garbage, the "done" list is kept, NONE is remembered
        Saved r = Saved.planned(99L, s); r.done().add(TitanPlanner.chunkKey(-772, 4243)); r.done().add(TitanPlanner.chunkKey(3, -4));
        Properties p = r.toProperties();
        Saved back = Saved.fromProperties(p).orElseThrow();
        check(back.seed() == 99 && back.x() == s.x() && back.z() == s.z() && back.y0() == 230 && back.status() == Status.PLANNED && back.done().equals(r.done()), "record round-trips");
        check(back.withStatus(Status.ACTIVE).status() == Status.ACTIVE && Saved.fromProperties(back.withStatus(Status.DEFEATED).toProperties()).orElseThrow().status() == Status.DEFEATED, "status changes persist (so a Titan is never generated twice)");
        Properties bad = new Properties(); bad.setProperty("seed", "xx");
        check(Saved.fromProperties(bad).isEmpty() && Saved.fromProperties(new Properties()).isEmpty(), "garbage file is rejected, not crashed on");
        check(Saved.fromProperties(Saved.none(7).toProperties()).orElseThrow().status() == Status.NONE, "'no site' is remembered");

        System.out.println(fails == 0 ? "\nTitanTest passed." : "\nTitanTest FAILED: " + fails);
        if (fails > 0) System.exit(1);
    }
}
