"""Space dragons, batch 2: ALIEN DRAGON (flying mount, regular RARE species). Same DSL as dragons.py.
Strange anatomy on purpose: a hammer-crescent head with four eyes, an S-curved wiggling neck, two pairs of ribbed sail-wings, a spore-pod
crest, whip tendrils under the jaw and a long tentacle tail with a glowing bulb. Authoring px: x sideways, y UP, z FORWARD."""
import math


def build(P, L, species):
    D = []; d = D.append
    # legs: long digitigrade limbs, diagonal pairs
    for z, sides in ((10, (("L", "legA"), ("R", "legB"))), (-10, (("L", "legB"), ("R", "legA")))):
        for n, role in sides:
            s = -1 if n == "L" else 1
            tag = f"{'F' if z > 0 else 'B'}{n}"
            d(L(f"thigh{tag}", s * 8, 24, z, 5, 11, 6, "skin", role=role, feat=("veins",)))
            d(L(f"shin{tag}", s * 8, 13, z - 1, 4, 10, 4, "skin2", parent=f"thigh{tag}", feat=("spots",)))
            d(P(f"foot{tag}", s * 8, 0, z, 6, 3, 8, "flesh", parent=f"shin{tag}"))
            for k in (-2, 2):
                d(P(f"toe{tag}{k}", s * 8 + k, 0, z + 6, 1, 2, 4, "bone", parent=f"foot{tag}"))
    # body: lean, ribbed, glowing seams
    d(P("body", 0, 22, 0, 12, 11, 32, "skin", feat=("veins", "spots")))
    d(P("belly", 0, 20, 0, 9, 3, 30, "flesh", parent="body", feat=("stripes",)))
    for i, z in enumerate((12, 8, 4, 0, -4, -8, -12)):
        d(P(f"rib{i}", 0, 31, z, 14, 3, 2, "skin2" if i % 2 else "bone", parent="body", feat=("veins",)))
    d(P("heartPod", 0, 25, 16.5, 6, 6, 1, "glow", parent="body", feat=("glowface",)))
    d(P("sacL", -7, 26, -2, 3, 5, 8, "pod", parent="body", role="sway", phase=0.0, feat=("glow",)))
    d(P("sacR", 7, 26, -2, 3, 5, 8, "pod", parent="body", role="sway", phase=1.4, feat=("glow",)))
    # crest of spore pods down the spine, clear of the rider
    for i, (z, h) in enumerate(((14, 6), (10, 5), (-10, 5), (-14, 6))):
        d(P(f"pod{i}", 0, 33, z, 3, h, 3, "pod" if i % 2 == 0 else "glow", parent="body", role="sway", phase=i * 0.7, feat=("glow",)))
    # neck: four thin wiggling segments (S-curve)
    prev = None
    for i, (y, z, w) in enumerate(((28, 17, 6), (32, 20, 5), (37, 22, 5), (41, 24, 4))):
        d(P(f"neck{i}", 0, y, z, w, 6, 5, "skin2" if i % 2 else "skin", parent=prev, role="wave", phase=i * 0.6, off=(-w / 2, 0, -2), feat=("veins",)))
        prev = f"neck{i}"
    # head: hammer crescent, four eyes, hanging mandible tendrils
    d(P("head", 0, 42, 27, 6, 5, 9, "skin", parent=prev, role="head", feat=("mouth",), off=(-3, 0, -3)))
    d(P("hammer", 0, 45, 25, 18, 4, 5, "skin2", parent="head", feat=("veins",), off=(-9, 0, -2)))
    for s, n in ((-1, "L"), (1, "R")):
        d(P(f"eyeBig{n}", s * 8, 45, 28, 3, 3, 2, "eye", parent="head", feat=("glowface",)))
        d(P(f"eyeSmall{n}", s * 4, 46, 28, 2, 2, 2, "accent", parent="head", feat=("glowface",)))
        d(P(f"hammerTip{n}", s * 10.5, 44, 25, 2, 5, 4, "bone", parent="head"))
        d(P(f"mandible{n}", s * 2, 40, 33, 1, 2, 6, "bone", parent="head"))
    d(P("crestFin", 0, 47, 24, 1, 3, 8, "membrane2", parent="head", feat=("veins",)))
    for i in range(3):
        d(P(f"jawTendril{i}", (i - 1) * 2, 39, 30, 1, 5, 1, "pod", parent="head", role="wave", phase=i * 0.9, off=(-0.5, -5, -0.5), feat=("glow",)))
    # tail: long tentacle with a glowing bulb
    prev = "body"
    for i, (y, z, w, h, dd) in enumerate(((20, -16, 8, 7, 10), (19, -26, 6, 6, 10), (18, -36, 5, 5, 10), (17, -46, 4, 4, 10), (16, -56, 3, 3, 10))):
        d(P(f"tail{i}", 0, y, z, w, h, dd, "skin" if i % 2 == 0 else "skin2", parent=prev, role="tail", phase=i * 0.6, off=(-w / 2, 0, -dd), feat=("veins",)))
        prev = f"tail{i}"
    d(P("tailBulb", 0, 15, -66, 6, 6, 6, "pod", parent=prev, role="tail", phase=3.2, off=(-3, 0, -6), feat=("glowface",)))
    # wings: two pairs of ribbed sails; role phases make the rear pair beat after the front pair
    pairs = (("A", 6, 31, 6, 14, ((30, 8), (29, 6), (26, 4), (22, 2), (18, 0)), 0.0),
             ("B", 6, 29, -6, 9, ((22, -4), (21, -6), (18, -8), (14, -10)), 0.8))
    for tagp, bx0, by, bz, arm, rows, ph in pairs:
        for s, n, role in ((-1, "L", "wingL"), (1, "R", "wingR")):
            bx = s * bx0; t = f"{tagp}{n}"
            d(P(f"wingBase{t}", bx, by, bz, 3, 3, 3, "bone", role=role, phase=ph, off=(-1.5, -1.5, -1.5)))
            d(P(f"wingArm{t}", bx, by, bz, arm, 2, 2, "skin2", parent=f"wingBase{t}", off=(0, -1, -1) if s > 0 else (-arm, -1, -1), feat=("veins",)))
            for k, (xo, z) in enumerate(rows):
                ln = xo - bx0
                d(P(f"sail{t}{k}", bx, by, z, ln, 1, 2, "membrane" if k % 2 == 0 else "membrane2", parent=f"wingBase{t}", role=role,
                    phase=ph + 0.1 + 0.06 * k, off=(0, -0.5, -2) if s > 0 else (-ln, -0.5, -2), feat=("veins", "spots")))
            d(P(f"wingGlow{t}", s * (rows[0][0] + 1), by, bz, 2, 2, 2, "glow", parent=f"wingBase{t}", role=role, phase=ph + 0.1,
                off=(-1, -1, -1), feat=("glow",)))
    # floating spore orbit
    d(P("spores", 0, 28, 0, 1, 1, 1, "glow", role="orbit"))
    for i in range(6):
        a = math.radians(i * 60)
        d(P(f"spore{i}", 20 * math.cos(a), 24 + (i % 3) * 6, 20 * math.sin(a), 3, 3, 3, ("pod", "glow", "eye")[i % 3], parent="spores",
            off=(-1.5, -1.5, -1.5), feat=("glow",)))
    species("alien_dragon", 256, 160,
            dict(skin="#2e8b6e", skin2="#1c5c63", flesh="#c04a9b", glow="#7affc8", pod="#ff4fd0", bone="#d8f5e0", membrane="#28174f",
                 membrane2="#7a2fa0", eye="#e8ff4a", accent="#ff3cc8", spot="#7affc8"), D,
            shiny_override=dict(skin="#8b4a2e", skin2="#5c2f1c", flesh="#4aa0c0", glow="#ffd27a", pod="#4fb8ff", bone="#f5e6d8", membrane="#4f2a17",
                                membrane2="#a05a2f", eye="#ff4a4a", accent="#3cc8ff", spot="#ffd27a"))
