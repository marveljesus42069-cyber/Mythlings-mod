"""Legendary model definitions (kept apart from gen_assets.py because they are big).
All rotated parts are arranged so the result looks right whichever way a rotation sign goes
(symmetric fans / full circles), and wings are built from unrotated stepped slabs."""
import math

def build(P, L, species):
    ring_plane = {
        "h":  lambda r: [("n", (-r, -1, r - 2, 2 * r, 2, 2)), ("s", (-r, -1, -r, 2 * r, 2, 2)),
                         ("e", (r - 2, -1, -r + 2, 2, 2, 2 * r - 4)), ("w", (-r, -1, -r + 2, 2, 2, 2 * r - 4))],
        "vx": lambda r: [("t", (-r, r - 2, -1, 2 * r, 2, 2)), ("b", (-r, -r, -1, 2 * r, 2, 2)),
                         ("l", (-r, -r + 2, -1, 2, 2 * r - 4, 2)), ("r", (r - 2, -r + 2, -1, 2, 2 * r - 4, 2))],
        "vz": lambda r: [("t", (-1, r - 2, -r, 2, 2, 2 * r)), ("b", (-1, -r, -r, 2, 2, 2 * r)),
                         ("f", (-1, -r + 2, r - 2, 2, 2 * r - 4, 2)), ("k", (-1, -r + 2, -r, 2, 2 * r - 4, 2))],
    }

    # ====================================================== AURALITH  (dawn guardian)
    A = []; a = A.append
    for s, n, role in ((-1, "L", "legA"), (1, "R", "legB")):
        a(L(f"thigh{n}", s * 4.5, 18, 0, 5, 9, 5, "body", role=role, feat=("veins",)))
        a(P(f"thighPlate{n}", s * 4.5, 11, 3, 5, 6, 1, "trim", parent=f"thigh{n}"))
        a(P(f"knee{n}", s * 4.5, 8, 0, 6, 3, 6, "trim", parent=f"thigh{n}"))
        a(L(f"shin{n}", s * 4.5, 9, 0, 4, 7, 4, "body", parent=f"thigh{n}"))
        a(P(f"boot{n}", s * 4.5, 0, 1, 6, 4, 9, "trim", parent=f"shin{n}"))
    a(P("pelvis", 0, 16, 0, 12, 3, 8, "trim", feat=("runes",)))
    for i, x in enumerate((-4, 0, 4)): a(P(f"tasset{i}", x, 11, 4, 3, 6, 1, "trim", parent="pelvis"))
    a(P("torso", 0, 19, 0, 12, 13, 7, "body", feat=("core", "veins")))
    a(P("chestPlate", 0, 22, 3.5, 10, 8, 1, "trim", parent="torso", feat=("runes",)))
    for s, n, role in ((-1, "L", "legB"), (1, "R", "legA")):
        a(P(f"pauldron{n}", s * 9, 29, 0, 7, 4, 7, "trim", parent="torso"))
        a(P(f"sunDisc{n}", s * 12.8, 27, 0, 1, 7, 7, "glow", parent=f"pauldron{n}", feat=("runes",)))
        a(L(f"uarm{n}", s * 9, 29, 0, 4, 8, 4, "body", role=role))
        a(L(f"farm{n}", s * 9, 21, 0, 4, 8, 4, "body", parent=f"uarm{n}", feat=("veins",)))
        a(P(f"vambrace{n}", s * 9, 14, 0, 5, 4, 5, "trim", parent=f"farm{n}"))
        a(P(f"hand{n}", s * 9, 8, 0, 4, 5, 4, "body", parent=f"farm{n}"))
    a(P("neck", 0, 32, 0, 4, 2, 4, "body"))
    a(P("head", 0, 34, 0, 8, 8, 8, "body", role="head", feat=("eyes", "mouth")))
    a(P("visor", 0, 38, 4, 8, 2, 1, "trim", parent="head"))
    for i, (x, h) in enumerate(((-4, 3), (-2, 5), (0, 8), (2, 5), (4, 3))):
        a(P(f"prong{i}", x, 42, 0, 2, h, 2, "trim", parent="head"))
    a(P("halo", 0, 38, -7, 2, 2, 1, "glow", role="roll", off=(-1, -1, -0.5)))
    for k in range(16):
        ln = 9 if k % 2 == 0 else 5
        a(P(f"ray{k}", 0, 38, -7, 1, ln, 1, "glow", parent="halo", rot=(0, 0, k * 22.5), off=(-0.5, 3, -0.5)))
    for k in range(12):
        ang = math.radians(k * 30)
        a(P(f"beadk{k}", 11 * math.cos(ang), 38 + 11 * math.sin(ang), -7, 2, 2, 1, "trim", parent="halo", off=(-1, -1, -0.5)))
    for s, n, role in ((-1, "L", "wingL"), (1, "R", "wingR")):
        a(P(f"wingBase{n}", s * 4, 30, -5, 2, 2, 2, "trim", role=role, off=(-1, -1, -1)))
        for k, (ang, ln) in enumerate(((-50, 9), (-25, 13), (0, 16), (25, 13), (50, 9))):
            off = (0, -1.5, -0.5, ln, 3, 1) if s > 0 else (-ln, -1.5, -0.5, ln, 3, 1)
            a(P(f"feather{n}{k}", s * 4, 30, -5, ln, 3, 1, "feather", parent=f"wingBase{n}", rot=(0, 0, ang * s), off=off[:3], feat=("veins",)))
    a(P("cape", 0, 10, -4, 10, 20, 1, "robe", role="tail", off=(-5, 0, -1), feat=("stripes",)))
    for i, (x, ln, ph) in enumerate(((-3, 18, 0.0), (0, 22, 1.0), (3, 18, 2.0))):
        a(L(f"ribbon{i}", x, 30, -5, 2, ln, 1, "robe", role="wave", phase=ph, feat=("veins",)))
    a(P("orbitroot", 0, 26, 0, 1, 1, 1, "glow", role="orbit"))
    for i, (x, y, z, r) in enumerate(((12, 28, 0, 20), (-12, 22, 2, -20), (2, 32, 12, 20), (-2, 18, -12, -20), (9, 20, 9, 10), (-9, 30, -9, -10))):
        a(P(f"shard{i}", x, y, z, 3, 7, 3, "glow", parent="orbitroot", rot=(r, 0, r), off=(-1.5, -3.5, -1.5), feat=("veins",)))
    species("auralith", 256, 190, dict(body="#f1e2b4", trim="#d99a2b", glow="#fff3a0", robe="#e8774a", eye="#ff9a1f", accent="#c9a66b", feather="#ffe9a8"), A,
            shiny_override=dict(glow="#aef6ff", eye="#5fd0ff", feather="#cdeeff", robe="#6a7bff"))

    # ====================================================== HUSH  (silent moth-cloak)
    H = []; h = H.append
    h(P("cloakLow", 0, 5, 0, 8, 7, 6, "cloak"))
    h(P("body", 0, 11, 0, 6, 16, 5, "body", feat=("core", "veins")))
    for i, (x, z) in enumerate(((-4, 0), (4, 0), (0, -3.5), (-3, 2.5), (3, 2.5), (0, 3.5))):
        h(P(f"ruff{i}", x, 25, z, 3, 3, 3, "trim", parent="body"))
    h(P("head", 0, 28, 0, 8, 8, 8, "cloak", role="head", feat=("eyes",)))
    h(P("gem", 0, 33, 4, 2, 2, 1, "spot2", parent="head", feat=("glow",)))
    h(P("hoodPeak", 0, 36, -1, 4, 3, 5, "cloak", parent="head"))
    for s, n in ((-1, "L"), (1, "R")):
        h(P(f"stalk{n}", s * 2.5, 36, 2, 1, 6, 1, "trim", parent="head", role="sway", phase=0.0 if s < 0 else 2.0))
        for k, yy in enumerate((37, 39, 41)):
            h(P(f"frond{n}{k}", s * 4.5, yy, 2, 3, 1, 1, "glow", parent=f"stalk{n}"))
    # wings: stepped slabs, no rotation
    for s, n, role in ((-1, "L", "wingL"), (1, "R", "wingR")):
        h(P(f"wingUp{n}", s * 3, 24, -1, 2, 2, 2, "trim", role=role, off=(-1, 0, -1)))
        for k, ln in enumerate((18, 17, 15, 13, 10, 7, 4)):
            off = (0, k * 2, -0.5) if s > 0 else (-ln, k * 2, -0.5)
            h(P(f"slabU{n}{k}", s * 3, 24, -1, ln, 2, 1, "wing", parent=f"wingUp{n}", off=off, feat=("veins",)))
        h(P(f"eyespotU{n}", s * 12, 29, -1.5, 10, 10, 1, "wing", parent=f"wingUp{n}", feat=("eyespot",)))
        h(P(f"wingLow{n}", s * 3, 20, -1, 2, 2, 2, "trim", role=role, phase=0.7, off=(-1, -2, -1)))
        for k, ln in enumerate((12, 12, 10, 8, 5)):
            off = (0, -2 - k * 2, -0.5) if s > 0 else (-ln, -2 - k * 2, -0.5)
            h(P(f"slabL{n}{k}", s * 3, 20, -1, ln, 2, 1, "wing", parent=f"wingLow{n}", off=off, feat=("veins",)))
        h(P(f"eyespotL{n}", s * 8, 15, -1.5, 6, 6, 1, "wing", parent=f"wingLow{n}", feat=("eyespot",)))
    for i, (x, ln, ph) in enumerate(((-6, 8, 0.0), (-4, 10, 0.6), (-2, 6, 1.2), (0, 10, 1.8), (2, 6, 2.4), (4, 10, 3.0), (6, 8, 3.6))):
        h(L(f"ribbon{i}", x, 10, -1, 2, ln, 1, "cloak" if i % 2 == 0 else "trim", role="wave", phase=ph))
    for s, n, role in ((-1, "L", "legB"), (1, "R", "legA")):
        h(L(f"arm{n}", s * 5, 26, 2, 2, 10, 2, "body", role=role))
        for k in range(3): h(P(f"finger{n}{k}", s * 5 + (k - 1) * 1, 14, 3, 1, 4, 1, "trim", parent=f"arm{n}", off=(-0.5, 0, -0.5)))
    # cradle moon behind the head
    h(P("moon", 0, 40, -9, 1, 1, 1, "glow", role="sway", off=(-0.5, -0.5, -0.5)))
    for i, t in enumerate(range(195, 346, 15)):
        sz = 3 if 240 <= t <= 300 else 2
        ang = math.radians(t)
        h(P(f"moonSeg{i}", 10 * math.cos(ang), 40 + 10 * math.sin(ang), -9, sz, sz, 2, "glow", parent="moon", off=(-sz / 2, -sz / 2, -1)))
    h(P("motes", 0, 22, 0, 1, 1, 1, "glow", role="orbit"))
    for i, (x, y, z) in enumerate(((11, 22, 0), (-11, 22, 0), (0, 24, 11), (0, 20, -11), (8, 26, 8), (-8, 18, -8), (8, 18, -8), (-8, 28, 8))):
        h(P(f"mote{i}", x, y, z, 2, 2, 2, "glow", parent="motes", off=(-1, -1, -1)))
    species("hush", 256, 300, dict(body="#2a2140", cloak="#17122a", wing="#4b3a7a", trim="#8d7ad0", glow="#e0d4ff", spot2="#ff5fa8", eye="#ff5fa8", accent="#6a56a8"), H,
            shiny_override=dict(spot2="#ffd35f", eye="#ffd35f", glow="#fff7d9", wing="#7a3a4b"))

    # ====================================================== TUMBLEDOWN  (walking mountain)
    T = []; t = T.append
    for s, n, role in ((-1, "L", "legA"), (1, "R", "legB")):
        t(L(f"leg{n}", s * 9, 20, 0, 10, 20, 10, "rock", role=role, feat=("spots",)))
        for i, yy in enumerate((6, 12, 17)): t(P(f"strata{n}{i}", s * 9, yy, 0, 11, 2, 11, "rock2", parent=f"leg{n}"))
        t(P(f"foot{n}", s * 9, 0, 1, 12, 4, 14, "rock2", parent=f"leg{n}", off=(-6, 0, -6)))
        for i in range(3): t(P(f"toe{n}{i}", s * 9 + (i - 1) * 4, 0, 9, 4, 4, 4, "rock", parent=f"foot{n}"))
    t(P("pelvis", 0, 18, 0, 24, 6, 16, "rock2", feat=("spots",)))
    for i in range(4):
        t(P(f"stratum{i}", (i % 2) * 1.5 - 0.75, 24 + i * 4, -2, 26 - i, 4, 18 - (i % 2), "rock" if i % 2 == 0 else "rock2", feat=("spots", "veins")))
    t(P("heartCrack", 0, 27, 7.5, 6, 10, 1, "glow", parent="stratum0", feat=("veins", "glow")))
    for s, n, role in ((-1, "L", "legB"), (1, "R", "legA")):
        t(P(f"shoulder{n}", s * 14, 36, -2, 10, 8, 10, "rock2"))
        t(P(f"shoulderTop{n}", s * 14, 44, -2, 7, 3, 7, "moss", parent=f"shoulder{n}", feat=("spots",)))
        t(L(f"arm{n}", s * 16, 38, 0, 7, 22, 7, "rock", role=role, feat=("spots", "veins")))
        t(P(f"armBand{n}", s * 16, 24, 0, 8, 2, 8, "iron", parent=f"arm{n}"))
        t(P(f"fist{n}", s * 16, 8, 1, 9, 8, 9, "rock2", parent=f"arm{n}"))
        for i in range(4): t(P(f"knuckle{n}{i}", s * 16 + (i - 1.5) * 2.4, 8, 6, 2, 3, 3, "rock", parent=f"fist{n}"))
    t(P("head", 0, 36, 10, 10, 9, 10, "rock", role="head", feat=("eyes", "mouth", "veins")))
    t(P("jaw", 0, 33, 13, 8, 3, 8, "rock2", parent="head"))
    t(P("brow", 0, 42, 15, 12, 3, 3, "rock2", parent="head", off=(-6, 0, -1)))
    for s, n in ((-1, "L"), (1, "R")):
        for i in range(3): t(P(f"horn{n}{i}", s * (6 + i * 2), 43 + i * 2, 10, 3 - i * 0.0 if False else 3, 3, 3, "rock2", parent="head"))
    for i, x in enumerate((-3, 0, 3)): t(P(f"beard{i}", x, 29 - (i % 2) * 2, 15, 2, 5 + (i % 2) * 2, 2, "moss", parent="jaw"))
    t(P("spineA", 0, 40, -6, 12, 10, 10, "rock2", feat=("spots",)))
    t(P("spineB", -8, 40, -9, 7, 7, 7, "rock")); t(P("spineC", 8, 40, -4, 7, 8, 7, "rock"))
    for i, (x, y, z, rr) in enumerate(((-3, 49, -10, 15), (3, 49, -8, -20), (0, 50, -4, 10), (-6, 47, -3, -12), (6, 47, -12, 18), (0, 48, -13, -8), (-9, 46, -12, 22))):
        t(P(f"crystal{i}", x, y, z, 3, 8 - (i % 3), 3, "lantern", parent="spineA", rot=(rr, 0, rr), feat=("glow",)))
    t(P("mossCap", 0, 50, -6, 10, 1, 10, "moss", feat=("spots",)))
    t(P("tail1", 0, 14, -14, 10, 10, 10, "rock", role="tail"))
    t(P("tail2", 0, 8, -22, 8, 8, 8, "rock2", parent="tail1", role="tail", phase=0.8))
    t(P("tail3", 0, 4, -28, 6, 6, 6, "rock", parent="tail2", role="tail", phase=1.6))
    t(P("pole", 15, 44, 0, 2, 6, 2, "iron", parent="shoulderR"))
    t(P("crossbar", 15, 49, 0, 2, 1, 8, "iron", parent="pole", off=(-1, 0, 0)))
    t(L("chain", 15, 49, 8, 1, 5, 1, "iron", parent="crossbar", role="sway"))
    t(P("lantern", 15, 36, 8, 6, 8, 6, "lantern", parent="chain", feat=("glowface",)))
    t(P("hookL", -14, 44, 2, 1, 5, 1, "iron", parent="shoulderL"))
    t(L("chainL", -14, 49, 2, 1, 3, 1, "iron", parent="hookL", role="sway", phase=2.0))
    t(P("lanternL", -14, 41, 2, 4, 5, 4, "lantern", parent="chainL", feat=("glowface",)))
    species("tumbledown", 256, 20, dict(rock="#7a7468", rock2="#5d5850", moss="#5f8a4a", lantern="#ffcf5a", glow="#ffe9a0", iron="#3a3a42", eye="#ffcf5a", accent="#8fb060"), T,
            shiny_override=dict(lantern="#7ff0ff", glow="#d8ffff", eye="#7ff0ff", moss="#c0a0ff"))

    # ====================================================== OSTINATO  (storm conductor)
    O = []; o = O.append
    o(P("core", 0, 14, 0, 8, 8, 8, "dark", feat=("eyes", "core", "veins")))
    def ring(name, plane, r, role, col, phase=0.0, feat=()):
        o(P(f"hub{name}", 0, 18, 0, 2, 2, 2, col, role=role, phase=phase, off=(-1, -1, -1)))
        for sfx, off in ring_plane[plane](r):
            o(P(f"{name}{sfx}", 0, 18, 0, off[3], off[4], off[5], col, parent=f"hub{name}", off=off[:3], feat=feat))
    ring("A", "h", 10, "spin", "brass", feat=("stripes",))
    ring("B", "vx", 12, "roll", "silver")
    ring("C", "vz", 8, "orbit", "spark", phase=1.0, feat=("glow",))
    ring("D", "vx", 6, "roll", "brass", phase=1.5)
    ring("E", "vz", 14, "spin", "silver", phase=2.0, feat=("stripes",))
    for i, (x, z) in enumerate(((9, 9), (-9, 9), (9, -9), (-9, -9), (0, 9), (0, -9), (9, 0), (-9, 0))):
        o(L(f"bell{i}", x, 17, z, 3, 5, 3, "bell", parent="hubA", feat=("bands",)))
    for s, n, role in ((-1, "L", "wingL"), (1, "R", "wingR")):
        off = (0, -1, -1, 12, 2, 2) if s > 0 else (-12, -1, -1, 12, 2, 2)
        o(P(f"arm{n}", s * 5, 18, 0, 12, 2, 2, "silver", role=role, rot=(0, 0, -25 * s), off=off[:3]))
        o(P(f"baton{n}", s * 15, 22, 0, 1, 6, 1, "spark", parent=f"arm{n}", feat=("glow",)))
    o(P("spire", 0, 22, 0, 2, 8, 2, "brass", parent="core"))
    for s in (-1, 1): o(P(f"fork{s}", s * 2, 29, 0, 1, 5, 1, "silver", parent="spire"))
    o(P("beacon", 0, 30, 0, 4, 4, 4, "spark", parent="spire", role="spin", feat=("glow", "core")))
    o(P("plumb", 0, 6, 0, 3, 8, 3, "dark", parent="core", role="bob"))
    o(P("clapper", 0, 1, 0, 5, 5, 5, "bell", parent="plumb", role="bob", feat=("bands",)))
    o(P("notes", 0, 18, 0, 1, 1, 1, "glow", role="orbit", phase=0.5))
    for i, (x, y, z) in enumerate(((16, 24, 0), (-16, 12, 0), (0, 26, 16), (0, 10, -16), (12, 14, 12), (-12, 28, -12), (12, 20, -12), (-12, 20, 12))):
        o(P(f"note{i}", x, y, z, 2, 3, 1, "glow", parent="notes", off=(-1, -1.5, -0.5)))
    species("ostinato", 256, 140, dict(brass="#d9b24a", silver="#c4cddc", spark="#7fd8ff", dark="#2f3a58", bell="#e8c86a", glow="#bff4ff", eye="#9bf6ff", accent="#8fa0c0"), O,
            shiny_override=dict(spark="#ff7fd0", glow="#ffd0f0", eye="#ffb0e8", dark="#4a2f58"))

    # ====================================================== OOMPHALO  (drifting whale-snail)
    W = []; w = W.append
    w(P("body", 0, 10, 0, 14, 12, 24, "hide", feat=("spots", "veins")))
    w(P("head", 0, 11, 12, 12, 10, 8, "hide", parent="body", off=(-6, 0, 0), feat=("eyes",)))
    w(P("jaw", 0, 9, 12, 10, 2, 7, "hide2", parent="body", off=(-5, 0, 0), feat=("mouth",)))
    for s, n in ((-1, "L"), (1, "R")): w(L(f"barbel{n}", s * 4, 13, 19, 1, 6, 1, "hide2", role="wave", phase=0.0 if s < 0 else 1.5))
    for i, sz in enumerate((18, 16, 14, 11, 8, 5)):
        w(P(f"shell{i}", 0, 22 + 4 * i, -3 + (i % 2), sz, 4, sz, "shell", feat=("stripes", "veins")))
    w(P("pearl", 0, 46, -3, 3, 3, 3, "glow", feat=("glow",)))
    for s, n, role in ((-1, "L", "wingL"), (1, "R", "wingR")):
        w(P(f"finBase{n}", s * 7, 14, 3, 2, 2, 2, "hide2", role=role, off=(-1, -1, -1)))
        w(P(f"fin{n}", s * 7, 14, 3, 12, 1, 8, "hide2", parent=f"finBase{n}", off=(0 if s > 0 else -12, -0.5, -4)))
        w(P(f"finTip{n}", s * 17, 14, 3, 6, 1, 5, "tent", parent=f"finBase{n}", off=(0 if s > 0 else -6, -0.5, -2.5)))
    w(P("tail1", 0, 13, -12, 8, 8, 8, "hide", role="wave", off=(-4, 0, -8)))
    w(P("tail2", 0, 14, -20, 6, 6, 8, "hide2", parent="tail1", role="wave", phase=0.8, off=(-3, 0, -8)))
    w(P("fluke", 0, 15, -28, 18, 2, 8, "tent", parent="tail2", role="wave", phase=1.6, off=(-9, 0, -6)))
    for i, (x, ht) in enumerate(((-3, 8), (0, 12), (3, 10))):
        w(P(f"stalk{i}", x, 21, 14, 1, ht, 1, "hide2", role="sway", phase=i * 1.1))
        w(P(f"bulb{i}", x, 21 + ht, 14, 3, 3, 3, "glow", parent=f"stalk{i}", feat=("glow",), off=(-1.5, 0, -1.5)))
    k = 0
    for x in (-4, 4):
        for z in (-8, -3, 2, 7):
            w(L(f"tent{k}", x, 10, z, 2, 8, 2, "tent", role="wave", phase=k * 0.7))
            w(P(f"tentTip{k}", x, 2, z, 2, 2, 2, "glow", parent=f"tent{k}", off=(-1, -2, -1))); k += 1
    species("oomphalo", 256, 40, dict(hide="#3d6f9c", hide2="#2a4d73", shell="#e8c9a0", accent="#b5835a", glow="#9ff3ff", tent="#5aa0c8", eye="#0a1a2a"), W,
            shiny_override=dict(glow="#ffb0f0", shell="#f6d2ff", accent="#8a4fb5", tent="#c85a9a"))

    # ====================================================== NIVALUNE  (aurora stag)
    N = []; n_ = N.append
    n_(P("body", 0, 22, 0, 8, 8, 16, "fur", feat=("spots",)))
    n_(P("chest", 0, 21, 7, 7, 10, 5, "fur", parent="body", off=(-3.5, 0, -2)))
    for i, x in enumerate((-2, -0.5, 1, 2.5)): n_(P(f"tuft{i}", x, 17, 8, 2, 4, 2, "fur2", parent="chest"))
    for s, zz, n, role in ((-1, 5, "FL", "legA"), (1, 5, "FR", "legB"), (-1, -5, "BL", "legB"), (1, -5, "BR", "legA")):
        n_(L(f"up{n}", s * 3, 22, zz, 3, 10, 3, "fur", role=role))
        n_(L(f"low{n}", s * 3, 12, zz, 2, 10, 2, "fur2", parent=f"up{n}"))
        n_(P(f"hoof{n}", s * 3, 0, zz, 3, 2, 3, "glow", parent=f"low{n}", feat=("glow",)))
    n_(P("neck1", 0, 28, 8, 5, 8, 5, "fur", parent="body"))
    n_(P("neck2", 0, 34, 10, 4, 5, 4, "fur", parent="neck1"))
    n_(P("head", 0, 35, 11, 5, 5, 8, "fur", role="head", feat=("eyes", "mouth"), off=(-2.5, 0, -2)))
    for s, n in ((-1, "L"), (1, "R")):
        for t_ in range(6):
            n_(P(f"beam{n}{t_}", s * (2 + t_ * 1.3), 40 + t_ * 1.1, 11 - t_ * 0.5, 2, 3, 2, "ice", parent="head", feat=("glow",)))
        for t_ in range(1, 6, 1):
            n_(P(f"tine{n}{t_}", s * (3.5 + t_ * 1.6), 41 + t_ * 1.4, 11 - t_ * 0.5, 1, 3 + (t_ % 2) * 2, 1, "glow", parent="head"))
    for i in range(4):
        n_(P(f"aur{i}", -3 + i * 2, 28 + i * 1.5, -8, 2, 1, 16, f"aur{1 + i % 3}", role="wave", phase=i * 0.8, off=(-1, 0, -16), feat=("glow",)))
        n_(P(f"aurB{i}", -3 + i * 2, 28 + i * 1.5, -24, 2, 1, 12, f"aur{1 + (i + 1) % 3}", parent=f"aur{i}", role="wave", phase=i * 0.8 + 0.9, off=(-1, 0, -12)))
    n_(P("tailA", 0, 28, -8, 3, 3, 4, "fur", role="tail", off=(-1.5, 0, -4)))
    n_(P("tailB", 0, 28, -12, 2, 2, 4, "glow", parent="tailA", role="tail", phase=0.8, off=(-1, 0, -4)))
    for i in range(5): n_(P(f"spine{i}", 0, 30, -6 + i * 3, 2, 4 + (i % 2) * 2, 2, "ice", parent="body", feat=("glow",)))
    n_(P("orbitroot", 0, 26, 0, 1, 1, 1, "glow", role="orbit"))
    for i in range(6):
        ang = math.radians(i * 60)
        n_(P(f"flake{i}", 14 * math.cos(ang), 20 + (i % 3) * 6, 14 * math.sin(ang), 2, 5, 2, "ice", parent="orbitroot", off=(-1, -2.5, -1), feat=("glow",)))
    species("nivalune", 256, 170, dict(fur="#e8f1f8", fur2="#bcd3e6", ice="#9fe3ff", glow="#c8fff4", aur1="#6fffd0", aur2="#7fa8ff", aur3="#d28bff", eye="#4fd6ff", accent="#8fbfe0"), N,
            shiny_override=dict(aur1="#ffb36f", aur2="#ff6f9a", aur3="#ffe86f", ice="#ffd7a0", eye="#ff9f4f", glow="#fff0c8"))

    # ====================================================== KILNAGOG  (furnace colossus)
    K = []; k_ = K.append
    for s, n, role in ((-1, "L", "legA"), (1, "R", "legB")):
        k_(L(f"leg{n}", s * 7, 12, 0, 8, 12, 8, "brick2", role=role, feat=("spots",)))
        k_(P(f"foot{n}", s * 7, 0, 1, 10, 3, 12, "iron", parent=f"leg{n}"))
    k_(P("body", 0, 12, 0, 22, 22, 16, "brick", feat=("spots", "veins")))
    for i in range(3): k_(P(f"hoop{i}", 0, 15 + i * 7, 0, 23, 2, 17, "iron", parent="body"))
    k_(P("door", 0, 16, 8.5, 10, 10, 2, "glow", parent="body", feat=("glowface",)))
    k_(P("lintel", 0, 26, 8.5, 14, 3, 3, "iron", parent="body"))
    k_(P("grate", 0, 16, 10, 10, 2, 1, "iron", parent="body"))
    k_(P("chimneyA", -6, 34, -2, 6, 14, 6, "brick2", parent="body", feat=("spots",)))
    k_(P("chimneyB", 5, 34, -4, 5, 10, 5, "brick2", parent="body", feat=("spots",)))
    k_(P("capA", -6, 48, -2, 8, 2, 8, "iron", parent="chimneyA")); k_(P("capB", 5, 44, -4, 7, 2, 7, "iron", parent="chimneyB"))
    k_(P("flameA", -6, 50, -2, 4, 5, 4, "flame", parent="capA", role="sway", feat=("glow",)))
    k_(P("flameB", 5, 46, -4, 3, 4, 3, "flame", parent="capB", role="sway", phase=1.4, feat=("glow",)))
    k_(P("head", 0, 34, 6, 9, 8, 8, "iron", role="head", feat=("eyes", "veins")))
    k_(P("mask", 0, 38, 10.5, 9, 2, 1, "brick2", parent="head"))
    for s, n, role in ((-1, "L", "legB"), (1, "R", "legA")):
        k_(P(f"shoulder{n}", s * 14, 30, 0, 7, 6, 8, "iron", parent="body"))
        k_(L(f"uarm{n}", s * 15, 33, 0, 5, 14, 5, "brick2", role=role, feat=("spots",)))
        k_(L(f"farm{n}", s * 15, 19, 0, 6, 12, 6, "brick", parent=f"uarm{n}", feat=("veins",)))
        k_(P(f"tongA{n}", s * 15, 4, 4, 2, 3, 6, "iron", parent=f"farm{n}", off=(-3, 0, 0)))
        k_(P(f"tongB{n}", s * 15, 4, 4, 2, 3, 6, "iron", parent=f"farm{n}", off=(1, 0, 0)))
        for i in range(4): k_(P(f"bellows{n}{i}", s * 13, 18 + i * 3, -6, 6 - (i % 2), 2, 4, "brick2" if i % 2 else "iron", role="bob", phase=i * 0.5))
    k_(P("cog", 0, 24, -9, 14, 14, 2, "iron", role="roll", off=(-7, -7, -1), feat=("bands",)))
    for i in range(8):
        ang = math.radians(i * 45)
        k_(P(f"tooth{i}", 0, 24, -9, 3, 3, 2, "iron", parent="cog", rot=(0, 0, i * 45), off=(-1.5, 7, -1)))
    for i, (x, y) in enumerate(((-6, 12), (4, 10), (8, 11))):
        k_(P(f"drip{i}", x, y, 8.6, 2, 5 + (i % 2) * 2, 1, "flame", parent="body", feat=("glow",)))
    species("kilnagog", 256, 170, dict(brick="#8a4a3a", brick2="#5e3128", iron="#2e2e36", glow="#ffb347", flame="#ff6a1f", eye="#ffe08a", accent="#c9733f"), K,
            shiny_override=dict(glow="#7ff0ff", flame="#3fa0ff", eye="#d0ffff", brick="#4a5a8a", brick2="#2e3560"))
