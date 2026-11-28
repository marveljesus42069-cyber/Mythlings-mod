import dev.mythlings.core.*;
import java.util.*;
public class CombatTest {
    static void check(boolean ok, String m) { if (!ok) throw new AssertionError(m); System.out.println("ok  " + m); }
    public static void main(String[] a) {
        Species pip = Species.byId("pipkin"), aur = Species.byId("auralith");
        double common = DamageCalc.damage(40, pip.attack(), 50, 1.0, false, false);
        double legend = DamageCalc.damage(100, aur.attack(), 50, 1.0, false, false);
        check(common >= 1 && common < 5, "common tackle small (" + common + ")");
        check(legend > common * 3 && legend < 20, "legendary hits hard but not absurd (" + legend + ")");
        check(DamageCalc.damage(50, 50, 50, 2.0, false, false) > DamageCalc.damage(50, 50, 50, 1.0, false, false), "type advantage");
        check(DamageCalc.damage(50, 50, 50, 0.0, false, false) == 0, "immune = 0");
        check(DamageCalc.damage(50, 50, 50, 1.0, true, false) > DamageCalc.damage(50, 50, 50, 1.0, false, false), "shiny stronger");

        check(Ability.byId("radiant_nova") != null, "ability lookup");
        for (Species s : Species.all()) {
            check(!s.abilities().isEmpty() && !s.abilities().contains(null), "abilities valid: " + s.id());
        }
        List<Ability> abs = aur.abilities();
        Map<String,Integer> cd = new HashMap<>();
        var far = AbilityPicker.pick(abs, k -> cd.getOrDefault(k, 0), 12, 1.0, MythType.NORMAL);
        check(far.isPresent() && far.get().id().equals("dawnbeam"), "legendary uses beam at range");
        var near = AbilityPicker.pick(abs, k -> cd.getOrDefault(k, 0), 3, 1.0, MythType.NORMAL);
        check(near.isPresent() && near.get().id().equals("radiant_nova"), "legendary uses nova up close");
        cd.put("radiant_nova", 50);
        var near2 = AbilityPicker.pick(abs, k -> cd.getOrDefault(k, 0), 3, 1.0, MythType.NORMAL);
        check(near2.isPresent() && near2.get().id().equals("dawnbeam"), "cooldown respected");
        var low = AbilityPicker.pick(abs, k -> cd.getOrDefault(k, 0), 3, 0.2, MythType.NORMAL);
        check(low.isPresent() && low.get().id().equals("dawn_mend"), "heals when low");
        var none = AbilityPicker.pick(pip.abilities(), k -> 0, 30, 1.0, MythType.NORMAL);
        check(none.isEmpty(), "nothing in range");
        var sno = Species.byId("snorbo");
        var vsFlame = AbilityPicker.pick(sno.abilities(), k -> 0, 2.0, 1.0, MythType.FLAME);
        check(vsFlame.isPresent() && vsFlame.get().type() == MythType.TIDE, "type advantage drives choice (picks a TIDE move vs FLAME, not tackle)");
        check(Species.byId("murgle").temperament().hostile && !Species.byId("pipkin").temperament().hostile, "temperaments");
        System.out.println("COMBAT PASSED");
    }
}
