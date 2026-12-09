"""Session 11: 100 new small structures (20 designs x 5 material styles) + the Citadel castle (see castle.py). Vanilla blocks only.
Run via gen_structures3.py. Every builder returns a Grid; the ground surface layer is y = FOUND, the walking level is FOUND + 1."""
import math, random
from grid import Grid
import structures as S
from structures2 import sign, lamp, hang, bed, table

FOUND = S.FOUND
PAL = {
    "rustic":    dict(wall="minecraft:oak_planks", post="minecraft:stripped_oak_log", floor="minecraft:spruce_planks", base="minecraft:cobblestone", roof="spruce", plank="spruce", tent="red", tag="wilds", word="Rustic"),
    "keep":      dict(wall="minecraft:stone_bricks", post="minecraft:polished_andesite", floor="minecraft:smooth_stone", base="minecraft:stone_bricks", roof="stone_brick", plank="dark_oak", tent="gray", tag="peaks", word="Keep"),
    "dune":      dict(wall="minecraft:smooth_sandstone", post="minecraft:cut_sandstone", floor="minecraft:sandstone", base="minecraft:sandstone", roof="sandstone", plank="acacia", tent="yellow", tag="arid", word="Dune"),
    "frost":     dict(wall="minecraft:calcite", post="minecraft:stripped_birch_log", floor="minecraft:smooth_quartz", base="minecraft:stone", roof="quartz", plank="birch", tent="light_blue", tag="cold", word="Frost"),
    "overgrown": dict(wall="minecraft:mossy_stone_bricks", post="minecraft:stripped_jungle_log", floor="minecraft:mossy_cobblestone", base="minecraft:mossy_cobblestone", roof="mossy_stone_brick", plank="jungle", tent="green", tag="quiet", word="Overgrown"),
}
LOOTS = ["mythlings:chests/ruins", "mythlings:chests/temple", "mythlings:chests/lab", "mythlings:chests/sanctuary"]
WALL = "minecraft:cobblestone_wall"

def stair(m, facing, half="bottom"): return f"minecraft:{m}_stairs[facing={facing},half={half}]"
def slab(m, t="bottom"): return f"minecraft:{m}_slab[type={t}]"
def new(w, h, d, P, seed, r=None):
    g = Grid(w, h, d, seed); S.base(g, P["base"], r); return g
def pyramid(g, x1, z1, x2, z2, y, m):
    """Stair pyramid roof over the rectangle (x1..x2, z1..z2), ridge slab/top block in the middle."""
    k = 0
    while x1 + k <= x2 - k and z1 + k <= z2 - k:
        a, b, c, d = x1 + k, z1 + k, x2 - k, z2 - k
        if a == c or b == d:
            g.fill(a, y + k, b, c, y + k, d, slab(m)); break
        for x in range(a, c + 1): g.set(x, y + k, b, stair(m, "south")); g.set(x, y + k, d, stair(m, "north"))
        for z in range(b + 1, d): g.set(a, y + k, z, stair(m, "east")); g.set(c, y + k, z, stair(m, "west"))
        k += 1
def door(g, x, y, z, facing): g.fill(x, y, z, x, y + 1, z, None); S._door(g, x, y, z, facing)
def crenel(g, x1, z1, x2, z2, y, b):
    for x in range(x1, x2 + 1):
        for z in range(z1, z2 + 1):
            if (x in (x1, x2) or z in (z1, z2)) and (x + z) % 2 == 0: g.set(x, y, z, b)

def _gable(g, x0, z0, w, d, yb, roof, plank):
    """Gable roof along x. Stairs `facing` = the full-block (high) side, so the north slope faces south and vice versa."""
    k = 0
    while True:
        zn, zs, y = z0 - 1 + k, z0 + d - k, yb + k
        if zn > zs: break
        if zn == zs: g.fill(x0 - 1, y, zn, x0 + w, y, zn, slab(roof)); break
        for x in range(x0 - 1, x0 + w + 1): g.set(x, y, zn, stair(roof, "south")); g.set(x, y, zs, stair(roof, "north"))
        if zs - zn > 1:
            for x in (x0, x0 + w - 1): g.fill(x, y, zn + 1, x, y, zs - 1, f"minecraft:{plank}_planks")
        k += 1
