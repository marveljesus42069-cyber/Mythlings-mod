package dev.mythlings.core;

import java.util.List;
import java.util.Optional;
import java.util.random.RandomGenerator;

/**
 * Rules for the Mythling spawner that tops up wild Mythlings around each player (pure Java, unit tested by SpawnDirectorTest).
 * Vanilla only attempts creature spawns when a chunk is generated and every 400 ticks, so on its own Mythlings feel scarce.
 * The spawner runs every {@link #INTERVAL} ticks and keeps up to {@link #CAP} wild Mythlings within {@link #CAP_RADIUS} blocks of a player.
 */
public final class SpawnDirector {
    private SpawnDirector() {}

    public static final int INTERVAL = 60;                 // ticks between spawn cycles per player (3 s)
    public static final int CAP = 16;                      // wild Mythlings allowed near one player
    public static final int CAP_RADIUS = 80;               // blocks
    public static final int MIN_DIST = 18, MAX_DIST = 46;  // where new ones appear
    public static final int ATTEMPTS = 8;                  // positions tried per cycle
    public static final int MAX_PER_CYCLE = 6;             // never flood a player in one cycle

    public static boolean wantsMore(int nearbyWild) { return nearbyWild < CAP; }

    /** Weighted pick (weights are the habitat rule weights); empty when there are no candidates. */
    public static Optional<Habitat.Rule> pick(List<Habitat.Rule> candidates, RandomGenerator rnd) {
        long total = 0;
        for (Habitat.Rule r : candidates) total += Math.max(1, r.weight());
        if (total <= 0) return Optional.empty();
        long roll = (long) (rnd.nextDouble() * total);
        for (Habitat.Rule r : candidates) { roll -= Math.max(1, r.weight()); if (roll < 0) return Optional.of(r); }
        return Optional.of(candidates.get(candidates.size() - 1));
    }

    /** Group size for one spawn, never more than the room left under the cap. */
    public static int groupSize(Habitat.Rule r, int nearbyWild, RandomGenerator rnd) {
        int g = r.minGroup() + (r.maxGroup() > r.minGroup() ? rnd.nextInt(r.maxGroup() - r.minGroup() + 1) : 0);
        return Math.max(1, Math.min(g, CAP - nearbyWild));
    }

    /** Only these bands can be placed by the spawner (caves, sky and Nether/End keep using the vanilla biome spawn lists). */
    public static boolean spawnerHandles(Habitat.Rule r) { return r.band() == Habitat.Band.SURFACE || r.band() == Habitat.Band.WATER; }
}
