"""Procedural builders for every Mythlings structure template. Foundation = bottom FOUND layers (the structure is sunk by FOUND blocks).
Legendary shrines keep their ALTAR block at the exact centre column (odd sizes): the mod looks there to wake the legendary."""
import math
from grid import Grid

FOUND = 3
ALTARS = {  # must match core/LegendarySites.java (checked by validate.py)
    "shrine_dawnspire": "minecraft:gold_block", "shrine_moonless": "minecraft:crying_obsidian",
    "shrine_cairn": "minecraft:chiseled_stone_bricks", "shrine_choir": "minecraft:lightning_rod",
    "shrine_spiral": "minecraft:prismarine_bricks", "shrine_henge": "minecraft:blue_ice", "shrine_forge": "minecraft:blast_furnace",
}

def base(g, mat, r=None, cx=None, cz=None):
    """Solid foundation so a shrine never floats on slopes."""
    cx = g.w // 2 if cx is None else cx; cz = g.d // 2 if cz is None else cz
    if r is None: g.fill(0, 0, 0, g.w - 1, FOUND - 1, g.d - 1, mat)
    else:
        for y in range(FOUND): g.disc(cx, cz, r, y, mat)

def dawnspire():
    g = Grid(19, 17, 19, 11); c = 9; y0 = FOUND
    base(g, "minecraft:smooth_quartz", 9)
    for i, r in enumerate((9, 7, 5)):                      # three stepped golden terraces
        g.disc(c, c, r, y0 + i, "minecraft:quartz_block" if i != 1 else "minecraft:smooth_quartz")
        g.ring(c, c, r, y0 + i, "minecraft:gold_block" if i == 2 else "minecraft:chiseled_quartz_block", 0.9)
    top = y0 + 3
    g.disc(c, c, 3, top - 1, "minecraft:cut_copper")
    for k in range(8):                                     # eight slim light-spires
        a = k * math.pi / 4; x = c + round(6.2 * math.cos(a)); z = c + round(6.2 * math.sin(a))
        g.pillar(x, z, y0 + 1, y0 + 8, "minecraft:quartz_pillar"); g.set(x, y0 + 9, z, "minecraft:sea_lantern")
        g.set(x, y0 + 10, z, "minecraft:gold_block")
    for k in range(4):                                     # the golden arch of the sun: 4 ribs meeting above the altar
        a = k * math.pi / 2
        for t in range(0, 21):
            u = t / 20; rr = 6.2 * (1 - u); yy = y0 + 9 + round(5 * math.sin(u * math.pi / 2))
            g.set(c + round(rr * math.cos(a)), yy, c + round(rr * math.sin(a)), "minecraft:gold_block" if t % 5 == 0 else "minecraft:cut_copper_slab[type=top]")
    g.set(c, top, c, ALTARS["shrine_dawnspire"])
    for dx, dz in ((1, 0), (-1, 0), (0, 1), (0, -1), (1, 1), (-1, -1), (1, -1), (-1, 1)): g.set(c + dx, top - 0, c + dz, "minecraft:sea_lantern")
    g.set(c, top + 1, c, None)
    return g

def moonless():
    g = Grid(17, 15, 17, 12); c = 8; y0 = FOUND
    base(g, "minecraft:deepslate_bricks", 8)
    g.disc(c, c, 8, y0, "minecraft:polished_blackstone_bricks"); g.disc(c, c, 6, y0 + 1, "minecraft:polished_deepslate")
    g.ring(c, c, 8, y0 + 1, "minecraft:blackstone_wall", 0.9)
    g.scatter((0, y0, 0, 16, y0 + 1, 16), [("minecraft:sculk", 3), ("minecraft:cracked_polished_blackstone_bricks", 2)], 0.18)
    for t in range(0, 27):                                  # a crescent of black arch behind the altar (north side)
        a = math.pi * (1.05 + 0.9 * t / 26); x = c + round(7 * math.cos(a)); z = c + round(7 * math.sin(a)) + 0
        for yy in range(y0 + 2, y0 + 2 + 6 + round(4 * math.sin(math.pi * t / 26))): g.set(x, yy, z, "minecraft:polished_blackstone" if yy % 3 else "minecraft:purple_stained_glass")
    for k in range(6):
        a = k * math.pi / 3 + 0.3; x = c + round(4.5 * math.cos(a)); z = c + round(4.5 * math.sin(a))
        g.set(x, y0 + 2, z, "minecraft:soul_lantern[hanging=false]")
    g.disc(c, c, 2, y0 + 1, "minecraft:obsidian")
    g.set(c, y0 + 2, c, ALTARS["shrine_moonless"])
    return g

