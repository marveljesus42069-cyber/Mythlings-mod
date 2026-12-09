package dev.mythlings.core;

import java.util.*;

/**
 * Turn-based battle between ONE owned Mythling (side 0, the player's) and ONE wild Mythling (side 1).
 * Used only for Mythling-vs-Mythling fights; fights against vanilla mobs stay real-time.
 *
 * Each round: the player picks a move (or RUN), the wild one picks automatically, the faster one acts first.
 * Pure Java (no Minecraft types) so it is unit tested (TurnBattleTest). Health is real entity health: the server copies
 * the HP after every event back onto the entities, so a fainted/damaged Mythling is really damaged afterwards.
 */
public final class TurnBattle {
    public enum Outcome { ONGOING, WIN, LOSE, FLED }
    public enum Status { POISON, SLOW, WEAK, BLIND, GUARD, HASTE }

    public static final Ability STRUGGLE = new Ability("struggle", "Struggle", MythType.NORMAL, AbilityKind.MELEE, 30, 0, 2.0, 0, null, 0);
    public static final int RUN = -1;
    public static final double CRIT = 0.0625, ACCURACY = 0.95, BLIND_MISS = 0.35, EFFECT_CHANCE = 0.8;

    /** One fighter. HP is in real health points. */
    public static final class Fighter {
        public final String name; public final MythType type; public final int level;
        public final double maxHp; public double hp;
        public final int attack, defense, speed; public final boolean shiny;
        public final List<Ability> moves;
        final Map<String, Integer> cooldown = new HashMap<>();
        final EnumMap<Status, Integer> status = new EnumMap<>(Status.class);

        public Fighter(String name, MythType type, int level, double hp, double maxHp, int attack, int defense, int speed,
                       boolean shiny, List<Ability> moves) {
            this.name = name; this.type = type; this.level = level; this.maxHp = Math.max(1, maxHp);
            this.hp = Math.max(0, Math.min(hp, this.maxHp)); this.attack = attack; this.defense = defense; this.speed = speed;
            this.shiny = shiny; this.moves = List.copyOf(moves);
        }

        /** Convenience: stats straight from the species table and level (no forms / boosts). */
        public static Fighter of(Species s, int level, boolean shiny, double hpFraction) {
            double max = Levels.scaled(s.hp(), level);
            Fighter f = new Fighter(s.displayName(), s.type(), level, max * hpFraction, max, Levels.scaled(s.attack(), level),
                    Levels.scaled(s.defense(), level), (int) Math.max(1, Math.round(s.speed() * Levels.speedMult(level))), shiny, BattleMoves.forBattle(s, level));
            f.cooldown.put(f.moves.get(f.moves.size() - 1).id(), BattleMoves.ULTRA_CHARGE_ROUNDS);     // the Ultra charges for a few rounds first
            return f;
        }

        public int cooldownLeft(Ability a) { return cooldown.getOrDefault(a.id(), 0); }
        public boolean has(Status s) { return status.getOrDefault(s, 0) > 0; }
        public boolean alive() { return hp > 0; }
        public double effectiveSpeed() { return speed * (has(Status.SLOW) ? 0.5 : 1.0) * (has(Status.HASTE) ? 1.5 : 1.0); }
        /** Moves that can be picked this turn. If none, the only option is Struggle. */
        public List<Ability> usable() {
            List<Ability> l = new ArrayList<>();
            for (Ability a : moves) if (cooldownLeft(a) <= 0 && !(a.kind() == AbilityKind.HEAL && hp >= maxHp)) l.add(a);
            if (l.isEmpty()) l.add(STRUGGLE);
            return l;
        }
        public String statusText() {
            StringBuilder sb = new StringBuilder();
            for (var e : status.entrySet()) if (e.getValue() > 0) { if (sb.length() > 0) sb.append(' '); sb.append(e.getKey().name().toLowerCase(Locale.ROOT)); }
            return sb.toString();
        }
    }

    /** One thing that happened. hpMine / hpFoe are the HP values AFTER it, so a client or server can replay them in order. */
    public record Event(int actor, String moveId, String text, double hpMine, double hpFoe, boolean hit, boolean crit, double mult) {}

