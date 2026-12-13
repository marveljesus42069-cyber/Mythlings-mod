"""BISCUIT (legendary, NORMAL, walks). A big golden dog who has no idea he is a legend: floppy ears, tongue out, a wagging plumed tail, a red collar with a
gold bone tag, cream socks and chest, big brown eyes with catchlights, and three toys (tennis ball, bone, stick) orbiting him over a warm paw-print rune circle.
The humble counterpart to Mittens. Authoring px: x sideways, y UP, z FORWARD."""
import math, os, sys
sys.path.insert(0, os.path.dirname(__file__))
import mythic_detail as DT


def build(P0, L0, species):
    R = lambda v: max(1, int(round(v)))
    def P(name, x, y, z, w, h, dd, col, **kw): return P0(name, x, y, z, R(w), R(h), R(dd), col, **kw)
    def L(name, x, y, z, w, h, dd, col, **kw): return P0(name, x, y, z, R(w), R(h), R(dd), col, off=(-R(w) / 2, -R(h), -R(dd) / 2), **kw)
    D = []; d = D.append
    # ---- legs with cream socks ----
    for s, n in ((-1, "L"), (1, "R")):
        d(P(f"haunch{n}", s * 3.8, 6, -6, 4, 8, 7, "fur"))
        d(L(f"hind{n}", s * 3.6, 8, -6.5, 3.4, 8, 3.6, "fur", role="legA" if s < 0 else "legB"))
        d(P(f"hsock{n}", s * 3.6, 0, -6.2, 3.8, 3.2, 4.6, "cream", parent=f"hind{n}", off=(-1.9, 0, -2.3)))
        d(L(f"fore{n}", s * 3.2, 11, 5.5, 3.2, 11, 3.4, "fur", role="legB" if s < 0 else "legA"))
        d(P(f"fsock{n}", s * 3.2, 0, 6, 3.6, 3.6, 4.6, "cream", parent=f"fore{n}", off=(-1.8, 0, -2.3)))
        for k in (-1, 0, 1):                                        # toe lines
            d(P(f"toe{n}{k}", s * 3.2 + k * 1.1, 0.2, 8.4, 0.5, 0.6, 0.6, "fur2", parent=f"fore{n}"))
    # ---- body, chest, back ----
    d(P("body", 0, 8, -0.5, 8.6, 8.6, 16, "fur", role="breathe"))
    d(P("saddleFur", 0, 16.0, -1, 7, 1.2, 9, "fur2", parent="body"))
    d(P("belly", 0, 8, 0, 6.8, 1, 10, "cream", parent="body"))
    d(P("chest", 0, 8.2, 7, 7, 8, 3.4, "cream", parent="body"))
    d(P("chestTuft", 0, 6, 9.4, 3.6, 4, 1.4, "cream", parent="chest"))
    d(P("shoulders", 0, 12.5, 4.8, 9.4, 4.8, 5, "fur", parent="body"))
    # ---- collar and tag ----
    d(P("collar", 0, 14.8, 8.2, 8.4, 1.8, 5.6, "collar", parent="body"))
    d(P("buckle", 0, 14.6, 10.6, 1.6, 1.6, 0.6, "gold", parent="collar", feat=("glow",)))
    d(P("tag", 0, 12.6, 11.2, 2.6, 2.6, 0.7, "gold", parent="collar", role="sway", phase=0.5, off=(-1.3, -1.3, 0), feat=("glow",)))
    d(P("tagBone", 0, 12.8, 11.7, 1.6, 0.8, 0.4, "boneWhite", parent="tag", off=(-.8, 0, 0)))
    # ---- head ----
    d(P("head", 0, 15.5, 10.5, 9.4, 8.6, 8, "fur", role="head"))
    d(P("snout", 0, 16.0, 15, 5.2, 4.2, 5.4, "cream", parent="head"))
    d(P("muzzleTop", 0, 20.0, 15, 4.6, 1, 4.8, "fur", parent="head"))
    d(P("nose", 0, 19.2, 19.8, 2.8, 2, 1.2, "nose", parent="head", off=(-1.4, 0, 0)))
    d(P("lipL", -1.8, 16.0, 19.2, 1.6, 0.8, 0.8, "fur2", parent="head"))
    d(P("lipR", 1.8, 16.0, 19.2, 1.6, 0.8, 0.8, "fur2", parent="head"))
    d(P("jaw", 0, 15.0, 15.2, 4.6, 1.4, 5, "cream", parent="head", role="jaw"))
    d(P("tongue", 0, 13.8, 17.2, 2.4, 1, 3.6, "tongue", parent="jaw", role="bob", phase=0.3))
    d(P("tongueTip", 0, 13.0, 19.2, 2, 1.4, 1.4, "tongue", parent="tongue", role="bob", phase=0.5))
    d(P("blaze", 0, 20.2, 13.8, 1.6, 4, 1, "cream", parent="head"))                  # the white stripe down the face
    d(P("forelock", 0, 23.8, 11.8, 4.4, 1.4, 3.6, "fur2", parent="head"))
    for s, n in ((-1, "L"), (1, "R")):
        # floppy ears that flap a little when he moves
        d(P(f"ear{n}", s * 5.3, 23.4, 10.2, 2, 7, 4.6, "fur2", parent="head", off=(-1, -6.4, -2.3), rot=(0, 0, s * 8), role="sway", phase=0.6 if s < 0 else 1.8))
        d(P(f"earTip{n}", s * 5.6, 17.0, 10.4, 2, 2, 3.8, "fur", parent=f"ear{n}", off=(-1, -1.6, -1.9), rot=(0, 0, s * 8)))
        d(P(f"cheek{n}", s * 4.4, 16.0, 13.4, 1.4, 3.2, 3.6, "fur", parent="head"))
        d(P(f"brow{n}", s * 2.2, 21.4, 14.6, 2.4, 0.9, 1, "browTan", parent="head", rot=(0, 0, s * -12)))
        d(P(f"e_ball{n}", s * 2.7, 18.6, 14.4, 2.8, 2.8, 1, "eyeWhite", parent="head", off=(-1.4, 0, 0)))
        d(P(f"e_pupil{n}", s * 2.7, 18.6, 14.9, 2.2, 2.4, 1, "eye", parent="head", off=(-1.1, 0, 0)))
        d(P(f"e_shine{n}", s * 3.2, 20.2, 15.2, 0.9, 0.9, 0.6, "boneWhite", parent="head"))
        d(P(f"whiskerDots{n}", s * 2.6, 17.4, 19.0, 0.7, 0.7, 0.5, "fur2", parent="head"))
    # ---- plumed tail, wagging ----
    thetas = (-80, -55, -35, -18, -4)
    x, y, z = 0, 13.5, -8.2; prev = "body"
    for i, th in enumerate(thetas):
        w = 3.0 - i * 0.1
        d(P(f"tail{i}", x, y, z, w + (1 if i else 0), 3.6, w + (1 if i else 0), "fur" if i % 2 == 0 else "fur2", parent=prev, role="wave", phase=i * 0.45,
            off=(-(w + (1 if i else 0)) / 2, 0, -(w + (1 if i else 0)) / 2), rot=(th, 0, 0)))
        a = math.radians(th); y += 3.3 * math.cos(a); z += 3.3 * math.sin(a); prev = f"tail{i}"
    d(P("tailTip", x, y, z, 3.4, 3.4, 3.4, "cream", parent=prev, role="wave", phase=2.4, off=(-1.7, 0, -1.7)))
    # ---- three toys orbiting him ----
    d(P("toys", 0, 24, 0, 1, 1, 1, "ball", role="orbit", phase=0.0))
    d(P("ball", 12, 22.0, 0, 3, 3, 3, "ball", parent="toys", off=(-1.5, 0, -1.5), role="bob", phase=0.2))
    d(P("ballStripe", 12, 23.2, 0, 3.4, 0.6, 3.4, "boneWhite", parent="ball", off=(-1.7, 0, -1.7)))
    d(P("boneMid", -6, 26, -10.4, 1.4, 1.4, 5, "boneWhite", parent="toys", off=(-.7, 0, -2.5)))
    d(P("boneEndA", -6, 25.4, -13, 2.6, 2.6, 1.6, "boneWhite", parent="toys", off=(-1.3, 0, -.8)))
    d(P("boneEndB", -6, 25.4, -8, 2.6, 2.6, 1.6, "boneWhite", parent="toys", off=(-1.3, 0, -.8)))
    d(P("stick", -4, 20.0, 11, 1.4, 1.4, 7, "stick", parent="toys", off=(-.7, 0, -3.5), rot=(0, 24, 0)))
    d(P("stickTwig", -3, 20.6, 13, 1, 1, 3, "stick", parent="stick", off=(-.5, 0, 0), rot=(0, 24, 0)))
    # ---- warm paw-print rune circle on the ground ----
    d(P("runes", 0, 0.3, 0, 1, 1, 1, "rune", role="spin", phase=0.0))
    for k in range(12):
        a = math.radians(k * 30.0); r = 12
        d(P(f"pad{k}", r * math.cos(a), 0.3, r * math.sin(a), 2.4, 0.4, 2.4, "rune" if k % 2 else "rune2", parent="runes", off=(-1.2, 0, -1.2), feat=("glow",)))
        d(P(f"padToe{k}", r * math.cos(a), 0.3, r * math.sin(a) + 2.2, 1, 0.4, 1, "rune2" if k % 2 else "rune", parent="runes", off=(-.5, 0, 0), feat=("glow",)))
    DT.fix(D)
    species("biscuit", 256, 241,
            dict(fur="#dca64d", fur2="#b9822f", cream="#f6e7c4", nose="#1b1517", tongue="#ff8fa3", collar="#c4262d", gold="#ffc93c", boneWhite="#fbf3df",
                 eye="#4a2810", eyeWhite="#fff7e8", browTan="#8a5a24", ball="#c9f03a", stick="#8a5a2b", rune="#ffd77a", rune2="#ffb347",
                 skin="#dca64d", accent="#ffc93c", glow="#ffe9b0", bone="#fbf3df", spot="#f6e7c4"), D,
            shiny_override=dict(fur="#5c3b27", fur2="#3f2619", cream="#e8d6bb", nose="#0c0a0b", collar="#2c7bd6", gold="#8fe3ff", browTan="#c79b6b",
                                ball="#ff7ad9", stick="#6a7a8c", rune="#8fe3ff", rune2="#7a9bff", skin="#5c3b27", accent="#8fe3ff", glow="#d8fbff"))
