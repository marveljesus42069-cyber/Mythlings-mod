import dev.mythlings.core.*;
import java.util.*;

public class LevelTest {
    static void check(boolean ok, String m) { if (!ok) throw new AssertionError(m); System.out.println("ok  " + m); }

    public static void main(String[] a) {
        check(Levels.MIN == 1 && Levels.MAX == 160, "levels run 1..160");
        check(Levels.clamp(0) == 1 && Levels.clamp(999) == 160 && Levels.clamp(77) == 77, "clamp");

        // ---- XP curve ----
        int prev = 0;
        for (int l = 1; l < 160; l++) {
            int need = Levels.xpToNext(l);
            if (need <= 0 || need < prev) throw new AssertionError("xp curve must be positive and non-decreasing at " + l);
            prev = need;
        }
        check(Levels.xpToNext(160) == 0 && Levels.xpToNext(1) < 50, "level 1 is quick (" + Levels.xpToNext(1) + " xp), cap needs none");
        long total = Levels.totalXpTo(160);
        check(total > 60_000 && total < 110_000, "total XP to reach 160 is a real grind: " + total);
        check(Levels.xpToNext(159) > Levels.xpToNext(100) * 1.5, "the last levels cost much more than the middle (" + Levels.xpToNext(100) + " vs " + Levels.xpToNext(159) + ")");

        // ---- adding XP ----
        var p = Levels.addXp(1, 0, 10);
        check(p.level() == 1 && p.xp() == 10 && p.levelsGained() == 0, "small gain stays in level");
        p = Levels.addXp(1, 0, Levels.xpToNext(1));
        check(p.level() == 2 && p.xp() == 0 && p.levelsGained() == 1, "exact XP levels up with no remainder");
        p = Levels.addXp(1, 0, Levels.totalXpTo(10) + 5);
        check(p.level() == 10 && p.xp() == 5 && p.levelsGained() == 9, "a big gain rolls through several levels and keeps the remainder");
        p = Levels.addXp(159, 0, 1_000_000);
        check(p.level() == 160 && p.xp() == 0, "level 160 is a hard cap and XP stops");
        p = Levels.addXp(160, 0, 500);
        check(p.level() == 160 && p.xp() == 0 && p.levelsGained() == 0, "nothing happens at the cap");
        check(Levels.addXp(50, 0, -5).xp() == 0, "negative XP ignored");
        check(Levels.addXp(1, 0, Levels.totalXpTo(160)).level() == 160, "totalXpTo(160) lands exactly on 160");
        check(Levels.addXp(1, 0, Levels.totalXpTo(160) - 1).level() == 159, "one XP short stays at 159");

        // ---- stats ----
        check(Math.abs(Levels.statMult(50) - 1.0) < 1e-9, "level 50 keeps the stats written in Species.java");
        check(Levels.statMult(1) > 0.45 && Levels.statMult(1) < 0.6, "level 1 is about half strength");
        check(Math.abs(Levels.statMult(160) - 2.1) < 1e-9, "level 160 is 2.1x");
        for (int l = 1; l < 160; l++) if (Levels.statMult(l + 1) <= Levels.statMult(l)) throw new AssertionError("stats must rise every level " + l);
        check(Levels.speedMult(160) < Levels.statMult(160) && Levels.speedMult(160) < 1.4 && Levels.speedMult(1) > 0.8, "speed scales far more gently than power");
        for (Species s : Species.all()) check(Levels.scaled(s.hp(), 1) >= 1 && Levels.scaled(s.defense(), 1) >= 1, "stats never hit zero at level 1: " + s.id());
        // an L160 legendary stays inside Minecraft's health limit (1024)
        for (Species s : Species.all()) check(Levels.scaled(s.hp(), 160) * 2.1 < 1024, "max health sane at 160 even in a form: " + s.id());
        // a much higher level beats a lower one decisively; equal levels keep the old balance
        double equal = DamageCalc.damage(60, Levels.scaled(60, 50), Levels.scaled(50, 50), 1, false, false);
        double base = DamageCalc.damage(60, 60, 50, 1, false, false);
        check(Math.abs(equal - base) < 1e-9, "same-level fights are unchanged from the old balance");
        check(DamageCalc.damage(60, Levels.scaled(60, 120), Levels.scaled(50, 40), 1, false, false) > base * 1.5, "a big level lead hits much harder");
        check(DamageCalc.damage(60, Levels.scaled(60, 20), Levels.scaled(50, 120), 1, false, false) < base * 0.5, "a big level deficit barely scratches");

        // ---- XP for defeats ----
        int even = Levels.xpForDefeat(50, Rarity.COMMON, 50, false);
        check(Levels.xpForDefeat(80, Rarity.COMMON, 50, false) > even, "stronger foe pays more");
        check(Levels.xpForDefeat(10, Rarity.COMMON, 50, false) < even / 2, "farming weak foes pays little");
        check(Levels.xpForDefeat(50, Rarity.LEGENDARY, 50, false) > even * 4, "legendaries pay hugely");
        check(Levels.xpForDefeat(50, Rarity.COMMON, 50, true) > even, "shinies pay a bonus");
        check(Levels.xpForDefeat(1, Rarity.COMMON, 160, false) >= 1, "always at least 1 XP");
        check(Levels.xpForDefeat(160, Rarity.LEGENDARY, 1, false) < 10_000, "no absurd XP spikes");
        check(Levels.xpForVanillaKill(20) > 1 && Levels.xpForVanillaKill(1000) <= 40, "vanilla kills give small, capped XP");
        // pacing: first 10 levels need only a handful of fights; level 159->160 is many
        int kills = 0; var q = new Levels.Progress(1, 0, 0);
        while (q.level() < 10 && kills < 100) { q = Levels.addXp(q.level(), q.xp(), Levels.xpForDefeat(Math.max(2, q.level()), Rarity.COMMON, q.level(), false)); kills++; }
        check(kills <= 25, "level 10 takes about " + kills + " even-level fights");
        long gain = Levels.xpForDefeat(80, Rarity.EPIC, 159, false);   // the strongest ordinary spawn
        check(Levels.xpToNext(159) / (double) gain > 2, "the last level needs several strong fights (" + Levels.xpToNext(159) + " xp vs " + gain + " per fight)");

        // ---- wild levels ----
        for (Rarity r : Rarity.values()) {
            int lo = Levels.wildLevel(r, 0), hi = Levels.wildLevel(r, 1.0);
            check(lo >= 1 && hi <= 160 && lo < hi, r + " wild levels " + lo + ".." + hi);
        }
        check(Levels.wildLevel(Rarity.COMMON, 0.99) < Levels.wildLevel(Rarity.RARE, 0.5), "common spawns are weaker than rare ones");
        for (Species s : Species.all()) if (s.legendary())
            check(Levels.wildLevel(Rarity.LEGENDARY, 0) > Levels.wildLevel(Rarity.EPIC, 1.0), "legendaries spawn above every ordinary level: " + s.id());
        Random rnd = new Random(1); int minSeen = 999, maxSeen = 0;
        for (int i = 0; i < 20000; i++) { int l = Levels.wildLevel(Rarity.UNCOMMON, rnd.nextDouble()); minSeen = Math.min(minSeen, l); maxSeen = Math.max(maxSeen, l); }
        check(minSeen == 8 && maxSeen == 38, "random wild levels cover the whole range (" + minSeen + ".." + maxSeen + ")");

        // ---- catching ----
        check(Levels.catchFactor(1) == 1.0 && Math.abs(Levels.catchFactor(160) - 0.6) < 1e-9, "catch factor 1.0 at L1 down to 0.6 at L160");
        double low = CatchCalc.chance(Rarity.COMMON, OrbTier.BASIC, 1.0, 1.0, 5), high = CatchCalc.chance(Rarity.COMMON, OrbTier.BASIC, 1.0, 1.0, 150);
        check(high < low, "high-level wild Mythlings are harder to catch");
        check(CatchCalc.chance(Rarity.LEGENDARY, OrbTier.BASIC, 1.0, 1.0, 160) >= CatchCalc.MIN_CHANCE, "never below the minimum chance");
        check(CatchCalc.chance(Rarity.COMMON, OrbTier.BASIC, 1.0, 1.0) == CatchCalc.chance(Rarity.COMMON, OrbTier.BASIC, 1.0, 1.0, 1), "level 1 = old catch chance");

        // ---- level evolutions ----
        List<Species> ok = List.of(
            new Species("x", "x", MythType.NORMAL, Rarity.COMMON, 10, 10, 10, 10, 1f, 1f, Temperament.PEACEFUL, MoveStyle.WALK, List.of("tackle"), "synthetic creature"),
            new Species("y", "y", MythType.NORMAL, Rarity.COMMON, 20, 20, 20, 20, 1f, 1f, Temperament.PEACEFUL, MoveStyle.WALK, List.of("tackle"), "synthetic creature"));
        for (int lv : new int[]{2, 36, 160}) check(Evolution.validate(ok, List.of(new Evolution.Link("x", "y", Evolution.Trigger.LEVEL, "", lv, "d")), List.of()).isEmpty(), "evolve at level " + lv + " is valid");
        for (int lv : new int[]{0, 1, 161}) check(!Evolution.validate(ok, List.of(new Evolution.Link("x", "y", Evolution.Trigger.LEVEL, "", lv, "d")), List.of()).isEmpty(), "evolve at level " + lv + " is rejected");
        System.out.println("LEVELS PASSED");
    }
}
