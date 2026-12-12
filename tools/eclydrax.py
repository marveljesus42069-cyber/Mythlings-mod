"""ECLYDRAX (SHADE) - void dragon + biomechanical alien + cosmic serpent.
A wasp-waisted, hunch-backed predator: a long smooth alien skull whose dome sweeps back over the neck, four eyes, two backward-curving horns,
overlapping near-black armour with cyan 'cosmic' seams, a second pair of small grasping sub-arms under the chest, exhaust vents on the back,
skeletal violet-membrane wings with turbine hubs at the wrists, and a very long segmented serpent tail ending in a single great blade.
Same DSL as mythics.py (x sideways, y UP, z FORWARD, authoring px).  Mega adds armour, cores, a second pair of wing panels and arms;
MAX adds a celestial tail extension, huge wings and floating biomechanical structures.  All forms share the same anatomy."""
import math

TP = []   # tail segment start points (x, y, z, pitch) of the latest build, unscaled
SIDES = ((-1, "L"), (1, "R"))
PAL = dict(armor="#0c0b13", armor2="#161a33", plate="#241b45", horn="#15122b", silver="#b9c5da", tooth="#dfe6f2", black="#05040a",
           glow="#19e6ff", accent="#a64bff", crystal="#7a35e8", crystal2="#b78bff", violet="#4a2a9a", eye="#9ff4ff", venom="#e070ff", fire="#ff4fd8",
           spot="#19e6ff", belly="#161a33", band="#0a0914")
SHINY = dict(armor="#e6e4f2", armor2="#b9b4d8", plate="#8a86b8", horn="#5a5686", silver="#fff2d0", tooth="#ffffff", black="#2a2640",
             glow="#ffb347", accent="#ff6a3a", crystal="#ff8a3a", crystal2="#ffd08a", violet="#c06a3a", eye="#fff2c0", venom="#ff5a3a", fire="#ffd23a",
             spot="#ffb347", belly="#b9b4d8", band="#6a6690")


