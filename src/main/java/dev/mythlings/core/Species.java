package dev.mythlings.core;

import java.util.*;

/** Data for one species. Each species gets its OWN registered EntityType and its own model/texture. */
public record Species(String id, String displayName, MythType type, Rarity rarity,
                      int hp, int attack, int defense, int speed, float width, float height,
                      Temperament temperament, MoveStyle moveStyle, List<String> abilityIds, String blurb) {

    private static final Map<String, Species> BY_ID = new LinkedHashMap<>();
    private static void add(String id, String name, MythType t, Rarity r, int hp, int atk, int def, int spd,
                            float w, float h, Temperament tm, MoveStyle ms, String blurb, String... abilities) {
        float up = Math.max(1f, MIN_HEIGHT / h);               // every Mythling stands at least 2 blocks tall; the model is scaled up by the same factor
        if (up > 1f) SIZE_UP.put(id, up);
        BY_ID.put(id, new Species(id, name, t, r, hp, atk, def, spd, w * up, h * up, tm, ms, List.of(abilities), blurb));
    }

    /** Smallest standing height of any Mythling (blocks). The models are authored at their natural size; the hitbox and the rendering are scaled by {@link #sizeUp}. */
    public static final float MIN_HEIGHT = 2.0f;
    private static final Map<String, Float> SIZE_UP = new HashMap<>();
    /** Factor the authored model is enlarged by to reach {@link #MIN_HEIGHT} (1 for species already that tall). */
    public static float sizeUp(String id) { return SIZE_UP.getOrDefault(id, 1f); }

    static {
        // ---- Starter set (steps 1-3) ----
        add("pipkin", "Pipkin", MythType.GROVE, Rarity.COMMON, 14, 40, 35, 50, 0.5f, 0.6f, Temperament.PEACEFUL, MoveStyle.HOP,
            "A sprout with legs. Panics at everything, forgives everyone.", "tackle", "vine_lash", "seed_spit", "petal_storm");
        add("snorbo", "Snorbo", MythType.TIDE, Rarity.COMMON, 18, 35, 45, 30, 0.8f, 0.7f, Temperament.CURIOUS, MoveStyle.WADDLE,
            "Hums through its snorkel. Will follow you for no reason.", "tackle", "splash", "dribble_dunk", "belly_wave", "bubble_mend");
        add("fizzwhat", "Fizzwhat", MythType.SPARK, Rarity.UNCOMMON, 12, 55, 30, 80, 0.5f, 0.5f, Temperament.SHY, MoveStyle.SCUTTLE,
            "Static with opinions. Gone before you see it.", "zap", "tackle", "pop_rocks", "zip_dash");
        add("kettlebum", "Kettlebum", MythType.GEAR, Rarity.COMMON, 20, 45, 55, 25, 0.8f, 0.9f, Temperament.TERRITORIAL, MoveStyle.WADDLE,
            "Whistles when angry. Always angry.", "tackle", "piston_punch", "cog_catapult", "clatter_clap", "clank_guard");
        add("murgle", "Murgle", MythType.VENOM, Rarity.UNCOMMON, 16, 50, 35, 55, 0.7f, 0.6f, Temperament.AGGRESSIVE, MoveStyle.WALK,
            "Slimy, spiny and entirely too confident.", "toxic_spit", "tackle", "tail_prick", "slime_stomp");
        add("auralith", "Auralith", MythType.RADIANT, Rarity.LEGENDARY, 150, 125, 115, 95, 2.4f, 4.5f, Temperament.TERRITORIAL, MoveStyle.WALK,
            "The dawn guardian. Its halo has never stopped turning.", "dawnbeam", "radiant_nova", "halo_cleave", "zenith_rush", "dawn_mend");
        // ---- Auralith's split evolution (Cinder Stone -> red Solarith, Rime Stone -> blue Lunarith) ----
        add("solarith", "Solarith", MythType.FLAME, Rarity.LEGENDARY, 165, 145, 120, 100, 2.4f, 4.5f, Temperament.TERRITORIAL, MoveStyle.WALK,
            "Auralith's red dusk-flame. The halo that once only rose now burns.", "dawnbeam", "halo_cleave", "eruption", "slag_lob", "dawn_mend");
        add("lunarith", "Lunarith", MythType.FROST, Rarity.LEGENDARY, 170, 125, 140, 95, 2.4f, 4.5f, Temperament.TERRITORIAL, MoveStyle.WALK,
            "Auralith's blue moon-calm. The halo that once only rose now keeps the night.", "aurora_lance", "radiant_nova", "whiteout", "glacier_hurl", "dawn_mend");

        // ---- Stage 4 batch: ordinary species ----
        add("dozzle", "Dozzle", MythType.NORMAL, Rarity.COMMON, 20, 30, 40, 20, 0.7f, 0.5f, Temperament.PEACEFUL, MoveStyle.WADDLE,
            "A walking pillow in a nightcap. Falls asleep mid-step.", "pillow_bonk", "lullaby_puff", "belly_flop", "tantrum");
        add("sprocklet", "Sprocklet", MythType.GEAR, Rarity.UNCOMMON, 12, 45, 35, 70, 0.4f, 0.5f, Temperament.CURIOUS, MoveStyle.SCUTTLE,
            "Wind-up critter. Runs down at the worst moments.", "spring_snap", "bolt_bark", "chain_flail", "gearbox_grind", "overwind");
        add("gloomp", "Gloomp", MythType.SHADE, Rarity.UNCOMMON, 15, 50, 25, 45, 0.9f, 0.4f, Temperament.SHY, MoveStyle.FLOAT,
            "A puddle of dusk that watches you through periscope eyes.", "gloom_slick", "puddle_lunge", "creep_nibble", "lights_out");
        add("cragnash", "Cragnash", MythType.STONE, Rarity.UNCOMMON, 26, 60, 70, 25, 1.1f, 0.8f, Temperament.TERRITORIAL, MoveStyle.SCUTTLE,
            "Boulder crab. Mistakes your boots for rivals.", "pincer_pinch", "gravel_gob", "rubble_rumble", "tremor_tap", "shell_up");
        add("flickerwick", "Flickerwick", MythType.FLAME, Rarity.UNCOMMON, 14, 55, 25, 60, 0.5f, 1.0f, Temperament.CURIOUS, MoveStyle.FLOAT,
            "A candle that never burns down, drifting toward warm hands.", "wax_drip", "wick_flare", "singe", "kindle_rush");
        add("pudgeon", "Pudgeon", MythType.GALE, Rarity.COMMON, 16, 35, 30, 75, 0.6f, 0.7f, Temperament.PEACEFUL, MoveStyle.HOP,
            "Round bird with wings far too small. Flaps anyway.", "tackle", "feather_dart", "gust_flap", "dive_peck");
        add("frostnoggin", "Frostnoggin", MythType.FROST, Rarity.UNCOMMON, 18, 50, 40, 45, 0.6f, 0.8f, Temperament.SHY, MoveStyle.HOP,
            "Just a very cold head, hopping about on two small feet.", "snowball_toss", "noggin_bonk", "slush_slap", "cold_snap");
        add("tidlepod", "Tidlepod", MythType.TIDE, Rarity.COMMON, 17, 40, 35, 35, 0.6f, 1.0f, Temperament.PEACEFUL, MoveStyle.FLOAT,
            "A drifting seed pod trailing slow, glowing tendrils.", "sting_tendril", "splash", "ink_blot", "drizzle_burst", "bubble_mend");
        add("mossbucket", "Mossbucket", MythType.GROVE, Rarity.COMMON, 22, 40, 50, 30, 0.7f, 0.8f, Temperament.CURIOUS, MoveStyle.WADDLE,
            "An old bucket that grew a garden and a personality.", "moss_slosh", "vine_lash", "bramble_hug", "tangle_stomp", "fern_mend");
        add("zingaree", "Zingaree", MythType.SPARK, Rarity.RARE, 13, 58, 28, 85, 0.6f, 0.4f, Temperament.TERRITORIAL, MoveStyle.SCUTTLE,
            "Three-segment noodle full of lightning. Never holds still.", "slither_shock", "zap", "tangle_zap", "shock_waltz");
        add("hexapuff", "Hexapuff", MythType.VENOM, Rarity.UNCOMMON, 20, 48, 45, 40, 0.8f, 0.7f, Temperament.TERRITORIAL, MoveStyle.SCUTTLE,
            "Six legs, one fluffy spore-cloud of a body. Do not squeeze.", "toxic_spit", "spore_burst", "gooey_grab", "nibble_nip");
        add("lumbershrug", "Lumbershrug", MythType.GROVE, Rarity.RARE, 40, 75, 60, 30, 1.2f, 1.7f, Temperament.PEACEFUL, MoveStyle.WALK,
            "Gentle giant of the deep woods. Shrugs off almost everything.", "branch_swat", "root_slam", "thorn_toss", "sunbeam_sip", "fern_mend");

        // ---- Stage 4 batch: legendaries ----
        add("hush", "Hush", MythType.SHADE, Rarity.LEGENDARY, 130, 115, 90, 100, 1.6f, 2.6f, Temperament.TERRITORIAL, MoveStyle.FLOAT,
            "The silent moth-cloak. Birdsong stops when it is near.", "umbral_lance", "eclipse", "shroud_rend", "nightfall_dust", "veil_mend");
        add("tumbledown", "Tumbledown", MythType.STONE, Rarity.LEGENDARY, 160, 120, 125, 35, 2.4f, 3.2f, Temperament.TERRITORIAL, MoveStyle.WALK,
            "A walking mountain carrying one small lantern. Nobody knows why.", "boulder_toss", "landslide", "summit_slam", "scree_roll", "mountain_guard");
        add("ostinato", "Ostinato", MythType.SPARK, Rarity.LEGENDARY, 110, 125, 80, 110, 1.4f, 2.2f, Temperament.TERRITORIAL, MoveStyle.FLOAT,
            "Storm conductor. Its rings hum one note, endlessly rising.", "chain_zap", "crescendo", "tuning_strike", "staccato_storm", "static_veil", "overture_mend");
        add("oomphalo", "Oomphalo", MythType.TIDE, Rarity.LEGENDARY, 170, 105, 100, 45, 2.6f, 3.0f, Temperament.TERRITORIAL, MoveStyle.FLOAT,
            "A drifting whale-snail the size of a house. Its shell hums like the sea.", "tidal_surge", "maelstrom", "shell_ram", "brine_geyser", "shell_ward", "deep_mend");
        add("nivalune", "Nivalune", MythType.FROST, Rarity.LEGENDARY, 115, 115, 85, 105, 1.7f, 3.2f, Temperament.TERRITORIAL, MoveStyle.WALK,
            "Aurora stag. Wherever it walks, the night sky follows a little behind.", "aurora_lance", "whiteout", "stag_charge", "snowfall_volley", "rime_veil", "frost_mend");
        add("kilnagog", "Kilnagog", MythType.FLAME, Rarity.LEGENDARY, 150, 125, 110, 40, 2.2f, 3.2f, Temperament.TERRITORIAL, MoveStyle.WALK,
            "A furnace that learned to walk. Still thinks it is baking something.", "slag_lob", "eruption", "tong_swing", "cinder_blast", "kiln_heart", "ember_mend");

        // ---- Legendary batch 2 (summoned at their altars with a Summoning Orb; never spawn naturally) ----
        add("eldervine", "Eldervine", MythType.GROVE, Rarity.LEGENDARY, 145, 115, 100, 80, 2.0f, 3.6f, Temperament.TERRITORIAL, MoveStyle.FLOAT,
            "A wyrm of living wood coiled around its own heart. Its crown is a flower that never closes.", "thorn_lance", "bloom_nova", "strangle_coil", "pollen_tempest", "heartwood_guard", "canopy_mend");
        add("horologon", "Horologon", MythType.GEAR, Rarity.LEGENDARY, 135, 120, 120, 60, 1.8f, 3.4f, Temperament.TERRITORIAL, MoveStyle.WALK,
            "A tower clock that learned to walk. Every hour it has ever kept is still ticking somewhere inside.", "minute_hand", "chime_blast", "pendulum_beam", "time_stutter", "stopped_clock", "rewind_mend");
        add("scorvane", "Scorvane", MythType.VENOM, Rarity.LEGENDARY, 120, 130, 95, 95, 2.4f, 2.6f, Temperament.TERRITORIAL, MoveStyle.WALK,
            "Armour and venom grown into one animal. The crystals on its back are older than the cave.", "stinger_strike", "venom_lance", "miasma_bloom", "claw_crush", "chitin_ward", "antivenin_mend");

        // ---- Space dragons (overhaul step 2b): regular species, NOT legendary. The Cosmic Dragon is the first FLYING mount. ----
        add("cosmic_dragon", "Cosmic Dragon", MythType.RADIANT, Rarity.EPIC, 60, 95, 85, 80, 2.0f, 3.0f, Temperament.NEUTRAL, MoveStyle.WALK,
            "A young star-drake. Its wings carry real constellations, and it will carry you among them once it trusts you.",
            "cosmic_bolt", "starburst", "comet_rush", "gust_flap", "star_ward", "astral_mend");

        add("alien_dragon", "Alien Dragon", MythType.VENOM, Rarity.RARE, 48, 88, 62, 92, 2.0f, 3.0f, Temperament.NEUTRAL, MoveStyle.WALK,
            "Four eyes, no known origin. It phases through the air in short jumps, and poison simply does not take.",
            "plasma_orb", "xeno_pulse", "phase_lunge", "tendril_lash", "bio_shell", "spore_mend");

        // ---- The Blackhole: a hole in the Hum (legendary, not part of the Choir). No natural spawn; see README for how it is obtained. ----
        add("blackhole", "Blackhole", MythType.SHADE, Rarity.LEGENDARY, 140, 135, 110, 70, 2.8f, 4.1f, Temperament.NEUTRAL, MoveStyle.FLOAT,
            "Not a note and not a rest: the place where the song falls out of the world. It does not hate you. It only pulls.",
            "gravity_well", "singularity", "spaghettify", "event_horizon", "veil_mend");

        // ---- Biscuit: a big golden dog who is simply delighted to be here. The humble counterpart to Mittens (legendary, no natural spawn; offer a bone to an ordinary Mythling). ----
        add("biscuit", "Biscuit", MythType.NORMAL, Rarity.LEGENDARY, 160, 125, 135, 100, 1.5f, 1.7f, Temperament.CURIOUS, MoveStyle.WALK,
            "A very large, very golden dog who has no idea he is a legend. He thinks every Mythling is a friend he has not met yet, and he is always right about the good ones.",
            "good_boy_bonk", "fetch_stick", "happy_zoomies", "loyal_howl", "mighty_tackle", "belly_rubs");

        // ---- Mittens: a small black cat in white mittens who is, in her own opinion, the god of everything (legendary, no natural spawn; summon like the Blackhole). ----
        add("mittens", "Mittens", MythType.RADIANT, Rarity.LEGENDARY, 140, 170, 100, 115, 1.2f, 1.95f, Temperament.TERRITORIAL, MoveStyle.WALK,
            "Small, black, and entirely certain she made the sun. She accepts tribute in fish, and every table in the world has already been judged and found lacking.",
            "smite_paw", "knock_it_off", "decree_of_mittens", "ninefold_nova", "divine_zoomies", "worship_mend");

        add("ruinmaw", "Ruinmaw", MythType.FLAME, Rarity.EPIC, 175, 155, 105, 78, 3.8f, 7.7f, Temperament.AGGRESSIVE, MoveStyle.WALK,
            "A gaunt, seam-cracked colossus with a jaw in three hinges and eyes too small for its face. It does not hunt. It simply arrives, and the ground remembers.",
            "calamity_beam", "tong_swing", "seam_burst", "wax_drip", "hearth_hug");
        add("cragtyrant", "Cragtyrant", MythType.STONE, Rarity.EPIC, 190, 140, 133, 62, 4.1f, 6.8f, Temperament.TERRITORIAL, MoveStyle.WALK,
            "A mountain that learned to walk, armoured in overlapping slabs and crowned with three horns. The cracks in its hide glow where it is angriest.",
            "tectonic_stomp", "scree_roll", "boulder_barrage", "geode_lob", "shell_up");
        add("hollowstar", "Hollowstar", MythType.SHADE, Rarity.EPIC, 150, 150, 100, 112, 3.5f, 7.0f, Temperament.NEUTRAL, MoveStyle.FLOAT,
            "A skeletal sky-wyrm with a star burning in its empty chest. Its halo is made of stars that broke, and it carries them everywhere, gently.",
            "starfall_requiem", "pounce_in_dark", "hollow_nova", "eclipse", "wisp_away");

        // ---- MYTHICS: the rarest tier, above the Legendaries. Each is a fusion of several creatures; summoned with its Relic (see ModItems / MythicRelicItem). ----
        add("drakon", "Drakon", MythType.FLAME, Rarity.MYTHIC, 200, 195, 150, 118, 3.8f, 6.7f, Temperament.NEUTRAL, MoveStyle.WALK,
            "Wolf, dragon and scorpion in one loyal, competitive body. It carries its stinger over its back like a banner and its fire behind its teeth.",
            "dragonfire", "scorpion_sting", "rend_armor", "sky_dive", "pack_howl", "ember_ward");
        add("nerox", "Nerox", MythType.TIDE, Rarity.MYTHIC, 215, 182, 168, 105, 4.4f, 5.8f, Temperament.NEUTRAL, MoveStyle.WALK,
            "Orca, shark, rhino and octopus, and cleverer than all four. It plays tricks with tides and keeps score of every one of them.",
            "tentacle_crush", "rhino_charge", "sonar_pulse", "riptide_rush", "thick_hide", "tide_ward");
        add("vorthrax", "Vorthrax", MythType.SHADE, Rarity.MYTHIC, 228, 205, 172, 88, 5.6f, 9.5f, Temperament.TERRITORIAL, MoveStyle.WALK,
            "Nobody has ever named either of its parents, the kaiju or the alien. It adapts to whatever hurts it, then gets curious about the thing that did.",
            "void_breath", "adapt_armor", "tail_scythe", "crystal_storm", "regenerate", "colossal_crush");
        add("amaterasu", "Amaterasu", MythType.RADIANT, Rarity.MYTHIC, 198, 188, 142, 134, 3.6f, 7.0f, Temperament.NEUTRAL, MoveStyle.WALK,
            "A dark kitsune who crowned itself with dawn. Nine tails, gold-feathered wings, and a roar that sounds like sunrise coming for you.",
            "dawn_roar", "nine_tail_sweep", "mirage_veil", "celestial_dive", "sunlit_mend", "eclipse_flare");
        add("cheroxa", "Cheroxa", MythType.VENOM, Rarity.MYTHIC, 215, 195, 165, 100, 5.0f, 4.2f, Temperament.TERRITORIAL, MoveStyle.WALK,
            "A crocodile that got too close to something glowing. Six legs, three eyes, and a second head growing out of the first, which argues with it constantly.",
            "twin_bite", "gamma_breath", "tail_lash", "meltdown_nova", "mutant_hide", "isotope_mend");
        add("eclydrax", "Eclydrax", MythType.SHADE, Rarity.MYTHIC, 205, 205, 155, 138, 4.6f, 6.1f, Temperament.TERRITORIAL, MoveStyle.WALK,
            "A void dragon that learned to be a machine, or a machine that learned to be a dragon. Four eyes, a tail that does not seem to end, and a sky it keeps cutting open.",
            "void_rend", "singularity_breath", "blade_lash", "event_horizon", "chitin_phase", "stellar_mend");

        // <generated:species-calls>
        roster0();
        roster1();
        roster2();
        roster3();
        roster4();
        roster5();
        roster6();
        roster7();
        roster8();
        roster9();
        roster10();
        roster11();
        roster12();
    // </generated:species-calls>
        roster15();
        roster16();
        roster13();
        roster14();
    }
    // <generated:species-methods>
    private static void roster0() {
        add("gubbins", "Gubbins", MythType.SHADE, Rarity.UNCOMMON, 26, 57, 50, 47, 0.7f, 0.8f, Temperament.NEUTRAL, MoveStyle.WADDLE,
            "A lump that thinks it is a hero. Sulks in the dark and giggles when found.", "whisper_beam", "creep_nibble", "pop_rocks", "boo_stomp", "wisp_away");
        add("splotch", "Splotch", MythType.SPARK, Rarity.COMMON, 22, 53, 52, 52, 0.7f, 0.8f, Temperament.NEUTRAL, MoveStyle.WADDLE,
            "A lump that thinks it is a hero. Zips off at the first loud noise.", "lights_out", "tangle_zap", "shock_waltz", "zap", "static_cling");
        add("wobbleton", "Wobbleton", MythType.TIDE, Rarity.UNCOMMON, 24, 58, 54, 48, 0.8f, 0.8f, Temperament.CURIOUS, MoveStyle.WADDLE,
            "Wobbles first and asks questions never. Always slightly damp, always cheerful.", "creep_nibble", "squirt", "wet_noodle", "whirlpool_waltz");
        add("blorpkin", "Blorpkin", MythType.TIDE, Rarity.COMMON, 22, 40, 41, 48, 0.7f, 0.8f, Temperament.PEACEFUL, MoveStyle.WADDLE,
            "A lump that thinks it is a hero. Always slightly damp, always cheerful.", "belly_wave", "pearl_pop", "dribble_dunk", "bubble_barge");
        add("squidge", "Squidge", MythType.SHADE, Rarity.COMMON, 21, 41, 43, 46, 0.8f, 0.8f, Temperament.PEACEFUL, MoveStyle.WADDLE,
            "Mostly goo, partly opinion. Sulks in the dark and giggles when found.", "dusk_spit", "lights_out", "creep_nibble", "gloom_grab");
        add("mungle", "Mungle", MythType.TIDE, Rarity.UNCOMMON, 26, 56, 55, 48, 0.7f, 0.8f, Temperament.CURIOUS, MoveStyle.WADDLE,
            "Mostly goo, partly opinion. Always slightly damp, always cheerful.", "splash", "drizzle_burst", "fin_flick", "sting_tendril");
        add("globbo", "Globbo", MythType.NORMAL, Rarity.EPIC, 40, 71, 83, 69, 0.7f, 0.8f, Temperament.AGGRESSIVE, MoveStyle.WADDLE,
            "Mostly goo, partly opinion. Likes being counted, loudly.", "mega_sneeze", "spit_wad", "jolt_jab", "belly_flop");
        add("plorp", "Plorp", MythType.NORMAL, Rarity.COMMON, 21, 46, 54, 52, 1.2f, 0.8f, Temperament.NEUTRAL, MoveStyle.WADDLE,
            "A lump that thinks it is a hero. Likes being counted, loudly.", "mega_sneeze", "barb_barrage", "tackle", "confetti_pop");
        add("dollop", "Dollop", MythType.SPARK, Rarity.COMMON, 24, 46, 46, 43, 0.8f, 0.9f, Temperament.PEACEFUL, MoveStyle.WADDLE,
            "Mostly goo, partly opinion. Crackles when it is nervous.", "whirlpool_waltz", "ball_lightning", "splash", "zip_dash", "capacitor_nap");
        add("snorgle", "Snorgle", MythType.NORMAL, Rarity.UNCOMMON, 27, 48, 57, 57, 0.9f, 0.8f, Temperament.SHY, MoveStyle.WADDLE,
            "Wobbles first and asks questions never. Likes being counted, loudly.", "tackle", "confetti_pop", "mega_sneeze", "stink_eye");
        add("blubbernut", "Blubbernut", MythType.TIDE, Rarity.COMMON, 23, 45, 49, 50, 0.7f, 0.8f, Temperament.PEACEFUL, MoveStyle.WADDLE,
            "Wobbles first and asks questions never. Follows puddles like they are friends.", "dribble_dunk", "squirt", "drizzle_burst", "tantrum");
        add("gelatina", "Gelatina", MythType.SHADE, Rarity.COMMON, 22, 46, 48, 44, 0.9f, 0.9f, Temperament.PEACEFUL, MoveStyle.WADDLE,
            "Wobbles first and asks questions never. Dims nearby torches by accident.", "gloom_grab", "boo_stomp", "static_nip", "dusk_spit");
        add("smudgeon", "Smudgeon", MythType.VENOM, Rarity.COMMON, 26, 48, 55, 49, 1.2f, 0.8f, Temperament.AGGRESSIVE, MoveStyle.WADDLE,
            "A lump that thinks it is a hero. Sulks when its tricks do not work.", "fever_gaze", "pustule_pop", "tail_prick", "barb_barrage", "rubbery_hide");
        add("jiggety", "Jiggety", MythType.NORMAL, Rarity.EPIC, 38, 74, 76, 76, 0.5f, 0.8f, Temperament.PEACEFUL, MoveStyle.WADDLE,
            "Wobbles first and asks questions never. Naps in sunbeams and calls it training.", "pillow_bonk", "confetti_pop", "stink_eye", "tantrum", "snack_break");
        add("bumbelow", "Bumbelow", MythType.STONE, Rarity.UNCOMMON, 25, 57, 68, 50, 0.8f, 1.2f, Temperament.NEUTRAL, MoveStyle.WADDLE,
            "Too round to fall over, too proud to admit it. Grows moss in a very particular place.", "geode_lob", "tremor_tap", "rockslide_rush", "pincer_pinch");
        add("pomfrey", "Pomfrey", MythType.FLAME, Rarity.UNCOMMON, 31, 61, 63, 50, 0.9f, 1.3f, Temperament.NEUTRAL, MoveStyle.WADDLE,
            "Stands up straight for photos and nothing else. Hums softly while it glows.", "wick_flare", "slush_slap", "wax_drip", "kindle_rush", "stoke");
        add("chubbit", "Chubbit", MythType.NORMAL, Rarity.UNCOMMON, 26, 54, 59, 42, 0.8f, 1.0f, Temperament.PEACEFUL, MoveStyle.WADDLE,
            "Stands up straight for photos and nothing else. Naps in sunbeams and calls it training.", "splash", "lullaby_puff", "scuffle", "ruckus");
        add("barrelbert", "Barrelbert", MythType.FROST, Rarity.RARE, 35, 60, 84, 55, 1.3f, 1.4f, Temperament.PEACEFUL, MoveStyle.WADDLE,
            "Too round to fall over, too proud to admit it. Breathes tiny clouds when it laughs.", "singe", "chill_nudge", "frost_breath", "shiver_wave");
        add("dumpling", "Dumpling", MythType.TIDE, Rarity.COMMON, 19, 40, 55, 36, 0.9f, 1.0f, Temperament.PEACEFUL, MoveStyle.WADDLE,
            "Too round to fall over, too proud to admit it. Always slightly damp, always cheerful.", "grindstone_spin", "squirt", "bubble_barge", "whirlpool_waltz");
        add("tubbins", "Tubbins", MythType.STONE, Rarity.COMMON, 24, 51, 60, 41, 0.9f, 0.9f, Temperament.CURIOUS, MoveStyle.WADDLE,
            "A round little walker with big feelings. Grows moss in a very particular place.", "tremor_tap", "pebble_punch", "crumble_cannon", "dust_cough", "moss_over");
        add("wobbit", "Wobbit", MythType.FROST, Rarity.RARE, 34, 66, 86, 52, 0.9f, 1.3f, Temperament.SHY, MoveStyle.WADDLE,
            "A round little walker with big feelings. Breathes tiny clouds when it laughs.", "snowdrift_slam", "hail_hurl", "cold_snap", "chill_nudge");
        add("plumpernickel", "Plumpernickel", MythType.FROST, Rarity.EPIC, 33, 77, 83, 64, 0.9f, 1.1f, Temperament.NEUTRAL, MoveStyle.WADDLE,
            "Too round to fall over, too proud to admit it. Collects snowflakes in its fur.", "hail_hurl", "cold_snap", "chill_nudge", "flare_gun", "frost_coat");
        add("roundel", "Roundel", MythType.FLAME, Rarity.RARE, 32, 64, 72, 51, 1.1f, 1.4f, Temperament.PEACEFUL, MoveStyle.WADDLE,
            "A round little walker with big feelings. Hums softly while it glows.", "singe", "quarry_quake", "pincer_pinch", "fireball_burp");
        add("stoutley", "Stoutley", MythType.FROST, Rarity.UNCOMMON, 28, 54, 74, 49, 1.0f, 1.4f, Temperament.CURIOUS, MoveStyle.WADDLE,
            "A round little walker with big feelings. Collects snowflakes in its fur.", "shiver_wave", "cold_snap", "sleet_spit", "noggin_bonk");
        add("bunbun", "Bunbun", MythType.STONE, Rarity.COMMON, 20, 48, 54, 39, 0.8f, 1.1f, Temperament.NEUTRAL, MoveStyle.WADDLE,
            "A round little walker with big feelings. Counts its own pebbles twice.", "grindstone_spin", "pebble_punch", "rockslide_rush", "dust_cough");
        add("nugget", "Nugget", MythType.NORMAL, Rarity.UNCOMMON, 27, 45, 61, 44, 1.0f, 1.4f, Temperament.NEUTRAL, MoveStyle.WADDLE,
            "A round little walker with big feelings. Naps in sunbeams and calls it training.", "belly_flop", "tantrum", "tackle", "lullaby_puff", "brace_up");
        add("tummelo", "Tummelo", MythType.TIDE, Rarity.UNCOMMON, 27, 53, 75, 50, 0.8f, 1.4f, Temperament.PEACEFUL, MoveStyle.WADDLE,
            "Stands up straight for photos and nothing else. Burbles when it is thinking.", "slush_slap", "squirt", "dribble_dunk", "belly_wave", "bubble_mend");
        add("stompkin", "Stompkin", MythType.GROVE, Rarity.UNCOMMON, 25, 66, 72, 41, 1.2f, 1.2f, Temperament.NEUTRAL, MoveStyle.WALK,
            "Stubborn, loyal and heavier than it looks. Tends moss on its own back.", "creeper_trip", "leaf_whap", "root_slam", "moss_slosh");
        add("grumbleton", "Grumbleton", MythType.FLAME, Rarity.EPIC, 34, 85, 91, 51, 1.3f, 1.2f, Temperament.PEACEFUL, MoveStyle.WALK,
            "A sturdy four-legged trundler. Leaves tiny scorch marks on its favourite things.", "bonfire_stomp", "flare_gun", "smoulder_nuzzle", "grindstone_spin", "hearth_hug");
        add("trundlet", "Trundlet", MythType.FLAME, Rarity.UNCOMMON, 25, 60, 70, 45, 1.2f, 1.2f, Temperament.NEUTRAL, MoveStyle.WALK,
            "Stubborn, loyal and heavier than it looks. Sneezes sparks when it gets excited.", "kindle_rush", "backdraft", "flare_gun", "hot_potato");
        add("brumbo", "Brumbo", MythType.GROVE, Rarity.UNCOMMON, 28, 57, 68, 41, 1.5f, 1.1f, Temperament.TERRITORIAL, MoveStyle.WALK,
            "Moves like a wheelbarrow with a plan. Tends moss on its own back.", "vine_lash", "pebble_punch", "tremor_tap", "sunbeam_sip");
        add("thudwick", "Thudwick", MythType.GROVE, Rarity.COMMON, 24, 52, 57, 39, 1.2f, 0.8f, Temperament.NEUTRAL, MoveStyle.WALK,
            "Stubborn, loyal and heavier than it looks. Naps through spring and wakes for autumn.", "moss_slosh", "snowdrift_slam", "petal_storm", "leaf_whap");
        add("mulligrub", "Mulligrub", MythType.GROVE, Rarity.UNCOMMON, 27, 64, 64, 47, 1.2f, 1.2f, Temperament.PEACEFUL, MoveStyle.WALK,
            "Moves like a wheelbarrow with a plan. Smells of rain on leaves.", "petal_storm", "moss_slosh", "seed_spit", "creeper_trip", "photosynth_nap");
        add("haulgrim", "Haulgrim", MythType.GROVE, Rarity.COMMON, 24, 48, 50, 40, 1.4f, 1.2f, Temperament.AGGRESSIVE, MoveStyle.WALK,
            "A sturdy four-legged trundler. Smells of rain on leaves.", "pollen_puff", "bramble_hug", "petal_storm", "root_slam");
        add("bulbarra", "Bulbarra", MythType.FLAME, Rarity.COMMON, 24, 51, 56, 35, 1.6f, 1.0f, Temperament.TERRITORIAL, MoveStyle.WALK,
            "A sturdy four-legged trundler. Warms cold hands without being asked.", "ember_spit", "wick_flare", "backdraft", "singe");
        add("clodhop", "Clodhop", MythType.FLAME, Rarity.UNCOMMON, 27, 51, 58, 40, 1.6f, 1.2f, Temperament.TERRITORIAL, MoveStyle.WALK,
            "A sturdy four-legged trundler. Sneezes sparks when it gets excited.", "ash_fling", "bonfire_stomp", "flare_gun", "smoulder_nuzzle");
        add("hodgepod", "Hodgepod", MythType.NORMAL, Rarity.COMMON, 25, 54, 52, 35, 1.2f, 1.2f, Temperament.TERRITORIAL, MoveStyle.WALK,
            "Stubborn, loyal and heavier than it looks. Collects shiny pebbles and forgets where.", "ruckus", "belly_flop", "tantrum", "stink_eye");
        add("ruffnub", "Ruffnub", MythType.TIDE, Rarity.RARE, 34, 68, 82, 47, 1.2f, 0.9f, Temperament.PEACEFUL, MoveStyle.WALK,
            "Stubborn, loyal and heavier than it looks. Always slightly damp, always cheerful.", "belly_wave", "bubble_barge", "ink_blot", "whirlpool_waltz", "tide_nap");
        add("burrowby", "Burrowby", MythType.STONE, Rarity.UNCOMMON, 25, 53, 63, 45, 1.7f, 1.0f, Temperament.CURIOUS, MoveStyle.WALK,
            "Stubborn, loyal and heavier than it looks. Counts its own pebbles twice.", "spore_sprinkle", "geode_lob", "grindstone_spin", "rubble_rumble");
        add("oxwell", "Oxwell", MythType.GROVE, Rarity.EPIC, 37, 95, 85, 54, 1.4f, 1.2f, Temperament.NEUTRAL, MoveStyle.WALK,
            "Moves like a wheelbarrow with a plan. Sprouts something new every morning.", "spore_sprinkle", "branch_swat", "pollen_puff", "vine_lash");
        add("lopelot", "Lopelot", MythType.VENOM, Rarity.COMMON, 16, 45, 36, 68, 2.0f, 1.2f, Temperament.TERRITORIAL, MoveStyle.WALK,
            "Lean, quick and permanently late. Not as dangerous as it pretends.", "toxic_spit", "slime_stomp", "gooey_grab", "zap");
        add("swishel", "Swishel", MythType.FROST, Rarity.COMMON, 15, 48, 39, 75, 1.9f, 0.9f, Temperament.NEUTRAL, MoveStyle.WALK,
            "Lean, quick and permanently late. Shivers even in summer.", "spore_burst", "pustule_pop", "snowball_toss", "chill_nudge");
        add("flitzer", "Flitzer", MythType.SPARK, Rarity.COMMON, 17, 50, 36, 73, 2.0f, 0.9f, Temperament.CURIOUS, MoveStyle.WALK,
            "All legs and long tail, and it knows it. Zips off at the first loud noise.", "thunder_hiccup", "dive_peck", "jolt_jab", "breeze_burst");
        add("skaddle", "Skaddle", MythType.SHADE, Rarity.COMMON, 14, 49, 36, 69, 1.7f, 1.2f, Temperament.SHY, MoveStyle.WALK,
            "Circles you twice before deciding. Prefers the second row of anything.", "nightmare_nibble", "dust_devil", "creep_nibble", "wind_whistle");
        add("gallivant", "Gallivant", MythType.VENOM, Rarity.UNCOMMON, 19, 50, 41, 75, 2.0f, 1.2f, Temperament.CURIOUS, MoveStyle.WALK,
            "Circles you twice before deciding. Sulks when its tricks do not work.", "gooey_grab", "mist_mutter", "slime_stomp", "tail_prick", "sleep_it_off");
        add("dashmo", "Dashmo", MythType.GALE, Rarity.COMMON, 14, 50, 35, 74, 1.9f, 1.4f, Temperament.SHY, MoveStyle.WALK,
            "All legs and long tail, and it knows it. Rides every breeze it finds.", "whirl_swipe", "flutter_bump", "feather_dart", "gust_flap", "cloud_cuddle");
        add("slinkette", "Slinkette", MythType.SPARK, Rarity.RARE, 19, 66, 44, 95, 1.8f, 1.1f, Temperament.NEUTRAL, MoveStyle.WALK,
            "Circles you twice before deciding. Can never stay quiet for long.", "backdraft", "storm_sneeze", "thunder_hiccup", "slither_shock");
        add("sprintle", "Sprintle", MythType.SPARK, Rarity.UNCOMMON, 16, 54, 43, 87, 1.7f, 0.9f, Temperament.CURIOUS, MoveStyle.WALK,
            "Circles you twice before deciding. Zips off at the first loud noise.", "zap", "slither_shock", "storm_sneeze", "shadow_sneeze", "capacitor_nap");
        add("tiptoph", "Tiptoph", MythType.SHADE, Rarity.COMMON, 14, 42, 28, 69, 2.0f, 1.1f, Temperament.CURIOUS, MoveStyle.WALK,
            "Lean, quick and permanently late. Prefers the second row of anything.", "gust_flap", "puddle_lunge", "lights_out", "whisper_beam");
        add("vexel", "Vexel", MythType.FROST, Rarity.COMMON, 17, 53, 39, 69, 2.0f, 0.9f, Temperament.NEUTRAL, MoveStyle.WALK,
            "All legs and long tail, and it knows it. Frosts the grass where it sleeps.", "snowdrift_slam", "frost_breath", "icicle_poke", "nibble_nip");
        add("rangle", "Rangle", MythType.FROST, Rarity.UNCOMMON, 16, 53, 35, 84, 1.9f, 0.9f, Temperament.NEUTRAL, MoveStyle.WALK,
            "Circles you twice before deciding. Breathes tiny clouds when it laughs.", "sleet_spit", "snowball_toss", "chill_nudge", "cold_snap", "frost_coat");
        add("zoomble", "Zoomble", MythType.VENOM, Rarity.COMMON, 12, 47, 31, 61, 2.0f, 1.1f, Temperament.TERRITORIAL, MoveStyle.WALK,
            "Circles you twice before deciding. Is proud of its own smell.", "kindle_rush", "toxic_spit", "nibble_nip", "pustule_pop", "rubbery_hide");
        add("whiplashwren", "WhiplashWren", MythType.FROST, Rarity.UNCOMMON, 18, 56, 41, 87, 1.9f, 1.2f, Temperament.CURIOUS, MoveStyle.WALK,
            "All legs and long tail, and it knows it. Shivers even in summer.", "glide_tackle", "sleet_spit", "frost_breath", "snowdrift_slam");
        add("plumpet", "Plumpet", MythType.FROST, Rarity.COMMON, 17, 45, 38, 61, 0.9f, 1.0f, Temperament.CURIOUS, MoveStyle.HOP,
            "A round bird that has given up on flying gracefully. Breathes tiny clouds when it laughs.", "cold_snap", "tantrum", "noggin_bonk", "flurry_pop");
        add("cheepsy", "Cheepsy", MythType.GALE, Rarity.EPIC, 29, 69, 61, 95, 1.0f, 0.8f, Temperament.NEUTRAL, MoveStyle.HOP,
            "Flaps for emphasis, not lift. Leaves a swirl of leaves behind.", "gust_flap", "lullaby_puff", "whirl_swipe", "feather_dart", "tuck_and_drift");
        add("chirpo", "Chirpo", MythType.RADIANT, Rarity.UNCOMMON, 22, 47, 48, 78, 0.9f, 1.1f, Temperament.PEACEFUL, MoveStyle.HOP,
            "Hops everywhere out of principle. Glints whenever someone looks its way.", "sunburst", "prism_pew", "ribbon_lash", "storm_sneeze");
        add("peckish", "Peckish", MythType.NORMAL, Rarity.COMMON, 16, 44, 41, 76, 0.8f, 0.6f, Temperament.CURIOUS, MoveStyle.HOP,
            "Flaps for emphasis, not lift. Collects shiny pebbles and forgets where.", "mega_sneeze", "ruckus", "confetti_pop", "pillow_bonk");
        add("flapjack", "Flapjack", MythType.SPARK, Rarity.RARE, 22, 54, 51, 79, 0.8f, 1.0f, Temperament.NEUTRAL, MoveStyle.HOP,
            "Hops everywhere out of principle. Crackles when it is nervous.", "thunder_hiccup", "noggin_bonk", "tangle_zap", "cold_snap");
        add("squabbit", "Squabbit", MythType.GALE, Rarity.COMMON, 15, 44, 35, 56, 0.9f, 0.7f, Temperament.PEACEFUL, MoveStyle.HOP,
            "Hops everywhere out of principle. Whistles a tune it made up.", "breeze_burst", "whirl_swipe", "flutter_bump", "wind_whistle");
        add("twitterpate", "Twitterpate", MythType.FROST, Rarity.RARE, 24, 61, 49, 95, 0.9f, 1.1f, Temperament.NEUTRAL, MoveStyle.HOP,
            "Flaps for emphasis, not lift. Collects snowflakes in its fur.", "frost_breath", "slush_slap", "cold_snap", "icicle_poke");
        add("hoppsy", "Hoppsy", MythType.FROST, Rarity.RARE, 26, 60, 54, 95, 1.1f, 1.1f, Temperament.NEUTRAL, MoveStyle.HOP,
            "Flaps for emphasis, not lift. Frosts the grass where it sleeps.", "sleet_spit", "flurry_pop", "icicle_poke", "shiver_wave", "frost_coat");
        add("fluffwick", "Fluffwick", MythType.FLAME, Rarity.RARE, 25, 61, 47, 89, 0.9f, 0.7f, Temperament.SHY, MoveStyle.HOP,
            "A round bird that has given up on flying gracefully. Leaves tiny scorch marks on its favourite things.", "pop_rocks", "smoulder_nuzzle", "flare_gun", "wick_flare");
        add("tweedlebop", "Tweedlebop", MythType.FLAME, Rarity.UNCOMMON, 20, 48, 41, 78, 0.8f, 0.9f, Temperament.NEUTRAL, MoveStyle.HOP,
            "Hops everywhere out of principle. Sneezes sparks when it gets excited.", "ash_fling", "bonfire_stomp", "hot_potato", "heat_shimmer");
        add("bibbit", "Bibbit", MythType.RADIANT, Rarity.COMMON, 17, 43, 36, 62, 1.0f, 1.1f, Temperament.PEACEFUL, MoveStyle.HOP,
            "Flaps for emphasis, not lift. Turns evenings into small parades.", "lantern_lob", "halo_bonk", "ribbon_lash", "gleam_gavotte");
        add("wrenzo", "Wrenzo", MythType.FLAME, Rarity.UNCOMMON, 18, 51, 46, 68, 0.8f, 1.0f, Temperament.PEACEFUL, MoveStyle.HOP,
            "Flaps for emphasis, not lift. Warms cold hands without being asked.", "flutter_bump", "heat_shimmer", "kindle_rush", "flare_gun", "hearth_hug");
        add("duffle", "Duffle", MythType.RADIANT, Rarity.RARE, 23, 59, 44, 79, 0.8f, 1.0f, Temperament.TERRITORIAL, MoveStyle.HOP,
            "Flaps for emphasis, not lift. Throws sparkles when proud.", "glitter_spin", "noggin_bonk", "halo_bonk", "twinkle_spit");
        add("heronimus", "Heronimus", MythType.TIDE, Rarity.RARE, 18, 67, 44, 90, 0.8f, 1.3f, Temperament.CURIOUS, MoveStyle.WALK,
            "Stands on one leg and judges you. Follows puddles like they are friends.", "sting_tendril", "belly_wave", "wet_noodle", "splash");
        add("stiltorina", "Stiltorina", MythType.GROVE, Rarity.COMMON, 17, 46, 38, 74, 0.8f, 2.2f, Temperament.SHY, MoveStyle.WALK,
            "Stalks about on legs that are mostly legs. Sprouts something new every morning.", "tangle_stomp", "seed_spit", "ball_lightning", "vine_lash", "photosynth_nap");
        add("lankwell", "Lankwell", MythType.GROVE, Rarity.UNCOMMON, 15, 48, 40, 76, 0.8f, 1.4f, Temperament.NEUTRAL, MoveStyle.WALK,
            "Stalks about on legs that are mostly legs. Smells of rain on leaves.", "sunbeam_sip", "petal_storm", "bramble_hug", "dazzle_dash");
        add("beanpole", "Beanpole", MythType.TIDE, Rarity.COMMON, 17, 50, 32, 78, 0.8f, 1.9f, Temperament.CURIOUS, MoveStyle.WALK,
            "Stalks about on legs that are mostly legs. Spits water at arguments.", "dust_devil", "fin_flick", "drizzle_burst", "pearl_pop");
        add("wadewell", "Wadewell", MythType.GROVE, Rarity.COMMON, 14, 53, 37, 70, 0.8f, 1.6f, Temperament.TERRITORIAL, MoveStyle.WALK,
            "Stands on one leg and judges you. Sprouts something new every morning.", "moss_slosh", "sprout_ram", "petal_storm", "creeper_trip");
        add("reedle", "Reedle", MythType.GALE, Rarity.UNCOMMON, 20, 58, 40, 88, 0.8f, 1.6f, Temperament.TERRITORIAL, MoveStyle.WALK,
            "Stands on one leg and judges you. Leaves a swirl of leaves behind.", "updraft_slam", "pinfeather_pop", "gleam_gavotte", "whirl_swipe", "tuck_and_drift");
        add("pondera", "Pondera", MythType.SPARK, Rarity.UNCOMMON, 19, 54, 39, 88, 0.8f, 1.8f, Temperament.CURIOUS, MoveStyle.WALK,
            "Elegant until it sneezes. Can never stay quiet for long.", "jolt_jab", "arc_flick", "shock_waltz", "belly_wave");
        add("skinnybop", "Skinnybop", MythType.GALE, Rarity.RARE, 19, 62, 47, 95, 0.8f, 2.0f, Temperament.CURIOUS, MoveStyle.WALK,
            "Elegant until it sneezes. Rides every breeze it finds.", "prism_pew", "twister_toss", "glitter_spin", "flutter_bump");
        add("gangleton", "Gangleton", MythType.TIDE, Rarity.UNCOMMON, 15, 51, 38, 85, 0.8f, 1.8f, Temperament.SHY, MoveStyle.WALK,
            "Stands on one leg and judges you. Always slightly damp, always cheerful.", "drizzle_burst", "wet_noodle", "dribble_dunk", "brine_bolt");
        add("spindrel", "Spindrel", MythType.GALE, Rarity.COMMON, 14, 53, 36, 68, 0.8f, 1.7f, Temperament.NEUTRAL, MoveStyle.WALK,
            "Stalks about on legs that are mostly legs. Leaves a swirl of leaves behind.", "dust_devil", "dive_peck", "twister_toss", "feather_dart", "tuck_and_drift");
        add("flamboro", "Flamboro", MythType.GROVE, Rarity.EPIC, 21, 73, 47, 95, 0.8f, 1.9f, Temperament.TERRITORIAL, MoveStyle.WALK,
            "Elegant until it sneezes. Sprouts something new every morning.", "shock_waltz", "vine_lash", "petal_storm", "moss_slosh");
        add("stalkeen", "Stalkeen", MythType.GROVE, Rarity.UNCOMMON, 16, 52, 37, 78, 0.8f, 1.3f, Temperament.SHY, MoveStyle.WALK,
            "Stands on one leg and judges you. Smells of rain on leaves.", "belly_wave", "sprout_ram", "pearl_pop", "pollen_puff");
        add("totter", "Totter", MythType.RADIANT, Rarity.COMMON, 13, 43, 35, 62, 0.8f, 1.9f, Temperament.NEUTRAL, MoveStyle.WALK,
            "Stalks about on legs that are mostly legs. Turns evenings into small parades.", "gleam_gavotte", "twinkle_spit", "sunburst", "dazzle_dash");
        add("noodlin", "Noodlin", MythType.GROVE, Rarity.RARE, 21, 81, 46, 83, 1.9f, 0.4f, Temperament.NEUTRAL, MoveStyle.SCUTTLE,
            "Moves in an S and thinks in a Z. Naps through spring and wakes for autumn.", "root_slam", "sunbeam_sip", "vine_lash", "sprout_ram", "bark_up");
        add("slinkus", "Slinkus", MythType.TIDE, Rarity.UNCOMMON, 16, 56, 37, 69, 2.0f, 0.4f, Temperament.PEACEFUL, MoveStyle.SCUTTLE,
            "Pours itself across the ground. Burbles when it is thinking.", "fin_flick", "drizzle_burst", "belly_wave", "ink_blot");
        add("ribbonetta", "Ribbonetta", MythType.VENOM, Rarity.UNCOMMON, 20, 65, 48, 72, 2.0f, 0.6f, Temperament.NEUTRAL, MoveStyle.SCUTTLE,
            "Moves in an S and thinks in a Z. Leaves a faint green shimmer on the ground.", "backdraft", "heat_shimmer", "pounce_and_pout", "mist_mutter");
        add("hissbert", "Hissbert", MythType.SPARK, Rarity.UNCOMMON, 16, 71, 36, 72, 2.0f, 0.6f, Temperament.NEUTRAL, MoveStyle.SCUTTLE,
            "Moves in an S and thinks in a Z. Makes your hair stand on end, fondly.", "zip_dash", "fizzle_bolt", "storm_sneeze", "arc_flick", "static_cling");
        add("coilbert", "Coilbert", MythType.FLAME, Rarity.COMMON, 17, 63, 37, 62, 2.0f, 0.6f, Temperament.NEUTRAL, MoveStyle.SCUTTLE,
            "Moves in an S and thinks in a Z. Leaves tiny scorch marks on its favourite things.", "nightmare_nibble", "backdraft", "kindle_rush", "wax_drip");
        add("wriggly", "Wriggly", MythType.SHADE, Rarity.RARE, 20, 70, 39, 76, 2.0f, 0.5f, Temperament.AGGRESSIVE, MoveStyle.SCUTTLE,
            "Pours itself across the ground. Sulks in the dark and giggles when found.", "shadow_sneeze", "smoulder_nuzzle", "umbrage_spin", "pounce_in_dark", "wisp_away");
        add("scarfe", "Scarfe", MythType.FLAME, Rarity.UNCOMMON, 21, 74, 36, 72, 2.0f, 0.4f, Temperament.AGGRESSIVE, MoveStyle.SCUTTLE,
            "Pours itself across the ground. Hums softly while it glows.", "wick_flare", "singe", "zap", "flare_gun", "stoke");
        add("sinuous", "Sinuous", MythType.VENOM, Rarity.EPIC, 22, 90, 53, 95, 2.0f, 0.4f, Temperament.AGGRESSIVE, MoveStyle.SCUTTLE,
            "Moves in an S and thinks in a Z. Sulks when its tricks do not work.", "nibble_nip", "spore_burst", "singe", "mist_mutter", "rubbery_hide");
        add("zigzaggle", "Zigzaggle", MythType.TIDE, Rarity.COMMON, 16, 55, 28, 65, 2.0f, 0.6f, Temperament.NEUTRAL, MoveStyle.SCUTTLE,
            "Moves in an S and thinks in a Z. Burbles when it is thinking.", "belly_wave", "ink_blot", "singe", "fin_flick");
        add("squirmo", "Squirmo", MythType.SHADE, Rarity.COMMON, 18, 56, 35, 66, 2.0f, 0.4f, Temperament.NEUTRAL, MoveStyle.SCUTTLE,
            "A scarf with a bad attitude. Is always three steps behind its own shadow.", "boo_stomp", "fin_flick", "sulk_slam", "nightmare_nibble", "wisp_away");
        add("loopsy", "Loopsy", MythType.VENOM, Rarity.UNCOMMON, 18, 58, 35, 67, 2.0f, 0.6f, Temperament.AGGRESSIVE, MoveStyle.SCUTTLE,
            "A scarf with a bad attitude. Not as dangerous as it pretends.", "tail_prick", "barb_barrage", "backdraft", "wax_drip");
    }
    private static void roster1() {
        add("twistle", "Twistle", MythType.FLAME, Rarity.UNCOMMON, 21, 70, 40, 70, 2.0f, 0.6f, Temperament.TERRITORIAL, MoveStyle.SCUTTLE,
            "A scarf with a bad attitude. Hums softly while it glows.", "smoulder_nuzzle", "ember_spit", "storm_sneeze", "wick_flare");
        add("slythe", "Slythe", MythType.SHADE, Rarity.COMMON, 15, 62, 32, 67, 2.0f, 0.6f, Temperament.TERRITORIAL, MoveStyle.SCUTTLE,
            "A scarf with a bad attitude. Prefers the second row of anything.", "tangle_zap", "umbrage_spin", "pounce_in_dark", "shadow_sneeze", "wisp_away");
        add("wigglesby", "Wigglesby", MythType.NORMAL, Rarity.EPIC, 37, 76, 79, 68, 1.8f, 0.8f, Temperament.CURIOUS, MoveStyle.SCUTTLE,
            "A stack of fuzzy segments marching in step. Naps in sunbeams and calls it training.", "tackle", "tantrum", "confetti_pop", "lullaby_puff");
        add("chompkin", "Chompkin", MythType.NORMAL, Rarity.COMMON, 25, 41, 46, 43, 2.0f, 0.4f, Temperament.NEUTRAL, MoveStyle.SCUTTLE,
            "Dreams of being something with wings. Smells faintly of warm bread.", "stink_eye", "lullaby_puff", "mega_sneeze", "scuffle");
        add("munchling", "Munchling", MythType.NORMAL, Rarity.COMMON, 25, 40, 54, 41, 1.6f, 0.8f, Temperament.CURIOUS, MoveStyle.SCUTTLE,
            "A stack of fuzzy segments marching in step. Smells faintly of warm bread.", "stink_eye", "tackle", "spore_burst", "fever_gaze");
        add("inchworth", "Inchworth", MythType.NORMAL, Rarity.UNCOMMON, 27, 47, 56, 47, 1.6f, 0.8f, Temperament.PEACEFUL, MoveStyle.SCUTTLE,
            "Eats, naps, eats again, repeats. Likes being counted, loudly.", "pebble_flick", "tackle", "mega_sneeze", "updraft_slam", "snack_break");
        add("crawlsy", "Crawlsy", MythType.RADIANT, Rarity.COMMON, 23, 39, 50, 45, 1.6f, 0.8f, Temperament.NEUTRAL, MoveStyle.SCUTTLE,
            "A stack of fuzzy segments marching in step. Throws sparkles when proud.", "ruckus", "sparkle_pop", "spit_wad", "ribbon_lash", "shine_shield");
        add("nibblet", "Nibblet", MythType.GROVE, Rarity.UNCOMMON, 29, 54, 61, 52, 2.0f, 0.4f, Temperament.SHY, MoveStyle.SCUTTLE,
            "Dreams of being something with wings. Tends moss on its own back.", "pollen_puff", "spore_burst", "vine_lash", "toxic_spit");
        add("fuzzwick", "Fuzzwick", MythType.GROVE, Rarity.COMMON, 26, 45, 57, 41, 2.0f, 0.6f, Temperament.SHY, MoveStyle.SCUTTLE,
            "Eats, naps, eats again, repeats. Naps through spring and wakes for autumn.", "pinfeather_pop", "leaf_whap", "root_slam", "moss_slosh", "fern_mend");
        add("segmentia", "Segmentia", MythType.VENOM, Rarity.EPIC, 35, 63, 77, 63, 1.6f, 0.6f, Temperament.PEACEFUL, MoveStyle.SCUTTLE,
            "Eats, naps, eats again, repeats. Not as dangerous as it pretends.", "gas_giggle", "drool_dart", "nibble_nip", "mega_sneeze", "sleep_it_off");
        add("larvelous", "Larvelous", MythType.GROVE, Rarity.RARE, 31, 52, 64, 62, 1.6f, 0.8f, Temperament.SHY, MoveStyle.SCUTTLE,
            "Dreams of being something with wings. Smells of rain on leaves.", "bramble_hug", "updraft_slam", "sunbeam_sip", "petal_storm");
        add("bumblegrub", "Bumblegrub", MythType.NORMAL, Rarity.EPIC, 34, 66, 80, 66, 1.6f, 0.9f, Temperament.SHY, MoveStyle.SCUTTLE,
            "Dreams of being something with wings. Collects shiny pebbles and forgets where.", "pillow_bonk", "tantrum", "confetti_pop", "mega_sneeze", "snack_break");
        add("snuggrub", "Snuggrub", MythType.GROVE, Rarity.UNCOMMON, 30, 53, 60, 51, 2.0f, 0.4f, Temperament.SHY, MoveStyle.SCUTTLE,
            "A stack of fuzzy segments marching in step. Naps through spring and wakes for autumn.", "stink_eye", "ruckus", "moss_slosh", "sprout_ram", "fern_mend");
        add("mothballs", "Mothballs", MythType.GROVE, Rarity.UNCOMMON, 27, 45, 65, 53, 1.6f, 0.8f, Temperament.PEACEFUL, MoveStyle.SCUTTLE,
            "A stack of fuzzy segments marching in step. Tends moss on its own back.", "ribbon_lash", "sunburst", "pollen_puff", "bramble_hug");
        add("cocoonie", "Cocoonie", MythType.NORMAL, Rarity.UNCOMMON, 25, 42, 59, 51, 1.6f, 0.4f, Temperament.NEUTRAL, MoveStyle.SCUTTLE,
            "Eats, naps, eats again, repeats. Smells faintly of warm bread.", "tantrum", "belly_flop", "leaf_whap", "lullaby_puff");
        add("gillbert", "Gillbert", MythType.SPARK, Rarity.COMMON, 17, 43, 44, 45, 1.1f, 1.4f, Temperament.SHY, MoveStyle.WADDLE,
            "Flops purposefully on two small legs. Zips off at the first loud noise.", "arc_flick", "slither_shock", "fizzle_bolt", "pop_rocks", "capacitor_nap");
        add("finnegan", "Finnegan", MythType.FROST, Rarity.EPIC, 28, 75, 65, 73, 0.8f, 1.3f, Temperament.CURIOUS, MoveStyle.WADDLE,
            "A fish that left the water and kept the attitude. Collects snowflakes in its fur.", "noggin_bonk", "chill_nudge", "snowdrift_slam", "sleet_spit", "hibernate_hum");
        add("flopper", "Flopper", MythType.TIDE, Rarity.UNCOMMON, 21, 52, 49, 59, 1.1f, 1.5f, Temperament.TERRITORIAL, MoveStyle.WADDLE,
            "Flops purposefully on two small legs. Follows puddles like they are friends.", "dribble_dunk", "drizzle_burst", "fin_flick", "brine_bolt", "kelp_cloak");
        add("perchance", "Perchance", MythType.SHADE, Rarity.UNCOMMON, 26, 65, 55, 59, 1.1f, 1.1f, Temperament.CURIOUS, MoveStyle.WADDLE,
            "Gasps dramatically but never actually suffers. Dims nearby torches by accident.", "whisper_beam", "pearl_pop", "sulk_slam", "lights_out", "dream_sip");
        add("mackerelle", "Mackerelle", MythType.SHADE, Rarity.COMMON, 20, 52, 44, 57, 1.1f, 1.2f, Temperament.CURIOUS, MoveStyle.WADDLE,
            "A fish that left the water and kept the attitude. Dims nearby torches by accident.", "whirlpool_waltz", "umbrage_spin", "sulk_slam", "dusk_spit", "dream_sip");
        add("guppernaut", "Guppernaut", MythType.SHADE, Rarity.COMMON, 17, 43, 43, 50, 1.1f, 1.4f, Temperament.TERRITORIAL, MoveStyle.WADDLE,
            "A fish that left the water and kept the attitude. Sulks in the dark and giggles when found.", "pounce_in_dark", "nightmare_nibble", "gloom_grab", "umbrage_spin", "wisp_away");
        add("splashnik", "Splashnik", MythType.FROST, Rarity.COMMON, 17, 45, 41, 52, 1.1f, 1.2f, Temperament.TERRITORIAL, MoveStyle.WADDLE,
            "Flops purposefully on two small legs. Frosts the grass where it sleeps.", "frost_breath", "snowdrift_slam", "wet_noodle", "slush_slap");
        add("trouty", "Trouty", MythType.SPARK, Rarity.COMMON, 19, 47, 44, 51, 1.0f, 1.2f, Temperament.NEUTRAL, MoveStyle.WADDLE,
            "A fish that left the water and kept the attitude. Makes your hair stand on end, fondly.", "dusk_spit", "pop_rocks", "ball_lightning", "static_nip");
        add("scalewag", "Scalewag", MythType.TIDE, Rarity.COMMON, 19, 52, 41, 54, 1.1f, 1.4f, Temperament.PEACEFUL, MoveStyle.WADDLE,
            "Flops purposefully on two small legs. Spits water at arguments.", "whirlpool_waltz", "chill_nudge", "ink_blot", "dribble_dunk");
        add("carpe", "Carpe", MythType.VENOM, Rarity.UNCOMMON, 24, 62, 55, 60, 0.8f, 1.4f, Temperament.CURIOUS, MoveStyle.WADDLE,
            "A fish that left the water and kept the attitude. Leaves a faint green shimmer on the ground.", "drool_dart", "spore_burst", "gooey_grab", "barb_barrage", "sleep_it_off");
        add("minnowzer", "Minnowzer", MythType.VENOM, Rarity.RARE, 28, 62, 56, 74, 0.8f, 1.5f, Temperament.SHY, MoveStyle.WADDLE,
            "A fish that left the water and kept the attitude. Not as dangerous as it pretends.", "gas_giggle", "barb_barrage", "nibble_nip", "snowball_toss", "sleep_it_off");
        add("brinebop", "Brinebop", MythType.SHADE, Rarity.EPIC, 30, 81, 64, 75, 0.8f, 1.4f, Temperament.TERRITORIAL, MoveStyle.WADDLE,
            "Flops purposefully on two small legs. Prefers the second row of anything.", "umbrage_spin", "sulk_slam", "whisper_beam", "brine_bolt");
        add("flounderkin", "Flounderkin", MythType.FROST, Rarity.UNCOMMON, 25, 57, 60, 61, 1.1f, 1.6f, Temperament.CURIOUS, MoveStyle.WADDLE,
            "Gasps dramatically but never actually suffers. Collects snowflakes in its fur.", "flurry_pop", "snowdrift_slam", "shiver_wave", "slush_slap");
        add("wobblebell", "Wobblebell", MythType.VENOM, Rarity.COMMON, 19, 55, 35, 64, 0.5f, 0.9f, Temperament.NEUTRAL, MoveStyle.FLOAT,
            "A bell of jelly trailing ribbons. Sulks when its tricks do not work.", "pounce_and_pout", "glint_nudge", "mist_mutter", "spore_burst", "rubbery_hide");
        add("jellybelle", "Jellybelle", MythType.SHADE, Rarity.COMMON, 22, 52, 32, 70, 0.7f, 1.2f, Temperament.AGGRESSIVE, MoveStyle.FLOAT,
            "A bell of jelly trailing ribbons. Is always three steps behind its own shadow.", "cold_snap", "lights_out", "puddle_lunge", "nightmare_nibble");
        add("drifta", "Drifta", MythType.TIDE, Rarity.COMMON, 19, 44, 32, 70, 0.7f, 1.1f, Temperament.NEUTRAL, MoveStyle.FLOAT,
            "A bell of jelly trailing ribbons. Follows puddles like they are friends.", "drizzle_burst", "ink_blot", "brine_bolt", "dribble_dunk", "kelp_cloak");
        add("medusette", "Medusette", MythType.TIDE, Rarity.UNCOMMON, 21, 60, 37, 79, 0.6f, 1.2f, Temperament.CURIOUS, MoveStyle.FLOAT,
            "Glows when it is happy and when it is not. Follows puddles like they are friends.", "mist_mutter", "whirlpool_waltz", "bubble_barge", "pearl_pop", "tide_nap");
        add("tendrilla", "Tendrilla", MythType.SPARK, Rarity.RARE, 27, 66, 48, 95, 0.5f, 1.2f, Temperament.PEACEFUL, MoveStyle.FLOAT,
            "Glows when it is happy and when it is not. Crackles when it is nervous.", "thunder_hiccup", "static_nip", "toxic_spit", "gas_giggle", "capacitor_nap");
        add("bloopa", "Bloopa", MythType.VENOM, Rarity.COMMON, 21, 56, 34, 63, 0.7f, 1.2f, Temperament.NEUTRAL, MoveStyle.FLOAT,
            "Drifts as if the air were slow water. Is proud of its own smell.", "gooey_grab", "tail_prick", "spore_burst", "drool_dart", "rubbery_hide");
        add("squelchy", "Squelchy", MythType.SPARK, Rarity.UNCOMMON, 19, 59, 36, 69, 0.6f, 0.9f, Temperament.NEUTRAL, MoveStyle.FLOAT,
            "A bell of jelly trailing ribbons. Makes your hair stand on end, fondly.", "pop_rocks", "fizzle_bolt", "slither_shock", "storm_sneeze", "static_cling");
        add("glimmerbell", "Glimmerbell", MythType.VENOM, Rarity.COMMON, 19, 45, 31, 64, 0.7f, 1.2f, Temperament.AGGRESSIVE, MoveStyle.FLOAT,
            "Drifts as if the air were slow water. Leaves a faint green shimmer on the ground.", "nibble_nip", "gas_giggle", "toxic_spit", "flurry_pop");
        add("floatsam", "Floatsam", MythType.FROST, Rarity.UNCOMMON, 23, 54, 34, 71, 0.5f, 1.2f, Temperament.CURIOUS, MoveStyle.FLOAT,
            "A bell of jelly trailing ribbons. Collects snowflakes in its fur.", "frost_breath", "sleet_spit", "slush_slap", "cold_snap");
        add("dangleberry", "Dangleberry", MythType.TIDE, Rarity.RARE, 27, 68, 52, 88, 0.6f, 1.2f, Temperament.PEACEFUL, MoveStyle.FLOAT,
            "Drifts as if the air were slow water. Spits water at arguments.", "whirlpool_waltz", "dribble_dunk", "sting_tendril", "squirt", "tide_nap");
        add("pulsabel", "Pulsabel", MythType.TIDE, Rarity.RARE, 23, 56, 38, 91, 0.7f, 1.3f, Temperament.NEUTRAL, MoveStyle.FLOAT,
            "Drifts as if the air were slow water. Follows puddles like they are friends.", "belly_wave", "bubble_barge", "icicle_poke", "splash", "kelp_cloak");
        add("gelatrix", "Gelatrix", MythType.SPARK, Rarity.EPIC, 26, 79, 44, 91, 0.7f, 1.2f, Temperament.CURIOUS, MoveStyle.FLOAT,
            "A bell of jelly trailing ribbons. Zips off at the first loud noise.", "slither_shock", "creep_nibble", "pop_rocks", "fizzle_bolt");
        add("mooncap", "Mooncap", MythType.VENOM, Rarity.COMMON, 20, 45, 31, 75, 0.7f, 1.3f, Temperament.PEACEFUL, MoveStyle.FLOAT,
            "Glows when it is happy and when it is not. Leaves a faint green shimmer on the ground.", "pustule_pop", "drool_dart", "nibble_nip", "slime_stomp");
        add("boolivia", "Boolivia", MythType.NORMAL, Rarity.UNCOMMON, 18, 58, 31, 75, 0.8f, 1.6f, Temperament.CURIOUS, MoveStyle.FLOAT,
            "Passes through rooms and apologises to nobody. Likes being counted, loudly.", "confetti_pop", "mega_sneeze", "pounce_in_dark", "pillow_bonk", "snack_break");
        add("spookums", "Spookums", MythType.RADIANT, Rarity.COMMON, 17, 46, 26, 73, 0.7f, 1.4f, Temperament.SHY, MoveStyle.FLOAT,
            "Half a sheet and half a secret. Glints whenever someone looks its way.", "snowdrift_slam", "glint_nudge", "sparkle_pop", "hail_hurl", "glow_nap");
        add("phantasmo", "Phantasmo", MythType.RADIANT, Rarity.UNCOMMON, 15, 58, 27, 76, 0.7f, 1.2f, Temperament.TERRITORIAL, MoveStyle.FLOAT,
            "Half a sheet and half a secret. Makes a faint bell sound when it hops.", "prism_pew", "glitter_spin", "gleam_gavotte", "ribbon_lash");
        add("sheetwell", "Sheetwell", MythType.SHADE, Rarity.UNCOMMON, 17, 57, 34, 89, 0.7f, 1.5f, Temperament.NEUTRAL, MoveStyle.FLOAT,
            "Passes through rooms and apologises to nobody. Is always three steps behind its own shadow.", "whisper_beam", "pounce_in_dark", "shiver_wave", "cold_snap");
        add("vaporetto", "Vaporetto", MythType.RADIANT, Rarity.EPIC, 25, 88, 44, 95, 0.7f, 1.1f, Temperament.SHY, MoveStyle.FLOAT,
            "Hovers just out of reach, giggling. Turns evenings into small parades.", "dazzle_dash", "lantern_lob", "ruckus", "tantrum", "glow_nap");
        add("haunty", "Haunty", MythType.SHADE, Rarity.COMMON, 16, 52, 25, 67, 0.7f, 1.0f, Temperament.NEUTRAL, MoveStyle.FLOAT,
            "Hovers just out of reach, giggling. Sulks in the dark and giggles when found.", "boo_stomp", "sparkle_pop", "puddle_lunge", "shadow_sneeze", "wisp_away");
        add("ectoplum", "Ectoplum", MythType.RADIANT, Rarity.COMMON, 16, 53, 27, 70, 0.7f, 1.4f, Temperament.CURIOUS, MoveStyle.FLOAT,
            "Passes through rooms and apologises to nobody. Makes a faint bell sound when it hops.", "twinkle_spit", "glint_nudge", "sunburst", "sparkle_pop", "glow_nap");
        add("gloamwhisp", "Gloamwhisp", MythType.SHADE, Rarity.RARE, 19, 71, 31, 83, 0.5f, 1.4f, Temperament.TERRITORIAL, MoveStyle.FLOAT,
            "Half a sheet and half a secret. Sulks in the dark and giggles when found.", "shadow_sneeze", "lights_out", "gloom_slick", "gloom_grab");
        add("poltergust", "Poltergust", MythType.SHADE, Rarity.COMMON, 13, 47, 24, 71, 0.7f, 1.2f, Temperament.CURIOUS, MoveStyle.FLOAT,
            "Half a sheet and half a secret. Is always three steps behind its own shadow.", "whisper_beam", "pounce_in_dark", "flare_gun", "heat_shimmer", "dream_sip");
        add("wispera", "Wispera", MythType.RADIANT, Rarity.COMMON, 17, 56, 27, 67, 0.7f, 1.1f, Temperament.PEACEFUL, MoveStyle.FLOAT,
            "Passes through rooms and apologises to nobody. Turns evenings into small parades.", "glint_nudge", "puddle_lunge", "gleam_gavotte", "lantern_lob");
        add("hollowen", "Hollowen", MythType.FLAME, Rarity.UNCOMMON, 19, 59, 30, 78, 0.8f, 1.4f, Temperament.SHY, MoveStyle.FLOAT,
            "Half a sheet and half a secret. Hums softly while it glows.", "wax_drip", "backdraft", "heat_shimmer", "singe", "hearth_hug");
        add("spectrina", "Spectrina", MythType.SHADE, Rarity.RARE, 20, 79, 41, 91, 0.7f, 1.6f, Temperament.CURIOUS, MoveStyle.FLOAT,
            "Passes through rooms and apologises to nobody. Sulks in the dark and giggles when found.", "umbrage_spin", "gloom_slick", "sulk_slam", "dusk_spit", "dream_sip");
        add("whisperwick", "Whisperwick", MythType.FROST, Rarity.UNCOMMON, 16, 59, 31, 76, 0.7f, 1.5f, Temperament.CURIOUS, MoveStyle.FLOAT,
            "Half a sheet and half a secret. Collects snowflakes in its fur.", "noggin_bonk", "cold_snap", "ash_fling", "snowball_toss");
        add("bzzzop", "Bzzzop", MythType.SPARK, Rarity.UNCOMMON, 15, 52, 40, 95, 0.9f, 0.6f, Temperament.TERRITORIAL, MoveStyle.FLOAT,
            "Four wings, zero sense of direction. Zips off at the first loud noise.", "shock_waltz", "thunder_hiccup", "pop_rocks", "zip_dash");
        add("thrumble", "Thrumble", MythType.VENOM, Rarity.EPIC, 18, 65, 42, 95, 0.9f, 1.0f, Temperament.CURIOUS, MoveStyle.FLOAT,
            "Hums a tune it forgot the end of. Leaves a faint green shimmer on the ground.", "pustule_pop", "fever_gaze", "wind_whistle", "pounce_and_pout");
        add("humdinger", "Humdinger", MythType.GROVE, Rarity.COMMON, 12, 42, 27, 70, 1.1f, 0.8f, Temperament.CURIOUS, MoveStyle.FLOAT,
            "Four wings, zero sense of direction. Sprouts something new every morning.", "moss_slosh", "shock_waltz", "vine_lash", "root_slam", "fern_mend");
        add("whirrel", "Whirrel", MythType.GROVE, Rarity.EPIC, 20, 73, 54, 95, 1.3f, 0.7f, Temperament.PEACEFUL, MoveStyle.FLOAT,
            "Buzzes in lazy circles around nothing. Tends moss on its own back.", "creeper_trip", "nibble_nip", "petal_storm", "seed_spit");
        add("flutterby", "Flutterby", MythType.RADIANT, Rarity.UNCOMMON, 17, 48, 35, 90, 1.1f, 0.8f, Temperament.AGGRESSIVE, MoveStyle.FLOAT,
            "Buzzes in lazy circles around nothing. Throws sparkles when proud.", "sunburst", "prism_pew", "glint_nudge", "slime_stomp", "shine_shield");
        add("droneo", "Droneo", MythType.SPARK, Rarity.RARE, 20, 54, 43, 95, 1.1f, 1.0f, Temperament.CURIOUS, MoveStyle.FLOAT,
            "Four wings, zero sense of direction. Makes your hair stand on end, fondly.", "shock_waltz", "prism_pew", "zip_dash", "fizzle_bolt");
        add("glimmerbug", "Glimmerbug", MythType.GALE, Rarity.RARE, 18, 54, 36, 95, 0.9f, 0.9f, Temperament.TERRITORIAL, MoveStyle.FLOAT,
            "Buzzes in lazy circles around nothing. Hates standing still in the wind.", "talon_tap", "dust_devil", "pinfeather_pop", "arc_flick", "tuck_and_drift");
        add("skeeterbee", "Skeeterbee", MythType.GALE, Rarity.UNCOMMON, 17, 47, 36, 88, 1.1f, 0.9f, Temperament.CURIOUS, MoveStyle.FLOAT,
            "Hums a tune it forgot the end of. Whistles a tune it made up.", "pinfeather_pop", "whirl_swipe", "cotton_gust", "gust_flap");
        add("thoraxe", "Thoraxe", MythType.GALE, Rarity.RARE, 17, 71, 40, 95, 1.1f, 0.7f, Temperament.CURIOUS, MoveStyle.FLOAT,
            "Buzzes in lazy circles around nothing. Rides every breeze it finds.", "pinfeather_pop", "dive_peck", "tangle_zap", "gust_flap");
        add("zizzle", "Zizzle", MythType.SPARK, Rarity.COMMON, 14, 45, 30, 72, 1.1f, 0.8f, Temperament.AGGRESSIVE, MoveStyle.FLOAT,
            "Buzzes in lazy circles around nothing. Zips off at the first loud noise.", "static_nip", "fizzle_bolt", "pop_rocks", "zap");
        add("bumblor", "Bumblor", MythType.GALE, Rarity.RARE, 18, 65, 43, 95, 1.4f, 0.8f, Temperament.TERRITORIAL, MoveStyle.FLOAT,
            "Buzzes in lazy circles around nothing. Whistles a tune it made up.", "updraft_slam", "flutter_bump", "feather_dart", "sunburst", "tuck_and_drift");
        add("dartle", "Dartle", MythType.SPARK, Rarity.UNCOMMON, 16, 48, 37, 95, 0.9f, 0.6f, Temperament.TERRITORIAL, MoveStyle.FLOAT,
            "Hums a tune it forgot the end of. Zips off at the first loud noise.", "gust_flap", "dive_peck", "arc_flick", "jolt_jab");
        add("vroomfly", "Vroomfly", MythType.GROVE, Rarity.EPIC, 21, 74, 45, 95, 1.1f, 1.1f, Temperament.AGGRESSIVE, MoveStyle.FLOAT,
            "Hums a tune it forgot the end of. Tends moss on its own back.", "sunbeam_sip", "whirl_swipe", "tangle_stomp", "leaf_whap", "bark_up");
        add("skitterbop", "Skitterbop", MythType.SHADE, Rarity.RARE, 20, 69, 52, 77, 0.5f, 1.0f, Temperament.AGGRESSIVE, MoveStyle.SCUTTLE,
            "Eight legs and a plan for each of them. Prefers the second row of anything.", "pounce_in_dark", "gearbox_grind", "chain_flail", "gloom_slick");
        add("arachnell", "Arachnell", MythType.SHADE, Rarity.UNCOMMON, 17, 57, 40, 65, 0.5f, 0.7f, Temperament.NEUTRAL, MoveStyle.SCUTTLE,
            "Ticks along on tiptoe, thinking hard. Dims nearby torches by accident.", "puddle_lunge", "pounce_in_dark", "lights_out", "gloom_slick");
        add("spindlewick", "Spindlewick", MythType.GEAR, Rarity.RARE, 18, 66, 52, 81, 0.5f, 0.9f, Temperament.AGGRESSIVE, MoveStyle.SCUTTLE,
            "Eight legs and a plan for each of them. Never loses a screw, just misplaces it.", "rev_and_ram", "frost_breath", "cold_snap", "cog_catapult", "plating_up");
        add("tarantello", "Tarantello", MythType.GROVE, Rarity.COMMON, 17, 47, 40, 62, 0.5f, 0.8f, Temperament.PEACEFUL, MoveStyle.SCUTTLE,
            "Ticks along on tiptoe, thinking hard. Tends moss on its own back.", "thorn_toss", "creeper_trip", "slime_stomp", "pustule_pop");
        add("skitterling", "Skitterling", MythType.VENOM, Rarity.UNCOMMON, 17, 59, 49, 72, 0.9f, 1.0f, Temperament.AGGRESSIVE, MoveStyle.SCUTTLE,
            "Watches from corners, mostly out of shyness. Not as dangerous as it pretends.", "glide_tackle", "tail_prick", "snowdrift_slam", "mist_mutter");
        add("webster", "Webster", MythType.FROST, Rarity.UNCOMMON, 18, 65, 40, 79, 0.9f, 1.0f, Temperament.SHY, MoveStyle.SCUTTLE,
            "Eight legs and a plan for each of them. Collects snowflakes in its fur.", "glide_tackle", "sunbeam_sip", "frost_breath", "snowdrift_slam", "hibernate_hum");
        add("eightsy", "Eightsy", MythType.GROVE, Rarity.COMMON, 13, 47, 42, 56, 0.5f, 1.0f, Temperament.NEUTRAL, MoveStyle.SCUTTLE,
            "Eight legs and a plan for each of them. Smells of rain on leaves.", "branch_swat", "root_slam", "sunbeam_sip", "spore_sprinkle");
        add("cobwebb", "Cobwebb", MythType.GEAR, Rarity.EPIC, 22, 91, 59, 95, 0.5f, 1.0f, Temperament.AGGRESSIVE, MoveStyle.SCUTTLE,
            "Eight legs and a plan for each of them. Ticks softly while it thinks.", "piston_punch", "chain_flail", "pressure_release", "cog_catapult", "overwind");
        add("silkaroo", "Silkaroo", MythType.GEAR, Rarity.UNCOMMON, 16, 58, 40, 62, 0.5f, 0.9f, Temperament.NEUTRAL, MoveStyle.SCUTTLE,
            "Ticks along on tiptoe, thinking hard. Never loses a screw, just misplaces it.", "pustule_pop", "rivet_rattle", "pounce_and_pout", "piston_punch");
        add("lurkin", "Lurkin", MythType.GEAR, Rarity.UNCOMMON, 17, 55, 39, 73, 0.5f, 0.7f, Temperament.AGGRESSIVE, MoveStyle.SCUTTLE,
            "Eight legs and a plan for each of them. Oils itself with berry juice.", "bolt_bark", "piston_punch", "pressure_release", "spring_snap");
        add("dangler", "Dangler", MythType.GROVE, Rarity.UNCOMMON, 17, 55, 40, 66, 0.5f, 0.7f, Temperament.SHY, MoveStyle.SCUTTLE,
            "Watches from corners, mostly out of shyness. Sprouts something new every morning.", "leaf_whap", "spore_sprinkle", "pollen_puff", "moss_slosh", "photosynth_nap");
        add("spinnaker", "Spinnaker", MythType.GROVE, Rarity.UNCOMMON, 16, 64, 50, 73, 0.5f, 0.7f, Temperament.SHY, MoveStyle.SCUTTLE,
            "Watches from corners, mostly out of shyness. Tends moss on its own back.", "vine_lash", "moss_slosh", "seed_spit", "tangle_stomp");
        add("crawlspace", "Crawlspace", MythType.SHADE, Rarity.RARE, 22, 70, 52, 79, 0.5f, 1.1f, Temperament.AGGRESSIVE, MoveStyle.SCUTTLE,
            "Ticks along on tiptoe, thinking hard. Is always three steps behind its own shadow.", "dusk_spit", "boo_stomp", "whisper_beam", "puddle_lunge");
        add("pinchot", "Pinchot", MythType.STONE, Rarity.RARE, 27, 82, 76, 34, 1.5f, 1.1f, Temperament.SHY, MoveStyle.SCUTTLE,
            "Sidesteps through trouble claws first. Counts its own pebbles twice.", "pebble_punch", "drizzle_burst", "tremor_tap", "crumble_cannon");
        add("sidestep", "Sidestep", MythType.GEAR, Rarity.EPIC, 28, 84, 95, 35, 1.5f, 0.9f, Temperament.AGGRESSIVE, MoveStyle.SCUTTLE,
            "Sidesteps through trouble claws first. Rattles with joy and with worry.", "cog_catapult", "sprocket_snap", "rivet_rattle", "pressure_release");
        add("snipsnap", "Snipsnap", MythType.GEAR, Rarity.COMMON, 17, 53, 60, 22, 1.5f, 0.9f, Temperament.TERRITORIAL, MoveStyle.SCUTTLE,
            "A tiny fortress with opinions. Ticks softly while it thinks.", "pebble_punch", "sprocket_snap", "rivet_rattle", "gearbox_grind");
        add("crabapple", "Crabapple", MythType.TIDE, Rarity.UNCOMMON, 20, 71, 70, 27, 1.5f, 0.9f, Temperament.AGGRESSIVE, MoveStyle.SCUTTLE,
            "Sidesteps through trouble claws first. Follows puddles like they are friends.", "ink_blot", "whirlpool_waltz", "kindle_rush", "wet_noodle");
        add("clackers", "Clackers", MythType.GEAR, Rarity.COMMON, 17, 53, 63, 24, 1.5f, 0.9f, Temperament.CURIOUS, MoveStyle.SCUTTLE,
            "Sidesteps through trouble claws first. Oils itself with berry juice.", "piston_punch", "gearbox_grind", "cog_catapult", "hot_potato");
        add("scuttlebutt", "Scuttlebutt", MythType.TIDE, Rarity.UNCOMMON, 24, 69, 74, 29, 1.5f, 0.9f, Temperament.AGGRESSIVE, MoveStyle.SCUTTLE,
            "A tiny fortress with opinions. Burbles when it is thinking.", "whirlpool_waltz", "fin_flick", "belly_wave", "squirt", "kelp_cloak");
        add("pincerelli", "Pincerelli", MythType.FLAME, Rarity.COMMON, 20, 59, 57, 21, 1.4f, 0.9f, Temperament.TERRITORIAL, MoveStyle.SCUTTLE,
            "Waves both pincers at everything. Leaves tiny scorch marks on its favourite things.", "bonfire_stomp", "wick_flare", "wax_drip", "hot_potato");
        add("shellby", "Shellby", MythType.FLAME, Rarity.COMMON, 19, 56, 62, 22, 1.5f, 0.9f, Temperament.TERRITORIAL, MoveStyle.SCUTTLE,
            "A tiny fortress with opinions. Leaves tiny scorch marks on its favourite things.", "ember_spit", "kindle_rush", "heat_shimmer", "hot_potato");
        add("brackish", "Brackish", MythType.STONE, Rarity.UNCOMMON, 21, 59, 73, 25, 1.5f, 0.9f, Temperament.TERRITORIAL, MoveStyle.SCUTTLE,
            "Waves both pincers at everything. Sinks in mud and does not mind.", "rubble_rumble", "rockslide_rush", "grindstone_spin", "geode_lob", "stoneface");
        add("snappit", "Snappit", MythType.GEAR, Rarity.COMMON, 19, 56, 59, 22, 1.5f, 0.9f, Temperament.NEUTRAL, MoveStyle.SCUTTLE,
            "A tiny fortress with opinions. Never loses a screw, just misplaces it.", "sprocket_snap", "bolt_bark", "flare_gun", "gearbox_grind", "plating_up");
    }
    private static void roster2() {
        add("nippa", "Nippa", MythType.TIDE, Rarity.UNCOMMON, 19, 70, 71, 27, 1.5f, 1.0f, Temperament.NEUTRAL, MoveStyle.SCUTTLE,
            "Sidesteps through trouble claws first. Always slightly damp, always cheerful.", "dribble_dunk", "pearl_pop", "whirlpool_waltz", "fin_flick");
        add("barnaclus", "Barnaclus", MythType.FLAME, Rarity.UNCOMMON, 23, 65, 76, 29, 1.4f, 0.9f, Temperament.AGGRESSIVE, MoveStyle.SCUTTLE,
            "A tiny fortress with opinions. Sneezes sparks when it gets excited.", "heat_shimmer", "ash_fling", "singe", "flare_gun");
        add("clamberly", "Clamberly", MythType.FLAME, Rarity.RARE, 25, 85, 82, 34, 1.5f, 1.0f, Temperament.NEUTRAL, MoveStyle.SCUTTLE,
            "Waves both pincers at everything. Sneezes sparks when it gets excited.", "ember_spit", "flare_gun", "kindle_rush", "bonfire_stomp");
        add("slugsworth", "Slugsworth", MythType.TIDE, Rarity.RARE, 31, 52, 95, 23, 0.8f, 0.9f, Temperament.PEACEFUL, MoveStyle.WADDLE,
            "Slow, shiny and in no hurry whatsoever. Burbles when it is thinking.", "pearl_pop", "belly_wave", "fever_gaze", "dribble_dunk", "tide_nap");
        add("shelldon", "Shelldon", MythType.TIDE, Rarity.COMMON, 21, 42, 71, 18, 0.9f, 1.0f, Temperament.CURIOUS, MoveStyle.WADDLE,
            "Carries its house and all of its worries. Spits water at arguments.", "belly_wave", "whirlpool_waltz", "splash", "wet_noodle", "tide_nap");
        add("gastropodge", "Gastropodge", MythType.VENOM, Rarity.UNCOMMON, 31, 54, 95, 21, 0.8f, 1.0f, Temperament.NEUTRAL, MoveStyle.WADDLE,
            "Slow, shiny and in no hurry whatsoever. Not as dangerous as it pretends.", "spore_sprinkle", "slime_stomp", "tail_prick", "toxic_spit");
        add("snailbert", "Snailbert", MythType.GROVE, Rarity.UNCOMMON, 25, 52, 90, 19, 0.9f, 1.0f, Temperament.NEUTRAL, MoveStyle.WADDLE,
            "Leaves a gentle sparkle behind. Sprouts something new every morning.", "vine_lash", "spore_sprinkle", "thorn_toss", "seed_spit", "bark_up");
        add("spiralina", "Spiralina", MythType.STONE, Rarity.UNCOMMON, 26, 53, 95, 20, 0.8f, 1.0f, Temperament.PEACEFUL, MoveStyle.WADDLE,
            "Leaves a gentle sparkle behind. Sinks in mud and does not mind.", "tremor_tap", "dust_cough", "rockslide_rush", "bramble_hug");
        add("trailblaze", "Trailblaze", MythType.TIDE, Rarity.COMMON, 22, 38, 74, 17, 0.8f, 0.9f, Temperament.PEACEFUL, MoveStyle.WADDLE,
            "Carries its house and all of its worries. Burbles when it is thinking.", "splash", "sting_tendril", "tangle_stomp", "petal_storm", "bubble_mend");
        add("glisten", "Glisten", MythType.TIDE, Rarity.COMMON, 25, 43, 84, 20, 0.8f, 1.0f, Temperament.TERRITORIAL, MoveStyle.WADDLE,
            "Leaves a gentle sparkle behind. Burbles when it is thinking.", "whirlpool_waltz", "wet_noodle", "pearl_pop", "drizzle_burst", "kelp_cloak");
        add("slimeon", "Slimeon", MythType.GROVE, Rarity.COMMON, 20, 41, 83, 18, 0.8f, 1.0f, Temperament.SHY, MoveStyle.WADDLE,
            "Carries its house and all of its worries. Smells of rain on leaves.", "quarry_quake", "grindstone_spin", "sprout_ram", "seed_spit");
        add("whorlwind", "Whorlwind", MythType.GROVE, Rarity.COMMON, 24, 42, 89, 19, 0.8f, 0.9f, Temperament.NEUTRAL, MoveStyle.WADDLE,
            "Carries its house and all of its worries. Sprouts something new every morning.", "geode_lob", "tremor_tap", "branch_swat", "seed_spit", "bark_up");
        add("escargo", "Escargo", MythType.TIDE, Rarity.RARE, 30, 66, 95, 27, 0.8f, 1.0f, Temperament.PEACEFUL, MoveStyle.WADDLE,
            "Leaves a gentle sparkle behind. Spits water at arguments.", "brine_bolt", "wet_noodle", "whirlpool_waltz", "dribble_dunk");
        add("dawdlin", "Dawdlin", MythType.VENOM, Rarity.UNCOMMON, 29, 52, 95, 25, 0.8f, 1.0f, Temperament.SHY, MoveStyle.WADDLE,
            "Slow, shiny and in no hurry whatsoever. Leaves a faint green shimmer on the ground.", "glitter_spin", "barb_barrage", "lantern_lob", "nibble_nip");
        add("coilsworth", "Coilsworth", MythType.GROVE, Rarity.UNCOMMON, 28, 48, 95, 19, 0.9f, 0.9f, Temperament.CURIOUS, MoveStyle.WADDLE,
            "Carries its house and all of its worries. Naps through spring and wakes for autumn.", "thorn_toss", "moss_slosh", "branch_swat", "spore_sprinkle", "photosynth_nap");
        add("drawl", "Drawl", MythType.RADIANT, Rarity.COMMON, 23, 36, 80, 17, 0.8f, 0.9f, Temperament.PEACEFUL, MoveStyle.WADDLE,
            "Carries its house and all of its worries. Makes a faint bell sound when it hops.", "glint_nudge", "glitter_spin", "prism_pew", "thorn_toss");
        add("sporadic", "Sporadic", MythType.NORMAL, Rarity.COMMON, 20, 44, 56, 44, 0.6f, 1.3f, Temperament.PEACEFUL, MoveStyle.WADDLE,
            "Releases a puff when startled, then looks sorry. Naps in sunbeams and calls it training.", "spit_wad", "lullaby_puff", "tantrum", "tackle");
        add("funguy", "Funguy", MythType.GROVE, Rarity.COMMON, 20, 44, 55, 47, 0.6f, 0.9f, Temperament.NEUTRAL, MoveStyle.WADDLE,
            "A cap on legs that gets lost in damp places. Tends moss on its own back.", "branch_swat", "spore_sprinkle", "bramble_hug", "moss_slosh");
        add("mycelia", "Mycelia", MythType.VENOM, Rarity.COMMON, 18, 42, 54, 49, 0.7f, 1.4f, Temperament.NEUTRAL, MoveStyle.WADDLE,
            "Keeps tidy gills and untidy secrets. Sulks when its tricks do not work.", "drool_dart", "tail_prick", "nibble_nip", "slime_stomp");
        add("shroomba", "Shroomba", MythType.RADIANT, Rarity.UNCOMMON, 26, 51, 70, 54, 0.6f, 0.9f, Temperament.SHY, MoveStyle.WADDLE,
            "Releases a puff when startled, then looks sorry. Glints whenever someone looks its way.", "twinkle_spit", "halo_bonk", "gleam_gavotte", "pounce_in_dark");
        add("puffstool", "Puffstool", MythType.GROVE, Rarity.COMMON, 21, 41, 51, 47, 0.5f, 0.9f, Temperament.PEACEFUL, MoveStyle.WADDLE,
            "A cap on legs that gets lost in damp places. Sprouts something new every morning.", "creeper_trip", "pounce_and_pout", "spore_sprinkle", "seed_spit");
        add("gillian", "Gillian", MythType.VENOM, Rarity.EPIC, 33, 62, 83, 63, 0.7f, 1.2f, Temperament.PEACEFUL, MoveStyle.WADDLE,
            "A cap on legs that gets lost in damp places. Not as dangerous as it pretends.", "root_slam", "nibble_nip", "pustule_pop", "fever_gaze");
        add("morelle", "Morelle", MythType.VENOM, Rarity.RARE, 30, 62, 80, 66, 0.6f, 1.1f, Temperament.CURIOUS, MoveStyle.WADDLE,
            "A cap on legs that gets lost in damp places. Is proud of its own smell.", "barb_barrage", "nightmare_nibble", "gas_giggle", "tail_prick");
        add("truffler", "Truffler", MythType.SHADE, Rarity.COMMON, 23, 50, 59, 46, 0.6f, 1.2f, Temperament.SHY, MoveStyle.WADDLE,
            "A cap on legs that gets lost in damp places. Is always three steps behind its own shadow.", "gloom_slick", "umbrage_spin", "gloom_grab", "sprout_ram");
        add("parasolo", "Parasolo", MythType.SHADE, Rarity.EPIC, 34, 70, 88, 73, 0.6f, 1.4f, Temperament.SHY, MoveStyle.WADDLE,
            "Releases a puff when startled, then looks sorry. Is always three steps behind its own shadow.", "whisper_beam", "lights_out", "gloom_grab", "fever_gaze");
        add("chantrelle", "Chantrelle", MythType.GROVE, Rarity.RARE, 28, 55, 73, 51, 0.7f, 1.0f, Temperament.CURIOUS, MoveStyle.WADDLE,
            "Releases a puff when startled, then looks sorry. Naps through spring and wakes for autumn.", "bramble_hug", "lights_out", "seed_spit", "tangle_stomp");
        add("damply", "Damply", MythType.GROVE, Rarity.COMMON, 22, 51, 57, 44, 0.5f, 1.2f, Temperament.TERRITORIAL, MoveStyle.WADDLE,
            "Releases a puff when startled, then looks sorry. Sprouts something new every morning.", "creeper_trip", "branch_swat", "moss_slosh", "spore_sprinkle", "bark_up");
        add("fairyring", "Fairyring", MythType.RADIANT, Rarity.UNCOMMON, 21, 50, 60, 46, 0.7f, 1.1f, Temperament.PEACEFUL, MoveStyle.WADDLE,
            "Keeps tidy gills and untidy secrets. Throws sparkles when proud.", "sunburst", "tantrum", "sparkle_pop", "halo_bonk");
        add("inkwell", "Inkwell", MythType.RADIANT, Rarity.UNCOMMON, 21, 52, 58, 51, 0.6f, 0.9f, Temperament.TERRITORIAL, MoveStyle.WADDLE,
            "Keeps tidy gills and untidy secrets. Glints whenever someone looks its way.", "ribbon_lash", "dazzle_dash", "sunburst", "lantern_lob", "shine_shield");
        add("rootsy", "Rootsy", MythType.GALE, Rarity.EPIC, 43, 68, 95, 42, 1.1f, 1.5f, Temperament.AGGRESSIVE, MoveStyle.WALK,
            "Roots tapping softly on the ground. Hates standing still in the wind.", "cotton_gust", "flutter_bump", "updraft_slam", "wind_whistle");
        add("timbrel", "Timbrel", MythType.STONE, Rarity.COMMON, 24, 46, 56, 28, 1.2f, 1.8f, Temperament.NEUTRAL, MoveStyle.WALK,
            "A stump that decided to go for a walk. Counts its own pebbles twice.", "pincer_pinch", "twister_toss", "grindstone_spin", "dust_cough", "shell_up");
        add("knotty", "Knotty", MythType.GROVE, Rarity.COMMON, 31, 50, 65, 29, 1.2f, 1.2f, Temperament.NEUTRAL, MoveStyle.WALK,
            "A stump that decided to go for a walk. Smells of rain on leaves.", "bramble_hug", "root_slam", "sunbeam_sip", "spore_sprinkle");
        add("burlwick", "Burlwick", MythType.STONE, Rarity.RARE, 34, 65, 95, 38, 1.2f, 1.8f, Temperament.NEUTRAL, MoveStyle.WALK,
            "A stump that decided to go for a walk. Hums low when it is content.", "crumble_cannon", "rubble_rumble", "pebble_punch", "quarry_quake", "stoneface");
        add("barkley", "Barkley", MythType.STONE, Rarity.EPIC, 44, 83, 93, 43, 1.1f, 1.6f, Temperament.AGGRESSIVE, MoveStyle.WALK,
            "Speaks only in creaks, quite sincerely. Grows moss in a very particular place.", "pebble_punch", "gloom_grab", "dust_cough", "lights_out");
        add("heartwood", "Heartwood", MythType.SHADE, Rarity.RARE, 33, 62, 94, 34, 1.1f, 1.6f, Temperament.NEUTRAL, MoveStyle.WALK,
            "Speaks only in creaks, quite sincerely. Is always three steps behind its own shadow.", "pounce_in_dark", "dive_peck", "nightmare_nibble", "lights_out", "wisp_away");
        add("gnarlsworth", "Gnarlsworth", MythType.FLAME, Rarity.COMMON, 29, 45, 67, 29, 1.1f, 1.7f, Temperament.TERRITORIAL, MoveStyle.WALK,
            "Roots tapping softly on the ground. Hums softly while it glows.", "ember_spit", "hot_potato", "heat_shimmer", "singe", "stoke");
        add("twiggins", "Twiggins", MythType.STONE, Rarity.COMMON, 24, 42, 68, 26, 1.1f, 1.2f, Temperament.SHY, MoveStyle.WALK,
            "Roots tapping softly on the ground. Grows moss in a very particular place.", "quarry_quake", "rockslide_rush", "gravel_gob", "crumble_cannon");
        add("boughbert", "Boughbert", MythType.GALE, Rarity.RARE, 33, 69, 76, 33, 1.1f, 1.5f, Temperament.NEUTRAL, MoveStyle.WALK,
            "Speaks only in creaks, quite sincerely. Rides every breeze it finds.", "whirl_swipe", "dive_peck", "gust_flap", "pinfeather_pop", "tuck_and_drift");
        add("stumbleroot", "Stumbleroot", MythType.FLAME, Rarity.UNCOMMON, 30, 51, 73, 26, 1.1f, 1.6f, Temperament.PEACEFUL, MoveStyle.WALK,
            "A stump that decided to go for a walk. Warms cold hands without being asked.", "flare_gun", "ember_spit", "singe", "wick_flare");
        add("acornelius", "Acornelius", MythType.GALE, Rarity.COMMON, 21, 47, 58, 26, 1.1f, 1.6f, Temperament.NEUTRAL, MoveStyle.WALK,
            "Roots tapping softly on the ground. Leaves a swirl of leaves behind.", "gust_flap", "wind_whistle", "talon_tap", "dive_peck", "tuck_and_drift");
        add("canopus", "Canopus", MythType.GALE, Rarity.UNCOMMON, 35, 63, 72, 34, 1.1f, 1.6f, Temperament.PEACEFUL, MoveStyle.WALK,
            "Speaks only in creaks, quite sincerely. Leaves a swirl of leaves behind.", "tremor_tap", "flutter_bump", "wind_whistle", "pincer_pinch", "cloud_cuddle");
        add("arbor", "Arbor", MythType.GROVE, Rarity.COMMON, 25, 44, 57, 27, 1.1f, 1.6f, Temperament.PEACEFUL, MoveStyle.WALK,
            "Speaks only in creaks, quite sincerely. Naps through spring and wakes for autumn.", "sprout_ram", "tangle_stomp", "gust_flap", "moss_slosh", "photosynth_nap");
        add("rubblesworth", "Rubblesworth", MythType.FLAME, Rarity.UNCOMMON, 28, 65, 90, 20, 0.9f, 1.3f, Temperament.TERRITORIAL, MoveStyle.WALK,
            "A heap of rubble with manners. Warms cold hands without being asked.", "singe", "hot_potato", "ash_fling", "heat_shimmer");
        add("gravelo", "Gravelo", MythType.FROST, Rarity.COMMON, 27, 52, 72, 15, 1.2f, 1.5f, Temperament.PEACEFUL, MoveStyle.WALK,
            "Rumbles when pleased, rumbles louder when not. Collects snowflakes in its fur.", "cold_snap", "glide_tackle", "snowball_toss", "ember_spit");
        add("boulderdash", "Boulderdash", MythType.GEAR, Rarity.UNCOMMON, 24, 65, 78, 16, 1.1f, 1.2f, Temperament.NEUTRAL, MoveStyle.WALK,
            "A heap of rubble with manners. Never loses a screw, just misplaces it.", "lights_out", "bolt_bark", "pressure_release", "piston_punch", "plating_up");
        add("crumbleton", "Crumbleton", MythType.FROST, Rarity.RARE, 30, 82, 95, 20, 1.2f, 1.4f, Temperament.NEUTRAL, MoveStyle.WALK,
            "A heap of rubble with manners. Breathes tiny clouds when it laughs.", "smoulder_nuzzle", "sleet_spit", "chill_nudge", "snowdrift_slam", "frost_coat");
        add("cairnelius", "Cairnelius", MythType.SHADE, Rarity.RARE, 31, 71, 85, 19, 1.1f, 1.4f, Temperament.PEACEFUL, MoveStyle.WALK,
            "Stacked, stubborn and slow to move. Is always three steps behind its own shadow.", "pounce_in_dark", "lights_out", "shadow_sneeze", "cold_snap");
        add("slabby", "Slabby", MythType.GEAR, Rarity.COMMON, 21, 59, 70, 15, 1.1f, 1.4f, Temperament.AGGRESSIVE, MoveStyle.WALK,
            "Rumbles when pleased, rumbles louder when not. Rattles with joy and with worry.", "spring_snap", "flurry_pop", "cold_snap", "cog_catapult", "clank_guard");
        add("menhir", "Menhir", MythType.STONE, Rarity.UNCOMMON, 31, 65, 85, 18, 1.0f, 0.9f, Temperament.TERRITORIAL, MoveStyle.WALK,
            "Rumbles when pleased, rumbles louder when not. Hums low when it is content.", "dust_cough", "lights_out", "quarry_quake", "rockslide_rush", "stoneface");
        add("dolmen", "Dolmen", MythType.SHADE, Rarity.RARE, 31, 75, 93, 20, 1.2f, 1.4f, Temperament.PEACEFUL, MoveStyle.WALK,
            "Stacked, stubborn and slow to move. Sulks in the dark and giggles when found.", "ash_fling", "umbrage_spin", "nightmare_nibble", "gloom_grab");
        add("shalebert", "Shalebert", MythType.FLAME, Rarity.RARE, 31, 82, 95, 21, 1.1f, 1.4f, Temperament.NEUTRAL, MoveStyle.WALK,
            "A heap of rubble with manners. Hums softly while it glows.", "chill_nudge", "smoulder_nuzzle", "flare_gun", "shiver_wave", "stoke");
        add("heapsy", "Heapsy", MythType.STONE, Rarity.RARE, 29, 78, 79, 19, 0.9f, 1.2f, Temperament.TERRITORIAL, MoveStyle.WALK,
            "Stacked, stubborn and slow to move. Grows moss in a very particular place.", "geode_lob", "storm_sneeze", "pebble_punch", "pop_rocks", "shell_up");
        add("granitta", "Granitta", MythType.GEAR, Rarity.RARE, 31, 74, 95, 19, 1.1f, 1.4f, Temperament.AGGRESSIVE, MoveStyle.WALK,
            "Stacked, stubborn and slow to move. Rattles with joy and with worry.", "sprocket_snap", "steam_squeak", "pressure_release", "noggin_bonk", "clank_guard");
        add("bricolage", "Bricolage", MythType.FLAME, Rarity.RARE, 35, 77, 91, 22, 1.1f, 1.4f, Temperament.TERRITORIAL, MoveStyle.WALK,
            "Rumbles when pleased, rumbles louder when not. Leaves tiny scorch marks on its favourite things.", "hot_potato", "ash_fling", "wick_flare", "piston_punch");
        add("obeliskin", "Obeliskin", MythType.FLAME, Rarity.EPIC, 44, 90, 95, 23, 1.1f, 1.3f, Temperament.TERRITORIAL, MoveStyle.WALK,
            "Stacked, stubborn and slow to move. Leaves tiny scorch marks on its favourite things.", "kindle_rush", "wick_flare", "backdraft", "flare_gun");
        add("cobblestonecal", "CobblestoneCal", MythType.STONE, Rarity.COMMON, 27, 66, 67, 16, 1.0f, 1.3f, Temperament.NEUTRAL, MoveStyle.WALK,
            "Stacked, stubborn and slow to move. Sinks in mud and does not mind.", "geode_lob", "grit_grind", "ball_lightning", "quarry_quake", "stoneface");
        add("nimbi", "Nimbi", MythType.RADIANT, Rarity.UNCOMMON, 21, 64, 41, 77, 0.9f, 0.8f, Temperament.CURIOUS, MoveStyle.FLOAT,
            "Puffs up large, deflates cheerfully. Glints whenever someone looks its way.", "twister_toss", "halo_bonk", "sunburst", "sparkle_pop");
        add("cumulo", "Cumulo", MythType.SPARK, Rarity.RARE, 22, 65, 40, 92, 0.7f, 1.0f, Temperament.PEACEFUL, MoveStyle.FLOAT,
            "Drizzles when it feels left out. Makes your hair stand on end, fondly.", "jolt_jab", "shock_waltz", "thunder_hiccup", "storm_sneeze");
        add("drizzlet", "Drizzlet", MythType.TIDE, Rarity.COMMON, 17, 53, 34, 65, 0.7f, 0.9f, Temperament.PEACEFUL, MoveStyle.FLOAT,
            "A small cloud with a smaller storm inside. Follows puddles like they are friends.", "wet_noodle", "whirlpool_waltz", "belly_wave", "pearl_pop", "bubble_mend");
        add("mizzle", "Mizzle", MythType.GALE, Rarity.RARE, 23, 71, 48, 95, 0.9f, 1.1f, Temperament.NEUTRAL, MoveStyle.FLOAT,
            "A small cloud with a smaller storm inside. Hates standing still in the wind.", "shock_waltz", "whirl_swipe", "updraft_slam", "cotton_gust");
        add("fogbert", "Fogbert", MythType.SPARK, Rarity.COMMON, 18, 45, 33, 70, 0.9f, 1.1f, Temperament.NEUTRAL, MoveStyle.FLOAT,
            "A small cloud with a smaller storm inside. Can never stay quiet for long.", "zip_dash", "storm_sneeze", "zap", "pop_rocks");
        add("gustavo", "Gustavo", MythType.SPARK, Rarity.COMMON, 16, 47, 30, 65, 1.0f, 0.7f, Temperament.PEACEFUL, MoveStyle.FLOAT,
            "Puffs up large, deflates cheerfully. Zips off at the first loud noise.", "tangle_zap", "storm_sneeze", "ball_lightning", "arc_flick");
        add("vaporelle", "Vaporelle", MythType.TIDE, Rarity.UNCOMMON, 23, 63, 34, 84, 0.7f, 0.8f, Temperament.PEACEFUL, MoveStyle.FLOAT,
            "Drizzles when it feels left out. Burbles when it is thinking.", "pearl_pop", "belly_wave", "dribble_dunk", "drizzle_burst");
        add("sprinkles", "Sprinkles", MythType.GALE, Rarity.COMMON, 19, 46, 35, 69, 0.7f, 0.9f, Temperament.CURIOUS, MoveStyle.FLOAT,
            "A small cloud with a smaller storm inside. Whistles a tune it made up.", "gleam_gavotte", "whirl_swipe", "wind_whistle", "gust_flap");
        add("squallette", "Squallette", MythType.TIDE, Rarity.UNCOMMON, 17, 48, 37, 80, 1.1f, 1.1f, Temperament.CURIOUS, MoveStyle.FLOAT,
            "Puffs up large, deflates cheerfully. Burbles when it is thinking.", "storm_sneeze", "wet_noodle", "arc_flick", "splash");
        add("mistral", "Mistral", MythType.SPARK, Rarity.RARE, 21, 62, 37, 85, 0.6f, 1.1f, Temperament.PEACEFUL, MoveStyle.FLOAT,
            "A small cloud with a smaller storm inside. Makes your hair stand on end, fondly.", "storm_sneeze", "thunder_hiccup", "tangle_zap", "ball_lightning");
        add("billowby", "Billowby", MythType.TIDE, Rarity.COMMON, 15, 42, 28, 67, 0.9f, 1.0f, Temperament.PEACEFUL, MoveStyle.FLOAT,
            "Puffs up large, deflates cheerfully. Spits water at arguments.", "wet_noodle", "squirt", "belly_wave", "drizzle_burst");
        add("overcast", "Overcast", MythType.GALE, Rarity.EPIC, 26, 80, 53, 95, 0.6f, 1.0f, Temperament.SHY, MoveStyle.FLOAT,
            "Drizzles when it feels left out. Whistles a tune it made up.", "cold_snap", "whirl_swipe", "pinfeather_pop", "frost_breath", "cloud_cuddle");
        add("cirrusly", "Cirrusly", MythType.GALE, Rarity.COMMON, 15, 44, 29, 70, 1.0f, 1.1f, Temperament.CURIOUS, MoveStyle.FLOAT,
            "Drizzles when it feels left out. Hates standing still in the wind.", "cotton_gust", "dive_peck", "breeze_burst", "twister_toss");
        add("glowbert", "Glowbert", MythType.FLAME, Rarity.UNCOMMON, 18, 48, 48, 73, 0.5f, 1.2f, Temperament.NEUTRAL, MoveStyle.HOP,
            "Clinks happily with every step. Hums softly while it glows.", "singe", "ash_fling", "heat_shimmer", "ball_lightning");
        add("lampwick", "Lampwick", MythType.GEAR, Rarity.EPIC, 25, 76, 63, 95, 0.5f, 1.2f, Temperament.NEUTRAL, MoveStyle.HOP,
            "A lantern that learned to hop. Ticks softly while it thinks.", "steam_squeak", "cog_catapult", "gearbox_grind", "chain_flail");
        add("candela", "Candela", MythType.RADIANT, Rarity.RARE, 20, 56, 50, 89, 0.4f, 1.4f, Temperament.NEUTRAL, MoveStyle.HOP,
            "A lantern that learned to hop. Turns evenings into small parades.", "glint_nudge", "glitter_spin", "prism_pew", "dazzle_dash");
        add("torchlet", "Torchlet", MythType.RADIANT, Rarity.RARE, 24, 69, 58, 87, 0.5f, 1.5f, Temperament.SHY, MoveStyle.HOP,
            "Clinks happily with every step. Glints whenever someone looks its way.", "dazzle_dash", "gleam_gavotte", "ribbon_lash", "lantern_lob");
        add("sconce", "Sconce", MythType.SPARK, Rarity.COMMON, 18, 45, 42, 69, 0.4f, 1.4f, Temperament.CURIOUS, MoveStyle.HOP,
            "Clinks happily with every step. Zips off at the first loud noise.", "shock_waltz", "fizzle_bolt", "zap", "static_nip");
        add("gleamster", "Gleamster", MythType.FLAME, Rarity.RARE, 22, 61, 61, 85, 0.4f, 1.5f, Temperament.NEUTRAL, MoveStyle.HOP,
            "A lantern that learned to hop. Hums softly while it glows.", "wax_drip", "smoulder_nuzzle", "boo_stomp", "heat_shimmer");
        add("luminaire", "Luminaire", MythType.FLAME, Rarity.COMMON, 16, 47, 39, 70, 0.5f, 1.4f, Temperament.CURIOUS, MoveStyle.HOP,
            "Shines brightest when nobody is looking. Hums softly while it glows.", "smoulder_nuzzle", "fireball_burp", "zap", "heat_shimmer");
        add("beaconette", "Beaconette", MythType.FLAME, Rarity.UNCOMMON, 19, 50, 51, 70, 0.4f, 1.6f, Temperament.CURIOUS, MoveStyle.HOP,
            "A lantern that learned to hop. Sneezes sparks when it gets excited.", "kindle_rush", "fireball_burp", "fizzle_bolt", "backdraft");
        add("lanternelle", "Lanternelle", MythType.SPARK, Rarity.EPIC, 25, 71, 59, 89, 0.8f, 1.6f, Temperament.AGGRESSIVE, MoveStyle.HOP,
            "Shines brightest when nobody is looking. Makes your hair stand on end, fondly.", "zip_dash", "glitter_spin", "sunburst", "fizzle_bolt", "static_cling");
        add("illumo", "Illumo", MythType.FLAME, Rarity.RARE, 23, 67, 61, 77, 0.5f, 1.4f, Temperament.TERRITORIAL, MoveStyle.HOP,
            "Clinks happily with every step. Sneezes sparks when it gets excited.", "umbrage_spin", "bonfire_stomp", "fireball_burp", "kindle_rush");
        add("brightside", "Brightside", MythType.SHADE, Rarity.RARE, 19, 58, 60, 91, 0.8f, 1.5f, Temperament.AGGRESSIVE, MoveStyle.HOP,
            "Clinks happily with every step. Sulks in the dark and giggles when found.", "nightmare_nibble", "pounce_in_dark", "heat_shimmer", "bonfire_stomp");
        add("dimmer", "Dimmer", MythType.SPARK, Rarity.COMMON, 14, 47, 37, 60, 0.6f, 1.3f, Temperament.CURIOUS, MoveStyle.HOP,
            "Shines brightest when nobody is looking. Crackles when it is nervous.", "clatter_clap", "ball_lightning", "bolt_bark", "zip_dash");
        add("kerosina", "Kerosina", MythType.RADIANT, Rarity.EPIC, 24, 74, 69, 94, 0.4f, 1.6f, Temperament.SHY, MoveStyle.HOP,
            "Clinks happily with every step. Makes a faint bell sound when it hops.", "storm_sneeze", "fizzle_bolt", "lantern_lob", "ribbon_lash");
        add("tomely", "Tomely", MythType.NORMAL, Rarity.COMMON, 13, 49, 33, 58, 1.0f, 1.2f, Temperament.SHY, MoveStyle.FLOAT,
            "Full of blank pages and strong feelings. Smells faintly of warm bread.", "pillow_bonk", "pebble_flick", "breeze_burst", "tantrum");
        add("folioh", "Folioh", MythType.RADIANT, Rarity.EPIC, 22, 76, 55, 95, 1.0f, 1.2f, Temperament.SHY, MoveStyle.FLOAT,
            "Full of blank pages and strong feelings. Glints whenever someone looks its way.", "dazzle_dash", "fizzle_bolt", "twinkle_spit", "shock_waltz");
        add("pagey", "Pagey", MythType.RADIANT, Rarity.EPIC, 21, 66, 56, 95, 1.1f, 1.1f, Temperament.CURIOUS, MoveStyle.FLOAT,
            "A book that reads you instead. Turns evenings into small parades.", "static_nip", "halo_bonk", "shock_waltz", "prism_pew");
        add("codexa", "Codexa", MythType.SHADE, Rarity.RARE, 21, 74, 44, 87, 1.0f, 0.9f, Temperament.SHY, MoveStyle.FLOAT,
            "Flaps its covers like a very serious moth. Dims nearby torches by accident.", "creep_nibble", "boo_stomp", "shadow_sneeze", "breeze_burst");
        add("grimoirelle", "Grimoirelle", MythType.SHADE, Rarity.COMMON, 16, 46, 34, 58, 1.1f, 1.2f, Temperament.CURIOUS, MoveStyle.FLOAT,
            "A book that reads you instead. Sulks in the dark and giggles when found.", "pounce_in_dark", "sulk_slam", "nightmare_nibble", "lights_out");
        add("leafletta", "Leafletta", MythType.RADIANT, Rarity.EPIC, 23, 89, 53, 95, 1.0f, 1.2f, Temperament.TERRITORIAL, MoveStyle.FLOAT,
            "Full of blank pages and strong feelings. Throws sparkles when proud.", "glitter_spin", "puddle_lunge", "ribbon_lash", "lantern_lob", "shine_shield");
        add("almanack", "Almanack", MythType.SHADE, Rarity.RARE, 20, 70, 45, 90, 1.1f, 0.9f, Temperament.TERRITORIAL, MoveStyle.FLOAT,
            "Flaps its covers like a very serious moth. Prefers the second row of anything.", "gleam_gavotte", "pounce_in_dark", "umbrage_spin", "dusk_spit", "wisp_away");
        add("tometeller", "Tometeller", MythType.SPARK, Rarity.COMMON, 15, 52, 31, 66, 1.1f, 0.9f, Temperament.CURIOUS, MoveStyle.FLOAT,
            "Full of blank pages and strong feelings. Makes your hair stand on end, fondly.", "pounce_in_dark", "storm_sneeze", "tangle_zap", "thunder_hiccup");
    }
    private static void roster3() {
        add("footnote", "Footnote", MythType.SHADE, Rarity.RARE, 20, 67, 43, 95, 1.1f, 1.2f, Temperament.CURIOUS, MoveStyle.FLOAT,
            "Full of blank pages and strong feelings. Prefers the second row of anything.", "nightmare_nibble", "sulk_slam", "umbrage_spin", "pebble_flick", "dream_sip");
        add("prologue", "Prologue", MythType.GALE, Rarity.COMMON, 13, 45, 34, 62, 1.1f, 1.2f, Temperament.CURIOUS, MoveStyle.FLOAT,
            "A book that reads you instead. Leaves a swirl of leaves behind.", "wind_whistle", "flutter_bump", "gust_flap", "twinkle_spit");
        add("dogear", "Dogear", MythType.RADIANT, Rarity.COMMON, 13, 44, 31, 63, 1.0f, 1.1f, Temperament.SHY, MoveStyle.FLOAT,
            "Flaps its covers like a very serious moth. Glints whenever someone looks its way.", "ribbon_lash", "gleam_gavotte", "lantern_lob", "sparkle_pop");
        add("quillby", "Quillby", MythType.SHADE, Rarity.RARE, 21, 60, 48, 93, 1.1f, 1.1f, Temperament.CURIOUS, MoveStyle.FLOAT,
            "Flaps its covers like a very serious moth. Is always three steps behind its own shadow.", "creep_nibble", "lights_out", "gloom_slick", "halo_bonk", "dream_sip");
        add("scribbles", "Scribbles", MythType.SPARK, Rarity.COMMON, 15, 47, 34, 80, 1.0f, 0.8f, Temperament.AGGRESSIVE, MoveStyle.FLOAT,
            "Full of blank pages and strong feelings. Crackles when it is nervous.", "pillow_bonk", "zip_dash", "ruckus", "thunder_hiccup", "static_cling");
        add("jarvis", "Jarvis", MythType.GROVE, Rarity.COMMON, 20, 44, 60, 44, 0.7f, 1.1f, Temperament.SHY, MoveStyle.WADDLE,
            "Rattles whenever it gets excited. Tends moss on its own back.", "moss_slosh", "tangle_stomp", "bramble_hug", "petal_storm");
        add("amphorable", "Amphorable", MythType.TIDE, Rarity.UNCOMMON, 24, 43, 68, 43, 0.8f, 1.2f, Temperament.NEUTRAL, MoveStyle.WADDLE,
            "Rattles whenever it gets excited. Burbles when it is thinking.", "wet_noodle", "gas_giggle", "brine_bolt", "pustule_pop");
        add("pottsy", "Pottsy", MythType.NORMAL, Rarity.EPIC, 32, 62, 81, 62, 0.6f, 1.4f, Temperament.SHY, MoveStyle.WADDLE,
            "Rattles whenever it gets excited. Collects shiny pebbles and forgets where.", "steamroll", "spit_wad", "tantrum", "flare_gun");
        add("urnest", "Urnest", MythType.GEAR, Rarity.COMMON, 24, 45, 66, 42, 1.0f, 1.1f, Temperament.SHY, MoveStyle.WADDLE,
            "Keeps something inside and refuses to say what. Never loses a screw, just misplaces it.", "steam_squeak", "piston_punch", "cog_catapult", "pressure_release", "oil_and_polish");
        add("canistra", "Canistra", MythType.FLAME, Rarity.RARE, 29, 54, 66, 56, 0.5f, 1.4f, Temperament.TERRITORIAL, MoveStyle.WADDLE,
            "A jar with feet and unfinished business. Warms cold hands without being asked.", "fireball_burp", "bonfire_stomp", "hot_potato", "smoulder_nuzzle", "stoke");
        add("tankard", "Tankard", MythType.VENOM, Rarity.UNCOMMON, 24, 53, 64, 50, 0.9f, 1.3f, Temperament.NEUTRAL, MoveStyle.WADDLE,
            "Rattles whenever it gets excited. Is proud of its own smell.", "spore_burst", "fever_gaze", "pounce_and_pout", "gas_giggle");
        add("flaskin", "Flaskin", MythType.GEAR, Rarity.UNCOMMON, 22, 49, 63, 54, 1.1f, 1.3f, Temperament.NEUTRAL, MoveStyle.WADDLE,
            "Keeps something inside and refuses to say what. Rattles with joy and with worry.", "steam_squeak", "piston_punch", "spring_snap", "pressure_release", "overwind");
        add("decanto", "Decanto", MythType.FLAME, Rarity.COMMON, 19, 44, 61, 42, 0.7f, 0.9f, Temperament.PEACEFUL, MoveStyle.WADDLE,
            "A jar with feet and unfinished business. Sneezes sparks when it gets excited.", "kindle_rush", "wick_flare", "heat_shimmer", "ash_fling", "hearth_hug");
        add("pithos", "Pithos", MythType.FLAME, Rarity.COMMON, 21, 46, 55, 37, 0.7f, 1.1f, Temperament.SHY, MoveStyle.WADDLE,
            "Rattles whenever it gets excited. Sneezes sparks when it gets excited.", "spit_wad", "ash_fling", "singe", "heat_shimmer");
        add("cruet", "Cruet", MythType.GROVE, Rarity.UNCOMMON, 25, 50, 73, 52, 1.3f, 0.9f, Temperament.CURIOUS, MoveStyle.WADDLE,
            "A jar with feet and unfinished business. Naps through spring and wakes for autumn.", "thorn_toss", "root_slam", "moss_slosh", "leaf_whap", "photosynth_nap");
        add("beakerly", "Beakerly", MythType.TIDE, Rarity.UNCOMMON, 22, 50, 75, 44, 1.1f, 1.0f, Temperament.PEACEFUL, MoveStyle.WADDLE,
            "A jar with feet and unfinished business. Spits water at arguments.", "dribble_dunk", "whirlpool_waltz", "spore_burst", "pearl_pop");
        add("vialetta", "Vialetta", MythType.VENOM, Rarity.COMMON, 19, 44, 55, 41, 0.7f, 1.2f, Temperament.PEACEFUL, MoveStyle.WADDLE,
            "A jar with feet and unfinished business. Is proud of its own smell.", "barb_barrage", "nibble_nip", "drool_dart", "gas_giggle");
        add("demijohn", "Demijohn", MythType.GROVE, Rarity.UNCOMMON, 22, 45, 65, 49, 0.9f, 1.3f, Temperament.NEUTRAL, MoveStyle.WADDLE,
            "Keeps something inside and refuses to say what. Smells of rain on leaves.", "seed_spit", "branch_swat", "gas_giggle", "spore_sprinkle", "bark_up");
        add("rollo", "Rollo", MythType.GEAR, Rarity.COMMON, 17, 46, 48, 61, 0.6f, 1.2f, Temperament.NEUTRAL, MoveStyle.SCUTTLE,
            "Goes round and round and quite likes it. Ticks softly while it thinks.", "pressure_release", "bolt_bark", "slither_shock", "spring_snap");
        add("spokesy", "Spokesy", MythType.SPARK, Rarity.COMMON, 14, 45, 53, 53, 0.7f, 0.8f, Temperament.AGGRESSIVE, MoveStyle.SCUTTLE,
            "Rolls first and thinks about it afterwards. Crackles when it is nervous.", "fizzle_bolt", "arc_flick", "zip_dash", "pop_rocks");
        add("hubert", "Hubert", MythType.GEAR, Rarity.COMMON, 14, 47, 53, 60, 0.6f, 1.2f, Temperament.CURIOUS, MoveStyle.SCUTTLE,
            "Goes round and round and quite likes it. Oils itself with berry juice.", "rivet_rattle", "gearbox_grind", "chain_flail", "pressure_release", "oil_and_polish");
        add("whirligig", "Whirligig", MythType.GALE, Rarity.COMMON, 16, 44, 39, 53, 0.8f, 0.8f, Temperament.TERRITORIAL, MoveStyle.SCUTTLE,
            "Goes round and round and quite likes it. Leaves a swirl of leaves behind.", "storm_sneeze", "wind_whistle", "pop_rocks", "flutter_bump");
        add("cartwheely", "Cartwheely", MythType.SPARK, Rarity.UNCOMMON, 19, 58, 62, 65, 0.8f, 0.9f, Temperament.NEUTRAL, MoveStyle.SCUTTLE,
            "Rolls first and thinks about it afterwards. Can never stay quiet for long.", "ball_lightning", "storm_sneeze", "jolt_jab", "zap");
        add("rimshot", "Rimshot", MythType.SPARK, Rarity.EPIC, 26, 65, 77, 95, 0.5f, 1.1f, Temperament.TERRITORIAL, MoveStyle.SCUTTLE,
            "A wheel that took the scenic route. Crackles when it is nervous.", "static_nip", "shock_waltz", "piston_punch", "arc_flick", "static_cling");
        add("gyro", "Gyro", MythType.GALE, Rarity.RARE, 18, 56, 59, 72, 0.6f, 0.8f, Temperament.SHY, MoveStyle.SCUTTLE,
            "A wheel that took the scenic route. Leaves a swirl of leaves behind.", "feather_dart", "dust_devil", "twister_toss", "talon_tap");
        add("axelrod", "Axelrod", MythType.GEAR, Rarity.COMMON, 15, 41, 44, 53, 0.6f, 0.7f, Temperament.CURIOUS, MoveStyle.SCUTTLE,
            "Rolls first and thinks about it afterwards. Oils itself with berry juice.", "cog_catapult", "rev_and_ram", "gearbox_grind", "spring_snap");
        add("hoopla", "Hoopla", MythType.FLAME, Rarity.COMMON, 17, 45, 56, 59, 0.6f, 1.2f, Temperament.SHY, MoveStyle.SCUTTLE,
            "A wheel that took the scenic route. Warms cold hands without being asked.", "wick_flare", "flare_gun", "hot_potato", "wax_drip", "hearth_hug");
        add("rotunda", "Rotunda", MythType.SPARK, Rarity.COMMON, 15, 41, 46, 58, 0.6f, 1.0f, Temperament.CURIOUS, MoveStyle.SCUTTLE,
            "A wheel that took the scenic route. Makes your hair stand on end, fondly.", "static_nip", "ball_lightning", "talon_tap", "storm_sneeze");
        add("treadly", "Treadly", MythType.GALE, Rarity.COMMON, 13, 49, 43, 52, 0.6f, 1.2f, Temperament.CURIOUS, MoveStyle.SCUTTLE,
            "Rolls first and thinks about it afterwards. Rides every breeze it finds.", "fizzle_bolt", "gust_flap", "twister_toss", "dive_peck", "cloud_cuddle");
        add("wheelie", "Wheelie", MythType.STONE, Rarity.UNCOMMON, 17, 54, 55, 58, 0.8f, 0.9f, Temperament.AGGRESSIVE, MoveStyle.SCUTTLE,
            "Goes round and round and quite likes it. Counts its own pebbles twice.", "tremor_tap", "crumble_cannon", "pebble_punch", "rubble_rumble", "shell_up");
        add("orbital", "Orbital", MythType.SPARK, Rarity.COMMON, 15, 44, 46, 50, 0.7f, 0.8f, Temperament.NEUTRAL, MoveStyle.SCUTTLE,
            "Goes round and round and quite likes it. Crackles when it is nervous.", "zap", "pop_rocks", "jolt_jab", "rivet_rattle", "static_cling");
        add("tortellini", "Tortellini", MythType.TIDE, Rarity.RARE, 33, 57, 95, 18, 1.3f, 1.1f, Temperament.PEACEFUL, MoveStyle.WADDLE,
            "Patient under a shell shaped like a wall. Follows puddles like they are friends.", "squirt", "wet_noodle", "bolt_bark", "drizzle_burst");
        add("carapacio", "Carapacio", MythType.GROVE, Rarity.COMMON, 21, 40, 77, 16, 1.1f, 1.1f, Temperament.NEUTRAL, MoveStyle.WADDLE,
            "Has never rushed and never been late. Tends moss on its own back.", "leaf_whap", "sunbeam_sip", "bramble_hug", "spore_sprinkle", "bark_up");
        add("testudo", "Testudo", MythType.GROVE, Rarity.UNCOMMON, 23, 48, 95, 18, 1.1f, 1.1f, Temperament.SHY, MoveStyle.WADDLE,
            "Peeks out slowly and withdraws politely. Naps through spring and wakes for autumn.", "branch_swat", "glitter_spin", "petal_storm", "moss_slosh", "photosynth_nap");
        add("shellsea", "Shellsea", MythType.GEAR, Rarity.COMMON, 23, 48, 76, 16, 1.1f, 0.8f, Temperament.SHY, MoveStyle.WADDLE,
            "Peeks out slowly and withdraws politely. Oils itself with berry juice.", "clatter_clap", "cog_catapult", "sprocket_snap", "whirlpool_waltz");
        add("plodsworth", "Plodsworth", MythType.TIDE, Rarity.COMMON, 23, 39, 75, 15, 1.1f, 1.1f, Temperament.NEUTRAL, MoveStyle.WADDLE,
            "Has never rushed and never been late. Follows puddles like they are friends.", "chain_flail", "wet_noodle", "ink_blot", "clatter_clap", "kelp_cloak");
        add("mossback", "Mossback", MythType.GEAR, Rarity.EPIC, 34, 62, 95, 23, 1.3f, 1.1f, Temperament.PEACEFUL, MoveStyle.WADDLE,
            "Has never rushed and never been late. Rattles with joy and with worry.", "bolt_bark", "clatter_clap", "chain_flail", "gearbox_grind", "oil_and_polish");
        add("ambler", "Ambler", MythType.GEAR, Rarity.COMMON, 21, 39, 79, 18, 1.1f, 0.8f, Temperament.NEUTRAL, MoveStyle.WADDLE,
            "Peeks out slowly and withdraws politely. Never loses a screw, just misplaces it.", "steam_squeak", "pressure_release", "chain_flail", "sunbeam_sip", "plating_up");
        add("hardtack", "Hardtack", MythType.GEAR, Rarity.EPIC, 37, 69, 95, 25, 1.2f, 0.8f, Temperament.AGGRESSIVE, MoveStyle.WADDLE,
            "Peeks out slowly and withdraws politely. Ticks softly while it thinks.", "bramble_hug", "pressure_release", "steam_squeak", "sprocket_snap", "clank_guard");
        add("bulwarka", "Bulwarka", MythType.TIDE, Rarity.UNCOMMON, 28, 48, 93, 22, 1.3f, 1.0f, Temperament.SHY, MoveStyle.WADDLE,
            "Patient under a shell shaped like a wall. Spits water at arguments.", "pearl_pop", "spore_sprinkle", "dribble_dunk", "tangle_stomp");
        add("plastron", "Plastron", MythType.FROST, Rarity.RARE, 30, 47, 95, 18, 1.1f, 1.1f, Temperament.SHY, MoveStyle.WADDLE,
            "Has never rushed and never been late. Collects snowflakes in its fur.", "snowball_toss", "tremor_tap", "crumble_cannon", "slush_slap");
        add("tuckin", "Tuckin", MythType.STONE, Rarity.RARE, 35, 54, 95, 24, 1.2f, 0.8f, Temperament.SHY, MoveStyle.WADDLE,
            "Patient under a shell shaped like a wall. Hums low when it is content.", "tremor_tap", "grindstone_spin", "crumble_cannon", "pincer_pinch");
        add("dawdlebee", "Dawdlebee", MythType.STONE, Rarity.COMMON, 21, 36, 77, 15, 1.0f, 0.8f, Temperament.SHY, MoveStyle.WADDLE,
            "Patient under a shell shaped like a wall. Sinks in mud and does not mind.", "dust_cough", "quarry_quake", "gravel_gob", "grit_grind", "moss_over");
        add("turtleneck", "Turtleneck", MythType.GROVE, Rarity.UNCOMMON, 27, 55, 95, 19, 1.2f, 1.1f, Temperament.PEACEFUL, MoveStyle.WADDLE,
            "Patient under a shell shaped like a wall. Sprouts something new every morning.", "seed_spit", "sprout_ram", "petal_storm", "glitter_spin");
        add("flitterwisp", "Flitterwisp", MythType.RADIANT, Rarity.RARE, 17, 69, 34, 95, 2.0f, 1.2f, Temperament.CURIOUS, MoveStyle.FLOAT,
            "Sleeps upside down and dreams sideways. Makes a faint bell sound when it hops.", "gloom_slick", "lights_out", "glint_nudge", "prism_pew");
        add("mothly", "Mothly", MythType.SHADE, Rarity.COMMON, 13, 44, 24, 79, 2.0f, 1.0f, Temperament.SHY, MoveStyle.FLOAT,
            "Wings far too large for its worries. Is always three steps behind its own shadow.", "nightmare_nibble", "gloom_grab", "whisper_beam", "boo_stomp", "dream_sip");
        add("nocturnelle", "Nocturnelle", MythType.GALE, Rarity.RARE, 15, 59, 31, 95, 2.0f, 1.1f, Temperament.CURIOUS, MoveStyle.FLOAT,
            "Sleeps upside down and dreams sideways. Whistles a tune it made up.", "gust_flap", "updraft_slam", "wind_whistle", "flutter_bump", "cloud_cuddle");
        add("pipistrelle", "Pipistrelle", MythType.GALE, Rarity.COMMON, 12, 47, 25, 80, 1.8f, 0.8f, Temperament.PEACEFUL, MoveStyle.FLOAT,
            "Flutters in lamplight and apologises to the bulb. Hates standing still in the wind.", "talon_tap", "twister_toss", "cold_snap", "glide_tackle", "cloud_cuddle");
        add("lunette", "Lunette", MythType.SHADE, Rarity.UNCOMMON, 14, 49, 30, 95, 1.8f, 0.8f, Temperament.PEACEFUL, MoveStyle.FLOAT,
            "Sleeps upside down and dreams sideways. Dims nearby torches by accident.", "gloom_slick", "creep_nibble", "umbrage_spin", "cold_snap");
        add("fluttergloom", "Fluttergloom", MythType.RADIANT, Rarity.RARE, 17, 58, 39, 95, 2.0f, 1.1f, Temperament.NEUTRAL, MoveStyle.FLOAT,
            "Sleeps upside down and dreams sideways. Throws sparkles when proud.", "glitter_spin", "hail_hurl", "sparkle_pop", "dazzle_dash");
        add("batsby", "Batsby", MythType.SHADE, Rarity.EPIC, 23, 74, 43, 95, 2.0f, 0.9f, Temperament.NEUTRAL, MoveStyle.FLOAT,
            "Sleeps upside down and dreams sideways. Sulks in the dark and giggles when found.", "puddle_lunge", "boo_stomp", "creep_nibble", "gloom_slick");
        add("echolot", "Echolot", MythType.VENOM, Rarity.UNCOMMON, 13, 55, 29, 82, 1.8f, 0.9f, Temperament.PEACEFUL, MoveStyle.FLOAT,
            "Flutters in lamplight and apologises to the bulb. Sulks when its tricks do not work.", "slime_stomp", "nibble_nip", "barb_barrage", "pounce_and_pout");
        add("dusklet", "Dusklet", MythType.GALE, Rarity.COMMON, 12, 42, 26, 71, 2.0f, 0.8f, Temperament.AGGRESSIVE, MoveStyle.FLOAT,
            "Wings far too large for its worries. Leaves a swirl of leaves behind.", "snowball_toss", "snowdrift_slam", "feather_dart", "dive_peck", "tuck_and_drift");
        add("moonmoth", "Moonmoth", MythType.SHADE, Rarity.COMMON, 13, 45, 26, 68, 2.0f, 0.8f, Temperament.AGGRESSIVE, MoveStyle.FLOAT,
            "Flutters in lamplight and apologises to the bulb. Sulks in the dark and giggles when found.", "sulk_slam", "lights_out", "gloom_slick", "umbrage_spin", "wisp_away");
        add("velveteen", "Velveteen", MythType.GALE, Rarity.COMMON, 12, 42, 25, 71, 2.0f, 1.1f, Temperament.NEUTRAL, MoveStyle.FLOAT,
            "Flutters in lamplight and apologises to the bulb. Rides every breeze it finds.", "whirl_swipe", "dazzle_dash", "dust_devil", "wind_whistle");
        add("cavort", "Cavort", MythType.VENOM, Rarity.UNCOMMON, 16, 52, 27, 92, 1.8f, 1.2f, Temperament.SHY, MoveStyle.FLOAT,
            "Flutters in lamplight and apologises to the bulb. Leaves a faint green shimmer on the ground.", "drool_dart", "gas_giggle", "nibble_nip", "cold_snap");
        add("mothball", "Mothball", MythType.GALE, Rarity.UNCOMMON, 16, 49, 28, 93, 2.0f, 0.8f, Temperament.AGGRESSIVE, MoveStyle.FLOAT,
            "Flutters in lamplight and apologises to the bulb. Leaves a swirl of leaves behind.", "cotton_gust", "gust_flap", "dive_peck", "cold_snap", "tuck_and_drift");
        add("ribbert", "Ribbert", MythType.TIDE, Rarity.EPIC, 31, 65, 63, 95, 1.0f, 1.2f, Temperament.SHY, MoveStyle.HOP,
            "Big leaps, bigger opinions. Spits water at arguments.", "whirlpool_waltz", "pearl_pop", "belly_wave", "sting_tendril", "tide_nap");
        add("croakley", "Croakley", MythType.TIDE, Rarity.UNCOMMON, 20, 52, 47, 65, 0.9f, 0.8f, Temperament.CURIOUS, MoveStyle.HOP,
            "Throat balloons whenever it is thinking. Spits water at arguments.", "jolt_jab", "sting_tendril", "pearl_pop", "whirlpool_waltz", "bubble_mend");
        add("hoppington", "Hoppington", MythType.VENOM, Rarity.COMMON, 19, 45, 35, 53, 0.9f, 0.8f, Temperament.CURIOUS, MoveStyle.HOP,
            "Big leaps, bigger opinions. Sulks when its tricks do not work.", "lights_out", "barb_barrage", "boo_stomp", "gooey_grab", "sleep_it_off");
        add("toadally", "Toadally", MythType.GROVE, Rarity.RARE, 23, 66, 52, 67, 0.9f, 0.8f, Temperament.PEACEFUL, MoveStyle.HOP,
            "Throat balloons whenever it is thinking. Tends moss on its own back.", "petal_storm", "leaf_whap", "creeper_trip", "thorn_toss", "fern_mend");
        add("bogsworth", "Bogsworth", MythType.TIDE, Rarity.COMMON, 17, 54, 38, 56, 0.9f, 1.1f, Temperament.NEUTRAL, MoveStyle.HOP,
            "Throat balloons whenever it is thinking. Follows puddles like they are friends.", "nibble_nip", "wet_noodle", "whirlpool_waltz", "pearl_pop", "kelp_cloak");
        add("gribbit", "Gribbit", MythType.GROVE, Rarity.RARE, 24, 58, 48, 74, 0.8f, 1.1f, Temperament.CURIOUS, MoveStyle.HOP,
            "Springs about with a perpetual wide grin. Tends moss on its own back.", "thorn_toss", "dusk_spit", "leaf_whap", "spore_sprinkle");
        add("warty", "Warty", MythType.TIDE, Rarity.COMMON, 20, 55, 40, 60, 0.9f, 0.8f, Temperament.CURIOUS, MoveStyle.HOP,
            "Throat balloons whenever it is thinking. Always slightly damp, always cheerful.", "drizzle_burst", "dribble_dunk", "sprout_ram", "ink_blot");
        add("ribbity", "Ribbity", MythType.SPARK, Rarity.UNCOMMON, 22, 60, 42, 60, 0.9f, 0.8f, Temperament.PEACEFUL, MoveStyle.HOP,
            "Throat balloons whenever it is thinking. Can never stay quiet for long.", "arc_flick", "whisper_beam", "pop_rocks", "jolt_jab", "capacitor_nap");
        add("spawnsy", "Spawnsy", MythType.VENOM, Rarity.RARE, 25, 62, 52, 71, 0.9f, 0.8f, Temperament.NEUTRAL, MoveStyle.HOP,
            "Throat balloons whenever it is thinking. Sulks when its tricks do not work.", "whirlpool_waltz", "slime_stomp", "mist_mutter", "gooey_grab");
        add("plunk", "Plunk", MythType.GROVE, Rarity.RARE, 25, 58, 47, 80, 0.9f, 0.9f, Temperament.PEACEFUL, MoveStyle.HOP,
            "Springs about with a perpetual wide grin. Sprouts something new every morning.", "sunbeam_sip", "seed_spit", "tangle_stomp", "leaf_whap", "photosynth_nap");
        add("boing", "Boing", MythType.TIDE, Rarity.EPIC, 28, 82, 55, 93, 0.9f, 1.2f, Temperament.CURIOUS, MoveStyle.HOP,
            "Springs about with a perpetual wide grin. Burbles when it is thinking.", "dribble_dunk", "belly_wave", "brine_bolt", "squirt", "tide_nap");
        add("sprongle", "Sprongle", MythType.TIDE, Rarity.COMMON, 17, 45, 36, 63, 0.9f, 0.9f, Temperament.NEUTRAL, MoveStyle.HOP,
            "Big leaps, bigger opinions. Follows puddles like they are friends.", "sting_tendril", "squirt", "bubble_barge", "drizzle_burst", "kelp_cloak");
        add("tadpolean", "Tadpolean", MythType.TIDE, Rarity.COMMON, 20, 54, 36, 62, 1.0f, 1.2f, Temperament.NEUTRAL, MoveStyle.HOP,
            "Big leaps, bigger opinions. Burbles when it is thinking.", "drizzle_burst", "ink_blot", "sting_tendril", "splash");
        add("octavia", "Octavia", MythType.TIDE, Rarity.COMMON, 19, 58, 42, 51, 0.9f, 1.4f, Temperament.CURIOUS, MoveStyle.WADDLE,
            "Walks like a dropped bowl of spaghetti. Spits water at arguments.", "squirt", "whirlpool_waltz", "wet_noodle", "belly_wave");
        add("squidley", "Squidley", MythType.GROVE, Rarity.UNCOMMON, 24, 68, 52, 59, 0.5f, 0.9f, Temperament.CURIOUS, MoveStyle.WADDLE,
            "Thinks with its whole head and often loudly. Smells of rain on leaves.", "tangle_stomp", "seed_spit", "branch_swat", "bramble_hug", "fern_mend");
        add("squiddle", "Squiddle", MythType.VENOM, Rarity.COMMON, 18, 59, 40, 47, 0.7f, 1.2f, Temperament.TERRITORIAL, MoveStyle.WADDLE,
            "Thinks with its whole head and often loudly. Sulks when its tricks do not work.", "pounce_and_pout", "branch_swat", "drool_dart", "spore_burst");
        add("tentacula", "Tentacula", MythType.TIDE, Rarity.COMMON, 20, 57, 48, 52, 0.7f, 1.2f, Temperament.NEUTRAL, MoveStyle.WADDLE,
            "Thinks with its whole head and often loudly. Burbles when it is thinking.", "drizzle_burst", "brine_bolt", "belly_wave", "wet_noodle");
        add("eightfold", "Eightfold", MythType.VENOM, Rarity.UNCOMMON, 19, 63, 44, 57, 0.5f, 1.3f, Temperament.CURIOUS, MoveStyle.WADDLE,
            "Thinks with its whole head and often loudly. Not as dangerous as it pretends.", "gas_giggle", "barb_barrage", "toxic_spit", "pounce_and_pout");
        add("calamarie", "Calamarie", MythType.SHADE, Rarity.UNCOMMON, 21, 62, 42, 55, 0.5f, 1.1f, Temperament.TERRITORIAL, MoveStyle.WADDLE,
            "Thinks with its whole head and often loudly. Prefers the second row of anything.", "dusk_spit", "umbrage_spin", "pounce_in_dark", "zap", "wisp_away");
        add("cephalo", "Cephalo", MythType.VENOM, Rarity.COMMON, 21, 57, 43, 51, 0.7f, 1.1f, Temperament.TERRITORIAL, MoveStyle.WADDLE,
            "Thinks with its whole head and often loudly. Is proud of its own smell.", "barb_barrage", "gas_giggle", "ball_lightning", "pounce_and_pout");
        add("suckerbert", "Suckerbert", MythType.SHADE, Rarity.COMMON, 20, 64, 38, 54, 0.6f, 1.0f, Temperament.NEUTRAL, MoveStyle.WADDLE,
            "Eight legs, none of them in step. Sulks in the dark and giggles when found.", "sulk_slam", "gloom_slick", "ball_lightning", "boo_stomp");
        add("noodleclops", "Noodleclops", MythType.VENOM, Rarity.COMMON, 21, 55, 43, 55, 0.6f, 1.1f, Temperament.SHY, MoveStyle.WADDLE,
            "Walks like a dropped bowl of spaghetti. Leaves a faint green shimmer on the ground.", "mist_mutter", "drizzle_burst", "pearl_pop", "nibble_nip");
        add("blooper", "Blooper", MythType.GROVE, Rarity.UNCOMMON, 23, 66, 47, 62, 0.5f, 0.9f, Temperament.TERRITORIAL, MoveStyle.WADDLE,
            "Eight legs, none of them in step. Smells of rain on leaves.", "petal_storm", "pollen_puff", "bramble_hug", "shock_waltz");
        add("arma", "Arma", MythType.GROVE, Rarity.RARE, 24, 67, 58, 60, 0.6f, 1.2f, Temperament.AGGRESSIVE, MoveStyle.WADDLE,
            "Walks like a dropped bowl of spaghetti. Sprouts something new every morning.", "sunbeam_sip", "leaf_whap", "root_slam", "creeper_trip");
        add("wiggleplex", "Wiggleplex", MythType.TIDE, Rarity.RARE, 29, 77, 55, 70, 0.6f, 1.4f, Temperament.CURIOUS, MoveStyle.WADDLE,
            "Thinks with its whole head and often loudly. Spits water at arguments.", "wet_noodle", "ink_blot", "belly_wave", "zap", "tide_nap");
        add("mantlepiece", "Mantlepiece", MythType.GROVE, Rarity.COMMON, 19, 53, 38, 45, 0.5f, 1.3f, Temperament.NEUTRAL, MoveStyle.WADDLE,
            "Thinks with its whole head and often loudly. Sprouts something new every morning.", "sprout_ram", "thorn_toss", "root_slam", "bramble_hug");
        add("strutter", "Strutter", MythType.SHADE, Rarity.COMMON, 15, 54, 31, 52, 1.2f, 1.2f, Temperament.NEUTRAL, MoveStyle.WALK,
            "Struts about on two legs with an air of ownership. Dims nearby torches by accident.", "umbrage_spin", "lights_out", "whisper_beam", "sulk_slam");
        add("skreech", "Skreech", MythType.STONE, Rarity.COMMON, 18, 62, 37, 53, 1.7f, 1.1f, Temperament.NEUTRAL, MoveStyle.WALK,
            "Carries its tail like a flag. Hums low when it is content.", "tremor_tap", "grit_grind", "dust_cough", "quarry_quake");
        add("raptorelli", "Raptorelli", MythType.FROST, Rarity.COMMON, 18, 55, 36, 51, 1.7f, 1.2f, Temperament.AGGRESSIVE, MoveStyle.WALK,
            "Carries its tail like a flag. Shivers even in summer.", "snowdrift_slam", "sleet_spit", "glide_tackle", "slush_slap");
        add("ripsnort", "Ripsnort", MythType.FLAME, Rarity.RARE, 23, 79, 51, 74, 1.1f, 1.4f, Temperament.TERRITORIAL, MoveStyle.WALK,
            "Struts about on two legs with an air of ownership. Warms cold hands without being asked.", "bonfire_stomp", "pollen_puff", "flare_gun", "singe");
        add("tyrannotot", "Tyrannotot", MythType.GROVE, Rarity.UNCOMMON, 23, 72, 40, 68, 1.8f, 1.4f, Temperament.PEACEFUL, MoveStyle.WALK,
            "Quick, curious and a little too toothy. Tends moss on its own back.", "root_slam", "creeper_trip", "moss_slosh", "petal_storm");
        add("sicklebeak", "Sicklebeak", MythType.FLAME, Rarity.EPIC, 27, 83, 56, 81, 1.7f, 1.4f, Temperament.TERRITORIAL, MoveStyle.WALK,
            "Struts about on two legs with an air of ownership. Hums softly while it glows.", "smoulder_nuzzle", "ember_spit", "heat_shimmer", "singe");
        add("quickfoot", "Quickfoot", MythType.GROVE, Rarity.RARE, 22, 82, 54, 72, 1.2f, 1.4f, Temperament.CURIOUS, MoveStyle.WALK,
            "Quick, curious and a little too toothy. Smells of rain on leaves.", "root_slam", "vine_lash", "moss_slosh", "seed_spit", "fern_mend");
    }
    private static void roster4() {
        add("dinomite", "Dinomite", MythType.GROVE, Rarity.UNCOMMON, 21, 57, 42, 62, 1.8f, 1.1f, Temperament.CURIOUS, MoveStyle.WALK,
            "Carries its tail like a flag. Smells of rain on leaves.", "petal_storm", "seed_spit", "smoulder_nuzzle", "bramble_hug");
        add("compsy", "Compsy", MythType.GROVE, Rarity.EPIC, 29, 93, 54, 85, 1.1f, 1.4f, Temperament.TERRITORIAL, MoveStyle.WALK,
            "Struts about on two legs with an air of ownership. Tends moss on its own back.", "boo_stomp", "creeper_trip", "sunbeam_sip", "lights_out");
        add("gallimimo", "Gallimimo", MythType.GROVE, Rarity.COMMON, 18, 57, 36, 52, 1.8f, 1.2f, Temperament.TERRITORIAL, MoveStyle.WALK,
            "Struts about on two legs with an air of ownership. Sprouts something new every morning.", "creeper_trip", "moss_slosh", "petal_storm", "spore_sprinkle", "bark_up");
        add("snapdash", "Snapdash", MythType.SHADE, Rarity.EPIC, 27, 82, 46, 82, 1.2f, 1.4f, Temperament.AGGRESSIVE, MoveStyle.WALK,
            "Carries its tail like a flag. Sulks in the dark and giggles when found.", "umbrage_spin", "puddle_lunge", "boo_stomp", "whisper_beam");
        add("cretacio", "Cretacio", MythType.STONE, Rarity.COMMON, 16, 55, 36, 57, 1.8f, 1.4f, Temperament.AGGRESSIVE, MoveStyle.WALK,
            "Struts about on two legs with an air of ownership. Hums low when it is content.", "geode_lob", "quarry_quake", "rubble_rumble", "grit_grind");
        add("dashasaur", "Dashasaur", MythType.GROVE, Rarity.UNCOMMON, 17, 71, 44, 52, 1.8f, 1.4f, Temperament.AGGRESSIVE, MoveStyle.WALK,
            "Carries its tail like a flag. Tends moss on its own back.", "grindstone_spin", "sunbeam_sip", "root_slam", "leaf_whap", "bark_up");
        add("cubix", "Cubix", MythType.SHADE, Rarity.COMMON, 15, 47, 32, 72, 1.1f, 1.1f, Temperament.CURIOUS, MoveStyle.FLOAT,
            "A cube with a circle of tiny companions. Sulks in the dark and giggles when found.", "gust_flap", "pinfeather_pop", "creep_nibble", "nightmare_nibble", "dream_sip");
        add("dicey", "Dicey", MythType.GEAR, Rarity.COMMON, 15, 48, 34, 66, 1.2f, 1.1f, Temperament.CURIOUS, MoveStyle.FLOAT,
            "Hovers in place, deep in square thought. Ticks softly while it thinks.", "sprocket_snap", "rev_and_ram", "bolt_bark", "pressure_release");
        add("squarely", "Squarely", MythType.GALE, Rarity.COMMON, 16, 42, 34, 67, 1.1f, 0.9f, Temperament.CURIOUS, MoveStyle.FLOAT,
            "Spins its friends around like a clock. Leaves a swirl of leaves behind.", "pinfeather_pop", "flutter_bump", "twister_toss", "gust_flap", "cloud_cuddle");
        add("pixelle", "Pixelle", MythType.RADIANT, Rarity.COMMON, 15, 43, 34, 64, 1.2f, 0.8f, Temperament.NEUTRAL, MoveStyle.FLOAT,
            "A cube with a circle of tiny companions. Glints whenever someone looks its way.", "prism_pew", "ribbon_lash", "glitter_spin", "dazzle_dash", "shine_shield");
        add("voxelle", "Voxelle", MythType.RADIANT, Rarity.UNCOMMON, 16, 66, 37, 83, 1.3f, 1.0f, Temperament.AGGRESSIVE, MoveStyle.FLOAT,
            "Hovers in place, deep in square thought. Throws sparkles when proud.", "glitter_spin", "dazzle_dash", "twinkle_spit", "prism_pew");
        add("blockhead", "Blockhead", MythType.SPARK, Rarity.COMMON, 15, 44, 33, 64, 1.4f, 1.1f, Temperament.CURIOUS, MoveStyle.FLOAT,
            "Hovers in place, deep in square thought. Crackles when it is nervous.", "tangle_zap", "thunder_hiccup", "pressure_release", "pop_rocks");
        add("orbiter", "Orbiter", MythType.GALE, Rarity.RARE, 22, 68, 49, 92, 1.3f, 1.1f, Temperament.TERRITORIAL, MoveStyle.FLOAT,
            "A cube with a circle of tiny companions. Whistles a tune it made up.", "pinfeather_pop", "halo_bonk", "flutter_bump", "sunburst", "tuck_and_drift");
        add("satelloid", "Satelloid", MythType.RADIANT, Rarity.UNCOMMON, 16, 53, 40, 73, 1.2f, 0.8f, Temperament.PEACEFUL, MoveStyle.FLOAT,
            "Spins its friends around like a clock. Glints whenever someone looks its way.", "halo_bonk", "gleam_gavotte", "ribbon_lash", "sparkle_pop");
        add("fidgetron", "Fidgetron", MythType.RADIANT, Rarity.UNCOMMON, 20, 54, 37, 83, 1.4f, 1.0f, Temperament.PEACEFUL, MoveStyle.FLOAT,
            "Spins its friends around like a clock. Throws sparkles when proud.", "pinfeather_pop", "breeze_burst", "ribbon_lash", "sparkle_pop");
        add("cubbit", "Cubbit", MythType.SHADE, Rarity.EPIC, 21, 73, 45, 95, 1.2f, 0.8f, Temperament.CURIOUS, MoveStyle.FLOAT,
            "Hovers in place, deep in square thought. Sulks in the dark and giggles when found.", "boo_stomp", "umbrage_spin", "sulk_slam", "dusk_spit", "dream_sip");
        add("trundlebox", "Trundlebox", MythType.SPARK, Rarity.EPIC, 25, 79, 55, 95, 1.2f, 1.2f, Temperament.NEUTRAL, MoveStyle.FLOAT,
            "A cube with a circle of tiny companions. Zips off at the first loud noise.", "pop_rocks", "ball_lightning", "jolt_jab", "gleam_gavotte");
        add("dado", "Dado", MythType.GALE, Rarity.COMMON, 14, 46, 33, 71, 1.4f, 1.3f, Temperament.NEUTRAL, MoveStyle.FLOAT,
            "Hovers in place, deep in square thought. Rides every breeze it finds.", "gust_flap", "feather_dart", "wind_whistle", "whirl_swipe", "tuck_and_drift");
        add("hexaflex", "Hexaflex", MythType.GEAR, Rarity.UNCOMMON, 17, 55, 36, 78, 1.2f, 1.0f, Temperament.SHY, MoveStyle.FLOAT,
            "Hovers in place, deep in square thought. Never loses a screw, just misplaces it.", "bolt_bark", "gearbox_grind", "sprocket_snap", "steam_squeak");
        add("skimma", "Skimma", MythType.RADIANT, Rarity.UNCOMMON, 21, 60, 41, 83, 1.7f, 0.5f, Temperament.PEACEFUL, MoveStyle.FLOAT,
            "Trails a long ribbon of whatever it likes. Makes a faint bell sound when it hops.", "prism_pew", "sunburst", "icicle_poke", "glint_nudge");
        add("gliderina", "Gliderina", MythType.TIDE, Rarity.COMMON, 18, 51, 36, 60, 1.5f, 0.9f, Temperament.TERRITORIAL, MoveStyle.FLOAT,
            "Glides on broad flaps like a lost kite. Always slightly damp, always cheerful.", "splash", "dribble_dunk", "wet_noodle", "whirlpool_waltz");
        add("kitesy", "Kitesy", MythType.SHADE, Rarity.UNCOMMON, 21, 52, 42, 87, 1.7f, 0.9f, Temperament.NEUTRAL, MoveStyle.FLOAT,
            "Trails a long ribbon of whatever it likes. Is always three steps behind its own shadow.", "nightmare_nibble", "pounce_in_dark", "boo_stomp", "creep_nibble", "wisp_away");
        add("rayzel", "Rayzel", MythType.GALE, Rarity.COMMON, 18, 43, 35, 61, 1.7f, 0.6f, Temperament.CURIOUS, MoveStyle.FLOAT,
            "Soars in lazy figure-eights. Whistles a tune it made up.", "gust_flap", "flurry_pop", "twister_toss", "dive_peck", "cloud_cuddle");
        add("soarsby", "Soarsby", MythType.RADIANT, Rarity.RARE, 22, 63, 53, 87, 1.7f, 0.9f, Temperament.NEUTRAL, MoveStyle.FLOAT,
            "Soars in lazy figure-eights. Glints whenever someone looks its way.", "slush_slap", "twinkle_spit", "cold_snap", "halo_bonk", "shine_shield");
        add("ribbonray", "Ribbonray", MythType.TIDE, Rarity.EPIC, 30, 78, 57, 95, 1.5f, 0.9f, Temperament.NEUTRAL, MoveStyle.FLOAT,
            "Trails a long ribbon of whatever it likes. Always slightly damp, always cheerful.", "bubble_barge", "whirlpool_waltz", "wind_whistle", "squirt", "kelp_cloak");
        add("drifty", "Drifty", MythType.SHADE, Rarity.UNCOMMON, 19, 50, 40, 88, 1.7f, 0.5f, Temperament.PEACEFUL, MoveStyle.FLOAT,
            "Glides on broad flaps like a lost kite. Prefers the second row of anything.", "nightmare_nibble", "creep_nibble", "gloom_slick", "boo_stomp");
        add("pennant", "Pennant", MythType.TIDE, Rarity.COMMON, 18, 47, 31, 65, 1.7f, 0.9f, Temperament.PEACEFUL, MoveStyle.FLOAT,
            "Soars in lazy figure-eights. Burbles when it is thinking.", "ink_blot", "bubble_barge", "drizzle_burst", "dribble_dunk");
        add("skatey", "Skatey", MythType.FROST, Rarity.RARE, 23, 61, 42, 78, 1.5f, 0.9f, Temperament.PEACEFUL, MoveStyle.FLOAT,
            "Soars in lazy figure-eights. Collects snowflakes in its fur.", "hail_hurl", "glide_tackle", "snowdrift_slam", "cold_snap", "hibernate_hum");
        add("windsock", "Windsock", MythType.TIDE, Rarity.EPIC, 25, 74, 52, 92, 1.5f, 0.8f, Temperament.CURIOUS, MoveStyle.FLOAT,
            "Soars in lazy figure-eights. Follows puddles like they are friends.", "sunburst", "sting_tendril", "pearl_pop", "glitter_spin");
        add("aerial", "Aerial", MythType.FROST, Rarity.RARE, 22, 65, 51, 89, 1.7f, 0.9f, Temperament.PEACEFUL, MoveStyle.FLOAT,
            "Trails a long ribbon of whatever it likes. Frosts the grass where it sleeps.", "snowball_toss", "glide_tackle", "cold_snap", "snowdrift_slam");
        add("lofty", "Lofty", MythType.TIDE, Rarity.RARE, 26, 74, 43, 90, 1.8f, 0.9f, Temperament.PEACEFUL, MoveStyle.FLOAT,
            "Trails a long ribbon of whatever it likes. Follows puddles like they are friends.", "drizzle_burst", "splash", "belly_wave", "fin_flick");
        add("thermalia", "Thermalia", MythType.SHADE, Rarity.RARE, 23, 65, 42, 94, 1.7f, 0.9f, Temperament.TERRITORIAL, MoveStyle.FLOAT,
            "Trails a long ribbon of whatever it likes. Prefers the second row of anything.", "cold_snap", "gloom_grab", "whisper_beam", "snowball_toss", "wisp_away");
        add("burrowick", "Burrowick", MythType.GROVE, Rarity.UNCOMMON, 24, 75, 57, 31, 0.9f, 0.9f, Temperament.TERRITORIAL, MoveStyle.WALK,
            "Big shovels, tiny eyes, huge ambitions. Naps through spring and wakes for autumn.", "puddle_lunge", "vine_lash", "pollen_puff", "spore_sprinkle");
        add("diggory", "Diggory", MythType.GROVE, Rarity.UNCOMMON, 25, 72, 54, 33, 0.9f, 0.8f, Temperament.TERRITORIAL, MoveStyle.WALK,
            "Big shovels, tiny eyes, huge ambitions. Sprouts something new every morning.", "tangle_stomp", "moss_slosh", "leaf_whap", "sulk_slam", "bark_up");
        add("mounder", "Mounder", MythType.FLAME, Rarity.UNCOMMON, 22, 69, 52, 36, 1.3f, 0.9f, Temperament.TERRITORIAL, MoveStyle.WALK,
            "Surfaces rarely and always in a mood. Hums softly while it glows.", "smoulder_nuzzle", "ash_fling", "singe", "wick_flare");
        add("tunnelby", "Tunnelby", MythType.GEAR, Rarity.RARE, 28, 83, 66, 38, 0.9f, 0.9f, Temperament.AGGRESSIVE, MoveStyle.WALK,
            "Digs first and apologises after. Oils itself with berry juice.", "clatter_clap", "shadow_sneeze", "bolt_bark", "sprocket_snap");
        add("moldywarp", "Moldywarp", MythType.STONE, Rarity.COMMON, 21, 62, 46, 26, 0.9f, 0.7f, Temperament.PEACEFUL, MoveStyle.WALK,
            "Digs first and apologises after. Hums low when it is content.", "gravel_gob", "grindstone_spin", "tremor_tap", "rockslide_rush");
        add("spadeworth", "Spadeworth", MythType.STONE, Rarity.COMMON, 21, 61, 46, 27, 1.2f, 0.9f, Temperament.TERRITORIAL, MoveStyle.WALK,
            "Big shovels, tiny eyes, huge ambitions. Hums low when it is content.", "nightmare_nibble", "quarry_quake", "gravel_gob", "grit_grind", "stoneface");
        add("digsby", "Digsby", MythType.STONE, Rarity.UNCOMMON, 23, 81, 65, 34, 1.2f, 0.7f, Temperament.TERRITORIAL, MoveStyle.WALK,
            "Digs first and apologises after. Sinks in mud and does not mind.", "gravel_gob", "pebble_punch", "tremor_tap", "boo_stomp", "shell_up");
        add("excavatia", "Excavatia", MythType.GEAR, Rarity.COMMON, 21, 76, 48, 31, 0.9f, 0.8f, Temperament.TERRITORIAL, MoveStyle.WALK,
            "Big shovels, tiny eyes, huge ambitions. Never loses a screw, just misplaces it.", "sprocket_snap", "gearbox_grind", "steam_squeak", "clatter_clap");
        add("grubstake", "Grubstake", MythType.FLAME, Rarity.EPIC, 29, 95, 78, 44, 0.9f, 0.8f, Temperament.TERRITORIAL, MoveStyle.WALK,
            "Big shovels, tiny eyes, huge ambitions. Hums softly while it glows.", "hot_potato", "flare_gun", "wick_flare", "ember_spit", "stoke");
        add("delvin", "Delvin", MythType.SHADE, Rarity.UNCOMMON, 26, 73, 65, 39, 0.9f, 0.7f, Temperament.AGGRESSIVE, MoveStyle.WALK,
            "Big shovels, tiny eyes, huge ambitions. Dims nearby torches by accident.", "dusk_spit", "boo_stomp", "creep_nibble", "whisper_beam");
        add("dirtbert", "Dirtbert", MythType.FLAME, Rarity.EPIC, 36, 95, 76, 48, 1.1f, 0.9f, Temperament.TERRITORIAL, MoveStyle.WALK,
            "Big shovels, tiny eyes, huge ambitions. Sneezes sparks when it gets excited.", "grindstone_spin", "tremor_tap", "flare_gun", "kindle_rush", "stoke");
        add("trowel", "Trowel", MythType.GEAR, Rarity.RARE, 30, 77, 71, 38, 0.9f, 0.8f, Temperament.SHY, MoveStyle.WALK,
            "Surfaces rarely and always in a mood. Oils itself with berry juice.", "steam_squeak", "sprocket_snap", "rivet_rattle", "pressure_release");
        add("pickaxel", "Pickaxel", MythType.SHADE, Rarity.UNCOMMON, 26, 74, 54, 31, 1.1f, 1.0f, Temperament.AGGRESSIVE, MoveStyle.WALK,
            "Big shovels, tiny eyes, huge ambitions. Sulks in the dark and giggles when found.", "grindstone_spin", "sulk_slam", "dusk_spit", "umbrage_spin", "wisp_away");
        add("stiltskin", "Stiltskin", MythType.SHADE, Rarity.COMMON, 14, 39, 27, 76, 0.5f, 1.4f, Temperament.CURIOUS, MoveStyle.WALK,
            "Peers over every hedge and judges the view. Sulks in the dark and giggles when found.", "fireball_burp", "gloom_slick", "pounce_in_dark", "lights_out");
        add("highstep", "Highstep", MythType.RADIANT, Rarity.UNCOMMON, 14, 46, 28, 91, 0.5f, 1.8f, Temperament.CURIOUS, MoveStyle.WALK,
            "Peers over every hedge and judges the view. Throws sparkles when proud.", "sparkle_pop", "twinkle_spit", "gleam_gavotte", "dazzle_dash");
        add("pogo", "Pogo", MythType.RADIANT, Rarity.COMMON, 12, 40, 29, 88, 0.5f, 1.7f, Temperament.NEUTRAL, MoveStyle.WALK,
            "Walks on legs twice as long as its patience. Glints whenever someone looks its way.", "gleam_gavotte", "lantern_lob", "sparkle_pop", "halo_bonk", "shine_shield");
        add("tallulah", "Tallulah", MythType.SPARK, Rarity.COMMON, 14, 36, 29, 71, 0.5f, 1.4f, Temperament.NEUTRAL, MoveStyle.WALK,
            "Tip-toes through puddles like they are gossip. Zips off at the first loud noise.", "arc_flick", "gleam_gavotte", "prism_pew", "static_nip", "static_cling");
        add("teeterboard", "Teeterboard", MythType.GALE, Rarity.RARE, 16, 51, 36, 95, 0.5f, 1.6f, Temperament.NEUTRAL, MoveStyle.WALK,
            "Walks on legs twice as long as its patience. Hates standing still in the wind.", "feather_dart", "whirl_swipe", "twister_toss", "updraft_slam");
        add("stretchley", "Stretchley", MythType.GALE, Rarity.UNCOMMON, 15, 43, 33, 91, 0.5f, 1.8f, Temperament.SHY, MoveStyle.WALK,
            "Peers over every hedge and judges the view. Leaves a swirl of leaves behind.", "wind_whistle", "boo_stomp", "talon_tap", "lights_out", "cloud_cuddle");
        add("lofthop", "Lofthop", MythType.SHADE, Rarity.UNCOMMON, 17, 48, 36, 95, 0.5f, 1.5f, Temperament.NEUTRAL, MoveStyle.WALK,
            "Walks on legs twice as long as its patience. Is always three steps behind its own shadow.", "dust_devil", "boo_stomp", "shadow_sneeze", "gloom_grab", "wisp_away");
        add("gamba", "Gamba", MythType.GALE, Rarity.COMMON, 11, 34, 26, 79, 0.5f, 1.6f, Temperament.NEUTRAL, MoveStyle.WALK,
            "Tip-toes through puddles like they are gossip. Rides every breeze it finds.", "talon_tap", "arc_flick", "shock_waltz", "wind_whistle", "tuck_and_drift");
        add("heightsy", "Heightsy", MythType.RADIANT, Rarity.RARE, 18, 59, 40, 95, 0.5f, 1.9f, Temperament.SHY, MoveStyle.WALK,
            "Walks on legs twice as long as its patience. Turns evenings into small parades.", "fizzle_bolt", "storm_sneeze", "halo_bonk", "prism_pew", "glow_nap");
        add("tiptop", "Tiptop", MythType.GALE, Rarity.UNCOMMON, 15, 49, 26, 95, 0.5f, 1.6f, Temperament.NEUTRAL, MoveStyle.WALK,
            "Peers over every hedge and judges the view. Whistles a tune it made up.", "flutter_bump", "cotton_gust", "kindle_rush", "bonfire_stomp");
        add("elevato", "Elevato", MythType.SHADE, Rarity.UNCOMMON, 15, 47, 29, 93, 0.5f, 1.5f, Temperament.TERRITORIAL, MoveStyle.WALK,
            "Walks on legs twice as long as its patience. Prefers the second row of anything.", "puddle_lunge", "pop_rocks", "shadow_sneeze", "shock_waltz");
        add("reachy", "Reachy", MythType.GALE, Rarity.UNCOMMON, 15, 44, 29, 95, 0.5f, 1.4f, Temperament.SHY, MoveStyle.WALK,
            "Peers over every hedge and judges the view. Rides every breeze it finds.", "ball_lightning", "cotton_gust", "updraft_slam", "talon_tap");
        add("bamboozle", "Bamboozle", MythType.SHADE, Rarity.COMMON, 12, 44, 26, 70, 0.5f, 1.7f, Temperament.NEUTRAL, MoveStyle.WALK,
            "Tip-toes through puddles like they are gossip. Sulks in the dark and giggles when found.", "breeze_burst", "nightmare_nibble", "pounce_in_dark", "gust_flap");
        add("pillbert", "Pillbert", MythType.STONE, Rarity.COMMON, 17, 44, 73, 27, 0.9f, 0.6f, Temperament.NEUTRAL, MoveStyle.WADDLE,
            "Hard outside, softest inside, and annoyed about both. Grows moss in a very particular place.", "tremor_tap", "grit_grind", "spring_snap", "gravel_gob");
        add("armadilda", "Armadilda", MythType.GEAR, Rarity.COMMON, 21, 44, 74, 27, 0.8f, 0.9f, Temperament.PEACEFUL, MoveStyle.WADDLE,
            "Hard outside, softest inside, and annoyed about both. Ticks softly while it thinks.", "rivet_rattle", "piston_punch", "pressure_release", "clatter_clap", "oil_and_polish");
        add("clackplate", "Clackplate", MythType.FROST, Rarity.UNCOMMON, 23, 47, 85, 29, 0.8f, 0.6f, Temperament.NEUTRAL, MoveStyle.WADDLE,
            "Plates clack when it walks. Collects snowflakes in its fur.", "slush_slap", "seed_spit", "cold_snap", "frost_breath");
        add("curlup", "Curlup", MythType.STONE, Rarity.COMMON, 20, 47, 79, 24, 0.8f, 0.6f, Temperament.NEUTRAL, MoveStyle.WADDLE,
            "Hard outside, softest inside, and annoyed about both. Sinks in mud and does not mind.", "tremor_tap", "quarry_quake", "crumble_cannon", "grit_grind");
        add("tuckaroo", "Tuckaroo", MythType.FROST, Rarity.UNCOMMON, 24, 55, 82, 30, 0.8f, 0.9f, Temperament.NEUTRAL, MoveStyle.WADDLE,
            "Hard outside, softest inside, and annoyed about both. Collects snowflakes in its fur.", "tremor_tap", "snowball_toss", "snowdrift_slam", "noggin_bonk");
        add("scutey", "Scutey", MythType.GEAR, Rarity.COMMON, 19, 41, 73, 20, 0.9f, 0.9f, Temperament.NEUTRAL, MoveStyle.WADDLE,
            "Plates clack when it walks. Never loses a screw, just misplaces it.", "gearbox_grind", "rev_and_ram", "rivet_rattle", "piston_punch");
        add("ballast", "Ballast", MythType.STONE, Rarity.RARE, 23, 63, 93, 30, 0.9f, 0.8f, Temperament.NEUTRAL, MoveStyle.WADDLE,
            "Hard outside, softest inside, and annoyed about both. Counts its own pebbles twice.", "grindstone_spin", "geode_lob", "gravel_gob", "pincer_pinch", "stoneface");
        add("pangolino", "Pangolino", MythType.FROST, Rarity.COMMON, 19, 41, 70, 20, 0.8f, 0.7f, Temperament.NEUTRAL, MoveStyle.WADDLE,
            "Rolls into a ball at the first sign of anything. Collects snowflakes in its fur.", "noggin_bonk", "glide_tackle", "cold_snap", "flurry_pop");
        add("cuirass", "Cuirass", MythType.STONE, Rarity.UNCOMMON, 25, 59, 87, 30, 1.0f, 0.6f, Temperament.PEACEFUL, MoveStyle.WADDLE,
            "Rolls into a ball at the first sign of anything. Hums low when it is content.", "grit_grind", "pincer_pinch", "tremor_tap", "dust_cough");
        add("bundleton", "Bundleton", MythType.FLAME, Rarity.RARE, 26, 62, 95, 32, 0.8f, 0.9f, Temperament.CURIOUS, MoveStyle.WADDLE,
            "Hard outside, softest inside, and annoyed about both. Sneezes sparks when it gets excited.", "bonfire_stomp", "pebble_punch", "smoulder_nuzzle", "ash_fling", "hearth_hug");
        add("roly", "Roly", MythType.STONE, Rarity.COMMON, 17, 52, 72, 27, 1.0f, 0.9f, Temperament.SHY, MoveStyle.WADDLE,
            "Hard outside, softest inside, and annoyed about both. Hums low when it is content.", "crumble_cannon", "quarry_quake", "grindstone_spin", "rockslide_rush");
        add("orbicule", "Orbicule", MythType.STONE, Rarity.EPIC, 28, 69, 95, 42, 0.9f, 0.9f, Temperament.SHY, MoveStyle.WADDLE,
            "Plates clack when it walks. Hums low when it is content.", "tremor_tap", "rockslide_rush", "seed_spit", "geode_lob", "moss_over");
        add("segmento", "Segmento", MythType.STONE, Rarity.EPIC, 29, 79, 95, 36, 0.9f, 0.9f, Temperament.TERRITORIAL, MoveStyle.WADDLE,
            "Plates clack when it walks. Grows moss in a very particular place.", "crumble_cannon", "kindle_rush", "pincer_pinch", "quarry_quake", "shell_up");
        add("totemus", "Totemus", MythType.STONE, Rarity.UNCOMMON, 22, 66, 63, 54, 0.9f, 0.9f, Temperament.CURIOUS, MoveStyle.HOP,
            "A stack of faces that all disagree. Hums low when it is content.", "quarry_quake", "crumble_cannon", "dust_cough", "rockslide_rush", "moss_over");
        add("stackhouse", "Stackhouse", MythType.STONE, Rarity.COMMON, 17, 52, 43, 42, 0.9f, 0.9f, Temperament.SHY, MoveStyle.HOP,
            "A stack of faces that all disagree. Grows moss in a very particular place.", "boo_stomp", "quarry_quake", "geode_lob", "rubble_rumble", "moss_over");
        add("triplet", "Triplet", MythType.RADIANT, Rarity.COMMON, 19, 50, 54, 43, 0.9f, 1.3f, Temperament.CURIOUS, MoveStyle.HOP,
            "A stack of faces that all disagree. Glints whenever someone looks its way.", "prism_pew", "gravel_gob", "glint_nudge", "sunburst", "glow_nap");
        add("idolino", "Idolino", MythType.GROVE, Rarity.RARE, 29, 78, 67, 61, 0.9f, 1.3f, Temperament.CURIOUS, MoveStyle.HOP,
            "Hops carefully so nothing topples. Smells of rain on leaves.", "branch_swat", "petal_storm", "thorn_toss", "root_slam", "fern_mend");
        add("tikitak", "Tikitak", MythType.RADIANT, Rarity.UNCOMMON, 24, 63, 59, 49, 0.9f, 1.3f, Temperament.TERRITORIAL, MoveStyle.HOP,
            "Hops carefully so nothing topples. Glints whenever someone looks its way.", "glint_nudge", "twinkle_spit", "sunburst", "dazzle_dash");
        add("carvey", "Carvey", MythType.RADIANT, Rarity.UNCOMMON, 19, 66, 51, 51, 0.9f, 1.2f, Temperament.AGGRESSIVE, MoveStyle.HOP,
            "Three heads, one opinion, short legs. Makes a faint bell sound when it hops.", "ribbon_lash", "halo_bonk", "twinkle_spit", "glitter_spin");
        add("trifacia", "Trifacia", MythType.SHADE, Rarity.UNCOMMON, 21, 56, 65, 54, 0.9f, 0.9f, Temperament.PEACEFUL, MoveStyle.HOP,
            "Three heads, one opinion, short legs. Dims nearby torches by accident.", "lights_out", "pounce_in_dark", "tangle_zap", "whisper_beam");
        add("whittle", "Whittle", MythType.RADIANT, Rarity.COMMON, 19, 58, 53, 48, 0.9f, 1.2f, Temperament.NEUTRAL, MoveStyle.HOP,
            "A stack of faces that all disagree. Turns evenings into small parades.", "halo_bonk", "seed_spit", "spore_sprinkle", "sparkle_pop");
        add("stacky", "Stacky", MythType.RADIANT, Rarity.COMMON, 19, 54, 51, 48, 0.9f, 1.0f, Temperament.PEACEFUL, MoveStyle.HOP,
            "Hops carefully so nothing topples. Makes a faint bell sound when it hops.", "lantern_lob", "gleam_gavotte", "glint_nudge", "twinkle_spit");
        add("monument", "Monument", MythType.SHADE, Rarity.RARE, 24, 61, 67, 55, 0.9f, 1.4f, Temperament.NEUTRAL, MoveStyle.HOP,
            "Hops carefully so nothing topples. Is always three steps behind its own shadow.", "dazzle_dash", "gloom_slick", "sulk_slam", "gleam_gavotte", "wisp_away");
        add("effigy", "Effigy", MythType.STONE, Rarity.UNCOMMON, 20, 58, 51, 52, 0.9f, 1.3f, Temperament.TERRITORIAL, MoveStyle.HOP,
            "Hops carefully so nothing topples. Counts its own pebbles twice.", "lights_out", "crumble_cannon", "quarry_quake", "rubble_rumble", "shell_up");
        add("pagodo", "Pagodo", MythType.SHADE, Rarity.UNCOMMON, 18, 56, 53, 49, 0.9f, 1.2f, Temperament.TERRITORIAL, MoveStyle.HOP,
            "Hops carefully so nothing topples. Sulks in the dark and giggles when found.", "nightmare_nibble", "lights_out", "gloom_grab", "halo_bonk", "wisp_away");
        add("ziggurino", "Ziggurino", MythType.GROVE, Rarity.RARE, 23, 79, 62, 61, 0.5f, 1.4f, Temperament.CURIOUS, MoveStyle.HOP,
            "Hops carefully so nothing topples. Tends moss on its own back.", "tangle_stomp", "bramble_hug", "pollen_puff", "thorn_toss");
        add("geodine", "Geodine", MythType.RADIANT, Rarity.UNCOMMON, 18, 65, 63, 47, 0.4f, 1.2f, Temperament.SHY, MoveStyle.SCUTTLE,
            "Grows a new spike whenever it has a big idea. Turns evenings into small parades.", "snowdrift_slam", "prism_pew", "dazzle_dash", "gleam_gavotte");
        add("quartzy", "Quartzy", MythType.RADIANT, Rarity.UNCOMMON, 23, 67, 61, 47, 0.5f, 1.1f, Temperament.PEACEFUL, MoveStyle.SCUTTLE,
            "Shards that chime when it gets annoyed. Glints whenever someone looks its way.", "glint_nudge", "twinkle_spit", "glitter_spin", "sparkle_pop");
        add("drusilla", "Drusilla", MythType.STONE, Rarity.COMMON, 17, 54, 60, 45, 0.4f, 0.9f, Temperament.CURIOUS, MoveStyle.SCUTTLE,
            "Grows a new spike whenever it has a big idea. Counts its own pebbles twice.", "dust_cough", "pincer_pinch", "tremor_tap", "quarry_quake");
        add("faceta", "Faceta", MythType.FROST, Rarity.EPIC, 27, 80, 78, 66, 0.5f, 1.4f, Temperament.PEACEFUL, MoveStyle.SCUTTLE,
            "Clicks along on little feet, humming softly. Shivers even in summer.", "hail_hurl", "shock_waltz", "shiver_wave", "icicle_poke");
        add("amethysta", "Amethysta", MythType.SPARK, Rarity.UNCOMMON, 20, 68, 60, 51, 0.4f, 1.3f, Temperament.CURIOUS, MoveStyle.SCUTTLE,
            "Clicks along on little feet, humming softly. Can never stay quiet for long.", "thunder_hiccup", "slither_shock", "pop_rocks", "cold_snap");
        add("shardle", "Shardle", MythType.RADIANT, Rarity.UNCOMMON, 23, 59, 66, 51, 0.4f, 1.1f, Temperament.NEUTRAL, MoveStyle.SCUTTLE,
            "Grows a new spike whenever it has a big idea. Makes a faint bell sound when it hops.", "halo_bonk", "twinkle_spit", "pincer_pinch", "glitter_spin", "shine_shield");
    }
    private static void roster5() {
        add("gemlin", "Gemlin", MythType.RADIANT, Rarity.COMMON, 18, 51, 55, 38, 0.4f, 1.1f, Temperament.CURIOUS, MoveStyle.SCUTTLE,
            "Grows a new spike whenever it has a big idea. Glints whenever someone looks its way.", "glitter_spin", "steam_squeak", "ribbon_lash", "lantern_lob", "glow_nap");
        add("clinkers", "Clinkers", MythType.RADIANT, Rarity.RARE, 26, 70, 80, 59, 0.5f, 1.3f, Temperament.PEACEFUL, MoveStyle.SCUTTLE,
            "Grows a new spike whenever it has a big idea. Throws sparkles when proud.", "sparkle_pop", "glint_nudge", "snowdrift_slam", "glitter_spin", "glow_nap");
        add("crystalline", "Crystalline", MythType.FROST, Rarity.RARE, 20, 66, 69, 49, 0.4f, 1.3f, Temperament.CURIOUS, MoveStyle.SCUTTLE,
            "Grows a new spike whenever it has a big idea. Shivers even in summer.", "sleet_spit", "noggin_bonk", "shiver_wave", "cog_catapult", "hibernate_hum");
        add("jaggy", "Jaggy", MythType.RADIANT, Rarity.RARE, 22, 68, 66, 59, 0.5f, 1.0f, Temperament.TERRITORIAL, MoveStyle.SCUTTLE,
            "Clicks along on little feet, humming softly. Makes a faint bell sound when it hops.", "glitter_spin", "sunburst", "twinkle_spit", "dazzle_dash", "shine_shield");
        add("prismatica", "Prismatica", MythType.SPARK, Rarity.EPIC, 26, 78, 80, 61, 0.4f, 1.5f, Temperament.TERRITORIAL, MoveStyle.SCUTTLE,
            "Clicks along on little feet, humming softly. Zips off at the first loud noise.", "tangle_zap", "pop_rocks", "slither_shock", "arc_flick");
        add("tinkleshard", "Tinkleshard", MythType.STONE, Rarity.UNCOMMON, 20, 66, 68, 52, 0.5f, 0.9f, Temperament.SHY, MoveStyle.SCUTTLE,
            "Clicks along on little feet, humming softly. Grows moss in a very particular place.", "pincer_pinch", "crumble_cannon", "geode_lob", "grindstone_spin", "moss_over");
        add("selenite", "Selenite", MythType.STONE, Rarity.COMMON, 15, 51, 50, 45, 0.4f, 1.2f, Temperament.NEUTRAL, MoveStyle.SCUTTLE,
            "Clicks along on little feet, humming softly. Sinks in mud and does not mind.", "tremor_tap", "rockslide_rush", "dust_cough", "grindstone_spin", "shell_up");
        add("clankin", "Clankin", MythType.GEAR, Rarity.RARE, 30, 75, 78, 50, 0.8f, 1.1f, Temperament.NEUTRAL, MoveStyle.WALK,
            "Whirs happily and ticks when worried. Ticks softly while it thinks.", "wick_flare", "wax_drip", "bolt_bark", "sprocket_snap", "clank_guard");
        add("whirrbot", "Whirrbot", MythType.GEAR, Rarity.COMMON, 18, 46, 55, 36, 0.9f, 1.2f, Temperament.TERRITORIAL, MoveStyle.WALK,
            "Chugs forward on treads and good intentions. Rattles with joy and with worry.", "rev_and_ram", "bolt_bark", "gearbox_grind", "chain_flail", "clank_guard");
        add("tinkertop", "Tinkertop", MythType.GEAR, Rarity.COMMON, 18, 51, 62, 39, 0.8f, 1.1f, Temperament.TERRITORIAL, MoveStyle.WALK,
            "Chugs forward on treads and good intentions. Ticks softly while it thinks.", "cog_catapult", "spring_snap", "clatter_clap", "rev_and_ram");
        add("gadgetron", "Gadgetron", MythType.SPARK, Rarity.RARE, 24, 65, 76, 50, 0.8f, 1.1f, Temperament.NEUTRAL, MoveStyle.WALK,
            "Whirs happily and ticks when worried. Can never stay quiet for long.", "pop_rocks", "smoulder_nuzzle", "zap", "jolt_jab", "static_cling");
        add("widgeon", "Widgeon", MythType.FLAME, Rarity.UNCOMMON, 21, 58, 60, 47, 0.8f, 1.1f, Temperament.CURIOUS, MoveStyle.WALK,
            "Chugs forward on treads and good intentions. Hums softly while it glows.", "kindle_rush", "wick_flare", "shock_waltz", "flare_gun");
        add("boltzmann", "Boltzmann", MythType.GEAR, Rarity.COMMON, 17, 54, 51, 39, 0.9f, 1.1f, Temperament.NEUTRAL, MoveStyle.WALK,
            "Whirs happily and ticks when worried. Never loses a screw, just misplaces it.", "cold_snap", "rivet_rattle", "pressure_release", "piston_punch", "plating_up");
        add("doodad", "Doodad", MythType.FLAME, Rarity.RARE, 29, 66, 90, 53, 0.9f, 1.1f, Temperament.NEUTRAL, MoveStyle.WALK,
            "A tidy little machine with one very big lens. Leaves tiny scorch marks on its favourite things.", "hot_potato", "flare_gun", "backdraft", "heat_shimmer");
        add("mechanikin", "Mechanikin", MythType.SPARK, Rarity.COMMON, 18, 54, 62, 41, 0.9f, 1.1f, Temperament.NEUTRAL, MoveStyle.WALK,
            "A tidy little machine with one very big lens. Crackles when it is nervous.", "sprocket_snap", "ball_lightning", "shock_waltz", "jolt_jab", "static_cling");
        add("chuggernaut", "Chuggernaut", MythType.SPARK, Rarity.EPIC, 32, 78, 87, 62, 0.6f, 1.1f, Temperament.TERRITORIAL, MoveStyle.WALK,
            "Whirs happily and ticks when worried. Makes your hair stand on end, fondly.", "jolt_jab", "rubble_rumble", "arc_flick", "pop_rocks");
        add("rivetta", "Rivetta", MythType.SPARK, Rarity.RARE, 25, 70, 70, 54, 0.6f, 1.1f, Temperament.TERRITORIAL, MoveStyle.WALK,
            "A tidy little machine with one very big lens. Zips off at the first loud noise.", "shock_waltz", "fizzle_bolt", "slither_shock", "arc_flick");
        add("servo", "Servo", MythType.FLAME, Rarity.UNCOMMON, 21, 59, 73, 43, 0.9f, 1.1f, Temperament.AGGRESSIVE, MoveStyle.WALK,
            "Whirs happily and ticks when worried. Sneezes sparks when it gets excited.", "hot_potato", "kindle_rush", "heat_shimmer", "flare_gun", "stoke");
        add("cranksy", "Cranksy", MythType.FLAME, Rarity.RARE, 30, 68, 82, 54, 0.9f, 1.1f, Temperament.TERRITORIAL, MoveStyle.WALK,
            "Whirs happily and ticks when worried. Leaves tiny scorch marks on its favourite things.", "smoulder_nuzzle", "singe", "wick_flare", "flare_gun");
        add("pistonia", "Pistonia", MythType.SPARK, Rarity.COMMON, 18, 52, 66, 41, 0.8f, 1.1f, Temperament.AGGRESSIVE, MoveStyle.WALK,
            "Chugs forward on treads and good intentions. Crackles when it is nervous.", "ball_lightning", "jolt_jab", "quarry_quake", "pebble_punch", "static_cling");
        add("petunia", "Petunia", MythType.GROVE, Rarity.UNCOMMON, 20, 55, 46, 77, 0.7f, 1.4f, Temperament.CURIOUS, MoveStyle.HOP,
            "Follows the sun in laps around the meadow. Tends moss on its own back.", "thorn_toss", "bramble_hug", "sparkle_pop", "tangle_stomp");
        add("blossomed", "Blossomed", MythType.RADIANT, Rarity.COMMON, 15, 42, 34, 59, 0.8f, 1.3f, Temperament.PEACEFUL, MoveStyle.HOP,
            "A flower with feet and a very sunny outlook. Makes a faint bell sound when it hops.", "gleam_gavotte", "prism_pew", "glint_nudge", "lantern_lob");
        add("buttercupid", "Buttercupid", MythType.RADIANT, Rarity.UNCOMMON, 19, 48, 40, 76, 0.7f, 1.4f, Temperament.PEACEFUL, MoveStyle.HOP,
            "Nods along to every conversation. Glints whenever someone looks its way.", "halo_bonk", "sunburst", "twinkle_spit", "dazzle_dash");
        add("bloomsbury", "Bloomsbury", MythType.GROVE, Rarity.COMMON, 18, 41, 33, 64, 0.7f, 1.6f, Temperament.PEACEFUL, MoveStyle.HOP,
            "Nods along to every conversation. Naps through spring and wakes for autumn.", "seed_spit", "bramble_hug", "sprout_ram", "tangle_stomp", "fern_mend");
        add("tulipan", "Tulipan", MythType.RADIANT, Rarity.COMMON, 17, 43, 39, 52, 0.7f, 1.4f, Temperament.NEUTRAL, MoveStyle.HOP,
            "Follows the sun in laps around the meadow. Glints whenever someone looks its way.", "halo_bonk", "gleam_gavotte", "sunburst", "lantern_lob");
        add("marigoldie", "Marigoldie", MythType.GROVE, Rarity.COMMON, 17, 50, 40, 68, 0.7f, 1.2f, Temperament.PEACEFUL, MoveStyle.HOP,
            "Follows the sun in laps around the meadow. Naps through spring and wakes for autumn.", "bramble_hug", "tangle_stomp", "root_slam", "seed_spit", "fern_mend");
        add("posyfoot", "Posyfoot", MythType.GROVE, Rarity.RARE, 24, 67, 54, 91, 0.7f, 1.5f, Temperament.NEUTRAL, MoveStyle.HOP,
            "A flower with feet and a very sunny outlook. Naps through spring and wakes for autumn.", "root_slam", "petal_storm", "sunbeam_sip", "bramble_hug");
        add("dandy", "Dandy", MythType.RADIANT, Rarity.RARE, 23, 65, 49, 95, 0.7f, 1.4f, Temperament.PEACEFUL, MoveStyle.HOP,
            "Follows the sun in laps around the meadow. Turns evenings into small parades.", "lantern_lob", "prism_pew", "ribbon_lash", "glitter_spin");
        add("floribunda", "Floribunda", MythType.FLAME, Rarity.RARE, 25, 54, 57, 85, 0.7f, 1.1f, Temperament.PEACEFUL, MoveStyle.HOP,
            "Follows the sun in laps around the meadow. Leaves tiny scorch marks on its favourite things.", "heat_shimmer", "pounce_and_pout", "ash_fling", "kindle_rush");
        add("zinnia", "Zinnia", MythType.GROVE, Rarity.COMMON, 17, 48, 41, 55, 0.8f, 1.4f, Temperament.CURIOUS, MoveStyle.HOP,
            "A flower with feet and a very sunny outlook. Tends moss on its own back.", "pollen_puff", "spore_sprinkle", "tangle_stomp", "sprout_ram");
        add("pollenta", "Pollenta", MythType.GROVE, Rarity.EPIC, 26, 72, 63, 95, 0.8f, 1.4f, Temperament.CURIOUS, MoveStyle.HOP,
            "A flower with feet and a very sunny outlook. Sprouts something new every morning.", "spore_sprinkle", "thorn_toss", "root_slam", "sprout_ram");
        add("sunnyside", "Sunnyside", MythType.GROVE, Rarity.COMMON, 18, 46, 37, 59, 0.8f, 1.6f, Temperament.AGGRESSIVE, MoveStyle.HOP,
            "Follows the sun in laps around the meadow. Smells of rain on leaves.", "glitter_spin", "creeper_trip", "thorn_toss", "petal_storm", "bark_up");
        add("hyacintha", "Hyacintha", MythType.GROVE, Rarity.COMMON, 17, 56, 39, 64, 0.7f, 1.4f, Temperament.PEACEFUL, MoveStyle.HOP,
            "Nods along to every conversation. Tends moss on its own back.", "tangle_stomp", "pollen_puff", "branch_swat", "moss_slosh");
        add("eggbert", "Eggbert", MythType.GALE, Rarity.UNCOMMON, 19, 51, 51, 62, 0.5f, 0.8f, Temperament.TERRITORIAL, MoveStyle.HOP,
            "Peeks out of its jagged crown and chirps. Whistles a tune it made up.", "dust_devil", "pillow_bonk", "feather_dart", "whirl_swipe");
        add("yolkie", "Yolkie", MythType.FLAME, Rarity.UNCOMMON, 21, 48, 53, 69, 0.6f, 0.8f, Temperament.CURIOUS, MoveStyle.HOP,
            "Peeks out of its jagged crown and chirps. Warms cold hands without being asked.", "flare_gun", "kindle_rush", "wax_drip", "bonfire_stomp", "hearth_hug");
        add("shelly", "Shelly", MythType.NORMAL, Rarity.COMMON, 19, 43, 54, 59, 0.5f, 0.8f, Temperament.CURIOUS, MoveStyle.HOP,
            "Peeks out of its jagged crown and chirps. Likes being counted, loudly.", "belly_flop", "mega_sneeze", "pebble_flick", "glint_nudge");
        add("crackle", "Crackle", MythType.FROST, Rarity.RARE, 21, 50, 64, 69, 0.5f, 0.9f, Temperament.CURIOUS, MoveStyle.HOP,
            "Peeks out of its jagged crown and chirps. Shivers even in summer.", "glint_nudge", "snowdrift_slam", "noggin_bonk", "snowball_toss", "hibernate_hum");
        add("omelet", "Omelet", MythType.RADIANT, Rarity.COMMON, 20, 49, 47, 61, 0.7f, 0.8f, Temperament.PEACEFUL, MoveStyle.HOP,
            "Peeks out of its jagged crown and chirps. Throws sparkles when proud.", "glitter_spin", "lantern_lob", "glint_nudge", "smoulder_nuzzle");
        add("benedict", "Benedict", MythType.FROST, Rarity.EPIC, 27, 71, 75, 89, 0.7f, 0.9f, Temperament.SHY, MoveStyle.HOP,
            "Still wearing half of its shell. Breathes tiny clouds when it laughs.", "glide_tackle", "shiver_wave", "snowdrift_slam", "hail_hurl");
        add("scrambles", "Scrambles", MythType.TIDE, Rarity.RARE, 25, 57, 72, 79, 0.5f, 0.9f, Temperament.PEACEFUL, MoveStyle.HOP,
            "Hatched yesterday and has opinions already. Follows puddles like they are friends.", "brine_bolt", "belly_wave", "fin_flick", "gleam_gavotte");
        add("sunnyup", "Sunnyup", MythType.NORMAL, Rarity.UNCOMMON, 19, 54, 62, 66, 0.6f, 1.0f, Temperament.PEACEFUL, MoveStyle.HOP,
            "Still wearing half of its shell. Naps in sunbeams and calls it training.", "halo_bonk", "tantrum", "tackle", "confetti_pop");
        add("eggnog", "Eggnog", MythType.FROST, Rarity.EPIC, 24, 64, 71, 88, 0.5f, 1.0f, Temperament.PEACEFUL, MoveStyle.HOP,
            "Hatched yesterday and has opinions already. Shivers even in summer.", "shiver_wave", "snowball_toss", "steamroll", "noggin_bonk");
        add("albumen", "Albumen", MythType.GALE, Rarity.COMMON, 14, 44, 46, 47, 0.5f, 1.1f, Temperament.SHY, MoveStyle.HOP,
            "Still wearing half of its shell. Whistles a tune it made up.", "cotton_gust", "flutter_bump", "backdraft", "gust_flap");
        add("poachy", "Poachy", MythType.TIDE, Rarity.COMMON, 17, 39, 47, 51, 0.5f, 0.9f, Temperament.CURIOUS, MoveStyle.HOP,
            "Peeks out of its jagged crown and chirps. Always slightly damp, always cheerful.", "ink_blot", "drizzle_burst", "fin_flick", "pearl_pop");
        add("cracklet", "Cracklet", MythType.RADIANT, Rarity.COMMON, 15, 40, 44, 51, 0.5f, 0.9f, Temperament.PEACEFUL, MoveStyle.HOP,
            "Peeks out of its jagged crown and chirps. Turns evenings into small parades.", "gleam_gavotte", "halo_bonk", "lantern_lob", "wick_flare");
        add("ovalo", "Ovalo", MythType.NORMAL, Rarity.UNCOMMON, 17, 45, 56, 68, 0.7f, 1.1f, Temperament.CURIOUS, MoveStyle.HOP,
            "Hatched yesterday and has opinions already. Collects shiny pebbles and forgets where.", "tackle", "stink_eye", "ruckus", "scuffle");
        add("squishwick", "Squishwick", MythType.TIDE, Rarity.UNCOMMON, 27, 56, 52, 61, 0.8f, 0.8f, Temperament.CURIOUS, MoveStyle.WADDLE,
            "Mostly goo, partly opinion. Burbles when it is thinking.", "pearl_pop", "belly_wave", "sunbeam_sip", "bubble_barge");
        add("dribbzy", "Dribbzy", MythType.TIDE, Rarity.EPIC, 32, 72, 61, 74, 1.2f, 0.9f, Temperament.PEACEFUL, MoveStyle.WADDLE,
            "A lump that thinks it is a hero. Follows puddles like they are friends.", "bubble_barge", "whirlpool_waltz", "ink_blot", "drizzle_burst");
        add("blupula", "Blupula", MythType.TIDE, Rarity.UNCOMMON, 29, 61, 52, 60, 0.7f, 0.9f, Temperament.PEACEFUL, MoveStyle.WADDLE,
            "A lump that thinks it is a hero. Burbles when it is thinking.", "splash", "whirlpool_waltz", "sting_tendril", "bubble_barge", "tide_nap");
        add("squishzy", "Squishzy", MythType.VENOM, Rarity.RARE, 31, 62, 57, 68, 0.8f, 0.9f, Temperament.CURIOUS, MoveStyle.WADDLE,
            "Mostly goo, partly opinion. Sulks when its tricks do not work.", "nibble_nip", "gas_giggle", "slime_stomp", "fever_gaze", "sleep_it_off");
        add("plopwick", "Plopwick", MythType.SHADE, Rarity.COMMON, 21, 53, 54, 45, 0.8f, 0.8f, Temperament.PEACEFUL, MoveStyle.WADDLE,
            "Mostly goo, partly opinion. Is always three steps behind its own shadow.", "pounce_in_dark", "nightmare_nibble", "zip_dash", "shock_waltz");
        add("dribboodle", "Dribboodle", MythType.NORMAL, Rarity.RARE, 31, 73, 71, 60, 0.8f, 0.8f, Temperament.NEUTRAL, MoveStyle.WADDLE,
            "Wobbles first and asks questions never. Smells faintly of warm bread.", "mega_sneeze", "noodle_slap", "pustule_pop", "stink_eye", "brace_up");
        add("sloshwick", "Sloshwick", MythType.TIDE, Rarity.UNCOMMON, 26, 53, 54, 56, 0.8f, 0.9f, Temperament.NEUTRAL, MoveStyle.WADDLE,
            "Mostly goo, partly opinion. Follows puddles like they are friends.", "whirlpool_waltz", "ink_blot", "boo_stomp", "wet_noodle", "kelp_cloak");
        add("bloopbert", "Bloopbert", MythType.TIDE, Rarity.UNCOMMON, 28, 51, 51, 57, 0.9f, 0.8f, Temperament.CURIOUS, MoveStyle.WADDLE,
            "Wobbles first and asks questions never. Burbles when it is thinking.", "arc_flick", "bubble_barge", "pearl_pop", "whirlpool_waltz", "bubble_mend");
        add("mushkin", "Mushkin", MythType.VENOM, Rarity.EPIC, 36, 81, 65, 68, 0.9f, 0.9f, Temperament.SHY, MoveStyle.WADDLE,
            "Wobbles first and asks questions never. Leaves a faint green shimmer on the ground.", "pounce_and_pout", "gas_giggle", "drool_dart", "gooey_grab");
        add("splodkin", "Splodkin", MythType.SHADE, Rarity.COMMON, 21, 51, 49, 46, 0.5f, 0.8f, Temperament.PEACEFUL, MoveStyle.WADDLE,
            "A lump that thinks it is a hero. Is always three steps behind its own shadow.", "tangle_stomp", "creep_nibble", "umbrage_spin", "shadow_sneeze", "dream_sip");
        add("blupkin", "Blupkin", MythType.SHADE, Rarity.UNCOMMON, 30, 57, 58, 53, 0.7f, 0.8f, Temperament.AGGRESSIVE, MoveStyle.WADDLE,
            "A lump that thinks it is a hero. Prefers the second row of anything.", "pounce_in_dark", "umbrage_spin", "whisper_beam", "pillow_bonk");
        add("gloopzy", "Gloopzy", MythType.NORMAL, Rarity.UNCOMMON, 27, 55, 60, 59, 0.9f, 0.9f, Temperament.PEACEFUL, MoveStyle.WADDLE,
            "Wobbles first and asks questions never. Collects shiny pebbles and forgets where.", "pebble_flick", "belly_flop", "whisper_beam", "tantrum");
        add("dribbington", "Dribbington", MythType.TIDE, Rarity.UNCOMMON, 26, 54, 54, 51, 0.8f, 0.9f, Temperament.PEACEFUL, MoveStyle.WADDLE,
            "Mostly goo, partly opinion. Spits water at arguments.", "squirt", "fin_flick", "splash", "whirlpool_waltz");
        add("chubworth", "Chubworth", MythType.GROVE, Rarity.UNCOMMON, 22, 47, 63, 45, 1.3f, 1.4f, Temperament.CURIOUS, MoveStyle.WADDLE,
            "Stands up straight for photos and nothing else. Sprouts something new every morning.", "branch_swat", "crumble_cannon", "moss_slosh", "spore_sprinkle");
        add("rotunario", "Rotunario", MythType.NORMAL, Rarity.UNCOMMON, 31, 52, 71, 47, 0.8f, 1.2f, Temperament.PEACEFUL, MoveStyle.WADDLE,
            "Stands up straight for photos and nothing else. Collects shiny pebbles and forgets where.", "confetti_pop", "ruckus", "steamroll", "spore_sprinkle");
        add("stubario", "Stubario", MythType.NORMAL, Rarity.UNCOMMON, 24, 54, 55, 48, 0.8f, 1.4f, Temperament.PEACEFUL, MoveStyle.WADDLE,
            "Too round to fall over, too proud to admit it. Smells faintly of warm bread.", "belly_flop", "mega_sneeze", "ruckus", "stink_eye", "snack_break");
        add("pudworth", "Pudworth", MythType.NORMAL, Rarity.COMMON, 25, 45, 54, 37, 1.0f, 1.4f, Temperament.PEACEFUL, MoveStyle.WADDLE,
            "Stands up straight for photos and nothing else. Likes being counted, loudly.", "steamroll", "ruckus", "vine_lash", "stink_eye");
        add("stublump", "Stublump", MythType.GROVE, Rarity.COMMON, 25, 52, 57, 40, 0.9f, 1.5f, Temperament.NEUTRAL, MoveStyle.WADDLE,
            "Too round to fall over, too proud to admit it. Naps through spring and wakes for autumn.", "seed_spit", "petal_storm", "creeper_trip", "vine_lash");
        add("podgelump", "Podgelump", MythType.NORMAL, Rarity.UNCOMMON, 27, 55, 58, 48, 0.8f, 1.2f, Temperament.NEUTRAL, MoveStyle.WADDLE,
            "A round little walker with big feelings. Likes being counted, loudly.", "stink_eye", "scuffle", "bonfire_stomp", "hot_potato");
        add("chubby", "Chubby", MythType.NORMAL, Rarity.UNCOMMON, 30, 54, 70, 46, 1.1f, 1.3f, Temperament.CURIOUS, MoveStyle.WADDLE,
            "A round little walker with big feelings. Collects shiny pebbles and forgets where.", "spit_wad", "hot_potato", "tantrum", "belly_flop", "snack_break");
        add("barrellump", "Barrellump", MythType.TIDE, Rarity.RARE, 34, 58, 78, 59, 1.0f, 0.9f, Temperament.CURIOUS, MoveStyle.WADDLE,
            "Stands up straight for photos and nothing else. Always slightly damp, always cheerful.", "ink_blot", "sting_tendril", "ember_spit", "belly_wave");
        add("rotunkins", "Rotunkins", MythType.FLAME, Rarity.EPIC, 37, 84, 84, 63, 0.8f, 1.4f, Temperament.NEUTRAL, MoveStyle.WADDLE,
            "Too round to fall over, too proud to admit it. Sneezes sparks when it gets excited.", "backdraft", "flare_gun", "hot_potato", "wick_flare");
        add("rotunworth", "Rotunworth", MythType.NORMAL, Rarity.COMMON, 24, 49, 51, 39, 1.1f, 1.3f, Temperament.NEUTRAL, MoveStyle.WADDLE,
            "Too round to fall over, too proud to admit it. Naps in sunbeams and calls it training.", "tantrum", "belly_flop", "tackle", "confetti_pop");
        add("bunington", "Bunington", MythType.NORMAL, Rarity.RARE, 31, 57, 70, 60, 0.7f, 1.0f, Temperament.PEACEFUL, MoveStyle.WADDLE,
            "A round little walker with big feelings. Smells faintly of warm bread.", "tantrum", "ruckus", "steamroll", "spit_wad", "snack_break");
        add("chublump", "Chublump", MythType.FLAME, Rarity.COMMON, 21, 47, 59, 43, 0.9f, 1.1f, Temperament.NEUTRAL, MoveStyle.WADDLE,
            "A round little walker with big feelings. Sneezes sparks when it gets excited.", "singe", "flare_gun", "fireball_burp", "bonfire_stomp");
        add("tubkins", "Tubkins", MythType.FLAME, Rarity.COMMON, 23, 45, 61, 44, 1.0f, 1.3f, Temperament.PEACEFUL, MoveStyle.WADDLE,
            "Too round to fall over, too proud to admit it. Hums softly while it glows.", "hot_potato", "backdraft", "ash_fling", "flare_gun", "hearth_hug");
        add("bulkwick", "Bulkwick", MythType.STONE, Rarity.COMMON, 21, 45, 58, 34, 1.2f, 0.9f, Temperament.PEACEFUL, MoveStyle.WALK,
            "A sturdy four-legged trundler. Grows moss in a very particular place.", "tremor_tap", "geode_lob", "grit_grind", "cold_snap", "moss_over");
        add("hulkstomp", "Hulkstomp", MythType.GROVE, Rarity.UNCOMMON, 24, 56, 64, 38, 1.4f, 1.1f, Temperament.NEUTRAL, MoveStyle.WALK,
            "A sturdy four-legged trundler. Naps through spring and wakes for autumn.", "vine_lash", "tremor_tap", "crumble_cannon", "thorn_toss", "bark_up");
        add("stompford", "Stompford", MythType.STONE, Rarity.UNCOMMON, 25, 62, 69, 45, 1.5f, 0.8f, Temperament.PEACEFUL, MoveStyle.WALK,
            "A sturdy four-legged trundler. Hums low when it is content.", "gravel_gob", "tangle_stomp", "rubble_rumble", "quarry_quake", "moss_over");
        add("burlstomp", "Burlstomp", MythType.STONE, Rarity.COMMON, 22, 48, 53, 33, 1.5f, 1.2f, Temperament.TERRITORIAL, MoveStyle.WALK,
            "Stubborn, loyal and heavier than it looks. Grows moss in a very particular place.", "pebble_punch", "rockslide_rush", "crumble_cannon", "grindstone_spin", "stoneface");
        add("hulkwick", "Hulkwick", MythType.FLAME, Rarity.RARE, 32, 68, 72, 48, 1.5f, 1.3f, Temperament.TERRITORIAL, MoveStyle.WALK,
            "Stubborn, loyal and heavier than it looks. Hums softly while it glows.", "singe", "ash_fling", "wick_flare", "backdraft");
        add("bramhoof", "Bramhoof", MythType.GROVE, Rarity.EPIC, 35, 74, 82, 51, 1.2f, 1.1f, Temperament.TERRITORIAL, MoveStyle.WALK,
            "Moves like a wheelbarrow with a plan. Naps through spring and wakes for autumn.", "tangle_stomp", "spore_sprinkle", "sprout_ram", "seed_spit");
        add("brunford", "Brunford", MythType.NORMAL, Rarity.UNCOMMON, 24, 56, 58, 39, 1.5f, 1.0f, Temperament.AGGRESSIVE, MoveStyle.WALK,
            "A sturdy four-legged trundler. Naps in sunbeams and calls it training.", "tackle", "spit_wad", "ruckus", "bubble_barge");
        add("trudback", "Trudback", MythType.FLAME, Rarity.COMMON, 24, 55, 55, 40, 1.5f, 0.9f, Temperament.NEUTRAL, MoveStyle.WALK,
            "Moves like a wheelbarrow with a plan. Hums softly while it glows.", "flare_gun", "stink_eye", "smoulder_nuzzle", "tantrum");
        add("plodhoof", "Plodhoof", MythType.GROVE, Rarity.UNCOMMON, 24, 63, 66, 39, 1.2f, 0.8f, Temperament.TERRITORIAL, MoveStyle.WALK,
            "A sturdy four-legged trundler. Sprouts something new every morning.", "belly_wave", "whirlpool_waltz", "vine_lash", "moss_slosh", "bark_up");
        add("cragford", "Cragford", MythType.FLAME, Rarity.UNCOMMON, 25, 63, 64, 44, 1.6f, 0.9f, Temperament.TERRITORIAL, MoveStyle.WALK,
            "Moves like a wheelbarrow with a plan. Warms cold hands without being asked.", "wax_drip", "kindle_rush", "fireball_burp", "heat_shimmer", "stoke");
        add("gruffback", "Gruffback", MythType.GROVE, Rarity.RARE, 31, 69, 76, 40, 1.5f, 1.2f, Temperament.PEACEFUL, MoveStyle.WALK,
            "A sturdy four-legged trundler. Tends moss on its own back.", "bonfire_stomp", "root_slam", "thorn_toss", "bramble_hug");
        add("bramwick", "Bramwick", MythType.NORMAL, Rarity.COMMON, 24, 52, 47, 35, 1.5f, 1.2f, Temperament.TERRITORIAL, MoveStyle.WALK,
            "Moves like a wheelbarrow with a plan. Naps in sunbeams and calls it training.", "pollen_puff", "steamroll", "confetti_pop", "petal_storm", "brace_up");
        add("thudford", "Thudford", MythType.NORMAL, Rarity.UNCOMMON, 25, 63, 72, 38, 1.2f, 1.2f, Temperament.TERRITORIAL, MoveStyle.WALK,
            "Moves like a wheelbarrow with a plan. Smells faintly of warm bread.", "stink_eye", "tantrum", "mega_sneeze", "steamroll");
        add("galestep", "Galestep", MythType.SHADE, Rarity.UNCOMMON, 16, 53, 34, 75, 2.0f, 0.9f, Temperament.NEUTRAL, MoveStyle.WALK,
            "Circles you twice before deciding. Is always three steps behind its own shadow.", "gloom_slick", "creep_nibble", "boo_stomp", "lights_out");
        add("galeador", "Galeador", MythType.FROST, Rarity.UNCOMMON, 16, 51, 45, 84, 1.9f, 1.3f, Temperament.AGGRESSIVE, MoveStyle.WALK,
            "Lean, quick and permanently late. Frosts the grass where it sleeps.", "icicle_poke", "hail_hurl", "glide_tackle", "cold_snap");
        add("skimette", "Skimette", MythType.SPARK, Rarity.UNCOMMON, 18, 58, 39, 78, 2.0f, 0.9f, Temperament.AGGRESSIVE, MoveStyle.WALK,
            "All legs and long tail, and it knows it. Makes your hair stand on end, fondly.", "whisper_beam", "jolt_jab", "umbrage_spin", "ball_lightning");
        add("zipador", "Zipador", MythType.FROST, Rarity.RARE, 24, 66, 48, 95, 1.8f, 0.9f, Temperament.AGGRESSIVE, MoveStyle.WALK,
            "Circles you twice before deciding. Frosts the grass where it sleeps.", "shiver_wave", "cold_snap", "snowball_toss", "slush_slap", "frost_coat");
        add("vaultstep", "Vaultstep", MythType.SPARK, Rarity.RARE, 18, 60, 46, 95, 1.9f, 1.3f, Temperament.SHY, MoveStyle.WALK,
            "Lean, quick and permanently late. Zips off at the first loud noise.", "thunder_hiccup", "storm_sneeze", "gust_flap", "jolt_jab", "capacitor_nap");
    }
    private static void roster6() {
        add("dartelle", "Dartelle", MythType.FROST, Rarity.RARE, 20, 58, 40, 94, 1.8f, 1.3f, Temperament.NEUTRAL, MoveStyle.WALK,
            "Lean, quick and permanently late. Breathes tiny clouds when it laughs.", "hail_hurl", "snowball_toss", "noggin_bonk", "cold_snap");
        add("dashette", "Dashette", MythType.FLAME, Rarity.RARE, 18, 65, 42, 86, 1.8f, 1.2f, Temperament.AGGRESSIVE, MoveStyle.WALK,
            "Lean, quick and permanently late. Leaves tiny scorch marks on its favourite things.", "flare_gun", "smoulder_nuzzle", "heat_shimmer", "ember_spit");
        add("lungestep", "Lungestep", MythType.SHADE, Rarity.RARE, 22, 62, 46, 95, 1.8f, 1.4f, Temperament.NEUTRAL, MoveStyle.WALK,
            "All legs and long tail, and it knows it. Dims nearby torches by accident.", "whisper_beam", "nightmare_nibble", "puddle_lunge", "umbrage_spin");
        add("galeling", "Galeling", MythType.SHADE, Rarity.COMMON, 13, 42, 30, 72, 2.0f, 0.9f, Temperament.PEACEFUL, MoveStyle.WALK,
            "All legs and long tail, and it knows it. Is always three steps behind its own shadow.", "sulk_slam", "lights_out", "gloom_grab", "shadow_sneeze", "dream_sip");
        add("sprintstep", "Sprintstep", MythType.GALE, Rarity.RARE, 21, 72, 44, 95, 1.9f, 1.2f, Temperament.NEUTRAL, MoveStyle.WALK,
            "Lean, quick and permanently late. Hates standing still in the wind.", "whirl_swipe", "twister_toss", "gust_flap", "cotton_gust");
        add("boundador", "Boundador", MythType.SPARK, Rarity.COMMON, 13, 47, 30, 62, 1.7f, 1.1f, Temperament.CURIOUS, MoveStyle.WALK,
            "Lean, quick and permanently late. Crackles when it is nervous.", "cold_snap", "storm_sneeze", "slither_shock", "thunder_hiccup");
        add("galeette", "Galeette", MythType.GALE, Rarity.RARE, 19, 62, 46, 81, 1.8f, 1.3f, Temperament.SHY, MoveStyle.WALK,
            "Circles you twice before deciding. Rides every breeze it finds.", "cotton_gust", "whirl_swipe", "flutter_bump", "dust_devil", "cloud_cuddle");
        add("ziphare", "Ziphare", MythType.GALE, Rarity.COMMON, 14, 46, 37, 69, 2.0f, 1.3f, Temperament.CURIOUS, MoveStyle.WALK,
            "Circles you twice before deciding. Hates standing still in the wind.", "breeze_burst", "dive_peck", "singe", "feather_dart");
        add("tweetling", "Tweetling", MythType.NORMAL, Rarity.RARE, 24, 61, 57, 89, 1.0f, 1.1f, Temperament.PEACEFUL, MoveStyle.HOP,
            "Hops everywhere out of principle. Collects shiny pebbles and forgets where.", "jolt_jab", "confetti_pop", "tackle", "tantrum");
        add("peeplet", "Peeplet", MythType.FROST, Rarity.COMMON, 16, 45, 41, 67, 0.8f, 0.6f, Temperament.CURIOUS, MoveStyle.HOP,
            "A round bird that has given up on flying gracefully. Collects snowflakes in its fur.", "noodle_slap", "glide_tackle", "hail_hurl", "ruckus");
        add("plucklet", "Plucklet", MythType.FROST, Rarity.RARE, 24, 56, 51, 79, 0.9f, 1.1f, Temperament.SHY, MoveStyle.HOP,
            "A round bird that has given up on flying gracefully. Shivers even in summer.", "noggin_bonk", "snowdrift_slam", "flurry_pop", "sleet_spit");
        add("chirrkin", "Chirrkin", MythType.GALE, Rarity.RARE, 24, 65, 52, 93, 0.9f, 1.1f, Temperament.TERRITORIAL, MoveStyle.HOP,
            "Flaps for emphasis, not lift. Rides every breeze it finds.", "singe", "heat_shimmer", "talon_tap", "wind_whistle", "tuck_and_drift");
        add("pipette", "Pipette", MythType.RADIANT, Rarity.COMMON, 16, 45, 38, 71, 1.0f, 0.9f, Temperament.CURIOUS, MoveStyle.HOP,
            "A round bird that has given up on flying gracefully. Turns evenings into small parades.", "twinkle_spit", "dazzle_dash", "wick_flare", "kindle_rush", "glow_nap");
        add("downwick", "Downwick", MythType.GALE, Rarity.RARE, 24, 55, 54, 83, 0.9f, 0.9f, Temperament.NEUTRAL, MoveStyle.HOP,
            "A round bird that has given up on flying gracefully. Hates standing still in the wind.", "cold_snap", "wind_whistle", "whirl_swipe", "shiver_wave", "tuck_and_drift");
        add("squeaksy", "Squeaksy", MythType.RADIANT, Rarity.COMMON, 18, 44, 40, 70, 0.9f, 1.0f, Temperament.PEACEFUL, MoveStyle.HOP,
            "A round bird that has given up on flying gracefully. Glints whenever someone looks its way.", "ribbon_lash", "prism_pew", "sunburst", "halo_bonk");
        add("trillard", "Trillard", MythType.FLAME, Rarity.UNCOMMON, 20, 57, 51, 75, 0.8f, 0.8f, Temperament.SHY, MoveStyle.HOP,
            "Hops everywhere out of principle. Leaves tiny scorch marks on its favourite things.", "kindle_rush", "wind_whistle", "backdraft", "ember_spit", "hearth_hug");
        add("pluckard", "Pluckard", MythType.FLAME, Rarity.UNCOMMON, 20, 49, 46, 90, 0.9f, 0.7f, Temperament.PEACEFUL, MoveStyle.HOP,
            "Hops everywhere out of principle. Warms cold hands without being asked.", "smoulder_nuzzle", "bonfire_stomp", "confetti_pop", "wax_drip");
        add("peepard", "Peepard", MythType.NORMAL, Rarity.RARE, 21, 55, 55, 86, 0.9f, 1.0f, Temperament.NEUTRAL, MoveStyle.HOP,
            "Flaps for emphasis, not lift. Likes being counted, loudly.", "scuffle", "mega_sneeze", "hot_potato", "confetti_pop");
        add("chirrette", "Chirrette", MythType.NORMAL, Rarity.EPIC, 27, 67, 54, 95, 0.8f, 0.6f, Temperament.SHY, MoveStyle.HOP,
            "A round bird that has given up on flying gracefully. Smells faintly of warm bread.", "pebble_flick", "scuffle", "stink_eye", "ruckus");
        add("clucklet", "Clucklet", MythType.GALE, Rarity.COMMON, 17, 39, 34, 62, 0.9f, 0.7f, Temperament.SHY, MoveStyle.HOP,
            "A round bird that has given up on flying gracefully. Rides every breeze it finds.", "sunburst", "lantern_lob", "wind_whistle", "flutter_bump");
        add("tweetwick", "Tweetwick", MythType.NORMAL, Rarity.COMMON, 19, 47, 43, 67, 0.9f, 0.9f, Temperament.NEUTRAL, MoveStyle.HOP,
            "A round bird that has given up on flying gracefully. Naps in sunbeams and calls it training.", "scuffle", "pebble_flick", "pillow_bonk", "mega_sneeze", "brace_up");
        add("marshley", "Marshley", MythType.SPARK, Rarity.COMMON, 17, 46, 36, 80, 0.8f, 1.6f, Temperament.NEUTRAL, MoveStyle.WALK,
            "Stands on one leg and judges you. Zips off at the first loud noise.", "pop_rocks", "jolt_jab", "arc_flick", "zip_dash", "static_cling");
        add("tallton", "Tallton", MythType.GALE, Rarity.COMMON, 17, 46, 34, 74, 0.8f, 1.7f, Temperament.SHY, MoveStyle.WALK,
            "Stands on one leg and judges you. Rides every breeze it finds.", "feather_dart", "gust_flap", "flutter_bump", "pinfeather_pop", "cloud_cuddle");
        add("tallwick", "Tallwick", MythType.TIDE, Rarity.EPIC, 21, 67, 50, 95, 0.8f, 1.4f, Temperament.SHY, MoveStyle.WALK,
            "Elegant until it sneezes. Always slightly damp, always cheerful.", "pearl_pop", "whirlpool_waltz", "dribble_dunk", "updraft_slam", "tide_nap");
        add("slenderard", "Slenderard", MythType.GROVE, Rarity.UNCOMMON, 18, 55, 38, 74, 0.8f, 1.6f, Temperament.TERRITORIAL, MoveStyle.WALK,
            "Elegant until it sneezes. Naps through spring and wakes for autumn.", "leaf_whap", "gust_flap", "moss_slosh", "updraft_slam");
        add("longard", "Longard", MythType.RADIANT, Rarity.UNCOMMON, 19, 52, 37, 85, 0.8f, 1.8f, Temperament.SHY, MoveStyle.WALK,
            "Elegant until it sneezes. Glints whenever someone looks its way.", "halo_bonk", "sunburst", "gleam_gavotte", "twinkle_spit", "glow_nap");
        add("wadeella", "Wadeella", MythType.RADIANT, Rarity.UNCOMMON, 21, 62, 40, 83, 0.8f, 2.0f, Temperament.SHY, MoveStyle.WALK,
            "Elegant until it sneezes. Turns evenings into small parades.", "halo_bonk", "twinkle_spit", "glitter_spin", "dazzle_dash");
        add("spindlwick", "Spindlwick", MythType.GALE, Rarity.COMMON, 13, 45, 27, 66, 0.8f, 1.5f, Temperament.CURIOUS, MoveStyle.WALK,
            "Elegant until it sneezes. Hates standing still in the wind.", "breeze_burst", "dive_peck", "gust_flap", "feather_dart", "cloud_cuddle");
        add("wadeard", "Wadeard", MythType.SPARK, Rarity.COMMON, 14, 48, 30, 74, 0.8f, 1.5f, Temperament.TERRITORIAL, MoveStyle.WALK,
            "Stands on one leg and judges you. Makes your hair stand on end, fondly.", "sting_tendril", "jolt_jab", "belly_wave", "thunder_hiccup");
        add("slenderton", "Slenderton", MythType.RADIANT, Rarity.RARE, 21, 65, 36, 95, 0.8f, 2.3f, Temperament.CURIOUS, MoveStyle.WALK,
            "Elegant until it sneezes. Throws sparkles when proud.", "ribbon_lash", "storm_sneeze", "lantern_lob", "glitter_spin", "glow_nap");
        add("wadewick", "Wadewick", MythType.RADIANT, Rarity.RARE, 20, 60, 43, 95, 0.8f, 2.3f, Temperament.SHY, MoveStyle.WALK,
            "Stands on one leg and judges you. Throws sparkles when proud.", "gleam_gavotte", "squirt", "ribbon_lash", "sparkle_pop");
        add("stiltley", "Stiltley", MythType.TIDE, Rarity.COMMON, 16, 42, 29, 68, 0.8f, 1.6f, Temperament.NEUTRAL, MoveStyle.WALK,
            "Elegant until it sneezes. Burbles when it is thinking.", "whirl_swipe", "wet_noodle", "splash", "drizzle_burst");
        add("spindlton", "Spindlton", MythType.GALE, Rarity.COMMON, 13, 47, 29, 69, 0.8f, 1.5f, Temperament.PEACEFUL, MoveStyle.WALK,
            "Stalks about on legs that are mostly legs. Rides every breeze it finds.", "gust_flap", "wind_whistle", "feather_dart", "flutter_bump");
        add("spindlora", "Spindlora", MythType.GROVE, Rarity.UNCOMMON, 19, 51, 37, 92, 0.8f, 1.3f, Temperament.NEUTRAL, MoveStyle.WALK,
            "Stalks about on legs that are mostly legs. Naps through spring and wakes for autumn.", "leaf_whap", "spore_sprinkle", "talon_tap", "sunbeam_sip", "bark_up");
        add("hissard", "Hissard", MythType.SHADE, Rarity.RARE, 22, 82, 42, 81, 1.9f, 0.4f, Temperament.AGGRESSIVE, MoveStyle.SCUTTLE,
            "A scarf with a bad attitude. Sulks in the dark and giggles when found.", "storm_sneeze", "gloom_grab", "nightmare_nibble", "shock_waltz", "wisp_away");
        add("coilette", "Coilette", MythType.SHADE, Rarity.COMMON, 15, 59, 35, 57, 2.0f, 0.4f, Temperament.NEUTRAL, MoveStyle.SCUTTLE,
            "Pours itself across the ground. Prefers the second row of anything.", "gas_giggle", "pounce_in_dark", "slime_stomp", "whisper_beam", "wisp_away");
        add("hissling", "Hissling", MythType.SHADE, Rarity.COMMON, 17, 50, 32, 64, 1.9f, 0.6f, Temperament.SHY, MoveStyle.SCUTTLE,
            "Moves in an S and thinks in a Z. Sulks in the dark and giggles when found.", "boo_stomp", "pounce_in_dark", "wick_flare", "shadow_sneeze", "dream_sip");
        add("zigette", "Zigette", MythType.TIDE, Rarity.COMMON, 15, 56, 40, 60, 2.0f, 0.6f, Temperament.CURIOUS, MoveStyle.SCUTTLE,
            "Moves in an S and thinks in a Z. Follows puddles like they are friends.", "brine_bolt", "squirt", "drizzle_burst", "dribble_dunk", "bubble_mend");
        add("slithora", "Slithora", MythType.SPARK, Rarity.RARE, 18, 75, 47, 79, 2.0f, 0.7f, Temperament.TERRITORIAL, MoveStyle.SCUTTLE,
            "A scarf with a bad attitude. Zips off at the first loud noise.", "zap", "lights_out", "shock_waltz", "static_nip", "static_cling");
        add("scarfwyrm", "Scarfwyrm", MythType.TIDE, Rarity.COMMON, 14, 53, 26, 59, 2.0f, 0.4f, Temperament.NEUTRAL, MoveStyle.SCUTTLE,
            "Pours itself across the ground. Follows puddles like they are friends.", "wet_noodle", "gas_giggle", "whirlpool_waltz", "ink_blot", "kelp_cloak");
        add("slinkous", "Slinkous", MythType.VENOM, Rarity.UNCOMMON, 16, 58, 34, 67, 1.9f, 0.4f, Temperament.AGGRESSIVE, MoveStyle.SCUTTLE,
            "A scarf with a bad attitude. Leaves a faint green shimmer on the ground.", "gas_giggle", "tail_prick", "fever_gaze", "thorn_toss");
        add("vipora", "Vipora", MythType.SHADE, Rarity.RARE, 18, 72, 42, 75, 2.0f, 0.6f, Temperament.NEUTRAL, MoveStyle.SCUTTLE,
            "Moves in an S and thinks in a Z. Dims nearby torches by accident.", "puddle_lunge", "sulk_slam", "umbrage_spin", "whisper_beam");
        add("zigwyrm", "Zigwyrm", MythType.VENOM, Rarity.EPIC, 20, 85, 47, 86, 1.9f, 0.6f, Temperament.TERRITORIAL, MoveStyle.SCUTTLE,
            "Pours itself across the ground. Sulks when its tricks do not work.", "nibble_nip", "lights_out", "gloom_slick", "toxic_spit", "rubbery_hide");
        add("coilling", "Coilling", MythType.FLAME, Rarity.UNCOMMON, 18, 68, 38, 82, 2.0f, 0.6f, Temperament.TERRITORIAL, MoveStyle.SCUTTLE,
            "Moves in an S and thinks in a Z. Warms cold hands without being asked.", "sunbeam_sip", "fireball_burp", "tangle_stomp", "kindle_rush");
        add("coilora", "Coilora", MythType.VENOM, Rarity.EPIC, 22, 79, 49, 95, 2.0f, 0.6f, Temperament.AGGRESSIVE, MoveStyle.SCUTTLE,
            "Moves in an S and thinks in a Z. Not as dangerous as it pretends.", "spore_burst", "fever_gaze", "gooey_grab", "mist_mutter", "rubbery_hide");
        add("coilex", "Coilex", MythType.FLAME, Rarity.COMMON, 15, 52, 31, 60, 2.0f, 0.6f, Temperament.NEUTRAL, MoveStyle.SCUTTLE,
            "Moves in an S and thinks in a Z. Hums softly while it glows.", "flare_gun", "wick_flare", "heat_shimmer", "kindle_rush", "stoke");
        add("zigous", "Zigous", MythType.VENOM, Rarity.EPIC, 24, 81, 48, 91, 1.9f, 0.4f, Temperament.AGGRESSIVE, MoveStyle.SCUTTLE,
            "Pours itself across the ground. Is proud of its own smell.", "lights_out", "umbrage_spin", "gooey_grab", "fever_gaze", "rubbery_hide");
        add("fuzzling", "Fuzzling", MythType.VENOM, Rarity.UNCOMMON, 30, 48, 60, 57, 1.6f, 0.4f, Temperament.PEACEFUL, MoveStyle.SCUTTLE,
            "Dreams of being something with wings. Leaves a faint green shimmer on the ground.", "spore_burst", "nibble_nip", "gooey_grab", "toxic_spit", "sleep_it_off");
        add("segmlet", "Segmlet", MythType.VENOM, Rarity.EPIC, 37, 69, 82, 71, 2.0f, 0.8f, Temperament.PEACEFUL, MoveStyle.SCUTTLE,
            "Dreams of being something with wings. Not as dangerous as it pretends.", "tail_prick", "slime_stomp", "nibble_nip", "mist_mutter");
        add("silkington", "Silkington", MythType.GROVE, Rarity.COMMON, 23, 41, 53, 44, 1.6f, 0.4f, Temperament.AGGRESSIVE, MoveStyle.SCUTTLE,
            "A stack of fuzzy segments marching in step. Smells of rain on leaves.", "pounce_and_pout", "sprout_ram", "tangle_stomp", "moss_slosh", "bark_up");
        add("munchkin", "Munchkin", MythType.GROVE, Rarity.EPIC, 39, 58, 77, 67, 2.0f, 0.4f, Temperament.TERRITORIAL, MoveStyle.SCUTTLE,
            "Eats, naps, eats again, repeats. Smells of rain on leaves.", "sprout_ram", "pollen_puff", "petal_storm", "root_slam");
        add("crawlkin", "Crawlkin", MythType.GROVE, Rarity.COMMON, 25, 45, 57, 44, 1.6f, 0.6f, Temperament.PEACEFUL, MoveStyle.SCUTTLE,
            "Eats, naps, eats again, repeats. Sprouts something new every morning.", "tangle_stomp", "pustule_pop", "moss_slosh", "sprout_ram");
        add("gorgola", "Gorgola", MythType.VENOM, Rarity.UNCOMMON, 25, 46, 64, 45, 2.0f, 0.8f, Temperament.PEACEFUL, MoveStyle.SCUTTLE,
            "A stack of fuzzy segments marching in step. Leaves a faint green shimmer on the ground.", "fever_gaze", "pustule_pop", "toxic_spit", "pounce_and_pout", "sleep_it_off");
        add("segmworth", "Segmworth", MythType.GALE, Rarity.UNCOMMON, 28, 49, 58, 51, 2.0f, 0.8f, Temperament.PEACEFUL, MoveStyle.SCUTTLE,
            "A stack of fuzzy segments marching in step. Leaves a swirl of leaves behind.", "cotton_gust", "breeze_burst", "bramble_hug", "dive_peck", "cloud_cuddle");
        add("crawllet", "Crawllet", MythType.VENOM, Rarity.COMMON, 25, 40, 48, 43, 2.0f, 0.7f, Temperament.CURIOUS, MoveStyle.SCUTTLE,
            "Eats, naps, eats again, repeats. Leaves a faint green shimmer on the ground.", "slime_stomp", "gooey_grab", "pustule_pop", "mist_mutter");
        add("silkling", "Silkling", MythType.NORMAL, Rarity.UNCOMMON, 30, 51, 55, 49, 1.6f, 0.8f, Temperament.PEACEFUL, MoveStyle.SCUTTLE,
            "A stack of fuzzy segments marching in step. Likes being counted, loudly.", "tantrum", "spit_wad", "ruckus", "belly_flop");
        add("wrigglby", "Wrigglby", MythType.RADIANT, Rarity.COMMON, 26, 41, 56, 44, 2.0f, 0.6f, Temperament.PEACEFUL, MoveStyle.SCUTTLE,
            "Eats, naps, eats again, repeats. Turns evenings into small parades.", "dazzle_dash", "glitter_spin", "lantern_lob", "sunburst", "glow_nap");
        add("gorglet", "Gorglet", MythType.GROVE, Rarity.UNCOMMON, 29, 49, 61, 47, 2.0f, 0.8f, Temperament.NEUTRAL, MoveStyle.SCUTTLE,
            "Eats, naps, eats again, repeats. Tends moss on its own back.", "pollen_puff", "pustule_pop", "gas_giggle", "creeper_trip", "bark_up");
        add("silkkin", "Silkkin", MythType.RADIANT, Rarity.COMMON, 29, 47, 51, 50, 2.0f, 0.4f, Temperament.CURIOUS, MoveStyle.SCUTTLE,
            "Eats, naps, eats again, repeats. Throws sparkles when proud.", "glint_nudge", "glitter_spin", "dazzle_dash", "twinkle_spit");
        add("chompby", "Chompby", MythType.NORMAL, Rarity.UNCOMMON, 26, 46, 59, 57, 2.0f, 0.4f, Temperament.AGGRESSIVE, MoveStyle.SCUTTLE,
            "Eats, naps, eats again, repeats. Collects shiny pebbles and forgets where.", "noodle_slap", "tantrum", "ruckus", "pebble_flick");
        add("brinekin", "Brinekin", MythType.FROST, Rarity.RARE, 28, 62, 54, 78, 0.9f, 1.5f, Temperament.CURIOUS, MoveStyle.WADDLE,
            "A fish that left the water and kept the attitude. Frosts the grass where it sleeps.", "icicle_poke", "snowdrift_slam", "cold_snap", "hail_hurl", "hibernate_hum");
        add("gilllet", "Gilllet", MythType.SPARK, Rarity.UNCOMMON, 21, 52, 43, 61, 1.0f, 1.1f, Temperament.SHY, MoveStyle.WADDLE,
            "A fish that left the water and kept the attitude. Zips off at the first loud noise.", "zap", "arc_flick", "storm_sneeze", "jolt_jab");
        add("brineard", "Brineard", MythType.SPARK, Rarity.RARE, 29, 63, 61, 74, 1.0f, 1.4f, Temperament.SHY, MoveStyle.WADDLE,
            "Gasps dramatically but never actually suffers. Zips off at the first loud noise.", "fizzle_bolt", "storm_sneeze", "squirt", "zip_dash");
        add("scalelet", "Scalelet", MythType.VENOM, Rarity.EPIC, 27, 69, 73, 77, 1.1f, 1.4f, Temperament.TERRITORIAL, MoveStyle.WADDLE,
            "A fish that left the water and kept the attitude. Is proud of its own smell.", "boo_stomp", "pounce_and_pout", "drool_dart", "umbrage_spin", "rubbery_hide");
        add("koiette", "Koiette", MythType.VENOM, Rarity.UNCOMMON, 21, 65, 53, 66, 1.1f, 1.4f, Temperament.SHY, MoveStyle.WADDLE,
            "Flops purposefully on two small legs. Leaves a faint green shimmer on the ground.", "gooey_grab", "whisper_beam", "mist_mutter", "gas_giggle", "sleep_it_off");
        add("troutlet", "Troutlet", MythType.SPARK, Rarity.COMMON, 19, 49, 47, 60, 1.1f, 1.1f, Temperament.NEUTRAL, MoveStyle.WADDLE,
            "Flops purposefully on two small legs. Can never stay quiet for long.", "zap", "pop_rocks", "zip_dash", "icicle_poke", "static_cling");
        add("brineette", "Brineette", MythType.FROST, Rarity.RARE, 24, 57, 57, 72, 1.0f, 1.1f, Temperament.CURIOUS, MoveStyle.WADDLE,
            "A fish that left the water and kept the attitude. Shivers even in summer.", "slush_slap", "toxic_spit", "snowball_toss", "cold_snap");
        add("koiley", "Koiley", MythType.TIDE, Rarity.UNCOMMON, 21, 54, 53, 65, 1.1f, 1.4f, Temperament.CURIOUS, MoveStyle.WADDLE,
            "Gasps dramatically but never actually suffers. Always slightly damp, always cheerful.", "drizzle_burst", "slush_slap", "splash", "dribble_dunk");
        add("koiard", "Koiard", MythType.VENOM, Rarity.EPIC, 28, 75, 65, 90, 1.1f, 1.6f, Temperament.TERRITORIAL, MoveStyle.WADDLE,
            "Flops purposefully on two small legs. Not as dangerous as it pretends.", "umbrage_spin", "gooey_grab", "drool_dart", "slime_stomp", "rubbery_hide");
        add("bassington", "Bassington", MythType.VENOM, Rarity.EPIC, 26, 62, 69, 81, 0.8f, 1.2f, Temperament.TERRITORIAL, MoveStyle.WADDLE,
            "Flops purposefully on two small legs. Sulks when its tricks do not work.", "slime_stomp", "nibble_nip", "gooey_grab", "barb_barrage");
        add("finington", "Finington", MythType.FROST, Rarity.RARE, 28, 71, 61, 78, 1.1f, 1.4f, Temperament.SHY, MoveStyle.WADDLE,
            "A fish that left the water and kept the attitude. Breathes tiny clouds when it laughs.", "flurry_pop", "icicle_poke", "snowdrift_slam", "snowball_toss");
        add("gillington", "Gillington", MythType.SHADE, Rarity.UNCOMMON, 26, 58, 58, 58, 1.0f, 1.3f, Temperament.TERRITORIAL, MoveStyle.WADDLE,
            "Flops purposefully on two small legs. Sulks in the dark and giggles when found.", "whisper_beam", "whirlpool_waltz", "pounce_in_dark", "sting_tendril");
        add("perchlet", "Perchlet", MythType.VENOM, Rarity.UNCOMMON, 22, 56, 56, 58, 1.1f, 1.4f, Temperament.NEUTRAL, MoveStyle.WADDLE,
            "Gasps dramatically but never actually suffers. Not as dangerous as it pretends.", "barb_barrage", "pounce_and_pout", "nibble_nip", "gas_giggle", "rubbery_hide");
        add("tendrina", "Tendrina", MythType.FROST, Rarity.RARE, 23, 65, 46, 88, 0.7f, 1.3f, Temperament.CURIOUS, MoveStyle.FLOAT,
            "Glows when it is happy and when it is not. Frosts the grass where it sleeps.", "flurry_pop", "shiver_wave", "glide_tackle", "snowball_toss", "hibernate_hum");
        add("gloamula", "Gloamula", MythType.FROST, Rarity.COMMON, 19, 48, 30, 66, 0.7f, 1.2f, Temperament.NEUTRAL, MoveStyle.FLOAT,
            "Glows when it is happy and when it is not. Collects snowflakes in its fur.", "glide_tackle", "hail_hurl", "halo_bonk", "sunburst", "frost_coat");
        add("swishcap", "Swishcap", MythType.TIDE, Rarity.COMMON, 19, 52, 31, 60, 0.7f, 1.4f, Temperament.PEACEFUL, MoveStyle.FLOAT,
            "Drifts as if the air were slow water. Always slightly damp, always cheerful.", "shiver_wave", "bubble_barge", "noggin_bonk", "pearl_pop", "tide_nap");
        add("gelabel", "Gelabel", MythType.TIDE, Rarity.EPIC, 26, 71, 53, 89, 0.6f, 1.2f, Temperament.CURIOUS, MoveStyle.FLOAT,
            "Glows when it is happy and when it is not. Always slightly damp, always cheerful.", "whirlpool_waltz", "wet_noodle", "splash", "prism_pew", "bubble_mend");
        add("pulseette", "Pulseette", MythType.SPARK, Rarity.RARE, 23, 68, 42, 77, 0.8f, 1.4f, Temperament.CURIOUS, MoveStyle.FLOAT,
            "Drifts as if the air were slow water. Can never stay quiet for long.", "thunder_hiccup", "tail_prick", "spore_burst", "slither_shock", "capacitor_nap");
        add("bellabel", "Bellabel", MythType.FROST, Rarity.RARE, 26, 61, 45, 85, 0.5f, 1.2f, Temperament.SHY, MoveStyle.FLOAT,
            "Drifts as if the air were slow water. Shivers even in summer.", "wet_noodle", "flurry_pop", "cold_snap", "noggin_bonk", "hibernate_hum");
        add("swishling", "Swishling", MythType.SPARK, Rarity.UNCOMMON, 21, 60, 37, 67, 0.6f, 1.2f, Temperament.PEACEFUL, MoveStyle.FLOAT,
            "Glows when it is happy and when it is not. Zips off at the first loud noise.", "zip_dash", "shock_waltz", "jolt_jab", "thunder_hiccup");
        add("wibbina", "Wibbina", MythType.SHADE, Rarity.UNCOMMON, 25, 63, 42, 73, 0.6f, 1.1f, Temperament.NEUTRAL, MoveStyle.FLOAT,
            "A bell of jelly trailing ribbons. Sulks in the dark and giggles when found.", "shadow_sneeze", "gloom_slick", "creep_nibble", "umbrage_spin");
        add("pulseabel", "Pulseabel", MythType.RADIANT, Rarity.COMMON, 19, 46, 37, 59, 0.7f, 1.2f, Temperament.CURIOUS, MoveStyle.FLOAT,
            "Drifts as if the air were slow water. Throws sparkles when proud.", "lights_out", "dazzle_dash", "sulk_slam", "twinkle_spit", "glow_nap");
        add("wibbling", "Wibbling", MythType.SPARK, Rarity.COMMON, 19, 57, 31, 70, 0.5f, 1.2f, Temperament.PEACEFUL, MoveStyle.FLOAT,
            "Drifts as if the air were slow water. Zips off at the first loud noise.", "storm_sneeze", "zip_dash", "pearl_pop", "zap");
        add("wibbabel", "Wibbabel", MythType.VENOM, Rarity.COMMON, 16, 40, 32, 62, 0.7f, 0.9f, Temperament.CURIOUS, MoveStyle.FLOAT,
            "Glows when it is happy and when it is not. Not as dangerous as it pretends.", "mist_mutter", "gooey_grab", "tail_prick", "spore_burst");
        add("bellcap", "Bellcap", MythType.VENOM, Rarity.COMMON, 20, 48, 33, 71, 0.7f, 1.4f, Temperament.PEACEFUL, MoveStyle.FLOAT,
            "Drifts as if the air were slow water. Sulks when its tricks do not work.", "cold_snap", "drool_dart", "gooey_grab", "shiver_wave");
        add("floatabel", "Floatabel", MythType.SPARK, Rarity.UNCOMMON, 22, 55, 32, 74, 0.7f, 1.2f, Temperament.AGGRESSIVE, MoveStyle.FLOAT,
            "A bell of jelly trailing ribbons. Crackles when it is nervous.", "pop_rocks", "zip_dash", "static_nip", "arc_flick");
        add("spookette", "Spookette", MythType.SHADE, Rarity.COMMON, 16, 54, 25, 69, 0.7f, 1.5f, Temperament.TERRITORIAL, MoveStyle.FLOAT,
            "Hovers just out of reach, giggling. Is always three steps behind its own shadow.", "hot_potato", "gloom_slick", "gloom_grab", "wick_flare");
        add("hollowick", "Hollowick", MythType.FROST, Rarity.COMMON, 18, 55, 28, 76, 0.7f, 1.5f, Temperament.TERRITORIAL, MoveStyle.FLOAT,
            "Hovers just out of reach, giggling. Breathes tiny clouds when it laughs.", "snowball_toss", "slush_slap", "lights_out", "umbrage_spin", "frost_coat");
        add("gloamling", "Gloamling", MythType.SHADE, Rarity.COMMON, 15, 55, 25, 66, 0.7f, 1.0f, Temperament.NEUTRAL, MoveStyle.FLOAT,
            "Hovers just out of reach, giggling. Dims nearby torches by accident.", "gloom_grab", "dusk_spit", "pounce_in_dark", "boo_stomp");
        add("shiversy", "Shiversy", MythType.NORMAL, Rarity.COMMON, 14, 52, 28, 69, 0.8f, 1.4f, Temperament.NEUTRAL, MoveStyle.FLOAT,
            "Half a sheet and half a secret. Smells faintly of warm bread.", "ruckus", "tantrum", "pebble_flick", "scuffle", "brace_up");
    }
    private static void roster7() {
        add("whisperra", "Whisperra", MythType.RADIANT, Rarity.COMMON, 18, 56, 31, 72, 0.7f, 1.4f, Temperament.NEUTRAL, MoveStyle.FLOAT,
            "Passes through rooms and apologises to nobody. Throws sparkles when proud.", "ribbon_lash", "flurry_pop", "sunburst", "prism_pew");
        add("paleulum", "Paleulum", MythType.FLAME, Rarity.COMMON, 15, 52, 31, 70, 0.7f, 1.3f, Temperament.CURIOUS, MoveStyle.FLOAT,
            "Hovers just out of reach, giggling. Warms cold hands without being asked.", "bonfire_stomp", "singe", "ash_fling", "dazzle_dash", "hearth_hug");
        add("booington", "Booington", MythType.FROST, Rarity.RARE, 23, 82, 43, 91, 0.5f, 1.5f, Temperament.NEUTRAL, MoveStyle.FLOAT,
            "Passes through rooms and apologises to nobody. Collects snowflakes in its fur.", "umbrage_spin", "frost_breath", "lights_out", "glide_tackle", "frost_coat");
        add("hauntulum", "Hauntulum", MythType.SHADE, Rarity.RARE, 21, 70, 36, 94, 0.5f, 1.6f, Temperament.NEUTRAL, MoveStyle.FLOAT,
            "Passes through rooms and apologises to nobody. Dims nearby torches by accident.", "boo_stomp", "gloom_slick", "umbrage_spin", "creep_nibble", "wisp_away");
        add("shiverette", "Shiverette", MythType.RADIANT, Rarity.RARE, 19, 72, 41, 95, 0.5f, 1.3f, Temperament.PEACEFUL, MoveStyle.FLOAT,
            "Hovers just out of reach, giggling. Makes a faint bell sound when it hops.", "ribbon_lash", "prism_pew", "sunburst", "glitter_spin");
        add("palewick", "Palewick", MythType.SHADE, Rarity.COMMON, 14, 48, 28, 69, 0.7f, 1.4f, Temperament.TERRITORIAL, MoveStyle.FLOAT,
            "Half a sheet and half a secret. Prefers the second row of anything.", "boo_stomp", "whisper_beam", "puddle_lunge", "lights_out");
        add("murmette", "Murmette", MythType.FLAME, Rarity.COMMON, 15, 49, 31, 73, 0.7f, 1.1f, Temperament.NEUTRAL, MoveStyle.FLOAT,
            "Hovers just out of reach, giggling. Leaves tiny scorch marks on its favourite things.", "heat_shimmer", "ember_spit", "smoulder_nuzzle", "wax_drip");
        add("vaporwick", "Vaporwick", MythType.SHADE, Rarity.UNCOMMON, 16, 56, 29, 84, 0.7f, 1.2f, Temperament.NEUTRAL, MoveStyle.FLOAT,
            "Passes through rooms and apologises to nobody. Prefers the second row of anything.", "ribbon_lash", "puddle_lunge", "shadow_sneeze", "umbrage_spin");
        add("whisperette", "Whisperette", MythType.NORMAL, Rarity.UNCOMMON, 19, 58, 31, 92, 0.7f, 1.4f, Temperament.PEACEFUL, MoveStyle.FLOAT,
            "Hovers just out of reach, giggling. Smells faintly of warm bread.", "flurry_pop", "ruckus", "noodle_slap", "stink_eye", "snack_break");
        add("glimer", "Glimer", MythType.GALE, Rarity.EPIC, 18, 61, 44, 95, 1.1f, 0.9f, Temperament.PEACEFUL, MoveStyle.FLOAT,
            "Four wings, zero sense of direction. Leaves a swirl of leaves behind.", "cotton_gust", "talon_tap", "dive_peck", "breeze_burst", "cloud_cuddle");
        add("buzzkin", "Buzzkin", MythType.FLAME, Rarity.RARE, 20, 58, 42, 95, 0.9f, 0.9f, Temperament.NEUTRAL, MoveStyle.FLOAT,
            "Hums a tune it forgot the end of. Hums softly while it glows.", "hot_potato", "heat_shimmer", "kindle_rush", "wax_drip", "stoke");
        add("humle", "Humle", MythType.GALE, Rarity.RARE, 18, 51, 36, 95, 1.2f, 0.6f, Temperament.CURIOUS, MoveStyle.FLOAT,
            "Hums a tune it forgot the end of. Rides every breeze it finds.", "cotton_gust", "sprout_ram", "talon_tap", "breeze_burst", "cloud_cuddle");
        add("whirrfly", "Whirrfly", MythType.SPARK, Rarity.COMMON, 15, 46, 31, 79, 1.2f, 0.6f, Temperament.AGGRESSIVE, MoveStyle.FLOAT,
            "Hums a tune it forgot the end of. Can never stay quiet for long.", "static_nip", "storm_sneeze", "zap", "ball_lightning", "static_cling");
        add("thrumbug", "Thrumbug", MythType.VENOM, Rarity.COMMON, 13, 43, 33, 84, 0.9f, 0.6f, Temperament.PEACEFUL, MoveStyle.FLOAT,
            "Buzzes in lazy circles around nothing. Leaves a faint green shimmer on the ground.", "tail_prick", "mist_mutter", "spore_burst", "nibble_nip");
        add("bumbler", "Bumbler", MythType.GALE, Rarity.UNCOMMON, 18, 53, 35, 95, 1.1f, 1.0f, Temperament.NEUTRAL, MoveStyle.FLOAT,
            "Four wings, zero sense of direction. Whistles a tune it made up.", "talon_tap", "updraft_slam", "smoulder_nuzzle", "feather_dart");
        add("bumblzy", "Bumblzy", MythType.RADIANT, Rarity.UNCOMMON, 14, 47, 36, 84, 1.3f, 0.7f, Temperament.AGGRESSIVE, MoveStyle.FLOAT,
            "Buzzes in lazy circles around nothing. Turns evenings into small parades.", "gooey_grab", "sparkle_pop", "glitter_spin", "halo_bonk");
        add("glimle", "Glimle", MythType.SPARK, Rarity.COMMON, 12, 44, 29, 78, 1.2f, 1.1f, Temperament.NEUTRAL, MoveStyle.FLOAT,
            "Buzzes in lazy circles around nothing. Makes your hair stand on end, fondly.", "jolt_jab", "pop_rocks", "static_nip", "fizzle_bolt");
        add("zingette", "Zingette", MythType.GALE, Rarity.UNCOMMON, 15, 47, 32, 84, 1.2f, 1.0f, Temperament.PEACEFUL, MoveStyle.FLOAT,
            "Four wings, zero sense of direction. Rides every breeze it finds.", "twister_toss", "talon_tap", "pop_rocks", "gust_flap");
        add("thrumette", "Thrumette", MythType.GROVE, Rarity.UNCOMMON, 13, 47, 37, 83, 1.1f, 0.9f, Temperament.CURIOUS, MoveStyle.FLOAT,
            "Four wings, zero sense of direction. Naps through spring and wakes for autumn.", "lantern_lob", "pollen_puff", "bramble_hug", "root_slam", "photosynth_nap");
        add("bumblle", "Bumblle", MythType.GROVE, Rarity.UNCOMMON, 15, 47, 39, 89, 1.3f, 0.7f, Temperament.CURIOUS, MoveStyle.FLOAT,
            "Four wings, zero sense of direction. Smells of rain on leaves.", "leaf_whap", "slime_stomp", "thorn_toss", "gas_giggle");
        add("humette", "Humette", MythType.SPARK, Rarity.EPIC, 22, 65, 49, 95, 0.9f, 0.9f, Temperament.CURIOUS, MoveStyle.FLOAT,
            "Four wings, zero sense of direction. Crackles when it is nervous.", "thunder_hiccup", "jolt_jab", "zap", "pop_rocks");
        add("skeeter", "Skeeter", MythType.GROVE, Rarity.COMMON, 14, 51, 32, 76, 0.9f, 0.9f, Temperament.AGGRESSIVE, MoveStyle.FLOAT,
            "Buzzes in lazy circles around nothing. Sprouts something new every morning.", "root_slam", "sunbeam_sip", "branch_swat", "nibble_nip");
        add("eightwick", "Eightwick", MythType.VENOM, Rarity.EPIC, 22, 72, 54, 95, 0.5f, 1.0f, Temperament.CURIOUS, MoveStyle.SCUTTLE,
            "Ticks along on tiptoe, thinking hard. Not as dangerous as it pretends.", "sulk_slam", "fever_gaze", "pounce_and_pout", "boo_stomp");
        add("tanglster", "Tanglster", MythType.VENOM, Rarity.RARE, 23, 79, 49, 85, 0.5f, 1.0f, Temperament.TERRITORIAL, MoveStyle.SCUTTLE,
            "Ticks along on tiptoe, thinking hard. Is proud of its own smell.", "nibble_nip", "mist_mutter", "gearbox_grind", "pressure_release", "rubbery_hide");
        add("creepster", "Creepster", MythType.GEAR, Rarity.RARE, 21, 63, 44, 81, 0.5f, 1.0f, Temperament.SHY, MoveStyle.SCUTTLE,
            "Ticks along on tiptoe, thinking hard. Oils itself with berry juice.", "rev_and_ram", "rivet_rattle", "sprocket_snap", "clatter_clap");
        add("creepby", "Creepby", MythType.FROST, Rarity.UNCOMMON, 16, 57, 44, 64, 0.9f, 1.0f, Temperament.TERRITORIAL, MoveStyle.SCUTTLE,
            "Ticks along on tiptoe, thinking hard. Frosts the grass where it sleeps.", "snowball_toss", "snowdrift_slam", "gearbox_grind", "icicle_poke");
        add("eightby", "Eightby", MythType.GROVE, Rarity.RARE, 19, 73, 49, 86, 0.4f, 1.1f, Temperament.AGGRESSIVE, MoveStyle.SCUTTLE,
            "Watches from corners, mostly out of shyness. Naps through spring and wakes for autumn.", "sprout_ram", "thorn_toss", "petal_storm", "chain_flail");
        add("tanglkin", "Tanglkin", MythType.GROVE, Rarity.UNCOMMON, 17, 66, 43, 63, 0.5f, 0.7f, Temperament.AGGRESSIVE, MoveStyle.SCUTTLE,
            "Ticks along on tiptoe, thinking hard. Smells of rain on leaves.", "sunbeam_sip", "root_slam", "branch_swat", "tangle_stomp", "bark_up");
        add("silkola", "Silkola", MythType.VENOM, Rarity.COMMON, 15, 51, 39, 71, 0.5f, 0.7f, Temperament.AGGRESSIVE, MoveStyle.SCUTTLE,
            "Eight legs and a plan for each of them. Leaves a faint green shimmer on the ground.", "toxic_spit", "gas_giggle", "gooey_grab", "pounce_and_pout");
        add("tanglola", "Tanglola", MythType.GEAR, Rarity.UNCOMMON, 18, 52, 41, 72, 0.5f, 0.7f, Temperament.TERRITORIAL, MoveStyle.SCUTTLE,
            "Watches from corners, mostly out of shyness. Ticks softly while it thinks.", "chain_flail", "pustule_pop", "pounce_and_pout", "rivet_rattle");
        add("danglkin", "Danglkin", MythType.SHADE, Rarity.UNCOMMON, 20, 61, 41, 70, 0.5f, 1.0f, Temperament.TERRITORIAL, MoveStyle.SCUTTLE,
            "Ticks along on tiptoe, thinking hard. Prefers the second row of anything.", "lights_out", "gas_giggle", "pounce_in_dark", "shadow_sneeze", "wisp_away");
        add("tanglling", "Tanglling", MythType.FROST, Rarity.RARE, 19, 68, 49, 80, 0.5f, 0.8f, Temperament.TERRITORIAL, MoveStyle.SCUTTLE,
            "Eight legs and a plan for each of them. Frosts the grass where it sleeps.", "snowball_toss", "cold_snap", "tail_prick", "glide_tackle", "frost_coat");
        add("weavwick", "Weavwick", MythType.GROVE, Rarity.COMMON, 16, 58, 41, 63, 0.9f, 1.0f, Temperament.AGGRESSIVE, MoveStyle.SCUTTLE,
            "Eight legs and a plan for each of them. Sprouts something new every morning.", "spore_sprinkle", "branch_swat", "root_slam", "seed_spit");
        add("lurkby", "Lurkby", MythType.SHADE, Rarity.COMMON, 16, 52, 44, 66, 0.5f, 0.7f, Temperament.NEUTRAL, MoveStyle.SCUTTLE,
            "Watches from corners, mostly out of shyness. Sulks in the dark and giggles when found.", "piston_punch", "creep_nibble", "pressure_release", "shadow_sneeze", "wisp_away");
        add("eightster", "Eightster", MythType.GROVE, Rarity.COMMON, 17, 60, 41, 57, 0.5f, 0.7f, Temperament.SHY, MoveStyle.SCUTTLE,
            "Ticks along on tiptoe, thinking hard. Naps through spring and wakes for autumn.", "petal_storm", "pressure_release", "pollen_puff", "vine_lash");
        add("tidelet", "Tidelet", MythType.GEAR, Rarity.UNCOMMON, 22, 71, 76, 27, 1.4f, 0.9f, Temperament.NEUTRAL, MoveStyle.SCUTTLE,
            "Sidesteps through trouble claws first. Ticks softly while it thinks.", "sprocket_snap", "clatter_clap", "rivet_rattle", "ink_blot");
        add("barnlet", "Barnlet", MythType.GEAR, Rarity.COMMON, 21, 59, 69, 27, 1.4f, 1.0f, Temperament.AGGRESSIVE, MoveStyle.SCUTTLE,
            "A tiny fortress with opinions. Oils itself with berry juice.", "smoulder_nuzzle", "chain_flail", "pressure_release", "steam_squeak");
        add("pincerington", "Pincerington", MythType.FLAME, Rarity.COMMON, 16, 57, 60, 23, 1.5f, 1.0f, Temperament.NEUTRAL, MoveStyle.SCUTTLE,
            "Sidesteps through trouble claws first. Warms cold hands without being asked.", "backdraft", "ash_fling", "hot_potato", "heat_shimmer");
        add("clackot", "Clackot", MythType.GEAR, Rarity.RARE, 27, 80, 90, 33, 1.4f, 0.9f, Temperament.TERRITORIAL, MoveStyle.SCUTTLE,
            "Waves both pincers at everything. Never loses a screw, just misplaces it.", "gearbox_grind", "cog_catapult", "sprocket_snap", "pressure_release", "clank_guard");
        add("pincerlet", "Pincerlet", MythType.GEAR, Rarity.UNCOMMON, 20, 71, 73, 25, 1.5f, 0.9f, Temperament.TERRITORIAL, MoveStyle.SCUTTLE,
            "Sidesteps through trouble claws first. Never loses a screw, just misplaces it.", "pressure_release", "dribble_dunk", "piston_punch", "steam_squeak");
        add("scuttlard", "Scuttlard", MythType.GEAR, Rarity.EPIC, 28, 92, 95, 37, 1.4f, 0.9f, Temperament.NEUTRAL, MoveStyle.SCUTTLE,
            "Waves both pincers at everything. Oils itself with berry juice.", "chain_flail", "hot_potato", "pressure_release", "cog_catapult");
        add("sidllet", "Sidllet", MythType.FLAME, Rarity.EPIC, 32, 95, 93, 33, 1.5f, 1.0f, Temperament.TERRITORIAL, MoveStyle.SCUTTLE,
            "Sidesteps through trouble claws first. Hums softly while it glows.", "hot_potato", "kindle_rush", "fireball_burp", "bonfire_stomp", "stoke");
        add("pinchard", "Pinchard", MythType.FROST, Rarity.COMMON, 20, 56, 67, 28, 1.5f, 0.9f, Temperament.NEUTRAL, MoveStyle.SCUTTLE,
            "Sidesteps through trouble claws first. Shivers even in summer.", "quarry_quake", "hail_hurl", "crumble_cannon", "slush_slap", "frost_coat");
        add("brackot", "Brackot", MythType.TIDE, Rarity.UNCOMMON, 24, 68, 78, 30, 1.5f, 0.9f, Temperament.NEUTRAL, MoveStyle.SCUTTLE,
            "A tiny fortress with opinions. Follows puddles like they are friends.", "brine_bolt", "fin_flick", "noggin_bonk", "shiver_wave");
        add("scuttllet", "Scuttllet", MythType.STONE, Rarity.COMMON, 21, 60, 69, 28, 1.5f, 0.9f, Temperament.CURIOUS, MoveStyle.SCUTTLE,
            "Waves both pincers at everything. Grows moss in a very particular place.", "rubble_rumble", "shiver_wave", "dust_cough", "snowdrift_slam", "moss_over");
        add("tideot", "Tideot", MythType.GEAR, Rarity.RARE, 27, 87, 81, 32, 1.5f, 0.9f, Temperament.TERRITORIAL, MoveStyle.SCUTTLE,
            "Waves both pincers at everything. Rattles with joy and with worry.", "piston_punch", "snowdrift_slam", "bolt_bark", "cold_snap", "overwind");
        add("sniplet", "Sniplet", MythType.STONE, Rarity.RARE, 21, 78, 78, 29, 1.5f, 0.9f, Temperament.AGGRESSIVE, MoveStyle.SCUTTLE,
            "Waves both pincers at everything. Counts its own pebbles twice.", "crumble_cannon", "rubble_rumble", "belly_wave", "tremor_tap");
        add("sidlby", "Sidlby", MythType.STONE, Rarity.UNCOMMON, 25, 77, 72, 31, 1.5f, 1.1f, Temperament.NEUTRAL, MoveStyle.SCUTTLE,
            "A tiny fortress with opinions. Counts its own pebbles twice.", "fireball_burp", "heat_shimmer", "crumble_cannon", "grit_grind", "shell_up");
        add("plodox", "Plodox", MythType.RADIANT, Rarity.RARE, 30, 54, 95, 23, 0.8f, 1.0f, Temperament.NEUTRAL, MoveStyle.WADDLE,
            "Slow, shiny and in no hurry whatsoever. Glints whenever someone looks its way.", "lantern_lob", "halo_bonk", "sunburst", "gooey_grab");
        add("whorlina", "Whorlina", MythType.TIDE, Rarity.RARE, 26, 47, 95, 24, 0.9f, 1.0f, Temperament.SHY, MoveStyle.WADDLE,
            "Carries its house and all of its worries. Always slightly damp, always cheerful.", "barb_barrage", "pustule_pop", "pearl_pop", "wet_noodle");
        add("glistbert", "Glistbert", MythType.RADIANT, Rarity.COMMON, 22, 37, 78, 15, 0.8f, 1.0f, Temperament.PEACEFUL, MoveStyle.WADDLE,
            "Slow, shiny and in no hurry whatsoever. Makes a faint bell sound when it hops.", "slime_stomp", "sparkle_pop", "glint_nudge", "pounce_and_pout");
        add("spiralwick", "Spiralwick", MythType.RADIANT, Rarity.UNCOMMON, 25, 51, 95, 19, 0.8f, 1.0f, Temperament.PEACEFUL, MoveStyle.WADDLE,
            "Carries its house and all of its worries. Throws sparkles when proud.", "prism_pew", "lantern_lob", "sunburst", "glint_nudge");
        add("shellox", "Shellox", MythType.STONE, Rarity.UNCOMMON, 26, 54, 95, 22, 0.9f, 1.1f, Temperament.PEACEFUL, MoveStyle.WADDLE,
            "Slow, shiny and in no hurry whatsoever. Counts its own pebbles twice.", "root_slam", "spore_sprinkle", "gravel_gob", "pincer_pinch");
        add("trailston", "Trailston", MythType.GROVE, Rarity.COMMON, 19, 40, 80, 18, 0.8f, 0.9f, Temperament.PEACEFUL, MoveStyle.WADDLE,
            "Leaves a gentle sparkle behind. Naps through spring and wakes for autumn.", "petal_storm", "prism_pew", "bramble_hug", "seed_spit");
        add("plodbert", "Plodbert", MythType.GROVE, Rarity.UNCOMMON, 27, 46, 95, 20, 0.8f, 0.9f, Temperament.PEACEFUL, MoveStyle.WADDLE,
            "Slow, shiny and in no hurry whatsoever. Tends moss on its own back.", "sprout_ram", "brine_bolt", "whirlpool_waltz", "pollen_puff");
        add("creepling", "Creepling", MythType.GROVE, Rarity.EPIC, 37, 66, 95, 27, 0.8f, 0.9f, Temperament.SHY, MoveStyle.WADDLE,
            "Slow, shiny and in no hurry whatsoever. Sprouts something new every morning.", "branch_swat", "moss_slosh", "crumble_cannon", "tremor_tap");
        add("mucilette", "Mucilette", MythType.STONE, Rarity.UNCOMMON, 27, 59, 95, 24, 0.9f, 1.1f, Temperament.NEUTRAL, MoveStyle.WADDLE,
            "Leaves a gentle sparkle behind. Grows moss in a very particular place.", "grit_grind", "halo_bonk", "gravel_gob", "sunburst", "shell_up");
        add("coilwick", "Coilwick", MythType.VENOM, Rarity.UNCOMMON, 28, 53, 90, 22, 0.8f, 0.9f, Temperament.AGGRESSIVE, MoveStyle.WADDLE,
            "Carries its house and all of its worries. Not as dangerous as it pretends.", "nibble_nip", "drool_dart", "pustule_pop", "rubble_rumble");
        add("mucilox", "Mucilox", MythType.VENOM, Rarity.UNCOMMON, 23, 45, 95, 22, 0.9f, 1.1f, Temperament.NEUTRAL, MoveStyle.WADDLE,
            "Leaves a gentle sparkle behind. Sulks when its tricks do not work.", "mist_mutter", "pustule_pop", "pounce_and_pout", "fever_gaze");
        add("trailette", "Trailette", MythType.STONE, Rarity.RARE, 27, 55, 95, 21, 0.8f, 0.9f, Temperament.NEUTRAL, MoveStyle.WADDLE,
            "Carries its house and all of its worries. Grows moss in a very particular place.", "pebble_punch", "quarry_quake", "gravel_gob", "crumble_cannon");
        add("creepbert", "Creepbert", MythType.TIDE, Rarity.UNCOMMON, 31, 53, 95, 22, 0.8f, 1.0f, Temperament.PEACEFUL, MoveStyle.WADDLE,
            "Leaves a gentle sparkle behind. Always slightly damp, always cheerful.", "belly_wave", "wet_noodle", "pincer_pinch", "squirt", "bubble_mend");
        add("mycelby", "Mycelby", MythType.RADIANT, Rarity.COMMON, 22, 43, 53, 46, 0.5f, 1.3f, Temperament.AGGRESSIVE, MoveStyle.WADDLE,
            "Keeps tidy gills and untidy secrets. Makes a faint bell sound when it hops.", "pillow_bonk", "prism_pew", "gleam_gavotte", "glint_nudge");
        add("truffby", "Truffby", MythType.VENOM, Rarity.EPIC, 34, 74, 83, 72, 0.8f, 1.2f, Temperament.PEACEFUL, MoveStyle.WADDLE,
            "A cap on legs that gets lost in damp places. Leaves a faint green shimmer on the ground.", "mist_mutter", "pounce_and_pout", "moss_slosh", "slime_stomp", "sleep_it_off");
        add("puffkin", "Puffkin", MythType.VENOM, Rarity.COMMON, 19, 43, 54, 55, 0.6f, 0.9f, Temperament.PEACEFUL, MoveStyle.WADDLE,
            "Releases a puff when startled, then looks sorry. Sulks when its tricks do not work.", "confetti_pop", "slime_stomp", "gooey_grab", "mist_mutter");
        add("toadette", "Toadette", MythType.NORMAL, Rarity.EPIC, 35, 65, 95, 66, 0.6f, 1.2f, Temperament.CURIOUS, MoveStyle.WADDLE,
            "Keeps tidy gills and untidy secrets. Naps in sunbeams and calls it training.", "noodle_slap", "confetti_pop", "pillow_bonk", "ruckus", "snack_break");
        add("mossette", "Mossette", MythType.VENOM, Rarity.RARE, 26, 61, 79, 63, 0.5f, 1.2f, Temperament.NEUTRAL, MoveStyle.WADDLE,
            "Releases a puff when startled, then looks sorry. Leaves a faint green shimmer on the ground.", "mist_mutter", "gooey_grab", "nibble_nip", "spore_burst");
        add("gillby", "Gillby", MythType.VENOM, Rarity.UNCOMMON, 23, 50, 71, 56, 0.6f, 0.9f, Temperament.PEACEFUL, MoveStyle.WADDLE,
            "Keeps tidy gills and untidy secrets. Leaves a faint green shimmer on the ground.", "pustule_pop", "gooey_grab", "mist_mutter", "scuffle", "sleep_it_off");
        add("capling", "Capling", MythType.VENOM, Rarity.UNCOMMON, 24, 61, 65, 56, 0.6f, 0.9f, Temperament.SHY, MoveStyle.WADDLE,
            "Releases a puff when startled, then looks sorry. Not as dangerous as it pretends.", "barb_barrage", "gooey_grab", "petal_storm", "spore_sprinkle");
        add("sporeington", "Sporeington", MythType.VENOM, Rarity.COMMON, 25, 44, 61, 43, 0.8f, 1.2f, Temperament.PEACEFUL, MoveStyle.WADDLE,
            "A cap on legs that gets lost in damp places. Sulks when its tricks do not work.", "pustule_pop", "prism_pew", "drool_dart", "gooey_grab", "sleep_it_off");
        add("chantby", "Chantby", MythType.RADIANT, Rarity.COMMON, 20, 37, 53, 42, 0.7f, 1.1f, Temperament.AGGRESSIVE, MoveStyle.WADDLE,
            "A cap on legs that gets lost in damp places. Makes a faint bell sound when it hops.", "glint_nudge", "sunburst", "sparkle_pop", "dazzle_dash");
        add("fungington", "Fungington", MythType.RADIANT, Rarity.UNCOMMON, 23, 53, 70, 50, 0.6f, 1.2f, Temperament.NEUTRAL, MoveStyle.WADDLE,
            "Keeps tidy gills and untidy secrets. Turns evenings into small parades.", "ruckus", "ribbon_lash", "pebble_flick", "sparkle_pop");
        add("puffling", "Puffling", MythType.SHADE, Rarity.COMMON, 23, 50, 54, 51, 0.6f, 1.4f, Temperament.SHY, MoveStyle.WADDLE,
            "A cap on legs that gets lost in damp places. Sulks in the dark and giggles when found.", "umbrage_spin", "pillow_bonk", "nightmare_nibble", "sulk_slam");
        add("fungoid", "Fungoid", MythType.GROVE, Rarity.COMMON, 21, 42, 51, 42, 0.5f, 1.1f, Temperament.SHY, MoveStyle.WADDLE,
            "Keeps tidy gills and untidy secrets. Tends moss on its own back.", "glitter_spin", "creeper_trip", "sunbeam_sip", "prism_pew", "photosynth_nap");
        add("puffby", "Puffby", MythType.GROVE, Rarity.UNCOMMON, 26, 50, 67, 53, 0.6f, 0.9f, Temperament.CURIOUS, MoveStyle.WADDLE,
            "Keeps tidy gills and untidy secrets. Sprouts something new every morning.", "root_slam", "bramble_hug", "thorn_toss", "seed_spit");
        add("boughton", "Boughton", MythType.FLAME, Rarity.EPIC, 43, 76, 95, 46, 1.1f, 1.4f, Temperament.NEUTRAL, MoveStyle.WALK,
            "A stump that decided to go for a walk. Hums softly while it glows.", "singe", "ash_fling", "crumble_cannon", "tremor_tap");
        add("heartby", "Heartby", MythType.GROVE, Rarity.RARE, 38, 62, 80, 35, 1.3f, 1.4f, Temperament.AGGRESSIVE, MoveStyle.WALK,
            "A stump that decided to go for a walk. Naps through spring and wakes for autumn.", "petal_storm", "kindle_rush", "creeper_trip", "seed_spit");
        add("cedarwick", "Cedarwick", MythType.FLAME, Rarity.UNCOMMON, 30, 59, 71, 30, 1.2f, 1.2f, Temperament.NEUTRAL, MoveStyle.WALK,
            "Roots tapping softly on the ground. Warms cold hands without being asked.", "tremor_tap", "ember_spit", "grit_grind", "singe");
        add("burlard", "Burlard", MythType.GROVE, Rarity.UNCOMMON, 28, 57, 76, 28, 1.1f, 1.3f, Temperament.TERRITORIAL, MoveStyle.WALK,
            "Roots tapping softly on the ground. Naps through spring and wakes for autumn.", "thorn_toss", "spore_sprinkle", "sprout_ram", "wick_flare", "bark_up");
        add("sapby", "Sapby", MythType.STONE, Rarity.COMMON, 31, 46, 69, 29, 1.1f, 1.6f, Temperament.TERRITORIAL, MoveStyle.WALK,
            "Speaks only in creaks, quite sincerely. Hums low when it is content.", "smoulder_nuzzle", "grit_grind", "dust_cough", "bonfire_stomp");
        add("acornton", "Acornton", MythType.STONE, Rarity.EPIC, 43, 74, 94, 40, 1.1f, 1.7f, Temperament.NEUTRAL, MoveStyle.WALK,
            "A stump that decided to go for a walk. Grows moss in a very particular place.", "pebble_punch", "pincer_pinch", "tremor_tap", "crumble_cannon");
        add("boughby", "Boughby", MythType.GALE, Rarity.UNCOMMON, 34, 48, 79, 31, 1.1f, 1.6f, Temperament.NEUTRAL, MoveStyle.WALK,
            "A stump that decided to go for a walk. Rides every breeze it finds.", "dive_peck", "gust_flap", "cotton_gust", "whirl_swipe");
        add("burlton", "Burlton", MythType.STONE, Rarity.UNCOMMON, 31, 59, 83, 33, 1.1f, 1.5f, Temperament.NEUTRAL, MoveStyle.WALK,
            "Speaks only in creaks, quite sincerely. Counts its own pebbles twice.", "pincer_pinch", "geode_lob", "rockslide_rush", "quarry_quake");
        add("barkard", "Barkard", MythType.GROVE, Rarity.UNCOMMON, 29, 64, 79, 30, 1.1f, 1.4f, Temperament.SHY, MoveStyle.WALK,
            "Speaks only in creaks, quite sincerely. Smells of rain on leaves.", "sprout_ram", "grindstone_spin", "gravel_gob", "moss_slosh", "photosynth_nap");
        add("rootby", "Rootby", MythType.SHADE, Rarity.UNCOMMON, 28, 48, 77, 33, 1.1f, 1.5f, Temperament.NEUTRAL, MoveStyle.WALK,
            "Speaks only in creaks, quite sincerely. Sulks in the dark and giggles when found.", "whisper_beam", "creep_nibble", "grindstone_spin", "quarry_quake");
        add("gnarlley", "Gnarlley", MythType.SHADE, Rarity.RARE, 35, 64, 76, 33, 1.1f, 1.4f, Temperament.TERRITORIAL, MoveStyle.WALK,
            "Speaks only in creaks, quite sincerely. Prefers the second row of anything.", "puddle_lunge", "dusk_spit", "umbrage_spin", "gloom_slick");
        add("sapley", "Sapley", MythType.FLAME, Rarity.UNCOMMON, 29, 49, 75, 28, 1.2f, 1.3f, Temperament.TERRITORIAL, MoveStyle.WALK,
            "A stump that decided to go for a walk. Leaves tiny scorch marks on its favourite things.", "wick_flare", "fireball_burp", "singe", "sulk_slam");
        add("gnarlling", "Gnarlling", MythType.GROVE, Rarity.COMMON, 28, 48, 74, 28, 1.1f, 1.5f, Temperament.TERRITORIAL, MoveStyle.WALK,
            "Speaks only in creaks, quite sincerely. Tends moss on its own back.", "petal_storm", "moss_slosh", "pollen_puff", "leaf_whap", "bark_up");
        add("crumbax", "Crumbax", MythType.FROST, Rarity.COMMON, 26, 54, 67, 15, 1.2f, 1.5f, Temperament.TERRITORIAL, MoveStyle.WALK,
            "Stacked, stubborn and slow to move. Shivers even in summer.", "chill_nudge", "cold_snap", "icicle_poke", "frost_breath");
        add("gravbert", "Gravbert", MythType.STONE, Rarity.UNCOMMON, 25, 61, 80, 15, 1.1f, 1.4f, Temperament.PEACEFUL, MoveStyle.WALK,
            "Stacked, stubborn and slow to move. Hums low when it is content.", "tremor_tap", "crumble_cannon", "rockslide_rush", "geode_lob", "moss_over");
        add("rubbleola", "Rubbleola", MythType.FROST, Rarity.EPIC, 37, 95, 95, 21, 1.2f, 1.5f, Temperament.TERRITORIAL, MoveStyle.WALK,
            "Stacked, stubborn and slow to move. Breathes tiny clouds when it laughs.", "noggin_bonk", "frost_breath", "cold_snap", "flurry_pop", "frost_coat");
    }
    private static void roster8() {
        add("cairnbert", "Cairnbert", MythType.FROST, Rarity.COMMON, 25, 62, 64, 16, 1.1f, 1.4f, Temperament.TERRITORIAL, MoveStyle.WALK,
            "A heap of rubble with manners. Collects snowflakes in its fur.", "cold_snap", "icicle_poke", "noggin_bonk", "snowball_toss", "frost_coat");
        add("gravling", "Gravling", MythType.FROST, Rarity.UNCOMMON, 28, 69, 84, 21, 0.9f, 1.2f, Temperament.TERRITORIAL, MoveStyle.WALK,
            "A heap of rubble with manners. Shivers even in summer.", "glide_tackle", "hail_hurl", "boo_stomp", "umbrage_spin");
        add("bouldington", "Bouldington", MythType.STONE, Rarity.COMMON, 22, 56, 61, 15, 0.9f, 1.3f, Temperament.AGGRESSIVE, MoveStyle.WALK,
            "Rumbles when pleased, rumbles louder when not. Sinks in mud and does not mind.", "hot_potato", "backdraft", "grit_grind", "dust_cough");
        add("granitby", "Granitby", MythType.SHADE, Rarity.COMMON, 23, 59, 70, 16, 1.0f, 1.3f, Temperament.AGGRESSIVE, MoveStyle.WALK,
            "Rumbles when pleased, rumbles louder when not. Dims nearby torches by accident.", "boo_stomp", "nightmare_nibble", "gloom_grab", "gloom_slick", "wisp_away");
        add("bouldbert", "Bouldbert", MythType.FROST, Rarity.COMMON, 23, 64, 73, 15, 1.2f, 1.2f, Temperament.NEUTRAL, MoveStyle.WALK,
            "A heap of rubble with manners. Frosts the grass where it sleeps.", "noggin_bonk", "snowball_toss", "boo_stomp", "whisper_beam");
        add("crumbby", "Crumbby", MythType.FLAME, Rarity.COMMON, 23, 52, 64, 15, 1.2f, 1.5f, Temperament.NEUTRAL, MoveStyle.WALK,
            "Rumbles when pleased, rumbles louder when not. Warms cold hands without being asked.", "whisper_beam", "smoulder_nuzzle", "ash_fling", "heat_shimmer", "stoke");
        add("rubbleling", "Rubbleling", MythType.FROST, Rarity.COMMON, 25, 64, 74, 15, 1.1f, 1.3f, Temperament.PEACEFUL, MoveStyle.WALK,
            "Rumbles when pleased, rumbles louder when not. Frosts the grass where it sleeps.", "hail_hurl", "chill_nudge", "bolt_bark", "cold_snap", "hibernate_hum");
        add("crumbola", "Crumbola", MythType.STONE, Rarity.COMMON, 22, 55, 65, 17, 1.1f, 1.1f, Temperament.TERRITORIAL, MoveStyle.WALK,
            "Stacked, stubborn and slow to move. Counts its own pebbles twice.", "chain_flail", "clatter_clap", "grit_grind", "dust_cough");
        add("cairnling", "Cairnling", MythType.STONE, Rarity.RARE, 39, 83, 95, 20, 1.2f, 1.6f, Temperament.TERRITORIAL, MoveStyle.WALK,
            "A heap of rubble with manners. Hums low when it is content.", "rubble_rumble", "grindstone_spin", "gloom_slick", "gravel_gob");
        add("bedrockton", "Bedrockton", MythType.STONE, Rarity.COMMON, 29, 64, 71, 15, 1.2f, 1.2f, Temperament.TERRITORIAL, MoveStyle.WALK,
            "A heap of rubble with manners. Grows moss in a very particular place.", "quarry_quake", "tremor_tap", "pebble_punch", "gravel_gob");
        add("cumulet", "Cumulet", MythType.TIDE, Rarity.EPIC, 27, 79, 51, 94, 0.9f, 1.0f, Temperament.CURIOUS, MoveStyle.FLOAT,
            "Drizzles when it feels left out. Spits water at arguments.", "wet_noodle", "splash", "belly_wave", "dribble_dunk", "tide_nap");
        add("squallet", "Squallet", MythType.FROST, Rarity.RARE, 22, 60, 42, 80, 0.7f, 1.0f, Temperament.NEUTRAL, MoveStyle.FLOAT,
            "Drizzles when it feels left out. Breathes tiny clouds when it laughs.", "sleet_spit", "updraft_slam", "breeze_burst", "slush_slap", "frost_coat");
        add("hazeia", "Hazeia", MythType.GALE, Rarity.COMMON, 17, 43, 30, 65, 0.8f, 0.9f, Temperament.CURIOUS, MoveStyle.FLOAT,
            "Puffs up large, deflates cheerfully. Hates standing still in the wind.", "belly_wave", "cotton_gust", "whirl_swipe", "drizzle_burst");
        add("mistling", "Mistling", MythType.TIDE, Rarity.EPIC, 23, 65, 46, 95, 0.8f, 0.9f, Temperament.CURIOUS, MoveStyle.FLOAT,
            "Puffs up large, deflates cheerfully. Follows puddles like they are friends.", "pearl_pop", "fin_flick", "dribble_dunk", "drizzle_burst");
        add("gustette", "Gustette", MythType.SPARK, Rarity.UNCOMMON, 18, 55, 37, 79, 0.8f, 0.8f, Temperament.PEACEFUL, MoveStyle.FLOAT,
            "A small cloud with a smaller storm inside. Crackles when it is nervous.", "static_nip", "noggin_bonk", "pop_rocks", "fizzle_bolt", "capacitor_nap");
        add("vaporling", "Vaporling", MythType.SPARK, Rarity.COMMON, 17, 46, 29, 58, 1.0f, 1.1f, Temperament.SHY, MoveStyle.FLOAT,
            "Drizzles when it feels left out. Crackles when it is nervous.", "squirt", "belly_wave", "ball_lightning", "tangle_zap");
        add("cirrly", "Cirrly", MythType.TIDE, Rarity.COMMON, 16, 45, 29, 68, 0.8f, 1.1f, Temperament.TERRITORIAL, MoveStyle.FLOAT,
            "Puffs up large, deflates cheerfully. Always slightly damp, always cheerful.", "splash", "wet_noodle", "zip_dash", "whirlpool_waltz");
        add("drizzet", "Drizzet", MythType.GALE, Rarity.COMMON, 18, 46, 29, 74, 0.8f, 0.8f, Temperament.NEUTRAL, MoveStyle.FLOAT,
            "Drizzles when it feels left out. Leaves a swirl of leaves behind.", "gust_flap", "noggin_bonk", "pinfeather_pop", "dive_peck", "tuck_and_drift");
        add("mizzling", "Mizzling", MythType.SPARK, Rarity.COMMON, 17, 44, 35, 75, 0.8f, 1.1f, Temperament.CURIOUS, MoveStyle.FLOAT,
            "Puffs up large, deflates cheerfully. Can never stay quiet for long.", "zap", "twinkle_spit", "zip_dash", "shock_waltz");
        add("billowet", "Billowet", MythType.FROST, Rarity.EPIC, 26, 84, 52, 95, 0.7f, 1.1f, Temperament.PEACEFUL, MoveStyle.FLOAT,
            "Puffs up large, deflates cheerfully. Shivers even in summer.", "shiver_wave", "chill_nudge", "flurry_pop", "slush_slap", "hibernate_hum");
        add("cirray", "Cirray", MythType.SPARK, Rarity.EPIC, 24, 71, 47, 95, 0.9f, 0.9f, Temperament.NEUTRAL, MoveStyle.FLOAT,
            "Drizzles when it feels left out. Zips off at the first loud noise.", "storm_sneeze", "thunder_hiccup", "slither_shock", "fizzle_bolt");
        add("hazeet", "Hazeet", MythType.FROST, Rarity.RARE, 21, 65, 37, 92, 1.0f, 1.1f, Temperament.CURIOUS, MoveStyle.FLOAT,
            "A small cloud with a smaller storm inside. Frosts the grass where it sleeps.", "sleet_spit", "chill_nudge", "cold_snap", "icicle_poke", "hibernate_hum");
        add("squallwisp", "Squallwisp", MythType.SPARK, Rarity.RARE, 22, 68, 46, 94, 0.8f, 0.9f, Temperament.CURIOUS, MoveStyle.FLOAT,
            "Puffs up large, deflates cheerfully. Crackles when it is nervous.", "pop_rocks", "arc_flick", "zap", "jolt_jab");
        add("wickette", "Wickette", MythType.GEAR, Rarity.COMMON, 15, 38, 35, 64, 0.5f, 1.3f, Temperament.CURIOUS, MoveStyle.HOP,
            "Clinks happily with every step. Ticks softly while it thinks.", "cog_catapult", "rivet_rattle", "gearbox_grind", "piston_punch");
        add("gleamer", "Gleamer", MythType.FLAME, Rarity.COMMON, 16, 49, 38, 61, 0.4f, 1.2f, Temperament.PEACEFUL, MoveStyle.HOP,
            "A lantern that learned to hop. Leaves tiny scorch marks on its favourite things.", "prism_pew", "hot_potato", "bonfire_stomp", "fireball_burp", "hearth_hug");
        add("beaconling", "Beaconling", MythType.RADIANT, Rarity.RARE, 20, 67, 53, 75, 0.4f, 1.5f, Temperament.NEUTRAL, MoveStyle.HOP,
            "A lantern that learned to hop. Makes a faint bell sound when it hops.", "storm_sneeze", "twinkle_spit", "tangle_zap", "glint_nudge");
        add("candllet", "Candllet", MythType.RADIANT, Rarity.RARE, 20, 63, 55, 86, 0.5f, 1.5f, Temperament.AGGRESSIVE, MoveStyle.HOP,
            "Clinks happily with every step. Throws sparkles when proud.", "glint_nudge", "lantern_lob", "sunburst", "ash_fling", "shine_shield");
        add("emberling", "Emberling", MythType.GEAR, Rarity.COMMON, 17, 43, 47, 60, 0.4f, 1.2f, Temperament.NEUTRAL, MoveStyle.HOP,
            "Shines brightest when nobody is looking. Rattles with joy and with worry.", "sprocket_snap", "storm_sneeze", "bolt_bark", "fizzle_bolt", "plating_up");
        add("torchbert", "Torchbert", MythType.SPARK, Rarity.UNCOMMON, 19, 53, 57, 77, 0.4f, 1.5f, Temperament.SHY, MoveStyle.HOP,
            "A lantern that learned to hop. Crackles when it is nervous.", "thunder_hiccup", "wick_flare", "heat_shimmer", "static_nip", "capacitor_nap");
        add("sconcby", "Sconcby", MythType.FLAME, Rarity.COMMON, 15, 41, 42, 64, 0.4f, 1.6f, Temperament.NEUTRAL, MoveStyle.HOP,
            "Shines brightest when nobody is looking. Warms cold hands without being asked.", "heat_shimmer", "flare_gun", "singe", "smoulder_nuzzle");
        add("candlina", "Candlina", MythType.RADIANT, Rarity.EPIC, 20, 69, 63, 90, 0.6f, 1.4f, Temperament.NEUTRAL, MoveStyle.HOP,
            "A lantern that learned to hop. Glints whenever someone looks its way.", "twinkle_spit", "glitter_spin", "lantern_lob", "glint_nudge", "shine_shield");
        add("flickby", "Flickby", MythType.SPARK, Rarity.EPIC, 25, 79, 73, 90, 0.5f, 1.6f, Temperament.TERRITORIAL, MoveStyle.HOP,
            "A lantern that learned to hop. Zips off at the first loud noise.", "zap", "shock_waltz", "rivet_rattle", "tangle_zap", "static_cling");
        add("gleambert", "Gleambert", MythType.RADIANT, Rarity.EPIC, 22, 74, 66, 95, 0.5f, 1.4f, Temperament.SHY, MoveStyle.HOP,
            "Clinks happily with every step. Turns evenings into small parades.", "lantern_lob", "sparkle_pop", "glitter_spin", "halo_bonk", "glow_nap");
        add("beaconbert", "Beaconbert", MythType.SPARK, Rarity.COMMON, 14, 47, 46, 63, 0.4f, 1.6f, Temperament.CURIOUS, MoveStyle.HOP,
            "A lantern that learned to hop. Makes your hair stand on end, fondly.", "clatter_clap", "arc_flick", "tangle_zap", "shock_waltz");
        add("flickina", "Flickina", MythType.RADIANT, Rarity.UNCOMMON, 18, 56, 50, 74, 0.4f, 1.5f, Temperament.NEUTRAL, MoveStyle.HOP,
            "Shines brightest when nobody is looking. Glints whenever someone looks its way.", "thunder_hiccup", "glitter_spin", "dazzle_dash", "prism_pew");
        add("torchette", "Torchette", MythType.FLAME, Rarity.RARE, 21, 59, 63, 80, 0.4f, 1.6f, Temperament.AGGRESSIVE, MoveStyle.HOP,
            "A lantern that learned to hop. Warms cold hands without being asked.", "backdraft", "kindle_rush", "ash_fling", "hot_potato", "stoke");
        add("scrollling", "Scrollling", MythType.GALE, Rarity.UNCOMMON, 17, 49, 43, 73, 1.1f, 1.3f, Temperament.CURIOUS, MoveStyle.FLOAT,
            "Full of blank pages and strong feelings. Whistles a tune it made up.", "wind_whistle", "pinfeather_pop", "dust_devil", "whirl_swipe");
        add("codexlet", "Codexlet", MythType.GALE, Rarity.EPIC, 23, 74, 52, 95, 1.2f, 1.3f, Temperament.SHY, MoveStyle.FLOAT,
            "Flaps its covers like a very serious moth. Whistles a tune it made up.", "gloom_grab", "gust_flap", "feather_dart", "dive_peck");
        add("chaptly", "Chaptly", MythType.GALE, Rarity.EPIC, 25, 82, 48, 92, 1.2f, 0.9f, Temperament.NEUTRAL, MoveStyle.FLOAT,
            "A book that reads you instead. Hates standing still in the wind.", "gust_flap", "dive_peck", "pinfeather_pop", "flutter_bump");
        add("chaptby", "Chaptby", MythType.RADIANT, Rarity.UNCOMMON, 15, 57, 37, 73, 1.0f, 1.2f, Temperament.CURIOUS, MoveStyle.FLOAT,
            "A book that reads you instead. Throws sparkles when proud.", "dazzle_dash", "twister_toss", "twinkle_spit", "gleam_gavotte");
        add("indexia", "Indexia", MythType.SHADE, Rarity.COMMON, 15, 47, 32, 60, 1.0f, 0.8f, Temperament.NEUTRAL, MoveStyle.FLOAT,
            "Full of blank pages and strong feelings. Sulks in the dark and giggles when found.", "shadow_sneeze", "belly_flop", "puddle_lunge", "lights_out", "wisp_away");
        add("scrollby", "Scrollby", MythType.SHADE, Rarity.COMMON, 14, 53, 31, 62, 1.0f, 0.9f, Temperament.NEUTRAL, MoveStyle.FLOAT,
            "Full of blank pages and strong feelings. Is always three steps behind its own shadow.", "umbrage_spin", "zap", "whisper_beam", "gloom_grab");
        add("scrollette", "Scrollette", MythType.RADIANT, Rarity.UNCOMMON, 19, 59, 43, 76, 1.0f, 1.2f, Temperament.NEUTRAL, MoveStyle.FLOAT,
            "Full of blank pages and strong feelings. Turns evenings into small parades.", "glint_nudge", "dazzle_dash", "glitter_spin", "sparkle_pop");
        add("scrollington", "Scrollington", MythType.SHADE, Rarity.COMMON, 16, 51, 31, 71, 1.2f, 1.1f, Temperament.CURIOUS, MoveStyle.FLOAT,
            "A book that reads you instead. Prefers the second row of anything.", "gloom_slick", "pounce_in_dark", "boo_stomp", "nightmare_nibble");
        add("tomeling", "Tomeling", MythType.SHADE, Rarity.RARE, 20, 63, 50, 92, 1.1f, 1.2f, Temperament.CURIOUS, MoveStyle.FLOAT,
            "Full of blank pages and strong feelings. Dims nearby torches by accident.", "boo_stomp", "lights_out", "gloom_slick", "gloom_grab", "dream_sip");
        add("indexette", "Indexette", MythType.SHADE, Rarity.COMMON, 14, 45, 31, 63, 1.1f, 1.2f, Temperament.NEUTRAL, MoveStyle.FLOAT,
            "A book that reads you instead. Dims nearby torches by accident.", "boo_stomp", "dazzle_dash", "dusk_spit", "creep_nibble");
        add("chaptlet", "Chaptlet", MythType.NORMAL, Rarity.RARE, 22, 64, 47, 80, 1.1f, 1.3f, Temperament.CURIOUS, MoveStyle.FLOAT,
            "A book that reads you instead. Naps in sunbeams and calls it training.", "twinkle_spit", "tantrum", "lullaby_puff", "pillow_bonk", "snack_break");
        add("leafington", "Leafington", MythType.SHADE, Rarity.RARE, 18, 68, 51, 88, 1.0f, 1.2f, Temperament.TERRITORIAL, MoveStyle.FLOAT,
            "A book that reads you instead. Is always three steps behind its own shadow.", "sulk_slam", "boo_stomp", "puddle_lunge", "whisper_beam");
        add("quilllet", "Quilllet", MythType.GALE, Rarity.RARE, 19, 65, 48, 83, 1.0f, 0.8f, Temperament.PEACEFUL, MoveStyle.FLOAT,
            "Full of blank pages and strong feelings. Rides every breeze it finds.", "glitter_spin", "whirl_swipe", "prism_pew", "pinfeather_pop");
        add("pottola", "Pottola", MythType.TIDE, Rarity.UNCOMMON, 23, 45, 60, 49, 1.1f, 1.4f, Temperament.PEACEFUL, MoveStyle.WADDLE,
            "Keeps something inside and refuses to say what. Always slightly damp, always cheerful.", "wet_noodle", "brine_bolt", "belly_wave", "ink_blot");
        add("jarino", "Jarino", MythType.VENOM, Rarity.UNCOMMON, 20, 48, 59, 50, 0.8f, 0.9f, Temperament.PEACEFUL, MoveStyle.WADDLE,
            "A jar with feet and unfinished business. Leaves a faint green shimmer on the ground.", "nibble_nip", "pustule_pop", "heat_shimmer", "fever_gaze");
        add("decantby", "Decantby", MythType.TIDE, Rarity.COMMON, 23, 45, 51, 45, 0.8f, 1.2f, Temperament.SHY, MoveStyle.WADDLE,
            "Keeps something inside and refuses to say what. Follows puddles like they are friends.", "ink_blot", "sting_tendril", "belly_wave", "barb_barrage");
        add("pottling", "Pottling", MythType.TIDE, Rarity.COMMON, 20, 40, 49, 42, 0.7f, 1.3f, Temperament.CURIOUS, MoveStyle.WADDLE,
            "A jar with feet and unfinished business. Follows puddles like they are friends.", "drizzle_burst", "ruckus", "splash", "bubble_barge");
        add("pottby", "Pottby", MythType.GROVE, Rarity.COMMON, 18, 42, 53, 40, 1.1f, 1.4f, Temperament.SHY, MoveStyle.WADDLE,
            "Keeps something inside and refuses to say what. Sprouts something new every morning.", "moss_slosh", "sprout_ram", "seed_spit", "root_slam");
        add("vialette", "Vialette", MythType.VENOM, Rarity.RARE, 25, 59, 71, 55, 0.6f, 1.4f, Temperament.TERRITORIAL, MoveStyle.WADDLE,
            "A jar with feet and unfinished business. Sulks when its tricks do not work.", "toxic_spit", "pustule_pop", "tail_prick", "barb_barrage");
        add("urnola", "Urnola", MythType.GEAR, Rarity.UNCOMMON, 28, 45, 77, 53, 0.5f, 1.4f, Temperament.SHY, MoveStyle.WADDLE,
            "Rattles whenever it gets excited. Never loses a screw, just misplaces it.", "pressure_release", "ash_fling", "steam_squeak", "sprocket_snap", "oil_and_polish");
        add("beakby", "Beakby", MythType.TIDE, Rarity.COMMON, 20, 43, 52, 46, 0.9f, 1.3f, Temperament.TERRITORIAL, MoveStyle.WADDLE,
            "Rattles whenever it gets excited. Spits water at arguments.", "backdraft", "wet_noodle", "pearl_pop", "kindle_rush", "kelp_cloak");
        add("corkino", "Corkino", MythType.TIDE, Rarity.UNCOMMON, 28, 51, 73, 47, 0.9f, 1.2f, Temperament.NEUTRAL, MoveStyle.WADDLE,
            "A jar with feet and unfinished business. Always slightly damp, always cheerful.", "squirt", "smoulder_nuzzle", "wick_flare", "dribble_dunk");
        add("cruetby", "Cruetby", MythType.FLAME, Rarity.COMMON, 20, 49, 56, 40, 0.9f, 1.2f, Temperament.CURIOUS, MoveStyle.WADDLE,
            "A jar with feet and unfinished business. Leaves tiny scorch marks on its favourite things.", "pebble_flick", "smoulder_nuzzle", "ember_spit", "heat_shimmer");
        add("pottette", "Pottette", MythType.TIDE, Rarity.COMMON, 19, 41, 50, 43, 0.9f, 1.4f, Temperament.TERRITORIAL, MoveStyle.WADDLE,
            "A jar with feet and unfinished business. Burbles when it is thinking.", "fin_flick", "ink_blot", "belly_wave", "bubble_barge", "kelp_cloak");
        add("amphorling", "Amphorling", MythType.GROVE, Rarity.UNCOMMON, 26, 48, 64, 53, 0.5f, 1.4f, Temperament.TERRITORIAL, MoveStyle.WADDLE,
            "Rattles whenever it gets excited. Naps through spring and wakes for autumn.", "nibble_nip", "sunbeam_sip", "vine_lash", "spore_burst");
        add("jarington", "Jarington", MythType.GROVE, Rarity.COMMON, 18, 42, 57, 38, 0.9f, 1.3f, Temperament.NEUTRAL, MoveStyle.WADDLE,
            "Rattles whenever it gets excited. Sprouts something new every morning.", "bolt_bark", "moss_slosh", "leaf_whap", "clatter_clap");
        add("rimy", "Rimy", MythType.GEAR, Rarity.COMMON, 16, 50, 51, 60, 0.6f, 1.0f, Temperament.CURIOUS, MoveStyle.SCUTTLE,
            "Goes round and round and quite likes it. Rattles with joy and with worry.", "spring_snap", "steam_squeak", "gearbox_grind", "sprocket_snap");
        add("rolling", "Rolling", MythType.GEAR, Rarity.RARE, 22, 58, 60, 83, 1.2f, 1.2f, Temperament.NEUTRAL, MoveStyle.SCUTTLE,
            "Rolls first and thinks about it afterwards. Rattles with joy and with worry.", "steam_squeak", "bolt_bark", "pressure_release", "spring_snap");
        add("cartette", "Cartette", MythType.FLAME, Rarity.COMMON, 16, 45, 46, 60, 1.2f, 1.2f, Temperament.NEUTRAL, MoveStyle.SCUTTLE,
            "Goes round and round and quite likes it. Warms cold hands without being asked.", "kindle_rush", "singe", "wax_drip", "backdraft");
        add("rolly", "Rolly", MythType.SPARK, Rarity.RARE, 18, 59, 53, 75, 0.5f, 0.9f, Temperament.TERRITORIAL, MoveStyle.SCUTTLE,
            "A wheel that took the scenic route. Can never stay quiet for long.", "zip_dash", "twister_toss", "ball_lightning", "breeze_burst", "static_cling");
        add("rotundy", "Rotundy", MythType.STONE, Rarity.EPIC, 26, 72, 75, 95, 1.2f, 1.2f, Temperament.CURIOUS, MoveStyle.SCUTTLE,
            "A wheel that took the scenic route. Grows moss in a very particular place.", "wick_flare", "rockslide_rush", "fireball_burp", "crumble_cannon");
        add("spokeola", "Spokeola", MythType.SPARK, Rarity.COMMON, 13, 42, 44, 63, 0.7f, 1.3f, Temperament.AGGRESSIVE, MoveStyle.SCUTTLE,
            "Rolls first and thinks about it afterwards. Makes your hair stand on end, fondly.", "quarry_quake", "slither_shock", "shock_waltz", "ball_lightning", "static_cling");
        add("whirlette", "Whirlette", MythType.SPARK, Rarity.COMMON, 18, 48, 51, 62, 0.7f, 0.9f, Temperament.NEUTRAL, MoveStyle.SCUTTLE,
            "Goes round and round and quite likes it. Can never stay quiet for long.", "slither_shock", "pop_rocks", "thunder_hiccup", "static_nip", "static_cling");
        add("cartola", "Cartola", MythType.GALE, Rarity.UNCOMMON, 19, 48, 66, 71, 0.7f, 1.2f, Temperament.TERRITORIAL, MoveStyle.SCUTTLE,
            "Goes round and round and quite likes it. Hates standing still in the wind.", "flutter_bump", "dive_peck", "twister_toss", "updraft_slam");
        add("huber", "Huber", MythType.SPARK, Rarity.RARE, 19, 61, 67, 67, 0.4f, 1.1f, Temperament.AGGRESSIVE, MoveStyle.SCUTTLE,
            "Rolls first and thinks about it afterwards. Zips off at the first loud noise.", "arc_flick", "breeze_burst", "static_nip", "shock_waltz");
        add("axeling", "Axeling", MythType.STONE, Rarity.UNCOMMON, 20, 57, 60, 69, 0.8f, 0.9f, Temperament.TERRITORIAL, MoveStyle.SCUTTLE,
            "Goes round and round and quite likes it. Sinks in mud and does not mind.", "crumble_cannon", "grindstone_spin", "pincer_pinch", "quarry_quake");
        add("axelette", "Axelette", MythType.STONE, Rarity.UNCOMMON, 19, 47, 55, 66, 1.3f, 1.3f, Temperament.SHY, MoveStyle.SCUTTLE,
            "Rolls first and thinks about it afterwards. Grows moss in a very particular place.", "rockslide_rush", "quarry_quake", "geode_lob", "crumble_cannon", "moss_over");
        add("carter", "Carter", MythType.FLAME, Rarity.COMMON, 13, 41, 42, 55, 0.5f, 0.9f, Temperament.CURIOUS, MoveStyle.SCUTTLE,
            "Rolls first and thinks about it afterwards. Warms cold hands without being asked.", "flare_gun", "hot_potato", "singe", "wick_flare", "hearth_hug");
        add("hoopington", "Hoopington", MythType.GEAR, Rarity.COMMON, 17, 40, 48, 65, 0.6f, 1.2f, Temperament.TERRITORIAL, MoveStyle.SCUTTLE,
            "A wheel that took the scenic route. Never loses a screw, just misplaces it.", "piston_punch", "gearbox_grind", "rev_and_ram", "steam_squeak");
        add("bulwarkwick", "Bulwarkwick", MythType.STONE, Rarity.UNCOMMON, 27, 49, 93, 19, 1.0f, 1.1f, Temperament.NEUTRAL, MoveStyle.WADDLE,
            "Peeks out slowly and withdraws politely. Sinks in mud and does not mind.", "pebble_punch", "crumble_cannon", "branch_swat", "tangle_stomp", "stoneface");
        add("plastette", "Plastette", MythType.STONE, Rarity.RARE, 34, 62, 95, 22, 1.1f, 1.1f, Temperament.SHY, MoveStyle.WADDLE,
            "Has never rushed and never been late. Sinks in mud and does not mind.", "geode_lob", "quarry_quake", "grit_grind", "crumble_cannon");
        add("tuckino", "Tuckino", MythType.FROST, Rarity.RARE, 29, 61, 95, 23, 1.1f, 1.1f, Temperament.SHY, MoveStyle.WADDLE,
            "Has never rushed and never been late. Shivers even in summer.", "slush_slap", "noggin_bonk", "cold_snap", "snowball_toss", "hibernate_hum");
        add("carapby", "Carapby", MythType.FROST, Rarity.COMMON, 20, 48, 79, 15, 1.1f, 1.1f, Temperament.NEUTRAL, MoveStyle.WADDLE,
            "Peeks out slowly and withdraws politely. Shivers even in summer.", "glide_tackle", "cold_snap", "snowball_toss", "pearl_pop", "frost_coat");
        add("tortby", "Tortby", MythType.GROVE, Rarity.RARE, 29, 62, 95, 21, 1.2f, 1.1f, Temperament.PEACEFUL, MoveStyle.WADDLE,
            "Has never rushed and never been late. Sprouts something new every morning.", "branch_swat", "petal_storm", "sunbeam_sip", "gravel_gob", "fern_mend");
        add("carapley", "Carapley", MythType.STONE, Rarity.COMMON, 23, 42, 76, 15, 1.3f, 0.9f, Temperament.NEUTRAL, MoveStyle.WADDLE,
            "Has never rushed and never been late. Hums low when it is content.", "cold_snap", "pebble_punch", "icicle_poke", "crumble_cannon");
        add("plastino", "Plastino", MythType.GROVE, Rarity.COMMON, 22, 38, 81, 15, 1.1f, 1.1f, Temperament.SHY, MoveStyle.WADDLE,
            "Patient under a shell shaped like a wall. Naps through spring and wakes for autumn.", "sunbeam_sip", "splash", "creeper_trip", "spore_sprinkle", "photosynth_nap");
        add("testette", "Testette", MythType.GROVE, Rarity.COMMON, 26, 43, 88, 18, 1.4f, 0.8f, Temperament.NEUTRAL, MoveStyle.WADDLE,
            "Peeks out slowly and withdraws politely. Tends moss on its own back.", "pollen_puff", "rivet_rattle", "gearbox_grind", "creeper_trip", "bark_up");
        add("carapwick", "Carapwick", MythType.FROST, Rarity.RARE, 32, 57, 95, 20, 1.1f, 1.1f, Temperament.NEUTRAL, MoveStyle.WADDLE,
            "Patient under a shell shaped like a wall. Shivers even in summer.", "hail_hurl", "snowdrift_slam", "slush_slap", "cold_snap", "frost_coat");
        add("tuckling", "Tuckling", MythType.TIDE, Rarity.UNCOMMON, 26, 52, 90, 17, 1.2f, 1.1f, Temperament.SHY, MoveStyle.WADDLE,
            "Has never rushed and never been late. Spits water at arguments.", "splash", "wet_noodle", "drizzle_burst", "brine_bolt", "tide_nap");
        add("ambleby", "Ambleby", MythType.GROVE, Rarity.COMMON, 22, 44, 82, 18, 1.2f, 1.1f, Temperament.SHY, MoveStyle.WADDLE,
            "Peeks out slowly and withdraws politely. Sprouts something new every morning.", "root_slam", "thorn_toss", "branch_swat", "sunbeam_sip");
        add("tortette", "Tortette", MythType.STONE, Rarity.RARE, 36, 62, 95, 21, 1.3f, 1.0f, Temperament.PEACEFUL, MoveStyle.WADDLE,
            "Has never rushed and never been late. Counts its own pebbles twice.", "gravel_gob", "icicle_poke", "quarry_quake", "pincer_pinch", "moss_over");
        add("dawdlwick", "Dawdlwick", MythType.GEAR, Rarity.UNCOMMON, 26, 50, 91, 21, 1.2f, 1.1f, Temperament.PEACEFUL, MoveStyle.WADDLE,
            "Peeks out slowly and withdraws politely. Rattles with joy and with worry.", "chain_flail", "grindstone_spin", "bolt_bark", "quarry_quake");
        add("moonsy", "Moonsy", MythType.SHADE, Rarity.COMMON, 14, 42, 30, 81, 2.0f, 1.1f, Temperament.CURIOUS, MoveStyle.FLOAT,
            "Sleeps upside down and dreams sideways. Is always three steps behind its own shadow.", "pounce_in_dark", "dive_peck", "lights_out", "whisper_beam");
        add("flitette", "Flitette", MythType.VENOM, Rarity.COMMON, 14, 40, 23, 81, 2.0f, 1.0f, Temperament.CURIOUS, MoveStyle.FLOAT,
            "Wings far too large for its worries. Is proud of its own smell.", "wind_whistle", "fever_gaze", "slime_stomp", "pounce_and_pout");
    }
    private static void roster9() {
        add("flutterelle", "Flutterelle", MythType.RADIANT, Rarity.UNCOMMON, 17, 58, 28, 95, 1.8f, 1.1f, Temperament.AGGRESSIVE, MoveStyle.FLOAT,
            "Flutters in lamplight and apologises to the bulb. Throws sparkles when proud.", "pounce_in_dark", "twinkle_spit", "dazzle_dash", "boo_stomp");
        add("pipistelle", "Pipistelle", MythType.SHADE, Rarity.RARE, 20, 55, 35, 95, 2.0f, 1.2f, Temperament.SHY, MoveStyle.FLOAT,
            "Flutters in lamplight and apologises to the bulb. Is always three steps behind its own shadow.", "boo_stomp", "shadow_sneeze", "lights_out", "puddle_lunge", "dream_sip");
        add("mothling", "Mothling", MythType.GALE, Rarity.RARE, 16, 60, 37, 95, 2.0f, 1.1f, Temperament.SHY, MoveStyle.FLOAT,
            "Wings far too large for its worries. Whistles a tune it made up.", "breeze_burst", "nightmare_nibble", "twister_toss", "dive_peck");
        add("velvetette", "Velvetette", MythType.RADIANT, Rarity.EPIC, 19, 72, 37, 95, 1.8f, 1.0f, Temperament.SHY, MoveStyle.FLOAT,
            "Sleeps upside down and dreams sideways. Turns evenings into small parades.", "twinkle_spit", "glint_nudge", "pustule_pop", "glitter_spin", "glow_nap");
        add("gloamette", "Gloamette", MythType.SHADE, Rarity.COMMON, 14, 52, 29, 79, 2.0f, 1.2f, Temperament.SHY, MoveStyle.FLOAT,
            "Wings far too large for its worries. Prefers the second row of anything.", "creep_nibble", "lights_out", "glitter_spin", "nightmare_nibble");
        add("flitby", "Flitby", MythType.GALE, Rarity.COMMON, 15, 44, 25, 81, 1.8f, 1.1f, Temperament.CURIOUS, MoveStyle.FLOAT,
            "Wings far too large for its worries. Rides every breeze it finds.", "feather_dart", "dust_devil", "talon_tap", "dive_peck");
        add("mothelle", "Mothelle", MythType.VENOM, Rarity.COMMON, 13, 49, 31, 82, 2.0f, 0.9f, Temperament.AGGRESSIVE, MoveStyle.FLOAT,
            "Sleeps upside down and dreams sideways. Leaves a faint green shimmer on the ground.", "tail_prick", "toxic_spit", "gas_giggle", "chill_nudge");
        add("pipistby", "Pipistby", MythType.FROST, Rarity.COMMON, 16, 46, 28, 88, 1.8f, 1.1f, Temperament.CURIOUS, MoveStyle.FLOAT,
            "Wings far too large for its worries. Frosts the grass where it sleeps.", "flurry_pop", "talon_tap", "snowdrift_slam", "noggin_bonk");
        add("noctsy", "Noctsy", MythType.VENOM, Rarity.EPIC, 19, 69, 38, 95, 1.7f, 1.2f, Temperament.AGGRESSIVE, MoveStyle.FLOAT,
            "Wings far too large for its worries. Sulks when its tricks do not work.", "nibble_nip", "lights_out", "puddle_lunge", "barb_barrage");
        add("mothola", "Mothola", MythType.GALE, Rarity.UNCOMMON, 15, 50, 30, 95, 2.0f, 0.8f, Temperament.CURIOUS, MoveStyle.FLOAT,
            "Sleeps upside down and dreams sideways. Rides every breeze it finds.", "dust_devil", "wind_whistle", "dive_peck", "whirl_swipe");
        add("wartette", "Wartette", MythType.TIDE, Rarity.UNCOMMON, 19, 54, 47, 57, 0.9f, 0.8f, Temperament.NEUTRAL, MoveStyle.HOP,
            "Big leaps, bigger opinions. Always slightly damp, always cheerful.", "pearl_pop", "sting_tendril", "fin_flick", "whirlpool_waltz");
        add("boingole", "Boingole", MythType.TIDE, Rarity.UNCOMMON, 25, 52, 44, 78, 0.9f, 1.1f, Temperament.TERRITORIAL, MoveStyle.HOP,
            "Springs about with a perpetual wide grin. Follows puddles like they are friends.", "wet_noodle", "pustule_pop", "splash", "belly_wave", "kelp_cloak");
        add("boingley", "Boingley", MythType.TIDE, Rarity.RARE, 23, 62, 47, 88, 0.9f, 0.8f, Temperament.AGGRESSIVE, MoveStyle.HOP,
            "Throat balloons whenever it is thinking. Burbles when it is thinking.", "pustule_pop", "wet_noodle", "ink_blot", "spore_burst");
        add("tadpley", "Tadpley", MythType.GROVE, Rarity.COMMON, 17, 42, 39, 54, 0.9f, 0.9f, Temperament.PEACEFUL, MoveStyle.HOP,
            "Throat balloons whenever it is thinking. Smells of rain on leaves.", "bramble_hug", "tail_prick", "spore_sprinkle", "sunbeam_sip");
        add("hoppley", "Hoppley", MythType.TIDE, Rarity.COMMON, 18, 50, 36, 64, 0.9f, 0.9f, Temperament.NEUTRAL, MoveStyle.HOP,
            "Springs about with a perpetual wide grin. Always slightly damp, always cheerful.", "squirt", "dribble_dunk", "belly_wave", "drizzle_burst");
        add("tadpington", "Tadpington", MythType.TIDE, Rarity.COMMON, 19, 47, 42, 64, 0.9f, 1.2f, Temperament.NEUTRAL, MoveStyle.HOP,
            "Big leaps, bigger opinions. Burbles when it is thinking.", "brine_bolt", "sting_tendril", "splash", "whirlpool_waltz", "kelp_cloak");
        add("spawnling", "Spawnling", MythType.SHADE, Rarity.UNCOMMON, 20, 56, 45, 57, 0.9f, 0.9f, Temperament.TERRITORIAL, MoveStyle.HOP,
            "Springs about with a perpetual wide grin. Dims nearby torches by accident.", "creep_nibble", "umbrage_spin", "gloom_slick", "pounce_in_dark");
        add("sprongole", "Sprongole", MythType.SPARK, Rarity.COMMON, 16, 45, 43, 52, 0.9f, 1.2f, Temperament.CURIOUS, MoveStyle.HOP,
            "Springs about with a perpetual wide grin. Can never stay quiet for long.", "thunder_hiccup", "tangle_stomp", "spore_sprinkle", "zip_dash");
        add("ribley", "Ribley", MythType.SHADE, Rarity.COMMON, 21, 53, 35, 64, 0.9f, 1.2f, Temperament.NEUTRAL, MoveStyle.HOP,
            "Big leaps, bigger opinions. Sulks in the dark and giggles when found.", "dusk_spit", "nightmare_nibble", "puddle_lunge", "umbrage_spin");
        add("toadert", "Toadert", MythType.GROVE, Rarity.COMMON, 19, 48, 45, 56, 0.9f, 1.0f, Temperament.PEACEFUL, MoveStyle.HOP,
            "Springs about with a perpetual wide grin. Naps through spring and wakes for autumn.", "vine_lash", "moss_slosh", "fin_flick", "whirlpool_waltz");
        add("sprongert", "Sprongert", MythType.VENOM, Rarity.UNCOMMON, 21, 55, 47, 74, 0.9f, 1.1f, Temperament.AGGRESSIVE, MoveStyle.HOP,
            "Big leaps, bigger opinions. Not as dangerous as it pretends.", "spore_burst", "nibble_nip", "tail_prick", "drool_dart");
        add("plunkington", "Plunkington", MythType.VENOM, Rarity.UNCOMMON, 23, 56, 52, 71, 1.0f, 1.2f, Temperament.TERRITORIAL, MoveStyle.HOP,
            "Big leaps, bigger opinions. Leaves a faint green shimmer on the ground.", "pollen_puff", "mist_mutter", "pounce_and_pout", "petal_storm");
        add("brineley", "Brineley", MythType.GROVE, Rarity.COMMON, 17, 52, 42, 48, 0.7f, 1.4f, Temperament.TERRITORIAL, MoveStyle.WADDLE,
            "Eight legs, none of them in step. Naps through spring and wakes for autumn.", "drizzle_burst", "leaf_whap", "pollen_puff", "belly_wave", "bark_up");
        add("suckerpus", "Suckerpus", MythType.TIDE, Rarity.COMMON, 19, 46, 38, 46, 0.5f, 1.3f, Temperament.PEACEFUL, MoveStyle.WADDLE,
            "Eight legs, none of them in step. Spits water at arguments.", "bubble_barge", "mist_mutter", "slime_stomp", "squirt", "bubble_mend");
        add("inkvia", "Inkvia", MythType.TIDE, Rarity.COMMON, 18, 58, 39, 52, 0.5f, 0.9f, Temperament.AGGRESSIVE, MoveStyle.WADDLE,
            "Walks like a dropped bowl of spaghetti. Burbles when it is thinking.", "sting_tendril", "belly_wave", "pearl_pop", "wet_noodle");
        add("brineling", "Brineling", MythType.GROVE, Rarity.COMMON, 21, 57, 36, 52, 0.6f, 1.4f, Temperament.NEUTRAL, MoveStyle.WADDLE,
            "Eight legs, none of them in step. Tends moss on its own back.", "jolt_jab", "bramble_hug", "moss_slosh", "tangle_stomp");
        add("tentacpus", "Tentacpus", MythType.TIDE, Rarity.RARE, 27, 70, 62, 70, 0.6f, 1.4f, Temperament.CURIOUS, MoveStyle.WADDLE,
            "Eight legs, none of them in step. Follows puddles like they are friends.", "ink_blot", "sting_tendril", "whirlpool_waltz", "squirt", "bubble_mend");
        add("noodby", "Noodby", MythType.SPARK, Rarity.COMMON, 15, 56, 37, 43, 0.5f, 1.1f, Temperament.AGGRESSIVE, MoveStyle.WADDLE,
            "Thinks with its whole head and often loudly. Makes your hair stand on end, fondly.", "drizzle_burst", "bubble_barge", "zap", "slither_shock", "static_cling");
        add("noodette", "Noodette", MythType.SHADE, Rarity.UNCOMMON, 23, 63, 53, 58, 0.6f, 1.0f, Temperament.PEACEFUL, MoveStyle.WADDLE,
            "Walks like a dropped bowl of spaghetti. Prefers the second row of anything.", "dusk_spit", "boo_stomp", "branch_swat", "gloom_grab", "dream_sip");
        add("noodvia", "Noodvia", MythType.TIDE, Rarity.COMMON, 17, 52, 40, 50, 0.5f, 1.3f, Temperament.CURIOUS, MoveStyle.WADDLE,
            "Walks like a dropped bowl of spaghetti. Follows puddles like they are friends.", "brine_bolt", "storm_sneeze", "belly_wave", "sting_tendril");
        add("wigglina", "Wigglina", MythType.VENOM, Rarity.UNCOMMON, 21, 65, 45, 63, 0.6f, 1.3f, Temperament.NEUTRAL, MoveStyle.WADDLE,
            "Walks like a dropped bowl of spaghetti. Not as dangerous as it pretends.", "pounce_and_pout", "drool_dart", "spore_burst", "slime_stomp", "rubbery_hide");
        add("cephby", "Cephby", MythType.TIDE, Rarity.COMMON, 21, 51, 37, 51, 0.5f, 1.1f, Temperament.AGGRESSIVE, MoveStyle.WADDLE,
            "Eight legs, none of them in step. Always slightly damp, always cheerful.", "creeper_trip", "tangle_stomp", "bubble_barge", "squirt");
        add("inkpus", "Inkpus", MythType.SHADE, Rarity.UNCOMMON, 22, 71, 50, 54, 0.6f, 1.0f, Temperament.AGGRESSIVE, MoveStyle.WADDLE,
            "Thinks with its whole head and often loudly. Is always three steps behind its own shadow.", "gloom_slick", "drool_dart", "creep_nibble", "boo_stomp", "wisp_away");
        add("eightvia", "Eightvia", MythType.VENOM, Rarity.RARE, 23, 70, 46, 65, 0.5f, 1.3f, Temperament.NEUTRAL, MoveStyle.WADDLE,
            "Walks like a dropped bowl of spaghetti. Is proud of its own smell.", "barb_barrage", "wet_noodle", "gooey_grab", "pustule_pop");
        add("raptby", "Raptby", MythType.FLAME, Rarity.COMMON, 15, 59, 33, 51, 1.7f, 1.1f, Temperament.NEUTRAL, MoveStyle.WALK,
            "Quick, curious and a little too toothy. Warms cold hands without being asked.", "pounce_in_dark", "ash_fling", "backdraft", "kindle_rush", "stoke");
        add("raptelli", "Raptelli", MythType.FLAME, Rarity.COMMON, 20, 61, 36, 59, 1.8f, 1.3f, Temperament.SHY, MoveStyle.WALK,
            "Struts about on two legs with an air of ownership. Leaves tiny scorch marks on its favourite things.", "smoulder_nuzzle", "ember_spit", "kindle_rush", "wick_flare");
        add("strutby", "Strutby", MythType.FLAME, Rarity.UNCOMMON, 19, 63, 39, 58, 1.8f, 1.5f, Temperament.CURIOUS, MoveStyle.WALK,
            "Struts about on two legs with an air of ownership. Sneezes sparks when it gets excited.", "shiver_wave", "flare_gun", "kindle_rush", "heat_shimmer", "hearth_hug");
        add("skreeling", "Skreeling", MythType.GROVE, Rarity.COMMON, 18, 57, 38, 55, 1.7f, 1.3f, Temperament.AGGRESSIVE, MoveStyle.WALK,
            "Struts about on two legs with an air of ownership. Smells of rain on leaves.", "bramble_hug", "spore_sprinkle", "moss_slosh", "petal_storm");
        add("raptette", "Raptette", MythType.FLAME, Rarity.UNCOMMON, 20, 65, 42, 64, 1.1f, 1.4f, Temperament.TERRITORIAL, MoveStyle.WALK,
            "Quick, curious and a little too toothy. Sneezes sparks when it gets excited.", "hot_potato", "ember_spit", "heat_shimmer", "wick_flare", "stoke");
        add("dashino", "Dashino", MythType.FLAME, Rarity.UNCOMMON, 21, 70, 43, 68, 1.8f, 1.2f, Temperament.CURIOUS, MoveStyle.WALK,
            "Carries its tail like a flag. Hums softly while it glows.", "smoulder_nuzzle", "backdraft", "ash_fling", "wick_flare", "hearth_hug");
        add("dashot", "Dashot", MythType.STONE, Rarity.UNCOMMON, 19, 64, 40, 55, 1.7f, 1.4f, Temperament.TERRITORIAL, MoveStyle.WALK,
            "Carries its tail like a flag. Grows moss in a very particular place.", "tremor_tap", "boo_stomp", "geode_lob", "grit_grind", "stoneface");
        add("raptino", "Raptino", MythType.FROST, Rarity.COMMON, 16, 53, 31, 55, 1.7f, 1.1f, Temperament.TERRITORIAL, MoveStyle.WALK,
            "Carries its tail like a flag. Frosts the grass where it sleeps.", "noggin_bonk", "storm_sneeze", "flurry_pop", "pop_rocks");
        add("cretino", "Cretino", MythType.FLAME, Rarity.RARE, 21, 84, 50, 65, 1.1f, 1.4f, Temperament.AGGRESSIVE, MoveStyle.WALK,
            "Carries its tail like a flag. Leaves tiny scorch marks on its favourite things.", "singe", "smoulder_nuzzle", "bonfire_stomp", "wax_drip");
        add("cretette", "Cretette", MythType.SHADE, Rarity.EPIC, 24, 86, 64, 79, 1.1f, 1.4f, Temperament.SHY, MoveStyle.WALK,
            "Quick, curious and a little too toothy. Prefers the second row of anything.", "dusk_spit", "sulk_slam", "umbrage_spin", "creep_nibble");
        add("tyrannex", "Tyrannex", MythType.SHADE, Rarity.UNCOMMON, 19, 66, 41, 54, 1.8f, 1.2f, Temperament.CURIOUS, MoveStyle.WALK,
            "Quick, curious and a little too toothy. Is always three steps behind its own shadow.", "sulk_slam", "whisper_beam", "boo_stomp", "thunder_hiccup", "dream_sip");
        add("compsling", "Compsling", MythType.FLAME, Rarity.COMMON, 17, 54, 40, 51, 1.2f, 1.4f, Temperament.TERRITORIAL, MoveStyle.WALK,
            "Quick, curious and a little too toothy. Hums softly while it glows.", "fireball_burp", "ash_fling", "kindle_rush", "heat_shimmer");
        add("orbitling", "Orbitling", MythType.RADIANT, Rarity.COMMON, 16, 52, 33, 70, 1.2f, 1.1f, Temperament.SHY, MoveStyle.FLOAT,
            "Hovers in place, deep in square thought. Glints whenever someone looks its way.", "halo_bonk", "piston_punch", "sunburst", "twinkle_spit", "glow_nap");
        add("fidgetix", "Fidgetix", MythType.SHADE, Rarity.COMMON, 13, 42, 29, 68, 1.3f, 1.2f, Temperament.CURIOUS, MoveStyle.FLOAT,
            "Hovers in place, deep in square thought. Prefers the second row of anything.", "gloom_slick", "dusk_spit", "pounce_in_dark", "boo_stomp", "dream_sip");
        add("voxelron", "Voxelron", MythType.SHADE, Rarity.RARE, 21, 61, 49, 91, 1.3f, 1.2f, Temperament.SHY, MoveStyle.FLOAT,
            "Hovers in place, deep in square thought. Dims nearby torches by accident.", "sparkle_pop", "sulk_slam", "nightmare_nibble", "boo_stomp", "dream_sip");
        add("hexoid", "Hexoid", MythType.SPARK, Rarity.UNCOMMON, 18, 59, 35, 87, 1.2f, 1.1f, Temperament.CURIOUS, MoveStyle.FLOAT,
            "Hovers in place, deep in square thought. Makes your hair stand on end, fondly.", "arc_flick", "pop_rocks", "static_nip", "pressure_release", "capacitor_nap");
        add("blockette", "Blockette", MythType.SPARK, Rarity.UNCOMMON, 18, 58, 40, 86, 1.4f, 0.9f, Temperament.CURIOUS, MoveStyle.FLOAT,
            "Spins its friends around like a clock. Zips off at the first loud noise.", "arc_flick", "static_nip", "storm_sneeze", "shock_waltz", "capacitor_nap");
        add("cubette", "Cubette", MythType.SPARK, Rarity.UNCOMMON, 19, 57, 44, 87, 1.3f, 0.9f, Temperament.NEUTRAL, MoveStyle.FLOAT,
            "A cube with a circle of tiny companions. Crackles when it is nervous.", "storm_sneeze", "thunder_hiccup", "pop_rocks", "zip_dash", "static_cling");
        add("squarly", "Squarly", MythType.SHADE, Rarity.EPIC, 23, 72, 47, 95, 1.3f, 1.2f, Temperament.CURIOUS, MoveStyle.FLOAT,
            "Spins its friends around like a clock. Prefers the second row of anything.", "sprocket_snap", "creep_nibble", "pressure_release", "gloom_slick", "dream_sip");
        add("voxelling", "Voxelling", MythType.SPARK, Rarity.RARE, 20, 60, 40, 90, 1.2f, 1.1f, Temperament.PEACEFUL, MoveStyle.FLOAT,
            "A cube with a circle of tiny companions. Can never stay quiet for long.", "thunder_hiccup", "pop_rocks", "slither_shock", "zap");
        add("hexling", "Hexling", MythType.GALE, Rarity.COMMON, 15, 49, 38, 76, 1.3f, 1.0f, Temperament.CURIOUS, MoveStyle.FLOAT,
            "A cube with a circle of tiny companions. Leaves a swirl of leaves behind.", "breeze_burst", "talon_tap", "wind_whistle", "dive_peck", "cloud_cuddle");
        add("dicix", "Dicix", MythType.SHADE, Rarity.RARE, 21, 68, 45, 95, 1.3f, 1.2f, Temperament.SHY, MoveStyle.FLOAT,
            "A cube with a circle of tiny companions. Is always three steps behind its own shadow.", "pounce_in_dark", "zap", "storm_sneeze", "nightmare_nibble");
        add("tessly", "Tessly", MythType.SPARK, Rarity.COMMON, 17, 53, 34, 66, 1.2f, 1.1f, Temperament.PEACEFUL, MoveStyle.FLOAT,
            "Hovers in place, deep in square thought. Zips off at the first loud noise.", "gleam_gavotte", "arc_flick", "static_nip", "lantern_lob");
        add("voxelette", "Voxelette", MythType.SPARK, Rarity.RARE, 18, 60, 43, 84, 1.3f, 1.0f, Temperament.SHY, MoveStyle.FLOAT,
            "A cube with a circle of tiny companions. Makes your hair stand on end, fondly.", "gearbox_grind", "cog_catapult", "static_nip", "zap");
        add("pennantling", "Pennantling", MythType.GALE, Rarity.UNCOMMON, 17, 52, 33, 78, 1.7f, 0.9f, Temperament.PEACEFUL, MoveStyle.FLOAT,
            "Glides on broad flaps like a lost kite. Leaves a swirl of leaves behind.", "dust_devil", "gust_flap", "wind_whistle", "flutter_bump", "cloud_cuddle");
        add("pennantette", "Pennantette", MythType.TIDE, Rarity.COMMON, 18, 50, 35, 69, 1.7f, 0.7f, Temperament.CURIOUS, MoveStyle.FLOAT,
            "Trails a long ribbon of whatever it likes. Spits water at arguments.", "drizzle_burst", "pearl_pop", "whirlpool_waltz", "sting_tendril", "tide_nap");
        add("ribbonina", "Ribbonina", MythType.SHADE, Rarity.UNCOMMON, 23, 53, 37, 84, 1.7f, 0.8f, Temperament.SHY, MoveStyle.FLOAT,
            "Trails a long ribbon of whatever it likes. Dims nearby torches by accident.", "nightmare_nibble", "creep_nibble", "umbrage_spin", "boo_stomp", "dream_sip");
        add("loftette", "Loftette", MythType.TIDE, Rarity.RARE, 25, 63, 43, 92, 1.8f, 0.7f, Temperament.AGGRESSIVE, MoveStyle.FLOAT,
            "Soars in lazy figure-eights. Spits water at arguments.", "belly_wave", "wet_noodle", "pearl_pop", "squirt");
        add("skatsy", "Skatsy", MythType.GALE, Rarity.COMMON, 15, 47, 32, 65, 1.8f, 0.5f, Temperament.CURIOUS, MoveStyle.FLOAT,
            "Soars in lazy figure-eights. Hates standing still in the wind.", "gust_flap", "boo_stomp", "whirl_swipe", "cotton_gust");
        add("aerier", "Aerier", MythType.TIDE, Rarity.UNCOMMON, 20, 51, 39, 76, 1.8f, 0.9f, Temperament.NEUTRAL, MoveStyle.FLOAT,
            "Trails a long ribbon of whatever it likes. Burbles when it is thinking.", "brine_bolt", "drizzle_burst", "nightmare_nibble", "dribble_dunk", "kelp_cloak");
        add("driftette", "Driftette", MythType.GALE, Rarity.COMMON, 15, 49, 34, 69, 1.8f, 0.7f, Temperament.PEACEFUL, MoveStyle.FLOAT,
            "Trails a long ribbon of whatever it likes. Whistles a tune it made up.", "wind_whistle", "breeze_burst", "drizzle_burst", "flutter_bump");
        add("aerisy", "Aerisy", MythType.SHADE, Rarity.COMMON, 17, 48, 35, 72, 1.8f, 0.5f, Temperament.PEACEFUL, MoveStyle.FLOAT,
            "Soars in lazy figure-eights. Sulks in the dark and giggles when found.", "shadow_sneeze", "pinfeather_pop", "umbrage_spin", "sulk_slam");
        add("pennanter", "Pennanter", MythType.SHADE, Rarity.UNCOMMON, 23, 61, 40, 77, 1.5f, 0.8f, Temperament.PEACEFUL, MoveStyle.FLOAT,
            "Glides on broad flaps like a lost kite. Dims nearby torches by accident.", "umbrage_spin", "dusk_spit", "whisper_beam", "sulk_slam", "dream_sip");
        add("pennantby", "Pennantby", MythType.FROST, Rarity.RARE, 22, 67, 50, 82, 1.5f, 0.5f, Temperament.CURIOUS, MoveStyle.FLOAT,
            "Glides on broad flaps like a lost kite. Shivers even in summer.", "icicle_poke", "snowball_toss", "gloom_slick", "lights_out", "hibernate_hum");
        add("skimsy", "Skimsy", MythType.FROST, Rarity.UNCOMMON, 18, 58, 41, 78, 1.8f, 0.5f, Temperament.PEACEFUL, MoveStyle.FLOAT,
            "Glides on broad flaps like a lost kite. Collects snowflakes in its fur.", "cold_snap", "noggin_bonk", "sleet_spit", "snowball_toss");
        add("ribbonette", "Ribbonette", MythType.GALE, Rarity.COMMON, 19, 53, 36, 70, 1.5f, 0.8f, Temperament.CURIOUS, MoveStyle.FLOAT,
            "Glides on broad flaps like a lost kite. Hates standing still in the wind.", "feather_dart", "whirl_swipe", "cotton_gust", "gust_flap");
        add("dirtard", "Dirtard", MythType.GROVE, Rarity.UNCOMMON, 23, 76, 54, 34, 0.9f, 0.8f, Temperament.AGGRESSIVE, MoveStyle.WALK,
            "Digs first and apologises after. Tends moss on its own back.", "spore_sprinkle", "sprout_ram", "spring_snap", "moss_slosh", "bark_up");
        add("spadesby", "Spadesby", MythType.GEAR, Rarity.UNCOMMON, 27, 75, 55, 37, 0.9f, 0.6f, Temperament.SHY, MoveStyle.WALK,
            "Big shovels, tiny eyes, huge ambitions. Ticks softly while it thinks.", "clatter_clap", "rev_and_ram", "bolt_bark", "rivet_rattle", "oil_and_polish");
        add("excavwick", "Excavwick", MythType.STONE, Rarity.UNCOMMON, 21, 68, 58, 37, 0.9f, 0.8f, Temperament.AGGRESSIVE, MoveStyle.WALK,
            "Surfaces rarely and always in a mood. Hums low when it is content.", "rockslide_rush", "quarry_quake", "crumble_cannon", "rubble_rumble");
        add("excavsby", "Excavsby", MythType.SHADE, Rarity.RARE, 29, 88, 62, 39, 0.9f, 0.9f, Temperament.AGGRESSIVE, MoveStyle.WALK,
            "Surfaces rarely and always in a mood. Prefers the second row of anything.", "creep_nibble", "sprocket_snap", "boo_stomp", "dusk_spit", "wisp_away");
        add("grubsby", "Grubsby", MythType.GEAR, Rarity.RARE, 30, 85, 65, 35, 0.9f, 0.9f, Temperament.SHY, MoveStyle.WALK,
            "Surfaces rarely and always in a mood. Ticks softly while it thinks.", "rev_and_ram", "cog_catapult", "spore_sprinkle", "moss_slosh", "oil_and_polish");
        add("dirtby", "Dirtby", MythType.FLAME, Rarity.COMMON, 20, 67, 53, 27, 0.9f, 0.8f, Temperament.TERRITORIAL, MoveStyle.WALK,
            "Surfaces rarely and always in a mood. Sneezes sparks when it gets excited.", "fireball_burp", "ember_spit", "heat_shimmer", "singe", "stoke");
        add("excavling", "Excavling", MythType.GROVE, Rarity.RARE, 29, 78, 60, 39, 0.9f, 0.8f, Temperament.NEUTRAL, MoveStyle.WALK,
            "Big shovels, tiny eyes, huge ambitions. Smells of rain on leaves.", "sprout_ram", "petal_storm", "thorn_toss", "root_slam", "bark_up");
        add("trowelard", "Trowelard", MythType.GROVE, Rarity.COMMON, 23, 73, 52, 27, 0.9f, 0.7f, Temperament.AGGRESSIVE, MoveStyle.WALK,
            "Surfaces rarely and always in a mood. Smells of rain on leaves.", "grindstone_spin", "crumble_cannon", "moss_slosh", "branch_swat", "bark_up");
        add("trowelwick", "Trowelwick", MythType.STONE, Rarity.EPIC, 32, 95, 75, 46, 0.9f, 0.9f, Temperament.NEUTRAL, MoveStyle.WALK,
            "Big shovels, tiny eyes, huge ambitions. Sinks in mud and does not mind.", "pebble_punch", "quarry_quake", "grit_grind", "geode_lob");
        add("excavette", "Excavette", MythType.STONE, Rarity.COMMON, 22, 58, 50, 30, 1.5f, 0.6f, Temperament.AGGRESSIVE, MoveStyle.WALK,
            "Digs first and apologises after. Counts its own pebbles twice.", "pincer_pinch", "spring_snap", "pressure_release", "geode_lob");
        add("moundwick", "Moundwick", MythType.SHADE, Rarity.UNCOMMON, 27, 78, 67, 34, 0.9f, 0.9f, Temperament.NEUTRAL, MoveStyle.WALK,
            "Digs first and apologises after. Is always three steps behind its own shadow.", "root_slam", "sprout_ram", "dusk_spit", "pounce_in_dark");
        add("spadewick", "Spadewick", MythType.SHADE, Rarity.COMMON, 21, 58, 43, 29, 0.9f, 0.8f, Temperament.TERRITORIAL, MoveStyle.WALK,
            "Digs first and apologises after. Dims nearby torches by accident.", "lights_out", "pounce_in_dark", "nightmare_nibble", "umbrage_spin");
        add("gambette", "Gambette", MythType.GALE, Rarity.RARE, 18, 63, 40, 95, 0.5f, 1.9f, Temperament.SHY, MoveStyle.WALK,
            "Tip-toes through puddles like they are gossip. Whistles a tune it made up.", "feather_dart", "whirl_swipe", "dive_peck", "gust_flap", "cloud_cuddle");
        add("pogostep", "Pogostep", MythType.SPARK, Rarity.RARE, 18, 61, 40, 95, 0.5f, 1.9f, Temperament.NEUTRAL, MoveStyle.WALK,
            "Walks on legs twice as long as its patience. Zips off at the first loud noise.", "thunder_hiccup", "pop_rocks", "halo_bonk", "slither_shock");
        add("tallette", "Tallette", MythType.RADIANT, Rarity.UNCOMMON, 13, 48, 27, 93, 0.5f, 1.8f, Temperament.CURIOUS, MoveStyle.WALK,
            "Walks on legs twice as long as its patience. Makes a faint bell sound when it hops.", "glint_nudge", "dust_devil", "sparkle_pop", "whirl_swipe");
        add("teeterskin", "Teeterskin", MythType.RADIANT, Rarity.UNCOMMON, 15, 50, 32, 88, 0.5f, 1.5f, Temperament.CURIOUS, MoveStyle.WALK,
            "Peers over every hedge and judges the view. Makes a faint bell sound when it hops.", "dazzle_dash", "prism_pew", "sunburst", "creep_nibble");
        add("heightstep", "Heightstep", MythType.FLAME, Rarity.EPIC, 22, 67, 47, 95, 0.5f, 1.7f, Temperament.NEUTRAL, MoveStyle.WALK,
            "Walks on legs twice as long as its patience. Sneezes sparks when it gets excited.", "smoulder_nuzzle", "umbrage_spin", "ember_spit", "creep_nibble");
        add("highard", "Highard", MythType.RADIANT, Rarity.UNCOMMON, 14, 50, 29, 89, 0.5f, 1.7f, Temperament.CURIOUS, MoveStyle.WALK,
            "Peers over every hedge and judges the view. Turns evenings into small parades.", "ribbon_lash", "gleam_gavotte", "sparkle_pop", "twinkle_spit", "glow_nap");
        add("reachette", "Reachette", MythType.GALE, Rarity.UNCOMMON, 15, 41, 30, 93, 0.5f, 1.6f, Temperament.NEUTRAL, MoveStyle.WALK,
            "Tip-toes through puddles like they are gossip. Leaves a swirl of leaves behind.", "whirl_swipe", "twister_toss", "updraft_slam", "gust_flap");
        add("stretching", "Stretching", MythType.GALE, Rarity.COMMON, 14, 41, 27, 91, 0.5f, 1.7f, Temperament.CURIOUS, MoveStyle.WALK,
            "Walks on legs twice as long as its patience. Rides every breeze it finds.", "dive_peck", "updraft_slam", "cotton_gust", "gloom_slick", "cloud_cuddle");
    }
    private static void roster10() {
        add("stiltula", "Stiltula", MythType.RADIANT, Rarity.EPIC, 22, 68, 40, 95, 0.5f, 1.5f, Temperament.NEUTRAL, MoveStyle.WALK,
            "Tip-toes through puddles like they are gossip. Makes a faint bell sound when it hops.", "sparkle_pop", "umbrage_spin", "glint_nudge", "creep_nibble", "shine_shield");
        add("tipard", "Tipard", MythType.SPARK, Rarity.RARE, 20, 55, 41, 95, 0.7f, 1.9f, Temperament.PEACEFUL, MoveStyle.WALK,
            "Peers over every hedge and judges the view. Crackles when it is nervous.", "storm_sneeze", "slither_shock", "shock_waltz", "thunder_hiccup", "capacitor_nap");
        add("pogoette", "Pogoette", MythType.GALE, Rarity.COMMON, 12, 44, 29, 82, 0.5f, 1.9f, Temperament.CURIOUS, MoveStyle.WALK,
            "Walks on legs twice as long as its patience. Whistles a tune it made up.", "dust_devil", "cotton_gust", "talon_tap", "gust_flap");
        add("tipskin", "Tipskin", MythType.RADIANT, Rarity.COMMON, 15, 37, 26, 93, 0.5f, 1.9f, Temperament.CURIOUS, MoveStyle.WALK,
            "Peers over every hedge and judges the view. Glints whenever someone looks its way.", "ribbon_lash", "halo_bonk", "prism_pew", "glitter_spin");
        add("armadino", "Armadino", MythType.GEAR, Rarity.RARE, 29, 67, 95, 35, 0.9f, 0.9f, Temperament.PEACEFUL, MoveStyle.WADDLE,
            "Rolls into a ball at the first sign of anything. Ticks softly while it thinks.", "pressure_release", "bolt_bark", "steam_squeak", "chain_flail", "oil_and_polish");
        add("pillula", "Pillula", MythType.FLAME, Rarity.COMMON, 18, 50, 74, 22, 1.0f, 0.6f, Temperament.PEACEFUL, MoveStyle.WADDLE,
            "Rolls into a ball at the first sign of anything. Sneezes sparks when it gets excited.", "smoulder_nuzzle", "fireball_burp", "wick_flare", "bonfire_stomp");
        add("segmard", "Segmard", MythType.GROVE, Rarity.RARE, 27, 75, 95, 35, 0.9f, 0.9f, Temperament.AGGRESSIVE, MoveStyle.WADDLE,
            "Plates clack when it walks. Sprouts something new every morning.", "petal_storm", "pollen_puff", "tremor_tap", "leaf_whap");
        add("clackard", "Clackard", MythType.FROST, Rarity.COMMON, 21, 49, 83, 24, 1.0f, 0.9f, Temperament.PEACEFUL, MoveStyle.WADDLE,
            "Hard outside, softest inside, and annoyed about both. Shivers even in summer.", "cold_snap", "noggin_bonk", "crumble_cannon", "sleet_spit");
        add("cuirent", "Cuirent", MythType.GROVE, Rarity.COMMON, 20, 47, 70, 29, 0.8f, 0.9f, Temperament.NEUTRAL, MoveStyle.WADDLE,
            "Plates clack when it walks. Naps through spring and wakes for autumn.", "root_slam", "sprocket_snap", "pollen_puff", "vine_lash", "bark_up");
        add("tuckard", "Tuckard", MythType.FLAME, Rarity.COMMON, 16, 50, 70, 24, 0.8f, 0.7f, Temperament.SHY, MoveStyle.WADDLE,
            "Rolls into a ball at the first sign of anything. Hums softly while it glows.", "wax_drip", "bolt_bark", "wick_flare", "hot_potato");
        add("clackby", "Clackby", MythType.GROVE, Rarity.UNCOMMON, 20, 56, 75, 29, 0.9f, 0.8f, Temperament.PEACEFUL, MoveStyle.WADDLE,
            "Hard outside, softest inside, and annoyed about both. Naps through spring and wakes for autumn.", "wick_flare", "vine_lash", "backdraft", "thorn_toss", "photosynth_nap");
        add("armadby", "Armadby", MythType.GEAR, Rarity.RARE, 24, 62, 93, 30, 0.9f, 0.9f, Temperament.PEACEFUL, MoveStyle.WADDLE,
            "Rolls into a ball at the first sign of anything. Never loses a screw, just misplaces it.", "spring_snap", "chain_flail", "pressure_release", "cog_catapult", "oil_and_polish");
        add("bundlling", "Bundlling", MythType.GEAR, Rarity.UNCOMMON, 19, 56, 85, 25, 0.9f, 0.8f, Temperament.NEUTRAL, MoveStyle.WADDLE,
            "Hard outside, softest inside, and annoyed about both. Rattles with joy and with worry.", "clatter_clap", "cog_catapult", "bolt_bark", "chain_flail");
        add("curlard", "Curlard", MythType.STONE, Rarity.UNCOMMON, 20, 52, 82, 26, 0.9f, 0.9f, Temperament.TERRITORIAL, MoveStyle.WADDLE,
            "Rolls into a ball at the first sign of anything. Counts its own pebbles twice.", "crumble_cannon", "tremor_tap", "rubble_rumble", "grit_grind");
        add("armadula", "Armadula", MythType.FLAME, Rarity.UNCOMMON, 22, 61, 91, 31, 0.8f, 0.7f, Temperament.SHY, MoveStyle.WADDLE,
            "Rolls into a ball at the first sign of anything. Leaves tiny scorch marks on its favourite things.", "singe", "flare_gun", "bonfire_stomp", "heat_shimmer");
        add("bundlby", "Bundlby", MythType.STONE, Rarity.UNCOMMON, 19, 57, 90, 24, 0.7f, 0.9f, Temperament.PEACEFUL, MoveStyle.WADDLE,
            "Plates clack when it walks. Counts its own pebbles twice.", "geode_lob", "clatter_clap", "grindstone_spin", "pebble_punch");
        add("monumex", "Monumex", MythType.FLAME, Rarity.UNCOMMON, 20, 62, 61, 52, 0.9f, 1.2f, Temperament.NEUTRAL, MoveStyle.HOP,
            "Hops carefully so nothing topples. Sneezes sparks when it gets excited.", "flare_gun", "wick_flare", "rockslide_rush", "hot_potato");
        add("trifacus", "Trifacus", MythType.STONE, Rarity.UNCOMMON, 23, 66, 58, 47, 0.9f, 0.9f, Temperament.PEACEFUL, MoveStyle.HOP,
            "Hops carefully so nothing topples. Hums low when it is content.", "rubble_rumble", "grindstone_spin", "geode_lob", "quarry_quake");
        add("pagodby", "Pagodby", MythType.GROVE, Rarity.COMMON, 21, 54, 52, 44, 0.9f, 1.1f, Temperament.CURIOUS, MoveStyle.HOP,
            "A stack of faces that all disagree. Smells of rain on leaves.", "glint_nudge", "bramble_hug", "thorn_toss", "spore_sprinkle");
        add("monumby", "Monumby", MythType.RADIANT, Rarity.EPIC, 30, 80, 72, 57, 0.9f, 1.1f, Temperament.NEUTRAL, MoveStyle.HOP,
            "Hops carefully so nothing topples. Turns evenings into small parades.", "sunburst", "dazzle_dash", "ribbon_lash", "twinkle_spit");
        add("stackling", "Stackling", MythType.STONE, Rarity.RARE, 23, 70, 64, 56, 0.5f, 1.3f, Temperament.NEUTRAL, MoveStyle.HOP,
            "Three heads, one opinion, short legs. Counts its own pebbles twice.", "pincer_pinch", "quarry_quake", "crumble_cannon", "pounce_in_dark", "stoneface");
        add("trifacby", "Trifacby", MythType.GROVE, Rarity.UNCOMMON, 22, 59, 56, 48, 0.9f, 0.9f, Temperament.CURIOUS, MoveStyle.HOP,
            "A stack of faces that all disagree. Sprouts something new every morning.", "sunbeam_sip", "fizzle_bolt", "root_slam", "vine_lash");
        add("carvex", "Carvex", MythType.STONE, Rarity.COMMON, 18, 54, 48, 44, 0.9f, 1.2f, Temperament.SHY, MoveStyle.HOP,
            "Three heads, one opinion, short legs. Sinks in mud and does not mind.", "quarry_quake", "rubble_rumble", "gravel_gob", "slither_shock", "moss_over");
        add("stackola", "Stackola", MythType.FLAME, Rarity.UNCOMMON, 20, 54, 54, 50, 0.9f, 1.1f, Temperament.CURIOUS, MoveStyle.HOP,
            "Three heads, one opinion, short legs. Hums softly while it glows.", "heat_shimmer", "fireball_burp", "ash_fling", "smoulder_nuzzle", "hearth_hug");
        add("trifacino", "Trifacino", MythType.SHADE, Rarity.UNCOMMON, 23, 62, 62, 57, 0.9f, 0.9f, Temperament.TERRITORIAL, MoveStyle.HOP,
            "Three heads, one opinion, short legs. Sulks in the dark and giggles when found.", "sulk_slam", "lights_out", "shadow_sneeze", "crumble_cannon", "wisp_away");
        add("whittus", "Whittus", MythType.STONE, Rarity.COMMON, 18, 56, 47, 50, 0.9f, 1.3f, Temperament.NEUTRAL, MoveStyle.HOP,
            "A stack of faces that all disagree. Counts its own pebbles twice.", "tremor_tap", "pincer_pinch", "bramble_hug", "geode_lob");
        add("ziggex", "Ziggex", MythType.STONE, Rarity.COMMON, 17, 55, 45, 46, 0.9f, 1.1f, Temperament.TERRITORIAL, MoveStyle.HOP,
            "Three heads, one opinion, short legs. Grows moss in a very particular place.", "rockslide_rush", "grit_grind", "grindstone_spin", "gravel_gob");
        add("totemby", "Totemby", MythType.RADIANT, Rarity.RARE, 30, 73, 66, 68, 0.9f, 1.3f, Temperament.AGGRESSIVE, MoveStyle.HOP,
            "A stack of faces that all disagree. Throws sparkles when proud.", "glint_nudge", "glitter_spin", "ribbon_lash", "prism_pew");
        add("tinklette", "Tinklette", MythType.STONE, Rarity.COMMON, 17, 55, 52, 46, 0.5f, 0.8f, Temperament.NEUTRAL, MoveStyle.SCUTTLE,
            "Clicks along on little feet, humming softly. Counts its own pebbles twice.", "tremor_tap", "grindstone_spin", "pebble_punch", "gravel_gob");
        add("prismling", "Prismling", MythType.STONE, Rarity.COMMON, 19, 53, 46, 46, 0.4f, 1.2f, Temperament.SHY, MoveStyle.SCUTTLE,
            "Shards that chime when it gets annoyed. Counts its own pebbles twice.", "pincer_pinch", "clatter_clap", "gearbox_grind", "dust_cough");
        add("shardite", "Shardite", MythType.FROST, Rarity.COMMON, 17, 50, 60, 50, 0.5f, 1.1f, Temperament.CURIOUS, MoveStyle.SCUTTLE,
            "Clicks along on little feet, humming softly. Breathes tiny clouds when it laughs.", "snowball_toss", "cold_snap", "slush_slap", "frost_breath");
        add("quartzoid", "Quartzoid", MythType.STONE, Rarity.RARE, 24, 70, 65, 64, 0.4f, 1.3f, Temperament.SHY, MoveStyle.SCUTTLE,
            "Shards that chime when it gets annoyed. Sinks in mud and does not mind.", "twinkle_spit", "pincer_pinch", "dust_cough", "quarry_quake", "moss_over");
        add("prismoid", "Prismoid", MythType.RADIANT, Rarity.UNCOMMON, 17, 58, 59, 44, 0.4f, 1.0f, Temperament.CURIOUS, MoveStyle.SCUTTLE,
            "Shards that chime when it gets annoyed. Turns evenings into small parades.", "prism_pew", "gleam_gavotte", "rockslide_rush", "dazzle_dash");
        add("clinkia", "Clinkia", MythType.FROST, Rarity.COMMON, 17, 47, 51, 42, 0.5f, 0.9f, Temperament.SHY, MoveStyle.SCUTTLE,
            "Shards that chime when it gets annoyed. Frosts the grass where it sleeps.", "slush_slap", "frost_breath", "shiver_wave", "snowdrift_slam", "hibernate_hum");
        add("selenby", "Selenby", MythType.STONE, Rarity.COMMON, 16, 51, 48, 45, 0.5f, 1.0f, Temperament.SHY, MoveStyle.SCUTTLE,
            "Grows a new spike whenever it has a big idea. Hums low when it is content.", "rockslide_rush", "gravel_gob", "tremor_tap", "zap", "moss_over");
        add("drusite", "Drusite", MythType.STONE, Rarity.RARE, 21, 66, 68, 49, 0.4f, 0.9f, Temperament.CURIOUS, MoveStyle.SCUTTLE,
            "Shards that chime when it gets annoyed. Grows moss in a very particular place.", "crumble_cannon", "cold_snap", "shiver_wave", "grit_grind");
        add("shardby", "Shardby", MythType.FROST, Rarity.COMMON, 18, 52, 50, 40, 0.4f, 1.3f, Temperament.SHY, MoveStyle.SCUTTLE,
            "Shards that chime when it gets annoyed. Collects snowflakes in its fur.", "glide_tackle", "cold_snap", "snowball_toss", "thunder_hiccup", "hibernate_hum");
        add("prismine", "Prismine", MythType.FROST, Rarity.UNCOMMON, 22, 56, 57, 57, 0.4f, 1.3f, Temperament.SHY, MoveStyle.SCUTTLE,
            "Grows a new spike whenever it has a big idea. Breathes tiny clouds when it laughs.", "bolt_bark", "clatter_clap", "icicle_poke", "snowball_toss", "hibernate_hum");
        add("drusia", "Drusia", MythType.FROST, Rarity.RARE, 22, 63, 64, 55, 0.4f, 1.4f, Temperament.PEACEFUL, MoveStyle.SCUTTLE,
            "Grows a new spike whenever it has a big idea. Frosts the grass where it sleeps.", "cold_snap", "lantern_lob", "sleet_spit", "chill_nudge", "hibernate_hum");
        add("gemling", "Gemling", MythType.STONE, Rarity.UNCOMMON, 18, 56, 61, 47, 0.4f, 1.2f, Temperament.TERRITORIAL, MoveStyle.SCUTTLE,
            "Shards that chime when it gets annoyed. Hums low when it is content.", "rockslide_rush", "grindstone_spin", "geode_lob", "tremor_tap");
        add("rivetex", "Rivetex", MythType.FLAME, Rarity.COMMON, 18, 47, 50, 40, 0.8f, 1.1f, Temperament.NEUTRAL, MoveStyle.WALK,
            "Chugs forward on treads and good intentions. Sneezes sparks when it gets excited.", "fireball_burp", "piston_punch", "bonfire_stomp", "kindle_rush", "stoke");
        add("tinkerling", "Tinkerling", MythType.SPARK, Rarity.COMMON, 19, 46, 55, 32, 0.8f, 1.1f, Temperament.CURIOUS, MoveStyle.WALK,
            "A tidy little machine with one very big lens. Can never stay quiet for long.", "tremor_tap", "fizzle_bolt", "pop_rocks", "tangle_zap");
        add("mechanex", "Mechanex", MythType.STONE, Rarity.UNCOMMON, 22, 48, 71, 39, 0.9f, 1.1f, Temperament.NEUTRAL, MoveStyle.WALK,
            "Chugs forward on treads and good intentions. Grows moss in a very particular place.", "rubble_rumble", "gravel_gob", "backdraft", "smoulder_nuzzle", "shell_up");
        add("crankron", "Crankron", MythType.GEAR, Rarity.COMMON, 21, 50, 62, 39, 0.9f, 1.1f, Temperament.NEUTRAL, MoveStyle.WALK,
            "Whirs happily and ticks when worried. Oils itself with berry juice.", "rivet_rattle", "cog_catapult", "pressure_release", "spring_snap");
        add("boltin", "Boltin", MythType.SPARK, Rarity.UNCOMMON, 19, 55, 70, 44, 0.8f, 1.1f, Temperament.NEUTRAL, MoveStyle.WALK,
            "Whirs happily and ticks when worried. Crackles when it is nervous.", "slush_slap", "zap", "jolt_jab", "shiver_wave", "static_cling");
        add("boltby", "Boltby", MythType.GEAR, Rarity.RARE, 26, 63, 77, 50, 0.8f, 1.1f, Temperament.CURIOUS, MoveStyle.WALK,
            "A tidy little machine with one very big lens. Rattles with joy and with worry.", "snowdrift_slam", "rev_and_ram", "flurry_pop", "steam_squeak", "oil_and_polish");
        add("widgling", "Widgling", MythType.GEAR, Rarity.EPIC, 26, 78, 94, 57, 0.8f, 1.1f, Temperament.NEUTRAL, MoveStyle.WALK,
            "A tidy little machine with one very big lens. Never loses a screw, just misplaces it.", "rivet_rattle", "cog_catapult", "rev_and_ram", "pressure_release", "clank_guard");
        add("widgby", "Widgby", MythType.STONE, Rarity.UNCOMMON, 22, 56, 64, 44, 0.8f, 1.1f, Temperament.SHY, MoveStyle.WALK,
            "Chugs forward on treads and good intentions. Sinks in mud and does not mind.", "rubble_rumble", "shock_waltz", "storm_sneeze", "dust_cough", "moss_over");
        add("clankby", "Clankby", MythType.FLAME, Rarity.COMMON, 17, 51, 54, 38, 0.9f, 1.2f, Temperament.SHY, MoveStyle.WALK,
            "A tidy little machine with one very big lens. Warms cold hands without being asked.", "ember_spit", "wick_flare", "hot_potato", "fireball_burp", "hearth_hug");
        add("chuggby", "Chuggby", MythType.FLAME, Rarity.RARE, 22, 61, 75, 49, 0.9f, 1.1f, Temperament.NEUTRAL, MoveStyle.WALK,
            "Whirs happily and ticks when worried. Warms cold hands without being asked.", "ember_spit", "zip_dash", "hot_potato", "wick_flare");
        add("servex", "Servex", MythType.SPARK, Rarity.COMMON, 18, 49, 54, 39, 0.8f, 1.1f, Temperament.PEACEFUL, MoveStyle.WALK,
            "A tidy little machine with one very big lens. Makes your hair stand on end, fondly.", "zip_dash", "storm_sneeze", "slither_shock", "thunder_hiccup", "capacitor_nap");
        add("clankling", "Clankling", MythType.FLAME, Rarity.EPIC, 29, 71, 82, 59, 0.6f, 1.1f, Temperament.CURIOUS, MoveStyle.WALK,
            "A tidy little machine with one very big lens. Hums softly while it glows.", "ash_fling", "singe", "jolt_jab", "backdraft");
        add("zinnina", "Zinnina", MythType.RADIANT, Rarity.UNCOMMON, 20, 50, 45, 60, 0.7f, 1.2f, Temperament.PEACEFUL, MoveStyle.HOP,
            "Nods along to every conversation. Turns evenings into small parades.", "halo_bonk", "glitter_spin", "talon_tap", "sparkle_pop");
        add("pollenette", "Pollenette", MythType.GROVE, Rarity.COMMON, 15, 47, 39, 64, 0.7f, 1.1f, Temperament.SHY, MoveStyle.HOP,
            "Follows the sun in laps around the meadow. Sprouts something new every morning.", "sprout_ram", "petal_storm", "moss_slosh", "barb_barrage");
        add("butterette", "Butterette", MythType.RADIANT, Rarity.RARE, 24, 62, 50, 78, 0.7f, 1.2f, Temperament.TERRITORIAL, MoveStyle.HOP,
            "Follows the sun in laps around the meadow. Makes a faint bell sound when it hops.", "gleam_gavotte", "twinkle_spit", "ribbon_lash", "sunburst", "shine_shield");
        add("bloomette", "Bloomette", MythType.VENOM, Rarity.RARE, 22, 54, 52, 88, 0.7f, 1.3f, Temperament.AGGRESSIVE, MoveStyle.HOP,
            "Nods along to every conversation. Is proud of its own smell.", "sunburst", "fever_gaze", "gooey_grab", "glitter_spin", "rubbery_hide");
        add("marigling", "Marigling", MythType.RADIANT, Rarity.COMMON, 18, 44, 40, 64, 0.8f, 1.2f, Temperament.CURIOUS, MoveStyle.HOP,
            "Follows the sun in laps around the meadow. Throws sparkles when proud.", "twinkle_spit", "lantern_lob", "dazzle_dash", "glitter_spin", "glow_nap");
        add("tulipola", "Tulipola", MythType.FLAME, Rarity.UNCOMMON, 19, 52, 45, 62, 0.8f, 1.2f, Temperament.PEACEFUL, MoveStyle.HOP,
            "A flower with feet and a very sunny outlook. Leaves tiny scorch marks on its favourite things.", "gust_flap", "kindle_rush", "wax_drip", "updraft_slam");
        add("butterina", "Butterina", MythType.RADIANT, Rarity.COMMON, 18, 49, 37, 67, 0.7f, 1.2f, Temperament.SHY, MoveStyle.HOP,
            "A flower with feet and a very sunny outlook. Turns evenings into small parades.", "gas_giggle", "twinkle_spit", "tail_prick", "halo_bonk");
        add("marigola", "Marigola", MythType.RADIANT, Rarity.COMMON, 14, 39, 39, 59, 0.7f, 1.2f, Temperament.CURIOUS, MoveStyle.HOP,
            "A flower with feet and a very sunny outlook. Glints whenever someone looks its way.", "dazzle_dash", "prism_pew", "glitter_spin", "gleam_gavotte", "glow_nap");
        add("blossling", "Blossling", MythType.RADIANT, Rarity.COMMON, 16, 47, 36, 62, 0.7f, 1.3f, Temperament.NEUTRAL, MoveStyle.HOP,
            "A flower with feet and a very sunny outlook. Throws sparkles when proud.", "nibble_nip", "prism_pew", "sunburst", "glint_nudge");
        add("bloomby", "Bloomby", MythType.RADIANT, Rarity.UNCOMMON, 21, 52, 38, 72, 0.8f, 1.4f, Temperament.AGGRESSIVE, MoveStyle.HOP,
            "Nods along to every conversation. Throws sparkles when proud.", "glint_nudge", "root_slam", "thorn_toss", "sparkle_pop");
        add("marigette", "Marigette", MythType.FLAME, Rarity.COMMON, 17, 42, 38, 69, 0.7f, 1.3f, Temperament.SHY, MoveStyle.HOP,
            "A flower with feet and a very sunny outlook. Warms cold hands without being asked.", "backdraft", "ember_spit", "wax_drip", "singe");
        add("blossette", "Blossette", MythType.GALE, Rarity.UNCOMMON, 20, 51, 42, 70, 0.7f, 1.3f, Temperament.NEUTRAL, MoveStyle.HOP,
            "Nods along to every conversation. Hates standing still in the wind.", "dust_devil", "dive_peck", "talon_tap", "cotton_gust");
        add("scrambling", "Scrambling", MythType.GALE, Rarity.EPIC, 25, 73, 71, 79, 0.5f, 1.0f, Temperament.CURIOUS, MoveStyle.HOP,
            "Still wearing half of its shell. Leaves a swirl of leaves behind.", "dive_peck", "breeze_burst", "halo_bonk", "cotton_gust");
        add("poachbert", "Poachbert", MythType.FLAME, Rarity.RARE, 23, 57, 67, 70, 0.8f, 0.8f, Temperament.TERRITORIAL, MoveStyle.HOP,
            "Peeks out of its jagged crown and chirps. Sneezes sparks when it gets excited.", "ash_fling", "ruckus", "pebble_flick", "kindle_rush", "stoke");
        add("yolkling", "Yolkling", MythType.GALE, Rarity.UNCOMMON, 18, 44, 54, 66, 0.6f, 0.9f, Temperament.PEACEFUL, MoveStyle.HOP,
            "Hatched yesterday and has opinions already. Leaves a swirl of leaves behind.", "dive_peck", "wet_noodle", "drizzle_burst", "pinfeather_pop", "cloud_cuddle");
        add("poachie", "Poachie", MythType.RADIANT, Rarity.EPIC, 27, 69, 73, 95, 0.5f, 1.1f, Temperament.CURIOUS, MoveStyle.HOP,
            "Hatched yesterday and has opinions already. Makes a faint bell sound when it hops.", "lantern_lob", "halo_bonk", "gleam_gavotte", "fin_flick");
        add("crackby", "Crackby", MythType.TIDE, Rarity.RARE, 23, 59, 67, 78, 0.8f, 1.1f, Temperament.PEACEFUL, MoveStyle.HOP,
            "Still wearing half of its shell. Burbles when it is thinking.", "squirt", "dribble_dunk", "belly_wave", "whirlpool_waltz", "bubble_mend");
        add("egglet", "Egglet", MythType.TIDE, Rarity.UNCOMMON, 18, 53, 60, 53, 0.7f, 0.8f, Temperament.NEUTRAL, MoveStyle.HOP,
            "Hatched yesterday and has opinions already. Always slightly damp, always cheerful.", "sunburst", "brine_bolt", "halo_bonk", "bubble_barge");
        add("yolkino", "Yolkino", MythType.NORMAL, Rarity.UNCOMMON, 18, 52, 50, 58, 0.5f, 0.8f, Temperament.PEACEFUL, MoveStyle.HOP,
            "Peeks out of its jagged crown and chirps. Smells faintly of warm bread.", "tantrum", "spit_wad", "pillow_bonk", "ruckus", "snack_break");
        add("benedbert", "Benedbert", MythType.TIDE, Rarity.COMMON, 19, 48, 57, 52, 0.5f, 0.9f, Temperament.NEUTRAL, MoveStyle.HOP,
            "Hatched yesterday and has opinions already. Burbles when it is thinking.", "updraft_slam", "feather_dart", "squirt", "sting_tendril", "kelp_cloak");
        add("poachlet", "Poachlet", MythType.GALE, Rarity.EPIC, 26, 75, 73, 76, 0.8f, 1.1f, Temperament.SHY, MoveStyle.HOP,
            "Peeks out of its jagged crown and chirps. Hates standing still in the wind.", "whirl_swipe", "breeze_burst", "heat_shimmer", "wind_whistle");
        add("yolkbert", "Yolkbert", MythType.GALE, Rarity.COMMON, 16, 47, 48, 62, 0.7f, 0.8f, Temperament.PEACEFUL, MoveStyle.HOP,
            "Still wearing half of its shell. Hates standing still in the wind.", "cotton_gust", "whirl_swipe", "dust_devil", "twister_toss", "cloud_cuddle");
        add("scrambbert", "Scrambbert", MythType.NORMAL, Rarity.UNCOMMON, 20, 45, 49, 62, 0.5f, 0.8f, Temperament.CURIOUS, MoveStyle.HOP,
            "Still wearing half of its shell. Likes being counted, loudly.", "noodle_slap", "hot_potato", "pebble_flick", "mega_sneeze", "snack_break");
        add("ovaby", "Ovaby", MythType.FLAME, Rarity.EPIC, 26, 75, 73, 86, 0.8f, 0.8f, Temperament.PEACEFUL, MoveStyle.HOP,
            "Peeks out of its jagged crown and chirps. Leaves tiny scorch marks on its favourite things.", "bonfire_stomp", "singe", "ember_spit", "smoulder_nuzzle", "hearth_hug");
        add("squishoodle", "Squishoodle", MythType.SHADE, Rarity.UNCOMMON, 26, 48, 54, 57, 0.8f, 0.8f, Temperament.SHY, MoveStyle.WADDLE,
            "Mostly goo, partly opinion. Prefers the second row of anything.", "lights_out", "creep_nibble", "arc_flick", "gloom_slick", "dream_sip");
        add("globula", "Globula", MythType.NORMAL, Rarity.COMMON, 22, 49, 49, 44, 0.5f, 0.8f, Temperament.CURIOUS, MoveStyle.WADDLE,
            "A lump that thinks it is a hero. Collects shiny pebbles and forgets where.", "pillow_bonk", "tackle", "mega_sneeze", "confetti_pop");
        add("mushula", "Mushula", MythType.NORMAL, Rarity.COMMON, 24, 46, 44, 44, 1.1f, 0.8f, Temperament.NEUTRAL, MoveStyle.WADDLE,
            "Mostly goo, partly opinion. Naps in sunbeams and calls it training.", "tangle_zap", "tackle", "lullaby_puff", "storm_sneeze", "brace_up");
        add("gunkwick", "Gunkwick", MythType.NORMAL, Rarity.COMMON, 25, 48, 48, 47, 0.9f, 0.9f, Temperament.NEUTRAL, MoveStyle.WADDLE,
            "A lump that thinks it is a hero. Naps in sunbeams and calls it training.", "scuffle", "noodle_slap", "mega_sneeze", "stink_eye", "brace_up");
        add("stubworth", "Stubworth", MythType.TIDE, Rarity.EPIC, 39, 64, 93, 60, 0.6f, 1.4f, Temperament.NEUTRAL, MoveStyle.WADDLE,
            "Too round to fall over, too proud to admit it. Burbles when it is thinking.", "whirlpool_waltz", "brine_bolt", "ink_blot", "fin_flick");
        add("snugby", "Snugby", MythType.FROST, Rarity.UNCOMMON, 26, 53, 74, 52, 0.8f, 1.0f, Temperament.PEACEFUL, MoveStyle.WADDLE,
            "Stands up straight for photos and nothing else. Shivers even in summer.", "snowdrift_slam", "pebble_flick", "glide_tackle", "flurry_pop", "hibernate_hum");
        add("dumpington", "Dumpington", MythType.NORMAL, Rarity.RARE, 31, 55, 63, 55, 0.7f, 1.0f, Temperament.AGGRESSIVE, MoveStyle.WADDLE,
            "Stands up straight for photos and nothing else. Smells faintly of warm bread.", "mega_sneeze", "steamroll", "snowball_toss", "lullaby_puff");
        add("tubling", "Tubling", MythType.NORMAL, Rarity.UNCOMMON, 24, 56, 58, 44, 0.9f, 1.3f, Temperament.NEUTRAL, MoveStyle.WADDLE,
            "Too round to fall over, too proud to admit it. Likes being counted, loudly.", "tantrum", "scuffle", "snowdrift_slam", "pebble_flick", "brace_up");
        add("hulkback", "Hulkback", MythType.NORMAL, Rarity.UNCOMMON, 27, 58, 67, 37, 1.5f, 1.1f, Temperament.TERRITORIAL, MoveStyle.WALK,
            "Moves like a wheelbarrow with a plan. Collects shiny pebbles and forgets where.", "tantrum", "scuffle", "belly_flop", "pebble_flick", "brace_up");
        add("muckhoof", "Muckhoof", MythType.FLAME, Rarity.COMMON, 20, 44, 56, 32, 1.4f, 1.2f, Temperament.NEUTRAL, MoveStyle.WALK,
            "Stubborn, loyal and heavier than it looks. Warms cold hands without being asked.", "drizzle_burst", "smoulder_nuzzle", "whirlpool_waltz", "fireball_burp", "stoke");
        add("trudador", "Trudador", MythType.GROVE, Rarity.UNCOMMON, 25, 66, 60, 45, 1.5f, 1.2f, Temperament.TERRITORIAL, MoveStyle.WALK,
            "Stubborn, loyal and heavier than it looks. Sprouts something new every morning.", "seed_spit", "spore_sprinkle", "root_slam", "vine_lash", "bark_up");
        add("brunton", "Brunton", MythType.GROVE, Rarity.EPIC, 30, 74, 81, 53, 1.4f, 1.2f, Temperament.TERRITORIAL, MoveStyle.WALK,
            "Stubborn, loyal and heavier than it looks. Smells of rain on leaves.", "shiver_wave", "tangle_stomp", "sprout_ram", "moss_slosh");
        add("lungeador", "Lungeador", MythType.SPARK, Rarity.UNCOMMON, 19, 55, 38, 84, 1.8f, 1.3f, Temperament.CURIOUS, MoveStyle.WALK,
            "Lean, quick and permanently late. Makes your hair stand on end, fondly.", "shock_waltz", "slither_shock", "static_nip", "zap", "capacitor_nap");
        add("fleetelle", "Fleetelle", MythType.VENOM, Rarity.COMMON, 16, 48, 30, 70, 1.7f, 1.2f, Temperament.CURIOUS, MoveStyle.WALK,
            "All legs and long tail, and it knows it. Is proud of its own smell.", "talon_tap", "mist_mutter", "gooey_grab", "breeze_burst");
    }
    private static void roster11() {
        add("swiftling", "Swiftling", MythType.SHADE, Rarity.EPIC, 27, 83, 51, 95, 1.7f, 1.2f, Temperament.AGGRESSIVE, MoveStyle.WALK,
            "All legs and long tail, and it knows it. Prefers the second row of anything.", "shadow_sneeze", "spore_burst", "nibble_nip", "puddle_lunge");
        add("vaultling", "Vaultling", MythType.GALE, Rarity.UNCOMMON, 17, 61, 38, 82, 2.0f, 0.9f, Temperament.TERRITORIAL, MoveStyle.WALK,
            "All legs and long tail, and it knows it. Hates standing still in the wind.", "talon_tap", "pinfeather_pop", "updraft_slam", "flutter_bump");
        add("pluckette", "Pluckette", MythType.NORMAL, Rarity.RARE, 23, 61, 51, 91, 0.9f, 0.7f, Temperament.TERRITORIAL, MoveStyle.HOP,
            "Hops everywhere out of principle. Smells faintly of warm bread.", "scuffle", "storm_sneeze", "shock_waltz", "confetti_pop");
        add("squeakkin", "Squeakkin", MythType.GALE, Rarity.RARE, 23, 50, 48, 85, 0.9f, 1.0f, Temperament.AGGRESSIVE, MoveStyle.HOP,
            "Flaps for emphasis, not lift. Hates standing still in the wind.", "flutter_bump", "breeze_burst", "talon_tap", "twister_toss", "tuck_and_drift");
        add("pluckling", "Pluckling", MythType.FLAME, Rarity.COMMON, 17, 43, 32, 63, 0.9f, 1.1f, Temperament.SHY, MoveStyle.HOP,
            "Flaps for emphasis, not lift. Sneezes sparks when it gets excited.", "heat_shimmer", "singe", "ash_fling", "backdraft");
        add("trillling", "Trillling", MythType.FLAME, Rarity.UNCOMMON, 17, 49, 45, 77, 0.9f, 1.0f, Temperament.PEACEFUL, MoveStyle.HOP,
            "Hops everywhere out of principle. Hums softly while it glows.", "wax_drip", "glitter_spin", "wick_flare", "smoulder_nuzzle");
        add("slenderley", "Slenderley", MythType.TIDE, Rarity.COMMON, 13, 43, 29, 69, 0.8f, 2.4f, Temperament.SHY, MoveStyle.WALK,
            "Stands on one leg and judges you. Spits water at arguments.", "splash", "brine_bolt", "bubble_barge", "drizzle_burst");
        add("pondella", "Pondella", MythType.GROVE, Rarity.COMMON, 13, 43, 31, 71, 0.8f, 1.6f, Temperament.TERRITORIAL, MoveStyle.WALK,
            "Stands on one leg and judges you. Naps through spring and wakes for autumn.", "pollen_puff", "sprout_ram", "bramble_hug", "root_slam");
        add("longella", "Longella", MythType.GALE, Rarity.UNCOMMON, 18, 56, 40, 91, 0.8f, 1.8f, Temperament.SHY, MoveStyle.WALK,
            "Stands on one leg and judges you. Whistles a tune it made up.", "pinfeather_pop", "dive_peck", "ink_blot", "gust_flap");
        add("lankwick", "Lankwick", MythType.GALE, Rarity.COMMON, 15, 37, 33, 66, 0.8f, 1.8f, Temperament.TERRITORIAL, MoveStyle.WALK,
            "Elegant until it sneezes. Whistles a tune it made up.", "dust_devil", "gust_flap", "whirl_swipe", "feather_dart", "tuck_and_drift");
        add("scarfora", "Scarfora", MythType.VENOM, Rarity.UNCOMMON, 18, 74, 35, 64, 1.9f, 0.4f, Temperament.PEACEFUL, MoveStyle.SCUTTLE,
            "Pours itself across the ground. Not as dangerous as it pretends.", "thorn_toss", "spore_burst", "barb_barrage", "tail_prick");
        add("hissex", "Hissex", MythType.VENOM, Rarity.RARE, 18, 69, 42, 85, 2.0f, 0.6f, Temperament.AGGRESSIVE, MoveStyle.SCUTTLE,
            "Pours itself across the ground. Leaves a faint green shimmer on the ground.", "tail_prick", "fin_flick", "barb_barrage", "belly_wave");
        add("loopard", "Loopard", MythType.VENOM, Rarity.COMMON, 15, 62, 33, 66, 2.0f, 0.4f, Temperament.TERRITORIAL, MoveStyle.SCUTTLE,
            "Moves in an S and thinks in a Z. Is proud of its own smell.", "barb_barrage", "gas_giggle", "belly_wave", "nibble_nip");
        add("wrigora", "Wrigora", MythType.FLAME, Rarity.UNCOMMON, 17, 67, 46, 73, 2.0f, 0.4f, Temperament.SHY, MoveStyle.SCUTTLE,
            "Pours itself across the ground. Leaves tiny scorch marks on its favourite things.", "drizzle_burst", "flare_gun", "kindle_rush", "ink_blot");
        add("crawlola", "Crawlola", MythType.VENOM, Rarity.COMMON, 24, 39, 53, 42, 1.6f, 0.4f, Temperament.SHY, MoveStyle.SCUTTLE,
            "A stack of fuzzy segments marching in step. Is proud of its own smell.", "lullaby_puff", "nibble_nip", "tantrum", "fever_gaze");
        add("fuzzola", "Fuzzola", MythType.GALE, Rarity.RARE, 33, 53, 70, 62, 1.6f, 0.9f, Temperament.PEACEFUL, MoveStyle.SCUTTLE,
            "A stack of fuzzy segments marching in step. Hates standing still in the wind.", "dust_devil", "updraft_slam", "flutter_bump", "cotton_gust");
        add("segmington", "Segmington", MythType.GROVE, Rarity.UNCOMMON, 31, 48, 65, 56, 2.0f, 0.8f, Temperament.PEACEFUL, MoveStyle.SCUTTLE,
            "A stack of fuzzy segments marching in step. Sprouts something new every morning.", "creeper_trip", "tangle_stomp", "pollen_puff", "spore_sprinkle", "fern_mend");
        add("snacklet", "Snacklet", MythType.GROVE, Rarity.RARE, 36, 59, 73, 60, 2.0f, 0.8f, Temperament.NEUTRAL, MoveStyle.SCUTTLE,
            "Dreams of being something with wings. Naps through spring and wakes for autumn.", "sprout_ram", "bramble_hug", "petal_storm", "pollen_puff");
        add("reefkin", "Reefkin", MythType.VENOM, Rarity.RARE, 25, 63, 54, 76, 1.1f, 1.4f, Temperament.CURIOUS, MoveStyle.WADDLE,
            "A fish that left the water and kept the attitude. Sulks when its tricks do not work.", "drool_dart", "drizzle_burst", "whirlpool_waltz", "nibble_nip", "sleep_it_off");
        add("perchard", "Perchard", MythType.FROST, Rarity.RARE, 23, 57, 58, 69, 0.8f, 1.4f, Temperament.PEACEFUL, MoveStyle.WADDLE,
            "Flops purposefully on two small legs. Collects snowflakes in its fur.", "flurry_pop", "snowdrift_slam", "hail_hurl", "icicle_poke", "hibernate_hum");
        add("brinelet", "Brinelet", MythType.FROST, Rarity.RARE, 24, 62, 51, 70, 0.8f, 1.2f, Temperament.SHY, MoveStyle.WADDLE,
            "Gasps dramatically but never actually suffers. Breathes tiny clouds when it laughs.", "noggin_bonk", "cold_snap", "flurry_pop", "icicle_poke");
        add("finette", "Finette", MythType.VENOM, Rarity.COMMON, 20, 50, 41, 52, 1.0f, 1.3f, Temperament.TERRITORIAL, MoveStyle.WADDLE,
            "Gasps dramatically but never actually suffers. Leaves a faint green shimmer on the ground.", "tail_prick", "gooey_grab", "barb_barrage", "gas_giggle");
        add("wibbula", "Wibbula", MythType.RADIANT, Rarity.COMMON, 21, 50, 36, 66, 0.7f, 0.9f, Temperament.AGGRESSIVE, MoveStyle.FLOAT,
            "Drifts as if the air were slow water. Turns evenings into small parades.", "dazzle_dash", "gleam_gavotte", "prism_pew", "glint_nudge");
        add("squelchcap", "Squelchcap", MythType.VENOM, Rarity.COMMON, 17, 50, 32, 68, 0.5f, 1.2f, Temperament.PEACEFUL, MoveStyle.FLOAT,
            "A bell of jelly trailing ribbons. Is proud of its own smell.", "spore_burst", "lantern_lob", "gooey_grab", "drool_dart", "sleep_it_off");
        add("floatette", "Floatette", MythType.VENOM, Rarity.COMMON, 20, 48, 32, 61, 0.6f, 0.9f, Temperament.AGGRESSIVE, MoveStyle.FLOAT,
            "Glows when it is happy and when it is not. Is proud of its own smell.", "halo_bonk", "barb_barrage", "tail_prick", "slime_stomp", "rubbery_hide");
        add("gloamina", "Gloamina", MythType.TIDE, Rarity.UNCOMMON, 19, 58, 38, 65, 0.7f, 0.9f, Temperament.CURIOUS, MoveStyle.FLOAT,
            "A bell of jelly trailing ribbons. Always slightly damp, always cheerful.", "shock_waltz", "storm_sneeze", "wet_noodle", "brine_bolt");
        add("whispersy", "Whispersy", MythType.RADIANT, Rarity.UNCOMMON, 15, 58, 27, 79, 0.7f, 1.5f, Temperament.NEUTRAL, MoveStyle.FLOAT,
            "Passes through rooms and apologises to nobody. Glints whenever someone looks its way.", "ruckus", "ribbon_lash", "prism_pew", "tantrum");
        add("eerieette", "Eerieette", MythType.RADIANT, Rarity.COMMON, 15, 55, 30, 74, 0.7f, 1.0f, Temperament.CURIOUS, MoveStyle.FLOAT,
            "Half a sheet and half a secret. Turns evenings into small parades.", "lantern_lob", "sunburst", "halo_bonk", "whisper_beam");
        add("gloamra", "Gloamra", MythType.NORMAL, Rarity.COMMON, 13, 55, 28, 64, 0.7f, 1.1f, Temperament.CURIOUS, MoveStyle.FLOAT,
            "Passes through rooms and apologises to nobody. Smells faintly of warm bread.", "scuffle", "shiver_wave", "snowdrift_slam", "spit_wad");
        add("booulum", "Booulum", MythType.SHADE, Rarity.COMMON, 14, 46, 27, 68, 0.7f, 1.6f, Temperament.TERRITORIAL, MoveStyle.FLOAT,
            "Hovers just out of reach, giggling. Prefers the second row of anything.", "tackle", "dusk_spit", "lights_out", "sulk_slam", "wisp_away");
        add("dronezy", "Dronezy", MythType.SPARK, Rarity.UNCOMMON, 14, 48, 30, 86, 0.9f, 0.8f, Temperament.NEUTRAL, MoveStyle.FLOAT,
            "Hums a tune it forgot the end of. Crackles when it is nervous.", "feather_dart", "ball_lightning", "shock_waltz", "slither_shock", "static_cling");
        add("flitfly", "Flitfly", MythType.SPARK, Rarity.COMMON, 15, 43, 31, 84, 1.1f, 0.8f, Temperament.AGGRESSIVE, MoveStyle.FLOAT,
            "Buzzes in lazy circles around nothing. Can never stay quiet for long.", "jolt_jab", "backdraft", "kindle_rush", "arc_flick", "static_cling");
        add("buzzer", "Buzzer", MythType.GALE, Rarity.UNCOMMON, 16, 43, 34, 85, 1.2f, 0.9f, Temperament.AGGRESSIVE, MoveStyle.FLOAT,
            "Four wings, zero sense of direction. Hates standing still in the wind.", "updraft_slam", "dive_peck", "cotton_gust", "flare_gun", "tuck_and_drift");
        add("skeetzy", "Skeetzy", MythType.VENOM, Rarity.UNCOMMON, 16, 44, 33, 88, 1.1f, 1.0f, Temperament.TERRITORIAL, MoveStyle.FLOAT,
            "Hums a tune it forgot the end of. Sulks when its tricks do not work.", "singe", "barb_barrage", "pustule_pop", "gooey_grab", "rubbery_hide");
        add("lurkkin", "Lurkkin", MythType.SHADE, Rarity.RARE, 22, 71, 45, 86, 0.5f, 0.8f, Temperament.AGGRESSIVE, MoveStyle.SCUTTLE,
            "Watches from corners, mostly out of shyness. Dims nearby torches by accident.", "bramble_hug", "gloom_slick", "root_slam", "puddle_lunge");
        add("skitterette", "Skitterette", MythType.VENOM, Rarity.EPIC, 23, 78, 53, 95, 0.5f, 0.8f, Temperament.TERRITORIAL, MoveStyle.SCUTTLE,
            "Ticks along on tiptoe, thinking hard. Leaves a faint green shimmer on the ground.", "nibble_nip", "mist_mutter", "spore_sprinkle", "root_slam", "rubbery_hide");
        add("creepette", "Creepette", MythType.FROST, Rarity.UNCOMMON, 18, 59, 40, 63, 0.5f, 0.8f, Temperament.NEUTRAL, MoveStyle.SCUTTLE,
            "Ticks along on tiptoe, thinking hard. Shivers even in summer.", "noggin_bonk", "snowdrift_slam", "shiver_wave", "hail_hurl", "frost_coat");
        add("lurkwick", "Lurkwick", MythType.VENOM, Rarity.EPIC, 23, 81, 69, 95, 0.5f, 0.7f, Temperament.NEUTRAL, MoveStyle.SCUTTLE,
            "Eight legs and a plan for each of them. Sulks when its tricks do not work.", "spore_burst", "gooey_grab", "gas_giggle", "drool_dart");
        add("pinchling", "Pinchling", MythType.GEAR, Rarity.COMMON, 16, 56, 62, 23, 1.4f, 0.9f, Temperament.AGGRESSIVE, MoveStyle.SCUTTLE,
            "Waves both pincers at everything. Oils itself with berry juice.", "piston_punch", "gearbox_grind", "spring_snap", "bolt_bark");
        add("pinchette", "Pinchette", MythType.FROST, Rarity.COMMON, 20, 61, 60, 26, 1.5f, 1.1f, Temperament.NEUTRAL, MoveStyle.SCUTTLE,
            "Waves both pincers at everything. Frosts the grass where it sleeps.", "tremor_tap", "cold_snap", "frost_breath", "slush_slap");
        add("shellard", "Shellard", MythType.TIDE, Rarity.UNCOMMON, 21, 73, 74, 27, 1.5f, 0.9f, Temperament.NEUTRAL, MoveStyle.SCUTTLE,
            "Waves both pincers at everything. Burbles when it is thinking.", "geode_lob", "ink_blot", "grindstone_spin", "fin_flick");
        add("bracklet", "Bracklet", MythType.TIDE, Rarity.EPIC, 31, 89, 95, 39, 1.4f, 1.0f, Temperament.CURIOUS, MoveStyle.SCUTTLE,
            "Sidesteps through trouble claws first. Burbles when it is thinking.", "drizzle_burst", "splash", "ink_blot", "dribble_dunk");
        add("whorlox", "Whorlox", MythType.VENOM, Rarity.RARE, 34, 51, 95, 23, 0.9f, 1.1f, Temperament.PEACEFUL, MoveStyle.WADDLE,
            "Leaves a gentle sparkle behind. Is proud of its own smell.", "slime_stomp", "gooey_grab", "drool_dart", "tail_prick");
        add("trailina", "Trailina", MythType.GROVE, Rarity.UNCOMMON, 28, 46, 89, 18, 0.9f, 1.0f, Temperament.NEUTRAL, MoveStyle.WADDLE,
            "Leaves a gentle sparkle behind. Smells of rain on leaves.", "gooey_grab", "creeper_trip", "root_slam", "seed_spit", "bark_up");
        add("dawdlston", "Dawdlston", MythType.GROVE, Rarity.RARE, 30, 52, 95, 24, 1.0f, 1.1f, Temperament.PEACEFUL, MoveStyle.WADDLE,
            "Leaves a gentle sparkle behind. Tends moss on its own back.", "sprout_ram", "petal_storm", "spore_sprinkle", "pollen_puff", "photosynth_nap");
        add("slugina", "Slugina", MythType.GROVE, Rarity.EPIC, 39, 57, 95, 27, 0.9f, 1.1f, Temperament.SHY, MoveStyle.WADDLE,
            "Carries its house and all of its worries. Tends moss on its own back.", "bramble_hug", "rubble_rumble", "petal_storm", "thorn_toss", "photosynth_nap");
        add("truffola", "Truffola", MythType.RADIANT, Rarity.UNCOMMON, 24, 56, 60, 55, 0.7f, 1.2f, Temperament.SHY, MoveStyle.WADDLE,
            "A cap on legs that gets lost in damp places. Glints whenever someone looks its way.", "halo_bonk", "lantern_lob", "pollen_puff", "gleam_gavotte");
        add("toadling", "Toadling", MythType.RADIANT, Rarity.COMMON, 20, 46, 55, 40, 0.6f, 0.9f, Temperament.SHY, MoveStyle.WADDLE,
            "Releases a puff when startled, then looks sorry. Turns evenings into small parades.", "glitter_spin", "glint_nudge", "prism_pew", "gleam_gavotte", "glow_nap");
        add("capola", "Capola", MythType.VENOM, Rarity.COMMON, 21, 44, 50, 41, 0.6f, 1.4f, Temperament.SHY, MoveStyle.WADDLE,
            "Releases a puff when startled, then looks sorry. Is proud of its own smell.", "steamroll", "tail_prick", "mist_mutter", "tantrum", "sleep_it_off");
        add("toadola", "Toadola", MythType.SHADE, Rarity.EPIC, 33, 79, 91, 65, 0.9f, 1.3f, Temperament.NEUTRAL, MoveStyle.WADDLE,
            "Releases a puff when startled, then looks sorry. Sulks in the dark and giggles when found.", "gloom_slick", "mist_mutter", "puddle_lunge", "boo_stomp", "wisp_away");
        add("gnarlard", "Gnarlard", MythType.GALE, Rarity.COMMON, 23, 44, 58, 25, 1.1f, 1.5f, Temperament.AGGRESSIVE, MoveStyle.WALK,
            "Roots tapping softly on the ground. Rides every breeze it finds.", "flutter_bump", "wind_whistle", "pincer_pinch", "gust_flap");
        add("heartley", "Heartley", MythType.STONE, Rarity.UNCOMMON, 33, 52, 79, 31, 1.1f, 1.4f, Temperament.AGGRESSIVE, MoveStyle.WALK,
            "Speaks only in creaks, quite sincerely. Sinks in mud and does not mind.", "dust_cough", "talon_tap", "pebble_punch", "grindstone_spin", "stoneface");
        add("boughling", "Boughling", MythType.SHADE, Rarity.COMMON, 25, 49, 66, 27, 1.1f, 1.6f, Temperament.NEUTRAL, MoveStyle.WALK,
            "Roots tapping softly on the ground. Sulks in the dark and giggles when found.", "pounce_in_dark", "lights_out", "whisper_beam", "puddle_lunge", "wisp_away");
        add("acornwick", "Acornwick", MythType.STONE, Rarity.UNCOMMON, 32, 50, 74, 29, 1.2f, 1.6f, Temperament.TERRITORIAL, MoveStyle.WALK,
            "Roots tapping softly on the ground. Hums low when it is content.", "grindstone_spin", "geode_lob", "rubble_rumble", "talon_tap");
        add("shaleola", "Shaleola", MythType.STONE, Rarity.COMMON, 27, 64, 74, 15, 1.1f, 1.3f, Temperament.AGGRESSIVE, MoveStyle.WALK,
            "A heap of rubble with manners. Counts its own pebbles twice.", "rubble_rumble", "wax_drip", "backdraft", "geode_lob");
        add("crumbington", "Crumbington", MythType.SHADE, Rarity.COMMON, 27, 59, 59, 15, 0.9f, 0.9f, Temperament.NEUTRAL, MoveStyle.WALK,
            "Stacked, stubborn and slow to move. Dims nearby torches by accident.", "dusk_spit", "pounce_in_dark", "lights_out", "creep_nibble");
        add("cairnton", "Cairnton", MythType.FROST, Rarity.RARE, 33, 69, 83, 19, 0.9f, 1.2f, Temperament.TERRITORIAL, MoveStyle.WALK,
            "Rumbles when pleased, rumbles louder when not. Shivers even in summer.", "flurry_pop", "chill_nudge", "pounce_in_dark", "lights_out");
        add("slabax", "Slabax", MythType.FLAME, Rarity.RARE, 32, 80, 92, 20, 1.2f, 1.6f, Temperament.TERRITORIAL, MoveStyle.WALK,
            "Stacked, stubborn and slow to move. Warms cold hands without being asked.", "flare_gun", "kindle_rush", "noggin_bonk", "wick_flare", "stoke");
        add("gustling", "Gustling", MythType.SPARK, Rarity.UNCOMMON, 20, 56, 40, 74, 0.8f, 0.8f, Temperament.NEUTRAL, MoveStyle.FLOAT,
            "Drizzles when it feels left out. Can never stay quiet for long.", "ribbon_lash", "gleam_gavotte", "zap", "static_nip", "static_cling");
        add("billowia", "Billowia", MythType.GALE, Rarity.COMMON, 20, 44, 33, 73, 0.9f, 1.1f, Temperament.SHY, MoveStyle.FLOAT,
            "Puffs up large, deflates cheerfully. Rides every breeze it finds.", "gust_flap", "pinfeather_pop", "dive_peck", "updraft_slam");
        add("cumulling", "Cumulling", MythType.GALE, Rarity.COMMON, 17, 39, 31, 65, 0.8f, 0.7f, Temperament.CURIOUS, MoveStyle.FLOAT,
            "Puffs up large, deflates cheerfully. Leaves a swirl of leaves behind.", "pinfeather_pop", "flutter_bump", "wind_whistle", "gust_flap", "cloud_cuddle");
        add("mistia", "Mistia", MythType.GALE, Rarity.RARE, 20, 62, 47, 89, 0.8f, 1.1f, Temperament.SHY, MoveStyle.FLOAT,
            "Drizzles when it feels left out. Rides every breeze it finds.", "flutter_bump", "breeze_burst", "squirt", "pinfeather_pop");
        add("glowette", "Glowette", MythType.RADIANT, Rarity.COMMON, 17, 44, 39, 67, 0.4f, 1.5f, Temperament.CURIOUS, MoveStyle.HOP,
            "Shines brightest when nobody is looking. Makes a faint bell sound when it hops.", "prism_pew", "ball_lightning", "glint_nudge", "glitter_spin");
        add("flickbert", "Flickbert", MythType.FLAME, Rarity.UNCOMMON, 19, 53, 50, 76, 0.8f, 1.5f, Temperament.PEACEFUL, MoveStyle.HOP,
            "Clinks happily with every step. Warms cold hands without being asked.", "thunder_hiccup", "kindle_rush", "bonfire_stomp", "wax_drip");
        add("candlby", "Candlby", MythType.RADIANT, Rarity.UNCOMMON, 17, 52, 44, 67, 0.4f, 1.1f, Temperament.CURIOUS, MoveStyle.HOP,
            "Shines brightest when nobody is looking. Turns evenings into small parades.", "halo_bonk", "fireball_burp", "gleam_gavotte", "prism_pew");
        add("candlbert", "Candlbert", MythType.SPARK, Rarity.COMMON, 14, 44, 35, 59, 0.4f, 1.1f, Temperament.SHY, MoveStyle.HOP,
            "Clinks happily with every step. Crackles when it is nervous.", "storm_sneeze", "jolt_jab", "fizzle_bolt", "gloom_slick");
        add("folioby", "Folioby", MythType.GALE, Rarity.RARE, 19, 62, 41, 89, 1.0f, 1.2f, Temperament.AGGRESSIVE, MoveStyle.FLOAT,
            "Flaps its covers like a very serious moth. Rides every breeze it finds.", "feather_dart", "flutter_bump", "whirl_swipe", "dust_devil");
        add("almania", "Almania", MythType.RADIANT, Rarity.COMMON, 13, 43, 35, 69, 1.1f, 1.2f, Temperament.NEUTRAL, MoveStyle.FLOAT,
            "Full of blank pages and strong feelings. Makes a faint bell sound when it hops.", "twinkle_spit", "glitter_spin", "prism_pew", "ribbon_lash");
        add("almanly", "Almanly", MythType.SHADE, Rarity.COMMON, 15, 45, 35, 71, 1.2f, 1.2f, Temperament.NEUTRAL, MoveStyle.FLOAT,
            "Flaps its covers like a very serious moth. Sulks in the dark and giggles when found.", "boo_stomp", "lullaby_puff", "pounce_in_dark", "gloom_slick", "wisp_away");
        add("indexling", "Indexling", MythType.NORMAL, Rarity.COMMON, 15, 46, 33, 61, 1.1f, 1.1f, Temperament.CURIOUS, MoveStyle.FLOAT,
            "Full of blank pages and strong feelings. Likes being counted, loudly.", "lullaby_puff", "tantrum", "lantern_lob", "belly_flop");
        add("cruetola", "Cruetola", MythType.NORMAL, Rarity.COMMON, 24, 45, 60, 44, 0.9f, 1.4f, Temperament.TERRITORIAL, MoveStyle.WADDLE,
            "Rattles whenever it gets excited. Naps in sunbeams and calls it training.", "spit_wad", "dribble_dunk", "tackle", "drizzle_burst");
        add("flaskby", "Flaskby", MythType.GROVE, Rarity.COMMON, 20, 42, 57, 47, 0.5f, 1.2f, Temperament.SHY, MoveStyle.WADDLE,
            "Keeps something inside and refuses to say what. Naps through spring and wakes for autumn.", "mega_sneeze", "leaf_whap", "seed_spit", "petal_storm");
        add("canistola", "Canistola", MythType.VENOM, Rarity.EPIC, 38, 64, 95, 63, 0.9f, 1.4f, Temperament.CURIOUS, MoveStyle.WADDLE,
            "Keeps something inside and refuses to say what. Not as dangerous as it pretends.", "fever_gaze", "slime_stomp", "nibble_nip", "drool_dart", "sleep_it_off");
        add("pithby", "Pithby", MythType.TIDE, Rarity.UNCOMMON, 23, 53, 60, 50, 1.1f, 1.4f, Temperament.NEUTRAL, MoveStyle.WADDLE,
            "Keeps something inside and refuses to say what. Burbles when it is thinking.", "gooey_grab", "belly_wave", "pearl_pop", "fin_flick", "kelp_cloak");
        add("treadby", "Treadby", MythType.STONE, Rarity.RARE, 20, 63, 71, 83, 0.6f, 1.1f, Temperament.NEUTRAL, MoveStyle.SCUTTLE,
            "Goes round and round and quite likes it. Hums low when it is content.", "quarry_quake", "smoulder_nuzzle", "rockslide_rush", "dust_cough", "stoneface");
        add("gyroola", "Gyroola", MythType.FLAME, Rarity.COMMON, 16, 45, 47, 51, 0.6f, 1.2f, Temperament.TERRITORIAL, MoveStyle.SCUTTLE,
            "Goes round and round and quite likes it. Hums softly while it glows.", "kindle_rush", "dust_devil", "wax_drip", "wick_flare", "stoke");
        add("axelby", "Axelby", MythType.STONE, Rarity.COMMON, 15, 55, 48, 58, 0.6f, 1.1f, Temperament.CURIOUS, MoveStyle.SCUTTLE,
            "Rolls first and thinks about it afterwards. Hums low when it is content.", "pincer_pinch", "pebble_punch", "grindstone_spin", "crumble_cannon");
        add("spokeing", "Spokeing", MythType.GEAR, Rarity.UNCOMMON, 15, 48, 54, 64, 0.8f, 0.9f, Temperament.TERRITORIAL, MoveStyle.SCUTTLE,
            "A wheel that took the scenic route. Rattles with joy and with worry.", "pressure_release", "steam_squeak", "sprocket_snap", "rev_and_ram", "plating_up");
        add("hardwick", "Hardwick", MythType.RADIANT, Rarity.UNCOMMON, 28, 47, 89, 20, 1.2f, 1.1f, Temperament.NEUTRAL, MoveStyle.WADDLE,
            "Peeks out slowly and withdraws politely. Throws sparkles when proud.", "glint_nudge", "gleam_gavotte", "prism_pew", "twinkle_spit", "shine_shield");
        add("shellington", "Shellington", MythType.GROVE, Rarity.COMMON, 20, 40, 83, 15, 1.1f, 0.8f, Temperament.SHY, MoveStyle.WADDLE,
            "Patient under a shell shaped like a wall. Tends moss on its own back.", "root_slam", "seed_spit", "grindstone_spin", "leaf_whap");
        add("plodby", "Plodby", MythType.FROST, Rarity.UNCOMMON, 28, 54, 92, 22, 1.2f, 0.8f, Temperament.NEUTRAL, MoveStyle.WADDLE,
            "Has never rushed and never been late. Breathes tiny clouds when it laughs.", "cold_snap", "snowball_toss", "chill_nudge", "hail_hurl");
        add("dawdlling", "Dawdlling", MythType.TIDE, Rarity.COMMON, 23, 53, 85, 17, 1.4f, 1.0f, Temperament.SHY, MoveStyle.WADDLE,
            "Peeks out slowly and withdraws politely. Spits water at arguments.", "squirt", "pearl_pop", "sting_tendril", "whirlpool_waltz");
        add("moonwisp", "Moonwisp", MythType.GALE, Rarity.UNCOMMON, 15, 50, 32, 84, 2.0f, 1.1f, Temperament.SHY, MoveStyle.FLOAT,
            "Wings far too large for its worries. Hates standing still in the wind.", "feather_dart", "breeze_burst", "dust_devil", "dive_peck");
        add("lunling", "Lunling", MythType.GALE, Rarity.COMMON, 15, 46, 27, 90, 1.8f, 1.1f, Temperament.SHY, MoveStyle.FLOAT,
            "Flutters in lamplight and apologises to the bulb. Whistles a tune it made up.", "dive_peck", "gleam_gavotte", "gust_flap", "wind_whistle");
        add("batswisp", "Batswisp", MythType.VENOM, Rarity.COMMON, 13, 51, 31, 83, 1.8f, 1.1f, Temperament.NEUTRAL, MoveStyle.FLOAT,
            "Sleeps upside down and dreams sideways. Sulks when its tricks do not work.", "twinkle_spit", "drool_dart", "spore_burst", "pounce_and_pout");
        add("flutterette", "Flutterette", MythType.VENOM, Rarity.COMMON, 13, 40, 24, 87, 1.8f, 1.2f, Temperament.CURIOUS, MoveStyle.FLOAT,
            "Flutters in lamplight and apologises to the bulb. Is proud of its own smell.", "pounce_and_pout", "gooey_grab", "gas_giggle", "fever_gaze", "sleep_it_off");
        add("boingby", "Boingby", MythType.SPARK, Rarity.UNCOMMON, 20, 63, 46, 65, 0.9f, 0.8f, Temperament.SHY, MoveStyle.HOP,
            "Big leaps, bigger opinions. Makes your hair stand on end, fondly.", "slither_shock", "zap", "ball_lightning", "storm_sneeze");
        add("hoppette", "Hoppette", MythType.GROVE, Rarity.RARE, 22, 62, 50, 73, 0.9f, 1.2f, Temperament.TERRITORIAL, MoveStyle.HOP,
            "Big leaps, bigger opinions. Sprouts something new every morning.", "slither_shock", "petal_storm", "thorn_toss", "leaf_whap");
        add("gribley", "Gribley", MythType.SHADE, Rarity.EPIC, 30, 86, 55, 84, 0.8f, 1.2f, Temperament.PEACEFUL, MoveStyle.HOP,
            "Throat balloons whenever it is thinking. Sulks in the dark and giggles when found.", "boo_stomp", "nightmare_nibble", "shadow_sneeze", "puddle_lunge");
        add("tadpling", "Tadpling", MythType.TIDE, Rarity.RARE, 26, 73, 55, 75, 0.8f, 1.1f, Temperament.CURIOUS, MoveStyle.HOP,
            "Springs about with a perpetual wide grin. Spits water at arguments.", "drizzle_burst", "slime_stomp", "fin_flick", "pearl_pop", "bubble_mend");
    }
    private static void roster12() {
        add("brineina", "Brineina", MythType.VENOM, Rarity.UNCOMMON, 22, 63, 45, 68, 0.8f, 1.2f, Temperament.NEUTRAL, MoveStyle.WADDLE,
            "Eight legs, none of them in step. Not as dangerous as it pretends.", "drool_dart", "spore_burst", "pounce_and_pout", "pounce_in_dark", "rubbery_hide");
        add("squidvia", "Squidvia", MythType.GROVE, Rarity.COMMON, 22, 63, 44, 47, 0.8f, 1.3f, Temperament.AGGRESSIVE, MoveStyle.WADDLE,
            "Thinks with its whole head and often loudly. Tends moss on its own back.", "root_slam", "petal_storm", "sprout_ram", "seed_spit", "bark_up");
        add("cephvia", "Cephvia", MythType.SHADE, Rarity.UNCOMMON, 23, 70, 42, 56, 0.5f, 1.4f, Temperament.AGGRESSIVE, MoveStyle.WADDLE,
            "Walks like a dropped bowl of spaghetti. Is always three steps behind its own shadow.", "dusk_spit", "gloom_slick", "puddle_lunge", "lights_out", "wisp_away");
        add("suckerling", "Suckerling", MythType.GROVE, Rarity.COMMON, 19, 56, 46, 57, 0.6f, 1.0f, Temperament.AGGRESSIVE, MoveStyle.WADDLE,
            "Walks like a dropped bowl of spaghetti. Naps through spring and wakes for autumn.", "branch_swat", "spore_sprinkle", "moss_slosh", "pollen_puff", "bark_up");
        add("dinoex", "Dinoex", MythType.SPARK, Rarity.EPIC, 25, 93, 49, 87, 1.8f, 1.2f, Temperament.TERRITORIAL, MoveStyle.WALK,
            "Quick, curious and a little too toothy. Can never stay quiet for long.", "arc_flick", "zip_dash", "nightmare_nibble", "umbrage_spin", "static_cling");
        add("strutling", "Strutling", MythType.STONE, Rarity.COMMON, 16, 62, 35, 49, 1.7f, 1.0f, Temperament.AGGRESSIVE, MoveStyle.WALK,
            "Quick, curious and a little too toothy. Sinks in mud and does not mind.", "pebble_punch", "heat_shimmer", "dust_cough", "hot_potato");
        add("dinoino", "Dinoino", MythType.STONE, Rarity.UNCOMMON, 18, 66, 36, 60, 1.7f, 1.1f, Temperament.TERRITORIAL, MoveStyle.WALK,
            "Quick, curious and a little too toothy. Counts its own pebbles twice.", "gravel_gob", "grit_grind", "grindstone_spin", "static_nip", "stoneface");
        add("cretot", "Cretot", MythType.SHADE, Rarity.RARE, 24, 83, 54, 75, 1.2f, 1.4f, Temperament.AGGRESSIVE, MoveStyle.WALK,
            "Quick, curious and a little too toothy. Sulks in the dark and giggles when found.", "sulk_slam", "dusk_spit", "puddle_lunge", "umbrage_spin");
        add("hexly", "Hexly", MythType.GEAR, Rarity.EPIC, 25, 71, 47, 95, 1.1f, 1.1f, Temperament.CURIOUS, MoveStyle.FLOAT,
            "Spins its friends around like a clock. Ticks softly while it thinks.", "spring_snap", "cog_catapult", "sunburst", "sparkle_pop", "oil_and_polish");
        add("blockix", "Blockix", MythType.SHADE, Rarity.UNCOMMON, 17, 57, 33, 85, 1.1f, 1.1f, Temperament.CURIOUS, MoveStyle.FLOAT,
            "Spins its friends around like a clock. Is always three steps behind its own shadow.", "dusk_spit", "boo_stomp", "sulk_slam", "pounce_in_dark");
        add("voxeloid", "Voxeloid", MythType.SPARK, Rarity.UNCOMMON, 18, 48, 33, 78, 1.1f, 1.1f, Temperament.PEACEFUL, MoveStyle.FLOAT,
            "Spins its friends around like a clock. Crackles when it is nervous.", "fizzle_bolt", "tangle_zap", "storm_sneeze", "slither_shock");
        add("blockoid", "Blockoid", MythType.GALE, Rarity.COMMON, 14, 43, 29, 70, 1.2f, 0.8f, Temperament.PEACEFUL, MoveStyle.FLOAT,
            "Spins its friends around like a clock. Whistles a tune it made up.", "wind_whistle", "shock_waltz", "flutter_bump", "zip_dash", "cloud_cuddle");
        add("soarer", "Soarer", MythType.FROST, Rarity.RARE, 24, 68, 49, 95, 1.8f, 0.8f, Temperament.PEACEFUL, MoveStyle.FLOAT,
            "Trails a long ribbon of whatever it likes. Shivers even in summer.", "chill_nudge", "icicle_poke", "snowball_toss", "shiver_wave");
        add("skimia", "Skimia", MythType.GALE, Rarity.RARE, 22, 62, 40, 85, 1.8f, 0.7f, Temperament.TERRITORIAL, MoveStyle.FLOAT,
            "Glides on broad flaps like a lost kite. Whistles a tune it made up.", "updraft_slam", "dive_peck", "umbrage_spin", "wind_whistle");
        add("aeriia", "Aeriia", MythType.GALE, Rarity.COMMON, 17, 48, 37, 67, 1.7f, 0.8f, Temperament.TERRITORIAL, MoveStyle.FLOAT,
            "Trails a long ribbon of whatever it likes. Leaves a swirl of leaves behind.", "bubble_barge", "pinfeather_pop", "gust_flap", "whirl_swipe");
        add("ribbonia", "Ribbonia", MythType.TIDE, Rarity.EPIC, 23, 69, 46, 95, 1.8f, 0.7f, Temperament.CURIOUS, MoveStyle.FLOAT,
            "Glides on broad flaps like a lost kite. Spits water at arguments.", "whirlpool_waltz", "sting_tendril", "pearl_pop", "brine_bolt");
        add("excavick", "Excavick", MythType.FLAME, Rarity.COMMON, 19, 68, 47, 31, 0.9f, 0.9f, Temperament.TERRITORIAL, MoveStyle.WALK,
            "Surfaces rarely and always in a mood. Warms cold hands without being asked.", "wick_flare", "hot_potato", "ash_fling", "smoulder_nuzzle", "stoke");
        add("spadeling", "Spadeling", MythType.GEAR, Rarity.RARE, 29, 88, 69, 36, 1.0f, 0.9f, Temperament.CURIOUS, MoveStyle.WALK,
            "Surfaces rarely and always in a mood. Rattles with joy and with worry.", "cog_catapult", "spring_snap", "umbrage_spin", "gearbox_grind", "oil_and_polish");
        add("digard", "Digard", MythType.FLAME, Rarity.COMMON, 22, 68, 52, 29, 0.9f, 0.8f, Temperament.NEUTRAL, MoveStyle.WALK,
            "Big shovels, tiny eyes, huge ambitions. Leaves tiny scorch marks on its favourite things.", "ember_spit", "grindstone_spin", "kindle_rush", "pincer_pinch", "stoke");
        add("spadeette", "Spadeette", MythType.GEAR, Rarity.UNCOMMON, 22, 76, 50, 34, 0.9f, 0.9f, Temperament.TERRITORIAL, MoveStyle.WALK,
            "Surfaces rarely and always in a mood. Never loses a screw, just misplaces it.", "piston_punch", "steam_squeak", "root_slam", "petal_storm");
        add("teeterard", "Teeterard", MythType.FLAME, Rarity.COMMON, 14, 46, 28, 82, 0.5f, 1.7f, Temperament.CURIOUS, MoveStyle.WALK,
            "Tip-toes through puddles like they are gossip. Leaves tiny scorch marks on its favourite things.", "bonfire_stomp", "backdraft", "hot_potato", "flare_gun");
        add("eleving", "Eleving", MythType.SHADE, Rarity.UNCOMMON, 18, 53, 38, 95, 0.5f, 1.6f, Temperament.TERRITORIAL, MoveStyle.WALK,
            "Walks on legs twice as long as its patience. Dims nearby torches by accident.", "sulk_slam", "puddle_lunge", "nightmare_nibble", "lights_out");
        add("elevskin", "Elevskin", MythType.GALE, Rarity.RARE, 18, 64, 42, 95, 0.5f, 1.8f, Temperament.CURIOUS, MoveStyle.WALK,
            "Tip-toes through puddles like they are gossip. Hates standing still in the wind.", "zap", "gust_flap", "talon_tap", "feather_dart");
        add("highby", "Highby", MythType.SHADE, Rarity.RARE, 18, 49, 36, 95, 0.5f, 1.9f, Temperament.NEUTRAL, MoveStyle.WALK,
            "Tip-toes through puddles like they are gossip. Dims nearby torches by accident.", "whisper_beam", "backdraft", "pounce_in_dark", "lights_out");
        add("scutling", "Scutling", MythType.FROST, Rarity.UNCOMMON, 21, 63, 80, 29, 0.8f, 0.7f, Temperament.TERRITORIAL, MoveStyle.WADDLE,
            "Rolls into a ball at the first sign of anything. Shivers even in summer.", "gravel_gob", "shiver_wave", "glide_tackle", "snowball_toss", "frost_coat");
        add("curlling", "Curlling", MythType.GROVE, Rarity.COMMON, 17, 50, 67, 25, 0.8f, 0.9f, Temperament.NEUTRAL, MoveStyle.WADDLE,
            "Hard outside, softest inside, and annoyed about both. Sprouts something new every morning.", "branch_swat", "tangle_stomp", "thorn_toss", "moss_slosh", "bark_up");
        add("cuirula", "Cuirula", MythType.GROVE, Rarity.COMMON, 19, 46, 84, 24, 0.9f, 0.8f, Temperament.NEUTRAL, MoveStyle.WADDLE,
            "Hard outside, softest inside, and annoyed about both. Tends moss on its own back.", "branch_swat", "vine_lash", "moss_slosh", "petal_storm", "bark_up");
        add("rollling", "Rollling", MythType.GEAR, Rarity.COMMON, 20, 50, 67, 27, 0.7f, 0.9f, Temperament.SHY, MoveStyle.WADDLE,
            "Rolls into a ball at the first sign of anything. Oils itself with berry juice.", "rivet_rattle", "pressure_release", "chain_flail", "clatter_clap");
        add("idolette", "Idolette", MythType.STONE, Rarity.UNCOMMON, 21, 66, 57, 56, 0.9f, 0.9f, Temperament.CURIOUS, MoveStyle.HOP,
            "Three heads, one opinion, short legs. Hums low when it is content.", "gravel_gob", "ember_spit", "pebble_punch", "heat_shimmer");
        add("tripus", "Tripus", MythType.FLAME, Rarity.UNCOMMON, 21, 61, 58, 51, 0.9f, 1.2f, Temperament.CURIOUS, MoveStyle.HOP,
            "A stack of faces that all disagree. Leaves tiny scorch marks on its favourite things.", "heat_shimmer", "smoulder_nuzzle", "sunbeam_sip", "flare_gun");
        add("tikiling", "Tikiling", MythType.RADIANT, Rarity.EPIC, 29, 88, 82, 66, 0.5f, 1.3f, Temperament.CURIOUS, MoveStyle.HOP,
            "A stack of faces that all disagree. Makes a faint bell sound when it hops.", "glitter_spin", "twinkle_spit", "ribbon_lash", "lantern_lob");
        add("effigola", "Effigola", MythType.GROVE, Rarity.UNCOMMON, 25, 65, 56, 52, 0.9f, 1.0f, Temperament.NEUTRAL, MoveStyle.HOP,
            "Three heads, one opinion, short legs. Tends moss on its own back.", "branch_swat", "pollen_puff", "petal_storm", "rubble_rumble");
        add("jaggia", "Jaggia", MythType.GEAR, Rarity.UNCOMMON, 18, 63, 63, 56, 0.4f, 1.3f, Temperament.CURIOUS, MoveStyle.SCUTTLE,
            "Shards that chime when it gets annoyed. Oils itself with berry juice.", "gearbox_grind", "pressure_release", "cog_catapult", "piston_punch");
        add("quartzine", "Quartzine", MythType.GEAR, Rarity.RARE, 20, 76, 65, 52, 0.4f, 1.3f, Temperament.TERRITORIAL, MoveStyle.SCUTTLE,
            "Grows a new spike whenever it has a big idea. Rattles with joy and with worry.", "piston_punch", "cold_snap", "clatter_clap", "steam_squeak");
        add("quartzite", "Quartzite", MythType.STONE, Rarity.COMMON, 16, 51, 53, 45, 0.5f, 1.3f, Temperament.CURIOUS, MoveStyle.SCUTTLE,
            "Clicks along on little feet, humming softly. Hums low when it is content.", "dust_cough", "rubble_rumble", "crumble_cannon", "grindstone_spin");
        add("amethyia", "Amethyia", MythType.RADIANT, Rarity.UNCOMMON, 21, 57, 64, 49, 0.5f, 0.8f, Temperament.PEACEFUL, MoveStyle.SCUTTLE,
            "Clicks along on little feet, humming softly. Glints whenever someone looks its way.", "glint_nudge", "gearbox_grind", "lantern_lob", "pressure_release");
        add("mechanby", "Mechanby", MythType.STONE, Rarity.COMMON, 19, 44, 64, 40, 0.8f, 1.1f, Temperament.NEUTRAL, MoveStyle.WALK,
            "Whirs happily and ticks when worried. Hums low when it is content.", "pincer_pinch", "rockslide_rush", "grindstone_spin", "gravel_gob");
        add("mechanling", "Mechanling", MythType.FLAME, Rarity.COMMON, 16, 39, 58, 36, 0.8f, 1.1f, Temperament.NEUTRAL, MoveStyle.WALK,
            "A tidy little machine with one very big lens. Sneezes sparks when it gets excited.", "ash_fling", "smoulder_nuzzle", "piston_punch", "heat_shimmer", "stoke");
        add("tinkerette", "Tinkerette", MythType.STONE, Rarity.COMMON, 21, 54, 60, 35, 0.9f, 1.1f, Temperament.NEUTRAL, MoveStyle.WALK,
            "A tidy little machine with one very big lens. Hums low when it is content.", "pincer_pinch", "grindstone_spin", "slush_slap", "crumble_cannon");
        add("tinkerin", "Tinkerin", MythType.SPARK, Rarity.COMMON, 20, 50, 61, 35, 0.8f, 1.1f, Temperament.TERRITORIAL, MoveStyle.WALK,
            "Chugs forward on treads and good intentions. Can never stay quiet for long.", "snowdrift_slam", "zip_dash", "zap", "storm_sneeze");
        add("hyacia", "Hyacia", MythType.VENOM, Rarity.RARE, 21, 57, 52, 87, 0.7f, 1.3f, Temperament.PEACEFUL, MoveStyle.HOP,
            "A flower with feet and a very sunny outlook. Not as dangerous as it pretends.", "petal_storm", "tangle_stomp", "tail_prick", "barb_barrage", "sleep_it_off");
        add("florling", "Florling", MythType.FLAME, Rarity.COMMON, 17, 47, 42, 68, 0.8f, 1.1f, Temperament.PEACEFUL, MoveStyle.HOP,
            "Nods along to every conversation. Warms cold hands without being asked.", "singe", "glitter_spin", "wick_flare", "ember_spit", "hearth_hug");
        add("pollenia", "Pollenia", MythType.GROVE, Rarity.RARE, 22, 54, 48, 91, 0.7f, 1.4f, Temperament.NEUTRAL, MoveStyle.HOP,
            "Nods along to every conversation. Smells of rain on leaves.", "creeper_trip", "moss_slosh", "spore_burst", "gooey_grab");
        add("florola", "Florola", MythType.GROVE, Rarity.RARE, 24, 53, 48, 92, 0.7f, 1.6f, Temperament.PEACEFUL, MoveStyle.HOP,
            "A flower with feet and a very sunny outlook. Smells of rain on leaves.", "tangle_stomp", "thorn_toss", "branch_swat", "petal_storm");
        add("sunnyette", "Sunnyette", MythType.NORMAL, Rarity.UNCOMMON, 21, 53, 59, 61, 0.5f, 0.9f, Temperament.SHY, MoveStyle.HOP,
            "Peeks out of its jagged crown and chirps. Naps in sunbeams and calls it training.", "pebble_flick", "mega_sneeze", "ash_fling", "scuffle", "snack_break");
        add("hatchling", "Hatchling", MythType.GALE, Rarity.RARE, 20, 54, 73, 70, 0.7f, 0.9f, Temperament.PEACEFUL, MoveStyle.HOP,
            "Still wearing half of its shell. Rides every breeze it finds.", "flutter_bump", "dust_devil", "cotton_gust", "snowball_toss");
        add("hatchette", "Hatchette", MythType.NORMAL, Rarity.UNCOMMON, 21, 44, 55, 66, 0.6f, 0.8f, Temperament.CURIOUS, MoveStyle.HOP,
            "Still wearing half of its shell. Collects shiny pebbles and forgets where.", "pebble_flick", "steamroll", "stink_eye", "tantrum");
        add("benedby", "Benedby", MythType.NORMAL, Rarity.UNCOMMON, 17, 46, 53, 67, 0.5f, 0.8f, Temperament.NEUTRAL, MoveStyle.HOP,
            "Hatched yesterday and has opinions already. Likes being counted, loudly.", "ruckus", "tackle", "pebble_flick", "wind_whistle");
    }
    // </generated:species-methods>
    // <wild2-roster:26.2>
    private static void roster15() {
        add("cindrill", "Cindrill", MythType.FLAME, Rarity.COMMON, 39, 49, 39, 29, 0.5f, 1.1f, Temperament.TERRITORIAL, MoveStyle.WALK,
            "A knee-high ember imp that drills holes in firewood and sits in them. Warm company, hot temper.", "kindle_rush", "singe", "ember_spit", "heat_shimmer", "stoke");
        add("embermoth", "Embermoth", MythType.FLAME, Rarity.COMMON, 33, 48, 28, 52, 0.9f, 0.6f, Temperament.CURIOUS, MoveStyle.FLOAT,
            "A moth that eats lantern light and glows brighter for it. Drawn to campfires, and sorry about the singed hats.", "smoulder_nuzzle", "hot_potato", "fireball_burp", "flare_gun", "stoke");
        add("hearthhog", "Hearthhog", MythType.FLAME, Rarity.COMMON, 35, 39, 43, 56, 0.6f, 0.7f, Temperament.AGGRESSIVE, MoveStyle.WALK,
            "A hedgehog whose spines glow like coals. Rolls up beside hearths and keeps whole houses warm.", "smoulder_nuzzle", "kindle_rush", "ember_spit", "wax_drip", "hearth_hug");
        add("soothen", "Soothen", MythType.FLAME, Rarity.UNCOMMON, 42, 56, 44, 74, 1.2f, 0.6f, Temperament.PEACEFUL, MoveStyle.WADDLE,
            "A smouldering serpent that leaves a trail of warm stones. Calm unless you step on the tail.", "smoulder_nuzzle", "kindle_rush", "ember_spit", "fireball_burp", "stoke");
        add("pyrelet", "Pyrelet", MythType.FLAME, Rarity.RARE, 64, 47, 74, 84, 0.5f, 1.2f, Temperament.AGGRESSIVE, MoveStyle.WALK,
            "A candle-bright sprite with a tail of living flame. Brave to the point of silliness, bright to the point of blinding.", "hot_potato", "wax_drip", "cinder_blast", "bonfire_stomp", "stoke");
        add("rimeling", "Rimeling", MythType.FROST, Rarity.COMMON, 37, 40, 45, 44, 0.5f, 1.1f, Temperament.SHY, MoveStyle.WALK,
            "A frost-furred little sprite that draws patterns on windows overnight. Shy until you admire them.", "slush_slap", "chill_nudge", "hail_hurl", "cold_snap", "hibernate_hum");
        add("snowtuft", "Snowtuft", MythType.FROST, Rarity.COMMON, 48, 39, 49, 26, 0.9f, 0.8f, Temperament.NEUTRAL, MoveStyle.SCUTTLE,
            "A round white fluffball with ember-cold eyes. Vanishes in drifts and reappears in your lap.", "icicle_poke", "noggin_bonk", "frost_breath", "cold_snap", "hibernate_hum");
        add("icicrab", "Icicrab", MythType.FROST, Rarity.COMMON, 41, 33, 34, 53, 0.7f, 0.6f, Temperament.CURIOUS, MoveStyle.SCUTTLE,
            "A crab of blue ice that clacks when it is happy and cracks when it is cross.", "glide_tackle", "hail_hurl", "shiver_wave", "cold_snap", "frost_coat");
        add("flurrow", "Flurrow", MythType.FROST, Rarity.UNCOMMON, 45, 67, 66, 44, 0.5f, 0.7f, Temperament.CURIOUS, MoveStyle.FLOAT,
            "A flurry that got ideas about being a pet. Follows travellers through cold biomes, quietly snowing on them.", "slush_slap", "sleet_spit", "hail_hurl", "shiver_wave", "frost_coat");
        add("glaceling", "Glaceling", MythType.FROST, Rarity.RARE, 66, 47, 68, 66, 0.5f, 1.2f, Temperament.NEUTRAL, MoveStyle.WADDLE,
            "A glacier's idle thought, walking on two legs. Slow to anger, impossible to melt.", "chill_nudge", "hail_hurl", "shiver_wave", "cold_snap", "hibernate_hum");
        add("zippet", "Zippet", MythType.SPARK, Rarity.COMMON, 47, 30, 40, 51, 0.8f, 0.8f, Temperament.PEACEFUL, MoveStyle.SCUTTLE,
            "A yellow streak with static in its fur. Moves in zigzags and apologises in sparks.", "slither_shock", "thunder_hiccup", "ball_lightning", "shock_waltz", "capacitor_nap");
        add("voltick", "Voltick", MythType.SPARK, Rarity.COMMON, 46, 38, 47, 34, 0.6f, 0.8f, Temperament.PEACEFUL, MoveStyle.SCUTTLE,
            "A beetle that charges up on thunderstorms. Rubbing its shell gives a mild, friendly shock.", "zip_dash", "jolt_jab", "static_nip", "ball_lightning", "capacitor_nap");
        add("crackleaf", "Crackleaf", MythType.SPARK, Rarity.COMMON, 43, 40, 36, 43, 0.5f, 0.9f, Temperament.TERRITORIAL, MoveStyle.FLOAT,
            "A leaf that crackles with storm-light. Collects lightning's loose change.", "static_nip", "fizzle_bolt", "shock_waltz", "storm_sneeze", "static_cling");
        add("fizzbat", "Fizzbat", MythType.SPARK, Rarity.UNCOMMON, 60, 40, 64, 49, 0.5f, 0.9f, Temperament.SHY, MoveStyle.FLOAT,
            "A bat that hunts by echo and crackle. Hangs in thunderheads and chirps in tune.", "static_nip", "tangle_zap", "arc_flick", "thunder_hiccup", "capacitor_nap");
        add("staticub", "Staticub", MythType.SPARK, Rarity.RARE, 84, 66, 54, 64, 1.0f, 0.9f, Temperament.TERRITORIAL, MoveStyle.WADDLE,
            "A cub with a permanent bad-hair day. Its fur stands on end in thunder and sparks when hugged.", "jolt_jab", "slither_shock", "chain_zap", "pop_rocks", "static_cling");
        add("cogwhirl", "Cogwhirl", MythType.GEAR, Rarity.COMMON, 36, 42, 43, 38, 0.6f, 0.9f, Temperament.NEUTRAL, MoveStyle.WADDLE,
            "A tin sprite with a spinning cog for a heart. Hums when it is thinking, rattles when it is not.", "piston_punch", "spring_snap", "rev_and_ram", "cog_catapult", "plating_up");
        add("rivetoad", "Rivetoad", MythType.GEAR, Rarity.COMMON, 45, 44, 46, 41, 0.6f, 0.6f, Temperament.AGGRESSIVE, MoveStyle.SCUTTLE,
            "A riveted brass toad that hops in neat one-two-threes. Croaks like a rusty hinge.", "piston_punch", "sprocket_snap", "cog_catapult", "rivet_rattle", "oil_and_polish");
        add("springtail", "Springtail", MythType.GEAR, Rarity.COMMON, 44, 34, 43, 44, 1.2f, 0.4f, Temperament.TERRITORIAL, MoveStyle.WADDLE,
            "A coil of spring steel with a head. Boing is its favourite word, and also its attack.", "spring_snap", "cog_catapult", "rivet_rattle", "gearbox_grind", "plating_up");
        add("pistoncle", "Pistoncle", MythType.GEAR, Rarity.UNCOMMON, 76, 54, 51, 48, 0.5f, 1.2f, Temperament.TERRITORIAL, MoveStyle.HOP,
            "A piston-armed tinker that punches at the rhythm of a steam whistle.", "sprocket_snap", "cog_catapult", "rivet_rattle", "time_stutter", "overwind");
        add("tinkerbug", "Tinkerbug", MythType.GEAR, Rarity.RARE, 71, 76, 45, 57, 0.7f, 0.8f, Temperament.CURIOUS, MoveStyle.SCUTTLE,
            "A beetle that fixes things whether you asked or not. Leaves a trail of tiny screws.", "rev_and_ram", "rivet_rattle", "steam_squeak", "clatter_clap", "plating_up");
        add("glimmerow", "Glimmerow", MythType.RADIANT, Rarity.COMMON, 47, 41, 34, 47, 0.5f, 0.8f, Temperament.AGGRESSIVE, MoveStyle.FLOAT,
            "A glimmer that learned to hover. Brightens when it is praised and dims when it is stared at.", "halo_bonk", "ribbon_lash", "glint_nudge", "twinkle_spit", "shine_shield");
        add("haloat", "Haloat", MythType.RADIANT, Rarity.COMMON, 59, 38, 53, 32, 1.1f, 0.7f, Temperament.PEACEFUL, MoveStyle.HOP,
            "A cat with a halo and a very poor sense of moral duty.", "ribbon_lash", "halo_bonk", "sparkle_pop", "twinkle_spit", "star_ward");
        add("lumenette", "Lumenette", MythType.RADIANT, Rarity.COMMON, 28, 53, 41, 49, 0.5f, 1.0f, Temperament.NEUTRAL, MoveStyle.WALK,
            "A tiny lamp-keeper who tends other creatures' glows. Sleeps in the daylight.", "glint_nudge", "ribbon_lash", "lantern_lob", "sunburst", "shine_shield");
        add("gleamhog", "Gleamhog", MythType.RADIANT, Rarity.UNCOMMON, 68, 61, 55, 49, 0.6f, 0.7f, Temperament.PEACEFUL, MoveStyle.SCUTTLE,
            "A hedgehog of sunstone quills. Shines when it is happy and flashes when it is not.", "glint_nudge", "comet_rush", "twinkle_spit", "prism_pew", "shine_shield");
        add("twinklet", "Twinklet", MythType.RADIANT, Rarity.RARE, 59, 73, 87, 50, 0.5f, 0.8f, Temperament.CURIOUS, MoveStyle.FLOAT,
            "A star that fell small and decided to stay. Twinkles in morse code, mostly about snacks.", "halo_bonk", "zenith_rush", "lantern_lob", "sparkle_pop", "star_ward");
        add("vesperling", "Vesperling", MythType.SHADE, Rarity.COMMON, 57, 35, 32, 47, 0.5f, 0.8f, Temperament.AGGRESSIVE, MoveStyle.FLOAT,
            "A scrap of dusk that drifted loose. Hides under beds and is very sorry.", "pounce_in_dark", "puddle_lunge", "whisper_beam", "umbrage_spin", "dream_sip");
        add("gloomkin", "Gloomkin", MythType.SHADE, Rarity.COMMON, 30, 38, 34, 54, 0.5f, 1.1f, Temperament.PEACEFUL, MoveStyle.WALK,
            "A sulky little shadow with an enormous hood. Not scary, only moody.", "pounce_in_dark", "sulk_slam", "gloom_grab", "whisper_beam", "wisp_away");
        add("murkitten", "Murkitten", MythType.SHADE, Rarity.COMMON, 52, 38, 38, 51, 0.8f, 0.8f, Temperament.SHY, MoveStyle.SCUTTLE,
            "A kitten made of ink and bad intentions, mostly towards socks.", "sulk_slam", "dusk_spit", "shadow_sneeze", "lights_out", "wisp_away");
        add("umbrawl", "Umbrawl", MythType.SHADE, Rarity.UNCOMMON, 60, 46, 70, 43, 1.0f, 0.9f, Temperament.PEACEFUL, MoveStyle.HOP,
            "A shadow wolf-cub that slinks along the edges of torchlight. Growls politely.", "sulk_slam", "creep_nibble", "gloom_slick", "boo_stomp", "dream_sip");
        add("nightnib", "Nightnib", MythType.SHADE, Rarity.RARE, 41, 65, 76, 76, 0.7f, 0.8f, Temperament.CURIOUS, MoveStyle.SCUTTLE,
            "A nibbling night-bug that eats leftover shadows. Grows when it finds a good dark corner.", "sulk_slam", "shadow_sneeze", "nightmare_nibble", "lights_out", "wisp_away");
        add("pebblin", "Pebblin", MythType.STONE, Rarity.COMMON, 46, 49, 42, 44, 0.6f, 0.9f, Temperament.CURIOUS, MoveStyle.WADDLE,
            "A pebble with limbs and opinions. Always insists it is a boulder.", "pebble_punch", "grit_grind", "geode_lob", "crumble_cannon", "bastion");
        add("cragnip", "Cragnip", MythType.STONE, Rarity.COMMON, 44, 39, 42, 47, 0.6f, 0.7f, Temperament.PEACEFUL, MoveStyle.WADDLE,
            "A mountain-goat pup of grey granite. Pops up on ledges you swear were empty.", "pebble_punch", "rockslide_rush", "pincer_pinch", "gravel_gob", "moss_over");
        add("boulderkin", "Boulderkin", MythType.STONE, Rarity.COMMON, 25, 43, 46, 42, 0.5f, 1.1f, Temperament.CURIOUS, MoveStyle.WALK,
            "A little boulder-person that rolls downhill on purpose.", "pincer_pinch", "grit_grind", "crumble_cannon", "tremor_tap", "moss_over");
        add("gritmite", "Gritmite", MythType.STONE, Rarity.UNCOMMON, 44, 72, 47, 65, 0.7f, 0.6f, Temperament.NEUTRAL, MoveStyle.SCUTTLE,
            "A stone mite with a crust of sand. Digs into walls and lives there fondly.", "pebble_punch", "geode_lob", "grindstone_spin", "quarry_quake", "moss_over");
        add("slatesnail", "Slatesnail", MythType.STONE, Rarity.RARE, 69, 63, 61, 60, 0.8f, 0.8f, Temperament.TERRITORIAL, MoveStyle.WADDLE,
            "A slow slate-grey snail that carries a whole cliff on its back. Loves rain, hates being hurried.", "rubble_rumble", "dust_cough", "quarry_quake", "tremor_tap", "stoneface");
        add("zephling", "Zephling", MythType.GALE, Rarity.COMMON, 33, 35, 49, 59, 0.9f, 0.6f, Temperament.AGGRESSIVE, MoveStyle.FLOAT,
            "A breeze with a little face. Carries seeds, gossip, and the smell of rain.", "dive_peck", "twister_toss", "pinfeather_pop", "breeze_burst", "cloud_cuddle");
        add("gustrel", "Gustrel", MythType.GALE, Rarity.COMMON, 37, 38, 50, 33, 0.5f, 0.9f, Temperament.AGGRESSIVE, MoveStyle.FLOAT,
            "A small gull of storm-grey feathers. Rides gusts as if they were stairs.", "talon_tap", "wind_whistle", "updraft_slam", "breeze_burst", "cloud_cuddle");
        add("cirrup", "Cirrup", MythType.GALE, Rarity.COMMON, 35, 33, 46, 57, 0.6f, 0.9f, Temperament.TERRITORIAL, MoveStyle.WALK,
            "A cloud-wisp biped that hums at high altitude. Drifts lower for biscuits.", "dive_peck", "wind_whistle", "twister_toss", "dust_devil", "cloud_cuddle");
        add("drafton", "Drafton", MythType.GALE, Rarity.UNCOMMON, 57, 54, 43, 49, 0.6f, 0.6f, Temperament.SHY, MoveStyle.SCUTTLE,
            "A quick draft of a dog. Never quite stops moving, even asleep.", "talon_tap", "dive_peck", "cotton_gust", "twister_toss", "cloud_cuddle");
        add("breezelet", "Breezelet", MythType.GALE, Rarity.RARE, 77, 41, 77, 74, 0.5f, 0.8f, Temperament.SHY, MoveStyle.FLOAT,
            "A breeze that has got itself a halo of seeds. Gentle, but very hard to keep in a pen.", "dive_peck", "pinfeather_pop", "gust_flap", "tempest_flap", "cloud_cuddle");
        add("puddlop", "Puddlop", MythType.TIDE, Rarity.COMMON, 54, 40, 54, 29, 0.6f, 0.6f, Temperament.AGGRESSIVE, MoveStyle.SCUTTLE,
            "A small blue puddle-hound that leaves wet paw prints and plays fetch with itself.", "sting_tendril", "squirt", "pearl_pop", "whirlpool_waltz", "kelp_cloak");
        add("saltwhisk", "Saltwhisk", MythType.TIDE, Rarity.COMMON, 38, 57, 33, 37, 1.2f, 0.6f, Temperament.CURIOUS, MoveStyle.WADDLE,
            "A briny eel-cub that sulks in rain barrels. Surprisingly good at hide and seek.", "fin_flick", "pearl_pop", "ink_blot", "whirlpool_waltz", "bubble_mend");
        add("kelpkin", "Kelpkin", MythType.TIDE, Rarity.COMMON, 35, 46, 52, 47, 0.5f, 1.1f, Temperament.SHY, MoveStyle.WADDLE,
            "A knotted little kelp-person that squelches. Smells of sea, hugs like a sea breeze.", "bubble_barge", "ink_blot", "pearl_pop", "whirlpool_waltz", "kelp_cloak");
        add("tidebug", "Tidebug", MythType.TIDE, Rarity.UNCOMMON, 51, 52, 59, 52, 0.7f, 0.8f, Temperament.AGGRESSIVE, MoveStyle.SCUTTLE,
            "A bug that lives on tidelines and rides every wave back in.", "wet_noodle", "bubble_barge", "squirt", "belly_wave", "kelp_cloak");
        add("splashkin", "Splashkin", MythType.TIDE, Rarity.RARE, 71, 68, 60, 46, 0.5f, 0.7f, Temperament.CURIOUS, MoveStyle.FLOAT,
            "A splash that never fell down. Drifts after rivers, chuckling at boats.", "fin_flick", "sting_tendril", "ink_blot", "brine_bolt", "kelp_cloak");
        add("sproutle", "Sproutle", MythType.GROVE, Rarity.COMMON, 31, 53, 35, 35, 0.5f, 1.1f, Temperament.TERRITORIAL, MoveStyle.WALK,
            "A little sprout that follows sunbeams across the floor and is sad at sunset.", "sprout_ram", "vine_lash", "seed_spit", "spore_sprinkle", "photosynth_nap");
        add("mossnout", "Mossnout", MythType.GROVE, Rarity.COMMON, 41, 47, 38, 33, 0.6f, 0.6f, Temperament.TERRITORIAL, MoveStyle.WADDLE,
            "A snuffling creature with a moss-green nose. Roots through leaf litter looking for company.", "vine_lash", "thorn_toss", "sunbeam_sip", "tangle_stomp", "photosynth_nap");
        add("fernlet", "Fernlet", MythType.GROVE, Rarity.COMMON, 49, 38, 49, 36, 0.5f, 0.8f, Temperament.AGGRESSIVE, MoveStyle.FLOAT,
            "A fern that drifts on a stem of air. Unfurls when it is happy.", "creeper_trip", "sunbeam_sip", "seed_spit", "tangle_stomp", "fern_mend");
        add("bramblet", "Bramblet", MythType.GROVE, Rarity.UNCOMMON, 72, 64, 57, 40, 0.6f, 0.7f, Temperament.CURIOUS, MoveStyle.WADDLE,
            "A thorny little scrap that hugs by accident and apologises by blooming.", "sprout_ram", "seed_spit", "petal_storm", "tangle_stomp", "bark_up");
        add("petalpup", "Petalpup", MythType.GROVE, Rarity.RARE, 40, 70, 77, 57, 1.2f, 0.9f, Temperament.AGGRESSIVE, MoveStyle.HOP,
            "A pup in a coat of petals. Smells like spring and sheds on everyone's coat.", "vine_lash", "sprout_ram", "sunbeam_sip", "pollen_puff", "bark_up");
        add("sporelet", "Sporelet", MythType.VENOM, Rarity.COMMON, 34, 35, 57, 43, 0.5f, 1.1f, Temperament.PEACEFUL, MoveStyle.HOP,
            "A mushroom-capped sprite that puffs when startled. The puffs are mostly polite.", "tendril_lash", "fever_gaze", "spore_burst", "slime_stomp", "sleep_it_off");
        add("toxling", "Toxling", MythType.VENOM, Rarity.COMMON, 41, 31, 47, 45, 0.6f, 0.6f, Temperament.PEACEFUL, MoveStyle.HOP,
            "A bright green toxin-toad. Brightly warns, rarely bites.", "pounce_and_pout", "tail_prick", "mist_mutter", "spore_burst", "rubbery_hide");
        add("stingnip", "Stingnip", MythType.VENOM, Rarity.COMMON, 29, 52, 41, 43, 0.6f, 0.6f, Temperament.TERRITORIAL, MoveStyle.SCUTTLE,
            "A stripy nibbler. Its sting is small, but its opinions are not.", "tendril_lash", "drool_dart", "pustule_pop", "gas_giggle", "bio_shell");
        add("gooplet", "Gooplet", MythType.VENOM, Rarity.UNCOMMON, 57, 60, 40, 58, 0.5f, 0.7f, Temperament.AGGRESSIVE, MoveStyle.FLOAT,
            "A glob of green goo that learned to float. Leaves a faint, slightly sweet trail.", "pounce_and_pout", "phase_lunge", "toxic_spit", "slime_stomp", "spore_mend");
        add("hissle", "Hissle", MythType.VENOM, Rarity.RARE, 74, 62, 59, 51, 1.2f, 0.6f, Temperament.CURIOUS, MoveStyle.WADDLE,
            "A thin, glossy snakeling. Hisses its own name in warning.", "tail_prick", "cap_slam", "gooey_grab", "toxic_spit", "bio_shell");
        add("bumbly", "Bumbly", MythType.NORMAL, Rarity.COMMON, 37, 37, 39, 51, 0.9f, 0.8f, Temperament.TERRITORIAL, MoveStyle.SCUTTLE,
            "A bumbling brown cub that trips on its own paws and is very proud of it.", "noodle_slap", "belly_flop", "pebble_flick", "tantrum", "brace_up");
        add("snufflet", "Snufflet", MythType.NORMAL, Rarity.COMMON, 51, 37, 40, 38, 0.8f, 0.8f, Temperament.CURIOUS, MoveStyle.SCUTTLE,
            "A snuffling thing that finds snacks you forgot about.", "steamroll", "tackle", "belly_flop", "lullaby_puff", "snack_break");
        add("wobblin", "Wobblin", MythType.NORMAL, Rarity.COMMON, 48, 35, 43, 39, 0.6f, 0.9f, Temperament.NEUTRAL, MoveStyle.HOP,
            "A round little wobbler that walks as if the floor were a boat.", "pillow_bonk", "steamroll", "lullaby_puff", "stink_eye", "brace_up");
        add("fluffo", "Fluffo", MythType.NORMAL, Rarity.UNCOMMON, 50, 36, 72, 62, 0.5f, 0.9f, Temperament.NEUTRAL, MoveStyle.FLOAT,
            "A floating fluffball that is entirely cuddle. Warm, quiet, and strangely buoyant.", "steamroll", "spit_wad", "tantrum", "ruckus", "brace_up");
        add("crumbird", "Crumbird", MythType.NORMAL, Rarity.RARE, 80, 67, 49, 74, 0.5f, 1.1f, Temperament.SHY, MoveStyle.WADDLE,
            "A plump pigeon-ish biped that hoards crumbs. Surprisingly fast when food is involved.", "pillow_bonk", "belly_flop", "confetti_pop", "lullaby_puff", "brace_up");
    }
    private static void roster16() {

    }
    // </wild2-roster:26.2>
    // <bog-roster:26.2>
    private static void roster13() {
        add("peatlump", "Peatlump", MythType.STONE, Rarity.UNCOMMON, 30, 56, 62, 28, 0.6f, 1.1f, Temperament.PEACEFUL, MoveStyle.WADDLE,
            "A brick of old peat that woke up warm. Smells of rain and burnt toast, and bogs hold their breath around it.", "pebble_punch", "gravel_gob", "tremor_tap", "grit_grind", "moss_over");
        add("mirewick", "Mirewick", MythType.SHADE, Rarity.UNCOMMON, 22, 58, 34, 66, 0.5f, 0.9f, Temperament.CURIOUS, MoveStyle.FLOAT,
            "A will-o-wisp in a cracked marsh lantern. It lures travellers off the path and then politely gives directions back.", "whisper_beam", "dusk_spit", "creep_nibble", "lights_out", "wisp_away");
        add("leechette", "Leechette", MythType.VENOM, Rarity.UNCOMMON, 24, 60, 36, 58, 0.5f, 1.2f, Temperament.AGGRESSIVE, MoveStyle.SCUTTLE,
            "A glossy leech with a round, hopeful mouth. It only wants a hug; the hug is the problem.", "nibble_nip", "drool_dart", "tail_prick", "slime_stomp", "sleep_it_off");
        add("newtle", "Newtle", MythType.TIDE, Rarity.UNCOMMON, 24, 54, 44, 62, 1.2f, 0.8f, Temperament.CURIOUS, MoveStyle.WALK,
            "A bright orange newt with a frill of gills. Claims every puddle as its own and every ripple as an insult.", "fin_flick", "belly_wave", "squirt", "dribble_dunk", "tide_nap");
        add("herondell", "Herondell", MythType.TIDE, Rarity.RARE, 26, 66, 46, 78, 0.8f, 1.2f, Temperament.SHY, MoveStyle.WALK,
            "A grey heron that stands so still the fog forgets it. Strikes only once, and never misses.", "dive_peck", "brine_bolt", "whirlpool_waltz", "talon_tap", "kelp_cloak");
        add("snapweed", "Snapweed", MythType.GROVE, Rarity.RARE, 34, 70, 68, 30, 0.8f, 0.9f, Temperament.TERRITORIAL, MoveStyle.WALK,
            "A snapping turtle whose shell grew a whole pond. Ducklings of other species sometimes nest there, unharmed.", "creeper_trip", "thorn_toss", "tangle_stomp", "bramble_hug", "bark_up");
        add("cattailor", "Cattailor", MythType.GROVE, Rarity.UNCOMMON, 26, 52, 52, 54, 0.5f, 1.4f, Temperament.PEACEFUL, MoveStyle.WALK,
            "A cattail that stitches reeds into hats. Offers one to everyone; the sizes are all wrong.", "leaf_whap", "seed_spit", "petal_storm", "sprout_ram", "photosynth_nap");
        add("murkfin", "Murkfin", MythType.TIDE, Rarity.UNCOMMON, 23, 56, 38, 70, 1.2f, 0.6f, Temperament.NEUTRAL, MoveStyle.SCUTTLE,
            "An eel the colour of pond bottom. Only its small, cheerful eyes ever show.", "wet_noodle", "ink_blot", "whirlpool_waltz", "bubble_barge", "tide_nap");
        add("lilypadre", "Lilypadre", MythType.GROVE, Rarity.UNCOMMON, 27, 50, 56, 40, 0.5f, 0.8f, Temperament.PEACEFUL, MoveStyle.WADDLE,
            "A lily pad wearing a frog's patience and a flower's good manners. Blesses puddles at dawn.", "sprout_ram", "pollen_puff", "tangle_stomp", "bramble_hug", "photosynth_nap");
        add("dartfly", "Dartfly", MythType.GALE, Rarity.UNCOMMON, 21, 58, 34, 82, 1.0f, 0.6f, Temperament.SHY, MoveStyle.FLOAT,
            "A dragonfly with a stitched-glass tail. Hovers where the reeds meet the light and darts at anything that blinks.", "flutter_bump", "wind_whistle", "dust_devil", "whirl_swipe", "tuck_and_drift");
        add("skipmud", "Skipmud", MythType.TIDE, Rarity.UNCOMMON, 25, 55, 46, 64, 0.9f, 0.8f, Temperament.CURIOUS, MoveStyle.HOP,
            "A fish that left the water on a dare and never went back. Skips across mud faster than you can slip.", "fin_flick", "dribble_dunk", "drizzle_burst", "pearl_pop", "tide_nap");
        add("sporecap", "Sporecap", MythType.VENOM, Rarity.UNCOMMON, 28, 54, 48, 38, 0.6f, 0.9f, Temperament.TERRITORIAL, MoveStyle.WADDLE,
            "A mushroom with strong feelings about personal space. The cloud it makes when startled glitters.", "nibble_nip", "mist_mutter", "pustule_pop", "gooey_grab", "rubbery_hide");
        add("mistmoor", "Mistmoor", MythType.SHADE, Rarity.RARE, 28, 64, 40, 70, 0.6f, 1.1f, Temperament.SHY, MoveStyle.FLOAT,
            "Fog that decided to be someone. Wherever it drifts the moor goes quiet and the frogs stop mid-song.", "whisper_beam", "nightmare_nibble", "umbrage_spin", "gloom_grab", "dream_sip");
        add("quagmirk", "Quagmirk", MythType.STONE, Rarity.UNCOMMON, 29, 58, 64, 36, 0.7f, 0.6f, Temperament.TERRITORIAL, MoveStyle.SCUTTLE,
            "A crab that hides under a lid of dried mud. It is not stuck in the bog; the bog is stuck to it.", "pebble_punch", "geode_lob", "quarry_quake", "rockslide_rush", "stoneface");
        add("bulrusher", "Bulrusher", MythType.GROVE, Rarity.UNCOMMON, 24, 52, 46, 60, 0.5f, 1.4f, Temperament.CURIOUS, MoveStyle.WALK,
            "A bundle of reeds tied with its own grass. Whistles when the wind is right and sulks when it is not.", "leaf_whap", "seed_spit", "spore_sprinkle", "creeper_trip", "photosynth_nap");
        add("gaspuff", "Gaspuff", MythType.VENOM, Rarity.UNCOMMON, 26, 53, 38, 52, 0.8f, 1.1f, Temperament.PEACEFUL, MoveStyle.FLOAT,
            "A bladder of marsh gas with a polite face. It burps to say hello, then apologises for hours.", "drool_dart", "mist_mutter", "gas_giggle", "gooey_grab", "sleep_it_off");
        add("mirehound", "Mirehound", MythType.SHADE, Rarity.RARE, 30, 68, 44, 76, 0.8f, 0.9f, Temperament.NEUTRAL, MoveStyle.WALK,
            "A moor dog the colour of wet slate. Its eyes glow like far-off lanterns, and it only ever leads you home.", "pounce_in_dark", "shadow_sneeze", "boo_stomp", "creep_nibble", "wisp_away");
        add("cranberrow", "Cranberrow", MythType.GROVE, Rarity.UNCOMMON, 31, 60, 52, 44, 0.8f, 0.7f, Temperament.TERRITORIAL, MoveStyle.WALK,
            "A bog badger with a back of ripe cranberries. Digs burrows that flood politely and fills them with snacks.", "sprout_ram", "seed_spit", "tangle_stomp", "bramble_hug", "bark_up");
        add("muckmaw", "Muckmaw", MythType.TIDE, Rarity.RARE, 36, 74, 60, 40, 1.2f, 0.6f, Temperament.AGGRESSIVE, MoveStyle.WALK,
            "A broad, patient gator that wears the bog like a coat. Its smile is an old family heirloom.", "bubble_barge", "brine_bolt", "belly_wave", "wet_noodle", "kelp_cloak");
        add("weepwillow", "Weepwillow", MythType.GROVE, Rarity.RARE, 32, 62, 54, 42, 0.6f, 1.3f, Temperament.PEACEFUL, MoveStyle.WALK,
            "A young willow that cries after every rain, from happiness. Whatever it shelters is calm by evening.", "bramble_hug", "pollen_puff", "petal_storm", "leaf_whap", "photosynth_nap");
        add("boggle", "Boggle", MythType.SHADE, Rarity.UNCOMMON, 24, 59, 40, 64, 0.6f, 1.1f, Temperament.CURIOUS, MoveStyle.WALK,
            "A hairy little bog goblin in a coat of duckweed. Swaps shiny pebbles for secrets and is bad at both.", "gloom_grab", "sulk_slam", "boo_stomp", "dusk_spit", "dream_sip");
        add("sallowander", "Sallowander", MythType.VENOM, Rarity.RARE, 27, 66, 44, 72, 1.2f, 0.6f, Temperament.SHY, MoveStyle.WALK,
            "A black salamander with glowing sallow spots. The brighter the spots, the less you should touch it.", "tail_prick", "fever_gaze", "slime_stomp", "gooey_grab", "rubbery_hide");
        add("lanternfin", "Lanternfin", MythType.TIDE, Rarity.RARE, 29, 64, 42, 58, 0.8f, 1.2f, Temperament.TERRITORIAL, MoveStyle.FLOAT,
            "A bog anglerfish with a lure like a tiny marsh light. Hunts at dusk and then holds the lantern for its prey.", "bubble_barge", "ink_blot", "whirlpool_waltz", "fin_flick", "tide_nap");
        add("marshmare", "Marshmare", MythType.TIDE, Rarity.RARE, 33, 68, 50, 80, 1.1f, 0.9f, Temperament.NEUTRAL, MoveStyle.WALK,
            "A pony of grey pond-weed with a mane of rushes. Never sinks, and neither does anyone it lets ride along beside it.", "dribble_dunk", "squirt", "drizzle_burst", "bubble_barge", "kelp_cloak");
    }
    private static void roster14() {
        add("mirestag", "Mirestag", MythType.GROVE, Rarity.RARE, 44, 70, 58, 76, 1.2f, 2.0f, Temperament.PEACEFUL, MoveStyle.WALK,
            "A bog stag with antlers of living reed. Wades chest-deep without a ripple and carries its rider dry.", "sprout_ram", "thorn_toss", "tangle_stomp", "leaf_whap", "bark_up");
        add("peatox", "Peatox", MythType.STONE, Rarity.RARE, 56, 78, 74, 40, 1.2f, 1.3f, Temperament.PEACEFUL, MoveStyle.WALK,
            "A slow ox cut from black peat. Steams in the cold and is warm to lean on all winter.", "rockslide_rush", "geode_lob", "grit_grind", "quarry_quake", "stoneface");
        add("fenstrider", "Fenstrider", MythType.TIDE, Rarity.RARE, 42, 66, 52, 92, 1.2f, 1.6f, Temperament.SHY, MoveStyle.WALK,
            "A long-legged marsh strider that crosses water without a splash. Its stride is a rhythm, and riders pick up the beat.", "bubble_barge", "brine_bolt", "whirlpool_waltz", "fin_flick", "kelp_cloak");
        add("bogback", "Bogback", MythType.GROVE, Rarity.RARE, 58, 64, 82, 28, 1.1f, 1.4f, Temperament.PEACEFUL, MoveStyle.WALK,
            "A tortoise as wide as a cart with a shell full of ferns. Never hurried, never lost, and happy to give lifts.", "bramble_hug", "seed_spit", "tangle_stomp", "creeper_trip", "photosynth_nap");
        add("muckhide", "Muckhide", MythType.TIDE, Rarity.RARE, 60, 72, 66, 34, 1.2f, 1.1f, Temperament.TERRITORIAL, MoveStyle.WALK,
            "A mud-coated hippo of the deep bog. Hides underwater and surfaces under riders who ask kindly.", "dribble_dunk", "belly_wave", "ink_blot", "wet_noodle", "tide_nap");
        add("gloomwolf", "Gloomwolf", MythType.SHADE, Rarity.RARE, 44, 76, 52, 88, 1.2f, 1.6f, Temperament.NEUTRAL, MoveStyle.WALK,
            "A big, quiet wolf of the moor. Its eyes light the way home and never the way in.", "pounce_in_dark", "gloom_grab", "umbrage_spin", "whisper_beam", "wisp_away");
        add("reedbuck", "Reedbuck", MythType.GROVE, Rarity.RARE, 40, 64, 50, 94, 1.2f, 1.8f, Temperament.SHY, MoveStyle.WALK,
            "A pale antelope striped like reeds in the wind. Fast enough that a rider only needs to hold on.", "sprout_ram", "pollen_puff", "petal_storm", "creeper_trip", "photosynth_nap");
        add("fenbison", "Fenbison", MythType.GROVE, Rarity.EPIC, 62, 80, 70, 56, 1.2f, 1.8f, Temperament.NEUTRAL, MoveStyle.WALK,
            "A shaggy bison with a cattail mane and a calm that settles whole herds. Rare, and loyal once won.", "sprout_ram", "sunbeam_sip", "tangle_stomp", "bramble_hug", "bark_up");
        add("bogsnapper", "Bogsnapper", MythType.TIDE, Rarity.EPIC, 60, 80, 68, 54, 1.2f, 1.0f, Temperament.AGGRESSIVE, MoveStyle.WALK,
            "A great gator, seat-broad and mud-green. Rides low and fast, and terrifies everything but its rider.", "bubble_barge", "ink_blot", "belly_wave", "dribble_dunk", "tide_nap");
        add("sporeboar", "Sporeboar", MythType.VENOM, Rarity.RARE, 46, 72, 56, 70, 1.2f, 1.1f, Temperament.TERRITORIAL, MoveStyle.WALK,
            "A boar with a mushroom garden down its spine. Charges first, apologises in spores.", "pounce_and_pout", "barb_barrage", "pustule_pop", "tail_prick", "rubbery_hide");
        add("wispmare", "Wispmare", MythType.SHADE, Rarity.EPIC, 48, 74, 50, 92, 1.2f, 1.6f, Temperament.SHY, MoveStyle.WALK,
            "A pony of pale marsh-light. It shows riders the safe path and leaves the unsafe ones glowing.", "sulk_slam", "whisper_beam", "lights_out", "pounce_in_dark", "dream_sip");
        add("mossmoose", "Mossmoose", MythType.GROVE, Rarity.EPIC, 60, 76, 66, 60, 1.2f, 2.0f, Temperament.PEACEFUL, MoveStyle.WALK,
            "A moose with a garden for antlers. Birds nest there and riders are told to duck.", "bramble_hug", "thorn_toss", "petal_storm", "sprout_ram", "photosynth_nap");
        add("gasbull", "Gasbull", MythType.VENOM, Rarity.RARE, 54, 70, 60, 52, 1.1f, 1.2f, Temperament.NEUTRAL, MoveStyle.WALK,
            "A bull swollen with marsh gas, drifting a hand above the mud. Burps are loud, polite, and mildly flammable.", "pounce_and_pout", "drool_dart", "gas_giggle", "gooey_grab", "sleep_it_off");
        add("quagmule", "Quagmule", MythType.STONE, Rarity.RARE, 52, 66, 70, 58, 1.2f, 1.7f, Temperament.PEACEFUL, MoveStyle.WALK,
            "A mule of packed bog-clay, patient and heavy-footed. Carries anything and complains about none of it.", "pebble_punch", "dust_cough", "tremor_tap", "rockslide_rush", "moss_over");
        add("salamount", "Salamount", MythType.VENOM, Rarity.RARE, 46, 72, 54, 72, 1.2f, 1.0f, Temperament.SHY, MoveStyle.WALK,
            "A black salamander big enough to ride, with glowing spots down its back. Warm to the touch, venom permitting.", "tail_prick", "fever_gaze", "slime_stomp", "nibble_nip", "rubbery_hide");
        add("dredgemare", "Dredgemare", MythType.TIDE, Rarity.RARE, 50, 68, 60, 82, 1.2f, 1.6f, Temperament.NEUTRAL, MoveStyle.WALK,
            "A draught-horse of grey pond-mud, strong as a lock gate. Never tires, and sheds pondweed wherever it stands.", "fin_flick", "squirt", "drizzle_burst", "bubble_barge", "tide_nap");
    }
    // </bog-roster:26.2>

    public static Species byId(String id) { return BY_ID.get(id); }
    public static Collection<Species> all() { return Collections.unmodifiableCollection(BY_ID.values()); }
    public boolean legendary() { return rarity == Rarity.LEGENDARY || rarity == Rarity.MYTHIC; }
    public boolean mythic() { return rarity == Rarity.MYTHIC; }

    /** Hand-set knockback resistance (0..1). Auralith, the dawn guardian, is the immovable one. */
    private static final Map<String, Double> KNOCKBACK_OVERRIDE = Map.of("auralith", 0.9);

    /** 0 = flies back like any mob, 1 = cannot be pushed. Derived from defence, size and rarity unless overridden. Pure, so it is unit tested. */
    public double knockbackResistance() {
        Double o = KNOCKBACK_OVERRIDE.get(id);
        if (o != null) return o;
        double v = Math.max(0, (defense - 40) / 200.0) + (legendary() ? 0.2 : 0) + (height >= 2.5f ? 0.1 : 0);
        return Math.min(0.8, v);
    }
    public List<Ability> abilities() { return abilityIds.stream().map(Ability::byId).toList(); }
}
