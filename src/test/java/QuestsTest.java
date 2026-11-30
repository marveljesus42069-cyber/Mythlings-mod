import dev.mythlings.core.*;
import java.util.*;
public class QuestsTest {
    static void check(boolean ok, String m) { if (!ok) throw new AssertionError(m); }
    public static void main(String[] a) {
        Set<String> ids = new HashSet<>();
        for (Quests.Quest q : Quests.all()) {
            check(ids.add(q.id()), "dup id " + q.id());
            check(Quests.REWARD_ITEMS.contains(q.reward()), q.id() + " bad reward " + q.reward());
            check(q.count() >= 1 && q.count() <= 16, q.id() + " count");
            check(q.title().length() <= 32 && q.text().length() <= 160, q.id() + " text length");
            switch (q.kind()) {
                case CAUGHT_SPECIES -> check(Species.byId(q.filter()) != null, q.id() + " unknown species " + q.filter());
                case CAUGHT_TYPE -> { MythType t = MythType.valueOf(q.filter()); long n = Species.all().stream().filter(s -> s.type() == t).count(); check(n >= q.n(), q.id() + " not enough " + t + " species: " + n); }
                case CAUGHT_RARITY -> { Rarity r = Rarity.valueOf(q.filter()); long n = Species.all().stream().filter(s -> s.rarity().compareTo(r) >= 0).count(); check(n >= q.n(), q.id() + " not enough " + r + ": " + n); }
                case CAUGHT_TOTAL -> check(q.n() <= Species.all().size(), q.id() + " more than the roster");
            }
        }
        check(Quests.all().size() >= 60, "at least 60 quests: " + Quests.all().size());
        Set<String> none = new TreeSet<>();
        check(Quests.offers(none, none, 5).size() == 5, "offers capped");
        Set<String> caught = new TreeSet<>(List.of("bumbly", "zippet", "cindrill"));
        check(Quests.done(Quests.byId("catch_bumbly"), caught), "named quest done");
        check(Quests.offers(caught, none, 3).get(0).kind() != null && Quests.done(Quests.offers(caught, none, 3).get(0), caught), "finished quests offered first");
        Set<String> claimed = Quests.claimedFrom(List.of(Quests.claimTag("catch_bumbly"), "junk", "mythlings_quest/not_a_quest"));
        check(claimed.equals(Set.of("catch_bumbly")), "claimed tags parse: " + claimed);
        check(Quests.offers(caught, claimed, 40).stream().noneMatch(q -> q.id().equals("catch_bumbly")), "claimed quests are not offered");
        check(Quests.progress(Quests.byId("dex_3"), caught) == 3 && Quests.done(Quests.byId("dex_3"), caught), "dex progress");
        System.out.println("QuestsTest passed (" + Quests.all().size() + " quests)");
    }
}
