package dev.mythlings.core;

import java.util.*;

/**
 * Repeatable daily quests. Three per day, picked from a fixed pool by a hash of (player, day), so every player gets a stable set that
 * changes at dawn and nothing needs to be generated or stored except progress. Progress counts EVENTS (catch / treat / defeat), unlike the
 * town quests which are computed from the Caught log. State lives in ONE player tag ("mythlings_daily=day;p0,c0;p1,c1;p2,c2") so
 * there is nothing to clean up. Rewards are bond treats and orbs. Pure Java (DailyQuestsTest).
 */
public final class DailyQuests {
    private DailyQuests() {}
    public static final String TAG_PREFIX = "mythlings_daily=";
    public static final int PER_DAY = 3;
    public enum Event { CATCH_ANY, CATCH_TYPE, FEED_TREAT, DEFEAT_WILD, RIDE_SECONDS }

    /** filter = type name for CATCH_TYPE, "" otherwise. */
    public record Def(String id, String title, Event event, String filter, int n, String reward, int count) {
        public String text() {
            return switch (event) {
                case CATCH_ANY -> "Catch " + n + (n == 1 ? " Mythling." : " Mythlings.");
                case CATCH_TYPE -> "Catch " + n + " " + pretty(filter) + " Mythling" + (n == 1 ? "." : "s.");
                case FEED_TREAT -> "Give your Mythlings " + n + " bond treat" + (n == 1 ? "." : "s.");
                case DEFEAT_WILD -> "Win " + n + " fights against wild Mythlings.";
                case RIDE_SECONDS -> "Ride a Mythling for " + n + " seconds.";
            };
        }
    }
    static String pretty(String f) { return f.isEmpty() ? "" : f.charAt(0) + f.substring(1).toLowerCase(Locale.ROOT); }

    private static final List<Def> POOL = new ArrayList<>();
    private static void d(String id, String title, Event e, String filter, int n, String reward, int count) { POOL.add(new Def(id, title, e, filter, n, reward, count)); }
    public static List<Def> pool() { return Collections.unmodifiableList(POOL); }
    public static Def byId(String id) { for (Def x : POOL) if (x.id.equals(id)) return x; return null; }
    static {
        d("catch_1", "Fresh Trail", Event.CATCH_ANY, "", 1, "basic_orb", 4);
        d("catch_3", "Busy Day Out", Event.CATCH_ANY, "", 3, "improved_orb", 3);
        d("catch_5", "Full Satchel", Event.CATCH_ANY, "", 5, "advanced_orb", 2);
        for (MythType t : MythType.values()) d("catch_type_" + t.name().toLowerCase(Locale.ROOT), pretty(t.name()) + " Hunt", Event.CATCH_TYPE, t.name(), 2, "improved_orb", 3);
        d("treat_1", "Something Tasty", Event.FEED_TREAT, "", 1, "bond_treat", 2);
        d("treat_3", "Treat Round", Event.FEED_TREAT, "", 3, "gourmet_bond_treat", 1);
        d("fight_2", "Sparring", Event.DEFEAT_WILD, "", 2, "bond_treat", 2);
        d("fight_5", "Trail Guard", Event.DEFEAT_WILD, "", 5, "greater_healing_potion", 2);
        d("ride_120", "Scenic Route", Event.RIDE_SECONDS, "", 120, "bond_treat", 2);
        d("ride_300", "Long Road", Event.RIDE_SECONDS, "", 300, "gourmet_bond_treat", 1);
    }

    /** The day's quests for this player: PER_DAY distinct definitions with distinct events where possible. Deterministic. */
    public static List<Def> forDay(long day, UUID player) {
        long seed = day * 0x9E3779B97F4A7C15L ^ player.getMostSignificantBits() * 31 ^ player.getLeastSignificantBits();
        Random r = new Random(seed);
        List<Def> pool = new ArrayList<>(POOL);
        List<Def> out = new ArrayList<>();
        Set<Event> used = EnumSet.noneOf(Event.class);
        while (out.size() < PER_DAY && !pool.isEmpty()) {
            Def pick = pool.remove(r.nextInt(pool.size()));
            if (used.contains(pick.event) && pool.stream().anyMatch(x -> !used.contains(x.event))) continue;
            used.add(pick.event); out.add(pick);
        }
        return out;
    }

    /** Progress and claimed flags for one day. */
    public static final class State {
        public long day = -1;
        public final int[] progress = new int[PER_DAY];
        public final boolean[] claimed = new boolean[PER_DAY];

        public static State parse(Collection<String> tags, long today) {
            State s = new State();
            for (String t : tags) {
                if (!t.startsWith(TAG_PREFIX)) continue;
                try {
                    String[] parts = t.substring(TAG_PREFIX.length()).split(";");
                    long day = Long.parseLong(parts[0]);
                    if (day != today) continue;       // yesterday's progress is simply ignored (and replaced on the next write)
                    s.day = day;
                    for (int i = 0; i < PER_DAY && i + 1 < parts.length; i++) {
                        String[] pc = parts[i + 1].split(",");
                        s.progress[i] = Math.max(0, Integer.parseInt(pc[0]));
                        s.claimed[i] = pc.length > 1 && pc[1].equals("1");
                    }
                } catch (RuntimeException ignored) { s = new State(); }
            }
            if (s.day < 0) s.day = today;
            return s;
        }

        public String toTag() {
            StringBuilder b = new StringBuilder(TAG_PREFIX).append(day);
            for (int i = 0; i < PER_DAY; i++) b.append(';').append(progress[i]).append(',').append(claimed[i] ? 1 : 0);
            return b.toString();
        }
    }

    /** Applies an event to the state. Returns indices whose quest just became complete (not yet claimed). */
    public static List<Integer> record(State st, List<Def> today, Event e, String filter, int amount) {
        List<Integer> done = new ArrayList<>();
        for (int i = 0; i < today.size(); i++) {
            Def d = today.get(i);
            if (d.event != e || st.claimed[i]) continue;
            if (d.event == Event.CATCH_TYPE && !d.filter.equals(filter)) continue;
            boolean was = st.progress[i] >= d.n;
            st.progress[i] = Math.min(d.n, st.progress[i] + Math.max(0, amount));
            if (!was && st.progress[i] >= d.n) done.add(i);
        }
        return done;
    }

    public static boolean claimable(State st, List<Def> today, int i) { return i >= 0 && i < today.size() && !st.claimed[i] && st.progress[i] >= today.get(i).n; }

    /** Marks claimable quest i as claimed and returns its definition (reward), or null when it is not claimable. */
    public static Def claim(State st, List<Def> today, int i) {
        if (!claimable(st, today, i)) return null;
        st.claimed[i] = true; return today.get(i);
    }

    public static long dayOf(long gameTime) { return Math.max(0, gameTime) / 24000L; }
}
