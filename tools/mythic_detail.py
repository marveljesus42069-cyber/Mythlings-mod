"""Detail pass for the five Mythics: spines, armour, manes, fins, glow lines, floating motes. Called from mythics.py just before the form extras.
Same DSL (px, x sideways, y UP, z FORWARD). Every part name starts with 'x_' so it never clashes with the base builders."""
import math


def orbit_ring(d, P, name, col, col2, r, y, n, size=2, phase=0):
    d(P(f"x_{name}", 0, y, 0, 1, 1, 1, col, role="orbit", phase=phase))
    for i in range(n):
        a = math.radians(i * 360 / n)
        d(P(f"x_{name}{i}", r * math.cos(a), y + (i % 3) * 2, r * math.sin(a), size, size, size, col if i % 2 == 0 else col2, parent=f"x_{name}", off=(-size / 2, -size / 2, -size / 2), feat=("glow",)))


def drakon(d, P, L):
    for i in range(12):                                                                                     # a ridge of spines down the spine, flames licking between them
        z = 22 - i * 4.2
        d(P(f"x_spine{i}", 0, 55, z, 2, 6 + (i % 3) * 2, 3, "horn" if i % 2 == 0 else "crimson", parent="barrel", off=(-1, 0, -1.5), rot=(-14, 0, 0)))
        d(P(f"x_flame{i}", 0, 58 + (i % 3) * 2, z - 2, 3, 5, 3, "fire", parent="barrel", role="sway", phase=i * .35, off=(-1.5, 0, -1.5), feat=("glow",)))
    for s, n in ((-1, "L"), (1, "R")):
        d(P(f"x_pauldron{n}", s * 14, 53, 18, 8, 6, 10, "plate", parent="barrel", off=(-4, 0, -5), feat=("bands", "spots")))
        d(P(f"x_pauldronSpike{n}", s * 17, 58, 18, 3, 9, 3, "horn", parent="barrel", off=(-1.5, 0, -1.5), rot=(0, 0, s * 25)))
        d(P(f"x_cheek{n}", s * 8.5, 62, 36, 1, 8, 10, "crimson", parent="skull", off=(-.5, 0, -5), rot=(0, 0, s * 20), feat=("glow",)))
        d(P(f"x_hornBack{n}", s * 5, 73, 30, 3, 16, 3, "horn", parent="skull", off=(-1.5, 0, -1.5), rot=(-62, 0, s * 20)))
        d(P(f"x_hornTip{n}", s * 8, 80, 18, 2, 8, 2, "bone", parent="skull", off=(-1, 0, -1), rot=(-78, 0, s * 24)))
        for z in (16, -16):
            d(P(f"x_knee{n}{z}", s * 11, 40, z + 5, 7, 6, 3, "plate", parent="barrel", off=(-3.5, 0, 0), feat=("bands",)))
            d(P(f"x_kneeSpike{n}{z}", s * 11, 41, z + 8, 3, 3, 6, "horn", parent="barrel", off=(-1.5, 0, 0)))
        for k in range(5):                                                                                  # bone spurs along each wing arm
            d(P(f"x_wspike{n}{k}", s * (16 + k * 6), 62, 12, 2, 6 + (k % 2) * 3, 2, "bone", parent=f"wingBase{n}", role="wingL" if s < 0 else "wingR", off=(-1, 0, -1)))
    d(P("x_runeChest", 0, 38, 27.4, 10, 14, 1, "crimson", parent="chest", feat=("glow",)))
    d(P("x_runeCore", 0, 42, 27.8, 4, 6, 1, "fire", parent="chest", feat=("glow",)))
    for i in range(4): d(P(f"x_neckRing{i}", 0, 50 + i * 3, 30 + i * 2, 16, 2, 14, "plate" if i % 2 else "plate2", parent="neck", off=(-8, 0, -7), rot=(18, 0, 0), feat=("bands",)))
    orbit_ring(d, P, "embers", "fire", "crimson", 24, 36, 8)


def nerox(d, P, L):
    cy = 46
    for s, n in ((-1, "L"), (1, "R")):
        for i in range(3):                                                                                  # bioluminescent flank lines
            d(P(f"x_bio{n}{i}", s * 14.4, cy + 7 + i * 4, 6 - i * 4, 1, 1.5, 30 - i * 6, "glow", parent="hull", feat=("glow",)))
        d(P(f"x_tusk{n}", s * 8, cy - 2, 64, 3, 18, 3, "horn2", parent="skull", off=(-1.5, 0, -1.5), rot=(-70, 0, s * -8)))
        d(P(f"x_tuskTip{n}", s * 8, cy + 10, 78, 2, 7, 2, "horn", parent="skull", off=(-1, 0, -1), rot=(-95, 0, s * -8)))
        d(P(f"x_eyeRing{n}", s * 13.4, cy + 11, 50, 1, 6, 6, "glow", parent="skull", off=(-.5, -1, -1), feat=("glow",)))
        for k in range(5):                                                                                  # whiskers: long glowing tendrils off the jaw
            d(P(f"x_whisker{n}{k}", s * (6 + k * 2), cy - 4, 56 - k * 2, 2, 2, 10 + k * 2, "tent2", parent="jawL", role="wave", phase=k * .5 + (s > 0), off=(-1, -1, 0), rot=(18, s * (6 + k * 6), 0)))
        for z in (22, 10, -4, -18):
            d(P(f"x_tspike{n}{z}", s * 17, cy - 2, z, 3, 5, 3, "horn", parent="hull", off=(-1.5, 0, -1.5), rot=(0, 0, s * 70)))
    for i in range(9):                                                                                      # dorsal ridge: serrated silver spines
        d(P(f"x_ridge{i}", 0, cy + 24, 24 - i * 5.5, 2, 7 - (i % 3), 4, "silver" if i % 2 else "plate", parent="hull", off=(-1, 0, -2), rot=(-14, 0, 0)))
    d(P("x_dorsal2", 0, cy + 26, 6, 2, 14, 9, "orca", parent="hull", off=(-1, 0, -4.5), rot=(-12, 0, 0), feat=("veins",)))
    d(P("x_dorsal2Edge", 0, cy + 31, 4, 1, 9, 3, "glow", parent="hull", off=(-.5, 0, -1.5), rot=(-12, 0, 0), feat=("glow",)))
    d(P("x_lureStalk", 0, cy + 20, 50, 2, 14, 2, "plate2", parent="skull", role="sway", off=(-1, 0, -1), rot=(-45, 0, 0)))
    d(P("x_lure", 0, cy + 31, 61, 6, 6, 6, "glow", parent="skull", role="sway", phase=1, off=(-3, -3, -3), feat=("glow",)))
    d(P("x_lureCore", 0, cy + 31, 61, 3, 3, 3, "white", parent="skull", role="sway", phase=1, off=(-1.5, -1.5, -1.5), feat=("glow",)))
    for i in range(10):                                                                                     # barnacles and coral crust on the hull
        a = (i * 137) % 100
        d(P(f"x_crust{i}", ((a % 21) - 10), cy + 24 + (i % 2), 22 - i * 4.6, 3 + i % 3, 2, 3 + i % 2, "plate2" if i % 2 else "silver", parent="hull", off=(-1.5, 0, -1.5), feat=("spots",)))
    for i in range(4):
        d(P(f"x_tailFin{i}", 0, cy + 22 - i * 3, -30 - i * 10, 1, 7 - i, 6, "silver", parent=f"tail{i}", role="wave", phase=i * .55, off=(-.5, 0, -3)))
        d(P(f"x_tailGlow{i}", 0, cy + 4 + i * 1.2, -30 - i * 10, 8 - i * 2, 1, 8, "glow", parent=f"tail{i}", role="wave", phase=i * .55, off=(-4 + i, 0, -4), feat=("glow",)))
    orbit_ring(d, P, "bubbles", "glow", "white", 26, 40, 8)


