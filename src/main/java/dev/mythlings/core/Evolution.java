package dev.mythlings.core;

import java.util.*;

/**
 * Evolution lines as data (pure Java). A species with no outgoing link is FINAL (this includes creatures that never evolve).
 * Rules enforced by {@link #validate}: lines are at most 3 stages, no cycles, one parent per species, no Legendary takes part,
 * every step gains total stats and never loses rarity, branches (max 3) need different triggers.
 * Only FINAL species (and Legendaries, which never evolve) may have Mega / MAX / Colossal / Primal / Ascended forms,
 * and even then not all of them do: a form must be listed explicitly in {@link Form}.
 */
public final class Evolution {
    private Evolution() {}

    /** LEVEL: reach level `amount` (2..160). WINS: win `amount` battles against wild Mythlings.
     *  CONDITION: level up while the situation named in `key` holds (see {@link #CONDITIONS}), at level >= `amount`.
     *  LOCATION: level up in a biome: `key` is a biome tag ("#mythlings:habitat/frost") or a biome id, at level >= `amount`.
     *  ITEM: use the item `key` (an Evolution Stone) on your Mythling, at level >= `amount`. */
    public enum Trigger { LEVEL, ITEM, LOCATION, CONDITION, WINS }
    public record Link(String from, String to, Trigger trigger, String key, int amount, String blurb) {}

    private static final List<Link> LINKS = new ArrayList<>();
    /** Register an evolution link. Call from the static block below; the roster test validates everything. */
    private static void link(String from, String to, Trigger t, String key, int amount, String blurb) { LINKS.add(new Link(from, to, t, key, amount, blurb)); }

