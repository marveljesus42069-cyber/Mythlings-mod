#!/usr/bin/env python3
"""Wild roster 2 (26.2 add-on): 60 small/medium Mythlings, 5 per type.
Standalone: reuses the DSL + painter of gen_assets.py, writes ONLY the new species.
Run from the repo root:  python3 tools/roster_wild2.py      (idempotent)
Writes: mythling_models/<id>.json, textures/entity/<id>[_shiny].png, lang entries, and the roster15() block in Species.java.
Hitbox height is derived from the model so the gen_assets height check always passes."""
import json, os, re, sys
HERE = os.path.dirname(os.path.abspath(__file__)); ROOT = os.path.dirname(HERE)
src = open(os.path.join(HERE, "gen_assets.py")).read()
# gen_assets imports the old roster modules at load time; keep only the DSL and the painter.
a = src.index("import legendaries\n"); b = src.index("FACE_SHADE = ")
ns = {"__name__": "gen_assets_lite", "__file__": os.path.join(HERE, "gen_assets.py")}
exec(compile(src[:a] + src[b:src.index("# ---------------------------------------------------------------- validation + preview")], "gen_assets_lite", "exec"), ns)
part, limb, pack, paint = ns["part"], ns["limb"], ns["pack"], ns["paint_species"]

# ---- move kinds: derived from Ability.java ----
KIND = {}; POOL = {}
_t = open(os.path.join(ROOT, "src/main/java/dev/mythlings/core/Ability.java")).read()
for m in re.finditer(r'(melee|ranged)\("(\w+)",\s*"[^"]*",\s*MythType\.(\w+),\s*(\d+)', _t):
    KIND[m.group(2)] = "M" if m.group(1) == "melee" else "R"; POOL.setdefault((m.group(3), KIND[m.group(2)]), []).append((m.group(2), int(m.group(4))))
for m in re.finditer(r'new Ability\("(\w+)",\s*"[^"]*",\s*MythType\.(\w+),\s*AbilityKind\.(\w+),\s*(\d+)', _t):
    k = {"MELEE": "M", "RANGED": "R", "AREA": "A", "SELF_GUARD": "G", "HEAL": "H"}[m.group(3)]
    KIND[m.group(1)] = k; POOL.setdefault((m.group(2), k), []).append((m.group(1), int(m.group(4))))
_aa = open(os.path.join(ROOT, "src/main/java/dev/mythlings/core/AbilityAnims.java")).read()
STYLE = {}
for m in re.finditer(r'm\(AnimStyle\.(\w+),((?:\s*"\w+",?)+)\);', _aa):
    for i in re.findall(r'"(\w+)"', m.group(2)): STYLE[i] = m.group(1)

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

# ================= WILD ROSTER 2: compact spec table, kits/stats generated deterministically =================
import random as _r, hashlib
MOUNTS = set()
_existing_j = open(os.path.join(ROOT, "src/main/java/dev/mythlings/core/Species.java")).read()
_sig_used = set()
def _sigs_of_existing():
    out = set()
    for m in re.finditer(r'",\s*((?:"[a-z_]+"(?:,\s*)?){4,7})\);', re.sub(r'    // <wild2-roster:26\.2>.*?// </wild2-roster:26\.2>\n', '', _existing_j, flags=re.S)):
        out.add(tuple(STYLE.get(i, "?") for i in re.findall(r'"([a-z_]+)"', m.group(1))))
    return out
_sig_used = _sigs_of_existing()

def top_of(P, n="head"):
    h = next((p for p in P if p["name"] == n), None) or next(p for p in P if p["name"] == "body"); return h["at"][0], h["at"][1] + h["box"][1] + h["box"][4], h["at"][2] + h["box"][2] + h["box"][5] / 2, h["box"][3], h["box"][5]
PH = "head"
def d_crest(P):
    x, y, z, w, d = top_of(P); P.append(part("crest", 0, y, z, 2, 3, max(2, d - 1), "accent", parent=PH, role="sway"))
def d_horns(P):
    x, y, z, w, d = top_of(P)
    P += [part("hornL", -w / 3, y, z, 1, 3, 1, "accent", parent=PH), part("hornR", w / 3, y, z, 1, 3, 1, "accent", parent=PH)]
def d_ears(P):
    x, y, z, w, d = top_of(P)
    P += [part("earL", -w / 3, y, z, 2, 3, 1, "accent", parent=PH, role="sway"), part("earR", w / 3, y, z, 2, 3, 1, "accent", parent=PH, role="sway", phase=1.0)]
