import dev.mythlings.core.*;
public class BattleFieldTest {
    public static void main(String[] a) {
        int f = 0;
        if (BattleField.weatherMult(BattleField.Weather.STORM, MythType.SPARK) <= 1) f++;
        if (BattleField.weatherMult(BattleField.Weather.RAIN, MythType.FLAME) >= 1) f++;
        if (BattleField.comboMult(true, true, false, false) <= 1) f++;
        if (BattleField.comboMult(true, false, false, true) != 1.0) f++;
        if (!Wings.meter(-1).contains("\u2588\u2588\u2588\u2588\u2588\u2588\u2588\u2588\u2588\u2588")) f++;
        if (Wings.meter(Wings.OVERDRIVE_TICKS).contains("\u2588")) f++;
        if (Wings.overdriveSpeed(Wings.OVERDRIVE_TICKS + 10, true) <= 0 || Wings.overdriveSpeed(Wings.OVERDRIVE_TICKS + 10, false) != 0) f++;
        System.out.println(f + " failures");
    }
}
