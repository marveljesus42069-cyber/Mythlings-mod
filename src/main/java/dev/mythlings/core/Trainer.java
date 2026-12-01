package dev.mythlings.core;

import java.util.*;

/**
 * The town trainer's battle challenges. A challenge is "win N fights against wild Mythlings of at least rarity R while the challenge is open".
 * The trainer offers harder ones as the town tier and the player's best Mythling level grow. Progress/claim state is a single player tag, like the
 * daily quests. Pure Java (TownTierTest covers it).
 */
public final class Trainer {
    private Trainer() {}
    public static final String TAG_PREFIX = "mythlings_challenge=";
    public record Challenge(String id, String title, int wins, Rarity minRarity, int minTier, String reward, int count) {
        public String text() { return "Win " + wins + " fights against wild " + minRarity.name().toLowerCase(Locale.ROOT) + " or better Mythlings."; }
    }
    private static final List<Challenge> ALL = List.of(
            new Challenge("c1", "First Bout", 3, Rarity.COMMON, 2, "bond_treat", 3),
            new Challenge("c2", "Trail Tested", 6, Rarity.UNCOMMON, 2, "improved_orb", 4),
            new Challenge("c3", "Rare Rival", 4, Rarity.RARE, 3, "advanced_orb", 3),
            new Challenge("c4", "Epic Duel", 3, Rarity.EPIC, 3, "rare_orb", 2),
            new Challenge("c5", "Champion's Road", 8, Rarity.EPIC, 4, "ancient_healing_elixir", 2));
    public static List<Challenge> all() { return ALL; }
    public static Challenge byId(String id) { for (Challenge c : ALL) if (c.id.equals(id)) return c; return null; }
    public static List<Challenge> offered(int tier, Set<String> claimed) {
        List<Challenge> l = new ArrayList<>();
        for (Challenge c : ALL) if (c.minTier <= tier && !claimed.contains(c.id)) l.add(c);
        return l;
    }
    /** State tag: "mythlings_challenge=<activeId>;<wins>;<claimedIds comma list>" . */
    public record State(String active, int wins, Set<String> claimed) {
        public static State parse(Collection<String> tags) {
            for (String t : tags) {
                if (!t.startsWith(TAG_PREFIX)) continue;
                String[] p = t.substring(TAG_PREFIX.length()).split(";", -1);
                try {
                    Set<String> cl = new TreeSet<>();
                    if (p.length > 2 && !p[2].isEmpty()) for (String c : p[2].split(",")) if (byId(c) != null) cl.add(c);
                    String act = p.length > 0 && byId(p[0]) != null ? p[0] : "";
                    return new State(act, p.length > 1 ? Math.max(0, Integer.parseInt(p[1])) : 0, cl);
                } catch (RuntimeException ignored) { }
            }
            return new State("", 0, new TreeSet<>());
        }
        public String toTag() { return TAG_PREFIX + active + ";" + wins + ";" + String.join(",", claimed); }
        public State start(String id) { return new State(id, 0, claimed); }
        public State win(Rarity defeated) {
            Challenge c = byId(active);
            if (c == null || defeated.compareTo(c.minRarity) < 0) return this;
            return new State(active, Math.min(c.wins, wins + 1), claimed);
        }
        public boolean complete() { Challenge c = byId(active); return c != null && wins >= c.wins; }
        public State claim() { Set<String> cl = new TreeSet<>(claimed); cl.add(active); return new State("", 0, cl); }
    }
}
