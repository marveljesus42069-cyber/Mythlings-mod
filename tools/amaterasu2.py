"""AMATERASU v2 (RADIANT) - dark kitsune + celestial lion + griffin.  A tall, proud, lion-fox: black fur with violet markings, a great white mane and ruff,
a gold circlet and horns, tall fox ears, a long fox muzzle, golden griffin wings, a halo of rays behind the head, and NINE great tails that rise from the
rump and fan up and back like a peacock's train.  Mega adds three tails, a second pair of wings, sun-disc armour; MAX adds a vertical sun wheel, more tails and six wings.
Same DSL as mythics.py (x sideways, y UP, z FORWARD)."""
import math

SIDES = ((-1, "L"), (1, "R"))
PAL = dict(fur="#14111c", white="#f4f0ff", gold="#f2b94a", gold2="#d4922a", violet="#8f4bff", eye="#ffe27a", black="#0a0810", glow="#b58cff",
           accent="#f2b94a", spot="#5a4a78", belly="#f4f0ff", band="#2a2236")
SHINY = dict(fur="#f4f0ff", white="#14111c", gold="#9ad8ff", gold2="#5a9ad0", violet="#ff4bb0", eye="#9affe0", black="#14111c", glow="#ff8cd8", accent="#9ad8ff",
             spot="#a08ab8", belly="#14111c", band="#d8d0e8")
TP = []


