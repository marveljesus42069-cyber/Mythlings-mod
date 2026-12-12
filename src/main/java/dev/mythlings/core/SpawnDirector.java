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
    public static final int CAP = 20;                      // wild Mythlings allowed near one player
    public static final int CAP_RADIUS = 80;               // blocks
    public static final int MIN_DIST = 18, MAX_DIST = 46;  // where new ones appear
    public static final int ATTEMPTS = 8;                  // positions tried per cycle
    public static final int MAX_PER_CYCLE = 6;             // never flood a player in one cycle

    public static boolean wantsMore(int nearbyWild) { return nearbyWild < CAP; }

    /** Share of picks that go to each rarity tier (renormalised over the tiers that have candidates), so rarity decides how often something
     *  appears no matter how many species share a habitat. Within a tier the habitat rule weights decide. */
    static int tierWeight(Rarity r) { return switch (r) { case COMMON -> 55; case UNCOMMON -> 27; case RARE -> 13; case EPIC -> 5; default -> 0; }; }

    /** Tiered weighted pick; empty when there are no candidates. */
    public static Optional<Habitat.Rule> pick(List<Habitat.Rule> candidates, RandomGenerator rnd) {
        if (candidates.isEmpty()) return Optional.empty();
        long tiers = 0;
        for (Rarity t : Rarity.values()) if (candidates.stream().anyMatch(r -> r.species().rarity() == t)) tiers += Math.max(1, tierWeight(t));
        long roll = (long) (rnd.nextDouble() * tiers);
        Rarity chosen = null;
        for (Rarity t : Rarity.values()) {
            if (candidates.stream().noneMatch(r -> r.species().rarity() == t)) continue;
            chosen = t; roll -= Math.max(1, tierWeight(t)); if (roll < 0) break;
        }
        final Rarity tier = chosen;
        List<Habitat.Rule> pool = candidates.stream().filter(r -> r.species().rarity() == tier).toList();
        long total = 0;
        for (Habitat.Rule r : pool) total += Math.max(1, r.weight());
        long w = (long) (rnd.nextDouble() * total);
        for (Habitat.Rule r : pool) { w -= Math.max(1, r.weight()); if (w < 0) return Optional.of(r); }
        return Optional.of(pool.get(pool.size() - 1));
    }

    /** Group size for one spawn, never more than the room left under the cap. */
    public static int groupSize(Habitat.Rule r, int nearbyWild, RandomGenerator rnd) {
        int g = r.minGroup() + (r.maxGroup() > r.minGroup() ? rnd.nextInt(r.maxGroup() - r.minGroup() + 1) : 0);
        return Math.max(1, Math.min(g, CAP - nearbyWild));
    }

    /** Only these bands can be placed by the spawner (caves, sky and Nether/End keep using the vanilla biome spawn lists). */
    public static boolean spawnerHandles(Habitat.Rule r) { return r.band() == Habitat.Band.SURFACE || r.band() == Habitat.Band.WATER; }
}
