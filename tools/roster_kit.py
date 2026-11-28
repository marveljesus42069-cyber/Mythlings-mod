"""Shared building blocks for the generated roster: palettes, ornaments, tails, texture-fit check.
Authoring coords (px, 16px = 1 block): x sideways, y UP from the ground, z FORWARD. `at` coords are absolute, parents only matter for animation.
"""
import colorsys, math

# ------------------------------------------------------------------ palettes
# Hue ranges (degrees) per type. Saturation is kept high enough that the shiny hue-shift is always clearly visible.
TYPE_HUES = {
    "NORMAL": [(25, 50), (200, 260), (330, 355)], "FLAME": [(0, 28), (330, 360)], "TIDE": [(185, 225)],
    "GROVE": [(80, 140)], "SPARK": [(48, 62), (265, 290)], "FROST": [(175, 205), (225, 250)],
    "GALE": [(145, 175), (195, 215)], "STONE": [(18, 40), (200, 225)], "VENOM": [(270, 310), (75, 100)],
    "SHADE": [(245, 285), (300, 330)], "RADIANT": [(38, 56), (310, 340)], "GEAR": [(18, 38), (190, 215)],
}

def hsl(h, s, l):
    r, g, b = colorsys.hls_to_rgb((h % 360) / 360.0, max(0, min(1, l)), max(0, min(1, s)))
    return "#%02x%02x%02x" % (int(r * 255 + .5), int(g * 255 + .5), int(b * 255 + .5))

def make_palette(R, typ, n_variant=0):
    lo, hi = R.choice(TYPE_HUES[typ]); h = R.uniform(lo, hi)
    sat = R.uniform(0.42, 0.72) if typ not in ("STONE", "GEAR") else R.uniform(0.28, 0.5)
    lit = R.uniform(0.42, 0.62)
    ah = h + R.choice([-1, 1]) * R.uniform(35, 120)   # contrasting accent hue
    pal = dict(
        body=hsl(h, sat, lit), belly=hsl(h + R.uniform(-12, 12), sat * 0.55, min(0.9, lit + 0.28)),
        trim=hsl(h + R.uniform(-8, 8), min(1, sat + 0.1), lit * 0.58), accent=hsl(ah, min(1, sat + 0.15), R.uniform(0.5, 0.64)),
        band=hsl(ah + R.uniform(-25, 25), min(1, sat + 0.1), R.uniform(0.35, 0.5)), glow=hsl(ah + R.uniform(-15, 15), 0.95, 0.74),
        eye="#1b1624", cheek=hsl(R.choice([345, 5, 20]), 0.7, 0.72), white="#f6f3ec")
    return pal, int(R.choice([95, 120, 150, 180, 210, 240, 270]) + R.uniform(-10, 10))

# ------------------------------------------------------------------ texture fit (copy of gen_assets.pack's maths)
def fits(parts, tex):
    items = sorted(range(len(parts)), key=lambda i: (-(parts[i]["box"][5] + parts[i]["box"][4]), -parts[i]["box"][3]))
    x = y = row = 0
    for i in items:
        w, h, d = parts[i]["box"][3:6]; tw, th = 2 * (w + d), d + h
        if tw > tex: return False
        if x + tw > tex: x, y, row = 0, y + row, 0
        if y + th > tex: return False
        x += tw; row = max(row, th)
    return True

def height_px(parts): return max(p["at"][1] + p["box"][1] + p["box"][4] for p in parts)
def extent(parts):
    """half-width in x and z of the body footprint in px (ignores far-flung ornaments by using the 85th percentile)."""
    xs = sorted(max(abs(p["at"][0] + p["box"][0]), abs(p["at"][0] + p["box"][0] + p["box"][3])) for p in parts)
    zs = sorted(max(abs(p["at"][2] + p["box"][2]), abs(p["at"][2] + p["box"][2] + p["box"][5])) for p in parts)
    q = lambda a: a[min(len(a) - 1, int(len(a) * 0.85))]
    return q(xs), q(zs)

# ------------------------------------------------------------------ ornaments (all attach to an anchor dict A)
# A: head=name of head part, hy=top of head, hz=head centre z, hw/hd=head width/depth, body=name of body part,
#    by=top of back, bz0/bz1=back z range, bw=body width, ty/tz=tail root (y, z).
def orn_ears_point(P, L, R, A, pal):
    s = R.choice([2, 3]); h = R.choice([3, 4, 5]); out = []
    for sd, n in ((-1, "L"), (1, "R")):
        out.append(P(f"earP{n}", sd * (A["hw"] / 2 - 0.5), A["hy"] - 1, A["hz"], s, h, 1, "accent", parent=A["head"], role="sway", phase=sd, off=(-s / 2, 0, -0.5)))
    return out
