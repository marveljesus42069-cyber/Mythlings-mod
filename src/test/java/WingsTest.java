import dev.mythlings.core.Wings;

/** Mythlite Wings speed + trail numbers. Run from the repo root. */
public class WingsTest {
    static void check(boolean ok, String m) { if (!ok) throw new AssertionError(m); System.out.println("ok  " + m); }

    public static void main(String[] a) {
        check(Wings.OVERDRIVE_SPEED * 20 == 100.0 && Wings.OVERDRIVE_TICKS == 100 && Wings.OVERDRIVE_COOLDOWN_TICKS == 1200, "overdrive: 100 blocks/second for 5 seconds, once a minute");
        check(Wings.overdriveSpeed(0) > 0 && Wings.overdriveSpeed(0) < Wings.OVERDRIVE_SPEED && Wings.overdriveSpeed(10) == Wings.OVERDRIVE_SPEED && Wings.overdriveSpeed(100) == 0 && Wings.overdriveSpeed(-1) == 0, "overdrive ramps in, holds, ends");
        check(Wings.cooldownLeft(0) == 1200 && Wings.cooldownLeft(1200) == 0 && Wings.cooldownLeft(5000) == 0, "overdrive recharge");
        check(Wings.TOP * 20 == 50.0, "top speed is exactly 50 blocks/second");
        check(Wings.nextSpeed(1.0, true) > 1.0 && Wings.nextSpeed(1.0, false) == 1.0, "forward accelerates, otherwise speed is kept");
        check(Wings.nextSpeed(2.45, true) == Wings.TOP && Wings.nextSpeed(9.0, false) == Wings.TOP, "never above 50 blocks/second");
        double s = 0.8; int ticks = 0; while (s < Wings.TOP) { s = Wings.nextSpeed(s, true); ticks++; }
        check(ticks <= 40, "reaches 50 b/s from a normal glide in under 2 seconds (" + ticks + " ticks)");
        check(Wings.trailActive(2.5) && Wings.trailActive(2.4999) && !Wings.trailActive(2.0) && !Wings.trailActive(1.6), "trail only at 50 blocks/second");
        check(Wings.trailPoints(0.1) == 1 && Wings.trailPoints(2.5) * 0.6 >= 2.5, "trail points leave no gaps");
        check(java.nio.file.Files.exists(java.nio.file.Paths.get("src/main/resources/assets/mythlings/textures/item/mythlite_wings.png")), "wings icon exists");
    }
}
