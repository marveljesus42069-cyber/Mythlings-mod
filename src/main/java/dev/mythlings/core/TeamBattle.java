package dev.mythlings.core;

import java.util.*;
import java.util.function.IntUnaryOperator;

/**
 * Turn-based battle for the player's TEAM against ONE wild Mythling: one or two Mythlings on the field (2-vs-1), a bench of
 * Mythlings that can be switched in, and orbs that can be thrown to catch the wild one. Supersedes TurnBattle for the in-game fights
 * (TurnBattle stays as the plain 1-vs-1 rules and is still tested). Pure Java, unit tested by TeamBattleTest.
 *
 * Each round every Mythling on the field gets one choice: a move (index), RUN, SWITCH to a bench member, or CATCH (throw an orb).
 * Order inside a round: switches, then the run attempt, then the catch attempt, then all moves from fastest to slowest
 * (the wild one included), then poison/cooldowns.
 */
public final class TeamBattle {
    public enum Outcome { ONGOING, WIN, LOSE, FLED, CAUGHT }
    public static final int RUN = -1, SWITCH_BASE = -10, CATCH_BASE = -100, NONE = -1000, SLOTS = 2, MAX_BENCH = 6;
    public static int switchChoice(int benchIndex) { return SWITCH_BASE - benchIndex; }
    public static int catchChoice(int orbTier) { return CATCH_BASE - orbTier; }
    public static boolean isSwitch(int c) { return c <= SWITCH_BASE && c > CATCH_BASE; }
    public static boolean isCatch(int c) { return c <= CATCH_BASE && c > NONE; }

    /** Decides a throw: returns how many times the orb shakes, 0..3. Three means the Mythling is caught. */
    public interface CatchRoller { int roll(int orbTier, TurnBattle.Fighter foe, Random rnd); }

    /**
     * One thing that happened. actor 0 = the player's side (slot says which Mythling), 1 = the wild one (target = ally slot it hit, -1 = all).
     * hpA/hpB/hpFoe are the HP of the two field slots and the wild one AFTER it. special: "" or "switch:slot:benchIndex", "faint:slot", "catch:tier:shakes", "caught".
     */
    public record Event(int actor, int slot, int target, String moveId, String text, double hpA, double hpB, double hpFoe,
                        boolean hit, boolean crit, double mult, String special) {}

    public final TurnBattle.Fighter[] field = new TurnBattle.Fighter[SLOTS];   // null = empty slot
    public final List<TurnBattle.Fighter> bench;
    public final TurnBattle.Fighter foe;
    public BattleField.Weather weather = BattleField.Weather.CLEAR;
    private final Random rnd;
    private final CatchRoller roller;
    private int round = 0;
    private Outcome outcome = Outcome.ONGOING;

    public TeamBattle(List<TurnBattle.Fighter> active, List<TurnBattle.Fighter> bench, TurnBattle.Fighter foe, Random rnd, CatchRoller roller) {
        if (active.isEmpty() || active.size() > SLOTS) throw new IllegalArgumentException("1 or 2 Mythlings on the field");
        for (int i = 0; i < active.size(); i++) field[i] = active.get(i);
        this.bench = new ArrayList<>(bench.subList(0, Math.min(MAX_BENCH, bench.size())));
        this.foe = foe; this.rnd = rnd; this.roller = roller;
    }

    public Outcome outcome() { return outcome; }
    public int round() { return round; }
    public int activeCount() { int n = 0; for (var f : field) if (f != null && f.alive()) n++; return n; }
    public boolean slotActive(int i) { return field[i] != null && field[i].alive(); }
    public int firstActiveSlot() { for (int i = 0; i < SLOTS; i++) if (slotActive(i)) return i; return -1; }
    public boolean benchReady(int k) { return k >= 0 && k < bench.size() && bench.get(k).alive(); }
    public boolean anyBenchReady() { for (int k = 0; k < bench.size(); k++) if (benchReady(k)) return true; return false; }

