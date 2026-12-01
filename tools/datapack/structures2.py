"""Session 10 structures: 13 new landmarks, each with named NPCs (tag mythlings_npc:<id> -> core/Characters) and lore signs.
Run via gen_structures2.py (NOT gen_datapack.py, which must not be re-run). Vanilla blocks only so the pack loads without the mod."""
import math, textwrap
from grid import Grid
from nbt import L, Byte
import structures as S

FOUND = S.FOUND

def tag(cid): return "mythlings_npc:" + cid

def sign(g, x, y, z, text, rot=8):
    """Standing oak sign carrying `text` (wrapped to 4 lines of 15 chars). Plain-string messages (26.x text components)."""
    lines = textwrap.wrap(text, 15)[:4]; lines += [""] * (4 - len(lines))
    face = {"messages": L(8, lines), "color": "black", "has_glowing_text": Byte(0)}
    if g.get(x, y - 1, z) is None:                                       # never leave a sign floating: a fence post down to the foundation
        g.set(x, y - 1, z, "minecraft:spruce_fence")
        for yy in range(y - 2, -1, -1):
            if g.get(x, yy, z) is None: g.set(x, yy, z, "minecraft:cobblestone")
    g.set(x, y, z, f"minecraft:oak_sign[rotation={rot}]", {"id": "minecraft:sign", "front_text": face,
          "back_text": {"messages": L(8, [""] * 4), "color": "black", "has_glowing_text": Byte(0)}, "is_waxed": Byte(1)})

def gable(g, x1, z1, x2, z2, y, stair, block):
    """Pitched roof over the rectangle, ridge along x. stair = 'minecraft:oak_stairs'."""
    k = 0
    while z1 + k <= z2 - k:
        za, zb = z1 + k, z2 - k
        for x in range(x1 - 1, x2 + 2):
            if za == zb: g.set(x, y + k, za, block)
            else:
                g.set(x, y + k, za, f"{stair}[facing=north,half=bottom]"); g.set(x, y + k, zb, f"{stair}[facing=south,half=bottom]")
        k += 1

def room(g, x1, z1, x2, z2, y0, h, wall, floor, door=None, door_w=1):
    """Walled room with floor; door = ('s'|'n'|'e'|'w', offset-from-centre)."""
    g.fill(x1, y0, z1, x2, y0, z2, floor); g.shell(x1, y0 + 1, z1, x2, y0 + h, z2, wall); g.fill(x1 + 1, y0 + 1, z1 + 1, x2 - 1, y0 + h, z2 - 1, None)
    if door:
        side, off = door; cx, cz = (x1 + x2) // 2 + off, (z1 + z2) // 2 + off
        if side == "s": g.fill(cx, y0 + 1, z2, cx + door_w - 1, y0 + 2, z2, None)
        if side == "n": g.fill(cx, y0 + 1, z1, cx + door_w - 1, y0 + 2, z1, None)
        if side == "e": g.fill(x2, y0 + 1, cz, x2, y0 + 2, cz + door_w - 1, None)
        if side == "w": g.fill(x1, y0 + 1, cz, x1, y0 + 2, cz + door_w - 1, None)
def bed(g, x, y, z, color="red", face="north"):
    dx, dz = {"north": (0, -1), "south": (0, 1), "east": (1, 0), "west": (-1, 0)}[face]
    g.set(x, y, z, f"minecraft:{color}_bed[facing={face},part=foot]"); g.set(x + dx, y, z + dz, f"minecraft:{color}_bed[facing={face},part=head]")
def lamp(g, x, y, z): g.set(x, y, z, "minecraft:lantern[hanging=false]")
def hang(g, x, y, z): g.set(x, y, z, "minecraft:lantern[hanging=true]")
def table(g, x, y, z, top="minecraft:spruce_pressure_plate"): g.set(x, y, z, "minecraft:spruce_fence"); g.set(x, y + 1, z, top)