def _body(P): return next(p for p in P if p["name"] == "body")
def d_wings(P):
    b = _body(P); y = b["at"][1] + b["box"][1] + b["box"][4] * 0.5; w = b["box"][3]
    P += [part("wingL", -w / 2 - 2, y, 0, 4, 1, 5, "accent", parent="body", role="sway", off=(-3, 0, -2.5)), part("wingR", w / 2 + 2, y, 0, 4, 1, 5, "accent", parent="body", role="sway", phase=1.0, off=(-1, 0, -2.5))]
def d_tail(P):
    if any(p["name"] == "tail" for p in P): return
    b = _body(P); P.append(part("tail", 0, b["at"][1] + b["box"][4] * 0.4, b["at"][2] - b["box"][5] / 2, 2, 2, 5, "accent", parent="body", role="wave", off=(-1, 0, -5)))
def d_shell(P):
    b = _body(P); P.append(part("shell", 0, b["at"][1] + b["box"][4], 0, b["box"][3] + 1, 3, b["box"][5] + 1, "accent", parent="body", feat=("spots",), off=(-(b["box"][3] + 1) / 2, 0, -(b["box"][5] + 1) / 2)))
def d_spikes(P):
    b = _body(P); y = b["at"][1] + b["box"][4]; n = 3; l = b["box"][5]
    for i in range(n): P.append(part(f"spike{i}", 0, y, (i - 1) * (l / 3), 2, 2, 2, "accent", parent="body"))
def d_antennae(P):
    x, y, z, w, d = top_of(P)
    P += [part("antL", -w / 3, y, z, 1, 4, 1, "accent", parent=PH, role="sway"), part("antR", w / 3, y, z, 1, 4, 1, "accent", parent=PH, role="sway", phase=1.0)]
def d_halo(P):
    x, y, z, w, d = top_of(P); P.append(part("halo", 0, y + 1, z, 5, 1, 5, "accent", parent=PH, role="sway", feat=("glow",), off=(-2.5, 0, -2.5)))
def d_none(P): pass
DECO = dict(crest=d_crest, horns=d_horns, ears=d_ears, wings=d_wings, tail=d_tail, shell=d_shell, spikes=d_spikes, antennae=d_antennae, halo=d_halo, none=d_none)

def build(plan, deco):
    k, *a = plan
    P = {"Q": lambda: quad(*a, legw=2), "B": lambda: biped(*a), "F": lambda: floater(*a), "S": lambda: serpent(*a), "X": lambda: bug6(*a)}[k]()
    global PH
    PH = "head" if any(p["name"] == "head" for p in P) else "body"
    for dd in deco.split("+"):
        if k == "S" and dd in ("wings", "shell", "spikes", "tail"): continue
        DECO[dd](P)
    return P

def make_kit(sid, mt, rar):
    rng = _r.Random(sid)
    for attempt in range(400):
        def pick(kind, own=True):
            c = [m for m, p in POOL.get((mt, kind), []) if p <= (60 if rar == "COMMON" else 72 if rar == "UNCOMMON" else 85)]
            return rng.choice(c) if c else None
        atk = []
        shape = rng.choice([("M", "M", "R", "A"), ("M", "R", "R", "A"), ("M", "M", "R", "R"), ("M", "R", "A", "A"), ("M", "M", "M", "R")])
        for kd in shape:
            m = pick(kd)
            if m and m not in atk: atk.append(m)
        if len(atk) != 4: continue
        sup = pick(rng.choice("GH"))
        if not sup: continue
        kit = atk + [sup]
        sig = tuple(STYLE.get(i, "?") for i in kit)
        if "?" in sig or any(x in ("DECREE", "CATACLYSM", "BASTION", "REVERIE") for x in sig) or sig in _sig_used or len(set(KIND[i] for i in kit)) < 3: continue
        _sig_used.add(sig); return kit
    die(f"no kit for {sid}")

import colorsys
SHO = {}
def _tint(hx, dh):
    r, g, b = (int(hx[i:i + 2], 16) / 255 for i in (1, 3, 5)); h, l, sa = colorsys.rgb_to_hls(r, g, b)
    sa = max(sa, 0.5); h = (h + dh) % 1.0; l = min(0.8, max(0.3, l))
    return "#%02x%02x%02x" % tuple(int(c * 255) for c in colorsys.hls_to_rgb(h, l, sa))
