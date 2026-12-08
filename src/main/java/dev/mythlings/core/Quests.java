package dev.mythlings.core;

import java.util.*;

/**
 * Town quests. Progress is COMPUTED from the player's Caught log (see CaughtLog), so there is nothing to track and nothing to lose: a quest is
 * done when the caught set meets it. Only CLAIMED quests are stored, as player tags "mythlings_quest/<id>". Rewards are Mythlings items
 * (registry path) with a count. Pure Java (QuestsTest).
 */
public final class Quests {
    private Quests() {}
    public static final String CLAIM_PREFIX = "mythlings_quest/";
    public enum Kind { CAUGHT_TOTAL, CAUGHT_TYPE, CAUGHT_RARITY, CAUGHT_SPECIES }
    /** filter: type name for CAUGHT_TYPE, minimum rarity name for CAUGHT_RARITY, species id for CAUGHT_SPECIES, else "". */
    public record Quest(String id, String title, String text, Kind kind, int n, String filter, String reward, int count) {}

    /** Every reward item must be one of these (checked by QuestsTest, and against the real item registrations by CI's item test). */
    public static final Set<String> REWARD_ITEMS = Set.of("basic_orb", "improved_orb", "advanced_orb", "rare_orb", "legendary_orb", "healing_berry", "minor_healing_potion",
            "greater_healing_potion", "supreme_healing_potion", "mythling_recovery_kit", "ancient_healing_elixir", "burn_cure", "poison_cure", "full_status_remedy", "attack_boost",
            "defense_boost", "speed_boost", "energy_recovery", "bond_treat", "gourmet_bond_treat", "experience_crystal", "revive_feather", "rare_evolution_stone",
            "ancient_transformation_fragment", "titan_fragment", "legendary_essence", "mythling_scanner");

    private static final List<Quest> ALL = new ArrayList<>();
    private static void q(String id, String title, String text, Kind k, int n, String filter, String reward, int count) { ALL.add(new Quest(id, title, text, k, n, filter, reward, count)); }
    public static List<Quest> all() { return Collections.unmodifiableList(ALL); }
    public static Quest byId(String id) { for (Quest x : ALL) if (x.id.equals(id)) return x; return null; }
    public static String claimTag(String id) { return CLAIM_PREFIX + id; }

    public static Set<String> claimedFrom(Collection<String> tags) {
        Set<String> out = new TreeSet<>();
        for (String t : tags) if (t.startsWith(CLAIM_PREFIX) && byId(t.substring(CLAIM_PREFIX.length())) != null) out.add(t.substring(CLAIM_PREFIX.length()));
        return out;
    }

    /** How many of the quest's goal the caught set meets (not capped). */
    public static int progress(Quest q, Set<String> caught) {
        int c = 0;
        switch (q.kind) {
            case CAUGHT_TOTAL -> c = caught.size();
            case CAUGHT_TYPE -> { for (String id : caught) { Species s = Species.byId(id); if (s != null && s.type().name().equals(q.filter)) c++; } }
            case CAUGHT_RARITY -> { Rarity min = Rarity.valueOf(q.filter); for (String id : caught) { Species s = Species.byId(id); if (s != null && s.rarity().compareTo(min) >= 0) c++; } }
            case CAUGHT_SPECIES -> c = caught.contains(q.filter) ? 1 : 0;
        }
        return c;
    }
    public static boolean done(Quest q, Set<String> caught) { return progress(q, caught) >= q.n; }

    /** The quests this player may be offered: not claimed yet. Finished ones first (ready to hand in), then the easiest unfinished ones. */
    public static List<Quest> offers(Set<String> caught, Set<String> claimed, int max) {
        List<Quest> ready = new ArrayList<>(), open = new ArrayList<>();
        for (Quest x : ALL) {
            if (claimed.contains(x.id)) continue;
            (done(x, caught) ? ready : open).add(x);
        }
        open.sort(Comparator.comparingDouble(x -> 1.0 - Math.min(1.0, progress(x, caught) / (double) x.n)));
        List<Quest> out = new ArrayList<>(ready); out.addAll(open);
        return out.size() > max ? out.subList(0, max) : out;
    }