def building(g, x0, z0, w, d, y0, wall, floor, roof, plank, door_side, glass="minecraft:glass_pane", height=4, post="minecraft:stripped_oak_log"):
    """Same layout as structures._building but with correct stair orientation."""
    g.fill(x0, y0, z0, x0 + w - 1, y0, z0 + d - 1, floor); g.shell(x0, y0 + 1, z0, x0 + w - 1, y0 + height, z0 + d - 1, wall)
    g.fill(x0 + 1, y0 + 1, z0 + 1, x0 + w - 2, y0 + height - 1, z0 + d - 2, None)
    for cx in (x0, x0 + w - 1):
        for cz in (z0, z0 + d - 1): g.pillar(cx, cz, y0 + 1, y0 + height, post)
    for x in range(x0 + 2, x0 + w - 2, 3):
        for z in (z0, z0 + d - 1): g.set(x, y0 + 2, z, glass)
    for z in range(z0 + 2, z0 + d - 2, 3):
        for x in (x0, x0 + w - 1): g.set(x, y0 + 2, z, glass)
    g.fill(x0, y0 + height + 1, z0, x0 + w - 1, y0 + height + 1, z0 + d - 1, None)
    _gable(g, x0, z0, w, d, y0 + height + 1, roof, plank)
    mx, mz = x0 + w // 2, z0 + d // 2
    if door_side == "south": g.fill(mx, y0 + 1, z0 + d - 1, mx, y0 + 2, z0 + d - 1, None); S._door(g, mx, y0 + 1, z0 + d - 1, "south"); return mx, z0 + d - 2
    if door_side == "north": g.fill(mx, y0 + 1, z0, mx, y0 + 2, z0, None); S._door(g, mx, y0 + 1, z0, "north"); return mx, z0 + 1
    if door_side == "west": g.fill(x0, y0 + 1, mz, x0, y0 + 2, mz, None); S._door(g, x0, y0 + 1, mz, "west"); return x0 + 1, mz
    g.fill(x0 + w - 1, y0 + 1, mz, x0 + w - 1, y0 + 2, mz, None); S._door(g, x0 + w - 1, y0 + 1, mz, "east"); return x0 + w - 2, mz
def floorhole(g, x1, z1, x2, z2, y, b, hx, hz): g.fill(x1, y, z1, x2, y, z2, b); g.set(hx, y, hz, None)

# ----------------------------------------------------------------------------------------------------------------- 20 designs
def watchtower(P, rng, loot):
    g = new(9, 24, 9, P, rng.random()); y = FOUND
    g.shell(1, y + 1, 1, 7, y + 15, 7, P["wall"]); g.fill(2, y + 1, 2, 6, y + 15, 6, None)
    for cx in (1, 7):
        for cz in (1, 7): g.pillar(cx, cz, y + 1, y + 15, P["post"])
    g.fill(0, y, 0, 8, y, 8, P["floor"])
    for fy in (y + 5, y + 10): floorhole(g, 2, 2, 6, 6, fy, P["floor"], 2, 2)
    g.pillar(2, 2, y + 1, y + 15, "minecraft:ladder[facing=east]")
    for fy in (y + 3, y + 8, y + 13):
        for z in (4,): g.set(1, fy, z, "minecraft:glass_pane"); g.set(7, fy, z, "minecraft:glass_pane")
    g.fill(0, y + 15, 0, 8, y + 15, 8, P["floor"]); g.set(2, y + 15, 2, None); crenel(g, 0, 0, 8, 8, y + 16, P["wall"])
    door(g, 4, y + 1, 7, "south"); g.fill(4, y + 1, 8, 4, y + 1, 8, P["floor"])
    hang(g, 4, y + 4, 4); hang(g, 4, y + 9, 4); g.chest(6, y + 16, 6, loot, "west"); g.set(6, y + 17, 2, "minecraft:lantern[hanging=false]")
    sign(g, 3, y + 1, 8, "WATCHTOWER. Climb. Look. Loot.", 0)
    return g

def round_tower(P, rng, loot):
    g = new(11, 24, 11, P, rng.random(), 5); y = FOUND; c = 5
    for yy in range(1, 17): g.ring(c, c, 4.5, y + yy, P["wall"])
    g.disc(c, c, 4.6, y, P["floor"])
    for fy in (y + 6, y + 11):
        g.disc(c, c, 3.6, fy, P["floor"]); g.set(c - 3, fy, c, None)
    g.pillar(c - 3, c, y + 1, y + 16, "minecraft:ladder[facing=east]")
    g.disc(c, c, 5.6, y + 17, P["floor"], hollow=False); g.set(c - 3, y + 17, c, None)
    g.ring(c, c, 5.2, y + 18, P["wall"]); [g.set(x, y + 18, z, None) for x in range(11) for z in range(11) if (x + z) % 2 and g.get(x, y + 18, z)]
    g.fill(c, y + 1, c + 3, c, y + 2, c + 6, None)
    for k in (3, 4, 5): g.set(c + 3 - 3 + k - 3 + 3, y + 3, c, None) if False else None
    g.chest(c + 2, y + 18, c - 2, loot, "south"); hang(g, c, y + 5, c); hang(g, c, y + 10, c)
    return g