    static {
        // The lines are designed by tools/evolutions.py (body-plan families, type affinity); edit that tool, not this block.
        // <generated:evolutions>  (tools/evolutions.py)
        link("axelrod", "wheelie", Trigger.LEVEL, "", 19, "Reach level 19.");
        link("beanpole", "gangleton", Trigger.LEVEL, "", 17, "Reach level 17.");
        link("billowby", "frostnoggin", Trigger.LEVEL, "", 19, "Reach level 19.");
        link("blockhead", "trundlebox", Trigger.LEVEL, "", 74, "Reach level 74.");
        link("blossomed", "buttercupid", Trigger.LEVEL, "", 20, "Reach level 20.");
        link("blubbernut", "wobbleton", Trigger.WINS, "", 16, "Win 16 battles against wild Mythlings.");
        link("bulbarra", "clodhop", Trigger.CONDITION, "underground", 28, "Level up deep underground (level 28 or higher).");
        link("carapacio", "turtleneck", Trigger.LEVEL, "", 20, "Reach level 20.");
        link("coilbert", "scarfe", Trigger.LEVEL, "", 21, "Reach level 21.");
        link("coilbert", "twistle", Trigger.ITEM, "mythlings:flame_stone", 24, "Use a Cinder Stone (level 24 or higher).");
        link("cracklet", "yolkie", Trigger.ITEM, "mythlings:flame_stone", 12, "Use a Cinder Stone (level 12 or higher).");
        link("cubix", "cubbit", Trigger.CONDITION, "night", 56, "Level up at night (level 56 or higher).");
        link("dawdlebee", "tuckin", Trigger.LEVEL, "", 36, "Reach level 36.");
        link("decanto", "canistra", Trigger.WINS, "", 26, "Win 26 battles against wild Mythlings.");
        link("dicey", "hexaflex", Trigger.LEVEL, "", 24, "Reach level 24.");
        link("drifta", "floatsam", Trigger.LEVEL, "", 25, "Reach level 25.");
        link("drusilla", "tinkleshard", Trigger.LOCATION, "#mythlings:habitat/stone", 24, "Level up in stone country (level 24 or higher).");
        link("excavatia", "tunnelby", Trigger.LEVEL, "", 32, "Reach level 32.");
        link("fogbert", "mistral", Trigger.LEVEL, "", 35, "Reach level 35.");
        link("funguy", "chantrelle", Trigger.LEVEL, "", 33, "Reach level 33.");
        link("fuzzwick", "mothballs", Trigger.CONDITION, "day", 26, "Level up in daylight (level 26 or higher).");
        link("gallimimo", "dashasaur", Trigger.LOCATION, "#mythlings:habitat/grove", 19, "Level up in grove country (level 19 or higher).");
        link("gallimimo", "dinomite", Trigger.LEVEL, "", 16, "Reach level 16.");
        link("gamba", "reachy", Trigger.LEVEL, "", 28, "Reach level 28.");
        link("gamba", "stretchley", Trigger.ITEM, "mythlings:gale_stone", 20, "Use a Zephyr Stone (level 20 or higher).");
        link("gemlin", "quartzy", Trigger.LEVEL, "", 23, "Reach level 23.");
        link("gliderina", "lofty", Trigger.LEVEL, "", 48, "Reach level 48.");
        link("gliderina", "skatey", Trigger.ITEM, "mythlings:frost_stone", 34, "Use a Rime Stone (level 34 or higher).");
        link("glisten", "slugsworth", Trigger.LEVEL, "", 39, "Reach level 39.");
        link("gnarlsworth", "stumbleroot", Trigger.LEVEL, "", 23, "Reach level 23.");
        link("gravelo", "crumbleton", Trigger.CONDITION, "night", 31, "Level up at night (level 31 or higher).");
        link("haunty", "hollowen", Trigger.ITEM, "mythlings:flame_stone", 12, "Use a Cinder Stone (level 12 or higher).");
        link("haunty", "sheetwell", Trigger.LEVEL, "", 25, "Reach level 25.");
        link("hoppington", "spawnsy", Trigger.LEVEL, "", 43, "Reach level 43.");
        link("humdinger", "thrumble", Trigger.CONDITION, "night", 69, "Level up at night (level 69 or higher).");
        link("humdinger", "vroomfly", Trigger.ITEM, "mythlings:grove_stone", 46, "Use a Verdant Stone (level 46 or higher).");
        link("jarvis", "amphorable", Trigger.LOCATION, "#mythlings:habitat/tide", 24, "Level up in tide country (level 24 or higher).");
        link("jarvis", "demijohn", Trigger.LEVEL, "", 25, "Reach level 25.");
        link("lopelot", "gallivant", Trigger.LEVEL, "", 18, "Reach level 18.");
        link("luminaire", "candela", Trigger.ITEM, "mythlings:radiant_stone", 26, "Use a Dawn Stone (level 26 or higher).");
        link("mantlepiece", "blooper", Trigger.LEVEL, "", 20, "Reach level 20.");
        link("mantlepiece", "squidley", Trigger.ITEM, "mythlings:grove_stone", 20, "Use a Verdant Stone (level 20 or higher).");
        link("moonmoth", "echolot", Trigger.LOCATION, "#mythlings:habitat/venom", 26, "Level up in venom country (level 26 or higher).");
        link("moonmoth", "lunette", Trigger.LEVEL, "", 19, "Reach level 19.");
        link("mycelia", "morelle", Trigger.LEVEL, "", 34, "Reach level 34.");
        link("noodleclops", "eightfold", Trigger.LEVEL, "", 24, "Reach level 24.");
        link("pangolino", "clackplate", Trigger.LEVEL, "", 20, "Reach level 20.");
        link("pangolino", "tuckaroo", Trigger.ITEM, "mythlings:frost_stone", 24, "Use a Rime Stone (level 24 or higher).");
        link("pincerelli", "barnaclus", Trigger.CONDITION, "underground", 17, "Level up deep underground (level 17 or higher).");
        link("pipkin", "lumbershrug", Trigger.LEVEL, "", 32, "Reach level 32.");
        link("pistonia", "gadgetron", Trigger.LEVEL, "", 31, "Reach level 31.");
        link("pixelle", "satelloid", Trigger.WINS, "", 9, "Win 9 battles against wild Mythlings.");
        link("plodsworth", "plastron", Trigger.WINS, "", 27, "Win 27 battles against wild Mythlings.");
        link("plumpet", "twitterpate", Trigger.LEVEL, "", 37, "Reach level 37.");
        link("poachy", "scrambles", Trigger.LEVEL, "", 42, "Reach level 42.");
        link("pogo", "highstep", Trigger.WINS, "", 16, "Win 16 battles against wild Mythlings.");
        link("pogo", "tiptop", Trigger.LEVEL, "", 23, "Reach level 23.");
        link("sconce", "lanternelle", Trigger.LEVEL, "", 60, "Reach level 60.");
        link("shellby", "nippa", Trigger.ITEM, "mythlings:tide_stone", 12, "Use a Tide Stone (level 12 or higher).");
        link("shellsea", "mossback", Trigger.CONDITION, "high_altitude", 73, "Level up high in the mountains (level 73 or higher).");
        link("shelly", "ovalo", Trigger.LEVEL, "", 17, "Reach level 17.");
        link("skreech", "ripsnort", Trigger.WINS, "", 22, "Win 22 battles against wild Mythlings.");
        link("slabby", "boulderdash", Trigger.CONDITION, "high_altitude", 20, "Level up high in the mountains (level 20 or higher).");
        link("slimeon", "spiralina", Trigger.ITEM, "mythlings:stone_stone", 12, "Use a Cairn Stone (level 12 or higher).");
        link("snappit", "brackish", Trigger.WINS, "", 13, "Win 13 battles against wild Mythlings.");
        link("snappit", "sidestep", Trigger.LEVEL, "", 64, "Reach level 64.");
        link("spadeworth", "pickaxel", Trigger.ITEM, "mythlings:shade_stone", 12, "Use a Dusk Stone (level 12 or higher).");
        link("sprinkles", "nimbi", Trigger.LEVEL, "", 16, "Reach level 16.");
        link("squabbit", "cheepsy", Trigger.CONDITION, "high_altitude", 56, "Level up high in the mountains (level 56 or higher).");
        link("squabbit", "flapjack", Trigger.LEVEL, "", 33, "Reach level 33.");
        link("squarely", "orbiter", Trigger.LEVEL, "", 33, "Reach level 33.");
        link("squirmo", "wriggly", Trigger.WINS, "", 36, "Win 36 battles against wild Mythlings.");
        link("stackhouse", "pagodo", Trigger.LOCATION, "#mythlings:habitat/shade", 22, "Level up in shade country (level 22 or higher).");
        link("stackhouse", "totemus", Trigger.LOCATION, "#mythlings:habitat/stone", 27, "Level up in stone country (level 27 or higher).");
        link("stiltskin", "elevato", Trigger.LEVEL, "", 25, "Reach level 25.");
        link("strutter", "snapdash", Trigger.LOCATION, "#mythlings:habitat/shade", 69, "Level up in shade country (level 69 or higher).");
        link("suckerbert", "calamarie", Trigger.LEVEL, "", 18, "Reach level 18.");
        link("swishel", "whiplashwren", Trigger.LEVEL, "", 22, "Reach level 22.");
        link("tadpolean", "ribbity", Trigger.ITEM, "mythlings:spark_stone", 12, "Use a Storm Stone (level 12 or higher).");
        link("tarantello", "silkaroo", Trigger.ITEM, "mythlings:gear_stone", 12, "Use a Cog Stone (level 12 or higher).");
        link("tarantello", "skitterling", Trigger.LEVEL, "", 27, "Reach level 27.");
        link("thudwick", "brumbo", Trigger.LEVEL, "", 28, "Reach level 28.");
        link("thudwick", "mulligrub", Trigger.ITEM, "mythlings:grove_stone", 21, "Use a Verdant Stone (level 21 or higher).");
        link("tinkertop", "widgeon", Trigger.LOCATION, "#mythlings:habitat/flame", 19, "Level up in flame country (level 19 or higher).");
        link("truffler", "parasolo", Trigger.WINS, "", 54, "Win 54 battles against wild Mythlings.");
        link("tubbins", "pomfrey", Trigger.LEVEL, "", 22, "Reach level 22.");
        link("twiggins", "burlwick", Trigger.LEVEL, "", 35, "Reach level 35.");
        link("twiggins", "heartwood", Trigger.LOCATION, "#mythlings:habitat/shade", 32, "Level up in shade country (level 32 or higher).");
        link("vexel", "rangle", Trigger.LEVEL, "", 19, "Reach level 19.");
        link("vialetta", "tankard", Trigger.LEVEL, "", 23, "Reach level 23.");
        link("wadewell", "lankwell", Trigger.LEVEL, "", 24, "Reach level 24.");
        link("warty", "toadally", Trigger.WINS, "", 40, "Win 40 battles against wild Mythlings.");
        link("whirligig", "gyro", Trigger.LEVEL, "", 43, "Reach level 43.");
        link("whittle", "tikitak", Trigger.LEVEL, "", 23, "Reach level 23.");
        link("whorlwind", "coilsworth", Trigger.LEVEL, "", 28, "Reach level 28.");
        link("whorlwind", "snailbert", Trigger.ITEM, "mythlings:grove_stone", 20, "Use a Verdant Stone (level 20 or higher).");
        link("wispera", "boolivia", Trigger.LEVEL, "", 20, "Reach level 20.");
        link("zizzle", "bzzzop", Trigger.LEVEL, "", 16, "Reach level 16.");
        link("zizzle", "dartle", Trigger.ITEM, "mythlings:spark_stone", 20, "Use a Storm Stone (level 20 or higher).");
        link("amethysta", "prismatica", Trigger.LEVEL, "", 57, "Reach level 57.");
        link("arachnell", "crawlspace", Trigger.LEVEL, "", 40, "Reach level 40.");
        link("arachnell", "skitterbop", Trigger.LOCATION, "#mythlings:habitat/shade", 48, "Level up in shade country (level 48 or higher).");
        link("barnaclus", "clamberly", Trigger.LEVEL, "", 34, "Reach level 34.");
        link("beaconette", "torchlet", Trigger.ITEM, "mythlings:radiant_stone", 26, "Use a Dawn Stone (level 26 or higher).");
        link("brackish", "cragnash", Trigger.ITEM, "mythlings:stone_stone", 20, "Use a Cairn Stone (level 20 or higher).");
        link("brackish", "pinchot", Trigger.LEVEL, "", 47, "Reach level 47.");
        link("brumbo", "ruffnub", Trigger.LOCATION, "#mythlings:habitat/tide", 36, "Level up in tide country (level 36 or higher).");
        link("bulwarka", "tortellini", Trigger.LEVEL, "", 35, "Reach level 35.");
        link("buttercupid", "dandy", Trigger.ITEM, "mythlings:radiant_stone", 26, "Use a Dawn Stone (level 26 or higher).");
        link("canopus", "boughbert", Trigger.LEVEL, "", 37, "Reach level 37.");
        link("carpe", "minnowzer", Trigger.LEVEL, "", 36, "Reach level 36.");
        link("cartwheely", "rimshot", Trigger.WINS, "", 66, "Win 66 battles against wild Mythlings.");
        link("chirpo", "duffle", Trigger.LEVEL, "", 45, "Reach level 45.");
        link("croakley", "gribbit", Trigger.ITEM, "mythlings:grove_stone", 26, "Use a Verdant Stone (level 26 or higher).");
        link("croakley", "ribbert", Trigger.LOCATION, "#mythlings:habitat/tide", 70, "Level up in tide country (level 70 or higher).");
        link("cruet", "pottsy", Trigger.LOCATION, "#mythlings:habitat/normal", 71, "Level up in normal country (level 71 or higher).");
        link("cuirass", "ballast", Trigger.ITEM, "mythlings:stone_stone", 26, "Use a Cairn Stone (level 26 or higher).");
        link("cuirass", "bundleton", Trigger.LOCATION, "#mythlings:habitat/flame", 44, "Level up in flame country (level 44 or higher).");
        link("diggory", "burrowick", Trigger.LEVEL, "", 27, "Reach level 27.");
        link("drifty", "kitesy", Trigger.LEVEL, "", 21, "Reach level 21.");
        link("echolot", "cavort", Trigger.LEVEL, "", 34, "Reach level 34.");
        link("eggbert", "crackle", Trigger.LOCATION, "#mythlings:habitat/frost", 36, "Level up in frost country (level 36 or higher).");
        link("fizzwhat", "zingaree", Trigger.LEVEL, "", 30, "Reach level 30.");
        link("flounderkin", "finnegan", Trigger.LEVEL, "", 71, "Reach level 71.");
        link("gangleton", "heronimus", Trigger.LEVEL, "", 31, "Reach level 31.");
        link("glowbert", "gleamster", Trigger.LEVEL, "", 44, "Reach level 44.");
        link("glowbert", "illumo", Trigger.CONDITION, "underground", 31, "Level up deep underground (level 31 or higher).");
        link("inchworth", "bumblegrub", Trigger.ITEM, "mythlings:normal_stone", 46, "Use a Hearth Stone (level 46 or higher).");
        link("inkwell", "shroomba", Trigger.LEVEL, "", 22, "Reach level 22.");
        link("kitesy", "thermalia", Trigger.LEVEL, "", 33, "Reach level 33.");
        link("loopsy", "hissbert", Trigger.ITEM, "mythlings:spark_stone", 12, "Use a Storm Stone (level 12 or higher).");
        link("lunette", "batsby", Trigger.WINS, "", 68, "Win 68 battles against wild Mythlings.");
        link("lurkin", "spindlewick", Trigger.LEVEL, "", 36, "Reach level 36.");
        link("medusette", "dangleberry", Trigger.LEVEL, "", 33, "Reach level 33.");
        link("medusette", "pulsabel", Trigger.ITEM, "mythlings:tide_stone", 26, "Use a Tide Stone (level 26 or higher).");
        link("menhir", "heapsy", Trigger.WINS, "", 25, "Win 25 battles against wild Mythlings.");
        link("mothball", "fluttergloom", Trigger.ITEM, "mythlings:radiant_stone", 26, "Use a Dawn Stone (level 26 or higher).");
        link("mothball", "nocturnelle", Trigger.CONDITION, "high_altitude", 40, "Level up high in the mountains (level 40 or higher).");
        link("mounder", "grubstake", Trigger.LEVEL, "", 52, "Reach level 52.");
        link("perchance", "brinebop", Trigger.LOCATION, "#mythlings:habitat/shade", 56, "Level up in shade country (level 56 or higher).");
        link("petunia", "posyfoot", Trigger.ITEM, "mythlings:grove_stone", 26, "Use a Verdant Stone (level 26 or higher).");
        link("phantasmo", "vaporetto", Trigger.LEVEL, "", 77, "Reach level 77.");
        link("pomfrey", "roundel", Trigger.LEVEL, "", 44, "Reach level 44.");
        link("quartzy", "clinkers", Trigger.LEVEL, "", 38, "Reach level 38.");
        link("reedle", "skinnybop", Trigger.LEVEL, "", 32, "Reach level 32.");
        link("ribbonetta", "sinuous", Trigger.LOCATION, "#mythlings:habitat/venom", 61, "Level up in venom country (level 61 or higher).");
        link("rubblesworth", "shalebert", Trigger.LEVEL, "", 48, "Reach level 48.");
        link("servo", "cranksy", Trigger.CONDITION, "underground", 48, "Level up deep underground (level 48 or higher).");
        link("servo", "doodad", Trigger.WINS, "", 27, "Win 27 battles against wild Mythlings.");
        link("shardle", "crystalline", Trigger.LOCATION, "#mythlings:habitat/frost", 35, "Level up in frost country (level 35 or higher).");
        link("shardle", "jaggy", Trigger.LOCATION, "#mythlings:habitat/radiant", 48, "Level up in radiant country (level 48 or higher).");
        link("sheetwell", "gloamwhisp", Trigger.LEVEL, "", 37, "Reach level 37.");
        link("sheetwell", "spectrina", Trigger.ITEM, "mythlings:shade_stone", 42, "Use a Dusk Stone (level 42 or higher).");
        link("skeeterbee", "bumblor", Trigger.LOCATION, "#mythlings:habitat/gale", 41, "Level up in gale country (level 41 or higher).");
        link("skeeterbee", "glimmerbug", Trigger.WINS, "", 30, "Win 30 battles against wild Mythlings.");
        link("skimma", "soarsby", Trigger.ITEM, "mythlings:radiant_stone", 26, "Use a Dawn Stone (level 26 or higher).");
        link("slinkus", "noodlin", Trigger.LEVEL, "", 32, "Reach level 32.");
        link("snorgle", "globbo", Trigger.LEVEL, "", 66, "Reach level 66.");
        link("snuggrub", "larvelous", Trigger.LEVEL, "", 41, "Reach level 41.");
        link("sprintle", "slinkette", Trigger.LEVEL, "", 47, "Reach level 47.");
        link("sprocklet", "clankin", Trigger.LEVEL, "", 43, "Reach level 43.");
        link("squelchy", "tendrilla", Trigger.LEVEL, "", 42, "Reach level 42.");
        link("squidley", "arma", Trigger.WINS, "", 40, "Win 40 battles against wild Mythlings.");
        link("stalkeen", "flamboro", Trigger.LEVEL, "", 55, "Reach level 55.");
        link("stompkin", "oxwell", Trigger.WINS, "", 78, "Win 78 battles against wild Mythlings.");
        link("stoutley", "barrelbert", Trigger.LEVEL, "", 33, "Reach level 33.");
        link("stoutley", "wobbit", Trigger.ITEM, "mythlings:frost_stone", 34, "Use a Rime Stone (level 34 or higher).");
        link("tiptop", "teeterboard", Trigger.LOCATION, "#mythlings:habitat/gale", 46, "Level up in gale country (level 46 or higher).");
        link("trifacia", "monument", Trigger.LEVEL, "", 39, "Reach level 39.");
        link("trundlet", "grumbleton", Trigger.LOCATION, "#mythlings:habitat/flame", 77, "Level up in flame country (level 77 or higher).");
        link("tweedlebop", "fluffwick", Trigger.CONDITION, "underground", 45, "Level up deep underground (level 45 or higher).");
        link("tyrannotot", "quickfoot", Trigger.WINS, "", 33, "Win 33 battles against wild Mythlings.");
        link("wrenzo", "tweedlebop", Trigger.LEVEL, "", 21, "Reach level 21.");
        link("almanack", "codexa", Trigger.LEVEL, "", 44, "Reach level 44.");
        link("ballast", "orbicule", Trigger.WINS, "", 79, "Win 79 battles against wild Mythlings.");
        link("ballast", "segmento", Trigger.LEVEL, "", 80, "Reach level 80.");
        link("boughbert", "rootsy", Trigger.ITEM, "mythlings:gale_stone", 46, "Use a Zephyr Stone (level 46 or higher).");
        link("burlwick", "barkley", Trigger.LOCATION, "#mythlings:habitat/stone", 53, "Level up in stone country (level 53 or higher).");
        link("cairnelius", "dolmen", Trigger.LEVEL, "", 37, "Reach level 37.");
        link("crackle", "benedict", Trigger.CONDITION, "night", 66, "Level up at night (level 66 or higher).");
        link("crackle", "eggnog", Trigger.LEVEL, "", 80, "Reach level 80.");
        link("crystalline", "faceta", Trigger.LOCATION, "#mythlings:habitat/frost", 67, "Level up in frost country (level 67 or higher).");
        link("fluttergloom", "flitterwisp", Trigger.LEVEL, "", 42, "Reach level 42.");
        link("illumo", "lampwick", Trigger.WINS, "", 50, "Win 50 battles against wild Mythlings.");
        link("larvelous", "segmentia", Trigger.LEVEL, "", 73, "Reach level 73.");
        link("lofty", "ribbonray", Trigger.CONDITION, "raining", 68, "Level up in the rain (level 68 or higher).");
        link("lofty", "windsock", Trigger.LEVEL, "", 57, "Reach level 57.");
        link("mistral", "cumulo", Trigger.LEVEL, "", 47, "Reach level 47.");
        link("mizzle", "overcast", Trigger.LEVEL, "", 50, "Reach level 50.");
        link("morelle", "gillian", Trigger.LEVEL, "", 71, "Reach level 71.");
        link("posyfoot", "pollenta", Trigger.LEVEL, "", 63, "Reach level 63.");
        link("quickfoot", "compsy", Trigger.CONDITION, "day", 74, "Level up in daylight (level 74 or higher).");
        link("quillby", "almanack", Trigger.LEVEL, "", 36, "Reach level 36.");
        link("quillby", "footnote", Trigger.ITEM, "mythlings:shade_stone", 34, "Use a Dusk Stone (level 34 or higher).");
        link("ripsnort", "sicklebeak", Trigger.ITEM, "mythlings:flame_stone", 46, "Use a Cinder Stone (level 46 or higher).");
        link("rivetta", "chuggernaut", Trigger.CONDITION, "raining", 78, "Level up in the rain (level 78 or higher).");
        link("shalebert", "obeliskin", Trigger.LEVEL, "", 80, "Reach level 80.");
        link("skatey", "aerial", Trigger.WINS, "", 29, "Win 29 battles against wild Mythlings.");
        link("slugsworth", "escargo", Trigger.ITEM, "mythlings:tide_stone", 26, "Use a Tide Stone (level 26 or higher).");
        link("spindlewick", "cobwebb", Trigger.LOCATION, "#mythlings:habitat/gear", 52, "Level up in gear country (level 52 or higher).");
        link("tendrilla", "gelatrix", Trigger.LEVEL, "", 74, "Reach level 74.");
        link("toadally", "plunk", Trigger.CONDITION, "day", 55, "Level up in daylight (level 55 or higher).");
        link("torchlet", "kerosina", Trigger.CONDITION, "day", 71, "Level up in daylight (level 71 or higher).");
        link("tunnelby", "trowel", Trigger.LEVEL, "", 40, "Reach level 40.");
        link("wobbit", "plumpernickel", Trigger.LEVEL, "", 80, "Reach level 80.");
        link("ziggurino", "idolino", Trigger.ITEM, "mythlings:grove_stone", 26, "Use a Verdant Stone (level 26 or higher).");
        link("bumblegrub", "wigglesby", Trigger.LEVEL, "", 77, "Reach level 77.");
        link("folioh", "leafletta", Trigger.LEVEL, "", 73, "Reach level 73.");
        link("globbo", "jiggety", Trigger.LOCATION, "#mythlings:habitat/normal", 74, "Level up in normal country (level 74 or higher).");
        link("grubstake", "dirtbert", Trigger.CONDITION, "underground", 60, "Level up deep underground (level 60 or higher).");
        link("mossback", "hardtack", Trigger.ITEM, "mythlings:gear_stone", 46, "Use a Cog Stone (level 46 or higher).");
        link("pagey", "folioh", Trigger.ITEM, "mythlings:radiant_stone", 46, "Use a Dawn Stone (level 46 or higher).");
        link("ribbert", "boing", Trigger.ITEM, "mythlings:tide_stone", 46, "Use a Tide Stone (level 46 or higher).");
        link("vroomfly", "whirrel", Trigger.LEVEL, "", 77, "Reach level 77.");
        // </generated:evolutions>
        // The one legendary that evolves (hand-written, not part of the generated block): Auralith splits by stone.
        link("auralith", "solarith", Trigger.ITEM, "mythlings:flame_stone", 80, "Use a Cinder Stone (level 80 or higher): the dawn burns red.");
        link("auralith", "lunarith", Trigger.ITEM, "mythlings:frost_stone", 80, "Use a Rime Stone (level 80 or higher): the dawn cools to blue.");
    }

