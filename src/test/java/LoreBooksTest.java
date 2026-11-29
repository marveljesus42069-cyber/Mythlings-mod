import dev.mythlings.core.*;
public class LoreBooksTest {
    public static void main(String[] a) {
        for (var b : LoreBooks.all()) {
            if (b.pages().isEmpty() || b.pages().size() > LoreBooks.MAX_PAGES) throw new AssertionError("pages " + b.id());
            for (String p : b.pages()) if (p.isBlank() || p.length() > LoreBooks.MAX_PAGE) throw new AssertionError("page length " + b.id());
            if (b.title().length() > 32) throw new AssertionError("title " + b.id());
        }
        String[] legendary = {"auralith","hush","tumbledown","ostinato","oomphalo","nivalune","kilnagog","eldervine","horologon","scorvane"};
        for (String id : legendary) { if (LoreBooks.byId(id) == null) throw new AssertionError("missing " + id); if (Species.byId(id) == null) throw new AssertionError("no species " + id); }
        System.out.println("LoreBooksTest passed (" + LoreBooks.all().size() + " books)");
    }
}