    public final Fighter mine, foe;
    private final Random rnd;
    public BattleField.Weather weather = BattleField.Weather.CLEAR;
    private int round = 0;
    private Outcome outcome = Outcome.ONGOING;

    public TurnBattle(Fighter mine, Fighter foe, Random rnd) { this.mine = mine; this.foe = foe; this.rnd = rnd; }

    public Outcome outcome() { return outcome; }
    public int round() { return round; }
    public Fighter side(int i) { return i == 0 ? mine : foe; }

    /** Turns a move is unavailable after use. 20-tick moves can be spammed; 400-tick moves sit out 4 turns. */
    public static int turnCooldown(Ability a) { return Math.max(0, Math.min(a.id().startsWith("ultra_") ? 6 : 4, a.cooldownTicks() / 80)); }

    /** Plays one round. {@code choice} is an index into mine.moves, RUN, or (when every move is cooling down) 0 for Struggle. */
    public List<Event> playRound(int choice) {
        List<Event> ev = new ArrayList<>();
        if (outcome != Outcome.ONGOING) return ev;
        round++;
        Ability myMove = null;
        if (choice != RUN) {
            List<Ability> u = mine.usable();
            Ability want = choice >= 0 && choice < mine.moves.size() ? mine.moves.get(choice) : null;
            myMove = want != null && u.contains(want) ? want : (u.size() == 1 && u.get(0) == STRUGGLE ? STRUGGLE : null);
            if (myMove == null) { ev.add(ev("Pick a move that is ready.", 0, null)); round--; return ev; }   // invalid pick: no turn spent
        }
        if (choice == RUN) {
            double chance = runChance(mine, foe);
            if (rnd.nextDouble() < chance) {
                outcome = Outcome.FLED; ev.add(ev(mine.name + " got away safely!", 0, null)); return ev;
            }
            ev.add(ev(mine.name + " couldn't get away!", 0, null));
            act(1, foeMove(), ev);
        } else {
            Ability fm = foeMove();
            boolean mineFirst = mine.effectiveSpeed() > foe.effectiveSpeed() || (mine.effectiveSpeed() == foe.effectiveSpeed() && rnd.nextBoolean());
            if (mineFirst) { act(0, myMove, ev); if (outcome == Outcome.ONGOING) act(1, fm, ev); }
            else { act(1, fm, ev); if (outcome == Outcome.ONGOING) act(0, myMove, ev); }
        }
        if (outcome == Outcome.ONGOING) endOfRound(ev);
        return ev;
    }

    public static double runChance(Fighter me, Fighter foe) {
        double m = me.effectiveSpeed(), f = foe.effectiveSpeed();
        return Math.max(0.25, Math.min(0.95, 0.5 + 0.5 * (m - f) / Math.max(1.0, Math.max(m, f))));
    }

    /** Wild AI: best expected damage, heals when low, guards when hurt, with some randomness. */
    Ability foeMove() {
        Ability best = null; double bestScore = -1;
        double frac = foe.hp / foe.maxHp;
        for (Ability a : foe.usable()) {
            double mult = TypeChart.multiplier(a.type(), mine.type);
            double score = switch (a.kind()) {
                case HEAL -> frac < 0.4 ? 400 : -1;
                case SELF_GUARD -> (frac < 0.65 && !foe.has(Status.GUARD)) ? 110 : -1;
                case AREA -> a.power() * mult * 1.1;
                default -> a.power() * mult;
            };
            if (a == STRUGGLE) score = 1;
            score *= 0.85 + rnd.nextDouble() * 0.3;
            if (score > bestScore) { bestScore = score; best = a; }
        }
        return best == null ? STRUGGLE : best;
    }

    private Event ev(String text, int actor, String moveId) { return new Event(actor, moveId, text, mine.hp, foe.hp, false, false, 1.0); }

