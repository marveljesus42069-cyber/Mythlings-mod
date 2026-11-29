import dev.mythlings.core.*;
public class LoreTextTest {
    public static void main(String[] a) {
        int n = 0, noBlurb = 0;
        for (Species s : Species.all()) {
            String f = LoreText.fieldNote(s); n++;
            if (f.length() < 40 || f.contains("null")) throw new AssertionError("bad note for " + s.id() + ": " + f);
            if (s.blurb() == null || s.blurb().isBlank()) noBlurb++;
        }
        if (n < 1005) throw new AssertionError("species " + n);
        System.out.println("LoreTextTest passed (" + n + " species, " + noBlurb + " without own blurb)");
    }
}
