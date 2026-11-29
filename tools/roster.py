#!/usr/bin/env python3
"""Generates the 496 new species (24 handwritten + 496 = 520) and writes them into the Java sources.

  python3 tools/roster.py          -> rewrites the marked GENERATED blocks in Species.java, Ability.java, AbilityAnims.java
  gen_assets.py imports `build()` from here to get each species' model; it runs afterwards and paints textures.

Deterministic: every random choice is seeded from the creature's name, so re-running changes nothing unless the tables change.
"""
import json, math, os, random, re, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from roster_kit import *
import roster_plans as RP
from roster_names import NAMES
import roster_abilities as AB

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
JAVA = os.path.join(ROOT, "src/main/java/dev/mythlings/core")

# ---------------------------------------------------------------- handwritten species: final 4-attack kits (+ optional support)
# Legendary signature moves are new (tier-appropriate power); ordinary ones come from the ability library.
LEGEND_ROWS = [  # type, kind, id, name, power, cd, range/radius, effect, fxTicks, style
    ("RADIANT", "M", "halo_cleave",     "Halo Cleave",       95, 60, 3.8, "minecraft:glowing", 100, "BONK"),
    ("RADIANT", "M", "zenith_rush",     "Zenith Rush",       85, 55, 4.0, None, 0, "CHARGE"),
    ("SHADE",   "M", "shroud_rend",     "Shroud Rend",       90, 60, 3.6, "minecraft:darkness", 80, "WHIP"),
    ("SHADE",   "R", "nightfall_dust",  "Nightfall Dust",    75, 70, 14,  "minecraft:blindness", 80, "BURST"),
    ("STONE",   "M", "summit_slam",     "Summit Slam",      100, 70, 3.8, None, 0, "BONK"),
    ("STONE",   "M", "scree_roll",      "Scree Roll",        85, 55, 4.0, "minecraft:slowness", 60, "CHARGE"),
    ("SPARK",   "M", "tuning_strike",   "Tuning Strike",     90, 50, 3.6, "minecraft:slowness", 40, "WHIP"),
    ("SPARK",   "R", "staccato_storm",  "Staccato Storm",    80, 60, 15,  None, 0, "BURST"),
    ("TIDE",    "M", "shell_ram",       "Shell Ram",         95, 65, 3.8, "minecraft:slowness", 60, "CHARGE"),
    ("TIDE",    "R", "brine_geyser",    "Brine Geyser",      85, 70, 14,  None, 0, "BEAM"),
    ("FROST",   "M", "stag_charge",     "Stag Charge",       90, 55, 4.0, "minecraft:slowness", 60, "CHARGE"),
    ("FROST",   "R", "snowfall_volley", "Snowfall Volley",   80, 65, 15,  "minecraft:slowness", 60, "BURST"),
    ("FLAME",   "M", "tong_swing",      "Tong Swing",        95, 60, 3.8, None, 0, "WHIP"),
    ("FLAME",   "R", "cinder_blast",    "Cinder Blast",      85, 70, 14,  None, 0, "BEAM"),
    ("SHADE",   "A", "gravity_well",    "Gravity Well",      90, 150, 8.0, "minecraft:slowness", 100, "SPIN"),
    ("SHADE",   "R", "singularity",     "Singularity",      105, 90, 16,  "minecraft:darkness", 80, "DECREE"),
    ("SHADE",   "M", "spaghettify",     "Spaghettify",      100, 65, 4.0, "minecraft:weakness", 100, "CHARGE"),
    ("SHADE",   "A", "event_horizon",   "Event Horizon",     95, 190, 9.0, "minecraft:blindness", 100, "CATACLYSM"),
]
EXISTING_KITS = {   # id -> full ability list (attacks first, then support)
    "pipkin": ["tackle", "vine_lash", "seed_spit", "petal_storm"],
    "snorbo": ["tackle", "splash", "dribble_dunk", "belly_wave", "bubble_mend"],
    "fizzwhat": ["zap", "tackle", "pop_rocks", "zip_dash"],
    "kettlebum": ["tackle", "piston_punch", "cog_catapult", "clatter_clap", "clank_guard"],
    "murgle": ["toxic_spit", "tackle", "tail_prick", "slime_stomp"],
    "auralith": ["dawnbeam", "radiant_nova", "halo_cleave", "zenith_rush", "dawn_mend"],
    "dozzle": ["pillow_bonk", "lullaby_puff", "belly_flop", "tantrum"],
    "sprocklet": ["spring_snap", "bolt_bark", "chain_flail", "gearbox_grind", "overwind"],
    "gloomp": ["gloom_slick", "puddle_lunge", "creep_nibble", "lights_out"],
    "cragnash": ["pincer_pinch", "gravel_gob", "rubble_rumble", "tremor_tap", "shell_up"],
    "flickerwick": ["wax_drip", "wick_flare", "singe", "kindle_rush"],
    "pudgeon": ["tackle", "feather_dart", "gust_flap", "dive_peck"],
    "frostnoggin": ["snowball_toss", "noggin_bonk", "slush_slap", "cold_snap"],
    "tidlepod": ["sting_tendril", "splash", "ink_blot", "drizzle_burst", "bubble_mend"],
    "mossbucket": ["moss_slosh", "vine_lash", "bramble_hug", "tangle_stomp", "fern_mend"],
    "zingaree": ["slither_shock", "zap", "tangle_zap", "shock_waltz"],
    "hexapuff": ["toxic_spit", "spore_burst", "gooey_grab", "nibble_nip"],
    "lumbershrug": ["branch_swat", "root_slam", "thorn_toss", "sunbeam_sip", "fern_mend"],
    "hush": ["umbral_lance", "eclipse", "shroud_rend", "nightfall_dust", "veil_mend"],
    "tumbledown": ["boulder_toss", "landslide", "summit_slam", "scree_roll", "mountain_guard"],
    "ostinato": ["chain_zap", "crescendo", "tuning_strike", "staccato_storm", "static_veil", "overture_mend"],
    "oomphalo": ["tidal_surge", "maelstrom", "shell_ram", "brine_geyser", "shell_ward", "deep_mend"],
    "nivalune": ["aurora_lance", "whiteout", "stag_charge", "snowfall_volley", "rime_veil", "frost_mend"],
    "kilnagog": ["slag_lob", "eruption", "tong_swing", "cinder_blast", "kiln_heart", "ember_mend"],
}
AURALITH_BUFF = dict(hp=150, atk=125, defense=115, spd=95)   # was 120/110/95/90

