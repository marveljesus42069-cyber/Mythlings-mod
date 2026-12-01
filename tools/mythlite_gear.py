#!/usr/bin/env python3
"""
Mythlite armor + tools + Mythling Tracker: icons (animated 16x16 strips), armor layer textures (64x32), equipment asset,
item definitions, item models, recipes, vanilla item tags, repair tag and lang entries.
Run from the repo root:  python3 tools/mythlite_gear.py        (Python + Pillow only; safe to re-run)
"""
import json, math, os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from PIL import Image
from materials import A, D, FRAMES, opal, mix, shade, SHINE, GOLD, DEEP, save_anim, jwrite

OUTLINE = (24, 14, 52); WOOD = (118, 80, 44)

def blank(): return {}
def put(c, x, y, k):
    if 0 <= x < 16 and 0 <= y < 16: c[(x, y)] = k
def line(c, a, b, k, thick=1):
    n = max(abs(b[0] - a[0]), abs(b[1] - a[1])) or 1
    for i in range(n + 1):
        x = round(a[0] + (b[0] - a[0]) * i / n); y = round(a[1] + (b[1] - a[1]) * i / n)
        put(c, x, y, k)
        if thick > 1: put(c, x + 1, y, k)
def rows(c, spans, k):
    for y, (x0, x1) in spans.items():
        for x in range(x0, x1 + 1): put(c, x, y, k)
def ascii_mask(rows_):
    c = {}
    for y, r in enumerate(rows_):
        for x, ch in enumerate(r.ljust(16)[:16]):
            if ch != '.': c[(x, y)] = ch
    return c
def outline(c):
    out = dict(c)
    for (x, y) in c:
        for dx in (-1, 0, 1):
            for dy in (-1, 0, 1):
                p = (x + dx, y + dy)
                if p not in c and 0 <= p[0] < 16 and 0 <= p[1] < 16: out[p] = 'o'
    return out

def render(c, t):
    im = Image.new("RGBA", (16, 16))
    sweep = t / FRAMES * 30 - 8
    for (x, y), k in c.items():
        if k == 'o': col = OUTLINE
        elif k == 'h': col = shade(WOOD, 0.85 + 0.25 * (((x + y) % 3) / 2))
        elif k == 'g': col = GOLD
        elif k == 'e': col = shade(DEEP, 1.5)
        else:
            col = opal(0.5 + 0.5 * math.sin(2 * math.pi * (((x + y * 2) / 22.0) + t / FRAMES)))
            if k == 'd': col = shade(col, 0.7)
            if abs((x + y) - sweep) < 1.3: col = mix(col, SHINE, 0.55)
        im.putpixel((x, y), tuple(col) + (255,))
    return im

HELMET = ascii_mask(["", "", "....oooooooo....", "...o########o...", "..o##########o..", "..o##########o..", "..o##########o..", "..o##########o..",
                     "..o###oooo###o..", "..o##o....o##o..", "..oo........oo.."])
CHEST = ascii_mask(["", "..ooo......ooo..", ".o###oo..oo###o.", ".o####oooo####o.", ".o############o.", ".o############o.", ".oo##########oo.",
                    "..o##########o..", "..o####gg####o..", "..o##########o..", "..o##########o..", "..o##########o..", "..oo########oo..", "...oooooooooo..."])
LEGS = ascii_mask(["", "..oooooooooooo..", "..o####gg####o..", "..o##########o..", "..o##########o..", "..o####oo####o..", "..o####oo####o..",
                   "..o###o..o###o..", "..o###o..o###o..", "..o###o..o###o..", "..o###o..o###o..", "..o###o..o###o..", "..o###o..o###o..", "..oooo....oooo.."])
BOOTS = ascii_mask(["", "", "", "", "", "", "..oooo....oooo..", "..o##o....o##o..", "..o##o....o##o..", "..o##o....o##o..",
                    "..o##oo...o##oo.", ".o#####o.o#####o", ".o#####o.o#####o", ".ooooooo.ooooooo"])

