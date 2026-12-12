package dev.mythlings.core;

import java.util.*;

/**
 * A transformation of ONE species. Only species listed here can transform: not every Mythling has a form.
 * Each form is its own model + texture (+ shiny texture), authored at final world size; `scale` is the hitbox/reach ratio.
 */
public record Form(String id, String baseId, FormKind kind, String displayName, float scale,
                   double hpMult, double atkMult, double defMult, double spdMult,
                   List<String> extraAbilityIds, String blurb) {

    private static final Map<String, Form> BY_ID = new LinkedHashMap<>();
    private static void add(String id, String base, FormKind k, String name, float scale,
                            double hp, double atk, double def, double spd, String blurb, String... abilities) {
        BY_ID.put(id, new Form(id, base, k, name, scale, hp, atk, def, spd, List.of(abilities), blurb));
    }

    static {
        // ---- MEGA (first batch of 6; target 40) ----
        add("mega_kettlebum", "kettlebum", FormKind.MEGA, "Mega Kettlebum", 1.6f, 1.15, 1.40, 1.30, 1.00,
            "Boils over into a full steam locomotive with a cannon for a spout.", "steam_cannon", "boiler_burst");
        add("mega_murgle", "murgle", FormKind.MEGA, "Mega Murgle", 1.7f, 1.15, 1.40, 1.15, 1.20,
            "Grows a frill, a long spiked tail and a stare that stops hearts.", "basilisk_stare", "spine_volley");
        add("mega_cragnash", "cragnash", FormKind.MEGA, "Mega Cragnash", 1.5f, 1.20, 1.30, 1.40, 0.95,
            "Its shell becomes a walking fortress with three watchtowers.", "boulder_barrage", "bastion");
        add("mega_flickerwick", "flickerwick", FormKind.MEGA, "Mega Flickerwick", 1.5f, 1.15, 1.45, 1.10, 1.15,
            "A whole candelabra of flames, with a crown fire that never gutters.", "candelabra_volley", "inferno_wick");
        add("mega_hexapuff", "hexapuff", FormKind.MEGA, "Mega Hexapuff", 1.6f, 1.20, 1.30, 1.25, 1.00,
            "Swells into a spore-queen mushroom on eight stilt legs.", "spore_storm", "cap_slam");
        add("mega_pudgeon", "pudgeon", FormKind.MEGA, "Mega Pudgeon", 1.7f, 1.10, 1.35, 1.10, 1.40,
            "The wings finally match the bird. Storm-front wingspan.", "tempest_flap", "feather_barrage");

        // ---- MAX (first batch of 5; target 30) ----
        add("max_mossbucket", "mossbucket", FormKind.MAX, "MAX Mossbucket", 2.4f, 1.90, 1.40, 1.35, 0.80,
            "A whole tree has been growing in that bucket the entire time.", "canopy_crash", "gush_barrel");
        add("max_snorbo", "snorbo", FormKind.MAX, "MAX Snorbo", 2.6f, 1.90, 1.40, 1.30, 0.80,
            "An armoured sea behemoth. The snorkel is now a periscope.", "tidal_crash", "snorkel_geyser");
        add("max_dozzle", "dozzle", FormKind.MAX, "MAX Dozzle", 3.0f, 2.00, 1.30, 1.40, 0.75,
            "A mountain of pillows. Still asleep. Still very dangerous.", "slumber_slam", "nightcap_whip");
        add("max_frostnoggin", "frostnoggin", FormKind.MAX, "MAX Frostnoggin", 2.4f, 1.85, 1.45, 1.30, 0.80,
            "A glacier-sized head with iceberg fists.", "avalanche", "glacier_hurl");
        add("max_lumbershrug", "lumbershrug", FormKind.MAX, "MAX Lumbershrug", 2.0f, 1.80, 1.45, 1.35, 0.85,
            "The elder tree that the whole forest grew around.", "elder_slam", "sap_barrage");

        // ---- Auralith line: every version has a Mega and a MAX ----
        add("mega_auralith", "auralith", FormKind.MEGA, "Mega Auralith", 1.4f, 1.15, 1.35, 1.20, 1.15,
            "The dawn takes a body of armour: twin wings of light, a spinning halo and a sun at its back.", "sunrise_volley", "halo_flare");
        add("max_auralith", "auralith", FormKind.MAX, "MAX Auralith", 1.8f, 1.80, 1.40, 1.30, 0.85,
            "Noon made flesh. Three halos, a crown of spires and a sky it carries with it.", "solar_judgement", "zenith_collapse");
        add("mega_solarith", "solarith", FormKind.MEGA, "Mega Solarith", 1.4f, 1.15, 1.40, 1.15, 1.15,
            "A forge-bright war-saint, with plumes of living flame along its shoulders.", "cinder_comet", "scorch_ring");
        add("max_solarith", "solarith", FormKind.MAX, "MAX Solarith", 1.8f, 1.80, 1.45, 1.25, 0.85,
            "A falling sun in plate armour. The ground glows where it has stood.", "crimson_lance", "sunfall");
        add("mega_lunarith", "lunarith", FormKind.MEGA, "Mega Lunarith", 1.4f, 1.20, 1.30, 1.25, 1.10,
            "A moon-knight under a crescent of cold light, with shards of ice for pauldrons.", "moonbeam_lance", "frost_halo");
        add("max_lunarith", "lunarith", FormKind.MAX, "MAX Lunarith", 1.8f, 1.85, 1.35, 1.35, 0.85,
            "A full moon on legs. The tides of the world lean towards it.", "glacial_moonfall", "eclipse_tide");

        // ---- Mythics: every one has a Mega and a MAX ----
        add("mega_drakon", "drakon", FormKind.MEGA, "Mega Drakon", 1.25f, 1.15, 1.35, 1.20, 1.15,
            "Wings of ember and a tail crowned with a venom sun. The pack runs beneath it.", "emberstorm_dive", "venom_nova");
        add("max_drakon", "drakon", FormKind.MAX, "MAX Drakon", 1.6f, 1.70, 1.40, 1.30, 0.90,
            "Every scale is a coal. The sky behind it is on fire.", "wyrmfire_apocalypse", "stinger_cataclysm");
        add("mega_nerox", "nerox", FormKind.MEGA, "Mega Nerox", 1.25f, 1.15, 1.35, 1.20, 1.15,
            "A whirlpool wears its armour. The tentacles never stop moving.", "maelstrom_grip", "echo_quake");
        add("max_nerox", "nerox", FormKind.MAX, "MAX Nerox", 1.6f, 1.70, 1.40, 1.30, 0.90,
            "A tidal wave with a horn on it. Even the sea steps aside.", "leviathan_tide", "kraken_collapse");
        add("mega_vorthrax", "vorthrax", FormKind.MEGA, "Mega Vorthrax", 1.25f, 1.15, 1.35, 1.20, 1.15,
            "The dorsal crystals open like a second skull of light.", "plasma_roar", "crystal_surge");
        add("max_vorthrax", "vorthrax", FormKind.MAX, "MAX Vorthrax", 1.6f, 1.70, 1.40, 1.30, 0.90,
            "Nobody has finished measuring it. Nobody wants to.", "annihilation_beam", "world_breaker");
        add("mega_amaterasu", "amaterasu", FormKind.MEGA, "Mega Amaterasu", 1.25f, 1.15, 1.35, 1.20, 1.15,
            "Nine tails burn gold, and a halo of beads orbits the crown.", "solar_tail_whirl", "golden_dawn");
        add("max_amaterasu", "amaterasu", FormKind.MAX, "MAX Amaterasu", 1.6f, 1.70, 1.40, 1.30, 0.90,
            "A dawn and an eclipse at once, each trying to outshine the other.", "sun_goddess_blaze", "eclipse_sovereign");
        add("mega_cheroxa", "cheroxa", FormKind.MEGA, "Mega Cheroxa", 1.25f, 1.15, 1.35, 1.20, 1.15,
            "Both heads glow now. The third eye never blinks, and the ground around it stops growing things.", "fallout_crush", "chain_reaction");
        add("max_cheroxa", "cheroxa", FormKind.MAX, "MAX Cheroxa", 1.6f, 1.70, 1.40, 1.30, 0.90,
            "A walking reactor with two opinions. Please do not stand where it is looking.", "critical_mass", "extinction_event");
        add("mega_eclydrax", "eclydrax", FormKind.MEGA, "Mega Eclydrax", 1.25f, 1.15, 1.35, 1.20, 1.15,
            "Its cores split the armour open. Another pair of arms unfolds, and the wings learn to cut.", "gravity_maw", "rift_collapse");
        add("max_eclydrax", "eclydrax", FormKind.MAX, "MAX Eclydrax", 1.6f, 1.70, 1.40, 1.30, 0.90,
            "Pieces of itself orbit it now, and the stars behind it are the wrong way round.", "supernova_lance", "heat_death");
    }

    public static Form byId(String id) { return BY_ID.get(id); }
    public static Collection<Form> all() { return Collections.unmodifiableCollection(BY_ID.values()); }
    public static List<Form> forSpecies(String baseId) { return BY_ID.values().stream().filter(f -> f.baseId.equals(baseId)).toList(); }
    public static Optional<Form> find(String baseId, FormKind kind) {
        return BY_ID.values().stream().filter(f -> f.baseId.equals(baseId) && f.kind == kind).findFirst();
    }

    public int hp(Species s) { return (int) Math.round(s.hp() * hpMult); }
    public int attack(Species s) { return (int) Math.round(s.attack() * atkMult); }
    public int defense(Species s) { return (int) Math.round(s.defense() * defMult); }
    public int speed(Species s) { return (int) Math.round(s.speed() * spdMult); }

    /** Base kit plus the form's exclusive abilities. */
    public List<Ability> abilities(Species s) {
        List<Ability> out = new ArrayList<>();
        for (Ability a : s.abilities()) if (a != null) out.add(FormMoves.boost(a, kind));      // Mega/MAX versions: stronger, renamed
        for (String a : extraAbilityIds) out.add(FormMoves.boost(Ability.byId(a), kind));
        return out;
    }
}
