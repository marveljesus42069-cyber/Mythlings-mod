import dev.mythlings.core.FightTactics;
import dev.mythlings.core.FightTactics.*;
import java.util.*;

public class FightTacticsTest {
    static int fails = 0;
    static void check(boolean c, String m) { if (!c) { fails++; System.out.println("FAIL " + m); } }
    public static void main(String[] a) {
        check(FightTactics.stance(0.9, true, true, 5, true) == Stance.ATTACK, "healthy attacks");
        check(FightTactics.stance(0.3, true, true, 5, true) == Stance.HEAL, "low hp heals first");
        check(FightTactics.stance(0.3, false, true, 5, true) == Stance.GUARD, "low hp guards when adjacent");
        check(FightTactics.stance(0.3, false, true, 5, false) == Stance.ATTACK, "no guard when nobody is adjacent");
        check(FightTactics.stance(0.1, false, false, 8, true) == Stance.RETREAT, "very low retreats to a near owner");
        check(FightTactics.stance(0.1, false, false, 30, true) == Stance.ATTACK, "no retreat without an owner nearby");

        Foe threat = new Foe("zombie", 6, 1.0, true, false, false, 2);
        Foe near = new Foe("spider", 2, 1.0, false, false, false, 2);
        Foe weak = new Foe("husk", 8, 0.1, false, false, false, 2);
        check(FightTactics.pickTarget(List.of(near, threat)).get() == threat, "owner's attacker beats nearer foe");
        check(FightTactics.pickTarget(List.of(near, weak)).get() == weak, "weak foe in reach beats a healthy near one");
        check(FightTactics.pickTarget(List.of(near, new Foe("far", 30, 0.1, false, false, false, 2))).get() == near, "very far weak foe loses to a near one");
        check(FightTactics.priority(new Foe("a", 5, 0.1, false, false, false, 2)) > FightTactics.priority(new Foe("a", 5, 1.0, false, false, false, 2)), "weak foe is more urgent");
        check(FightTactics.pickTarget(List.of()).isEmpty(), "no foes, no target");
        Foe t1 = new Foe("b", 4, 1, false, false, false, 1), t2 = new Foe("a", 4, 1, false, false, false, 1);
        check(FightTactics.pickTarget(List.of(t1, t2)).get().equals(t2) && FightTactics.pickTarget(List.of(t2, t1)).get().equals(t2), "ties are deterministic");

        List<double[]> allies = List.of(new double[]{10, 0});
        check(FightTactics.friendlyFireRisk(0, 0, 9, 1, 3, allies), "area on target next to ally is risky");
        check(!FightTactics.friendlyFireRisk(0, 0, 0, 9, 3, allies), "area far from ally is safe");
        check(FightTactics.friendlyFireRisk(0, 0, 20, 0, 0, allies), "ranged line through ally is risky");
        check(!FightTactics.friendlyFireRisk(0, 0, 0, 20, 0, allies), "ranged line away from ally is safe");

        for (int n = 1; n <= 8; n++) {
            int c = 0; for (int s = 0; s < n; s++) if (FightTactics.commit(s, n, false, 1.0)) c++;
            check(c >= 1 && c <= (n + 1) / 2, "commit count for n=" + n + " is " + c);
        }
        check(!FightTactics.commit(0, 3, true, 1.0) && !FightTactics.commit(0, 3, false, 0.2), "ranged and weak hold back");
        System.out.println(fails == 0 ? "FightTacticsTest passed" : fails + " FAILURES");
        if (fails > 0) System.exit(1);
    }
}
