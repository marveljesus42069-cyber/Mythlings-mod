package dev.mythlings.core;

import java.util.*;

/**
 * Which species a player has caught (visual-only collection marker). Stored as player tags "mythlings_caught/<id>", which
 * persist with the player's save data and need no extra storage code. Pure Java so it is unit tested.
 */
public final class CaughtLog {
    private CaughtLog() {}
    public static final String PREFIX = "mythlings_caught/";

    public static String tagFor(String speciesId) { return PREFIX + speciesId; }

    /** Species ids encoded in a set of player tags; unknown species and unrelated tags are ignored. */
    public static Set<String> speciesFrom(Collection<String> tags) {
        Set<String> out = new TreeSet<>();
        for (String t : tags) {
            if (!t.startsWith(PREFIX)) continue;
            String id = t.substring(PREFIX.length());
            if (Species.byId(id) != null) out.add(id);
        }
        return out;
    }

    /** "12/24" style progress for a collection screen or tooltip. */
    public static String progress(Collection<String> caught) { return caught.size() + "/" + Species.all().size(); }
}