def cairn():
    g = Grid(15, 20, 15, 13); c = 7; y0 = FOUND
    base(g, "minecraft:cobblestone", 7)
    stones = [("minecraft:stone", 4), ("minecraft:andesite", 3), ("minecraft:cobblestone", 3), ("minecraft:mossy_cobblestone", 2), ("minecraft:tuff", 1)]
    for lvl in range(0, 10):                                # stacked, narrowing boulders: a mountain in miniature
        r = 7 - lvl * 0.62
        g.disc(c, c, r, y0 + lvl, "minecraft:stone")
    g.scatter((0, y0, 0, 14, y0 + 9, 14), stones, 0.9)
    for k in range(9):                                       # spiral ramp up the side
        a = k * 0.62; r = 6.0 - k * 0.5; x = c + round(r * math.cos(a)); z = c + round(r * math.sin(a))
        g.set(x, y0 + k + 1, z, "minecraft:stone_brick_slab[type=bottom]"); g.set(x, y0 + k, z, "minecraft:stone_bricks")
    topy = y0 + 9
    g.disc(c, c, 2, topy, "minecraft:smooth_stone"); g.erode((c - 2, topy, c - 2, c + 2, topy, c + 2), 0.0)
    g.set(c, topy + 1, c, ALTARS["shrine_cairn"])
    g.set(c + 2, topy + 1, c, "minecraft:lantern[hanging=false]"); g.set(c - 2, topy + 1, c, "minecraft:lantern[hanging=false]")
    g.pillar(c, c + 2, topy + 1, topy + 3, "minecraft:stone_brick_wall"); g.pillar(c, c - 2, topy + 1, topy + 3, "minecraft:stone_brick_wall")
    return g

