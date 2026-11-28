"""Ability library for the 520-species roster.

Every row: (type, kind, id, display name, power, cooldown ticks, range-or-radius, effect, effect ticks, anim style)
kind: M melee, R ranged, A area (range column = radius), G self-guard, H heal.
Ordinary species draw 4 ATTACKS (M/R/A) from here; some also get one support move (G/H) on top.
Anim styles used here are all non-legendary styles (AnimTest forbids the legendary ones on ordinary kits).
"""
FX = lambda s: "minecraft:" + s

ROWS = []
def t(typ, *rows):
    for r in rows: ROWS.append((typ,) + r)

#      kind id            name                 pow cd  rng  effect       fxT style
t("NORMAL",
  ("M", "scuffle",        "Scuffle",            38, 20, 2.3, None,         0,  "LUNGE"),
  ("M", "belly_flop",     "Belly Flop",         52, 34, 2.4, "slowness",   30, "BONK"),
  ("M", "noodle_slap",    "Noodle Slap",        42, 24, 3.2, None,         0,  "WHIP"),
  ("M", "steamroll",      "Steamroll",          58, 36, 3.0, None,         0,  "CHARGE"),
  ("R", "spit_wad",       "Spit Wad",           36, 26, 8,   None,         0,  "SPIT"),
  ("R", "confetti_pop",   "Confetti Pop",       34, 30, 7,   "glowing",    80, "BURST"),
  ("R", "stink_eye",      "Stink Eye",          44, 40, 9,   "weakness",   80, "BEAM"),
  ("R", "pebble_flick",   "Pebble Flick",       40, 28, 8,   None,         0,  "SPIT"),
  ("A", "ruckus",         "Ruckus",             50, 120, 3.5, None,        0,  "SLAM"),
  ("A", "tantrum",        "Tantrum",            55, 150, 3.0, "slowness",  40, "SPIN"),
  ("A", "mega_sneeze",    "Mega Sneeze",        46, 130, 4.0, "nausea",    60, "BURST"),
  ("G", "brace_up",       "Brace Up",           0,  240, 0,  "resistance", 100, "CURL"),
  ("H", "snack_break",    "Snack Break",        22, 300, 0,  None,         0,  "MEND"))

t("FLAME",
  ("M", "singe",          "Singe",              45, 22, 2.3, None,         0,  "LUNGE"),
  ("M", "hot_potato",     "Hot Potato",         52, 34, 2.4, None,         0,  "BONK"),
  ("M", "smoulder_nuzzle","Smoulder Nuzzle",    44, 26, 2.6, "weakness",   40, "WHIP"),
  ("M", "kindle_rush",    "Kindle Rush",        56, 36, 3.0, None,         0,  "CHARGE"),
  ("R", "ember_spit",     "Ember Spit",         40, 26, 8,   None,         0,  "SPIT"),
  ("R", "fireball_burp",  "Fireball Burp",      52, 38, 9,   None,         0,  "SPIT"),
  ("R", "flare_gun",      "Flare Gun",          46, 34, 11,  "glowing",    80, "BEAM"),
  ("R", "ash_fling",      "Ash Fling",          34, 28, 7,   "blindness",  40, "BURST"),
  ("A", "backdraft",      "Backdraft",          62, 150, 4.0, None,        0,  "BURST"),
  ("A", "bonfire_stomp",  "Bonfire Stomp",      66, 170, 4.0, "slowness",  40, "SLAM"),
  ("A", "heat_shimmer",   "Heat Shimmer",       50, 130, 4.5, "nausea",    60, "FLARE"),
  ("G", "stoke",          "Stoke",              0,  250, 0,  "resistance", 100, "CURL"),
  ("H", "hearth_hug",     "Hearth Hug",         24, 300, 0,  None,         0,  "MEND"))

