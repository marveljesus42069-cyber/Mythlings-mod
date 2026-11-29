import dev.mythlings.core.Boosts;

public class BoostsTest {
    static void check(boolean ok, String m) { if (!ok) throw new AssertionError(m); System.out.println("ok  " + m); }
    public static void main(String[] a) {
        Boosts b = new Boosts();
        check(!b.any() && b.attackMult() == 1.0 && b.takenMult() == 1.0, "fresh: no boosts, neutral multipliers");
        check(b.apply(Boosts.Kind.ATTACK) && b.attackMult() > 1.0, "attack boost applies");
        check(!b.apply(Boosts.Kind.ATTACK), "cannot re-dose while above half time (no stacking / waste)");
        for (int i = 0; i < Boosts.DURATION / 2 + 1; i++) b.tick();
        check(b.apply(Boosts.Kind.ATTACK) && b.remaining(Boosts.Kind.ATTACK) == Boosts.DURATION, "re-dose after half resets to full, never beyond");
        for (int i = 0; i < Boosts.DURATION; i++) b.tick();
        check(!b.active(Boosts.Kind.ATTACK) && b.attackMult() == 1.0, "boost expires");
        b.apply(Boosts.Kind.CRITICAL); b.apply(Boosts.Kind.RESISTANCE);
        check(b.critChance(0.0625f) == Boosts.BOOSTED_CRIT && b.takenMult() < 1.0, "crit and resistance effects");
        Boosts c = new Boosts(); c.load(b.save());
        check(c.remaining(Boosts.Kind.CRITICAL) == b.remaining(Boosts.Kind.CRITICAL), "save/load round trip");
        c.load("garbage,,-5,99999"); check(c.remaining(Boosts.Kind.DEFENSE) == 0 && c.remaining(Boosts.Kind.SPEED) <= Boosts.DURATION, "bad save data is clamped");
        System.out.println("BoostsTest passed");
    }
}
