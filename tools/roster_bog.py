#!/usr/bin/env python3
"""Bog roster (26.2 add-on): 24 medium-sized (uncommon/rare) swamp Mythlings.
Standalone: reuses the DSL + painter of gen_assets.py, writes ONLY the new species.
Run from the repo root:  python3 tools/roster_bog.py      (idempotent)
Writes: mythling_models/<id>.json, textures/entity/<id>[_shiny].png, lang entries, and the roster13() block in Species.java.
Hitbox height is derived from the model so the gen_assets height check always passes."""
import json, os, re, sys
HERE = os.path.dirname(os.path.abspath(__file__)); ROOT = os.path.dirname(HERE)
src = open(os.path.join(HERE, "gen_assets.py")).read()
# gen_assets imports the old roster modules at load time; keep only the DSL and the painter.
a = src.index("import legendaries\n"); b = src.index("FACE_SHADE = ")
ns = {"__name__": "gen_assets_lite", "__file__": os.path.join(HERE, "gen_assets.py")}
exec(compile(src[:a] + src[b:src.index("# ---------------------------------------------------------------- validation + preview")], "gen_assets_lite", "exec"), ns)
part, limb, pack, paint = ns["part"], ns["limb"], ns["pack"], ns["paint_species"]

# ---- move kinds (from tools/roster_abilities.py) ----
KIND = {}
for k, ids in dict(M="dribble_dunk fin_flick bubble_barge wet_noodle leaf_whap bramble_hug sprout_ram creeper_trip nibble_nip gooey_grab tail_prick pounce_and_pout creep_nibble gloom_grab pounce_in_dark sulk_slam pebble_punch rubble_rumble grit_grind rockslide_rush flutter_bump talon_tap whirl_swipe dive_peck",
                   R="squirt brine_bolt pearl_pop ink_blot seed_spit pollen_puff thorn_toss sunbeam_sip drool_dart mist_mutter barb_barrage fever_gaze dusk_spit whisper_beam nightmare_nibble shadow_sneeze gravel_gob geode_lob crumble_cannon dust_cough wind_whistle cotton_gust twister_toss pinfeather_pop",
                   A="belly_wave whirlpool_waltz drizzle_burst spore_sprinkle tangle_stomp petal_storm gas_giggle slime_stomp pustule_pop lights_out boo_stomp umbrage_spin tremor_tap quarry_quake grindstone_spin updraft_slam dust_devil breeze_burst",
                   G="kelp_cloak bark_up rubbery_hide wisp_away stoneface tuck_and_drift", H="tide_nap photosynth_nap sleep_it_off dream_sip moss_over cloud_cuddle").items():
    for i in ids.split(): KIND[i] = k

# ---- body-plan builders ----
def quad(bw, bh, bl, lh, hs, tail=True, legw=2):
    P = [part("body", 0, lh, 0, bw, bh, bl, "body", feat=("belly", "spots")),
         part("head", 0, lh + bh * 0.25, bl / 2, hs, hs, hs, "body", parent="body", role="head", feat=("eyes", "mouth"), off=(-hs / 2, 0, -1))]
    for n, sx, sz, r in (("legFL", -1, 1, "legA"), ("legFR", 1, 1, "legB"), ("legBL", -1, -1, "legB"), ("legBR", 1, -1, "legA")):
        P.append(limb(n, sx * (bw / 2 - legw / 2), lh, sz * (bl / 2 - 1.5), legw, lh, legw, "leg", role=r))
    if tail: P.append(part("tail", 0, lh + bh * 0.4, -bl / 2, 2, 2, 5, "accent", parent="body", role="wave", off=(-1, 0, -5)))
    return P

def biped(bw, bh, bd, lh, hs, arms=True):
    P = [part("body", 0, lh, 0, bw, bh, bd, "body", feat=("belly", "spots")),
         part("head", 0, lh + bh, 0, hs, hs, hs, "body", parent="body", role="head", feat=("eyes", "mouth"), off=(-hs / 2, 0, -hs / 2)),
         limb("legL", -bw / 4, lh, 0, 2, lh, 2, "leg", role="legA"), limb("legR", bw / 4, lh, 0, 2, lh, 2, "leg", role="legB")]
    if arms:
        P += [limb("armL", -bw / 2 - 1, lh + bh - 1, 0, 2, bh - 2, 2, "leg", parent="body", role="legB"), limb("armR", bw / 2 + 1, lh + bh - 1, 0, 2, bh - 2, 2, "leg", parent="body", role="legA")]
    return P

def floater(bw, bh, bd, y0, tendrils=4, tl=5, feats=("eyes", "glow")):
    P = [part("body", 0, y0, 0, bw, bh, bd, "body", role="sway", feat=feats)]
    for i in range(tendrils):
        x = (i - (tendrils - 1) / 2) * (bw - 2) / max(1, tendrils - 1) if tendrils > 1 else 0
        P.append(limb(f"tend{i}", x, y0 + 1, (-1) ** i * (bd / 4), 1, tl, 1, "accent", parent="body", role="sway", phase=i * 0.9))
    return P