    /** Is this choice acceptable for the Mythling in {@code slot} right now? (the UI and the server both ask) */
    public boolean valid(int slot, int c) {
        if (!slotActive(slot) || outcome != Outcome.ONGOING) return false;
        TurnBattle.Fighter f = field[slot];
        if (c == RUN) return true;
        if (isSwitch(c)) return benchReady(SWITCH_BASE - c);
        if (isCatch(c)) return true;
        if (c < 0) return false;
        List<Ability> u = f.usable();
        if (u.size() == 1 && u.get(0) == TurnBattle.STRUGGLE) return c == 0;
        return c < f.moves.size() && u.contains(f.moves.get(c));
    }

    public static double runChance(List<TurnBattle.Fighter> allies, TurnBattle.Fighter foe) {
        double best = 0; for (var f : allies) if (f != null && f.alive()) best = Math.max(best, f.effectiveSpeed());
        double fs = foe.effectiveSpeed();
        return Math.max(0.25, Math.min(0.95, 0.5 + 0.5 * (best - fs) / Math.max(1.0, Math.max(best, fs))));
    }

    private Event e(int actor, int slot, int target, String move, String text, boolean hit, boolean crit, double mult, String special) {
        return new Event(actor, slot, target, move, text, hp(0), hp(1), foe.hp, hit, crit, mult, special);
    }
    private double hp(int i) { return field[i] == null ? 0 : field[i].hp; }

    /** Plays one round. {@code choices[i]} is the choice for field slot i (ignored for empty or fainted slots). Returns no events if a choice is invalid. */
    public List<Event> playRound(int[] choices) {
        List<Event> ev = new ArrayList<>();
        if (outcome != Outcome.ONGOING) return ev;
        int[] c = new int[SLOTS];
        int catches = 0;
        for (int i = 0; i < SLOTS; i++) {
            c[i] = i < choices.length ? choices[i] : NONE;
            if (!slotActive(i)) { c[i] = NONE; continue; }
            if (!valid(i, c[i])) return ev;
            if (isCatch(c[i]) && ++catches > 1) return ev;
        }
        // two Mythlings may not pick the same bench member
        if (isSwitch(c[0]) && c[0] == c[1]) return ev;
        round++;

        // 1. switches
        boolean[] acted = new boolean[SLOTS];
        for (int i = 0; i < SLOTS; i++) if (isSwitch(c[i])) { doSwitch(i, SWITCH_BASE - c[i], false, ev); acted[i] = true; }
        // 2. run
        boolean wantsRun = false;
        for (int i = 0; i < SLOTS; i++) if (c[i] == RUN) { wantsRun = true; acted[i] = true; }
        if (wantsRun) {
            List<TurnBattle.Fighter> al = new ArrayList<>(Arrays.asList(field));
            if (rnd.nextDouble() < runChance(al, foe)) {
                outcome = Outcome.FLED; ev.add(e(0, firstActiveSlot(), -1, null, "Got away safely!", false, false, 1, "")); return ev;
            }
            ev.add(e(0, firstActiveSlot(), -1, null, "Couldn't get away!", false, false, 1, ""));
        }
        // 3. catch
        for (int i = 0; i < SLOTS; i++) if (isCatch(c[i])) {
            acted[i] = true;
            int tier = CATCH_BASE - c[i];
            int shakes = Math.max(0, Math.min(3, roller == null ? 0 : roller.roll(tier, foe, rnd)));
            if (shakes >= 3) {
                outcome = Outcome.CAUGHT;
                ev.add(e(0, i, -1, null, "Gotcha! " + foe.name + " was caught!", true, false, 1, "catch:" + tier + ":3"));
                return ev;
            }
            String t = switch (shakes) { case 0 -> foe.name + " broke out right away!"; case 1 -> "Oh no! " + foe.name + " broke free!"; default -> "So close! " + foe.name + " broke free!"; };
            ev.add(e(0, i, -1, null, t, false, false, 1, "catch:" + tier + ":" + shakes));
        }
        // 4. moves, fastest first
        record Act(int actor, int slot, Ability move, double speed, double tie) {}
        List<Act> acts = new ArrayList<>();
        for (int i = 0; i < SLOTS; i++) if (slotActive(i) && !acted[i] && c[i] >= 0) {
            List<Ability> u = field[i].usable();
            Ability m = u.size() == 1 && u.get(0) == TurnBattle.STRUGGLE ? TurnBattle.STRUGGLE : field[i].moves.get(c[i]);
            acts.add(new Act(0, i, m, field[i].effectiveSpeed(), rnd.nextDouble()));
        }
        acts.add(new Act(1, -1, null, foe.effectiveSpeed(), rnd.nextDouble()));
        acts.sort(Comparator.comparingDouble(Act::speed).reversed().thenComparingDouble(Act::tie));
        for (Act a : acts) {
            if (outcome != Outcome.ONGOING) break;
            if (a.actor() == 0) { if (slotActive(a.slot())) allyAct(a.slot(), a.move(), ev); }
            else if (foe.alive()) foeAct(ev);
        }
        if (outcome == Outcome.ONGOING) endOfRound(ev);
        return ev;
    }

