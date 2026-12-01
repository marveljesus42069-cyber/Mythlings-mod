package dev.mythlings.core;

import java.util.*;

/**
 * What the client needs to draw a turn-based battle, packed into one string so the network payload stays trivial.
 * phase: ANIMATING (buttons off, messages playing), CHOOSE (pick a move), END (battle over, screen closes).
 * Pure Java, round-trip tested by TurnBattleTest.
 */
public record BattleView(int phase, int round, Side mine, Side foe, List<Move> moves, String message, String outcome) {
    public static final int ANIMATING = 0, CHOOSE = 1, END = 2;
    public record Side(String name, String type, int level, int hp, int maxHp, String status) {}
    public record Move(String name, String type, String kind, int power, int cooldownLeft, boolean ready) {}

    private static String clean(String s) { return s == null ? "" : s.replace('|', ' ').replace(';', ' ').replace('~', ' ').replace('\n', ' '); }

    public static Side side(TurnBattle.Fighter f) {
        return new Side(f.name, f.type.name(), f.level, (int) Math.ceil(f.hp), (int) Math.ceil(f.maxHp), f.statusText());
    }
    public static List<Move> moves(TurnBattle.Fighter f) {
        List<Move> l = new ArrayList<>();
        for (Ability a : f.moves) l.add(new Move(a.name(), a.type().name(), a.kind().name(), a.power(), f.cooldownLeft(a),
                f.cooldownLeft(a) <= 0 && !(a.kind() == AbilityKind.HEAL && f.hp >= f.maxHp)));
        return l;
    }

    private static String enc(Side s) { return clean(s.name) + "," + s.type + "," + s.level + "," + s.hp + "," + s.maxHp + "," + clean(s.status).replace(',', ' '); }
    private static Side decSide(String s) {
        String[] p = s.split(",", -1);
        return new Side(p[0], p[1], Integer.parseInt(p[2]), Integer.parseInt(p[3]), Integer.parseInt(p[4]), p.length > 5 ? p[5] : "");
    }

    public String encode() {
        StringBuilder mv = new StringBuilder();
        for (Move m : moves) { if (mv.length() > 0) mv.append(';'); mv.append(clean(m.name).replace(',', ' ')).append(',').append(m.type).append(',').append(m.kind).append(',')
                .append(m.power).append(',').append(m.cooldownLeft).append(',').append(m.ready ? 1 : 0); }
        return phase + "|" + round + "|" + enc(mine) + "|" + enc(foe) + "|" + mv + "|" + clean(message) + "|" + clean(outcome);
    }

    public static BattleView decode(String s) {
        String[] p = s.split("\\|", -1);
        List<Move> mv = new ArrayList<>();
        if (!p[4].isEmpty()) for (String m : p[4].split(";")) {
            String[] q = m.split(",", -1);
            mv.add(new Move(q[0], q[1], q[2], Integer.parseInt(q[3]), Integer.parseInt(q[4]), q[5].equals("1")));
        }
        return new BattleView(Integer.parseInt(p[0]), Integer.parseInt(p[1]), decSide(p[2]), decSide(p[3]), mv, p[5], p[6]);
    }
}
