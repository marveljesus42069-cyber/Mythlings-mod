package dev.mythlings.core;

import java.util.concurrent.ConcurrentHashMap;

/**
 * Mega / MAX versions of moves. A Mythling in a form uses "Mega X" / "MAX X": same move, new name, much stronger.
 * ids are "mega:<id>" and "max:<id>" and resolve through Ability.byId, so saved preferred moves and battle packets keep working.
 * Mega: power x1.30 (+6), area x1.25, range +1.5, cooldown x0.85, effects x1.5, heals x1.25, guards last x1.5.
 * MAX:  power x1.65 (+12), area x1.60, range +3, melee reach +1, cooldown x1.0, effects x2, heals x1.5, guards last x2.
 * Pure Java, tested by FormMovesTest.
 */
public final class FormMoves {
    private FormMoves() {}
    public static final String MEGA = "mega:", MAX = "max:";
    private static final ConcurrentHashMap<String, Ability> CACHE = new ConcurrentHashMap<>();

    public static String baseId(String id) {
        if (id == null) return "";
        return id.startsWith(MEGA) ? id.substring(MEGA.length()) : id.startsWith(MAX) ? id.substring(MAX.length()) : id;
    }
    public static boolean isBoosted(String id) { return id != null && (id.startsWith(MEGA) || id.startsWith(MAX)); }

    static Ability resolve(String id) {
        if (!isBoosted(id)) return null;
        Ability base = Ability.byId(baseId(id));
        if (base == null || isBoosted(base.id())) return null;
        return boost(base, id.startsWith(MEGA) ? FormKind.MEGA : FormKind.MAX);
    }

    public static Ability boost(Ability a, FormKind k) {
        if (a == null || k == null || isBoosted(a.id())) return a;
        return CACHE.computeIfAbsent((k == FormKind.MEGA ? MEGA : MAX) + a.id(), key -> build(a, k, key));
    }

    private static Ability build(Ability a, FormKind k, String id) {
        boolean mega = k == FormKind.MEGA;
        String name = (mega ? "Mega " : "MAX ") + a.name();
        int p = a.power(), cd = a.cooldownTicks(), fx = a.effectTicks();
        double range = a.range(), radius = a.radius();
        switch (a.kind()) {
            case MELEE, RANGED -> { p = mega ? (int) Math.round(p * 1.30) + 6 : (int) Math.round(p * 1.65) + 12;
                range += mega ? (a.kind() == AbilityKind.RANGED ? 1.5 : 0.5) : (a.kind() == AbilityKind.RANGED ? 3 : 1); if (mega) cd = (int) Math.round(cd * 0.85); }
            case AREA -> { p = mega ? (int) Math.round(p * 1.30) + 6 : (int) Math.round(p * 1.65) + 12; radius *= mega ? 1.25 : 1.60; if (mega) cd = (int) Math.round(cd * 0.85); }
            case HEAL -> { p = (int) Math.round(p * (mega ? 1.25 : 1.5)); }
            case SELF_GUARD -> { if (mega) cd = (int) Math.round(cd * 0.9); }
        }
        fx = (int) Math.round(fx * (mega ? 1.5 : 2.0));
        return new Ability(id, name, a.type(), a.kind(), p, Math.max(10, cd), range, radius, a.effect(), fx);
    }
}