def choir():
    g = Grid(21, 15, 21, 14); c = 10; y0 = FOUND
    base(g, "minecraft:waxed_cut_copper", 10)
    mats = ["minecraft:waxed_copper_block", "minecraft:waxed_exposed_copper", "minecraft:waxed_weathered_copper", "minecraft:waxed_oxidized_copper", "minecraft:iron_block"]
    for i, r in enumerate((10, 8, 6, 4, 2)):                  # five concentric rings, each a different tone (the five rings of the choir)
        g.ring(c, c, r, y0, mats[i], 1.1)
        for k in range(r * 3):
            a = k * 2 * math.pi / (r * 3); x = c + round(r * math.cos(a)); z = c + round(r * math.sin(a))
            if k % 3 == 0: g.set(x, y0 + 1, z, "minecraft:lightning_rod[facing=up]")
    g.disc(c, c, 1, y0, "minecraft:copper_block"); g.pillar(c, c, y0 + 1, y0 + 1, "minecraft:copper_block")
    g.set(c, y0 + 2, c, ALTARS["shrine_choir"] + "[facing=up]")
    for k in range(4):                                       # tuning-fork spires at the four corners
        x = 2 + (k % 2) * 16; z = 2 + (k // 2) * 16
        g.pillar(x, z, y0 + 1, y0 + 9, "minecraft:waxed_oxidized_copper"); g.pillar(x + 1, z, y0 + 5, y0 + 9, "minecraft:waxed_oxidized_copper")
        g.set(x, y0 + 10, z, "minecraft:lightning_rod[facing=up]"); g.set(x + 1, y0 + 10, z, "minecraft:lightning_rod[facing=up]")
    return g

def spiral():
    g = Grid(19, 13, 19, 15); c = 9; y0 = FOUND
    base(g, "minecraft:prismarine", 9)
    for t in range(0, 220):                                  # a logarithmic spiral of prismarine curling in to the centre, rising as it goes
        u = t / 219; a = u * 3.8 * math.pi * 2; r = 9 * (1 - u) ** 0.9 + 1.2
        x = c + round(r * math.cos(a)); z = c + round(r * math.sin(a)); h = y0 + round(u * 5)
        for yy in range(y0, h + 1): g.set(x, yy, z, "minecraft:prismarine_bricks" if (yy + t) % 3 else "minecraft:dark_prismarine")
        g.set(x, h + 1, z, "minecraft:sea_lantern" if t % 17 == 0 else None)
    g.disc(c, c, 2, y0 + 5, "minecraft:dark_prismarine")
    g.set(c, y0 + 6, c, ALTARS["shrine_spiral"])
    for dx, dz in ((2, 0), (-2, 0), (0, 2), (0, -2)): g.set(c + dx, y0 + 6, c + dz, "minecraft:sea_lantern")
    return g

def henge():
    g = Grid(21, 13, 21, 16); c = 10; y0 = FOUND
    base(g, "minecraft:packed_ice", 10)
    g.disc(c, c, 10, y0, "minecraft:snow_block"); g.disc(c, c, 6, y0, "minecraft:packed_ice")
    for k in range(10):                                      # ten standing stones with lintels: a henge for the aurora
        a = k * 2 * math.pi / 10; x = c + round(8.2 * math.cos(a)); z = c + round(8.2 * math.sin(a)); h = 6 + (k % 3)
        g.pillar(x, z, y0 + 1, y0 + h, "minecraft:packed_ice" if k % 2 else "minecraft:blue_ice")
        g.set(x, y0 + h + 1, z, "minecraft:light_blue_stained_glass" if k % 3 == 0 else "minecraft:blue_ice")
    for k in range(10):                                      # lintels between neighbouring stones
        a1 = k * 2 * math.pi / 10; a2 = (k + 1) * 2 * math.pi / 10
        for s in range(1, 6):
            a = a1 + (a2 - a1) * s / 6
            g.set(c + round(8.2 * math.cos(a)), y0 + 5, c + round(8.2 * math.sin(a)), "minecraft:packed_ice")
    g.scatter((0, y0, 0, 20, y0, 20), [("minecraft:powder_snow", 1), ("minecraft:ice", 2)], 0.12)
    g.disc(c, c, 2, y0 + 1, "minecraft:packed_ice")
    g.set(c, y0 + 2, c, ALTARS["shrine_henge"])
    return g

def forge():
    g = Grid(17, 16, 17, 17); c = 8; y0 = FOUND
    base(g, "minecraft:blackstone")
    g.fill(1, y0, 1, 15, y0, 15, "minecraft:polished_blackstone_bricks")
    g.shell(2, y0 + 1, 2, 14, y0 + 6, 14, "minecraft:blackstone"); g.fill(3, y0 + 1, 3, 13, y0 + 5, 13, None)
    g.fill(3, y0 + 1, 3, 13, y0 + 1, 13, "minecraft:smooth_basalt")
    g.fill(7, y0 + 1, 2, 9, y0 + 3, 2, None)                # the great door
    for z in range(3, 8): g.set(8, y0 + 1, z, "minecraft:magma_block")       # a glowing channel to the altar
    g.fill(2, y0 + 7, 2, 14, y0 + 7, 14, "minecraft:polished_blackstone_bricks")
    for (x, z) in ((3, 3), (13, 3), (3, 13), (13, 13)):       # four chimneys with banked fire
        g.pillar(x, z, y0 + 7, y0 + 13, "minecraft:bricks"); g.set(x, y0 + 14, z, "minecraft:campfire[lit=true,signal_fire=false]")
    for (x, z) in ((5, 5), (11, 5), (5, 11), (11, 11)): g.set(x, y0 + 2, z, "minecraft:anvil[facing=north]")
    g.set(c, y0 + 2, c, ALTARS["shrine_forge"] + "[facing=south,lit=false]")
    for (x, z) in ((6, 8), (10, 8)): g.set(x, y0 + 2, z, "minecraft:lava_cauldron")
    return g

# ---------------- ordinary structures ----------------
def mossbell_ruins():
    g = Grid(23, 12, 23, 21); c = 11; y0 = FOUND
    base(g, "minecraft:mossy_cobblestone")
    mats = [("minecraft:mossy_stone_bricks", 4), ("minecraft:stone_bricks", 3), ("minecraft:cracked_stone_bricks", 3), ("minecraft:mossy_cobblestone", 2)]
    g.fill(2, y0, 2, 20, y0, 20, "minecraft:stone_bricks")
    g.shell(2, y0 + 1, 2, 20, y0 + 6, 20, "minecraft:stone_bricks"); g.fill(3, y0 + 1, 3, 19, y0 + 6, 19, None)
    g.fill(10, y0 + 1, 2, 12, y0 + 3, 2, None); g.fill(10, y0 + 1, 20, 12, y0 + 3, 20, None)    # gates
    for x in range(5, 19, 4): g.pillar(x, 11, y0 + 1, y0 + 5, "minecraft:stone_brick_wall")
    g.scatter((0, y0, 0, 22, y0 + 7, 22), mats, 0.8); g.erode((2, y0 + 3, 2, 20, y0 + 7, 20), 0.45)
    g.set(c, y0 + 1, c, "minecraft:mossy_stone_brick_stairs[facing=north]"); g.disc(c, c, 2, y0 + 1, "minecraft:moss_block", False)
    g.chest(c, y0 + 2, c, "mythlings:chests/ruins")
    g.set(5, y0 + 1, 5, "minecraft:chiseled_stone_bricks"); g.set(17, y0 + 1, 17, "minecraft:chiseled_stone_bricks")
    return g

def tinker_lab():
    g = Grid(21, 10, 15, 22); y0 = FOUND
    base(g, "minecraft:cobblestone")
    g.fill(0, y0, 0, 20, y0, 14, "minecraft:smooth_stone")
    g.shell(0, y0 + 1, 0, 20, y0 + 5, 14, "minecraft:iron_block"); g.fill(1, y0 + 1, 1, 19, y0 + 4, 13, None)
    g.shell(0, y0 + 1, 0, 20, y0 + 5, 14, "minecraft:copper_block")
    g.fill(0, y0 + 1, 6, 0, y0 + 3, 8, None)                # entrance
    g.fill(1, y0 + 1, 1, 19, y0 + 1, 13, "minecraft:cut_copper") ; g.fill(1, y0 + 5, 1, 19, y0 + 5, 13, "minecraft:copper_grate")
    for x in (5, 9, 13):                                    # glass specimen tanks
        g.shell(x, y0 + 2, 2, x + 2, y0 + 4, 4, "minecraft:glass"); g.fill(x + 1, y0 + 2, 3, x + 1, y0 + 3, 3, "minecraft:water")
    for x in range(3, 18, 2): g.set(x, y0 + 4, 12, "minecraft:redstone_lamp[lit=false]")
    g.set(16, y0 + 2, 8, "minecraft:brewing_stand"); g.set(17, y0 + 2, 8, "minecraft:cauldron"); g.set(16, y0 + 2, 11, "minecraft:bookshelf"); g.set(17, y0 + 2, 11, "minecraft:bookshelf")
    g.chest(18, y0 + 2, 12, "mythlings:chests/lab", "west"); g.chest(3, y0 + 2, 12, "mythlings:chests/lab", "east")
    g.erode((0, y0 + 1, 0, 20, y0 + 6, 14), 0.10); g.scatter((0, y0, 0, 20, y0 + 5, 14), [("minecraft:waxed_weathered_copper", 3), ("minecraft:exposed_copper", 3), ("minecraft:cracked_stone_bricks", 1)], 0.2)
    return g

def lullabloom_sanctuary():
    g = Grid(23, 9, 23, 23); c = 11; y0 = FOUND
    base(g, "minecraft:dirt", 11)
    g.disc(c, c, 11, y0, "minecraft:moss_block"); g.disc(c, c, 4, y0, "minecraft:water")
    g.ring(c, c, 5, y0, "minecraft:clay", 0.9)
    g.ring(c, c, 11, y0 + 1, "minecraft:cherry_fence", 0.9); g.fill(11, y0 + 1, 22, 11, y0 + 1, 22, None); g.fill(11, y0 + 1, 0, 11, y0 + 1, 0, None)
    for k in range(6):                                      # gazebo of cherry wood
        a = k * math.pi / 3; x = c + round(8 * math.cos(a)); z = c + round(8 * math.sin(a))
        g.pillar(x, z, y0 + 1, y0 + 4, "minecraft:cherry_log"); g.set(x, y0 + 5, z, "minecraft:cherry_planks")
    g.disc(c, c, 8, y0 + 6, "minecraft:cherry_slab[type=bottom]", True, 6)
    g.scatter((0, y0, 0, 22, y0, 22), [("minecraft:pink_petals", 0), ("minecraft:grass_block", 2), ("minecraft:moss_block", 3)], 0.25)
    for k in range(10):
        a = k * 0.628 + 0.2; r = 6.5 if k % 2 else 9.5
        g.set(c + round(r * math.cos(a)), y0 + 1, c + round(r * math.sin(a)), "minecraft:pink_tulip" if k % 3 else "minecraft:azure_bluet")
    for k in range(4): g.set(c + [2, -2, 0, 0][k], y0 + 1, c + [0, 0, 2, -2][k], "minecraft:hay_block[axis=y]")
    g.chest(c + 6, y0 + 1, c, "mythlings:chests/sanctuary", "west")
    return g

def hushwood_temple():
    g = Grid(19, 14, 19, 24); c = 9; y0 = FOUND
    base(g, "minecraft:deepslate_bricks")
    for i in range(5):                                      # a stepped pyramid half-swallowed by the wood
        g.fill(i, y0 + i, i, 18 - i, y0 + i, 18 - i, "minecraft:mossy_cobblestone" if i % 2 else "minecraft:deepslate_bricks")
    g.fill(7, y0 + 5, 7, 11, y0 + 8, 11, "minecraft:deepslate_tiles"); g.fill(8, y0 + 5, 8, 10, y0 + 7, 10, None)
    g.fill(8, y0 + 5, 7, 10, y0 + 6, 7, None)               # hidden entry, one block of cracked brick disguises it
    g.set(9, y0 + 5, 7, "minecraft:cracked_deepslate_bricks"); g.set(9, y0 + 6, 7, "minecraft:cracked_deepslate_bricks")
    g.fill(9, y0 + 1, 9, 9, y0 + 4, 9, None); g.fill(8, y0 + 1, 8, 10, y0 + 1, 10, "minecraft:polished_deepslate") # inner shaft
    g.chest(9, y0 + 6, 9, "mythlings:chests/temple", "south"); g.set(8, y0 + 6, 9, "minecraft:soul_lantern[hanging=false]"); g.set(10, y0 + 6, 9, "minecraft:soul_lantern[hanging=false]")
    g.scatter((0, y0, 0, 18, y0 + 8, 18), [("minecraft:mossy_cobblestone", 3), ("minecraft:sculk", 1), ("minecraft:moss_block", 2)], 0.2)
    return g

def monolith():
    g = Grid(11, 22, 11, 25); c = 5; y0 = FOUND
    base(g, "minecraft:stone", 5)
    g.disc(c, c, 5, y0, "minecraft:calcite"); g.disc(c, c, 3, y0 + 1, "minecraft:smooth_basalt")
    for h in range(0, 15):                                  # a leaning spire of amethyst-veined stone with a split top
        w = 1 if h < 10 else 0
        g.fill(c - w, y0 + 2 + h, c - w, c + w, y0 + 2 + h, c + w, "minecraft:calcite" if h % 4 else "minecraft:amethyst_block")
    g.set(c, y0 + 17, c, "minecraft:budding_amethyst"); g.set(c + 1, y0 + 16, c, "minecraft:amethyst_cluster[facing=east]"); g.set(c - 1, y0 + 16, c, "minecraft:amethyst_cluster[facing=west]")
    g.set(c, y0 + 18, c, "minecraft:amethyst_cluster[facing=up]")
    for k in range(5): g.set(c + [3, -3, 0, 0, 2][k], y0 + 2, c + [0, 0, 3, -3, 2][k], "minecraft:amethyst_cluster[facing=up]")
    return g

BUILDERS = {  # id -> builder
    "shrine_dawnspire": dawnspire, "shrine_moonless": moonless, "shrine_cairn": cairn, "shrine_choir": choir,
    "shrine_spiral": spiral, "shrine_henge": henge, "shrine_forge": forge,
    "mossbell_ruins": mossbell_ruins, "tinker_lab": tinker_lab, "lullabloom_sanctuary": lullabloom_sanctuary,
    "hushwood_temple": hushwood_temple, "monolith": monolith,
}