    static {
        // ---- dex milestones ----
        int[] mil = {3, 6, 10, 15, 20, 30, 40, 50, 75, 100, 150, 200, 300, 400, 500, 750, 1000};
        String[] rw = {"basic_orb", "bond_treat", "improved_orb", "greater_healing_potion", "experience_crystal", "advanced_orb", "mythling_recovery_kit", "rare_orb", "gourmet_bond_treat",
                "supreme_healing_potion", "revive_feather", "rare_evolution_stone", "ancient_healing_elixir", "ancient_transformation_fragment", "titan_fragment", "legendary_essence", "legendary_orb"};
        int[] ct = {8, 16, 6, 4, 4, 6, 3, 4, 6, 3, 2, 2, 2, 1, 1, 1, 1};
        for (int i = 0; i < mil.length; i++)
            q("dex_" + mil[i], "Listener's Ledger: " + mil[i], "Register " + mil[i] + " different Mythlings in your Journal.", Kind.CAUGHT_TOTAL, mil[i], "", rw[i], ct[i]);
        // ---- types: three then eight of each ----
        String[][] types = {{"FLAME", "Flame", "A hearth keeps its warmth for a Listener who brings home a few Flame Mythlings."}, {"TIDE", "Tide", "The river wants to know what Tide Mythlings you have met."},
                {"GROVE", "Grove", "The Grove Mythlings are slow. Bring some home and be slow with them."}, {"SPARK", "Spark", "Spark Mythlings never sit still. Please try to catch some."},
                {"FROST", "Frost", "Frost Mythlings are patient. Meet a few and be patient too."}, {"GALE", "Gale", "A Gale Mythling will carry a letter if you ask. Catch a few."},
                {"STONE", "Stone", "The old cairns need friends. Bring home Stone Mythlings."}, {"VENOM", "Venom", "Venom Mythlings are polite. Catch a few and say thank you."},
                {"SHADE", "Shade", "Shade Mythlings hide. Find a few anyway, gently."}, {"RADIANT", "Radiant", "Radiant Mythlings brighten any lamp. Catch some."},
                {"GEAR", "Gear", "The tinkers miss their Gear Mythlings. Bring some home."}, {"NORMAL", "Plain", "Plain Mythlings fill a house. Bring a few."}};
        for (String[] t : types) {
            q("type3_" + t[0].toLowerCase(), t[1] + " Friends", t[2] + " (3 species)", Kind.CAUGHT_TYPE, 3, t[0], "improved_orb", 3);
            q("type8_" + t[0].toLowerCase(), t[1] + " Devotee", "Meet eight different " + t[1] + " Mythlings.", Kind.CAUGHT_TYPE, 8, t[0], "advanced_orb", 3);
            q("type20_" + t[0].toLowerCase(), t[1] + " Scholar", "Meet twenty different " + t[1] + " Mythlings.", Kind.CAUGHT_TYPE, 20, t[0], "greater_healing_potion", 6);
        }
        // ---- rarity ----
        q("rare_1", "A Rare Sight", "Catch your first Rare or better Mythling.", Kind.CAUGHT_RARITY, 1, "RARE", "advanced_orb", 4);
        q("rare_5", "A Handful of Rares", "Catch five Rare or better Mythlings.", Kind.CAUGHT_RARITY, 5, "RARE", "rare_orb", 3);
        q("rare_20", "A Collector's Eye", "Catch twenty Rare or better Mythlings.", Kind.CAUGHT_RARITY, 20, "RARE", "supreme_healing_potion", 4);
        q("epic_1", "Epic Encounter", "Catch an Epic or better Mythling.", Kind.CAUGHT_RARITY, 1, "EPIC", "rare_orb", 5);
        q("epic_5", "Epics Collected", "Catch five Epic or better Mythlings.", Kind.CAUGHT_RARITY, 5, "EPIC", "ancient_healing_elixir", 3);
        q("epic_15", "A Gallery of Epics", "Catch fifteen Epic or better Mythlings.", Kind.CAUGHT_RARITY, 15, "EPIC", "ancient_transformation_fragment", 2);
        q("legend_1", "A Note Heard", "Catch a legendary Mythling.", Kind.CAUGHT_RARITY, 1, "LEGENDARY", "legendary_essence", 2);
        q("legend_3", "Three Notes", "Catch three legendary Mythlings.", Kind.CAUGHT_RARITY, 3, "LEGENDARY", "titan_fragment", 2);
        q("legend_10", "The Whole Choir", "Catch ten legendary Mythlings.", Kind.CAUGHT_RARITY, 10, "LEGENDARY", "legendary_orb", 5);
        q("mythic_1", "Beyond the Choir", "Catch a Mythic Mythling.", Kind.CAUGHT_RARITY, 1, "MYTHIC", "legendary_orb", 3);
        q("mythic_4", "The Best of Everything", "Catch all four Mythic Mythlings.", Kind.CAUGHT_RARITY, 4, "MYTHIC", "titan_fragment", 3);
        // ---- named species (tie-ins to the town's neighbours; every id is checked to exist by QuestsTest) ----
        String[][] named = {{"bumbly", "Bumbly's Bad Map", "Our baker lost a map to a Bumbly. Please catch one and let it explain.", "bond_treat"}, {"zippet", "Zippet in a Bottle", "A Zippet has been running circles around the market. Catch it before it sparks the awnings.", "improved_orb"},
                {"cindrill", "Cindrill's Hearth", "A Cindrill has been drilling the firewood. Please be kind and catch it.", "burn_cure"}, {"glimmerow", "A Small Light", "A Glimmerow was seen near the old well. Catch it.", "bond_treat"},
                {"kelpkin", "Kelpkin's Squelch", "Something squelching by the river is a Kelpkin. Catch it.", "healing_berry"}, {"sproutle", "Sproutle Season", "A Sproutle is following the sunbeams in the square. Please catch it.", "experience_crystal"},
                {"puddlop", "Puddlop Puddles", "A Puddlop has been at the well. Catch it before it plays fetch with the bucket.", "bond_treat"}, {"rimeling", "A Rimeling Window", "A Rimeling has drawn all over the window. Catch it.", "healing_berry"},
                {"snowtuft", "Snowtuft Surprise", "A white fluffball is sleeping on the roof of the bakery. It is a Snowtuft. Catch it.", "healing_berry"}, {"pebblin", "A Very Small Boulder", "A Pebblin insists it is a boulder. Please catch it.", "bond_treat"},
                {"snufflet", "Snufflet's Snack", "Something is finding snacks I forgot about. It is a Snufflet. Catch it.", "bond_treat"}, {"cogwhirl", "Whirl and Rattle", "The clockmaker's Cogwhirl has run off. Catch it.", "improved_orb"}};
        for (String[] n : named) q("catch_" + n[0], n[1], n[2], Kind.CAUGHT_SPECIES, 1, n[0], n[3], n[3].endsWith("_orb") ? 2 : 3);
    }
}
