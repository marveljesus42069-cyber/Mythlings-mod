"""The Citadel: one huge castle (97 x 107 blocks; 10 layers of foundation holding a dungeon; keep 30 high). Vanilla blocks only; loot tables ship with the mod.
Interiors are written as cave_air so hills never poke into rooms (Grid never writes plain air). Stairs `facing` = the full-block (high) side."""
import math, random
from grid import Grid
import structures as S
from structures2 import sign
from structures3 import stair, slab, crenel, building

W, D, H, Y = 97, 107, 64, 10          # footprint x, z (incl. gate approach), height, ground surface layer
CA = "minecraft:cave_air"
SB, MB, CB = "minecraft:stone_bricks", "minecraft:mossy_stone_bricks", "minecraft:cracked_stone_bricks"
PLANK, LOG, TILES = "minecraft:spruce_planks", "minecraft:stripped_dark_oak_log", "minecraft:deepslate_tiles"
ROLE = dict(healer="mythlings_healer", quest="mythlings_questmaster", market="mythlings_market", trainer="mythlings_trainer", forge="mythlings_forge", stabler="mythlings_stabler")
L_HALL, L_ARM, L_LIB, L_STAB, L_TRE, L_DUN, L_TOW = [f"mythlings:chests/castle_{n}" for n in ("hall", "armory", "library", "stable", "treasury", "dungeon", "tower")]

def carve(g, x1, y1, z1, x2, y2, z2): g.fill(x1, y1, z1, x2, y2, z2, CA)
def lamp(g, x, y, z): g.set(x, y, z, "minecraft:lantern[hanging=false]")
def hang(g, x, y, z): g.set(x, y, z, "minecraft:lantern[hanging=true]")
def flag(g, x, y, z, h=5, colour="red"):
    g.pillar(x, z, y, y + h, "minecraft:oak_fence"); g.fill(x + 1, y + h - 2, z, x + 2, y + h, z, f"minecraft:{colour}_wool")
def bld(g, x0, z0, w, d, **kw):
    """structures3.building on the courtyard floor; cave_air goes back inside (building pops cells)."""
    r = building(g, x0, z0, w, d, Y, **kw); h = kw.get("height", 4)
    for x in range(x0 + 1, x0 + w - 1):
        for yy in range(Y + 1, Y + h):
            for z in range(z0 + 1, z0 + d - 1):
                if g.get(x, yy, z) is None: g.set(x, yy, z, CA)
    return r
def free_cells(x1, z1, x2, z2, occupied): return [(x, z) for x in range(x1, x2 + 1) for z in range(z1, z2 + 1) if (x, z) not in occupied]

def round_tower(g, cx, cz, r, h, door_dx):
    for yy in range(1, h + 1): g.ring(cx, cz, r, Y + yy, SB)
    for yy in range(1, h + 1):
        for x in range(cx - 8, cx + 9):
            for z in range(cz - 8, cz + 9):
                if math.hypot(x - cx, z - cz) <= r - 1.4: g.set(x, Y + yy, z, CA)
    lx = cx - 6
    for fy in (Y + 8, Y + 15, Y + 22): g.disc(cx, cz, r - 1.2, fy, PLANK); g.set(lx, fy, cz, CA)
    g.disc(cx, cz, r + 0.9, Y + h, SB); g.set(lx, Y + h, cz, CA)
    g.pillar(lx, cz, Y + 1, Y + h + 1, "minecraft:ladder[facing=east]")
    k = 0
    while r - 0.3 - k * 0.85 > 1.2: g.ring(cx, cz, r - 0.3 - k * 0.85, Y + h + 1 + k, TILES); k += 1
    g.disc(cx, cz, 1.4, Y + h + 1 + k, TILES); flag(g, cx, Y + h + 2 + k, cz, 5)
    g.chest(cx + 3, Y + h + 1, cz, L_TOW, "west"); lamp(g, cx + 3, Y + h + 2, cz) if False else lamp(g, cx - 3, Y + h + 1, cz)
    for dx in (7, 8): carve(g, cx + door_dx * dx, Y + 1, cz, cx + door_dx * dx, Y + 3, cz)       # doorway towards the courtyard
    for fy in (Y + 4, Y + 11, Y + 18): lamp(g, cx + 3, fy - (1 if fy == Y + 4 else 0), cz) if fy != Y + 4 else lamp(g, cx + 3, Y + 1, cz)