def orn_ears_round(P, L, R, A, pal):
    s = R.choice([3, 4]); out = []
    for sd, n in ((-1, "L"), (1, "R")):
        out.append(P(f"earO{n}", sd * (A["hw"] / 2), A["hy"] - 1, A["hz"] - 1, s, s, 1, "belly", parent=A["head"], role="sway", phase=sd, off=(-s / 2, 0, -0.5)))
    return out
def orn_ears_droop(P, L, R, A, pal):
    h = R.choice([4, 5, 6]); out = []
    for sd, n in ((-1, "L"), (1, "R")):
        out.append(P(f"earD{n}", sd * (A["hw"] / 2 + 0.5), A["hy"] - 2, A["hz"], 1, h, 3, "trim", parent=A["head"], role="sway", phase=sd * 1.3, off=(-0.5, -h, -1.5)))
    return out
def orn_antennae_bulb(P, L, R, A, pal):
    h = R.choice([3, 4, 5]); out = []
    for sd, n in ((-1, "L"), (1, "R")):
        out.append(P(f"antS{n}", sd * 1.5, A["hy"], A["hz"] + 1, 1, h, 1, "trim", parent=A["head"], role="sway", phase=sd * 1.1))
        out.append(P(f"antB{n}", sd * 1.5, A["hy"] + h, A["hz"] + 1, 2, 2, 2, "glow", parent=f"antS{n}", role="sway", phase=sd * 1.1))
    return out
def orn_antennae_fork(P, L, R, A, pal):
    out = [P("antStem", 0, A["hy"], A["hz"], 1, 3, 1, "trim", parent=A["head"], role="sway")]
    for sd, n in ((-1, "L"), (1, "R")):
        out.append(P(f"antFork{n}", sd * 1.5, A["hy"] + 3, A["hz"], 1, 3, 1, "accent", parent="antStem", role="sway", phase=sd, rot=(0, 0, -sd * 25)))
    return out
