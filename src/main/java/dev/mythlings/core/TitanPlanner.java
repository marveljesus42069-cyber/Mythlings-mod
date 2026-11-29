package dev.mythlings.core;

import java.util.*;
import java.util.function.BooleanSupplier;

/**
 * Where the world's ONE Titan lives, and what its mountain-top eyrie looks like. Pure Java (unit tested by TitanTest): the Fabric side
 * ({@code world.TitanSites}) only supplies the terrain through {@link Terrain} and applies the result to chunks.
 *
 * <p><b>One Titan per world, within 100,000 blocks of spawn.</b> The site is a pure function of the world seed (so it can never be
 * generated twice and survives a lost save file): a seed-hashed target point 12,000 to 60,000 blocks from the origin, then the NEAREST
 * genuine mountain massif to that target found by scanning outward in a square spiral. Whatever is found is saved by the server
 * ({@link Saved}); the scan never runs again. The scan is capped at {@link #SEARCH_LIMIT} blocks from the origin. World spawn is always
 * within a few hundred blocks of the origin, so that keeps the Titan inside the required 100,000 blocks of world spawn.
 *
 * <p><b>A massif suitable for an enormous dragon.</b> A site needs a summit of at least {@link #MIN_PEAK_Y} in a titan-range biome,
 * surrounded on two rings (192 and 384 blocks out) by terrain that stays high ({@link #MIN_FLANK_Y}), so it is a mountain range and not
 * a lone spike. The summit is then flattened into a crown (plateau of radius {@link #PLATEAU_R}, blended into the mountain over
 * {@link #BLEND} blocks) and cleared {@link #CLEARANCE} blocks upward, so a creature with a 100-block wingspan can land, walk and take off.
 */
public final class TitanPlanner {
    private TitanPlanner() {}

    public static final int MAX_RADIUS = 100_000;          // the requirement
    public static final int SEARCH_LIMIT = 95_000;         // scan limit from the origin (margin for the spawn offset)
    public static final int MIN_TARGET = 12_000, MAX_TARGET = 60_000;
    public static final int STEP = 256;                     // scan grid
    public static final int MIN_PEAK_Y = 185, MIN_FLANK_Y = 125;
    public static final int MAX_SAMPLES = 700_000;          // hard stop for the background scan
    public static final int PLATEAU_R = 56, BLEND = 44, CLEARANCE = 100;
    public static final int FOOTPRINT = PLATEAU_R + BLEND;  // blocks from the site centre that are ever modified

    /** What the planner needs from the world. Implemented over the chunk generator on the server and over synthetic terrain in tests. */
    public interface Terrain {
        /** Y of the highest solid block at (x,z) as the generator would make it. */
        int surface(int x, int z);
        /** Is the biome at (x,y,z) in the `mythlings:titan_range` tag (Wyrmspine apex, or vanilla peaks when the datapack is absent). */
        boolean isRange(int x, int y, int z);
    }

    public record Site(int x, int z, int y0) {
        public double distanceFromOrigin() { return Math.hypot(x, z); }
    }

    // ---------------------------------------------------------------- the target point
    private static long mix(long z) {                       // splitmix64: fixed by definition, identical on every JVM
        z += 0x9E3779B97F4A7C15L;
        z = (z ^ (z >>> 30)) * 0xBF58476D1CE4E5B9L;
        z = (z ^ (z >>> 27)) * 0x94D049BB133111EBL;
        return z ^ (z >>> 31);
    }
    private static double unit(long v) { return (v >>> 11) * (1.0 / (1L << 53)); }

    /** Seed-hashed point 12,000 to 60,000 blocks from the origin (uniform in distance, uniform in angle). */
    public static int[] target(long seed) {
        double d = MIN_TARGET + unit(mix(seed ^ 0x717A4E5EEDL)) * (MAX_TARGET - MIN_TARGET);
        double a = unit(mix(seed ^ 0x0D2A60DL)) * Math.PI * 2;
        return new int[]{(int) Math.round(d * Math.cos(a)), (int) Math.round(d * Math.sin(a))};
    }