    private void doSwitch(int slot, int benchIdx, boolean forced, List<Event> ev) {
        TurnBattle.Fighter out = field[slot], in = bench.get(benchIdx);
        field[slot] = in; bench.set(benchIdx, out);
        String t = forced ? in.name + " was sent out!" : (out.alive() ? out.name + ", come back! Go, " + in.name + "!" : "Go, " + in.name + "!");
        ev.add(e(0, slot, -1, null, t, false, false, 1, "switch:" + slot + ":" + benchIdx));
    }

    private int bestBench() {
        int best = -1;
        for (int k = 0; k < bench.size(); k++) if (benchReady(k) && (best < 0 || bench.get(k).level > bench.get(best).level)) best = k;
        return best;
    }

    /** After a Mythling on the field has gone down: send in a replacement automatically, or leave the slot empty; end the battle if the team is out. */
    private void afterAllyDown(int slot, List<Event> ev) {
        ev.add(e(1, -1, slot, null, field[slot].name + " fainted!", false, false, 1, "faint:" + slot));
        int k = bestBench();
        if (k >= 0) { doSwitch(slot, k, true, ev); }
        else field[slot] = field[slot];     // stays on the field as a fainted body so HP stays readable; slotActive() is false
        if (activeCount() == 0) outcome = Outcome.LOSE;
    }

    private void allyAct(int slot, Ability a, List<Event> ev) {
        TurnBattle.Fighter me = field[slot];
        if (a != TurnBattle.STRUGGLE) me.cooldown.put(a.id(), TurnBattle.turnCooldown(a) + 1);
        switch (a.kind()) {
            case HEAL -> {
                double amt = Math.min(me.maxHp - me.hp, me.maxHp * a.power() / 100.0);
                me.hp += amt;
                ev.add(e(0, slot, -1, a.id(), me.name + " used " + a.name() + " and recovered " + Math.round(amt) + " HP.", true, false, 1, ""));
            }
            case SELF_GUARD -> { statusFor(me, a); ev.add(e(0, slot, -1, a.id(), me.name + " used " + a.name() + "!", true, false, 1, "")); }
            default -> {
                if (!hits(me)) { ev.add(e(0, slot, -1, a.id(), me.name + " used " + a.name() + " but missed!", false, false, 1, "")); return; }
                strike(0, slot, -1, me, foe, a, ev);
                if (!foe.alive()) { outcome = Outcome.WIN; ev.add(e(0, slot, -1, null, foe.name + " fainted!", false, false, 1, "")); }
            }
        }
    }

    private boolean hits(TurnBattle.Fighter me) {
        return !(me.has(TurnBattle.Status.BLIND) && rnd.nextDouble() < TurnBattle.BLIND_MISS || rnd.nextDouble() > TurnBattle.ACCURACY);
    }

