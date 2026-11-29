#!/usr/bin/env python3
"""
Generates everything the legendary summoning system needs on the asset/data side (Python + Pillow only). Run from the repo root,
AFTER gen_assets.py and materials.py:   python3 tools/summoning.py

Writes (under src/main/resources):
  textures/item/<species>_summoning_orb.png (+.mcmeta)   animated 8-frame orbs: a sphere in the legendary's colours with its own glyph orbiting inside
  textures/item/<species>_sigil.png (+.mcmeta)           animated engraved discs, one glyph per legendary
  textures/item/<type>_essence.png (+.mcmeta)            animated vials, one per legendary type
  textures/particle/<species>_mote_0..3.png, <species>_ring_0..3.png   the legendary's own particles (mote: 4-frame twinkle in its glyph shape, ring: 4-frame shockwave)
  particles/<species>_mote.json, <species>_ring.json
  items/*.json, models/item/*.json, data/mythlings/recipe/<species>_summoning_orb.json, lang entries
The legendary list, recipe shape and ids come from the Java source (LegendarySummons / Species) so the two can never drift.
"""
import json, math, os, re, sys
from PIL import Image, ImageDraw

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
RES = os.path.join(ROOT, "src/main/resources")
A = os.path.join(RES, "assets/mythlings")
D = os.path.join(RES, "data/mythlings")
JAVA = os.path.join(ROOT, "src/main/java/dev/mythlings/core")
FRAMES = 8


def hexrgb(h): h = h.lstrip('#'); return tuple(int(h[i:i + 2], 16) for i in (0, 2, 4))
def mix(a, b, t): t = max(0.0, min(1.0, t)); return tuple(int(a[i] + (b[i] - a[i]) * t) for i in range(3))
def shade(c, k): return tuple(max(0, min(255, int(v * k))) for v in c)
def jwrite(path, obj):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "w") as f: json.dump(obj, f, indent=2)


# ---------------------------------------------------------------- read the Java source of truth
def read_recipes():
    src = open(os.path.join(JAVA, "LegendarySummons.java")).read()
    gates = {m.group(1): m.group(2) for m in re.finditer(r'add\("(\w+)",\s*"([\w:]+)",', src)}
    types = {m.group(1): m.group(2) for m in re.finditer(r'add\("(\w+)",\s*"(\w+)",\s*MythType\.(\w+)', open(os.path.join(JAVA, "Species.java")).read()) if False}
    sp = open(os.path.join(JAVA, "Species.java")).read()
    out = {}
    for sid in gates:
        m = re.search(r'add\("%s",\s*"([^"]+)",\s*MythType\.(\w+),\s*Rarity\.LEGENDARY' % sid, sp)
        if not m: raise SystemExit(f"{sid}: not a legendary in Species.java")
        out[sid] = dict(name=m.group(1), type=m.group(2).lower(), gate=gates[sid])
    return out


# ---------------------------------------------------------------- colours: (primary, secondary, glow) per legendary, and per type for essences
PAL = {
    "auralith":   ("#ffd24a", "#a855f7", "#fff6c2"),
    "hush":       ("#6d4fb3", "#ff5fa8", "#e0d4ff"),
    "tumbledown": ("#8a8478", "#6fae4a", "#ffe9a0"),
    "ostinato":   ("#d9b24a", "#7fd8ff", "#e6fbff"),
    "oomphalo":   ("#3d8fc6", "#e8c9a0", "#9ff3ff"),
    "nivalune":   ("#9fe3ff", "#d28bff", "#6fffd0"),
    "kilnagog":   ("#ff6a1f", "#8a4a3a", "#ffe08a"),
    "eldervine":  ("#4faa3f", "#ff7fb0", "#c8ff9a"),
    "horologon":  ("#d9a441", "#4a6a9f", "#7fe8ff"),
    "scorvane":   ("#7dff5a", "#b34cff", "#eaffc2"),
}
TYPE_COL = {"radiant": "#ffd24a", "shade": "#7a55c8", "stone": "#9a9484", "spark": "#7fd8ff", "tide": "#3d9fe0", "frost": "#bfeeff",
            "flame": "#ff7a2a", "grove": "#5fcf4a", "gear": "#d9a441", "venom": "#9cf04a"}