    // ---------------------------------------------------------------- the scan
    /** A big, high, connected mountain: a summit in the titan range with high ground on two rings around it. */
    public static boolean isMassif(Terrain t, int x, int z) {
        int h = t.surface(x, z);
        if (h < MIN_PEAK_Y || !t.isRange(x, h, z)) return false;
        for (int r : new int[]{192, 384}) {
            int high = 0, n = 12;
            for (int k = 0; k < n; k++) {
                double a = k * Math.PI * 2 / n;
                if (t.surface(x + (int) Math.round(r * Math.cos(a)), z + (int) Math.round(r * Math.sin(a))) >= MIN_FLANK_Y) high++;
            }
            if (high * 4 < n * 3) return false;             // at least 75% of the ring stays high
        }
        return true;
    }

    /** Hill-climb to the highest titan-range point around a massif (a 25x25 grid, 24 blocks apart). */
    public static Site summit(Terrain t, int x, int z) {
        int bx = x, bz = z, bh = t.surface(x, z);
        for (int i = -12; i <= 12; i++) for (int j = -12; j <= 12; j++) {
            int px = x + i * 24, pz = z + j * 24, h = t.surface(px, pz);
            if (h > bh && t.isRange(px, h, pz)) { bx = px; bz = pz; bh = h; }
        }
        int y0 = Math.max(128, Math.min(280, bh - 24));      // the crown sits 24 below the very top
        return new Site(bx, bz, y0);
    }

    /**
     * Finds the site for a seed: the massif nearest to the seed's target point, scanning outward in a square spiral.
     * @return empty if no massif exists inside the search limit (or the scan was cancelled / ran out of samples)
     */
    public static Optional<Site> find(long seed, Terrain t, BooleanSupplier cancelled) {
        int[] tg = target(seed);
        int bestX = 0, bestZ = 0; double best = Double.MAX_VALUE; boolean have = false;
        int samples = 0, maxRing = 2 * SEARCH_LIMIT / STEP + 2;
        for (int r = 0; r <= maxRing; r++) {
            if (have && r * (double) STEP >= best) break;     // every later ring is at least this far away
            for (int[] p : ring(r)) {
                int x = tg[0] + p[0] * STEP, z = tg[1] + p[1] * STEP;
                if (Math.hypot(x, z) > SEARCH_LIMIT) continue;
                if ((samples++ & 63) == 0 && (cancelled.getAsBoolean() || samples > MAX_SAMPLES)) return Optional.empty();
                if (!isMassif(t, x, z)) continue;
                double d = Math.hypot(x - tg[0], z - tg[1]);
                if (d < best) { best = d; bestX = x; bestZ = z; have = true; }
            }
        }
        if (!have) return Optional.empty();
        Site s = summit(t, bestX, bestZ);
        return Math.hypot(s.x(), s.z()) <= SEARCH_LIMIT ? Optional.of(s) : Optional.of(new Site(bestX, bestZ, s.y0()));
    }

    // ---------------------------------------------------------------- several Titans per world (3 to 5)
    public static final int MIN_TITANS = 3, MAX_TITANS = 5, MIN_TITAN_GAP = 4_000;

    /** How many Titans this seed gets: 3, 4 or 5, a pure function of the seed. */
    public static int titanCount(long seed) { return MIN_TITANS + (int) Math.floorMod(mix(seed ^ 0x7174A9L), (long) (MAX_TITANS - MIN_TITANS + 1)); }

    /** Target point for Titan number i of n: evenly spread angles (so they never clump), seed-hashed distance 12,000 to 60,000. */
    public static int[] target(long seed, int i, int n) {
        if (i == 0) return target(seed);                      // Titan 0 keeps the original single-Titan site: old worlds stay valid
        double base = unit(mix(seed ^ 0x0D2A60DL)) * Math.PI * 2;
        double a = base + i * Math.PI * 2 / n + (unit(mix(seed ^ (0xA11CEL + i))) - 0.5) * 0.5;
        double d = MIN_TARGET + unit(mix(seed ^ (0x717A4E5EEDL + 31L * i))) * (MAX_TARGET - MIN_TARGET);
        return new int[]{(int) Math.round(d * Math.cos(a)), (int) Math.round(d * Math.sin(a))};
    }

