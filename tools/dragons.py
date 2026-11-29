"""Space dragons. Batch 1: COSMIC DRAGON, the first FLYING mount. Same DSL as legendaries2.py.
Authoring px: x sideways, y UP, z FORWARD (16 px = 1 block). Parents are always listed before their children.
The seat is computed by tools/mounts.py from the part named `body` (largest plain part): back of the body, clear of the spines.
Wing roles: the wing base carries wingL/wingR (shoulder flap); forearm and membrane carry the same role with a phase lag so the
tip trails the shoulder like a real wing. Run through gen_assets.py (it imports and calls build())."""
import math


def build(P, L, species):
    D = []; d = D.append
    # ---- legs: four, diagonal pairs swing together (legA/legB). Thigh -> shin -> clawed foot.
    for z, sides in ((9, (("L", "legA"), ("R", "legB"))), (-9, (("L", "legB"), ("R", "legA")))):
        for n, role in sides:
            s = -1 if n == "L" else 1
            tag = f"{'F' if z > 0 else 'B'}{n}"
            d(L(f"thigh{tag}", s * 10, 25, z, 6, 10, 7, "scale", role=role, feat=("bands",)))
            d(L(f"shin{tag}", s * 10, 15, z, 5, 11, 5, "scale2", parent=f"thigh{tag}", feat=("spots",)))
            d(P(f"foot{tag}", s * 10, 0, z + 1.5, 6, 4, 9, "plate", parent=f"shin{tag}"))
            for k in (-2, 0, 2):
                d(P(f"claw{tag}{k}", s * 10 + k, 0, z + 7, 1, 2, 3, "horn", parent=f"foot{tag}"))
    # ---- torso: armour-like plates over a deep-space hide
    d(P("body", 0, 20, 0, 16, 14, 28, "scale", feat=("spots", "veins")))
    d(P("belly", 0, 18, 0, 12, 3, 26, "belly", parent="body", feat=("stripes",)))
    d(P("chest", 0, 21, 12, 14, 12, 8, "scale2", parent="body", feat=("bands",)))
    d(P("starCore", 0, 24, 16.5, 6, 6, 1, "glow", parent="chest", feat=("glowface",)))
    for i, z in enumerate((9, 5, 1, -3, -7, -11)):
        d(P(f"plate{i}", 0, 33, z, 17 - (i % 2), 2, 4, "plate" if i % 2 == 0 else "scale2", parent="body", feat=("bands",)))
    d(P("saddleHollow", 0, 33, -1, 11, 1, 9, "scale2", parent="body"))      # a calm gap between the plates: where the rider sits
    for i, (z, ht) in enumerate(((12, 5), (9, 4), (-9, 4), (-12, 5), (-15, 4))):
        d(P(f"spine{i}", 0, 34, z, 2, ht, 3, "horn", parent="body", feat=("glow",)))
    for s, n in ((-1, "L"), (1, "R")):
        d(P(f"pauldron{n}", s * 9, 31, 8, 5, 5, 8, "plate", parent="body", feat=("bands",)))
        d(P(f"pauldronSpike{n}", s * 11, 34, 8, 2, 4, 2, "horn", parent=f"pauldron{n}"))
        d(P(f"hip{n}", s * 9, 28, -9, 5, 5, 9, "plate", parent="body", feat=("bands",)))
    # ---- neck: three plates rising out of the chest
    d(P("neck0", 0, 26, 14, 8, 8, 8, "scale", role="wave", phase=0.0, feat=("spots",), off=(-4, 0, -2)))
    d(P("neck1", 0, 31, 18, 7, 8, 7, "scale2", parent="neck0", role="wave", phase=0.4, feat=("bands",), off=(-3.5, 0, -2)))
    d(P("neck2", 0, 35, 21, 6, 7, 7, "scale", parent="neck1", role="wave", phase=0.8, feat=("spots",), off=(-3, 0, -2)))
    for i, (y, z) in enumerate(((35, 13), (39, 17), (42, 20))):
        d(P(f"neckFin{i}", 0, y, z, 1, 4, 3, "glow", parent=f"neck{i}", feat=("glow",)))
    # ---- head: long snout, heavy brow, swept horns, glowing eyes
    d(P("head", 0, 37, 24, 8, 7, 8, "scale2", parent="neck2", role="head", feat=("eyes", "mouth"), off=(-4, 0, -3)))
    d(P("snout", 0, 37, 31, 6, 4, 8, "scale", parent="head", off=(-3, 0, -1)))
    d(P("jaw", 0, 35, 29, 5, 2, 9, "plate", parent="head", off=(-2.5, 0, -2)))
    d(P("brow", 0, 43, 28, 10, 2, 4, "plate", parent="head", off=(-5, 0, -2)))
    d(P("noseGem", 0, 40, 38.5, 2, 2, 1, "glow", parent="snout", feat=("glowface",)))
    for s, n in ((-1, "L"), (1, "R")):
        d(P(f"horn{n}0", s * 3, 42, 24, 2, 4, 4, "horn", parent="head"))
        d(P(f"horn{n}1", s * 4, 45, 21, 2, 3, 5, "horn", parent="head"))
        d(P(f"horn{n}2", s * 5, 47, 17, 2, 2, 5, "horn", parent="head"))
        d(P(f"hornTip{n}", s * 5.5, 47, 13, 1, 1, 4, "glow", parent="head", feat=("glow",)))
        d(P(f"cheek{n}", s * 5, 38, 23, 2, 5, 5, "plate", parent="head"))
        d(P(f"frill{n}", s * 6, 39, 19, 1, 7, 5, "membrane2", parent="head", feat=("veins",)))
    # ---- tail: five tapering segments that droop and sway, ending in a star blade
    tail = ((17, -13, 10, 9, 10, "scale"), (16, -23, 8, 8, 10, "scale2"), (14, -33, 7, 7, 10, "scale"), (12, -43, 5, 6, 9, "scale2"))
    prev = "body"
    for i, (y, z, w, h, dd, c) in enumerate(tail):
        d(P(f"tail{i}", 0, y, z, w, h, dd, c, parent=prev, role="tail", phase=i * 0.55, off=(-w / 2, 0, -dd), feat=("spots",) if i % 2 == 0 else ("bands",)))
        d(P(f"tailSpine{i}", 0, y + h, z - dd / 2, 2, 3, 3, "horn", parent=f"tail{i}", role="tail", phase=i * 0.55, off=(-1, 0, -1.5), feat=("glow",)))
        prev = f"tail{i}"
    d(P("tailBlade", 0, 11, -52, 3, 9, 9, "glow", parent=prev, role="tail", phase=2.4, off=(-1.5, 0, -9), feat=("glowface",)))
    for s, n in ((-1, "L"), (1, "R")):
        d(P(f"tailFin{n}", s * 3, 12, -52, 5, 2, 7, "membrane2", parent="tailBlade", role="tail", phase=2.4,
            off=(-5 if s < 0 else 0, 0, -7), feat=("veins",)))
    # ---- wings: shoulder -> arm -> forearm, a stepped membrane, and a claw at the wrist
    xmax = ((37, 2), (36, 0), (34, -2), (31, -4), (27, -6), (23, -8), (19, -10), (15, -12), (12, -14))     # (outer edge x, row z)
    for s, n, role in ((-1, "L", "wingL"), (1, "R", "wingR")):
        bx = s * 7
        d(P(f"wingBase{n}", bx, 33, 2, 3, 3, 3, "plate", role=role, off=(-1.5, -1.5, -1.5)))
        d(P(f"wingArm{n}", bx, 33, 2, 15, 3, 3, "scale2", parent=f"wingBase{n}", off=(0, -1.5, -1.5) if s > 0 else (-15, -1.5, -1.5), feat=("bands",)))
        d(P(f"wingFore{n}", s * 22, 33, 2, 15, 2, 2, "scale", parent=f"wingArm{n}", role=role, phase=0.5,
            off=(0, -1, -1) if s > 0 else (-15, -1, -1), feat=("spots",)))
        d(P(f"wingClaw{n}", s * 37, 33, 2, 3, 3, 3, "horn", parent=f"wingFore{n}", role=role, phase=0.5, off=(-1.5, -1.5, -1.5)))
        d(P(f"wingStar{n}", s * 38, 36, 2, 2, 2, 2, "glow", parent=f"wingClaw{n}", role=role, phase=0.5, off=(-1, -1, -1), feat=("glow",)))
        for k, (xo, z) in enumerate(xmax):
            ln = xo - 7
            d(P(f"membrane{n}{k}", bx, 33, z, ln, 1, 2, "membrane" if k % 2 == 0 else "membrane2", parent=f"wingBase{n}",
                role=role, phase=0.25 + 0.07 * k, off=(0, -0.5, -2) if s > 0 else (-ln, -0.5, -2), feat=("veins", "spots")))
        # finger bones along the trailing edge: three short stepped spars
        for k, (xo, z, ln) in enumerate(((31, -3, 6), (24, -7, 6), (17, -11, 5))):
            d(P(f"finger{n}{k}", s * xo, 34, z, ln, 1, 2, "horn", parent=f"wingBase{n}", role=role, phase=0.3 + 0.1 * k,
                off=(-ln, -0.5, -1) if s > 0 else (0, -0.5, -1)))
    # ---- cosmic details: an orbiting ring of stars around the body
    d(P("stars", 0, 28, 0, 1, 1, 1, "glow", role="orbit"))
    for i in range(8):
        a = math.radians(i * 45)
        d(P(f"star{i}", 22 * math.cos(a), 26 + (i % 4) * 5, 22 * math.sin(a), 3, 3, 3, ("glow", "star", "accent", "star")[i % 4], parent="stars",
            off=(-1.5, -1.5, -1.5), feat=("glow",)))
    species("cosmic_dragon", 256, 110,
            dict(scale="#2b2f6b", scale2="#46308f", plate="#9a9fe0", belly="#d9c9ff", membrane="#1b1646", membrane2="#3a2a7a", horn="#e8e0ff",
                 glow="#9fe8ff", star="#fff2b0", eye="#ff7ae0", accent="#b06bff", spot="#fff2b0"), D,
            shiny_override=dict(scale="#1f5f66", scale2="#2f8f7a", plate="#ffd98a", belly="#fff0c8", membrane="#12383f", membrane2="#1f6b66",
                                horn="#fff6e0", glow="#ffd27a", star="#ffffff", eye="#7aff9a", accent="#ffb06b", spot="#ffffff"))