# ------------------------------------------------------------------ 1. The Hollow Archive
def archive_ruins():
    g = Grid(23, 13, 19, 3101); y0 = FOUND; S.base(g, "minecraft:stone_bricks")
    room(g, 1, 1, 21, 17, y0, 7, "minecraft:stone_bricks", "minecraft:polished_andesite", ("s", 0), 3)
    g.scatter((0, y0, 0, 22, y0 + 8, 18), [("minecraft:mossy_stone_bricks", 4), ("minecraft:cracked_stone_bricks", 3), ("minecraft:chiseled_stone_bricks", 1)], 0.35)
    g.erode((1, y0 + 4, 1, 21, y0 + 8, 17), 0.38)
    for x in range(3, 20):                                           # towering shelves along both long walls
        for z in (2, 16):
            for yy in range(1, 5): g.set(x, y0 + yy, z, "minecraft:bookshelf" if (x + yy) % 5 else None)
    for x in (6, 11, 16): g.pillar(x, 9, y0 + 1, y0 + 5, "minecraft:stone_brick_wall"); hang(g, x, y0 + 6, 9)
    for x in (8, 14): table(g, x, y0 + 1, 9)
    g.set(11, y0 + 1, 5, "minecraft:lectern[facing=south]"); g.set(4, y0 + 1, 9, "minecraft:enchanting_table"); g.set(18, y0 + 1, 9, "minecraft:cartography_table")
    g.chest(19, y0 + 1, 4, "mythlings:chests/ruins", "west"); g.chest(3, y0 + 1, 14, "mythlings:chests/temple", "east")
    sign(g, 9, y0 + 1, 18, "THE HOLLOW ARCHIVE. Read gently.", 0)
    g.npc(11, y0 + 1, 12, tag("archivist"), "Wren the Archivist", "minecraft:librarian", 0.0)
    return g

# ------------------------------------------------------------------ 2. The Ashen Arena
def battle_arena():
    g = Grid(33, 9, 33, 3102); c = 16; y0 = FOUND; S.base(g, "minecraft:coarse_dirt", 16)
    g.disc(c, c, 13, y0, "minecraft:sand"); g.ring(c, c, 9, y0, "minecraft:red_terracotta", 1.2); g.ring(c, c, 4, y0, "minecraft:red_terracotta", 1.0)
    g.disc(c, c, 1, y0, "minecraft:white_terracotta")
    for i, r in enumerate((14, 15, 16)):                              # three tiers of stands, rising outward
        for yy in range(i + 1): g.ring(c, c, r, y0 + yy, "minecraft:stone_bricks" if yy == i else "minecraft:smooth_stone", 1.1)
    for k in range(8):                                                 # banner posts with hanging flames
        a = k * math.pi / 4 + 0.2; x = c + round(13.5 * math.cos(a)); z = c + round(13.5 * math.sin(a))
        g.pillar(x, z, y0 + 1, y0 + 5, "minecraft:dark_oak_fence"); g.set(x, y0 + 6, z, "minecraft:lantern[hanging=false]")
    g.fill(c - 3, y0 + 1, 1, c + 3, y0 + 1, 3, "minecraft:stone_bricks"); g.fill(c - 1, y0 + 2, 2, c + 1, y0 + 2, 2, "minecraft:gold_block")   # the Champion's dais
    g.set(c, y0 + 3, 2, "minecraft:gold_block")
    sign(g, c - 4, y0 + 2, 6, "ASHEN ARENA. Bow second.", 8)
    g.npc(c, y0 + 4, 2, tag("arena_champion"), "Marrow the Ashen Champion", "minecraft:weaponsmith", 0.0)
    g.npc(c, y0 + 1, c + 8, "mythlings_trainer", "Arena Trainer", "minecraft:weaponsmith", 180.0)
    g.npc(c + 8, y0 + 1, c, "mythlings_trainer", "Arena Trainer", "minecraft:fletcher", 90.0)
    g.chest(c - 12, y0 + 1, c, "mythlings:chests/ruins", "east")
    return g