def build(P, L, species, kind, M):
    chain = M.chain
    D = []; d = D.append
    mx = kind == "max"; mg = kind in ("mega", "max")
    # ---- legs: digitigrade, three bent segments; the front pair long and grasping, the rear pair massive for explosive springs
    def leg(t, s, x, z, top, w, segs, front, role):
        yy, zz, par = top, z, None
        for i, (ln, rot, col) in enumerate(segs):
            nm_ = ("thigh" if i == 0 else "shin" if i == 1 else "meta") + t; ww = max(4, w - i * 2)
            d(L(nm_, x, round(yy, 1), round(zz, 1), ww, ln, ww + (2 if i == 0 else 0), col, role=role if i == 0 else None, parent=par, rot=(rot, 0, 0), feat=("veins",) if i == 0 else ("bands",)))
            r = math.radians(rot); yy -= ln * math.cos(r); zz += ln * math.sin(r); par = nm_
        pl = 12 if front else 16
        d(P(f"paw{t}", x, 0, round(zz, 1) + 1, w + 1, 4 if front else 6, pl, "armor2", parent=par, off=(-(w + 1) / 2, 0, -pl * .55)))
        d(P(f"piston{t}", x, round(yy + 12, 1), round(zz - 5, 1), 1, 9, 1, "glow", parent=par, feat=("glow",)))
        for k in (-2.4, 0, 2.4):
            d(P(f"claw{t}{k}", x + k, 0, round(zz, 1) + pl * .45, 2, 3, 8, "silver", parent=f"paw{t}", off=(-1, 0, 0), rot=(-8, 0, 0)))
        return yy
    for z, front, sides in ((18, True, (("L", "legA"), ("R", "legB"))), (-16, False, (("L", "legB"), ("R", "legA")))):
        for n, role in sides:
            s = -1 if n == "L" else 1; t = f"{'F' if front else 'B'}{n}"
            if front: leg(t, s, s * 10.5, z, 46, 8, [(18, -28, "armor2"), (18, 32, "armor"), (12, -8, "armor2")], True, role)
            else:
                leg(t, s, s * 11.5, z, 52, 11, [(20, 38, "armor2"), (20, -36, "armor"), (14, 22, "armor2")], False, role)
                d(P(f"haunch{t}", s * 17.4, 46, z, 2, 12, 10, "plate", parent=f"thigh{t}", feat=("glow",)))
    # ---- torso: wasp-waisted, three armoured sections, hunched
    d(P("chest", 0, 40, 16, 20, 18, 18, "armor", feat=("veins",)))
    d(P("mid", 0, 42, 0, 14, 17, 16, "armor2", parent="chest", feat=("veins",)))
    d(P("hips", 0, 44, -16, 18, 19, 18, "armor", parent="chest", feat=("veins",)))
    d(P("belly", 0, 38.5, 0, 10, 3, 36, "plate", parent="chest", feat=("bands",)))
    d(P("bellyGlow", 0, 38, 0, 4, 1, 30, "glow", parent="chest", feat=("glow",)))
    surf = lambda z: 58 + max(0.0, (8 - z) * 0.2)
    for i in range(7):                                                                                       # overlapping dorsal plates, shingled
        z = 22 - i * 6.5; w = 14 if z > 8 else (11 if z > -6 else 13)
        d(P(f"dplate{i}", 0, surf(z) - 1, z, w, 3, 8, "plate" if i % 2 else "armor", parent="chest", rot=(-10, 0, 0), feat=("bands",)))
        d(P(f"dseam{i}", 0, surf(z) + 1.2, z - 3.6, w - 3, 1, 1, "glow", parent="chest", feat=("glow",)))
    for s, n in SIDES:
        for i in range(5):                                                                                   # side armour ribs
            d(P(f"rib{n}{i}", s * (9.3 if i < 2 else 7.2 if i < 4 else 8.6), 41 + (i % 2) * 2, 18 - i * 8, 2, 12, 5, "plate" if i % 2 else "armor", parent="chest", feat=("bands",)))
        d(P(f"pipe{n}", s * 5, 60.5, 2, 2, 2, 46, "armor2", parent="chest"))                                  # twin spinal pipes
        for i in range(8): d(P(f"pipeGlow{n}{i}", s * 5, 62.2, 20 - i * 5.6, 2, 1, 2, "glow", parent="chest", feat=("glow",)))
        for i in range(2):                                                                                   # exhaust vents behind the shoulders
            d(P(f"vent{n}{i}", s * 6.5, 60, 8 - i * 11, 4, 9, 4, "armor", parent="chest", off=(-2, 0, -2), rot=(-38, 0, s * 8)))
            d(P(f"ventGlow{n}{i}", s * 7.4, 67, 3 - i * 11 - 2.5, 3, 2, 3, "glow", parent="chest", off=(-1.5, 0, -1.5), rot=(-38, 0, s * 8), feat=("glow",)))
        # two small grasping sub-arms folded under the chest
        end, prev = chain(d, P, f"sub{n}", (s * 6, 40, 24), [62, 100, 128], 6, 3, 2, ("plate", "armor2"), "chest", role="sway", phase0=s, feat=("veins",))
        ex, ey, ez = end
        for k in (-1, 1): d(P(f"subClaw{n}{k}", ex + k * .8, ey - 1, ez, 1, 1, 4, "silver", parent=prev, off=(-.5, 0, 0), rot=(105, 0, 0)))
    # ---- neck: a long, low alien neck that carries the head forward
    nend, nprev = chain(d, P, "neck", (0, 50, 24), [48, 60, 70], 9, 10, 8, ("armor", "armor2"), "chest", role="wave", phase0=.3, feat=("veins", "bands"))
    # ---- head: elongated smooth skull, dome crest sweeping back, narrow snout, long jaw
    hx, hy, hz = nend[0], nend[1] - 2, nend[2] - 2
    d(P("skull", 0, hy, hz, 13, 11, 24, "armor", parent=nprev, role="head", off=(-6.5, 0, -6), feat=("veins",)))
    d(P("crest", 0, hy + 8, hz - 6, 9, 6, 22, "armor2", parent="skull", off=(-4.5, 0, -20), rot=(-14, 0, 0), feat=("stripes",)))
    d(P("crestGlow", 0, hy + 14.2, hz - 6.5, 3, 1, 19, "glow", parent="skull", off=(-1.5, 0, -17), rot=(-14, 0, 0), feat=("glow",)))
    d(P("snout", 0, hy, hz + 18, 9, 8, 14, "armor", parent="skull", off=(-4.5, 0, 0)))
    d(P("brow", 0, hy + 9.5, hz + 1, 13, 2, 8, "plate", parent="skull", off=(-6.5, 0, 0)))
    d(P("jaw", 0, hy, hz + 6, 9, 4, 26, "armor2", parent="skull", off=(-4.5, -4, 0), rot=(-13, 0, 0)))
    d(P("maw", 0, hy, hz + 7, 6, 1, 22, "glow", parent="skull", off=(-3, -1, 0), feat=("glow",)))
    for s, n in SIDES:
        for i in range(8):                                                                                   # multiple rows of needle teeth
            z = hz + 6 + i * 2.8
            d(P(f"tooth{n}{i}", s * 4.2, hy, z, 1, 3, 1, "tooth", parent="skull", off=(-.5, -3, -.5)))
            if i % 2 == 0: d(P(f"tooth2{n}{i}", s * 2.6, hy, z + 1, 1, 2, 1, "tooth", parent="skull", off=(-.5, -2, -.5)))
            d(P(f"ltooth{n}{i}", s * 3.4, hy, z, 1, 3, 1, "tooth", parent="jaw", off=(-.5, 0, -.5)))
            if i % 2: d(P(f"ltooth2{n}{i}", s * 1.8, hy, z, 1, 2, 1, "tooth", parent="jaw", off=(-.5, 0, -.5)))
        d(P(f"mand{n}", s * 5, hy + 1.5, hz + 19, 2, 2, 8, "silver", parent="skull", off=(-1, 0, 0), rot=(0, s * -12, 0)))      # alien clasper-mandibles
        d(P(f"cheek{n}", s * 7.4, hy - 1, hz + 6, 2, 8, 12, "plate", parent="skull", off=(-1, 0, 0), feat=("bands",)))
        # four eyes: a large pair and a smaller pair on each side
        d(P(f"e_ball1{n}", s * 7.2, hy + 5, hz + 13, 1, 4, 5, "eye", parent="skull", off=(-.5, 0, -2.5), feat=("glowface", "glow")))
        d(P(f"e_ball2{n}", s * 7.2, hy + 4.5, hz + 5.5, 1, 3, 3, "venom", parent="skull", off=(-.5, 0, -1.5), feat=("glowface", "glow")))
        # two backward-curving horns sweeping out from behind the eyes
        chain(d, P, f"horn{n}", (s * 6, hy + 8, hz - 2), [-42, -62, -84], 7, 4, 2, ("horn",), "skull", role=None, roll=s * 18, glow_from=2, glow_col="glow")
    # ---- wings: skeletal spars, glowing violet membrane, a turbine hub at each wrist
    reach = 30 if not mg else 36
    for s, n, role in ((-1, "L", "wingL"), (1, "R", "wingR")):
        bx = s * 9; by = 59; bz = 8
        d(P(f"wingBase{n}", bx, by, bz, 6, 6, 6, "armor", role=role, off=(-3, -3, -3)))
        d(P(f"wingArm{n}", bx, by + 1, bz, reach, 4, 4, "armor2", parent=f"wingBase{n}", role=role, off=(0, -2, -2) if s > 0 else (-reach, -2, -2), feat=("veins",)))
        wx = s * (9 + reach - 1)
        d(P(f"wingHub{n}", wx, by + 1, bz, 8, 8, 8, "plate", parent=f"wingBase{n}", role=role, off=(-4, -4, -4), feat=("bands",)))
        d(P(f"wingCore{n}", wx, by + 1, bz, 4, 4, 10, "glow", parent=f"wingBase{n}", role=role, off=(-2, -2, -5), feat=("glow",)))
        d(P(f"wingHook{n}", wx, by + 1, bz + 3, 2, 10, 2, "silver", parent=f"wingBase{n}", role=role, off=(-1, 0, -1), rot=(-60, 0, 0)))
        for i in range(3):
            d(P(f"wingNode{n}{i}", s * (9 + 6 + i * 9), by + 2.6, bz, 3, 2, 3, "glow", parent=f"wingBase{n}", role=role, off=(-1.5, 0, -1.5), feat=("glow",)))
        lens = [52, 56, 52, 44, 34] if not mg else [66, 72, 68, 58, 46]
        for k, ln in enumerate(lens):
            yaw = s * (k * 15 - 6)
            d(P(f"finger{n}{k}", wx, by + 1, bz, ln, 3, 3, "armor2", parent=f"wingBase{n}", role=role, phase=.1 + k * .05, off=(0, -1.5, -1.5) if s > 0 else (-ln, -1.5, -1.5), rot=(0, yaw, -s * k * 1.2), feat=("veins",)))
            d(P(f"sail{n}{k}", wx, by + .6 - k * .35, bz, ln - 4, 1, 11, "crystal" if k % 2 == 0 else "violet", parent=f"wingBase{n}", role=role, phase=.1 + k * .05,
                off=(0, -.5, -5.5) if s > 0 else (-(ln - 4), -.5, -5.5), rot=(0, s * (k * 15 + 1), -s * k * 1.2), feat=("veins", "glow") if k % 2 == 0 else ("veins",)))
        d(P(f"sailIn{n}", bx, by + .4, bz, 30, 1, 14, "crystal2", parent=f"wingBase{n}", role=role, off=(0, -.5, -7) if s > 0 else (-30, -.5, -7), rot=(0, s * 72, 0), feat=("glow", "veins")))   # the inner membrane down to the flank
    # ---- tail: a very long segmented serpent, armoured rings with glowing seams, ending in a great blade
    nseg = 18 if not mx else 26
    thetas = [-95, -100, -100, -96, -90, -84, -78, -72, -66, -62, -60, -64, -72, -82, -92, -100, -108, -115]
    if mx: thetas += [-120, -112, -100, -88, -76, -66, -60, -64]
    x, y, z = 0.0, 52.0, -26.0; prev = "hips"; seg = 9; TP.clear()
    for i in range(nseg):
        th = thetas[i]; w = 11 - (11 - 3) * i / (nseg - 1); TP.append((x, y, z, th))
        d(P(f"tail{i}", x, y, z, w, seg + 1, w, "armor" if i % 2 == 0 else "plate", parent=prev, role="wave", phase=i * .42, off=(-w / 2, 0, -w / 2), rot=(th, 0, 0), feat=("veins", "bands")))
        d(P(f"tailSeam{i}", x, y, z, w + 2, 1, w + 2, "glow" if i % 3 else "accent", parent=f"tail{i}", off=(-(w + 2) / 2, -.5, -(w + 2) / 2), rot=(th, 0, 0), feat=("glow",)))
        a = math.radians(th); y += seg * math.cos(a); z += seg * math.sin(a); prev = f"tail{i}"
    th = thetas[nseg - 1]; TP.append((x, y, z, th))
    d(P("bladeBase", x, y, z, 4, 6, 6, "armor", parent=prev, role="wave", phase=9, off=(-2, 0, -3), rot=(th - 8, 0, 0)))
    d(P("blade", x, y, z, 2, 24 if not mg else 30, 9, "silver", parent=prev, role="wave", phase=9.1, off=(-1, 0, -4.5), rot=(th - 8, 0, 0), feat=("bands",)))
    d(P("bladeEdge", x, y, z, 1, 22 if not mg else 28, 1, "glow", parent=prev, role="wave", phase=9.1, off=(-.5, 2, -4.6), rot=(th - 8, 0, 0), feat=("glow",)))
    d(P("bladeTip", x, y, z, 2, 9, 4, "silver", parent=prev, role="wave", phase=9.2, off=(-1, 24 if not mg else 30, -2.2), rot=(th - 22, 0, 0)))
    return D