def tool_sword():
    c = blank(); line(c, (6, 8), (13, 1), '#', 2); put(c, 14, 0, '#'); line(c, (3, 7), (7, 11), 'e'); line(c, (4, 10), (2, 12), 'h'); put(c, 1, 13, 'g'); put(c, 2, 13, 'h')
    return outline(c)
def tool_pickaxe():
    c = blank(); line(c, (3, 13), (11, 5), 'h')
    for p in [(3, 6), (4, 5), (5, 4), (6, 3), (7, 3), (8, 3), (9, 3), (10, 4), (11, 5), (12, 6), (13, 7), (13, 8)]: put(c, *p, '#')
    for p in [(4, 6), (5, 5), (6, 4), (7, 4), (8, 4), (9, 4), (10, 5), (11, 6), (12, 7)]: put(c, *p, 'd')
    return outline(c)
def tool_axe():
    c = blank(); line(c, (3, 13), (10, 6), 'h'); rows(c, {2: (9, 12), 3: (8, 13), 4: (8, 13), 5: (9, 12), 6: (10, 11)}, '#'); rows(c, {3: (9, 10), 4: (9, 10)}, 'd')
    return outline(c)
def tool_shovel():
    c = blank(); line(c, (3, 13), (10, 7), 'h'); rows(c, {2: (11, 12), 3: (10, 13), 4: (10, 13), 5: (10, 13), 6: (11, 12)}, '#'); put(c, 11, 7, 'e')
    return outline(c)
def tool_hoe():
    c = blank(); line(c, (3, 13), (11, 5), 'h'); rows(c, {3: (8, 13), 4: (8, 9)}, '#'); put(c, 13, 4, '#'); rows(c, {4: (10, 12)}, 'd')
    return outline(c)
def tool_tracker():
    c = blank()
    for y in range(16):
        for x in range(16):
            d = math.hypot(x - 7.5, y - 7.5)
            if 5.0 <= d <= 6.8: c[(x, y)] = '#'
            elif d < 5.0: c[(x, y)] = 'e'
    line(c, (7, 8), (11, 4), 'g'); line(c, (7, 8), (4, 11), '#'); put(c, 7, 7, 'g')
    return outline(c)

ICONS = {"mythlite_helmet": (HELMET, False), "mythlite_chestplate": (CHEST, False), "mythlite_leggings": (LEGS, False), "mythlite_boots": (BOOTS, False),
         "mythlite_sword": (tool_sword(), True), "mythlite_pickaxe": (tool_pickaxe(), True), "mythlite_axe": (tool_axe(), True),
         "mythlite_shovel": (tool_shovel(), True), "mythlite_hoe": (tool_hoe(), True), "mythling_tracker": (tool_tracker(), True)}

NAMES = {"mythlite_helmet": "Mythlite Helmet", "mythlite_chestplate": "Mythlite Chestplate", "mythlite_leggings": "Mythlite Leggings",
         "mythlite_boots": "Mythlite Boots", "mythlite_sword": "Mythlite Sword", "mythlite_pickaxe": "Mythlite Pickaxe", "mythlite_axe": "Mythlite Axe",
         "mythlite_shovel": "Mythlite Shovel", "mythlite_hoe": "Mythlite Hoe", "mythling_tracker": "Mythling Tracker"}

# ------------------------------------------------------------ armor layer textures (64x32, standard biped UV)
def layer(dark):
    im = Image.new("RGBA", (64, 32))
    rects = [(0, 0, 32, 16), (16, 16, 24, 16), (40, 16, 16, 16), (0, 16, 16, 16)]   # head, body, arm, leg unwraps
    for (x0, y0, w, h) in rects:
        for y in range(y0, y0 + h):
            for x in range(x0, x0 + w):
                cx, cy = (x - x0) // 4, (y - y0) // 4        # 4px crystal facets with a seam between them
                v = 0.5 + 0.5 * math.sin((cx * 1.9 + cy * 2.7) + ((x - x0) % 4 + (y - y0) % 4) * 0.35)
                col = opal(0.15 + 0.7 * v)
                if (x - x0) % 4 == 0 or (y - y0) % 4 == 0: col = shade(col, 0.62)
                if (y - y0) >= h - 2: col = mix(col, GOLD, 0.55)      # gold trim at the hem of every part
                if dark: col = shade(col, 0.82)
                im.putpixel((x, y), tuple(col) + (255,))
    return im