HABIT = {
 "NORMAL": ["Smells faintly of warm bread.", "Collects shiny pebbles and forgets where.", "Naps in sunbeams and calls it training.", "Likes being counted, loudly."],
 "FLAME": ["Leaves tiny scorch marks on its favourite things.", "Warms cold hands without being asked.", "Sneezes sparks when it gets excited.", "Hums softly while it glows."],
 "TIDE": ["Always slightly damp, always cheerful.", "Burbles when it is thinking.", "Follows puddles like they are friends.", "Spits water at arguments."],
 "GROVE": ["Sprouts something new every morning.", "Tends moss on its own back.", "Naps through spring and wakes for autumn.", "Smells of rain on leaves."],
 "SPARK": ["Crackles when it is nervous.", "Makes your hair stand on end, fondly.", "Can never stay quiet for long.", "Zips off at the first loud noise."],
 "FROST": ["Frosts the grass where it sleeps.", "Shivers even in summer.", "Collects snowflakes in its fur.", "Breathes tiny clouds when it laughs."],
 "GALE": ["Rides every breeze it finds.", "Whistles a tune it made up.", "Hates standing still in the wind.", "Leaves a swirl of leaves behind."],
 "STONE": ["Hums low when it is content.", "Sinks in mud and does not mind.", "Grows moss in a very particular place.", "Counts its own pebbles twice."],
 "VENOM": ["Not as dangerous as it pretends.", "Leaves a faint green shimmer on the ground.", "Sulks when its tricks do not work.", "Is proud of its own smell."],
 "SHADE": ["Is always three steps behind its own shadow.", "Sulks in the dark and giggles when found.", "Dims nearby torches by accident.", "Prefers the second row of anything."],
 "RADIANT": ["Glints whenever someone looks its way.", "Turns evenings into small parades.", "Throws sparkles when proud.", "Makes a faint bell sound when it hops."],
 "GEAR": ["Ticks softly while it thinks.", "Oils itself with berry juice.", "Rattles with joy and with worry.", "Never loses a screw, just misplaces it."],
}
TEMS = ["PEACEFUL", "SHY", "CURIOUS", "NEUTRAL", "TERRITORIAL", "AGGRESSIVE"]
RARITY_PLAN2 = ["COMMON"] * 180 + ["UNCOMMON"] * 150 + ["RARE"] * 100 + ["EPIC"] * 50
RARITY_PLAN3 = ["COMMON"] * 60 + ["UNCOMMON"] * 48 + ["RARE"] * 30 + ["EPIC"] * 14
RARITY_PLAN = (["COMMON"] * 190) + (["UNCOMMON"] * 150) + (["RARE"] * 100) + (["EPIC"] * 56)
BUDGET = dict(COMMON=(150, 178), UNCOMMON=(176, 206), RARE=(204, 238), EPIC=(236, 272))

