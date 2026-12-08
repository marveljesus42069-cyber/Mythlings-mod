package dev.mythlings.core;

/** Scanner flavour text, built from a species' own blurb plus lore lines for its type, temperament and rarity (see LORE.md). Pure Java (LoreTextTest). */
public final class LoreText {
    private LoreText() {}

    public static String typeLine(MythType t) {
        return switch (t) {
            case NORMAL -> "Its note is the plain hum, the Hum before it has picked a voice.";
            case FLAME -> "Its note is the furnace-beat; it keeps warm what it loves.";
            case TIDE -> "Its note is the swell; it moves like something remembering the sea.";
            case GROVE -> "Its note is the slow one that lets seeds listen.";
            case SPARK -> "Its note is the phrase that never resolves.";
            case FROST -> "Its note is the held breath before a chord.";
            case GALE -> "Its note is the glissando; it is never quite where you left it.";
            case STONE -> "Its note is the low drone under every mountain.";
            case VENOM -> "Its note is the sour one, which every song needs.";
            case SHADE -> "Its note is the rest between notes.";
            case RADIANT -> "Its note is the dawn, struck once and still ringing.";
            case GEAR -> "Its note is the tick that counts how long the song has played.";
        };
    }

    public static String temperamentLine(Temperament t) {
        return switch (t) {
            case PEACEFUL -> "Listeners call it gentle.";
            case CURIOUS -> "It will follow a Listener just to hear what they hear.";
            case SHY -> "It hides when the Hum goes quiet, so approach slowly.";
            case TERRITORIAL -> "It guards its patch; give it room.";
            case AGGRESSIVE -> "It hears threats in every footstep.";
            default -> "Field-guides disagree about its mood.";
        };
    }

    public static String rarityLine(Rarity r) {
        return switch (r) {
            case COMMON -> "";
            case UNCOMMON -> "Seen now and then.";
            case RARE -> "Few Listeners have heard one.";
            case EPIC -> "Spoken of in field-guides, rarely seen.";
            case MYTHIC -> "Older than the Choir. Nobody agrees on what it is, only that it is the best of everything.";
            case LEGENDARY -> "One of the first notes. Treat it as an instrument, not a prize.";
        };
    }

    /** Full field note: the species blurb, then type, temperament and rarity lines. */
    public static String fieldNote(Species s) {
        StringBuilder b = new StringBuilder(s.blurb() == null ? "" : s.blurb().trim());
        for (String l : new String[]{typeLine(s.type()), temperamentLine(s.temperament()), rarityLine(s.rarity())})
            if (!l.isEmpty()) { if (b.length() > 0) b.append(' '); b.append(l); }
        return b.toString();
    }
}
