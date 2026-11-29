#!/usr/bin/env python3
"""Mega + MAX forms for Auralith, Solarith and Lunarith (6 form bodies, 12 textures incl. shinies).
Standalone: reuses gen_assets.py's DSL + painter. Run from the repo root: python3 tools/forms_auralith.py (idempotent).
Writes mythling_models/{mega,max}_{auralith,solarith,lunarith}.json, textures/entity/*[_shiny].png, form.* lang entries,
and tools/auralith_forms_form_java.txt (the Form.java lines to paste). Models are authored at FINAL world size."""
import json, math, os, sys
HERE = os.path.dirname(os.path.abspath(__file__)); ROOT = os.path.dirname(HERE)
src = open(os.path.join(HERE, "gen_assets.py")).read()
a = src.index("import legendaries\n"); b = src.index("FACE_SHADE = ")
ns = {"__name__": "gen_assets_lite", "__file__": os.path.join(HERE, "gen_assets.py")}
exec(compile(src[:a] + src[b:src.index("# ---------------------------------------------------------------- validation + preview")], "gen_assets_lite", "exec"), ns)
part, limb, pack, paint = ns["part"], ns["limb"], ns["pack"], ns["paint_species"]

BASES = {  # palettes + shiny overrides copied from tools/legendaries.py
 "auralith": (dict(body="#f1e2b4", trim="#d99a2b", glow="#fff3a0", robe="#e8774a", eye="#ff9a1f", accent="#c9a66b", feather="#ffe9a8", dark="#8a5a1c", gem="#ff4d2e"),
              dict(glow="#aef6ff", eye="#5fd0ff", feather="#cdeeff", robe="#6a7bff", dark="#2c3f8a", gem="#7dffea"), "Auralith"),
 "solarith": (dict(body="#f3cdbc", trim="#c4252b", glow="#ff8a5c", robe="#d62828", eye="#ffd23f", accent="#8f2a1d", feather="#ffb199", dark="#5a0f0f", gem="#ffcf33"),
              dict(glow="#ffd0e8", eye="#ffe6f2", feather="#ffd6ec", robe="#ff5fa2", dark="#7a1b4d", gem="#fff27a"), "Solarith"),
 "lunarith": (dict(body="#d6e4f5", trim="#2a5db0", glow="#9fd8ff", robe="#2f6fe0", eye="#7be0ff", accent="#5e8fcf", feather="#cfe6ff", dark="#0f2a5c", gem="#9ffff0"),
              dict(glow="#c4fff4", eye="#9bfff0", feather="#d8fff8", robe="#2fd6c0", dark="#0c4a44", gem="#fff27a"), "Lunarith")}
BASE_H = 4.5; SCALE = {"mega": 1.4, "max": 1.8}; F = {"mega": 1.0, "max": 1.12}