    /** Legendaries allowed to evolve (their links are hand-written). Every other legendary is fixed forever. */
    public static final Set<String> LEGENDARY_SPLITS = Set.of("auralith");

    /** Situations a CONDITION trigger may name. */
    public static final Set<String> CONDITIONS = Set.of("day", "night", "raining", "underground", "high_altitude");

    /** What the world looks like around a Mythling when evolution is checked (built by the entity; plain data so it is unit tested). */
    public record Context(int level, int wins, boolean day, boolean raining, boolean skyVisible, int y,
                          String biomeId, Set<String> biomeTags, String usedItem) {}

    public static boolean conditionMet(String key, Context c) {
        return switch (key) {
            case "day" -> c.day();
            case "night" -> !c.day();
            case "raining" -> c.raining();
            case "underground" -> !c.skyVisible() && c.y() < 50;
            case "high_altitude" -> c.y() >= 120;
            default -> false;
        };
    }

    /** Is this link satisfied right now? ITEM links only ever match when `usedItem` is that item (an explicit use); all others are checked after level-ups and wins. */
    public static boolean eligible(Link l, Context c) {
        return switch (l.trigger) {
            case LEVEL -> c.level() >= l.amount;
            case WINS -> c.wins() >= l.amount;
            case CONDITION -> c.level() >= l.amount && conditionMet(l.key, c);
            case LOCATION -> c.level() >= l.amount && (l.key.startsWith("#") ? c.biomeTags().contains(l.key.substring(1)) : l.key.equals(c.biomeId()));
            case ITEM -> c.level() >= l.amount && l.key.equals(c.usedItem());
        };
    }

