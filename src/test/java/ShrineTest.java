import dev.mythlings.core.ShrineRule;
public class ShrineTest {
    public static void main(String[] a) {
        int n = 0, bad = 0; int[] per = new int[5];
        for (int x = -150; x < 150; x++) for (int z = -150; z < 150; z++) { int s = ShrineRule.shrineFor(x, z); if (s >= 0) { n++; per[s]++; if (s > 4) bad++; } }
        double rate = n / 90000.0;
        int f = bad + (rate > 1.0 / 300 || rate < 1.0 / 1200 ? 1 : 0);
        for (int p : per) if (p == 0) f++;
        System.out.println(f + " failures (" + n + " shrines)");
    }
}
