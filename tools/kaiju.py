"""Three original colossal Mythlings (EPIC, Titan-scale), each a different kind of dread. Same DSL as dragons2.py. Authoring px: x sideways, y UP, z FORWARD.
  RUINMAW    (FLAME)  a gaunt, hunched, seam-cracked horror with a hinged triple jaw and a long ember-bulb tail; arms too long, eyes too small.
  CRAGTYRANT (STONE)  a rock-shingled tyrant: layered slab armour, a three-horned snout, tiny huge-clawed forearms, amber cracks in the hide.
  HOLLOWSTAR (SHADE)  a skeletal sky-wyrm with a star lit in its hollow chest, four tattered bone wings, a halo of shattered stars and a comet tail."""
import math


def ruinmaw(P, L, species):
    D = []; d = D.append
    for s, n, role in ((-1, "L", "legA"), (1, "R", "legB")):                  # long digitigrade legs
        d(L(f"thigh{n}", s * 11, 40, -4, 11, 18, 13, "skin", role=role, feat=("veins",)))
        d(L(f"shin{n}", s * 11, 23, 2, 8, 17, 8, "skin2", parent=f"thigh{n}", feat=("veins",)))
        d(P(f"foot{n}", s * 11, 0, 8, 11, 5, 18, "skin", parent=f"shin{n}", off=(-5.5, 0, -12)))
        for k in (-3.5, 0, 3.5): d(P(f"claw{n}{int(k * 2)}", s * 11 + k, 0, 15, 2, 3, 6, "bone", parent=f"foot{n}", off=(-1, 0, 0)))
    d(P("pelvis", 0, 38, -4, 22, 12, 22, "skin"))
    d(P("torso", 0, 46, 2, 24, 30, 22, "skin2", feat=("veins", "stripes"), rot=(14, 0, 0)))          # hunched forward
    for i in range(6):                                                                                # glowing red seams across the chest and flanks
        d(P(f"seam{i}", (i - 2.5) * 3.8, 50 + (i % 2) * 5, 14.2, 1.6, 14 - (i % 2) * 3, 1, "glow", parent="torso", feat=("glowface",)))
    for s, n in ((-1, "L"), (1, "R")):
        for i in range(3): d(P(f"gill{n}{i}", s * 12.3, 52 + i * 5, 3 - i * 2, 1, 4, 7, "glow", parent="torso", feat=("glow",)))
    # long dangling arms
    for s, n, role in ((-1, "L", "legB"), (1, "R", "legA")):
        d(P(f"shoulder{n}", s * 15, 70, 3, 9, 9, 9, "skin", parent="torso"))
        d(L(f"uarm{n}", s * 16, 70, 5, 6, 20, 6, "skin2", role=role, feat=("veins",)))
        d(L(f"farm{n}", s * 16, 50, 7, 5, 22, 5, "skin", parent=f"uarm{n}"))
        d(P(f"hand{n}", s * 16, 26, 7, 6, 5, 5, "skin2", parent=f"farm{n}", off=(-3, 0, -2.5)))
        for k in (-2, 0, 2): d(P(f"finger{n}{k}", s * 16 + k, 20, 7, 1, 7, 1, "bone", parent=f"farm{n}", off=(-.5, 0, -.5)))
    # neck and head: three segments, then a hinged triple jaw
    prev = "torso"
    for i, (y, z, w) in enumerate(((74, 10, 13), (79, 16, 11), (82, 22, 10))):
        d(P(f"neck{i}", 0, y, z, w, 9, 11, "skin" if i % 2 == 0 else "skin2", parent=prev, role="wave", phase=i * .5, off=(-w / 2, 0, -5), feat=("veins",)))
        prev = f"neck{i}"
    d(P("skull", 0, 82, 30, 14, 9, 22, "skin", parent=prev, role="head", off=(-7, 0, -4), feat=("veins",)))
    for s, n in ((-1, "L"), (1, "R")):
        d(P(f"eye{n}", s * 5.5, 87, 41, 2, 2, 1, "eye", parent="skull", feat=("glowface",)))
        d(P(f"brow{n}", s * 5, 89, 36, 4, 2, 8, "skin2", parent="skull", off=(-2, 0, -4)))
    d(P("jawA", 0, 74, 33, 12, 5, 20, "skin2", parent="skull", off=(-6, 0, -4), rot=(-18, 0, 0)))
    d(P("jawB", 0, 70, 31, 15, 3, 16, "skin", parent="skull", off=(-7.5, 0, -4), rot=(-30, 0, 0)))
    d(P("throat", 0, 73, 33, 10, 2, 12, "glow", parent="skull", off=(-5, 0, -3), feat=("glow",)))
    for i in range(7):
        for s, n in ((-1, "L"), (1, "R")):
            d(P(f"tooth{n}{i}", s * 6, 81, 25 + i * 3, 1, 4, 1, "bone", parent="skull", off=(-.5, -4, -.5)))
            d(P(f"lower{n}{i}", s * 5.5, 75, 27 + i * 3, 1, 4, 1, "bone", parent="jawA", off=(-.5, 0, -.5)))
    for i in range(6):                                                                                # tendril crown streaming back from the skull
        d(P(f"ten{i}", (i - 2.5) * 2.5, 91, 26, 1, 12, 1, "glow", parent="skull", role="sway", phase=i * .6, off=(-.5, 0, -.5), rot=(-35, 0, 0), feat=("glow",)))
    for i in range(9):                                                                                # ember spines down the back
        d(P(f"spine{i}", 0, 76 - i * 3.2, -4 - i * 2.6, 3, 5 + (i % 3) * 2, 3, "glow" if i % 2 else "skin", parent="torso", role="sway", phase=i * .3, off=(-1.5, 0, -1.5), feat=("glow",) if i % 2 else ()))
    # tail: eight tapering segments ending in an ember bulb
    prev = "pelvis"; z = -16
    for i in range(8):
        w = 14 - i * 1.4; h = 11 - i * 1.0
        d(P(f"tail{i}", 0, 36 - i * .8, z, w, h, 12, "skin" if i % 2 == 0 else "skin2", parent=prev, role="wave", phase=i * .55, off=(-w / 2, 0, -12), feat=("veins",) if i < 4 else ()))
        prev = f"tail{i}"; z -= 12
    d(P("bulb", 0, 31, z + 2, 9, 9, 9, "glow", parent=prev, role="wave", phase=4.6, off=(-4.5, 0, -9), feat=("glow",)))
    for k, (dx, dy) in enumerate(((5, 0), (-5, 0), (0, 5), (0, -5))):
        d(P(f"bulbSpike{k}", dx, 35 + dy, z - 7, 2, 2, 5, "ember", parent="bulb", role="sway", phase=k, off=(-1, -1, -2), feat=("glow",)))
    for s, n in ((-1, "L"), (1, "R")):                                                                # v2: bone pauldron spikes, knee spurs, exposed rib-cage glow
        for i in range(3): d(P(f"pauld{n}{i}", s * (17 + i * 1.5), 74 - i * 1.5, 3, 2, 9 - i * 2, 2, "bone", parent=f"shoulder{n}", off=(-1, 0, -1), rot=(0, 0, s * (20 + i * 12))))
        d(P(f"knee{n}", s * 14, 36, 8, 3, 8, 3, "bone", parent=f"thigh{n}", off=(-1.5, 0, -1.5), rot=(-50, 0, 0)))
        for i in range(4): d(P(f"rib{n}{i}", s * 11.5, 49 + i * 5, 12, 2, 3, 9, "bone", parent="torso", off=(-1, 0, -1), rot=(0, s * 10, 0)))
    for i in range(4): d(P(f"vent{i}", (i - 1.5) * 5, 77, -3, 3, 7, 3, "ember", parent="torso", role="sway", phase=i * .9, off=(-1.5, 0, -1.5), feat=("glow",)))   # heat vents
    d(P("furnace", 0, 56, 13.5, 8, 10, 2, "ember", parent="torso", feat=("glowface",)))                # the furnace in its chest
    for i in range(5): d(P(f"tailSpike{i}", 0, 42 - i * .8, -20 - i * 12, 2, 8 - i, 2, "bone", parent=f"tail{i}", off=(-1, 0, -1)))
    species("ruinmaw", 512, 12, dict(skin="#2a1c1c", skin2="#47282a", glow="#ff4a1a", ember="#ffb347", bone="#d8c8b0", eye="#fff2d0", accent="#ff4a1a", spot="#ff7a2a", belly="#47282a"), D,
            shiny_override=dict(glow="#3ad8ff", ember="#9ff4ff", accent="#3ad8ff", spot="#6ae8ff", skin="#1c2530", skin2="#2a3d4a", eye="#e8ffff"))