def cabin(P, rng, loot):
    g = new(13, 16, 11, P, rng.random()); y = FOUND
    g.fill(0, y, 0, 12, y, 10, P["floor"] if False else "minecraft:dirt_path")
    ix, iz = building(g, 2, 2, 9, 7, y, P["wall"], P["floor"], P["roof"], P["plank"], "south", post=P["post"])
    g.set(3, y + 1, 3, "minecraft:crafting_table"); g.set(9, y + 1, 3, "minecraft:furnace[facing=south,lit=false]"); bed(g, 3, y + 1, 7, "red", "north")
    g.chest(9, y + 1, 7, loot, "west"); g.set(6, y + 1, 5, "minecraft:white_carpet"); hang(g, 6, y + 4, 5)
    sign(g, 5, y + 1, 10, "A %s cabin. Door sticks." % P["word"].lower(), 0)
    return g

def chapel(P, rng, loot):
    g = new(19, 18, 11, P, rng.random()); y = FOUND
    building(g, 2, 1, 15, 9, y, P["wall"], P["floor"], P["roof"], P["plank"], "west", height=5, post=P["post"])
    g.fill(13, y + 1, 4, 13, y + 1, 6, "minecraft:chiseled_stone_bricks"); g.set(14, y + 1, 5, "minecraft:chiseled_stone_bricks"); g.chest(14, y + 2, 5, loot, "west")
    for x in range(5, 12, 2):
        for z in (3, 4, 6, 7): g.set(x, y + 1, z, stair("oak", "west"))
    for z in range(2, 9): g.set(5, y + 1, 5, "minecraft:red_carpet") if False else None
    g.fill(4, y + 1, 5, 12, y + 1, 5, "minecraft:red_carpet"); hang(g, 8, y + 5, 5); hang(g, 12, y + 5, 5)
    g.pillar(9, 0, y + 6, y + 9, P["post"]) if False else None
    g.set(15, y + 4, 5, "minecraft:bell[attachment=ceiling,facing=north]") if False else None
    sign(g, 1, y + 1, 5, "CHAPEL. Quiet, please.", 4)
    return g

def stone_circle(P, rng, loot):
    g = new(17, 11, 17, P, rng.random(), 8); y = FOUND; c = 8
    g.disc(c, c, 8, y, "minecraft:coarse_dirt"); g.scatter((0, y, 0, 16, y, 16), [("minecraft:gravel", 2), ("minecraft:moss_block", 2), (P["floor"], 1)], 0.3)
    for i in range(8):
        a = i * math.pi / 4; x, z = round(c + 6.5 * math.cos(a)), round(c + 6.5 * math.sin(a)); h = 3 + (i % 3)
        g.pillar(x, z, y + 1, y + h, P["wall"]); g.set(x, y + h + 1, z, slab(P["roof"]))
    g.fill(c - 1, y + 1, c - 1, c + 1, y + 1, c + 1, P["floor"]); g.set(c, y + 2, c, "minecraft:chiseled_stone_bricks"); g.chest(c, y + 3, c, loot, "south")
    for dx, dz in ((2, 0), (-2, 0), (0, 2), (0, -2)): g.set(c + dx, y + 1, c + dz, "minecraft:soul_lantern[hanging=false]" if (dx + dz) % 4 == 2 else "minecraft:lantern[hanging=false]")
    return g

def well_plaza(P, rng, loot):
    g = new(13, 10, 13, P, rng.random()); y = FOUND
    g.fill(0, y, 0, 12, y, 12, P["floor"]); g.fill(5, y, 0, 7, y, 12, "minecraft:dirt_path"); g.fill(0, y, 5, 12, y, 7, "minecraft:dirt_path")
    g.fill(5, y + 1, 5, 7, y + 1, 7, P["wall"]); g.set(6, y + 1, 6, "minecraft:water[level=0]")
    for cx, cz in ((5, 5), (7, 5), (5, 7), (7, 7)): g.pillar(cx, cz, y + 2, y + 4, P["post"])
    g.fill(4, y + 5, 4, 8, y + 5, 8, slab(P["roof"])); g.fill(5, y + 5, 5, 7, y + 5, 7, P["wall"]); hang(g, 6, y + 4, 6) if False else None
    for dx, dz in ((3, 3), (9, 3), (3, 9), (9, 9)): g.pillar(dx, dz, y + 1, y + 3, "minecraft:oak_fence"); g.set(dx, y + 4, dz, "minecraft:lantern[hanging=false]")
    for (x, z, f) in ((2, 5, "west"), (2, 7, "west"), (10, 5, "east"), (10, 7, "east")): g.set(x, y + 1, z, stair(P["roof"], f))
    g.chest(1, y + 1, 1, loot, "east"); sign(g, 6, y + 1, 11, "WELL. Wish responsibly.", 0)
    return g