# ---------------------------------------------------------------- glyphs: 9x9 bitmaps, one per legendary (1 = ink)
GLYPH = {
    "auralith": ["....#....", "#...#...#", ".#..#..#.", "..#####..", "#########", "..#####..", ".#..#..#.", "#...#...#", "....#...."],      # sun
    "hush":     ["..####...", ".##......", "##.......", "##.......", "##.......", "##.......", ".##......", "..####...", "........."],      # crescent
    "tumbledown": ["....#....", "...###...", "...###...", "..#####..", "..#####..", ".#######.", ".#######.", "#########", "........."],     # mountain
    "ostinato": ["..#####..", ".#.....#.", "#..###..#", "#.#...#.#", "#.#.#.#.#", "#.#...#.#", "#..###..#", ".#.....#.", "..#####.."],      # rings
    "oomphalo": ["..#####..", ".#.....#.", "#..###..#", "#.#...#.#", "#.#.#.#..", "#.#......", "#..#.....", ".#..####.", "..###...."],      # spiral
    "nivalune": ["....#....", "#...#...#", ".#..#..#.", "..#.#.#..", "#########", "..#.#.#..", ".#..#..#.", "#...#...#", "....#...."],      # snowflake
    "kilnagog": ["....#....", "...##....", "...###...", "..#####..", ".###.###.", ".###.###.", ".#######.", "..#####..", "........."],      # flame
    "eldervine": ["...#.#...", "..#####..", "...###...", "#..#.#..#", ".#.###.#.", "..#####..", "....#....", "....#....", "...###..."],      # blossom on stem
    "horologon": ["..#####..", ".#..#..#.", "#...#...#", "#...#...#", "#...###.#", "#.......#", "#.......#", ".#.....#.", "..#####.."],      # clock
    "scorvane": ["..####...", ".#....#..", ".#.....#.", "..#...#..", "...#.#...", "..#####..", ".#######.", "#.#####.#", "#.......#"],       # scorpion tail over body
}


def glyph_pixels(g, ox, oy):
    for y, row in enumerate(GLYPH[g]):
        for x, c in enumerate(row):
            if c == "#": yield ox + x, oy + y


def strip(frames):
    im = Image.new("RGBA", (frames[0].width, frames[0].height * len(frames)))
    for i, f in enumerate(frames): im.paste(f, (0, f.height * i))
    return im


def save_anim(kind, name, frames, frametime):
    d = f"{A}/textures/{kind}"; os.makedirs(d, exist_ok=True)
    strip(frames).save(f"{d}/{name}.png")
    jwrite(f"{d}/{name}.png.mcmeta", {"animation": {"frametime": frametime, "interpolate": False}})


# ---------------------------------------------------------------- item textures
def orb_frames(sp):
    c1, c2, cg = (hexrgb(x) for x in PAL[sp])
    out = []
    for t in range(FRAMES):
        im = Image.new("RGBA", (16, 16), (0, 0, 0, 0)); px = im.load()
        cx = cy = 7.5; R = 6.6
        for y in range(16):
            for x in range(16):
                dx, dy = x - cx, y - cy; d = math.hypot(dx, dy)
                if d <= R:
                    # shaded sphere: light from the upper left, a second tint swirling around the rim
                    lit = 0.55 + 0.5 * max(0.0, 1 - math.hypot(dx + 2.5, dy + 2.5) / 9)
                    ang = math.atan2(dy, dx) + t * 2 * math.pi / FRAMES
                    swirl = 0.5 + 0.5 * math.sin(ang * 2 + d * 0.8)
                    base = mix(c1, c2, swirl * (d / R) ** 1.5)
                    px[x, y] = shade(base, lit) + (255,)
                elif d <= R + 1.05:
                    px[x, y] = shade(c1, 0.35) + (255,)   # dark outline
        # the legendary's glyph, small, orbiting a little inside (a 3-frame wobble) so the orb feels alive
        gx = 4 + int(round(math.sin(2 * math.pi * t / FRAMES)))
        gy = 4 + int(round(math.cos(2 * math.pi * t / FRAMES)))
        for x, y in glyph_pixels(sp, gx, gy):
            if 0 <= x < 16 and 0 <= y < 16 and px[x, y][3]: px[x, y] = mix(cg, (255, 255, 255), 0.35) + (255,)
        # highlight + twinkles
        px[4, 4] = (255, 255, 255, 255); px[5, 4] = mix(cg, (255, 255, 255), 0.7) + (255,)
        tw = [(1, 3), (14, 5), (3, 13), (13, 12), (8, 0), (15, 9)][(t * 2) % 6]
        px[tw[0], tw[1]] = cg + (255,)
        out.append(im)
    return out