def serpent(n, w, h, seg, y0, head=4):
    P = [part("head", 0, y0, seg * n / 2, head, head, head + 1, "body", role="head", feat=("eyes", "mouth"), off=(-head / 2, 0, -1))]
    prev = "head"
    for i in range(n):
        s = f"seg{i}"; sw, sh = max(2, w - i // 2), max(2, h - i // 3)
        P.append(part(s, 0, y0, seg * n / 2 - seg * (i + 1) - 1, sw, sh, seg, "body" if i % 2 == 0 else "accent", parent=prev, role="wave", phase=0.6 * (i + 1), off=(-sw / 2, 0, -seg), feat=("belly",) if i == 0 else ()))
        prev = s
    return P

def bug6(bw, bh, bl, lh, hs):
    P = [part("body", 0, lh, 0, bw, bh, bl, "body", feat=("spots",)),
         part("head", 0, lh + bh * 0.3, bl / 2, hs, hs, hs - 1, "body", parent="body", role="head", feat=("eyes", "mouth"), off=(-hs / 2, 0, -1))]
    for i, z in enumerate((bl / 3, 0, -bl / 3)):
        P.append(limb(f"legL{i}", -bw / 2 - 1, lh + 1, z, 1, lh + 1, 1, "leg", role="legA" if i % 2 == 0 else "legB"))
        P.append(limb(f"legR{i}", bw / 2 + 1, lh + 1, z, 1, lh + 1, 1, "leg", role="legB" if i % 2 == 0 else "legA"))
    return P

def pal(body, belly, accent, leg=None, eye="#1b1a14", **kw):
    d = dict(body=body, belly=belly, accent=accent, leg=leg or accent, eye=eye); d.update(kw); return d

SP = []   # (id, name, type, rarity, (hp,atk,def,spd), temperament, movestyle, blurb, kit, shift, palette, parts)
def S(*a): SP.append(a)

# 1 Peatlump: brick of living peat
S("peatlump", "Peatlump", "STONE", "UNCOMMON", (30, 56, 62, 28), "PEACEFUL", "WADDLE", "A brick of old peat that woke up warm. Smells of rain and burnt toast, and bogs hold their breath around it.",
  ["pebble_punch", "gravel_gob", "tremor_tap", "grit_grind", "moss_over"], 70, pal("#5a3f2a", "#7a5a3c", "#4f8a3a", leg="#3e2a1c", moss="#6aa84a"),
  biped(10, 8, 8, 4, 6) + [part("mossTop", 0, 12, 0, 8, 2, 8, "moss", parent="body"), part("tuft", 2, 14, 1, 2, 2, 2, "accent", parent="mossTop", role="sway")])
# 2 Mirewick: will-o-wisp lantern
S("mirewick", "Mirewick", "SHADE", "UNCOMMON", (22, 58, 34, 66), "CURIOUS", "FLOAT", "A will-o-wisp in a cracked marsh lantern. It lures travellers off the path and then politely gives directions back.",
  ["whisper_beam", "dusk_spit", "creep_nibble", "lights_out", "wisp_away"], 160, pal("#3a4a4f", "#8fe6c8", "#6fd4b0", leg="#2a3438", glow="#b8ffe6", frame="#59656a"),
  [part("lantern", 0, 4, 0, 7, 7, 7, "frame", role="sway", feat=("eyes",)), part("flame", 0, 6, 0, 5, 7, 5, "glow", parent="lantern", role="sway", feat=("glowface",)),
   part("hook", 0, 11, 0, 1, 3, 1, "frame", parent="lantern"), part("ring", 0, 14, 0, 3, 1, 3, "frame", parent="hook"),
   part("wispL", -4, 6, 0, 2, 3, 2, "accent", parent="lantern", role="sway", phase=1.0), part("wispR", 4, 6, 0, 2, 3, 2, "accent", parent="lantern", role="sway", phase=2.0),
   limb("footL", -1.5, 4, 0, 2, 4, 2, "leg", role="legA"), limb("footR", 1.5, 4, 0, 2, 4, 2, "leg", role="legB")])
# 3 Leechette
S("leechette", "Leechette", "VENOM", "UNCOMMON", (24, 60, 36, 58), "AGGRESSIVE", "SCUTTLE", "A glossy leech with a round, hopeful mouth. It only wants a hug; the hug is the problem.",
  ["nibble_nip", "drool_dart", "slime_stomp", "tail_prick", "sleep_it_off"], 40, pal("#4a2a3a", "#c85a6a", "#2a1a24", leg="#2a1a24"),
  [part("seg0", 0, 0, 0, 8, 4, 8, "body", feat=("belly",)), part("seg1", 0, 4, 0, 7, 4, 7, "accent", parent="seg0", role="sway", phase=0.5),
   part("seg2", 0, 8, 0, 7, 4, 7, "body", parent="seg1", role="sway", phase=1.0), part("seg3", 0, 12, 0, 6, 4, 6, "accent", parent="seg2", role="sway", phase=1.5),
   part("head", 0, 16, 0, 6, 4, 6, "body", parent="seg3", role="head", feat=("eyes", "mouth"), off=(-3, 0, -3)), part("mouthRing", 0, 16, 3, 4, 3, 1, "leg", parent="head", off=(-2, 0, 0)),
   part("tail", 0, 1, -4, 3, 3, 5, "accent", parent="seg0", role="wave", off=(-1.5, 0, -5))])
# 4 Newtle
S("newtle", "Newtle", "TIDE", "UNCOMMON", (24, 54, 44, 62), "CURIOUS", "WALK", "A bright orange newt with a frill of gills. Claims every puddle as its own and every ripple as an insult.",
  ["fin_flick", "squirt", "belly_wave", "dribble_dunk", "tide_nap"], 130, pal("#e07a2f", "#f4c27a", "#7a3a2a", leg="#c4601f", gill="#ff8fb0"),
  quad(5, 4, 11, 3, 5) + [part("gillL", -3, 9, 7, 2, 3, 1, "gill", parent="head", role="sway"), part("gillR", 3, 9, 7, 2, 3, 1, "gill", parent="head", role="sway", phase=1.5), part("tail2", 0, 6, -11, 2, 3, 5, "accent", parent="tail", role="wave", phase=0.8, off=(-1, 0, -5))])
# 5 Herondell: tall wader
S("herondell", "Herondell", "TIDE", "RARE", (26, 66, 46, 78), "SHY", "WALK", "A grey heron that stands so still the fog forgets it. Strikes only once, and never misses.",
  ["dive_peck", "brine_bolt", "whirlpool_waltz", "talon_tap", "kelp_cloak"], 190, pal("#7c8c96", "#e6eef0", "#2a3238", leg="#c9a24a", beak="#e8b23a"),
  [limb("legL", -1.5, 9, 0, 1, 9, 1, "leg", role="legA"), limb("legR", 1.5, 9, 0, 1, 9, 1, "leg", role="legB"),
   part("body", 0, 9, 0, 5, 5, 8, "body", feat=("belly",)), part("neck", 0, 13, 3, 2, 5, 2, "body", parent="body", role="head"),
   part("head", 0, 17, 3, 3, 3, 4, "body", parent="neck", role="head", feat=("eyes",), off=(-1.5, 0, -1)), part("beak", 0, 18, 6, 1, 1, 4, "beak", parent="head", off=(-0.5, 0, 0)),
   part("crest", 0, 19, 1, 1, 1, 5, "accent", parent="head", role="sway"), part("tail", 0, 11, -6, 3, 2, 4, "accent", parent="body", role="wave", off=(-1.5, 0, -4)),
   part("wingL", -3, 10, 0, 1, 4, 6, "accent", parent="body", role="legB", off=(-0.5, 0, -3)), part("wingR", 3, 10, 0, 1, 4, 6, "accent", parent="body", role="legA", off=(-0.5, 0, -3))])
# 6 Snapweed: snapping turtle with a weed garden
S("snapweed", "Snapweed", "GROVE", "RARE", (34, 70, 68, 30), "TERRITORIAL", "WALK", "A snapping turtle whose shell grew a whole pond. Ducklings of other species sometimes nest there, unharmed.",
  ["creeper_trip", "thorn_toss", "tangle_stomp", "bramble_hug", "bark_up"], 60, pal("#4a6a3a", "#c8b46a", "#2f8a4a", leg="#5a7a42", shell="#3a5a2e", weed="#6fc060"),
  quad(8, 3, 10, 2, 5, tail=True) + [part("shell", 0, 5, -1, 10, 5, 11, "shell", parent="body", feat=("bands",)), part("weedA", -2, 10, -1, 2, 4, 2, "weed", parent="shell", role="sway"), part("weedB", 2, 10, -3, 2, 3, 2, "weed", parent="shell", role="sway", phase=1.4), part("lily", 0, 10, 2, 4, 1, 4, "accent", parent="shell")])
# 7 Cattailor: cattail tailor
S("cattailor", "Cattailor", "GROVE", "UNCOMMON", (26, 52, 52, 54), "PEACEFUL", "WALK", "A cattail that stitches reeds into hats. Offers one to everyone; the sizes are all wrong.",
  ["leaf_whap", "seed_spit", "petal_storm", "sprout_ram", "photosynth_nap"], 100, pal("#6a8a3a", "#d8d29a", "#5a3a22", leg="#4a6a2a", fluff="#7a4a2a"),
  biped(6, 7, 5, 4, 5) + [part("stalk", 0, 16, 0, 1, 5, 1, "leg", parent="head", role="sway"), part("cattail", 0, 18, 0, 2, 5, 2, "fluff", parent="stalk", role="sway", phase=1.0)])
# 8 Murkfin: mud eel
S("murkfin", "Murkfin", "TIDE", "UNCOMMON", (23, 56, 38, 70), "NEUTRAL", "SCUTTLE", "An eel the colour of pond bottom. Only its small, cheerful eyes ever show.",
  ["wet_noodle", "ink_blot", "whirlpool_waltz", "bubble_barge", "tide_nap"], 20, pal("#4a4a38", "#a8a070", "#8aa04a"),
  serpent(6, 5, 4, 3, 1, head=5) + [part("dorsal", 0, 7, 0, 1, 3, 8, "accent", parent="seg1", role="wave")])
# 9 Lilypadre: lily pad friar
S("lilypadre", "Lilypadre", "GROVE", "UNCOMMON", (27, 50, 56, 40), "PEACEFUL", "WADDLE", "A lily pad wearing a frog's patience and a flower's good manners. Blesses puddles at dawn.",
  ["sprout_ram", "pollen_puff", "tangle_stomp", "bramble_hug", "photosynth_nap"], 330, pal("#3f9a5a", "#f4e2f0", "#f08ab8", leg="#2f7a44", petal="#ffd0e8"),
  [part("pad", 0, 2, 0, 12, 1, 12, "body", feat=("spots",)), part("body", 0, 3, 0, 6, 6, 6, "belly", parent="pad", feat=("eyes", "mouth")),
   part("petalA", 0, 9, 0, 6, 1, 2, "petal", parent="body", role="sway"), part("petalB", 0, 9, 0, 2, 1, 6, "petal", parent="body", role="sway", phase=1.0),
   part("bud", 0, 10, 0, 2, 3, 2, "accent", parent="body", role="sway", phase=0.5),
   limb("footL", -2, 2, 0, 2, 2, 2, "leg", role="legA"), limb("footR", 2, 2, 0, 2, 2, 2, "leg", role="legB")])
# 10 Dartfly: dragonfly
S("dartfly", "Dartfly", "GALE", "UNCOMMON", (21, 58, 34, 82), "SHY", "FLOAT", "A dragonfly with a stitched-glass tail. Hovers where the reeds meet the light and darts at anything that blinks.",
  ["flutter_bump", "wind_whistle", "dust_devil", "whirl_swipe", "tuck_and_drift"], 200, pal("#2f6aa0", "#bfe8f0", "#58d0e0", leg="#1f4a70", glass="#cfeef7"),
  [part("body", 0, 6, 0, 3, 3, 9, "body", role="sway", feat=("spots",)), part("head", 0, 6, 5, 4, 4, 3, "body", parent="body", role="head", feat=("eyes",), off=(-2, 0, -1)),
   part("tail1", 0, 7, -5, 2, 2, 6, "accent", parent="body", role="wave", off=(-1, 0, -6)), part("tail2", 0, 7, -11, 1, 1, 5, "accent", parent="tail1", role="wave", phase=0.7, off=(-0.5, 0, -5)),
   part("wingFL", -2, 9, 2, 6, 1, 3, "glass", parent="body", role="legA", off=(-6, 0, -1)), part("wingFR", 2, 9, 2, 6, 1, 3, "glass", parent="body", role="legB", off=(0, 0, -1)),
   part("wingBL", -2, 9, -1, 6, 1, 3, "glass", parent="body", role="legB", off=(-6, 0, -1)), part("wingBR", 2, 9, -1, 6, 1, 3, "glass", parent="body", role="legA", off=(0, 0, -1)),
   limb("legL", -1, 6, 1, 1, 3, 1, "leg", role="legA"), limb("legR", 1, 6, 1, 1, 3, 1, "leg", role="legB")])
# 11 Skipmud: mudskipper
S("skipmud", "Skipmud", "TIDE", "UNCOMMON", (25, 55, 46, 64), "CURIOUS", "HOP", "A fish that left the water on a dare and never went back. Skips across mud faster than you can slip.",
  ["fin_flick", "pearl_pop", "drizzle_burst", "dribble_dunk", "tide_nap"], 90, pal("#7a7a52", "#d6d0a0", "#3a8aa0", leg="#5a5a3a", spot="#2f6a88"),
  [part("body", 0, 4, 0, 5, 5, 10, "body", feat=("belly", "spots")), part("head", 0, 5, 5, 5, 5, 4, "body", parent="body", role="head", feat=("mouth",), off=(-2.5, 0, -1)),
   part("eyeL", -1.5, 10, 6, 2, 2, 2, "accent", parent="head", feat=("eyes",)), part("eyeR", 1.5, 10, 6, 2, 2, 2, "accent", parent="head", feat=("eyes",)),
   part("dorsal", 0, 9, -1, 1, 3, 7, "accent", parent="body", role="sway"), part("tailfin", 0, 5, -5, 1, 5, 4, "accent", parent="body", role="wave", off=(-0.5, 0, -4)),
   limb("finL", -3, 4, 2, 2, 4, 2, "leg", role="legA"), limb("finR", 3, 4, 2, 2, 4, 2, "leg", role="legB")])
# 12 Sporecap: bog mushroom
S("sporecap", "Sporecap", "VENOM", "UNCOMMON", (28, 54, 48, 38), "TERRITORIAL", "WADDLE", "A mushroom with strong feelings about personal space. The cloud it makes when startled glitters.",
  ["nibble_nip", "mist_mutter", "pustule_pop", "gooey_grab", "rubbery_hide"], 280, pal("#a03a58", "#efe0c8", "#f4e8d8", leg="#d8c8a8", cap="#b8405e", gill="#8a6a50"),
  [part("stem", 0, 3, 0, 5, 6, 5, "belly", feat=("eyes", "mouth")), part("cap", 0, 9, 0, 11, 3, 11, "cap", parent="stem", feat=("spots",)), part("capTop", 0, 12, 0, 7, 2, 7, "cap", parent="cap", feat=("spots",)),
   part("gills", 0, 8, 0, 9, 1, 9, "gill", parent="stem"), limb("footL", -1.5, 3, 0, 2, 3, 2, "leg", role="legA"), limb("footR", 1.5, 3, 0, 2, 3, 2, "leg", role="legB")])
# 13 Mistmoor: fog spirit
S("mistmoor", "Mistmoor", "SHADE", "RARE", (28, 64, 40, 70), "SHY", "FLOAT", "Fog that decided to be someone. Wherever it drifts the moor goes quiet and the frogs stop mid-song.",
  ["whisper_beam", "nightmare_nibble", "umbrage_spin", "gloom_grab", "dream_sip"], 120, pal("#8a9aa8", "#d8e4ec", "#5a6a7a", glow="#e8f4ff"),
  floater(10, 8, 8, 6, 5, 6, feats=("eyes", "glow")) + [part("hoodTop", 0, 14, 0, 8, 3, 7, "accent", parent="body", role="sway", phase=0.5), part("wispL", -6, 8, 0, 2, 4, 2, "belly", parent="body", role="sway", phase=1.3), part("wispR", 6, 8, 0, 2, 4, 2, "belly", parent="body", role="sway", phase=2.1)])
# 14 Quagmirk: mud crab
S("quagmirk", "Quagmirk", "STONE", "UNCOMMON", (29, 58, 64, 36), "TERRITORIAL", "SCUTTLE", "A crab that hides under a lid of dried mud. It is not stuck in the bog; the bog is stuck to it.",
  ["pebble_punch", "geode_lob", "quarry_quake", "rockslide_rush", "stoneface"], 40, pal("#6a5438", "#a08a62", "#c4783a", leg="#4a3a28", crust="#7a6444"),
  [part("body", 0, 4, 0, 10, 4, 8, "body", feat=("eyes", "mouth", "spots")), part("crust", 0, 8, -1, 8, 2, 6, "crust", parent="body", feat=("bands",)),
   part("clawL", -7, 6, 4, 4, 3, 4, "accent", parent="body", role="legA", off=(-2, 0, -2)), part("clawR", 7, 6, 4, 4, 3, 4, "accent", parent="body", role="legB", off=(-2, 0, -2)),
   limb("legL1", -5, 5, 1, 1, 5, 1, "leg", role="legA"), limb("legR1", 5, 5, 1, 1, 5, 1, "leg", role="legB"), limb("legL2", -5, 5, -2, 1, 5, 1, "leg", role="legB"), limb("legR2", 5, 5, -2, 1, 5, 1, "leg", role="legA")])
# 15 Reedle: reed bundle
S("bulrusher", "Bulrusher", "GROVE", "UNCOMMON", (24, 52, 46, 60), "CURIOUS", "WALK", "A bundle of reeds tied with its own grass. Whistles when the wind is right and sulks when it is not.",
  ["leaf_whap", "seed_spit", "spore_sprinkle", "creeper_trip", "photosynth_nap"], 80, pal("#a8a850", "#e6e2a0", "#6a8a32", leg="#8a8a3a", tie="#8a5a2a"),
  biped(6, 8, 5, 4, 5, arms=False) + [part("tie", 0, 8, 0, 7, 1, 6, "tie", parent="body"), part("reedL", -2, 16, 0, 1, 5, 1, "accent", parent="head", role="sway"), part("reedR", 2, 16, 0, 1, 6, 1, "accent", parent="head", role="sway", phase=1.2),
   part("reedM", 0, 16, 1, 1, 4, 1, "accent", parent="head", role="sway", phase=2.2), part("leafL", -4, 9, 0, 4, 1, 2, "accent", parent="body", role="legB", off=(-4, 0, -1)), part("leafR", 4, 9, 0, 4, 1, 2, "accent", parent="body", role="legA", off=(0, 0, -1))])
# 16 Gaspuff: marsh-gas bladder
S("gaspuff", "Gaspuff", "VENOM", "UNCOMMON", (26, 53, 38, 52), "PEACEFUL", "FLOAT", "A bladder of marsh gas with a polite face. It burps to say hello, then apologises for hours.",
  ["drool_dart", "mist_mutter", "gas_giggle", "gooey_grab", "sleep_it_off"], 250, pal("#8aa04a", "#d8e49a", "#5a7a2a", glow="#c8f070"),
  [part("bladder", 0, 5, 0, 9, 9, 9, "body", role="sway", feat=("eyes", "mouth", "glow")), part("bulbA", -5, 7, 0, 3, 3, 3, "belly", parent="bladder", role="sway", phase=0.9),
   part("bulbB", 5, 9, 1, 3, 3, 3, "belly", parent="bladder", role="sway", phase=1.8), part("bulbC", 0, 14, 0, 3, 3, 3, "belly", parent="bladder", role="sway", phase=2.7),
   limb("dangleA", -2, 5, 0, 1, 5, 1, "accent", parent="bladder", role="sway", phase=0.4), limb("dangleB", 2, 5, 1, 1, 4, 1, "accent", parent="bladder", role="sway", phase=1.4)])
# 17 Mirehound
S("mirehound", "Mirehound", "SHADE", "RARE", (30, 68, 44, 76), "NEUTRAL", "WALK", "A moor dog the colour of wet slate. Its eyes glow like far-off lanterns, and it only ever leads you home.",
  ["pounce_in_dark", "shadow_sneeze", "boo_stomp", "creep_nibble", "wisp_away"], 170, pal("#3a3f4a", "#7a8294", "#70e0d0", leg="#2a2f38", glow="#80f0e0"),
  quad(6, 5, 11, 4, 6) + [part("earL", -2, 11, 6, 2, 3, 1, "accent", parent="head", role="sway"), part("earR", 2, 11, 6, 2, 3, 1, "accent", parent="head", role="sway", phase=1.0), part("ruff", 0, 7, 4, 7, 4, 3, "belly", parent="body", feat=("glow",))])
# 18 Cranberrow: cranberry badger
S("cranberrow", "Cranberrow", "GROVE", "UNCOMMON", (31, 60, 52, 44), "TERRITORIAL", "WALK", "A bog badger with a back of ripe cranberries. Digs burrows that flood politely and fills them with snacks.",
  ["sprout_ram", "seed_spit", "tangle_stomp", "bramble_hug", "bark_up"], 350, pal("#7a5a4a", "#e0c8b0", "#c4283e", leg="#5a3e30", berry="#d8304a"),
  quad(7, 5, 11, 3, 5) + [part("berryA", -2, 8, 2, 3, 3, 3, "berry", parent="body"), part("berryB", 2, 8, -1, 3, 3, 3, "berry", parent="body"), part("berryC", -1, 8, -4, 3, 3, 3, "berry", parent="body"), part("stripe", 0, 8, 4, 2, 1, 4, "belly", parent="head")])
# 19 Muckmaw: bog gator
S("muckmaw", "Muckmaw", "TIDE", "RARE", (36, 74, 60, 40), "AGGRESSIVE", "WALK", "A broad, patient gator that wears the bog like a coat. Its smile is an old family heirloom.",
  ["bubble_barge", "brine_bolt", "belly_wave", "wet_noodle", "kelp_cloak"], 60, pal("#4a5a32", "#c8c08a", "#8a8a3a", leg="#3a4a28", ridge="#6a7a3a"),
  quad(7, 4, 13, 2, 5, tail=False) + [part("snout", 0, 5, 12, 4, 3, 6, "body", parent="head", feat=("mouth",), off=(-2, 0, 0)), part("ridge", 0, 8, 0, 3, 2, 12, "ridge", parent="body"),
   part("tail1", 0, 3, -7, 4, 3, 7, "body", parent="body", role="wave", off=(-2, 0, -7)), part("tail2", 0, 3, -14, 3, 2, 6, "accent", parent="tail1", role="wave", phase=0.8, off=(-1.5, 0, -6))])
# 20 Weepwillow
S("weepwillow", "Weepwillow", "GROVE", "RARE", (32, 62, 54, 42), "PEACEFUL", "WALK", "A young willow that cries after every rain, from happiness. Whatever it shelters is calm by evening.",
  ["bramble_hug", "pollen_puff", "petal_storm", "leaf_whap", "photosynth_nap"], 110, pal("#6a4a32", "#9a7a52", "#7ab050", leg="#4a3222", frond="#8ac860"),
  biped(6, 8, 6, 4, 5) + [part("crown", 0, 18, 0, 10, 3, 10, "frond", parent="head", feat=("spots",))] + [limb(f"hang{i}", x, 19, z, 1, 8, 1, "frond", parent="crown", role="sway", phase=i * 0.8) for i, (x, z) in enumerate(((-4, -4), (4, -4), (-4, 4), (4, 4), (0, 4)))])
# 21 Boggle: bog goblin
S("boggle", "Boggle", "SHADE", "UNCOMMON", (24, 59, 40, 64), "CURIOUS", "WALK", "A hairy little bog goblin in a coat of duckweed. Swaps shiny pebbles for secrets and is bad at both.",
  ["gloom_grab", "dusk_spit", "boo_stomp", "sulk_slam", "dream_sip"], 140, pal("#4a5a3a", "#9ab070", "#2a3a22", leg="#3a4a2c", hair="#6a8a4a"),
  biped(6, 6, 5, 4, 6) + [part("hairTop", 0, 16, 0, 7, 2, 7, "hair", parent="head", role="sway"), part("earL", -4, 14, 0, 2, 3, 1, "body", parent="head", role="sway"), part("earR", 4, 14, 0, 2, 3, 1, "body", parent="head", role="sway", phase=1.1), part("nose", 0, 12, 4, 2, 2, 2, "belly", parent="head")])
# 22 Sallowander: glow salamander
S("sallowander", "Sallowander", "VENOM", "RARE", (27, 66, 44, 72), "SHY", "WALK", "A black salamander with glowing sallow spots. The brighter the spots, the less you should touch it.",
  ["tail_prick", "fever_gaze", "slime_stomp", "gooey_grab", "rubbery_hide"], 60, pal("#2a2a32", "#6a6a40", "#e8d84a", leg="#1e1e26", glow="#f8ea60"),
  quad(5, 4, 12, 3, 5) + [part("tail2", 0, 6, -12, 2, 3, 5, "accent", parent="tail", role="wave", phase=0.8, off=(-1, 0, -5)), part("spotA", 0, 7, 0, 3, 1, 3, "glow", parent="body"), part("spotB", 0, 7, -4, 3, 1, 3, "glow", parent="body")])
# 23 Lanternfin: bog anglerfish
S("lanternfin", "Lanternfin", "TIDE", "RARE", (29, 64, 42, 58), "TERRITORIAL", "FLOAT", "A bog anglerfish with a lure like a tiny marsh light. Hunts at dusk and then holds the lantern for its prey.",
  ["bubble_barge", "ink_blot", "whirlpool_waltz", "fin_flick", "tide_nap"], 170, pal("#3a4a5a", "#8aa0b0", "#5ad0c0", leg="#2a3644", glow="#9af0e0"),
  [part("body", 0, 4, 0, 9, 8, 11, "body", role="sway", feat=("belly", "spots")), part("jaw", 0, 3, 5, 7, 3, 4, "belly", parent="body", feat=("mouth",), off=(-3.5, 0, 0)),
   part("eyeL", -3, 9, 5, 2, 2, 2, "glow", parent="body", feat=("eyes",)), part("eyeR", 3, 9, 5, 2, 2, 2, "glow", parent="body", feat=("eyes",)),
   part("rod", 0, 12, 3, 1, 4, 1, "leg", parent="body", role="sway"), part("lure", 0, 16, 3, 3, 3, 3, "glow", parent="rod", role="sway", phase=0.7, feat=("glowface",)),
   part("tailfin", 0, 6, -7, 1, 6, 4, "accent", parent="body", role="wave", off=(-0.5, 0, -4)), part("finL", -5, 6, 1, 3, 1, 4, "accent", parent="body", role="legA", off=(-3, 0, -2)), part("finR", 5, 6, 1, 3, 1, 4, "accent", parent="body", role="legB", off=(0, 0, -2))])
# 24 Marshmare: marsh pony
S("marshmare", "Marshmare", "TIDE", "RARE", (33, 68, 50, 80), "NEUTRAL", "WALK", "A pony of grey pond-weed with a mane of rushes. Never sinks, and neither does anyone it lets ride along beside it.",
  ["dribble_dunk", "squirt", "drizzle_burst", "bubble_barge", "kelp_cloak"], 220, pal("#7a8a86", "#d0dcd6", "#4a8a6a", leg="#5a6a66", mane="#5aa07a"),
  quad(6, 5, 12, 4, 5) + [part("neck", 0, 9, 7, 3, 5, 3, "body", parent="body", off=(-1.5, 0, -1)), part("mane", 0, 10, 4, 2, 5, 4, "mane", parent="neck", role="sway"), part("tailMane", 0, 8, -7, 2, 4, 2, "mane", parent="body", role="wave", off=(-1, -3, -2))])


# ================= MEDIUM BOG MOUNTS (rideable quadrupeds, seat ~1.0-1.3 blocks: between the small ground mounts and the legendaries) =================
MOUNTS = set()
def M(*a): SP.append(a); MOUNTS.add(a[0])
def mq(bw, bh, bl, lh, hs): return quad(bw, bh, bl, lh, hs, legw=3)
M("mirestag", "Mirestag", "GROVE", "RARE", (44, 70, 58, 76), "PEACEFUL", "WALK", "A bog stag with antlers of living reed. Wades chest-deep without a ripple and carries its rider dry.",
  ["sprout_ram", "thorn_toss", "tangle_stomp", "leaf_whap", "bark_up"], 90, pal("#7a5a3a", "#d8c49a", "#6a9a3a", leg="#5a3e26", reed="#8ab04a"),
  mq(9, 8, 17, 9, 7) + [part("neck", 0, 14, 9, 4, 8, 4, "body", parent="body", off=(-2, 0, -1)), part("antL", -3, 24, 9, 1, 8, 1, "reed", parent="head", role="sway"), part("antR", 3, 24, 9, 1, 8, 1, "reed", parent="head", role="sway", phase=1.0), part("antM", 0, 25, 9, 1, 6, 1, "reed", parent="head", role="sway", phase=2.0)])
M("peatox", "Peatox", "STONE", "RARE", (56, 78, 74, 40), "PEACEFUL", "WALK", "A slow ox cut from black peat. Steams in the cold and is warm to lean on all winter.",
  ["rockslide_rush", "geode_lob", "quarry_quake", "grit_grind", "stoneface"], 40, pal("#4a3424", "#7a5a3c", "#5a8a3a", leg="#33241a", moss="#6aa84a", tusk="#d8c8a0"),
  mq(11, 9, 18, 8, 8) + [part("hump", 0, 17, 3, 7, 4, 7, "moss", parent="body"), part("tuskL", -3, 14, 13, 1, 1, 4, "tusk", parent="head"), part("tuskR", 3, 14, 13, 1, 1, 4, "tusk", parent="head")])
M("fenstrider", "Fenstrider", "TIDE", "RARE", (42, 66, 52, 92), "SHY", "WALK", "A long-legged marsh strider that crosses water without a splash. Its stride is a rhythm, and riders pick up the beat.",
  ["bubble_barge", "brine_bolt", "whirlpool_waltz", "fin_flick", "kelp_cloak"], 190, pal("#6a8a8a", "#d8e8e0", "#3a8a7a", leg="#4a6a6a", mane="#4aa090"),
  mq(8, 7, 16, 12, 6) + [part("neck", 0, 17, 8, 3, 8, 3, "body", parent="body", off=(-1.5, 0, -1)), part("mane", 0, 20, 4, 2, 6, 6, "mane", parent="body", role="sway"), part("tailMane", 0, 17, -9, 2, 6, 2, "mane", parent="body", role="wave", off=(-1, -5, -2))])
M("bogback", "Bogback", "GROVE", "RARE", (58, 64, 82, 28), "PEACEFUL", "WALK", "A tortoise as wide as a cart with a shell full of ferns. Never hurried, never lost, and happy to give lifts.",
  ["bramble_hug", "seed_spit", "tangle_stomp", "creeper_trip", "photosynth_nap"], 60, pal("#5a6a3a", "#c8c08a", "#3f8a3a", leg="#4a5a2e", shell="#3a4a2a", fern="#6ab050"),
  mq(11, 7, 17, 6, 6) + [part("shell", 0, 13, -1, 12, 4, 15, "shell", parent="body", feat=("bands",)), part("fernA", -3, 17, -3, 2, 5, 2, "fern", parent="shell", role="sway"), part("fernB", 3, 17, 1, 2, 4, 2, "fern", parent="shell", role="sway", phase=1.3), part("fernC", 0, 17, -6, 2, 5, 2, "fern", parent="shell", role="sway", phase=2.3)])
M("muckhide", "Muckhide", "TIDE", "RARE", (60, 72, 66, 34), "TERRITORIAL", "WALK", "A mud-coated hippo of the deep bog. Hides underwater and surfaces under riders who ask kindly.",
  ["dribble_dunk", "ink_blot", "belly_wave", "wet_noodle", "tide_nap"], 20, pal("#6a5a62", "#c0a8a8", "#8a6a70", leg="#54464e", mud="#4a3a30"),
  mq(12, 9, 18, 6, 8) + [part("mudCake", 0, 15, -2, 8, 2, 8, "mud", parent="body", feat=("spots",)), part("earL", -3, 15, 11, 2, 2, 1, "accent", parent="head", role="sway"), part("earR", 3, 15, 11, 2, 2, 1, "accent", parent="head", role="sway", phase=1.0)])
M("gloomwolf", "Gloomwolf", "SHADE", "RARE", (44, 76, 52, 88), "NEUTRAL", "WALK", "A big, quiet wolf of the moor. Its eyes light the way home and never the way in.",
  ["pounce_in_dark", "whisper_beam", "umbrage_spin", "gloom_grab", "wisp_away"], 170, pal("#2e333e", "#6a7488", "#70e0d0", leg="#22262e", glow="#80f0e0"),
  mq(8, 8, 17, 9, 7) + [part("earL", -2, 22, 9, 2, 4, 1, "accent", parent="head", role="sway"), part("earR", 2, 22, 9, 2, 4, 1, "accent", parent="head", role="sway", phase=1.0), part("ruff", 0, 12, 7, 9, 5, 4, "belly", parent="body", feat=("glow",))])
M("reedbuck", "Reedbuck", "GROVE", "RARE", (40, 64, 50, 94), "SHY", "WALK", "A pale antelope striped like reeds in the wind. Fast enough that a rider only needs to hold on.",
  ["sprout_ram", "pollen_puff", "petal_storm", "creeper_trip", "photosynth_nap"], 60, pal("#c8b070", "#f0e6c4", "#8a7a3a", leg="#a8924e", stripe="#6a5a2a"),
  mq(8, 7, 16, 11, 6) + [part("stripes", 0, 15, 0, 9, 1, 14, "stripe", parent="body", feat=("stripes",)), part("neck", 0, 15, 8, 3, 7, 3, "body", parent="body", off=(-1.5, 0, -1)), part("hornL", -2, 22, 8, 1, 7, 1, "stripe", parent="head", role="sway"), part("hornR", 2, 22, 8, 1, 7, 1, "stripe", parent="head", role="sway", phase=1.0)])
M("fenbison", "Fenbison", "GROVE", "EPIC", (62, 80, 70, 56), "NEUTRAL", "WALK", "A shaggy bison with a cattail mane and a calm that settles whole herds. Rare, and loyal once won.",
  ["sprout_ram", "sunbeam_sip", "tangle_stomp", "bramble_hug", "bark_up"], 120, pal("#5a4030", "#9a7a56", "#7a4a2a", leg="#43301f", mane="#6a5030", fluff="#8a5a30"),
  mq(11, 9, 18, 8, 8) + [part("hump", 0, 17, 5, 8, 5, 8, "mane", parent="body", feat=("spots",)), part("mane", 0, 13, 9, 9, 8, 3, "mane", parent="head", role="sway"), part("cattailA", -3, 22, 4, 1, 6, 1, "fluff", parent="hump", role="sway"), part("cattailB", 3, 22, 4, 1, 6, 1, "fluff", parent="hump", role="sway", phase=1.2)])
M("bogsnapper", "Bogsnapper", "TIDE", "EPIC", (60, 80, 68, 54), "AGGRESSIVE", "WALK", "A great gator, seat-broad and mud-green. Rides low and fast, and terrifies everything but its rider.",
  ["bubble_barge", "ink_blot", "belly_wave", "dribble_dunk", "tide_nap"], 60, pal("#3f5a30", "#c8c08a", "#8a8a3a", leg="#33482a", ridge="#6a7a3a"),
  mq(10, 8, 20, 6, 7) + [part("snout", 0, 9, 22, 5, 3, 7, "body", parent="head", feat=("mouth",), off=(-2.5, 0, 0)), part("ridge", 0, 14, -2, 3, 2, 16, "ridge", parent="body"),
   part("tailA", 0, 8, -10, 5, 5, 9, "body", parent="body", role="wave", off=(-2.5, 0, -9)), part("tailB", 0, 8, -19, 4, 3, 8, "accent", parent="tailA", role="wave", phase=0.8, off=(-2, 0, -8))])
M("sporeboar", "Sporeboar", "VENOM", "RARE", (46, 72, 56, 70), "TERRITORIAL", "WALK", "A boar with a mushroom garden down its spine. Charges first, apologises in spores.",
  ["pounce_and_pout", "barb_barrage", "pustule_pop", "tail_prick", "rubbery_hide"], 280, pal("#5a4a42", "#c8b49a", "#b8405e", leg="#43342d", cap="#c0405e", tusk="#e8dcc0"),
  mq(9, 8, 16, 7, 7) + [part("capA", -2, 15, 3, 5, 3, 5, "cap", parent="body", feat=("spots",)), part("capB", 2, 15, -3, 6, 3, 6, "cap", parent="body", feat=("spots",)), part("tuskL", -3, 11, 10, 1, 1, 3, "tusk", parent="head"), part("tuskR", 3, 11, 10, 1, 1, 3, "tusk", parent="head")])
M("wispmare", "Wispmare", "SHADE", "EPIC", (48, 74, 50, 92), "SHY", "WALK", "A pony of pale marsh-light. It shows riders the safe path and leaves the unsafe ones glowing.",
  ["sulk_slam", "whisper_beam", "lights_out", "pounce_in_dark", "dream_sip"], 150, pal("#8aa0a8", "#e0f0f0", "#6fd4b0", leg="#6a828a", glow="#b8ffe6", mane="#58d8b8"),
  mq(8, 7, 16, 11, 6) + [part("neck", 0, 15, 8, 3, 8, 3, "body", parent="body", off=(-1.5, 0, -1), feat=("glow",)), part("mane", 0, 18, 5, 2, 7, 5, "mane", parent="body", role="sway"), part("tailMane", 0, 15, -8, 2, 7, 2, "mane", parent="body", role="wave", off=(-1, -6, -2))])
M("mossmoose", "Mossmoose", "GROVE", "EPIC", (60, 76, 66, 60), "PEACEFUL", "WALK", "A moose with a garden for antlers. Birds nest there and riders are told to duck.",
  ["bramble_hug", "thorn_toss", "petal_storm", "sprout_ram", "photosynth_nap"], 80, pal("#5a4a38", "#a89270", "#4f8a3a", leg="#43372a", moss="#6aa84a"),
  mq(9, 9, 17, 11, 8) + [part("neck", 0, 17, 9, 4, 8, 4, "body", parent="body", off=(-2, 0, -1)), part("antA", -4, 26, 9, 5, 2, 2, "moss", parent="head", role="sway", off=(-5, 0, -1)), part("antB", 4, 26, 9, 5, 2, 2, "moss", parent="head", role="sway", phase=1.0, off=(0, 0, -1)), part("antTopL", -8, 28, 9, 2, 4, 2, "accent", parent="antA"), part("antTopR", 8, 28, 9, 2, 4, 2, "accent", parent="antB")])
M("gasbull", "Gasbull", "VENOM", "RARE", (54, 70, 60, 52), "NEUTRAL", "WALK", "A bull swollen with marsh gas, drifting a hand above the mud. Burps are loud, polite, and mildly flammable.",
  ["pounce_and_pout", "drool_dart", "gas_giggle", "gooey_grab", "sleep_it_off"], 250, pal("#8aa04a", "#d8e49a", "#5a7a2a", leg="#6a823a", glow="#c8f070", bulb="#d8e870"),
  mq(11, 9, 17, 7, 7) + [part("bladderA", -3, 16, 0, 4, 4, 4, "bulb", parent="body", role="sway", feat=("glow",)), part("bladderB", 3, 16, -4, 4, 4, 4, "bulb", parent="body", role="sway", phase=1.4, feat=("glow",))])
M("quagmule", "Quagmule", "STONE", "RARE", (52, 66, 70, 58), "PEACEFUL", "WALK", "A mule of packed bog-clay, patient and heavy-footed. Carries anything and complains about none of it.",
  ["pebble_punch", "dust_cough", "tremor_tap", "rockslide_rush", "moss_over"], 50, pal("#7a6a4a", "#b8a47a", "#5a8a3a", leg="#5a4c34", moss="#6aa84a"),
  mq(9, 8, 17, 9, 7) + [part("neck", 0, 14, 9, 4, 7, 4, "body", parent="body", off=(-2, 0, -1)), part("earL", -2, 21, 8, 1, 6, 2, "accent", parent="head", role="sway"), part("earR", 2, 21, 8, 1, 6, 2, "accent", parent="head", role="sway", phase=1.0), part("mossBack", 0, 17, 0, 6, 1, 8, "moss", parent="body")])
M("salamount", "Salamount", "VENOM", "RARE", (46, 72, 54, 72), "SHY", "WALK", "A black salamander big enough to ride, with glowing spots down its back. Warm to the touch, venom permitting.",
  ["tail_prick", "fever_gaze", "slime_stomp", "nibble_nip", "rubbery_hide"], 60, pal("#2a2a32", "#6a6a40", "#e8d84a", leg="#1e1e26", glow="#f8ea60"),
  mq(9, 8, 18, 7, 7) + [part("tail2", 0, 10, -19, 3, 4, 8, "accent", parent="tail", role="wave", phase=0.8, off=(-1.5, 0, -8)), part("spotA", 0, 15, 4, 4, 1, 4, "glow", parent="body", feat=("glow",)), part("spotB", 0, 15, -3, 4, 1, 4, "glow", parent="body", feat=("glow",))])
M("dredgemare", "Dredgemare", "TIDE", "RARE", (50, 68, 60, 82), "NEUTRAL", "WALK", "A draught-horse of grey pond-mud, strong as a lock gate. Never tires, and sheds pondweed wherever it stands.",
  ["fin_flick", "squirt", "drizzle_burst", "bubble_barge", "tide_nap"], 210, pal("#6a7a78", "#c0ccc6", "#4a8a6a", leg="#52625f", mane="#5aa07a"),
  mq(10, 8, 18, 9, 7) + [part("neck", 0, 14, 9, 4, 8, 4, "body", parent="body", off=(-2, 0, -1)), part("mane", 0, 18, 6, 2, 7, 5, "mane", parent="body", role="sway"), part("tailMane", 0, 15, -9, 2, 6, 2, "mane", parent="body", role="wave", off=(-1, -5, -2))])

# ---- validation + generation ----
def die(m): print("PROBLEM:", m); sys.exit(1)
RES = os.path.join(ROOT, "src/main/resources/assets/mythlings"); JAVA = os.path.join(ROOT, "src/main/java/dev/mythlings/core/Species.java")
java = open(JAVA).read()
existing = dict(re.findall(r'add\("(\w+)",\s*"([^"]+)"', java))
block0 = java.find("private static void roster13()")
if block0 >= 0: existing = {k: v for k, v in existing.items() if k not in {s[0] for s in SP}}
names = set(existing.values()) | {x for x in ()}
ids = set(existing); kits = set(re.findall(r'"\s*,\s*((?:"[a-z_]+"(?:,\s*)?)+)\);', java)) if False else set()
SEATS = {}
seen_kits = set(tuple(re.findall(r'"([a-z_]+)"', m)) for m in re.findall(r'\",\s*((?:"[a-z_]+"(?:,\s*)?){4,7})\);', re.sub(r'    // <bog-roster:26\.2>.*?// </bog-roster:26\.2>\n', '', java, flags=re.S))); lines = []; langs = {}
os.makedirs(f"{RES}/mythling_models", exist_ok=True); os.makedirs(f"{RES}/textures/entity", exist_ok=True)
for (sid, name, mt, rar, (hp, atk, de, spd), tm, ms, blurb, kit, shift, palette, parts) in SP:
    if sid in ids: die(f"id clash {sid}")
    if name in names: die(f"name clash {name}")
    if any(name.lower().endswith(b) for b in ("fang", "paw", "horn", "wing", "claw")): die(f"banned suffix {name}")
    if len(blurb) <= 10: die(f"blurb {sid}")
    ids.add(sid); names.add(name)
    kinds = [KIND[k] for k in kit]; att = [k for k in kinds if k in "MRA"]; sup = [k for k in kinds if k in "GH"]
    if len(att) != 4 or len(sup) > 2 or len(set(kinds)) < 3: die(f"kit shape {sid} {kinds}")
    if tuple(kit) in seen_kits: die(f"dup kit {sid}")
    seen_kits.add(tuple(kit))
    if hp + atk + de + spd > 300: die(f"stat total {sid}")
    # re-index: parents must be listed before children
    nm = [p["name"] for p in parts]
    if len(set(nm)) != len(nm): die(f"dup part names {sid}")
    done = set()
    for p in parts:
        if p["parent"] and p["parent"] not in done: die(f"{sid}: {p['name']} parent {p['parent']} missing/after")
        if p["col"] not in palette: die(f"{sid}: colour {p['col']}")
        done.add(p["name"])
        p["box"] = [round(b, 2) for b in p["box"]]
        for i in (3, 4, 5): p["box"][i] = int(round(p["box"][i]))
    top = max(p["at"][1] + p["box"][1] + p["box"][4] for p in parts)
    h = round(top / 16, 1)
    bodies = [q for q in parts if q["role"] is None and not q["name"].startswith(("arm", "hand"))]
    legs = [q for q in parts if q["role"] in ("legA", "legB")]
    body = max(bodies, key=lambda q: q["box"][3] * q["box"][4] * q["box"][5], default=None)
    zs = [q["at"][2] for q in legs]
    quadp = body is not None and len(legs) >= 4 and (max(zs) - min(zs)) >= 5 and body["box"][5] >= body["box"][3] * 0.9 and body["box"][5] >= 12
    sy = (body["at"][1] + body["box"][1] + body["box"][4]) / 16.0 if body else 0
    sz = (body["at"][2] + body["box"][2] + body["box"][5] / 2.0) / 16.0 - 0.04 * body["box"][5] / 16.0 if body else 0
    auto_mount = quadp and h >= 0.95 and sy >= 0.5
    if sid in MOUNTS:
        if not auto_mount: die(f"{sid} is meant to be a mount but fails the mount rule (quad={quadp} h={h} seat={sy:.2f})")
        SEATS[sid] = (round(sy, 3), round(sz, 3))
    elif auto_mount: die(f"{sid} would be picked up as a mount by tools/mounts.py but is not in MOUNTS")
    ext = sorted(max(abs(p["at"][0] + p["box"][0]), abs(p["at"][0] + p["box"][0] + p["box"][3])) for p in parts)
    zz = sorted(max(abs(p["at"][2] + p["box"][2]), abs(p["at"][2] + p["box"][2] + p["box"][5])) for p in parts)
    w = round(max(0.5, min(1.2, 2 * max(ext[int(len(ext) * .85) - 1], zz[int(len(zz) * .85) - 1]) / 16)), 1)
    spec = dict(tex=64, shift=shift, palette=palette, parts=parts, shiny_override={}, legendary=False)
    used = None
    for tex in (64, 128):
        spec["tex"] = tex
        try: used = pack(parts, tex); break
        except SystemExit: continue
    if used is None: die(f"texture overflow {sid}")
    for shiny in (False, True): paint(sid, spec, shiny).save(f"{RES}/textures/entity/{sid}{'_shiny' if shiny else ''}.png")
    json.dump(dict(texW=spec["tex"], texH=spec["tex"], parts=[dict(name=p["name"], parent=p["parent"], role=p["role"], at=p["at"], box=[float(b) if i < 3 else int(b) for i, b in enumerate(p["box"])], rot=p["rot"], uv=p["uv"], phase=p["phase"]) for p in parts]),
              open(f"{RES}/mythling_models/{sid}.json", "w"), indent=1)
    langs[f"entity.mythlings.{sid}"] = name
    ks = ", ".join(f'"{k}"' for k in kit)
    lines.append((sid, f'        add("{sid}", "{name}", MythType.{mt}, Rarity.{rar}, {hp}, {atk}, {de}, {spd}, {w}f, {h}f, Temperament.{tm}, MoveStyle.{ms},\n            "{blurb}", {ks});'))
    print(f"{sid:12s} parts={len(parts):2d} tex={spec['tex']} h={h} w={w} total={hp+atk+de+spd}")

# Species.java: roster13() lives AFTER the generated markers so a regenerate cannot wipe it
def meth(n, ls): return f"    private static void roster{n}() {{\n" + "\n".join(t for i, t in ls) + "\n    }\n"
method = "    // <bog-roster:26.2>\n" + meth(13, [x for x in lines if x[0] not in MOUNTS]) + meth(14, [x for x in lines if x[0] in MOUNTS]) + "    // </bog-roster:26.2>\n"
java = re.sub(r"    // <bog-roster:26\.2>.*?// </bog-roster:26\.2>\n", "", java, flags=re.S)
java = re.sub(r"        roster1[34]\(\);\n", "", java)
java = java.replace("    // </generated:species-calls>\n", "    // </generated:species-calls>\n        roster13();\n        roster14();\n", 1)
java = java.replace("    // </generated:species-methods>\n", "    // </generated:species-methods>\n" + method, 1)
if "private static void roster14()" not in java: die("could not place roster13/14 (marker missing)")
open(JAVA, "w").write(java)
lp = f"{RES}/lang/en_us.json"; lang = json.load(open(lp)); lang.update(langs)
json.dump(lang, open(lp, "w"), indent=2); open(lp, "a").write("\n")
print(f"\nOK: {len(SP)} bog species, {len(SP) * 2} textures")

# MountSeats.java: add/refresh the new rows (same format and sort order as tools/mounts.py writes)
MS = os.path.join(ROOT, "src/main/java/dev/mythlings/core/MountSeats.java"); t = open(MS).read()
rows = {m.group(1): m.group(0) for m in re.finditer(r'        TABLE\.put\("(\w+)".*\n', t)}
for sid, (sy, sz) in SEATS.items(): rows[sid] = '        TABLE.put("%s", new Seat(Mounts.Kind.GROUND, %s, %s));\n' % (sid, sy, sz)
head = t[:t.index("        TABLE.put(")]; tail = "    }\n}\n"
open(MS, "w").write(head + "".join(rows[k] for k in sorted(rows)) + tail)
print(len(SEATS), "mounts registered in MountSeats; table now", len(rows))