def vorthrax(d, P, L):
    for s, n in ((-1, "L"), (1, "R")):
        d(P(f"x_shoulderSpike{n}", s * 24, 100, 6, 4, 14, 4, "plate", parent="torso", off=(-2, 0, -2), rot=(0, 0, s * 20)))
        d(P(f"x_shoulderCrys{n}", s * 26, 101, 6, 3, 10, 3, "crystal", parent="torso", off=(-1.5, 0, -1.5), rot=(0, 0, s * 35), feat=("glow",)))
        d(P(f"x_elbow{n}", s * 28, 70, 10, 6, 8, 6, "plate", parent="torso", off=(-3, 0, -3), feat=("bands",)))
        d(P(f"x_elbowSpike{n}", s * 31, 72, 10, 8, 3, 3, "bone", parent="torso", off=(-1, 0, -1.5)))
        d(P(f"x_hip{n}", s * 17, 52, -4, 5, 14, 22, "plate", parent="pelvis", off=(-2.5, 0, -11), feat=("bands", "spots")))
        for k in range(3):
            d(P(f"x_thighCrys{n}{k}", s * 25.5, 52 - k * 8, -8 + k * 4, 2, 7, 3, "crystal2", parent="pelvis", off=(-1, 0, -1.5), rot=(0, 0, s * 12), feat=("glow",)))
        d(P(f"x_eyeGlow{n}", s * 7.8, 112, 46, 1, 5, 9, "glow", parent="skull", off=(-.5, -1, -1), feat=("glow",)))
        for k in range(4):                                                                                  # secondary jaw mandibles: the alien half of the head
            d(P(f"x_mandible{n}{k}", s * (4 + k), 98, 62 - k * 4, 2, 2, 12, "bone", parent="jaw", off=(-1, 0, 0), rot=(0, s * (12 + k * 8), 0)))
    for i in range(6): d(P(f"x_ribGlow{i}", 0, 66 + i * 3, 18.5, 18 - i, 1, 1, "glow", parent="torso", off=(-(18 - i) / 2, 0, 0), feat=("glow",)))
    for i in range(8):                                                                                      # cranial crest: a second row of crystals over the skull
        d(P(f"x_crest{i}", 0, 116 - i * .5, 40 - i * 4, 3, 10 - i, 3, "crystal" if i % 2 == 0 else "crystal2", parent="skull", off=(-1.5, 0, -1.5), rot=(-18, 0, 0), feat=("glow",)))
    for i in range(10):                                                                                     # hanging tendrils from the chin: sensory, alien
        d(P(f"x_tendril{i}", (i - 4.5) * 1.6, 96, 54 - (i % 3) * 3, 1, 8 + i % 4, 1, "plate2", parent="jaw", role="wave", phase=i * .3, off=(-.5, -10, 0)))
    for i in range(5): d(P(f"x_core{i}", 0, 80 + i * 2, 18.8, 14 - i * 2, 1, 1, "crystal2", parent="torso", off=(-(14 - i * 2) / 2, 0, 0), feat=("glow",)))
    orbit_ring(d, P, "shards", "crystal", "crystal2", 40, 70, 10, 3)


