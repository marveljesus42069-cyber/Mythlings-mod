package dev.mythlings.core;

import java.util.*;

/**
 * Where a species lives in the wild. Pure Java (unit tested by HabitatTest); the Fabric side only reads the result.
 *
 * Habitats are biome TAGS (`mythlings:habitat/<type>`). The mod ships each tag with vanilla biomes, the world-generation datapack
 * appends its own biomes to the same tags (tags merge), so the mod works alone and the datapack plugs in with no code.
 * Everything is derived from the species data and its id hash, so it is stable between runs and needs no per-species table.
 */
public final class Habitat {
    private Habitat() {}

    public enum Band { SURFACE, WATER, CAVE, SKY, REALM }
    /** Which dimension a species calls home. Nether/End species live ONLY there (no sky or day cycle needed). */
    public enum Realm { OVERWORLD, NETHER, END }
    public enum Time { ANY, DAY, NIGHT }

    /** One spawn rule: which tag(s), how often, how big a group, where and when. */
    public record Rule(Species species, List<String> tags, boolean customOnly, int weight, int minGroup, int maxGroup, Band band, Time time) {}

    /** Types that share neighbouring landscapes: a species also lives in its secondary type's habitat. */
    private static final Map<MythType, MythType[]> NEIGHBOURS = new EnumMap<>(MythType.class);
    static {
        NEIGHBOURS.put(MythType.NORMAL,  new MythType[]{MythType.GROVE, MythType.GALE});
        NEIGHBOURS.put(MythType.FLAME,   new MythType[]{MythType.STONE, MythType.GEAR});
        NEIGHBOURS.put(MythType.TIDE,    new MythType[]{MythType.GROVE, MythType.FROST});
        NEIGHBOURS.put(MythType.GROVE,   new MythType[]{MythType.NORMAL, MythType.VENOM});
        NEIGHBOURS.put(MythType.SPARK,   new MythType[]{MythType.GALE, MythType.GEAR});
        NEIGHBOURS.put(MythType.FROST,   new MythType[]{MythType.GALE, MythType.TIDE});
        NEIGHBOURS.put(MythType.GALE,    new MythType[]{MythType.SPARK, MythType.RADIANT});
        NEIGHBOURS.put(MythType.STONE,   new MythType[]{MythType.FLAME, MythType.GEAR});
        NEIGHBOURS.put(MythType.VENOM,   new MythType[]{MythType.GROVE, MythType.SHADE});
        NEIGHBOURS.put(MythType.SHADE,   new MythType[]{MythType.VENOM, MythType.STONE});
        NEIGHBOURS.put(MythType.RADIANT, new MythType[]{MythType.GALE, MythType.NORMAL});
        NEIGHBOURS.put(MythType.GEAR,    new MythType[]{MythType.STONE, MythType.SPARK});
    }

    public static String tagFor(MythType t) { return "habitat/" + t.name().toLowerCase(Locale.ROOT); }
    /** Every biome the datapack adds (the mod never lists them by name). */
    public static final String CUSTOM_BIOMES_TAG = "habitat/mythlings_biomes";
    public static final String NETHER_TAG = "habitat/nether", END_TAG = "habitat/end";
    public static List<String> allTags() {
        List<String> l = new ArrayList<>();
        l.add(NETHER_TAG); l.add(END_TAG);
        for (MythType t : MythType.values()) l.add(tagFor(t));
        l.add(CUSTOM_BIOMES_TAG);
        return l;
    }

    /** Stable positive hash of a species id (String.hashCode is specified, so this is identical on every JVM). */
    static int h(String id, int salt) { return (id.hashCode() * 31 + salt * 0x9E3779B1) & 0x7fffffff; }

    /** Legendaries do not spawn from tags; they are met at their shrine (see {@link LegendarySites}). */
    public static boolean hasNaturalSpawn(Species s) { return !s.legendary(); }

    /**
     * Share of species that also live in the plain vanilla biomes of their habitat tag. The rest live only in the datapack's
     * Mythlings biomes, so vanilla animals are not crowded out. 1 in VANILLA_SHARE species gets vanilla access.
     */
    public static final int VANILLA_SHARE = 4;

    public static int baseWeight(Rarity r) {
        return switch (r) { case COMMON -> 10; case UNCOMMON -> 6; case RARE -> 3; case EPIC -> 1; case LEGENDARY, MYTHIC -> 0; };
    }