def mega(kind, d, P, L, M):
    """Structural additions on the base anatomy (names m_...)."""
    mx = kind == "max"; chain = M.chain
    for s, n in SIDES:
        d(P(f"m_pauldron{n}", s * 12.5, 55, 16, 6, 6, 14, "plate", parent="chest", feat=("bands",)))              # layered shoulder armour
        d(P(f"m_pauldron2{n}", s * 13.8, 59, 15, 4, 3, 10, "armor", parent="chest", feat=("glow",)))
        d(P(f"m_visor{n}", s * 4.5, 62.5, 46, 6, 2, 10, "plate", parent="skull", feat=("glow",)))
        d(P(f"m_tusk{n}", s * 6, 51, 57, 2, 8, 3, "silver", parent="jaw", off=(-1, 0, 0), rot=(-10, 0, s * 6)))
        # a second, longer pair of mantis-like arms from the mid torso
        end, prev = chain(d, P, f"m_arm{n}", (s * 8, 50, 4), [30, 70, 110, 140], 8, 3, 2, ("plate", "armor2"), "chest", role="sway", phase0=s + 1, feat=("veins",))
        ex, ey, ez = end
        d(P(f"m_armClaw{n}", ex, ey - 1, ez, 1, 7, 2, "silver", parent=prev, off=(-.5, 0, -1), rot=(145, 0, 0)))
        for i in range(3):                                                                                       # flank cores
            d(P(f"m_coreF{n}{i}", s * 10.6, 46 + (i % 2) * 3, 16 - i * 12, 1, 4, 4, "glow", parent="chest", role="pulse", phase=i, feat=("glow",)))
    d(P("m_coreChest", 0, 45, 25.2, 7, 9, 2, "glow", parent="chest", role="pulse", feat=("glow",)))                 # glowing energy cores, now exposed
    d(P("m_coreFrame", 0, 44, 24.4, 11, 11, 2, "plate", parent="chest", feat=("bands",)))
    d(P("m_coreSpine", 0, 64, -2, 5, 5, 5, "accent", parent="chest", role="pulse", phase=1.5, feat=("glow",)))
    d(P("m_coreHip", 0, 52, -24.6, 6, 6, 2, "accent", parent="chest", role="pulse", phase=3, feat=("glow",)))
    for i in range(4):                                                                                           # extra dorsal armour layers
        d(P(f"m_dplate{i}", 0, surf_y(20 - i * 11) + 2, 20 - i * 11, 9, 3, 8, "armor2", parent="chest", rot=(-14, 0, 0), feat=("glow",) if i % 2 else ("bands",)))
    for s, n in SIDES:                                                                                           # extra wing panels beyond the fingers
        role = "wingL" if s < 0 else "wingR"
        for k in range(2):
            ln = 74 - k * 10
            d(P(f"m_wingSpar{n}{k}", s * 44, 60, 8, ln, 2, 2, "silver", parent=f"wingBase{n}", role=role, off=(0, -1, -1) if s > 0 else (-ln, -1, -1), rot=(0, s * (84 + k * 10), 0), phase=.5))
            d(P(f"m_wingPanel{n}{k}", s * 44, 59.6, 8, ln - 4, 1, 10, "crystal2", parent=f"wingBase{n}", role=role, off=(0, -.5, -5) if s > 0 else (-(ln - 4), -.5, -5), rot=(0, s * (80 + k * 10), 0), phase=.5, feat=("glow", "veins")))
    for i in range(6):                                                                                           # a ridge of armour down the tail
        tx, ty, tz, tt = TP[i]; tw = 12 - i
        d(P(f"m_tailPlate{i}", tx, ty + 4, tz, tw, 3, tw - 2, "armor2", parent=f"tail{i}", role="wave", phase=i * .42, off=(-tw / 2, 0, -(tw - 2) / 2), rot=(tt - 12, 0, 0), feat=("glow",) if i % 2 else ("bands",)))
    for s, n in SIDES:                                                                                           # the blade grows two barbs
        bx, by, bz, bt = TP[-1]
        d(P(f"m_barb{n}", bx, by, bz, 1, 12, 3, "silver", parent="bladeBase", role="wave", phase=9.1, off=(s * 2.5 - .5, 6, -1.5), rot=(bt - 26, 0, s * 22)))