# ------------------------------------------------------------------ 3. Hermit's Hollow
def hermit_hut():
    g = Grid(17, 10, 17, 3103); c = 8; y0 = FOUND; S.base(g, "minecraft:dirt", 8)
    g.disc(c, c, 8, y0, "minecraft:grass_block"); g.scatter((0, y0, 0, 16, y0, 16), [("minecraft:moss_block", 3), ("minecraft:podzol", 2), ("minecraft:rooted_dirt", 1)], 0.35)
    for t in range(0, 40):                                              # a round hut of logs
        a = t * math.pi * 2 / 40; x = c + round(3.5 * math.cos(a)); z = c + round(3.5 * math.sin(a))
        for yy in range(1, 4): g.set(x, y0 + yy, z, "minecraft:spruce_log[axis=y]" if t % 5 == 0 else "minecraft:spruce_planks")
    g.disc(c, c, 3, y0 + 4, "minecraft:moss_block"); g.disc(c, c, 2, y0 + 5, "minecraft:moss_carpet"); g.set(c + 4, y0 + 2, c, None); g.set(c + 4, y0 + 3, c, None); g.set(c + 3, y0 + 2, c, None); g.set(c + 3, y0 + 3, c, None)
    bed(g, c - 2, y0 + 1, c + 1, "green", "north"); g.set(c + 1, y0 + 1, c - 2, "minecraft:barrel[facing=up]"); g.set(c - 1, y0 + 1, c - 2, "minecraft:cauldron"); lamp(g, c, y0 + 1, c - 1)
    g.set(c + 2, y0 + 1, c + 2, "minecraft:campfire[lit=true,signal_fire=false]")
    for k in range(5): g.set(c + 6 - (k % 2), y0 + 1, c - 5 + k * 2, "minecraft:pumpkin"); g.set(c - 6, y0 + 1, c - 5 + k * 2, "minecraft:melon")
    g.ring(c, c, 7.5, y0 + 1, "minecraft:spruce_fence", 0.8); g.fill(c + 7, y0 + 1, c - 1, c + 8, y0 + 1, c + 1, None)
    sign(g, c + 5, y0 + 1, c + 3, "A HAT IS A KIND OF ROOF. Do not touch.", 4)
    g.npc(c, y0 + 1, c + 1, tag("hermit"), "Old Pim the Hermit", "minecraft:shepherd", 90.0)
    return g

# ------------------------------------------------------------------ 4. Ranger Lookout
def ranger_station():
    g = Grid(13, 22, 13, 3104); c = 6; y0 = FOUND; S.base(g, "minecraft:dirt", 6)
    g.disc(c, c, 6, y0, "minecraft:grass_block")
    for (x, z) in ((3, 3), (9, 3), (3, 9), (9, 9)): g.pillar(x, z, y0 + 1, y0 + 11, "minecraft:stripped_spruce_log[axis=y]")
    for (x1, z1, x2, z2) in ((3, 3, 9, 3), (3, 9, 9, 9), (3, 3, 3, 9), (9, 3, 9, 9)): g.fill(x1, y0 + 5, z1, x2, y0 + 5, z2, "minecraft:spruce_planks")
    g.fill(3, y0 + 11, 3, 9, y0 + 11, 9, "minecraft:spruce_planks"); g.fill(4, y0 + 11, 4, 8, y0 + 11, 8, "minecraft:dark_oak_planks")
    g.shell(3, y0 + 12, 3, 9, y0 + 13, 9, "minecraft:spruce_fence"); g.fill(4, y0 + 12, 4, 8, y0 + 13, 8, None)
    g.pillar(3, 4, y0 + 1, y0 + 12, "minecraft:ladder[facing=south]")      # climbs the south face of the NW leg
    g.set(3, y0 + 11, 4, "minecraft:ladder[facing=south]"); g.set(3, y0 + 13, 4, None)
    for (x, z) in ((3, 3), (9, 3), (3, 9), (9, 9)): g.pillar(x, z, y0 + 12, y0 + 16, "minecraft:stripped_spruce_log[axis=y]")
    g.fill(3, y0 + 17, 3, 9, y0 + 17, 9, "minecraft:spruce_slab[type=bottom]")
    g.set(5, y0 + 12, 5, "minecraft:cartography_table"); g.set(7, y0 + 12, 5, "minecraft:barrel[facing=up]"); lamp(g, 6, y0 + 12, 8)
    sign(g, 6, y0 + 12, 4, "RANGER LOOKOUT. Shrines: that way.", 0)
    g.npc(6, y0 + 12, 6, tag("ranger"), "Tavi the Ranger", "minecraft:fletcher", 180.0)
    g.chest(10, y0 + 1, 6, "mythlings:chests/ruins", "west")
    return g

