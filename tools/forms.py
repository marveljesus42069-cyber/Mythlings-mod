"""Mega / MAX form models. Authored at FINAL world size (the renderer cancels the entity scale),
so each is a genuinely different body, not an enlarged base model."""
import math

def build(P, L, species):
    # ============================================================ MEGA KETTLEBUM : steam locomotive
    K = []; k = K.append
    k(P("boiler", 0, 6, 0, 14, 10, 14, "body", feat=("eyes", "mouth", "bands", "veins")))
    k(P("dome", 0, 16, 0, 10, 3, 10, "lid", parent="boiler"))
    k(P("stackA", 3, 19, -3, 4, 4, 4, "metal", parent="dome")); k(P("stackB", -3, 19, -3, 3, 3, 3, "metal", parent="dome"))
    k(P("stackRim", 3, 22, -3, 6, 1, 6, "band", parent="stackA"))
    for s, n in ((-1, "L"), (1, "R")): k(P(f"gauge{n}", s * 7.5, 10, 0, 1, 5, 5, "glow", parent="boiler", feat=("core",)))
    k(P("cannon", 0, 9, 7, 4, 4, 8, "metal", parent="boiler", off=(-2, 0, 0)))
    k(P("muzzle", 0, 8, 15, 6, 6, 2, "lid", parent="cannon", off=(-3, 0, 0), feat=("bands",)))
    for i, (s, z) in enumerate(((-1, 5), (1, 5), (-1, -5), (1, -5))):
        k(P(f"wheel{i}", s * 9, 4, z, 3, 8, 8, "metal", role="legA" if i in (0, 3) else "legB", off=(-1.5, -4, -4), feat=("bands",)))
    k(P("plow", 0, 1, 9, 12, 3, 3, "metal", parent="boiler"))
    k(P("tender", 0, 6, -10, 10, 8, 6, "lid", parent="boiler", feat=("bands",)))
    k(P("lamp", 0, 14, -10, 2, 2, 2, "glow", parent="tender"))
    for i in range(4): k(P(f"coal{i}", -3 + i * 2, 14, -9, 2, 2, 2, "metal", parent="tender"))
    species("mega_kettlebum", 256, 200, dict(body="#8f5a3a", lid="#6a4028", metal="#4a4e58", band="#d9b24a", glow="#ffb347", eye="#1a1008", accent="#c9733f"), K,
            shiny_override=dict(glow="#7ff0ff", band="#c0d0ff", body="#4a6a9a"))

    # ============================================================ MEGA MURGLE : frilled basilisk
    M = []; m = M.append
    m(P("body", 0, 5, 0, 8, 7, 14, "body", feat=("belly", "spots")))
    m(P("head", 0, 6, 8, 7, 6, 8, "body", parent="body", role="head", feat=("eyes", "mouth"), off=(-3.5, 0, -1)))
    m(P("jaw", 0, 5, 10, 6, 2, 6, "belly", parent="head"))
    for i, (x, h) in enumerate(((-4, 2), (-2, 3), (0, 5), (2, 3), (4, 2))):
        m(P(f"frill{i}", x, 10, 7, 2, h, 1, "accent", parent="head", role="sway", phase=i * 0.5, feat=("veins",)))
    for s, zz, n, role in ((-1, 5, "FL", "legA"), (1, 5, "FR", "legB"), (-1, -5, "BL", "legB"), (1, -5, "BR", "legA")):
        m(L(f"leg{n}", s * 5, 5, zz, 3, 5, 3, "spike", role=role))
    for i in range(6): m(P(f"spk{i}", 0, 12, 5 - i * 2.5, 2, 3, 2, "spike", parent="body"))
    m(P("tail1", 0, 6, -7, 6, 5, 6, "body", parent="body", role="wave", off=(-3, 0, -6)))
    m(P("tail2", 0, 6, -13, 4, 4, 6, "accent", parent="tail1", role="wave", phase=0.8, off=(-2, 0, -6)))
    m(P("club", 0, 5, -19, 7, 6, 6, "spike", parent="tail2", role="wave", phase=1.6, off=(-3.5, 0, -6), feat=("veins",)))
    for i, (x, y) in enumerate(((-4, 7), (4, 7), (0, 11))): m(P(f"clubSpike{i}", x, y, -22, 2, 3, 2, "belly", parent="club"))
    species("mega_murgle", 256, 150, dict(body="#5a2d8a", belly="#e6c84a", spike="#2a1048", accent="#41ffb0", glow="#8fffd0", eye="#ffee55"), M,
            shiny_override=dict(body="#8a2d4a", accent="#ffd341", glow="#fff0a0", spike="#481020"))

    # ============================================================ MEGA CRAGNASH : walking fortress
    C = []; c = C.append
    c(P("shell", 0, 4, 0, 18, 7, 14, "shell", feat=("eyes", "spots", "veins")))
    for i, (x, z) in enumerate(((-5, -3), (5, -3), (0, 3))):
        c(P(f"tower{i}", x, 11, z, 5, 6, 5, "belly", parent="shell", feat=("bands",)))
        c(P(f"merlon{i}", x, 17, z, 7, 2, 7, "shell", parent=f"tower{i}"))
        c(P(f"flag{i}", x, 19, z, 1, 3, 1, "accent", parent=f"merlon{i}", role="sway", phase=i))
    c(P("gate", 0, 4, 7.5, 6, 4, 1, "pincer", parent="shell", feat=("bands",)))
    c(P("wallRidge", 0, 11, 0, 16, 1, 2, "belly", parent="shell"))
    for s, n in ((-1, "L"), (1, "R")):
        c(P(f"rearTurret{n}", s * 6, 11, -5, 4, 4, 4, "belly", parent="shell"))
        c(P(f"rearCap{n}", s * 6, 15, -5, 5, 1, 5, "shell", parent=f"rearTurret{n}"))
    for s, n, role in ((-1, "L", "legA"), (1, "R", "legB")):
        c(P(f"arm{n}", s * 10, 9, 6, 4, 4, 7, "pincer", role=role, off=(-2, -2, 0)))
        c(P(f"clawA{n}", s * 10, 9, 13, 3, 6, 7, "pincer", parent=f"arm{n}", off=(-4, -3, 0), feat=("veins",)))
        c(P(f"clawB{n}", s * 10, 9, 13, 3, 6, 7, "pincer", parent=f"arm{n}", off=(1, -3, 0)))
        for i, zz in enumerate((5, 0, -5)):
            c(L(f"leg{n}{i}", s * 8, 4, zz, 2, 4, 2, "belly", role="legA" if i % 2 == 0 else "legB"))
    species("mega_cragnash", 256, 120, dict(shell="#6c7480", belly="#4a5058", accent="#e0a050", pincer="#d9442f", glow="#ffcf70", eye="#ffcf70"), C,
            shiny_override=dict(pincer="#3f9fd9", glow="#aef6ff", accent="#9fe0ff", shell="#807088"))

    # ============================================================ MEGA FLICKERWICK : candelabra
    F = []; f = F.append
    f(P("base", 0, 2, 0, 12, 3, 12, "drip"))
    f(P("stem", 0, 5, 0, 6, 10, 6, "wax", feat=("eyes", "mouth")))
    for i, (dx, dz, nm) in enumerate(((5, 0, "E"), (-5, 0, "W"), (0, 5, "N"), (0, -5, "S"))):
        f(P(f"bar{nm}", dx / 2, 12, dz / 2, 5 if dx else 1, 1, 1 if dx else 5, "drip", parent="stem"))
        f(P(f"candle{nm}", dx, 13, dz, 2, 3, 2, "wax", parent="stem"))
        f(P(f"flame{nm}", dx, 16, dz, 2, 3, 2, "flame", parent=f"candle{nm}", role="sway", phase=i, feat=("glow",)))
    f(P("crownCup", 0, 15, 0, 4, 3, 4, "drip", parent="stem"))
    f(P("crownFlame", 0, 18, 0, 4, 5, 4, "flame", parent="crownCup", role="sway", feat=("glow",)))
    f(P("crownCore", 0, 19, 0, 2, 4, 2, "flamecore", parent="crownFlame", role="sway", phase=1.2))
    for i in range(3): f(P(f"drip{i}", (-1 + i) * 3.5, 3, 5.5, 2, 4 + i, 1, "drip", parent="base"))
    f(P("spark", 0, 18, 0, 1, 1, 1, "glow", role="orbit"))
    for i in range(4):
        a = math.radians(i * 90 + 45)
        f(P(f"ember{i}", 8 * math.cos(a), 17 + (i % 2) * 3, 8 * math.sin(a), 2, 3, 2, "flame", parent="spark", off=(-1, -1, -1), feat=("glow",)))
    species("mega_flickerwick", 256, 180, dict(wax="#f6f0e0", drip="#d8c9a0", flame="#ff8a1f", flamecore="#fff08a", wick="#3a2a20", glow="#fff0a0", eye="#2a1a10", accent="#e8c060"), F,
            shiny_override=dict(flame="#4fa8ff", flamecore="#d8f4ff", glow="#bfe4ff"))

    # ============================================================ MEGA HEXAPUFF : spore-queen mushroom
    X = []; x_ = X.append
    x_(P("stalk", 0, 6, 0, 8, 8, 8, "belly", feat=("eyes", "mouth")))
    x_(P("gill", 0, 12, 0, 16, 1, 16, "spore", parent="stalk"))
    x_(P("cap", 0, 13, 0, 18, 4, 18, "puff", parent="stalk", feat=("spots", "veins")))
    x_(P("cap2", 0, 17, 0, 12, 1, 12, "spore", parent="cap"))
    for i, (xx, zz) in enumerate(((-4, 3), (3, -4), (5, 5))): x_(P(f"shroom{i}", xx, 17, zz, 3, 2 + i % 2, 3, "belly", parent="cap"))
    for i, zz in enumerate((-4.5, -1.5, 1.5, 4.5)):
        x_(L(f"legL{i}", -5, 6, zz, 1, 6, 1, "leg", rot=(0, 0, 20), role="legA" if i % 2 == 0 else "legB"))
        x_(L(f"legR{i}", 5, 6, zz, 1, 6, 1, "leg", rot=(0, 0, -20), role="legB" if i % 2 == 0 else "legA"))
    x_(P("spores", 0, 14, 0, 1, 1, 1, "glow", role="orbit"))
    for i in range(6):
        a = math.radians(i * 60)
        x_(P(f"spore{i}", 11 * math.cos(a), 12 + (i % 3) * 2, 11 * math.sin(a), 2, 2, 2, "glow", parent="spores", off=(-1, -1, -1)))
    species("mega_hexapuff", 256, 90, dict(puff="#7fa83a", belly="#d8e88a", spore="#a050e0", leg="#35601f", glow="#d9a8ff", eye="#1a2208", accent="#a050e0"), X,
            shiny_override=dict(puff="#d98a3a", spore="#3a90e0", glow="#aee0ff", leg="#602f1f"))

    # ============================================================ MEGA PUDGEON : storm bird
    B = []; b = B.append
    b(P("body", 0, 6, 0, 10, 9, 10, "body", feat=("eyes", "belly")))
    b(P("beak", 0, 9, 5, 3, 2, 4, "beak", parent="body", off=(-1.5, 0, 0)))
    for i, (xx, h) in enumerate(((-2, 3), (0, 5), (2, 3))): b(P(f"crest{i}", xx, 15, 0, 2, h, 2, "wing", parent="body", role="sway", phase=i))
    for s, n, role in ((-1, "L", "wingL"), (1, "R", "wingR")):
        b(P(f"wingBase{n}", s * 5, 12, 0, 2, 2, 4, "wing", role=role, off=(-1, -2, -2)))
        for kk, ln in enumerate((14, 13, 11, 9, 6)):
            b(P(f"feather{n}{kk}", s * 5, 12, 0, ln, 2, 4, "wing" if kk % 2 == 0 else "accent", parent=f"wingBase{n}",
                off=((0 if s > 0 else -ln), -2 - 2 * kk, -2), feat=("veins",)))
    for i in range(5): b(P(f"tailf{i}", (i - 2) * 2, 7, -5, 2, 1, 7, "wing" if i % 2 == 0 else "accent", parent="body", role="tail", phase=i * 0.4, off=(-1, 0, -7)))
    for s, n, role in ((-1, "L", "legA"), (1, "R", "legB")):
        b(L(f"leg{n}", s * 2.5, 6, 0, 2, 6, 2, "leg", role=role))
        b(P(f"talon{n}", s * 2.5, 0, 1, 4, 1, 4, "leg", parent=f"leg{n}"))
    species("mega_pudgeon", 256, 160, dict(body="#7f93c0", belly="#f4f1ea", wing="#3f5aa0", beak="#f2a83b", leg="#d98c3c", glow="#bfe4ff", eye="#101830", accent="#9fc4ff"), B,
            shiny_override=dict(wing="#a03f5a", accent="#ffb0c4", glow="#ffe0e8", body="#c09f7f"))

    # ============================================================ MAX MOSSBUCKET : tree-in-a-barrel
    T = []; t = T.append
    t(P("barrel", 0, 8, 0, 18, 12, 18, "wood", feat=("eyes", "bands", "veins")))
    t(P("mat", 0, 20, 0, 20, 2, 20, "moss", parent="barrel", feat=("spots",)))
    t(P("trunk", 0, 22, 0, 6, 5, 6, "bark", parent="mat", feat=("veins",)))
    t(P("leaf0", 0, 26, 0, 14, 3, 14, "moss", parent="trunk", feat=("spots",)))
    t(P("leaf1", 0, 29, 0, 10, 2, 10, "fern", parent="leaf0"))
    for i, (xx, zz) in enumerate(((-6, -6), (6, -6), (-6, 6), (6, 6))):
        t(L(f"vine{i}", xx, 26, zz, 1, 7, 1, "fern", parent="leaf0", role="wave", phase=i * 0.9))
    for i, (xx, zz) in enumerate(((-4, 3), (4, -3), (0, 6))): t(P(f"bloom{i}", xx, 31, zz, 2, 1, 2, "flower", parent="leaf1"))
    t(P("tap", 0, 10, 9, 3, 3, 3, "band", parent="barrel", off=(-1.5, 0, 0)))
    for s, n in ((-1, "L"), (1, "R")): t(P(f"ear{n}", s * 10, 12, 0, 2, 6, 4, "band", parent="barrel"))
    for s, zz, n, role in ((-1, 6, "FL", "legA"), (1, 6, "FR", "legB"), (-1, -6, "BL", "legB"), (1, -6, "BR", "legA")):
        t(L(f"root{n}", s * 8, 8, zz, 4, 8, 4, "bark", role=role))
        t(P(f"toe{n}", s * 8, 0, zz + 1, 6, 2, 6, "wood", parent=f"root{n}"))
    species("max_mossbucket", 256, 140, dict(wood="#8f6038", band="#5a5a64", moss="#4f9e3f", fern="#2f7f2a", bark="#5a3d24", eye="#201408", accent="#5a5a64", glow="#d9ff8a", flower="#ff7fb0"), T,
            shiny_override=dict(moss="#d9a03f", fern="#a0602a", flower="#7fd9ff", glow="#fff0a0"))

    # ============================================================ MAX SNORBO : armoured sea behemoth
    S = []; s_ = S.append
    s_(P("body", 0, 6, 0, 18, 14, 26, "body", feat=("belly", "spots")))
    s_(P("head", 0, 8, 13, 14, 12, 10, "body", parent="body", off=(-7, 0, 0), feat=("eyes", "mouth")))
    for sg, n in ((-1, "L"), (1, "R")): s_(P(f"tusk{n}", sg * 5, 8, 22, 2, 2, 6, "belly", parent="head"))
    s_(P("tube", 5, 20, 6, 3, 8, 3, "snorkel", parent="body")); s_(P("periscope", 5, 26, 6, 3, 3, 6, "snorkel", parent="tube", off=(-1.5, 0, -1.5)))
    for i in range(4): s_(P(f"plate{i}", 0, 20, 8 - i * 5, 10, 3, 4, "fin", parent="body", feat=("veins",)))
    for i, (xx, zz) in enumerate(((-7, 2), (7, -3), (-6, -8), (8, 6), (0, 11))): s_(P(f"barnacle{i}", xx, 20, zz, 2, 2, 2, "belly", parent="body"))
    for sg, zz, n, role in ((-1, 8, "FL", "legA"), (1, 8, "FR", "legB"), (-1, -8, "BL", "legB"), (1, -8, "BR", "legA")):
        s_(L(f"flipper{n}", sg * 9, 8, zz, 5, 8, 6, "fin", role=role))
    s_(P("tail", 0, 10, -13, 8, 8, 6, "body", parent="body", role="wave", off=(-4, 0, -6)))
    s_(P("tailfin", 0, 11, -19, 14, 6, 2, "fin", parent="tail", role="wave", phase=1.0, off=(-7, 0, -2)))
    species("max_snorbo", 256, 100, dict(body="#3f7fb0", belly="#cfe8f2", fin="#2a5f8a", snorkel="#e0b040", eye="#10202a", accent="#6fb0d8", glow="#9ff3ff"), S,
            shiny_override=dict(body="#b04f7f", fin="#8a2a5f", snorkel="#40e0b0", glow="#ffd0f0"))

    # ============================================================ MAX DOZZLE : pillow mountain
    D = []; d = D.append
    d(P("under", 0, 2, 0, 28, 4, 28, "belly"))
    d(P("body", 0, 4, 0, 26, 14, 26, "body", feat=("sleepy", "stripes", "spots")))
    d(P("brim", 0, 18, 0, 22, 3, 22, "cap", parent="body"))
    d(P("cap1", 0, 21, -2, 14, 3, 14, "cap", parent="brim", feat=("stripes",)))
    d(L("tassel", 0, 22, -9, 2, 8, 2, "tassel", parent="cap1", role="sway"))
    d(P("pom", 0, 11, -9, 5, 5, 5, "tassel", parent="tassel", off=(-2.5, -2.5, -2.5)))
    for s, n, role in ((-1, "L", "legA"), (1, "R", "legB")):
        d(P(f"arm{n}", s * 14, 6, 2, 6, 8, 6, "accent", role=role, off=(-3, 0, -3), feat=("stripes",)))
        d(L(f"footF{n}", s * 9, 4, 9, 6, 4, 6, "accent", role=role)); d(L(f"footB{n}", s * 9, 4, -9, 6, 4, 6, "accent", role="legB" if role == "legA" else "legA"))
    for i, (xx, yy) in enumerate(((-6, 9), (6, 9), (-6, 14), (6, 14))): d(P(f"button{i}", xx, yy, 13.5, 2, 2, 1, "tassel", parent="body"))
    d(P("bumpL", -10, 18, 8, 6, 3, 6, "belly", parent="body")); d(P("bumpR", 10, 18, 8, 6, 3, 6, "belly", parent="body"))
    d(P("zs", 0, 18, 0, 1, 1, 1, "glow", role="orbit"))
    for i, (xx, yy, zz) in enumerate(((16, 19, 0), (-16, 21, 6), (0, 20, -16))):
        d(P(f"zee{i}", xx, yy, zz, 3, 3, 1, "glow", parent="zs", off=(-1.5, -1.5, -0.5), feat=("glow",)))
    species("max_dozzle", 256, 190, dict(body="#b3a5dc", belly="#e6def6", cap="#4a52b8", tassel="#f2d65a", accent="#8f80c0", glow="#fff3a0", eye="#241e3a"), D,
            shiny_override=dict(body="#dca5b3", cap="#b84a52", accent="#c08f80", glow="#d0ffd0"))

    # ============================================================ MAX FROSTNOGGIN : glacier colossus
    G = []; g = G.append
    for s, n, role in ((-1, "L", "legA"), (1, "R", "legB")):
        g(L(f"leg{n}", s * 5, 10, 0, 6, 10, 6, "deep", role=role))
    g(P("head", 0, 10, 0, 18, 16, 18, "ice", feat=("eyes", "cheeks", "spots", "veins")))
    for i, (xx, zz, h) in enumerate(((0, 0, 5), (-6, -5, 4), (6, -5, 4), (-6, 5, 4), (6, 5, 4), (0, -7, 3), (0, 7, 3))):
        g(P(f"spire{i}", xx, 26, zz, 3, h, 3, "icicle", parent="head", feat=("glow",)))
    for s, n, role in ((-1, "L", "legB"), (1, "R", "legA")):
        g(L(f"arm{n}", s * 12, 22, 0, 6, 12, 6, "deep", role=role, feat=("veins",)))
        g(P(f"fist{n}", s * 12, 4, 1, 8, 6, 8, "ice", parent=f"arm{n}", feat=("spots",)))
    for i in range(4): g(P(f"beard{i}", -4.5 + i * 3, 6, 8, 2, 4 + i % 2, 2, "icicle", parent="head"))
    species("max_frostnoggin", 256, 300, dict(ice="#a8d8ec", deep="#5aa0c8", accent="#ffffff", icicle="#e0f4ff", cheek="#f28aa0", glow="#d8fcff", eye="#10202c"), G,
            shiny_override=dict(ice="#e8c0a0", deep="#c08060", icicle="#fff0d8", glow="#fff8e0", cheek="#a0d8f2"))

    # ============================================================ MAX LUMBERSHRUG : elder treant
    E = []; e = E.append
    for s, n, role in ((-1, "L", "legA"), (1, "R", "legB")):
        e(L(f"leg{n}", s * 7, 16, 0, 9, 16, 9, "bark", role=role, feat=("veins",)))
        for i in range(3): e(P(f"rootToe{n}{i}", s * 7 + (i - 1) * 4, 0, 5, 3, 3, 4, "bark", parent=f"leg{n}"))
    e(P("torso", 0, 16, 0, 22, 18, 16, "bark", feat=("spots", "belly", "veins")))
    for i in range(2): e(P(f"shelf{i}", 12 * (1 if i else -1), 22, 2, 4, 2, 7, "fungus", parent="torso"))
    e(P("shawl", 0, 34, 0, 26, 3, 18, "moss", parent="torso", feat=("spots",)))
    e(P("head", 0, 35, 4, 10, 9, 10, "bark", role="head", feat=("eyes", "mouth", "veins")))
    for s, n in ((-1, "L"), (1, "R")):
        for kk in range(3): e(P(f"branch{n}{kk}", s * (6 + kk * 3), 42 + kk * 2, 4, 3, 3, 3, "bark", parent="head"))
    e(P("leaf0", 0, 48, 2, 12, 4, 12, "leaf", parent="head", feat=("spots",)))
    e(P("leaf1", -7, 46, 0, 8, 4, 8, "leaf", parent="head")); e(P("leaf2", 7, 46, 0, 8, 4, 8, "leaf", parent="head"))
    e(P("leaf3", 0, 52, 2, 8, 2, 8, "moss", parent="head"))
    for s, n, role in ((-1, "L", "legB"), (1, "R", "legA")):
        e(L(f"arm{n}", s * 14, 34, 0, 6, 22, 6, "bark", role=role, feat=("veins",)))
        e(P(f"hand{n}", s * 14, 6, 0, 8, 6, 8, "belly", parent=f"arm{n}"))
    for i in range(3): e(L(f"beard{i}", -3 + i * 3, 35, 9, 2, 5 + (i % 2) * 2, 2, "moss", parent="head", role="sway", phase=i))
    species("max_lumbershrug", 256, 300, dict(bark="#6a4a2c", moss="#4f9e3f", belly="#8a6a42", leaf="#2f8f3a", fungus="#d9a05a", glow="#b8ff7a", eye="#e8d04a", accent="#4f7a2f"), E,
            shiny_override=dict(glow="#ff9fd0", leaf="#d96f8f", moss="#d9a03f", eye="#ff7f7f"))
