#!/usr/bin/env python3
"""
Generates the Mythlite material family and animates every item/block texture.
Run from the repo root:  python3 tools/materials.py      (Python + Pillow only)

Writes (all under src/main/resources):
  textures/block|item/*.png + *.png.mcmeta   animated strips (N frames of 16x16, stacked vertically)
  models/block, blockstates, items/ (item definitions), models/item
  data/mythlings/loot_table/blocks, recipe, worldgen, tags
  lang entries (merged into assets/mythlings/lang/en_us.json)

Mythlite look: an opal-like crystal that shifts between teal and violet. Ores are stone with glowing crystal clusters
that pulse; ingots and blocks carry a light sweep. Existing orbs / form items get a shimmer so nothing is static.
"""
import json, math, os, random
from PIL import Image, ImageDraw

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
RES = os.path.join(ROOT, "src/main/resources")
A = os.path.join(RES, "assets/mythlings")
D = os.path.join(RES, "data/mythlings")
FRAMES = 8

def hexrgb(h): h = h.lstrip('#'); return tuple(int(h[i:i + 2], 16) for i in (0, 2, 4))
TEAL, VIOLET, DEEP, SHINE, GOLD = hexrgb("#38e0c6"), hexrgb("#8b5cf6"), hexrgb("#2a1a5c"), hexrgb("#eafffa"), hexrgb("#ffd86b")

def mix(a, b, t): t = max(0.0, min(1.0, t)); return tuple(int(a[i] + (b[i] - a[i]) * t) for i in range(3))
def shade(c, k): return tuple(max(0, min(255, int(v * k))) for v in c)
def opal(t):
    """teal <-> violet gradient with a deep core; t in 0..1"""
    return mix(DEEP, VIOLET, t * 2) if t < 0.5 else mix(VIOLET, TEAL, (t - 0.5) * 2)

def strip(frames):
    im = Image.new("RGBA", (16, 16 * len(frames)))
    for i, f in enumerate(frames): im.paste(f, (0, 16 * i))
    return im

# ------------------------------------------------------------ stone bases
def stone(seed, base, spread):
    r = random.Random(seed); im = Image.new("RGBA", (16, 16))
    for y in range(16):
        for x in range(16):
            v = r.uniform(-spread, spread)
            if (x * 7 + y * 3 + seed) % 11 == 0: v -= spread * 0.7
            im.putpixel((x, y), shade(base, 1 + v) + (255,))
    return im

CLUSTERS = [(3, 3), (10, 2), (7, 8), (12, 11), (3, 12)]
def crystal(im, cx, cy, phase, t, big):
    """small diamond-shaped crystal with a twinkling tip"""
    pts = [(0, -2), (-1, -1), (0, -1), (1, -1), (-1, 0), (0, 0), (1, 0), (0, 1)] if big else [(0, -1), (-1, 0), (0, 0), (1, 0), (0, 1)]
    pulse = 0.5 + 0.5 * math.sin(2 * math.pi * (t / FRAMES) + phase)
    for dx, dy in pts:
        x, y = cx + dx, cy + dy
        if 0 <= x < 16 and 0 <= y < 16:
            c = opal(0.25 + 0.5 * ((dx + dy + 3) / 6.0) + 0.2 * pulse)
            im.putpixel((x, y), shade(c, 0.85 + 0.35 * pulse) + (255,))
    if pulse > 0.8 and 0 <= cx < 16 and 0 <= cy < 16:
        im.putpixel((cx, cy), SHINE + (255,))   # twinkle

def ore_frames(seed, base, spread):
    out = []
    for t in range(FRAMES):
        im = stone(seed, base, spread)
        for i, (cx, cy) in enumerate(CLUSTERS): crystal(im, cx, cy, i * 1.3 + seed, t, big=(i % 2 == 0))
        out.append(im)
    return out

