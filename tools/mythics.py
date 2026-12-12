"""The four MYTHICS, the rarest tier. Same DSL as kaiju.py (x sideways, y UP, z FORWARD, authoring px; rot x>0 leans a limb forward, y rot... roll z>0 leans toward +x).
  DRAKON      (FLAME)   wolf + dragon + scorpion: black-furred wolf body, crimson markings, great bat-dragon wings, a segmented scorpion tail arched over its back.
  NEROX       (TIDE)    octopus + orca + rhino + shark: orca-black hull with a shark head, armoured rhino brow and horn, walks on eight tentacles.
  VORTHRAX    (SHADE)   an unnamed kaiju crossed with an unnamed alien: armoured reptile frame, long alien skull, glowing violet crystal plates, energy maw.
  AMATERASU   (RADIANT) dark kitsune + kitsune + celestial lion + griffin: black-and-white lion-fox, nine great tails, golden griffin wings, a halo."""
import math
import mythic_detail as DT


def chain(d, P, prefix, p0, thetas, seg, w0, w1, cols, parent, role="wave", phase0=0.0, feat=(), roll=0.0, glow_from=None, glow_col=None):
    """A bent chain of boxes. p0=(x,y,z) start, thetas = pitch (deg, + leans forward) of each segment, seg = length. Returns (end point, last name)."""
    x, y, z = p0; prev = parent; n = len(thetas)
    for i, th in enumerate(thetas):
        w = w0 + (w1 - w0) * i / max(1, n - 1)
        col = cols[i % len(cols)]; ft = feat
        if glow_from is not None and i >= glow_from: col = glow_col; ft = ("glow",)
        d(P(f"{prefix}{i}", x, y, z, w, seg + 1, w, col, parent=prev, role=role, phase=phase0 + i * .45, off=(-w / 2, 0, -w / 2), rot=(th, 0, roll), feat=ft))
        a = math.radians(th); r = math.radians(roll)
        y += seg * math.cos(a) * math.cos(r); z += seg * math.sin(a); x += seg * math.cos(a) * math.sin(r)
        prev = f"{prefix}{i}"
    return (x, y, z), prev



TEX = 1024
HEIGHT = {"drakon": 76, "nerox": 70, "vorthrax": 118, "amaterasu": 72, "cheroxa": 54, "eclydrax": 82}      # tallest authored y (px) of each base model, for the form crowns
SIZE = {"mega": 1.25, "max": 1.6}

def nm(n, kind): return n if not kind else f"{kind}_{n}"

def _hexmix(h, to, t):
    a = [int(h[i:i + 2], 16) for i in (1, 3, 5)]; b = [int(to[i:i + 2], 16) for i in (1, 3, 5)]
    return "#%02x%02x%02x" % tuple(int(round(x + (y - x) * t)) for x, y in zip(a, b))

def pal(kind, d):
    """Mega: brighter and more luminous. MAX: dark plated bodies with a hot, saturated core."""
    if not kind: return d
    q = dict(d)
    for k, v in d.items():
        if not (isinstance(v, str) and v.startswith("#")): continue
        if k in ("glow", "accent", "crystal", "crystal2", "violet", "gold", "crimson", "fire", "venom", "eye"):
            q[k] = _hexmix(v, "#ffffff", .18 if kind == "mega" else .08)
        else:
            q[k] = _hexmix(v, "#ffffff", .14) if kind == "mega" else _hexmix(v, "#000000", .30)
    return q

def extras(d, P, kind, sid, top):
    """What makes a Mega / MAX body: an orbiting ring of light, a crown of spires, a ground sigil; MAX adds a second ring and a halo of blades."""
    if not kind: return
    mx = kind == "max"; col = {"drakon": "crimson", "nerox": "glow", "vorthrax": "crystal", "amaterasu": "gold", "cheroxa": "rad", "eclydrax": "glow"}[sid]; col2 = {"drakon": "fire", "nerox": "silver", "vorthrax": "crystal2", "amaterasu": "violet", "cheroxa": "mut", "eclydrax": "accent"}[sid]
    d(P("aura", 0, top * .55, 0, 1, 1, 1, col, role="orbit"))
    n = 14 if mx else 10; R = {"vorthrax": 38, "cheroxa": 42}.get(sid, 30)
    for i in range(n):
        a = math.radians(i * 360 / n)
        d(P(f"auraBead{i}", R * math.cos(a), top * .55 + (i % 3) * 3, R * math.sin(a), 3, 3, 3, col if i % 2 == 0 else col2, parent="aura", off=(-1.5, -1.5, -1.5), feat=("glow",)))
    d(P("sigil", 0, 0, 0, 1, 1, 1, col, role="orbit", phase=1))
    for i in range(8 if not mx else 12):
        a = math.radians(i * 360 / (8 if not mx else 12)); r = {"vorthrax": 44, "cheroxa": 48}.get(sid, 34)
        d(P(f"sigilRune{i}", r * math.cos(a), 0, r * math.sin(a), 5, 1, 5, col if i % 2 == 0 else col2, parent="sigil", off=(-2.5, 0, -2.5), feat=("glow",)))
    for i in range(5 if not mx else 9):                                                                    # a crown of floating spires above the head
        a = math.radians(i * 360 / (5 if not mx else 9))
        d(P(f"crownSpire{i}", 9 * math.cos(a), top + 6 + (i % 2) * 3, 9 * math.sin(a), 2, 8 + (i % 2) * 4, 2, col2, parent="aura", off=(-1, 0, -1), feat=("glow",)))
    if mx:
        for i in range(6): d(P(f"blade{i}", 16 * math.cos(i * 1.047), top * .8, 16 * math.sin(i * 1.047), 2, 14, 2, col, parent="aura", off=(-1, 0, -1), rot=(0, 0, 10 * (i % 2 * 2 - 1)), feat=("glow",)))