t("TIDE",
  ("M", "dribble_dunk",   "Dribble Dunk",       44, 24, 2.4, None,         0,  "BONK"),
  ("M", "fin_flick",      "Fin Flick",          42, 22, 2.8, None,         0,  "WHIP"),
  ("M", "bubble_barge",   "Bubble Barge",       54, 34, 3.0, None,         0,  "CHARGE"),
  ("M", "wet_noodle",     "Wet Noodle",         38, 20, 3.4, "slowness",   40, "WHIP"),
  ("R", "squirt",         "Squirt",             38, 24, 8,   None,         0,  "SPIT"),
  ("R", "brine_bolt",     "Brine Bolt",         50, 36, 10,  "blindness",  30, "BEAM"),
  ("R", "pearl_pop",      "Pearl Pop",          42, 28, 8,   None,         0,  "BURST"),
  ("R", "ink_blot",       "Ink Blot",           36, 34, 8,   "darkness",   60, "SPIT"),
  ("A", "belly_wave",     "Belly Wave",         58, 150, 4.5, "slowness",  60, "SLAM"),
  ("A", "whirlpool_waltz","Whirlpool Waltz",    56, 160, 4.0, "nausea",    80, "SPIN"),
  ("A", "drizzle_burst",  "Drizzle Burst",      48, 120, 4.0, None,        0,  "BURST"),
  ("G", "kelp_cloak",     "Kelp Cloak",         0,  240, 0,  "resistance", 100, "CURL"),
  ("H", "tide_nap",       "Tide Nap",           24, 300, 0,  None,         0,  "MEND"))

t("GROVE",
  ("M", "leaf_whap",      "Leaf Whap",          42, 22, 2.8, None,         0,  "WHIP"),
  ("M", "bramble_hug",    "Bramble Hug",        50, 32, 2.4, "slowness",   50, "BONK"),
  ("M", "sprout_ram",     "Sprout Ram",         54, 34, 3.0, None,         0,  "CHARGE"),
  ("M", "creeper_trip",   "Creeper Trip",       40, 24, 3.4, "slowness",   60, "WHIP"),
  ("R", "seed_spit",      "Seed Spit",          36, 24, 8,   None,         0,  "SPIT"),
  ("R", "pollen_puff",    "Pollen Puff",        32, 30, 7,   "blindness",  50, "BURST"),
  ("R", "thorn_toss",     "Thorn Toss",         48, 34, 9,   "poison",     40, "SPIT"),
  ("R", "sunbeam_sip",    "Sunbeam Sip",        52, 42, 10,  None,         0,  "BEAM"),
  ("A", "spore_sprinkle", "Spore Sprinkle",     44, 130, 4.0, "weakness",  80, "BURST"),
  ("A", "tangle_stomp",   "Tangle Stomp",       58, 160, 4.0, "slowness",  100, "SLAM"),
  ("A", "petal_storm",    "Petal Storm",        54, 150, 4.5, None,        0,  "FLARE"),
  ("G", "bark_up",        "Bark Up",            0,  240, 0,  "resistance", 100, "CURL"),
  ("H", "photosynth_nap", "Photosynth Nap",     24, 300, 0,  None,         0,  "MEND"))

t("SPARK",
  ("M", "static_nip",     "Static Nip",         42, 20, 2.3, None,         0,  "LUNGE"),
  ("M", "jolt_jab",       "Jolt Jab",           50, 26, 2.5, "slowness",   30, "BONK"),
  ("M", "zip_dash",       "Zip Dash",           48, 28, 3.2, None,         0,  "CHARGE"),
  ("M", "tangle_zap",     "Tangle Zap",         40, 22, 3.0, "slowness",   40, "WHIP"),
  ("R", "fizzle_bolt",    "Fizzle Bolt",        44, 24, 9,   None,         0,  "BURST"),
  ("R", "ball_lightning", "Ball Lightning",     56, 38, 10,  "slowness",   40, "SPIT"),
  ("R", "arc_flick",      "Arc Flick",          38, 22, 8,   None,         0,  "SPIT"),
  ("R", "thunder_hiccup", "Thunder Hiccup",     50, 36, 11,  "nausea",     40, "BEAM"),
  ("A", "pop_rocks",      "Pop Rocks",          52, 130, 4.0, None,        0,  "BURST"),
  ("A", "shock_waltz",    "Shock Waltz",        54, 150, 4.0, "slowness",  50, "SPIN"),
  ("A", "storm_sneeze",   "Storm Sneeze",       60, 160, 4.5, None,        0,  "FLARE"),
  ("G", "static_cling",   "Static Cling",       0,  240, 0,  "speed",      120, "CURL"),
  ("H", "capacitor_nap",  "Capacitor Nap",      22, 300, 0,  None,         0,  "MEND"))

