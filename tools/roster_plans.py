"""38 body plans for the generated roster. Each builds a genuinely different anatomy (not a recoloured copy):
legs/fins/tentacles/wheels/shells differ, and every plan drives different animation roles (legA/legB gait, wingL/wingR flap,
wave tails, orbit orbs, spin cogs, roll wheels, sway stalks...), which AnimCurves/MythlingModel turn into distinct movement.

plan fn: (P, L, R, s) -> (parts, anchors)   P = part(), L = limb(), R = random.Random, s = size tier 0..2
PLANS[id] = dict(fn, move, stats=(hp, atk, def, spd) weights, types=[...weights...], tail, back, desc=[blurb fragments])
"""
from roster_kit import *

def legs(L, xs, zs, top, w, h, col, d=None, pre="leg"):
    out = []; d = d or w
    for zi, z in enumerate(zs):
        for xi, x in enumerate(xs):
            out.append(L(f"{pre}{zi}{'LR'[xi]}", x, top, z, w, h, d, col, role="legA" if (zi + xi) % 2 == 0 else "legB"))
    return out

def A_(head, hy, hz, hw, hd, body, by, bz0, bz1, ty, tz): return dict(head=head, hy=hy, hz=hz, hw=hw, hd=hd, body=body, by=by, bz0=bz0, bz1=bz1, ty=ty, tz=tz)

