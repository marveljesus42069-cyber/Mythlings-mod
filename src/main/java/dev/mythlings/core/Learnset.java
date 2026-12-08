package dev.mythlings.core;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Level-based moves. A Mythling does NOT know its whole kit from level 1: moves are learned as it levels, strong moves come late, and
 * stronger (rarer) species learn stronger moves and more of them.
 *
 * - Each species has a KIT (Species.abilities(), its own signature moves) and a TYPE LADDER (ordinary moves of its type that anyone of
 *   that type can learn). Epic and Legendary kits are exclusive: no ordinary Mythling ever gets those moves, at any level.
 * - Ordinary species unlock a move by its power (weak moves at level 1, the biggest around level 95). Epic and Legendary species unlock
 *   their OWN signature moves by rank (the weakest one already at level 1), so a legendary never fights with the same moves as a
 *   low-level ordinary Mythling.
 * - A species can learn ladder moves only up to a power cap by rarity (Common 70 ... Legendary 130).
 * - Moves known are capped (4, Epic 5, Legendary 6); the set kept is the strongest of each kind plus the best heal and guard.
 *
 * Pure Java, unit tested by LearnsetTest. Forms (Mega/MAX...) keep using Form.abilities.
 */
public final class Learnset {
    private Learnset() {}

    private static final int[] ATTACK_POWER_STEPS = {36, 45, 52, 58, 66, 80, 90, 100, 110};
    private static final int[] ATTACK_LEVELS      = { 1,  4,  9, 16, 24, 34, 45,  58,  75, 95};
    private static final int[][] SIGNATURE_RANK_LEVELS = {
            /* COMMON */ {1, 8, 20, 35, 50}, /* UNCOMMON */ {1, 7, 17, 30, 45}, /* RARE */ {1, 6, 14, 26, 40},
            /* EPIC */ {1, 10, 22, 38, 55, 70}, /* LEGENDARY */ {1, 15, 30, 50, 70, 90}, /* MYTHIC */ {1, 12, 28, 48, 68, 88}};
    public static final int GUARD_LEVEL = 12, HEAL_LEVEL = 18, LEGENDARY_GUARD_LEVEL = 25, LEGENDARY_HEAL_LEVEL = 35;

    public static int maxMoves(Rarity r) { return switch (r) { case LEGENDARY, MYTHIC -> 6; case EPIC -> 5; default -> 4; }; }
    public static int powerCap(Rarity r) { return switch (r) { case COMMON -> 70; case UNCOMMON -> 80; case RARE -> 95; case EPIC -> 110; case LEGENDARY -> 130; case MYTHIC -> 150; }; }

    /** Level at which a power-ladder attack of this power can be learned. */
    public static int levelForPower(int power) {
        for (int i = 0; i < ATTACK_POWER_STEPS.length; i++) if (power <= ATTACK_POWER_STEPS[i]) return ATTACK_LEVELS[i];
        return ATTACK_LEVELS[ATTACK_LEVELS.length - 1];
    }

    private static final Set<String> EXCLUSIVE = new HashSet<>();     // ids in the kit of any Epic / Legendary species
    private static final Set<String> ORDINARY_KIT = new HashSet<>();  // ids that some Common/Uncommon/Rare species has in its own kit
    private static final Map<MythType, List<Ability>> LADDER = new EnumMap<>(MythType.class);
    static {
        for (Species s : Species.all()) if (s.rarity() == Rarity.EPIC || s.legendary()) for (String id : s.abilityIds()) EXCLUSIVE.add(id);
        for (Species s : Species.all()) if (s.rarity() != Rarity.EPIC && !s.legendary()) for (String id : s.abilityIds()) ORDINARY_KIT.add(id);
        Set<String> seen = new HashSet<>();
        for (Species s : Species.all()) if (s.rarity() != Rarity.EPIC && !s.legendary())
            for (Ability a : s.abilities()) if (a != null && !EXCLUSIVE.contains(a.id()) && seen.add(a.id()))
                LADDER.computeIfAbsent(a.type(), k -> new ArrayList<>()).add(a);
        for (List<Ability> l : LADDER.values()) l.sort(Comparator.comparingInt(Ability::power).thenComparing(Ability::id));
    }

    /** True if an ordinary Mythling can ever learn this move (it is not an Epic/Legendary signature). */
    public static boolean ordinary(String abilityId) { return !EXCLUSIVE.contains(abilityId); }
    public static List<Ability> ladder(MythType t) { return LADDER.getOrDefault(t, List.of()); }

    /** A learnable move together with the level it is learned at. */
    public record Entry(Ability move, int level, boolean signature) {}

    private static final Map<String, List<Entry>> CACHE_ALL = new ConcurrentHashMap<>();

    /** Every move this species can ever know, with learn levels, weakest first. Never empty. */
    public static List<Entry> all(Species s) {
        return CACHE_ALL.computeIfAbsent(s.id(), k -> build(s));
    }