def build(kind, base):
    f = F[kind]; mx = kind == "max"
    r = lambda v: max(1, int(round(v * f)))
    def sc(kw):
        if "off" in kw and kw["off"]: kw = dict(kw, off=tuple(round(o * f, 2) for o in kw["off"]))
        return kw
    def P(n, x, y, z, w, h, d, c, **k): return part(n, round(x * f, 1), round(y * f, 1), round(z * f, 1), r(w), r(h), r(d), c, **sc(k))
    def L(n, x, y, z, w, h, d, c, **k): return limb(n, round(x * f, 1), round(y * f, 1), round(z * f, 1), r(w), r(h), r(d), c, **k)
    o = []; a = o.append
    for s, n, role in ((-1, "L", "legA"), (1, "R", "legB")):                       # legs: greaves, knee spikes, winged boots
        a(L(f"thigh{n}", s * 7, 36, 0, 7, 14, 7, "body", role=role, feat=("veins",)))
        a(P(f"thighPlate{n}", s * 7, 24, 3.8, 7, 9, 1, "trim", parent=f"thigh{n}", feat=("stripes",)))
        a(P(f"knee{n}", s * 7, 20, 0, 9, 4, 9, "trim", parent=f"thigh{n}"))
        a(P(f"kneeSpike{n}", s * 7, 20.5, 5, 3, 3, 4 + (3 if mx else 0), "glow", parent=f"thigh{n}"))
        a(L(f"shin{n}", s * 7, 22, 0, 6, 14, 6, "body", parent=f"thigh{n}"))
        a(P(f"greave{n}", s * 7, 9, 3.5, 7, 10, 1, "trim", parent=f"shin{n}", feat=("runes",)))
        a(P(f"boot{n}", s * 7, 0, 2, 8, 6, 13, "trim", parent=f"shin{n}"))
        a(P(f"toe{n}", s * 7, 0, 9.5, 4, 3, 4, "dark", parent=f"shin{n}"))
        a(P(f"bootWing{n}", s * 11, 3, -1, 1, 8, 6, "feather", parent=f"shin{n}"))
    a(P("pelvis", 0, 34, 0, 18, 5, 11, "trim", feat=("runes",)))
    a(P("buckle", 0, 34.5, 6, 6, 4, 1, "glow", parent="pelvis", feat=("glowface",)))
    a(P("tabard", 0, 10, 6.8, 9 + (4 if mx else 0), 24, 1, "robe", parent="pelvis", feat=("stripes",)))
    a(P("tabardHem", 0, 9, 7, 9 + (4 if mx else 0), 3, 1, "trim", parent="tabard"))
    for s, n in ((-1, "L"), (1, "R")): a(P(f"tasset{n}", s * 8.2, 25, 5.5, 5, 12, 1, "trim", parent="pelvis"))
    a(P("torso", 0, 38, 0, 19, 22, 10, "body", feat=("core", "veins")))
    a(P("chestPlate", 0, 41, 5.5, 15, 14, 1, "trim", parent="torso", feat=("runes",)))
    a(P("sunRing", 0, 48, 6.2, 10, 10, 1, "dark", parent="torso"))
    a(P("sunCore", 0, 49.5, 6.9, 6, 6, 1, "glow", parent="torso", feat=("glowface",)))
    for i, (x, hh) in enumerate(((-5, 6), (-2, 9), (2, 9), (5, 6))): a(P(f"plateRay{i}", x, 57, 6.0, 1, hh, 1, "glow", parent="torso"))
    a(P("gorget", 0, 60, 0, 15, 3, 12, "trim", parent="torso"))
    for s, n, role in ((-1, "L", "legB"), (1, "R", "legA")):                       # pauldrons, sun discs, arms
        a(P(f"pauldron{n}", s * 15, 56, 0, 12, 8, 12, "trim", parent="torso"))
        a(P(f"pauldronCap{n}", s * 15, 63.6, 0, 9, 1, 9, "dark", parent=f"pauldron{n}"))
        for k, (dx, hh) in enumerate(((-3, 5), (0, 8), (3, 5))): a(P(f"pSpike{n}{k}", s * 15 + dx, 64.5, 0, 2, hh + (4 if mx else 0), 2, "glow", parent=f"pauldron{n}"))
        a(P(f"sunDisc{n}", s * 21, 52, 0, 1, 13, 13, "glow", parent=f"pauldron{n}", feat=("runes",)))
        a(L(f"uarm{n}", s * 15, 56, 0, 6, 12, 6, "body", role=role))
        a(L(f"farm{n}", s * 15, 44, 0, 6, 12, 6, "body", parent=f"uarm{n}", feat=("veins",)))
        a(P(f"vambrace{n}", s * 15, 31, 0, 9, 8, 9, "trim", parent=f"farm{n}", feat=("stripes",)))
        a(P(f"vFin{n}", s * 19, 33, -1, 1, 8, 6, "feather", parent=f"farm{n}"))
        a(P(f"hand{n}", s * 15, 23, 0, 6, 8, 6, "body", parent=f"farm{n}"))
    a(P("head", 0, 63, 0, 12, 12, 12, "body", parent="torso", role="head", feat=("eyes", "mouth")))
    a(P("crownBand", 0, 73, 0, 14, 3, 14, "trim", parent="head"))
    rays = (-9, -6, -3, 0, 3, 6, 9) if mx else (-6, -3, 0, 3, 6); hs = (8, 11, 14, 18, 14, 11, 8) if mx else (9, 13, 17, 13, 9)
    for i, (x, hh) in enumerate(zip(rays, hs)): a(P(f"crownRay{i}", x, 76, 0, 2, hh, 2, "glow", parent="head"))
    for s, n in ((-1, "L"), (1, "R")):
        a(P(f"hornA{n}", s * 8, 66, 0, 3, 6, 3, "trim", parent="head"))
        a(P(f"hornB{n}", s * 10, 71, -2, 3, 7, 3, "trim", parent=f"hornA{n}"))
    a(P("mane", 0, 64, -7, 10, 14, 3, "robe", parent="head", role="sway", feat=("stripes",)))
    a(P("maneB", 0, 60, -9, 8, 10, 2, "glow", parent="head", role="sway", phase=1.0))
    hy = 96 if not mx else 99                                                        # spinning halo over the head
    a(P("halo", 0, hy, 0, 1, 1, 1, "glow", role="orbit", off=(-0.5, 0, -0.5)))
    for i in range(8):
        g = math.radians(i * 45); a(P(f"haloA{i}", 13 * math.cos(g), hy, 13 * math.sin(g), 5, 2, 5, "glow", parent="halo", off=(-2.5, 0, -2.5)))
    nw = 3                                                              # wings of light that flap
    for s, n, role in ((-1, "L", "wingL"), (1, "R", "wingR")):
        a(P(f"wingRoot{n}", s * 8, 54, -8, 4, 8, 3, "trim", parent="torso"))
        for i in range(nw):
            w = (28 if mx else 24) - 4 * i
            a(P(f"wing{n}{i}", s * 8, 62 - i * 8, -9, w, 7, 1, "feather", parent="torso", role=role, phase=i * 0.5, off=(-w if s < 0 else 0, 0, -0.5)))
    a(P("backDisc", 0, 48, -9, 26 if not mx else 19, 26 if not mx else 19, 1, "glow", parent="torso", feat=("glowface",)))
    if mx:                                                                           # gyroscope ring + flame shards (MAX only)
        a(P("gyro", 0, 66, 0, 1, 1, 1, "glow", role="orbit", phase=1.0, off=(-0.5, 0, -0.5)))
        for i in range(8):
            g = math.radians(i * 45); a(P(f"gyroA{i}", 30 * math.cos(g), 66 + 30 * math.sin(g), 0, 5, 5, 3, "glow" if i % 2 else "trim", parent="gyro", off=(-2.5, -2.5, -1.5)))
        a(P("shardRing", 0, 30, 0, 1, 1, 1, "glow", role="orbit", phase=2.0, off=(-0.5, 0, -0.5)))
        for i in range(4):
            g = math.radians(i * 90); a(P(f"shard{i}", 24 * math.cos(g), 24 + (i % 2) * 8, 24 * math.sin(g), 3, 9, 3, "gem", parent="shardRing", off=(-1.5, 0, -1.5)))

    # ---------- v2 detail pass: the form must read as a far grander body than the base model ----------
    TW = math.tau
    for s_, n_ in ((-1, "L"), (1, "R")):                                              # secondary wing feather layer + tips
        for i in range(6 if not mx else 4):
            w = (18 if not mx else 22) - 1.6 * i
            a(P(f"wingB{n_}{i}", s_ * 9, 59 - i * 5.2, -10.5, w, 4, 1, "glow" if i % 2 else "feather", parent="torso", role="wingL" if s_ < 0 else "wingR", phase=0.25 + i * 0.35, off=(-w if s_ < 0 else 0, 0, -0.5)))
        for i in range(0 if mx else 4):
            a(P(f"wingTip{n_}{i}", s_ * (30 + i * 3), 58 - i * 9, -10, 2, 6, 1, "trim", parent="torso", role="wingL" if s_ < 0 else "wingR", phase=0.9 + i * 0.3))
        for k in range(4 if not mx else 3):                                            # gauntlet fingers
            a(P(f"finger{n_}{k}", s_ * 15 + (k - 1.5) * 1.6, 19, 0.6, 1, 5, 1, "body", parent=f"hand{n_}"))
        for k in range(3 if not mx else 2): a(P(f"shoulderRing{n_}{k}", s_ * 15, 57 + k * 2.2, 0, 13 - k - (2 if mx else 0), 1, 13 - k - (2 if mx else 0), "glow" if k == 1 else "trim", parent=f"pauldron{n_}"))
        for k in range(3 if not mx else 0): a(P(f"kneeFin{n_}{k}", s_ * 7 + s_ * 5, 20 + k * 2.4, -1 + k, 1, 5, 4, "feather", parent=f"thigh{n_}"))
        for k in range(3 if not mx else 2): a(P(f"sash{n_}{k}", s_ * (6 + k * 2), 18 - k * 4, 7.2, 2, 12, 1, "robe" if k % 2 == 0 else "glow", parent="pelvis", role="sway", phase=k * 0.7))
    for i in range(12 if not mx else 6):                                                # back-disc radiance
        g = i * TW / (12 if not mx else 6); a(P(f"discSpoke{i}", 11 * math.cos(g), 48 + 11 * math.sin(g), -10.2, 3, 3, 1, "trim" if i % 2 else "glow", parent="backDisc", off=(-1.5, -1.5, -0.5)))
    for i in range(0 if mx else 12):
        g = i * TW / 12 + 0.26; a(P(f"discTip{i}", 16 * math.cos(g), 48 + 16 * math.sin(g), -10.4, 2, 4, 1, "glow", parent="backDisc", off=(-1, -2, -0.5)))
    a(P("halo2", 0, hy - 5, 0, 1, 1, 1, "glow", role="orbit", phase=0.5, off=(-0.5, 0, -0.5)))
    for i in range(12 if not mx else 0):
        g = i * TW / 12; a(P(f"halo2A{i}", 9 * math.cos(g), hy - 5, 9 * math.sin(g), 3, 1, 3, "trim", parent="halo2", off=(-1.5, 0, -1.5)))
    a(P("satellites", 0, 54, 0, 1, 1, 1, "glow", role="orbit", phase=1.5, off=(-0.5, 0, -0.5)))
    for i in range(6 if not mx else 4):
        g = i * TW / (6 if not mx else 4); a(P(f"sat{i}", 22 * math.cos(g), 54 + (4 if i % 2 else -4), 22 * math.sin(g), 4, 4, 4, "gem", parent="satellites", off=(-2, -2, -2)))
    for i in range(3 if not mx else 0):                                                 # crown filigree between the rays
        for sd in (-1, 1): a(P(f"crownLace{i}{'L' if sd < 0 else 'R'}", sd * (1.5 + i * 3.2), 76, 1.2, 1, 5 + i, 1, "trim", parent="head"))
    for i in range(6 if not mx else 4): a(P(f"hairStrand{i}", (i - 2.5) * 2, 62, -9.5 - (i % 2), 1, 11 + (i % 3) * 3, 1, "glow" if i % 2 else "robe", parent="head", role="sway", phase=i * 0.4))
    for i in range(6 if not mx else 3): a(P(f"rib{i}", (i - 2.5) * 2.4, 41, 6.4, 1, 12, 1, "dark", parent="chestPlate"))
    for i in range(5): a(P(f"beltGem{i}", (i - 2) * 3.4, 35, 6.5, 2, 2, 1, "gem", parent="pelvis"))
    for i in range(4): a(P(f"gorgetStud{i}", (i - 1.5) * 3.4, 61, 6.2, 2, 2, 1, "gem", parent="gorget"))
    for i in range(3 if not mx else 1): a(P(f"cape{i}", 0, 56 - i * 14, -9.8 + i * 0.1, 15 - i * 2, 14, 1, "robe" if i != 1 else "dark", parent="torso", role="sway", phase=0.3 + i * 0.5, feat=("stripes",)))
    ev = base
    if ev == "auralith":                                                               # dawn: radiant spikes over the whole silhouette
        for i in range(9):
            g = math.radians(200 + i * 17.5); a(P(f"dawnRay{i}", 18 * math.cos(g), 66 + 18 * math.sin(g) * -1, -10.6, 2, 9 + (i % 3) * 3, 1, "glow", parent="backDisc", off=(-1, 0, -0.5)))
        for i in range(4): a(P(f"sunBead{i}", (i - 1.5) * 4, 52, 7.5, 2, 2, 1, "gem", parent="sunRing"))
    elif ev == "solarith":                                                             # flame: living plumes on shoulders, crown, back
        for sd, nn in ((-1, "L"), (1, "R")):
            for i in range(5): a(P(f"plume{nn}{i}", sd * (13 + i * 1.5), 66 + i * 2, -1 + (i % 2), 3, 8 + i * 3, 2, "gem" if i % 2 else "glow", parent=f"pauldron{nn}", role="sway", phase=i * 0.5))
        for i in range(7): a(P(f"crownFlame{i}", (i - 3) * 2.8, 86 - abs(i - 3) * 2, 0, 2, 7 + (3 - abs(i - 3)) * 3, 2, "gem", parent="head", role="sway", phase=i * 0.45))
        for i in range(6): a(P(f"emberSpine{i}", 0, 36 + i * 5, -10.5, 2, 4, 2, "glow", parent="torso", role="sway", phase=i * 0.4))
    elif ev == "lunarith":                                                             # moon: crescent arc, ice shards, stars
        for i in range(11):
            g = math.radians(120 + i * 12); a(P(f"crescent{i}", 26 * math.cos(g), 70 + 26 * math.sin(g), -11, 4, 6, 1, "glow" if i % 2 else "feather", parent="backDisc", off=(-2, -3, -0.5)))
        for sd, nn in ((-1, "L"), (1, "R")):
            for i in range(5): a(P(f"iceShard{nn}{i}", sd * (12 + i * 1.8), 64 + i * 2.5, 2, 2, 8 + i * 2, 2, "feather", parent=f"pauldron{nn}", role="sway", phase=i * 0.5))
        for i in range(6): a(P(f"starMote{i}", (i - 2.5) * 6, 82 + (i % 3) * 3, 8, 2, 2, 2, "gem", parent="head", role="sway", phase=i * 0.6))
    if mx:                                                                             # MAX-only grandeur
        a(P("halo3", 0, hy - 9, 0, 1, 1, 1, "glow", role="orbit", phase=0.9, off=(-0.5, 0, -0.5)))
        for i in range(12):
            g = i * TW / 12; a(P(f"halo3A{i}", 17 * math.cos(g), hy - 9, 17 * math.sin(g), 3, 2, 3, "glow" if i % 2 else "trim", parent="halo3", off=(-1.5, 0, -1.5)))
        for i in range(5 if not mx else 3): a(P(f"spire{i}", (i - 2) * 4, 80 + (2 - abs(i - 2)) * 2, 0, 3, 10 + (2 - abs(i - 2)) * 4, 3, "glow", parent="head"))
        for s_, n_ in ((-1, "L"), (1, "R")):
            a(P(f"pauldronTier{n_}", s_ * 16, 66, 0, 8, 4, 8, "trim", parent=f"pauldron{n_}"))
            a(P(f"cannon{n_}", s_ * 21, 36, 5, 4, 4, 9, "dark", parent=f"farm{n_}"))
            a(P(f"cannonCore{n_}", s_ * 21, 36.5, 14, 3, 3, 2, "gem", parent=f"farm{n_}", feat=("glowface",)))
            for k in range(3): a(P(f"podFin{n_}{k}", s_ * (24 + k * 1.5), 38, -1 + k * 3, 1, 4, 4, "feather", parent=f"farm{n_}"))
            for k in range(1): a(P(f"ankleRing{n_}{k}", s_ * 7, 12, 0, 8, 1, 8, "glow" if k else "trim", parent=f"shin{n_}"))
        a(P("floaters", 0, 40, 0, 1, 1, 1, "glow", role="orbit", phase=3.0, off=(-0.5, 0, -0.5)))
        for i in range(4):
            g = i * TW / 4; a(P(f"plate{i}", 38 * math.cos(g), 30 + (i % 3) * 14, 38 * math.sin(g), 4, 10, 2, "trim" if i % 2 else "dark", parent="floaters", off=(-2, -5, -1)))
    a(P("sigil", 0, 0, 0, 1, 1, 1, "glow", role="orbit", off=(-0.5, 0, -0.5)))       # ground sun-wheel
    R = 28 if not mx else 34
    for i in range(8):
        g = math.radians(i * 45); a(P(f"sigilA{i}", R * math.cos(g), 0, R * math.sin(g), 5, 1, 5, "glow", parent="sigil", off=(-2.5, 0, -2.5)))
        g2 = math.radians(i * 45 + 22.5); a(P(f"sigilB{i}", (R + 6) * math.cos(g2), 0, (R + 6) * math.sin(g2), 3, 1, 3, "trim", parent="sigil", off=(-1.5, 0, -1.5)))
    return o