TEMPS = ["PEACEFUL", "CURIOUS", "SHY", "NEUTRAL", "TERRITORIAL", "AGGRESSIVE"]
def W(sid, name, mt, rar, plan, deco, body, belly, accent, blurb, ms=None, tm=None):
    rng = _r.Random("st" + sid)
    tot = dict(COMMON=rng.randint(150, 185), UNCOMMON=rng.randint(205, 235), RARE=rng.randint(245, 275))[rar]
    w = [rng.uniform(.8, 1.6) for _ in range(4)]; s = sum(w); st = [max(14, int(tot * x / s)) for x in w]
    st[0] = max(st[0], 20)
    while sum(st) > tot: st[st.index(max(st))] -= 1
    k = plan[0]; ms = ms or {"F": "FLOAT", "S": "WADDLE", "X": "SCUTTLE", "B": rng.choice(["WADDLE", "HOP", "WALK"]), "Q": rng.choice(["WALK", "HOP", "WADDLE", "SCUTTLE"])}[k]
    tm = tm or rng.choice(TEMPS)
    leg = "#%02x%02x%02x" % tuple(max(0, int(int(accent[i:i + 2], 16) * .75)) for i in (1, 3, 5))
    SHO[sid] = dict(body=_tint(body, 0.42), belly=_tint(belly, 0.42), accent=_tint(accent, 0.30), leg=_tint(leg, 0.30), glow=_tint(accent, 0.30))
    S(sid, name, mt, rar, tuple(st), tm, ms, blurb, make_kit(sid, mt, rar), rng.randint(40, 200),
      pal(body, belly, accent, leg=leg, glow=accent), build(plan, deco))