    /** Finds up to titanCount(seed) sites, each at least MIN_TITAN_GAP from the others. A target that finds no massif is skipped. */
    public static List<Site> findAll(long seed, Terrain t, BooleanSupplier cancelled) { return findAll(seed, t, cancelled, List.of()); }

    /** Same, but keeps sites that already exist (an old one-Titan world) and only plans the missing ones. */
    public static List<Site> findAll(long seed, Terrain t, BooleanSupplier cancelled, List<Site> existing) {
        int n = titanCount(seed); List<Site> out = new ArrayList<>(existing);
        for (int i = existing.size(); i < n && !cancelled.getAsBoolean(); i++) {
            int[] tg = target(seed, i, n);
            for (Site s : find(tg, t, cancelled, out)) { out.add(s); break; }
        }
        return out;
    }

    private static List<Site> find(int[] tg, Terrain t, BooleanSupplier cancelled, List<Site> taken) {
        int bestX = 0, bestZ = 0; double best = Double.MAX_VALUE; boolean have = false;
        int samples = 0, maxRing = 2 * SEARCH_LIMIT / STEP + 2;
        for (int r = 0; r <= maxRing; r++) {
            if (have && r * (double) STEP >= best) break;
            for (int[] p : ring(r)) {
                int x = tg[0] + p[0] * STEP, z = tg[1] + p[1] * STEP;
                if (Math.hypot(x, z) > SEARCH_LIMIT) continue;
                if ((samples++ & 63) == 0 && (cancelled.getAsBoolean() || samples > MAX_SAMPLES)) return List.of();
                boolean far = true; for (Site o : taken) if (Math.hypot(o.x() - x, o.z() - z) < MIN_TITAN_GAP) { far = false; break; }
                if (!far || !isMassif(t, x, z)) continue;
                double d = Math.hypot(x - tg[0], z - tg[1]);
                if (d < best) { best = d; bestX = x; bestZ = z; have = true; }
            }
        }
        if (!have) return List.of();
        Site s = summit(t, bestX, bestZ);
        return List.of(Math.hypot(s.x(), s.z()) <= SEARCH_LIMIT ? s : new Site(bestX, bestZ, s.y0()));
    }

    /** Grid offsets on the square ring of Chebyshev radius r (r = 0 is the single centre point). */
    static List<int[]> ring(int r) {
        List<int[]> l = new ArrayList<>();
        if (r == 0) { l.add(new int[]{0, 0}); return l; }
        for (int i = -r; i <= r; i++) { l.add(new int[]{i, -r}); l.add(new int[]{i, r}); }
        for (int j = -r + 1; j <= r - 1; j++) { l.add(new int[]{-r, j}); l.add(new int[]{r, j}); }
        return l;
    }

    // ---------------------------------------------------------------- the crown: terrain shaping
    private static double smooth(double u) { u = Math.max(0, Math.min(1, u)); return u * u * (3 - 2 * u); }

    /** The surface (top solid block) a column at distance d from the site centre should have, given the natural one. */
    public static int surfaceTarget(double d, int y0, int natural) {
        if (d <= PLATEAU_R) return y0;
        if (d >= FOOTPRINT) return natural;
        double u = smooth((d - PLATEAU_R) / BLEND);
        return (int) Math.round(y0 + (natural - y0) * u);
    }

    /** Is a column at this distance cleared of everything above the crown (trees, snow, floating rock) up to CLEARANCE? */
    public static boolean clearsSky(double d) { return d <= PLATEAU_R + 6; }

