#!/usr/bin/env python3
"""HD (64px, animated opal sheen) Mythlite armour, tools, tracker and wings icons, plus richer armour-layer and wing-model textures.
Run from the repo root AFTER mythlite_gear.py (it overwrites its 16px icons):  python3 tools/gear_hd.py"""
import math, os, sys
import numpy as np
from PIL import Image, ImageDraw, ImageChops, ImageFilter
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import items_hd as H
from items_hd import *

TEAL = hx("#2fd0c2"); TEAL_D = hx("#0c5f6e"); TEAL_L = hx("#c8fff8"); GOLD = hx("#f2c94c"); GOLD_D = hx("#a8761a"); VIO = hx("#8f5bff"); WOOD = hx("#7a4f2c"); WOOD_D = hx("#4a2e18")
OUT = H.OUT

def facets(L, pts, base=TEAL, k=0.0):
    """A crystal-armour plate: gradient from light (top-left) to deep (bottom), edge highlight."""
    fill_grad(L, mask_poly(pts), lit(base, .35 + k), sh(base, .55 + k), min(p[1] for p in pts), max(p[1] for p in pts), x_tilt=.15)
    d = ImageDraw.Draw(L.im)
    d.line([(x * SS, y * SS) for x, y in pts] + [(pts[0][0] * SS, pts[0][1] * SS)], fill=tuple(lit(base, .6)) + (200,), width=int(.9 * SS))

def trim(L, pts, w=2.0): ImageDraw.Draw(L.im).line([(x * SS, y * SS) for x, y in pts], fill=tuple(GOLD) + (255,), width=int(w * SS))

def gemstone(L, x, y, r, col=VIO, t=0.0):
    g = Layer(); sphere(g, x, y, r, col, rim=lit(col, .6), gloss=1.0); glow(g, col, 3, .7 + .25 * math.sin(t)); L.over(g)

def sheen(L, t, strength=.5):
    """A diagonal highlight sweeping across the icon (clipped to its alpha), plus opal hue drift."""
    a = np.array(L.im.getchannel("A"), np.float32) / 255.0
    yy, xx = np.mgrid[0:W, 0:W].astype(np.float32)
    pos = (t / FR) * 2.4 * W - 0.7 * W
    band = np.exp(-(((xx + yy * .6) - pos) / (0.09 * W)) ** 2)
    arr = np.array(L.im, np.float32)
    arr[..., :3] = np.clip(arr[..., :3] + band[..., None] * 255 * strength * a[..., None], 0, 255)
    L.im = Image.fromarray(arr.astype(np.uint8), "RGBA")

def wrap(draw_fn, glow_c=TEAL):
    def f(t):
        L = Layer(); draw_fn(L, t * 2 * math.pi / FR)
        g = Layer(); g.im = L.im.copy(); glow(g, glow_c, 3, .35); L = g
        sheen(L, t); return finish(L, (10, 24, 36))
    return f

# ---------------------------------------------------------------- armour
def helmet(L, t):
    facets(L, [(12, 40), (12, 26), (20, 14), (32, 10), (44, 14), (52, 26), (52, 40), (44, 40), (42, 33), (22, 33), (20, 40)])
    facets(L, [(22, 33), (42, 33), (40, 44), (24, 44)], TEAL_D)
    fill_flat(L, mask_poly([(24, 28), (40, 28), (38, 34), (26, 34)]), (6, 14, 22))                          # visor
    fill_flat(L, mask_poly([(25, 29), (39, 29), (38, 31), (26, 31)]), hx("#7dffee"), 230)
    facets(L, [(29, 4), (35, 4), (36, 18), (28, 18)], GOLD)                                                   # crest
    facets(L, [(24, 12), (28, 6), (30, 18)], TEAL_L); facets(L, [(40, 12), (36, 6), (34, 18)], TEAL_L)
    trim(L, [(12, 40), (20, 40)]); trim(L, [(44, 40), (52, 40)]); gemstone(L, 32, 20, 3.2, VIO, t)