def main():
    for name, (mask, outlined) in ICONS.items():
        save_anim("item", name, [render(mask, t) for t in range(FRAMES)], 3)
        jwrite(f"{A}/items/{name}.json", {"model": {"type": "minecraft:model", "model": f"mythlings:item/{name}"}})
        jwrite(f"{A}/models/item/{name}.json", {"parent": "minecraft:item/generated", "textures": {"layer0": f"mythlings:item/{name}"}})

    for sub, dark in (("humanoid", False), ("humanoid_leggings", True)):
        os.makedirs(f"{A}/textures/entity/equipment/{sub}", exist_ok=True)
        layer(dark).save(f"{A}/textures/entity/equipment/{sub}/mythlite.png")
    jwrite(f"{A}/equipment/mythlite.json", {"layers": {"humanoid": [{"texture": "mythlings:mythlite"}], "humanoid_leggings": [{"texture": "mythlings:mythlite"}]}})

    R = f"{D}/recipe"; ING = "mythlings:mythlite_ingot"
    def shaped(name, pattern, key, cat="equipment"):
        jwrite(f"{R}/{name}.json", {"type": "minecraft:crafting_shaped", "category": cat, "pattern": pattern, "key": key, "result": {"id": f"mythlings:{name}", "count": 1}})
    I = {"#": ING}; IS = {"#": ING, "S": "minecraft:stick"}
    shaped("mythlite_helmet", ["###", "# #"], I); shaped("mythlite_chestplate", ["# #", "###", "###"], I)
    shaped("mythlite_leggings", ["###", "# #", "# #"], I); shaped("mythlite_boots", ["# #", "# #"], I)
    shaped("mythlite_sword", ["#", "#", "S"], IS); shaped("mythlite_pickaxe", ["###", " S ", " S "], IS)
    shaped("mythlite_axe", ["##", "#S", " S"], IS); shaped("mythlite_shovel", ["#", "S", "S"], IS); shaped("mythlite_hoe", ["##", " S", " S"], IS)
    jwrite(f"{R}/mythling_tracker.json", {"type": "minecraft:crafting_shapeless", "category": "misc",
           "ingredients": ["minecraft:compass", ING, "minecraft:amethyst_shard"], "result": {"id": "mythlings:mythling_tracker", "count": 1}})

    jwrite(f"{D}/tags/item/repairs_mythlite_gear.json", {"replace": False, "values": [ING]})
    M = "mythlings:"
    for tag, ids in {"swords": ["sword"], "pickaxes": ["pickaxe"], "axes": ["axe"], "shovels": ["shovel"], "hoes": ["hoe"], "head_armor": ["helmet"],
                     "chest_armor": ["chestplate"], "leg_armor": ["leggings"], "foot_armor": ["boots"]}.items():
        jwrite(f"{os.path.dirname(D)}/minecraft/tags/item/{tag}.json", {"replace": False, "values": [M + "mythlite_" + i for i in ids]})
    jwrite(f"{os.path.dirname(D)}/minecraft/tags/item/trimmable_armor.json", {"replace": False, "values": [M + f"mythlite_{p}" for p in ("helmet", "chestplate", "leggings", "boots")]})

    lp = f"{A}/lang/en_us.json"; lang = json.load(open(lp))
    for i, n in NAMES.items(): lang[f"item.mythlings.{i}"] = n
    json.dump(lang, open(lp, "w"), indent=2)
    print("mythlite gear written:", ", ".join(NAMES))

if __name__ == "__main__":
    main()