def amaterasu(d, P, L):
    for s, n in ((-1, "L"), (1, "R")):
        d(P(f"x_shoulder{n}", s * 10, 52, 18, 6, 4, 8, "gold", parent="chest", off=(-3, 0, -4), feat=("glow", "bands")))
        d(P(f"x_cheekFur{n}", s * 7, 55, 36, 4, 6, 5, "white", parent="skull", role="sway", phase=s, off=(-2, 0, -2), rot=(0, 0, s * 30)))
        d(P(f"x_whiskerL{n}", s * 4, 57, 47, 10, 1, 1, "gold", parent="skull", role="sway", phase=s + 1, off=(0 if s > 0 else -10, 0, 0), rot=(0, s * 20, 0), feat=("glow",)))
        d(P(f"x_horn{n}", s * 3, 70, 36, 2, 12, 2, "gold", parent="skull", off=(-1, 0, -1), rot=(-30, 0, s * 12), feat=("glow",)))
        for z in (14, -14):
            d(P(f"x_anklet{n}{z}", s * 9, 14, z, 7, 2, 8, "gold", parent="body", off=(-3.5, 0, -4), feat=("glow",)))
            d(P(f"x_fluff{n}{z}", s * 9, 30, z, 11, 5, 11, "white", parent="body", role="sway", phase=z * .1, off=(-5.5, 0, -5.5)))
    for i in range(8):                                                                                      # a flowing white mane down the back, like a celestial ribbon
        d(P(f"x_ribbon{i}", 0, 50, 22 - i * 5, 6 - (i % 2), 4, 5, "white" if i % 2 else "gold", parent="body", role="sway", phase=i * .3, off=(-3, 0, -2.5), feat=("glow",) if i % 2 == 0 else ()))
    for i in range(7):                                                                                      # a second, larger halo: rays of light
        a = math.radians(i * 360 / 7 + 10)
        d(P(f"x_ray{i}", 12 * math.cos(a), 80 + 12 * math.sin(a), 22, 2, 8, 2, "gold" if i % 2 else "violet", parent="halo", off=(-1, 0, -1), rot=(0, 0, math.degrees(a) - 90), feat=("glow",)))
    d(P("x_haloRing", 0, 80, 22.5, 2, 2, 2, "violet", role="orbit", phase=1))
    for i in range(14):
        a = math.radians(i * 360 / 14)
        d(P(f"x_haloRing{i}", 7 * math.cos(a), 80 + 7 * math.sin(a), 22.5, 2, 2, 1, "gold", parent="x_haloRing", off=(-1, -1, 0), feat=("glow",)))
    for k in range(9):                                                                                      # a glowing seal on each tail
        d(P(f"x_seal{k}", 0, 54, -26 - k * 0, 2, 2, 2, "violet", parent=f"tail{k}_0", role="tail", phase=k * .35, off=(-1, 3, 2), feat=("glow",)))
    d(P("x_foreRunes", 0, 65, 41.4, 7, 1, 1, "violet", parent="skull", off=(-2.5, 0, 0), feat=("glow",)))
    orbit_ring(d, P, "petals", "gold", "white", 22, 44, 8)


def cheroxa(d, P, L):
    for s, n in ((-1, "L"), (1, "R")):
        d(P(f"x_headFin{n}", s * 9, 34, 46, 1, 8, 8, "rad", parent="skullA", off=(-.5, 0, -4), rot=(0, 0, s * 20), feat=("glow",)))
        d(P(f"x_hornA{n}", s * 7, 36, 40, 2, 9, 2, "scute", parent="skullA", off=(-1, 0, -1), rot=(-30, 0, s * 15), feat=("bands",)))
        d(P(f"x_gillB{n}", s * 7.6, 58, 38, 1, 5, 6, "rad", parent="skullB", off=(-.5, 0, -3), feat=("glow",)))
        d(P(f"x_eyeBulgeB{n}", s * 7, 59, 42, 3, 3, 4, "mut", parent="skullB", off=(-1.5, 0, -2), feat=("veins",)))
        for z in (22, 4, -14):
            d(P(f"x_kneeGlow{n}{z}", s * 22, 14, z, 2, 4, 4, "rad", parent=f"upLeg{'F' if z > 0 and z > 10 else 'M' if z > 0 else 'B'}{n}", off=(-1, 0, -2), feat=("glow",)))
            d(P(f"x_legSpike{n}{z}", s * 23, 24, z, 2, 6, 2, "scute", parent=f"upLeg{'F' if z > 10 else 'M' if z > 0 else 'B'}{n}", off=(-1, 0, -1), rot=(0, 0, s * 40)))
    for i in range(9):                                                                                      # armoured osteoderm bands over the flanks
        for s, n in ((-1, "L"), (1, "R")):
            d(P(f"x_osteo{n}{i}", s * 15.3, 22 + (i % 3) * 3, 28 - i * 6, 1, 4, 4, "scute", parent="body", feat=("bands",)))
    for i in range(6):                                                                                      # radioactive growths: tumours that pulse
        d(P(f"x_tumour{i}", (-1) ** i * (6 + i), 34, 24 - i * 9, 5, 4 + i % 3, 5, "mut", parent="body", role="sway", phase=i * .7, off=(-2.5, 0, -2.5), feat=("spots", "veins")))
        d(P(f"x_tumourGlow{i}", (-1) ** i * (6 + i), 38 + i % 3, 24 - i * 9, 2, 2, 2, "rad", parent="body", role="sway", phase=i * .7, off=(-1, 0, -1), feat=("glow",)))
    for i in range(7):                                                                                      # drooling toxic sludge from head A's jaw
        d(P(f"x_drip{i}", (i - 3) * 1.8, 18, 64 + i * 3, 1, 4 + i % 3, 1, "rad", parent="jawA", role="wave", phase=i * .4, off=(-.5, -6, 0), feat=("glow",)))
    for i in range(6): d(P(f"x_spineB{i}", 0, 62 - i * 1.5, 30 - i * 2, 2, 5, 2, "rad", parent="stalk1", off=(-1, 0, -1), rot=(-20, 0, 0), feat=("glow",)))
    d(P("x_eye3Ring", 0, 62, 43.5, 10, 10, 1, "rad", parent="skullB", off=(-5, -2, 0), feat=("glow",)))
    d(P("x_tailBlade", 0, 14, -92, 2, 12, 8, "rad", parent="tailBulb", role="wave", phase=3.2, off=(-1, 0, -4), rot=(0, 0, 0), feat=("glow",)))
    orbit_ring(d, P, "fallout", "rad", "mut", 30, 30, 10)