# ------------------------------------------------------------ blocks
def block_frames(raw=False):
    out = []
    for t in range(FRAMES):
        im = Image.new("RGBA", (16, 16)); r = random.Random(77 if not raw else 78)
        sweep = (t / FRAMES) * 40 - 12   # diagonal highlight band position
        for y in range(16):
            for x in range(16):
                if raw:
                    n = r.uniform(0.82, 1.1)
                    c = shade(mix((92, 84, 120), (70, 66, 92), ((x // 4 + y // 4) % 2)), n)
                    if r.random() < 0.10: c = mix(c, opal(r.random()), 0.8)
                else:
                    facet = ((x + y) // 4 + (x - y) // 5) % 5 / 4.0
                    c = shade(opal(0.15 + 0.7 * facet), 0.9 + r.uniform(-0.06, 0.06))
                    if x in (0, 15) or y in (0, 15): c = shade(c, 0.62)
                    elif x in (1, 14) or y in (1, 14): c = shade(c, 0.85)
                d = abs((x + y) - sweep)
                if d < 2: c = mix(c, SHINE, 0.55 if d < 1 else 0.25)
                im.putpixel((x, y), c + (255,))
        if raw:  # glinting veins
            for (vx, vy) in [(3, 3), (11, 4), (6, 10), (12, 12)]:
                k = 0.5 + 0.5 * math.sin(2 * math.pi * t / FRAMES + vx)
                im.putpixel((vx, vy), mix(TEAL, SHINE, k) + (255,)); im.putpixel((vx + 1, vy), VIOLET + (255,))
        out.append(im)
    return out

# ------------------------------------------------------------ items
def ingot_frames():
    out = []
    for t in range(FRAMES):
        im = Image.new("RGBA", (16, 16)); d = ImageDraw.Draw(im)
        top = [(2, 9), (6, 4), (14, 4), (10, 9)]; front = [(2, 9), (10, 9), (10, 12), (2, 12)]; side = [(10, 9), (14, 4), (14, 7), (10, 12)]
        d.polygon(top, fill=opal(0.78) + (255,)); d.polygon(front, fill=opal(0.42) + (255,)); d.polygon(side, fill=opal(0.18) + (255,))
        d.line([(2, 9), (6, 4), (14, 4), (14, 7), (10, 12), (2, 12), (2, 9)], fill=shade(DEEP, 0.9) + (255,))
        d.line([(10, 9), (10, 12)], fill=shade(DEEP, 1.1) + (255,)); d.line([(10, 9), (14, 4)], fill=opal(0.9) + (255,))
        sweep = t / FRAMES * 22 - 4
        for y in range(16):
            for x in range(16):
                if im.getpixel((x, y))[3] and abs((x + y) - sweep) < 1.5:
                    im.putpixel((x, y), mix(im.getpixel((x, y))[:3], SHINE, 0.6) + (255,))
        out.append(im)
    return out

def raw_frames():
    out = []
    mask = [(5, 3), (6, 3), (7, 3), (8, 3), (4, 4), (5, 4), (6, 4), (7, 4), (8, 4), (9, 4), (3, 5), (4, 5), (5, 5), (6, 5), (7, 5), (8, 5), (9, 5), (10, 5),
            (3, 6), (4, 6), (5, 6), (6, 6), (7, 6), (8, 6), (9, 6), (10, 6), (11, 6), (3, 7), (4, 7), (5, 7), (6, 7), (7, 7), (8, 7), (9, 7), (10, 7), (11, 7), (12, 7),
            (4, 8), (5, 8), (6, 8), (7, 8), (8, 8), (9, 8), (10, 8), (11, 8), (12, 8), (4, 9), (5, 9), (6, 9), (7, 9), (8, 9), (9, 9), (10, 9), (11, 9),
            (5, 10), (6, 10), (7, 10), (8, 10), (9, 10), (10, 10), (11, 10), (6, 11), (7, 11), (8, 11), (9, 11), (10, 11), (7, 12), (8, 12), (9, 12)]
    veins = [(6, 5), (9, 7), (5, 8), (8, 10), (10, 9)]
    for t in range(FRAMES):
        im = Image.new("RGBA", (16, 16)); r = random.Random(5)
        for (x, y) in mask:
            c = shade(mix((104, 96, 134), (62, 58, 86), (x + y) / 24.0), r.uniform(0.9, 1.08))
            if y == 3 or x == 3: c = shade(c, 1.12)
            im.putpixel((x, y), c + (255,))
        for i, (x, y) in enumerate(veins):
            k = 0.5 + 0.5 * math.sin(2 * math.pi * t / FRAMES + i * 1.1)
            im.putpixel((x, y), mix(opal(0.7), SHINE, k * 0.8) + (255,))
            if x + 1 < 16: im.putpixel((x + 1, y), opal(0.3 + 0.3 * k) + (255,))
        out.append(im)
    return out

def shimmer(path, frames=FRAMES, glow=True):
    """Animate an existing static 16x16 icon: a light sweep across it, plus a gentle pulse on its brightest pixels."""
    base = Image.open(path).convert("RGBA")
    if base.height != 16: base = base.crop((0, 0, 16, 16))   # already animated: use the first frame
    lum = lambda c: 0.3 * c[0] + 0.59 * c[1] + 0.11 * c[2]
    out = []
    for t in range(frames):
        im = base.copy(); sweep = t / frames * 36 - 10
        for y in range(16):
            for x in range(16):
                r, g, b, a = base.getpixel((x, y))
                if a == 0: continue
                c = (r, g, b)
                if glow and lum(c) > 150: c = shade(c, 1 + 0.12 * math.sin(2 * math.pi * t / frames))
                d = abs((x + y) - sweep)
                if d < 1.6: c = mix(c, (255, 255, 255), 0.45 if d < 0.8 else 0.2)
                im.putpixel((x, y), tuple(int(v) for v in c) + (a,))
        out.append(im)
    return out

# ------------------------------------------------------------ writers
def save_anim(kind, name, frames, frametime=3, interpolate=False):
    d = f"{A}/textures/{kind}"; os.makedirs(d, exist_ok=True)
    strip(frames).save(f"{d}/{name}.png")
    json.dump({"animation": {"frametime": frametime, "interpolate": interpolate}}, open(f"{d}/{name}.png.mcmeta", "w"))

def jwrite(path, obj):
    os.makedirs(os.path.dirname(path), exist_ok=True); json.dump(obj, open(path, "w"), indent=2)

BLOCKS = {  # id: display name
    "mythlite_ore": "Mythlite Ore", "deepslate_mythlite_ore": "Deepslate Mythlite Ore",
    "raw_mythlite_block": "Block of Raw Mythlite", "mythlite_block": "Block of Mythlite",
}
ITEMS = {"raw_mythlite": "Raw Mythlite", "mythlite_ingot": "Mythlite Ingot"}
ANIMATED_EXISTING = ["basic_orb", "improved_orb", "advanced_orb", "rare_orb", "legendary_orb", "event_orb", "sealed_orb", "mega_core", "max_crystal"]

def main():
    # textures
    save_anim("block", "mythlite_ore", ore_frames(11, (128, 128, 132), 0.09), 3)
    save_anim("block", "deepslate_mythlite_ore", ore_frames(23, (82, 82, 90), 0.11), 3)
    save_anim("block", "mythlite_block", block_frames(), 3)
    save_anim("block", "raw_mythlite_block", block_frames(raw=True), 4)
    save_anim("item", "raw_mythlite", raw_frames(), 4)
    save_anim("item", "mythlite_ingot", ingot_frames(), 3)
    for n in ANIMATED_EXISTING:
        p = f"{A}/textures/item/{n}.png"
        legend = n in ("legendary_orb", "event_orb", "mega_core", "max_crystal")
        save_anim("item", n, shimmer(p, glow=True), 2 if legend else 4)

    # blocks: blockstate, model, item definition, loot table
    for b, name in BLOCKS.items():
        jwrite(f"{A}/blockstates/{b}.json", {"variants": {"": {"model": f"mythlings:block/{b}"}}})
        jwrite(f"{A}/models/block/{b}.json", {"parent": "minecraft:block/cube_all", "textures": {"all": f"mythlings:block/{b}"}})
        jwrite(f"{A}/items/{b}.json", {"model": {"type": "minecraft:model", "model": f"mythlings:block/{b}"}})
        if b.endswith("ore"):
            drop = {"type": "minecraft:alternatives", "children": [
                {"type": "minecraft:item", "name": f"mythlings:{b}", "conditions": [{"condition": "minecraft:match_tool", "predicate": {
                    "predicates": {"minecraft:enchantments": [{"enchantments": "minecraft:silk_touch", "levels": {"min": 1}}]}}}]},
                {"type": "minecraft:item", "name": "mythlings:raw_mythlite", "functions": [
                    {"function": "minecraft:apply_bonus", "enchantment": "minecraft:fortune", "formula": "minecraft:ore_drops"},
                    {"function": "minecraft:explosion_decay"}]}]}
            pools = [{"rolls": 1, "entries": [drop]}]
        else:
            pools = [{"rolls": 1, "entries": [{"type": "minecraft:item", "name": f"mythlings:{b}"}],
                      "conditions": [{"condition": "minecraft:survives_explosion"}]}]
        jwrite(f"{D}/loot_table/blocks/{b}.json", {"type": "minecraft:block", "pools": pools, "random_sequence": f"mythlings:blocks/{b}"})
    for i in ITEMS:
        jwrite(f"{A}/items/{i}.json", {"model": {"type": "minecraft:model", "model": f"mythlings:item/{i}"}})
        jwrite(f"{A}/models/item/{i}.json", {"parent": "minecraft:item/generated", "textures": {"layer0": f"mythlings:item/{i}"}})

    # tags: pickaxe, iron tier
    vals = [f"mythlings:{b}" for b in BLOCKS]
    jwrite(f"{RES}/data/minecraft/tags/block/mineable/pickaxe.json", {"replace": False, "values": vals})
    jwrite(f"{RES}/data/minecraft/tags/block/needs_iron_tool.json", {"replace": False, "values": vals})

    # worldgen: shipped inside the MOD (the mod must work without the datapack). Added to overworld biomes by Fabric BiomeModifications.
    jwrite(f"{D}/worldgen/configured_feature/ore_mythlite.json", ore_cfg(6, 0.25))
    jwrite(f"{D}/worldgen/configured_feature/ore_mythlite_buried.json", ore_cfg(9, 0.0))
    jwrite(f"{D}/worldgen/placed_feature/ore_mythlite.json", {"feature": "mythlings:ore_mythlite", "placement": [
        {"type": "minecraft:count", "count": 3}, {"type": "minecraft:in_square"},
        {"type": "minecraft:height_range", "height": {"type": "minecraft:trapezoid", "min_inclusive": {"absolute": -64}, "max_inclusive": {"absolute": 32}}},
        {"type": "minecraft:biome"}]})
    jwrite(f"{D}/worldgen/placed_feature/ore_mythlite_buried.json", {"feature": "mythlings:ore_mythlite_buried", "placement": [
        {"type": "minecraft:rarity_filter", "chance": 3}, {"type": "minecraft:in_square"},
        {"type": "minecraft:height_range", "height": {"type": "minecraft:uniform", "min_inclusive": {"absolute": -64}, "max_inclusive": {"absolute": -8}}},
        {"type": "minecraft:biome"}]})

    # recipes
    R = f"{D}/recipe"
    for n, src in (("mythlite_ingot_from_smelting", 200), ("mythlite_ingot_from_blasting", 100)):
        jwrite(f"{R}/{n}.json", {"type": "minecraft:smelting" if src == 200 else "minecraft:blasting", "category": "misc",
                                 "ingredient": "mythlings:raw_mythlite", "result": {"id": "mythlings:mythlite_ingot"}, "experience": 1.0, "cookingtime": src})
    jwrite(f"{R}/mythlite_ingot_from_ore_smelting.json", {"type": "minecraft:smelting", "category": "misc",
           "ingredient": ["mythlings:mythlite_ore", "mythlings:deepslate_mythlite_ore"], "result": {"id": "mythlings:mythlite_ingot"}, "experience": 1.0, "cookingtime": 200})
    jwrite(f"{R}/mythlite_ingot_from_ore_blasting.json", {"type": "minecraft:blasting", "category": "misc",
           "ingredient": ["mythlings:mythlite_ore", "mythlings:deepslate_mythlite_ore"], "result": {"id": "mythlings:mythlite_ingot"}, "experience": 1.0, "cookingtime": 100})
    compress = [("mythlite_block", "mythlite_ingot", "mythlite_ingot_from_block"), ("raw_mythlite_block", "raw_mythlite", "raw_mythlite_from_block")]
    for blk, item, unpack in compress:
        jwrite(f"{R}/{blk}.json", {"type": "minecraft:crafting_shaped", "category": "building", "pattern": ["###", "###", "###"],
                                   "key": {"#": f"mythlings:{item}"}, "result": {"id": f"mythlings:{blk}", "count": 1}})
        jwrite(f"{R}/{unpack}.json", {"type": "minecraft:crafting_shapeless", "category": "misc", "ingredients": [f"mythlings:{blk}"],
                                      "result": {"id": f"mythlings:{item}", "count": 9}})
    # Transformation items are gated by Mythlite (and other late-game drops), NOT by Mythling level.
    jwrite(f"{R}/mega_core.json", {"type": "minecraft:crafting_shaped", "category": "misc", "pattern": ["ELE", "LSL", "ELE"],
           "key": {"E": "minecraft:echo_shard", "L": "mythlings:mythlite_ingot", "S": "minecraft:nether_star"},
           "result": {"id": "mythlings:mega_core", "count": 1}})
    jwrite(f"{R}/max_crystal.json", {"type": "minecraft:crafting_shaped", "category": "misc", "pattern": ["BMB", "LHL", "BMB"],
           "key": {"B": "minecraft:breeze_rod", "M": "mythlings:mythlite_block", "L": "mythlings:mythlite_ingot", "H": "minecraft:heavy_core"},
           "result": {"id": "mythlings:max_crystal", "count": 1}})

    # lang
    lp = f"{A}/lang/en_us.json"; lang = json.load(open(lp))
    for b, n in BLOCKS.items(): lang[f"block.mythlings.{b}"] = n
    for i, n in ITEMS.items(): lang[f"item.mythlings.{i}"] = n
    lang["itemGroup.mythlings"] = "Mythlings"
    json.dump(lang, open(lp, "w"), indent=2)
    print("OK: materials generated:", len(BLOCKS), "blocks,", len(ITEMS), "items,", len(ANIMATED_EXISTING), "existing items animated")

def ore_cfg(size, discard):
    return {"type": "minecraft:ore", "config": {"size": size, "discard_chance_on_air_exposure": discard, "targets": [
        {"target": {"predicate_type": "minecraft:tag_match", "tag": "minecraft:stone_ore_replaceables"}, "state": {"Name": "mythlings:mythlite_ore"}},
        {"target": {"predicate_type": "minecraft:tag_match", "tag": "minecraft:deepslate_ore_replaceables"}, "state": {"Name": "mythlings:deepslate_mythlite_ore"}}]}}

if __name__ == "__main__":
    main()
