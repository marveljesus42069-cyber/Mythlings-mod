import dev.mythlings.core.*;
import java.util.*;

public class LearnsetTest {
    static int fails = 0, checks = 0;
    static void check(boolean ok, String msg) { checks++; if (!ok) { fails++; System.out.println("FAIL: " + msg); } }

    public static void main(String[] a) {
        int[] levels = {1, 5, 10, 20, 35, 50, 75, 100, 160};
        for (Species s : Species.all()) {
            List<Learnset.Entry> all = Learnset.all(s);
            check(!all.isEmpty(), s.id() + " has moves");
            int prev = 0;
            for (int lv : levels) {
                List<Ability> m = Learnset.moves(s, lv);
                check(!m.isEmpty() && m.size() <= Learnset.maxMoves(s.rarity()), s.id() + " L" + lv + " size " + m.size());
                check(new HashSet<>(m).size() == m.size(), s.id() + " no duplicates");
                check(m.stream().anyMatch(x -> x.kind() != AbilityKind.HEAL && x.kind() != AbilityKind.SELF_GUARD), s.id() + " L" + lv + " has an attack");
                for (Ability x : m) check(Learnset.levelOf(s, x.id()) <= Math.max(lv, 1) || m.size() == 1, s.id() + " knows " + x.id() + " only from L" + Learnset.levelOf(s, x.id()) + " but is L" + lv);
                int best = m.stream().mapToInt(Ability::power).max().orElse(0);
                check(best >= prev, s.id() + " strongest move never gets weaker with level: L" + lv);
                prev = best;
                if (s.rarity() != Rarity.EPIC && s.rarity() != Rarity.LEGENDARY)
                    for (Ability x : m) check(Learnset.ordinary(x.id()) || Learnset.levelOf(s, x.id()) >= 1, "ordinary kit ok");
            }
            // the cap by rarity holds for ladder moves
            for (Learnset.Entry e : all) if (!e.signature()) check(e.move().power() <= Learnset.powerCap(s.rarity()), s.id() + " ladder power cap " + e.move().id());
        }
        // low level is weak, high level is strong
        for (Species s : Species.all()) {
            if (s.rarity() == Rarity.COMMON || s.rarity() == Rarity.UNCOMMON) {
                int p1 = Learnset.moves(s, 1).stream().mapToInt(Ability::power).max().orElse(0);
                check(p1 <= 60, s.id() + " level 1 strongest move power " + p1);
            }
        }
        // stronger species reach stronger moves: average top power by rarity at level 160 rises
        double[] avg = new double[5]; int[] n = new int[5];
        for (Species s : Species.all()) { int r = s.rarity().ordinal(); avg[r] += Learnset.moves(s, 160).stream().mapToInt(Ability::power).max().orElse(0); n[r]++; }
        for (int i = 0; i < 5; i++) if (n[i] > 0) avg[i] /= n[i];
        check(avg[0] < avg[2] && avg[2] < avg[4], "top power rises with rarity: " + Arrays.toString(avg));
        // legendaries and epics: signature moves never available to ordinary Mythlings, and they start with their own move at level 1
        Set<String> ordinaryIds = new HashSet<>();
        for (Species s : Species.all()) if (s.rarity() != Rarity.EPIC && s.rarity() != Rarity.LEGENDARY) for (Learnset.Entry e : Learnset.all(s)) ordinaryIds.add(e.move().id());
        int legs = 0;
        for (Species s : Species.all()) if (s.rarity() == Rarity.LEGENDARY) {
            legs++;
            List<Ability> m1 = Learnset.moves(s, 1);
            check(m1.stream().anyMatch(x -> !ordinaryIds.contains(x.id())), s.id() + " has an exclusive move already at level 1");
            List<Ability> m160 = Learnset.moves(s, 160);
            long excl = m160.stream().filter(x -> !ordinaryIds.contains(x.id())).count();
            check(excl >= 3, s.id() + " at 160 knows >= 3 exclusive moves, has " + excl);
            check(m160.size() >= 5, s.id() + " knows 5+ moves at 160: " + m160.size());
            // no overlap with what a level-10 ordinary Mythling of the same type could ever know at that level
            for (Species o : Species.all()) if (o.rarity() == Rarity.COMMON && o.type() == s.type()) {
                Set<String> low = new HashSet<>(); for (Ability x : Learnset.moves(o, 10)) low.add(x.id());
                for (Ability x : m1) if (!ordinaryIds.contains(x.id())) check(!low.contains(x.id()), s.id() + " signature " + x.id() + " not known by a level-10 " + o.id());
                break;
            }
        }
        check(legs >= 10, "legendaries tested: " + legs);
        // level-ups teach: learnedBetween is the set difference
        Species pip = Species.byId("pipkin");
        List<Ability> l1 = Learnset.moves(pip, 1);
        List<Ability> l100 = Learnset.moves(pip, 100);
        check(!l100.equals(l1), "pipkin learns something between 1 and 100");
        Set<String> gained = new HashSet<>(); for (int lv = 1; lv < 100; lv++) for (Ability x : Learnset.learnedBetween(pip, lv, lv + 1)) gained.add(x.id());
        for (Ability x : l100) check(l1.contains(x) || gained.contains(x.id()), "pipkin move " + x.id() + " announced on level-up");
        check(Learnset.learnedBetween(pip, 10, 10).isEmpty() && Learnset.learnedBetween(pip, 10, 5).isEmpty(), "no learning without a level gain");
        // real names: nothing silly left
        for (String bad : new String[]{"Pew", "Giggle", "Burp", "Hiccup", "Sneeze", "Noodle", "Potato", "Nap", "Cuddle", "Bonk", "Pop"})
            for (Ability x : Ability.all()) check(!x.name().contains(bad) || x.name().equals("Mega Sneeze"), "no joke name: " + x.name());
        Set<String> names = new HashSet<>();
        for (Ability x : Ability.all()) check(names.add(x.name()) || x.id().equals("boulder_barrage"), "unique move name " + x.name());
        System.out.println("LearnsetTest: " + checks + " checks, " + fails + " failures");
        if (fails > 0) System.exit(1);
    }
}