t("FROST",
  ("M", "chill_nudge",    "Chill Nudge",        40, 22, 2.3, "slowness",   40, "LUNGE"),
  ("M", "icicle_poke",    "Icicle Poke",        50, 28, 2.6, None,         0,  "BONK"),
  ("M", "slush_slap",     "Slush Slap",         44, 24, 3.0, "slowness",   50, "WHIP"),
  ("M", "glide_tackle",   "Glide Tackle",       54, 34, 3.2, None,         0,  "CHARGE"),
  ("R", "sleet_spit",     "Sleet Spit",         38, 26, 8,   "slowness",   40, "SPIT"),
  ("R", "hail_hurl",      "Hail Hurl",          50, 34, 10,  None,         0,  "SPIT"),
  ("R", "frost_breath",   "Frost Breath",       46, 38, 9,   "slowness",   80, "BEAM"),
  ("R", "flurry_pop",     "Flurry Pop",         34, 28, 7,   "blindness",  40, "BURST"),
  ("A", "cold_snap",      "Cold Snap",          54, 140, 4.0, "slowness",  100, "BURST"),
  ("A", "snowdrift_slam", "Snowdrift Slam",     62, 160, 4.0, "slowness",  60, "SLAM"),
  ("A", "shiver_wave",    "Shiver Wave",        48, 130, 4.5, "weakness",  80, "FLARE"),
  ("G", "frost_coat",     "Frost Coat",         0,  240, 0,  "resistance", 100, "CURL"),
  ("H", "hibernate_hum",  "Hibernate Hum",      24, 300, 0,  None,         0,  "MEND"))

t("GALE",
  ("M", "flutter_bump",   "Flutter Bump",       38, 20, 2.3, None,         0,  "LUNGE"),
  ("M", "talon_tap",      "Talon Tap",          46, 24, 2.6, None,         0,  "BONK"),
  ("M", "whirl_swipe",    "Whirl Swipe",        44, 26, 3.0, None,         0,  "SPIN"),
  ("M", "dive_peck",      "Dive Peck",          56, 34, 3.2, None,         0,  "CHARGE"),
  ("R", "wind_whistle",   "Wind Whistle",       38, 26, 9,   None,         0,  "BEAM"),
  ("R", "cotton_gust",    "Cotton Gust",        34, 28, 7,   "slowness",   40, "SPIT"),
  ("R", "twister_toss",   "Twister Toss",       50, 36, 10,  "nausea",     40, "SPIT"),
  ("R", "pinfeather_pop", "Pinfeather Pop",     42, 26, 8,   None,         0,  "BURST"),
  ("A", "updraft_slam",   "Updraft Slam",       52, 140, 4.0, None,        0,  "SLAM"),
  ("A", "dust_devil",     "Dust Devil",         50, 150, 4.0, "blindness", 60, "SPIN"),
  ("A", "breeze_burst",   "Breeze Burst",       46, 120, 4.5, "slowness",  40, "FLARE"),
  ("G", "tuck_and_drift", "Tuck and Drift",     0,  230, 0,  "speed",      120, "CURL"),
  ("H", "cloud_cuddle",   "Cloud Cuddle",       22, 300, 0,  None,         0,  "MEND"))

t("STONE",
  ("M", "pebble_punch",   "Pebble Punch",       46, 24, 2.4, None,         0,  "LUNGE"),
  ("M", "rubble_rumble",  "Rubble Rumble",      56, 36, 2.6, "slowness",   40, "BONK"),
  ("M", "grit_grind",     "Grit Grind",         48, 28, 2.8, "mining_fatigue", 60, "WHIP"),
  ("M", "rockslide_rush", "Rockslide Rush",     60, 38, 3.2, None,         0,  "CHARGE"),
  ("R", "gravel_gob",     "Gravel Gob",         40, 28, 8,   "blindness",  30, "SPIT"),
  ("R", "geode_lob",      "Geode Lob",          54, 40, 10,  None,         0,  "SPIT"),
  ("R", "crumble_cannon", "Crumble Cannon",     50, 36, 10,  None,         0,  "BEAM"),
  ("R", "dust_cough",     "Dust Cough",         34, 30, 7,   "blindness",  50, "BURST"),
  ("A", "tremor_tap",     "Tremor Tap",         58, 150, 4.0, "slowness",  60, "SLAM"),
  ("A", "quarry_quake",   "Quarry Quake",       66, 170, 4.5, "mining_fatigue", 80, "SLAM"),
  ("A", "grindstone_spin","Grindstone Spin",    54, 140, 3.5, None,        0,  "SPIN"),
  ("G", "stoneface",      "Stoneface",          0,  240, 0,  "resistance", 120, "CURL"),
  ("H", "moss_over",      "Moss Over",          22, 300, 0,  None,         0,  "MEND"))