    /** Damage + effect of one attack on one target; adds the event. */
    private void strike(int actor, int slot, int targetSlot, TurnBattle.Fighter me, TurnBattle.Fighter other, Ability a, List<Event> ev) {
        double mult = TypeChart.multiplier(a.type(), other.type);
        boolean crit = rnd.nextDouble() < TurnBattle.CRIT;
        int atk = (int) Math.round(me.attack * (me.has(TurnBattle.Status.WEAK) ? 0.75 : 1.0));
        double dmg = DamageCalc.damage(a.power(), atk, other.defense, mult, me.shiny, crit);
        dmg *= BattleField.weatherMult(weather, a.type()) * BattleField.comboMult(other.has(TurnBattle.Status.POISON), other.has(TurnBattle.Status.WEAK), other.has(TurnBattle.Status.BLIND), other.has(TurnBattle.Status.SLOW));
        if (me != foe) for (TurnBattle.Fighter pal : field) if (pal != null && pal != me && pal.alive() && pal.type == me.type) { dmg *= 1.1; break; }   // double-battle synergy
        if (dmg > 0 && other.has(TurnBattle.Status.GUARD)) dmg = Math.max(1.0, dmg * 0.5);
        other.hp = Math.max(0, other.hp - dmg);
        StringBuilder t = new StringBuilder(me.name + " used " + a.name() + "! " + (other == foe ? "" : other.name + " took ") + Math.round(dmg) + " damage.");
        if (mult <= 0) t = new StringBuilder(me.name + " used " + a.name() + ". It has no effect.");
        else if (mult >= 2) t.append(" Super effective!");
        else if (mult < 1) t.append(" Not very effective...");
        if (crit && dmg > 0) t.append(" Critical hit!");
        if (other.alive() && a.effect() != null && mult > 0 && rnd.nextDouble() < TurnBattle.EFFECT_CHANCE) {
            String s = statusFor(other, a);
            if (s != null) t.append(' ').append(other.name).append(s);
        }
        ev.add(e(actor, slot, targetSlot, a.id(), t.toString(), dmg > 0, crit, mult, ""));
    }

    /** The wild Mythling's turn: best expected damage, heals when low, guards when hurt. AREA moves hit every Mythling on the field. */
    private void foeAct(List<Event> ev) {
        Ability pick = null; double bestScore = -1, frac = foe.hp / foe.maxHp;
        int n = Math.max(1, activeCount());
        for (Ability a : foe.usable()) {
            double best = 0;
            for (int i = 0; i < SLOTS; i++) if (slotActive(i)) best = Math.max(best, TypeChart.multiplier(a.type(), field[i].type));
            double score = switch (a.kind()) {
                case HEAL -> frac < 0.4 ? 400 : -1;
                case SELF_GUARD -> (frac < 0.65 && !foe.has(TurnBattle.Status.GUARD)) ? 110 : -1;
                case AREA -> a.power() * best * (n > 1 ? 1.5 : 1.1);
                default -> a.power() * best;
            };
            if (a == TurnBattle.STRUGGLE) score = 1;
            score *= 0.85 + rnd.nextDouble() * 0.3;
            if (score > bestScore) { bestScore = score; pick = a; }
        }
        if (pick == null) pick = TurnBattle.STRUGGLE;
        Ability a = pick;
        if (a != TurnBattle.STRUGGLE) foe.cooldown.put(a.id(), TurnBattle.turnCooldown(a) + 1);
        switch (a.kind()) {
            case HEAL -> {
                double amt = Math.min(foe.maxHp - foe.hp, foe.maxHp * a.power() / 100.0); foe.hp += amt;
                ev.add(e(1, -1, -1, a.id(), foe.name + " used " + a.name() + " and recovered " + Math.round(amt) + " HP.", true, false, 1, ""));
            }
            case SELF_GUARD -> { statusFor(foe, a); ev.add(e(1, -1, -1, a.id(), foe.name + " used " + a.name() + "!", true, false, 1, "")); }
            case AREA -> {
                if (!hits(foe)) { ev.add(e(1, -1, -1, a.id(), foe.name + " used " + a.name() + " but missed!", false, false, 1, "")); return; }
                for (int i = 0; i < SLOTS; i++) if (slotActive(i)) {
                    strike(1, -1, i, foe, field[i], a, ev);
                    if (!field[i].alive()) afterAllyDown(i, ev);
                    if (outcome != Outcome.ONGOING) return;
                }
            }
            default -> {
                int t = chooseTarget(a);
                if (t < 0) return;
                if (!hits(foe)) { ev.add(e(1, -1, t, a.id(), foe.name + " used " + a.name() + " but missed!", false, false, 1, "")); return; }
                strike(1, -1, t, foe, field[t], a, ev);
                if (!field[t].alive()) afterAllyDown(t, ev);
            }
        }
    }

