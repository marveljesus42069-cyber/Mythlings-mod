package dev.mythlings.core;

import java.util.*;

/**
 * What a Mythling can do in a turn-based battle: up to 5 regular moves (its own learnset first, then filled from a big generated pool of
 * thousands of type-flavoured moves) plus ONE Ultra move, charged after a few rounds and then on a long cooldown. Pure Java, deterministic.
 */
public final class BattleMoves {
    private BattleMoves() {}
    public static final int REGULAR = 5, ULTRA_CHARGE_ROUNDS = 3;

    private static final String[] ADJ = {"Blazing", "Crushing", "Silent", "Roaring", "Hollow", "Radiant", "Savage", "Gentle", "Ancient", "Cunning", "Thunderous", "Frozen", "Wild", "Shattering",
        "Gleaming", "Furious", "Twisted", "Soaring", "Burning", "Sinking", "Howling", "Piercing", "Heavy", "Swift", "Grim", "Spiral", "Mythic", "Rending", "Whispering", "Colossal",
        "Crimson", "Azure", "Emerald", "Golden", "Obsidian", "Lunar", "Solar", "Stormborn", "Vengeful", "Fading", "Rising", "Falling", "Echoing", "Searing", "Drifting", "Rampant", "Tireless", "Final"};
    private static final Map<MythType, String[]> NOUN = new EnumMap<>(MythType.class);
    static {
        NOUN.put(MythType.NORMAL, new String[]{"Tackle", "Charge", "Slam", "Rush", "Strike", "Bash", "Pounce", "Stomp", "Barrage", "Headbutt", "Onslaught", "Shove"});
        NOUN.put(MythType.FLAME, new String[]{"Ember", "Inferno", "Fireball", "Cinder Storm", "Blaze", "Pyre", "Flare", "Scorch", "Wildfire", "Magma Fist", "Spark Dance", "Heat Wave"});
        NOUN.put(MythType.TIDE, new String[]{"Wave", "Torrent", "Whirlpool", "Riptide", "Geyser", "Tidal Lash", "Brine Shot", "Surge", "Downpour", "Undertow", "Bubble Burst", "Flood"});
        NOUN.put(MythType.GROVE, new String[]{"Thorn", "Vine Whip", "Bloom", "Root Snare", "Leaf Storm", "Spore Cloud", "Bramble", "Seed Volley", "Petal Dance", "Canopy Crash", "Moss Press", "Overgrowth"});
        NOUN.put(MythType.SPARK, new String[]{"Bolt", "Arc", "Static Jolt", "Thunder Clap", "Voltage", "Chain Lightning", "Surge Pulse", "Zap", "Storm Fork", "Overcharge", "Shock Wave", "Plasma Lance"});
        NOUN.put(MythType.FROST, new String[]{"Icicle", "Blizzard", "Frostbite", "Snap Freeze", "Hail", "Glacier Slam", "Rime Breath", "Avalanche", "Ice Lance", "Cold Snap", "Snowdrift", "Permafrost"});
        NOUN.put(MythType.GALE, new String[]{"Gust", "Cyclone", "Wind Blade", "Updraft", "Tempest", "Sky Slash", "Squall", "Twister", "Air Cutter", "Dive", "Feather Storm", "Jet Stream"});
        NOUN.put(MythType.STONE, new String[]{"Boulder", "Quake", "Rock Throw", "Landslide", "Crag Smash", "Pebble Storm", "Granite Fist", "Fault Line", "Shard Volley", "Mountain Drop", "Rubble", "Tremor"});
        NOUN.put(MythType.VENOM, new String[]{"Sting", "Toxic Spit", "Fang", "Acid Rain", "Plague Cloud", "Venom Lash", "Bile", "Spore Sting", "Poison Dart", "Blight", "Needle Swarm", "Miasma"});
        NOUN.put(MythType.SHADE, new String[]{"Shadow Claw", "Gloom", "Night Slash", "Phantom Rush", "Void Pulse", "Dusk Veil", "Haunt", "Eclipse", "Umbra", "Nightmare", "Dread", "Black Tide"});
        NOUN.put(MythType.RADIANT, new String[]{"Beam", "Dawn Ray", "Halo Strike", "Prism Burst", "Sunbeam", "Gleam", "Aurora", "Nova", "Starfall", "Holy Light", "Glimmer", "Daybreak"});
        NOUN.put(MythType.GEAR, new String[]{"Piston", "Sawblade", "Gear Grind", "Rivet Shot", "Cog Crush", "Steam Vent", "Clockwork Strike", "Magnet Pull", "Anvil Drop", "Spring Snap", "Turbine", "Overclock"});
    }
    private static final Map<MythType, String> EFFECT = new EnumMap<>(MythType.class);
    static {
        EFFECT.put(MythType.FLAME, "minecraft:slowness"); EFFECT.put(MythType.TIDE, "minecraft:slowness"); EFFECT.put(MythType.FROST, "minecraft:slowness");
        EFFECT.put(MythType.VENOM, "minecraft:poison"); EFFECT.put(MythType.SHADE, "minecraft:blindness"); EFFECT.put(MythType.RADIANT, "minecraft:glowing");
        EFFECT.put(MythType.STONE, "minecraft:weakness"); EFFECT.put(MythType.GEAR, "minecraft:weakness");
    }
    private static final String[] ULTRA_NAME = new String[MythType.values().length];
    static {
        String[] n = {"Final Impact", "Solar Inferno", "Abyssal Tsunami", "World Tree Wrath", "Thunder God Strike", "Absolute Zero", "Sky Splitter", "Continental Crush", "Pandemic Fang", "Total Eclipse", "Dawn of Ruin", "Grand Overdrive"};
        System.arraycopy(n, 0, ULTRA_NAME, 0, n.length);
    }

