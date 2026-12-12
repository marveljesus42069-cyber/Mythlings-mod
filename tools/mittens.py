"""MITTENS (legendary, RADIANT, walks). A small black cat in white mittens who has decided she is the god of everything.
Cat body with haunches, chest ruff, tabby stripes, white mitten paws, cheek fluff, pink nose, smug muzzle, haughty brows, big blinking gold eyes
and a third-eye gem; a gold crown, a floating halo, a sunburst disc behind her, a royal mantle with a gem clasp, an S-curved tail with a lit tip,
orbiting tribute fish and offering orbs, and a rune circle under her paws. Authoring px: x sideways, y UP, z FORWARD."""
import math, os, sys
sys.path.insert(0, os.path.dirname(__file__))
import mythic_detail as DT


def build(P0, L0, species):
    R = lambda v: max(1, int(round(v)))                  # the texture atlas wants whole-pixel boxes
    def P(name, x, y, z, w, h, dd, col, **kw): return P0(name, x, y, z, R(w), R(h), R(dd), col, **kw)
    def L(name, x, y, z, w, h, dd, col, **kw): return P0(name, x, y, z, R(w), R(h), R(dd), col, off=(-R(w) / 2, -R(h), -R(dd) / 2), **kw)
    D = []; d = D.append
    # ---- legs and mittens (white paws on every foot) ----
    for s, n in ((-1, "L"), (1, "R")):
        d(P(f"haunch{n}", s * 3.6, 4, -4.5, 3.6, 7, 6, "fur"))
        d(L(f"hind{n}", s * 3.4, 6, -5, 2.6, 6, 2.8, "fur", role="legA" if s < 0 else "legB"))
        d(P(f"hmitt{n}", s * 3.4, 0, -4.6, 3.4, 2.6, 4.6, "mitt", parent=f"hind{n}", off=(-1.7, 0, -2.3)))
        d(P(f"hmittToe{n}", s * 3.4, 0.4, -2.0, 3, 1.4, 0.8, "mitt2", parent=f"hind{n}", off=(-1.5, 0, 0)))
        d(L(f"fore{n}", s * 2.7, 10, 4.2, 2.4, 10, 2.6, "fur", role="legB" if s < 0 else "legA"))
        d(P(f"fmitt{n}", s * 2.7, 0, 4.8, 3.2, 3.4, 4.2, "mitt", parent=f"fore{n}", off=(-1.6, 0, -2.0)))
        d(P(f"fmittToe{n}", s * 2.7, 0.4, 7.0, 3, 1.4, 0.8, "mitt2", parent=f"fore{n}", off=(-1.5, 0, 0)))
        d(P(f"fmittCuff{n}", s * 2.7, 3.2, 4.4, 3.4, 1, 3.4, "gold", parent=f"fore{n}", feat=("glow",)))   # a gold cuff: even the mittens are regal
    # ---- torso, chest ruff, belly ----
    d(P("body", 0, 6, 0, 7.6, 7.4, 13, "fur", role="breathe"))
    for i, zz in enumerate((-4.5, -1.5, 1.5)):                                 # tabby bars across the back
        d(P(f"bar{i}", 0, 13.3, zz, 6.8, 1, 1.4, "fur2", parent="body"))
    d(P("back", 0, 12.8, -0.5, 6.4, 1, 10, "fur2", parent="body"))
    d(P("belly", 0, 6, 0.5, 6.6, 1, 8, "mitt", parent="body"))
    d(P("ruff", 0, 7, 6.2, 6.4, 7, 2.6, "mitt", parent="body", feat=("spots",)))
    d(P("ruffTuftA", 0, 5, 7.9, 3.4, 3, 1.2, "mitt", parent="ruff"))
    d(P("ruffTuftB", -2.4, 6.4, 7.6, 2, 3, 1, "mitt", parent="ruff"))
    d(P("ruffTuftC", 2.4, 6.4, 7.6, 2, 3, 1, "mitt", parent="ruff"))
    # ---- royal mantle: a sweeping cape with gold hem, held by a gem clasp ----
    d(P("collar", 0, 12.2, 4.6, 8.8, 1.8, 5, "gold", parent="body", feat=("glow", "bands")))
    d(P("clasp", 0, 11.8, 7.5, 2.6, 2.6, 0.9, "gem", parent="collar", feat=("glowface", "glow")))
    d(P("mantle", 0, 12.4, 3.2, 10, 9.5, 1.2, "cape", parent="body", role="sway", off=(-5, -9.5, -0.6), feat=("veins",)))
    d(P("mantleHem", 0, 3.4, 3.2, 10.6, 1, 1.6, "gold", parent="mantle", off=(-5.3, 0, -0.8), feat=("glow",)))
    d(P("mantleLin", 0, 12.4, 3.0, 8.4, 8, 0.6, "cape2", parent="mantle", off=(-4.2, -8, -0.3)))
    # ---- head (sits on role=head) ----
    d(P("head", 0, 13.5, 8.6, 9.6, 8.4, 8, "fur", role="head"))
    d(P("brow", 0, 20.4, 12.2, 9.8, 1.2, 1.4, "fur2", parent="head"))
    for s, n in ((-1, "L"), (1, "R")):
        d(P(f"cheek{n}", s * 5.3, 14.8, 10.2, 2.2, 3.4, 3.6, "fur", parent="head"))
        d(P(f"cheekT{n}", s * 5.9, 14.2, 10.6, 1.4, 2, 2, "mitt", parent="head"))
        # ears: dark outer, pink inner, tufted tip; they tilt back a touch
        d(P(f"ear{n}", s * 3.4, 21.6, 8.6, 3.6, 3.6, 1.8, "fur", parent="head", rot=(0, 0, s * -8), role="sway", phase=0.7 if s < 0 else 2.0))
        d(P(f"earTip{n}", s * 3.9, 25.0, 8.6, 2.2, 2.4, 1.4, "fur2", parent=f"ear{n}", rot=(0, 0, s * -8)))
        d(P(f"earIn{n}", s * 3.4, 21.8, 9.6, 2.0, 3.0, 0.5, "pink", parent=f"ear{n}", rot=(0, 0, s * -8)))
        d(P(f"earRing{n}", s * 4.6, 22.6, 8.6, 0.9, 0.9, 2.2, "gold", parent=f"ear{n}", feat=("glow",)))    # a tiny gold earring
        # angry-smug brows slanted above the eyes
        d(P(f"browA{n}", s * 2.6, 19.4, 12.6, 3.2, 0.9, 0.8, "fur2", parent="head", rot=(0, 0, s * 14)))
        # whiskers: three per side, fanned
        for k, (yy, rz) in enumerate(((16.2, 12), (15.2, 0), (14.2, -12))):
            d(P(f"whisk{n}{k}", s * 7.6, yy, 11.4, 5.2, 0.45, 0.45, "whisker", parent="head", off=(-2.6 if s < 0 else -2.6, 0, -0.2), rot=(0, s * -10, s * rz), role="sway", phase=k * .6))
        # big blinking eyes: gold ball + slit pupil + a bright catchlight
        d(P(f"e_ball{n}", s * 2.7, 16.4, 12.6, 3.4, 3.4, 1, "eye", parent="head", off=(-1.7, 0, 0), feat=("glowface", "glow")))
        d(P(f"e_pupil{n}", s * 2.7, 16.4, 13.2, 1.1, 3.4, 1, "pupil", parent="head", off=(-0.55, 0, 0)))
        d(P(f"e_shine{n}", s * 3.3, 18.4, 13.6, 0.9, 0.9, 0.6, "whisker", parent="head"))
    d(P("muzzle", 0, 14.4, 12.4, 4.6, 3, 1.6, "mitt", parent="head", feat=("spots",)))
    d(P("nose", 0, 16.0, 13.6, 1.6, 1.1, 0.8, "pink", parent="head", off=(-.8, 0, 0)))
    d(P("mouthL", -1.0, 14.0, 13.6, 1.4, 0.5, 0.5, "pupil", parent="head"))
    d(P("mouthR", 1.0, 14.0, 13.6, 1.4, 0.5, 0.5, "pupil", parent="head"))
    d(P("smirk", 1.8, 14.6, 13.6, 0.8, 0.5, 0.5, "pupil", parent="head"))                                # one corner higher: the smug side
    d(P("thirdEye", 0, 19.0, 12.8, 1.8, 1.8, 0.9, "gem", parent="head", feat=("glowface", "glow")))
    # ---- gold crown floating a hair above her head, five points and a centre jewel ----
    d(P("crownBand", 0, 23.4, 8.4, 6.6, 1.4, 5.6, "gold", parent="head", feat=("glow", "bands"), role="bob", phase=0.4))
    for i, x in enumerate((-2.6, -1.3, 0, 1.3, 2.6)):
        h = 3.6 if i == 2 else (2.6 if i in (1, 3) else 1.8)
        d(P(f"crownP{i}", x, 24.8, 8.4, 1.0, h, 1.0, "gold", parent="crownBand", feat=("glow",)))
    d(P("crownGem", 0, 24.8, 11.4, 1.6, 1.6, 0.7, "gem", parent="crownBand", feat=("glowface", "glow")))
    # ---- halo: a ring of glowing slabs, slowly turning ----
    d(P("halo", 0, 29.5, 8.6, 1, 1, 1, "halo", role="orbit", phase=0.0))
    n = 16
    for k in range(n):
        a = math.radians(k * 360.0 / n); r = 6.4
        d(P(f"haloS{k}", r * math.cos(a), 29.5, 8.6 + r * math.sin(a), 2.4, 1, 1.2, "halo" if k % 4 else "haloHi", parent="halo",
            off=(-1.2, 0, -.6), rot=(0, -k * 360.0 / n, 0), feat=("glow",)))
    # ---- sunburst behind her: an upright disc of rays that slowly spins (she is the sun, she says) ----
    cx, cz, cyy = 0, -9.5, 15.5
    d(P("sun", cx, cyy, cz, 1, 1, 1, "sun"))
    d(P("sunCore", cx, cyy - 4, cz, 8, 8, 1, "sunCore", parent="sun", off=(-4, 0, -.5), feat=("glowface", "glow")))
    for k in range(20):
        a = math.radians(k * 18.0); rad = 11 if k % 2 == 0 else 9.4; ln = 5 if k % 2 == 0 else 3
        d(P(f"ray{k}", cx + rad * math.cos(a), cyy + rad * math.sin(a), cz - 0.6, 1, ln, 1, "ray" if k % 2 == 0 else "ray2", parent="sun",
            off=(-.8, 0, -.45), rot=(0, 0, 90 - k * 18.0), feat=("glow",)))
    # ---- tail: an S-curve rising over her back, ringed, with a lit tip ----
    thetas = (-95, -60, -28, -6, 14, 30)
    x, y, z = 0, 9.5, -6.2; prev = "body"
    for i, th in enumerate(thetas):
        w = 2.8 - i * 0.22
        d(P(f"tail{i}", x, y, z, w, 3.6, w, "fur" if i % 2 == 0 else "fur2", parent=prev, role="wave", phase=i * 0.5, off=(-w / 2, 0, -w / 2),
            rot=(th, 0, 0), ))
        a = math.radians(th); y += 3.2 * math.cos(a); z += 3.2 * math.sin(a); prev = f"tail{i}"
    d(P("tailTip", x, y - 0.2, z, 2.2, 2.2, 2.2, "gold", parent=prev, role="wave", phase=3.2, off=(-1.1, 0, -1.1), feat=("glow",)))
    d(P("tailFlameA", x, y + 2.0, z, 1.2, 2.4, 1.2, "flame", parent="tailTip", role="flame", phase=0.2, off=(-.6, 0, -.6), feat=("glow",)))
    d(P("tailFlameB", x + .7, y + 1.6, z, 0.9, 1.8, 0.9, "flame2", parent="tailTip", role="flame", phase=1.4, off=(-.45, 0, -.45), feat=("glow",)))
    # ---- orbiting tribute: two fish and three offering orbs ----
    for j in range(2):
        piv = f"tribute{j}"; ph = j * 3.14
        d(P(piv, 0, 18 + j * 3, 0, 1, 1, 1, "fish", role="orbit", phase=ph))
        ang = math.radians(j * 180.0); r = 15 + j * 2.5; fx, fz = r * math.cos(ang), r * math.sin(ang); fy = 18 + j * 3
        d(P(f"fishBody{j}", fx, fy, fz, 1.4, 2.2, 4.4, "fish", parent=piv, off=(-.7, 0, -2.2), rot=(0, -j * 180.0 + 90, 0)))
        d(P(f"fishTail{j}", fx - 3.0 * math.sin(math.radians(-j * 180.0 + 90)) * 0 , fy, fz, 0.8, 3, 2, "fish2", parent=f"fishBody{j}", off=(-.4, 0, -1), rot=(0, -j * 180.0 + 90, 0)))
        d(P(f"fishEye{j}", fx, fy + 1.4, fz, 0.5, 0.5, 0.5, "pupil", parent=f"fishBody{j}", rot=(0, -j * 180.0 + 90, 0)))
    d(P("offer", 0, 24, 0, 1, 1, 1, "orbA", role="orbit", phase=1.1))
    for k, col in enumerate(("orbA", "orbB", "orbC")):
        a = math.radians(k * 120.0 + 40); r = 12
        d(P(f"orb{k}", r * math.cos(a), 24 + (k - 1) * 2, r * math.sin(a), 2.2, 2.2, 2.2, col, parent="offer", off=(-1.1, 0, -1.1), feat=("glow",), role="pulse", phase=k))
    # ---- rune circle on the ground ----
    d(P("runes", 0, 0.3, 1, 1, 1, 1, "rune", role="spin", phase=0.0))
    for k in range(14):
        a = math.radians(k * 360.0 / 14); r = 11
        d(P(f"rune{k}", r * math.cos(a), 0.3, 1 + r * math.sin(a), 2.6 if k % 2 else 1.4, 0.4, 1.4, "rune" if k % 2 else "rune2", parent="runes",
            off=(-1.2, 0, -.7), rot=(0, -k * 360.0 / 14, 0), feat=("glow",)))
    DT.fix(D)
    species("mittens", 256, 233,
            dict(fur="#2a2540", fur2="#443a66", mitt="#f6f0e2", mitt2="#d9cfd8", pink="#ff9fb8", whisker="#fff8e8", gold="#ffc93c", gem="#c06bff",
                 eye="#ffd84a", pupil="#0b0810", halo="#fff0a0", haloHi="#ffd34d", sun="#ffb12a", sunCore="#fff4b0", ray="#ffcf4d", ray2="#ff9a2e",
                 cape="#5a1a8c", cape2="#7a2fb8", flame="#ffe27a", flame2="#c06bff", fish="#6fb8e8", fish2="#3d86c0",
                 orbA="#ffd34d", orbB="#c06bff", orbC="#6fe8ff", rune="#ffcf4d", rune2="#c06bff",
                 skin="#17141f", accent="#ffc93c", glow="#fff0a0", bone="#f6f0e2", spot="#f6f0e2"), D,
            shiny_override=dict(fur="#f2ecff", fur2="#cfc4ea", mitt="#2a2438", mitt2="#413a5a", pink="#ff8fb0", gold="#7af0ff", gem="#ff6bd0", eye="#7af0ff",
                                halo="#d8fbff", haloHi="#7af0ff", sun="#4ad8ff", sunCore="#e0fcff", ray="#7af0ff", ray2="#4aa8ff", cape="#0f4d6e", cape2="#1c7aa8",
                                flame="#e0fcff", flame2="#ff6bd0", orbA="#7af0ff", orbB="#ff6bd0", orbC="#ffd34d", rune="#7af0ff", rune2="#ff6bd0",
                                accent="#7af0ff", glow="#d8fbff", bone="#2a2438", spot="#2a2438", skin="#f2ecff"))