def sigil_frames(sp):
    c1, c2, cg = (hexrgb(x) for x in PAL[sp])
    out = []
    for t in range(FRAMES):
        im = Image.new("RGBA", (16, 16), (0, 0, 0, 0)); px = im.load()
        cx = cy = 7.5; R = 7.0
        for y in range(16):
            for x in range(16):
                d = math.hypot(x - cx, y - cy)
                if d <= R:
                    ring = abs(d - (R - 1.2)) < 0.7
                    base = shade(mix((60, 56, 70), c1, 0.25), 0.8 + 0.25 * max(0, 1 - math.hypot(x - 4, y - 4) / 12))
                    px[x, y] = (mix(c1, cg, 0.2) if ring else base) + (255,)
                elif d <= R + 1.0:
                    px[x, y] = shade(c1, 0.3) + (255,)
        pulse = 0.5 + 0.5 * math.sin(2 * math.pi * t / FRAMES)
        for x, y in glyph_pixels(sp, 3, 3):
            px[x, y] = mix(c2, cg, pulse) + (255,)
        sweep = t / FRAMES * 30 - 8                         # a light sweep across the engraving
        for y in range(16):
            for x in range(16):
                if px[x, y][3] and abs((x + y) - sweep) < 1.2: px[x, y] = mix(px[x, y][:3], (255, 255, 255), 0.4) + (255,)
        out.append(im)
    return out


def essence_frames(ty):
    col = hexrgb(TYPE_COL[ty]); glow = mix(col, (255, 255, 255), 0.6); deep = shade(col, 0.45)
    out = []
    for t in range(FRAMES):
        im = Image.new("RGBA", (16, 16), (0, 0, 0, 0)); px = im.load()
        for y in range(5, 14):                               # a round-bottomed vial
            half = 4 if y < 12 else (3 if y == 12 else 2)
            for x in range(8 - half, 8 + half):
                lvl = 7 + int(round(0.6 * math.sin(2 * math.pi * t / FRAMES)))   # liquid surface bobs
                if y >= lvl: px[x, y] = shade(col, 0.75 + 0.35 * (x - (8 - half)) / (2 * half)) + (255,)
                else: px[x, y] = (210, 225, 235, 120)
            px[8 - half - 1 if y < 12 else 8 - half, y] = (150, 170, 185, 255); px[8 + half if y < 12 else 8 + half, y] = (120, 140, 160, 255)
        for x in range(6, 10): px[x, 3] = (150, 170, 185, 255)                    # neck
        for x in range(6, 10): px[x, 4] = (170, 190, 205, 255)
        for x in (6, 7, 8, 9): px[x, 2] = (120, 80, 50, 255)                       # cork
        px[7, 1] = (150, 100, 60, 255); px[8, 1] = (150, 100, 60, 255)
        for i, (bx, by) in enumerate(((6, 11), (9, 10), (7, 8))):                    # rising bubbles
            yy = by - ((t + i * 3) % FRAMES) // 2
            if 5 < yy < 14: px[bx, yy] = glow + (255,)
        px[5, 6] = (255, 255, 255, 255); px[5, 7] = (235, 245, 255, 255)           # glass highlight
        sp = [(1, 6), (14, 9), (2, 12), (13, 3)][t % 4]; px[sp[0], sp[1]] = glow + (200,)
        out.append(im)
    return out


# ---------------------------------------------------------------- particle textures (16x16, 4 frames each)
def mote_frames(sp):
    c1, c2, cg = (hexrgb(x) for x in PAL[sp])
    out = []
    for f in range(4):
        im = Image.new("RGBA", (16, 16), (0, 0, 0, 0)); px = im.load()
        s = [1, 2, 3, 2][f]                                  # twinkle: grows then shrinks
        # soft core + four arms, the arms' length follows the frame
        for dy in range(-s - 1, s + 2):
            for dx in range(-s - 1, s + 2):
                d = math.hypot(dx, dy)
                if d <= s + 0.6:
                    k = 1 - d / (s + 1.2)
                    px[8 + dx, 8 + dy] = mix(c1, cg, k) + (int(120 + 135 * k),)
        for i in range(1, 3 + s * 2):
            a = 255 - i * 22
            for dx, dy in ((i, 0), (-i, 0), (0, i), (0, -i)):
                if 0 <= 8 + dx < 16 and 0 <= 8 + dy < 16: px[8 + dx, 8 + dy] = mix(cg, c2, i / (3 + s * 2)) + (max(40, a),)
        if f in (1, 2):                                       # the legendary's own shape flickers in the middle of the twinkle
            g = GLYPH[sp]
            for y, row in enumerate(g):
                for x, c in enumerate(row):
                    if c == "#" and f == 2: px[3 + x, 3 + y] = mix(c2, cg, 0.5) + (150,)
        px[8, 8] = (255, 255, 255, 255)
        out.append(im)
    return out


