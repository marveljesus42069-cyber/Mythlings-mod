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
        d(P(f"x_horn{n}", s * 3, 66, 36, 2, 12, 2, "gold", parent="skull", off=(-1, 0, -1), rot=(-30, 0, s * 12), feat=("glow",)))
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
    d(P("x_foreRunes", 0, 61, 38.6, 5, 1, 1, "violet", parent="skull", off=(-2.5, 0, 0), feat=("glow",)))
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
