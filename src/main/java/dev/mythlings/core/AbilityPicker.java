package dev.mythlings.core;

import java.util.*;
import java.util.function.ToIntFunction;

/** Combat decision logic: which ability to use right now. Pure, so it is unit tested. */
public final class AbilityPicker {
    public static Optional<Ability> pick(List<Ability> abilities, ToIntFunction<String> cooldownLeft,
                                         double distance, double selfHpFraction, MythType... targetTypes) {
        Ability best = null; double bestScore = 0;
        for (Ability a : abilities) {
            if (cooldownLeft.applyAsInt(a.id()) > 0) continue;
            double mult = TypeChart.multiplier(a.type(), targetTypes);
            double score = switch (a.kind()) {
                case HEAL -> selfHpFraction < 0.45 ? 500 : -1;
                case SELF_GUARD -> (selfHpFraction < 0.8 && distance < 10) ? 120 : -1;
                case AREA -> distance <= a.radius() ? a.power() * mult * 1.3 : -1;
                case MELEE, RANGED -> distance <= a.range() ? a.power() * mult : -1;
            };
            if (score > bestScore) { best = a; bestScore = score; }
        }
        return Optional.ofNullable(best);
    }
    private AbilityPicker() {}
}