# ====================================================================================================== ROLES (animation)
def post(sid, parts):
    """Give the parts of a finished Mythic model the richer animation roles (knees, jaws, necks, tail pitch, wing tips, flames, pulsing glows, breathing)."""
    by = {p["name"]: p for p in parts}
    for p in parts:
        n = p["name"]; par = by.get(p["parent"]) if p["parent"] else None
        if par and par.get("role") in ("legA", "legB") and (n.startswith(("shin", "loLeg", "tenB", "tenC")) ):
            p["role"] = "kneeA" if par["role"] == "legA" else "kneeB"
        elif n.startswith(("e_ball", "e_pupil", "eA_", "eB_")):
            p["role"] = "blink"; p["phase"] = 0.0 if n.endswith("L") else 0.0
        elif n.startswith("jaw") and n not in ("jawU",) and not n.startswith("jawU"):
            p["role"] = "jaw"
        elif n.startswith("neck") and p.get("role") == "wave":
            p["role"] = "neck"
        elif p.get("role") in ("tail", "wave") and n.startswith(("tail", "scorp", "tailRoot", "m_tail", "x_tail")):
            p["role"] = "tail2"
        elif p.get("role") in ("wingL", "wingR") and n.startswith(("wingFore", "wingClaw", "wingGlow", "x_wspike")):
            p["role"] = "wingTipL" if p["role"] == "wingL" else "wingTipR"
        elif p.get("role") in ("wingL", "wingR") and n.startswith(("sail", "finger", "feather")):
            idx = int("".join(ch for ch in n.split(n[:6] if n.startswith(("sail",)) else n[:7])[-1] if ch.isdigit()) or 0) if False else 0
            late = sum(ord(c) for c in n) % 3 == 0 or n[-1] in "3456789"
            if late: p["role"] = "wingTipL" if p["role"] == "wingL" else "wingTipR"
        elif n.startswith(("x_flame", "m_flame", "x_ribbon", "x_whisker", "x_tendril", "x_drip")):
            p["role"] = "flame" if n.startswith(("x_flame", "m_flame")) else p.get("role") or "sway"
        elif n.startswith(("pust", "x_tumourGlow", "core", "sonar", "x_lure", "x_eye3Ring", "x_seal", "m_core", "m_eyeGlow", "x_ribGlow")) and not p.get("role"):
            p["role"] = "pulse"
        elif n in ("barrel", "torso", "hull", "body", "chest") and not p.get("role"):
            p["role"] = "breathe"
    return parts


def ring(d, P, name, col, col2, r, cx, cy, cz, n, w, h, dd, role="roll", phase=0.0, spoke=0):
    """A vertical ring (in the xy plane) spinning around its own centre, like a halo wheel or sun disc."""
    d(P(f"m_{name}", cx, cy, cz, 1, 1, 1, col, role=role, phase=phase))
    for i in range(n):
        a = math.radians(i * 360 / n)
        d(P(f"m_{name}{i}", r * math.cos(a), r * math.sin(a), 0, w, h, dd, col if i % 2 == 0 else col2, parent=f"m_{name}", off=(-w / 2, -h / 2, -dd / 2), feat=("glow",)))
        if spoke and i % 2 == 0:
            d(P(f"m_{name}s{i}", r * .5 * math.cos(a), r * .5 * math.sin(a), 0, 2, spoke, 1, col2, parent=f"m_{name}", off=(-1, -spoke / 2, -.5), rot=(0, 0, math.degrees(a) - 90), feat=("glow",)))


def tendril(d, P, name, p0, thetas, seg, w0, w1, cols, parent, roll=0.0, tip=None, phase0=0.0):
    from mythics import chain
    end, prev = chain(d, P, name, p0, thetas, seg, w0, w1, cols, parent, role="tail2", phase0=phase0, feat=("veins",), roll=roll)
    if tip:
        ex, ey, ez = end
        d(P(f"{name}Tip", ex, ey - 1, ez, w1 + 2, w1 + 2, w1 + 2, tip, parent=prev, role="tail2", phase=phase0 + 4, off=(-(w1 + 2) / 2, 0, -(w1 + 2) / 2), feat=("glow",)))


