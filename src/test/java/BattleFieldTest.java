import dev.mythlings.core.*;
public class BattleFieldTest {
    public static void main(String[] a) {
        int f = 0;
        if (BattleField.weatherMult(BattleField.Weather.STORM, MythType.SPARK) <= 1) f++;
        if (BattleField.weatherMult(BattleField.Weather.RAIN, MythType.FLAME) >= 1) f++;
        if (BattleField.comboMult(true, true, false, false) <= 1) f++;
        if (BattleField.comboMult(true, false, false, true) != 1.0) f++;
        System.out.println(f + " failures");
    }
}