def orn_crest(P, L, R, A, pal):
    n = R.choice([3, 4, 5]); out = []
    for i in range(n):
        out.append(P(f"crest{i}", 0, A["hy"], A["hz"] + A["hd"] / 2 - 1 - i * 1.5, 1, R.choice([2, 3, 4]) + (n - i) // 2, 2, "accent", parent=A["head"], role="sway" if i % 2 else None, phase=i * .6))
    return out
def orn_prongs(P, L, R, A, pal):
    h = R.choice([3, 4]); out = []
    for sd, n in ((-1, "L"), (1, "R")):
        out.append(P(f"prongA{n}", sd * 2, A["hy"], A["hz"] + 1, 2, h, 2, "belly", parent=A["head"]))
        out.append(P(f"prongB{n}", sd * 2.5, A["hy"] + h, A["hz"] + 1, 1, 2, 1, "band", parent=f"prongA{n}", rot=(0, 0, -sd * 15)))
    return out
def orn_spike(P, L, R, A, pal):
    h = R.choice([3, 4, 5])
    return [P("spikeA", 0, A["hy"], A["hz"] + 1, 3, 2, 3, "trim", parent=A["head"]), P("spikeB", 0, A["hy"] + 2, A["hz"] + 1, 1, h, 1, "belly", parent="spikeA")]
def orn_sprout(P, L, R, A, pal):
    return [P("sproutS", 0, A["hy"], A["hz"], 1, 2, 1, "trim", parent=A["head"], role="sway"),
            P("sproutL", 0, A["hy"] + 2, A["hz"], 4, 1, 2, "accent", parent="sproutS", role="sway", rot=(0, 0, 14), off=(-4, 0, -1)),
            P("sproutR", 0, A["hy"] + 2, A["hz"], 4, 1, 2, "accent", parent="sproutS", role="sway", rot=(0, 0, -14), off=(0, 0, -1), phase=1.5)]
def orn_gem(P, L, R, A, pal):
    return [P("gem", 0, A["hy"] - 4, A["hz"] + A["hd"] / 2 - 0.5, 2, 2, 1, "glow", parent=A["head"], off=(-1, 0, 0), feat=("glowface",))]
def orn_halo(P, L, R, A, pal):
    r = A["hw"] / 2 + 3
    return [P("haloA", 0, A["hy"] + 4, A["hz"], 2, 2, 2, "glow", parent=A["head"], role="orbit", off=(r - 1, 0, -1)),
            P("haloB", 0, A["hy"] + 4, A["hz"], 2, 2, 2, "glow", parent=A["head"], role="orbit", phase=math.pi, off=(-r - 1, 0, -1))]
def orn_whiskers(P, L, R, A, pal):
    out = []
    for sd, n in ((-1, "L"), (1, "R")):
        out.append(P(f"whisk{n}", sd * (A["hw"] / 2), A["hy"] - A["hd"] * 0.0 - 3, A["hz"] + A["hd"] / 2, 1, 1, 4, "accent", parent=A["head"], role="sway", phase=sd, off=(-0.5 + sd * 0.5, 0, 0), rot=(0, sd * 20, 0)))
    return out
def orn_backspikes(P, L, R, A, pal):
    n = R.choice([3, 4]); out = []
    for i in range(n):
        z = A["bz1"] - (A["bz1"] - A["bz0"]) * (i + 0.5) / n
        out.append(P(f"bspike{i}", 0, A["by"], z, 2, R.choice([2, 3, 4]), 2, "accent" if i % 2 else "band", parent=A["body"]))
    return out
def orn_fins_back(P, L, R, A, pal):
    return [P("dorsal", 0, A["by"], (A["bz0"] + A["bz1"]) / 2, 1, 4, max(2, int(A["bz1"] - A["bz0"] - 1)), "accent", parent=A["body"], role="sway")]

HEAD_ORN = [orn_ears_point, orn_ears_round, orn_ears_droop, orn_antennae_bulb, orn_antennae_fork, orn_crest, orn_prongs, orn_spike, orn_sprout, orn_gem, orn_halo]
BACK_ORN = [orn_backspikes, orn_fins_back]

# ------------------------------------------------------------------ tails (attach at the rear)
def tail_curl(P, L, R, A, pal):
    return [P("tail1", 0, A["ty"], A["tz"], 2, 2, 4, "body", parent=A["body"], role="wave", off=(-1, 0, -4)),
            P("tail2", 0, A["ty"] + 1, A["tz"] - 4, 2, 4, 2, "accent", parent="tail1", role="wave", phase=.8, off=(-1, 0, -2))]
def tail_club(P, L, R, A, pal):
    return [P("tail1", 0, A["ty"], A["tz"], 2, 2, 5, "body", parent=A["body"], role="wave", off=(-1, 0, -5)),
            P("tail2", 0, A["ty"], A["tz"] - 5, 4, 4, 4, "band", parent="tail1", role="wave", phase=.9, off=(-2, -1, -4), feat=("spots",))]
def tail_fan(P, L, R, A, pal):
    return [P("tail1", 0, A["ty"], A["tz"], 1, 2, 2, "body", parent=A["body"], role="tail", off=(-.5, 0, -2)),
            P("tailFan", 0, A["ty"], A["tz"] - 2, 7, 5, 1, "accent", parent="tail1", role="tail", phase=.5, off=(-3.5, 0, -1), feat=("stripes",))]
def tail_bulb(P, L, R, A, pal):
    return [P("tail1", 0, A["ty"], A["tz"], 1, 1, 4, "trim", parent=A["body"], role="wave", off=(-.5, 0, -4)),
            P("tail2", 0, A["ty"] - 1, A["tz"] - 4, 3, 3, 3, "glow", parent="tail1", role="wave", phase=.7, off=(-1.5, 0, -3), feat=("glowface",))]
def tail_fork(P, L, R, A, pal):
    return [P("tail1", 0, A["ty"], A["tz"], 2, 2, 3, "body", parent=A["body"], role="tail", off=(-1, 0, -3)),
            P("tailL", -1.5, A["ty"], A["tz"] - 3, 1, 1, 4, "accent", parent="tail1", role="wave", off=(-.5, 0, -4), rot=(0, 20, 0)),
            P("tailR", 1.5, A["ty"], A["tz"] - 3, 1, 1, 4, "accent", parent="tail1", role="wave", phase=1, off=(-.5, 0, -4), rot=(0, -20, 0))]
def tail_flame(P, L, R, A, pal):
    return [P("tail1", 0, A["ty"], A["tz"], 2, 2, 3, "body", parent=A["body"], role="wave", off=(-1, 0, -3)),
            P("tailFlame", 0, A["ty"], A["tz"] - 3, 3, 4, 3, "glow", parent="tail1", role="sway", phase=.4, off=(-1.5, 0, -3), feat=("glowface",))]
def tail_leaf(P, L, R, A, pal):
    return [P("tail1", 0, A["ty"], A["tz"], 1, 1, 3, "trim", parent=A["body"], role="wave", off=(-.5, 0, -3)),
            P("tailLeaf", 0, A["ty"], A["tz"] - 3, 5, 1, 4, "accent", parent="tail1", role="wave", phase=.6, off=(-2.5, 0, -4))]
TAILS = [tail_curl, tail_club, tail_fan, tail_bulb, tail_fork, tail_flame, tail_leaf]

# ------------------------------------------------------------------ eyes etc
BODY_FEATS = [("spots",), ("stripes",), ("bands",), ("glow",), ("veins",), ("spots", "cheeks"), ()]