def surf_y(z): return 58 + max(0.0, (8 - z) * 0.2)


def maxx(d, P, L, M):
    """MAX: more of everything cosmic - a celestial wing extension, floating biomechanical structures, a halo wheel, energy through the body."""
    ring = M.DT.ring
    for s, n in SIDES:
        role = "wingL" if s < 0 else "wingR"
        d(P(f"m_wingStar{n}", s * 76, 60, 8, 6, 6, 6, "glow", parent=f"wingBase{n}", role=role, off=(-3, -3, -3), feat=("glow",)))
        for k in range(3):
            ln = 40 - k * 8
            d(P(f"m_wingFin{n}{k}", s * 76, 60 - k * .3, 8, ln, 1, 8, "crystal2", parent=f"wingBase{n}", role=role, off=(0, -.5, -4) if s > 0 else (-ln, -.5, -4), rot=(0, s * (30 + k * 22), 0), feat=("glow",)))
    d(P("m_orbit", 0, 44, 0, 1, 1, 1, "glow", role="orbit"))
    for i in range(6):                                                                                           # floating biomechanical structures around the body
        a = math.radians(i * 60); r = 46 + (i % 2) * 8
        d(P(f"m_float{i}", r * math.cos(a), 30 + (i % 3) * 14, r * math.sin(a), 6, 14 + (i % 2) * 6, 6, "armor2" if i % 2 else "plate", parent="m_orbit", off=(-3, -7, -3), rot=(0, 0, 10 - i * 4), feat=("bands",)))
        d(P(f"m_floatCore{i}", r * math.cos(a), 30 + (i % 3) * 14, r * math.sin(a), 3, 3, 3, "glow" if i % 2 else "accent", parent="m_orbit", off=(-1.5, -1.5, -1.5), feat=("glow",)))
    ring(d, P, "halo", "glow", "accent", 24, 0, 66, -34, 16, 4, 4, 3, role="roll", spoke=14)
    d(P("m_veinSpine", 0, 66, -2, 3, 1, 44, "glow", parent="chest", feat=("glow",)))
    for i in range(6):                                                                                           # star fins along the extended tail
        tx, ty, tz, tt = TP[8 + i * 3]
        d(P(f"m_tailStar{i}", tx, ty, tz, 2, 9, 9, "crystal2", parent=f"tail{8 + i * 3}", role="wave", phase=i * .5, off=(-1, 3, -4.5), rot=(tt, 0, 0), feat=("glow",)))