def cragtyrant(P, L, species):
    D = []; d = D.append
    for s, n, role in ((-1, "L", "legA"), (1, "R", "legB")):
        d(L(f"thigh{n}", s * 14, 38, 0, 16, 20, 18, "rock", role=role, feat=("spots",)))
        d(L(f"shin{n}", s * 14, 20, 3, 11, 14, 11, "rock2", parent=f"thigh{n}", feat=("spots",)))
        d(P(f"foot{n}", s * 14, 0, 6, 15, 6, 20, "rock", parent=f"shin{n}", off=(-7.5, 0, -12)))
        for k in (-5, 0, 5): d(P(f"toe{n}{int(k)}", s * 14 + k, 0, 15, 4, 5, 6, "horn", parent=f"foot{n}", off=(-2, 0, 0)))
    d(P("belly", 0, 40, 2, 24, 22, 38, "hide", feat=("belly", "veins")))
    d(P("chest", 0, 56, 12, 26, 20, 26, "hide", parent="belly", feat=("veins",)))
    for i in range(8):                                                                                  # roof-tile slab armour down the back, overlapping
        z = 24 - i * 6.4; y = 70 - i * 1.2
        d(P(f"slab{i}", 0, y, z, 28 - (i % 2) * 4, 5, 9, "rock" if i % 2 else "rock2", parent="belly", off=(-14 + (i % 2) * 2, 0, -4.5), feat=("spots", "bands")))
        d(P(f"slabGlow{i}", 0, y - 1, z, 20, 1, 7, "amber", parent="belly", off=(-10, 0, -3.5), feat=("glow",)) if i % 3 == 0 else P(f"slabMoss{i}", 0, y + 5, z, 10, 1, 6, "moss", parent="belly", off=(-5, 0, -3), feat=("spots",)))
    for s, n in ((-1, "L"), (1, "R")):                                                                  # shoulder boulders and tiny, heavy forearms
        d(P(f"boulder{n}", s * 16, 66, 18, 12, 10, 12, "rock2", parent="chest", feat=("spots",)))
        d(L(f"arm{n}", s * 15, 62, 24, 6, 12, 6, "hide", role="legB" if n == "L" else "legA"))
        d(P(f"hand{n}", s * 15, 48, 27, 8, 5, 8, "hide", parent=f"arm{n}", off=(-4, 0, -4)))
        for k in (-2.5, 0, 2.5): d(P(f"talon{n}{int(k * 2)}", s * 15 + k, 47, 31, 2, 3, 8, "horn", parent=f"arm{n}", off=(-1, -3, 0), rot=(20, 0, 0)))
    prev = "chest"
    for i, (y, z) in enumerate(((70, 24), (72, 30))): d(P(f"neck{i}", 0, y, z, 16, 12, 12, "hide", parent=prev, role="wave", phase=i * .5, off=(-8, 0, -6))); prev = f"neck{i}"
    d(P("skull", 0, 70, 34, 18, 14, 22, "rock", parent=prev, role="head", off=(-9, 0, -4), feat=("spots",)))
    d(P("snout", 0, 68, 50, 12, 8, 12, "rock2", parent="skull", off=(-6, 0, -2)))
    d(P("jaw", 0, 62, 44, 14, 6, 18, "hide", parent="skull", off=(-7, 0, -4), rot=(-14, 0, 0)))
    for i, (x, h) in enumerate(((0, 11), (-5, 7), (5, 7))): d(P(f"horn{i}", x, 76, 52 - abs(x) * .6, 3, h, 3, "horn", parent="skull", off=(-1.5, 0, -1.5), rot=(-12, 0, 0)))
    for s, n in ((-1, "L"), (1, "R")):
        d(P(f"eye{n}", s * 8, 79, 47, 3, 3, 1, "eye", parent="skull", feat=("glowface",)))
        d(P(f"tusk{n}", s * 6, 66, 56, 2, 8, 2, "bone", parent="skull", off=(-1, -8, -1), rot=(-20, 0, 0)))
        for i in range(4): d(P(f"fang{n}{i}", s * 6.5, 66, 44 + i * 3, 1, 3, 1, "bone", parent="skull", off=(-.5, -3, -.5)))
    for i in range(3): d(P(f"cheek{i}", 0, 71 + i * 2, 34 + i * 4, 20 - i * 3, 2, 3, "amber", parent="skull", off=(-10 + i * 1.5, 0, -1.5), feat=("glow",)))
    prev = "belly"; z = -17
    for i in range(7):                                                                                  # heavy club tail
        w = 18 - i * 1.7; h = 16 - i * 1.5
        d(P(f"tail{i}", 0, 34 - i * 1.2, z, w, h, 12, "hide" if i % 2 == 0 else "rock2", parent=prev, role="wave", phase=i * .5, off=(-w / 2, 0, -12), feat=("spots",)))
        prev = f"tail{i}"; z -= 12
    d(P("club", 0, 30, z - 2, 14, 14, 14, "rock", parent=prev, role="wave", phase=3.5, off=(-7, 0, -7), feat=("spots",)))
    for k in range(5): d(P(f"clubSpike{k}", (k - 2) * 4, 36 + (k % 2) * 3, z - 2, 2, 6, 2, "horn", parent="club", off=(-1, 0, -1)))
    for s, n in ((-1, "L"), (1, "R")):                                                                # v2: crest ridges, armoured knees, lava cracks in the thighs
        for i in range(4): d(P(f"crest{n}{i}", s * (6 + i * 1.5), 80 - i * 1.2, 34 - i * 4, 2, 9 - i, 3, "horn", parent="skull", off=(-1, 0, -1.5), rot=(-25 + i * 6, 0, s * 12)))
        d(P(f"kneeplate{n}", s * 14, 40, 8, 13, 8, 8, "rock2", parent=f"thigh{n}", off=(-6.5, 0, 0), feat=("spots", "bands")))
        for i in range(3): d(P(f"lava{n}{i}", s * 14, 36 - i * 5, 9.2, 8 - i * 2, 1, 1, "amber", parent=f"thigh{n}", off=(-4, 0, 0), feat=("glow",)))
    for i in range(6): d(P(f"ridge{i}", 0, 82 - i * 1.4, 24 - i * 6, 3, 7 + (i % 2) * 3, 3, "horn", parent="belly", off=(-1.5, 0, -1.5)))   # a row of spikes over the slabs
    for i in range(5): d(P(f"heartglow{i}", (i - 2) * 4, 60, 25.4, 3, 8 - abs(i - 2) * 2, 1, "amber", parent="chest", off=(-1.5, 0, 0), feat=("glowface",)))
    species("cragtyrant", 512, 40, dict(rock="#6a6e74", rock2="#4c5056", hide="#5a4a3a", horn="#d8cfb4", bone="#e8e0c8", amber="#ffb23a", glow="#ffb23a", moss="#5f7a52", eye="#ffe8a0", accent="#ffb23a", spot="#8a8e94", belly="#5a4a3a", band="#34373c"), D,
            shiny_override=dict(glow="#6affd8", rock="#9a6ad8", rock2="#6a3fa8", hide="#3a2a5a", amber="#6affd8", horn="#f0e0ff", accent="#6affd8", moss="#3fa88a", spot="#c8a0ff", band="#2a1a44"))


