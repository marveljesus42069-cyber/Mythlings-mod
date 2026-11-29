package dev.mythlings.core;

import java.util.*;
import java.util.function.ToIntFunction;

/**
 * Optional manual move choice. A Mythling fights on its own by default (AUTO). The owner can pick ONE preferred move: the Mythling then
 * uses it whenever it is off cooldown and its target is in reach, and otherwise falls back to the normal automatic choice, so it never
 * stands idle because the owner picked a slow move. Pure Java (unit tested by MoveChoiceTest).
 */
public final class MoveChoice {
    private MoveChoice() {}

    /** The next choice when the owner cycles: AUTO (null) -> move 1 -> move 2 -> ... -> AUTO. Unknown current ids restart at the first move. */
    public static String next(List<Ability> moves, String current) {
        if (moves.isEmpty()) return null;
        if (current == null || current.isEmpty()) return moves.get(0).id();
        for (int i = 0; i < moves.size(); i++)
            if (moves.get(i).id().equals(current)) return i + 1 < moves.size() ? moves.get(i + 1).id() : null;
        return moves.get(0).id();
    }

    /** True if the move can be used right now against a target at {@code distance}. */
    public static boolean usable(Ability a, ToIntFunction<String> cooldownLeft, double distance, double selfHpFraction) {
        if (cooldownLeft.applyAsInt(a.id()) > 0) return false;
        return switch (a.kind()) {
            case HEAL -> selfHpFraction < 1.0;
            case SELF_GUARD -> true;
            case AREA -> distance <= a.radius();
            case MELEE, RANGED -> distance <= a.range();
        };
    }

    /** The ability to use: the preferred move if it is usable, otherwise the automatic pick. */
    public static Optional<Ability> choose(List<Ability> moves, String preferred, ToIntFunction<String> cooldownLeft,
                                           double distance, double selfHpFraction, MythType... targetTypes) {
        if (preferred != null && !preferred.isEmpty())
            for (Ability a : moves) if (a.id().equals(preferred) && usable(a, cooldownLeft, distance, selfHpFraction)) return Optional.of(a);
        return AbilityPicker.pick(moves, cooldownLeft, distance, selfHpFraction, targetTypes);
    }

    /** Text for the action bar, e.g. "Move: Zap (manual)" or "Move: Auto". */
    public static String label(List<Ability> moves, String current) {
        if (current != null) for (Ability a : moves) if (a.id().equals(current)) return "Move: " + a.name() + " (your choice - sneak + empty hand to change)";
        return "Move: Auto (it picks the best move)";
    }
}