def sq_tower(g, x0, z0, s, h, door, loot=None):
    for yy in range(1, h + 1):
        for x in range(x0, x0 + s):
            for z in range(z0, z0 + s):
                e = min(x - x0, x0 + s - 1 - x, z - z0, z0 + s - 1 - z)
                g.set(x, Y + yy, z, SB if e <= 1 else CA)
    lx, lz = x0 + 2, z0 + s // 2
    g.fill(x0 + 2, Y + 10, z0 + 2, x0 + s - 3, Y + 10, z0 + s - 3, PLANK); g.set(lx, Y + 10, lz, CA)
    g.fill(x0, Y + h, z0, x0 + s - 1, Y + h, z0 + s - 1, SB); g.set(lx, Y + h, lz, CA)
    crenel(g, x0, z0, x0 + s - 1, z0 + s - 1, Y + h + 1, SB); g.set(x0 + 1, Y + h + 1, lz, SB)
    g.pillar(lx, lz, Y + 1, Y + h + 1, "minecraft:ladder[facing=east]")
    mx, mz = x0 + s // 2, z0 + s // 2
    if door == "s": carve(g, mx, Y + 1, z0 + s - 2, mx, Y + 3, z0 + s - 1)
    if door == "n": carve(g, mx, Y + 1, z0, mx, Y + 3, z0 + 1)
    if door == "e": carve(g, x0 + s - 2, Y + 1, mz, x0 + s - 1, Y + 3, mz)
    if door == "w": carve(g, x0, Y + 1, mz, x0 + 1, Y + 3, mz)
    lamp(g, mx, Y + 1, mz); lamp(g, mx, Y + 11, mz)
    if loot: g.chest(x0 + s - 3, Y + h + 1, z0 + s - 3, loot, "north")
    flag(g, mx, Y + h + 1, mz, 6)

