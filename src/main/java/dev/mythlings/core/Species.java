package dev.mythlings.core;

import java.util.*;

/** Data for one species. Each species gets its OWN registered EntityType and its own model/texture. */
public record Species(String id, String displayName, MythType type, Rarity rarity,
                      int hp, int attack, int defense, int speed, float width, float height,
                      Temperament temperament, MoveStyle moveStyle, List<String> abilityIds, String blurb) {

    private static final Map<String, Species> BY_ID = new LinkedHashMap<>();
    private static void add(String id, String name, MythType t, Rarity r, int hp, int atk, int def, int spd,
                            float w, float h, Temperament tm, MoveStyle ms, String blurb, String... abilities) {
        BY_ID.put(id, new Species(id, name, t, r, hp, atk, def, spd, w, h, tm, ms, List.of(abilities), blurb));
    }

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

        // <generated:species-calls>
        roster0();
        roster1();
        roster2();
        roster3();
        roster4();
        roster5();
    // </generated:species-calls>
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
    }
    // </generated:species-methods>

    public static Species byId(String id) { return BY_ID.get(id); }
    public static Collection<Species> all() { return Collections.unmodifiableCollection(BY_ID.values()); }
    public boolean legendary() { return rarity == Rarity.LEGENDARY; }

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