    /** First link of `id` that is satisfied (null if none). */
    public static Link firstEligible(String id, Context c) { return next(id).stream().filter(l -> eligible(l, c)).findFirst().orElse(null); }

    public static List<Link> links() { return Collections.unmodifiableList(LINKS); }

    // ---- queries over the registered data ----
    public static List<Link> next(String id) { return next(LINKS, id); }
    public static Optional<Link> previous(String id) { return previous(LINKS, id); }
    public static boolean isFinal(String id) { return next(id).isEmpty(); }
    public static int stage(String id) { return stage(LINKS, id); }
    public static List<String> line(String id) { return line(LINKS, id); }
    /** Whether a species may have a transformation form: final stage only. */
    public static boolean canTransform(String id) { return isFinal(id) || LEGENDARY_SPLITS.contains(id); }   // Auralith splits into Solarith/Lunarith but still has its own Mega/MAX

    // ---- pure versions (take the link list) so tests can use synthetic data ----
    public static List<Link> next(List<Link> links, String id) { return links.stream().filter(l -> l.from.equals(id)).toList(); }
    public static Optional<Link> previous(List<Link> links, String id) { return links.stream().filter(l -> l.to.equals(id)).findFirst(); }
    public static int stage(List<Link> links, String id) {
        int n = 1; Optional<Link> p = previous(links, id);
        while (p.isPresent() && n < 10) { n++; p = previous(links, p.get().from); }
        return n;
    }
    /** Root first, then down the first branch to a final stage, passing through `id`. */
    public static List<String> line(List<Link> links, String id) {
        LinkedList<String> out = new LinkedList<>(); out.add(id);
        Optional<Link> p = previous(links, id);
        while (p.isPresent() && out.size() < 10) { out.addFirst(p.get().from); p = previous(links, p.get().from); }
        List<Link> n = next(links, id);
        while (!n.isEmpty() && out.size() < 10) { out.add(n.get(0).to); n = next(links, n.get(0).to); }
        return out;
    }