def windmill(P, rng, loot):
    g = new(13, 22, 13, P, rng.random()); y = FOUND
    g.fill(2, y, 2, 10, y, 10, P["floor"])
    for yy in range(1, 11):
        r = 3 if yy < 7 else 2
        g.shell(6 - r, y + yy, 6 - r, 6 + r, y + yy, 6 + r, P["wall"]) if False else None
        for x in range(6 - r - 1, 6 + r + 2):
            for z in range(6 - r - 1, 6 + r + 2):
                if max(abs(x - 6), abs(z - 6)) == r + 1 - (0 if yy < 7 else 1) - 0 and True: g.set(x, y + yy, z, P["wall"])
    g.fill(3, y + 11, 3, 9, y + 11, 9, None)
    pyramid(g, 3, 3, 9, 9, y + 11, P["roof"])
    door(g, 2, y + 1, 6, "west") if False else None
    g.fill(6, y + 1, 10, 6, y + 2, 10, None); S._door(g, 6, y + 1, 10, "south")
    g.set(6, y + 6, 6, "minecraft:ladder[facing=north]") if False else None
    g.chest(4, y + 1, 4, loot, "south"); hang(g, 6, y + 7, 6) if False else None
    cx, cy, cz = 6, y + 8, 11                                            # sails on the south face
    g.set(cx, cy, cz, P["post"])
    for d in range(1, 5):
        for (dx, dy) in ((d, 0), (-d, 0), (0, d), (0, -d)): g.set(cx + dx, cy + dy, cz, "minecraft:oak_fence")
        if d > 1:
            for (dx, dy, ex, ey) in ((d, 0, 0, 1), (-d, 0, 0, -1), (0, d, -1, 0), (0, -d, 1, 0)): g.set(cx + dx + ex, cy + dy + ey, cz, "minecraft:white_wool")
    return g

def gazebo(P, rng, loot):
    g = new(11, 13, 11, P, rng.random(), 5); y = FOUND; c = 5
    g.disc(c, c, 4.6, y, P["floor"])
    for i in range(8):
        a = i * math.pi / 4; x, z = round(c + 4 * math.cos(a)), round(c + 4 * math.sin(a)); g.pillar(x, z, y + 1, y + 4, P["post"])
    g.ring(c, c, 4.2, y + 5, slab(P["roof"]))
    for k in range(4): g.disc(c, c, 4.2 - k * 1.4, y + 5 + k, slab(P["roof"]))
    g.set(c, y + 8, c, "minecraft:lightning_rod") if k else None
    for dx, dz, f in ((-2, 0, "west"), (2, 0, "east"), (0, -2, "north"), (0, 2, "south")): g.set(c + dx, y + 1, c + dz, stair(P["roof"], f))
    g.set(c, y + 1, c, "minecraft:spruce_fence"); g.set(c, y + 2, c, "minecraft:spruce_pressure_plate"); g.chest(c + 3, y + 1, c, loot, "west"); hang(g, c, y + 4, c) if False else None
    return g

