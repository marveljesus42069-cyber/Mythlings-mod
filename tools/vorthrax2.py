"""VORTHRAX v2 (SHADE) - colossal void kaiju: an upright, digitigrade tyrant of bruised violet hide and near-black armour, riven with glowing void cracks,
a towering spine of violet crystals, an enormous elongated skull with a crown of swept crystal horns, a chest core, two huge clawed arms and a long heavy
crystal-ridged tail. Mega adds a second pair of arms, crystal blade-wings, pauldrons and a club tail; MAX adds a halo wheel, a giant crystal spine, shoulder cannons.
Same DSL as mythics.py (x sideways, y UP, z FORWARD)."""
import math

SIDES = ((-1, "L"), (1, "R"))
PAL = dict(skin="#3c3250", skin2="#52416b", plate="#1d1828", plate2="#2f2640", bone="#e4dcee", crystal="#a24bff", crystal2="#d79bff", glow="#c070ff",
           eye="#fff0a0", accent="#a24bff", spot="#6a5a90", belly="#52416b", band="#100c16", black="#06040a")
SHINY = dict(skin="#3a5240", skin2="#4f7458", plate="#1c2a20", plate2="#2c4232", bone="#f4f4d8", crystal="#ff7a2a", crystal2="#ffc06a", glow="#ff9a3a",
             eye="#9affb0", accent="#ff7a2a", spot="#8ab07a", belly="#4f7458", band="#101c14", black="#06100a")
TP = []