    /** Which Mythling the wild one attacks: weak-to-it and hurt ones first, with some randomness. */
    int chooseTarget(Ability a) {
        int best = -1; double bs = -1;
        for (int i = 0; i < SLOTS; i++) if (slotActive(i)) {
            TurnBattle.Fighter f = field[i];
            double s = (0.5 + TypeChart.multiplier(a.type(), f.type)) * (1.2 - 0.6 * f.hp / f.maxHp) * (0.7 + rnd.nextDouble() * 0.6);
            if (s > bs) { bs = s; best = i; }
        }
        return best;
    }

    private String statusFor(TurnBattle.Fighter target, Ability a) {
        if (a.effect() == null) return null;
        switch (a.effect()) {
            case "minecraft:poison" -> { target.status.put(TurnBattle.Status.POISON, 3); return " was poisoned!"; }
            case "minecraft:slowness" -> { target.status.put(TurnBattle.Status.SLOW, 3); return " slowed down!"; }
            case "minecraft:weakness" -> { target.status.put(TurnBattle.Status.WEAK, 3); return " grew weak!"; }
            case "minecraft:blindness", "minecraft:darkness", "minecraft:nausea" -> { target.status.put(TurnBattle.Status.BLIND, 2); return " can't see straight!"; }
            case "minecraft:resistance" -> { target.status.put(TurnBattle.Status.GUARD, 2); return " braced itself!"; }
            case "minecraft:speed" -> { target.status.put(TurnBattle.Status.HASTE, 3); return " sped up!"; }
            default -> { return null; }
        }
    }

    private void endOfRound(List<Event> ev) {
        for (int i = 0; i < SLOTS; i++) if (slotActive(i) && field[i].has(TurnBattle.Status.POISON)) {
            TurnBattle.Fighter f = field[i]; double d = Math.max(1.0, f.maxHp / 12.0);
            f.hp = Math.max(0, f.hp - d);
            ev.add(e(1, -1, i, null, f.name + " is hurt by poison. " + Math.round(d) + " damage.", true, false, 1, ""));
            if (!f.alive()) { afterAllyDown(i, ev); if (outcome != Outcome.ONGOING) return; }
        }
        if (foe.has(TurnBattle.Status.POISON) && foe.alive()) {
            double d = Math.max(1.0, foe.maxHp / 12.0); foe.hp = Math.max(0, foe.hp - d);
            ev.add(e(0, firstActiveSlot(), -1, null, foe.name + " is hurt by poison. " + Math.round(d) + " damage.", true, false, 1, ""));
            if (!foe.alive()) { outcome = Outcome.WIN; ev.add(e(0, firstActiveSlot(), -1, null, foe.name + " fainted!", false, false, 1, "")); return; }
        }
        List<TurnBattle.Fighter> all = new ArrayList<>(Arrays.asList(field)); all.addAll(bench); all.add(foe);
        for (TurnBattle.Fighter f : all) if (f != null) {
            f.cooldown.replaceAll((k, v) -> Math.max(0, v - 1));
            f.status.replaceAll((k, v) -> Math.max(0, v - 1));
        }
    }
}
