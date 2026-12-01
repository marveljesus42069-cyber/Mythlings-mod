import dev.mythlings.core.*;
import java.util.*;
public class DailyQuestsTest {
    static void check(boolean ok, String m) { if (!ok) throw new AssertionError(m); }
    public static void main(String[] a) {
        UUID u = new UUID(1, 2), v = new UUID(3, 4);
        Set<String> ids = new HashSet<>();
        for (DailyQuests.Def d : DailyQuests.pool()) {
            check(ids.add(d.id()), "dup " + d.id());
            check(Quests.REWARD_ITEMS.contains(d.reward()), d.id() + " bad reward " + d.reward());
            if (d.event() == DailyQuests.Event.CATCH_TYPE) MythType.valueOf(d.filter());
            check(d.text().length() > 8, d.id() + " text");
        }
        Set<String> seen = new HashSet<>();
        for (long day = 0; day < 200; day++) {
            List<DailyQuests.Def> l = DailyQuests.forDay(day, u);
            check(l.size() == 3 && new HashSet<>(l).size() == 3, "three distinct quests");
            check(new HashSet<>(l.stream().map(DailyQuests.Def::event).toList()).size() == 3, "three different kinds on day " + day);
            check(l.equals(DailyQuests.forDay(day, u)), "deterministic");
            for (var d : l) seen.add(d.id());
        }
        check(seen.size() == DailyQuests.pool().size(), "every quest shows up over time: " + seen.size() + "/" + DailyQuests.pool().size());
        boolean differs = false;
        for (long day = 0; day < 30; day++) if (!DailyQuests.forDay(day, u).equals(DailyQuests.forDay(day, v))) differs = true;
        check(differs, "players get different sets");
        // state: record, claim, serialise, day rollover
        long day = 5; List<DailyQuests.Def> today = DailyQuests.forDay(day, u);
        DailyQuests.State st = DailyQuests.State.parse(List.of(), day);
        check(st.day == day, "fresh state");
        DailyQuests.Event e0 = today.get(0).event(); String f0 = today.get(0).filter();
        List<Integer> done = DailyQuests.record(st, today, e0, f0, 1000);
        check(done.contains(0) && st.progress[0] == today.get(0).n(), "capped and completed");
        check(DailyQuests.record(st, today, e0, f0, 1).isEmpty(), "no double completion");
        check(DailyQuests.claimable(st, today, 0) && !DailyQuests.claimable(st, today, 1), "claimable");
        check(DailyQuests.claim(st, today, 0) != null && DailyQuests.claim(st, today, 0) == null, "claim once");
        String tag = st.toTag();
        DailyQuests.State back = DailyQuests.State.parse(List.of("junk", tag), day);
        check(back.claimed[0] && back.progress[0] == st.progress[0], "round trip " + tag);
        check(!DailyQuests.State.parse(List.of(tag), day + 1).claimed[0], "new day resets");
        check(DailyQuests.State.parse(List.of("mythlings_daily=bad;x"), day).day == day, "bad tag ignored");
        // type filter
        List<DailyQuests.Def> t = List.of(DailyQuests.byId("catch_type_flame"), DailyQuests.byId("catch_1"), DailyQuests.byId("treat_1"));
        DailyQuests.State s2 = new DailyQuests.State(); s2.day = 0;
        check(DailyQuests.record(s2, t, DailyQuests.Event.CATCH_TYPE, "TIDE", 5).isEmpty() && s2.progress[0] == 0, "wrong type ignored");
        check(DailyQuests.dayOf(48000) == 2 && DailyQuests.dayOf(-5) == 0, "dayOf");
        // market and town
        Set<String> mids = new HashSet<>();
        for (Market.Offer o : Market.all()) { check(mids.add(o.id()), "dup offer"); check(Quests.REWARD_ITEMS.contains(o.get()), o.id() + " unknown item " + o.get()); check(o.giveCount() > 0 && o.getCount() > 0, "counts"); }
        check(Market.available(0).size() < Market.available(4).size() && Market.available(4).size() == Market.all().size(), "tiers unlock goods");
        check(Market.times(Market.byId("berry"), 20) == 2, "times");
        check(TownTier.tier(0) == 0 && TownTier.tier(5) == 1 && TownTier.tier(34) == 2 && TownTier.tier(70) == 4 && TownTier.toNext(70) == 0 && TownTier.toNext(0) == 5, "tiers");
        check(TownTier.NEEDED[TownTier.NEEDED.length - 1] <= Quests.all().size(), "top tier reachable: " + Quests.all().size() + " quests");
        check(!TownTier.hasMarket(0) && TownTier.hasMarket(1) && TownTier.hasTrainer(2) && !TownTier.hasTrainer(1), "unlocks");
        // trainer
        check(Trainer.offered(1, Set.of()).isEmpty() && Trainer.offered(2, Set.of()).size() == 2 && Trainer.offered(4, Set.of("c1")).size() == 4, "trainer offers by tier");
        Trainer.State ts = Trainer.State.parse(List.of()).start("c1");
        ts = ts.win(Rarity.COMMON).win(Rarity.COMMON);
        check(!ts.complete(), "not yet"); ts = ts.win(Rarity.COMMON); check(ts.complete(), "complete");
        check(Trainer.State.parse(List.of(ts.toTag())).equals(ts), "state round trip " + ts.toTag());
        ts = ts.claim(); check(ts.claimed().contains("c1") && ts.active().isEmpty(), "claimed");
        Trainer.State t2 = ts.start("c3").win(Rarity.COMMON).win(Rarity.UNCOMMON); check(t2.wins() == 0, "too weak foes do not count");
        for (var c : Trainer.all()) check(Quests.REWARD_ITEMS.contains(c.reward()), c.id() + " reward");
        System.out.println("DailyQuestsTest passed (" + DailyQuests.pool().size() + " daily quests, " + Market.all().size() + " offers)");
    }
}
