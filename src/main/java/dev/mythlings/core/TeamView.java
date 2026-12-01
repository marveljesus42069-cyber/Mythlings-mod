package dev.mythlings.core;

import java.util.*;

/**
 * What the client needs to draw a team battle (1 or 2 Mythlings on the field, a bench, orbs to throw), packed into one string.
 * phase: ANIMATING (messages playing), CHOOSE (pick for field slot {@code turnSlot}), END. Pure Java, round-trip tested by TeamBattleTest.
 */
public record TeamView(int phase, int round, int turnSlot, List<Side> field, Side foe, List<Move> moves, List<Side> bench,
                       int[] orbs, String message, String outcome) {
    public static final int ANIMATING = 0, CHOOSE = 1, END = 2;
    public record Side(String name, String type, int level, int hp, int maxHp, String status) {
        public boolean empty() { return name.isEmpty(); }
        public boolean alive() { return hp > 0 && !empty(); }
    }
    public record Move(String name, String type, String kind, int power, int cooldownLeft, boolean ready) {}
    public static final Side EMPTY = new Side("", "NORMAL", 1, 0, 1, "");

    private static String clean(String s) { return s == null ? "" : s.replace('|', ' ').replace(';', ' ').replace('~', ' ').replace('\n', ' ').replace('^', ' '); }

    public static Side side(TurnBattle.Fighter f) {
        if (f == null) return EMPTY;
        return new Side(f.name, f.type.name(), f.level, (int) Math.ceil(f.hp), (int) Math.ceil(f.maxHp), f.statusText());
    }
    public static List<Move> moves(TurnBattle.Fighter f) {
        List<Move> l = new ArrayList<>();
        if (f == null) return l;
        for (Ability a : f.moves) l.add(new Move(a.name(), a.type().name(), a.kind().name(), a.power(), f.cooldownLeft(a),
                f.cooldownLeft(a) <= 0 && !(a.kind() == AbilityKind.HEAL && f.hp >= f.maxHp)));
        return l;
    }

    private static String enc(Side s) { return clean(s.name).replace(',', ' ') + "," + s.type + "," + s.level + "," + s.hp + "," + s.maxHp + "," + clean(s.status).replace(',', ' '); }
    private static Side decSide(String s) {
        String[] p = s.split(",", -1);
        return new Side(p[0], p[1], Integer.parseInt(p[2]), Integer.parseInt(p[3]), Integer.parseInt(p[4]), p.length > 5 ? p[5] : "");
    }

    public String encode() {
        StringBuilder fs = new StringBuilder(), mv = new StringBuilder(), bn = new StringBuilder(), ob = new StringBuilder();
        for (Side s : field) { if (fs.length() > 0) fs.append(';'); fs.append(enc(s)); }
        for (Move m : moves) { if (mv.length() > 0) mv.append(';'); mv.append(clean(m.name).replace(',', ' ')).append(',').append(m.type).append(',').append(m.kind).append(',')
                .append(m.power).append(',').append(m.cooldownLeft).append(',').append(m.ready ? 1 : 0); }
        for (Side s : bench) { if (bn.length() > 0) bn.append(';'); bn.append(enc(s)); }
        for (int i = 0; i < orbs.length; i++) { if (i > 0) ob.append(','); ob.append(orbs[i]); }
        return phase + "|" + round + "|" + turnSlot + "|" + fs + "|" + enc(foe) + "|" + mv + "|" + bn + "|" + ob + "|" + clean(message) + "|" + clean(outcome);
    }

    public static TeamView decode(String s) {
        String[] p = s.split("\\|", -1);
        List<Side> f = new ArrayList<>(), b = new ArrayList<>();
        if (!p[3].isEmpty()) for (String x : p[3].split(";")) f.add(decSide(x));
        List<Move> mv = new ArrayList<>();
        if (!p[5].isEmpty()) for (String m : p[5].split(";")) {
            String[] q = m.split(",", -1);
            mv.add(new Move(q[0], q[1], q[2], Integer.parseInt(q[3]), Integer.parseInt(q[4]), q[5].equals("1")));
        }
        if (!p[6].isEmpty()) for (String x : p[6].split(";")) b.add(decSide(x));
        String[] os = p[7].isEmpty() ? new String[0] : p[7].split(",");
        int[] orbs = new int[os.length];
        for (int i = 0; i < os.length; i++) orbs[i] = Integer.parseInt(os[i]);
        return new TeamView(Integer.parseInt(p[0]), Integer.parseInt(p[1]), Integer.parseInt(p[2]), f, decSide(p[4]), mv, b, orbs, p[8], p[9]);
    }
}