_cache = {}

def _rng(name, salt=""): return random.Random(f"mythlings/{name}/{salt}")

def wchoice(R, items, weights):
    tot = sum(weights); x = R.random() * tot
    for it, w in zip(items, weights):
        x -= w
        if x <= 0: return it
    return items[-1]

# ---------------------------------------------------------------- kits
def style_map():
    """ability id -> anim style: every `m(AnimStyle.X, "a", "b"...)` line already in AbilityAnims.java plus this tool's own tables."""
    txt = open(f"{JAVA}/AbilityAnims.java").read(); out = {}
    for m in re.finditer(r"m\(AnimStyle\.(\w+),([^;]*)\);", txt):
        for i in re.findall(r'"(\w+)"', m.group(2)): out[i] = m.group(1)
    for r in AB.ROWS + LEGEND_ROWS: out[r[2]] = r[-1]
    return out
ROW_BY_ID = {r[2]: r for r in AB.ROWS}
def kit_for(name, typ, plan, tem, plan_types, taken, sigs, styles):
    R = _rng(name, "kit"); pools = {t: AB.pool(t) for t in AB.EXISTING}
    own = pools[typ]
    def pick(kind, tsel):
        cand = [i for i in pools[tsel][kind]]
        return R.choice(cand) if cand else None
    for attempt in range(60):
        # attack mix: always one melee, one ranged, one area, then a flavour pick
        extra = wchoice(R, "MRA", {"AGGRESSIVE": (4, 2, 2), "TERRITORIAL": (4, 2, 3), "SHY": (1, 4, 2), "PEACEFUL": (2, 2, 2),
                                    "CURIOUS": (2, 3, 2), "NEUTRAL": (3, 3, 2)}[tem])
        kinds = ["M", "R", "A", extra]
        sec = R.choice([t for t in plan_types if t != typ] or ["NORMAL"]) if R.random() < .55 else typ
        kit = []
        for i, k in enumerate(kinds):
            t_ = typ if (i < 3 or sec == typ) else sec
            if i == 2 and sec != typ and R.random() < .35: t_ = sec
            a = pick(k, t_) or pick(k, typ) or pick(k, "NORMAL")
            if a in kit:
                alts = [x for x in pools[t_][k] + own[k] if x not in kit]
                if not alts: break
                a = R.choice(alts)
            kit.append(a)
        if len(kit) != 4 or len(set(kit)) != 4: continue
        # optional support move on top of the 4 attacks (about 40%)
        sup = None
        if R.random() < .42:
            kind = "H" if tem in ("PEACEFUL", "SHY", "CURIOUS") else "G"
            c = own[kind] or pools["NORMAL"][kind]
            sup = R.choice(c) if c else None
        key = tuple(sorted(kit))
        if key in taken: continue
        R.shuffle(kit)                      # attack order varies so animation signatures differ as well
        full = kit + ([sup] if sup else [])
        sig = tuple(styles[a] for a in full)
        if sig in sigs: continue
        taken.add(key); sigs.add(sig)
        return full
    raise SystemExit(f"could not find a unique kit for {name}")