# ---------------------------------------------------------------- 1 blob
def blob(P, L, R, s):
    w = 8 + 2 * s + R.choice([0, 1, 2]); h = 5 + s; d = w - R.choice([0, 1, 2])
    parts = [P("body", 0, 1, 0, w, h, d, "body", feat=("belly", "mouth") + R.choice([(), ("spots",), ("stripes",)]))]
    for i, (x, z) in enumerate(((-w // 2 + 1, d // 2 - 1), (w // 2 - 1, d // 2 - 1), (-w // 2 + 1, -d // 2 + 1), (w // 2 - 1, -d // 2 + 1))):
        parts.append(P(f"lobe{i}", x, 0, z, 3, 2, 3, "trim", role="legA" if i % 2 else "legB"))
    for sd, n in ((-1, "L"), (1, "R")):
        parts.append(P(f"stalk{n}", sd * 2, 1 + h, d // 4, 1, 3, 1, "trim", parent="body", role="sway", phase=sd * 1.4))
        parts.append(P(f"eyeball{n}", sd * 2, 4 + h, d // 4, 3, 3, 3, "white", parent=f"stalk{n}", role="sway", phase=sd * 1.4, feat=("eyes",)))
    return parts, A_("body", 1 + h, 0, w, d, "body", 1 + h, -d / 2, d / 2, 2, -d / 2)

# ---------------------------------------------------------------- 2 pudge_biped
def pudge_biped(P, L, R, s):
    w = 8 + s * 2; h = 7 + s; d = 7 + s
    parts = [P("body", 0, 3, 0, w, h, d, "body", feat=("belly",) + R.choice([(), ("spots",), ("bands",)]))]
    parts += legs(L, (-w / 4 - 0.5, w / 4 + 0.5), (0,), 3, 3, 3, "trim", d=4 if s else 3)
    for sd, n in ((-1, "L"), (1, "R")):
        parts.append(L(f"arm{n}", sd * (w / 2 + 0.5), 3 + h - 1, 0, 2, 4, 2, "body", role="legB" if sd < 0 else "legA"))
    hw = w - 1; hh = 5 + R.choice([0, 1, 2])
    parts.append(P("head", 0, 3 + h - 1, 0, hw, hh, d - 1, "body", parent="body", role="head", feat=("eyes", "cheeks") + R.choice([(), ("mouth",)])))
    return parts, A_("head", 3 + h - 1 + hh, 0, hw, d - 1, "body", 3 + h, -d / 2, d / 2, 5, -d / 2)

# ---------------------------------------------------------------- 3 quad_sturdy
def quad_sturdy(P, L, R, s):
    w = 7 + s; h = 6 + s; d = 11 + 2 * s; lh = 3 + R.choice([0, 1])
    parts = [P("body", 0, lh, 0, w, h, d, "body", feat=("belly",) + R.choice([(), ("spots",), ("stripes",)]))]
    parts += legs(L, (-w / 2 + 1, w / 2 - 1), (d / 2 - 2, -d / 2 + 2), lh, 3, lh, "trim")
    hw = w - 1; hh = 5; hy = lh + h - 2
    parts.append(P("head", 0, hy, d / 2 + 1, hw, hh, 5, "body", parent="body", role="head", off=(-hw / 2, 0, -1), feat=("eyes",)))
    parts.append(P("snout", 0, hy, d / 2 + 4, 4, 2, 3, "belly", parent="head", off=(-2, 0, 0), feat=("mouth",)))
    return parts, A_("head", hy + hh, d / 2 + 1.5, hw, 5, "body", lh + h, -d / 2 + 1, d / 2 - 1, lh + h - 2, -d / 2)

# ---------------------------------------------------------------- 4 quad_lean
def quad_lean(P, L, R, s):
    w = 5 + s; h = 5; d = 12 + 2 * s; lh = 5 + R.choice([0, 1])
    parts = [P("body", 0, lh, 0, w, h, d, "body", feat=("belly",) + R.choice([("stripes",), ("spots",)]))]
    parts += legs(L, (-w / 2 + .5, w / 2 - .5), (d / 2 - 1.5, -d / 2 + 1.5), lh, 2, lh, "trim")
    parts.append(P("neck", 0, lh + 2, d / 2, 3, 4, 3, "body", parent="body", off=(-1.5, 0, -1)))
    parts.append(P("head", 0, lh + 5, d / 2 + 1, 4, 4, 4, "body", parent="neck", role="head", off=(-2, 0, -1), feat=("eyes",)))
    parts.append(P("muzzle", 0, lh + 5, d / 2 + 4, 3, 2, 4, "belly", parent="head", off=(-1.5, 0, 0)))
    parts += [P("tailA", 0, lh + 3, -d / 2, 2, 2, 5, "body", parent="body", role="wave", off=(-1, 0, -5)),
              P("tailB", 0, lh + 3, -d / 2 - 5, 2, 2, 5, "accent", parent="tailA", role="wave", phase=.8, off=(-1, 0, -5)),
              P("tailC", 0, lh + 3, -d / 2 - 10, 3, 3, 3, "band", parent="tailB", role="wave", phase=1.6, off=(-1.5, -.5, -3))]
    return parts, A_("head", lh + 9, d / 2 + 1, 4, 4, "body", lh + 5, -d / 2 + 1, d / 2 - 1, lh + 3, -d / 2)

# ---------------------------------------------------------------- 5 bird_round
def bird_round(P, L, R, s):
    w = 7 + s * 2; h = 7 + s; d = w
    parts = [P("body", 0, 3, 0, w, h, d, "body", feat=("eyes", "belly") + R.choice([(), ("spots",)]))]
    parts.append(P("beak", 0, 3 + h * .5, d / 2, R.choice([2, 3]), 2, R.choice([2, 4]), "accent", parent="body", off=(-1, 0, 0)))
    for sd, n in ((-1, "L"), (1, "R")):
        parts.append(P(f"wing{n}", sd * w / 2, 3 + h - 1, 0, R.choice([3, 4]), 2, 4, "trim", parent="body", role="wingL" if sd < 0 else "wingR", off=(-3.5 if sd < 0 else 0, -1, -2)))
    parts += legs(L, (-1.5, 1.5), (0,), 3, 1, 3, "accent")
    parts.append(P("tailfeath", 0, 5, -d / 2, 5, 3, 1, "band", parent="body", role="tail", off=(-2.5, 0, -1), feat=("stripes",)))
    return parts, A_("body", 3 + h, d / 4, w, d, "body", 3 + h, -d / 2, d / 2, 6, -d / 2)

# ---------------------------------------------------------------- 6 bird_tall
def bird_tall(P, L, R, s):
    lh = 8 + 2 * s; w = 6; h = 5 + s; d = 8
    parts = [P("body", 0, lh, 0, w, h, d, "body", feat=("belly",))]
    parts += legs(L, (-1.5, 1.5), (0,), lh, 1, lh, "accent", d=1)
    for i in range(3 + s):
        parts.append(P(f"neck{i}", 0, lh + h - 1 + i * 2, d / 2 - 1 + (i % 2) * .5, 2, 3, 2, "belly" if i % 2 else "body", parent="body" if i == 0 else f"neck{i-1}", role="sway", phase=i * .5, off=(-1, 0, -1)))
    ny = lh + h - 1 + (3 + s) * 2
    parts.append(P("head", 0, ny, d / 2, 4, 3, 4, "body", parent=f"neck{2 + s}", role="head", off=(-2, 0, -1), feat=("eyes",)))
    parts.append(P("beak", 0, ny, d / 2 + 3, 1, 1, R.choice([4, 6]), "band", parent="head", off=(-.5, 0, 0)))
    parts += [P("tailA", 0, lh + 3, -d / 2, 3, 2, 3, "accent", parent="body", role="tail", off=(-1.5, 0, -3))]
    return parts, A_("head", ny + 3, d / 2, 4, 4, "body", lh + h, -d / 2, d / 2, lh + 3, -d / 2)

# ---------------------------------------------------------------- 7 serpent
def serpent(P, L, R, s):
    n = 5 + s + R.choice([0, 1]); w0 = 5 + s; parts = []; prev = None
    parts.append(P("body", 0, 0, 0, w0, 4 + s // 2, 5, "body", feat=("belly", "stripes") if R.random() < .5 else ("belly", "spots")))
    prev = "body"
    for i in range(1, n):
        w = max(2, w0 - i // 2 - 1)
        parts.append(P(f"seg{i}", 0, 0, -i * 4.5, w, max(2, 4 - i // 3), 5, "accent" if i % 2 else "body", parent=prev, role="wave", phase=i * .55, off=(-w / 2, 0, -2.5)))
        prev = f"seg{i}"
    hy = 4 + s // 2
    parts.append(P("head", 0, 0, 5, w0 - 1, 4, 5, "body", parent="body", role="head", off=(-(w0 - 1) / 2, 0, -1), feat=("eyes", "mouth")))
    return parts, A_("head", 4, 5, w0 - 1, 5, "body", hy, -4, 3, 1, -n * 4.5)

# ---------------------------------------------------------------- 8 caterpillar
def caterpillar(P, L, R, s):
    n = 4 + s; parts = []; w = 6 + s
    for i in range(n):
        parts.append(P(f"ring{i}", 0, 2, -i * 4.2, w - (1 if i in (0, n - 1) else 0), 5, 5, "body" if i % 2 == 0 else "accent", role="wave", phase=i * .6, feat=("belly",) if i == 1 else (), off=(-(w - 1) / 2 if i in (0, n - 1) else -w / 2, 0, -2.5)))
        for sd, nm in ((-1, "L"), (1, "R")):
            parts.append(L(f"foot{i}{nm}", sd * (w / 2 - .5), 2, -i * 4.2, 1, 2, 1, "trim", role="legA" if (i + (sd > 0)) % 2 else "legB"))
    parts.append(P("head", 0, 2, 4, w - 1, 5, 4, "body", parent="ring0", role="head", off=(-(w - 1) / 2, 0, -1), feat=("eyes", "cheeks")))
    return parts, A_("head", 7, 4.5, w - 1, 4, "ring0", 7, -n * 4.2 + 4, 2, 4, -n * 4.2)

# ---------------------------------------------------------------- 9 fish_walker
def fish_walker(P, L, R, s):
    h = 8 + 2 * s; d = 11 + s; lh = 3
    parts = [P("body", 0, lh, 0, 5, h, d, "body", feat=("belly", "stripes") if R.random() < .5 else ("belly", "spots")),
             P("eyeplate", 0, lh + h * .55, d / 2 - 1, 7, 3, 3, "belly", parent="body", off=(-3.5, 0, -1), feat=("eyes",))]
    parts += legs(L, (-1.5, 1.5), (0,), lh, 2, lh, "accent")
    for sd, n in ((-1, "L"), (1, "R")):
        parts.append(P(f"fin{n}", sd * 2.5, lh + h * .4, 1, 4, 3, 1, "accent", parent="body", role="wingL" if sd < 0 else "wingR", off=(-4 if sd < 0 else 0, -1, -.5)))
    parts += [P("tailA", 0, lh + h * .3, -d / 2, 1, 5, 3, "body", parent="body", role="tail", off=(-.5, 0, -3)),
              P("tailFin", 0, lh + h * .3, -d / 2 - 3, 1, 7, 3, "accent", parent="tailA", role="tail", phase=.8, off=(-.5, -1, -3), feat=("stripes",)),
              P("sail", 0, lh + h, 0, 1, 4, d - 4, "band", parent="body", role="sway", off=(-.5, 0, -(d - 4) / 2))]
    return parts, A_("body", lh + h + 4, 0, 5, d, "body", lh + h, -d / 2, d / 2, lh + h * .3, -d / 2)

# ---------------------------------------------------------------- 10 jelly
def jelly(P, L, R, s):
    w = 8 + 2 * s; bell = 5 + s; y0 = 6
    parts = [P("rim", 0, y0, 0, w + 2, 1, w + 2, "band"), P("body", 0, y0 + 1, 0, w, bell, w, "body", feat=("eyes", "spots")),
             P("dome", 0, y0 + 1 + bell, 0, w - 3, 2, w - 3, "belly", parent="body", role="bob"),
             P("core", 0, y0 + 2, 0, 3, 3, 3, "glow", parent="body", role="bob", phase=1, feat=("glowface",))]
    k = R.choice([4, 5, 6])
    for i in range(k):
        a = i * 2 * math.pi / k
        x, z = math.cos(a) * (w / 2 - .5), math.sin(a) * (w / 2 - .5); ln = R.choice([4, 6, 8]) + s
        parts.append(P(f"tent{i}", x, y0, z, 1, ln, 1, "accent" if i % 2 else "trim", role="sway", phase=i * .9, off=(-.5, -ln, -.5)))
        parts.append(P(f"tentTip{i}", x, y0 - ln, z, 2, 2, 2, "glow", parent=f"tent{i}", role="sway", phase=i * .9, off=(-1, -2, -1)))
    return parts, A_("body", y0 + 3 + bell, 0, w, w, "body", y0 + 1 + bell, -w / 3, w / 3, y0, -w / 2)

# ---------------------------------------------------------------- 11 ghost
def ghost(P, L, R, s):
    h = 8 + 2 * s; y0 = 4
    parts = [P("hem", 0, y0, 0, 8, 2, 6, "trim", feat=()), P("body", 0, y0 + 2, 0, 7, h, 5, "body", feat=("eyes", "mouth", "glow")),
             P("shoulder", 0, y0 + 2 + h, 0, 5, 2, 4, "body", parent="body"), ]
    for i, x in enumerate((-3, -1, 1, 3)):
        parts.append(P(f"rag{i}", x, y0, 0, 2, R.choice([2, 3, 4]), 3, "belly", parent="hem", role="sway", phase=i, off=(-1, -3, -1.5)))
    for sd, n in ((-1, "L"), (1, "R")):
        parts.append(P(f"hand{n}", sd * 4.5, y0 + h, 1, 2, 5, 2, "belly", parent="body", role="sway", phase=sd * 1.2, off=(-1, -5, -1), rot=(0, 0, sd * 15)))
    return parts, A_("shoulder", y0 + 4 + h, 0, 5, 4, "body", y0 + 2 + h, -2, 2, y0 + 4, -3)

# ---------------------------------------------------------------- 12 insect_flyer
def insect_flyer(P, L, R, s):
    y0 = 4 + s
    parts = [P("body", 0, y0, 0, 5, 5, 7, "body", feat=("stripes",)), P("head", 0, y0, 5, 5, 5, 4, "belly", parent="body", role="head", off=(-2.5, 0, -1), feat=("eyes",)),
             P("abdomen", 0, y0 - 1, -7, 5, 5, 7 + s, "accent", parent="body", role="wave", off=(-2.5, 0, 0), feat=("bands",))]
    for sd, n in ((-1, "L"), (1, "R")):
        for k, (zz, ln) in enumerate(((1, 8 + s), (-2, 6 + s))):
            parts.append(P(f"wing{k}{n}", sd * 2, y0 + 5, zz, ln, 1, 4, "glow", parent="body", role="wingL" if sd < 0 else "wingR", phase=k * .8, off=(-ln if sd < 0 else 0, 0, -2)))
    for k, z in enumerate((3, 0, -3)):
        for sd, n in ((-1, "L"), (1, "R")):
            parts.append(L(f"leg{k}{n}", sd * 2, y0, z, 1, y0, 1, "trim", role="legA" if (k + (sd > 0)) % 2 else "legB"))
    return parts, A_("head", y0 + 5, 5, 5, 4, "body", y0 + 5, -3, 3, y0 + 3, -7)

# ---------------------------------------------------------------- 13 spider
def spider(P, L, R, s):
    y0 = 5
    parts = [P("body", 0, y0, 1, 6 + s, 5, 6, "body", feat=("eyes", "cyclops") if False else ("eyes", "mouth")),
             P("abdomen", 0, y0 - 1, -7, 7 + s, 7, 8, "accent", parent="body", role="bob", off=(-(7 + s) / 2, 0, -1), feat=("spots", "stripes"))]
    for k, z in enumerate((3, 1, -1, -3)):
        for sd, n in ((-1, "L"), (1, "R")):
            parts.append(L(f"leg{k}{n}", sd * (3 + s / 2), y0 + 2, z, 1, y0 + 2, 1, "trim", role="legA" if (k + (sd > 0)) % 2 else "legB", rot=(0, 0, sd * 28)))
    return parts, A_("body", y0 + 5, 1, 6 + s, 6, "abdomen", y0 + 6, -9, -4, y0 + 2, -8)

# ---------------------------------------------------------------- 14 crab
def crab(P, L, R, s):
    w = 11 + 2 * s; lh = 3
    parts = [P("body", 0, lh, 0, w, 5, 8 + s, "body", feat=("spots", "bands") if R.random() < .5 else ("spots",)),
             P("carapace", 0, lh + 5, -1, w - 3, 2, 6, "accent", parent="body")]
    for sd, n in ((-1, "L"), (1, "R")):
        parts.append(P(f"stalk{n}", sd * 2, lh + 5, (8 + s) / 2 - 1, 1, 3, 1, "trim", parent="body", role="sway", phase=sd))
        parts.append(P(f"eye{n}", sd * 2, lh + 8, (8 + s) / 2 - 1, 3, 3, 3, "white", parent=f"stalk{n}", role="sway", phase=sd, feat=("eyes",)))
        parts.append(P(f"arm{n}", sd * (w / 2 + 1), lh + 3, (8 + s) / 2 - 1, 2, 2, 5, "trim", role="legA" if sd < 0 else "legB", off=(-1, -1, 0)))
        parts.append(P(f"pincA{n}", sd * (w / 2 + 1), lh + 3, (8 + s) / 2 + 4, 3, 2, 4, "band", parent=f"arm{n}", off=(-3 if sd < 0 else 0, -1, 0)))
        parts.append(P(f"pincB{n}", sd * (w / 2 + 1), lh + 3, (8 + s) / 2 + 4, 2, 2, 4, "band", parent=f"arm{n}", off=(0 if sd < 0 else -2, -1, 0)))
        for k, z in enumerate((2, -1, -4)):
            parts.append(L(f"leg{k}{n}", sd * (w / 2 - .5), lh, z, 2, lh, 1, "trim", role="legA" if (k + (sd > 0)) % 2 else "legB"))
    return parts, A_("body", lh + 7, 0, w - 3, 6, "body", lh + 7, -3, 3, lh + 2, -4)

# ---------------------------------------------------------------- 15 snail
def snail(P, L, R, s):
    d = 11 + s
    parts = [P("foot", 0, 0, 0, 5, 3, d, "belly", feat=("eyes",) if False else ()), P("neck", 0, 3, d / 2 - 1, 4, 4, 3, "body", parent="foot", role="head", off=(-2, 0, -1), feat=("eyes", "cheeks"))]
    for sd, n in ((-1, "L"), (1, "R")):
        parts.append(P(f"stalk{n}", sd * 1.5, 7, d / 2, 1, 3, 1, "trim", parent="neck", role="sway", phase=sd * 1.2))
        parts.append(P(f"bulb{n}", sd * 1.5, 10, d / 2, 2, 2, 2, "glow", parent=f"stalk{n}", role="sway", phase=sd * 1.2))
    sh = 7 + 2 * s
    parts += [P("shellA", 0, 3, -2, sh, sh, sh, "accent", feat=("bands",), role="bob"),
              P("shellB", 0, 3 + sh, -2, sh - 3, 2, sh - 3, "band", parent="shellA"),
              P("shellC", 0, 5 + sh, -2, 2, 2, 2, "glow", parent="shellB")]
    return parts, A_("neck", 7, d / 2, 4, 3, "shellA", 5 + sh, -2 - sh / 2, -2 + sh / 2, 3, -d / 2)

# ---------------------------------------------------------------- 16 mushroom
def mushroom(P, L, R, s):
    sh = 6 + s; cw = 11 + 2 * s
    parts = [P("body", 0, 2, 0, 5 + s, sh, 5 + s, "belly", feat=("eyes", "mouth")),
             P("gills", 0, 2 + sh, 0, cw - 3, 1, cw - 3, "trim", parent="body"),
             P("cap", 0, 3 + sh, 0, cw, 3, cw, "accent", parent="body", feat=("spots", "spots")),
             P("capTop", 0, 6 + sh, 0, cw - 5, 2, cw - 5, "accent", parent="cap", feat=("spots",))]
    parts += legs(L, (-1.5, 1.5), (0,), 2, 2, 2, "trim", d=2)
    for sd, n in ((-1, "L"), (1, "R")):
        parts.append(P(f"arm{n}", sd * (3 + s / 2), 2 + sh - 1, 0, 1, 3, 1, "belly", parent="body", role="sway", phase=sd, off=(-.5, -3, -.5)))
    return parts, A_("cap", 8 + sh, 0, cw - 5, cw - 5, "cap", 8 + sh, -cw / 3, cw / 3, 4, -3)

# ---------------------------------------------------------------- 17 stump_tree
def stump_tree(P, L, R, s):
    h = 9 + 2 * s; w = 8 + s; lh = 3
    parts = [P("body", 0, lh, 0, w, h, w, "body", feat=("eyes", "mouth", "bands"))]
    parts += legs(L, (-w / 4, w / 4), (-1, 1), lh, 2, lh, "trim")
    for sd, n in ((-1, "L"), (1, "R")):
        parts.append(P(f"branch{n}", sd * (w / 2), lh + h - 2, 0, 5, 2, 2, "trim", parent="body", role="sway", phase=sd, off=(-5 if sd < 0 else 0, -1, -1), rot=(0, 0, sd * 20)))
        parts.append(P(f"leaves{n}", sd * (w / 2 + 4), lh + h - 1, 0, 4, 3, 4, "accent", parent=f"branch{n}", role="sway", phase=sd + 1, off=(-2, 0, -2)))
    for i, (x, z, ww) in enumerate(((-2, 1, 6), (2, -1, 6), (0, 0, 7))):
        parts.append(P(f"crown{i}", x, lh + h + i * 2, z, ww, 3, ww, "accent" if i % 2 == 0 else "band", parent="body", role="sway", phase=i * .7, feat=("spots",) if i == 2 else ()))
    return parts, A_("body", lh + h + 6, 0, 7, 7, "body", lh + h, -w / 2, w / 2, lh + 2, -w / 2)

# ---------------------------------------------------------------- 18 golem
def golem(P, L, R, s):
    lh = 4 + s; tw = 9 + s * 2
    parts = [P("body", 0, lh, 0, tw, 7 + s, 6, "body", feat=("veins", "core") if R.random() < .5 else ("veins",))]
    parts += legs(L, (-tw / 4 - .5, tw / 4 + .5), (0,), lh, 3, lh, "trim", d=4)
    for sd, n in ((-1, "L"), (1, "R")):
        parts.append(P(f"arm{n}", sd * (tw / 2 + 1.5), lh + 6 + s, 0, 4, 8 + s, 4, "accent", role="legB" if sd < 0 else "legA", off=(-2, -8 - s, -2), feat=("bands",)))
        parts.append(P(f"fist{n}", sd * (tw / 2 + 1.5), lh - 2 + s, 0, 5, 4, 5, "trim", parent=f"arm{n}", off=(-2.5, -1, -2.5)))
    hh = 4 + R.choice([0, 1])
    parts.append(P("head", 0, lh + 6 + s, 1, 5, hh, 5, "body", parent="body", role="head", off=(-2.5, 0, -2.5), feat=("eyes",)))
    for i in range(R.choice([2, 3])):
        parts.append(P(f"rock{i}", -2 + i * 2, lh + 7 + s, -3, 3 + i % 2, 3, 3, "trim", parent="body"))
    return parts, A_("head", lh + 6 + s + hh, 1, 5, 5, "body", lh + 7 + s, -3, 3, lh + 3, -3)

# ---------------------------------------------------------------- 19 cloud
def cloud(P, L, R, s):
    y0 = 6
    parts = [P("body", 0, y0, 0, 8 + s, 5, 7 + s, "body", feat=("eyes", "cheeks"), role="bob")]
    k = R.choice([4, 5, 6])
    for i in range(k):
        a = i * 2 * math.pi / k + .4; r = 5 + s
        sz = R.choice([3, 4, 5])
        parts.append(P(f"puff{i}", math.cos(a) * r, y0 + 1, math.sin(a) * r * .8, sz, sz - 1, sz, "belly" if i % 2 else "body", parent="body", role="bob", phase=i * .8))
    for i, x in enumerate((-2, 1, 3)[:R.choice([2, 3])]):
        parts.append(P(f"drip{i}", x, y0, 0, 1, 4 + i, 1, "glow", parent="body", role="sway", phase=i))
    return parts, A_("body", y0 + 5, 0, 8 + s, 7 + s, "body", y0 + 5, -3, 3, y0 + 2, -4)

# ---------------------------------------------------------------- 20 lantern_object
def lantern_object(P, L, R, s):
    h = 8 + s; lh = 3
    parts = [P("base", 0, lh, 0, 7, 1, 7, "trim"), P("body", 0, lh + 1, 0, 6, h, 6, "glow", feat=("eyes", "glowface"), role="bob"),
             P("cap", 0, lh + 1 + h, 0, 8, 2, 8, "trim", parent="body"), P("hook", 0, lh + 3 + h, 0, 1, 3, 1, "trim", parent="cap"),
             P("ring", 0, lh + 6 + h, 0, 3, 1, 1, "band", parent="hook", role="sway", off=(-1.5, 0, -.5))]
    parts += legs(L, (-2, 2), (0,), lh, 1, lh, "trim")
    for sd, n in ((-1, "L"), (1, "R")):
        parts.append(P(f"bar{n}", sd * 3.2, lh + 1, 3.2, 1, h, 1, "trim", parent="body"))
    return parts, A_("cap", lh + 7 + h, 0, 6, 6, "body", lh + 3 + h, -3, 3, lh + 3, -3)

# ---------------------------------------------------------------- 21 book_object
def book_object(P, L, R, s):
    h = 9 + s; y0 = 4
    parts = [P("pages", 0, y0, 0, 5, h, 3, "belly", feat=("eyes",), role="bob"), P("spine", 0, y0, -2, 5, h, 1, "trim", parent="pages", role="bob")]
    for sd, n in ((-1, "L"), (1, "R")):
        parts.append(P(f"cover{n}", sd * 2.5, y0, -1.5, 6 + s, h, 1, "accent", parent="pages", role="wingL" if sd < 0 else "wingR", off=(-(6 + s) if sd < 0 else 0, 0, -.5), feat=("bands",) if s else ()))
    parts.append(P("ribbon", 0, y0, -2, 1, 6, 1, "band", parent="spine", role="sway", off=(-.5, -6, -.5)))
    parts.append(P("clasp", 0, y0 + h * .5, 1.5, 2, 2, 1, "glow", parent="pages", off=(-1, 0, 0)))
    return parts, A_("pages", y0 + h, 0, 5, 3, "pages", y0 + h, -1, 1, y0 + 2, -3)

# ---------------------------------------------------------------- 22 jar_vessel
def jar_vessel(P, L, R, s):
    h = 8 + s; w = 8 + s; lh = 2
    parts = [P("body", 0, lh, 0, w, h, w, "body", feat=("eyes", "bands", "mouth")), P("neck", 0, lh + h, 0, w - 3, 2, w - 3, "trim", parent="body"),
             P("lid", 0, lh + h + 2, 0, w - 2, 1, w - 2, "accent", parent="neck", role="bob"), P("knob", 0, lh + h + 3, 0, 2, 2, 2, "glow", parent="lid", role="bob")]
    parts += legs(L, (-2, 2), (0,), lh, 2, lh, "trim")
    for sd, n in ((-1, "L"), (1, "R")):
        parts.append(P(f"handle{n}", sd * (w / 2 + 1), lh + h - 1, 0, 2, 5, 1, "band", parent="body", off=(-1, -5, -.5)))
    return parts, A_("lid", lh + h + 5, 0, w - 2, w - 2, "body", lh + h + 3, -w / 3, w / 3, lh + 3, -w / 2)

# ---------------------------------------------------------------- 23 wheel_roller
def wheel_roller(P, L, R, s):
    r = 10 + 2 * s; lh = 1
    parts = [P("wheel", 0, lh + r / 2, 0, r, r, 4, "body", role="roll", off=(-r / 2, -r / 2, -2), feat=("veins",)),
             P("hub", 0, lh + r / 2, 2, 4, 4, 3, "glow", parent="wheel", role="roll", off=(-2, -2, 0), feat=("eyes", "glowface")),
             P("rim", 0, lh + r / 2, -2, r - 2, r - 2, 2, "trim", parent="wheel", role="roll", off=(-(r - 2) / 2, -(r - 2) / 2, -1), feat=("bands",))]
    for sd, n in ((-1, "L"), (1, "R")):
        parts.append(L(f"foot{n}", sd * 2, 2, 0, 2, 2, 3, "accent", role="legA" if sd < 0 else "legB"))
    parts.append(P("faceplate", 0, lh + r / 2 - 2, 2.5, 7, 4, 1, "belly", feat=("eyes", "mouth"), off=(-3.5, 0, 0)))
    return parts, A_("wheel", lh + r, 0, r, 4, "wheel", lh + r, -2, 2, lh + r / 2, -3)

# ---------------------------------------------------------------- 24 turtle
def turtle(P, L, R, s):
    w = 10 + 2 * s; d = 11 + s; lh = 3
    parts = [P("body", 0, lh, 0, w, 4, d, "belly"), P("shell", 0, lh + 4, 0, w - 1, 4, d - 1, "accent", feat=("bands", "spots")),
             P("shellTop", 0, lh + 8, 0, w - 4, 2, d - 4, "band", parent="shell", feat=("veins",))]
    parts += legs(L, (-w / 2 + 1, w / 2 - 1), (d / 2 - 2, -d / 2 + 2), lh, 3, lh, "trim")
    parts.append(P("neck", 0, lh + 1, d / 2, 3, 4, 3, "body", parent="body", off=(-1.5, 0, -1)))
    parts.append(P("head", 0, lh + 2, d / 2 + 2, 5, 4, 5, "body", parent="neck", role="head", off=(-2.5, 0, -1), feat=("eyes", "mouth")))
    parts.append(P("tailA", 0, lh + 1, -d / 2, 2, 2, 3, "trim", parent="body", role="tail", off=(-1, 0, -3)))
    return parts, A_("head", lh + 6, d / 2 + 3, 5, 5, "shell", lh + 10, -d / 3, d / 3, lh + 1, -d / 2 - 2)

# ---------------------------------------------------------------- 25 bat_moth
def bat_moth(P, L, R, s):
    y0 = 4
    parts = [P("body", 0, y0, 0, 4, 6, 4, "body", feat=("belly",)), P("head", 0, y0 + 5, 0, 5, 4, 4, "body", parent="body", role="head", off=(-2.5, 0, -1), feat=("eyes", "cheeks"))]
    for sd, n in ((-1, "L"), (1, "R")):
        wl = 8 + 2 * s
        parts.append(P(f"wing{n}", sd * 2, y0 + 5, -1, wl, 1, 7, "accent", parent="body", role="wingL" if sd < 0 else "wingR", off=(-wl if sd < 0 else 0, 0, -3.5), feat=("veins", "spots")))
        parts.append(P(f"tip{n}", sd * (2 + wl), y0 + 5, -1, 5, 1, 4, "band", parent=f"wing{n}", role="wingL" if sd < 0 else "wingR", phase=.5, off=(-5 if sd < 0 else 0, 0, -2)))
        parts.append(L(f"foot{n}", sd * 1, y0, 0, 1, 3, 1, "trim", role="legA" if sd < 0 else "legB"))
    return parts, A_("head", y0 + 9, 0, 5, 4, "body", y0 + 6, -2, 2, y0 + 2, -2)

# ---------------------------------------------------------------- 26 frog_hopper
def frog_hopper(P, L, R, s):
    w = 8 + s; lh = 3
    parts = [P("body", 0, lh, 0, w, 5, 8, "body", feat=("belly", "spots")), P("head", 0, lh + 3, 4, w, 4, 5, "body", parent="body", role="head", off=(-w / 2, 0, -1), feat=("mouth",)),]
    for sd, n in ((-1, "L"), (1, "R")):
        parts.append(P(f"eyeB{n}", sd * (w / 2 - 1.5), lh + 7, 5, 3, 3, 3, "white", parent="head", feat=("eyes",)))
        parts.append(L(f"hind{n}", sd * (w / 2 + .5), lh + 3, -2, 3, 5 + s, 4, "trim", role="legA" if sd < 0 else "legB"))
        parts.append(L(f"fore{n}", sd * (w / 2 - 1), lh + 1, 4, 2, lh + 1, 2, "accent", role="legB" if sd < 0 else "legA"))
    parts.append(P("throat", 0, lh + 1, 6.5, w - 3, 3, 1, "belly", parent="head", role="bob", off=(-(w - 3) / 2, 0, 0)))
    return parts, A_("head", lh + 10, 4, w, 5, "body", lh + 5, -4, 3, lh + 3, -4)

# ---------------------------------------------------------------- 27 octo
def octo(P, L, R, s):
    w = 8 + s * 2; h = 8 + s; y0 = 5
    parts = [P("body", 0, y0, 0, w, h, w, "body", feat=("eyes", "cheeks", "spots")), P("crown", 0, y0 + h, 0, w - 3, 2, w - 3, "accent", parent="body")]
    k = 6 + 2 * R.choice([0, 1])
    for i in range(k):
        a = i * 2 * math.pi / k; x, z = math.cos(a) * (w / 2 - 1), math.sin(a) * (w / 2 - 1)
        parts.append(L(f"tent{i}", x, y0 + 1, z, 2, y0 + 1, 2, "trim" if i % 2 else "accent", role="legA" if i % 2 else "legB"))
    return parts, A_("crown", y0 + h + 2, 0, w - 3, w - 3, "body", y0 + h, -w / 3, w / 3, y0 + 2, -w / 2)

# ---------------------------------------------------------------- 28 raptor_biped
def raptor_biped(P, L, R, s):
    lh = 7 + s; d = 9 + s
    parts = [P("body", 0, lh, 0, 5, 6, d, "body", feat=("belly", "stripes") if R.random() < .5 else ("belly",))]
    parts += legs(L, (-2, 2), (0,), lh + 1, 3, lh + 1, "trim", d=3)
    for sd, n in ((-1, "L"), (1, "R")):
        parts.append(L(f"arm{n}", sd * 3, lh + 4, d / 2 - 1, 1, 3, 1, "accent", role="legB" if sd < 0 else "legA"))
    parts.append(P("head", 0, lh + 4, d / 2, 5, 5, 6, "body", parent="body", role="head", off=(-2.5, 0, -1), feat=("eyes", "mouth")))
    parts += [P("tailA", 0, lh + 2, -d / 2, 4, 4, 5, "body", parent="body", role="wave", off=(-2, 0, -5)),
              P("tailB", 0, lh + 2, -d / 2 - 5, 3, 3, 5, "accent", parent="tailA", role="wave", phase=.8, off=(-1.5, 0, -5)),
              P("tailC", 0, lh + 2, -d / 2 - 10, 2, 2, 4, "band", parent="tailB", role="wave", phase=1.6, off=(-1, 0, -4))]
    return parts, A_("head", lh + 9, d / 2 + 2, 5, 6, "body", lh + 6, -d / 2 + 1, d / 2 - 1, lh + 2, -d / 2)

# ---------------------------------------------------------------- 29 sprite_cube
def sprite_cube(P, L, R, s):
    y0 = 6; c = 6 + s
    parts = [P("body", 0, y0, 0, c, c, c, "body", role="bob", feat=("eyes", "mouth", "veins"))]
    for i in range(R.choice([3, 4])):
        r = 5 + s + i; sz = R.choice([2, 3])
        parts.append(P(f"orb{i}", 0, y0 + 1 + i * 2, 0, sz, sz, sz, "glow" if i % 2 else "accent", parent="body", role="orbit", phase=i * 1.7, off=(r, 0, -sz / 2)))
    return parts, A_("body", y0 + c, 0, c, c, "body", y0 + c, -c / 3, c / 3, y0 + c / 2, -c / 2)

# ---------------------------------------------------------------- 30 kite_ray
def kite_ray(P, L, R, s):
    y0 = 5; w = 12 + 2 * s
    parts = [P("body", 0, y0, 0, 6, 3, 10, "body", role="bob", feat=("eyes", "belly"))]
    for sd, n in ((-1, "L"), (1, "R")):
        parts.append(P(f"flap{n}", sd * 3, y0 + 1, 0, w / 2, 1, 8, "accent", parent="body", role="wingL" if sd < 0 else "wingR", off=(-w / 2 if sd < 0 else 0, 0, -4), feat=("spots", "veins")))
        parts.append(P(f"edge{n}", sd * (3 + w / 2), y0 + 1, 0, 4, 1, 5, "band", parent=f"flap{n}", role="wingL" if sd < 0 else "wingR", phase=.6, off=(-4 if sd < 0 else 0, 0, -2.5)))
    parts += [P("lash0", 0, y0 + 1, -5, 1, 1, 5, "trim", parent="body", role="wave", off=(-.5, 0, -5)), P("lash1", 0, y0 + 1, -10, 1, 1, 6 + s, "glow", parent="lash0", role="wave", phase=1, off=(-.5, 0, -6 - s))]
    return parts, A_("body", y0 + 3, 2, 6, 6, "body", y0 + 3, -4, 4, y0 + 1, -5)

# ---------------------------------------------------------------- 31 mole_digger
def mole_digger(P, L, R, s):
    lh = 3; w = 7 + s
    parts = [P("body", 0, lh, 0, w, 6, 9, "body", feat=("belly",)), P("head", 0, lh + 1, 5, 5, 5, 4, "body", parent="body", role="head", off=(-2.5, 0, -1), feat=("eyes",)),
             P("snout", 0, lh + 1, 9, 3, 3, 4, "accent", parent="head", off=(-1.5, 0, 0), feat=("mouth",))]
    for sd, n in ((-1, "L"), (1, "R")):
        parts.append(P(f"shovel{n}", sd * (w / 2 + 2), lh + 5, 3, 4, 6, 3, "band", role="legA" if sd < 0 else "legB", off=(-2, -6, -1), feat=("stripes",)))
        parts.append(P(f"nails{n}", sd * (w / 2 + 2), lh - 1, 5, 4, 2, 2, "white", parent=f"shovel{n}", off=(-2, -2, -1)))
        parts.append(L(f"hind{n}", sd * 2, lh, -3, 2, lh, 3, "trim", role="legB" if sd < 0 else "legA"))
    return parts, A_("head", lh + 6, 5, 5, 4, "body", lh + 6, -4, 4, lh + 3, -4)

# ---------------------------------------------------------------- 32 tall_stilt
def tall_stilt(P, L, R, s):
    lh = 12 + 2 * s
    parts = [P("body", 0, lh, 0, 6, 5, 6, "body", feat=("belly", "bands"))]
    parts += legs(L, (-1.5, 1.5), (0,), lh, 1, lh, "accent", d=1)
    parts += legs(L, (-1.5, 1.5), (0,), 2, 3, 2, "trim", d=4, pre="toe")
    parts.append(P("head", 0, lh + 4, 1, 5, 4, 5, "body", parent="body", role="head", off=(-2.5, 0, -1), feat=("eyes", "cheeks")))
    parts.append(P("hat", 0, lh + 8, 1, 3, 2, 3, "band", parent="head", role="sway"))
    for sd, n in ((-1, "L"), (1, "R")):
        parts.append(P(f"arm{n}", sd * 3.5, lh + 4, 0, 1, 5, 1, "trim", parent="body", role="sway", phase=sd, off=(-.5, -5, -.5)))
    return parts, A_("hat", lh + 10, 1, 3, 3, "body", lh + 5, -3, 3, lh + 2, -3)

# ---------------------------------------------------------------- 33 armadillo_ball
def armadillo_ball(P, L, R, s):
    lh = 2; n = 4 + R.choice([0, 1]); parts = []
    parts.append(P("body", 0, lh, 0, 8 + s, 4, 10, "belly", feat=("belly",)))
    for i in range(n):
        z = 4 - i * 2.4
        parts.append(P(f"plate{i}", 0, lh + 4, z, 8 + s - (i % 2), 4 - (1 if i in (0, n - 1) else 0), 3, "accent" if i % 2 else "body", parent="body", role="bob", phase=i * .4, feat=("bands",)))
    parts += legs(L, (-3, 3), (3, -3), lh, 2, lh, "trim")
    parts.append(P("head", 0, lh + 1, 6, 5, 5, 4, "body", parent="body", role="head", off=(-2.5, 0, -1), feat=("eyes", "mouth")))
    return parts, A_("head", lh + 6, 6, 5, 4, "body", lh + 8, -5, 4, lh + 3, -6)

# ---------------------------------------------------------------- 34 totem
def totem(P, L, R, s):
    parts = [P("base", 0, 2, 0, 8, 4, 6, "trim", feat=("eyes", "mouth", "bands")), P("mid", 0, 6, 0, 6, 4 + s, 6, "body", parent="base", feat=("eyes", "glow")),
             P("top", 0, 6 + 4 + s, 0, 7, 4, 7, "accent", parent="mid", role="head", feat=("eyes", "cheeks"))]
    parts += legs(L, (-2, 2), (0,), 2, 2, 2, "band")
    for sd, n in ((-1, "L"), (1, "R")):
        parts.append(P(f"wingblock{n}", sd * 4.5, 8, 0, 3, 3, 2, "band", parent="mid", role="wingL" if sd < 0 else "wingR", off=(-3 if sd < 0 else 0, 0, -1)))
    return parts, A_("top", 10 + s + 4, 0, 7, 7, "mid", 10 + s, -3, 3, 4, -3)

# ---------------------------------------------------------------- 35 crystal_cluster
def crystal_cluster(P, L, R, s):
    lh = 2; h = 7 + s * 2
    parts = [P("body", 0, lh, 0, 6, h, 5, "body", feat=("core", "veins", "eyes"))]
    parts += legs(L, (-2, 2), (-1, 1), lh, 2, lh, "trim")
    k = R.choice([4, 5, 6])
    for i in range(k):
        a = i * 2 * math.pi / k; hh = R.choice([5, 6, 7, 9]) + s
        parts.append(P(f"shard{i}", math.cos(a) * 3, lh + h * .45, math.sin(a) * 2.5, 2, hh, 2, "glow" if i % 2 else "accent", parent="body", rot=(math.sin(a) * 25, 0, -math.cos(a) * 25), feat=("glowface",) if i % 2 else ()))
    parts.append(P("apex", 0, lh + h, 0, 3, 4, 3, "glow", parent="body", role="bob", feat=("glowface",)))
    return parts, A_("apex", lh + h + 4, 0, 3, 3, "body", lh + h, -2, 2, lh + 2, -3)

# ---------------------------------------------------------------- 36 gear_machine
def gear_machine(P, L, R, s):
    h = 7 + s; w = 9 + s; ty = 3
    parts = [P("body", 0, ty, 0, w, h, 8, "body", feat=("bands", "veins"))]
    for sd, n in ((-1, "L"), (1, "R")):
        parts.append(L(f"tread{n}", sd * (w / 2 + 1), ty + 1, 0, 3, ty + 1, 10, "trim", role="legA" if sd < 0 else "legB", feat=("bands",)))
    parts.append(P("lens", 0, ty + h * .55, 4, 5, 4, 2, "glow", parent="body", off=(-2.5, 0, 0), feat=("cyclops", "glowface")))
    parts.append(P("cog", 0, ty + h, 0, 5, 1, 5, "accent", parent="body", role="spin", feat=("bands",)))
    parts.append(P("antenna", 3, ty + h, -2, 1, 5, 1, "trim", parent="body", role="sway"))
    parts.append(P("antennaTip", 3, ty + h + 5, -2, 2, 2, 2, "glow", parent="antenna", role="sway"))
    parts.append(P("hatch", 0, ty + 2, -4.5, 5, 4, 1, "band", parent="body", off=(-2.5, 0, 0)))
    return parts, A_("body", ty + h, 0, w, 8, "body", ty + h, -3, 3, ty + 3, -4)

# ---------------------------------------------------------------- 37 plant_flower
def plant_flower(P, L, R, s):
    lh = 3; sh = 7 + 2 * s
    parts = [P("stem", 0, lh, 0, 3, sh, 3, "body", feat=("belly",)), P("bud", 0, lh + sh, 1, 5, 5, 4, "belly", parent="stem", role="head", off=(-2.5, 0, -1), feat=("eyes", "mouth"))]
    parts += legs(L, (-1.5, 1.5), (0,), lh, 2, lh, "trim")
    k = R.choice([5, 6, 7])
    for i in range(k):
        a = i * 2 * math.pi / k; x, y = math.cos(a) * 4.5, math.sin(a) * 4.5
        parts.append(P(f"petal{i}", x, lh + sh + 2.5 + y, 3, 3, 3, 1, "accent" if i % 2 else "band", parent="bud", role="sway", phase=i * .7, off=(-1.5, -1.5, 0)))
    for sd, n in ((-1, "L"), (1, "R")):
        parts.append(P(f"leaf{n}", sd * 1.5, lh + sh * .5, 0, 5, 1, 3, "accent", parent="stem", role="sway", phase=sd, off=(-5 if sd < 0 else 0, 0, -1.5), rot=(0, 0, sd * -18)))
    return parts, A_("bud", lh + sh + 5, 1, 5, 4, "stem", lh + sh, -1, 1, lh + 2, -2)

# ---------------------------------------------------------------- 38 egg_critter
def egg_critter(P, L, R, s):
    w = 8 + s * 2; lh = 2
    parts = [P("shell", 0, lh, 0, w, 5, w, "belly", feat=("spots", "bands")), P("body", 0, lh + 3, 0, w - 3, 5 + s, w - 3, "body", feat=("eyes", "cheeks", "mouth"))]
    k = 6
    for i in range(k):
        a = i * 2 * math.pi / k; r = (w - 1) / 2
        parts.append(P(f"jag{i}", math.cos(a) * r, lh + 5, math.sin(a) * r, 2, 3 + (i % 2) * 2, 2, "belly", parent="shell"))
    parts += legs(L, (-2, 2), (0,), lh, 2, lh, "accent")
    for sd, n in ((-1, "L"), (1, "R")):
        parts.append(P(f"arm{n}", sd * (w / 2 - 1.2), lh + 6, 0, 1, 3, 1, "body", parent="body", role="sway", phase=sd, off=(-.5, -3, -.5)))
    return parts, A_("body", lh + 8 + s, 0, w - 3, w - 3, "body", lh + 8 + s, -2, 2, lh + 3, -w / 2)

# ================================================================ table
def plan(fn, move, stats, types, desc, tail=False, back=False, head_orn=True, tem=None):
    return dict(fn=fn, move=move, stats=stats, types=types, desc=desc, tail=tail, back=back, head_orn=head_orn, tem=tem or {})

#   stats weights: (hp, atk, def, spd), sum ~ 4.0.  tem = relative temperament weights for this body plan.
PLANS = {
 "blob": plan(blob, "WADDLE", (1.2, .9, .9, .9), ["NORMAL", "VENOM", "TIDE", "SHADE", "GROVE", "SPARK"], ["A lump that thinks it is a hero", "Wobbles first and asks questions never", "Mostly goo, partly opinion"], tail=False, tem=dict(PEACEFUL=3, CURIOUS=3, NEUTRAL=3, SHY=1)),
 "pudge_biped": plan(pudge_biped, "WADDLE", (1.2, .9, 1.1, .8), ["NORMAL", "FLAME", "GROVE", "FROST", "TIDE", "STONE"], ["A round little walker with big feelings", "Stands up straight for photos and nothing else", "Too round to fall over, too proud to admit it"], tail=True, tem=dict(PEACEFUL=3, CURIOUS=2, NEUTRAL=3, TERRITORIAL=1)),
 "quad_sturdy": plan(quad_sturdy, "WALK", (1.2, 1.0, 1.1, .7), ["STONE", "GROVE", "NORMAL", "FLAME", "FROST", "TIDE"], ["A sturdy four-legged trundler", "Moves like a wheelbarrow with a plan", "Stubborn, loyal and heavier than it looks"], tail=True, back=True, tem=dict(NEUTRAL=4, TERRITORIAL=3, PEACEFUL=2, AGGRESSIVE=1)),
 "quad_lean": plan(quad_lean, "WALK", (.8, 1.0, .7, 1.5), ["GALE", "FLAME", "SPARK", "SHADE", "FROST", "VENOM"], ["Lean, quick and permanently late", "All legs and long tail, and it knows it", "Circles you twice before deciding"], back=True, tem=dict(CURIOUS=3, SHY=2, AGGRESSIVE=2, TERRITORIAL=2, NEUTRAL=2)),
 "bird_round": plan(bird_round, "HOP", (.9, .9, .8, 1.4), ["GALE", "NORMAL", "FLAME", "FROST", "SPARK", "RADIANT"], ["A round bird that has given up on flying gracefully", "Hops everywhere out of principle", "Flaps for emphasis, not lift"], tem=dict(PEACEFUL=3, CURIOUS=3, SHY=2, NEUTRAL=2)),
 "bird_tall": plan(bird_tall, "WALK", (.8, 1.0, .7, 1.5), ["GALE", "TIDE", "RADIANT", "GROVE", "SPARK"], ["Stalks about on legs that are mostly legs", "Stands on one leg and judges you", "Elegant until it sneezes"], tem=dict(SHY=3, NEUTRAL=3, CURIOUS=2, TERRITORIAL=2)),
 "serpent": plan(serpent, "SCUTTLE", (.8, 1.2, .7, 1.3), ["VENOM", "SHADE", "TIDE", "GROVE", "SPARK", "FLAME"], ["Pours itself across the ground", "A scarf with a bad attitude", "Moves in an S and thinks in a Z"], tem=dict(SHY=2, NEUTRAL=3, TERRITORIAL=3, AGGRESSIVE=3)),
 "caterpillar": plan(caterpillar, "SCUTTLE", (1.3, .8, 1.0, .8), ["GROVE", "NORMAL", "VENOM", "RADIANT", "GALE"], ["A stack of fuzzy segments marching in step", "Eats, naps, eats again, repeats", "Dreams of being something with wings"], tem=dict(PEACEFUL=4, SHY=2, CURIOUS=2, NEUTRAL=2)),
 "fish_walker": plan(fish_walker, "WADDLE", (1.0, 1.0, .9, 1.1), ["TIDE", "FROST", "SPARK", "VENOM", "SHADE"], ["A fish that left the water and kept the attitude", "Flops purposefully on two small legs", "Gasps dramatically but never actually suffers"], tem=dict(CURIOUS=3, NEUTRAL=3, SHY=2, TERRITORIAL=2)),
 "jelly": plan(jelly, "FLOAT", (1.0, .9, .6, 1.2), ["TIDE", "VENOM", "SPARK", "SHADE", "RADIANT", "FROST"], ["Drifts as if the air were slow water", "Glows when it is happy and when it is not", "A bell of jelly trailing ribbons"], tem=dict(PEACEFUL=3, CURIOUS=3, NEUTRAL=2, AGGRESSIVE=1)),
 "ghost": plan(ghost, "FLOAT", (.8, 1.1, .6, 1.5), ["SHADE", "RADIANT", "FROST", "NORMAL", "FLAME"], ["Half a sheet and half a secret", "Passes through rooms and apologises to nobody", "Hovers just out of reach, giggling"], tem=dict(SHY=3, CURIOUS=3, NEUTRAL=2, TERRITORIAL=2, AGGRESSIVE=1)),
 "insect_flyer": plan(insect_flyer, "FLOAT", (.7, 1.0, .7, 1.8), ["GALE", "SPARK", "GROVE", "VENOM", "RADIANT", "FLAME"], ["Buzzes in lazy circles around nothing", "Four wings, zero sense of direction", "Hums a tune it forgot the end of"], tem=dict(CURIOUS=3, NEUTRAL=3, TERRITORIAL=2, AGGRESSIVE=2)),
 "spider": plan(spider, "SCUTTLE", (.8, 1.1, .8, 1.3), ["VENOM", "SHADE", "GEAR", "GROVE", "FROST"], ["Eight legs and a plan for each of them", "Ticks along on tiptoe, thinking hard", "Watches from corners, mostly out of shyness"], tem=dict(SHY=3, NEUTRAL=2, TERRITORIAL=3, AGGRESSIVE=3)),
 "crab": plan(crab, "SCUTTLE", (1.0, 1.2, 1.3, .5), ["TIDE", "STONE", "FLAME", "GEAR", "FROST"], ["Sidesteps through trouble claws first", "Waves both pincers at everything", "A tiny fortress with opinions"], back=True, tem=dict(TERRITORIAL=4, NEUTRAL=3, AGGRESSIVE=2, CURIOUS=1)),
 "snail": plan(snail, "WADDLE", (1.2, .7, 1.4, .3), ["TIDE", "GROVE", "STONE", "RADIANT", "VENOM"], ["Carries its house and all of its worries", "Slow, shiny and in no hurry whatsoever", "Leaves a gentle sparkle behind"], tem=dict(PEACEFUL=4, SHY=3, NEUTRAL=3)),
 "mushroom": plan(mushroom, "WADDLE", (1.1, .8, 1.0, .8), ["GROVE", "VENOM", "SHADE", "RADIANT", "NORMAL"], ["A cap on legs that gets lost in damp places", "Releases a puff when startled, then looks sorry", "Keeps tidy gills and untidy secrets"], tem=dict(PEACEFUL=3, SHY=3, CURIOUS=2, NEUTRAL=2)),
 "stump_tree": plan(stump_tree, "WALK", (1.4, .9, 1.2, .5), ["GROVE", "STONE", "FLAME", "SHADE", "GALE"], ["A stump that decided to go for a walk", "Roots tapping softly on the ground", "Speaks only in creaks, quite sincerely"], tem=dict(NEUTRAL=4, PEACEFUL=2, TERRITORIAL=3, AGGRESSIVE=1)),
 "golem": plan(golem, "WALK", (1.3, 1.2, 1.4, .3), ["STONE", "GEAR", "FLAME", "FROST", "SHADE", "SPARK"], ["A heap of rubble with manners", "Stacked, stubborn and slow to move", "Rumbles when pleased, rumbles louder when not"], back=True, tem=dict(NEUTRAL=3, TERRITORIAL=4, AGGRESSIVE=2, PEACEFUL=1)),
 "cloud": plan(cloud, "FLOAT", (.9, .9, .6, 1.3), ["GALE", "SPARK", "FROST", "TIDE", "RADIANT"], ["A small cloud with a smaller storm inside", "Drizzles when it feels left out", "Puffs up large, deflates cheerfully"], tem=dict(PEACEFUL=4, CURIOUS=3, NEUTRAL=2, SHY=1)),
 "lantern_object": plan(lantern_object, "HOP", (.8, .9, .8, 1.2), ["FLAME", "RADIANT", "SHADE", "SPARK", "GEAR"], ["A lantern that learned to hop", "Shines brightest when nobody is looking", "Clinks happily with every step"], tail=False, tem=dict(CURIOUS=4, PEACEFUL=2, NEUTRAL=3, SHY=2)),
 "book_object": plan(book_object, "FLOAT", (.8, 1.0, .7, 1.4), ["RADIANT", "SHADE", "NORMAL", "GALE", "SPARK"], ["A book that reads you instead", "Flaps its covers like a very serious moth", "Full of blank pages and strong feelings"], tem=dict(CURIOUS=4, SHY=3, NEUTRAL=3)),
 "jar_vessel": plan(jar_vessel, "WADDLE", (1.1, .8, 1.1, .8), ["VENOM", "TIDE", "GROVE", "FLAME", "GEAR", "NORMAL"], ["A jar with feet and unfinished business", "Rattles whenever it gets excited", "Keeps something inside and refuses to say what"], tail=True, tem=dict(NEUTRAL=3, PEACEFUL=2, SHY=3, TERRITORIAL=2)),
 "wheel_roller": plan(wheel_roller, "SCUTTLE", (.8, 1.0, 1.1, 1.3), ["GEAR", "SPARK", "STONE", "FLAME", "GALE"], ["Rolls first and thinks about it afterwards", "A wheel that took the scenic route", "Goes round and round and quite likes it"], tem=dict(CURIOUS=3, NEUTRAL=3, TERRITORIAL=2, AGGRESSIVE=2)),
 "turtle": plan(turtle, "WADDLE", (1.2, .8, 1.5, .3), ["STONE", "TIDE", "GROVE", "FROST", "GEAR", "RADIANT"], ["Patient under a shell shaped like a wall", "Peeks out slowly and withdraws politely", "Has never rushed and never been late"], back=True, tem=dict(PEACEFUL=3, NEUTRAL=4, SHY=3, TERRITORIAL=1)),
 "bat_moth": plan(bat_moth, "FLOAT", (.7, 1.0, .6, 1.8), ["SHADE", "GALE", "RADIANT", "VENOM", "FROST"], ["Wings far too large for its worries", "Flutters in lamplight and apologises to the bulb", "Sleeps upside down and dreams sideways"], tem=dict(SHY=3, CURIOUS=3, NEUTRAL=2, AGGRESSIVE=2)),
 "frog_hopper": plan(frog_hopper, "HOP", (1.0, 1.0, .8, 1.2), ["TIDE", "VENOM", "GROVE", "SPARK", "SHADE"], ["Springs about with a perpetual wide grin", "Throat balloons whenever it is thinking", "Big leaps, bigger opinions"], tem=dict(CURIOUS=3, NEUTRAL=3, TERRITORIAL=2, PEACEFUL=2)),
 "octo": plan(octo, "WADDLE", (1.0, 1.1, .8, 1.0), ["TIDE", "SHADE", "VENOM", "GROVE", "SPARK"], ["Eight legs, none of them in step", "Walks like a dropped bowl of spaghetti", "Thinks with its whole head and often loudly"], tem=dict(CURIOUS=3, NEUTRAL=3, TERRITORIAL=2, AGGRESSIVE=2)),
 "raptor_biped": plan(raptor_biped, "WALK", (.9, 1.3, .8, 1.2), ["FLAME", "GROVE", "STONE", "SHADE", "SPARK", "FROST"], ["Struts about on two legs with an air of ownership", "Quick, curious and a little too toothy", "Carries its tail like a flag"], back=True, tem=dict(TERRITORIAL=3, AGGRESSIVE=4, CURIOUS=2, NEUTRAL=2)),
 "sprite_cube": plan(sprite_cube, "FLOAT", (.8, 1.0, .7, 1.5), ["SPARK", "RADIANT", "GEAR", "SHADE", "GALE"], ["A cube with a circle of tiny companions", "Hovers in place, deep in square thought", "Spins its friends around like a clock"], tem=dict(CURIOUS=4, PEACEFUL=2, NEUTRAL=3, SHY=2)),
 "kite_ray": plan(kite_ray, "FLOAT", (.9, 1.0, .7, 1.4), ["TIDE", "GALE", "FROST", "SHADE", "RADIANT"], ["Glides on broad flaps like a lost kite", "Soars in lazy figure-eights", "Trails a long ribbon of whatever it likes"], tem=dict(PEACEFUL=3, CURIOUS=3, NEUTRAL=3, TERRITORIAL=1)),
 "mole_digger": plan(mole_digger, "WALK", (1.1, 1.3, 1.0, .6), ["STONE", "GROVE", "GEAR", "SHADE", "FLAME"], ["Digs first and apologises after", "Big shovels, tiny eyes, huge ambitions", "Surfaces rarely and always in a mood"], back=True, tail=True, tem=dict(SHY=2, NEUTRAL=3, TERRITORIAL=4, AGGRESSIVE=2)),
 "tall_stilt": plan(tall_stilt, "WALK", (.7, .9, .6, 1.8), ["GALE", "RADIANT", "SPARK", "SHADE", "FLAME"], ["Walks on legs twice as long as its patience", "Peers over every hedge and judges the view", "Tip-toes through puddles like they are gossip"], tem=dict(SHY=3, CURIOUS=3, NEUTRAL=3, PEACEFUL=1)),
 "armadillo_ball": plan(armadillo_ball, "WADDLE", (1.0, 1.0, 1.5, .5), ["STONE", "GEAR", "FROST", "FLAME", "GROVE"], ["Rolls into a ball at the first sign of anything", "Plates clack when it walks", "Hard outside, softest inside, and annoyed about both"], back=True, tem=dict(SHY=3, NEUTRAL=4, PEACEFUL=2, TERRITORIAL=2)),
 "totem": plan(totem, "HOP", (1.0, 1.1, 1.0, .9), ["STONE", "RADIANT", "GROVE", "SHADE", "SPARK", "FLAME"], ["A stack of faces that all disagree", "Three heads, one opinion, short legs", "Hops carefully so nothing topples"], tem=dict(NEUTRAL=3, TERRITORIAL=3, CURIOUS=2, AGGRESSIVE=1)),
 "crystal_cluster": plan(crystal_cluster, "SCUTTLE", (.9, 1.1, 1.1, .9), ["RADIANT", "FROST", "STONE", "SPARK", "GEAR"], ["Clicks along on little feet, humming softly", "Shards that chime when it gets annoyed", "Grows a new spike whenever it has a big idea"], tem=dict(NEUTRAL=3, SHY=3, TERRITORIAL=3, CURIOUS=2)),
 "gear_machine": plan(gear_machine, "WALK", (1.0, 1.0, 1.2, .8), ["GEAR", "SPARK", "FLAME", "STONE", "FROST"], ["Chugs forward on treads and good intentions", "A tidy little machine with one very big lens", "Whirs happily and ticks when worried"], back=False, tem=dict(NEUTRAL=4, TERRITORIAL=3, CURIOUS=2, AGGRESSIVE=1)),
 "plant_flower": plan(plant_flower, "HOP", (.9, .8, .7, 1.1), ["GROVE", "RADIANT", "VENOM", "FLAME", "GALE"], ["A flower with feet and a very sunny outlook", "Nods along to every conversation", "Follows the sun in laps around the meadow"], tem=dict(PEACEFUL=4, CURIOUS=3, SHY=2, NEUTRAL=2)),
 "egg_critter": plan(egg_critter, "HOP", (.9, .8, .9, 1.0), ["NORMAL", "GALE", "RADIANT", "TIDE", "FLAME", "FROST"], ["Still wearing half of its shell", "Hatched yesterday and has opinions already", "Peeks out of its jagged crown and chirps"], tem=dict(PEACEFUL=4, CURIOUS=3, SHY=2, NEUTRAL=2)),
}
