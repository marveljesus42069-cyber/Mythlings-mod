import dev.mythlings.core.*;
public class BossTest {
    public static void main(String[] a) {
        int f = 0;
        if (MythicBoss.phase(1.0) != 0) f++;
        if (MythicBoss.phase(0.75) != 1) f++;
        if (MythicBoss.phase(0.2) != 3) f++;
        if (MythicBoss.enraged(100)) f++;
        if (!MythicBoss.enraged(MythicBoss.ENRAGE_TICKS)) f++;
        if (MythicBoss.damageMult(3, true) <= MythicBoss.damageMult(3, false)) f++;
        System.out.println(f + " failures");
    }
}