    /** Returns every problem found (empty list = valid). */
    public static List<String> validate(Collection<Species> species, List<Link> links, Collection<Form> forms) {
        List<String> bad = new ArrayList<>();
        Map<String, Species> by = new HashMap<>();
        for (Species s : species) by.put(s.id(), s);
        Map<String, Integer> parents = new HashMap<>();
        for (Link l : links) {
            Species a = by.get(l.from), b = by.get(l.to);
            if (a == null || b == null) { bad.add("unknown species in link " + l.from + " -> " + l.to); continue; }
            if (l.from.equals(l.to)) bad.add("self link " + l.from);
            if ((a.legendary() || b.legendary()) && !LEGENDARY_SPLITS.contains(l.from)) bad.add("legendaries never evolve: " + l.from + " -> " + l.to);
            if (parents.merge(l.to, 1, Integer::sum) > 1) bad.add(l.to + " has more than one parent");
            int ta = a.hp() + a.attack() + a.defense() + a.speed(), tb = b.hp() + b.attack() + b.defense() + b.speed();
            if (tb <= ta) bad.add("evolution must gain total stats: " + l.from + " -> " + l.to);
            if (b.rarity().ordinal() < a.rarity().ordinal()) bad.add("evolution must not lower rarity: " + l.from + " -> " + l.to);
            switch (l.trigger) {
                case ITEM, LOCATION, CONDITION -> {
                    if (l.key == null || l.key.isBlank()) bad.add(l.trigger + " trigger needs a key: " + l.from + " -> " + l.to);
                    else if (l.trigger == Trigger.CONDITION && !CONDITIONS.contains(l.key)) bad.add("unknown condition '" + l.key + "': " + l.from + " -> " + l.to);
                    if (l.trigger != Trigger.ITEM && (l.amount < 2 || l.amount > Levels.MAX)) bad.add(l.trigger + " trigger needs a minimum level 2.." + Levels.MAX + ": " + l.from + " -> " + l.to);
                }
                case LEVEL -> { if (l.amount < 2 || l.amount > Levels.MAX) bad.add("LEVEL trigger needs amount 2.." + Levels.MAX + ": " + l.from + " -> " + l.to); }
                case WINS -> { if (l.amount <= 0) bad.add("WINS trigger needs amount > 0: " + l.from + " -> " + l.to); }
            }
            if (l.blurb == null || l.blurb.isBlank()) bad.add("evolution needs a description: " + l.from + " -> " + l.to);
        }
        for (Species s : species) {
            List<Link> out = next(links, s.id());
            if (out.size() > 3) bad.add(s.id() + " has more than 3 branches");
            Set<String> seen = new HashSet<>();
            for (Link l : out) if (!seen.add(l.trigger + ":" + l.key + ":" + l.amount)) bad.add(s.id() + " has two branches with the same trigger");
            // cycle / depth check
            Set<String> walk = new HashSet<>(); String cur = s.id(); int guard = 0;
            while (cur != null && guard++ < 20) {
                if (!walk.add(cur)) { bad.add("cycle through " + s.id()); break; }
                final String c = cur;
                cur = previous(links, c).map(Link::from).orElse(null);
            }
            if (stage(links, s.id()) > 3) bad.add(s.id() + " is stage " + stage(links, s.id()) + " (max 3)");
        }
        for (Form f : forms) {
            if (!by.containsKey(f.baseId())) bad.add("form " + f.id() + " has unknown base " + f.baseId());
            else if (!next(links, f.baseId()).isEmpty() && !LEGENDARY_SPLITS.contains(f.baseId())) bad.add("form " + f.id() + " is on a non-final species " + f.baseId());
        }
        return bad;
    }
}
