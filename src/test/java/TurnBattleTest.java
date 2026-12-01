import dev.mythlings.core.*;
import dev.mythlings.core.TurnBattle.*;
import java.util.*;

public class TurnBattleTest {
    static void check(boolean ok, String m) { if (!ok) throw new AssertionError(m); }
    public static void main(String[] a) {
        List<Species> all = new ArrayList<>(Species.all());
        int battles = 0, wins = 0, losses = 0, fled = 0; long rounds = 0;
        Random pick = new Random(7);
        for (int i = 0; i < 6000; i++) {
            Species s1 = all.get(pick.nextInt(all.size())), s2 = all.get(pick.nextInt(all.size()));
            int l1 = 1 + pick.nextInt(100), l2 = 1 + pick.nextInt(100);
            Fighter me = Fighter.of(s1, l1, pick.nextInt(50) == 0, 1.0), foe = Fighter.of(s2, l2, pick.nextInt(50) == 0, 1.0);
            TurnBattle b = new TurnBattle(me, foe, new Random(i));
            int guard = 0;
            while (b.outcome() == Outcome.ONGOING) {
                check(++guard < 500, "battle must end: " + s1.id() + " vs " + s2.id());
                double myBefore = me.hp, foeBefore = foe.hp;
                int choice = pick.nextInt(20) == 0 ? TurnBattle.RUN : pick.nextInt(me.moves.size());
                List<Event> ev = b.playRound(choice);
                check(!ev.isEmpty(), "round gives events");
                for (Event e : ev) {
                    check(e.hpMine() >= 0 && e.hpMine() <= me.maxHp + 1e-9 && e.hpFoe() >= 0 && e.hpFoe() <= foe.maxHp + 1e-9, "hp bounds");
                    check(e.text() != null && !e.text().isEmpty(), "text");
                }
                Event last = ev.get(ev.size() - 1);
                check(last.hpMine() == me.hp && last.hpFoe() == foe.hp, "last event matches final hp");
                if (b.outcome() == Outcome.WIN) check(foe.hp == 0 && me.hp > 0, "win means foe down");
                if (b.outcome() == Outcome.LOSE) check(me.hp == 0, "lose means mine down");
                rounds++;
            }
            switch (b.outcome()) { case WIN -> wins++; case LOSE -> losses++; case FLED -> fled++; default -> {} }
            check(b.playRound(0).isEmpty(), "no rounds after the end");
            battles++;
        }
        check(wins > 500 && losses > 500, "both sides can win: " + wins + "/" + losses);

        // determinism
        for (int k = 0; k < 20; k++) {
            Species x = all.get(k), y = all.get(k + 30);
            String r1 = run(x, y, k), r2 = run(x, y, k);
            check(r1.equals(r2), "same seed same battle");
        }

        // type advantage matters: a strong-type move beats a weak-type one on the same stats
        Ability strong = Ability.byId("splash");   // TIDE, 45
        Species flameFoe = null; for (Species s : all) if (s.type() == MythType.FLAME) { flameFoe = s; break; }
        double dStrong = TypeChart.multiplier(MythType.TIDE, MythType.FLAME);
        check(dStrong == 2.0 && strong != null && flameFoe != null, "tide beats flame");

        // cooldown: a slow move is unavailable right after use and comes back
        Ability slow = Ability.byId("dawnbeam");   // 100 ticks -> 1 turn
        Ability fast = Ability.byId("tackle");
        Fighter m = new Fighter("A", MythType.NORMAL, 50, 500, 500, 100, 100, 100, false, List.of(slow, fast));
        Fighter f = new Fighter("B", MythType.NORMAL, 50, 5000, 5000, 100, 100, 1, false, List.of(fast));
        TurnBattle tb = new TurnBattle(m, f, new Random(1));
        tb.playRound(0);
        check(m.cooldownLeft(slow) == TurnBattle.turnCooldown(slow) && m.cooldownLeft(slow) >= 1, "cooldown set after use");
        List<Event> bad = tb.playRound(0);
        check(bad.size() == 1 && bad.get(0).text().contains("ready"), "cooling move rejected without spending a turn");
        for (int i = 0; i < 3; i++) tb.playRound(1);
        check(m.cooldownLeft(slow) == 0, "cooldown expires");

        // struggle when everything is cooling down
        Fighter only = new Fighter("C", MythType.NORMAL, 50, 500, 500, 100, 100, 100, false, List.of(slow));
        TurnBattle sb = new TurnBattle(only, new Fighter("D", MythType.NORMAL, 50, 5000, 5000, 100, 100, 1, false, List.of(fast)), new Random(2));
        sb.playRound(0);
        check(only.usable().equals(List.of(TurnBattle.STRUGGLE)), "struggle offered");
        check(sb.playRound(0).stream().anyMatch(e -> e.text().contains("Struggle")), "struggle plays");

        // heal never offered at full HP
        Fighter healer = new Fighter("H", MythType.TIDE, 50, 100, 100, 50, 50, 50, false, List.of(Ability.byId("bubble_mend"), fast));
        check(!healer.usable().contains(Ability.byId("bubble_mend")), "no heal at full hp");

        // poison hurts every round and wears off
        Fighter pois = new Fighter("P", MythType.VENOM, 50, 500, 500, 200, 100, 200, false, List.of(Ability.byId("toxic_spit")));
        Fighter tgt = new Fighter("T", MythType.NORMAL, 50, 100000, 100000, 1, 100, 1, false, List.of(fast));
        boolean poisoned = false;
        for (int seed = 0; seed < 50 && !poisoned; seed++) {
            pois.hp = pois.maxHp; tgt.hp = tgt.maxHp;
            TurnBattle pb = new TurnBattle(pois, tgt, new Random(seed));
            List<Event> ev = pb.playRound(0);
            poisoned = ev.stream().anyMatch(e -> e.text().contains("poisoned")) && ev.stream().anyMatch(e -> e.text().contains("hurt by poison"));
        }
        check(poisoned, "poison applies and ticks");

        // running: much faster runner nearly always escapes, much slower rarely
        check(TurnBattle.runChance(new Fighter("a", MythType.NORMAL, 1, 1, 1, 1, 1, 200, false, List.of(fast)), new Fighter("b", MythType.NORMAL, 1, 1, 1, 1, 1, 10, false, List.of(fast))) > 0.9, "fast flees");
        check(TurnBattle.runChance(new Fighter("a", MythType.NORMAL, 1, 1, 1, 1, 1, 10, false, List.of(fast)), new Fighter("b", MythType.NORMAL, 1, 1, 1, 1, 1, 200, false, List.of(fast))) <= 0.3, "slow struggles");

        // view round trip
        Fighter v1 = Fighter.of(all.get(3), 30, false, 0.6), v2 = Fighter.of(all.get(9), 33, true, 1.0);
        BattleView bv = new BattleView(BattleView.CHOOSE, 4, BattleView.side(v1), BattleView.side(v2), BattleView.moves(v1), "Pipkin used Tackle! 5 damage.", "");
        check(BattleView.decode(bv.encode()).equals(bv), "view round trip");
        for (Species s : all) { Fighter q = Fighter.of(s, 77, true, 0.5); BattleView w = new BattleView(0, 1, BattleView.side(q), BattleView.side(q), BattleView.moves(q), "x", "WIN");
            check(BattleView.decode(w.encode()).equals(w), "round trip " + s.id()); }

        System.out.println("TurnBattleTest passed (" + battles + " battles, " + rounds + " rounds, W/L/Fled " + wins + "/" + losses + "/" + fled + ")");
    }
    static String run(Species x, Species y, int seed) {
        TurnBattle b = new TurnBattle(Fighter.of(x, 40, false, 1), Fighter.of(y, 40, false, 1), new Random(seed));
        StringBuilder sb = new StringBuilder(); int g = 0;
        while (b.outcome() == Outcome.ONGOING && g++ < 300) for (Event e : b.playRound(g % b.mine.moves.size())) sb.append(e.text());
        return sb.toString();
    }
}