    // ---------------------------------------------------------------- the eyrie: what stands on the crown
    public static final int NEST_R = 15, PILLAR_R = 42, PILLAR_H = 28, PILLARS = 6, TUSKS = 14, TUSK_R = 23;

    /** Block id of the crown's surface at (dx,dz) from the centre (the very top layer, at y0). Never null inside the plateau. */
    public static String floor(int dx, int dz) {
        double d = Math.hypot(dx, dz);
        if (d <= 5.5) return "minecraft:magma_block";                       // the hot core of the nest
        if (d <= 10.5) return (hash(dx, dz, 1) % 5 == 0) ? "minecraft:magma_block" : "minecraft:coal_block";
        if (d <= NEST_R) return "minecraft:blackstone";
        int v = hash(dx, dz, 2) % 100;
        if (v < 52) return "minecraft:smooth_basalt";
        if (v < 78) return "minecraft:blackstone";
        if (v < 92) return "minecraft:tuff";
        if (v < 97) return "minecraft:cobbled_deepslate";
        return "minecraft:magma_block";
    }
    /** Material under the crown when the plateau stands on a lower mountain (fill). */
    public static String filler(int dx, int dz, int depth) {
        return (hash(dx, dz, 3 + depth) % 4 == 0) ? "minecraft:smooth_basalt" : "minecraft:stone";
    }

    static int hash(int x, int z, int salt) {
        long h = mix(((long) x << 32) ^ (z & 0xFFFFFFFFL) ^ (salt * 0x9E3779B1L));
        return (int) (h & 0x7fffffff);
    }

    /**
     * Blocks standing above the floor in one column: calls out(dy, blockId) for dy in 1..PILLAR_H+2.
     * Six curved claw pillars (outer ring, leaning in, bone tips), a low bone wall around the nest with six gaps, fourteen tusks
     * between them, and a mound of raw gold in the centre: the hoard. Deterministic and the same on every chunk border.
     */
    public static void decor(int dx, int dz, java.util.function.BiConsumer<Integer, String> out) {
        double d = Math.hypot(dx, dz);
        if (d <= 2.6) { out.accept(1, "minecraft:raw_gold_block"); if (d <= 1.2) out.accept(2, "minecraft:raw_gold_block"); if (d < 0.5) out.accept(3, "minecraft:gold_block"); return; }
        if (d >= NEST_R + 0.5 && d <= NEST_R + 2.5) {            // low bone wall, broken by six entrances
            double a = Math.atan2(dz, dx), seg = Math.PI * 2 / 6;
            double m = ((a % seg) + seg) % seg;
            boolean gap = Math.abs(m - seg / 2) < 0.20;
            if (!gap) { int h = 1 + hash(dx, dz, 7) % 3; for (int y = 1; y <= h; y++) out.accept(y, "minecraft:bone_block"); }
        }
        for (int k = 0; k < PILLARS; k++) {                      // claw pillars
            double a = k * Math.PI * 2 / PILLARS + 0.26;
            double px = PILLAR_R * Math.cos(a), pz = PILLAR_R * Math.sin(a);
            if (Math.hypot(dx - px, dz - pz) > 7) continue;
            for (int y = 1; y <= PILLAR_H; y++) {
                double lean = y * 0.22;                            // leans toward the nest: a claw closing over it
                double cx = px - Math.cos(a) * lean, cz = pz - Math.sin(a) * lean;
                double rad = 3.6 * (1 - (double) y / (PILLAR_H + 2)) + 0.4;
                if (Math.hypot(dx - cx, dz - cz) <= rad) out.accept(y, y > PILLAR_H - 5 ? "minecraft:bone_block" : (y % 7 == 0 ? "minecraft:magma_block" : "minecraft:smooth_basalt"));
            }
        }
        for (int k = 0; k < TUSKS; k++) {                        // tusks: short bone spikes ringing the nest
            double a = k * Math.PI * 2 / TUSKS + 0.11;
            double tx = TUSK_R * Math.cos(a), tz = TUSK_R * Math.sin(a);
            double dd = Math.hypot(dx - tx, dz - tz);
            if (dd > 2.2) continue;
            int h = 5 + (hash(k, 11, 9) % 5);
            for (int y = 1; y <= h; y++) if (dd <= 1.8 * (1 - (double) y / (h + 1)) + 0.3) out.accept(y, "minecraft:bone_block");
        }
    }

