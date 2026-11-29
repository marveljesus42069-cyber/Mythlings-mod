"""Legendary model definitions, batch 2: Eldervine (verdant wyrm), Horologon (clockwork sentinel), Scorvane (crystal scorpion).
Same DSL as legendaries.py. Authoring px: x sideways, y UP, z FORWARD. Parents are always listed before their children.
Run through gen_assets.py (it imports and calls build())."""
import math


def build(P, L, species):
    # ====================================================== ELDERVINE  (the verdant wyrm: coiled vine-serpent crowned with a living flower)
    E = []; e = E.append
    e(P("coil0", 0, 0, 0, 30, 6, 30, "bark", feat=("spots", "veins")))
    e(P("coil1", 0, 6, 0, 24, 6, 24, "vine", feat=("spots", "veins")))
    e(P("coil2", 0, 12, 0, 18, 6, 18, "bark", feat=("spots",)))
    e(P("coil3", 0, 18, 0, 13, 6, 13, "vine", feat=("veins",)))
    e(P("heart", 0, 19, 6, 6, 6, 1, "glow", parent="coil3", feat=("glowface",)))
    for i, (x, y, z, c) in enumerate(((11, 6, 9, "bloom"), (-12, 12, 6, "bloom2"), (6, 12, -10, "bloom"), (-9, 18, -4, "bloom2"), (10, 18, 3, "bloom"), (-4, 6, 12, "bloom2"))):
        e(P(f"flower{i}", x, y + 6, z, 4, 3, 4, c, parent="coil1" if y == 6 else "coil2", feat=("glow",)))
    e(P("tail1", 0, 2, -14, 8, 5, 10, "vine", role="tail", off=(-4, 0, -10), feat=("spots",)))
    e(P("tail2", 0, 2, -24, 6, 4, 8, "bark", parent="tail1", role="tail", phase=0.8, off=(-3, 0, -8)))
    e(P("tail3", 0, 2, -32, 4, 3, 8, "vine", parent="tail2", role="tail", phase=1.6, off=(-2, 0, -8)))
    e(P("tailBloom", 0, 2, -40, 5, 4, 4, "bloom", parent="tail3", role="tail", phase=2.2, off=(-2.5, 0, -2), feat=("glow",)))
    e(P("neck0", 0, 24, 0, 9, 8, 9, "bark", role="wave", phase=0.0, feat=("veins",)))
    e(P("neck1", 0, 32, 1, 8, 8, 8, "vine", parent="neck0", role="wave", phase=0.5, feat=("spots",)))
    e(P("neck2", 0, 40, 3, 7, 7, 8, "bark", parent="neck1", role="wave", phase=1.0, feat=("veins",)))
    for i, (y, z) in enumerate(((26, -5), (34, -4), (41, -1))):
        e(P(f"thorn{i}", 0, y, z, 2, 4, 2, "bark2", parent="neck0" if i == 0 else "neck1" if i == 1 else "neck2"))
    e(P("head", 0, 45, 6, 9, 8, 12, "bark", parent="neck2", role="head", feat=("eyes", "mouth"), off=(-4.5, 0, -3)))
    e(P("jaw", 0, 43, 8, 7, 3, 9, "bark2", parent="head", off=(-3.5, 0, -1)))
    e(P("brow", 0, 51, 11, 11, 2, 3, "vine", parent="head", off=(-5.5, 0, -1)))
    e(P("snoutBloom", 0, 47, 15, 4, 4, 2, "bloom", parent="head", feat=("glow",)))
    for s, n in ((-1, "L"), (1, "R")):
        e(P(f"antlerBase{n}", s * 3, 53, 5, 2, 4, 2, "bark2", parent="head"))
        e(P(f"antlerMid{n}", s * 5, 56, 5, 2, 4, 2, "bark2", parent="head"))
        e(P(f"antlerTip{n}", s * 7, 59, 5, 2, 3, 2, "bark2", parent="head"))
        e(P(f"antlerBloom{n}", s * 7, 61, 5, 4, 3, 4, "bloom2", parent="head", feat=("glow",)))
        e(P(f"tine{n}", s * 9, 57, 5, 1, 4, 1, "bloom", parent="head"))
    # the crown: a living flower that slowly turns behind the head
    e(P("halo", 0, 50, -2, 5, 5, 2, "glow", role="roll", off=(-2.5, -2.5, -1), feat=("glowface",)))
    for k in range(10):
        e(P(f"petal{k}", 0, 50, -2, 3, 8, 1, "bloom" if k % 2 == 0 else "bloom2", parent="halo", rot=(0, 0, k * 36), off=(-1.5, 2, -0.5), feat=("veins",)))
    # leaf wings: a diamond of stepped slabs with a midrib
    for s, n, role in ((-1, "L", "wingL"), (1, "R", "wingR")):
        e(P(f"wingBase{n}", s * 5, 30, -3, 2, 2, 2, "bark2", role=role, off=(-1, -1, -1)))
        for k, ln in enumerate((8, 14, 19, 21, 19, 14, 8)):
            off = (0, -6 + k * 2, -0.5) if s > 0 else (-ln, -6 + k * 2, -0.5)
            e(P(f"leaf{n}{k}", s * 5, 30, -3, ln, 2, 1, "leaf" if k % 2 == 0 else "leaf2", parent=f"wingBase{n}", off=off, feat=("veins",)))
        off = (0, 0, -1) if s > 0 else (-23, 0, -1)
        e(P(f"rib{n}", s * 5, 30, -3, 23, 1, 2, "bark2", parent=f"wingBase{n}", off=off))
        off = (21, -1, -1) if s > 0 else (-24, -1, -1)
        e(P(f"leafTip{n}", s * 5, 30, -3, 3, 3, 2, "bloom", parent=f"wingBase{n}", off=off, feat=("glow",)))
    for i, (x, z, ln, ph) in enumerate(((13, 5, 10, 0.0), (-13, 5, 12, 0.7), (13, -5, 14, 1.4), (-13, -5, 9, 2.1), (0, 13, 11, 2.8), (0, -13, 13, 3.5))):
        e(L(f"vine{i}", x, 12, z, 2, ln, 2, "vine", role="wave", phase=ph, feat=("veins",)))
    e(P("spores", 0, 30, 0, 1, 1, 1, "glow", role="orbit"))
    for i in range(8):
        ang = math.radians(i * 45)
        e(P(f"spore{i}", 17 * math.cos(ang), 20 + (i % 4) * 7, 17 * math.sin(ang), 3, 3, 3, ("bloom", "bloom2", "glow", "leaf")[i % 4], parent="spores", off=(-1.5, -1.5, -1.5), feat=("glow",)))
    species("eldervine", 256, 120, dict(bark="#6b4a2b", bark2="#4a3320", vine="#3f8f3a", leaf="#7bd45a", leaf2="#2f7a46", bloom="#ff7fb0", bloom2="#ffd86b",
                                        glow="#c8ff9a", eye="#ffe27a", accent="#a8e060"), E,
            shiny_override=dict(bloom="#7fd8ff", bloom2="#d8b0ff", glow="#fff0a0", leaf="#e8a04a", leaf2="#b5532e", vine="#9a6a2a", eye="#ff6a3a"))

    # ====================================================== HOROLOGON  (the clockwork sentinel: a tower clock that learned to walk)
    H = []; h = H.append
    for s, n, role in ((-1, "L", "legA"), (1, "R", "legB")):
        h(L(f"thigh{n}", s * 5, 18, 0, 6, 9, 6, "brass", role=role, feat=("bands",)))
        h(P(f"kneeGear{n}", s * 8.5, 10, 0, 2, 6, 6, "brass2", parent=f"thigh{n}", role="roll", off=(-1, -3, -3), feat=("bands",)))
        h(L(f"shin{n}", s * 5, 9, 0, 5, 9, 5, "brass2", parent=f"thigh{n}", feat=("veins",)))
        h(P(f"foot{n}", s * 5, 0, 1, 7, 3, 10, "dark", parent=f"shin{n}"))
    h(P("pelvis", 0, 18, 0, 16, 3, 9, "brass2", feat=("bands",)))
    h(P("torso", 0, 21, 0, 16, 18, 10, "case", feat=("stripes",)))
    h(P("face", 0, 24, 5, 14, 12, 1, "ivory", parent="torso"))
    for i in range(12):
        a = math.radians(i * 30)
        h(P(f"tick{i}", 5.5 * math.sin(a), 30 + 5.5 * math.cos(a) - 1, 5.6, 1, 2 if i % 3 == 0 else 1, 1, "dark", parent="face"))
    h(P("hourHand", 0, 30, 5.9, 1, 4, 1, "brass", parent="face", rot=(0, 0, -70), off=(-0.5, -1, -0.5)))
    h(P("minuteHand", 0, 30, 6.2, 1, 6, 1, "dark", parent="face", role="roll", off=(-0.5, -1, -0.5)))
    h(P("pin", 0, 30, 6.5, 2, 2, 1, "glow", parent="face", off=(-1, -1, -0.5), feat=("glowface",)))
    h(P("neck", 0, 39, 0, 4, 2, 4, "brass2"))
    h(P("head", 0, 41, 0, 9, 8, 9, "brass", role="head", feat=("eyes", "veins")))
    h(P("visor", 0, 44, 4.6, 9, 2, 1, "dark", parent="head"))
    h(P("bellRim", 0, 48, 0, 13, 1, 13, "brass2", parent="head"))
    h(P("bell", 0, 49, 0, 11, 6, 11, "brass", parent="head", feat=("bands",)))
    h(P("bellKnob", 0, 55, 0, 3, 3, 3, "glow", parent="head", feat=("glowface",)))
    for s, n, role in ((-1, "L", "legB"), (1, "R", "legA")):
        h(P(f"pauldron{n}", s * 11, 35, 0, 7, 5, 8, "brass2", parent="torso", feat=("bands",)))
        h(P(f"shoulderGear{n}", s * 15, 37, 0, 2, 9, 9, "brass", parent=f"pauldron{n}", role="roll", off=(-1, -4.5, -4.5), feat=("bands",)))
        h(L(f"uarm{n}", s * 11, 34, 0, 5, 9, 5, "brass", role=role))
        h(L(f"farm{n}", s * 11, 25, 0, 5, 9, 5, "brass2", parent=f"uarm{n}", feat=("veins",)))
        h(P(f"hand{n}", s * 11, 12, 1, 6, 5, 6, "dark", parent=f"farm{n}"))
    # right hand: an enormous winding key. left hand: an hourglass of falling light.
    h(P("keyShaft", 11, 4, 2, 2, 12, 2, "brass", parent="handR"))
    for i, (x, z) in enumerate(((-3, 0), (3, 0), (0, 3), (0, -3))):
        h(P(f"keyLoop{i}", 11 + x, 14, 2 + z, 2 if x else 4, 2, 2 if z else 4, "brass", parent="keyShaft"))
    h(P("hgBase", -11, 4, 3, 7, 1, 7, "brass2", parent="handL"))
    h(P("hgLower", -11, 5, 3, 5, 4, 5, "glass", parent="hgBase", feat=("glow",)))
    h(P("hgNeck", -11, 9, 3, 1, 2, 1, "sand", parent="hgBase"))
    h(P("hgUpper", -11, 11, 3, 5, 4, 5, "glass", parent="hgBase"))
    h(P("hgCap", -11, 15, 3, 7, 1, 7, "brass2", parent="hgBase"))
    for s, n, role in ((-1, "L", "wingL"), (1, "R", "wingR")):
        h(P(f"wingBase{n}", s * 6, 36, -6, 2, 2, 2, "brass2", role=role, off=(-1, -1, -1)))
        for k, (ang, ln) in enumerate(((-40, 13), (-12, 18), (16, 18), (44, 13))):
            off = (0, -1.5, -0.5) if s > 0 else (-ln, -1.5, -0.5)
            h(P(f"blade{n}{k}", s * 6, 36, -6, ln, 3, 1, "brass" if k % 2 else "brass2", parent=f"wingBase{n}", rot=(0, 0, ang * s), off=off, feat=("veins",)))
    for i, (x, ln, ph) in enumerate(((-6, 20, 0.0), (-2, 24, 0.8), (2, 24, 1.6), (6, 20, 2.4))):
        h(L(f"cape{i}", x, 38, -6, 3, ln, 1, "robe", role="wave", phase=ph, feat=("stripes",)))
    h(P("cog", 0, 30, -10, 22, 22, 2, "brass2", role="roll", off=(-11, -11, -1), feat=("bands",)))
    for i in range(12):
        h(P(f"cogTooth{i}", 0, 30, -10, 4, 4, 2, "brass2" if i % 2 else "brass", parent="cog", rot=(0, 0, i * 30), off=(-2, 10, -1)))
    h(P("cogHub", 0, 30, -10, 6, 6, 3, "glow", parent="cog", off=(-3, -3, -1.5), feat=("glowface",)))
    h(P("cogB", 13, 18, -9, 10, 10, 2, "brass", role="roll", phase=1.0, off=(-5, -5, -1), feat=("bands",)))
    for i in range(6):
        h(P(f"cogBTooth{i}", 13, 18, -9, 3, 3, 2, "brass", parent="cogB", rot=(0, 0, i * 60), off=(-1.5, 4.5, -1)))
    h(P("pendulumRod", 0, 22, -8, 1, 14, 1, "dark", role="sway", off=(-0.5, -14, -0.5)))
    h(P("pendulumBob", 0, 6, -8, 7, 6, 3, "brass", parent="pendulumRod", role="sway", off=(-3.5, -3, -1.5), feat=("glowface",)))
    h(P("ticks", 0, 24, 0, 1, 1, 1, "glow", role="orbit"))
    for i in range(12):
        a = math.radians(i * 30)
        h(P(f"mark{i}", 20 * math.cos(a), 12 + (i % 3) * 8, 20 * math.sin(a), 2, 4 if i % 3 == 0 else 2, 2, "glow", parent="ticks", off=(-1, -1, -1), feat=("glow",)))
    species("horologon", 256, 200, dict(brass="#d9a441", brass2="#8f6a2a", dark="#2a2a34", case="#3b4a6b", ivory="#f2ead2", glow="#7fe8ff", robe="#2a3a6a",
                                        glass="#bfeaff", sand="#ffe08a", eye="#7fe8ff", accent="#c9b27a"), H,
            shiny_override=dict(brass="#c8d4e8", brass2="#7a869e", glow="#ff9ad8", case="#5a2e52", robe="#5a2e6a", sand="#ffb0f0", eye="#ff9ad8"))

    # ====================================================== SCORVANE  (the crystal scorpion: venom glass grown through a living armour)
    S = []; s_ = S.append
    for k, (z, role_a) in enumerate(((9, "legA"), (3, "legB"), (-3, "legA"), (-9, "legB"))):
        for sd, n in ((-1, "L"), (1, "R")):
            role = role_a if sd < 0 else ("legB" if role_a == "legA" else "legA")
            s_(P(f"legUp{n}{k}", sd * 9, 14, z, 7, 3, 3, "shell2", role=role, off=(0 if sd > 0 else -7, -1.5, -1.5)))
            s_(L(f"legLow{n}{k}", sd * 15, 13, z, 3, 13, 3, "plate", parent=f"legUp{n}{k}", feat=("veins",)))
            s_(P(f"claw{n}{k}", sd * 15, 0, z + 1, 3, 2, 4, "shell", parent=f"legLow{n}{k}"))
    s_(P("body", 0, 9, 0, 20, 7, 22, "shell", feat=("spots", "veins")))
    for i, z in enumerate((-9, -3, 3)):
        s_(P(f"tergite{i}", 0, 16, z, 22 - i, 3, 6, "shell2", parent="body", feat=("stripes",)))
    s_(P("belly", 0, 7, 0, 16, 2, 18, "plate", parent="body"))
    s_(P("head", 0, 10, 14, 12, 6, 8, "shell2", parent="body", role="head", feat=("eyes", "mouth"), off=(-6, 0, -2)))
    s_(P("brow", 0, 16, 16, 12, 2, 4, "plate", parent="head", off=(-6, 0, -1)))
    for i, (x, y) in enumerate(((-3, 13), (3, 13), (-5, 11), (5, 11))):
        s_(P(f"eyeS{i}", x, y, 18.5, 1, 1, 1, "eye", parent="head", feat=("glow",)))
    for sd, n in ((-1, "L"), (1, "R")):
        s_(P(f"mandible{n}", sd * 2, 9, 19, 2, 5, 3, "plate", parent="head"))
        s_(P(f"fang{n}", sd * 2, 6, 20, 1, 4, 1, "crystal", parent=f"mandible{n}", feat=("glow",)))
    # great pincers (animated like arms)
    for sd, n, role in ((-1, "L", "legB"), (1, "R", "legA")):
        s_(P(f"pincerArm{n}", sd * 8, 16, 11, 5, 3, 9, "shell2", role=role, off=(-2.5, -1.5, 0)))
        s_(P(f"pincerFore{n}", sd * 9, 17, 20, 7, 6, 10, "plate", parent=f"pincerArm{n}", feat=("veins",), off=(-3.5, -3, 0)))
        s_(P(f"pincerUp{n}", sd * 9, 12, 28, 3, 3, 8, "shell", parent=f"pincerArm{n}", off=(-4.5 if sd > 0 else 1.5, 0, 0)))
        s_(P(f"pincerLow{n}", sd * 9, 12, 28, 3, 3, 8, "shell", parent=f"pincerArm{n}", off=(1.5 if sd > 0 else -4.5, 0, 0)))
        s_(P(f"pincerGem{n}", sd * 9, 16, 22, 3, 3, 2, "crystal", parent=f"pincerArm{n}", off=(-1.5, 0, 0), feat=("glowface",)))
    # crystal spines grown through the back
    for i, (x, z, ht, rr) in enumerate(((-6, 8, 8, 14), (6, 6, 10, -16), (-3, 0, 12, 8), (4, -2, 9, -10), (-7, -6, 8, 18), (7, -8, 7, -20), (0, -10, 9, 0))):
        s_(P(f"spine{i}", x, 18, z, 3, ht, 3, "crystal", parent="body", rot=(rr, 0, rr), feat=("glow", "veins")))
    # the tail: six segments climbing in an arc and hooking forward over the back
    tail = ((0, 12, -12, 8), (0, 17, -17, 7), (0, 24, -19, 7), (0, 31, -17, 6), (0, 37, -12, 6), (0, 40, -6, 5))
    prev = "body"
    for i, (x, y, z, sz) in enumerate(tail):
        s_(P(f"tail{i}", x, y, z, sz, sz, sz, "shell" if i % 2 == 0 else "shell2", parent=prev, role="tail", phase=i * 0.5, feat=("spots",) if i % 2 == 0 else ("stripes",)))
        prev = f"tail{i}"
    s_(P("bulb", 0, 38, 0, 7, 6, 7, "venom", parent=prev, role="tail", phase=3.0, feat=("glow",)))
    s_(P("stinger", 0, 36, 4, 3, 5, 3, "crystal", parent="bulb", rot=(35, 0, 0), feat=("glow", "veins")))
    s_(P("drip", 0, 31, 6, 1, 3, 1, "venom", parent="stinger", role="sway", feat=("glow",)))
    s_(P("venomOrbs", 0, 24, 0, 1, 1, 1, "glow", role="orbit"))
    for i in range(6):
        a = math.radians(i * 60)
        s_(P(f"orb{i}", 16 * math.cos(a), 16 + (i % 3) * 4, 16 * math.sin(a), 3, 3, 3, "venom" if i % 2 == 0 else "glow", parent="venomOrbs", off=(-1.5, -1.5, -1.5), feat=("glow",)))
    species("scorvane", 256, 40, dict(shell="#2f2640", shell2="#4a3a62", plate="#7a6a8e", crystal="#7dff5a", glow="#d6ff9a", venom="#b34cff", eye="#ff4a8a", accent="#9a7ab8"), S,
            shiny_override=dict(crystal="#ff8a3a", glow="#ffe0a0", venom="#ffcf3a", shell="#40282a", shell2="#62403a", eye="#7affd8"))
