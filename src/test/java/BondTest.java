import dev.mythlings.core.Bond;

public class BondTest {
    static void check(boolean ok, String m) { if (!ok) throw new AssertionError(m); System.out.println("ok  " + m); }
    public static void main(String[] a) {
        Bond b = new Bond();
        check(b.level() == 0 && b.levelName().equals("Wary"), "starts Wary");
        for (int i = 0; i < 5000; i++) b.addPassive();
        check(b.points() == Bond.PASSIVE_CAP && b.level() == 2, "passive growth stops at Trusted");
        check(b.feed(80) && b.points() == 380, "treat adds points");
        check(!b.feed(80) && b.points() == 380, "second treat refused during cooldown");
        for (int i = 0; i < Bond.TREAT_COOLDOWN; i++) b.tick();
        check(b.feed(300) && b.level() == 3, "after cooldown, treats reach Devoted");
        for (int i = 0; i < 20; i++) { for (int t = 0; t < Bond.TREAT_COOLDOWN; t++) b.tick(); b.feed(300); }
        check(b.points() == Bond.MAX && b.level() == 4 && b.toNext() == 0, "caps at 1000, Soulbound");
        check(!b.feed(10), "Soulbound refuses more treats");
        Bond c = new Bond(); c.load(b.save());
        check(c.points() == b.points() && c.level() == 4, "save/load round trip");
        c.load("x,y"); check(c.points() == 0, "bad data resets safely");
        Bond q = new Bond(); check(q.feed(450, 400) && q.points() == 450, "better treat gains");
        for (int i = 0; i < 400; i++) q.tick(); check(q.feed(180, 1200), "better treat has a shorter wait");
        System.out.println("BondTest passed");
    }
}