# ============================================================================================================== DRAKON
def drakon(P, L, species, kind=None):
    D = []; d = D.append
    for z, sides in ((16, (("L", "legA"), ("R", "legB"))), (-16, (("L", "legB"), ("R", "legA")))):          # four wolf legs, digitigrade
        for n, role in sides:
            s = -1 if n == "L" else 1; t = f"{'F' if z > 0 else 'B'}{n}"
            d(L(f"thigh{t}", s * 11, 36, z, 9, 17, 10, "fur", role=role, feat=("veins",)))
            d(L(f"shin{t}", s * 11, 20, z - 1, 6, 12, 6, "fur2", parent=f"thigh{t}", feat=("veins",)))
            d(P(f"paw{t}", s * 11, 0, z + 2, 8, 5, 12, "fur", parent=f"shin{t}", off=(-4, 0, -6)))
            for k in (-2, 0, 2): d(P(f"claw{t}{k}", s * 11 + k * 1.5, 0, z + 9, 2, 3, 5, "bone", parent=f"paw{t}", off=(-1, 0, 0)))
            d(P(f"stripe{t}", s * 14.6, 33, z, 1, 12, 5, "crimson", parent=f"thigh{t}", feat=("glow",)))
    d(P("barrel", 0, 36, 0, 22, 19, 42, "fur", feat=("veins", "stripes")))                                 # chest + flank
    d(P("chest", 0, 38, 20, 24, 22, 14, "fur2", parent="barrel", feat=("veins",)))
    d(P("belly", 0, 35, 0, 16, 3, 40, "ember", parent="barrel", feat=("stripes",)))
    for i in range(7):                                                                                      # crimson markings along the flanks and spine
        d(P(f"mark{i}", 0, 55, 18 - i * 6, 8 - (i % 2) * 3, 1, 4, "crimson", parent="barrel", feat=("glow",)))
    for s, n in ((-1, "L"), (1, "R")):
        for i in range(4): d(P(f"flank{n}{i}", s * 11.4, 40 + (i % 2) * 6, 12 - i * 9, 1, 3, 7, "crimson", parent="barrel", feat=("glow",)))
    for i in range(8): d(P(f"ruff{i}", (i - 3.5) * 3, 56 + (i % 2) * 2, 26, 3, 6 + (i % 3) * 2, 3, "fur2" if i % 2 else "crimson", parent="chest", role="sway", phase=i * .4, off=(-1.5, 0, -1.5), rot=(-8, 0, (i - 3.5) * 4)))
    # neck + wolf head
    d(P("neck", 0, 52, 28, 14, 14, 12, "fur", parent="chest", role="wave", off=(-7, 0, -6), rot=(18, 0, 0)))
    d(P("skull", 0, 60, 38, 20, 16, 18, "fur2", parent="neck", role="head", off=(-10, 0, -8), feat=("veins",)))
    d(P("snout", 0, 60, 48, 11, 9, 17, "fur", parent="skull", off=(-5.5, 0, 0)))
    d(P("snoutBridge", 0, 69, 50, 9, 2, 14, "fur", parent="skull", off=(-4.5, 0, 0)))
    d(P("nose", 0, 63, 64.5, 6, 5, 3, "black", parent="skull", off=(-3, 0, 0)))
    d(P("jaw", 0, 60, 46, 9, 4, 17, "fur2", parent="skull", off=(-4.5, -4, 0), rot=(-14, 0, 0)))
    d(P("fireMaw", 0, 60, 47, 7, 2, 13, "fire", parent="skull", off=(-3.5, -1, 0), feat=("glow",)))
    for s, n in ((-1, "L"), (1, "R")):
        d(P(f"ear{n}", s * 7, 76, 34, 5, 11, 3, "fur", parent="skull", role="sway", phase=s, off=(-2.5, 0, -1.5), rot=(-6, 0, s * 10)))
        d(P(f"earIn{n}", s * 7, 76, 36, 3, 8, 1, "crimson", parent="skull", off=(-1.5, 0, 0), rot=(-6, 0, s * 10)))
        d(P(f"eye{n}", s * 6.5, 70, 48, 3, 2, 1, "eye", parent="skull", off=(-1.5, 0, 0), feat=("glowface",)))
        d(P(f"brow{n}", s * 6.5, 72, 47, 6, 2, 5, "fur2", parent="skull", off=(-3, 0, -1)))
        d(P(f"horn{n}", s * 8, 74, 32, 4, 14, 4, "horn", parent="skull", off=(-2, 0, -2), rot=(-60, 0, s * 14)))
        for i in range(4):
            d(P(f"fang{n}{i}", s * 4.5, 60, 52 + i * 3, 1, 3, 1, "bone", parent="skull", off=(-.5, -3, -.5)))
            d(P(f"lfang{n}{i}", s * 3.8, 60.5, 50 + i * 3, 1, 2, 1, "bone", parent="jaw", off=(-.5, 0, -.5)))
    # dragon wings: arm, finger bones, membrane sails (alien_dragon pattern: sails share the base's role so they flap together)
    for s, n, role in ((-1, "L", "wingL"), (1, "R", "wingR")):
        bx = s * 12
        d(P(f"wingBase{n}", bx, 58, 12, 5, 5, 5, "bone", role=role, off=(-2.5, -2.5, -2.5)))
        arm = 30
        d(P(f"wingArm{n}", bx, 60, 12, arm, 3, 3, "fur2", parent=f"wingBase{n}", role=role, off=(0, -1.5, -1.5) if s > 0 else (-arm, -1.5, -1.5), feat=("veins",)))
        d(P(f"wingFore{n}", s * (12 + arm - 2), 60, 12, 3, 22, 3, "fur2", parent=f"wingBase{n}", role=role, off=(-1.5, 0, -1.5), rot=(0, 0, s * -8)))
        d(P(f"wingClaw{n}", s * (12 + arm - 2), 82, 12, 2, 6, 2, "bone", parent=f"wingBase{n}", role=role, off=(-1, 0, -1), rot=(-30, 0, 0)))
        rows = [(12, 22), (8, 40), (4, 46), (0, 48), (-4, 46), (-8, 42), (-12, 34), (-16, 26)]
        for k, (z0, ln) in enumerate(rows):                                                                 # membrane panels fanned from the wrist like real bat wings
            d(P(f"sail{n}{k}", bx, 58.5 - k * 0.45, 12, ln, 2, 5, "mem" if k % 2 == 0 else "mem2", parent=f"wingBase{n}", role=role, phase=.1 + k * .05,
                off=(0, -1, -2.5) if s > 0 else (-ln, -1, -2.5), rot=(0, s * (k - 1) * 7, -s * k * 1.5), feat=("veins", "spots")))
        for k in range(4):                                                                                  # finger bones along the fan edges
            ln = 44 - k * 3
            d(P(f"finger{n}{k}", bx, 60.2, 12, ln, 2, 2, "bone", parent=f"wingBase{n}", role=role, off=(0, -1, -1) if s > 0 else (-ln, -1, -1), rot=(0, s * (k * 14 + 2), -s * k * 2), phase=.1 + k * .05))
        d(P(f"wingGlow{n}", s * 30, 61, 4, 3, 1, 8, "crimson", parent=f"wingBase{n}", role=role, off=(-1.5, -.5, -4), feat=("glow",)))
    # scorpion tail: eight armoured segments arching over the back, a bulb, then a down-curved stinger
    for i in range(3): d(P(f"tailRoot{i}", 0, 44 + i * 2, -22 - i * 5, 11 - i * 2, 10, 7, "fur", parent="barrel", role="wave", phase=i * .4, off=(-(11 - i * 2) / 2, 0, -4)))
    thetas = [-100, -78, -54, -30, -6, 18, 42, 66, 92]
    end, prev = chain(d, P, "scorp", (0, 50, -36), thetas, 10, 9, 5, ("plate", "plate2"), "barrel", role="tail", phase0=0.3, feat=("bands", "veins"))
    ex, ey, ez = end
    d(P("bulb", ex, ey, ez + 2, 10, 10, 10, "venom", parent=prev, role="tail", phase=5.5, off=(-5, -5, -5), feat=("glow",)))
    d(P("bulbPlate", ex, ey + 5, ez + 2, 12, 3, 8, "plate", parent=prev, role="tail", phase=5.5, off=(-6, 0, -4)))
    d(P("stinger", ex, ey - 3, ez + 6, 5, 15, 5, "bone", parent=prev, role="tail", phase=5.6, off=(-2.5, 0, -2.5), rot=(140, 0, 0)))
    d(P("stingTip", ex, ey - 14.5, ez + 15.6, 3, 10, 3, "venom", parent=prev, role="tail", phase=5.7, off=(-1.5, 0, -1.5), rot=(168, 0, 0), feat=("glow",)))
    d(P("stingBarbL", ex - 2.5, ey - 11, ez + 13, 1, 6, 2, "bone", parent=prev, role="tail", phase=5.7, off=(-.5, 0, -1), rot=(140, 0, 30)))
    d(P("stingBarbR", ex + 2.5, ey - 11, ez + 13, 1, 6, 2, "bone", parent=prev, role="tail", phase=5.7, off=(-.5, 0, -1), rot=(140, 0, -30)))
    DT.drakon(d, P, L)
    DT.eyes("drakon", d, P)
    if kind: DT.form_drakon(kind, d, P, L)
    extras(d, P, kind, "drakon", HEIGHT["drakon"])
    species(nm("drakon", kind), TEX, 26, pal(kind, dict(fur="#17141a", fur2="#2c2430", crimson="#c4162c", ember="#7a1020", fire="#ff7a1a", eye="#ff2a2a", bone="#e6dcc8", horn="#3a2a2a",
            mem="#5c0f1c", mem2="#8a1a2e", plate="#241a22", plate2="#42202c", venom="#ff4a3a", black="#0a0810", glow="#ff3a2a", accent="#c4162c", spot="#ff5a2a", belly="#7a1020", band="#10080c")), D,
            shiny_override=dict(fur="#e8e2ee", fur2="#bdb4cc", crimson="#2a8cff", ember="#1a3a7a", fire="#7ad0ff", eye="#3affc8", horn="#8aa0c0", mem="#1c3c7a", mem2="#2e5cb0",
                                plate="#a8b4d0", plate2="#6a7aa8", venom="#3affc8", glow="#3ab0ff", accent="#2a8cff", spot="#7ad0ff", belly="#1a3a7a", band="#6a7aa8"))