# ---- FLAME ----
W("cindrill", "Cindrill", "FLAME", "COMMON", ("B", 5, 6, 4, 3, 5), "crest", "#c8553a", "#f0b878", "#ffb02e", "A knee-high ember imp that drills holes in firewood and sits in them. Warm company, hot temper.")
W("embermoth", "Embermoth", "FLAME", "COMMON", ("F", 5, 4, 4, 6, 2, 4), "wings", "#a8442a", "#f6c27a", "#ff8a2a", "A moth that eats lantern light and glows brighter for it. Drawn to campfires, and sorry about the singed hats.")
W("hearthhog", "Hearthhog", "FLAME", "COMMON", ("Q", 7, 6, 10, 3, 5), "spikes", "#8a4a32", "#e8b080", "#ff9a3a", "A hedgehog whose spines glow like coals. Rolls up beside hearths and keeps whole houses warm.")
W("soothen", "Soothen", "FLAME", "UNCOMMON", ("S", 5, 4, 3, 3, 3, 4), "crest", "#b83a2a", "#f2b05a", "#ffd24a", "A smouldering serpent that leaves a trail of warm stones. Calm unless you step on the tail.")
W("pyrelet", "Pyrelet", "FLAME", "RARE", ("B", 6, 7, 4, 4, 6), "horns+tail", "#7a2a1e", "#e07a3a", "#ffc83a", "A candle-bright sprite with a tail of living flame. Brave to the point of silliness, bright to the point of blinding.")
# ---- FROST ----
W("rimeling", "Rimeling", "FROST", "COMMON", ("B", 5, 6, 4, 3, 5), "ears", "#9ac8e8", "#e8f6ff", "#5aa0d8", "A frost-furred little sprite that draws patterns on windows overnight. Shy until you admire them.")
W("snowtuft", "Snowtuft", "FROST", "COMMON", ("Q", 7, 6, 10, 3, 5), "tail+ears", "#d8ecf6", "#ffffff", "#8ab8d8", "A round white fluffball with ember-cold eyes. Vanishes in drifts and reappears in your lap.")
W("icicrab", "Icicrab", "FROST", "COMMON", ("X", 8, 5, 8, 3, 5), "spikes", "#7ab0d0", "#d8eef8", "#4a88b8", "A crab of blue ice that clacks when it is happy and cracks when it is cross.")
W("flurrow", "Flurrow", "FROST", "UNCOMMON", ("F", 6, 5, 5, 6, 3, 5), "none", "#b8d8f0", "#f0faff", "#7aa8e0", "A flurry that got ideas about being a pet. Follows travellers through cold biomes, quietly snowing on them.")
W("glaceling", "Glaceling", "FROST", "RARE", ("B", 6, 7, 4, 4, 6), "crest+tail", "#6aa0c8", "#cfe8f6", "#3a78b0", "A glacier's idle thought, walking on two legs. Slow to anger, impossible to melt.")
# ---- SPARK ----
W("zippet", "Zippet", "SPARK", "COMMON", ("Q", 6, 5, 9, 4, 5), "tail+ears", "#e8c83a", "#fff2a0", "#ff9a1a", "A yellow streak with static in its fur. Moves in zigzags and apologises in sparks.")
W("voltick", "Voltick", "SPARK", "COMMON", ("X", 7, 4, 7, 3, 5), "antennae", "#4a5a8a", "#a8b8e8", "#ffe84a", "A beetle that charges up on thunderstorms. Rubbing its shell gives a mild, friendly shock.")
W("crackleaf", "Crackleaf", "SPARK", "COMMON", ("F", 5, 4, 4, 6, 2, 4), "antennae", "#6aa84a", "#d8f0a0", "#ffe040", "A leaf that crackles with storm-light. Collects lightning's loose change.")
W("fizzbat", "Fizzbat", "SPARK", "UNCOMMON", ("F", 6, 4, 4, 7, 3, 4), "wings+ears", "#3a3a6a", "#8a8ae0", "#6af0ff", "A bat that hunts by echo and crackle. Hangs in thunderheads and chirps in tune.")
W("staticub", "Staticub", "SPARK", "RARE", ("Q", 8, 7, 11, 4, 6), "horns+tail", "#d89a3a", "#ffe6a0", "#7ad8ff", "A cub with a permanent bad-hair day. Its fur stands on end in thunder and sparks when hugged.")
# ---- GEAR ----
W("cogwhirl", "Cogwhirl", "GEAR", "COMMON", ("B", 5, 6, 4, 3, 5), "none", "#8a8a90", "#c8c8d0", "#d8a83a", "A tin sprite with a spinning cog for a heart. Hums when it is thinking, rattles when it is not.")
W("rivetoad", "Rivetoad", "GEAR", "COMMON", ("Q", 7, 5, 9, 3, 5), "spikes", "#6a7a6a", "#b8c8b0", "#c8a05a", "A riveted brass toad that hops in neat one-two-threes. Croaks like a rusty hinge.")
W("springtail", "Springtail", "GEAR", "COMMON", ("S", 5, 4, 3, 3, 3, 4), "none", "#a8a890", "#e0e0c8", "#e8c040", "A coil of spring steel with a head. Boing is its favourite word, and also its attack.")
W("pistoncle", "Pistoncle", "GEAR", "UNCOMMON", ("B", 6, 7, 4, 4, 6), "horns", "#7a7a88", "#b8b8c8", "#e86a3a", "A piston-armed tinker that punches at the rhythm of a steam whistle.")
W("tinkerbug", "Tinkerbug", "GEAR", "RARE", ("X", 8, 5, 8, 3, 5), "antennae+wings", "#9a8a5a", "#d8c890", "#5ac8d8", "A beetle that fixes things whether you asked or not. Leaves a trail of tiny screws.")
# ---- RADIANT ----
W("glimmerow", "Glimmerow", "RADIANT", "COMMON", ("F", 5, 4, 4, 6, 2, 4), "halo", "#f0e8a0", "#fffbe0", "#ffd84a", "A glimmer that learned to hover. Brightens when it is praised and dims when it is stared at.")
W("haloat", "Haloat", "RADIANT", "COMMON", ("Q", 7, 5, 9, 3, 5), "halo+tail", "#f6e8c8", "#ffffff", "#ffc84a", "A cat with a halo and a very poor sense of moral duty.")
W("lumenette", "Lumenette", "RADIANT", "COMMON", ("B", 5, 6, 4, 3, 5), "halo", "#fff0b8", "#fffff0", "#ffb84a", "A tiny lamp-keeper who tends other creatures' glows. Sleeps in the daylight.")
W("gleamhog", "Gleamhog", "RADIANT", "UNCOMMON", ("Q", 7, 6, 10, 3, 5), "spikes", "#e8d89a", "#fff6d0", "#ffd24a", "A hedgehog of sunstone quills. Shines when it is happy and flashes when it is not.")
W("twinklet", "Twinklet", "RADIANT", "RARE", ("F", 6, 5, 5, 6, 3, 5), "halo", "#c8b8f0", "#f4eeff", "#ffe27a", "A star that fell small and decided to stay. Twinkles in morse code, mostly about snacks.")
# ---- SHADE ----
W("vesperling", "Vesperling", "SHADE", "COMMON", ("F", 5, 4, 4, 6, 2, 4), "ears", "#4a3a6a", "#8a7ab8", "#c8a0ff", "A scrap of dusk that drifted loose. Hides under beds and is very sorry.")
W("gloomkin", "Gloomkin", "SHADE", "COMMON", ("B", 5, 6, 4, 3, 5), "horns", "#3a3050", "#6a5a8a", "#a888d8", "A sulky little shadow with an enormous hood. Not scary, only moody.")
W("murkitten", "Murkitten", "SHADE", "COMMON", ("Q", 6, 5, 9, 3, 5), "tail+ears", "#2a2840", "#5a5878", "#b898f0", "A kitten made of ink and bad intentions, mostly towards socks.")
W("umbrawl", "Umbrawl", "SHADE", "UNCOMMON", ("Q", 8, 6, 11, 4, 6), "spikes+ears", "#3a3a4a", "#6a6a82", "#e8a0ff", "A shadow wolf-cub that slinks along the edges of torchlight. Growls politely.")
W("nightnib", "Nightnib", "SHADE", "RARE", ("X", 8, 5, 8, 3, 5), "antennae", "#2a2238", "#5a4a78", "#d070ff", "A nibbling night-bug that eats leftover shadows. Grows when it finds a good dark corner.")
# ---- STONE ----
W("pebblin", "Pebblin", "STONE", "COMMON", ("B", 5, 6, 4, 3, 5), "none", "#8a8a8a", "#b8b8b8", "#6a8a5a", "A pebble with limbs and opinions. Always insists it is a boulder.")
W("cragnip", "Cragnip", "STONE", "COMMON", ("Q", 7, 6, 10, 3, 5), "spikes", "#7a7268", "#a89e90", "#5a8a4a", "A mountain-goat pup of grey granite. Pops up on ledges you swear were empty.")
W("boulderkin", "Boulderkin", "STONE", "COMMON", ("B", 6, 7, 4, 4, 6), "shell", "#6a6a70", "#9a9aa4", "#a88a5a", "A little boulder-person that rolls downhill on purpose.")
W("gritmite", "Gritmite", "STONE", "UNCOMMON", ("X", 8, 5, 8, 3, 5), "spikes", "#8a7a5a", "#c0b48a", "#5a4a3a", "A stone mite with a crust of sand. Digs into walls and lives there fondly.")
W("slatesnail", "Slatesnail", "STONE", "RARE", ("Q", 8, 6, 11, 3, 5), "shell", "#5a6068", "#8a9098", "#c8a85a", "A slow slate-grey snail that carries a whole cliff on its back. Loves rain, hates being hurried.")
# ---- GALE ----
W("zephling", "Zephling", "GALE", "COMMON", ("F", 5, 4, 4, 6, 2, 4), "wings", "#a8d8e8", "#e8f8ff", "#7ac0e0", "A breeze with a little face. Carries seeds, gossip, and the smell of rain.")
W("gustrel", "Gustrel", "GALE", "COMMON", ("F", 6, 4, 4, 7, 3, 4), "wings+crest", "#c8d8c8", "#f0f8f0", "#8ac0a8", "A small gull of storm-grey feathers. Rides gusts as if they were stairs.")
W("cirrup", "Cirrup", "GALE", "COMMON", ("B", 5, 6, 4, 3, 5), "wings", "#d8e8f0", "#ffffff", "#9ac8e8", "A cloud-wisp biped that hums at high altitude. Drifts lower for biscuits.")
W("drafton", "Drafton", "GALE", "UNCOMMON", ("Q", 7, 5, 10, 3, 5), "tail+wings", "#b8c8d8", "#e8f0f8", "#6aa8d8", "A quick draft of a dog. Never quite stops moving, even asleep.")
W("breezelet", "Breezelet", "GALE", "RARE", ("F", 6, 5, 5, 6, 3, 5), "halo", "#e0f0f8", "#ffffff", "#8ad8e8", "A breeze that has got itself a halo of seeds. Gentle, but very hard to keep in a pen.")
# ---- TIDE ----
W("puddlop", "Puddlop", "TIDE", "COMMON", ("Q", 7, 5, 9, 3, 5), "tail", "#5aa0d8", "#b8e0f6", "#3a78c0", "A small blue puddle-hound that leaves wet paw prints and plays fetch with itself.")
W("saltwhisk", "Saltwhisk", "TIDE", "COMMON", ("S", 5, 4, 3, 3, 3, 4), "crest", "#4a98b8", "#a8e0e8", "#2a6888", "A briny eel-cub that sulks in rain barrels. Surprisingly good at hide and seek.")
W("kelpkin", "Kelpkin", "TIDE", "COMMON", ("B", 5, 6, 4, 3, 5), "crest", "#3a8a6a", "#98d8b8", "#2a6a4a", "A knotted little kelp-person that squelches. Smells of sea, hugs like a sea breeze.")
W("tidebug", "Tidebug", "TIDE", "UNCOMMON", ("X", 8, 5, 8, 3, 5), "antennae", "#5a98a8", "#c0e4ea", "#3a6a88", "A bug that lives on tidelines and rides every wave back in.")
W("splashkin", "Splashkin", "TIDE", "RARE", ("F", 6, 5, 5, 6, 3, 5), "none", "#6ab8e8", "#d8f4ff", "#2a88c8", "A splash that never fell down. Drifts after rivers, chuckling at boats.")
# ---- GROVE ----
W("sproutle", "Sproutle", "GROVE", "COMMON", ("B", 5, 6, 4, 3, 5), "crest", "#7ac85a", "#d8f2a8", "#4a9a3a", "A little sprout that follows sunbeams across the floor and is sad at sunset.")
W("mossnout", "Mossnout", "GROVE", "COMMON", ("Q", 7, 6, 10, 3, 5), "tail", "#6a9a4a", "#c8e0a0", "#4a7a3a", "A snuffling creature with a moss-green nose. Roots through leaf litter looking for company.")
W("fernlet", "Fernlet", "GROVE", "COMMON", ("F", 5, 4, 4, 6, 2, 4), "crest", "#5aa05a", "#c8f0b0", "#3a8040", "A fern that drifts on a stem of air. Unfurls when it is happy.")
W("bramblet", "Bramblet", "GROVE", "UNCOMMON", ("Q", 7, 6, 10, 3, 5), "spikes", "#6a4a3a", "#a88a6a", "#4a9a3a", "A thorny little scrap that hugs by accident and apologises by blooming.")
W("petalpup", "Petalpup", "GROVE", "RARE", ("Q", 8, 6, 11, 4, 6), "crest+tail", "#f0a8c8", "#fff0f6", "#e86a98", "A pup in a coat of petals. Smells like spring and sheds on everyone's coat.")
# ---- VENOM ----
W("sporelet", "Sporelet", "VENOM", "COMMON", ("B", 5, 6, 4, 3, 5), "crest", "#8a5a9a", "#d8b0e0", "#b858d8", "A mushroom-capped sprite that puffs when startled. The puffs are mostly polite.")
W("toxling", "Toxling", "VENOM", "COMMON", ("Q", 6, 5, 9, 3, 5), "spikes", "#7a9a3a", "#d0e8a0", "#a8d83a", "A bright green toxin-toad. Brightly warns, rarely bites.")
W("stingnip", "Stingnip", "VENOM", "COMMON", ("X", 7, 4, 7, 3, 5), "spikes", "#c8b83a", "#f0e8a0", "#3a3a28", "A stripy nibbler. Its sting is small, but its opinions are not.")
W("gooplet", "Gooplet", "VENOM", "UNCOMMON", ("F", 6, 5, 5, 6, 3, 5), "none", "#8aa83a", "#d0e890", "#6a8a2a", "A glob of green goo that learned to float. Leaves a faint, slightly sweet trail.")
W("hissle", "Hissle", "VENOM", "RARE", ("S", 6, 4, 3, 3, 3, 4), "horns", "#4a7a5a", "#a0d0a8", "#e8d83a", "A thin, glossy snakeling. Hisses its own name in warning.")
# ---- NORMAL ----
W("bumbly", "Bumbly", "NORMAL", "COMMON", ("Q", 7, 6, 10, 3, 5), "ears", "#b8946a", "#ecd8b0", "#8a6a4a", "A bumbling brown cub that trips on its own paws and is very proud of it.")
W("snufflet", "Snufflet", "NORMAL", "COMMON", ("Q", 6, 5, 9, 3, 5), "tail+ears", "#c8b8a8", "#f0e8de", "#a89888", "A snuffling thing that finds snacks you forgot about.")
W("wobblin", "Wobblin", "NORMAL", "COMMON", ("B", 5, 6, 4, 3, 5), "none", "#d8c098", "#f6e8c8", "#b89868", "A round little wobbler that walks as if the floor were a boat.")
W("fluffo", "Fluffo", "NORMAL", "UNCOMMON", ("F", 6, 5, 5, 6, 3, 5), "ears", "#f0e8e0", "#ffffff", "#d8c8b8", "A floating fluffball that is entirely cuddle. Warm, quiet, and strangely buoyant.")
W("crumbird", "Crumbird", "NORMAL", "RARE", ("B", 6, 7, 4, 4, 6), "tail", "#c8a878", "#f0dcb0", "#a88858", "A plump pigeon-ish biped that hoards crumbs. Surprisingly fast when food is involved.")