def chestplate(L, t):
    facets(L, [(10, 14), (24, 10), (32, 16), (40, 10), (54, 14), (56, 28), (48, 30), (48, 54), (16, 54), (16, 30), (8, 28)])
    facets(L, [(22, 24), (42, 24), (40, 46), (24, 46)], TEAL_D)
    facets(L, [(6, 12), (18, 8), (22, 18), (10, 24)], TEAL_L); facets(L, [(58, 12), (46, 8), (42, 18), (54, 24)], TEAL_L)   # pauldrons
    trim(L, [(16, 50), (48, 50)], 2.6); trim(L, [(22, 24), (32, 18), (42, 24)], 1.6)
    for x in (22, 28, 36, 42): fill_flat(L, mask_poly([(x, 36), (x + 3, 36), (x + 1.5, 46)]), hx("#0a8fa0"), 150)
    gemstone(L, 32, 32, 5.2, VIO, t)
def leggings(L, t):
    facets(L, [(14, 10), (50, 10), (52, 26), (38, 26), (36, 20), (28, 20), (26, 26), (12, 26)])
    facets(L, [(12, 26), (26, 26), (24, 54), (12, 54)], TEAL); facets(L, [(38, 26), (52, 26), (52, 54), (40, 54)], TEAL)
    facets(L, [(26, 26), (38, 26), (36, 20), (28, 20)], TEAL_D)
    trim(L, [(14, 12), (50, 12)], 2.6); trim(L, [(12, 50), (24, 50)]); trim(L, [(40, 50), (52, 50)]); gemstone(L, 32, 15, 2.8, VIO, t)
def boots(L, t):
    for dx in (0, 26):
        facets(L, [(8 + dx, 14), (22 + dx, 14), (22 + dx, 38), (30 + dx, 42), (30 + dx, 52), (6 + dx, 52), (6 + dx, 38), (8 + dx, 38)])
        facets(L, [(6 + dx, 44), (30 + dx, 44), (30 + dx, 52), (6 + dx, 52)], TEAL_D)
        trim(L, [(8 + dx, 18), (22 + dx, 18)], 2.2); fill_flat(L, mask_poly([(10 + dx, 26), (14 + dx, 24), (14 + dx, 36), (10 + dx, 36)]), TEAL_L, 150)
        gemstone(L, 15 + dx, 22, 1.8, VIO, t)

# ---------------------------------------------------------------- tools: a diagonal handle (lower-left to upper-right), crystal head
def handle(L, a, b, w=3.6):
    ImageDraw.Draw(L.im).line([(a[0] * SS, a[1] * SS), (b[0] * SS, b[1] * SS)], fill=tuple(WOOD_D) + (255,), width=int((w + 1.4) * SS))
    ImageDraw.Draw(L.im).line([(a[0] * SS, a[1] * SS), (b[0] * SS, b[1] * SS)], fill=tuple(WOOD) + (255,), width=int(w * SS))
    ImageDraw.Draw(L.im).line([((a[0] - .6) * SS, (a[1] - .6) * SS), ((b[0] - .6) * SS, (b[1] - .6) * SS)], fill=tuple(lit(WOOD, .3)) + (200,), width=int(1.1 * SS))
    for i in range(1, 5):                                                                                       # gold wraps
        x = a[0] + (b[0] - a[0]) * i / 5.5; y = a[1] + (b[1] - a[1]) * i / 5.5
        if i % 2: ImageDraw.Draw(L.im).ellipse([(x - 2) * SS, (y - 2) * SS, (x + 2) * SS, (y + 2) * SS], fill=tuple(GOLD) + (255,))
def sword(L, t):
    facets(L, [(34, 36), (56, 6), (58, 4), (60, 6), (58, 10), (40, 40)])                                     # blade
    ImageDraw.Draw(L.im).line([(38 * SS, 34 * SS), (56 * SS, 9 * SS)], fill=tuple(TEAL_L) + (230,), width=int(1.4 * SS))
    facets(L, [(28, 36), (36, 30), (44, 38), (40, 44), (34, 40), (30, 44)], GOLD)                             # crossguard
    handle(L, (14, 56), (32, 38), 4.2)
    gemstone(L, 10, 58, 3.4, VIO, t); gemstone(L, 37, 37, 2.2, hx("#7dffee"), t)
def pickaxe(L, t):
    handle(L, (12, 58), (46, 22), 4.2)
    facets(L, [(10, 22), (22, 10), (40, 8), (54, 16), (60, 30), (52, 26), (42, 20), (30, 20), (18, 28)])
    facets(L, [(22, 10), (40, 8), (42, 14), (26, 16)], TEAL_L); gemstone(L, 38, 22, 3.4, VIO, t)
    trim(L, [(40, 26), (52, 36)], 2.4)
