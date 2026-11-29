import dev.mythlings.core.*;
import java.util.*;

public class SpawnDirectorTest {
    static int fails = 0;
    static void check(boolean c, String m) { if (!c) { fails++; System.out.println("FAIL " + m); } }
    public static void main(String[] a) {
        List<Habitat.Rule> all = Habitat.allRules().stream().filter(SpawnDirector::spawnerHandles).toList();
        check(all.size() > 300, "the spawner handles most species: " + all.size());
        Random rnd = new Random(7);
        Map<Rarity, Integer> got = new EnumMap<>(Rarity.class);
        for (int i = 0; i < 20000; i++) { var r = SpawnDirector.pick(all, rnd); check(r.isPresent(), "pick"); got.merge(r.get().species().rarity(), 1, Integer::sum); }
        check(got.getOrDefault(Rarity.COMMON, 0) > got.getOrDefault(Rarity.RARE, 0), "commons spawn more than rares");
        check(got.getOrDefault(Rarity.LEGENDARY, 0) == 0, "legendaries never spawn from the spawner");
        check(SpawnDirector.pick(List.of(), rnd).isEmpty(), "empty candidates");
        check(SpawnDirector.wantsMore(0) && !SpawnDirector.wantsMore(SpawnDirector.CAP), "cap");
        for (var r : all) { int g = SpawnDirector.groupSize(r, SpawnDirector.CAP - 1, rnd); check(g == 1, "room-limited group"); int g2 = SpawnDirector.groupSize(r, 0, rnd); check(g2 >= 1 && g2 <= Math.max(1, r.maxGroup()), "group in range"); }
        check(SpawnDirector.MIN_DIST < SpawnDirector.MAX_DIST && SpawnDirector.MAX_DIST < SpawnDirector.CAP_RADIUS, "distances");
        if (fails > 0) { System.out.println("SpawnDirectorTest FAILED: " + fails); System.exit(1); }
        System.out.println("SpawnDirectorTest passed.");
    }
}