def build(P, L, species, kind, M):
    chain = M.chain
    D = []; d = D.append
    mg = kind in ("mega", "max"); mx = kind == "max"

    def limb(t, s, x, z, top, w, segs, role, claws=None, hand=None, glowseg=False):
        yy, zz, par = top, z, None
        for i, (ln, rot, col) in enumerate(segs):
            nm_ = (("thigh", "shin", "meta") if hand is None else ("uarm", "farm", "wrist"))[i] + t; ww = max(5, w - i * 3)
            d(L(nm_, x, round(yy, 1), round(zz, 1), ww, ln, ww + (2 if i == 0 else 0), col, role=role if i == 0 else None, parent=par, rot=(rot, 0, 0), feat=("veins", "spots") if i == 0 else ("spots",)))
            r = math.radians(rot); yy -= ln * math.cos(r); zz += ln * math.sin(r); par = nm_
        return yy, zz, par
    # ---- legs: thick digitigrade, three bent segments, spread clawed feet
    for n, role in (("L", "legA"), ("R", "legB")):
        s = -1 if n == "L" else 1
        yy, zz, par = limb(n, s, s * 15, -6, 66, 20, [(28, 30, "skin"), (26, -34, "skin2"), (15, 20, "skin")], role)
        d(P(f"foot{n}", s * 15, 0, zz + 3, 16, 6, 26, "plate2", parent=par, off=(-8, 0, -11)))
        for k in (-6, 0, 6): d(P(f"toeClaw{n}{int(k)}", s * 15 + k, 0, zz + 17, 4, 5, 10, "bone", parent=f"foot{n}", off=(-2, 0, 0), rot=(-6, 0, 0)))
        d(P(f"kneePlate{n}", s * 15, 40, 8, 12, 12, 6, "plate", parent=f"thigh{n}", off=(-6, 0, 0), feat=("bands",)))
        d(P(f"kneeSpike{n}", s * 21, 44, 8, 4, 14, 4, "crystal", parent=f"thigh{n}", off=(-2, 0, -2), rot=(-35, 0, s * 25), feat=("glow",)))
        d(P(f"thighPlate{n}", s * 25, 54, -6, 3, 22, 18, "plate2", parent=f"thigh{n}", feat=("bands", "spots")))
        d(P(f"crack{n}T", s * 25.6, 58, -6, 1, 16, 2, "glow", parent=f"thigh{n}", feat=("glow",)))
    # ---- body: tall chest, deep ribcage, armoured belly, plated pelvis
    d(P("torso", 0, 62, 4, 36, 34, 28, "skin2", feat=("spots", "veins")))
    d(P("pelvis", 0, 56, -8, 30, 22, 26, "skin", parent="torso", feat=("spots",)))
    d(P("chestPlate", 0, 66, 18.5, 28, 24, 3, "plate", parent="torso", feat=("bands",)))
    d(P("core", 0, 82, 21, 12, 12, 2, "glow", parent="torso", role="pulse", feat=("glowface",)))
    for i in range(4): d(P(f"coreRay{i}", 0, 88, 22, 2, 20 - i * 3, 1, "glow", parent="torso", off=(-1, -10 + i, 0), rot=(0, 0, i * 45), feat=("glowface",)))
    for i in range(5):                                                                                       # overlapping belly plates
        d(P(f"belly{i}", 0, 36 + i * 6, 18.4, 26 - i * 2, 4, 3, "plate2" if i % 2 else "plate", parent="torso", off=(-(26 - i * 2) / 2, 0, 0), feat=("bands",)))
    for s, n in SIDES:
        for i in range(5):                                                                                   # armour scutes down the flanks
            d(P(f"scute{n}{i}", s * 18.4, 70 + (i % 3) * 8 - 4, 14 - i * 6, 3, 8, 8, "plate" if i % 2 == 0 else "plate2", parent="torso", feat=("spots",)))
        d(P(f"crack{n}A", s * 18.2, 72, 0, 1, 18, 2, "glow", parent="torso", rot=(0, 0, s * 10), feat=("glow",)))   # glowing void cracks across the hide
        d(P(f"crack{n}B", s * 18.2, 80, -6, 1, 12, 2, "glow", parent="torso", rot=(0, 0, s * -18), feat=("glow",)))
        d(P(f"crack{n}C", s * 15, 54, -18, 1, 14, 2, "glow", parent="pelvis", feat=("glow",)))
    # ---- arms: huge, clawed
    for n, role in (("L", "legB"), ("R", "legA")):
        s = -1 if n == "L" else 1
        d(P(f"shoulder{n}", s * 22, 90, 8, 16, 16, 16, "plate", parent="torso", feat=("spots", "bands")))
        d(P(f"shoulderCrys{n}", s * 26, 106, 8, 5, 16, 5, "crystal", parent="torso", off=(-2.5, 0, -2.5), rot=(0, 0, s * 28), feat=("glow",)))
        yy, zz, par = limb(n, s, s * 24, 8, 90, 13, [(22, -20, "skin2"), (20, 52, "skin")], role, hand=True)
        d(P(f"hand{n}", s * 24, round(yy, 1) - 2, zz, 12, 9, 10, "skin2", parent=par, off=(-6, 0, -5), rot=(30, 0, 0)))
        for k in (-4, 0, 4): d(P(f"fclaw{n}{int(k)}", s * 24 + k, round(yy, 1) - 4, zz + 5, 3, 3, 14, "bone", parent=par, off=(-1.5, 0, 0), rot=(40, 0, 0)))
    # ---- neck and the great elongated skull
    nend, nprev = chain(d, P, "neck", (0, 92, 14), [36, 46, 60], 12, 20, 15, ("skin", "skin2"), "torso", role="wave", phase0=.3, feat=("veins", "spots"))
    hx, hy, hz = nend
    d(P("skull", 0, hy - 3, hz - 4, 16, 13, 34, "skin2", parent=nprev, role="head", off=(-8, 0, -6), feat=("veins",)))
    d(P("cranium", 0, hy + 7, hz - 6, 14, 10, 20, "skin", parent="skull", off=(-7, 0, -4), rot=(12, 0, 0)))
    d(P("snoutTip", 0, hy - 3, hz + 30, 12, 9, 12, "skin", parent="skull", off=(-6, 0, 0)))
    d(P("nostrils", 0, hy + 6, hz + 40, 8, 2, 2, "black", parent="skull", off=(-4, 0, 0)))
    d(P("jaw", 0, hy - 3, hz + 16, 14, 7, 30, "skin2", parent="skull", off=(-7, -7, -4), rot=(-20, 0, 0)))
    d(P("chin", 0, hy - 6, hz + 40, 10, 4, 6, "plate", parent="jaw", off=(-5, -6, 0), rot=(-20, 0, 0)))
    d(P("maw", 0, hy - 3, hz + 16, 10, 2, 24, "glow", parent="skull", off=(-5, -2, -2), feat=("glow",)))
    for i in range(9):
        for s, n in SIDES:
            big = i in (0, 4)
            d(P(f"tooth{n}{i}", s * 6.5, hy - 3, hz + 6 + i * 3.6, 2 if big else 1, 8 if big else 5, 2 if big else 1, "bone", parent="skull", off=(-.5, -(8 if big else 5), -.5)))
            d(P(f"ltooth{n}{i}", s * 6, hy - 3, hz + 18 + i * 2.9, 1, 5, 1, "bone", parent="jaw", off=(-.5, 0, -.5)))
    for s, n in SIDES:
        d(P(f"cheek{n}", s * 8.4, hy - 2, hz + 4, 3, 10, 14, "plate", parent="skull", off=(-1.5, 0, 0), feat=("bands",)))
        d(P(f"brow{n}", s * 7.4, hy + 8, hz + 12, 4, 3, 16, "plate", parent="skull", off=(-2, 0, -4)))
        d(P(f"e_ball{n}", s * 8.4, hy + 3.5, hz + 14, 1, 7, 9, "eye", parent="skull", off=(-.5, 0, -4.5), feat=("glowface", "glow")))
        d(P(f"e_pupil{n}", s * 9, hy + 4.5, hz + 14, 1, 5, 2, "black", parent="skull", off=(-.5, 0, -1)))
        chain(d, P, f"horn{n}", (s * 6, hy + 10, hz - 6), [-28, -48, -68, -84], 9, 6, 2, ("crystal", "crystal2"), "skull", role=None, roll=s * 16, glow_from=0, glow_col="crystal")
        for k in range(4):
            d(P(f"mandible{n}{k}", s * (4 + k * 1.5), hy - 8, hz + 40 - k * 4, 2, 2, 12, "bone", parent="jaw", off=(-1, 0, 0), rot=(0, s * (12 + k * 8), 0)))     # the alien half of the jaw
    for i in range(6):                                                                                       # crown of crystal blades down the skull
        d(P(f"crest{i}", 0, hy + 12 - i * .5, hz - 8 + i * 4, 3, 14 - i * 2, 3, "crystal" if i % 2 == 0 else "crystal2", parent="skull", off=(-1.5, 0, -1.5), rot=(-20, 0, 0), feat=("glow",)))
    for i in range(10):
        d(P(f"tendril{i}", (i - 4.5) * 1.5, hy - 14, hz + 24 - (i % 3) * 3, 1, 8 + i % 4, 1, "plate2", parent="jaw", role="wave", phase=i * .3, off=(-.5, -10, 0)))
    # ---- dorsal crystal ridge: towering at the shoulders, tapering down the tail
    for i in range(11):
        z = 16 - i * 7; y = 97 - i * 2.4 if i < 5 else 86 - (i - 4) * 3.2
        h = 20 + 10 * math.sin(min(i, 6) / 6 * math.pi) if i < 8 else 12
        d(P(f"crys{i}", 0, y, z, 6, h, 6, "crystal", parent="torso", role="sway", phase=i * .35, off=(-3, 0, -3), rot=(-12, 0, 0), feat=("glow",)))
        for s in (-1, 1): d(P(f"crysSide{i}{'L' if s < 0 else 'R'}", s * 6, y - 2, z + 1, 3, h * .55, 3, "crystal2", parent="torso", role="sway", phase=i * .35 + .2, off=(-1.5, 0, -1.5), rot=(-12, 0, s * 20), feat=("glow",)))
    # ---- long heavy tail, thick as a hull, ending in a crystal blade fan
    thetas = [-100, -98, -95, -92, -90, -88, -85, -82, -80, -78]
    x, y, z = 0.0, 56.0, -20.0; prev = "pelvis"; seg = 13; TP.clear()
    for i, th in enumerate(thetas):
        w = 26 - i * 2.1
        d(P(f"tail{i}", x, y, z, w, seg + 1, w, "skin" if i % 2 == 0 else "skin2", parent=prev, role="wave", phase=i * .5, off=(-w / 2, 0, -w / 2), rot=(th, 0, 0), feat=("spots",) if i < 6 else ()))
        d(P(f"tailPlate{i}", x, y + w * .9, z, w * .6 + 2, 3, 10, "plate" if i % 2 else "plate2", parent=f"tail{i}", off=(-(w * .6 + 2) / 2, 0, -5), rot=(th - 6, 0, 0), feat=("bands",)))
        if i % 2 == 0: d(P(f"tcrys{i}", x, y + w * 1.0, z - 2, 5, 14 - i, 5, "crystal", parent=f"tail{i}", role="wave", phase=i * .5, off=(-2.5, 0, -2.5), rot=(th - 12, 0, 0), feat=("glow",)))
        TP.append((x, y, z, th)); a = math.radians(th); y += seg * math.cos(a); z += seg * math.sin(a); prev = f"tail{i}"
    TP.append((x, y, z, thetas[-1]))
    for k in (-1, 0, 1):
        d(P(f"tailBlade{k}", x, y, z, 3, 26 - abs(k) * 6, 8, "crystal2" if k else "crystal", parent=prev, role="wave", phase=5.2, off=(-1.5, 0, -4), rot=(-90 + k * 14, 0, k * 8), feat=("glow",)))
    return D


