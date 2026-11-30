import dev.mythlings.core.*;
import java.util.*;
public class TownLoreTest {
    static void check(boolean ok, String m) { if (!ok) throw new AssertionError(m); }
    public static void main(String[] a) {
        Set<String> ids = new HashSet<>(), titles = new HashSet<>();
        for (TownLore.Tale t : TownLore.tales()) {
            check(ids.add(t.id()) && titles.add(t.title()), "duplicate " + t.id());
            check(t.title().length() <= 32, "title " + t.id());
            check(!t.pages().isEmpty() && t.pages().size() <= 4, "pages " + t.id());
            for (String p : t.pages()) check(!p.isBlank() && p.length() <= TownLore.MAX_PAGE, "page length " + t.id());
        }
        check(TownLore.tales().size() >= 60, "at least 60 tales: " + TownLore.tales().size());
        check(new HashSet<>(TownLore.rumours()).size() == TownLore.rumours().size() && TownLore.rumours().size() >= 40, "40 distinct rumours");
        for (String r : TownLore.rumours()) check(r.length() <= TownLore.MAX_RUMOUR, "rumour length: " + r);
        Set<String> seen = new HashSet<>(); for (int i = 0; i < TownLore.tales().size(); i++) seen.add(TownLore.next(i).id());
        check(seen.size() == TownLore.tales().size(), "every tale told once before repeating");
        check(TownLore.next(-1) != null && TownLore.rumour(-5) != null, "negative counters are safe");
        System.out.println("TownLoreTest passed (" + TownLore.tales().size() + " tales, " + TownLore.rumours().size() + " rumours)");
    }
}