def axe(L, t):
    handle(L, (12, 58), (44, 18), 4.2)
    facets(L, [(30, 6), (52, 4), (60, 20), (52, 36), (34, 34), (40, 20)])
    facets(L, [(30, 6), (52, 4), (54, 12), (38, 14)], TEAL_L); trim(L, [(34, 34), (40, 20), (30, 6)], 2.2); gemstone(L, 46, 20, 3.2, VIO, t)
def shovel(L, t):
    handle(L, (12, 58), (40, 28), 4.2)
    facets(L, [(36, 28), (46, 12), (56, 10), (60, 20), (54, 36), (44, 40), (38, 36)])
    facets(L, [(46, 12), (56, 10), (58, 16), (48, 20)], TEAL_L); trim(L, [(36, 28), (42, 36)], 2.2); gemstone(L, 48, 28, 3.0, VIO, t)
def hoe(L, t):
    handle(L, (12, 58), (46, 22), 4.2)
    facets(L, [(24, 8), (44, 6), (58, 16), (46, 18), (36, 16), (28, 22), (24, 20)])
    facets(L, [(24, 8), (44, 6), (46, 11), (28, 14)], TEAL_L); gemstone(L, 46, 22, 3.0, VIO, t)
def tracker(L, t):
    sphere(L, 32, 32, 24, TEAL_D, rim=TEAL_L, ambient=.5)
    d = ImageDraw.Draw(L.im); d.ellipse([10 * SS, 10 * SS, 54 * SS, 54 * SS], outline=tuple(GOLD) + (255,), width=int(2.6 * SS))
    d.ellipse([15 * SS, 15 * SS, 49 * SS, 49 * SS], outline=tuple(TEAL_L) + (200,), width=int(1 * SS))
    for i in range(8):
        a = i * math.pi / 4; r0, r1 = 20, 23 if i % 2 else 24.5
        d.line([((32 + r0 * math.cos(a)) * SS, (32 + r0 * math.sin(a)) * SS), ((32 + r1 * math.cos(a)) * SS, (32 + r1 * math.sin(a)) * SS)], fill=tuple(GOLD) + (255,), width=int(1.6 * SS))
    a = t * 0.8
    needle = [(32 + 16 * math.cos(a), 32 + 16 * math.sin(a)), (32 + 3 * math.cos(a + 1.57), 32 + 3 * math.sin(a + 1.57)), (32 - 10 * math.cos(a), 32 - 10 * math.sin(a)), (32 + 3 * math.cos(a - 1.57), 32 + 3 * math.sin(a - 1.57))]
    facets(L, needle, hx("#ff5a7a")); gemstone(L, 32, 32, 3, hx("#ffffff"), t)

# ---------------------------------------------------------------- wings: a great pair of crystal wings, clasped at a central gem
def wings(L, t):
    fl = math.sin(t) * 2.5
    for s in (-1, 1):
        def P(x, y): return (32 + s * x, y + (fl * (x / 28.0) if x > 6 else 0))
        arm = [P(6, 22), P(14, 12), P(30, 6), P(31, 10), P(16, 18), P(8, 28)]
        facets(L, arm, GOLD)
        for i, (x1, y1, x0, y0) in enumerate(((31, 9, 14, 20), (28, 9, 12, 26), (24, 9, 10, 32), (19, 11, 10, 38), (14, 13, 9, 44))):   # blade feathers fanning down and in
            col = TEAL if i % 2 == 0 else hx("#5fe8da")
            facets(L, [P(x1 + 1, y1), P(x1 - 3, y1), P(x0 - 2, y0 + 12 - i), P(x0 + 1, y0 + 14 - i)], col, .05 * i)
        facets(L, [P(6, 22), P(10, 26), P(9, 46), P(5, 40)], TEAL_D)
    facets(L, [(26, 18), (38, 18), (36, 40), (28, 40)], TEAL_D); trim(L, [(26, 18), (38, 18)], 2); trim(L, [(28, 40), (36, 40)], 2)
    gemstone(L, 32, 29, 5.0, VIO, t)
    for (x, y) in ((8, 8), (56, 10), (6, 50), (58, 48)): star(L, x, y, 2.2 + 1.4 * math.sin(t + x), (220, 255, 255), 200)