# ====================================================================================================== FORMS (structural, not just bigger)
def form_drakon(kind, d, P, L):
    mx = kind == "max"
    for s, n in ((-1, "L"), (1, "R")):
        role = "wingL" if s < 0 else "wingR"; tip = "wingTipL" if s < 0 else "wingTipR"
        # armour plating down the flanks, glowing seams between the plates
        for i in range(6):
            d(P(f"m_plate{n}{i}", s * 11.6, 40 + (i % 2) * 5, 16 - i * 6.5, 2, 9, 6, "plate" if i % 2 else "plate2", parent="barrel", feat=("bands", "spots")))
            d(P(f"m_seam{n}{i}", s * 11.9, 45, 13 - i * 6.5, 1, 11, 1, "fire", parent="barrel", feat=("glow",)))
        # antlers: three tines sweeping back from each brow
        for k in range(3 + mx):
            d(P(f"m_antler{n}{k}", s * (5 + k * 1.5), 72 + k * 2, 36 - k * 3, 2, 12 + k * 4, 2, "horn" if k % 2 == 0 else "bone", parent="skull", off=(-1, 0, -1), rot=(-40 - k * 14, 0, s * (14 + k * 10))))
            d(P(f"m_antlerTip{n}{k}", s * (9 + k * 5), 80 + k * 6, 30 - k * 8, 2, 5, 2, "fire", parent="skull", off=(-1, 0, -1), rot=(-55 - k * 14, 0, s * (18 + k * 10)), feat=("glow",)))
        # a second, smaller pair of flame-edged wings behind the main pair
        bx = s * 10
        d(P(f"m_wing2Base{n}", bx, 52, -8, 4, 4, 4, "bone", role=role, phase=.6, off=(-2, -2, -2)))
        d(P(f"m_wing2Arm{n}", bx, 53, -8, 22, 3, 3, "fur2", parent=f"m_wing2Base{n}", role=role, phase=.6, off=(0, -1.5, -1.5) if s > 0 else (-22, -1.5, -1.5)))
        for k in range(5):
            ln = 28 - k * 3
            d(P(f"m_wing2Sail{n}{k}", bx, 52.5 - k * .4, -8, ln, 1, 6, "mem2" if k % 2 else "fire", parent=f"m_wing2Base{n}", role=tip, phase=.7 + k * .05, off=(0, -.5, -3) if s > 0 else (-ln, -.5, -3), rot=(0, s * (k * 9 - 6), -s * k * 1.5), feat=("glow",) if k % 2 == 0 else ("veins",)))
        # flame sheet along the front wing edge
        d(P(f"m_wingFire{n}", bx, 60, 12, 36, 1, 3, "fire", parent=f"wingBase{n}", role=tip, phase=.3, off=(0, -.5, -1.5) if s > 0 else (-36, -.5, -1.5), feat=("glow",)))
        for k in range(4):
            d(P(f"m_thighMagma{n}{k}", s * 14.7, 28 + k * 4, (16 if k % 2 else -16), 1, 3, 5, "fire", parent="barrel", feat=("glow",)))
    for i in range(8):                                                                                      # a mane of living fire around the neck
        a = math.radians(i * 45)
        d(P(f"m_flame{i}", 6 * math.cos(a), 60 + 5 * math.sin(a), 30, 4, 9, 4, "fire" if i % 2 else "crimson", parent="neck", role="flame", phase=i * .5, off=(-2, 0, -2), feat=("glow",)))
    d(P("m_stinger2", 0, 70, -64, 3, 10, 3, "venom", parent="barrel", role="tail2", phase=6, off=(-1.5, 0, -1.5), rot=(130, 0, 0), feat=("glow",)))
    if mx:
        for i in range(5):                                                                                  # exposed ribcage burning from inside
            for s, n in ((-1, "L"), (1, "R")):
                d(P(f"m_rib{n}{i}", s * 10.5, 52 - i * 2.4, 14 - i * 5.5, 5, 2, 2, "bone", parent="barrel", off=(-2.5 if s > 0 else -2.5, 0, -1), rot=(0, 0, s * -30)))
        d(P("m_furnace", 0, 48, 4, 14, 5, 36, "fire", parent="barrel", feat=("glow",)))
        for i in range(7):                                                                                  # crown of great horns behind the head
            a = math.radians(-70 + i * 23)
            d(P(f"m_crown{i}", 11 * math.sin(a), 74 + 8 * math.cos(a), 28, 3, 20 - abs(i - 3) * 2, 3, "horn" if i % 2 else "bone", parent="skull", off=(-1.5, 0, -1.5), rot=(-50, 0, math.degrees(a)), feat=("bands",)))
        for k in range(5):
            for s, n in ((-1, "L"), (1, "R")):
                d(P(f"m_wingBlade{n}{k}", s * (16 + k * 7), 60, 12, 3, 22 - k * 2, 2, "bone", parent=f"wingBase{n}", role="wingTipL" if s < 0 else "wingTipR", phase=k * .1, off=(-1.5, -22 + k * 2, -1), rot=(0, 0, s * (4 + k * 3))))
        ring(d, P, "wheel", "fire", "crimson", 34, 0, 66, -18, 16, 4, 4, 3, spoke=10)
        for i in range(10): d(P(f"m_lava{i}", (i % 3 - 1) * 2, 52, 56 + i, 1, 4 + i % 3, 1, "fire", parent="jaw", role="flame", phase=i * .4, off=(-.5, -6, 0), feat=("glow",)))


def form_nerox(kind, d, P, L):
    mx = kind == "max"; cy = 46
    for i in range(6):                                                                                      # glowing rings around the hull, like an abyssal fish
        d(P(f"m_band{i}", 0, cy + 11, 20 - i * 8, 29, 1, 2, "glow", parent="hull", off=(-14.5, 0, -1), feat=("glow",)))
        d(P(f"m_bandTop{i}", 0, cy + 24, 20 - i * 8, 18, 5, 6, "plate" if i % 2 else "plate2", parent="hull", off=(-9, 0, -3), feat=("bands", "spots")))
    for k in range(2 + mx):                                                                             # kraken tendrils curl up from the back
        for s in (-1, 1):
            tendril(d, P, f"m_krak{k}{'L' if s < 0 else 'R'}", (s * (8 + k * 3), cy + 22, 14 - k * 9), [-40, -10, 25, 55, 85, 110, 130][: 7 if mx else 5], 7, 7, 3, ("tent", "tent2"), "hull", roll=s * (28 + k * 24), tip="glow", phase0=k * .8)
    for s, n in ((-1, "L"), (1, "R")):
        d(P(f"m_finBig{n}", s * 14, cy + 3, 8, 34, 2, 18, "orca", parent="hull", role="sway", phase=s, off=(0, -1, -9) if s > 0 else (-34, -1, -9), rot=(0, 0, s * -22), feat=("veins",)))
        d(P(f"m_finGlow{n}", s * 36, cy - 6, 8, 2, 1, 16, "glow", parent="hull", role="sway", phase=s, off=(-1, 0, -8), feat=("glow",)))
        d(P(f"m_maw{n}", s * 5, cy - 2, 55, 3, 3, 14, "glow", parent="jawL", off=(-1.5, 0, 0), feat=("glow",)))
    d(P("m_sail", 0, cy + 28, -2, 2, 26, 22, "orca", parent="hull", off=(-1, 0, -11), rot=(-10, 0, 0), feat=("veins",)))
    d(P("m_sailEdge", 0, cy + 50, -4, 2, 3, 20, "glow", parent="hull", off=(-1, 0, -10), rot=(-10, 0, 0), feat=("glow",)))
    if mx:
        for i in range(10):                                                                                 # crown of horns ringing the skull
            a = math.radians(i * 36)
            d(P(f"m_horn{i}", 10 * math.cos(a), cy + 18 + 4 * math.sin(a), 44, 3, 12 + (i % 2) * 6, 3, "horn2" if i % 2 else "horn", parent="skull", off=(-1.5, 0, -1.5), rot=(-25, 0, math.degrees(a) - 90 if False else (i - 4.5) * 9)))
        ring(d, P, "disc", "glow", "silver", 26, 0, cy + 40, 30, 18, 4, 4, 2, spoke=8)
        for z in (-8, -16):
            d(P(f"m_fluke{z}", 0, cy + 4, z - 64, 40, 2, 12, "orca", parent="tail3", role="tail2", phase=3, off=(-20, 0, -6), feat=("veins",)))
        for i in range(8): d(P(f"m_bellySpike{i}", ((i % 2) * 2 - 1) * 6, cy - 2, 20 - i * 6, 3, 6, 3, "horn", parent="hull", off=(-1.5, -6, -1.5), rot=(0, 0, ((i % 2) * 2 - 1) * 20)))