    private void act(int who, Ability a, List<Event> ev) {
        Fighter me = side(who), other = side(1 - who);
        if (!me.alive()) return;
        if (a != STRUGGLE) me.cooldown.put(a.id(), turnCooldown(a) + 1);
        switch (a.kind()) {
            case HEAL -> {
                double amt = Math.min(me.maxHp - me.hp, me.maxHp * a.power() / 100.0);
                me.hp += amt;
                ev.add(new Event(who, a.id(), me.name + " used " + a.name() + " and recovered " + Math.round(amt) + " HP.", mine.hp, foe.hp, true, false, 1.0));
            }
            case SELF_GUARD -> {
                applyEffect(me, a);
                ev.add(new Event(who, a.id(), me.name + " used " + a.name() + "!", mine.hp, foe.hp, true, false, 1.0));
            }
            default -> {
                if (me.has(Status.BLIND) && rnd.nextDouble() < BLIND_MISS || rnd.nextDouble() > ACCURACY) {
                    ev.add(new Event(who, a.id(), me.name + " used " + a.name() + " but missed!", mine.hp, foe.hp, false, false, 1.0));
                    return;
                }
                double mult = TypeChart.multiplier(a.type(), other.type);
                boolean crit = rnd.nextDouble() < CRIT;
                int atk = (int) Math.round(me.attack * (me.has(Status.WEAK) ? 0.75 : 1.0));
                double dmg = DamageCalc.damage(a.power(), atk, other.defense, mult, me.shiny, crit);
                dmg *= BattleField.weatherMult(weather, a.type()) * BattleField.comboMult(other.has(Status.POISON), other.has(Status.WEAK), other.has(Status.BLIND), other.has(Status.SLOW));
                if (dmg > 0 && other.has(Status.GUARD)) dmg = Math.max(1.0, dmg * 0.5);
                other.hp = Math.max(0, other.hp - dmg);
                StringBuilder t = new StringBuilder(me.name + " used " + a.name() + "! " + Math.round(dmg) + " damage.");
                if (mult <= 0) t = new StringBuilder(me.name + " used " + a.name() + ". It has no effect.");
                else if (mult >= 2) t.append(" Super effective!");
                else if (mult < 1) t.append(" Not very effective...");
                if (crit && dmg > 0) t.append(" Critical hit!");
                if (other.alive() && a.effect() != null && mult > 0 && rnd.nextDouble() < EFFECT_CHANCE) {
                    String s = applyEffect(other, a);
                    if (s != null) t.append(' ').append(other.name).append(s);
                }
                ev.add(new Event(who, a.id(), t.toString(), mine.hp, foe.hp, dmg > 0, crit, mult));
                if (!other.alive()) {
                    outcome = who == 0 ? Outcome.WIN : Outcome.LOSE;
                    ev.add(ev(other.name + " fainted!", who, null));
                }
            }
        }
    }

    /** Maps the real-time mob effect of a move onto a battle status. Returns a short text, or null if it maps to nothing. */
    private String applyEffect(Fighter target, Ability a) {
        if (a.effect() == null) return null;
        switch (a.effect()) {
            case "minecraft:poison" -> { target.status.put(Status.POISON, 3); return " was poisoned!"; }
            case "minecraft:slowness" -> { target.status.put(Status.SLOW, 3); return " slowed down!"; }
            case "minecraft:weakness" -> { target.status.put(Status.WEAK, 3); return " grew weak!"; }
            case "minecraft:blindness", "minecraft:darkness", "minecraft:nausea" -> { target.status.put(Status.BLIND, 2); return " can't see straight!"; }
            case "minecraft:resistance" -> { target.status.put(Status.GUARD, 2); return " braced itself!"; }
            case "minecraft:speed" -> { target.status.put(Status.HASTE, 3); return " sped up!"; }
            default -> { return null; }
        }
    }

    private void endOfRound(List<Event> ev) {
        for (int i = 0; i < 2; i++) {
            Fighter f = side(i);
            if (f.has(Status.POISON) && f.alive()) {
                double d = Math.max(1.0, f.maxHp / 12.0);
                f.hp = Math.max(0, f.hp - d);
                ev.add(new Event(i, null, f.name + " is hurt by poison. " + Math.round(d) + " damage.", mine.hp, foe.hp, true, false, 1.0));
                if (!f.alive()) { outcome = i == 1 ? Outcome.WIN : Outcome.LOSE; ev.add(ev(f.name + " fainted!", 1 - i, null)); return; }
            }
        }
        for (int i = 0; i < 2; i++) {
            Fighter f = side(i);
            f.cooldown.replaceAll((k, v) -> Math.max(0, v - 1));
            f.status.replaceAll((k, v) -> Math.max(0, v - 1));
        }
    }
}
