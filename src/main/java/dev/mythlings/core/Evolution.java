package dev.mythlings.core;

import java.util.*;

/**
 * Evolution lines as data (pure Java). A species with no outgoing link is FINAL (this includes creatures that never evolve).
 * Rules enforced by {@link #validate}: lines are at most 3 stages, no cycles, one parent per species, no Legendary takes part,
 * every step gains total stats and never loses rarity, branches (max 3) need different triggers.
 * Only FINAL species (and Legendaries, which never evolve) may have Mega / MAX / Colossal / Primal / Ascended forms,
 * and even then not all of them do: a form must be listed explicitly in {@link Form}.
 */
public final class Evolution {
    private Evolution() {}

    /** LEVEL: reach level `amount` (2..160). ITEM: use `key` item id. LOCATION: be in biome/structure `key`. CONDITION: a named situation in `key` (e.g. "night", "low_health").
     *  WINS: win `amount` battles. */
    public enum Trigger { LEVEL, ITEM, LOCATION, CONDITION, WINS }
    public record Link(String from, String to, Trigger trigger, String key, int amount, String blurb) {}

    private static final List<Link> LINKS = new ArrayList<>();
    /** Register an evolution link. Call from the static block below; the roster test validates everything. */
    private static void link(String from, String to, Trigger t, String key, int amount, String blurb) { LINKS.add(new Link(from, to, t, key, amount, blurb)); }

    static {
        // No evolution lines exist yet: every current species is a one-stage creature that never evolves.
        // Add lines here, e.g.  link("pipkin", "pipkin_next", Trigger.WINS, "", 5, "...");
    }

    public static List<Link> links() { return Collections.unmodifiableList(LINKS); }

    // ---- queries over the registered data ----
    public static List<Link> next(String id) { return next(LINKS, id); }
    public static Optional<Link> previous(String id) { return previous(LINKS, id); }
    public static boolean isFinal(String id) { return next(id).isEmpty(); }
    public static int stage(String id) { return stage(LINKS, id); }
    public static List<String> line(String id) { return line(LINKS, id); }
    /** Whether a species may have a transformation form: final stage only. */
    public static boolean canTransform(String id) { return isFinal(id); }

    // ---- pure versions (take the link list) so tests can use synthetic data ----
    public static List<Link> next(List<Link> links, String id) { return links.stream().filter(l -> l.from.equals(id)).toList(); }
    public static Optional<Link> previous(List<Link> links, String id) { return links.stream().filter(l -> l.to.equals(id)).findFirst(); }
    public static int stage(List<Link> links, String id) {
        int n = 1; Optional<Link> p = previous(links, id);
        while (p.isPresent() && n < 10) { n++; p = previous(links, p.get().from); }
        return n;
    }
    /** Root first, then down the first branch to a final stage, passing through `id`. */
    public static List<String> line(List<Link> links, String id) {
        LinkedList<String> out = new LinkedList<>(); out.add(id);
        Optional<Link> p = previous(links, id);
        while (p.isPresent() && out.size() < 10) { out.addFirst(p.get().from); p = previous(links, p.get().from); }
        List<Link> n = next(links, id);
        while (!n.isEmpty() && out.size() < 10) { out.add(n.get(0).to); n = next(links, n.get(0).to); }
        return out;
    }

    /** Returns every problem found (empty list = valid). */
    public static List<String> validate(Collection<Species> species, List<Link> links, Collection<Form> forms) {
        List<String> bad = new ArrayList<>();
        Map<String, Species> by = new HashMap<>();
        for (Species s : species) by.put(s.id(), s);
        Map<String, Integer> parents = new HashMap<>();
        for (Link l : links) {
            Species a = by.get(l.from), b = by.get(l.to);
            if (a == null || b == null) { bad.add("unknown species in link " + l.from + " -> " + l.to); continue; }
            if (l.from.equals(l.to)) bad.add("self link " + l.from);
            if (a.legendary() || b.legendary()) bad.add("legendaries never evolve: " + l.from + " -> " + l.to);
            if (parents.merge(l.to, 1, Integer::sum) > 1) bad.add(l.to + " has more than one parent");
            int ta = a.hp() + a.attack() + a.defense() + a.speed(), tb = b.hp() + b.attack() + b.defense() + b.speed();
            if (tb <= ta) bad.add("evolution must gain total stats: " + l.from + " -> " + l.to);
            if (b.rarity().ordinal() < a.rarity().ordinal()) bad.add("evolution must not lower rarity: " + l.from + " -> " + l.to);
            switch (l.trigger) {
                case ITEM, LOCATION, CONDITION -> { if (l.key == null || l.key.isBlank()) bad.add(l.trigger + " trigger needs a key: " + l.from + " -> " + l.to); }
                case LEVEL -> { if (l.amount < 2 || l.amount > Levels.MAX) bad.add("LEVEL trigger needs amount 2.." + Levels.MAX + ": " + l.from + " -> " + l.to); }
                case WINS -> { if (l.amount <= 0) bad.add("WINS trigger needs amount > 0: " + l.from + " -> " + l.to); }
            }
            if (l.blurb == null || l.blurb.isBlank()) bad.add("evolution needs a description: " + l.from + " -> " + l.to);
        }
        for (Species s : species) {
            List<Link> out = next(links, s.id());
            if (out.size() > 3) bad.add(s.id() + " has more than 3 branches");
            Set<String> seen = new HashSet<>();
            for (Link l : out) if (!seen.add(l.trigger + ":" + l.key + ":" + l.amount)) bad.add(s.id() + " has two branches with the same trigger");
            // cycle / depth check
            Set<String> walk = new HashSet<>(); String cur = s.id(); int guard = 0;
            while (cur != null && guard++ < 20) {
                if (!walk.add(cur)) { bad.add("cycle through " + s.id()); break; }
                final String c = cur;
                cur = previous(links, c).map(Link::from).orElse(null);
            }
            if (stage(links, s.id()) > 3) bad.add(s.id() + " is stage " + stage(links, s.id()) + " (max 3)");
        }
        for (Form f : forms) {
            if (!by.containsKey(f.baseId())) bad.add("form " + f.id() + " has unknown base " + f.baseId());
            else if (!next(links, f.baseId()).isEmpty()) bad.add("form " + f.id() + " is on a non-final species " + f.baseId());
        }
        return bad;
    }
}