# ---- validation + generation ----
def die(m): print("PROBLEM:", m); sys.exit(1)
RES = os.path.join(ROOT, "src/main/resources/assets/mythlings"); JAVA = os.path.join(ROOT, "src/main/java/dev/mythlings/core/Species.java")
java = open(JAVA).read()
existing = dict(re.findall(r'add\("(\w+)",\s*"([^"]+)"', java))
block0 = java.find("private static void roster15()")
if block0 >= 0: existing = {k: v for k, v in existing.items() if k not in {s[0] for s in SP}}
names = set(existing.values()) | {x for x in ()}
ids = set(existing); kits = set(re.findall(r'"\s*,\s*((?:"[a-z_]+"(?:,\s*)?)+)\);', java)) if False else set()
SEATS = {}
seen_kits = set(tuple(re.findall(r'"([a-z_]+)"', m)) for m in re.findall(r'\",\s*((?:"[a-z_]+"(?:,\s*)?){4,7})\);', re.sub(r'    // <wild2-roster:26\.2>.*?// </wild2-roster:26\.2>\n', '', java, flags=re.S))); lines = []; langs = {}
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
    spec = dict(tex=64, shift=shift, palette=palette, parts=parts, shiny_override=SHO.get(sid, {}), legendary=False)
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

# Species.java: roster15() lives AFTER the generated markers so a regenerate cannot wipe it
def meth(n, ls): return f"    private static void roster{n}() {{\n" + "\n".join(t for i, t in ls) + "\n    }\n"
method = "    // <wild2-roster:26.2>\n" + meth(15, [x for x in lines if x[0] not in MOUNTS]) + meth(16, [x for x in lines if x[0] in MOUNTS]) + "    // </wild2-roster:26.2>\n"
java = re.sub(r"    // <wild2-roster:26\.2>.*?// </wild2-roster:26\.2>\n", "", java, flags=re.S)
java = re.sub(r"        roster1[56]\(\);\n", "", java)
java = java.replace("    // </generated:species-calls>\n", "    // </generated:species-calls>\n        roster15();\n        roster16();\n", 1)
java = java.replace("    // </generated:species-methods>\n", "    // </generated:species-methods>\n" + method, 1)
if "private static void roster16()" not in java: die("could not place roster15/14 (marker missing)")
open(JAVA, "w").write(java)
lp = f"{RES}/lang/en_us.json"; lang = json.load(open(lp)); lang.update(langs)
json.dump(lang, open(lp, "w"), indent=2); open(lp, "a").write("\n")
print(f"\nOK: {len(SP)} wild2 species, {len(SP) * 2} textures")

# MountSeats.java: add/refresh the new rows (same format and sort order as tools/mounts.py writes)
MS = os.path.join(ROOT, "src/main/java/dev/mythlings/core/MountSeats.java"); t = open(MS).read()
rows = {m.group(1): m.group(0) for m in re.finditer(r'        TABLE\.put\("(\w+)".*\n', t)}
for sid, (sy, sz) in SEATS.items(): rows[sid] = '        TABLE.put("%s", new Seat(Mounts.Kind.GROUND, %s, %s));\n' % (sid, sy, sz)
head = t[:t.index("        TABLE.put(")]; tail = "    }\n}\n"
open(MS, "w").write(head + "".join(rows[k] for k in sorted(rows)) + tail)
print(len(SEATS), "mounts registered in MountSeats; table now", len(rows))
