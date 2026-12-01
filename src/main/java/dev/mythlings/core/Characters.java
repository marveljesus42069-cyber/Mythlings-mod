package dev.mythlings.core;

import java.util.*;

/**
 * Named people who live in the new structures (Hollow Archive, Ashen Arena, Hermit's Hollow, ...). Each is a villager tagged
 * {@code mythlings_npc:<id>} by the datapack; right-click tells their NEXT unheard story (each story once, then a closing line).
 * Finishing a character's stories gives a one-time gift; hearing stories across all characters unlocks global {@link Milestone}s.
 * GUIDE characters also point you at the nearest guaranteed structure of their speciality.
 * Pure Java (CharactersTest checks lengths, ids and that every datapack NPC tag exists). Text written from LORE.md.
 */
public final class Characters {
    private Characters() {}
    public static final int MAX_PAGE = 250;
    public static final String TAG_PREFIX = "mythlings_npc:";
    public enum Kind { STORY, GUIDE }
    public record Story(String id, String title, List<String> pages) {}
    public record Gift(String item, int count, String line) {}
    public record Character(String id, String name, String title, String profession, Kind kind, String guidePrefix, String guideLine,
                            List<String> greetings, List<Story> stories, Gift gift, String doneLine) {}
    public record Milestone(int stories, String title, String item, int count) {}

    private static final Map<String, Character> BY_ID = new LinkedHashMap<>();
    private static final List<Milestone> MILESTONES = new ArrayList<>();
    private static String cid, cname, ctitle, cprof, cguide, cguideLine, cdone; private static Kind ckind; private static Gift cgift;
    private static List<String> cgreet; private static List<Story> cstories;

    private static void flush() {
        if (cid != null) BY_ID.put(cid, new Character(cid, cname, ctitle, cprof, ckind, cguide, cguideLine, List.copyOf(cgreet), List.copyOf(cstories), cgift, cdone));
    }
    private static void who(String id, String name, String title, String prof, Kind kind, String guidePrefix, String guideLine, Gift gift, String done, String... greetings) {
        flush(); cid = id; cname = name; ctitle = title; cprof = prof; ckind = kind; cguide = guidePrefix; cguideLine = guideLine; cgift = gift; cdone = done;
        cgreet = Arrays.asList(greetings); cstories = new ArrayList<>();
    }
    private static void s(String id, String title, String... pages) { cstories.add(new Story(cid + "_" + id, title, List.of(pages))); }
    private static Gift g(String item, int n, String line) { return new Gift(item, n, line); }
    private static void m(int n, String title, String item, int count) { MILESTONES.add(new Milestone(n, title, item, count)); }

    public static Collection<Character> all() { return Collections.unmodifiableCollection(BY_ID.values()); }
    public static Character byId(String id) { return BY_ID.get(id); }
    public static List<Milestone> milestones() { return Collections.unmodifiableList(MILESTONES); }
    public static int totalStories() { int n = 0; for (Character c : BY_ID.values()) n += c.stories().size(); return n; }
    public static String tag(String id) { return TAG_PREFIX + id; }
    public static String heardTag(Story s) { return "mythlings_cs/" + s.id(); }
    public static String giftTag(String id) { return "mythlings_cg/" + id; }
    public static String milestoneTag(int n) { return "mythlings_cm/" + n; }

    /** Pretty name for a guaranteed-structure type id. */
    public static String prettyStructure(String type) {
        return switch (type) {
            case "shrine_dawnspire" -> "the Dawnspire, Auralith's altar";   case "shrine_moonless" -> "the Moonless Shrine, where Hush rests";
            case "shrine_cairn" -> "the Cairn, Tumbledown's altar";          case "shrine_choir" -> "the Copper Choir, Ostinato's hall";
            case "shrine_spiral" -> "the Spiral beneath the waves, Oomphalo's altar"; case "shrine_henge" -> "the Frost Henge, Nivalune's altar";
            case "shrine_forge" -> "the Cinder Forge, Kilnagog's altar";     case "shrine_greenheart" -> "the Greenheart, Eldervine's altar";
            case "shrine_clockwork" -> "the Clockwork Plaza, Horologon's altar"; case "shrine_stinger" -> "the Stinger, Scorvane's altar";
            case "wyrm_ribcage" -> "a Wyrm ribcage"; case "monolith" -> "a Monolith"; case "crystal_grotto" -> "a crystal grotto";
            default -> type.replace('_', ' ');
        };
    }

