package dev.mythlings.core;

import java.util.*;

/** effect is a vanilla mob effect id applied to the target (or self for SELF_GUARD), or null. */
public record Ability(String id, String name, MythType type, AbilityKind kind, int power,
                      int cooldownTicks, double range, double radius, String effect, int effectTicks) {

    private static final Map<String, Ability> BY_ID = new LinkedHashMap<>();
    private static Ability add(Ability a) { BY_ID.put(a.id, a); return a; }
    public static Ability byId(String id) { Ability a = BY_ID.get(id); return a != null || id == null ? a : FormMoves.resolve(id); }
    static void register(Ability a) { BY_ID.put(a.id, a); }
    public static Collection<Ability> all() { return Collections.unmodifiableCollection(BY_ID.values()); }

    private static Ability melee(String id, String n, MythType t, int p, int cd, double r, String fx, int fxT) {
        return add(new Ability(id, n, t, AbilityKind.MELEE, p, cd, r, 0, fx, fxT)); }
    private static Ability ranged(String id, String n, MythType t, int p, int cd, double r, String fx, int fxT) {
        return add(new Ability(id, n, t, AbilityKind.RANGED, p, cd, r, 0, fx, fxT)); }

    static {
        melee("tackle", "Tackle", MythType.NORMAL, 40, 20, 2.2, null, 0);
        melee("vine_lash", "Vine Lash", MythType.GROVE, 55, 30, 3.5, "minecraft:slowness", 60);
        ranged("splash", "Water Jet", MythType.TIDE, 45, 28, 8, null, 0);
        ranged("zap", "Zap", MythType.SPARK, 50, 25, 9, "minecraft:slowness", 30);
        ranged("toxic_spit", "Toxic Spit", MythType.VENOM, 35, 35, 9, "minecraft:poison", 80);
        ranged("dawnbeam", "Dawnbeam", MythType.RADIANT, 100, 100, 16, "minecraft:glowing", 100);
        add(new Ability("clank_guard", "Iron Guard", MythType.GEAR, AbilityKind.SELF_GUARD, 0, 220, 0, 0, "minecraft:resistance", 100));
        add(new Ability("bubble_mend", "Bubble Mend", MythType.TIDE, AbilityKind.HEAL, 25, 300, 0, 0, null, 0));
        add(new Ability("dawn_mend", "Dawn Mend", MythType.RADIANT, AbilityKind.HEAL, 30, 400, 0, 0, null, 0));
        add(new Ability("radiant_nova", "Radiant Nova", MythType.RADIANT, AbilityKind.AREA, 90, 160, 0, 6.0, "minecraft:blindness", 60));

        // ---- Stage 4 abilities ----
        melee("pillow_bonk", "Pound", MythType.NORMAL, 35, 25, 2.2, "minecraft:weakness", 60);
        ranged("lullaby_puff", "Soothing Breath", MythType.NORMAL, 30, 60, 7, "minecraft:slowness", 100);
        melee("spring_snap", "Spring Strike", MythType.GEAR, 50, 24, 2.4, null, 0);
        add(new Ability("overwind", "Overdrive", MythType.GEAR, AbilityKind.SELF_GUARD, 0, 260, 0, 0, "minecraft:speed", 120));
        ranged("gloom_slick", "Murk Spray", MythType.SHADE, 40, 30, 8, "minecraft:blindness", 40);
        melee("puddle_lunge", "Shadow Lunge", MythType.SHADE, 45, 26, 2.6, null, 0);
        melee("pincer_pinch", "Pincer Pinch", MythType.STONE, 60, 32, 2.8, null, 0);
        add(new Ability("shell_up", "Withdraw", MythType.STONE, AbilityKind.SELF_GUARD, 0, 240, 0, 0, "minecraft:resistance", 140));
        ranged("wax_drip", "Molten Drip", MythType.FLAME, 42, 30, 7, "minecraft:slowness", 40);
        add(new Ability("wick_flare", "Flare Burst", MythType.FLAME, AbilityKind.AREA, 60, 140, 0, 3.5, null, 0));
        ranged("feather_dart", "Feather Dart", MythType.GALE, 40, 30, 8, null, 0);
        add(new Ability("gust_flap", "Gust Flap", MythType.GALE, AbilityKind.AREA, 45, 120, 0, 3.0, "minecraft:slowness", 40));
        ranged("snowball_toss", "Snowball", MythType.FROST, 38, 26, 9, "minecraft:slowness", 40);
        melee("noggin_bonk", "Ice Headbutt", MythType.FROST, 55, 34, 2.2, null, 0);
        melee("sting_tendril", "Tentacle Sting", MythType.TIDE, 40, 24, 3.0, "minecraft:poison", 40);
        ranged("moss_slosh", "Moss Splash", MythType.GROVE, 40, 30, 6, "minecraft:slowness", 60);
        add(new Ability("fern_mend", "Fern Mend", MythType.GROVE, AbilityKind.HEAL, 20, 300, 0, 0, null, 0));
        melee("slither_shock", "Electro Strike", MythType.SPARK, 48, 22, 2.5, null, 0);
        add(new Ability("spore_burst", "Spore Burst", MythType.VENOM, AbilityKind.AREA, 50, 150, 0, 4.0, "minecraft:poison", 80));
        melee("branch_swat", "Branch Swat", MythType.GROVE, 80, 40, 3.6, null, 0);
        add(new Ability("root_slam", "Root Slam", MythType.GROVE, AbilityKind.AREA, 70, 170, 0, 4.5, "minecraft:slowness", 80));
        // Legendary kit
        ranged("umbral_lance", "Umbral Lance", MythType.SHADE, 95, 90, 18, "minecraft:darkness", 100);
        add(new Ability("eclipse", "Eclipse", MythType.SHADE, AbilityKind.AREA, 90, 170, 0, 7.0, "minecraft:blindness", 100));
        add(new Ability("veil_mend", "Veil Mend", MythType.SHADE, AbilityKind.HEAL, 25, 420, 0, 0, null, 0));
        ranged("boulder_toss", "Boulder Toss", MythType.STONE, 90, 80, 14, null, 0);
        add(new Ability("landslide", "Landslide", MythType.STONE, AbilityKind.AREA, 100, 180, 0, 7.0, "minecraft:slowness", 100));
        add(new Ability("mountain_guard", "Mountain Guard", MythType.STONE, AbilityKind.SELF_GUARD, 0, 300, 0, 0, "minecraft:resistance", 160));
        ranged("chain_zap", "Chain Zap", MythType.SPARK, 75, 40, 16, "minecraft:slowness", 30);
        add(new Ability("crescendo", "Crescendo", MythType.SPARK, AbilityKind.AREA, 110, 200, 0, 8.0, null, 0));
        add(new Ability("static_veil", "Static Veil", MythType.SPARK, AbilityKind.SELF_GUARD, 0, 260, 0, 0, "minecraft:speed", 140));
        add(new Ability("overture_mend", "Overture Mend", MythType.SPARK, AbilityKind.HEAL, 25, 400, 0, 0, null, 0));
        ranged("tidal_surge", "Tidal Surge", MythType.TIDE, 90, 80, 16, "minecraft:slowness", 60);
        add(new Ability("maelstrom", "Maelstrom", MythType.TIDE, AbilityKind.AREA, 100, 190, 0, 8.0, "minecraft:nausea", 100));
        add(new Ability("shell_ward", "Shell Ward", MythType.TIDE, AbilityKind.SELF_GUARD, 0, 300, 0, 0, "minecraft:resistance", 160));
        add(new Ability("deep_mend", "Deep Mend", MythType.TIDE, AbilityKind.HEAL, 30, 400, 0, 0, null, 0));
        ranged("aurora_lance", "Aurora Lance", MythType.FROST, 90, 70, 17, "minecraft:slowness", 80);
        add(new Ability("whiteout", "Whiteout", MythType.FROST, AbilityKind.AREA, 95, 180, 0, 7.0, "minecraft:slowness", 120));
        add(new Ability("rime_veil", "Rime Veil", MythType.FROST, AbilityKind.SELF_GUARD, 0, 280, 0, 0, "minecraft:resistance", 140));
        add(new Ability("frost_mend", "Frost Mend", MythType.FROST, AbilityKind.HEAL, 25, 400, 0, 0, null, 0));
        ranged("slag_lob", "Slag Lob", MythType.FLAME, 95, 85, 14, "minecraft:slowness", 40);
        add(new Ability("eruption", "Eruption", MythType.FLAME, AbilityKind.AREA, 110, 200, 0, 7.5, null, 0));
        add(new Ability("kiln_heart", "Kiln Heart", MythType.FLAME, AbilityKind.SELF_GUARD, 0, 300, 0, 0, "minecraft:resistance", 160));
        add(new Ability("ember_mend", "Ember Mend", MythType.FLAME, AbilityKind.HEAL, 25, 400, 0, 0, null, 0));

        // Legendary batch 2 kits
        ranged("thorn_lance", "Thorn Lance", MythType.GROVE, 90, 75, 16, "minecraft:slowness", 60);
        add(new Ability("bloom_nova", "Bloom Nova", MythType.GROVE, AbilityKind.AREA, 100, 190, 0, 7.5, "minecraft:slowness", 100));
        melee("strangle_coil", "Strangle Coil", MythType.GROVE, 85, 36, 4.0, "minecraft:slowness", 80);
        add(new Ability("pollen_tempest", "Pollen Tempest", MythType.GROVE, AbilityKind.AREA, 80, 150, 0, 6.0, "minecraft:nausea", 80));
        add(new Ability("heartwood_guard", "Heartwood Guard", MythType.GROVE, AbilityKind.SELF_GUARD, 0, 300, 0, 0, "minecraft:resistance", 160));
        add(new Ability("canopy_mend", "Canopy Mend", MythType.GROVE, AbilityKind.HEAL, 28, 400, 0, 0, null, 0));
        melee("minute_hand", "Minute Hand", MythType.GEAR, 95, 40, 4.2, null, 0);
        add(new Ability("chime_blast", "Midnight Chime", MythType.GEAR, AbilityKind.AREA, 105, 190, 0, 8.0, "minecraft:slowness", 100));
        ranged("pendulum_beam", "Pendulum Beam", MythType.GEAR, 95, 85, 18, "minecraft:slowness", 60);
        add(new Ability("time_stutter", "Time Stutter", MythType.GEAR, AbilityKind.AREA, 70, 140, 0, 5.0, "minecraft:weakness", 100));
        add(new Ability("stopped_clock", "Stopped Clock", MythType.GEAR, AbilityKind.SELF_GUARD, 0, 300, 0, 0, "minecraft:resistance", 160));
        add(new Ability("rewind_mend", "Rewind", MythType.GEAR, AbilityKind.HEAL, 25, 400, 0, 0, null, 0));
        melee("stinger_strike", "Stinger Strike", MythType.VENOM, 100, 38, 3.8, "minecraft:poison", 120);
        ranged("venom_lance", "Venom Lance", MythType.VENOM, 95, 80, 17, "minecraft:poison", 100);
        add(new Ability("miasma_bloom", "Miasma Bloom", MythType.VENOM, AbilityKind.AREA, 100, 190, 0, 8.0, "minecraft:poison", 140));
        melee("claw_crush", "Claw Crush", MythType.VENOM, 80, 30, 3.0, null, 0);
        add(new Ability("chitin_ward", "Chitin Ward", MythType.VENOM, AbilityKind.SELF_GUARD, 0, 300, 0, 0, "minecraft:resistance", 160));
        add(new Ability("antivenin_mend", "Antivenin", MythType.VENOM, AbilityKind.HEAL, 25, 400, 0, 0, null, 0));

        // ---- Stage 5 form abilities ----
        // ---- Auralith line: Mega and MAX form abilities ----
        ranged("sunrise_volley", "Sunrise Volley", MythType.RADIANT, 95, 55, 13, "minecraft:glowing", 80);
        add(new Ability("halo_flare", "Halo Flare", MythType.RADIANT, AbilityKind.AREA, 90, 150, 0, 6.0, "minecraft:blindness", 60));
        ranged("solar_judgement", "Solar Judgement", MythType.RADIANT, 115, 90, 16, "minecraft:glowing", 100);
        add(new Ability("zenith_collapse", "Zenith Collapse", MythType.RADIANT, AbilityKind.AREA, 115, 200, 0, 9.0, "minecraft:blindness", 100));
        ranged("cinder_comet", "Cinder Comet", MythType.FLAME, 95, 55, 13, "minecraft:slowness", 50);
        add(new Ability("scorch_ring", "Scorch Ring", MythType.FLAME, AbilityKind.AREA, 90, 150, 0, 6.0, "minecraft:weakness", 80));
        ranged("crimson_lance", "Crimson Lance", MythType.FLAME, 115, 90, 17, "minecraft:slowness", 80);
        add(new Ability("sunfall", "Sunfall", MythType.FLAME, AbilityKind.AREA, 115, 200, 0, 9.0, "minecraft:weakness", 120));
        ranged("moonbeam_lance", "Moonbeam Lance", MythType.FROST, 95, 55, 13, "minecraft:slowness", 60);
        add(new Ability("frost_halo", "Frost Halo", MythType.FROST, AbilityKind.AREA, 90, 150, 0, 6.0, "minecraft:slowness", 100));
        ranged("glacial_moonfall", "Glacial Moonfall", MythType.FROST, 115, 90, 16, "minecraft:slowness", 100);
        add(new Ability("eclipse_tide", "Eclipse Tide", MythType.FROST, AbilityKind.AREA, 115, 200, 0, 9.0, "minecraft:weakness", 120));
        // ---- Titan-scale Epics: Ruinmaw, Cragtyrant, Hollowstar ----
        ranged("calamity_beam", "Calamity Beam", MythType.FLAME, 135, 80, 24, "minecraft:slowness", 80);
        add(new Ability("seam_burst", "Seam Burst", MythType.FLAME, AbilityKind.AREA, 125, 170, 0, 11.0, "minecraft:weakness", 100));
        add(new Ability("tectonic_stomp", "Tectonic Stomp", MythType.STONE, AbilityKind.AREA, 125, 170, 0, 11.0, "minecraft:slowness", 100));
        ranged("boulder_barrage", "Boulder Barrage", MythType.STONE, 130, 80, 22, "minecraft:slowness", 60);
        ranged("starfall_requiem", "Starfall Requiem", MythType.SHADE, 135, 80, 26, "minecraft:blindness", 80);
        add(new Ability("hollow_nova", "Hollow Nova", MythType.SHADE, AbilityKind.AREA, 125, 170, 0, 11.0, "minecraft:blindness", 100));
        // ---- Mythics: Drakon, Nerox, Vorthrax, Amaterasu ----
        ranged("dragonfire", "Dragonfire", MythType.FLAME, 150, 80, 24, "minecraft:slowness", 80);
        melee("scorpion_sting", "Scorpion Sting", MythType.VENOM, 190, 40, 6.5, "minecraft:poison", 260);
        melee("rend_armor", "Rend Armour", MythType.FLAME, 140, 50, 4.5, "minecraft:weakness", 120);
        add(new Ability("sky_dive", "Sky Dive", MythType.FLAME, AbilityKind.AREA, 145, 180, 0, 12.0, "minecraft:slowness", 100));
        add(new Ability("pack_howl", "Pack Howl", MythType.FLAME, AbilityKind.SELF_GUARD, 0, 260, 0, 0, "minecraft:resistance", 200));
        add(new Ability("ember_ward", "Ember Ward", MythType.FLAME, AbilityKind.HEAL, 40, 380, 0, 0, null, 0));
        melee("tentacle_crush", "Tentacle Crush", MythType.TIDE, 140, 45, 5.0, "minecraft:slowness", 100);
        melee("rhino_charge", "Rhino Charge", MythType.STONE, 150, 55, 6.0, "minecraft:weakness", 100);
        add(new Ability("sonar_pulse", "Sonar Pulse", MythType.TIDE, AbilityKind.AREA, 135, 170, 0, 12.0, "minecraft:blindness", 100));
        ranged("riptide_rush", "Riptide Rush", MythType.TIDE, 145, 75, 24, "minecraft:slowness", 80);
        add(new Ability("thick_hide", "Thick Hide", MythType.STONE, AbilityKind.SELF_GUARD, 0, 260, 0, 0, "minecraft:resistance", 200));
        add(new Ability("tide_ward", "Tide Ward", MythType.TIDE, AbilityKind.HEAL, 40, 380, 0, 0, null, 0));
        ranged("void_breath", "Void Breath", MythType.SHADE, 155, 85, 28, "minecraft:blindness", 100);
        melee("tail_scythe", "Tail Scythe", MythType.SHADE, 140, 50, 7.0, "minecraft:slowness", 80);
        add(new Ability("crystal_storm", "Crystal Storm", MythType.SHADE, AbilityKind.AREA, 150, 190, 0, 13.0, "minecraft:weakness", 120));
        melee("colossal_crush", "Colossal Crush", MythType.STONE, 160, 60, 6.0, "minecraft:slowness", 100);
        add(new Ability("adapt_armor", "Adaptive Armour", MythType.SHADE, AbilityKind.SELF_GUARD, 0, 260, 0, 0, "minecraft:resistance", 220));
        add(new Ability("regenerate", "Regenerate", MythType.SHADE, AbilityKind.HEAL, 45, 380, 0, 0, null, 0));
        add(new Ability("dawn_roar", "Dawn Roar", MythType.RADIANT, AbilityKind.AREA, 145, 180, 0, 12.0, "minecraft:blindness", 100));
        melee("nine_tail_sweep", "Nine-Tail Sweep", MythType.RADIANT, 135, 45, 7.0, "minecraft:glowing", 100);
        add(new Ability("mirage_veil", "Mirage Veil", MythType.SHADE, AbilityKind.SELF_GUARD, 0, 260, 0, 0, "minecraft:resistance", 200));
        ranged("celestial_dive", "Celestial Dive", MythType.RADIANT, 150, 80, 26, "minecraft:glowing", 100);
        add(new Ability("sunlit_mend", "Sunlit Mend", MythType.RADIANT, AbilityKind.HEAL, 40, 380, 0, 0, null, 0));
        add(new Ability("eclipse_flare", "Eclipse Flare", MythType.SHADE, AbilityKind.AREA, 150, 190, 0, 12.0, "minecraft:blindness", 120));
        melee("twin_bite", "Twin Bite", MythType.VENOM, 145, 45, 5.5, "minecraft:poison", 140);
        ranged("gamma_breath", "Gamma Breath", MythType.VENOM, 155, 85, 26, "minecraft:poison", 120);
        melee("tail_lash", "Tail Lash", MythType.VENOM, 135, 45, 6.5, "minecraft:slowness", 100);
        add(new Ability("meltdown_nova", "Meltdown Nova", MythType.VENOM, AbilityKind.AREA, 150, 190, 0, 12.0, "minecraft:poison", 140));
        add(new Ability("mutant_hide", "Mutant Hide", MythType.VENOM, AbilityKind.SELF_GUARD, 0, 260, 0, 0, "minecraft:resistance", 200));
        add(new Ability("isotope_mend", "Isotope Mend", MythType.VENOM, AbilityKind.HEAL, 40, 380, 0, 0, null, 0));
        melee("void_rend", "Void Rend", MythType.SHADE, 145, 45, 6.0, "minecraft:slowness", 100);
        ranged("singularity_breath", "Singularity Breath", MythType.SHADE, 155, 90, 28, "minecraft:blindness", 100);
        melee("blade_lash", "Blade Lash", MythType.SHADE, 140, 50, 7.5, "minecraft:slowness", 80);
        add(new Ability("event_horizon", "Event Horizon", MythType.SHADE, AbilityKind.AREA, 150, 190, 0, 12.0, "minecraft:blindness", 120));
        add(new Ability("chitin_phase", "Chitin Phase", MythType.SHADE, AbilityKind.SELF_GUARD, 0, 260, 0, 0, "minecraft:resistance", 200));
        add(new Ability("stellar_mend", "Stellar Mend", MythType.SHADE, AbilityKind.HEAL, 40, 380, 0, 0, null, 0));
        // ---- Mythic form moves ----
        melee("gravity_maw", "Gravity Maw", MythType.SHADE, 115, 55, 6.0, "minecraft:slowness", 120);
        add(new Ability("rift_collapse", "Rift Collapse", MythType.SHADE, AbilityKind.AREA, 118, 190, 0, 9.0, "minecraft:blindness", 120));
        ranged("supernova_lance", "Supernova Lance", MythType.SHADE, 145, 100, 26, "minecraft:blindness", 120);
        add(new Ability("heat_death", "Heat Death", MythType.SHADE, AbilityKind.AREA, 142, 225, 0, 11.0, "minecraft:weakness", 160));
        melee("fallout_crush", "Fallout Crush", MythType.VENOM, 115, 55, 6.0, "minecraft:poison", 120);
        add(new Ability("chain_reaction", "Chain Reaction", MythType.VENOM, AbilityKind.AREA, 118, 190, 0, 9.0, "minecraft:poison", 140));
        ranged("critical_mass", "Critical Mass", MythType.VENOM, 142, 95, 22, "minecraft:poison", 140);
        add(new Ability("extinction_event", "Extinction Event", MythType.VENOM, AbilityKind.AREA, 142, 225, 0, 11.0, "minecraft:poison", 180));
        ranged("emberstorm_dive", "Emberstorm Dive", MythType.FLAME, 115, 70, 18, "minecraft:slowness", 80);
        add(new Ability("venom_nova", "Venom Nova", MythType.VENOM, AbilityKind.AREA, 115, 190, 0, 9.0, "minecraft:poison", 120));
        ranged("wyrmfire_apocalypse", "Wyrmfire Apocalypse", MythType.FLAME, 140, 95, 20, "minecraft:slowness", 100);
        add(new Ability("stinger_cataclysm", "Stinger Cataclysm", MythType.VENOM, AbilityKind.AREA, 140, 220, 0, 11.0, "minecraft:poison", 160));
        melee("maelstrom_grip", "Maelstrom Grip", MythType.TIDE, 115, 55, 6.0, "minecraft:slowness", 100);
        add(new Ability("echo_quake", "Echo Quake", MythType.TIDE, AbilityKind.AREA, 115, 190, 0, 9.0, "minecraft:blindness", 100));
        ranged("leviathan_tide", "Leviathan Tide", MythType.TIDE, 140, 95, 20, "minecraft:slowness", 100);
        add(new Ability("kraken_collapse", "Kraken Collapse", MythType.TIDE, AbilityKind.AREA, 140, 220, 0, 11.0, "minecraft:slowness", 140));
        ranged("plasma_roar", "Plasma Roar", MythType.SHADE, 118, 75, 20, "minecraft:blindness", 100);
        add(new Ability("crystal_surge", "Crystal Surge", MythType.SHADE, AbilityKind.AREA, 118, 190, 0, 9.0, "minecraft:weakness", 120));
        ranged("annihilation_beam", "Annihilation Beam", MythType.SHADE, 145, 100, 24, "minecraft:blindness", 120);
        add(new Ability("world_breaker", "World Breaker", MythType.STONE, AbilityKind.AREA, 145, 230, 0, 12.0, "minecraft:slowness", 140));
        melee("solar_tail_whirl", "Solar Tail Whirl", MythType.RADIANT, 112, 55, 7.0, "minecraft:glowing", 100);
        add(new Ability("golden_dawn", "Golden Dawn", MythType.RADIANT, AbilityKind.AREA, 115, 190, 0, 9.0, "minecraft:blindness", 100));
        ranged("sun_goddess_blaze", "Sun Goddess Blaze", MythType.RADIANT, 142, 95, 22, "minecraft:glowing", 120);
        add(new Ability("eclipse_sovereign", "Eclipse Sovereign", MythType.SHADE, AbilityKind.AREA, 142, 225, 0, 11.0, "minecraft:blindness", 140));
        ranged("steam_cannon", "Steam Cannon", MythType.GEAR, 85, 60, 12, "minecraft:slowness", 60);
        add(new Ability("boiler_burst", "Boiler Burst", MythType.GEAR, AbilityKind.AREA, 80, 150, 0, 4.5, "minecraft:weakness", 80));
        ranged("basilisk_stare", "Basilisk Stare", MythType.VENOM, 80, 70, 10, "minecraft:weakness", 100);
        add(new Ability("spine_volley", "Spine Volley", MythType.VENOM, AbilityKind.AREA, 75, 140, 0, 4.0, "minecraft:poison", 100));
        ranged("boulder_barrage", "Boulder Barrage", MythType.STONE, 80, 60, 11, null, 0);
        add(new Ability("bastion", "Bastion", MythType.STONE, AbilityKind.SELF_GUARD, 0, 240, 0, 0, "minecraft:resistance", 160));
        ranged("candelabra_volley", "Fire Volley", MythType.FLAME, 80, 55, 10, "minecraft:slowness", 40);
        add(new Ability("inferno_wick", "Inferno", MythType.FLAME, AbilityKind.AREA, 85, 150, 0, 5.0, null, 0));
        add(new Ability("spore_storm", "Spore Storm", MythType.VENOM, AbilityKind.AREA, 85, 150, 0, 6.0, "minecraft:poison", 120));
        melee("cap_slam", "Mushroom Slam", MythType.VENOM, 80, 40, 3.5, null, 0);
        add(new Ability("tempest_flap", "Tempest Wing", MythType.GALE, AbilityKind.AREA, 85, 140, 0, 6.0, "minecraft:slowness", 80));
        ranged("feather_barrage", "Feather Storm", MythType.GALE, 80, 50, 12, null, 0);
        add(new Ability("canopy_crash", "Canopy Crash", MythType.GROVE, AbilityKind.AREA, 95, 170, 0, 7.0, "minecraft:slowness", 100));
        ranged("gush_barrel", "Sap Cannon", MythType.GROVE, 90, 70, 12, "minecraft:slowness", 60);
        add(new Ability("tidal_crash", "Crashing Tide", MythType.TIDE, AbilityKind.AREA, 95, 170, 0, 7.0, null, 0));
        ranged("snorkel_geyser", "Water Geyser", MythType.TIDE, 90, 70, 13, null, 0);
        add(new Ability("slumber_slam", "Dreambreaker", MythType.NORMAL, AbilityKind.AREA, 90, 170, 0, 7.0, "minecraft:slowness", 100));
        melee("nightcap_whip", "Night Whip", MythType.NORMAL, 85, 40, 4.0, null, 0);
        add(new Ability("avalanche", "Avalanche", MythType.FROST, AbilityKind.AREA, 95, 180, 0, 7.0, "minecraft:slowness", 120));
        ranged("glacier_hurl", "Glacier Hurl", MythType.FROST, 90, 70, 13, "minecraft:slowness", 60);
        add(new Ability("elder_slam", "Elder Slam", MythType.GROVE, AbilityKind.AREA, 100, 190, 0, 8.0, "minecraft:slowness", 100));
        ranged("sap_barrage", "Sap Barrage", MythType.GROVE, 90, 70, 13, "minecraft:slowness", 80);

        // Space dragons
        ranged("cosmic_bolt", "Cosmic Bolt", MythType.RADIANT, 80, 45, 15, "minecraft:glowing", 60);
        add(new Ability("starburst", "Starburst", MythType.RADIANT, AbilityKind.AREA, 75, 150, 0, 5.0, "minecraft:blindness", 40));
        melee("comet_rush", "Comet Rush", MythType.RADIANT, 70, 45, 3.5, null, 0);
        add(new Ability("star_ward", "Star Ward", MythType.RADIANT, AbilityKind.SELF_GUARD, 0, 260, 0, 0, "minecraft:resistance", 120));
        add(new Ability("astral_mend", "Astral Mend", MythType.RADIANT, AbilityKind.HEAL, 22, 380, 0, 0, null, 0));

        ranged("plasma_orb", "Plasma Orb", MythType.VENOM, 78, 45, 14, "minecraft:poison", 80);
        add(new Ability("xeno_pulse", "Xeno Pulse", MythType.VENOM, AbilityKind.AREA, 70, 150, 0, 5.0, "minecraft:slowness", 80));
        melee("phase_lunge", "Phase Lunge", MythType.VENOM, 72, 40, 4.5, null, 0);
        melee("tendril_lash", "Tendril Lash", MythType.VENOM, 60, 30, 3.8, "minecraft:weakness", 60);
        add(new Ability("bio_shell", "Bio Shell", MythType.VENOM, AbilityKind.SELF_GUARD, 0, 260, 0, 0, "minecraft:resistance", 120));
        add(new Ability("spore_mend", "Spore Mend", MythType.VENOM, AbilityKind.HEAL, 22, 380, 0, 0, null, 0));

        // <generated:ability-calls>
        gen0();
        gen1();
        gen2();
    // </generated:ability-calls>
        MoveBook.registerAll();   // 1750+ extra moves (tools/moves_expand.py)
    }
    // <generated:ability-methods>
    private static void gen0() {
        add(new Ability("scuffle", "Scuffle", MythType.NORMAL, AbilityKind.MELEE, 38, 20, 2.3, 0.0, null, 0));
        add(new Ability("belly_flop", "Belly Flop", MythType.NORMAL, AbilityKind.MELEE, 52, 34, 2.4, 0.0, "minecraft:slowness", 30));
        add(new Ability("noodle_slap", "Whip Slap", MythType.NORMAL, AbilityKind.MELEE, 42, 24, 3.2, 0.0, null, 0));
        add(new Ability("steamroll", "Steamroller", MythType.NORMAL, AbilityKind.MELEE, 58, 36, 3.0, 0.0, null, 0));
        add(new Ability("spit_wad", "Quick Shot", MythType.NORMAL, AbilityKind.RANGED, 36, 26, 8, 0.0, null, 0));
        add(new Ability("confetti_pop", "Burst Shot", MythType.NORMAL, AbilityKind.RANGED, 34, 30, 7, 0.0, "minecraft:glowing", 80));
        add(new Ability("stink_eye", "Piercing Glare", MythType.NORMAL, AbilityKind.RANGED, 44, 40, 9, 0.0, "minecraft:weakness", 80));
        add(new Ability("pebble_flick", "Pebble Shot", MythType.NORMAL, AbilityKind.RANGED, 40, 28, 8, 0.0, null, 0));
        add(new Ability("ruckus", "Uproar", MythType.NORMAL, AbilityKind.AREA, 50, 120, 0, 3.5, null, 0));
        add(new Ability("tantrum", "Rampage", MythType.NORMAL, AbilityKind.AREA, 55, 150, 0, 3.0, "minecraft:slowness", 40));
        add(new Ability("mega_sneeze", "Sonic Blast", MythType.NORMAL, AbilityKind.AREA, 46, 130, 0, 4.0, "minecraft:nausea", 60));
        add(new Ability("brace_up", "Brace", MythType.NORMAL, AbilityKind.SELF_GUARD, 0, 240, 0, 0.0, "minecraft:resistance", 100));
        add(new Ability("snack_break", "Recover", MythType.NORMAL, AbilityKind.HEAL, 22, 300, 0, 0.0, null, 0));
        add(new Ability("singe", "Singe", MythType.FLAME, AbilityKind.MELEE, 45, 22, 2.3, 0.0, null, 0));
        add(new Ability("hot_potato", "Heat Tackle", MythType.FLAME, AbilityKind.MELEE, 52, 34, 2.4, 0.0, null, 0));
        add(new Ability("smoulder_nuzzle", "Smolder Strike", MythType.FLAME, AbilityKind.MELEE, 44, 26, 2.6, 0.0, "minecraft:weakness", 40));
        add(new Ability("kindle_rush", "Kindle Rush", MythType.FLAME, AbilityKind.MELEE, 56, 36, 3.0, 0.0, null, 0));
        add(new Ability("ember_spit", "Ember", MythType.FLAME, AbilityKind.RANGED, 40, 26, 8, 0.0, null, 0));
        add(new Ability("fireball_burp", "Fireball", MythType.FLAME, AbilityKind.RANGED, 52, 38, 9, 0.0, null, 0));
        add(new Ability("flare_gun", "Flare Shot", MythType.FLAME, AbilityKind.RANGED, 46, 34, 11, 0.0, "minecraft:glowing", 80));
        add(new Ability("ash_fling", "Ash Cloud", MythType.FLAME, AbilityKind.RANGED, 34, 28, 7, 0.0, "minecraft:blindness", 40));
        add(new Ability("backdraft", "Backdraft", MythType.FLAME, AbilityKind.AREA, 62, 150, 0, 4.0, null, 0));
        add(new Ability("bonfire_stomp", "Blaze Stomp", MythType.FLAME, AbilityKind.AREA, 66, 170, 0, 4.0, "minecraft:slowness", 40));
        add(new Ability("heat_shimmer", "Heat Wave", MythType.FLAME, AbilityKind.AREA, 50, 130, 0, 4.5, "minecraft:nausea", 60));
        add(new Ability("stoke", "Fire Up", MythType.FLAME, AbilityKind.SELF_GUARD, 0, 250, 0, 0.0, "minecraft:resistance", 100));
        add(new Ability("hearth_hug", "Warming Embers", MythType.FLAME, AbilityKind.HEAL, 24, 300, 0, 0.0, null, 0));
        add(new Ability("dribble_dunk", "Aqua Tackle", MythType.TIDE, AbilityKind.MELEE, 44, 24, 2.4, 0.0, null, 0));
        add(new Ability("fin_flick", "Fin Slash", MythType.TIDE, AbilityKind.MELEE, 42, 22, 2.8, 0.0, null, 0));
        add(new Ability("bubble_barge", "Bubble Rush", MythType.TIDE, AbilityKind.MELEE, 54, 34, 3.0, 0.0, null, 0));
        add(new Ability("wet_noodle", "Tail Splash", MythType.TIDE, AbilityKind.MELEE, 38, 20, 3.4, 0.0, "minecraft:slowness", 40));
        add(new Ability("squirt", "Water Gun", MythType.TIDE, AbilityKind.RANGED, 38, 24, 8, 0.0, null, 0));
        add(new Ability("brine_bolt", "Brine Bolt", MythType.TIDE, AbilityKind.RANGED, 50, 36, 10, 0.0, "minecraft:blindness", 30));
        add(new Ability("pearl_pop", "Pearl Shot", MythType.TIDE, AbilityKind.RANGED, 42, 28, 8, 0.0, null, 0));
        add(new Ability("ink_blot", "Ink Spray", MythType.TIDE, AbilityKind.RANGED, 36, 34, 8, 0.0, "minecraft:darkness", 60));
        add(new Ability("belly_wave", "Tidal Wave", MythType.TIDE, AbilityKind.AREA, 58, 150, 0, 4.5, "minecraft:slowness", 60));
        add(new Ability("whirlpool_waltz", "Whirlpool", MythType.TIDE, AbilityKind.AREA, 56, 160, 0, 4.0, "minecraft:nausea", 80));
        add(new Ability("drizzle_burst", "Rain Burst", MythType.TIDE, AbilityKind.AREA, 48, 120, 0, 4.0, null, 0));
        add(new Ability("kelp_cloak", "Kelp Shield", MythType.TIDE, AbilityKind.SELF_GUARD, 0, 240, 0, 0.0, "minecraft:resistance", 100));
        add(new Ability("tide_nap", "Tidal Rest", MythType.TIDE, AbilityKind.HEAL, 24, 300, 0, 0.0, null, 0));
        add(new Ability("leaf_whap", "Leaf Slap", MythType.GROVE, AbilityKind.MELEE, 42, 22, 2.8, 0.0, null, 0));
        add(new Ability("bramble_hug", "Bramble Grip", MythType.GROVE, AbilityKind.MELEE, 50, 32, 2.4, 0.0, "minecraft:slowness", 50));
        add(new Ability("sprout_ram", "Sprout Charge", MythType.GROVE, AbilityKind.MELEE, 54, 34, 3.0, 0.0, null, 0));
        add(new Ability("creeper_trip", "Creeping Vines", MythType.GROVE, AbilityKind.MELEE, 40, 24, 3.4, 0.0, "minecraft:slowness", 60));
        add(new Ability("seed_spit", "Seed Shot", MythType.GROVE, AbilityKind.RANGED, 36, 24, 8, 0.0, null, 0));
        add(new Ability("pollen_puff", "Pollen Puff", MythType.GROVE, AbilityKind.RANGED, 32, 30, 7, 0.0, "minecraft:blindness", 50));
        add(new Ability("thorn_toss", "Thorn Throw", MythType.GROVE, AbilityKind.RANGED, 48, 34, 9, 0.0, "minecraft:poison", 40));
        add(new Ability("sunbeam_sip", "Sunbeam", MythType.GROVE, AbilityKind.RANGED, 52, 42, 10, 0.0, null, 0));
        add(new Ability("spore_sprinkle", "Spore Cloud", MythType.GROVE, AbilityKind.AREA, 44, 130, 0, 4.0, "minecraft:weakness", 80));
        add(new Ability("tangle_stomp", "Tangle Stomp", MythType.GROVE, AbilityKind.AREA, 58, 160, 0, 4.0, "minecraft:slowness", 100));
        add(new Ability("petal_storm", "Petal Storm", MythType.GROVE, AbilityKind.AREA, 54, 150, 0, 4.5, null, 0));
        add(new Ability("bark_up", "Bark Armor", MythType.GROVE, AbilityKind.SELF_GUARD, 0, 240, 0, 0.0, "minecraft:resistance", 100));
        add(new Ability("photosynth_nap", "Photosynthesis", MythType.GROVE, AbilityKind.HEAL, 24, 300, 0, 0.0, null, 0));
        add(new Ability("static_nip", "Static Bite", MythType.SPARK, AbilityKind.MELEE, 42, 20, 2.3, 0.0, null, 0));
        add(new Ability("jolt_jab", "Jolt Jab", MythType.SPARK, AbilityKind.MELEE, 50, 26, 2.5, 0.0, "minecraft:slowness", 30));
        add(new Ability("zip_dash", "Volt Dash", MythType.SPARK, AbilityKind.MELEE, 48, 28, 3.2, 0.0, null, 0));
        add(new Ability("tangle_zap", "Chain Spark", MythType.SPARK, AbilityKind.MELEE, 40, 22, 3.0, 0.0, "minecraft:slowness", 40));
        add(new Ability("fizzle_bolt", "Spark Bolt", MythType.SPARK, AbilityKind.RANGED, 44, 24, 9, 0.0, null, 0));
        add(new Ability("ball_lightning", "Ball Lightning", MythType.SPARK, AbilityKind.RANGED, 56, 38, 10, 0.0, "minecraft:slowness", 40));
        add(new Ability("arc_flick", "Arc Flash", MythType.SPARK, AbilityKind.RANGED, 38, 22, 8, 0.0, null, 0));
        add(new Ability("thunder_hiccup", "Thunder Pulse", MythType.SPARK, AbilityKind.RANGED, 50, 36, 11, 0.0, "minecraft:nausea", 40));
    }
    private static void gen1() {
        add(new Ability("pop_rocks", "Crackle Burst", MythType.SPARK, AbilityKind.AREA, 52, 130, 0, 4.0, null, 0));
        add(new Ability("shock_waltz", "Shock Wave", MythType.SPARK, AbilityKind.AREA, 54, 150, 0, 4.0, "minecraft:slowness", 50));
        add(new Ability("storm_sneeze", "Storm Blast", MythType.SPARK, AbilityKind.AREA, 60, 160, 0, 4.5, null, 0));
        add(new Ability("static_cling", "Static Field", MythType.SPARK, AbilityKind.SELF_GUARD, 0, 240, 0, 0.0, "minecraft:speed", 120));
        add(new Ability("capacitor_nap", "Recharge", MythType.SPARK, AbilityKind.HEAL, 22, 300, 0, 0.0, null, 0));
        add(new Ability("chill_nudge", "Chill Touch", MythType.FROST, AbilityKind.MELEE, 40, 22, 2.3, 0.0, "minecraft:slowness", 40));
        add(new Ability("icicle_poke", "Icicle Stab", MythType.FROST, AbilityKind.MELEE, 50, 28, 2.6, 0.0, null, 0));
        add(new Ability("slush_slap", "Slush Strike", MythType.FROST, AbilityKind.MELEE, 44, 24, 3.0, 0.0, "minecraft:slowness", 50));
        add(new Ability("glide_tackle", "Ice Slide", MythType.FROST, AbilityKind.MELEE, 54, 34, 3.2, 0.0, null, 0));
        add(new Ability("sleet_spit", "Sleet Shot", MythType.FROST, AbilityKind.RANGED, 38, 26, 8, 0.0, "minecraft:slowness", 40));
        add(new Ability("hail_hurl", "Hailstone", MythType.FROST, AbilityKind.RANGED, 50, 34, 10, 0.0, null, 0));
        add(new Ability("frost_breath", "Frost Breath", MythType.FROST, AbilityKind.RANGED, 46, 38, 9, 0.0, "minecraft:slowness", 80));
        add(new Ability("flurry_pop", "Flurry", MythType.FROST, AbilityKind.RANGED, 34, 28, 7, 0.0, "minecraft:blindness", 40));
        add(new Ability("cold_snap", "Cold Snap", MythType.FROST, AbilityKind.AREA, 54, 140, 0, 4.0, "minecraft:slowness", 100));
        add(new Ability("snowdrift_slam", "Snowdrift Slam", MythType.FROST, AbilityKind.AREA, 62, 160, 0, 4.0, "minecraft:slowness", 60));
        add(new Ability("shiver_wave", "Cold Wave", MythType.FROST, AbilityKind.AREA, 48, 130, 0, 4.5, "minecraft:weakness", 80));
        add(new Ability("frost_coat", "Frost Armor", MythType.FROST, AbilityKind.SELF_GUARD, 0, 240, 0, 0.0, "minecraft:resistance", 100));
        add(new Ability("hibernate_hum", "Hibernate", MythType.FROST, AbilityKind.HEAL, 24, 300, 0, 0.0, null, 0));
        add(new Ability("flutter_bump", "Wing Slap", MythType.GALE, AbilityKind.MELEE, 38, 20, 2.3, 0.0, null, 0));
        add(new Ability("talon_tap", "Talon Strike", MythType.GALE, AbilityKind.MELEE, 46, 24, 2.6, 0.0, null, 0));
        add(new Ability("whirl_swipe", "Gust Swipe", MythType.GALE, AbilityKind.MELEE, 44, 26, 3.0, 0.0, null, 0));
        add(new Ability("dive_peck", "Dive Strike", MythType.GALE, AbilityKind.MELEE, 56, 34, 3.2, 0.0, null, 0));
        add(new Ability("wind_whistle", "Whistling Wind", MythType.GALE, AbilityKind.RANGED, 38, 26, 9, 0.0, null, 0));
        add(new Ability("cotton_gust", "Soft Gust", MythType.GALE, AbilityKind.RANGED, 34, 28, 7, 0.0, "minecraft:slowness", 40));
        add(new Ability("twister_toss", "Twister", MythType.GALE, AbilityKind.RANGED, 50, 36, 10, 0.0, "minecraft:nausea", 40));
        add(new Ability("pinfeather_pop", "Feather Shot", MythType.GALE, AbilityKind.RANGED, 42, 26, 8, 0.0, null, 0));
        add(new Ability("updraft_slam", "Updraft Slam", MythType.GALE, AbilityKind.AREA, 52, 140, 0, 4.0, null, 0));
        add(new Ability("dust_devil", "Dust Devil", MythType.GALE, AbilityKind.AREA, 50, 150, 0, 4.0, "minecraft:blindness", 60));
        add(new Ability("breeze_burst", "Breeze Burst", MythType.GALE, AbilityKind.AREA, 46, 120, 0, 4.5, "minecraft:slowness", 40));
        add(new Ability("tuck_and_drift", "Wind Veil", MythType.GALE, AbilityKind.SELF_GUARD, 0, 230, 0, 0.0, "minecraft:speed", 120));
        add(new Ability("cloud_cuddle", "Cloud Rest", MythType.GALE, AbilityKind.HEAL, 22, 300, 0, 0.0, null, 0));
        add(new Ability("pebble_punch", "Rock Punch", MythType.STONE, AbilityKind.MELEE, 46, 24, 2.4, 0.0, null, 0));
        add(new Ability("rubble_rumble", "Rubble Crush", MythType.STONE, AbilityKind.MELEE, 56, 36, 2.6, 0.0, "minecraft:slowness", 40));
        add(new Ability("grit_grind", "Gravel Grind", MythType.STONE, AbilityKind.MELEE, 48, 28, 2.8, 0.0, "minecraft:mining_fatigue", 60));
        add(new Ability("rockslide_rush", "Rockslide", MythType.STONE, AbilityKind.MELEE, 60, 38, 3.2, 0.0, null, 0));
        add(new Ability("gravel_gob", "Gravel Shot", MythType.STONE, AbilityKind.RANGED, 40, 28, 8, 0.0, "minecraft:blindness", 30));
        add(new Ability("geode_lob", "Geode Throw", MythType.STONE, AbilityKind.RANGED, 54, 40, 10, 0.0, null, 0));
        add(new Ability("crumble_cannon", "Crumble Cannon", MythType.STONE, AbilityKind.RANGED, 50, 36, 10, 0.0, null, 0));
        add(new Ability("dust_cough", "Dust Blast", MythType.STONE, AbilityKind.RANGED, 34, 30, 7, 0.0, "minecraft:blindness", 50));
        add(new Ability("tremor_tap", "Tremor", MythType.STONE, AbilityKind.AREA, 58, 150, 0, 4.0, "minecraft:slowness", 60));
        add(new Ability("quarry_quake", "Quarry Quake", MythType.STONE, AbilityKind.AREA, 66, 170, 0, 4.5, "minecraft:mining_fatigue", 80));
        add(new Ability("grindstone_spin", "Grindstone Spin", MythType.STONE, AbilityKind.AREA, 54, 140, 0, 3.5, null, 0));
        add(new Ability("stoneface", "Stone Wall", MythType.STONE, AbilityKind.SELF_GUARD, 0, 240, 0, 0.0, "minecraft:resistance", 120));
        add(new Ability("moss_over", "Mossy Rest", MythType.STONE, AbilityKind.HEAL, 22, 300, 0, 0.0, null, 0));
        add(new Ability("nibble_nip", "Poison Nip", MythType.VENOM, AbilityKind.MELEE, 38, 20, 2.3, 0.0, "minecraft:poison", 40));
        add(new Ability("gooey_grab", "Sticky Grip", MythType.VENOM, AbilityKind.MELEE, 44, 26, 3.0, 0.0, "minecraft:slowness", 50));
        add(new Ability("tail_prick", "Tail Sting", MythType.VENOM, AbilityKind.MELEE, 50, 28, 3.0, 0.0, "minecraft:poison", 60));
        add(new Ability("pounce_and_pout", "Toxic Pounce", MythType.VENOM, AbilityKind.MELEE, 52, 34, 3.0, 0.0, "minecraft:weakness", 50));
        add(new Ability("drool_dart", "Acid Dart", MythType.VENOM, AbilityKind.RANGED, 36, 24, 8, 0.0, "minecraft:poison", 50));
        add(new Ability("mist_mutter", "Toxic Mist", MythType.VENOM, AbilityKind.RANGED, 30, 30, 7, 0.0, "minecraft:nausea", 60));
        add(new Ability("barb_barrage", "Barb Barrage", MythType.VENOM, AbilityKind.RANGED, 48, 34, 9, 0.0, "minecraft:poison", 40));
        add(new Ability("fever_gaze", "Fever Gaze", MythType.VENOM, AbilityKind.RANGED, 42, 38, 9, 0.0, "minecraft:weakness", 80));
        add(new Ability("gas_giggle", "Gas Cloud", MythType.VENOM, AbilityKind.AREA, 46, 140, 0, 4.5, "minecraft:poison", 80));
        add(new Ability("slime_stomp", "Sludge Stomp", MythType.VENOM, AbilityKind.AREA, 52, 150, 0, 4.0, "minecraft:slowness", 80));
        add(new Ability("pustule_pop", "Venom Burst", MythType.VENOM, AbilityKind.AREA, 58, 160, 0, 4.0, "minecraft:poison", 100));
        add(new Ability("rubbery_hide", "Rubber Hide", MythType.VENOM, AbilityKind.SELF_GUARD, 0, 240, 0, 0.0, "minecraft:resistance", 100));
        add(new Ability("sleep_it_off", "Rest", MythType.VENOM, AbilityKind.HEAL, 22, 300, 0, 0.0, null, 0));
        add(new Ability("creep_nibble", "Shadow Nip", MythType.SHADE, AbilityKind.MELEE, 42, 22, 2.4, 0.0, null, 0));
        add(new Ability("gloom_grab", "Gloom Grab", MythType.SHADE, AbilityKind.MELEE, 46, 26, 3.0, 0.0, "minecraft:darkness", 40));
        add(new Ability("pounce_in_dark", "Night Pounce", MythType.SHADE, AbilityKind.MELEE, 54, 34, 3.0, 0.0, null, 0));
    }
    private static void gen2() {
        add(new Ability("sulk_slam", "Dark Slam", MythType.SHADE, AbilityKind.MELEE, 50, 30, 2.4, 0.0, "minecraft:weakness", 40));
        add(new Ability("dusk_spit", "Dusk Shot", MythType.SHADE, AbilityKind.RANGED, 38, 26, 8, 0.0, "minecraft:blindness", 30));
        add(new Ability("whisper_beam", "Whisper Beam", MythType.SHADE, AbilityKind.RANGED, 48, 38, 10, 0.0, "minecraft:darkness", 60));
        add(new Ability("nightmare_nibble", "Nightmare Bite", MythType.SHADE, AbilityKind.RANGED, 42, 30, 8, 0.0, "minecraft:nausea", 40));
        add(new Ability("shadow_sneeze", "Shadow Pulse", MythType.SHADE, AbilityKind.RANGED, 34, 28, 7, 0.0, "minecraft:blindness", 50));
        add(new Ability("lights_out", "Blackout", MythType.SHADE, AbilityKind.AREA, 52, 150, 0, 4.5, "minecraft:darkness", 80));
        add(new Ability("boo_stomp", "Haunt Stomp", MythType.SHADE, AbilityKind.AREA, 50, 130, 0, 4.0, "minecraft:weakness", 60));
        add(new Ability("umbrage_spin", "Shadow Spin", MythType.SHADE, AbilityKind.AREA, 56, 160, 0, 4.0, "minecraft:blindness", 60));
        add(new Ability("wisp_away", "Phase Shift", MythType.SHADE, AbilityKind.SELF_GUARD, 0, 230, 0, 0.0, "minecraft:speed", 120));
        add(new Ability("dream_sip", "Dream Drain", MythType.SHADE, AbilityKind.HEAL, 22, 300, 0, 0.0, null, 0));
        add(new Ability("glint_nudge", "Glint Strike", MythType.RADIANT, AbilityKind.MELEE, 40, 20, 2.3, 0.0, null, 0));
        add(new Ability("halo_bonk", "Halo Strike", MythType.RADIANT, AbilityKind.MELEE, 50, 28, 2.5, 0.0, "minecraft:glowing", 80));
        add(new Ability("dazzle_dash", "Dazzle Dash", MythType.RADIANT, AbilityKind.MELEE, 54, 32, 3.2, 0.0, "minecraft:blindness", 30));
        add(new Ability("ribbon_lash", "Light Ribbon", MythType.RADIANT, AbilityKind.MELEE, 44, 24, 3.4, 0.0, null, 0));
        add(new Ability("twinkle_spit", "Twinkle Shot", MythType.RADIANT, AbilityKind.RANGED, 38, 24, 8, 0.0, "minecraft:glowing", 80));
        add(new Ability("prism_pew", "Prism Beam", MythType.RADIANT, AbilityKind.RANGED, 52, 36, 11, 0.0, null, 0));
        add(new Ability("lantern_lob", "Lantern Flash", MythType.RADIANT, AbilityKind.RANGED, 46, 30, 9, 0.0, null, 0));
        add(new Ability("sparkle_pop", "Sparkle Burst", MythType.RADIANT, AbilityKind.RANGED, 36, 26, 7, 0.0, "minecraft:blindness", 40));
        add(new Ability("sunburst", "Sunburst", MythType.RADIANT, AbilityKind.AREA, 56, 150, 0, 4.5, "minecraft:blindness", 60));
        add(new Ability("glitter_spin", "Glitter Spin", MythType.RADIANT, AbilityKind.AREA, 50, 130, 0, 4.0, "minecraft:glowing", 100));
        add(new Ability("gleam_gavotte", "Radiant Dance", MythType.RADIANT, AbilityKind.AREA, 54, 150, 0, 4.0, null, 0));
        add(new Ability("shine_shield", "Light Shield", MythType.RADIANT, AbilityKind.SELF_GUARD, 0, 240, 0, 0.0, "minecraft:resistance", 100));
        add(new Ability("glow_nap", "Glow Rest", MythType.RADIANT, AbilityKind.HEAL, 24, 300, 0, 0.0, null, 0));
        add(new Ability("sprocket_snap", "Sprocket Snap", MythType.GEAR, AbilityKind.MELEE, 46, 24, 2.4, 0.0, null, 0));
        add(new Ability("piston_punch", "Piston Punch", MythType.GEAR, AbilityKind.MELEE, 56, 34, 2.6, 0.0, null, 0));
        add(new Ability("chain_flail", "Chain Flail", MythType.GEAR, AbilityKind.MELEE, 48, 28, 3.4, 0.0, null, 0));
        add(new Ability("rev_and_ram", "Rev Ram", MythType.GEAR, AbilityKind.MELEE, 58, 36, 3.2, 0.0, null, 0));
        add(new Ability("bolt_bark", "Bolt Shot", MythType.GEAR, AbilityKind.RANGED, 42, 26, 9, 0.0, null, 0));
        add(new Ability("rivet_rattle", "Rivet Shot", MythType.GEAR, AbilityKind.RANGED, 50, 34, 10, 0.0, null, 0));
        add(new Ability("cog_catapult", "Cog Launch", MythType.GEAR, AbilityKind.RANGED, 54, 40, 10, 0.0, null, 0));
        add(new Ability("steam_squeak", "Steam Jet", MythType.GEAR, AbilityKind.RANGED, 34, 30, 7, 0.0, "minecraft:blindness", 30));
        add(new Ability("clatter_clap", "Gear Clash", MythType.GEAR, AbilityKind.AREA, 52, 140, 0, 4.0, "minecraft:weakness", 60));
        add(new Ability("gearbox_grind", "Gearbox Grind", MythType.GEAR, AbilityKind.AREA, 56, 150, 0, 3.5, "minecraft:slowness", 50));
        add(new Ability("pressure_release", "Pressure Burst", MythType.GEAR, AbilityKind.AREA, 60, 160, 0, 4.5, null, 0));
        add(new Ability("plating_up", "Plating", MythType.GEAR, AbilityKind.SELF_GUARD, 0, 240, 0, 0.0, "minecraft:resistance", 120));
        add(new Ability("oil_and_polish", "Self Repair", MythType.GEAR, AbilityKind.HEAL, 22, 300, 0, 0.0, null, 0));
        add(new Ability("halo_cleave", "Halo Cleave", MythType.RADIANT, AbilityKind.MELEE, 95, 60, 3.8, 0.0, "minecraft:glowing", 100));
        add(new Ability("zenith_rush", "Zenith Rush", MythType.RADIANT, AbilityKind.MELEE, 85, 55, 4.0, 0.0, null, 0));
        add(new Ability("shroud_rend", "Shroud Rend", MythType.SHADE, AbilityKind.MELEE, 90, 60, 3.6, 0.0, "minecraft:darkness", 80));
        add(new Ability("nightfall_dust", "Nightfall Dust", MythType.SHADE, AbilityKind.RANGED, 75, 70, 14, 0.0, "minecraft:blindness", 80));
        add(new Ability("summit_slam", "Summit Slam", MythType.STONE, AbilityKind.MELEE, 100, 70, 3.8, 0.0, null, 0));
        add(new Ability("scree_roll", "Scree Roll", MythType.STONE, AbilityKind.MELEE, 85, 55, 4.0, 0.0, "minecraft:slowness", 60));
        add(new Ability("tuning_strike", "Tuning Strike", MythType.SPARK, AbilityKind.MELEE, 90, 50, 3.6, 0.0, "minecraft:slowness", 40));
        add(new Ability("staccato_storm", "Staccato Storm", MythType.SPARK, AbilityKind.RANGED, 80, 60, 15, 0.0, null, 0));
        add(new Ability("shell_ram", "Shell Ram", MythType.TIDE, AbilityKind.MELEE, 95, 65, 3.8, 0.0, "minecraft:slowness", 60));
        add(new Ability("brine_geyser", "Brine Geyser", MythType.TIDE, AbilityKind.RANGED, 85, 70, 14, 0.0, null, 0));
        add(new Ability("stag_charge", "Antler Charge", MythType.FROST, AbilityKind.MELEE, 90, 55, 4.0, 0.0, "minecraft:slowness", 60));
        add(new Ability("snowfall_volley", "Snowfall Volley", MythType.FROST, AbilityKind.RANGED, 80, 65, 15, 0.0, "minecraft:slowness", 60));
        add(new Ability("tong_swing", "Searing Swing", MythType.FLAME, AbilityKind.MELEE, 95, 60, 3.8, 0.0, null, 0));
        add(new Ability("cinder_blast", "Cinder Blast", MythType.FLAME, AbilityKind.RANGED, 85, 70, 14, 0.0, null, 0));
        melee("good_boy_bonk", "Good Boy Bonk", MythType.NORMAL, 120, 24, 2.6, "minecraft:slowness", 40);
        ranged("fetch_stick", "Fetch!", MythType.NORMAL, 115, 90, 16, "minecraft:weakness", 40);
        add(new Ability("happy_zoomies", "Happy Zoomies", MythType.NORMAL, AbilityKind.SELF_GUARD, 0, 240, 0, 0, "minecraft:speed", 160));
        add(new Ability("loyal_howl", "Loyal Howl", MythType.NORMAL, AbilityKind.AREA, 110, 200, 0, 9.0, "minecraft:slowness", 80));
        add(new Ability("stand_guard", "Stand Guard", MythType.NORMAL, AbilityKind.SELF_GUARD, 0, 260, 0, 0, "minecraft:resistance", 200));
        add(new Ability("belly_rubs", "Belly Rubs", MythType.NORMAL, AbilityKind.HEAL, 40, 360, 0, 0, null, 0));
        melee("smite_paw", "Smite Paw", MythType.RADIANT, 125, 26, 2.8, "minecraft:glowing", 80);
        add(new Ability("knock_it_off", "Knock It Off The Table", MythType.NORMAL, AbilityKind.AREA, 100, 150, 0, 7.0, "minecraft:weakness", 100));
        ranged("decree_of_mittens", "Decree of Mittens", MythType.RADIANT, 135, 110, 18, "minecraft:blindness", 80);
        add(new Ability("ninefold_nova", "Ninefold Nova", MythType.RADIANT, AbilityKind.AREA, 130, 210, 0, 9.0, "minecraft:blindness", 80));
        add(new Ability("divine_zoomies", "Divine Zoomies", MythType.NORMAL, AbilityKind.SELF_GUARD, 0, 240, 0, 0, "minecraft:speed", 160));
        add(new Ability("worship_mend", "Worship Mend", MythType.RADIANT, AbilityKind.HEAL, 35, 380, 0, 0, null, 0));
        add(new Ability("gravity_well", "Gravity Well", MythType.SHADE, AbilityKind.AREA, 90, 150, 0, 8.0, "minecraft:slowness", 100));
        add(new Ability("singularity", "Singularity", MythType.SHADE, AbilityKind.RANGED, 105, 90, 16, 0.0, "minecraft:darkness", 80));
        add(new Ability("spaghettify", "Spaghettify", MythType.SHADE, AbilityKind.MELEE, 100, 65, 4.0, 0.0, "minecraft:weakness", 100));
        add(new Ability("event_horizon", "Event Horizon", MythType.SHADE, AbilityKind.AREA, 95, 190, 0, 9.0, "minecraft:blindness", 100));
    }
    // </generated:ability-methods>

}