def furnish(g, kind, x1, z1, x2, z2, fy, side):
    """Chamber interior (x1..x2, z1..z2) on floor layer fy; the outer wall is on `side` (n/s/e/w), furniture hugs it and faces into the room."""
    y = fy + 1; mx, mz = (x1 + x2) // 2, (z1 + z2) // 2
    wall = {"n": [(x, z1) for x in range(x1, x2 + 1)], "s": [(x, z2) for x in range(x1, x2 + 1)], "w": [(x1, z) for z in range(z1, z2 + 1)], "e": [(x2, z) for z in range(z1, z2 + 1)]}[side]
    face = {"n": "south", "s": "north", "w": "east", "e": "west"}[side]
    free = free_cells(x1, z1, x2, z2, set(wall))
    lamp(g, free[0][0], y, free[0][1]) if kind not in ("bedroom",) else None
    if kind == "bedroom":
        bx, bz = wall[len(wall) // 2]; dx, dz = {"south": (0, 1), "north": (0, -1), "east": (1, 0), "west": (-1, 0)}[face]
        g.set(bx, y, bz, f"minecraft:red_bed[facing={face},occupied=false,part=foot]"); g.set(bx + dx, y, bz + dz, f"minecraft:red_bed[facing={face},occupied=false,part=head]")
        g.chest(*wall[0][:1], y, wall[0][1], L_HALL, face); g.set(free[-1][0], y, free[-1][1], "minecraft:red_carpet"); lamp(g, wall[-1][0], y, wall[-1][1])
    elif kind == "library":
        for (x, z) in wall: g.set(x, y, z, "minecraft:bookshelf"); g.set(x, y + 1, z, "minecraft:bookshelf")
        g.set(mx, y, mz, "minecraft:enchanting_table"); g.chest(free[-1][0], y, free[-1][1], L_LIB, face)
    elif kind == "armory":
        g.set(wall[0][0], y, wall[0][1], "minecraft:anvil[facing=east]"); g.set(wall[1][0], y, wall[1][1], "minecraft:grindstone[face=floor,facing=east]")
        g.set(wall[2][0], y, wall[2][1], "minecraft:smithing_table"); g.chest(wall[-1][0], y, wall[-1][1], L_ARM, face); g.chest(wall[-2][0], y, wall[-2][1], L_ARM, face)
    elif kind == "kitchen":
        for i, (x, z) in enumerate(wall): g.set(x, y, z, ["minecraft:smoker[facing=%s,lit=false]" % face, "minecraft:barrel[facing=up]", "minecraft:furnace[facing=%s,lit=false]" % face][i % 3])
        g.chest(free[-1][0], y, free[-1][1], L_STAB, face); g.set(mx, y, mz, "minecraft:cauldron")
    elif kind == "treasury":
        for i, (x, z) in enumerate(wall):
            if i % 2 == 0 and i // 2 < 3: g.chest(x, y, z, L_TRE, face)
            elif i % 2 == 1: g.set(x, y, z, "minecraft:gold_block")
        g.set(mx, y, mz, "minecraft:gold_block")
    elif kind == "war":
        g.set(mx, y, mz, "minecraft:cartography_table")
        for (x, z) in wall: g.set(x, y, z, "minecraft:bookshelf")
        g.chest(free[-1][0], y, free[-1][1], L_HALL, face)
    elif kind == "chapel":
        g.set(wall[len(wall) // 2][0], y, wall[len(wall) // 2][1], "minecraft:chiseled_stone_bricks"); g.chest(wall[0][0], y, wall[0][1], L_LIB, face); lamp(g, wall[-1][0], y, wall[-1][1])

def keep(g):
    kx1, kz1, kx2, kz2 = 28, 24, 68, 64
    for yy in range(1, 28):
        for x in range(kx1, kx2 + 1):
            for z in range(kz1, kz2 + 1):
                e = min(x - kx1, kx2 - x, z - kz1, kz2 - z)
                g.set(x, Y + yy, z, (MB if yy % 9 == 0 else SB) if e <= 1 else CA)
    g.fill(kx1, Y + 28, kz1, kx2, Y + 28, kz2, SB); crenel(g, kx1, kz1, kx2, kz2, Y + 29, SB); crenel(g, kx1, kz1, kx2, kz2, Y + 30, SB)
    for x in range(kx1 + 4, kx2, 8):                                                              # arrow slits on every face, three storeys
        for yy in (4, 5, 13, 14, 22, 23):
            for z in (kz1, kz2): g.set(x, Y + yy, z, "minecraft:glass_pane"); g.set(x, Y + yy, z + (1 if z == kz1 else -1), "minecraft:glass_pane")
    for z in range(kz1 + 4, kz2, 8):
        for yy in (4, 5, 13, 14, 22, 23):
            for x in (kx1, kx2): g.set(x, Y + yy, z, "minecraft:glass_pane"); g.set(x + (1 if x == kx1 else -1), Y + yy, z, "minecraft:glass_pane")
    for (tx, tz) in ((kx1 - 1, kz1 - 1), (kx2 + 1, kz1 - 1), (kx1 - 1, kz2 + 1), (kx2 + 1, kz2 + 1)):  # solid corner turrets with tile cones
        for yy in range(1, 37): g.disc(tx, tz, 4.6, Y + yy, SB)
        for k in range(8): g.disc(tx, tz, 5.6 - k * 0.75, Y + 37 + k, TILES)
        flag(g, tx, Y + 45, tz, 6)
    # floors: ground hall, two upper storeys, 21x21 void through the middle
    g.fill(30, Y, 26, 66, Y, 62, "minecraft:polished_andesite")
    for fy in (Y + 10, Y + 19): g.fill(30, fy, 26, 66, fy, 62, PLANK); carve(g, 38, fy, 34, 58, fy, 54)
    for z in range(27, 62): g.fill(47, Y + 1, z, 49, Y + 1, z, "minecraft:red_carpet")
    for z in range(34, 55, 3):                                                                    # long tables with benches
        for x in (41, 55): g.set(x, Y + 1, z, "minecraft:spruce_fence"); g.set(x, Y + 2, z, "minecraft:spruce_pressure_plate")
        g.set(40, Y + 1, z, stair("spruce", "west")); g.set(42, Y + 1, z, stair("spruce", "east")); g.set(54, Y + 1, z, stair("spruce", "west")); g.set(56, Y + 1, z, stair("spruce", "east"))
    for z in (36, 44, 52):
        for x in (37, 59): g.pillar(x, z, Y + 1, Y + 9, LOG)
    for x in range(38, 59, 4): g.fill(x, Y + 27, 34, x, Y + 27, 54, LOG)                            # ceiling beams, lanterns hang below
    for x in (42, 46, 50, 54):
        for z in (38, 44, 50): hang(g, x, Y + 26, z)
    g.fill(44, Y + 1, 27, 52, Y + 1, 31, "minecraft:polished_andesite"); g.fill(45, Y + 2, 27, 51, Y + 2, 28, "minecraft:polished_andesite")   # throne dais
    g.set(48, Y + 3, 27, stair("quartz", "north")); g.set(48, Y + 4, 27, "minecraft:gold_block")
    for x in (46, 50): g.pillar(x, 27, Y + 3, Y + 5, "minecraft:gold_block")
    g.chest(44, Y + 2, 30, L_HALL, "east"); g.chest(52, Y + 2, 30, L_HALL, "west")
    flag(g, 42, Y + 1, 28, 7, "blue"); flag(g, 54, Y + 1, 28, 7, "blue")
    for x in (31, 65):                                                                            # hearths in the side walls
        for z in (38, 48): g.fill(x, Y + 1, z - 1, x, Y + 4, z + 1, "minecraft:bricks"); g.set(x, Y + 1, z, "minecraft:campfire[lit=true,signal_fire=false]"); g.fill(x, Y + 2, z, x, Y + 4, z, CA)
    g.npc(48, Y + 1, 33, ROLE["quest"], "Castellan of the Citadel", "minecraft:librarian", 0.0)
    g.npc(45, Y + 1, 58, ROLE["healer"], "Citadel Healer", "minecraft:cleric", 180.0)
    sign(g, 46, Y + 1, 60, "THE GREAT HALL. Wipe your boots, wipe your wings.", 0)
    # ladders at the void corners: ground -> storey 2 -> storey 3 -> roof
    for (px, pz, lx, f) in ((38, 34, 37, "west"), (58, 34, 59, "east"), (38, 54, 37, "west"), (58, 54, 59, "east")):
        lz = pz; g.pillar(px, pz, Y + 1, Y + 29, LOG)
        for fy in (Y + 10, Y + 19, Y + 28): g.set(lx, fy, lz, CA)
        g.pillar(lx, lz, Y + 1, Y + 29, f"minecraft:ladder[facing={f}]")
    for x in range(37, 60):                                                                       # railings round the void on both upper storeys
        for z in range(33, 56):
            if 38 <= x <= 58 and 34 <= z <= 54: continue
            if x in (37, 59) or z in (33, 55):
                if (x, z) in ((37, 34), (59, 34), (37, 54), (59, 54)): continue
                for fy in (Y + 11, Y + 20): g.set(x, fy, z, "minecraft:oak_fence")
    # chambers round the galleries (4 deep), partition walls on the gallery side, a door gap per chamber
    kinds2 = ["bedroom", "library", "armory", "kitchen", "bedroom", "library", "armory", "bedroom", "kitchen", "library"]
    kinds3 = ["bedroom", "treasury", "war", "chapel", "bedroom", "treasury", "war", "bedroom", "chapel", "treasury"]
    for fy, kinds in ((Y + 10, kinds2), (Y + 19, kinds3)):
        for yy in range(1, 9):
            g.fill(34, fy + yy, 31, 34, fy + yy, 57, SB); g.fill(62, fy + yy, 31, 62, fy + yy, 57, SB)
            g.fill(30, fy + yy, 30, 66, fy + yy, 30, SB); g.fill(30, fy + yy, 58, 66, fy + yy, 58, SB)
        ki = 0
        for (side, a, b, c1, c2) in (("n", 30, 66, 26, 29), ("s", 30, 66, 59, 62), ("w", 31, 57, 30, 33), ("e", 31, 57, 63, 66)):
            n = 4 if side in "ns" else 3; cuts = [a + round(i * (b - a + 1) / n) for i in range(1, n)]
            bounds = [a - 1] + cuts + [b + 1]
            for i in range(n):
                lo, hi = bounds[i] + 1, bounds[i + 1] - 1
                if i < n - 1:                                                                      # divider wall at cuts[i]
                    for yy in range(1, 9):
                        if side in "ns": g.fill(cuts[i], fy + yy, c1, cuts[i], fy + yy, c2, SB)
                        else: g.fill(c1, fy + yy, cuts[i], c2, fy + yy, cuts[i], SB)
                kind = kinds[ki % len(kinds)]; ki += 1; mid = (lo + hi) // 2
                door = {"n": (mid, 30), "s": (mid, 58), "w": (34, mid), "e": (62, mid)}[side]
                for yy in (1, 2): g.set(door[0], fy + yy, door[1], "minecraft:iron_bars" if kind == "treasury" else CA)
                if side in "ns": furnish(g, kind, lo, c1, hi, c2, fy, side)
                else: furnish(g, kind, c1, lo, c2, hi, fy, side)
    # entrance: arch through the south wall, porch
    carve(g, 46, Y + 1, 63, 50, Y + 5, 64)
    for x in (44, 52): g.pillar(x, 66, Y + 1, Y + 6, LOG)
    g.fill(44, Y + 7, 66, 52, Y + 7, 66, LOG); hang(g, 46, Y + 6, 66); hang(g, 50, Y + 6, 66)
    flag(g, 43, Y + 1, 66, 8, "red"); flag(g, 53, Y + 1, 66, 8, "red")

def dungeon(g):
    carve(g, 30, 1, 26, 66, 4, 28); carve(g, 47, 1, 29, 49, 4, 61)                                # main corridor + spine
    carve(g, 30, 1, 27, 30, Y, 27); g.pillar(30, 27, 1, Y + 1, "minecraft:ladder[facing=east]")  # entry shaft from the hall (ladder on the keep's west wall)
    g.set(30, Y, 27, CA)
    for x in range(32, 66, 6): lamp(g, x, 1, 26)
    for z in range(31, 61, 6): lamp(g, 47, 1, z)
    rooms = {"w": [(36, 31, 45, 39, "prison"), (36, 42, 45, 50, "guard"), (36, 53, 45, 61, "cellar")], "e": [(51, 31, 60, 39, "armory"), (51, 42, 60, 50, "treasure"), (51, 53, 60, 61, "crypt")]}
    for side, lst in rooms.items():
        for (x1, z1, x2, z2, kind) in lst:
            carve(g, x1, 1, z1, x2, 4, z2); zm = (z1 + z2) // 2; dx = 46 if side == "w" else 50
            carve(g, dx, 1, zm, dx, 3, zm)
            ox = x1 if side == "w" else x2; face = "east" if side == "w" else "west"
            if kind == "treasure":
                for yy in (1, 2, 3): g.set(dx, yy, zm, "minecraft:iron_bars")
                for z in range(z1 + 1, z2, 2): g.chest(ox + (1 if side == "w" else -1) * 0 + 0, 1, z, L_TRE, face) if False else None
                for z in (z1 + 1, z1 + 3, z1 + 5, z1 + 7): g.chest(x2, 1, z, L_TRE, "west")
                for z in (z1 + 2, z1 + 4, z1 + 6): g.set(x2, 1, z, "minecraft:gold_block")
                lamp(g, 55, 1, zm); lamp(g, 55, 1, zm - 2)
            elif kind == "prison":
                for z in (z1 + 3, z1 + 6):
                    for x in range(x1, x2 + 1):
                        for yy in (1, 2, 3): g.set(x, yy, z, "minecraft:iron_bars") if x != x1 + 4 else None
                for z in (z1 + 1, z1 + 4, z1 + 7): g.set(x1, 1, z, "minecraft:hay_block[axis=y]"); g.set(x1 + 1, 1, z, "minecraft:white_carpet")
                g.chest(x2, 1, z2, L_DUN, "west"); lamp(g, x2, 1, z1)
            elif kind == "guard":
                g.set(40, 1, zm, "minecraft:spruce_fence"); g.set(40, 2, zm, "minecraft:spruce_pressure_plate"); g.chest(x1, 1, zm, L_DUN, "east")
                g.set(x2, 1, z1, "minecraft:barrel[facing=up]"); g.set(x2, 1, z2, "minecraft:barrel[facing=up]"); g.set(x1, 1, z1, "minecraft:anvil[facing=north]")
            elif kind == "cellar":
                for z in range(z1, z2 + 1, 2): g.set(x1, 1, z, "minecraft:barrel[facing=up]"); g.set(x1 + 1, 1, z, "minecraft:barrel[facing=up]")
                g.chest(x2, 1, zm, L_DUN, "west"); g.set(x2, 1, z1, "minecraft:hay_block[axis=y]")
            elif kind == "armory":
                g.chest(x2, 1, z1, L_ARM, "west"); g.chest(x2, 1, z2, L_ARM, "west"); g.set(x2, 1, zm, "minecraft:grindstone[face=floor,facing=west]"); lamp(g, 55, 1, zm)
            elif kind == "crypt":
                for z in (z1 + 1, z1 + 4, z1 + 7): g.set(x2 - 1, 1, z, "minecraft:stone_brick_slab[type=bottom]"); g.set(x2 - 2, 1, z, "minecraft:stone_brick_slab[type=bottom]")
                for _ in range(14): g.set(g.rng.randrange(x1, x2 + 1), g.rng.randrange(1, 5), g.rng.randrange(z1, z2 + 1), "minecraft:cobweb") if True else None
                g.chest(x1, 1, zm, L_DUN, "east"); g.set(x1, 1, z1, "minecraft:candle[candles=3,lit=true]")

def yard(g):
    SPRUCE = dict(wall="minecraft:spruce_planks", floor=PLANK, roof="spruce", plank="spruce", post="minecraft:stripped_spruce_log")
    # west stables
    bld(g, 12, 28, 15, 9, door_side="east", height=5, **SPRUCE)
    for x in (14, 17, 20): g.fill(x, Y + 1, 30, x, Y + 2, 32, "minecraft:oak_fence"); g.set(x + 1, Y + 1, 29, "minecraft:hay_block[axis=y]")
    g.chest(24, Y + 1, 31, L_STAB, "west"); g.set(13, Y + 1, 35, "minecraft:hay_block[axis=y]"); g.set(14, Y + 1, 35, "minecraft:hay_block[axis=y]"); lamp(g, 24, Y + 1, 34)
    g.npc(22, Y + 1, 34, ROLE["stabler"], "Stable Hand", "minecraft:shepherd", 90.0)
    # east barracks
    bld(g, 70, 28, 15, 9, door_side="west", height=5, wall=SB, floor="minecraft:stone_bricks", roof="stone_brick", plank="dark_oak", post="minecraft:polished_andesite")
    for i, x in enumerate(range(72, 82, 2)): g.set(x, Y + 1, 30, "minecraft:red_bed[facing=south,occupied=false,part=foot]"); g.set(x, Y + 1, 31, "minecraft:red_bed[facing=south,occupied=false,part=head]")
    g.chest(81, Y + 1, 34, L_ARM, "west"); g.chest(81, Y + 1, 35, L_ARM, "west"); g.set(72, Y + 1, 35, "minecraft:crafting_table")
    g.npc(76, Y + 1, 34, ROLE["trainer"], "Drill Sergeant", "minecraft:armorer", 90.0)
    # west kitchen
    bld(g, 12, 56, 15, 9, door_side="east", height=5, **SPRUCE)
    for i, x in enumerate(range(13, 25)): g.set(x, Y + 1, 58, ["minecraft:smoker[facing=south,lit=false]", "minecraft:barrel[facing=up]", "minecraft:furnace[facing=south,lit=false]", "minecraft:hay_block[axis=y]"][i % 4])
    g.chest(24, Y + 1, 62, L_STAB, "west"); g.set(18, Y + 1, 61, "minecraft:cauldron"); lamp(g, 14, Y + 1, 62)
    # east chapel
    bld(g, 70, 66, 15, 9, door_side="west", height=5, wall=SB, floor="minecraft:smooth_stone", roof="stone_brick", plank="birch", post="minecraft:polished_andesite")
    for x in range(73, 80, 2):
        for z in (68, 69, 71, 72): g.set(x, Y + 1, z, stair("oak", "west"))
    for z in (69, 70, 71): g.set(82, Y + 1, z, "minecraft:chiseled_stone_bricks")
    g.chest(82, Y + 2, 70, L_LIB, "west"); hang(g, 76, Y + 5, 70) if False else lamp(g, 82, Y + 1, 68)
    # east smithy (open-sided)
    for (x, z) in ((70, 48), (82, 48), (70, 56), (82, 56)): g.pillar(x, z, Y + 1, Y + 4, "minecraft:stripped_spruce_log")
    g.fill(70, Y + 5, 48, 82, Y + 5, 56, slab("spruce")); g.fill(71, Y + 5, 49, 81, Y + 5, 55, slab("spruce"))
    for i, b in enumerate(("minecraft:anvil[facing=east]", "minecraft:grindstone[face=floor,facing=south]", "minecraft:blast_furnace[facing=south,lit=false]", "minecraft:smithing_table", "minecraft:lava_cauldron")): g.set(72 + i * 2, Y + 1, 49, b)
    g.chest(80, Y + 1, 54, L_ARM, "west"); lamp(g, 71, Y + 1, 55)
    g.npc(76, Y + 1, 52, ROLE["forge"], "Citadel Smith", "minecraft:weaponsmith", 0.0)
    # west market stalls
    for i, x in enumerate((12, 17, 22)):
        for (px, pz) in ((x, 68), (x + 3, 68), (x, 72), (x + 3, 72)): g.pillar(px, pz, Y + 1, Y + 3, "minecraft:oak_fence")
        col = ["red", "yellow", "blue"][i]; g.fill(x, Y + 4, 68, x + 3, Y + 4, 72, f"minecraft:{col}_wool")
        for dx in (1, 2): g.set(x + dx, Y + 1, 70, "minecraft:barrel[facing=up]")
    g.npc(19, Y + 1, 71, ROLE["market"], "Citadel Merchant", "minecraft:shepherd", 0.0)
    # gardens flanking the avenue
    for (gx1, gx2) in ((30, 42), (54, 66)):
        for x in range(gx1, gx2 + 1):
            for z in range(68, 85):
                if x in (gx1, gx2) or z in (68, 84): g.set(x, Y + 1, z, "minecraft:oak_leaves[persistent=true,distance=1]") if not (z == 68 and 38 <= x <= 60) else None
                elif g.get(x, Y, z) not in (None, SB) and g.rng.random() < 0.28: g.set(x, Y + 1, z, g.rng.choice(["minecraft:poppy", "minecraft:dandelion", "minecraft:cornflower", "minecraft:allium", "minecraft:azure_bluet", "minecraft:short_grass"]))
        cx = (gx1 + gx2) // 2; g.fill(cx - 1, Y, 75, cx + 1, Y, 77, "minecraft:stone_bricks"); g.set(cx, Y + 1, 76, "minecraft:water[level=0]")
        g.set(cx - 2, Y + 1, 76, stair("stone_brick", "west")); g.set(cx + 2, Y + 1, 76, stair("stone_brick", "east"))
    for z in range(66, 86, 5):                                                                     # avenue lamp posts
        for x in (44, 52): g.pillar(x, z, Y + 1, Y + 2, "minecraft:oak_fence"); lamp(g, x, Y + 3, z)
    g.fill(45, Y, 62, 51, Y, 96, "minecraft:stone_bricks")
    sign(g, 46, Y + 1, 98, "THE CITADEL. Guests welcome. Dragons: ask first.", 0)

def castle(seed=7):
    g = Grid(W, H, D, seed)
    g.fill(0, 0, 0, 96, Y - 1, 96, SB); g.fill(36, Y - 3, 97, 60, Y - 1, 106, "minecraft:cobblestone"); g.fill(0, Y, 0, 96, Y, 96, "minecraft:cobblestone")
    g.scatter((3, Y, 3, 93, Y, 93), [("minecraft:gravel", 3), ("minecraft:grass_block", 4), ("minecraft:coarse_dirt", 2), ("minecraft:mossy_cobblestone", 2), (SB, 2)], 0.8)
    carve(g, 0, Y + 1, 0, 96, Y + 16, 96); carve(g, 36, Y + 1, 97, 60, Y + 8, 106)
    g.fill(45, Y, 97, 51, Y, 106, SB); g.fill(40, Y, 97, 44, Y, 106, "minecraft:gravel"); g.fill(52, Y, 97, 56, Y, 106, "minecraft:gravel")
    for z in range(99, 107, 4):
        for x in (44, 52): g.pillar(x, z, Y + 1, Y + 2, "minecraft:oak_fence"); lamp(g, x, Y + 3, z)
    for x in range(W):                                                                              # curtain wall
        for z in range(97):
            d = min(x, z, 96 - x, 96 - z)
            if d > 2: continue
            for yy in range(1, 12): g.set(x, Y + yy, z, SB)
            if d == 0:
                for yy in (12, 13):
                    if (x + z) % 2 == 0: g.set(x, Y + yy, z, SB)
                if (x + z) % 6 == 3: g.set(x, Y + 6, z, "minecraft:iron_bars")
            elif d == 2: g.set(x, Y + 12, z, "minecraft:cobblestone_wall")
            elif d == 1 and (x + z) % 8 == 0: lamp(g, x, Y + 12, z)
    for (cx, cz, dx) in ((9, 9, 1), (87, 9, -1), (9, 87, 1), (87, 87, -1)): round_tower(g, cx, cz, 7.6, 27, dx)
    sq_tower(g, 43, 0, 11, 20, "s"); sq_tower(g, 0, 43, 11, 20, "e"); sq_tower(g, 86, 43, 11, 20, "w")
    sq_tower(g, 33, 86, 11, 24, "n", L_TOW); sq_tower(g, 53, 86, 11, 24, "n", L_TOW)
    g.fill(44, Y + 1, 90, 52, Y + 14, 96, SB); carve(g, 46, Y + 1, 86, 50, Y + 6, 96)                 # gatehouse: passage, raised portcullis, battlements
    for x in range(46, 51): g.fill(x, Y + 5, 91, x, Y + 6, 91, "minecraft:iron_bars")
    crenel(g, 44, 90, 52, 96, Y + 15, SB); hang(g, 48, Y + 6, 94); hang(g, 48, Y + 6, 88)
    flag(g, 44, Y + 15, 93, 6, "blue"); flag(g, 52, Y + 15, 93, 6, "blue")
    keep(g); dungeon(g); yard(g)
    for (x, y, z), v in list(g.cells.items()):                                                       # weathering
        if v == SB:
            r = g.rng.random()
            if r < 0.10: g.cells[(x, y, z)] = MB
            elif r < 0.18: g.cells[(x, y, z)] = CB
    return g
