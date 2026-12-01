import dev.mythlings.core.*;
import dev.mythlings.core.TeamBattle.Outcome;
import java.util.*;

public class TeamBattleTest {
    static int fails = 0, checks = 0;
    static void check(boolean ok, String msg) { checks++; if (!ok) { fails++; if (fails < 30) System.out.println("FAIL: " + msg); } }
    static TurnBattle.Fighter fi(Species s, int lv, double frac) { return TurnBattle.Fighter.of(s, lv, false, frac); }
    static TurnBattle.Fighter mk(String n, MythType t, double hp, int atk, int def, int spd, Ability... m) {
        return new TurnBattle.Fighter(n, t, 50, hp, hp, atk, def, spd, false, List.of(m));
    }

    public static void main(String[] args) {
        List<Species> all = new ArrayList<>(Species.all());
        Random pick = new Random(7);
        int caught = 0, wins = 0, losses = 0, fled = 0, battles = 0, switches = 0, twoField = 0;
        // 1. random team battles always terminate and keep invariants
        for (int i = 0; i < 4000; i++) {
            int n = 1 + pick.nextInt(2), nb = pick.nextInt(4);
            List<TurnBattle.Fighter> act = new ArrayList<>(), ben = new ArrayList<>();
            for (int k = 0; k < n; k++) { Species s = all.get(pick.nextInt(all.size())); int lv = 1 + pick.nextInt(100); act.add(new TurnBattle.Fighter(s.displayName(), s.type(), lv, Levels.scaled(s.hp(), lv), Levels.scaled(s.hp(), lv), Levels.scaled(s.attack(), lv), Levels.scaled(s.defense(), lv), s.speed(), false, Learnset.moves(s, lv))); }
            for (int k = 0; k < nb; k++) { Species s = all.get(pick.nextInt(all.size())); int lv = 1 + pick.nextInt(100); ben.add(new TurnBattle.Fighter(s.displayName(), s.type(), lv, pick.nextInt(6) == 0 ? 0 : Levels.scaled(s.hp(), lv), Levels.scaled(s.hp(), lv), Levels.scaled(s.attack(), lv), Levels.scaled(s.defense(), lv), s.speed(), false, Learnset.moves(s, lv))); }
            Species fs = all.get(pick.nextInt(all.size())); int fl = 1 + pick.nextInt(100);
            TurnBattle.Fighter foe = new TurnBattle.Fighter(fs.displayName(), fs.type(), fl, Levels.scaled(fs.hp(), fl), Levels.scaled(fs.hp(), fl), Levels.scaled(fs.attack(), fl), Levels.scaled(fs.defense(), fl), fs.speed(), false, Learnset.moves(fs, fl));
            final int seed = i;
            TeamBattle b = new TeamBattle(act, ben, foe, new Random(i), (tier, f, r) -> { int sh = 0; while (sh < 3 && r.nextDouble() < 0.5 + 0.1 * tier) sh++; return sh; });
            if (n == 2) twoField++;
            int guard = 0; battles++;
            while (b.outcome() == Outcome.ONGOING && guard++ < 400) {
                int[] ch = new int[2]; Arrays.fill(ch, TeamBattle.NONE);
                for (int s = 0; s < 2; s++) if (b.slotActive(s)) {
                    int roll = pick.nextInt(20), c;
                    if (roll == 0) c = TeamBattle.RUN;
                    else if (roll == 1 && b.anyBenchReady()) { c = TeamBattle.NONE; for (int k = 0; k < b.bench.size(); k++) if (b.benchReady(k)) { c = TeamBattle.switchChoice(k); break; } if (c == TeamBattle.NONE) c = 0; }
                    else if (roll == 2) c = TeamBattle.catchChoice(pick.nextInt(6));
                    else c = pick.nextInt(Math.max(1, b.field[s].moves.size()));
                    if (!b.valid(s, c)) c = b.field[s].usable().get(0) == TurnBattle.STRUGGLE ? 0 : b.field[s].moves.indexOf(b.field[s].usable().get(0));
                    ch[s] = c;
                }
                if (b.activeCount() == 2 && TeamBattle.isCatch(ch[0]) && TeamBattle.isCatch(ch[1])) ch[1] = b.field[1].usable().get(0) == TurnBattle.STRUGGLE ? 0 : b.field[1].moves.indexOf(b.field[1].usable().get(0));
                if (TeamBattle.isSwitch(ch[0]) && ch[0] == ch[1]) ch[1] = b.valid(1, 0) ? 0 : b.field[1].moves.indexOf(b.field[1].usable().get(0));
                int before = b.round();
                List<TeamBattle.Event> ev = b.playRound(ch);
                check(b.round() == before + 1 || ev.isEmpty(), "round counter moves with events");
                for (TeamBattle.Event e : ev) {
                    check(e.hpFoe() >= 0 && e.hpFoe() <= foe.maxHp + 1e-9, "foe hp bounds");
                    check(e.hpA() >= 0 && e.hpB() >= 0, "ally hp >= 0");
                    if (e.special().startsWith("switch")) switches++;
                }
                for (int s = 0; s < 2; s++) if (b.field[s] != null) check(b.field[s].hp <= b.field[s].maxHp + 1e-9 && b.field[s].hp >= 0, "hp bounds");
            }
            check(guard < 400, "battle " + seed + " terminates");
            Outcome o = b.outcome();
            switch (o) { case WIN -> { wins++; check(!foe.alive(), "win means foe down"); } case LOSE -> { losses++; check(b.activeCount() == 0 && !b.anyBenchReady(), "lose means whole team down"); }
                case FLED -> fled++; case CAUGHT -> { caught++; check(foe.alive(), "caught foe is not fainted"); } default -> {} }
            check(b.playRound(new int[]{0, 0}).isEmpty() || o == Outcome.ONGOING, "no rounds after the end");
        }
        check(wins > 100 && losses > 50 && fled > 50 && caught > 50, "all outcomes occur: W" + wins + " L" + losses + " F" + fled + " C" + caught);
        check(switches > 100 && twoField > 1000, "switches and 2-vs-1 occur: " + switches + "/" + twoField);

        // 2. rules, deterministic
        Ability tackle = Ability.byId("tackle"), heal = Ability.byId("bubble_mend");
        // switching moves a bench member in and the old one out, and the switched-in one does not attack that turn
        {
            TurnBattle.Fighter a = mk("A", MythType.NORMAL, 500, 100, 100, 100, tackle), bn = mk("B", MythType.NORMAL, 500, 100, 100, 100, tackle);
            TurnBattle.Fighter foe = mk("F", MythType.NORMAL, 5000, 1, 100, 1, tackle);
            TeamBattle t = new TeamBattle(List.of(a), List.of(bn), foe, new Random(1), null);
            double foeHp = foe.hp;
            List<TeamBattle.Event> ev = t.playRound(new int[]{TeamBattle.switchChoice(0), TeamBattle.NONE});
            check(t.field[0] == bn && t.bench.get(0) == a, "switch swaps field and bench");
            check(ev.get(0).special().equals("switch:0:0"), "switch event first: " + ev.get(0).special());
            check(foe.hp == foeHp, "switched-in Mythling did not attack");
            check(!t.valid(0, TeamBattle.switchChoice(1)), "cannot switch to a missing bench slot");
            TurnBattle.Fighter down = mk("D", MythType.NORMAL, 0, 1, 1, 1, tackle);
            TeamBattle t2 = new TeamBattle(List.of(a), List.of(down), foe, new Random(1), null);
            check(!t2.valid(0, TeamBattle.switchChoice(0)), "cannot switch to a fainted Mythling");
        }
        // a faint sends in the best bench member automatically; no bench left -> that slot empties; whole team down -> LOSE
        {
            TurnBattle.Fighter weak = mk("W", MythType.NORMAL, 1, 1, 1, 1, tackle), sub = mk("S", MythType.NORMAL, 900, 50, 50, 50, tackle);
            TurnBattle.Fighter foe = mk("F", MythType.NORMAL, 9000, 400, 100, 500, tackle);
            TeamBattle t = new TeamBattle(List.of(weak), List.of(sub), foe, new Random(3), null);
            List<TeamBattle.Event> ev = t.playRound(new int[]{0, TeamBattle.NONE});
            boolean sentIn = ev.stream().anyMatch(e -> e.special().startsWith("switch") && e.text().contains("was sent out"));
            check(sentIn && t.field[0] == sub && t.outcome() == Outcome.ONGOING, "faint -> replacement sent out");
            TeamBattle t2 = new TeamBattle(List.of(mk("W", MythType.NORMAL, 1, 1, 1, 1, tackle)), List.of(), mk("F", MythType.NORMAL, 9000, 400, 100, 500, tackle), new Random(3), null);
            t2.playRound(new int[]{0, TeamBattle.NONE});
            check(t2.outcome() == Outcome.LOSE, "no bench: team down = LOSE");
        }
        // 2-vs-1: both allies act, foe area move hits both
        {
            TurnBattle.Fighter a = mk("A", MythType.NORMAL, 5000, 100, 100, 100, tackle), bb = mk("B", MythType.NORMAL, 5000, 100, 100, 100, tackle);
            TurnBattle.Fighter foe = mk("F", MythType.NORMAL, 50000, 100, 100, 1, Ability.byId("radiant_nova"));
            TeamBattle t = new TeamBattle(List.of(a, bb), List.of(), foe, new Random(5), null);
            double before = foe.hp;
            List<TeamBattle.Event> ev = t.playRound(new int[]{0, 0});
            long allyActs = ev.stream().filter(e -> e.actor() == 0 && e.moveId() != null).count();
            check(allyActs >= 1, "allies act");
            check(foe.hp < before, "foe takes damage");
            TurnBattle.Fighter solo = mk("S", MythType.NORMAL, 5000, 100, 100, 100, tackle);
            TeamBattle t2 = new TeamBattle(List.of(solo), List.of(), foe, new Random(5), null);
            check(t2.activeCount() == 1 && !t2.valid(1, 0), "empty slot takes no choice");
            double bh = a.hp + bb.hp;
            for (int r = 0; r < 3; r++) t.playRound(new int[]{0, 0});
            check(a.hp + bb.hp < bh, "foe area move damages the team");
            check(a.hp < a.maxHp || bb.hp < bb.maxHp, "damage lands");
            int areaHits = 0; for (var e : ev) if (e.actor() == 1 && e.target() >= 0) areaHits++;
            check(areaHits >= 1, "foe attack names its target");
        }
        // catching: success ends with CAUGHT, failure keeps fighting and the foe still acts, bad orb index tolerated
        {
            TurnBattle.Fighter a = mk("A", MythType.NORMAL, 5000, 100, 100, 100, tackle);
            TurnBattle.Fighter foe = mk("F", MythType.NORMAL, 5000, 100, 100, 1, tackle);
            TeamBattle ok = new TeamBattle(List.of(a), List.of(), foe, new Random(1), (tier, f, r) -> 3);
            List<TeamBattle.Event> ev = ok.playRound(new int[]{TeamBattle.catchChoice(2), TeamBattle.NONE});
            check(ok.outcome() == Outcome.CAUGHT && ev.stream().anyMatch(e -> e.special().equals("catch:2:3")), "catch success");
            TeamBattle bad = new TeamBattle(List.of(a), List.of(), foe, new Random(1), (tier, f, r) -> 1);
            List<TeamBattle.Event> ev2 = bad.playRound(new int[]{TeamBattle.catchChoice(0), TeamBattle.NONE});
            check(bad.outcome() == Outcome.ONGOING && ev2.stream().anyMatch(e -> e.special().equals("catch:0:1")), "catch failure continues");
            check(ev2.stream().anyMatch(e -> e.actor() == 1 && e.moveId() != null), "wild one still acts after a failed catch");
            TurnBattle.Fighter b2 = mk("B", MythType.NORMAL, 5000, 100, 100, 100, tackle);
            TeamBattle two = new TeamBattle(List.of(a, b2), List.of(), foe, new Random(1), (tier, f, r) -> 0);
            check(two.playRound(new int[]{TeamBattle.catchChoice(0), TeamBattle.catchChoice(0)}).isEmpty(), "only one throw per round");
            List<TeamBattle.Event> mixed = two.playRound(new int[]{TeamBattle.catchChoice(0), 0});
            check(mixed.stream().anyMatch(e -> e.actor() == 0 && e.slot() == 1 && "tackle".equals(e.moveId())), "the other Mythling still attacks while one throws");
            check(!mixed.stream().anyMatch(e -> e.actor() == 0 && e.slot() == 0 && "tackle".equals(e.moveId())), "the thrower does not attack");
        }
        // run: fast team escapes, whole team spends its turn on a failure
        {
            TurnBattle.Fighter fast = mk("A", MythType.NORMAL, 5000, 100, 100, 300, tackle), slow = mk("F", MythType.NORMAL, 5000, 100, 100, 1, tackle);
            int esc = 0; for (int s = 0; s < 200; s++) { TeamBattle t = new TeamBattle(List.of(mk("A", MythType.NORMAL, 5000, 100, 100, 300, tackle)), List.of(), mk("F", MythType.NORMAL, 5000, 100, 100, 1, tackle), new Random(s), null); t.playRound(new int[]{TeamBattle.RUN, TeamBattle.NONE}); if (t.outcome() == Outcome.FLED) esc++; }
            check(esc > 170, "fast team usually flees " + esc);
            check(TeamBattle.runChance(List.of(fast, mk("B", MythType.NORMAL, 1, 1, 1, 10, tackle)), slow) > 0.9, "team uses its fastest member");
        }
        // view round trip
        for (int i = 0; i < 300; i++) {
            Species s1 = all.get(pick.nextInt(all.size())), s2 = all.get(pick.nextInt(all.size()));
            TurnBattle.Fighter a = TurnBattle.Fighter.of(s1, 1 + pick.nextInt(100), pick.nextBoolean(), 0.5), f = TurnBattle.Fighter.of(s2, 40, false, 1);
            TeamView v = new TeamView(TeamView.CHOOSE, 3, i % 2, List.of(TeamView.side(a), TeamView.EMPTY), TeamView.side(f), TeamView.moves(a), List.of(TeamView.side(f)), new int[]{3, 0, 1, 0, 0, 2}, "Hello; there | ok", "");
            TeamView d = TeamView.decode(v.encode());
            check(d.phase() == v.phase() && d.turnSlot() == v.turnSlot() && d.field().size() == 2 && d.field().get(1).empty() && d.moves().size() == v.moves().size()
                    && Arrays.equals(d.orbs(), v.orbs()) && d.bench().size() == 1 && d.foe().level() == 40 && d.field().get(0).name().equals(a.name.replace(',', ' ')), "view round trip " + s1.id());
        }
        System.out.println("TeamBattleTest: " + checks + " checks, " + fails + " failures; battles " + battles + " W" + wins + " L" + losses + " F" + fled + " C" + caught);
        if (fails > 0) System.exit(1);
    }
}
