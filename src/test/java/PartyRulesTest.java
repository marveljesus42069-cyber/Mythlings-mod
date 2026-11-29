import dev.mythlings.core.*;
import java.util.*;

public class PartyRulesTest {
    static void check(boolean ok, String m) { if (!ok) throw new AssertionError(m); }
    public static void main(String[] a) {
        check(PartyRules.MAX_OUT == 2, "max two out");
        check(PartyRules.canSendOut(0) && PartyRules.canSendOut(1), "0 and 1 out: can send another");
        check(!PartyRules.canSendOut(2) && !PartyRules.canSendOut(5), "2 out: full");
        int n = 0;
        for (Species s : Species.all()) {
            List<Ability> moves = s.abilities();
            check(PartyRules.validMove(moves, null) == null, s.id() + " null = auto");
            check(PartyRules.validMove(moves, "") == null, s.id() + " empty = auto");
            check(PartyRules.validMove(moves, "definitely_not_a_move") == null, s.id() + " bad id = auto");
            for (Ability m : moves) {
                check(m.id().equals(PartyRules.validMove(moves, m.id())), s.id() + " keeps own move " + m.id());
                check(!PartyRules.moveLabel(m).isEmpty(), "label " + m.id());
            }
            n++;
        }
        System.out.println("PartyRulesTest ok: " + n + " species");
    }
}
