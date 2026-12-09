package dev.mythlings.core;

/** Weather and status-combo modifiers for turn-based battles (pure logic). */
public final class BattleField {
    private BattleField() {}
    public enum Weather { CLEAR, RAIN, STORM }

    public static Weather of(boolean raining, boolean thundering) { return thundering ? Weather.STORM : raining ? Weather.RAIN : Weather.CLEAR; }

    /** Damage multiplier for a move of the given type under the weather. */
    public static double weatherMult(Weather w, MythType t) {
        return switch (w) {
            case CLEAR -> 1.0;
            case RAIN -> t == MythType.TIDE ? 1.25 : t == MythType.SPARK ? 1.1 : t == MythType.FLAME ? 0.75 : 1.0;
            case STORM -> t == MythType.SPARK ? 1.4 : t == MythType.GALE ? 1.2 : t == MythType.FLAME ? 0.7 : 1.0;
        };
    }

    /** Status combos on the target: Withered (poison+weak) and Dazed (blind+slow) take +25% damage. */
    public static double comboMult(boolean poison, boolean weak, boolean blind, boolean slow) {
        double m = 1.0;
        if (poison && weak) m *= 1.25;
        if (blind && slow) m *= 1.25;
        return m;
    }
}