# ============================================================================================================== NEROX
def nerox(P, L, species, kind=None):
    D = []; d = D.append
    cy = 46                                                                                                 # the hull floats on eight tentacles
    d(P("hull", 0, cy, 0, 28, 24, 52, "orca", feat=("veins",)))
    d(P("belly", 0, cy - 1, 2, 22, 4, 46, "white", parent="hull", feat=("belly",)))
    d(P("flank", 0, cy + 4, -6, 29, 10, 26, "shark", parent="hull", feat=("stripes", "veins")))
    for s, n in ((-1, "L"), (1, "R")):
        d(P(f"patch{n}", s * 14.2, cy + 11, 10, 1, 6, 14, "white", parent="hull"))                          # the orca's white eye/flank patches
        d(P(f"saddle{n}", s * 14.2, cy + 5, -16, 1, 8, 14, "silver", parent="hull", feat=("spots",)))
    for i in range(5):                                                                                      # rhino armour plates over the back
        d(P(f"armor{i}", 0, cy + 24, 20 - i * 10, 24 - i * 2, 4, 9, "plate" if i % 2 == 0 else "plate2", parent="hull", off=(-(24 - i * 2) / 2, 0, -4.5), feat=("bands", "spots")))
    d(P("dorsal", 0, cy + 26, -12, 3, 20, 14, "orca", parent="hull", off=(-1.5, 0, -7), rot=(-16, 0, 0), feat=("veins",)))
    d(P("dorsalEdge", 0, cy + 30, -17, 1, 14, 4, "silver", parent="hull", off=(-.5, 0, -2), rot=(-16, 0, 0)))
    for s, n in ((-1, "L"), (1, "R")):
        d(P(f"fin{n}", s * 14, cy + 2, 10, 20, 2, 12, "orca", parent="hull", role="sway", phase=s, off=(0, -1, -6) if s > 0 else (-20, -1, -6), rot=(0, 0, s * -18), feat=("veins",)))
        d(P(f"finTip{n}", s * 30, cy - 2, 8, 6, 1, 7, "silver", parent="hull", role="sway", phase=s, off=(-3, 0, -3)))
    # head: broad shark head, rhino brow armour and horns, orca melon that glows for echolocation
    d(P("neck", 0, cy + 2, 28, 26, 20, 10, "orca", parent="hull"))
    d(P("skull", 0, cy + 2, 40, 28, 22, 18, "shark", parent="neck", role="head", off=(-14, 0, -9), feat=("veins",)))
    d(P("melon", 0, cy + 17, 42, 14, 6, 10, "orca", parent="skull", off=(-7, 0, -5)))
    d(P("sonar", 0, cy + 22, 42, 8, 1, 8, "glow", parent="skull", off=(-4, 0, -4), feat=("glow",)))
    d(P("snout", 0, cy + 2, 52, 24, 14, 16, "shark", parent="skull", off=(-12, 0, -2)))
    d(P("jawU", 0, cy + 2, 56, 26, 4, 14, "white", parent="skull", off=(-13, 0, -4)))
    d(P("jawL", 0, cy - 5, 50, 24, 4, 24, "white", parent="skull", off=(-12, 0, -4), rot=(-12, 0, 0)))
    for r_ in range(2):
        for i in range(8):
            d(P(f"toothU{r_}{i}", (i - 3.5) * 3, cy + 1 - r_, 56 + r_ * 3, 1, 4, 1, "tooth", parent="skull", off=(-.5, -4, -.5)))
            d(P(f"toothL{r_}{i}", (i - 3.5) * 2.8, cy - 3, 54 + r_ * 3, 1, 4, 1, "tooth", parent="jawL", off=(-.5, 0, -.5)))
    for i in range(3):
        d(P(f"brow{i}", 0, cy + 14 + i * 2, 50 - i * 5, 24 - i * 4, 5, 6, "plate" if i % 2 == 0 else "plate2", parent="skull", off=(-(24 - i * 4) / 2, 0, -3), feat=("bands", "spots")))
    d(P("hornBig", 0, cy + 12, 62, 6, 20, 6, "horn", parent="skull", off=(-3, 0, -3), rot=(-35, 0, 0), feat=("bands",)))
    d(P("hornTip", 0, cy + 27, 74, 3, 9, 3, "horn2", parent="skull", off=(-1.5, 0, -1.5), rot=(-52, 0, 0)))
    d(P("hornSmall", 0, cy + 13, 52, 4, 10, 4, "horn", parent="skull", off=(-2, 0, -2), rot=(-22, 0, 0)))
    for s, n in ((-1, "L"), (1, "R")):
        d(P(f"eye{n}", s * 13.2, cy + 11, 50, 1, 4, 4, "eye", parent="skull", feat=("glowface",)))
        for i in range(3): d(P(f"gill{n}{i}", s * 13.2, cy + 2 + i * 3, 36 - i * 1.5, 1, 2, 6, "plate2", parent="skull"))
    # tail: heavy muscular taper that rises, ending in a shark's vertical caudal fin and orca flukes
    prev = "hull"; z = -26
    for i in range(5):
        w = 26 - i * 4.4; h = 22 - i * 3.6
        d(P(f"tail{i}", 0, cy + 2 + i * 2.2, z, w, h, 10, "orca" if i % 2 == 0 else "shark", parent=prev, role="wave", phase=i * .55, off=(-w / 2, 0, -10), feat=("veins",)))
        prev = f"tail{i}"; z -= 10
    ty = cy + 2 + 4 * 2.2
    d(P("flukeU", 0, ty + 6, z + 2, 3, 20, 11, "orca", parent=prev, role="wave", phase=2.6, off=(-1.5, 0, -8), rot=(-28, 0, 0), feat=("veins",)))
    d(P("flukeD", 0, ty + 3, z + 2, 3, 13, 9, "shark", parent=prev, role="wave", phase=2.6, off=(-1.5, -13, -7), rot=(24, 0, 0)))
    d(P("flukeL", -9, ty + 6, z - 2, 20, 3, 13, "orca", parent=prev, role="wave", phase=2.6, off=(-20, 0, -6), rot=(0, 0, 8)))
    d(P("flukeR", 9, ty + 6, z - 2, 20, 3, 13, "orca", parent=prev, role="wave", phase=2.6, off=(0, 0, -6), rot=(0, 0, -8)))
    d(P("flukeMid", 0, ty + 6, z, 10, 4, 8, "silver", parent=prev, role="wave", phase=2.7, off=(-5, 0, -4)))
    # eight tentacles hang from under the hull and act as legs: three bending segments, suckers glowing
    spots = [(-1, 22), (1, 22), (-1, 10), (1, 10), (-1, -4), (1, -4), (-1, -18), (1, -18)]
    for k, (s, z0) in enumerate(spots):
        n = f"{'L' if s < 0 else 'R'}{k // 2}"; role = "legA" if (k + (k // 2)) % 2 == 0 else "legB"
        sw = 1.0 + 0.35 * (k // 2 == 0 or k // 2 == 3)
        d(L(f"tenA{n}", s * 14, cy + 2, z0, 9, 18, 9, "tent", role=role, feat=("veins",)))
        d(L(f"tenB{n}", s * (17 + sw), cy - 16, z0 + s * 0, 7, 16, 7, "tent2", parent=f"tenA{n}", feat=("spots",)))
        d(L(f"tenC{n}", s * (20 + sw * 2), cy - 31, z0, 5, 14, 5, "tent", parent=f"tenA{n}", feat=("veins",)))
        d(P(f"tenTip{n}", s * (21 + sw * 2), 1, z0 + 1, 4, 4, 8, "tent2", parent=f"tenA{n}", off=(-2, 0, -4)))
        for i in range(3): d(P(f"sucker{n}{i}", s * (14 + i * 2.6 + .5), cy - 4 - i * 14, z0 + 4.6, 2, 2, 1, "glow", parent=f"tenA{n}", feat=("glow",)))
    DT.nerox(d, P, L)
    DT.eyes("nerox", d, P)
    if kind: DT.form_nerox(kind, d, P, L)
    extras(d, P, kind, "nerox", HEIGHT["nerox"])
    species(nm("nerox", kind), TEX, 58, pal(kind, dict(orca="#0e1620", shark="#46607a", white="#eef3f6", silver="#8ea2b2", plate="#7e8a94", plate2="#5a6670", horn="#d8d0b4", horn2="#f4eed8", tooth="#f4f4ee",
            eye="#7affff", tent="#3a2a66", tent2="#5a3f9a", glow="#4ff0ff", accent="#4ff0ff", spot="#6a86a0", belly="#eef3f6", band="#33404a")), D,
            shiny_override=dict(orca="#3a0e1c", shark="#7a3a52", white="#fff2f4", silver="#c28ea2", plate="#c8a46a", plate2="#9a7a42", horn="#fff0c0", horn2="#ffffff",
                                tent="#126a52", tent2="#1ea080", glow="#ffe04f", accent="#ffe04f", eye="#ffe04f", spot="#c28ea2", belly="#fff2f4", band="#4a2a30"))


# ============================================================================================================== VORTHRAX
def vorthrax(P, L, species, kind=None):
    D = []; d = D.append
    for s, n, role in ((-1, "L", "legA"), (1, "R", "legB")):                                               # huge reptile legs
        d(L(f"thigh{n}", s * 16, 52, -4, 18, 26, 20, "skin", role=role, feat=("spots", "veins")))
        d(L(f"shin{n}", s * 16, 28, 2, 12, 22, 12, "skin2", parent=f"thigh{n}", feat=("spots",)))
        d(P(f"foot{n}", s * 16, 0, 8, 16, 6, 24, "skin", parent=f"shin{n}", off=(-8, 0, -14)))
        for k in (-5, 0, 5): d(P(f"toeClaw{n}{int(k)}", s * 16 + k, 0, 20, 4, 5, 8, "bone", parent=f"foot{n}", off=(-2, 0, 0)))
        d(P(f"kneeSpike{n}", s * 20, 46, 8, 4, 12, 4, "plate", parent=f"thigh{n}", off=(-2, 0, -2), rot=(-35, 0, s * 25)))
    d(P("pelvis", 0, 50, -6, 30, 18, 26, "skin"))
    d(P("torso", 0, 64, 4, 34, 36, 28, "skin2", feat=("spots", "veins"), rot=(10, 0, 0)))
    d(P("plateBelly", 0, 60, 16, 22, 30, 3, "plate", parent="torso", feat=("bands",)))
    d(P("core", 0, 80, 18.3, 10, 10, 2, "glow", parent="torso", feat=("glowface",)))                       # the energy core in its chest
    for i in range(4): d(P(f"corRay{i}", 0, 85, 18.6, 2, 16 - i * 3, 1, "glow", parent="torso", off=(-1, -8 + i, 0), rot=(0, 0, i * 45), feat=("glowface",)))
    for i in range(6):                                                                                      # dark armour plating down the sides
        for s, n in ((-1, "L"), (1, "R")):
            d(P(f"scute{n}{i}", s * 17.4, 70 + (i % 3) * 7 - 6, 4 - (i // 3) * 12 + 8, 2, 7, 10, "plate" if i % 2 == 0 else "plate2", parent="torso", feat=("spots",)))
    # arms: powerful, clawed
    for s, n, role in ((-1, "L", "legB"), (1, "R", "legA")):
        d(P(f"shoulder{n}", s * 22, 90, 6, 14, 14, 14, "plate", parent="torso", feat=("spots", "bands")))
        d(L(f"uarm{n}", s * 24, 88, 8, 11, 22, 11, "skin2", role=role, feat=("veins",)))
        d(L(f"farm{n}", s * 24, 68, 16, 9, 20, 9, "skin", parent=f"uarm{n}", feat=("veins",)))
        d(P(f"hand{n}", s * 24, 50, 22, 11, 8, 8, "skin2", parent=f"farm{n}", off=(-5.5, 0, -4)))
        for k in (-3.5, 0, 3.5): d(P(f"fclaw{n}{int(k * 2)}", s * 24 + k, 49, 28, 2, 3, 12, "bone", parent=f"farm{n}", off=(-1, 0, 0), rot=(18, 0, 0)))
    # neck and the long alien skull
    prev = "torso"
    for i, (y, z, w) in enumerate(((96, 14, 18), (102, 22, 16), (106, 30, 14))):
        d(P(f"neck{i}", 0, y, z, w, 12, 14, "skin" if i % 2 == 0 else "skin2", parent=prev, role="wave", phase=i * .5, off=(-w / 2, 0, -7), feat=("veins",)))
        prev = f"neck{i}"
    d(P("skull", 0, 106, 40, 15, 12, 36, "skin2", parent=prev, role="head", off=(-7.5, 0, -6), feat=("veins",)))     # long elongated cranium
    d(P("cranium", 0, 110, 22, 13, 12, 22, "skin", parent="skull", off=(-6.5, 0, -2), rot=(14, 0, 0)))
    d(P("snoutTip", 0, 105, 66, 11, 8, 12, "skin", parent="skull", off=(-5.5, 0, 0)))
    d(P("jaw", 0, 99, 56, 13, 6, 28, "skin2", parent="skull", off=(-6.5, 0, -4), rot=(-20, 0, 0)))
    d(P("maw", 0, 100, 56, 9, 2, 22, "glow", parent="skull", off=(-4.5, 0, -2), feat=("glow",)))
    for i in range(9):
        for s, n in ((-1, "L"), (1, "R")):
            d(P(f"tooth{n}{i}", s * 6.5, 106, 40 + i * 3.4, 1, 5, 1, "bone", parent="skull", off=(-.5, -5, -.5)))
            d(P(f"ltooth{n}{i}", s * 6, 100, 42 + i * 3.2, 1, 5, 1, "bone", parent="jaw", off=(-.5, 0, -.5)))
    for s, n in ((-1, "L"), (1, "R")):
        d(P(f"eye{n}", s * 7.6, 112, 46, 1, 3, 6, "eye", parent="skull", feat=("glowface",)))
        d(P(f"brow{n}", s * 7, 115, 44, 3, 2, 12, "plate", parent="skull", off=(-1.5, 0, -6)))
    for i in range(5): d(P(f"spike{i}", 0, 118 - i * 1.5, 14 - i * 4, 3, 9 - i, 3, "plate", parent="cranium", off=(-1.5, 0, -1.5), rot=(-20, 0, 0)))
    # glowing violet crystal dorsal plates down the neck, back and tail, biggest at the shoulders
    for i in range(7):
        z = 18 - i * 9 if i < 3 else 6 - (i - 2) * 10
        h = 14 + 6 * math.sin(i / 6 * math.pi)
        d(P(f"crys{i}", 0, 88 - i * 4.5, -4 - i * 5.5, 5, h, 5, "crystal", parent="torso", role="sway", phase=i * .35, off=(-2.5, 0, -2.5), rot=(-10, 0, 0), feat=("glow",)))
        for s in (-1, 1): d(P(f"crysSide{i}{'L' if s < 0 else 'R'}", s * 5, 86 - i * 4.5, -3 - i * 5.5, 3, h * .6, 3, "crystal2", parent="torso", role="sway", phase=i * .35 + .2, off=(-1.5, 0, -1.5), rot=(-10, 0, s * 18), feat=("glow",)))
    # long heavy tail with crystals along its spine
    prev = "pelvis"; z = -20
    for i in range(10):
        w = 24 - i * 2; h = 20 - i * 1.6
        d(P(f"tail{i}", 0, 48 - i * 1.4, z, w, h, 12, "skin" if i % 2 == 0 else "skin2", parent=prev, role="wave", phase=i * .5, off=(-w / 2, 0, -12), feat=("spots",) if i < 6 else ()))
        if i % 2 == 0: d(P(f"tcrys{i}", 0, 48 - i * 1.4 + h, z - 2, 4, 10 - i * .5, 4, "crystal", parent=f"tail{i}", role="wave", phase=i * .5, off=(-2, 0, -2), rot=(-14, 0, 0), feat=("glow",)))
        prev = f"tail{i}"; z -= 12
    d(P("tailBlade", 0, 28, z - 2, 6, 6, 18, "plate", parent=prev, role="wave", phase=5.2, off=(-3, 0, -9), feat=("bands",)))
    DT.vorthrax(d, P, L)
    DT.eyes("vorthrax", d, P)
    if kind: DT.form_vorthrax(kind, d, P, L)
    extras(d, P, kind, "vorthrax", HEIGHT["vorthrax"])
    species(nm("vorthrax", kind), TEX, 74, pal(kind, dict(skin="#2a2430", skin2="#40324a", plate="#1a1620", plate2="#2c2438", bone="#d8d0e0", crystal="#a24bff", crystal2="#d28bff", glow="#c070ff", eye="#fff0a0",
            accent="#a24bff", spot="#5a4a78", belly="#40324a", band="#100c16")), D,
            shiny_override=dict(skin="#2e3a30", skin2="#44604a", plate="#1c2a20", plate2="#2c4232", bone="#f0f0d0", crystal="#ff7a2a", crystal2="#ffc06a", glow="#ff9a3a", eye="#9affb0",
                                accent="#ff7a2a", spot="#6a8a5a", belly="#44604a", band="#101c14"))


# ============================================================================================================== AMATERASU
def amaterasu(P, L, species, kind=None):
    D = []; d = D.append
    for z, sides in ((14, (("L", "legA"), ("R", "legB"))), (-14, (("L", "legB"), ("R", "legA")))):
        for n, role in sides:
            s = -1 if n == "L" else 1; t = f"{'F' if z > 0 else 'B'}{n}"
            d(L(f"thigh{t}", s * 9, 34, z, 8, 16, 9, "fur", role=role, feat=("veins",)))
            d(L(f"shin{t}", s * 9, 19, z - 1, 5, 12, 5, "white", parent=f"thigh{t}"))
            d(P(f"paw{t}", s * 9, 0, z + 2, 7, 5, 10, "white", parent=f"shin{t}", off=(-3.5, 0, -5)))
            for k in (-2, 0, 2): d(P(f"claw{t}{k}", s * 9 + k * 1.2, 0, z + 7, 1, 2, 4, "gold", parent=f"paw{t}", off=(-.5, 0, 0)))
            d(P(f"band{t}", s * 9, 30, z, 10, 2, 11, "gold", parent=f"thigh{t}", off=(-5, 0, -5.5), feat=("glow",)))
    d(P("body", 0, 34, 0, 18, 17, 38, "fur", feat=("veins", "stripes")))
    d(P("chest", 0, 36, 18, 20, 18, 12, "white", parent="body", feat=("belly",)))
    d(P("belly", 0, 33, 0, 14, 3, 36, "white", parent="body", feat=("belly",)))
    for i in range(6): d(P(f"rune{i}", 0, 51, 15 - i * 6, 6, 1, 3, "violet", parent="body", feat=("glow",)))   # glowing markings that light up with abilities
    for s, n in ((-1, "L"), (1, "R")):
        for i in range(3): d(P(f"sideRune{n}{i}", s * 9.4, 42 + i * 3, 10 - i * 12, 1, 2, 7, "gold", parent="body", feat=("glow",)))
    # neck + lion mane + fox head
    d(P("neck", 0, 48, 24, 12, 14, 10, "fur", parent="chest", role="wave", off=(-6, 0, -5), rot=(16, 0, 0)))
    for i in range(10):                                                                                     # celestial mane: ring of gold/white fluff
        a = math.radians(i * 36)
        d(P(f"mane{i}", 5.5 * math.cos(a) * 1.5, 56 + 6 * math.sin(a), 29, 5, 7, 6, "gold" if i % 2 == 0 else "white", parent="neck", role="sway", phase=i * .3, off=(-2.5, -3, -3), feat=("glow",) if i % 2 == 0 else ()))
    d(P("skull", 0, 56, 33, 17, 14, 15, "fur", parent="neck", role="head", off=(-8.5, 0, -7), feat=("veins",)))
    d(P("snout", 0, 56, 41, 9, 7, 13, "white", parent="skull", off=(-4.5, 0, 0)))
    d(P("nose", 0, 59, 54, 4, 3, 3, "black", parent="skull", off=(-2, 0, 0)))
    d(P("jaw", 0, 56, 40, 7, 3, 12, "white", parent="skull", off=(-3.5, -3, -1), rot=(-10, 0, 0)))
    for s, n in ((-1, "L"), (1, "R")):
        d(P(f"ear{n}", s * 6, 71, 28, 5, 15, 4, "fur", parent="skull", role="sway", phase=s, off=(-2.5, 0, -2), rot=(-8, 0, s * 12)))
        d(P(f"earIn{n}", s * 6, 71, 30, 3, 11, 1, "violet", parent="skull", off=(-1.5, 0, 0), rot=(-8, 0, s * 12), feat=("glow",)))
        d(P(f"earTip{n}", s * 9.5, 85, 27, 3, 4, 3, "gold", parent="skull", off=(-1.5, 0, -1.5), rot=(-8, 0, s * 12), feat=("glow",)))
        d(P(f"eye{n}", s * 6.2, 62, 41.2, 4, 3, 1, "eye", parent="skull", off=(-2, 0, 0), feat=("glowface",)))
        d(P(f"mark{n}", s * 6.2, 58.5, 41.2, 3, 5, 1, "violet", parent="skull", off=(-1.5, 0, 0), feat=("glow",)))                # the dark kitsune's face-paint
        for i in range(3): d(P(f"fang{n}{i}", s * 3.5, 56, 46 + i * 3, 1, 3, 1, "white", parent="skull", off=(-.5, -3, -.5)))
    d(P("crest", 0, 70, 36, 5, 3, 5, "gold", parent="skull", off=(-2.5, 0, -2.5), feat=("glow",)))
    d(P("halo", 0, 80, 22, 2, 2, 2, "gold", role="orbit"))                                                  # a halo of golden beads behind the head
    for i in range(10):
        a = math.radians(i * 36)
        d(P(f"haloBead{i}", 11 * math.cos(a), 80 + 11 * math.sin(a), 22, 3, 3, 3, "gold" if i % 2 == 0 else "violet", parent="halo", off=(-1.5, -1.5, -1.5), feat=("glow",)))
    # griffin wings: golden feather rows
    for s, n, role in ((-1, "L", "wingL"), (1, "R", "wingR")):
        bx = s * 10
        d(P(f"wingBase{n}", bx, 48, 8, 5, 5, 5, "gold", role=role, off=(-2.5, -2.5, -2.5)))
        d(P(f"wingArm{n}", bx, 50, 8, 18, 4, 4, "white", parent=f"wingBase{n}", role=role, off=(0, -2, -2) if s > 0 else (-18, -2, -2), feat=("veins",)))
        d(P(f"wingFore{n}", s * 26, 50, 8, 4, 4, 4, "gold", parent=f"wingBase{n}", role=role, off=(-2, -2, -2)))
        for r_, (ln0, y0, col) in enumerate(((46, 49, "gold"), (40, 50.4, "white"), (32, 51.8, "gold2"))):
            for k in range(7):                                                                              # overlapping feathers fanned out from the wrist, longest at the front
                ln = ln0 - k * 2 - (k % 2) * 2
                d(P(f"feather{n}{r_}{k}", bx, y0 - k * .5, 8, ln, 2, 7, col if k % 2 == 0 else ("white" if col == "gold" else "gold"), parent=f"wingBase{n}", role=role,
                    phase=.08 + k * .05 + r_ * .02, off=(0, -1, -3.5) if s > 0 else (-ln, -1, -3.5), rot=(0, s * (k * 7 - 3 + r_ * 2), -s * (k * 1.2 + r_ * 2)), feat=("veins", "stripes")))
        d(P(f"wingGlow{n}", s * 44, 49, 0, 3, 1, 14, "violet", parent=f"wingBase{n}", role=role, off=(-1.5, -.5, -7), feat=("glow",)))
    # nine great fluffy tails fanned behind in an arc
    for k in range(9):
        a = (k - 4) * 15.0
        thetas = [-70 + k % 2 * 4, -50, -30, -12, 4, 16]
        end, prev = chain(d, P, f"tail{k}_", (0, 40, -20), thetas, 9, 9, 3, ("fur", "white", "fur"), "body", role="tail", phase0=k * .35, roll=a, feat=("veins",))
        ex, ey, ez = end
        d(P(f"tailTip{k}", ex, ey - 1, ez, 5, 8, 5, "violet" if k % 2 == 0 else "gold", parent=prev, role="tail", phase=k * .35 + 3, off=(-2.5, 0, -2.5), rot=(10, 0, a), feat=("glow",)))
    d(P("orbs", 0, 60, 0, 1, 1, 1, "gold", role="orbit", phase=2))
    for i in range(5):
        a = math.radians(i * 72)
        d(P(f"orb{i}", 26 * math.cos(a), 56 + (i % 2) * 8, 26 * math.sin(a), 3, 3, 3, "violet" if i % 2 else "gold", parent="orbs", off=(-1.5, -1.5, -1.5), feat=("glow",)))
    DT.amaterasu(d, P, L)
    DT.eyes("amaterasu", d, P)
    if kind: DT.form_amaterasu(kind, d, P, L)
    extras(d, P, kind, "amaterasu", HEIGHT["amaterasu"])
    species(nm("amaterasu", kind), TEX, 112, pal(kind, dict(fur="#14111c", white="#f4f0ff", gold="#f2b94a", gold2="#d4922a", violet="#8f4bff", eye="#ffe27a", black="#0a0810", glow="#b58cff",
            accent="#f2b94a", spot="#5a4a78", belly="#f4f0ff", band="#2a2236")), D,
            shiny_override=dict(fur="#f4f0ff", white="#14111c", gold="#9ad8ff", gold2="#5a9ad0", violet="#ff4bb0", eye="#9affe0", glow="#ff8cd8", accent="#9ad8ff", spot="#a08ab8", belly="#14111c", band="#d8d0e8"))


# ============================================================================================================== CHEROXA
def cheroxa(P, L, species, kind=None):
    D = []; d = D.append
    # six legs, three pairs, splayed like a croc's; the lower legs are thin and wrong
    for z, pair in ((22, "F"), (4, "M"), (-14, "B")):
        for n, role in (("L", "legA" if pair != "M" else "legB"), ("R", "legB" if pair != "M" else "legA")):
            s = -1 if n == "L" else 1; t = pair + n
            d(L(f"upLeg{t}", s * 18, 19, z, 9, 11, 10, "skin", role=role, rot=(0, 0, s * -14), feat=("spots", "veins")))
            d(L(f"loLeg{t}", s * 22, 9, z, 6, 9, 6, "skin2", parent=f"upLeg{t}", feat=("veins",)))
            d(P(f"foot{t}", s * 23, 0, z + 3, 9, 3, 12, "skin", parent=f"upLeg{t}", off=(-4.5, 0, -6)))
            for k in (-3, 0, 3): d(P(f"claw{t}{k}", s * 23 + k, 0, z + 11, 2, 2, 5, "tooth", parent=f"upLeg{t}", off=(-1, 0, 0)))
    # long armoured body
    d(P("body", 0, 15, 4, 30, 18, 54, "skin", feat=("spots", "veins")))
    d(P("belly", 0, 14, 4, 22, 2, 50, "belly", parent="body", feat=("stripes",)))
    for i in range(9):                                                                                      # back scutes with glowing tips
        for s, n in ((-1, "L"), (1, "R")):
            d(P(f"scute{n}{i}", s * 7, 33, 28 - i * 6, 6, 3, 5, "scute", parent="body", off=(-3, 0, -2.5), feat=("bands",)))
            d(P(f"scuteTip{n}{i}", s * 7, 36, 28 - i * 6, 2, 3 + (i % 3), 2, "rad", parent="body", off=(-1, 0, -1), feat=("glow",)))
    for i in range(5):                                                                                      # radioactive pustules and cracks
        d(P(f"pust{i}", (-1) ** i * (14.6 if i % 2 else 8), 24 + i % 3 * 3, 22 - i * 9, 4, 4, 4, "rad", parent="body", off=(-2, 0, -2), feat=("glow",)))
        d(P(f"crack{i}", (-1) ** (i + 1) * 15.2, 18 + i * 2, 18 - i * 8, 1, 9, 3, "rad", parent="body", feat=("glowface",)))
    d(P("lump", -9, 34, -6, 10, 8, 10, "mut", parent="body", off=(-5, 0, -5), feat=("spots", "veins")))      # a mutated growth
    d(P("lumpEye", -9, 38, 0, 3, 3, 1, "eye", parent="body", off=(-1.5, 0, 0), feat=("glowface",)))
    # tail, segmented, ending in a glowing bulb
    prev = "body"; z = -20
    for i in range(5):
        w = 24 - i * 4; h = 15 - i * 2.4
        d(P(f"tail{i}", 0, 15 - i * .6, z, w, h, 12, "skin" if i % 2 == 0 else "skin2", parent=prev, role="wave", phase=i * .5, off=(-w / 2, 0, -12), feat=("spots",)))
        d(P(f"tspike{i}", 0, 15 - i * .6 + h, z - 6, 3, 5, 3, "rad", parent=f"tail{i}", role="wave", phase=i * .5, off=(-1.5, 0, -1.5), feat=("glow",)))
        prev = f"tail{i}"; z -= 12
    d(P("tailBulb", 0, 12, z, 9, 9, 10, "rad", parent=prev, role="wave", phase=3, off=(-4.5, 0, -5), feat=("glow",)))
    # neck and HEAD A (the big one)
    d(P("neckA", 0, 20, 34, 20, 14, 12, "skin2", parent="body", role="wave", off=(-10, 0, -4), feat=("veins",)))
    d(P("skullA", 0, 24, 44, 20, 12, 18, "skin", parent="neckA", role="head", off=(-10, 0, -6), feat=("spots", "veins")))
    d(P("snoutA", 0, 24, 62, 14, 9, 28, "skin2", parent="skullA", off=(-7, 0, -6)))
    d(P("snoutTipA", 0, 26, 88, 16, 8, 4, "skin", parent="skullA", off=(-8, 0, 0)))
    d(P("jawA", 0, 19, 60, 14, 5, 28, "belly", parent="skullA", off=(-7, 0, -6), rot=(14, 0, 0)))
    d(P("mawA", 0, 22, 62, 10, 2, 24, "mut", parent="skullA", off=(-5, 0, -4), feat=("glow",)))
    for i in range(7):
        for s, n in ((-1, "L"), (1, "R")):
            d(P(f"toothA{n}{i}", s * 6.5, 24, 66 + i * 3, 1, 4, 1, "tooth", parent="skullA", off=(-.5, -4, -.5)))
            d(P(f"ltoothA{n}{i}", s * 6, 23, 64 + i * 3, 1, 4, 1, "tooth", parent="jawA", off=(-.5, 0, -.5)))
    for s, n in ((-1, "L"), (1, "R")):                                                                     # raised croc eyes: eyes 1 and 2
        d(P(f"eyeBulge{n}", s * 7, 36, 46, 5, 4, 6, "skin2", parent="skullA", off=(-2.5, 0, -3)))
        d(P(f"eye{n}", s * 9.6, 38, 46, 1, 3, 4, "eye", parent="skullA", feat=("glowface",)))
    # HEAD B bursts out of the top of head A's skull on a thick fleshy stalk
    d(P("stalk0", 0, 34, 40, 11, 12, 11, "mut", parent="skullA", role="wave", phase=1.2, off=(-5.5, 0, -5.5), rot=(-18, 0, 0), feat=("veins", "spots")))
    d(P("stalk1", 0, 45, 36, 9, 12, 9, "mut", parent="stalk0", role="wave", phase=1.6, off=(-4.5, 0, -4.5), rot=(-20, 0, 0), feat=("veins",)))
    d(P("skullB", 0, 56, 33, 15, 10, 16, "skin", parent="stalk1", role="head", off=(-7.5, 0, -5), rot=(15, 0, 0), feat=("spots", "veins")))
    d(P("snoutB", 0, 57, 50, 10, 7, 18, "skin2", parent="skullB", off=(-5, 0, -4)))
    d(P("jawB", 0, 53, 48, 10, 4, 18, "belly", parent="skullB", off=(-5, 0, -4), rot=(18, 0, 0)))
    d(P("mawB", 0, 55, 50, 7, 2, 15, "rad", parent="skullB", off=(-3.5, 0, -3), feat=("glow",)))
    for i in range(5):
        for s, n in ((-1, "L"), (1, "R")):
            d(P(f"toothB{n}{i}", s * 4.5, 57, 52 + i * 3, 1, 3, 1, "tooth", parent="skullB", off=(-.5, -3, -.5)))
    d(P("eye3", 0, 62, 44, 6, 6, 2, "eye", parent="skullB", off=(-3, 0, 0), feat=("glowface",)))              # the third eye, huge, in the middle of head B's forehead
    d(P("eye3Pupil", 0, 64, 45.2, 2, 4, 1, "scute", parent="skullB", off=(-1, 0, 0)))
    for i in range(3): d(P(f"hornB{i}", (i - 1) * 5, 64, 30, 2, 6 + i % 2 * 3, 2, "rad", parent="skullB", off=(-1, 0, -1), rot=(-25, 0, 0), feat=("glow",)))
    DT.cheroxa(d, P, L)
    DT.eyes("cheroxa", d, P)
    if kind: DT.form_cheroxa(kind, d, P, L)
    extras(d, P, kind, "cheroxa", HEIGHT["cheroxa"])
    species(nm("cheroxa", kind), TEX, 90, pal(kind, dict(skin="#4a5a2a", skin2="#6b7a2a", belly="#c8d27a", scute="#2a3318", rad="#7dff2a", glow="#7dff2a", accent="#7dff2a", eye="#e6ff3a",
            tooth="#e8e6c0", mut="#b03a8a", spot="#2f3a1a", band="#1c2410")), D,
            shiny_override=dict(skin="#4a5a68", skin2="#6a7a88", belly="#d8dce0", scute="#2a3038", rad="#ff8a1a", glow="#ff8a1a", accent="#ff8a1a", eye="#ffe04a", tooth="#f0eee0", mut="#3a6ab0",
                                spot="#2a3440", band="#181e26"))


def eclydrax(P, L, species, kind=None):
    import sys, eclydrax as E
    M = sys.modules[__name__]; D = E.build(P, L, species, kind, M); d = D.append
    DT.eyes_done = True
    if kind: E.mega(kind, d, P, L, M)
    if kind == "max": E.maxx(d, P, L, M)
    extras(d, P, kind, "eclydrax", HEIGHT["eclydrax"])
    species(nm("eclydrax", kind), TEX, 38, pal(kind, dict(E.PAL)), D, shiny_override=dict(E.SHINY))


def build(P, L, species):
    r = lambda v: max(1, int(round(v)))
    def make(f):
        sc = lambda v: v * f
        def P2(n, x, y, z, w, h, d, *a, **k):
            if "off" in k and k["off"]: k = dict(k, off=tuple(round(o * f, 2) for o in k["off"]))
            return P(n, round(sc(x), 1), round(sc(y), 1), round(sc(z), 1), r(sc(w)), r(sc(h)), r(sc(d)), *a, **k)
        def L2(n, x, y, z, w, h, d, *a, **k): return L(n, round(sc(x), 1), round(sc(y), 1), round(sc(z), 1), r(sc(w)), r(sc(h)), r(sc(d)), *a, **k)
        return P2, L2
    for kind in (None, "mega", "max"):
        P2, L2 = make(SIZE.get(kind, 1.0))
        for fn in (drakon, nerox, vorthrax, amaterasu, cheroxa, eclydrax):
            fn(P2, L2, species, kind)
        _SP = species.__globals__["SPECIES"]
        for sid in ("drakon", "nerox", "vorthrax", "amaterasu", "cheroxa", "eclydrax"):
            DT.post(sid, _SP[nm(sid, kind)]["parts"]); DT.fix(_SP[nm(sid, kind)]["parts"])
