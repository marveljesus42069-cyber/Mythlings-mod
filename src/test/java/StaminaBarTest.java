import dev.mythlings.core.*;
public class StaminaBarTest {
    static void check(boolean ok, String m) { if (!ok) throw new AssertionError(m); }
    public static void main(String[] a) {
        check(StaminaBar.bar(1).equals("▮".repeat(20)) && StaminaBar.bar(0).equals("▯".repeat(20)) && StaminaBar.bar(0.5).chars().filter(c -> c == '▮').count() == 10, "cells");
        check(StaminaBar.bar(2).length() == 20 && StaminaBar.bar(-1).length() == 20, "clamped");
        check(StaminaBar.rgb(0.9) == 0x55FF55 && StaminaBar.rgb(0.4) == 0xFFDD33 && StaminaBar.rgb(0.1) == 0xFF5555, "colours");
        check(StaminaBar.show(0.5, false, 999) && !StaminaBar.show(1, false, 999) && StaminaBar.show(1, true, 999) && StaminaBar.show(1, false, 10), "show rules");
        check(StaminaBar.label(0.25, true).equals("Flight 25%"), "label");
        System.out.println("StaminaBarTest passed");
    }
}