def max_palette(p):  # MAX reads as dark armour with a hot core: swap body/accent and trim/dark
    q = dict(p); q["body"], q["accent"] = p["accent"], p["body"]; q["trim"], q["dark"] = p["dark"], p["trim"]; return q

RES = os.path.join(ROOT, "src/main/resources/assets/mythlings"); problems = []; lang = {}; formlines = []
os.makedirs(f"{RES}/mythling_models", exist_ok=True); os.makedirs(f"{RES}/textures/entity", exist_ok=True)
for base, (pal, shiny, disp) in BASES.items():
    for kind in ("mega", "max"):
        fid = f"{kind}_{base}"; parts = build(kind, base)
        names = [p["name"] for p in parts]
        if len(set(names)) != len(names): problems.append(f"{fid}: duplicate part names")
        seen = set()
        for p in parts:
            if p["parent"] and p["parent"] not in seen: problems.append(f"{fid}: {p['name']} parent {p['parent']} not defined earlier")
            seen.add(p["name"])
        p_ = pal if kind == "mega" else max_palette(pal)
        for p in parts:
            if p["col"] not in p_: problems.append(f"{fid}: colour {p['col']}")
        top = max(p["at"][1] + p["box"][1] + p["box"][4] for p in parts); want = BASE_H * SCALE[kind] * 16
        if abs(top - want) > max(3.0, want * (0.15 if kind == "mega" else 0.25)): problems.append(f"{fid}: height {top:.0f}px vs {want:.0f}px")
        spec = dict(tex=256, shift=190, palette=p_, parts=parts, shiny_override=shiny, legendary=True)
        try: used = pack(parts, 256)
        except SystemExit: problems.append(f"{fid}: texture overflow at 256 (shared with the base model, cannot grow)"); continue
        for sh in (False, True): paint(fid, spec, sh).save(f"{RES}/textures/entity/{fid}{'_shiny' if sh else ''}.png")
        json.dump(dict(texW=256, texH=256, parts=[dict(name=p["name"], parent=p["parent"], role=p["role"], at=p["at"], box=[float(b) if i < 3 else int(b) for i, b in enumerate(p["box"])], rot=p["rot"], uv=p["uv"], phase=p["phase"]) for p in parts]),
                  open(f"{RES}/mythling_models/{fid}.json", "w"), indent=1)
        nm = f"{'Mega' if kind == 'mega' else 'MAX'} {disp}"; lang[f"form.mythlings.{fid}"] = nm
        formlines.append(f'add("{fid}", "{base}", FormKind.{kind.upper()}, "{nm}", {SCALE[kind]}f ...)')
        print(f"{fid:14s} parts={len(parts):3d} top={top:5.0f}px (target {want:.0f}) tex rows used={used}/256")
if problems: print("\nPROBLEMS:"); [print(" -", x) for x in problems]; sys.exit(1)
lp = f"{RES}/lang/en_us.json"; d = json.load(open(lp)); d.update(lang); json.dump(d, open(lp, "w"), indent=2); open(lp, "a").write("\n")
open(os.path.join(HERE, "auralith_forms_form_java.txt"), "w").write("\n".join(formlines) + "\n")
print(f"\nOK: {len(lang)} forms, {len(lang) * 2} textures")