def build(P, L, species, kind, M):
    chain = M.chain; DT = M.DT
    D = []; d = D.append
    mg = kind in ("mega", "max"); mx = kind == "max"

    # ---- legs: lithe, digitigrade lion legs with white socks and gold anklets
    def leg(t, s, x, z, top, w, segs, role):
        yy, zz, par = top, z, None
        for i, (ln, rot, col) in enumerate(segs):
            nm_ = ("thigh" if i == 0 else "shin" if i == 1 else "meta") + t; ww = max(4, w - i * 1.5)
            d(L(nm_, x, round(yy, 1), round(zz, 1), ww, ln, ww + (1 if i == 0 else 0), col, role=role if i == 0 else None, parent=par, rot=(rot, 0, 0), feat=("veins",) if i == 0 else ()))
            r = math.radians(rot); yy -= ln * math.cos(r); zz += ln * math.sin(r); par = nm_
        d(P(f"paw{t}", x, 0, round(zz, 1) + 1, w + 1, 4, 10, "white", parent=par, off=(-(w + 1) / 2, 0, -5)))
        d(P(f"anklet{t}", x, round(yy + 7, 1), round(zz, 1), w + 1, 2, w + 1, "gold", parent=par, off=(-(w + 1) / 2, 0, -(w + 1) / 2), feat=("glow",)))
        for k in (-2, 0, 2): d(P(f"claw{t}{k}", x + k, 0, round(zz, 1) + 6, 1, 2, 5, "gold", parent=f"paw{t}", off=(-.5, 0, 0)))
    for z, front, sides in ((15, True, (("L", "legA"), ("R", "legB"))), (-15, False, (("L", "legB"), ("R", "legA")))):
        for n, role in sides:
            s = -1 if n == "L" else 1; t = f"{'F' if front else 'B'}{n}"
            if front: leg(t, s, s * 8, z, 42, 7, [(16, -18, "fur"), (16, 24, "fur"), (12, -4, "white")], role)
            else: leg(t, s, s * 8.5, z, 46, 8, [(18, 34, "fur"), (18, -32, "fur"), (12, 18, "white")], role)
    # ---- body: a sleek, deep-chested lion-fox
    d(P("body", 0, 38, 12, 16, 18, 17, "fur", feat=("veins",)))
    d(P("waist", 0, 39, -1, 12, 15, 14, "fur", parent="body", feat=("veins",)))
    d(P("hips", 0, 38, -14, 15, 17, 15, "fur", parent="body", feat=("veins",)))
    d(P("belly", 0, 37, -1, 9, 3, 34, "white", parent="body"))
    d(P("chestFur", 0, 38, 20.5, 12, 14, 4, "white", parent="body", feat=("glow",)))
    d(P("breastGem", 0, 46, 23, 4, 4, 1, "violet", parent="body", role="pulse", feat=("glow",)))
    for i in range(8):                                                                                       # a flowing white ribbon-mane down the spine
        d(P(f"ribbon{i}", 0, 55 - (i > 4) * 0 + (0 if i < 2 else -i * .3), 22 - i * 5, 6 - (i % 2), 5, 6, "white" if i % 2 else "gold", parent="body", role="sway", phase=i * .3, off=(-3, 0, -3), feat=("glow",) if i % 2 == 0 else ()))
    for s, n in SIDES:
        d(P(f"shoulder{n}", s * 9.5, 54, 18, 5, 4, 8, "gold", parent="body", off=(-2.5, 0, -4), feat=("glow", "bands")))
        d(P(f"flankMark{n}", s * 8.2, 44, 0, 1, 8, 12, "violet", parent="body", feat=("glow",)))                   # the dark kitsune's glowing flank markings
        d(P(f"hipMark{n}", s * 7.8, 44, -14, 1, 8, 8, "violet", parent="body", feat=("glow",)))
    # ---- neck and mane: a proud upright neck wrapped in layered white ruff
    nend, nprev = chain(d, P, "neck", (0, 50, 19), [22, 16, 8], 8, 9, 8, ("fur", "white"), "body", role="wave", phase0=.3, feat=("veins",))
    for i, (yy, w, h, zz) in enumerate(((52, 19, 6, 17), (56, 17, 6, 19), (60, 15, 6, 21), (64, 13, 5, 23))):
        d(P(f"mane{i}", 0, yy, zz, w, h, 9 - i, "white" if i % 2 == 0 else "fur", parent="body", role="sway", phase=i * .4, off=(-w / 2, 0, -4), rot=(-10, 0, 0)))
    d(P("collar", 0, 55, 22, 11, 3, 11, "gold", parent="body", off=(-5.5, 0, -5.5), feat=("glow", "bands")))
    # ---- head: tall fox ears, long muzzle, gold circlet and swept horns
    hx, hy, hz = nend[0], nend[1] - 2, nend[2] - 1
    d(P("skull", 0, hy, hz, 14, 12, 13, "fur", parent=nprev, role="head", off=(-7, 0, -5), feat=("veins",)))
    d(P("snout", 0, hy, hz + 8, 8, 7, 13, "white", parent="skull", off=(-4, 0, 0)))
    d(P("nose", 0, hy + 4, hz + 21, 4, 3, 3, "black", parent="skull", off=(-2, 0, 0)))
    d(P("jaw", 0, hy, hz + 6, 7, 3, 13, "white", parent="skull", off=(-3.5, -3, 0), rot=(-9, 0, 0)))
    d(P("circlet", 0, hy + 10, hz + 1, 15, 2, 14, "gold", parent="skull", off=(-7.5, 0, -6), feat=("glow", "bands")))
    d(P("crest", 0, hy + 12, hz + 6, 4, 4, 4, "violet", parent="skull", off=(-2, 0, 0), feat=("glow",)))
    for s, n in SIDES:
        d(P(f"ear{n}", s * 5.5, hy + 11, hz - 3, 6, 17, 4, "fur", parent="skull", role="sway", phase=s, off=(-3, 0, -2), rot=(-8, 0, s * 12)))
        d(P(f"earIn{n}", s * 5.5, hy + 11, hz - 1, 3, 12, 1, "violet", parent="skull", off=(-1.5, 0, 0), rot=(-8, 0, s * 12), feat=("glow",)))
        d(P(f"earTip{n}", s * 9.2, hy + 26.5, hz - 5, 3, 4, 3, "gold", parent="skull", off=(-1.5, 0, -1.5), rot=(-8, 0, s * 12), feat=("glow",)))
        d(P(f"cheekFur{n}", s * 7.5, hy + 2, hz + 3, 5, 7, 7, "white", parent="skull", role="sway", phase=s, off=(-2.5, 0, -3.5), rot=(0, 0, s * 25)))
        d(P(f"whisker{n}", s * 4, hy + 3, hz + 12, 11, 1, 1, "gold", parent="skull", role="sway", phase=s + 1, off=(0 if s > 0 else -11, 0, 0), rot=(0, s * 20, 0), feat=("glow",)))
        d(P(f"mark{n}", s * 6.5, hy + 3, hz + 8.2, 2, 6, 1, "violet", parent="skull", off=(-1, 0, 0), feat=("glow",)))      # face-paint
        d(P(f"e_ball{n}", s * 5.2, hy + 7, hz + 8.3, 6, 5, 1, "eye", parent="skull", off=(-3, 0, 0), feat=("glowface", "glow")))
        d(P(f"e_pupil{n}", s * 5.2, hy + 7.5, hz + 8.9, 2, 4, 1, "black", parent="skull", off=(-1, 0, 0)))
        chain(d, P, f"horn{n}", (s * 5, hy + 11, hz), [-35, -55, -75], 6, 3, 2, ("gold",), "skull", role=None, roll=s * 12, glow_from=1, glow_col="gold")
        for i in range(3): d(P(f"fang{n}{i}", s * 3, hy, hz + 11 + i * 3, 1, 3, 1, "white", parent="skull", off=(-.5, -3, -.5)))
    # ---- halo: a ring of golden beads and rays behind the head
    d(P("halo", 0, hy + 14, hz - 8, 2, 2, 2, "gold", role="orbit"))
    for i in range(12):
        a = math.radians(i * 30)
        d(P(f"haloBead{i}", 13 * math.cos(a), hy + 14 + 13 * math.sin(a), hz - 8, 3, 3, 3, "gold" if i % 2 == 0 else "violet", parent="halo", off=(-1.5, -1.5, -1.5), feat=("glow",)))
    for i in range(9):
        a = math.radians(i * 40 + 10)
        d(P(f"haloRay{i}", 17 * math.cos(a), hy + 14 + 17 * math.sin(a), hz - 8, 2, 9, 2, "gold" if i % 2 else "violet", parent="halo", off=(-1, 0, -1), rot=(0, 0, math.degrees(a) - 90), feat=("glow",)))
    # ---- griffin wings: golden feather rows from broad shoulders
    reach = 20 if not mg else 24
    for s, n, role in ((-1, "L", "wingL"), (1, "R", "wingR")):
        bx = s * 9; by = 54; bz = 8
        d(P(f"wingBase{n}", bx, by, bz, 6, 6, 6, "gold", role=role, off=(-3, -3, -3), feat=("glow",)))
        d(P(f"wingArm{n}", bx, by + 1, bz, reach, 5, 5, "white", parent=f"wingBase{n}", role=role, off=(0, -2.5, -2.5) if s > 0 else (-reach, -2.5, -2.5), feat=("veins",)))
        wx = s * (9 + reach - 1)
        d(P(f"wingFore{n}", wx, by + 1, bz, 6, 6, 6, "gold", parent=f"wingBase{n}", role=role, off=(-3, -3, -3), feat=("glow", "bands")))
        rows = ((56, 0.0, "gold"), (48, 1.4, "white"), (38, 2.8, "gold2")) if not mg else ((70, 0.0, "gold"), (60, 1.4, "white"), (48, 2.8, "gold2"), (36, 4.2, "white"))
        for r_, (ln0, dy, col) in enumerate(rows):
            for k in range(8):
                ln = ln0 - k * 3 - (k % 2) * 2
                d(P(f"feather{n}{r_}{k}", wx, by + 1 - dy - k * .4, bz, ln, 2, 8, col if k % 2 == 0 else ("white" if col == "gold" else "gold"), parent=f"wingBase{n}", role=role,
                    phase=.08 + k * .05 + r_ * .02, off=(0, -1, -4) if s > 0 else (-ln, -1, -4), rot=(0, s * (k * 9 - 6 + r_ * 2), -s * (k * 1.4 + r_ * 2)), feat=("veins", "stripes")))
        d(P(f"wingGlow{n}", wx + s * 12, by, bz - 2, 3, 1, 16, "violet", parent=f"wingBase{n}", role=role, off=(-1.5, -.5, -8), feat=("glow",)))
    # ---- nine great tails: they rise from the rump and fan up and back like a peacock's train
    ntails = 9 + (3 if kind == "mega" else 7 if mx else 0)
    TP.clear()
    for k in range(ntails):
        f = (k - (ntails - 1) / 2) / ((ntails - 1) / 2)                       # -1 .. 1 across the fan
        a = f * 62.0                                                           # sideways spread (deg)
        lift = 1 - abs(f) * .45                                                # centre tails stand tallest
        thetas = [-62 - (1 - lift) * 14, -44 - (1 - lift) * 10, -26, -10, 6, 20]
        seg = 11 if k % 2 == 0 else 9.5
        end, prev = chain(d, P, f"tail{k}_", (0, 50, -21), thetas, seg, 9, 3, ("fur", "white", "fur"), "hips", role="tail", phase0=k * .35, roll=a, feat=("veins",))
        ex, ey, ez = end
        d(P(f"tailTip{k}", ex, ey - 1, ez, 5, 9, 5, "violet" if k % 2 == 0 else "gold", parent=prev, role="tail", phase=k * .35 + 3, off=(-2.5, 0, -2.5), rot=(10, 0, a), feat=("glow",)))
        d(P(f"tailRing{k}", ex, ey - 12, ez, 7, 2, 7, "gold", parent=prev, role="tail", phase=k * .35 + 2, off=(-3.5, 0, -3.5), rot=(10, 0, a), feat=("glow",)))
        TP.append(end)
    d(P("tailBase", 0, 48, -20, 14, 6, 10, "white", parent="hips", off=(-7, 0, -5), feat=("glow", "bands")))
    # ---- orbiting orbs of light
    d(P("orbs", 0, 60, 0, 1, 1, 1, "gold", role="orbit", phase=2))
    for i in range(5):
        a = math.radians(i * 72)
        d(P(f"orb{i}", 28 * math.cos(a), 56 + (i % 2) * 8, 28 * math.sin(a), 3, 3, 3, "violet" if i % 2 else "gold", parent="orbs", off=(-1.5, -1.5, -1.5), feat=("glow",)))
    return D