def mega(kind, d, P, L, M):
    mx = kind == "max"; ring = M.DT.ring
    for s, n in SIDES:
        role = "legB" if s < 0 else "legA"                                                                   # the alien's second pair of arms
        d(L(f"m_uarm{n}", s * 17, 74, 14, 8, 15, 8, "skin2", role=role, feat=("veins",)))
        d(L(f"m_farm{n}", s * 17, 59, 18, 7, 15, 7, "skin", parent=f"m_uarm{n}", role="kneeB" if s < 0 else "kneeA", feat=("veins",)))
        d(P(f"m_hand{n}", s * 17, 44, 22, 8, 6, 7, "skin2", parent=f"m_uarm{n}", off=(-4, 0, -3)))
        for k in (-2, 0, 2): d(P(f"m_claw{n}{k}", s * 17 + k, 43, 26, 1, 2, 9, "bone", parent=f"m_uarm{n}", off=(-.5, 0, 0)))
        d(P(f"m_pauldron{n}", s * 28, 98, 8, 14, 10, 18, "plate2", parent="torso", off=(-7, 0, -9), feat=("bands", "glow")))
        for i in range(6):                                                                                   # crystal wings: fans of blades from the shoulder blades
            ln = 36 - i * 4
            d(P(f"m_cwing{n}{i}", s * 10, 96 - i * 4, -2, 3, ln, 2, "crystal" if i % 2 == 0 else "crystal2", parent="torso", role="wingTipL" if s < 0 else "wingTipR", phase=i * .1,
                off=(-1.5, 0, -1) if True else None, rot=(-18 - i * 3, 0, s * (36 + i * 9)), feat=("glow",)))
    for i in range(4): d(P(f"m_chestCage{i}", 0, 68 + i * 6, 20.2, 22, 1, 2, "plate", parent="torso", off=(-11, 0, 0), feat=("bands",)))
    d(P("m_coreBig", 0, 76, 20.8, 18, 18, 1, "glow", parent="torso", off=(-9, 0, 0), feat=("glowface",), role="pulse"))
    bx, by, bz, bt = TP[-1]
    d(P("m_clubTail", bx, by, bz, 16, 16, 20, "plate", parent="tail9", role="wave", phase=6, off=(-8, -2, -10), feat=("bands", "spots")))
    for i in range(5): d(P(f"m_clubSpike{i}", bx + (i - 2) * 5, by + 12, bz, 3, 10, 3, "crystal", parent="tail9", role="wave", phase=6, off=(-1.5, 0, -1.5), feat=("glow",)))
    if mx:
        ring(d, P, "halo", "crystal", "crystal2", 26, 0, 132, 24, 14, 5, 5, 3, spoke=12)
        for i in range(9):                                                                                   # a spine of giant crystals
            d(P(f"m_giant{i}", 0, 100 - i * 3, 14 - i * 8, 8, 26 - i * 2, 8, "crystal2" if i % 2 else "crystal", parent="torso", role="sway", phase=i * .3, off=(-4, 0, -4), rot=(-8, 0, 0), feat=("glow",)))
        d(P("m_thirdEye", 0, 125, 50, 6, 6, 1, "eye", parent="skull", off=(-3, 0, 0), feat=("glowface",), role="pulse"))
        for s, n in SIDES:
            d(P(f"m_cannon{n}", s * 34, 106, 8, 7, 7, 20, "plate", parent="torso", off=(-3.5, 0, -2), feat=("bands",)))
            d(P(f"m_cannonGlow{n}", s * 34, 107, 28, 5, 5, 2, "glow", parent="torso", off=(-2.5, 0, 0), feat=("glow",), role="pulse"))