    static {
        who("archivist", "Wren", "the Archivist", "minecraft:librarian", Kind.STORY, null, null, g("experience_crystal", 3, "Take these. A story you have read is only half-learned until it has been lived."),
            "Wren has told you everything the shelves remember. Come back when you have more to add.",
            "Shh. The books are sleeping. Well. The ones that still have words.", "Mind the dust. It is mostly old paragraphs.", "Oh good, a reader. Sit. Not there, that is a chapter.");
        s("hollow", "Why the Archive Is Hollow", "Every book here was read until the words wore off. Not by people: by Shade Mythlings, who eat ink for the sound it makes drying.", "We stopped minding. A book a Shade has finished is blank but peaceful, and some say a little wiser for it.");
        s("first", "The First Listener", "The first Listener kept no diary. She hummed the Hum back at a Flame Mythling until it hummed too. That was the whole discovery.", "Everything since is footnotes, and I wrote most of them. Please do not ask for the index. There is no index.");
        s("overdue", "The Overdue Book", "One book was borrowed four hundred years ago: 'Gentle Uses of Thunder'. The borrower was a Spark Mythling. I have sent letters.", "It writes back, sometimes, in scorch marks. Last month it apologised. I am choosing to read the burn as sincere.");
        s("pages", "A Page Is a Promise", "Every Mythling you meet adds a page to your journal. Do not pad it: a page is only true if you met the creature, not its name.", "I have seen journals with every page filled and not a single memory in them. The Hum can tell. So can I.");

        who("arena_champion", "Marrow", "the Ashen Champion", "minecraft:weaponsmith", Kind.STORY, null, null, g("resistance_elixir", 2, "Drink it before the big one. Bow second. Make it look easy."),
            "I have told you every story the sand will let me. Go and fight someone interesting.",
            "Another challenger? Wonderful. The sand was getting lonely.", "Stretch first. Pride is the most common injury here.", "Welcome to the Ashen Arena. Please do not feed the crowd.");
        s("rules", "Rules of the Ring", "In the Ashen Arena there are three rules: no fighting in the stands, no cheating the bond, and no complaining about the sand.", "The sand is for losing on. It is soft. Everyone here has lost on it, and I have lost on it more than anyone, which is why I am Champion.");
        s("win", "What a Win Is", "A win is not the other Mythling fainting. A win is both partners walking out of the ring wanting to go again.", "I have beaten trainers who left hating the game. I count those as losses, and so does the sand.");
        s("cinder", "Cinder, My Rival", "I had a rival, Cinder, with a Flame partner that sneezed fire at the worst moments. We fought ten years and tied nine times.", "Last I heard, Cinder sells hot soup in the south. Best soup I have had. We argue about it by letter. I am winning.");
        s("bell", "The Last Bell", "Every tournament ends the same way: the Champion bows first. It is not politeness. It is so the challenger cannot see how tired I am.", "If you ever stand here, bow second, and make it look easy. It never is, and everyone in the stands knows it.");

        who("hermit", "Old Pim", "the Hermit", "minecraft:shepherd", Kind.STORY, null, null, g("mythling_recovery_kit", 3, "Keep these dry. And please do not tell anyone where I live."),
            "That is all of it. The kettle and I thank you for the company.",
            "Oh. Visitors. How loud of you.", "Quiet, please. The kettle is thinking.", "Come in, but do not touch the hat. It is load-bearing.");
        s("hat", "A Hat Is a Kind of Roof", "I live here because it is quiet. Not silent: quiet. The difference is about nine Mythlings per square mile.", "They come to the window. I put out berries. We do not discuss it. It is the best friendship I have ever had.");
        s("hush", "What the Hush Said", "I walked into Hushwood once and heard nothing for three days. On the fourth, something said, very softly, 'Thank you for being quiet.'", "I have not spoken above a murmur since. This is me shouting. Please do not repeat that to anyone.");
        s("soup", "The Soup Rule", "A Mythling will eat nearly anything a trusted friend hands it. That is the greatest compliment and the greatest danger in the world.", "Feed them well. Not often, not much, but well. And never anything you would not eat yourself. That is the whole of my wisdom.");
        s("stay", "Why I Stay", "People ask if I am lonely. I tell them the forest is full of voices if you stop talking over them.", "Then I go back inside and talk to my kettle, because even a hermit needs someone who does not answer back.");

        who("ranger", "Tavi", "the Ranger", "minecraft:fletcher", Kind.GUIDE, "shrine_", "The nearest shrine I know of is {what}, {far} {dir} of here.", g("mythling_tracker", 1, "A Tracker. Right-click to find wild Mythlings nearby. Do not lose it. I lose one a month."),
            "You have all my field notes. Go and write your own.",
            "Careful where you step. Those are Mythling tracks, and they are fresh.", "You walk like someone who has been told about the woods.", "Hello, traveller. The shrines are that way. Always that way.");
        s("land", "Reading the Land", "Shrines never sit on bare ground. Look for a ring of old stones, a stubborn tree, a place the wind goes around.", "If every Mythling in an area is facing the same way, follow their eyes. They are not looking at nothing.");
        s("ten", "The Ten Altars", "Ten altars, ten sleepers, each guarding the key to the next. The Choir is not a hunt. It is a long conversation, ten voices deep.", "Start at the Dawn, they say. But each altar's vault holds the next sigil, so follow the keys and you cannot go wrong.");
        s("tracks", "Missing Footprints", "Rangers do not track Mythlings by footprints. We track by what is missing: the birdsong, the insects, the grass bent the wrong way.", "A rare Mythling makes the world a little more careful. Learn to feel the care.");
        s("camp", "The Campfire Rule", "Never climb to a shrine at dusk without a lantern, a friend and a snack, in that order of importance.", "I have seen brave trainers turned back by an empty stomach. Hungry trainers argue with Mythlings, and Mythlings always win.");

        who("paleontologist", "Dr. Osk Fennick", "the Paleontologist", "minecraft:toolsmith", Kind.GUIDE, "wyrm_ribcage", "The nearest Wyrm ribcage I have charted is {far} {dir} of here.", g("rare_evolution_stone", 1, "Found in a dig, brushed for six weeks. It hums when you are patient."),
            "You have heard it all. Now go and brush something. Slowly.",
            "Careful! That is somebody's grandmother's femur.", "Do not sneeze. I mean it.", "Welcome, welcome. Mind the ancestors.");
        s("mumble", "Bones Do Not Lie, They Mumble", "This is a Wyrm rib. Wyrms were not Mythlings exactly. They were the Hum's first attempt at a mountain that could walk.", "They did not stay. They lay down one by one and the ground grew over them. The ribcages you find are their last sentences.");
        s("brush", "The Brush", "Fossil work is ninety percent brushing and ten percent being startled by a sneeze. The brush is my finest instrument.", "A sneeze at the wrong moment ruined a find in my first year. It was a perfectly good femur. It haunts me.");
        s("leap", "Mid-Leap", "Some old Mythlings were fossilised mid-leap. Their bones still hum faintly if you press an ear to them. I do. Often.", "My colleagues think I am eccentric. The bones think I am a good listener. Only one of those opinions matters.");
        s("heart", "Dragon Hearts", "Wyrm vaults hold hearts still warm after a thousand years. I have no explanation. I have a theory and a very long nap planned.", "Treat them with respect. A thing that kept beating that long has earned a say in what happens next.");

        who("astronomer", "Lumen Vesk", "the Astronomer", "minecraft:librarian", Kind.GUIDE, "monolith", "The nearest Monolith I know of is {far} {dir} of here. They hum in tune with the sky.", g("energy_recovery", 3, "Stardust, bottled. It recharges everything. Do not ask me how."),
            "I have told you all the stars I know. Look up. The rest are yours.",
            "Quiet! The sky is mid-sentence.", "Come look. No, higher. No. There.", "Good evening. It is always evening up here, in spirit.");
        s("slow", "The Slow Sky", "Look up for long enough and the stars move. Not the way the sun does. The way a thought does, slowly, towards you.", "I have watched one star for eleven years. It has not moved. I count that as the most exciting thing that has ever happened to me.");
        s("dark", "The Dark Between", "There is a place in the sky with no stars at all. We call it the Blackhole, because we are scientists, not poets.", "Poets call it the Drain. Both camps agree it is looking back. I try not to wave.");
        s("dragons", "Dragons Beyond the Last Star", "Two dragons live out past the last star: the Cosmic and the Alien. They are the sky's way of remembering what it once held.", "If you ever meet one, do not stare directly. Not for safety. For manners.");
        s("names", "Constellations of Home", "Every people names the stars for what it loves. Ours are named for Mythlings: the Spiral Fox, the Lantern Moth, the Napping Giant.", "That last one is most of the sky. We are a sleepy people.");

        who("fisher", "Captain Brine", "the Old Fisher", "minecraft:fisherman", Kind.STORY, null, null, g("supreme_healing_potion", 2, "For the day you pull up something that fights back. Keep it dry."),
            "That is every tale I have, and a few I have been saving. Go. The tide is changing.",
            "Mind the planks. The sea can tell when you are in a hurry.", "Ah. A land-person. Sit. Hold this. Do not let go.", "Fresh from the water. The jokes, I mean.");
        s("bart", "A Fish Called Bartholomew", "Every sailor has a fish they have never caught. Mine is Bartholomew. I know his name because he told me, by stealing my bait.", "I have fished this pier forty years. Bartholomew is still undefeated. I would be sad if he lost.");
        s("murmur", "Saltmurmur", "The sea around here murmurs because it is counting. Tide Mythlings keep the tally. Nobody knows what it is counting.", "The best guess is every wave that ever was. The worst guess is everything it plans to give back.");
        s("oomph", "The Tide-Note", "Out past the deep, where the water goes dark and cold, there is a spiral that sings. Sailors call it Oomphalo, the Tide-Note.", "I have heard it twice. The first time I wept. The second time I made tea. Both are correct.");
        s("knots", "Knots", "A fisherman's knot is a promise to the sea. A bad knot is a broken promise, and the sea remembers.", "Same goes for orbs and bonds. Tie it well, tie it honestly, and check it again on a stormy night.");

        who("poacher", "Dax", "the Reformed Poacher", "minecraft:leatherworker", Kind.STORY, null, null, g("revive_feather", 2, "I earned these the wrong way. Use them the right way. That is the only apology I have."),
            "That is the whole confession. Go and be better than I was.",
            "I will not run. I am done running.", "You can look at the cages. Everybody does, at first.", "Do not worry. I only trap regrets now.");
        s("cages", "The Cages", "I used to sell Mythlings. Not for money mostly: for the thrill. The empty cages out back are my confession.", "The first one I caught looked at me, then at the open door I had left, then back at me. It stayed a minute. I was never the same.");
        s("learned", "What I Learned", "Orbs are not cages. A cage keeps something against its will. An orb keeps something that chose to come.", "I did it wrong for years. A Mythling that does not want to be caught will not be. A tired one just lets you think you won.");
        s("debt", "The Debt", "I set free forty-one of them, one at a time, over a year. Each paused at the edge of the clearing and looked back.", "I still do not know whether it was gratitude or concern. I decided to accept either.");
        s("after", "To Those Who Follow", "If you catch Mythlings, you owe them something. Keep them fed, keep them honest, and let them rest more than you think.", "I am not asking forgiveness. I am asking you to be better at this than I was. It is not hard. It just has to be daily.");

        who("caretaker", "Auntie Bloom", "the Nursery Keeper", "minecraft:farmer", Kind.STORY, null, null, g("gourmet_bond_treat", 4, "For your partner. Sticky, but sincere. Do not eat them yourself. I checked."),
            "You have met the whole Nursery now. Sleep well. Quietly.",
            "Shhh. Naptime. Whisper with your eyes.", "Mind the hay. The hay is everywhere.", "Oh, a new face. Wash your hands, dear. They put everything in their mouths.");
        s("sticky", "Small and Sticky", "Young Mythlings are the stickiest creatures alive. Everything is a toy, a meal or a bed, and often all three at once.", "I would not change it for the world. I would, however, change the hay situation. It is everywhere.");
        s("naps", "The Nap Schedule", "Rule one of the Nursery: nobody is woken from a nap, including me. Rule two: see rule one. There are no further rules.", "Order is easier when everyone is asleep. Please step quietly. The hay is judging you.");
        s("word", "First Words", "Mythlings do not speak, but they do say a first thing. A chirp, a flicker, a tiny shake of the head. You will know it when you hear it.", "Mine said 'bwip' and has never said it since. I treasure that bwip more than any trophy in this garden.");
        s("leave", "Letting Go", "The hardest part of the Nursery is watching them leave. A good keeper raises them a little bit ready and a lot brave.", "They always come back to visit, usually when there is soup. I have started making extra, just in case.");

        who("grave_keeper", "Sexton Hollin", "the Grave Keeper", "minecraft:cleric", Kind.STORY, null, null, g("ancient_healing_elixir", 1, "For a day you hope never comes. Keep it, and be gentle with yourself."),
            "That is all I know. Light a candle on your way out. Any candle. Any window.",
            "Gently, please. They are listening, in their way.", "You may speak. We are not so quiet as all that.", "Welcome. Please do not trample the daisies. They are the residents.");
        s("rest", "A Place to Rest", "Mythlings do not die the way we do. They go quiet, then they go home to the Hum. The stones here are for us, not for them.", "A stone says: you were here, you mattered, and someone remembered your name a little while.");
        s("epitaph", "Epitaphs", "I write each epitaph myself and keep them short. A long one is a eulogy, and eulogies are for the living to feel better.", "'Good Shade. Excellent at hiding.' That one took me a week. I hope they hide very well, wherever they are.");
        s("candle", "The Candle Custom", "Light a candle for any Mythling you have lost. It does not have to be at a grave. A windowsill is plenty.", "The Hum carries light a long way. Every candle is a tiny lighthouse for something coming home.");
        s("stays", "What They Leave", "When a Mythling goes, something stays. A habit, a sound, a way of waiting by the door. Pay attention to what stays.", "That is the real memorial. The stone is just a reminder to go and look for it.");

        who("wayfarer", "Juniper", "the Wayfarer", "minecraft:shepherd", Kind.STORY, null, null, g("healing_berry", 12, "Road snacks. They keep. They are also the best thing I have ever shared."),
            "That is every road I have been down twice. The rest I am saving for a good fire.",
            "Hello! I have been everywhere and I have opinions about all of it.", "Sit. Share the fire. Share the gossip.", "A fellow traveller. Good. My feet were running out of things to say to me.");
        s("road", "The Long Road", "I have walked every road in the world, and two that were not on any map. One had a very rude goose on it.", "The goose is still undefeated. I carry a snack for it now. It is the most honest relationship I have.");
        s("places", "Other Places", "In other lands they hold Mythling Festivals: lanterns on rivers, drums on beaches, whole towns dancing for the first snowfall.", "I have borrowed all the best customs. Our festival next spring has a soup tournament. It was my idea. Obviously.");
        s("wind", "Trade Winds", "Gale Mythlings carry my letters. They are terrible at addresses, but wonderful at finding the people who need them.", "I once sent a letter to my mother. It arrived at her best friend's, who needed it more. The Hum has a sense of humour.");
        s("wander", "Why I Wander", "Staying is lovely. Leaving is lovelier. Coming back after leaving is the best of all.", "That is the secret of a good road: it ends where you started, and you finally see the place.");

        who("prospector", "Ember Cobb", "the Prospector", "minecraft:armorer", Kind.GUIDE, "crystal_grotto", "The nearest crystal grotto I know of is {far} {dir} of here. The veins sing there.", g("mythlite_ingot", 3, "Straight from the vein. Make something good, and make it ring."),
            "That is all the mine has told me. Go on, tap a stone. Gently.",
            "Careful with the walls. They are listening for a good reason to fall.", "Hello! Hard hat. Harder head. Do not tell the mine.", "Come in, come in. Mind the pick. It bites.");
        s("vein", "The Teal Vein", "Mythlite is not dug. It is invited. You tap the stone gently, hum a little, and if the vein likes you the rock opens.", "Hit it too hard and it goes silent for a year. I learned that the expensive way, with my left thumb.");
        s("ingot", "Ingots", "A good ingot rings like a small bell. A bad one rings like an apology. Test every batch before you trust it.", "Mythlite never lies about its quality. It is the only thing in the mine with that rule.");
        s("cave", "Cave Mythlings", "Down below, the Mythlings are shy, glowy and extremely well mannered. They never touch my tools. They just stand next to them.", "I think they approve. I choose to think they approve. The alternative is that they are laughing.");
        s("deep", "Deep Rules", "Never go underground without a pick, a torch and a friend. If you must go alone, bring two picks. One is for the hole you dig yourself out of.", "Mythlite wants to be found. But it wants to be found by someone who comes back up.");

        who("innkeeper", "Pippa", "the Innkeeper", "minecraft:butcher", Kind.STORY, null, null, g("full_status_remedy", 2, "On the house. Do not tell the stew."),
            "You know all my stories now. Stay for supper. That is an order and a courtesy.",
            "Welcome to the Wanderer's Inn! Wipe your boots.", "A room? A meal? A rumour? All three are free; the first two cost money.", "Sit anywhere. Not there. Somewhere else.");
        s("rules", "House Rules", "The Wanderer's Inn has four rules: wipe your boots, do not feed the Mythlings at the table, do not ask about the stew, and tip.", "Rule three is non-negotiable. The stew is whatever the stew is. Somebody once asked. We do not talk about that.");
        s("heard", "Overheard", "Travellers talk and I listen. Last week a trainer swore a Mythling taught her to dance. I am nearly certain she was being modest.", "Nobody lies in the inn. Not because they cannot, but because the soup makes everything sound a bit more honest.");
        s("room", "The Room Upstairs", "There is a room no one has slept in for forty years. A Shade Mythling lives there. It pays rent in quiet, which is the best rent.", "Every few months it leaves a small, perfect pebble on the pillow. I have a collection. It is my favourite thing in the building.");
        s("tip", "The Tip Jar", "A good inn is a campfire with a roof. People come in cold and leave warm, and they always take something of the fire with them.", "That is the real recipe. The stew is only a very small part of it.");
        flush();

        m(8, "Curious Listener", "gourmet_bond_treat", 2);
        m(20, "Story-Chaser", "experience_crystal", 5);
        m(35, "Loremaster", "rare_evolution_stone", 2);
        m(52, "Keeper of the Hum", "legendary_essence", 3);
    }
}