# ---------------------------------------------------------------- build all species
def compute(P, L):
    if "roster" in _cache: return _cache["roster"]
    names = []; plan_of = {}
    for pid in RP.PLANS:
        for n in NAMES[pid]: names.append(n); plan_of[n] = pid
    assert len(names) == 496 and len(set(n.lower() for n in names)) == 496
    order = sorted(names, key=lambda n: random.Random("rar/" + n).random())
    rarity = dict(zip(order, RARITY_PLAN))
    # second roster (480 more): appended AFTER the first 496 so nothing already generated changes
    import roster_names2 as N2
    names2 = []
    for pid, lst in N2.build().items():
        for n in lst: names2.append(n); plan_of[n] = pid
    assert len(names2) == 480 and len(set(n.lower() for n in names + names2)) == 976
    order2 = sorted(names2, key=lambda n: random.Random("rar2/" + n).random())
    rarity.update(zip(order2, RARITY_PLAN2))
    # third roster (152 more), appended after the first two
    import roster_names3 as N3
    names3 = []
    for pid, lst in N3.build().items():
        for n in lst: names3.append(n); plan_of[n] = pid
    assert len(names3) == 152 and len(set(n.lower() for n in names + names2 + names3)) == 1128
    order3 = sorted(names3, key=lambda n: random.Random("rar3/" + n).random())
    rarity.update(zip(order3, RARITY_PLAN3))
    names = names + names2 + names3
    taken = set(); out = []; blurbs = set(); styles = style_map(); sigs = {tuple(styles[a] for a in k) for k in EXISTING_KITS.values()}
    for name in names:
        pid = plan_of[name]; pl = RP.PLANS[pid]; R = _rng(name); sid = name.lower()
        typ = wchoice(R, pl["types"], [3, 3, 2, 2, 1, 1][:len(pl["types"])])
        rar = rarity[name]
        s = wchoice(R, [0, 1, 2], [3, 4, 2 if rar in ("RARE", "EPIC") else 1])
        pal, shift = make_palette(R, typ)
        # --- model: try ornaments, fall back to fewer when the texture will not fit
        for attempt in range(6):
            RR = _rng(name, f"model{attempt}")
            parts, A = pl["fn"](P, L, RR, s)
            base_feats = RR.choice(BODY_FEATS)
            bp = next((p for p in parts if p["name"] == "body"), None)
            if bp and attempt < 3:
                bp["feat"] = list(bp["feat"]) + [f for f in base_feats if f not in bp["feat"]]
            n_head = (2 if rar in ("RARE", "EPIC") and RR.random() < .6 else 1 if RR.random() < .85 else 0) if attempt < 4 else 0
            used = set()
            if pl["head_orn"]:
                for o in RR.sample(HEAD_ORN, k=min(n_head, len(HEAD_ORN))):
                    parts += o(P, L, RR, A, pal)
            if pl["back"] and attempt < 4 and RR.random() < (.8 if rar in ("RARE", "EPIC") else .45):
                parts += RR.choice(BACK_ORN)(P, L, RR, A, pal)
            if pl["tail"] and attempt < 5 and RR.random() < .75:
                parts += RR.choice(TAILS)(P, L, RR, A, pal)
            names_ = [p["name"] for p in parts]
            if len(set(names_)) != len(names_):   # two ornaments reused a part name: keep first occurrence
                seen = set(); parts = [p for p in parts if not (p["name"] in seen or seen.add(p["name"]))]
            for p in parts: p["box"] = p["box"][:3] + [int(round(v)) for v in p["box"][3:]]
            tex = 64 if fits(parts, 64) else 128 if fits(parts, 128) else None
            if tex and height_px(parts) <= 58: break
        else:
            raise SystemExit(f"{name}: no valid model")
        top = height_px(parts); ex, ez = extent(parts)
        height = max(0.4, round(top / 16.0, 1)); width = max(0.4, min(2.0, round(max(ex, ez) * 2 / 16.0 * 0.95, 1)))
        # --- stats
        lo, hi = BUDGET[rar]; total = R.randint(lo, hi); wh, wa, wd, ws = pl["stats"]
        nz = [R.uniform(.88, 1.12) for _ in range(4)]
        hp = max(10, min(52, round(total * 0.115 * wh * nz[0])))
        rest = total - hp; w3 = [wa * nz[1], wd * nz[2], ws * nz[3]]; sw = sum(w3)
        atk, df, spd = [max(15, min(95, round(rest * w / sw))) for w in w3]
        # --- temperament
        tw = dict(pl["tem"]); tw_list = []
        for t in TEMS:
            w = tw.get(t, 0.5)
            if rar in ("RARE", "EPIC") and t in ("TERRITORIAL", "AGGRESSIVE"): w *= 1.35
            if rar == "COMMON" and t in ("PEACEFUL", "NEUTRAL"): w *= 1.2
            tw_list.append(w)
        tem = wchoice(R, TEMS, tw_list)
        kit = kit_for(name, typ, pid, tem, pl["types"], taken, sigs, styles)
        # --- blurb
        for k in range(20):
            b = f"{R.choice(pl['desc'])}. {R.choice(HABIT[typ])}"
            if b not in blurbs: break
        blurbs.add(b)
        spec_parts = parts
        out.append(dict(id=sid, name=name, type=typ, rarity=rar, hp=hp, atk=atk, defense=df, spd=spd, width=width, height=height,
                        tem=tem, move=pl["move"], blurb=b, kit=kit, tex=tex, shift=shift, pal=pal, parts=spec_parts, plan=pid))
    _cache["roster"] = out
    return out

