package dev.mythlings.core;

import java.util.*;

/**
 * Text for in-world books (legendary vault fragments and Titan lectern pages), written from LORE.md. Pure Java (LoreBooksTest).
 * Each page is at most {@link #MAX_PAGE} characters so it fits a written book page; a book has at most {@link #MAX_PAGES} pages.
 * Wiring (loot-table written books / lectern block entity) is not done yet.
 */
public final class LoreBooks {
    private LoreBooks() {}
    public static final int MAX_PAGE = 250, MAX_PAGES = 4;
    public record Book(String id, String title, String author, List<String> pages) {}

    private static final Map<String, Book> BOOKS = new LinkedHashMap<>();
    private static void add(String id, String title, String... pages) { BOOKS.put(id, new Book(id, title, "A Listener", List.of(pages))); }
    public static Book byId(String id) { return BOOKS.get(id); }
    public static Collection<Book> all() { return Collections.unmodifiableCollection(BOOKS.values()); }

    static {
        add("auralith", "The Dawn-Note", "Auralith was the first note struck, and it has not stopped ringing.", "Its halo turns because the sound has not finished leaving it. Wake it at dawn, and listen.");
        add("hush", "The Rest Between", "Hush is not silence. Silence is what the Titans keep.", "Hush is the pause a musician takes so the next note can mean something. It sleeps where the moon does not reach.");
        add("tumbledown", "The Low Drone", "Under every mountain a single note holds up the rest.", "Tumbledown is that note. When it shifts, stones fall, and the old cairns were built to say sorry.");
        add("ostinato", "A Phrase Without End", "Ostinato repeats and never resolves.", "The makers built a hall for it so the phrase would have somewhere to echo. They say the hall is louder at night.");
        add("oomphalo", "The Swell", "Oomphalo rises like a wave and falls like one.", "The Spiral was dug so its swell could turn in a circle and never break on a shore.");
        add("nivalune", "The Held Breath", "Before every chord, a breath. Nivalune is that breath.", "It is cold because the world is waiting. Do not rush it.");
        add("kilnagog", "The First Forge", "The beat of Kilnagog lit the first forge, and the first smith learned to listen.", "The Forge still glows. The metal there is Mythlite, the Hum gone solid.");
        add("eldervine", "The Slow Note", "Eldervine hums so slowly that seeds hear it as a season.", "Greenheart grows around it. Plant something nearby and see how it answers.");
        add("horologon", "The Tick", "Horologon counts how long the song has played.", "Its count is long, and nobody has found the number it started from. The Clockwork shrine keeps a place for the final tick.");
        add("scorvane", "The Sour Note", "Every song needs one note that does not belong.", "Scorvane knows this and wears it proudly. Do not mistake it for an enemy of the others.");
        add("titan_lectern_1", "On the Wyrmspine", "The Titans are older than the Choir. The mountain grew around the nest.", "They are not notes. They are the silence the song is written against.");
        add("titan_lectern_2", "Titan Fragments", "A Titan sheds scales, and in each scale is a little of the silence.", "Carry a fragment carefully. It makes loud things quiet, and quiet things heavy.");
    }
}