    /** Highest y above the floor the decor can reach (for the clearance check in tests). */
    public static int decorHeight() { return PILLAR_H + 2; }

    // ---------------------------------------------------------------- saved state (the "only one Titan" guarantee)
    public enum Status { PLANNED, ACTIVE, DEFEATED, NONE }

    /**
     * What the server saves in `mythlings_titan.properties` (world folder). Plain java.util.Properties text so it can be read and fixed by
     * hand. {@code NONE} means the scan ran and found no massif; it is not retried (delete the file to retry).
     * {@code done} lists the chunks that already have the crown applied, so a chunk is shaped exactly once.
     */
    public record Saved(long seed, Status status, int x, int z, int y0, Set<Long> done) {
        public static Saved none(long seed) { return new Saved(seed, Status.NONE, 0, 0, 0, new TreeSet<>()); }
        public static Saved planned(long seed, Site s) { return new Saved(seed, Status.PLANNED, s.x(), s.z(), s.y0(), new TreeSet<>()); }
        public Saved withStatus(Status st) { return new Saved(seed, st, x, z, y0, done); }
        public Site site() { return new Site(x, z, y0); }

        public Properties toProperties() {
            Properties p = new Properties();
            p.setProperty("version", "1"); p.setProperty("seed", Long.toString(seed)); p.setProperty("status", status.name());
            p.setProperty("x", Integer.toString(x)); p.setProperty("z", Integer.toString(z)); p.setProperty("y0", Integer.toString(y0));
            StringBuilder sb = new StringBuilder();
            for (long c : new TreeSet<>(done)) { if (sb.length() > 0) sb.append(','); sb.append(c); }
            p.setProperty("done", sb.toString());
            return p;
        }
        public static Optional<Saved> fromProperties(Properties p) {
            try {
                Set<Long> done = new TreeSet<>();
                String d = p.getProperty("done", "");
                if (!d.isBlank()) for (String s : d.split(",")) done.add(Long.parseLong(s.trim()));
                return Optional.of(new Saved(Long.parseLong(p.getProperty("seed")), Status.valueOf(p.getProperty("status")),
                        Integer.parseInt(p.getProperty("x")), Integer.parseInt(p.getProperty("z")), Integer.parseInt(p.getProperty("y0")), done));
            } catch (RuntimeException e) { return Optional.empty(); }
        }
    }

    public static long chunkKey(int cx, int cz) { return ((long) cx << 32) | (cz & 0xFFFFFFFFL); }
    public static int chunkX(long key) { return (int) (key >> 32); }
    public static int chunkZ(long key) { return (int) key; }

    /** Chunks whose columns lie within FOOTPRINT of the site centre (these are the chunks that get shaped). */
    public static List<long[]> footprintChunks(Site s) {
        List<long[]> out = new ArrayList<>();
        int minCx = Math.floorDiv(s.x() - FOOTPRINT, 16), maxCx = Math.floorDiv(s.x() + FOOTPRINT, 16);
        int minCz = Math.floorDiv(s.z() - FOOTPRINT, 16), maxCz = Math.floorDiv(s.z() + FOOTPRINT, 16);
        for (int cx = minCx; cx <= maxCx; cx++) for (int cz = minCz; cz <= maxCz; cz++) {
            double nx = Math.max(cx * 16, Math.min(s.x(), cx * 16 + 15)), nz = Math.max(cz * 16, Math.min(s.z(), cz * 16 + 15));
            if (Math.hypot(nx - s.x(), nz - s.z()) < FOOTPRINT) out.add(new long[]{chunkKey(cx, cz), cx, cz});
        }
        return out;
    }
}