def build(P, L, species):
    """Hook for gen_assets: register a model spec for every generated species."""
    for r in compute(P, L):
        species(r["id"], r["tex"], r["shift"], r["pal"], r["parts"])

# ---------------------------------------------------------------- Java emission
def esc(s): return s.replace("\\", "\\\\").replace('"', '\\"')

def species_line(r):
    kit = ", ".join('"%s"' % a for a in r["kit"])
    return ('        add("%s", "%s", MythType.%s, Rarity.%s, %d, %d, %d, %d, %sf, %sf, Temperament.%s, MoveStyle.%s,\n            "%s", %s);'
            % (r["id"], r["name"], r["type"], r["rarity"], r["hp"], r["atk"], r["defense"], r["spd"], r["width"], r["height"], r["tem"], r["move"], esc(r["blurb"]), kit))

def ability_line(row):
    typ, kind, aid, name, power, cd, rng, fx, fxt, style = row
    rg, rad = (0, rng) if kind == "A" else (rng, 0) if kind in "MR" else (0, 0)
    fxs = "null" if not fx else '"%s"' % (fx if fx.startswith("minecraft:") else "minecraft:" + fx)
    return ('        add(new Ability("%s", "%s", MythType.%s, AbilityKind.%s, %d, %d, %s, %s, %s, %d));'
            % (aid, name, typ, AB.KIND[kind], power, cd, rg, float(rad), fxs, fxt))

def chunked(lines, per, prefix, indent="    "):
    methods, calls = [], []
    for i in range(0, len(lines), per):
        n = i // per
        methods.append(f"{indent}private static void {prefix}{n}() {{\n" + "\n".join(lines[i:i + per]) + f"\n{indent}}}")
        calls.append(f"        {prefix}{n}();")
    return "\n".join(methods), "\n".join(calls)

def splice(text, tag, body):
    a, b = f"// <generated:{tag}>", f"// </generated:{tag}>"
    if a not in text: raise SystemExit(f"marker {a} missing")
    pre, rest = text.split(a, 1); _, post = rest.split(b, 1)
    return pre + a + "\n" + body + "\n    " + b + post

def insert_markers(path, anchor, call_tag, method_tag):
    s = open(path).read()
    if f"<generated:{call_tag}>" in s: return
    aidx = s.index(anchor) if anchor else s.rstrip().rfind("}")
    close = s.rfind("    }\n", 0, aidx)
    s = (s[:close] + f"\n        // <generated:{call_tag}>\n        // </generated:{call_tag}>\n" + s[close:aidx]
         + f"    // <generated:{method_tag}>\n    // </generated:{method_tag}>\n\n" + s[aidx:])
    open(path, "w").write(s)

