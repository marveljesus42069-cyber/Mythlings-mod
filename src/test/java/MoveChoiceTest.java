import dev.mythlings.core.*;
import java.util.*;

public class MoveChoiceTest {
    static void check(boolean ok, String m) { if (!ok) throw new AssertionError(m); }
    public static void main(String[] a) {
        int tested = 0;
        for (Species sp : Species.all()) {
            List<Ability> moves = new ArrayList<>(); for (String id : sp.abilityIds()) moves.add(Ability.byId(id));
            check(!moves.contains(null), sp.id() + " abilities exist");
            // cycling visits every move once and returns to AUTO
            String cur = null; Set<String> seen = new HashSet<>();
            for (int i = 0; i < moves.size(); i++) { cur = MoveChoice.next(moves, cur); check(cur != null && seen.add(cur), sp.id() + " cycle step " + i); }
            check(MoveChoice.next(moves, cur) == null, sp.id() + " cycle returns to auto");
            check(MoveChoice.next(moves, "nonsense") .equals(moves.get(0).id()), "unknown id restarts");
            // default (no choice) equals the old automatic behaviour
            for (double d : new double[]{1, 3, 8, 15}) for (double hp : new double[]{0.2, 1.0}) {
                var auto = AbilityPicker.pick(moves, id -> 0, d, hp, MythType.NORMAL);
                var none = MoveChoice.choose(moves, null, id -> 0, d, hp, MythType.NORMAL);
                check(auto.equals(none), sp.id() + " no choice = automatic");
                // a chosen move is used when usable, else we fall back (never idle when auto would act)
                for (Ability m : moves) {
                    var c = MoveChoice.choose(moves, m.id(), id -> 0, d, hp, MythType.NORMAL);
                    if (MoveChoice.usable(m, id -> 0, d, hp)) check(c.isPresent() && c.get().id().equals(m.id()), sp.id() + " uses chosen " + m.id());
                    else check(c.equals(auto), sp.id() + " falls back when " + m.id() + " unusable");
                    var cd = MoveChoice.choose(moves, m.id(), id -> id.equals(m.id()) ? 50 : 0, d, hp, MythType.NORMAL);
                    check(cd.isEmpty() || !cd.get().id().equals(m.id()), "never uses a move on cooldown");
                    tested++;
                }
            }
        }
        check(MoveChoice.label(List.of(Ability.byId("zap")), "zap").contains("Zap") && MoveChoice.label(List.of(), null).contains("Auto"), "labels");
        System.out.println("MoveChoiceTest passed (" + tested + " choices)");
    }
}