def form_vorthrax(kind, d, P, L):
    mx = kind == "max"
    for s, n, role in ((-1, "L", "legB"), (1, "R", "legA")):                                                # the alien's second pair of arms
        d(L(f"m_uarm{n}", s * 18, 70, 12, 7, 14, 7, "skin2", role=role, feat=("veins",)))
        d(L(f"m_farm{n}", s * 18, 56, 18, 6, 14, 6, "skin", parent=f"m_uarm{n}", role="kneeB" if s < 0 else "kneeA", feat=("veins",)))
        d(P(f"m_hand{n}", s * 18, 43, 22, 7, 5, 6, "skin2", parent=f"m_uarm{n}", off=(-3.5, 0, -3)))
        for k in (-2, 0, 2): d(P(f"m_claw{n}{k}", s * 18 + k, 42, 27, 1, 2, 8, "bone", parent=f"m_uarm{n}", off=(-.5, 0, 0)))
        for i in range(6):                                                                                  # crystal wings: fans of blades from the shoulder blades
            ln = 30 - i * 3
            d(P(f"m_cwing{n}{i}", s * 10, 92 - i * 4, -2, 3, ln, 2, "crystal" if i % 2 == 0 else "crystal2", parent="torso", role="wingTipL" if s < 0 else "wingTipR", phase=i * .1, off=(-1.5, 0, -1), rot=(-12, 0, s * (50 - i * 9)), feat=("glow",)))
        d(P(f"m_pauldron{n}", s * 26, 96, 6, 12, 8, 14, "plate2", parent="torso", off=(-6, 0, -7), feat=("bands",)))
    for i in range(4): d(P(f"m_chestCage{i}", 0, 70 + i * 6, 18.7, 20, 1, 2, "plate", parent="torso", off=(-10, 0, 0), feat=("bands",)))
    d(P("m_coreBig", 0, 74, 19.3, 16, 16, 1, "glow", parent="torso", off=(-8, 0, 0), feat=("glowface",), role="pulse"))
    d(P("m_clubTail", 0, 28, -146, 14, 14, 18, "plate", parent="tail9", role="tail2", phase=6, off=(-7, 0, -9), feat=("bands", "spots")))
    for i in range(5): d(P(f"m_clubSpike{i}", (i - 2) * 5, 36, -146, 2, 8, 2, "crystal", parent="tail9", role="tail2", phase=6, off=(-1, 0, -1), feat=("glow",)))
    if mx:
        ring(d, P, "halo", "crystal", "crystal2", 24, 0, 122, 30, 14, 5, 5, 3, spoke=12)
        for i in range(9):                                                                                  # a spine of giant crystals
            d(P(f"m_giant{i}", 0, 96 - i * 5, 10 - i * 8, 7, 22 - i, 7, "crystal2" if i % 2 else "crystal", parent="torso", role="sway", phase=i * .3, off=(-3.5, 0, -3.5), rot=(-8, 0, 0), feat=("glow",)))
        d(P("m_thirdEye", 0, 118, 52, 5, 5, 1, "eye", parent="skull", off=(-2.5, 0, 0), feat=("glowface",), role="pulse"))
        for s, n in ((-1, "L"), (1, "R")):
            d(P(f"m_cannon{n}", s * 32, 104, 8, 6, 6, 18, "plate", parent="torso", off=(-3, 0, -2), feat=("bands",)))
            d(P(f"m_cannonGlow{n}", s * 32, 105, 26, 4, 4, 2, "glow", parent="torso", off=(-2, 0, 0), feat=("glow",), role="pulse"))
            for k in range(3): d(P(f"m_legPlate{n}{k}", s * 25.5, 58 - k * 10, -4, 2, 8, 14, "plate2", parent="pelvis", off=(-1, 0, -7), feat=("bands",)))