def hollowstar(P, L, species):
    D = []; d = D.append
    cy = 58                                                                                              # it hovers high
    d(P("spine", 0, cy, 0, 8, 8, 40, "void", feat=("veins",)))
    for i, z in enumerate((16, 11, 6, 1, -4, -9, -14)):                                                  # ribcage cradling the star
        w = 24 - abs(i - 3) * 2.5
        d(P(f"rib{i}", 0, cy + 6, z, w, 3, 2, "bone" if i % 2 == 0 else "bone2", parent="spine", off=(-w / 2, -4, -1), feat=("veins",)))
        for s, n in ((-1, "L"), (1, "R")): d(P(f"ribArc{n}{i}", s * (w / 2 - 1), cy - 7, z, 2, 12, 2, "bone" if i % 2 == 0 else "bone2", parent="spine", off=(-1, 0, -1)))
    d(P("starCore", 0, cy - 2, 2, 9, 9, 9, "core", parent="spine", off=(-4.5, 0, -4.5), feat=("glow",)))
    d(P("starHalo", 0, cy - 5, 2, 15, 15, 1, "gold", parent="spine", off=(-7.5, 0, -.5), feat=("glowface",)))
    d(P("starHalo2", 0, cy - 5, 2, 1, 15, 15, "gold", parent="spine", off=(-.5, 0, -7.5), feat=("glow",)))
    prev = "spine"                                                                                        # S-curved neck, six segments
    for i, (y, z) in enumerate(((cy + 4, 20), (cy + 9, 24), (cy + 14, 27), (cy + 18, 29), (cy + 20, 32), (cy + 19, 36))):
        w = 7 - i * .4
        d(P(f"neck{i}", 0, y, z, w, 6, 5, "bone" if i % 2 == 0 else "bone2", parent=prev, role="wave", phase=i * .45, off=(-w / 2, 0, -2.5), feat=("veins",))); prev = f"neck{i}"
    d(P("skull", 0, cy + 17, 42, 9, 8, 14, "bone", parent=prev, role="head", off=(-4.5, 0, -3), feat=("veins",)))
    d(P("jaw", 0, cy + 14, 42, 7, 3, 11, "bone2", parent="skull", off=(-3.5, 0, -3), rot=(-12, 0, 0)))
    for s, n in ((-1, "L"), (1, "R")):
        d(P(f"eye{n}", s * 3.5, cy + 22, 51, 3, 1.5, 1, "core", parent="skull", feat=("glowface",)))
        d(P(f"hornU{n}", s * 4, cy + 25, 40, 2, 11, 2, "bone2", parent="skull", off=(-1, 0, -1), rot=(-35, 0, s * 10)))
    for i in range(5):                                                                                   # shattered-star halo behind the skull
        a = math.radians(i * 72 + 18)
        d(P(f"shard{i}", 6 * math.cos(a) * 1.7, cy + 22 + 7 * math.sin(a) * 1.7, 36, 3, 6, 2, "gold" if i % 2 else "core", parent="skull", role="sway", phase=i * .7, off=(-1.5, -3, -1), rot=(0, 0, math.degrees(a) - 90), feat=("glow",)))
    # four wings: two long bony arms each with three finger-spars and a thin membrane
    for s, n in ((-1, "L"), (1, "R")):
        role = "wingL" if s < 0 else "wingR"
        for k, (z, span, y) in enumerate(((10, 38, cy + 8), (-6, 30, cy + 4))):
            wn = f"wing{n}{k}"
            d(P(wn, s * 8, y, z, span * .45, 3, 3, "bone", role=role, phase=k * .6, off=(-span * .45 if s < 0 else 0, 0, -1.5), feat=("veins",)))
            for j in range(3):
                sw = span * (0.95 - j * .2)
                d(P(f"{wn}f{j}", s * (8 + span * .35 + j * 4), y, z, 2, 2, 14 + j * 3, "bone2", parent=wn, role=role, phase=k * .6 + j * .2, off=(-1, 0, -(8 + j * 6)), rot=(0, s * (12 + j * 6), 0)))
                d(P(f"{wn}m{j}", s * (8 + span * .35 + j * 4), y - 1, z, span * .26, 1, 12 + j * 3, "mem", parent=wn, role=role, phase=k * .6 + j * .2, off=(-span * .13, 0, -(8 + j * 6)), feat=("glow",) if j == 1 else ()))
    prev = "spine"; z = -22                                                                              # comet tail: ten tapering bone links with glowing fins
    for i in range(10):
        w = 7 - i * .55
        d(P(f"tail{i}", 0, cy + 1 - i * .4, z, w, 5, 5, "bone" if i % 2 == 0 else "bone2", parent=prev, role="wave", phase=i * .5, off=(-w / 2, 0, -5), feat=("veins",)))
        if i % 2 == 0: d(P(f"fin{i}", 0, cy + 5 - i * .4, z, 1, 8 - i * .5, 8, "mem", parent=f"tail{i}", role="wave", phase=i * .5, off=(-.5, 0, -4), feat=("glow",)))
        prev = f"tail{i}"; z -= 5
    d(P("comet", 0, cy - 1, z - 2, 8, 8, 8, "core", parent=prev, role="wave", phase=5.2, off=(-4, 0, -8), feat=("glow",)))
    for r, (rad, n, col) in enumerate(((28, 7, "gold"), (40, 9, "core"))):                               # orbiting broken stars
        piv = f"ring{r}"; d(P(piv, 0, cy, 0, 1, 1, 1, "gold", role="orbit", phase=r * 1.7))
        for k in range(n):
            a = math.radians(k * 360 / n)
            d(P(f"{piv}s{k}", rad * math.cos(a), cy + (3 if k % 2 else -3), rad * math.sin(a), 4, 4, 4, col if k % 2 == 0 else "star", parent=piv, off=(-2, -2, -2), rot=(0, -k * 40, 45), feat=("glow",)))
    for s, n in ((-1, "L"), (1, "R")):                                                                # v2: a crown of antler-bones, spectral claws, long star-lit finger bones
        for i in range(3): d(P(f"antler{n}{i}", s * (5 + i * 2), cy + 27 + i * 2, 38 - i * 3, 1, 9 - i * 2, 1, "bone", parent="skull", off=(-.5, 0, -.5), rot=(-20 - i * 12, 0, s * (18 + i * 10)), feat=("glow",) if i == 2 else ()))
        for i in range(4): d(P(f"talon{n}{i}", s * (12 + i * 1.5), cy - 6, 14 + i * 3, 1, 9, 1, "bone2", parent="spine", off=(-.5, -9, -.5), rot=(10, 0, s * 8)))
    for i in range(6): d(P(f"coronaRay{i}", 0, cy - 2, 2, 1, 18 + (i % 2) * 8, 1, "star", parent="starCore", role="orbit", phase=i * 1.05, off=(-.5, 0, -.5), rot=(0, 0, i * 60), feat=("glow",)))   # rays of the hollow star
    for i in range(6): d(P(f"dust{i}", (i - 2.5) * 4, cy - 14 - (i % 3) * 3, -6 - i * 3, 2, 2, 2, "star", parent="spine", role="sway", phase=i * .8, off=(-1, -1, -1), feat=("glow",)))
    species("hollowstar", 512, 90, dict(void="#0b1030", bone="#cfd8e6", bone2="#9aa8c4", core="#59f0ff", gold="#ffd36a", glow="#59f0ff", star="#fff7c2", mem="#3a4a9a", eye="#59f0ff", accent="#59f0ff", spot="#ffd36a", belly="#0b1030"), D,
            shiny_override=dict(glow="#ff6ad8", core="#ff6ad8", gold="#a8ff6a", star="#fff0fb", mem="#7a2a6a", eye="#ff6ad8", accent="#ff6ad8", spot="#a8ff6a", bone="#f0d8e8", bone2="#c8a0b8", void="#2a0a28"))


def build(P, L, species):
    r = lambda v: max(1, int(round(v)))
    P2 = lambda n, x, y, z, w, h, d, *a, **k: P(n, x, y, z, r(w), r(h), r(d), *a, **k)
    L2 = lambda n, x, y, z, w, h, d, *a, **k: L(n, x, y, z, r(w), r(h), r(d), *a, **k)
    F = {"ruinmaw": 1.2, "cragtyrant": 1.2, "hollowstar": 1.18}
    def scaled(fn, key):
        f = F[key]
        S = lambda n, x, y, z, w, h, d, *a, **k: P2(n, x * f, y * f, z * f, w * f, h * f, d * f, *a, **{**k, **({"off": tuple(o * f for o in k["off"])} if k.get("off") else {})})
        T = lambda n, x, y, z, w, h, d, *a, **k: L2(n, x * f, y * f, z * f, w * f, h * f, d * f, *a, **k)
        fn(S, T, species)
    scaled(ruinmaw, "ruinmaw"); scaled(cragtyrant, "cragtyrant"); scaled(hollowstar, "hollowstar")