    private static List<Entry> build(Species s) {
        List<Entry> out = new ArrayList<>();
        Set<String> have = new HashSet<>();
        boolean big = s.rarity() == Rarity.EPIC || s.legendary();
        int[] rank = SIGNATURE_RANK_LEVELS[s.rarity().ordinal()];
        List<Ability> atk = new ArrayList<>(), sup = new ArrayList<>();
        for (Ability a : s.abilities()) {
            if (a == null || !have.add(a.id())) continue;
            if (a.kind() == AbilityKind.HEAL || a.kind() == AbilityKind.SELF_GUARD) sup.add(a); else atk.add(a);
        }
        // Epics and Legendaries learn their truly exclusive moves first, so the very first move is never one an ordinary Mythling also has
        atk.sort(Comparator.comparingInt((Ability x) -> big && ORDINARY_KIT.contains(x.id()) ? 1 : 0).thenComparingInt(Ability::power).thenComparing(Ability::id));
        for (int i = 0; i < atk.size(); i++) {
            Ability a = atk.get(i);
            int lv = big ? rank[Math.min(i, rank.length - 1)] : Math.max(i == 0 ? 1 : 2, Math.max(levelForPower(a.power()), rank[Math.min(i, rank.length - 1)] / 2));
            if (!big && i == 0) lv = 1;
            out.add(new Entry(a, lv, true));
        }
        for (Ability a : sup) out.add(new Entry(a, a.kind() == AbilityKind.HEAL ? (s.legendary() ? LEGENDARY_HEAL_LEVEL : HEAL_LEVEL)
                : (s.legendary() ? LEGENDARY_GUARD_LEVEL : GUARD_LEVEL), true));
        // type ladder: ordinary moves of the species' type up to the rarity's power cap, learned by power
        int cap = powerCap(s.rarity());
        for (Ability a : ladder(s.type())) {
            if (have.contains(a.id()) || a.kind() == AbilityKind.HEAL || a.kind() == AbilityKind.SELF_GUARD) continue;
            if (a.power() > cap) continue;
            if (big && a.power() < 50) continue;              // epics and legendaries do not fall back to starter-grade moves
            have.add(a.id());
            out.add(new Entry(a, Math.max(2, levelForPower(a.power())), false));
        }
        if (!big) for (Ability a : MoveBook.forType(s.type())) {   // extra move book: each species learns its own ~16% of its type's moves
            if (have.contains(a.id()) || a.power() > cap) continue;
            if (Math.floorMod((s.id() + ":" + a.id()).hashCode(), 100) >= 16) continue;
            have.add(a.id());
            out.add(new Entry(a, a.kind() == AbilityKind.HEAL ? HEAL_LEVEL + 6 : a.kind() == AbilityKind.SELF_GUARD ? GUARD_LEVEL + 6 : Math.max(2, levelForPower(a.power())), false));
        }
        out.sort(Comparator.comparingInt(Entry::level).thenComparingInt(e -> e.move().power()).thenComparing(e -> e.move().id()));
        return List.copyOf(out);
    }

    /** The moves known at this level, at most {@link #maxMoves}: strongest of each kind, then the best heal and guard. Attacks first, weakest to strongest. */
    private static final Map<String, List<Ability>> CACHE_MOVES = new ConcurrentHashMap<>();
    public static List<Ability> moves(Species s, int level) {
        return CACHE_MOVES.computeIfAbsent(s.id() + ":" + Math.max(1, Math.min(Levels.MAX, level)), k -> compute(s, Math.max(1, Math.min(Levels.MAX, level))));
    }
    private static List<Ability> compute(Species s, int level) {
        List<Ability> known = new ArrayList<>();
        for (Entry e : all(s)) if (e.level() <= level) known.add(e.move());
        if (known.isEmpty()) known.add(all(s).get(0).move());
        int cap = maxMoves(s.rarity());
        List<Ability> atk = new ArrayList<>(), heal = new ArrayList<>(), guard = new ArrayList<>();
        for (Ability a : known) (a.kind() == AbilityKind.HEAL ? heal : a.kind() == AbilityKind.SELF_GUARD ? guard : atk).add(a);
        Comparator<Ability> strong = Comparator.comparingInt(Ability::power).reversed().thenComparing(Ability::id);
        atk.sort(strong); heal.sort(strong); guard.sort(strong);
        int supportSlots = Math.min(heal.size() + guard.size(), cap >= 5 ? 2 : 1);
        int atkSlots = Math.min(atk.size(), cap - supportSlots);
        List<Ability> pick = new ArrayList<>();
        // one of each attack kind first (strongest), then the strongest remaining
        for (AbilityKind k : new AbilityKind[]{AbilityKind.MELEE, AbilityKind.RANGED, AbilityKind.AREA}) {
            if (pick.size() >= atkSlots) break;
            for (Ability a : atk) if (a.kind() == k) { pick.add(a); break; }
        }
        for (Ability a : atk) if (pick.size() < atkSlots && !pick.contains(a)) pick.add(a);
        pick.sort(Comparator.comparingInt(Ability::power).thenComparing(Ability::id));
        List<Ability> sup = new ArrayList<>();
        if (!heal.isEmpty() && sup.size() < supportSlots) sup.add(heal.get(0));
        if (!guard.isEmpty() && sup.size() < supportSlots) sup.add(guard.get(0));
        if (sup.size() < supportSlots && heal.size() > 1) sup.add(heal.get(1));
        List<Ability> res = new ArrayList<>(pick); res.addAll(sup);
        // spare slots (few attacks known): fill with weaker attacks left over
        for (Ability a : atk) if (res.size() < cap && !res.contains(a)) res.add(a);
        return List.copyOf(res);
    }

    /** Moves that are in the set at {@code to} but were not at {@code from}: what a level-up teaches. */
    public static List<Ability> learnedBetween(Species s, int from, int to) {
        if (to <= from) return List.of();
        List<Ability> before = moves(s, from), out = new ArrayList<>();
        for (Ability a : moves(s, to)) if (!before.contains(a)) out.add(a);
        return out;
    }

    /** Level at which this species learns this move, or -1 if it never does. */
    public static int levelOf(Species s, String abilityId) {
        for (Entry e : all(s)) if (e.move().id().equals(abilityId)) return e.level();
        return -1;
    }
}
