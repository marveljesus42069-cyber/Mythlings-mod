package dev.mythlings.core;

import java.util.List;

/**
 * Party rules: how many of a trainer's Mythlings may be out at once, and which move choices are valid.
 * Pure Java (unit tested by PartyRulesTest). The server asks this class; the UI uses the same numbers.
 */
public final class PartyRules {
    private PartyRules() {}

    /** At most this many of one player's Mythlings may be out in the world at the same time. */
    public static final int MAX_OUT = 2;

    public static boolean canSendOut(int currentlyOut) { return currentlyOut < MAX_OUT; }

    public static String fullMessage() {
        return "You already have " + MAX_OUT + " Mythlings out. Recall one first (/party).";
    }

    /** The move id to store for a UI pick: the id if the species really has that move, else null (= Auto). */
    public static String validMove(List<Ability> moves, String picked) {
        if (picked == null || picked.isEmpty()) return null;
        for (Ability a : moves) if (a != null && a.id().equals(picked)) return picked;
        return null;
    }

    /** Label for a move button, e.g. "Zap (Spark, power 40)" - the UI shows this and marks the chosen one. */
    public static String moveLabel(Ability a) {
        return a.name() + " (" + a.type().name().charAt(0) + a.type().name().substring(1).toLowerCase() + ", " + a.kind().name().toLowerCase() + ", pwr " + a.power() + ")";
    }
}
