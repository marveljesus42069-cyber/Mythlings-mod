package dev.mythlings.core;

import java.util.*;

/** Which AnimStyle each ability uses. Every registered ability must be listed here (AnimTest enforces it). */
public final class AbilityAnims {
    private AbilityAnims() {}
    private static final Map<String, AnimStyle> M = new LinkedHashMap<>();
    private static void m(AnimStyle s, String... ids) { for (String id : ids) M.put(id, s); }

    static {
        m(AnimStyle.LUNGE, "tackle");
        m(AnimStyle.BONK, "pillow_bonk", "noggin_bonk", "pincer_pinch");
        m(AnimStyle.WHIP, "vine_lash", "sting_tendril", "slither_shock", "branch_swat", "nightcap_whip");
        m(AnimStyle.CHARGE, "spring_snap", "puddle_lunge");
        m(AnimStyle.SPIN, "overwind", "maelstrom", "eclipse");
        m(AnimStyle.SLAM, "root_slam", "cap_slam", "canopy_crash", "tidal_crash", "slumber_slam", "avalanche", "elder_slam");
        m(AnimStyle.SPIT, "splash", "toxic_spit", "gloom_slick", "wax_drip", "feather_dart", "snowball_toss",
                "moss_slosh", "candelabra_volley", "feather_barrage", "gush_barrel", "sap_barrage");
        m(AnimStyle.BURST, "zap", "lullaby_puff", "spore_burst", "boiler_burst", "spine_volley", "spore_storm");
        m(AnimStyle.BEAM, "steam_cannon", "basilisk_stare", "boulder_barrage", "snorkel_geyser", "glacier_hurl",
                "boulder_toss", "chain_zap", "tidal_surge", "slag_lob");
        m(AnimStyle.FLARE, "wick_flare", "gust_flap", "inferno_wick", "tempest_flap");
        m(AnimStyle.CURL, "clank_guard", "shell_up", "bastion");
        m(AnimStyle.MEND, "bubble_mend", "fern_mend");
        // Auralith line forms
        m(AnimStyle.BEAM, "sunrise_volley", "solar_judgement", "cinder_comet", "crimson_lance", "moonbeam_lance", "glacial_moonfall");
        m(AnimStyle.FLARE, "halo_flare", "scorch_ring", "frost_halo");
        m(AnimStyle.BURST, "zenith_collapse", "sunfall", "eclipse_tide");
        // Titan-scale Epics
        m(AnimStyle.BEAM, "calamity_beam", "boulder_barrage", "starfall_requiem");
        m(AnimStyle.BURST, "seam_burst", "tectonic_stomp", "hollow_nova");
        // Mythic forms
        m(AnimStyle.BEAM, "emberstorm_dive", "wyrmfire_apocalypse", "leviathan_tide", "plasma_roar", "annihilation_beam", "sun_goddess_blaze");
        m(AnimStyle.LUNGE, "maelstrom_grip", "solar_tail_whirl");
        m(AnimStyle.BURST, "venom_nova", "stinger_cataclysm", "kraken_collapse", "world_breaker", "eclipse_sovereign");
        m(AnimStyle.FLARE, "echo_quake", "crystal_surge", "golden_dawn");
        // Mythics
        m(AnimStyle.DECREE, "dragonfire", "void_breath");
        m(AnimStyle.WHIP, "scorpion_sting", "nine_tail_sweep");
        m(AnimStyle.BONK, "rend_armor");
        m(AnimStyle.CATACLYSM, "sky_dive", "crystal_storm", "celestial_dive");
        m(AnimStyle.BASTION, "pack_howl", "adapt_armor", "mirage_veil", "thick_hide");
        m(AnimStyle.REVERIE, "ember_ward", "regenerate", "sunlit_mend", "tide_ward");
        m(AnimStyle.SLAM, "tentacle_crush", "colossal_crush");
        m(AnimStyle.CHARGE, "rhino_charge");
        m(AnimStyle.FLARE, "sonar_pulse", "dawn_roar");
        m(AnimStyle.BEAM, "riptide_rush");
        m(AnimStyle.SPIN, "tail_scythe");
        m(AnimStyle.BURST, "eclipse_flare", "chain_reaction", "extinction_event");
        m(AnimStyle.BONK, "twin_bite");
        m(AnimStyle.DECREE, "gamma_breath");
        m(AnimStyle.WHIP, "tail_lash");
        m(AnimStyle.CATACLYSM, "meltdown_nova");
        m(AnimStyle.BASTION, "mutant_hide");
        m(AnimStyle.REVERIE, "isotope_mend");
        m(AnimStyle.LUNGE, "fallout_crush");
        m(AnimStyle.BEAM, "critical_mass", "singularity_breath", "supernova_lance");
        m(AnimStyle.LUNGE, "void_rend");
        m(AnimStyle.WHIP, "blade_lash");
        m(AnimStyle.CATACLYSM, "event_horizon");
        m(AnimStyle.BURST, "heat_death");
        m(AnimStyle.BASTION, "chitin_phase");
        m(AnimStyle.REVERIE, "stellar_mend");
        m(AnimStyle.SLAM, "gravity_maw");
        m(AnimStyle.BURST, "rift_collapse");
        // Legendary exclusives
        m(AnimStyle.DECREE, "dawnbeam", "umbral_lance", "crescendo", "aurora_lance", "thorn_lance", "pendulum_beam", "venom_lance");
        m(AnimStyle.CATACLYSM, "radiant_nova", "landslide", "whiteout", "eruption", "bloom_nova", "chime_blast", "miasma_bloom");
        m(AnimStyle.BASTION, "mountain_guard", "static_veil", "shell_ward", "rime_veil", "kiln_heart", "heartwood_guard", "stopped_clock", "chitin_ward");
        m(AnimStyle.REVERIE, "dawn_mend", "veil_mend", "overture_mend", "deep_mend", "frost_mend", "ember_mend", "canopy_mend", "rewind_mend", "antivenin_mend");

        // Legendary batch 2 (non-exclusive styles)
        m(AnimStyle.WHIP, "strangle_coil", "stinger_strike");
        m(AnimStyle.SPIN, "minute_hand");
        m(AnimStyle.BONK, "claw_crush");
        m(AnimStyle.FLARE, "pollen_tempest");
        m(AnimStyle.BURST, "time_stutter");

        // Space dragons
        m(AnimStyle.BEAM, "cosmic_bolt");
        m(AnimStyle.BURST, "starburst");
        m(AnimStyle.CHARGE, "comet_rush");
        m(AnimStyle.CURL, "star_ward");
        m(AnimStyle.MEND, "astral_mend");

        m(AnimStyle.SPIT, "plasma_orb");
        m(AnimStyle.BURST, "xeno_pulse");
        m(AnimStyle.CHARGE, "phase_lunge");
        m(AnimStyle.WHIP, "tendril_lash");
        m(AnimStyle.CURL, "bio_shell");
        m(AnimStyle.MEND, "spore_mend");

        // <generated:anim-calls>
        gen0();
        gen1();
        gen2();
    // </generated:anim-calls>
    }