ICONS = {"mythlite_helmet": helmet, "mythlite_chestplate": chestplate, "mythlite_leggings": leggings, "mythlite_boots": boots, "mythlite_sword": sword,
         "mythlite_pickaxe": pickaxe, "mythlite_axe": axe, "mythlite_shovel": shovel, "mythlite_hoe": hoe, "mythling_tracker": tracker, "mythlite_wings": wings}

def save_strip(name, fn):
    strip = Image.new("RGBA", (N, N * FR))
    for t in range(FR): strip.paste(fn(t), (0, t * N))
    strip.save(os.path.join(OUT, name + ".png"))
    open(os.path.join(OUT, name + ".png.mcmeta"), "w").write('{"animation": {"frametime": 3, "interpolate": false}}')

# ---------------------------------------------------------------- armour layer (64x32) and wing model texture (64x32, elytra layout)
def layer_tex(dark):
    from mythlite_gear import opal, shade, mix, GOLD as G
    im = Image.new("RGBA", (64, 32))
    for (x0, y0, w, h) in [(0, 0, 32, 16), (16, 16, 24, 16), (40, 16, 16, 16), (0, 16, 16, 16)]:
        for y in range(y0, y0 + h):
            for x in range(x0, x0 + w):
                cx, cy = (x - x0) // 4, (y - y0) // 4; u, v = (x - x0) % 4, (y - y0) % 4
                base = 0.5 + 0.5 * math.sin(cx * 1.9 + cy * 2.7 + (u + v) * .35)
                col = opal(0.15 + 0.7 * base)
                col = shade(col, 1.0 + 0.18 * (1 - u / 3.0) * (1 - v / 3.0) - 0.16 * (u / 3.0) * (v / 3.0))   # bevelled facets: light top-left, dark bottom-right
                if u == 0 or v == 0: col = shade(col, .6)
                if (cx + cy) % 5 == 0 and u in (1, 2) and v in (1, 2): col = mix(col, (255, 255, 255), .5)    # glint
                if (y - y0) >= h - 2: col = mix(col, G, .65)
                if dark: col = shade(col, .82)
                im.putpixel((x, y), tuple(int(c) for c in col) + (255,))
    return im

def wing_tex():
    """Elytra UV: each wing box is 10x20x2 at (22,0): front face (24..34, 2..22), back face (36..46, 2..22), thin sides. We paint a feathered silhouette:
    transparent gaps between long blade feathers on the trailing edge and a pointed tip, so it reads as a wing and not a slab."""
    im = Image.new("RGBA", (64, 32), (0, 0, 0, 0))
    def paint(x0, mirror):
        for x in range(10):
            u = (9 - x) if mirror else x                      # u=0 is the leading edge (the arm), u=9 the free trailing edge
            ymax = 2 + int(20 - u * 1.2) - (3 if u % 2 == 1 else 0)        # long blade feathers, every other one shorter: a scalloped, pointed trailing edge
            for y in range(2, min(22, ymax)):
                k = (u // 2) % 3
                base = [hx("#2fd0c2"), hx("#5fe8da"), hx("#1aa7b8")][k]
                c = mix(base, hx("#f2c94c"), 0.9) if u == 0 else base                                    # gold leading edge
                c = mix(c, hx("#8f5bff"), (max(0, (y - 2) / 20.0) ** 2) * .65)                           # violet bleed toward the tips
                if (y + u) % 5 == 0: c = sh(c, .75)                                                       # feather seams
                if y == 2: c = lit(c, .4)
                if y == ymax - 1: c = lit(c, .5)                                                          # glowing feather tips
                im.putpixel((x0 + x, y), tuple(c) + (255,))
    paint(24, False); paint(36, True)
    for y in range(2, 22):                                         # thin side faces: solid gold
        for x in (22, 23, 34, 35): im.putpixel((x, y), (242, 201, 76, 255))
    for x in range(24, 34): im.putpixel((x, 0), (242, 201, 76, 255)); im.putpixel((x, 1), (200, 160, 50, 255))
    return im

def main():
    for name, fn in ICONS.items(): save_strip(name, wrap(fn))
    base = os.path.join(ROOT, "src/main/resources/assets/mythlings/textures/entity/equipment")
    layer_tex(False).save(f"{base}/humanoid/mythlite.png"); layer_tex(True).save(f"{base}/humanoid_leggings/mythlite.png")
    wing_tex().save(f"{base}/wings/mythlite_wings.png")
    print("wrote", len(ICONS), "gear icons + armour + wing textures")

if __name__ == "__main__": main()