t("VENOM",
  ("M", "nibble_nip",     "Nibble Nip",         38, 20, 2.3, "poison",     40, "LUNGE"),
  ("M", "gooey_grab",     "Gooey Grab",         44, 26, 3.0, "slowness",   50, "WHIP"),
  ("M", "tail_prick",     "Tail Prick",         50, 28, 3.0, "poison",     60, "WHIP"),
  ("M", "pounce_and_pout","Pounce and Pout",    52, 34, 3.0, "weakness",   50, "CHARGE"),
  ("R", "drool_dart",     "Drool Dart",         36, 24, 8,   "poison",     50, "SPIT"),
  ("R", "mist_mutter",    "Mist Mutter",        30, 30, 7,   "nausea",     60, "BURST"),
  ("R", "barb_barrage",   "Barb Barrage",       48, 34, 9,   "poison",     40, "SPIT"),
  ("R", "fever_gaze",     "Fever Gaze",         42, 38, 9,   "weakness",   80, "BEAM"),
  ("A", "gas_giggle",     "Gas Giggle",         46, 140, 4.5, "poison",    80, "BURST"),
  ("A", "slime_stomp",    "Slime Stomp",        52, 150, 4.0, "slowness",  80, "SLAM"),
  ("A", "pustule_pop",    "Pustule Pop",        58, 160, 4.0, "poison",    100, "BURST"),
  ("G", "rubbery_hide",   "Rubbery Hide",       0,  240, 0,  "resistance", 100, "CURL"),
  ("H", "sleep_it_off",   "Sleep It Off",       22, 300, 0,  None,         0,  "MEND"))

t("SHADE",
  ("M", "creep_nibble",   "Creep Nibble",       42, 22, 2.4, None,         0,  "LUNGE"),
  ("M", "gloom_grab",     "Gloom Grab",         46, 26, 3.0, "darkness",   40, "WHIP"),
  ("M", "pounce_in_dark", "Pounce in the Dark", 54, 34, 3.0, None,         0,  "CHARGE"),
  ("M", "sulk_slam",      "Sulk Slam",          50, 30, 2.4, "weakness",   40, "BONK"),
  ("R", "dusk_spit",      "Dusk Spit",          38, 26, 8,   "blindness",  30, "SPIT"),
  ("R", "whisper_beam",   "Whisper Beam",       48, 38, 10,  "darkness",   60, "BEAM"),
  ("R", "nightmare_nibble","Nightmare Nibble",  42, 30, 8,   "nausea",     40, "SPIT"),
  ("R", "shadow_sneeze",  "Shadow Sneeze",      34, 28, 7,   "blindness",  50, "BURST"),
  ("A", "lights_out",     "Lights Out",         52, 150, 4.5, "darkness",  80, "BURST"),
  ("A", "boo_stomp",      "Boo Stomp",          50, 130, 4.0, "weakness",  60, "SLAM"),
  ("A", "umbrage_spin",   "Umbrage Spin",       56, 160, 4.0, "blindness", 60, "SPIN"),
  ("G", "wisp_away",      "Wisp Away",          0,  230, 0,  "speed",      120, "CURL"),
  ("H", "dream_sip",      "Dream Sip",          22, 300, 0,  None,         0,  "MEND"))

t("RADIANT",
  ("M", "glint_nudge",    "Glint Nudge",        40, 20, 2.3, None,         0,  "LUNGE"),
  ("M", "halo_bonk",      "Halo Bonk",          50, 28, 2.5, "glowing",    80, "BONK"),
  ("M", "dazzle_dash",    "Dazzle Dash",        54, 32, 3.2, "blindness",  30, "CHARGE"),
  ("M", "ribbon_lash",    "Ribbon Lash",        44, 24, 3.4, None,         0,  "WHIP"),
  ("R", "twinkle_spit",   "Twinkle Spit",       38, 24, 8,   "glowing",    80, "SPIT"),
  ("R", "prism_pew",      "Prism Pew",          52, 36, 11,  None,         0,  "BEAM"),
  ("R", "lantern_lob",    "Lantern Lob",        46, 30, 9,   None,         0,  "SPIT"),
  ("R", "sparkle_pop",    "Sparkle Pop",        36, 26, 7,   "blindness",  40, "BURST"),
  ("A", "sunburst",       "Sunburst",           56, 150, 4.5, "blindness", 60, "BURST"),
  ("A", "glitter_spin",   "Glitter Spin",       50, 130, 4.0, "glowing",   100, "SPIN"),
  ("A", "gleam_gavotte",  "Gleam Gavotte",      54, 150, 4.0, None,        0,  "FLARE"),
  ("G", "shine_shield",   "Shine Shield",       0,  240, 0,  "resistance", 100, "CURL"),
  ("H", "glow_nap",       "Glow Nap",           24, 300, 0,  None,         0,  "MEND"))