def mega(kind, d, P, L, M):
    mx = kind == "max"; ring = M.DT.ring
    d(P("m_breast", 0, 44, 21.5, 14, 11, 2, "gold", parent="body", feat=("glow", "bands")))
    d(P("m_breastDisc", 0, 46, 22.8, 8, 8, 1, "violet", parent="body", role="pulse", feat=("glow",)))
    for s, n in SIDES:
        d(P(f"m_pauldron{n}", s * 12, 53, 18, 6, 6, 10, "gold", parent="body", off=(-3, 0, -5), feat=("glow", "bands")))
        d(P(f"m_gauntlet{n}", s * 8, 22, 15, 7, 6, 8, "gold", parent="body", off=(-3.5, 0, -4), feat=("glow", "bands")))
        d(P(f"m_mask{n}", s * 4.4, 66, 33, 4, 7, 1, "gold", parent="skull", feat=("glow", "bands")))
        d(P(f"m_plume{n}", s * 6, 72, 26, 2, 16, 3, "white", parent="skull", role="flame", phase=s, off=(-1, 0, -1.5), rot=(-35, 0, s * 18), feat=("glow",)))
        bx = s * 9; role = "wingL" if s < 0 else "wingR"                   # a second, smaller pair of wings below the first
        d(P(f"m_wing2Base{n}", bx, 46, 0, 4, 4, 4, "gold", role=role, phase=.5, off=(-2, -2, -2)))
        for k in range(5):
            ln = 38 - k * 4
            d(P(f"m_wing2Feather{n}{k}", bx, 46 - k * .5, 0, ln, 2, 7, "white" if k % 2 == 0 else "gold2", parent=f"m_wing2Base{n}", role="wingTipL" if s < 0 else "wingTipR", phase=.5 + k * .05,
                off=(0, -1, -3.5) if s > 0 else (-ln, -1, -3.5), rot=(0, s * (k * 8 - 4), -s * (k * 1.4 + 3)), feat=("veins", "stripes")))
    ring(d, P, "sun", "gold", "violet", 22, 0, 84, -16, 16, 4, 4, 2, spoke=9)
    if mx:
        ring(d, P, "disc2", "violet", "gold", 34, 0, 84, -22, 20, 4, 4, 2, spoke=0)
        for pair in range(2):                                              # MAX: six wings in all
            for s, n in SIDES:
                bx = s * 8; role = "wingL" if s < 0 else "wingR"; y = 58 + pair * 7
                d(P(f"m_wing{pair + 3}Base{n}", bx, y, -2 - pair * 4, 4, 4, 4, "gold", role=role, phase=.8 + pair * .3, off=(-2, -2, -2)))
                for k in range(5):
                    ln = 46 - pair * 8 - k * 4
                    d(P(f"m_wing{pair + 3}Feather{n}{k}", bx, y - k * .5, -2 - pair * 4, ln, 2, 7, "gold" if k % 2 == 0 else "white", parent=f"m_wing{pair + 3}Base{n}", role="wingTipL" if s < 0 else "wingTipR",
                        phase=.8 + pair * .3 + k * .05, off=(0, -1, -3.5) if s > 0 else (-ln, -1, -3.5), rot=(0, s * (k * 9 - 5 + pair * 12), -s * (k * 1.6 + 5 + pair * 8)), feat=("veins", "stripes")))
        d(P("m_orbitRays", 0, 62, 0, 1, 1, 1, "gold", role="orbit", phase=1))
        for i in range(8):
            a = math.radians(i * 45)
            d(P(f"m_ray{i}", 40 * math.cos(a), 52 + (i % 2) * 10, 40 * math.sin(a), 2, 12, 2, "gold" if i % 2 else "violet", parent="m_orbitRays", off=(-1, -6, -1), feat=("glow",)))