    /**
     * Nether species: roughly 1 in 3 FLAME, 1 in 3 STONE, 1 in 4 SHADE, 1 in 5 GEAR/VENOM (never EPIC or legendary).
     * End species: roughly 1 in 3 RADIANT, 1 in 3 SHADE (that are not Nether), 1 in 5 GALE/SPARK (never EPIC or legendary).
     * Deterministic from the id hash, so nothing needs a table.
     */
    public static Realm realmOf(Species s) {
        if (s.legendary() || s.rarity() == Rarity.EPIC) return Realm.OVERWORLD;
        int v = h(s.id(), 6);
        return switch (s.type()) {
            case FLAME, STONE -> v % 3 == 0 ? Realm.NETHER : Realm.OVERWORLD;
            case GEAR, VENOM -> v % 5 == 0 ? Realm.NETHER : Realm.OVERWORLD;
            case SHADE -> v % 4 == 0 ? Realm.NETHER : v % 4 == 1 ? Realm.END : Realm.OVERWORLD;
            case RADIANT -> v % 3 == 0 ? Realm.END : Realm.OVERWORLD;
            case GALE, SPARK -> v % 5 == 0 ? Realm.END : Realm.OVERWORLD;
            default -> Realm.OVERWORLD;
        };
    }

    public static Band bandOf(Species s) {
        if (realmOf(s) != Realm.OVERWORLD) return Band.REALM;
        int v = h(s.id(), 1) % 100;
        if (s.moveStyle() == MoveStyle.FLOAT && s.type() == MythType.GALE) return Band.SKY;
        if (s.type() == MythType.TIDE && s.moveStyle() != MoveStyle.HOP) return v < 70 ? Band.WATER : Band.SURFACE;
        if (s.type() == MythType.SHADE || s.type() == MythType.STONE) return v < 35 ? Band.CAVE : Band.SURFACE;
        if (s.type() == MythType.GEAR) return v < 15 ? Band.CAVE : Band.SURFACE;
        return Band.SURFACE;
    }

    public static Time timeOf(Species s) {
        if (realmOf(s) != Realm.OVERWORLD) return Time.ANY;
        int v = h(s.id(), 2) % 100;
        if (s.type() == MythType.SHADE) return v < 80 ? Time.NIGHT : Time.ANY;
        if (s.type() == MythType.RADIANT) return v < 60 ? Time.DAY : Time.ANY;
        if (s.temperament() == Temperament.SHY) return v < 40 ? Time.NIGHT : Time.ANY;
        return v < 12 ? Time.NIGHT : v < 30 ? Time.DAY : Time.ANY;
    }

    public static Optional<Rule> ruleFor(Species s) {
        if (!hasNaturalSpawn(s)) return Optional.empty();
        List<String> tags = new ArrayList<>();
        Realm realm = realmOf(s);
        if (realm != Realm.OVERWORLD) {
            int g = s.rarity() == Rarity.COMMON ? 3 : s.rarity() == Rarity.UNCOMMON ? 2 : 1;
            return Optional.of(new Rule(s, List.of(realm == Realm.NETHER ? NETHER_TAG : END_TAG), false, baseWeight(s.rarity()), 1, g, Band.REALM, Time.ANY));
        }
        tags.add(tagFor(s.type()));
        MythType[] n = NEIGHBOURS.get(s.type());
        if (h(s.id(), 3) % 3 == 0) tags.add(tagFor(n[h(s.id(), 4) % n.length]));
        boolean customOnly = s.rarity() == Rarity.EPIC || h(s.id(), 5) % VANILLA_SHARE != 0;
        int group = switch (s.rarity()) { case COMMON -> 3; case UNCOMMON -> 2; default -> 1; };
        if (s.temperament() == Temperament.AGGRESSIVE || s.temperament() == Temperament.SHY) group = Math.max(1, group - 1);
        int min = 1;
        return Optional.of(new Rule(s, List.copyOf(tags), customOnly, baseWeight(s.rarity()), min, group, bandOf(s), timeOf(s)));
    }

    public static List<Rule> allRules() {
        List<Rule> out = new ArrayList<>();
        for (Species s : Species.all()) ruleFor(s).ifPresent(out::add);
        return out;
    }

    /** Pure predicate used by the spawn placement: does the world state at the spawn point fit the rule? */
    public static boolean fits(Rule r, long dayTime, boolean underSky, boolean inWater, int y, int seaLevel) {
        long t = Math.floorMod(dayTime, 24000L);
        boolean day = t < 12500 || t > 23500;
        if (r.time() == Time.DAY && !day) return false;
        if (r.time() == Time.NIGHT && day) return false;
        return switch (r.band()) {
            case SURFACE -> underSky && !inWater;
            case WATER   -> inWater;
            case CAVE    -> !underSky && y < seaLevel - 8 && !inWater;
            case SKY     -> underSky && !inWater && y > seaLevel;
            case REALM   -> !inWater;
        };
    }
}