    /** True when a battle message is the Ultra of some type being used. */
    public static boolean isUltraText(String message) {
        if (message == null) return false;
        for (String n : ULTRA_NAME) if (n != null && message.contains(n)) return true;
        return false;
    }

    /** How many generated moves exist in total. */
    public static int poolSize() { return ADJ.length * NOUN.get(MythType.NORMAL).length * MythType.values().length; }

    /** Pool move #n of a type (any n; wraps). Registered so it can be looked up by id. */
    public static synchronized Ability pool(MythType t, int n) {
        String[] nouns = NOUN.get(t); int per = ADJ.length * nouns.length; n = Math.floorMod(n, per);
        String id = "mv_" + t.name().toLowerCase(Locale.ROOT) + "_" + n;
        Ability have = Ability.byId(id); if (have != null) return have;
        String name = ADJ[n % ADJ.length] + " " + nouns[(n / ADJ.length) % nouns.length];
        int h = Math.abs((id.hashCode() * 31) ^ 0x5bd1e995);
        AbilityKind kind = switch (h % 5) { case 0, 1 -> AbilityKind.MELEE; case 2, 3 -> AbilityKind.RANGED; default -> AbilityKind.AREA; };
        int power = 40 + (h >> 3) % 56;                                                   // 40..95
        int cd = kind == AbilityKind.AREA ? 160 + (power - 40) * 2 : 40 + (power - 40) * 3;
        String fx = (h >> 9) % 3 == 0 ? EFFECT.get(t) : null;
        Ability a = new Ability(id, name, t, kind, power, cd, kind == AbilityKind.MELEE ? 4.0 : 18.0, kind == AbilityKind.AREA ? 8.0 : 0, fx, fx == null ? 0 : 80);
        Ability.register(a); return a;
    }

    /** The Ultra of a species: its type's finisher, power by rarity, over the species' strongest attack. */
    public static synchronized Ability ultra(Species s) {
        String id = "ultra_" + s.id();
        Ability have = Ability.byId(id); if (have != null) return have;
        int best = 0; AbilityKind kind = AbilityKind.RANGED;
        for (Ability a : Learnset.moves(s, Levels.MAX)) if (a.power() > best && a.kind() != AbilityKind.HEAL && a.kind() != AbilityKind.SELF_GUARD) { best = a.power(); kind = a.kind(); }
        int floor = switch (s.rarity()) { case COMMON -> 130; case UNCOMMON -> 140; case RARE -> 155; case EPIC -> 175; case LEGENDARY -> 195; case MYTHIC -> 220; };
        int power = Math.max(floor, Math.min(floor + 40, (int) (best * 1.7)));
        String fx = EFFECT.get(s.type());
        Ability a = new Ability(id, ULTRA_NAME[s.type().ordinal()], s.type(), kind, power, 480, 20.0, kind == AbilityKind.AREA ? 10.0 : 0, fx, fx == null ? 0 : 120);
        Ability.register(a); return a;
    }

    /** Up to 5 regular moves, then the Ultra last. */
    public static List<Ability> forBattle(Species s, int level) {
        List<Ability> own = new ArrayList<>(Learnset.moves(s, level));
        if (own.size() > REGULAR) own = new ArrayList<>(own.subList(0, REGULAR));
        Set<String> have = new HashSet<>(); for (Ability a : own) have.add(a.id());
        int seed = Math.abs(s.id().hashCode()); int k = 0;
        while (own.size() < REGULAR && k < 200) {
            MythType t = (k % 3 == 2) ? MythType.NORMAL : s.type();
            Ability a = pool(t, seed / 7 + k * 53 + k * k);
            if (have.add(a.id())) own.add(a);
            k++;
        }
        own.add(ultra(s));
        return own;
    }
}
