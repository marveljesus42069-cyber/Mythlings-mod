"""Procedural builders for every Mythlings structure template. Foundation = bottom FOUND layers (the structure is sunk by FOUND blocks).
Legendary shrines keep their ALTAR block at the exact centre column (odd sizes): the mod looks there to wake the legendary."""
import math
from grid import Grid

FOUND = 3
ALTARS = {  # must match core/LegendarySites.java (checked by validate.py)
    "shrine_dawnspire": "minecraft:gold_block", "shrine_moonless": "minecraft:crying_obsidian",
    "shrine_cairn": "minecraft:chiseled_stone_bricks", "shrine_choir": "minecraft:lightning_rod",
    "shrine_spiral": "minecraft:prismarine_bricks", "shrine_henge": "minecraft:blue_ice", "shrine_forge": "minecraft:blast_furnace",
    "shrine_greenheart": "minecraft:shroomlight", "shrine_clockwork": "minecraft:crafter", "shrine_stinger": "minecraft:verdant_froglight",
}
VAULTS = {  # shrine -> legendary whose altar it is (the vault chest under the altar holds the NEXT legendary's sigil, added by the mod)
    "shrine_dawnspire": "auralith", "shrine_moonless": "hush", "shrine_cairn": "tumbledown", "shrine_choir": "ostinato", "shrine_spiral": "oomphalo",
    "shrine_henge": "nivalune", "shrine_forge": "kilnagog", "shrine_greenheart": "eldervine", "shrine_clockwork": "horologon", "shrine_stinger": "scorvane",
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


def greenheart():
    """Eldervine: a hollow of living wood. Six giant roots arch over a mossy dais; the altar is a shroomlight heart set in a stump."""
    g = Grid(23, 24, 23, 27); c = 11; y0 = FOUND
    base(g, "minecraft:dirt", 11)
    g.disc(c, c, 11, y0, "minecraft:moss_block"); g.disc(c, c, 7, y0, "minecraft:mud")
    g.ring(c, c, 6, y0, "minecraft:water", 1.6); g.disc(c, c, 4, y0, "minecraft:rooted_dirt")
    g.scatter((0, y0, 0, 22, y0, 22), [("minecraft:grass_block", 3), ("minecraft:podzol", 2), ("minecraft:moss_block", 3)], 0.3)
    for k in range(6):                                   # six arching roots meeting above the altar
        a = k * math.pi / 3 + 0.2
        for t in range(0, 41):
            u = t / 40; rr = 10.5 * (1 - u) ** 0.8; yy = y0 + 1 + round(14 * math.sin(u * math.pi / 2) ** 0.9)
            x = c + round(rr * math.cos(a)); z = c + round(rr * math.sin(a))
            g.set(x, yy, z, "minecraft:mangrove_log[axis=y]" if t % 6 else "minecraft:mangrove_roots")
            if t < 22: g.set(x, yy - 1, z, "minecraft:mangrove_roots")
    for k in range(18):                                  # leaf canopy clumps along the arches
        a = k * math.pi / 9; rr = 3 + (k % 3) * 2.2; yy = y0 + 13 + (k % 4)
        for dx in (-1, 0, 1):
            for dz in (-1, 0, 1):
                g.set(c + round(rr * math.cos(a)) + dx, yy, c + round(rr * math.sin(a)) + dz, ["minecraft:azalea_leaves[persistent=true]", "minecraft:flowering_azalea_leaves[persistent=true]", "minecraft:cherry_leaves[persistent=true]"][(k + dx + dz) % 3])
    for k in range(8):                                   # hanging roots + glow berries
        a = k * math.pi / 4 + 0.4; x = c + round(3.2 * math.cos(a)); z = c + round(3.2 * math.sin(a))
        for yy in range(y0 + 9, y0 + 13): g.set(x, yy, z, "minecraft:hanging_roots")
        g.set(x, y0 + 8, z, "minecraft:shroomlight" if k % 2 else "minecraft:glow_lichen[down=true]")
    g.pillar(c, c, y0 + 1, y0 + 2, "minecraft:mangrove_log[axis=y]")
    g.set(c, y0 + 3, c, ALTARS["shrine_greenheart"])
    for dx, dz in ((2, 0), (-2, 0), (0, 2), (0, -2)): g.set(c + dx, y0 + 1, c + dz, "minecraft:mangrove_propagule[stage=0]" if False else "minecraft:azalea_leaves[persistent=true]")
    for k in range(10):
        a = k * 0.628 + 0.1; r = 8.5
        g.set(c + round(r * math.cos(a)), y0 + 1, c + round(r * math.sin(a)), ["minecraft:pink_tulip", "minecraft:azure_bluet", "minecraft:lily_of_the_valley"][k % 3])
    return g

def clockwork():
    """Horologon: a plaza laid out as a clock face. Twelve gold hour-pillars, an hour and minute hand inlaid in the floor, giant standing cogs, a pendulum arch."""
    g = Grid(21, 22, 21, 28); c = 10; y0 = FOUND
    base(g, "minecraft:stone_bricks", 10)
    g.disc(c, c, 10, y0, "minecraft:smooth_stone"); g.ring(c, c, 9, y0, "minecraft:waxed_cut_copper", 1.2); g.ring(c, c, 7, y0, "minecraft:polished_andesite", 0.9)
    for k in range(12):                                  # hour markers: pillars, taller at 12/3/6/9
        a = k * math.pi / 6 - math.pi / 2; x = c + round(8.2 * math.cos(a)); z = c + round(8.2 * math.sin(a)); h = 5 if k % 3 == 0 else 2
        g.pillar(x, z, y0 + 1, y0 + h, "minecraft:waxed_chiseled_copper"); g.set(x, y0 + h + 1, z, "minecraft:glowstone" if k % 3 == 0 else "minecraft:gold_block")
    for t in range(1, 8):                                # minute hand (long, gold) pointing at 12; hour hand (short, copper) pointing at 4
        g.set(c, y0, c - t, "minecraft:gold_block")
    for t in range(1, 5):
        g.set(c + round(t * math.cos(math.radians(30))), y0, c + round(t * math.sin(math.radians(30))), "minecraft:waxed_copper_block")
    g.disc(c, c, 2, y0 + 1, "minecraft:waxed_exposed_cut_copper"); g.disc(c, c, 1, y0 + 2, "minecraft:gold_block")
    g.set(c, y0 + 3, c, ALTARS["shrine_clockwork"])
    for (cx, cz) in ((3, 3), (17, 3), (3, 17), (17, 17)):  # four standing cogs: vertical discs with teeth, in alternating planes
        vert_x = (cx + cz) % 2 == 0
        for i in range(-4, 5):
            for j in range(-4, 5):
                d = math.hypot(i, j)
                if 1.6 <= d <= 3.6 or (d <= 4.4 and (round(math.atan2(j, i) * 4 / math.pi)) % 2 == 0 and d > 3.6) or d < 0.9:
                    x, z = (cx + i, cz) if vert_x else (cx, cz + i)
                    g.set(x, y0 + 6 + j, z, "minecraft:iron_block" if d < 3.8 else "minecraft:waxed_oxidized_copper")
        g.pillar(cx, cz, y0 + 1, y0 + 5, "minecraft:iron_bars")
    for x in (c - 3, c + 3): g.pillar(x, c + 7, y0 + 1, y0 + 12, "minecraft:waxed_cut_copper")   # the pendulum arch behind the altar
    g.fill(c - 3, y0 + 13, c + 7, c + 3, y0 + 13, c + 7, "minecraft:waxed_chiseled_copper")
    g.pillar(c, c + 7, y0 + 6, y0 + 12, "minecraft:iron_bars"); g.fill(c - 1, y0 + 3, c + 7, c + 1, y0 + 5, c + 7, "minecraft:gold_block")
    return g

def stinger():
    """Scorvane: a scorpion carapace shrine. Eight arched legs around a shell dome, two pincer arms, a tail of crystal arcing over the altar."""
    g = Grid(25, 20, 25, 29); c = 12; y0 = FOUND
    base(g, "minecraft:blackstone", 12)
    g.disc(c, c, 12, y0, "minecraft:coarse_dirt"); g.disc(c, c, 9, y0, "minecraft:deepslate_tiles"); g.ring(c, c, 9, y0, "minecraft:polished_blackstone_bricks", 1.2)
    g.scatter((0, y0, 0, 24, y0, 24), [("minecraft:moss_block", 3), ("minecraft:slime_block", 1), ("minecraft:cracked_deepslate_tiles", 3)], 0.25)
    for k in range(8):                                   # eight legs: arches from the rim up and over, planted at the edge
        a = k * math.pi / 4 + math.pi / 8
        for t in range(0, 26):
            u = t / 25; rr = 11.5 - 4.5 * math.sin(u * math.pi); yy = y0 + 1 + round(6 * math.sin(u * math.pi))
            g.set(c + round(rr * math.cos(a)), yy, c + round(rr * math.sin(a)), "minecraft:polished_blackstone" if t % 4 else "minecraft:amethyst_block")
    for t in range(0, 20):                               # the shell dome, half-buried ribs
        for k in range(5):
            a = k * math.pi / 5 + math.pi * 0.5 - math.pi / 2 + 0.1; u = t / 19; rr = 7.5 * math.cos(u * math.pi / 2); yy = y0 + 1 + round(5 * math.sin(u * math.pi / 2))
            for sgn in (1, -1): g.set(c + round(rr * math.cos(a) * sgn), yy, c + round(rr * math.sin(a) * sgn), "minecraft:deepslate_tiles")
    g.disc(c, c, 3, y0 + 1, "minecraft:polished_deepslate"); g.disc(c, c, 1, y0 + 2, "minecraft:polished_blackstone_bricks")
    g.set(c, y0 + 3, c, ALTARS["shrine_stinger"])
    for sgn in (-1, 1):                                  # pincer arms reaching north (negative z)
        for t in range(0, 16):
            u = t / 15; x = c + sgn * round(4 + 5 * math.sin(u * math.pi * 0.7)); z = c - 4 - round(8 * u); yy = y0 + 1 + round(2 * u)
            g.fill(x, yy, z, x, yy + 1, z, "minecraft:purple_terracotta" if t % 3 else "minecraft:amethyst_block")
        g.set(c + sgn * 8, y0 + 2, c - 13, "minecraft:lime_stained_glass"); g.set(c + sgn * 9, y0 + 2, c - 12, "minecraft:lime_stained_glass")
    for t in range(0, 36):                               # the tail: climbs from the south, arcs over the altar, ends in a crystal stinger
        u = t / 35; z = c + 11 - round(17 * u); yy = y0 + 2 + round(11 * math.sin(u * math.pi * 0.95))
        g.fill(c, yy, z, c, yy + 1, z, "minecraft:purple_terracotta" if t % 2 else "minecraft:deepslate_tiles")
        if t % 7 == 0: g.set(c, yy + 2, z, "minecraft:amethyst_cluster[facing=up]")
    g.pillar(c, c - 6, y0 + 8, y0 + 9, "minecraft:lime_stained_glass"); g.set(c, y0 + 7, c - 6, "minecraft:verdant_froglight")
    for k in range(7):                                   # toxic crystal spires
        a = k * 0.9 + 0.3; r = 5 + (k % 3); x = c + round(r * math.cos(a)); z = c + round(r * math.sin(a))
        g.pillar(x, z, y0 + 1, y0 + 3 + (k % 3), "minecraft:lime_stained_glass"); g.set(x, y0 + 4 + (k % 3), z, "minecraft:amethyst_cluster[facing=up]")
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

def wyrm_ribcage():
    """The fossilised ribcage of a long-dead wyrm: a vertebral spine with 8 pairs of curving ribs and a skull at the head end.
    Long axis = z. Two loot chests lie between the ribs (chests/wyrm). Bone blocks only, so it reads as a landmark from far away."""
    W, H, D = 25, 19, 47
    g = Grid(W, H, D, 26); c = W // 2; y0 = FOUND
    base(g, "minecraft:smooth_basalt")
    g.fill(c - 3, y0, 4, c + 3, y0, D - 5, "minecraft:smooth_basalt")
    for z in range(6, D - 6):                                 # the spine: a ridge of vertebrae that sags slightly in the middle
        sag = round(1.5 * math.sin(math.pi * (z - 6) / (D - 12)))
        g.set(c, y0 + 1 + sag, z, "minecraft:bone_block[axis=z]")
        if z % 3 == 0: g.set(c, y0 + 2 + sag, z, "minecraft:bone_block[axis=y]")
    for k, z in enumerate(range(9, D - 9, 4)):                # ribs: arches that start thin, swell mid-chest and taper to the tail
        span = 9 - abs(k - 4) * 0.6
        height = 13 - abs(k - 4) * 1.0
        for side in (-1, 1):
            for t in range(0, 61):                            # an arch: out and up, then curling back in over the spine
                u = t / 60; a = u * math.pi * 0.86
                x = c + side * round(span * math.sin(a)); y = y0 + 1 + round(height * (1 - math.cos(a)) / 2)
                g.set(x, min(y, H - 2), z, "minecraft:bone_block[axis=y]" if t % 5 else "minecraft:bone_block[axis=x]")
                if 12 < t < 40: g.set(x + side, min(y, H - 2), z, "minecraft:bone_block[axis=y]")   # thicker mid-chest
    # skull (north end): a boxy wedge with eye sockets and a row of teeth
    g.fill(c - 3, y0 + 1, 0, c + 3, y0 + 5, 5, "minecraft:bone_block")
    g.fill(c - 2, y0 + 2, 1, c + 2, y0 + 4, 4, None)
    g.set(c - 2, y0 + 4, 5, None); g.set(c + 2, y0 + 4, 5, None)
    g.set(c - 3, y0 + 5, 4, "minecraft:magma_block"); g.set(c + 3, y0 + 5, 4, "minecraft:magma_block")      # embers still glow in the sockets
    for x in range(c - 2, c + 3, 1): g.set(x, y0 + 1, 0, "minecraft:white_concrete" if x % 2 else "minecraft:bone_block")
    for z in range(D - 5, D):                                 # tail tapering away
        g.set(c, y0 + 1, z, "minecraft:bone_block[axis=z]")
        if z % 2 == 0: g.set(c, y0 + 2, z, "minecraft:bone_block[axis=y]")
    g.chest(c - 2, y0 + 1, 20, "mythlings:chests/wyrm", "east"); g.chest(c + 2, y0 + 1, 28, "mythlings:chests/wyrm", "west")
    g.scatter((0, y0, 0, W - 1, y0 + 3, D - 1), [("minecraft:tuff", 2), ("minecraft:blackstone", 2), ("minecraft:cobbled_deepslate", 1)], 0.12)
    g.erode((0, y0 + 4, 0, W - 1, H - 1, D - 1), 0.08)
    return g

# ---------------------------------------------------------------- extra (non-legendary) structures: reuse the existing biome tags + loot tables
def wishing_well():
    g = Grid(11, 12, 11, 31); c = 5; y0 = FOUND
    base(g, "minecraft:stone_bricks", 5)
    g.disc(c, c, 5, y0, "minecraft:mossy_cobblestone"); g.disc(c, c, 4, y0, "minecraft:grass_block")
    g.disc(c, c, 2, y0, "minecraft:stone_bricks")                                   # the well rim
    g.disc(c, c, 1, y0, "minecraft:water"); g.set(c, y0 - 1, c, "minecraft:water")
    g.ring(c, c, 2, y0 + 1, "minecraft:stone_brick_wall", 0.9)
    for dx, dz in ((-2, -2), (2, -2), (-2, 2), (2, 2)): g.pillar(c + dx, c + dz, y0 + 1, y0 + 4, "minecraft:oak_log")
    g.fill(c - 3, y0 + 5, c - 3, c + 3, y0 + 5, c + 3, "minecraft:spruce_planks")  # little roof
    g.fill(c - 2, y0 + 6, c - 2, c + 2, y0 + 6, c + 2, "minecraft:spruce_planks"); g.fill(c - 1, y0 + 7, c - 1, c + 1, y0 + 7, c + 1, "minecraft:spruce_slab[type=bottom]")
    g.set(c, y0 + 4, c, "minecraft:lantern[hanging=true]")
    for x, z, b in ((1, 1, "minecraft:pink_tulip"), (9, 1, "minecraft:azure_bluet"), (1, 9, "minecraft:oxeye_daisy"), (9, 9, "minecraft:cornflower"), (5, 9, "minecraft:allium")):
        g.set(x, y0 + 1, z, b)
    g.chest(c + 3, y0 + 1, c, "mythlings:chests/sanctuary", "west")
    return g

def trainer_camp():
    g = Grid(17, 9, 17, 32); c = 8; y0 = FOUND
    base(g, "minecraft:coarse_dirt", 8)
    g.disc(c, c, 8, y0, "minecraft:coarse_dirt"); g.scatter((0, y0, 0, 16, y0, 16), [("minecraft:grass_block", 3), ("minecraft:podzol", 2), ("minecraft:dirt_path", 2)], 0.6)
    for cx, cz, wool in ((4, 4, "minecraft:red_wool"), (12, 5, "minecraft:blue_wool")):          # two A-frame tents
        for h in range(3): g.fill(cx - 2 + h, y0 + 1 + h, cz - 2, cx + 2 - h, y0 + 1 + h, cz + 2, wool)
        g.fill(cx - 1, y0 + 1, cz - 2, cx + 1, y0 + 1, cz + 2, None); g.fill(cx, y0 + 2, cz - 2, cx, y0 + 2, cz + 2, None)
        g.fill(cx - 1, y0 + 1, cz + 1, cx + 1, y0 + 1, cz + 1, "minecraft:hay_block"); g.set(cx, y0 + 1, cz, "minecraft:white_carpet")
        g.set(cx, y0 + 2, cz - 2, "minecraft:lantern[hanging=true]")
    g.set(c, y0 + 1, 11, "minecraft:campfire[lit=true]")                                          # fire ring with log seats
    for dx, dz in ((-2, 0), (2, 0), (0, 2), (0, -2)): g.set(c + dx, y0 + 1, 11 + dz, "minecraft:spruce_stairs[facing=%s]" % ("east" if dx < 0 else "west" if dx > 0 else "north" if dz > 0 else "south"))
    for x in (2, 14): g.pillar(x, 14, y0 + 1, y0 + 3, "minecraft:oak_fence")
    g.fill(2, y0 + 3, 14, 14, y0 + 3, 14, "minecraft:oak_fence")                                  # orb-practice rail with targets
    for x in (4, 8, 12): g.set(x, y0 + 2, 14, "minecraft:target")
    g.set(8, y0 + 1, 7, "minecraft:barrel[facing=up]"); g.chest(c + 3, y0 + 1, 8, "mythlings:chests/ruins", "west")
    return g

def lookout_tower():
    g = Grid(9, 28, 9, 33); c = 4; y0 = FOUND
    base(g, "minecraft:stone_bricks", 4)
    g.disc(c, c, 4, y0, "minecraft:mossy_stone_bricks"); H = 17
    g.shell(1, y0 + 1, 1, 7, y0 + H, 7, "minecraft:stone_bricks"); g.fill(2, y0 + 1, 2, 6, y0 + H, 6, None)
    g.scatter((1, y0 + 1, 1, 7, y0 + H, 7), [("minecraft:mossy_stone_bricks", 4), ("minecraft:cracked_stone_bricks", 3)], 0.35)
    g.fill(4, y0 + 1, 1, 4, y0 + 2, 1, None)                                                      # doorway (south wall at z=1 side is the entrance)
    for y in range(y0 + 1, y0 + H + 1): g.set(4, y, 2, "minecraft:ladder[facing=south]")           # ladder up the inside of the north wall
    g.fill(2, y0 + H, 2, 6, y0 + H, 6, "minecraft:spruce_planks"); g.set(4, y0 + H, 2, None)       # top floor with a ladder hole
    g.shell(0, y0 + H + 1, 0, 8, y0 + H + 1, 8, "minecraft:stone_brick_slab[type=bottom]")
    for x, z in ((0, 0), (8, 0), (0, 8), (8, 8)): g.pillar(x, z, y0 + H, y0 + H + 3, "minecraft:stone_brick_wall")
    for x, z in ((4, 0), (4, 8), (0, 4), (8, 4)): g.set(x, y0 + H + 2, z, "minecraft:lantern[hanging=false]")
    g.chest(6, y0 + H + 1, 6, "mythlings:chests/ruins", "north")
    return g

def crystal_grotto():
    g = Grid(17, 11, 17, 34); c = 8; y0 = FOUND; R = 7.5
    base(g, "minecraft:calcite", 8)
    g.disc(c, c, 8, y0, "minecraft:smooth_basalt")
    for x in range(17):
        for z in range(17):
            for y in range(1, 9):
                d = math.sqrt((x - c) ** 2 + (z - c) ** 2 + (y * 1.0) ** 2)
                if R - 1.4 <= d <= R: g.set(x, y0 + y, z, "minecraft:calcite" if (x + y + z) % 3 else "minecraft:smooth_basalt")
    g.fill(7, y0 + 1, 12, 9, y0 + 3, 16, None)                                                    # south entrance
    for k in range(8):                                                                           # amethyst veins in the walls and floor
        a = k * math.pi / 4 + 0.3; x = c + round(5 * math.cos(a)); z = c + round(5 * math.sin(a))
        g.set(x, y0 + 1, z, "minecraft:amethyst_block"); g.set(x, y0 + 2, z, "minecraft:amethyst_cluster[facing=up]")
    g.set(c, y0, c, "minecraft:budding_amethyst"); g.set(c, y0 + 1, c, "minecraft:amethyst_cluster[facing=up]")
    for dx, dz in ((1, 0), (-1, 0), (0, 1), (0, -1)): g.set(c + dx, y0, c + dz, "minecraft:amethyst_block")
    g.set(c, y0 + 7, c, "minecraft:sea_lantern")
    g.chest(c, y0 + 1, c - 3, "mythlings:chests/temple", "south")
    return g

def scrap_workshop():
    g = Grid(15, 11, 13, 35); y0 = FOUND
    base(g, "minecraft:cut_copper")
    g.fill(0, y0, 0, 14, y0, 12, "minecraft:cut_copper"); g.scatter((0, y0, 0, 14, y0, 12), [("minecraft:exposed_cut_copper", 3), ("minecraft:weathered_cut_copper", 2), ("minecraft:iron_block", 1)], 0.5)
    g.shell(1, y0 + 1, 1, 13, y0 + 5, 11, "minecraft:iron_block"); g.fill(2, y0 + 1, 2, 12, y0 + 5, 10, None)
    g.fill(6, y0 + 1, 1, 8, y0 + 3, 1, None)                                                      # wide door
    g.scatter((1, y0 + 1, 1, 13, y0 + 5, 11), [("minecraft:exposed_copper", 4), ("minecraft:weathered_copper", 3), ("minecraft:copper_block", 2)], 0.45)
    g.fill(1, y0 + 6, 1, 13, y0 + 6, 11, "minecraft:cut_copper_slab[type=bottom]")
    for x in (3, 7, 11): g.set(x, y0 + 7, 6, "minecraft:lightning_rod[facing=up]")
    for x in (2, 12): g.fill(x, y0 + 2, 5, x, y0 + 3, 7, "minecraft:iron_bars")                  # side windows
    g.set(4, y0 + 1, 9, "minecraft:anvil[facing=east]"); g.set(6, y0 + 1, 9, "minecraft:grindstone[face=floor,facing=north]")
    g.set(8, y0 + 1, 9, "minecraft:blast_furnace[facing=south]"); g.set(10, y0 + 1, 9, "minecraft:smithing_table")
    g.set(3, y0 + 1, 3, "minecraft:cauldron"); g.set(11, y0 + 1, 3, "minecraft:cauldron")
    g.set(7, y0 + 4, 6, "minecraft:chain[axis=y]"); g.set(7, y0 + 3, 6, "minecraft:lantern[hanging=true]")
    g.chest(12, y0 + 1, 6, "mythlings:chests/lab", "west")
    return g

def _with_vault(sid, build):
    def f():
        g = build(); c = g.w // 2
        g.chest(c, 1, c, "mythlings:chests/vault_" + VAULTS[sid]); return g
    return f

BUILDERS = {  # id -> builder
    "shrine_dawnspire": dawnspire, "shrine_moonless": moonless, "shrine_cairn": cairn, "shrine_choir": choir,
    "shrine_spiral": spiral, "shrine_henge": henge, "shrine_forge": forge,
    "shrine_greenheart": greenheart, "shrine_clockwork": clockwork, "shrine_stinger": stinger,
    "mossbell_ruins": mossbell_ruins, "tinker_lab": tinker_lab, "lullabloom_sanctuary": lullabloom_sanctuary,
    "hushwood_temple": hushwood_temple, "monolith": monolith, "wyrm_ribcage": wyrm_ribcage,
    "wishing_well": wishing_well, "trainer_camp": trainer_camp, "lookout_tower": lookout_tower, "crystal_grotto": crystal_grotto, "scrap_workshop": scrap_workshop,
}

for _sid in list(VAULTS): BUILDERS[_sid] = _with_vault(_sid, BUILDERS[_sid])

# ======================================================================================================================
# THE TOWN: heal center, lorekeeper's hall, quest hall, market, cottages. Villager NPCs carry mod tags (core: world/TownNpcs.java).
# ======================================================================================================================
def _stairs(m, facing, half="bottom"): return f"minecraft:{m}_stairs[facing={facing},half={half}]"
def _door(g, x, y, z, facing, mat="oak"):
    g.set(x, y, z, f"minecraft:{mat}_door[facing={facing},half=lower,hinge=left,open=false,powered=false]")
    g.set(x, y + 1, z, f"minecraft:{mat}_door[facing={facing},half=upper,hinge=left,open=false,powered=false]")
def _gable(g, x0, z0, w, d, yb, roof, plank):
    """Gable roof along x: stairs on both slopes, planks in the gable ends, ridge slab."""
    k = 0
    while True:
        zn, zs, y = z0 - 1 + k, z0 + d - k, yb + k
        if zn > zs: break
        if zn == zs:
            g.fill(x0 - 1, y, zn, x0 + w, y, zn, f"minecraft:{roof}_slab[type=bottom]"); break
        for x in range(x0 - 1, x0 + w + 1):
            g.set(x, y, zn, _stairs(roof, "north")); g.set(x, y, zs, _stairs(roof, "south"))
        if zs - zn > 1:
            for x in (x0, x0 + w - 1): g.fill(x, y, zn + 1, x, y, zs - 1, f"minecraft:{plank}_planks")
        k += 1
def _building(g, x0, z0, w, d, y0, wall, floor, roof, plank, door_side, glass="minecraft:glass_pane", height=4, post="minecraft:stripped_oak_log"):
    g.fill(x0, y0, z0, x0 + w - 1, y0, z0 + d - 1, floor)
    g.shell(x0, y0 + 1, z0, x0 + w - 1, y0 + height, z0 + d - 1, wall)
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
    if door_side == "south": g.fill(mx, y0 + 1, z0 + d - 1, mx, y0 + 2, z0 + d - 1, None); _door(g, mx, y0 + 1, z0 + d - 1, "south"); return mx, z0 + d - 2
    if door_side == "north": g.fill(mx, y0 + 1, z0, mx, y0 + 2, z0, None); _door(g, mx, y0 + 1, z0, "north"); return mx, z0 + 1
    if door_side == "west": g.fill(x0, y0 + 1, mz, x0, y0 + 2, mz, None); _door(g, x0, y0 + 1, mz, "west"); return x0 + 1, mz
    g.fill(x0 + w - 1, y0 + 1, mz, x0 + w - 1, y0 + 2, mz, None); _door(g, x0 + w - 1, y0 + 1, mz, "east"); return x0 + w - 2, mz
def _lamp(g, x, z, y0):
    g.pillar(x, z, y0 + 1, y0 + 3, "minecraft:oak_fence"); g.set(x, y0 + 4, z, "minecraft:lantern[hanging=false]")
def _bed(g, foot_x, z, y, facing, colour="red"):
    dx = {"west": -1, "east": 1}.get(facing, 0); dz = {"north": -1, "south": 1}.get(facing, 0)
    g.set(foot_x, y, z, f"minecraft:{colour}_bed[facing={facing},occupied=false,part=foot]"); g.set(foot_x + dx, y, z + dz, f"minecraft:{colour}_bed[facing={facing},occupied=false,part=head]")
def _cottage(g, x0, z0, y0, wall, roof, plank, door_side="north", folk=None):
    ix, iz = _building(g, x0, z0, 7, 7, y0, wall, "minecraft:spruce_planks", roof, plank, door_side)
    g.set(x0 + 1, y0 + 1, z0 + 5, "minecraft:crafting_table"); g.set(x0 + 5, y0 + 1, z0 + 5, "minecraft:furnace[facing=north,lit=false]")
    _bed(g, x0 + 1, z0 + 1, y0 + 1, "east", "blue" if wall.endswith("white_terracotta") else "red")
    g.set(x0 + 3, y0 + 4, z0 + 3, "minecraft:lantern[hanging=true]"); g.set(x0 + 5, y0 + 1, z0 + 1, "minecraft:barrel[facing=up,open=false]")
    g.set(x0 + 3, y0 + 1, z0 + 1, "minecraft:white_carpet")
    if folk: g.npc(x0 + 3, y0 + 1, z0 + 4, "mythlings_townsfolk", folk, "minecraft:none", 0.0 if door_side == "north" else 180.0)

def town():
    g = Grid(45, 20, 45, 41); c = 22; y0 = FOUND
    base(g, "minecraft:dirt")
    g.fill(0, y0, 0, 44, y0, 44, "minecraft:grass_block")
    g.scatter((0, y0, 0, 44, y0, 44), [("minecraft:grass_block", 8), ("minecraft:coarse_dirt", 1), ("minecraft:podzol", 1)], 0.25)
    def path(x1, z1, x2, z2, b="minecraft:dirt_path"):
        for x in range(min(x1, x2), max(x1, x2) + 1):
            for z in range(min(z1, z2), max(z1, z2) + 1):
                if g.get(x, y0, z): g.set(x, y0, z, b)
    path(c - 1, 0, c + 1, 44); path(0, c - 1, 44, c + 1)                                 # crossroads
    path(c - 1, 12, c + 1, 15, "minecraft:stone_bricks")
    g.disc(c, c, 7, y0, "minecraft:stone_bricks"); g.disc(c, c, 6, y0, "minecraft:polished_andesite"); g.ring(c, c, 5, y0, "minecraft:stone_bricks", 1.0)
    g.scatter((c - 7, y0, c - 7, c + 7, y0, c + 7), [("minecraft:cracked_stone_bricks", 1), ("minecraft:mossy_stone_bricks", 1), ("minecraft:polished_andesite", 5)], 0.3)
    # ---- fountain
    g.disc(c, c, 3, y0, "minecraft:stone_bricks"); g.disc(c, c, 2, y0, "minecraft:water"); g.set(c, y0, c, "minecraft:water")
    g.ring(c, c, 3, y0 + 1, "minecraft:stone_brick_slab[type=bottom]", 1.0)
    g.pillar(c, c, y0 + 1, y0 + 3, "minecraft:quartz_pillar"); g.set(c, y0 + 4, c, "minecraft:sea_lantern")
    for dx, dz in ((1, 0), (-1, 0), (0, 1), (0, -1)): g.set(c + dx, y0 + 3, c + dz, "minecraft:quartz_slab[type=bottom]")
    for k in range(8):
        a = k * math.pi / 4; _lamp(g, c + round(7.5 * math.cos(a)), c + round(7.5 * math.sin(a)), y0)
    g.npc(c + 5, y0 + 1, c + 4, "mythlings_townsfolk", "Townsperson", "minecraft:none", 90.0)

    # ---- HEAL CENTER (north): white walls, red roof, a red cross over the door
    hx0, hz0, hw, hd = 14, 2, 17, 11
    _building(g, hx0, hz0, hw, hd, y0, "minecraft:quartz_block", "minecraft:smooth_quartz", "brick", "stone_brick", "south", glass="minecraft:pink_stained_glass_pane", height=5, post="minecraft:quartz_pillar")
    # door is wide: a double-width entrance
    g.fill(c - 1, y0 + 1, hz0 + hd - 1, c + 1, y0 + 3, hz0 + hd - 1, None); _door(g, c - 1, y0 + 1, hz0 + hd - 1, "south"); _door(g, c + 1, y0 + 1, hz0 + hd - 1, "south"); g.set(c, y0 + 1, hz0 + hd - 1, "minecraft:glass"); g.set(c, y0 + 2, hz0 + hd - 1, "minecraft:glass")
    cz = hz0 + hd - 1                                                                    # red cross on the front wall
    for dx, dy in ((0, 0), (-1, 0), (1, 0), (0, 1), (0, -1)): g.set(c + dx, y0 + 5 + dy - 0, cz, "minecraft:red_concrete")
    g.set(c, y0 + 5, cz, "minecraft:white_concrete")
    for x in (c - 4, c + 4): g.set(x, y0 + 3, cz, "minecraft:pink_stained_glass")
    # interior
    g.fill(hx0 + 1, y0 + 1, hz0 + 1, hx0 + hw - 2, y0 + 1, hz0 + hd - 2, None)
    g.fill(hx0 + 1, y0, hz0 + 1, hx0 + hw - 2, y0, hz0 + hd - 2, "minecraft:smooth_quartz")
    g.fill(c - 3, y0, hz0 + 3, c + 3, y0, hz0 + 7, "minecraft:pink_carpet") if False else None
    for x in range(c - 4, c + 5): g.set(x, y0 + 1, hz0 + 5, "minecraft:quartz_slab[type=bottom]"); g.set(x, y0 + 2, hz0 + 5, None)   # reception counter
    g.fill(hx0 + 1, y0 + 1, hz0 + 1, hx0 + hw - 2, y0 + 3, hz0 + 1, None)
    for i, x in enumerate(range(c - 5, c + 6, 2)):                                       # the healing machine: six glowing cradles on the back wall
        g.set(x, y0 + 1, hz0 + 1, "minecraft:white_concrete"); g.set(x, y0 + 2, hz0 + 1, "minecraft:sea_lantern"); g.set(x, y0 + 3, hz0 + 1, "minecraft:pink_stained_glass")
        g.set(x, y0 + 1, hz0 + 2, "minecraft:quartz_stairs[facing=south,half=bottom]")
    for x in (hx0 + 2, hx0 + hw - 3): g.set(x, y0 + 4, hz0 + 4, "minecraft:lantern[hanging=true]"); g.set(x, y0 + 4, hz0 + 8, "minecraft:lantern[hanging=true]")
    g.set(c, y0 + 5, hz0 + 5, "minecraft:lantern[hanging=true]")
    for z in (hz0 + 7, hz0 + 9):                                                          # recovery beds on both sides
        _bed(g, hx0 + 3, z, y0 + 1, "west", "pink"); _bed(g, hx0 + hw - 3, z, y0 + 1, "east", "pink")
    g.set(hx0 + 1, y0 + 1, hz0 + 3, "minecraft:flower_pot"); g.chest(hx0 + hw - 2, y0 + 1, hz0 + 2, "mythlings:chests/sanctuary", "west")
    for x, z, b in ((hx0 + 2, hz0 + 2, "minecraft:pink_tulip"), ):
        pass
    g.npc(c, y0 + 1, hz0 + 4, "mythlings_healer", "Mythling Nurse", "minecraft:cleric", 0.0)   # behind the counter, facing the door

    # ---- LOREKEEPER'S HALL (east): dark library with a reading lectern
    lx0, lz0, lw, ld = 31, 15, 11, 13
    _building(g, lx0, lz0, lw, ld, y0, "minecraft:dark_oak_planks", "minecraft:spruce_planks", "dark_oak", "dark_oak", "west", glass="minecraft:glass_pane", height=5, post="minecraft:stripped_dark_oak_log")
    g.fill(lx0 + 1, y0 + 1, lz0 + 1, lx0 + lw - 2, y0 + 5, lz0 + ld - 2, None)
    for z in range(lz0 + 1, lz0 + ld - 1):
        if z != lz0 + ld // 2:
            for y in (y0 + 1, y0 + 2, y0 + 3): g.set(lx0 + lw - 2, y, z, "minecraft:bookshelf")
    for x in range(lx0 + 2, lx0 + lw - 2, 2):
        for z in (lz0 + 1, lz0 + ld - 2):
            for y in (y0 + 1, y0 + 2): g.set(x, y, z, "minecraft:bookshelf")
    mx, mz = lx0 + lw // 2 + 1, lz0 + ld // 2
    g.fill(mx - 2, y0, mz - 2, mx + 2, y0, mz + 2, "minecraft:red_carpet"); g.fill(mx - 1, y0, mz - 1, mx + 1, y0, mz + 1, "minecraft:red_wool")
    g.set(mx, y0 + 1, mz + 1, "minecraft:lectern[facing=west,has_book=false,powered=false]"); g.set(mx + 1, y0 + 1, mz - 1, "minecraft:enchanting_table")
    g.set(lx0 + 2, y0 + 1, lz0 + 2, "minecraft:cartography_table"); g.set(lx0 + 2, y0 + 1, lz0 + ld - 3, "minecraft:lectern[facing=east,has_book=false,powered=false]")
    for z in (lz0 + 3, lz0 + ld - 4): g.set(lx0 + 4, y0 + 5, z, "minecraft:lantern[hanging=true]")
    g.set(mx, y0 + 5, mz, "minecraft:lantern[hanging=true]")
    g.chest(lx0 + 1, y0 + 1, lz0 + ld - 2, "mythlings:chests/ruins", "east")
    g.npc(mx - 1, y0 + 1, mz, "mythlings_lorekeeper", "Lorekeeper", "minecraft:librarian", 90.0)

    # ---- QUEST HALL (west): stone hall, a long notice board and a banner-red carpet
    qx0, qz0, qw, qd = 3, 15, 11, 13
    _building(g, qx0, qz0, qw, qd, y0, "minecraft:stone_bricks", "minecraft:polished_andesite", "stone_brick", "spruce", "east", glass="minecraft:glass_pane", height=5, post="minecraft:stripped_spruce_log")
    g.fill(qx0 + 1, y0 + 1, qz0 + 1, qx0 + qw - 2, y0 + 5, qz0 + qd - 2, None)
    for z in range(qz0 + 2, qz0 + qd - 2):                                               # notice board along the back wall: bookshelf-free, spruce and cartography
        g.set(qx0 + 1, y0 + 2, z, "minecraft:spruce_planks"); g.set(qx0 + 1, y0 + 3, z, "minecraft:birch_planks")
    for z in range(qz0 + 3, qz0 + qd - 3, 2): g.set(qx0 + 2, y0 + 3, z, "minecraft:lantern[hanging=false]") if False else g.set(qx0 + 2, y0 + 4, z, "minecraft:lantern[hanging=true]")
    g.fill(qx0 + 3, y0, qz0 + 3, qx0 + qw - 3, y0, qz0 + qd - 4, "minecraft:red_carpet")
    for z in (qz0 + 2, qz0 + qd - 3): g.set(qx0 + 3, y0 + 1, z, "minecraft:barrel[facing=up,open=false]")
    g.set(qx0 + 3, y0 + 1, qz0 + qd // 2 - 2, "minecraft:lectern[facing=east,has_book=false,powered=false]"); g.set(qx0 + 3, y0 + 1, qz0 + qd // 2 + 2, "minecraft:smithing_table")
    g.chest(qx0 + 1, y0 + 1, qz0 + 1, "mythlings:chests/ruins", "south")
    g.npc(qx0 + 4, y0 + 1, qz0 + qd // 2, "mythlings_questmaster", "Quest Master", "minecraft:cartographer", 270.0)
    for z in (qz0 + 4, qz0 + qd - 5): g.set(qx0 - 1, y0 + 1, z, "minecraft:oak_fence")

    # ---- cottages (N corners and S corners)
    _cottage(g, 4, 3, y0, "minecraft:white_terracotta", "spruce", "spruce", "south", "Villager")
    _cottage(g, 34, 3, y0, "minecraft:stripped_birch_log", "dark_oak", "birch", "south")
    _cottage(g, 4, 34, y0, "minecraft:light_gray_terracotta", "stone_brick", "oak", "north")
    _cottage(g, 34, 34, y0, "minecraft:stripped_cherry_log", "mangrove", "cherry", "north", "Baker")
    # ---- market stalls (south of the plaza)
    for sx, wool, folk in ((12, "minecraft:red_wool", "Merchant"), (27, "minecraft:blue_wool", "Berry Seller")):
        for dx, dz in ((0, 0), (4, 0), (0, 3), (4, 3)): g.pillar(sx + dx, 31 + dz, y0 + 1, y0 + 3, "minecraft:oak_fence")
        g.fill(sx - 1, y0 + 4, 30, sx + 5, y0 + 4, 35, wool)
        for dx in range(5): g.set(sx + dx, y0 + 1, 31, "minecraft:barrel[facing=up,open=false]" if dx % 2 == 0 else "minecraft:hay_block")
        g.set(sx + 2, y0 + 3, 31, "minecraft:lantern[hanging=true]"); g.npc(sx + 2, y0 + 1, 33, "mythlings_townsfolk", folk, "minecraft:none", 0.0)
    # ---- trainer yard: orb-practice rail with targets at the southern gate
    for x in (18, 26): g.pillar(x, 41, y0 + 1, y0 + 3, "minecraft:oak_fence")
    g.fill(18, y0 + 3, 41, 26, y0 + 3, 41, "minecraft:oak_fence")
    for x in (20, 22, 24): g.set(x, y0 + 2, 41, "minecraft:target")
    # ---- gardens: flowers and bushes along the roads
    for x, z, b in ((17, 24, "minecraft:azure_bluet"), (27, 20, "minecraft:cornflower"), (16, 19, "minecraft:allium"), (28, 26, "minecraft:pink_tulip"), (24, 28, "minecraft:oxeye_daisy"),
                    (19, 29, "minecraft:poppy"), (14, 29, "minecraft:dandelion"), (30, 30, "minecraft:lily_of_the_valley"), (16, 14, "minecraft:rose_bush[half=lower]")):
        if g.get(x, y0, z) == "minecraft:grass_block": g.set(x, y0 + 1, z, b)
    for x, z in ((2, 12), (42, 12), (2, 30), (42, 30)):                                   # four small trees at the corners
        g.pillar(x, z, y0 + 1, y0 + 4, "minecraft:oak_log"); g.fill(x - 2, y0 + 4, z - 2, x + 2, y0 + 5, z + 2, "minecraft:oak_leaves[persistent=true]"); g.fill(x - 1, y0 + 6, z - 1, x + 1, y0 + 6, z + 1, "minecraft:oak_leaves[persistent=true]")
    return g

BUILDERS["mythling_town"] = town