    // <generated:anim-methods>
    private static void gen0() {
        m(AnimStyle.LUNGE, "scuffle", "singe", "static_nip", "chill_nudge", "flutter_bump", "pebble_punch", "nibble_nip", "creep_nibble", "glint_nudge", "sprocket_snap");
        m(AnimStyle.BONK, "belly_flop", "hot_potato", "dribble_dunk", "bramble_hug", "jolt_jab", "icicle_poke", "talon_tap", "rubble_rumble", "sulk_slam", "halo_bonk", "piston_punch", "halo_cleave", "summit_slam");
        m(AnimStyle.WHIP, "noodle_slap", "smoulder_nuzzle", "fin_flick", "wet_noodle", "leaf_whap", "creeper_trip", "tangle_zap", "slush_slap", "grit_grind", "gooey_grab", "tail_prick", "gloom_grab", "ribbon_lash", "chain_flail", "shroud_rend", "tuning_strike", "tong_swing");
        m(AnimStyle.CHARGE, "steamroll", "kindle_rush", "bubble_barge", "sprout_ram", "zip_dash", "glide_tackle", "dive_peck", "rockslide_rush", "pounce_and_pout", "pounce_in_dark", "dazzle_dash", "rev_and_ram", "zenith_rush", "scree_roll", "shell_ram", "stag_charge", "spaghettify");
        m(AnimStyle.SPIT, "spit_wad", "pebble_flick", "ember_spit", "fireball_burp", "squirt", "ink_blot", "seed_spit", "thorn_toss", "ball_lightning", "arc_flick", "sleet_spit", "hail_hurl", "cotton_gust", "twister_toss", "gravel_gob", "geode_lob", "drool_dart", "barb_barrage", "dusk_spit", "nightmare_nibble", "twinkle_spit", "lantern_lob", "bolt_bark", "cog_catapult");
        m(AnimStyle.BURST, "confetti_pop", "mega_sneeze", "ash_fling", "backdraft", "pearl_pop", "drizzle_burst", "pollen_puff", "spore_sprinkle", "fizzle_bolt", "pop_rocks", "flurry_pop", "cold_snap", "pinfeather_pop", "dust_cough", "mist_mutter", "gas_giggle", "pustule_pop", "shadow_sneeze", "lights_out", "sparkle_pop", "sunburst", "steam_squeak", "pressure_release", "nightfall_dust", "staccato_storm", "snowfall_volley");
    }
    private static void gen1() {
        m(AnimStyle.BEAM, "stink_eye", "flare_gun", "brine_bolt", "sunbeam_sip", "thunder_hiccup", "frost_breath", "wind_whistle", "crumble_cannon", "fever_gaze", "whisper_beam", "prism_pew", "rivet_rattle", "brine_geyser", "cinder_blast");
        m(AnimStyle.SLAM, "ruckus", "bonfire_stomp", "belly_wave", "tangle_stomp", "snowdrift_slam", "updraft_slam", "tremor_tap", "quarry_quake", "slime_stomp", "boo_stomp", "clatter_clap");
        m(AnimStyle.SPIN, "tantrum", "whirlpool_waltz", "shock_waltz", "whirl_swipe", "dust_devil", "grindstone_spin", "umbrage_spin", "glitter_spin", "gearbox_grind", "gravity_well");
        m(AnimStyle.CURL, "brace_up", "stoke", "kelp_cloak", "bark_up", "static_cling", "frost_coat", "tuck_and_drift", "stoneface", "rubbery_hide", "wisp_away", "shine_shield", "plating_up");
        m(AnimStyle.MEND, "snack_break", "hearth_hug", "tide_nap", "photosynth_nap", "capacitor_nap", "hibernate_hum", "cloud_cuddle", "moss_over", "sleep_it_off", "dream_sip", "glow_nap", "oil_and_polish");
        m(AnimStyle.FLARE, "heat_shimmer", "petal_storm", "storm_sneeze", "shiver_wave", "breeze_burst", "gleam_gavotte");
    }
    private static void gen2() {
        m(AnimStyle.DECREE, "singularity", "decree_of_mittens");
        m(AnimStyle.LUNGE, "smite_paw", "good_boy_bonk", "mighty_tackle");
        m(AnimStyle.DECREE, "fetch_stick");
        m(AnimStyle.SPIN, "happy_zoomies");
        m(AnimStyle.BURST, "loyal_howl");
        m(AnimStyle.REVERIE, "belly_rubs");
        m(AnimStyle.BURST, "knock_it_off", "ninefold_nova");
        m(AnimStyle.SPIN, "divine_zoomies");
        m(AnimStyle.REVERIE, "worship_mend");
        m(AnimStyle.CATACLYSM, "event_horizon");
    }
    // </generated:anim-methods>

    static void register(AnimStyle s, String id) { M.put(id, s); }
    public static boolean has(String abilityId) { return M.containsKey(FormMoves.baseId(abilityId)); }

    public static AnimStyle of(Ability a) {
        AnimStyle s = M.get(FormMoves.baseId(a.id()));
        if (s != null) return s;
        return switch (a.kind()) {   // safety net for abilities added later
            case MELEE -> AnimStyle.LUNGE; case RANGED -> AnimStyle.SPIT; case AREA -> AnimStyle.BURST;
            case SELF_GUARD -> AnimStyle.CURL; case HEAL -> AnimStyle.MEND;
        };
    }
}