def form_amaterasu(kind, d, P, L):
    from mythics import chain
    mx = kind == "max"
    extra = range(9, 12 + 4 * mx)                                                                           # three more tails in Mega, seven more in MAX
    for k in extra:
        a = (k - 10.5 - (2 if mx else 0)) * 17.0 if False else ((k - 9) - (1 if not mx else 3)) * 17.0
        end, prev = chain(d, P, f"m_tail{k}_", (0, 40, -20), [-60, -42, -24, -8, 6, 14], 9, 8, 3, ("white", "fur", "white"), "body", role="tail2", phase0=k * .35, roll=a, feat=("veins",))
        ex, ey, ez = end
        d(P(f"m_tailTip{k}", ex, ey - 1, ez, 5, 8, 5, "gold", parent=prev, role="tail2", phase=k * .35 + 3, off=(-2.5, 0, -2.5), rot=(10, 0, a), feat=("glow",)))
    d(P("m_breast", 0, 44, 25.2, 12, 10, 1, "gold", parent="chest", feat=("glow", "bands")))
    d(P("m_breastGem", 0, 48, 26, 4, 4, 1, "violet", parent="chest", feat=("glow",), role="pulse"))
    for s, n in ((-1, "L"), (1, "R")):
        d(P(f"m_mask{n}", s * 4.4, 59, 38.6, 4, 6, 1, "gold", parent="skull", feat=("glow", "bands")))
        d(P(f"m_plume{n}", s * 5, 68, 30, 2, 14, 3, "white", parent="skull", role="flame", phase=s, off=(-1, 0, -1.5), rot=(-35, 0, s * 18), feat=("glow",)))
        d(P(f"m_gauntlet{n}", s * 9, 24, 14, 7, 6, 8, "gold", parent="body", off=(-3.5, 0, -4), feat=("glow", "bands")))
        # a second pair of smaller wings below the first
        bx = s * 9; role = "wingL" if s < 0 else "wingR"
        d(P(f"m_wing2Base{n}", bx, 44, 0, 4, 4, 4, "gold", role=role, phase=.5, off=(-2, -2, -2)))
        for k in range(5):
            ln = 34 - k * 4
            d(P(f"m_wing2Feather{n}{k}", bx, 44 - k * .5, 0, ln, 2, 6, "white" if k % 2 == 0 else "gold2", parent=f"m_wing2Base{n}", role="wingTipL" if s < 0 else "wingTipR", phase=.5 + k * .05, off=(0, -1, -3) if s > 0 else (-ln, -1, -3), rot=(0, s * (k * 8 - 4), -s * (k * 1.4 + 3)), feat=("veins", "stripes")))
    ring(d, P, "sun", "gold", "violet", 20, 0, 82, 14, 16, 4, 4, 2, spoke=9)
    if mx:
        for pair in range(2):                                                                               # MAX: six wings in all
            for s, n in ((-1, "L"), (1, "R")):
                bx = s * 8; role = "wingL" if s < 0 else "wingR"; y = 54 + pair * 6
                d(P(f"m_wing3Base{n}{pair}", bx, y, 14, 4, 4, 4, "gold", role=role, phase=.9 + pair * .4, off=(-2, -2, -2)))
                for k in range(5):
                    ln = 30 - k * 3 - pair * 4
                    d(P(f"m_wing3Feather{n}{pair}{k}", bx, y - k * .5, 14, ln, 2, 5, "gold" if k % 2 == 0 else "white", parent=f"m_wing3Base{n}{pair}", role="wingTipL" if s < 0 else "wingTipR", phase=.9 + pair * .4 + k * .05,
                        off=(0, -1, -2.5) if s > 0 else (-ln, -1, -2.5), rot=(0, s * (k * 7 - 3), -s * (k * 1.2 + 10 + pair * 14)), feat=("glow",) if k % 2 == 0 else ("veins",)))
        for i in range(8):                                                                                  # crown of golden blades
            a = math.radians(i * 45)
            d(P(f"m_blade{i}", 9 * math.cos(a), 78 + 9 * math.sin(a), 20, 2, 16, 2, "gold" if i % 2 else "white", parent="halo", off=(-1, 0, -1), rot=(0, 0, math.degrees(a) - 90), feat=("glow",)))
        ring(d, P, "disc2", "violet", "gold", 30, 0, 82, 12, 20, 3, 3, 2, role="spin")


def form_cheroxa(kind, d, P, L):
    from mythics import chain
    mx = kind == "max"
    # head C buds from the back: a third mouth, two more eyes
    d(P("m_neckC0", 0, 34, 12, 9, 12, 9, "mut", parent="body", role="neck", phase=2, off=(-4.5, 0, -4.5), rot=(-8, 0, 0), feat=("veins", "spots")))
    d(P("m_neckC1", 0, 45, 12, 8, 10, 8, "mut", parent="m_neckC0", role="neck", phase=2.4, off=(-4, 0, -4), rot=(10, 0, 0), feat=("veins",)))
    d(P("m_skullC", 0, 54, 14, 13, 9, 14, "skin", parent="m_neckC1", role="head", off=(-6.5, 0, -4), rot=(20, 0, 0), feat=("spots", "veins")))
    d(P("m_snoutC", 0, 54, 28, 9, 6, 14, "skin2", parent="m_skullC", off=(-4.5, 0, -3)))
    d(P("m_jawC", 0, 51, 27, 9, 3, 14, "belly", parent="m_skullC", role="jaw", off=(-4.5, 0, -3), rot=(12, 0, 0)))
    for i in range(4):
        for s in (-1, 1): d(P(f"m_toothC{i}{'L' if s < 0 else 'R'}", s * 3.5, 55, 30 + i * 3, 1, 3, 1, "tooth", parent="m_skullC", off=(-.5, -3, -.5)))
    for s, n in ((-1, "L"), (1, "R")):
        d(P(f"m_eyeC{n}", s * 5.6, 59, 24, 1, 3, 3, "eye", parent="m_skullC", feat=("glowface",), role="pulse"))
        d(P(f"m_cheekEye{n}", s * 10.1, 34, 52, 1, 2, 2, "eye", parent="skullA", feat=("glowface",)))
    for i in range(6 if not mx else 10):                                                                    # radioactive crystals bursting through the hide
        x = ((i * 53) % 21) - 10
        d(P(f"m_crystal{i}", x, 33, 24 - i * (4 if not mx else 5), 4, 12 + (i % 3) * 5, 4, "rad" if i % 2 else "glow", parent="body", off=(-2, 0, -2), rot=(-8, 0, x * 1.5), feat=("glow",), role="pulse"))
    for i in range(5):                                                                                      # ribs breaking out of the flanks
        for s, n in ((-1, "L"), (1, "R")):
            d(P(f"m_rib{n}{i}", s * 15.6, 20 + (i % 2) * 2, 20 - i * 9, 2, 12, 2, "tooth", parent="body", off=(-1, 0, -1), rot=(0, 0, s * 25)))
    if mx:
        d(P("m_neckD0", 0, 34, -12, 9, 11, 9, "mut", parent="body", role="neck", phase=3, off=(-4.5, 0, -4.5), rot=(0, 0, 14), feat=("veins", "spots")))
        d(P("m_skullD", 0, 44, -12, 11, 8, 12, "skin", parent="m_neckD0", role="head", off=(-5.5, 0, -3), rot=(15, 0, 14), feat=("spots", "veins")))
        d(P("m_snoutD", 0, 44, 0, 8, 5, 10, "skin2", parent="m_skullD", off=(-4, 0, -2), rot=(0, 0, 0)))
        d(P("m_jawD", 0, 41, -1, 8, 3, 10, "belly", parent="m_skullD", role="jaw", off=(-4, 0, -2), rot=(10, 0, 0)))
        for s in (-1, 1): d(P(f"m_eyeD{'L' if s < 0 else 'R'}", s * 4.7, 48, -4, 1, 3, 3, "eye", parent="m_skullD", feat=("glowface",)))
        for i in range(10):                                                                                 # eyes all over the body, all of them looking
            d(P(f"m_bodyEye{i}", ((-1) ** i) * 15.2, 18 + (i % 4) * 3, 24 - i * 5.5, 1, 3, 3, "eye", parent="body", feat=("glowface",), role="pulse", phase=i * .6))
        for i in range(4):                                                                                  # the tail splits in two
            d(P(f"m_tail2{i}", 8 + i * 1.5, 14 - i * .6, -64 - i * 10, 9 - i * 2, 9 - i * 2, 10, "skin" if i % 2 else "skin2", parent="tail0", role="tail2", phase=i * .5 + 1, off=(-4, 0, -5), feat=("spots",)))
        d(P("m_tail2Bulb", 10, 12, -104, 8, 8, 9, "rad", parent="tail0", role="tail2", phase=3, off=(-4, 0, -4), feat=("glow",)))
        d(P("m_crater", 0, 33, -6, 12, 2, 12, "rad", parent="body", off=(-6, 0, -6), feat=("glow",), role="pulse"))
        for i in range(8):
            d(P(f"m_geyser{i}", 0, 36 + i * 3, -6, 2, 3, 2, "rad", parent="body", role="flame", phase=i * .6, off=(-1, 0, -1), feat=("glow",)))