def ring_frames(sp):
    c1, c2, cg = (hexrgb(x) for x in PAL[sp])
    out = []
    for f in range(4):
        im = Image.new("RGBA", (16, 16), (0, 0, 0, 0)); px = im.load()
        R = 3.5 + f * 1.3; th = 1.7 - f * 0.25
        for y in range(16):
            for x in range(16):
                d = math.hypot(x - 7.5, y - 7.5); e = abs(d - R)
                if e <= th:
                    k = 1 - e / th
                    ang = math.atan2(y - 7.5, x - 7.5)
                    band = 0.5 + 0.5 * math.sin(ang * 6 + f)         # alternating primary / secondary beads around the ring
                    px[x, y] = mix(mix(c1, c2, band), cg, k * 0.6) + (int(255 * (0.35 + 0.65 * k) * (1 - f * 0.18)),)
        out.append(im)
    return out


# ---------------------------------------------------------------- main
def main():
    rec = read_recipes()
    lang_path = f"{A}/lang/en_us.json"; lang = json.load(open(lang_path))
    types_done = {}
    for sid, r in rec.items():
        n = r["name"]
        # orb, sigil
        save_anim("item", f"{sid}_summoning_orb", orb_frames(sid), 2)
        save_anim("item", f"{sid}_sigil", sigil_frames(sid), 3)
        # particles
        for kind, fr in (("mote", mote_frames(sid)), ("ring", ring_frames(sid))):
            d = f"{A}/textures/particle"; os.makedirs(d, exist_ok=True)
            for i, f in enumerate(fr): f.save(f"{d}/{sid}_{kind}_{i}.png")
            jwrite(f"{A}/particles/{sid}_{kind}.json", {"textures": [f"mythlings:{sid}_{kind}_{i}" for i in range(4)]})
        # essence: one per type
        ty = r["type"]
        if ty not in types_done:
            save_anim("item", f"{ty}_essence", essence_frames(ty), 3); types_done[ty] = n
            lang[f"item.mythlings.{ty}_essence"] = f"{ty.capitalize()} Essence"
        # item definitions + models
        for iid in (f"{sid}_summoning_orb", f"{sid}_sigil", f"{ty}_essence"):
            jwrite(f"{A}/items/{iid}.json", {"model": {"type": "minecraft:model", "model": f"mythlings:item/{iid}"}})
            jwrite(f"{A}/models/item/{iid}.json", {"parent": "minecraft:item/generated", "textures": {"layer0": f"mythlings:item/{iid}"}})
        # recipe:  M G M / E S E / M G M
        jwrite(f"{D}/recipe/{sid}_summoning_orb.json", {
            "type": "minecraft:crafting_shaped", "category": "misc", "pattern": ["MGM", "ESE", "MGM"],
            "key": {"M": "mythlings:mythlite_ingot", "G": r["gate"], "E": f"mythlings:{ty}_essence", "S": f"mythlings:{sid}_sigil"},
            "result": {"id": f"mythlings:{sid}_summoning_orb", "count": 1}})
        lang[f"item.mythlings.{sid}_summoning_orb"] = f"{n} Summoning Orb"
        lang[f"item.mythlings.{sid}_sigil"] = f"Sigil of {n}"
        lang[f"particle.mythlings.{sid}_mote"] = f"{n} Mote"
    # tooltips (shown by the items; kept here so a translator has one place)
    for sid, r in rec.items():
        lang[f"tooltip.mythlings.{sid}_summoning_orb"] = f"Use on the altar of {r['name']}."
        lang[f"tooltip.mythlings.{sid}_sigil"] = "A key to a summoning orb. Found in shrine vaults and ancient structures."
    for ty in types_done: lang[f"tooltip.mythlings.{ty}_essence"] = f"Dropped by powerful wild {ty.capitalize()} Mythlings and by defeated legendaries."
    lang["message.mythlings.summon.wrong_altar"] = "The orb flickers. It answers to a different altar."
    lang["message.mythlings.summon.no_altar"] = "The orb hums, but nothing here answers. Find the altar of %s."
    lang["message.mythlings.summon.awake"] = "%s is already awake nearby."
    lang["message.mythlings.summon.busy"] = "A summoning is already under way here."
    lang["message.mythlings.summon.refund"] = "The ritual fades. Your orb falls back to the altar."
    lang["boss.mythlings.legendary"] = "%s  Lv.%s"
    json.dump(lang, open(lang_path, "w"), indent=2); open(lang_path, "a").write("\n")
    print(f"OK: {len(rec)} summoning orbs, {len(rec)} sigils, {len(types_done)} essences, {len(rec) * 2} particle types ({len(rec) * 8} frames), recipes, lang")


if __name__ == "__main__":
    main()