t("GEAR",
  ("M", "sprocket_snap",  "Sprocket Snap",      46, 24, 2.4, None,         0,  "LUNGE"),
  ("M", "piston_punch",   "Piston Punch",       56, 34, 2.6, None,         0,  "BONK"),
  ("M", "chain_flail",    "Chain Flail",        48, 28, 3.4, None,         0,  "WHIP"),
  ("M", "rev_and_ram",    "Rev and Ram",        58, 36, 3.2, None,         0,  "CHARGE"),
  ("R", "bolt_bark",      "Bolt Bark",          42, 26, 9,   None,         0,  "SPIT"),
  ("R", "rivet_rattle",   "Rivet Rattle",       50, 34, 10,  None,         0,  "BEAM"),
  ("R", "cog_catapult",   "Cog Catapult",       54, 40, 10,  None,         0,  "SPIT"),
  ("R", "steam_squeak",   "Steam Squeak",       34, 30, 7,   "blindness",  30, "BURST"),
  ("A", "clatter_clap",   "Clatter Clap",       52, 140, 4.0, "weakness",  60, "SLAM"),
  ("A", "gearbox_grind",  "Gearbox Grind",      56, 150, 3.5, "slowness",  50, "SPIN"),
  ("A", "pressure_release","Pressure Release",  60, 160, 4.5, None,        0,  "BURST"),
  ("G", "plating_up",     "Plating Up",         0,  240, 0,  "resistance", 120, "CURL"),
  ("H", "oil_and_polish", "Oil and Polish",     22, 300, 0,  None,         0,  "MEND"))

KIND = {"M": "MELEE", "R": "RANGED", "A": "AREA", "G": "SELF_GUARD", "H": "HEAL"}

# Pre-existing ORDINARY abilities (defined in Ability.java), by type and kind, so kits can reuse them.
EXISTING = {
    "NORMAL": dict(M=["tackle", "pillow_bonk"], R=["lullaby_puff"]),
    "FLAME":  dict(R=["wax_drip"], A=["wick_flare"]),
    "TIDE":   dict(M=["sting_tendril"], R=["splash"], H=["bubble_mend"]),
    "GROVE":  dict(M=["vine_lash", "branch_swat"], R=["moss_slosh"], A=["root_slam"], H=["fern_mend"]),
    "SPARK":  dict(M=["slither_shock"], R=["zap"]),
    "FROST":  dict(M=["noggin_bonk"], R=["snowball_toss"]),
    "GALE":   dict(R=["feather_dart"], A=["gust_flap"]),
    "STONE":  dict(M=["pincer_pinch"], G=["shell_up"]),
    "VENOM":  dict(R=["toxic_spit"], A=["spore_burst"]),
    "SHADE":  dict(M=["puddle_lunge"], R=["gloom_slick"]),
    "RADIANT": dict(),
    "GEAR":   dict(M=["spring_snap"], G=["clank_guard", "overwind"]),
}

def pool(typ):
    """ids by kind for one type: new abilities plus the pre-existing ordinary ones."""
    out = {k: [] for k in "MRAGH"}
    for r in ROWS:
        if r[0] == typ: out[r[1]].append(r[2])
    for k, ids in EXISTING[typ].items(): out[k] += ids
    return out

if __name__ == "__main__":
    ids = [r[2] for r in ROWS]; names = [r[3] for r in ROWS]
    assert len(ids) == len(set(ids)) and len(names) == len(set(names)), "duplicate ability"
    print(len(ROWS), "new abilities")
    for ty in EXISTING: print(ty, {k: len(v) for k, v in pool(ty).items()})
