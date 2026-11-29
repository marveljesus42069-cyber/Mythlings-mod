package dev.mythlings.core;

import java.util.*;

/**
 * Seed-planned guarantee of AT LEAST {@link #MIN_PER_TYPE} structures of every type per world. random_spread alone can lose structures
 * to ocean, biome mismatch or failed placement, so the server scans for what really exists and this planner chooses where the missing
 * ones go: near spawn-ring targets (evenly spread angles, growing distance), at the nearest spot the {@link Site} predicate accepts.
 * Pure Java (StructurePlannerTest). The Fabric side only supplies what exists and whether a spot can take a structure.
 */
public final class StructurePlanner {
    private StructurePlanner() {}

    public static final int MIN_PER_TYPE = 6;
    public static final int MIN_RING = 600, RING_STEP = 700;     // target i lies about MIN_RING + i*RING_STEP blocks from the origin
    public static final int COVER_RADIUS = 900;                  // an existing structure this close to a target covers it
    public static final int MIN_GAP = 400;                       // two structures of one type are never closer than this
    public static final int GRID = 16, MAX_RINGS = 64;           // scan grid and how far (GRID*MAX_RINGS blocks) a target may be searched

    /** Can a structure of this type be placed at (x,z)? (land, right biome, not inside another structure.) */
    public interface Placeable { boolean ok(int x, int z); }

    public record Pos(int x, int z) {}

    private static long mix(long z) {
        z += 0x9E3779B97F4A7C15L; z = (z ^ (z >>> 30)) * 0xBF58476D1CE4E5B9L; z = (z ^ (z >>> 27)) * 0x94D049BB133111EBL; return z ^ (z >>> 31);
    }
    private static double unit(long v) { return (v >>> 11) * (1.0 / (1L << 53)); }
    static long typeHash(String type) { long h = 1125899906842597L; for (int i = 0; i < type.length(); i++) h = 31 * h + type.charAt(i); return h; }

    /** Target i of n for a structure type: angles evenly spread (never clumped), distance grows with i, all seed-hashed. */
    public static Pos target(long seed, String type, int i, int n) {
        long k = seed ^ typeHash(type);
        double a = unit(mix(k ^ 0x51A7L)) * Math.PI * 2 + i * Math.PI * 2 / n + (unit(mix(k + 977L * (i + 1))) - 0.5) * 0.6;
        double d = MIN_RING + i * RING_STEP + unit(mix(k ^ (0xD15L + 31L * i))) * RING_STEP * 0.5;
        return new Pos((int) Math.round(d * Math.cos(a)), (int) Math.round(d * Math.sin(a)));
    }

    /** How many of `found` count toward the guarantee: distinct ones (MIN_GAP apart) within the planning region. */
    public static int distinct(Collection<Pos> found) {
        List<Pos> kept = new ArrayList<>();
        for (Pos p : found) { boolean dup = false; for (Pos q : kept) if (dist(p, q) < MIN_GAP) { dup = true; break; } if (!dup) kept.add(p); }
        return kept.size();
    }
    private static double dist(Pos a, Pos b) { return Math.hypot(a.x() - b.x(), a.z() - b.z()); }

    /**
     * The structures to ADD so that a world with `found` has at least `min` of this type. Deterministic for (seed, type, found, terrain).
     * Targets already covered by an existing structure are skipped; each uncovered one gets the nearest acceptable spot (square spiral),
     * never closer than MIN_GAP to anything. If a target has no acceptable spot, the next target is tried (so the count is still reached
     * when the world allows it). Returns fewer than needed only if the whole search area has no valid spot.
     */
    public static List<Pos> plan(long seed, String type, Collection<Pos> found, int min, Placeable can) {
        List<Pos> all = new ArrayList<>(found), added = new ArrayList<>();
        int need = min - distinct(all);
        if (need <= 0) return added;
        int n = Math.max(min * 2, 12);                         // twice as many targets as needed, so unplaceable ones can be skipped
        for (int i = 0; i < n && need > 0; i++) {
            Pos t = target(seed, type, i, n);
            boolean covered = false; for (Pos p : all) if (dist(p, t) < COVER_RADIUS) { covered = true; break; }
            if (covered) continue;
            Pos spot = nearest(t, all, can);
            if (spot == null) continue;
            all.add(spot); added.add(spot); need--;
        }
        return added;
    }

    private static Pos nearest(Pos t, List<Pos> taken, Placeable can) {
        for (int r = 0; r <= MAX_RINGS; r++) {
            Pos best = null; double bd = Double.MAX_VALUE;
            for (int[] o : TitanPlanner.ring(r)) {
                int x = t.x() + o[0] * GRID, z = t.z() + o[1] * GRID;
                Pos p = new Pos(x, z);
                boolean far = true; for (Pos q : taken) if (dist(p, q) < MIN_GAP) { far = false; break; }
                if (!far || !can.ok(x, z)) continue;
                double d = dist(p, t); if (d < bd) { bd = d; best = p; }
            }
            if (best != null) return best;                     // nearest on the first ring that has one (ring distance is within sqrt2 of true)
        }
        return null;
    }

    /** Tighter random_spread for the datapack: spacing (chunks) that gives about `perTypeWithin` structures inside `radiusBlocks`. */
    public static int spacingFor(int radiusBlocks, int perTypeWithin) {
        double area = Math.PI * radiusBlocks * (double) radiusBlocks / perTypeWithin;       // blocks^2 per structure
        return Math.max(8, (int) Math.floor(Math.sqrt(area) / 16.0));
    }
}
