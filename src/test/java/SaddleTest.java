import dev.mythlings.core.SaddleStyles;
public class SaddleTest {
    public static void main(String[] a) {
        int f = 0; String s = "none";
        for (int i = 0; i < SaddleStyles.IDS.length; i++) s = SaddleStyles.next(s);
        if (!s.equals("none")) f++;
        if (!SaddleStyles.next("bogus").equals("ember")) f++;
        System.out.println(f + " failures");
    }
}