def ensure_markers():
    insert_markers(f"{JAVA}/Species.java", "    public static Species byId", "species-calls", "species-methods")
    insert_markers(f"{JAVA}/Ability.java", None, "ability-calls", "ability-methods")
    insert_markers(f"{JAVA}/AbilityAnims.java", "    public static boolean has", "anim-calls", "anim-methods")

def rewrite_existing_kits():
    p = f"{JAVA}/Species.java"; s = open(p).read()
    for sid, kit in EXISTING_KITS.items():
        pat = re.compile(r'(add\("%s",[^;]*?",\s*)((?:"\w+"(?:,\s*)?)+)\);' % sid, re.S)
        m = pat.search(s)
        if not m: raise SystemExit(f"cannot find species line for {sid}")
        s = s[:m.start(2)] + ", ".join('"%s"' % a for a in kit) + s[m.end(2):]
    open(p, "w").write(s)

def apply_auralith_buff():
    p = f"{JAVA}/Species.java"; s = open(p).read()
    s2 = re.sub(r'add\("auralith", "Auralith", MythType\.RADIANT, Rarity\.LEGENDARY, \d+, \d+, \d+, \d+,',
                'add("auralith", "Auralith", MythType.RADIANT, Rarity.LEGENDARY, %d, %d, %d, %d,' % (AURALITH_BUFF["hp"], AURALITH_BUFF["atk"], AURALITH_BUFF["defense"], AURALITH_BUFF["spd"]), s)
    assert s2 != s or "150, 125, 115, 95" in s
    open(p, "w").write(s2)

def emit(roster):
    ensure_markers(); rewrite_existing_kits(); apply_auralith_buff()
    # species
    methods, calls = chunked([species_line(r) for r in roster], 90, "roster")
    p = f"{JAVA}/Species.java"; s = open(p).read()
    s = splice(s, "species-methods", methods); s = splice(s, "species-calls", calls)
    open(p, "w").write(s)
    # abilities (library + legendary signatures)
    lib = [ability_line(r) for r in AB.ROWS] + [ability_line(r) for r in LEGEND_ROWS]
    methods, calls = chunked(lib, 60, "gen")
    p = f"{JAVA}/Ability.java"; s = open(p).read()
    s = splice(s, "ability-methods", methods); s = splice(s, "ability-calls", calls)
    open(p, "w").write(s)
    # animation styles
    by = {}
    for r in AB.ROWS + LEGEND_ROWS: by.setdefault(r[-1], []).append(r[2])
    lines = ['        m(AnimStyle.%s, %s);' % (st, ", ".join('"%s"' % i for i in ids)) for st, ids in by.items()]
    methods, calls = chunked(lines, 6, "gen", indent="    ")
    p = f"{JAVA}/AbilityAnims.java"; s = open(p).read()
    s = splice(s, "anim-methods", methods); s = splice(s, "anim-calls", calls)
    open(p, "w").write(s)

def report(roster):
    from collections import Counter
    print(len(roster), "new species")
    for k in ("type", "rarity", "tem", "move", "plan"):
        print(k, dict(Counter(r[k] for r in roster).most_common()))
    print("total stat range", min(r["hp"] + r["atk"] + r["defense"] + r["spd"] for r in roster), max(r["hp"] + r["atk"] + r["defense"] + r["spd"] for r in roster))
    print("kits with support move:", sum(1 for r in roster if len(r["kit"]) == 5), "/", len(roster))
    print("texture 128:", sum(1 for r in roster if r["tex"] == 128), "parts min/max", min(len(r["parts"]) for r in roster), max(len(r["parts"]) for r in roster))

def run():
    import gen_assets as G   # its import hook calls roster.build(), which fills the cache used here
    roster = compute(G.part, G.limb)
    emit(roster); report(roster)

if __name__ == "__main__":
    import roster as _r   # run as the module gen_assets imports, not as __main__
    _r.run()