# ------------------------------------------------------------------ 5. Fossil Quarry
def fossil_quarry():
    g = Grid(29, 11, 29, 3105); c = 14; y0 = FOUND; S.base(g, "minecraft:sandstone", 14)
    g.disc(c, c, 14, y0, "minecraft:red_sand"); g.disc(c, c, 11, y0, "minecraft:coarse_dirt"); g.scatter((0, y0, 0, 28, y0, 28), [("minecraft:terracotta", 2), ("minecraft:gravel", 2), ("minecraft:sand", 1)], 0.4)
    for z in range(5, 24):                                              # a half-brushed skeleton: spine, ribs, skull
        g.set(c, y0 + 1, z, "minecraft:bone_block[axis=z]")
    for k, z in enumerate(range(7, 22, 3)):
        for side in (-1, 1):
            for t in range(0, 14):
                u = t / 13; x = c + side * round(4.2 * math.sin(u * math.pi * 0.8)); y = y0 + 1 + round(3.5 * (1 - math.cos(u * math.pi * 0.8)) / 2)
                g.set(x, y, z, "minecraft:bone_block[axis=y]")
    g.fill(c - 1, y0 + 1, 2, c + 1, y0 + 3, 4, "minecraft:bone_block"); g.set(c - 1, y0 + 3, 4, "minecraft:magma_block"); g.set(c + 1, y0 + 3, 4, "minecraft:magma_block")
    for (x, z) in ((5, 5), (23, 5), (5, 23), (23, 23)):                  # tents
        g.fill(x - 2, y0 + 1, z - 2, x + 2, y0 + 1, z + 2, "minecraft:white_carpet"); g.pillar(x - 2, z - 2, y0 + 1, y0 + 3, "minecraft:oak_fence"); g.pillar(x + 2, z + 2, y0 + 1, y0 + 3, "minecraft:oak_fence")
        g.fill(x - 2, y0 + 4, z - 2, x + 2, y0 + 4, z + 2, "minecraft:white_wool"); g.set(x, y0 + 1, z, "minecraft:barrel[facing=up]")
    g.chest(6, y0 + 1, 6, "mythlings:chests/wyrm", "south"); g.set(c + 4, y0 + 1, c + 9, "minecraft:brewing_stand"); g.set(c + 5, y0 + 1, c + 9, "minecraft:cauldron")
    sign(g, c - 4, y0 + 1, 24, "FOSSIL DIG. Do not sneeze.", 0)
    g.npc(c + 3, y0 + 1, c + 7, tag("paleontologist"), "Dr. Osk Fennick", "minecraft:toolsmith", 0.0)
    return g

