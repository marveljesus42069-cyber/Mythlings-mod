package dev.mythlings.core;

import static dev.mythlings.core.MythType.*;
import java.util.*;

/** Attacker type -> defender types. Multipliers: 2.0 strong, 0.5 weak, 0 immune. */
public final class TypeChart {
    private static final Map<MythType, Set<MythType>> STRONG = new EnumMap<>(MythType.class);
    private static final Map<MythType, Set<MythType>> WEAK = new EnumMap<>(MythType.class);
    private static final Map<MythType, Set<MythType>> IMMUNE = new EnumMap<>(MythType.class);

    private static void row(MythType a, Set<MythType> strong, Set<MythType> weak, Set<MythType> immune) {
        STRONG.put(a, strong); WEAK.put(a, weak); IMMUNE.put(a, immune);
    }
    private static Set<MythType> s(MythType... t) { return t.length == 0 ? EnumSet.noneOf(MythType.class) : EnumSet.copyOf(Arrays.asList(t)); }

    static {
        row(NORMAL,  s(),                       s(STONE, GEAR),                 s(SHADE));
        row(FLAME,   s(GROVE, FROST, GEAR),     s(TIDE, STONE, FLAME),          s());
        row(TIDE,    s(FLAME, STONE),           s(GROVE, SPARK, TIDE),          s());
        row(GROVE,   s(TIDE, STONE, SPARK),     s(FLAME, VENOM, GALE, GROVE),   s());
        row(SPARK,   s(TIDE, GALE, GEAR),       s(GROVE, STONE, SPARK),         s());
        row(FROST,   s(GROVE, GALE, STONE),     s(FLAME, TIDE, GEAR, FROST),    s());
        row(GALE,    s(GROVE, VENOM),           s(SPARK, STONE, GEAR),          s());
        row(STONE,   s(FLAME, FROST, GALE),     s(GROVE, GEAR, TIDE),           s(SPARK));
        row(VENOM,   s(GROVE, RADIANT),         s(STONE, SHADE, VENOM),         s(GEAR));
        row(SHADE,   s(RADIANT, VENOM),         s(NORMAL, SHADE),               s());
        row(RADIANT, s(SHADE, FROST),           s(FLAME, GEAR, RADIANT),        s());
        row(GEAR,    s(FROST, STONE, RADIANT),  s(FLAME, TIDE, SPARK),          s());
    }

    public static double multiplier(MythType attacker, MythType... defenders) {
        double m = 1.0;
        for (MythType d : defenders) {
            if (d == null) continue;
            if (IMMUNE.get(attacker).contains(d)) return 0.0;
            if (STRONG.get(attacker).contains(d)) m *= 2.0;
            else if (WEAK.get(attacker).contains(d)) m *= 0.5;
        }
        return m;
    }
    private TypeChart() {}
}