def gateway(P, rng, loot):
    g = new(23, 18, 9, P, rng.random()); y = FOUND
    g.fill(0, y, 2, 22, y, 6, "minecraft:dirt_path")
    for x0 in (1, 18):
        g.shell(x0, y + 1, 2, x0 + 3, y + 10, 6, P["wall"]); g.fill(x0 + 1, y + 1, 3, x0 + 2, y + 9, 5, None)
        g.fill(x0, y + 11, 2, x0 + 3, y + 11, 6, P["floor"]); crenel(g, x0, 2, x0 + 3, 6, y + 12, P["wall"])
    for k in range(7):                                                   # round arch between the towers
        for x in range(5 + k, 18 - k): g.set(x, y + 8 + k // 2 if False else y + 7 + (k + 1) // 2, 4, P["wall"]) if False else None
    g.fill(5, y + 8, 3, 17, y + 10, 5, P["wall"]); g.fill(7, y + 8, 3, 15, y + 8, 5, None); g.fill(6, y + 1, 3, 16, y + 7, 5, None) if False else None
    g.fill(5, y + 1, 3, 17, y + 7, 5, None)
    for x in range(5, 18): g.set(x, y + 7, 3, stair(P["roof"], "south", "top") if x in (5, 17) else None) if False else None
    g.set(3, y + 1, 4, None); g.chest(2, y + 1, 4, loot, "east"); g.set(1, y + 1, 4, P["post"]) if False else None
    g.fill(4, y + 1, 4, 4, y + 2, 4, None); g.fill(18, y + 1, 4, 18, y + 2, 4, None)
    hang(g, 11, y + 7, 4); crenel(g, 5, 2, 17, 6, y + 11, P["wall"]) if False else None
    sign(g, 10, y + 1, 7, "THE %s GATE." % P["word"].upper(), 0)
    return g

def obelisk_garden(P, rng, loot):
    g = new(15, 20, 15, P, rng.random()); y = FOUND; c = 7
    g.fill(0, y, 0, 14, y, 14, "minecraft:grass_block"); g.fill(c - 1, y, 0, c + 1, y, 14, "minecraft:dirt_path"); g.fill(0, y, c - 1, 14, y, c + 1, "minecraft:dirt_path")
    g.fill(c - 2, y + 1, c - 2, c + 2, y + 1, c + 2, P["floor"]); g.fill(c - 1, y + 2, c - 1, c + 1, y + 3, c + 1, P["wall"]); g.pillar(c, c, y + 4, y + 12, P["wall"])
    for k, m in enumerate((P["post"], P["wall"])): pass
    g.set(c, y + 13, c, "minecraft:gold_block") if False else g.set(c, y + 13, c, "minecraft:chiseled_stone_bricks"); g.set(c, y + 14, c, "minecraft:lightning_rod")
    for x in range(15):
        for z in range(15):
            if max(abs(x - c), abs(z - c)) in (6, 7) and abs(x - c) > 1 and abs(z - c) > 1: g.set(x, y + 1, z, "minecraft:oak_leaves[persistent=true,distance=1]")
    flowers = ["minecraft:poppy", "minecraft:dandelion", "minecraft:azure_bluet", "minecraft:cornflower", "minecraft:allium", "minecraft:lily_of_the_valley"]
    for _ in range(26):
        x, z = rng.randrange(2, 13), rng.randrange(2, 13)
        if g.get(x, y + 1, z) is None and g.get(x, y, z) == "minecraft:grass_block": g.set(x, y + 1, z, rng.choice(flowers))
    g.chest(c + 3, y + 1, c + 3, loot, "west"); sign(g, c + 3, y + 1, 1, "Do not climb the obelisk.", 0)
    return g

def mausoleum(P, rng, loot):
    g = new(15, 17, 13, P, rng.random()); y = FOUND
    building(g, 2, 2, 11, 9, y, P["wall"], P["floor"], P["roof"], P["plank"], "south", glass="minecraft:iron_bars", height=5, post=P["post"])
    for x in (4, 6, 8, 10): g.set(x, y + 1, 4, "minecraft:stone_brick_slab[type=bottom]"); g.set(x, y + 1, 6, "minecraft:stone_brick_slab[type=bottom]")
    g.chest(7, y + 1, 4, loot, "south"); g.chest(7, y + 1, 7, "mythlings:chests/ruins", "north")
    for _ in range(12):
        x, z = rng.randrange(3, 12), rng.randrange(3, 10)
        if g.get(x, y + 1, z) is None and g.get(x, y, z): g.set(x, y + 1, z, "minecraft:cobweb")
    for x in (3, 11): g.set(x, y + 1, 8, "minecraft:candle[candles=3,lit=true]"); 
    sign(g, 7, y + 1, 11, "REST. NOT YOURS.", 0)
    return g

def camp(P, rng, loot):
    g = new(17, 8, 17, P, rng.random(), 8); y = FOUND; col = P["tent"]
    g.disc(8, 8, 8, y, "minecraft:coarse_dirt"); g.scatter((0, y, 0, 16, y, 16), [("minecraft:grass_block", 3), ("minecraft:gravel", 1), ("minecraft:podzol", 1)], 0.5)
    def tent(cx, cz, facing):
        for k in range(3):
            for z in range(cz - 3, cz + 4):
                g.set(cx - 2 + k, y + 1 + k, z, f"minecraft:{col}_wool"); g.set(cx + 2 - k, y + 1 + k, z, f"minecraft:{col}_wool")
        for z in range(cz - 3, cz + 4): g.set(cx, y + 3, z, f"minecraft:{col}_wool")
        g.fill(cx - 1, y + 1, cz - 3, cx + 1, y + 2, cz + 3, None) if False else None
        g.fill(cx - 1, y + 1, cz - 2, cx + 1, y + 1, cz + 2, None); g.set(cx, y + 2, cz - 3, None) if False else None
        g.fill(cx, y + 1, cz + 3, cx, y + 2, cz + 3, None) if facing == "s" else g.fill(cx, y + 1, cz - 3, cx, y + 2, cz - 3, None)
        bed(g, cx - 1, y + 1, cz - 1, "red" if col != "red" else "blue", "south")
    tent(3, 4, "s"); tent(13, 4, "s"); tent(8, 13, "n")
    g.set(8, y + 1, 7, "minecraft:campfire[lit=true,signal_fire=false]")
    for dx, dz, f in ((2, 0, "east"), (-2, 0, "west"), (0, 2, "south"), (0, -2, "north")): g.set(8 + dx, y + 1, 7 + dz, stair("oak", f))
    g.chest(8, y + 1, 12, loot, "south"); g.set(6, y + 1, 12, "minecraft:barrel[facing=up]")
    return g

def fountain(P, rng, loot):
    g = new(15, 12, 15, P, rng.random(), 7); y = FOUND; c = 7
    g.disc(c, c, 7, y, P["floor"]); g.disc(c, c, 5.5, y + 1, P["wall"]); g.disc(c, c, 4.5, y + 1, "minecraft:water[level=0]") if False else None
    for x in range(15):
        for z in range(15):
            d = math.hypot(x - c, z - c)
            if d <= 4.4: g.set(x, y + 1, z, "minecraft:water[level=0]")
            elif d <= 5.5: g.set(x, y + 1, z, P["wall"]); g.set(x, y + 2, z, slab(P["roof"])) if d > 4.9 else None
    g.fill(c - 1, y + 1, c - 1, c + 1, y + 1, c + 1, P["wall"]); g.pillar(c, c, y + 2, y + 5, P["post"])
    for dx, dz in ((1, 0), (-1, 0), (0, 1), (0, -1)): g.set(c + dx, y + 6, c + dz, slab(P["roof"], "top") if False else P["wall"])
    g.set(c, y + 6, c, "minecraft:water[level=0]")
    g.chest(1, y + 1, 7, loot, "east"); g.set(1, y + 2, 5, "minecraft:lantern[hanging=false]"); g.set(1, y + 2, 9, "minecraft:lantern[hanging=false]")
    return g

def lighthouse(P, rng, loot):
    g = new(11, 36, 11, P, rng.random(), 5); y = FOUND; c = 5
    for yy in range(1, 24):
        r = 4.3 - yy * 0.045; g.ring(c, c, r, y + yy, P["wall"] if (yy // 4) % 2 == 0 else "minecraft:white_concrete" if False else P["post"])
    g.disc(c, c, 4.6, y, P["floor"])
    for fy in range(y + 6, y + 24, 6): g.disc(c, c, 2.9, fy, P["floor"]); g.set(c - 2, fy, c, None)
    g.pillar(c - 2, c, y + 1, y + 24, "minecraft:ladder[facing=east]")
    g.disc(c, c, 4.2, y + 24, P["floor"]); g.set(c - 2, y + 24, c, None); g.ring(c, c, 4, y + 25, "minecraft:iron_bars")
    g.ring(c, c, 3, y + 26, "minecraft:glass"); g.ring(c, c, 3, y + 27, "minecraft:glass"); g.set(c, y + 26, c, "minecraft:sea_lantern"); g.set(c, y + 27, c, "minecraft:sea_lantern")
    for k in range(4): g.disc(c, c, 3.4 - k * 1.0, y + 28 + k, slab(P["roof"]))
    g.fill(c, y + 1, c + 4, c, y + 2, c + 5, None); g.chest(c + 2, y + 1, c - 2, loot, "west"); hang(g, c, y + 5, c)
    return g

def bell_tower(P, rng, loot):
    g = new(11, 30, 11, P, rng.random()); y = FOUND
    g.fill(1, y, 1, 9, y, 9, P["floor"]); g.shell(2, y + 1, 2, 8, y + 14, 8, P["wall"]); g.fill(3, y + 1, 3, 7, y + 14, 7, None)
    for cx in (2, 8):
        for cz in (2, 8): g.pillar(cx, cz, y + 1, y + 14, P["post"])
    g.pillar(3, 3, y + 1, y + 14, "minecraft:ladder[facing=east]"); g.fill(2, y + 15, 2, 8, y + 15, 8, P["floor"]); g.set(3, y + 15, 3, None)
    for cx in (2, 8):
        for cz in (2, 8): g.pillar(cx, cz, y + 16, y + 20, P["post"])
    for x in range(2, 9):
        for z in (2, 8): g.set(x, y + 21, z, P["wall"]); g.set(z, y + 21, x, P["wall"])
    g.fill(2, y + 21, 5, 8, y + 21, 5, P["wall"]); g.set(5, y + 20, 5, "minecraft:bell[attachment=ceiling,facing=north]")
    pyramid(g, 1, 1, 9, 9, y + 22, P["roof"])
    door(g, 5, y + 1, 8, "south"); g.fill(5, y + 1, 9, 5, y + 1, 9, P["floor"]); g.chest(7, y + 1, 4, loot, "west"); hang(g, 5, y + 7, 5)
    return g

def pavilion(P, rng, loot):
    g = new(15, 14, 15, P, rng.random()); y = FOUND
    g.fill(1, y, 1, 13, y, 13, P["floor"])
    for k, (a, b) in enumerate(((2, 12), (3, 11))): g.fill(a, y + 1 + k * 0, a, b, y + 1 + k * 0, b, P["wall"]) if False else None
    g.fill(2, y + 1, 2, 12, y + 1, 12, P["wall"]); g.fill(3, y + 2, 3, 11, y + 2, 11, P["floor"])
    for x in range(1, 14):
        for z in (1, 13): pass
    for x in range(2, 13): g.set(x, y + 1, 1, stair(P["roof"], "south")); g.set(x, y + 1, 13, stair(P["roof"], "north"))
    for z in range(2, 13): g.set(1, y + 1, z, stair(P["roof"], "east")); g.set(13, y + 1, z, stair(P["roof"], "west"))
    for cx in (4, 10):
        for cz in (4, 10): g.pillar(cx, cz, y + 3, y + 7, P["post"])
    g.fill(3, y + 8, 3, 11, y + 8, 11, slab(P["roof"])); pyramid(g, 3, 3, 11, 11, y + 8, P["roof"]) if False else None
    g.fill(4, y + 8, 4, 10, y + 8, 10, P["wall"]); g.fill(5, y + 9, 5, 9, y + 9, 9, slab(P["roof"]))
    g.fill(6, y + 3, 6, 8, y + 3, 8, P["wall"]); g.set(7, y + 4, 7, "minecraft:chiseled_stone_bricks"); g.chest(7, y + 5, 7, loot, "south")
    for dx, dz in ((5, 5), (9, 5), (5, 9), (9, 9)): g.set(dx, y + 3, dz, "minecraft:lantern[hanging=false]")
    return g

def graveyard(P, rng, loot):
    g = new(17, 10, 15, P, rng.random()); y = FOUND
    g.fill(0, y, 0, 16, y, 14, "minecraft:coarse_dirt"); g.scatter((0, y, 0, 16, y, 14), [("minecraft:grass_block", 2), ("minecraft:podzol", 1), ("minecraft:gravel", 1)], 0.5)
    for x in range(1, 16):
        for z in (1, 13):
            g.set(x, y + 1, z, "minecraft:dark_oak_fence")
    for z in range(1, 14):
        for x in (1, 15): g.set(x, y + 1, z, "minecraft:dark_oak_fence")
    g.fill(8, y + 1, 13, 8, y + 1, 13, None); g.set(7, y + 1, 13, "minecraft:dark_oak_fence_gate[facing=south,open=false]") if False else None
    for x in range(3, 15, 3):
        for z in (4, 7):
            g.set(x, y + 1, z, "minecraft:stone_brick_wall"); g.set(x, y + 2, z, "minecraft:stone_brick_slab[type=bottom]"); g.set(x, y + 1, z + 1, "minecraft:coarse_dirt")
    for _ in range(8): g.set(rng.randrange(2, 15), y + 1, rng.randrange(2, 13), rng.choice(["minecraft:dead_bush", "minecraft:short_grass"])) if True else None
    S.base  # mausoleum nook at the back
    g.shell(6, y + 1, 9, 10, y + 4, 12, P["wall"]); g.fill(7, y + 1, 10, 9, y + 3, 11, None); g.fill(8, y + 1, 9, 8, y + 2, 9, None)
    g.fill(6, y + 5, 9, 10, y + 5, 12, slab(P["roof"])); g.chest(8, y + 1, 11, loot, "north"); g.set(8, y + 3, 10, "minecraft:lantern[hanging=true]")
    sign(g, 8, y + 1, 13, "No digging. We mean it.", 0) if False else None
    return g

def barn_farm(P, rng, loot):
    g = new(21, 14, 15, P, rng.random()); y = FOUND
    g.fill(0, y, 0, 20, y, 14, "minecraft:grass_block")
    building(g, 1, 1, 9, 7, y, P["wall"], P["floor"], P["roof"], P["plank"], "south", height=5, post=P["post"])
    for x in (2, 3): g.set(x, y + 1, 2, "minecraft:hay_block[axis=y]"); g.set(x, y + 2, 2, "minecraft:hay_block[axis=y]")
    g.set(8, y + 1, 2, "minecraft:barrel[facing=up]"); g.chest(8, y + 1, 6, loot, "west"); hang(g, 5, y + 5, 4)
    for x0 in (12, 16):
        g.fill(x0, y, 1, x0, y, 12, "minecraft:water[level=0]") if False else None
        for z in range(2, 13):
            g.set(x0, y, z, "minecraft:farmland[moisture=7]"); g.set(x0 + 1, y, z, "minecraft:farmland[moisture=7]")
            crop = "minecraft:wheat[age=7]" if x0 == 12 else "minecraft:carrots[age=7]"
            g.set(x0, y + 1, z, crop); g.set(x0 + 1, y + 1, z, crop)
    for z in range(2, 13): g.set(14, y, z, "minecraft:water[level=0]")
    for x in range(11, 19): g.set(x, y + 1, 1, "minecraft:oak_fence"); g.set(x, y + 1, 13, "minecraft:oak_fence")
    g.set(15, y + 1, 7, "minecraft:scarecrow") if False else g.pillar(15, 7, y + 1, y + 2, "minecraft:oak_fence"); g.set(15, y + 3, 7, "minecraft:carved_pumpkin[facing=south]")
    return g

def outpost_fort(P, rng, loot):
    g = new(23, 18, 23, P, rng.random()); y = FOUND
    g.fill(0, y, 0, 22, y, 22, P["floor"])
    g.shell(1, y + 1, 1, 21, y + 5, 21, P["wall"]); g.fill(2, y + 1, 2, 20, y + 5, 20, None); crenel(g, 1, 1, 21, 21, y + 6, P["wall"])
    for cx, cz in ((1, 1), (19, 1), (1, 19), (19, 19)):
        g.shell(cx, y + 1, cz, cx + 2, y + 9, cz + 2, P["wall"]); g.fill(cx + 1, y + 1, cz + 1, cx + 1, y + 8, cz + 1, None)
        g.fill(cx, y + 10, cz, cx + 2, y + 10, cz + 2, P["floor"]); crenel(g, cx, cz, cx + 2, cz + 2, y + 11, P["wall"])
    g.fill(10, y + 1, 21, 12, y + 4, 21, None)
    building(g, 7, 6, 9, 7, y, P["wall"], P["floor"], P["roof"], P["plank"], "south", height=4, post=P["post"])
    g.chest(14, y + 1, 7, loot, "west"); g.set(9, y + 1, 7, "minecraft:crafting_table"); bed(g, 9, y + 1, 11, "red", "north")
    g.set(5, y + 1, 12, "minecraft:campfire[lit=true,signal_fire=false]"); g.set(17, y + 1, 12, "minecraft:barrel[facing=up]")
    sign(g, 9, y + 1, 20, "OUTPOST. State your business.", 0)
    return g

def colonnade(P, rng, loot):
    g = new(17, 12, 13, P, rng.random()); y = FOUND
    g.fill(0, y, 0, 16, y, 12, P["floor"]); 
    for x in range(2, 16, 3):
        for z in (2, 10):
            h = rng.randrange(1, 7); g.pillar(x, z, y + 1, y + h, P["wall"])
            if h > 4: g.set(x, y + h + 1, z, slab(P["roof"]))
    for x in range(2, 13, 3):
        if rng.random() < 0.5: g.fill(x, y + 7, 2, x + 3, y + 7, 2, P["wall"])
    g.erode((0, y, 0, 16, y, 12), 0.18); g.scatter((0, y, 0, 16, y + 7, 12), [("minecraft:cracked_stone_bricks", 2), ("minecraft:mossy_cobblestone", 2), (P["floor"], 1)], 0.15)
    g.set(8, y + 1, 6, "minecraft:chiseled_stone_bricks"); g.chest(8, y + 2, 6, loot, "south")
    for _ in range(10):
        x, z = rng.randrange(1, 16), rng.randrange(1, 12)
        if g.get(x, y + 1, z) is None and g.get(x, y, z): g.set(x, y + 1, z, rng.choice(["minecraft:vine[south=true]" if False else "minecraft:fern", "minecraft:short_grass", "minecraft:cobblestone_slab[type=bottom]"]))
    return g

FAMILIES = {"watchtower": watchtower, "round_tower": round_tower, "cabin": cabin, "chapel": chapel, "stone_circle": stone_circle, "well_plaza": well_plaza,
            "windmill": windmill, "gazebo": gazebo, "gateway": gateway, "obelisk_garden": obelisk_garden, "mausoleum": mausoleum, "camp": camp,
            "fountain": fountain, "lighthouse": lighthouse, "bell_tower": bell_tower, "pavilion": pavilion, "graveyard": graveyard, "barn_farm": barn_farm,
            "outpost_fort": outpost_fort, "colonnade": colonnade}
# (spacing, separation) per design; rarer and larger designs spread out further
SPREAD = {"watchtower": (52, 22), "round_tower": (54, 23), "cabin": (44, 18), "chapel": (58, 25), "stone_circle": (50, 21), "well_plaza": (46, 19), "windmill": (56, 24),
          "gazebo": (48, 20), "gateway": (60, 26), "obelisk_garden": (52, 22), "mausoleum": (56, 24), "camp": (42, 17), "fountain": (50, 21), "lighthouse": (62, 27),
          "bell_tower": (58, 25), "pavilion": (54, 23), "graveyard": (52, 22), "barn_farm": (48, 20), "outpost_fort": (64, 28), "colonnade": (50, 21)}

def build_all():
    """id -> (Grid, biome tag, spacing, separation, salt). 20 designs x 5 palettes = 100."""
    out = {}; n = 0
    for fi, (fam, fn) in enumerate(FAMILIES.items()):
        for pi, (pal, P) in enumerate(PAL.items()):
            rng = random.Random(f"{fam}/{pal}"); loot = LOOTS[(fi + pi) % len(LOOTS)]
            sp, se = SPREAD[fam]; out[f"{fam}_{pal}"] = (fn(P, rng, loot), P["tag"], sp + pi * 2, se + pi, 2100 + n); n += 1
    return out