# ------------------------------------------------------------------ 6. Starwatch Dome
def star_observatory():
    g = Grid(21, 18, 21, 3106); c = 10; y0 = FOUND; S.base(g, "minecraft:smooth_quartz", 10)
    g.disc(c, c, 10, y0, "minecraft:smooth_quartz"); g.ring(c, c, 8, y0, "minecraft:blue_terracotta", 1.2); g.ring(c, c, 5, y0, "minecraft:cyan_terracotta", 1.0)
    for k in range(7):                                                   # a constellation set into the floor
        a = k * 0.9 + 0.2; r = 3 + (k % 3) * 2; g.set(c + round(r * math.cos(a)), y0, c + round(r * math.sin(a)), "minecraft:sea_lantern")
    for yy in range(1, 11):                                              # glass dome shell
        rr = 9.5 * math.sqrt(max(0, 1 - ((yy - 0.5) / 10.5) ** 2))
        for t in range(0, 90):
            a = t * math.pi * 2 / 90; x = c + round(rr * math.cos(a)); z = c + round(rr * math.sin(a))
            if yy < 3 and 40 < t < 50: continue
            g.set(x, y0 + yy, z, "minecraft:tinted_glass" if (t + yy) % 6 else "minecraft:quartz_pillar[axis=y]")
    for t in range(0, 9): g.set(c + t - 2, y0 + 2 + t, c - 1 + (t // 3), "minecraft:copper_block"); g.set(c + t - 2, y0 + 3 + t, c - 1 + (t // 3), "minecraft:waxed_exposed_copper")   # the telescope
    g.set(c - 3, y0 + 1, c, "minecraft:lectern[facing=east]"); g.set(c + 3, y0 + 1, c, "minecraft:lectern[facing=west]"); lamp(g, c, y0 + 1, c + 4)
    sign(g, c, y0 + 1, c + 7, "STARWATCH. The sky is mid-sentence.", 0)
    g.npc(c, y0 + 1, c + 2, tag("astronomer"), "Lumen Vesk", "minecraft:librarian", 180.0)
    g.chest(c + 6, y0 + 1, c - 3, "mythlings:chests/lab", "west")
    return g

# ------------------------------------------------------------------ 7. Saltmurmur Pier
def fishers_pier():
    g = Grid(13, 11, 35, 3107); c = 6; y0 = FOUND
    g.fill(0, 0, 0, 12, y0 - 1, 6, "minecraft:sand"); g.fill(0, y0, 0, 12, y0, 6, "minecraft:sand")
    for z in range(4, 34):                                               # a long plank pier on piles
        for x in (5, 6, 7): g.set(x, y0 + 1, z, "minecraft:spruce_planks")
        if z % 4 == 0:
            for x in (4, 8): g.pillar(x, z, 0, y0 + 2, "minecraft:stripped_spruce_log[axis=y]"); lamp(g, x, y0 + 3, z)
            g.set(5, y0 + 2, z, "minecraft:spruce_fence"); g.set(7, y0 + 2, z, "minecraft:spruce_fence")
    g.fill(2, y0 + 1, 24, 10, y0 + 1, 34, "minecraft:spruce_planks"); g.shell(2, y0 + 2, 24, 10, y0 + 5, 34, "minecraft:spruce_planks"); g.fill(3, y0 + 2, 25, 9, y0 + 5, 33, None)
    g.fill(5, y0 + 2, 24, 7, y0 + 3, 24, None)
    g.fill(1, y0 + 6, 23, 11, y0 + 6, 34, "minecraft:spruce_slab[type=bottom]")
    for x in (4, 8): g.set(x, y0 + 2, 30, "minecraft:barrel[facing=up]")
    g.set(5, y0 + 2, 32, "minecraft:cauldron"); g.set(7, y0 + 2, 32, "minecraft:smoker[facing=north,lit=false]"); lamp(g, 6, y0 + 2, 28)
    g.chest(9, y0 + 2, 32, "mythlings:chests/sanctuary", "west")
    sign(g, 6, y0 + 2, 10, "SALTMURMUR PIER. Do not feed Bartholomew.", 8)
    g.npc(6, y0 + 2, 28, tag("fisher"), "Captain Brine", "minecraft:fisherman", 0.0)
    return g

# ------------------------------------------------------------------ 8. Poacher's Camp
def poacher_camp():
    g = Grid(23, 9, 23, 3108); c = 11; y0 = FOUND; S.base(g, "minecraft:coarse_dirt", 11)
    g.disc(c, c, 11, y0, "minecraft:coarse_dirt"); g.scatter((0, y0, 0, 22, y0, 22), [("minecraft:podzol", 3), ("minecraft:gravel", 2), ("minecraft:rooted_dirt", 2)], 0.4)
    for (x, z) in ((4, 4), (17, 4), (4, 17), (17, 17)):                  # slumped tents and cages
        g.fill(x - 2, y0 + 1, z - 2, x + 2, y0 + 3, z + 2, "minecraft:red_wool"); g.fill(x - 1, y0 + 1, z - 1, x + 1, y0 + 2, z + 1, None); g.set(x, y0 + 1, z + 2, None); g.set(x, y0 + 2, z + 2, None)
        g.erode((x - 2, y0 + 3, z - 2, x + 2, y0 + 3, z + 2), 0.35)
    for (x, z) in ((10, 3), (13, 3), (16, 9), (3, 12), (3, 16)):         # open, empty cages
        g.shell(x, y0 + 1, z, x + 2, y0 + 3, z + 2, "minecraft:iron_bars"); g.fill(x + 1, y0 + 1, z + 1, x + 1, y0 + 2, z + 1, None); g.set(x + 1, y0 + 1, z + 2, None); g.set(x + 1, y0 + 2, z + 2, None)
    g.set(c, y0 + 1, c, "minecraft:campfire[lit=false,signal_fire=false]")
    for (dx, dz) in ((2, 0), (-2, 0), (0, 2), (0, -2)): g.set(c + dx, y0 + 1, c + dz, "minecraft:hay_block[axis=y]")
    g.chest(12, y0 + 1, 18, "mythlings:chests/ruins", "north"); g.chest(18, y0 + 1, 12, "mythlings:chests/ruins", "west")
    sign(g, c, y0 + 1, c + 5, "EMPTY. Every cage. I opened them all. - D", 0)
    g.npc(c + 1, y0 + 1, c + 3, tag("poacher"), "Dax the Reformed Poacher", "minecraft:leatherworker", 0.0)
    return g

# ------------------------------------------------------------------ 9. The Nursery
def nursery_garden():
    g = Grid(23, 9, 23, 3109); c = 11; y0 = FOUND; S.base(g, "minecraft:dirt", 11)
    g.disc(c, c, 11, y0, "minecraft:moss_block"); g.scatter((0, y0, 0, 22, y0, 22), [("minecraft:grass_block", 3), ("minecraft:clay", 1), ("minecraft:rooted_dirt", 1)], 0.3)
    g.ring(c, c, 10.5, y0 + 1, "minecraft:cherry_fence", 0.8); g.fill(c, y0 + 1, 21, c, y0 + 1, 22, None)
    for k in range(6):                                                   # hay nests with a soft glow
        a = k * math.pi / 3 + 0.3; x = c + round(7 * math.cos(a)); z = c + round(7 * math.sin(a))
        for dx in (-1, 0, 1):
            for dz in (-1, 0, 1):
                if (dx, dz) != (0, 0): g.set(x + dx, y0 + 1, z + dz, "minecraft:hay_block[axis=y]")
        g.set(x, y0 + 1, z, "minecraft:moss_block"); lamp(g, x, y0 + 2, z)
    room(g, 8, 8, 14, 13, y0, 4, "minecraft:cherry_planks", "minecraft:smooth_stone", ("s", 0), 1)
    gable(g, 8, 8, 14, 13, y0 + 5, "minecraft:cherry_stairs", "minecraft:cherry_slab[type=bottom]")
    bed(g, 9, y0 + 1, 9, "pink", "south"); bed(g, 13, y0 + 1, 9, "pink", "south"); g.set(c, y0 + 1, 12, "minecraft:barrel[facing=up]")
    g.chest(c + 3, y0 + 1, 12, "mythlings:chests/sanctuary", "west")
    for k in range(10): g.set(c + [-9, 9, -8, 8, -4, 4, 0, -6, 6, 9][k], y0 + 1, c + [2, -3, -6, 6, 9, -9, 10, 8, -8, 5][k], ["minecraft:pink_tulip", "minecraft:azure_bluet", "minecraft:oxeye_daisy"][k % 3])
    sign(g, c - 2, y0 + 1, c + 9, "THE NURSERY. Naptime! Shh.", 0)
    g.npc(c, y0 + 1, c + 6, tag("caretaker"), "Auntie Bloom", "minecraft:farmer", 0.0)
    return g

# ------------------------------------------------------------------ 10. Memorial Grove
EPITAPHS = ["Good Shade. Excellent at hiding.", "Loved soup. Hated rain.", "Bwip.", "Slow, kind, always early for next year.", "Never once lost an argument. Ask the sand.",
            "Gave me a boot. I still wear it.", "Warm to the last.", "Followed everyone home. Stayed.", "Fell asleep on the job. Forgiven.", "Counted every wave. Finished.",
            "Carried letters. Wrong addresses. Right people.", "Small. The loudest hum I ever heard."]
def memorial_grove():
    g = Grid(23, 11, 23, 3110); c = 11; y0 = FOUND; S.base(g, "minecraft:dirt", 11)
    g.disc(c, c, 11, y0, "minecraft:podzol"); g.ring(c, c, 8, y0, "minecraft:gravel", 1.4); g.ring(c, c, 4, y0, "minecraft:gravel", 1.4)
    for z in range(0, 23): g.set(c, y0, z, "minecraft:gravel")
    for x in range(0, 23): g.set(x, y0, c, "minecraft:gravel")
    for k, text in enumerate(EPITAPHS):                                   # twelve small stones, each with a line of epitaph
        a = k * math.pi / 6 + 0.26; r = 8.2 if k % 2 else 5.8; x = c + round(r * math.cos(a)); z = c + round(r * math.sin(a))
        g.set(x, y0 + 1, z, "minecraft:cobblestone_wall"); g.set(x, y0 + 2, z, "minecraft:stone_brick_slab[type=bottom]")
        g.set(x + (1 if x < c else -1), y0 + 1, z, "minecraft:white_candle[candles=2,lit=true]")
        sign(g, x, y0 + 1, z + (1 if z < c else -1), text, 0 if z < c else 8)
    for (x, z) in ((3, 3), (19, 3), (3, 19), (19, 19)):
        g.pillar(x, z, y0 + 1, y0 + 6, "minecraft:spruce_log[axis=y]")
        for dx in (-2, -1, 0, 1, 2):
            for dz in (-2, -1, 0, 1, 2):
                if abs(dx) + abs(dz) <= 3: g.set(x + dx, y0 + 6 + (abs(dx) + abs(dz) > 2), z + dz, "minecraft:spruce_leaves[persistent=true]")
    g.fill(c - 1, y0 + 1, c - 1, c + 1, y0 + 1, c + 1, "minecraft:polished_andesite"); g.pillar(c, c, y0 + 2, y0 + 4, "minecraft:calcite"); g.set(c, y0 + 5, c, "minecraft:white_candle[candles=4,lit=true]")
    for (dx, dz) in ((2, 0), (-2, 0), (0, 2), (0, -2)): g.set(c + dx, y0 + 1, c + dz, "minecraft:soul_lantern[hanging=false]")
    g.npc(c + 2, y0 + 1, c + 2, tag("grave_keeper"), "Sexton Hollin", "minecraft:cleric", 225.0)
    return g

# ------------------------------------------------------------------ 11. Wayfarer Caravan
def caravan_camp():
    g = Grid(27, 9, 19, 3111); y0 = FOUND; S.base(g, "minecraft:coarse_dirt")
    g.fill(0, y0, 0, 26, y0, 18, "minecraft:dirt_path"); g.scatter((0, y0, 0, 26, y0, 18), [("minecraft:coarse_dirt", 3), ("minecraft:grass_block", 3), ("minecraft:gravel", 1)], 0.5)
    for i, cx in enumerate((5, 13, 21)):                                  # three covered wagons: a plank bed, wool hoops, wheels
        col = ["red", "yellow", "blue"][i]
        g.fill(cx - 2, y0 + 2, 3, cx + 2, y0 + 2, 9, "minecraft:spruce_planks")
        for z in range(3, 10):
            for yy, dx in ((3, 2), (4, 2), (5, 1)): g.set(cx - dx, y0 + yy, z, f"minecraft:{col}_wool"); g.set(cx + dx, y0 + yy, z, f"minecraft:{col}_wool")
            g.set(cx, y0 + 6, z, f"minecraft:{col}_wool")
        g.fill(cx - 1, y0 + 3, 9, cx + 1, y0 + 5, 9, None); g.fill(cx - 1, y0 + 3, 3, cx + 1, y0 + 5, 3, None)    # open front and back
        for z in (4, 8):
            for x in (cx - 3, cx + 3): g.pillar(x, z, y0 + 1, y0 + 3, "minecraft:oak_fence")                   # wheels
        g.set(cx, y0 + 3, 5, "minecraft:barrel[facing=up]"); lamp(g, cx, y0 + 3, 7)
        if i == 1: g.chest(cx - 1, y0 + 3, 7, "mythlings:chests/ruins", "east")
    g.set(13, y0 + 1, 13, "minecraft:campfire[lit=true,signal_fire=false]")
    for (dx, dz, f) in ((2, 0, "west"), (-2, 0, "east"), (0, 2, "north"), (0, -2, "south")): g.set(13 + dx, y0 + 1, 13 + dz, f"minecraft:spruce_stairs[facing={f},half=bottom]")
    g.fill(18, y0 + 1, 12, 24, y0 + 1, 12, "minecraft:spruce_planks")
    for x in range(18, 25): g.set(x, y0 + 2, 12, "minecraft:barrel[facing=up]" if x % 2 else "minecraft:hay_block[axis=y]")
    g.fill(17, y0 + 4, 11, 25, y0 + 4, 14, "minecraft:white_wool"); [g.pillar(px, pz, y0 + 1, y0 + 3, "minecraft:oak_fence") for px, pz in ((17, 11), (25, 11), (17, 14), (25, 14))]
    sign(g, 12, y0 + 1, 15, "WAYFARERS. Trade, rest, gossip.", 0)
    g.npc(21, y0 + 1, 13, "mythlings_market", "Caravan Trader", "minecraft:shepherd", 180.0)
    g.npc(11, y0 + 1, 14, tag("wayfarer"), "Juniper the Wayfarer", "minecraft:shepherd", 90.0)
    return g

# ------------------------------------------------------------------ 12. Prospector's Dig
def prospector_dig():
    g = Grid(23, 14, 23, 3112); c = 11; y0 = FOUND; S.base(g, "minecraft:stone", 11)
    for yy in range(0, 9):                                                # a rocky hill with teal-violet veins
        g.disc(c, c, 10 - yy * 0.95, y0 + yy, "minecraft:stone" if yy % 3 else "minecraft:andesite")
    g.scatter((0, y0, 0, 22, y0 + 9, 22), [("minecraft:deepslate", 3), ("minecraft:tuff", 2), ("minecraft:oxidized_copper", 2), ("minecraft:amethyst_block", 1), ("minecraft:prismarine", 1)], 0.35)
    g.fill(c - 1, y0 + 1, 12, c + 1, y0 + 3, 22, None)                    # the mine mouth, a timber frame
    for z in (14, 17, 20):
        g.pillar(c - 2, z, y0 + 1, y0 + 3, "minecraft:oak_log[axis=y]"); g.pillar(c + 2, z, y0 + 1, y0 + 3, "minecraft:oak_log[axis=y]"); g.fill(c - 2, y0 + 4, z, c + 2, y0 + 4, z, "minecraft:oak_planks"); hang(g, c, y0 + 3, z)
    for z in range(12, 23): g.set(c, y0 + 1, z, "minecraft:rail[shape=north_south]")
    for k in range(6): g.set(c + [-3, 3, -2, 2, 4, -4][k], y0 + 1, 3 + k, "minecraft:amethyst_cluster[facing=up]")
    g.set(c - 4, y0 + 1, 20, "minecraft:anvil[facing=east]"); g.set(c + 4, y0 + 1, 20, "minecraft:grindstone[face=floor,facing=west]"); g.set(c + 4, y0 + 1, 18, "minecraft:barrel[facing=up]")
    g.chest(c - 4, y0 + 1, 17, "mythlings:chests/lab", "east")
    sign(g, c - 3, y0 + 1, 22, "MYTHLITE DIG. Tap gently. Hum a little.", 0)
    g.npc(c + 3, y0 + 1, 20, tag("prospector"), "Prospector Ember Cobb", "minecraft:armorer", 180.0)
    return g

# ------------------------------------------------------------------ 13. The Wanderer's Inn
def wanderers_inn():
    g = Grid(25, 14, 19, 3113); y0 = FOUND; S.base(g, "minecraft:cobblestone")
    g.fill(0, y0, 0, 24, y0, 18, "minecraft:dirt_path")
    g.fill(2, y0, 2, 20, y0, 14, "minecraft:spruce_planks"); g.shell(2, y0 + 1, 2, 20, y0 + 4, 14, "minecraft:oak_planks"); g.fill(3, y0 + 1, 3, 19, y0 + 4, 13, None)
    for (x, z) in ((2, 2), (20, 2), (2, 14), (20, 14)): g.pillar(x, z, y0 + 1, y0 + 8, "minecraft:stripped_spruce_log[axis=y]")
    g.fill(2, y0 + 5, 2, 20, y0 + 5, 14, "minecraft:spruce_planks"); g.shell(2, y0 + 6, 2, 20, y0 + 8, 14, "minecraft:oak_planks"); g.fill(3, y0 + 6, 3, 19, y0 + 8, 13, None)
    gable(g, 2, 2, 20, 14, y0 + 9, "minecraft:spruce_stairs", "minecraft:spruce_slab[type=bottom]")
    g.fill(10, y0 + 1, 14, 12, y0 + 2, 14, None); g.fill(10, y0 + 1, 2, 12, y0 + 2, 2, None)
    for x in (6, 10, 14): g.fill(x, y0 + 2, 4, x + 1, y0 + 3, 4, "minecraft:glass_pane"); 
    for x in range(4, 9): g.set(x, y0 + 1, 12, "minecraft:barrel[facing=up]" if x % 2 else "minecraft:smoker[facing=north,lit=false]")
    for (x, z) in ((6, 6), (10, 7), (14, 6), (16, 10)): table(g, x, y0 + 1, z)
    for (x, z) in ((18, 4), (18, 5)): g.set(x, y0 + 1, z, "minecraft:bricks"); 
    g.pillar(19, 4, y0 + 1, y0 + 9, "minecraft:bricks"); g.set(18, y0 + 1, 4, "minecraft:campfire[lit=true,signal_fire=false]")
    for (x, z, c_) in ((5, 5, "red"), (8, 5, "blue"), (14, 5, "green")): bed(g, x, y0 + 6, z, c_, "south")
    g.fill(18, y0 + 5, 13, 18, y0 + 5, 13, None); g.pillar(18, 13, y0 + 1, y0 + 6, "minecraft:ladder[facing=north]")   # hatch + ladder up to the beds (leans on the south wall)
    g.chest(4, y0 + 1, 4, "mythlings:chests/sanctuary", "east"); lamp(g, 10, y0 + 1, 8); hang(g, 6, y0 + 4, 8); hang(g, 14, y0 + 4, 8)
    sign(g, 10, y0 + 1, 16, "THE WANDERER'S INN. Wipe your boots.", 0)
    g.npc(6, y0 + 1, 11, tag("innkeeper"), "Pippa the Innkeeper", "minecraft:butcher", 180.0)
    g.npc(16, y0 + 1, 12, "mythlings_healer", "Inn Nurse", "minecraft:cleric", 180.0)
    return g

BUILDERS = {"archive_ruins": archive_ruins, "battle_arena": battle_arena, "hermit_hut": hermit_hut, "ranger_station": ranger_station,
            "fossil_quarry": fossil_quarry, "star_observatory": star_observatory, "fishers_pier": fishers_pier, "poacher_camp": poacher_camp,
            "nursery_garden": nursery_garden, "memorial_grove": memorial_grove, "caravan_camp": caravan_camp, "prospector_dig": prospector_dig, "wanderers_inn": wanderers_inn}
