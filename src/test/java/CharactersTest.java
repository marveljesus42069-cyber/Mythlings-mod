import dev.mythlings.core.*;
import java.util.*;

public class CharactersTest {
    static void check(boolean ok, String m) { if (!ok) throw new AssertionError(m); }
    public static void main(String[] a) {
        Set<String> ids = new HashSet<>(); int stories = 0;
        for (Characters.Character c : Characters.all()) {
            check(!c.name().isBlank() && c.greetings().size() >= 3 && !c.doneLine().isBlank(), c.id() + ": greetings");
            check(c.stories().size() >= 4, c.id() + ": at least 4 stories");
            check(c.gift() != null && c.gift().count() > 0, c.id() + ": has a gift");
            check(c.kind() != Characters.Kind.GUIDE || (c.guidePrefix() != null && c.guideLine().contains("{dir}")), c.id() + ": guide line");
            for (Characters.Story s : c.stories()) {
                check(ids.add(s.id()), "duplicate story " + s.id());
                check(s.title().length() <= 32 && !s.pages().isEmpty() && s.pages().size() <= 4, "story shape " + s.id());
                for (String p : s.pages()) check(!p.isBlank() && p.length() <= Characters.MAX_PAGE, "page length " + s.id() + " (" + p.length() + ")");
                stories++;
            }
        }
        java.nio.file.Path items = java.nio.file.Paths.get("src/main/resources/assets/mythlings/items");
        for (Characters.Character c : Characters.all()) check(java.nio.file.Files.exists(items.resolve(c.gift().item() + ".json")), c.id() + ": gift item exists: " + c.gift().item());
        for (Characters.Milestone m : Characters.milestones()) check(java.nio.file.Files.exists(items.resolve(m.item() + ".json")), "milestone item exists: " + m.item());
        check(Characters.all().size() >= 13, "13+ characters");
        check(stories == Characters.totalStories(), "story count");
        int last = 0; for (Characters.Milestone m : Characters.milestones()) { check(m.stories() > last && m.stories() <= stories, "milestones ascend and are reachable"); last = m.stories(); }
        check(Compass.dir(10, 0).equals("east") && Compass.dir(0, -10).equals("north") && Compass.dir(-5, 5).equals("south-west"), "compass");
        System.out.println("CharactersTest passed (" + Characters.all().size() + " characters, " + stories + " stories)");
    }
}