# ---------------------------------------------------------------------------------------------------- hierarchy fix
def _rm(a, b, c):
    """Minecraft part rotation (radians) as a 3x3 matrix: Rz * Ry * Rx."""
    ca, sa, cb, sb, cc, sc = math.cos(a), math.sin(a), math.cos(b), math.sin(b), math.cos(c), math.sin(c)
    return [[cc * cb, cc * sb * sa - sc * ca, cc * sb * ca + sc * sa],
            [sc * cb, sc * sb * sa + cc * ca, sc * sb * ca - cc * sa],
            [-sb, cb * sa, cb * ca]]

def _mm(A, B): return [[sum(A[i][k] * B[k][j] for k in range(3)) for j in range(3)] for i in range(3)]
def _T(A): return [[A[j][i] for j in range(3)] for i in range(3)]
def _mv(A, v): return [sum(A[i][k] * v[k] for k in range(3)) for i in range(3)]

def fix(parts):
    """The runtime turns a child's absolute 'at' into an offset inside the parent's ROTATED frame, so anything parented to a rotated part drifts.
    Re-derive every 'at' and 'rot' so each pivot lands where it was authored and each part keeps the authored (world) rotation."""
    by = {}; I = [[1, 0, 0], [0, 1, 0], [0, 0, 1]]
    for p in parts:
        par = by.get(p["parent"]) if p["parent"] else None
        world_at = list(p["at"]); p["at_world"] = list(world_at); rw = _rm(*[math.radians(v) for v in p["rot"]])
        if par is None:
            p["_w"] = (world_at, rw); by[p["name"]] = p; continue
        pw, prw = par["_w"]
        d_model = [world_at[0] - pw[0], -(world_at[1] - pw[1]), -(world_at[2] - pw[2])]        # authored delta in model axes
        loc = _mv(_T(prw), d_model)                                                           # into the parent's frame
        pa = par["at"]                                                                       # the (already fixed) parent 'at'
        p["at"] = [round(pa[0] + loc[0], 2), round(pa[1] - loc[1], 2), round(pa[2] - loc[2], 2)]
        r = _mm(_T(prw), rw)
        b = math.asin(max(-1, min(1, -r[2][0])))
        if abs(math.cos(b)) > 1e-6: a = math.atan2(r[2][1], r[2][2]); c = math.atan2(r[1][0], r[0][0])
        else: a = math.atan2(-r[1][2], r[1][1]); c = 0
        p["rot"] = [round(math.degrees(a), 2), round(math.degrees(b), 2), round(math.degrees(c), 2)]
        p["_w"] = (world_at, rw); by[p["name"]] = p
    for p in parts: p.pop("_w", None)


def eyes(sid, d, P):
    """Big, readable eyes: a glowing eyeball with a dark slit pupil, on every Mythic (and so on every Mega / MAX form)."""
    cy = 46
    for s, n in ((-1, "L"), (1, "R")):
        def eye(par, x, y, z, front, w, h, pc, pw, ph, tag="e"):
            if front:   # facing forward (+z)
                d(P(f"{tag}_ball{n}", s * x, y, z, w, h, 1, "eye", parent=par, off=(-w / 2, 0, 0), feat=("glowface", "glow")))
                d(P(f"{tag}_pupil{n}", s * x, y + (h - ph) / 2, z + .6, pw, ph, 1, pc, parent=par, off=(-pw / 2, 0, 0)))
            else:       # facing sideways
                d(P(f"{tag}_ball{n}", s * x, y, z, 1, h, w, "eye", parent=par, off=(-.5, 0, -w / 2), feat=("glowface", "glow")))
                d(P(f"{tag}_pupil{n}", s * (x + .6), y + (h - ph) / 2, z, 1, ph, pw, pc, parent=par, off=(-.5, 0, -pw / 2)))
        if sid == "drakon": eye("skull", 7.5, 68, 48.2, True, 7, 6, "black", 2, 5)
        elif sid == "nerox": eye("skull", 14.2, cy + 7, 42, False, 9, 9, "orca", 3, 7)
        elif sid == "vorthrax": eye("skull", 7.8, 109, 48, False, 10, 8, "plate", 2, 7)
        elif sid == "amaterasu": eye("skull", 6.5, 61, 41.6, True, 8, 7, "black", 2, 5)
        elif sid == "cheroxa":
            eye("skullA", 10.2, 36, 46, False, 7, 6, "scute", 2, 4, "eA")
            eye("skullB", 7.8, 59.5, 40, False, 7, 6, "scute", 2, 4, "eB")
