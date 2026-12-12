#!/usr/bin/env python3
"""High-resolution (64x64) item icons for every Mythlings item, drawn procedurally at 4x and downsampled (smooth shading, gloss, glow, dark outline).
Animated items keep their .mcmeta and become 64x(64*8) strips. Run from the repo root AFTER gen_assets / materials / summoning (it overwrites their 16px icons):
    python3 tools/items_hd.py"""
import math, os, sys, json
import numpy as np
from PIL import Image, ImageDraw, ImageFilter, ImageChops

ROOT = os.path.abspath(os.path.join(os.path.dirname(__file__), ".."))
OUT = os.path.join(ROOT, "src/main/resources/assets/mythlings/textures/item")
N, SS, FR = 64, 4, 8
W = N * SS

def hx(h): h = h.lstrip("#"); return tuple(int(h[i:i + 2], 16) for i in (0, 2, 4))
def mix(a, b, t): t = max(0.0, min(1.0, t)); return tuple(int(a[i] + (b[i] - a[i]) * t) for i in range(3))
def sh(c, k): return tuple(max(0, min(255, int(v * k))) for v in c)
def lit(c, k): return mix(c, (255, 255, 255), k)
def dark(c, k): return mix(c, (8, 6, 20), k)

class Layer:
    def __init__(self): self.im = Image.new("RGBA", (W, W), (0, 0, 0, 0))
    def over(self, other): self.im.alpha_composite(other.im if isinstance(other, Layer) else other)

def mask_poly(pts):
    m = Image.new("L", (W, W), 0); ImageDraw.Draw(m).polygon([(x * SS, y * SS) for x, y in pts], fill=255); return m
def mask_ellipse(cx, cy, rx, ry):
    m = Image.new("L", (W, W), 0); ImageDraw.Draw(m).ellipse([(cx - rx) * SS, (cy - ry) * SS, (cx + rx) * SS, (cy + ry) * SS], fill=255); return m
def mask_round(x0, y0, x1, y1, r):
    m = Image.new("L", (W, W), 0); ImageDraw.Draw(m).rounded_rectangle([x0 * SS, y0 * SS, x1 * SS, y1 * SS], r * SS, fill=255); return m

def fill_grad(layer, mask, c0, c1, y0=0, y1=N, x_tilt=0.0):
    """Vertical (optionally tilted) gradient c0 -> c1 through mask."""
    yy, xx = np.mgrid[0:W, 0:W].astype(np.float32)
    t = np.clip(((yy / SS - y0) + x_tilt * (xx / SS - N / 2)) / max(1e-6, (y1 - y0)), 0, 1)[..., None]
    arr = (np.array(c0, np.float32) * (1 - t) + np.array(c1, np.float32) * t)
    rgba = np.dstack([arr, np.full((W, W, 1), 255, np.float32)]).astype(np.uint8)
    img = Image.fromarray(rgba, "RGBA"); img.putalpha(ImageChops.multiply(img.getchannel("A"), mask)); layer.over(img)

def fill_flat(layer, mask, c, a=255):
    img = Image.new("RGBA", (W, W), tuple(c) + (255,)); img.putalpha(mask.point(lambda v: v * a // 255)); layer.over(img)

def sphere(layer, cx, cy, r, col, rim=None, light=(-0.45, -0.55), ambient=0.38, gloss=0.9):
    yy, xx = np.mgrid[0:W, 0:W].astype(np.float32)
    dx, dy = (xx / SS - cx) / r, (yy / SS - cy) / r; d2 = dx * dx + dy * dy
    inside = d2 <= 1.0
    z = np.sqrt(np.clip(1 - d2, 0, 1))
    l = np.array([light[0], light[1], 0.7], np.float32); l /= np.linalg.norm(l)
    diff = np.clip(dx * l[0] + dy * l[1] + z * l[2], 0, 1)
    spec = np.clip(diff, 0, 1) ** 28 * gloss
    k = ambient + (1 - ambient) * diff
    base = np.array(col, np.float32)
    rimc = np.array(rim if rim else lit(col, 0.5), np.float32)
    fres = np.clip(1 - z, 0, 1) ** 3 * 0.55
    arr = base[None, None, :] * k[..., None] + rimc[None, None, :] * fres[..., None] * 0.6 + spec[..., None] * 255
    arr = np.clip(arr, 0, 255)
    rgba = np.dstack([arr, inside.astype(np.float32) * 255]).astype(np.uint8)
    layer.over(Image.fromarray(rgba, "RGBA"))

def star(layer, x, y, r, col=(255, 255, 255), a=255):
    d = ImageDraw.Draw(layer.im)
    pts = []
    for i in range(8):
        ang = i * math.pi / 4; rr = r if i % 2 == 0 else r * 0.22
        pts.append(((x + math.cos(ang) * rr) * SS, (y + math.sin(ang) * rr) * SS))
    d.polygon(pts, fill=tuple(col) + (a,))

def glow(layer, col, radius=5, strength=0.9, tint=None):
    a = layer.im.getchannel("A").filter(ImageFilter.GaussianBlur(radius * SS))
    g = Image.new("RGBA", (W, W), tuple(tint or col) + (255,)); g.putalpha(a.point(lambda v: int(min(255, v * strength))))
    out = Image.new("RGBA", (W, W), (0, 0, 0, 0)); out.alpha_composite(g); out.alpha_composite(layer.im); layer.im = out

def outline(layer, col=(14, 10, 28), px=1.3):
    a = layer.im.getchannel("A").point(lambda v: 255 if v > 40 else 0)
    k = int(px * SS) * 2 + 1
    big = a.filter(ImageFilter.MaxFilter(k if k % 2 else k + 1))
    o = Image.new("RGBA", (W, W), tuple(col) + (255,)); o.putalpha(big)
    o.alpha_composite(layer.im); layer.im = o

def finish(layer, outline_col=(14, 10, 28)):
    outline(layer, outline_col)
    return layer.im.resize((N, N), Image.LANCZOS)

# ------------------------------------------------------------------------------------------------------------------ glyphs
def glyph(layer, kind, cx, cy, r, col, w=2.0, t=0.0):
    d = ImageDraw.Draw(layer.im); c = tuple(col) + (255,); S = SS
    P = lambda x, y: ((cx + x * r) * S, (cy + y * r) * S); lw = int(w * S)
    if kind == "flame":
        d.polygon([P(0, -1), P(.6, -.2), P(.5, .6), P(0, 1), P(-.5, .6), P(-.6, -.1), P(-.2, -.35)], fill=c)
        d.polygon([P(0, .1), P(.25, .5), P(0, .85), P(-.25, .5)], fill=tuple(lit(col, .6)) + (255,))
    elif kind == "drop":
        d.polygon([P(0, -1), P(.55, .15), P(.55, .45), P(0, 1), P(-.55, .45), P(-.55, .15)], fill=c)
        d.ellipse([P(-.55, .1)[0], P(-.55, .1)[1], P(.55, .9)[0], P(.55, .9)[1]], fill=c)
    elif kind == "leaf":
        d.polygon([P(-.8, .8), P(-.7, -.2), P(0, -.9), P(.8, -.8), P(.6, .0), P(0, .7)], fill=c)
        d.line([P(-.7, .8), P(.5, -.6)], fill=tuple(dark(col, .5)) + (255,), width=lw)
    elif kind == "bolt":
        d.polygon([P(.2, -1), P(-.6, .15), P(-.05, .15), P(-.25, 1), P(.6, -.2), P(.05, -.2)], fill=c)
    elif kind == "snow":
        for i in range(3):
            a = i * math.pi / 3 + t; d.line([P(math.cos(a), math.sin(a)), P(-math.cos(a), -math.sin(a))], fill=c, width=lw)
        for i in range(6):
            a = i * math.pi / 3 + t; d.line([P(.7 * math.cos(a), .7 * math.sin(a)), P(.7 * math.cos(a) + .25 * math.cos(a + 2.2), .7 * math.sin(a) + .25 * math.sin(a + 2.2))], fill=c, width=lw)
    elif kind == "swirl":
        pts = []
        for i in range(40):
            a = i * 0.32 + t; rr = .1 + i * .022; pts.append(P(rr * math.cos(a), rr * math.sin(a)))
        d.line(pts, fill=c, width=lw + 1)
    elif kind == "mountain":
        d.polygon([P(-1, .8), P(-.3, -.5), P(0, -.1), P(.35, -.8), P(1, .8)], fill=c)
        d.polygon([P(.35, -.8), P(.15, -.35), P(.35, -.2), P(.55, -.4)], fill=(255, 255, 255, 255))
    elif kind == "fang":
        d.polygon([P(-.7, -.8), P(.7, -.8), P(.45, .1), P(0, 1), P(-.45, .1)], fill=c)
        d.polygon([P(-.25, -.5), P(.25, -.5), P(0, .35)], fill=tuple(dark(col, .6)) + (255,))
    elif kind == "moon":
        d.ellipse([P(-.9, -.9)[0], P(-.9, -.9)[1], P(.9, .9)[0], P(.9, .9)[1]], fill=c)
        m = Image.new("L", (W, W), 0); ImageDraw.Draw(m).ellipse([P(-.35, -1)[0], P(-.35, -1)[1], P(1.25, .8)[0], P(1.25, .8)[1]], fill=255)
        layer.im.paste(Image.new("RGBA", (W, W), (0, 0, 0, 0)), (0, 0), m)
    elif kind == "sun":
        d.ellipse([P(-.5, -.5)[0], P(-.5, -.5)[1], P(.5, .5)[0], P(.5, .5)[1]], fill=c)
        for i in range(8):
            a = i * math.pi / 4 + t; d.line([P(.7 * math.cos(a), .7 * math.sin(a)), P(1.05 * math.cos(a), 1.05 * math.sin(a))], fill=c, width=lw)
    elif kind == "cog":
        for i in range(8):
            a = i * math.pi / 4 + t; d.polygon([P(math.cos(a - .22) * 1.05, math.sin(a - .22) * 1.05), P(math.cos(a + .22) * 1.05, math.sin(a + .22) * 1.05), P(math.cos(a + .22) * .6, math.sin(a + .22) * .6), P(math.cos(a - .22) * .6, math.sin(a - .22) * .6)], fill=c)
        d.ellipse([P(-.7, -.7)[0], P(-.7, -.7)[1], P(.7, .7)[0], P(.7, .7)[1]], fill=c)
        d.ellipse([P(-.28, -.28)[0], P(-.28, -.28)[1], P(.28, .28)[0], P(.28, .28)[1]], fill=(0, 0, 0, 0))
    elif kind == "ring":
        d.ellipse([P(-.9, -.9)[0], P(-.9, -.9)[1], P(.9, .9)[0], P(.9, .9)[1]], outline=c, width=lw)
        d.ellipse([P(-.2, -.2)[0], P(-.2, -.2)[1], P(.2, .2)[0], P(.2, .2)[1]], fill=c)
    elif kind == "clock":
        d.ellipse([P(-.95, -.95)[0], P(-.95, -.95)[1], P(.95, .95)[0], P(.95, .95)[1]], outline=c, width=lw)
        a = t; d.line([P(0, 0), P(0, -.7)], fill=c, width=lw); d.line([P(0, 0), P(.5 * math.cos(a), .5 * math.sin(a))], fill=c, width=lw)
    elif kind == "note":
        d.ellipse([P(-.7, .3)[0], P(-.7, .3)[1], P(0, 1)[0], P(0, 1)[1]], fill=c); d.line([P(-.05, .65), P(-.05, -.9)], fill=c, width=lw); d.polygon([P(-.05, -.9), P(.7, -.5), P(.7, -.1), P(-.05, -.5)], fill=c)
    elif kind == "heart":
        d.ellipse([P(-.95, -.8)[0], P(-.95, -.8)[1], P(.05, .2)[0], P(.05, .2)[1]], fill=c); d.ellipse([P(-.05, -.8)[0], P(-.05, -.8)[1], P(.95, .2)[0], P(.95, .2)[1]], fill=c)
        d.polygon([P(-.92, -.2), P(.92, -.2), P(0, 1)], fill=c)
    elif kind == "cross":
        d.rectangle([P(-.3, -.95)[0], P(-.3, -.95)[1], P(.3, .95)[0], P(.3, .95)[1]], fill=c); d.rectangle([P(-.95, -.3)[0], P(-.95, -.3)[1], P(.95, .3)[0], P(.95, .3)[1]], fill=c)
    elif kind == "sword":
        d.polygon([P(0, -1), P(.18, .35), P(-.18, .35)], fill=c); d.rectangle([P(-.55, .35)[0], P(-.55, .35)[1], P(.55, .5)[0], P(.55, .5)[1]], fill=c); d.rectangle([P(-.1, .5)[0], P(-.1, .5)[1], P(.1, 1)[0], P(.1, 1)[1]], fill=c)
    elif kind == "shield":
        d.polygon([P(-.8, -.8), P(.8, -.8), P(.8, .1), P(0, 1), P(-.8, .1)], fill=c)
    elif kind == "chevrons":
        for k in (-.5, .15): d.line([P(-.8, k + .5), P(0, k - .2), P(.8, k + .5)], fill=c, width=lw + 1)
    elif kind == "target":
        d.ellipse([P(-.9, -.9)[0], P(-.9, -.9)[1], P(.9, .9)[0], P(.9, .9)[1]], outline=c, width=lw); d.line([P(-1, 0), P(1, 0)], fill=c, width=lw); d.line([P(0, -1), P(0, 1)], fill=c, width=lw)
    elif kind == "sting":
        d.polygon([P(-.5, -.9), P(.5, -.9), P(.15, .3), P(0, 1), P(-.15, .3)], fill=c)
    elif kind == "hourglass":
        d.polygon([P(-.7, -.9), P(.7, -.9), P(.1, 0), P(.7, .9), P(-.7, .9), P(-.1, 0)], fill=c)
    elif kind == "dots":
        for i in range(3):
            a = i * 2.094 + t; d.ellipse([P(.6 * math.cos(a) - .25, .6 * math.sin(a) - .25)[0], P(.6 * math.cos(a) - .25, .6 * math.sin(a) - .25)[1], P(.6 * math.cos(a) + .25, .6 * math.sin(a) + .25)[0], P(.6 * math.cos(a) + .25, .6 * math.sin(a) + .25)[1]], fill=c)

TYPE_COL = {"flame": "#ff7a2a", "tide": "#3d9fe0", "grove": "#58c24a", "spark": "#ffd93a", "frost": "#a8e8ff", "gale": "#9fe6d6", "stone": "#a39a86", "venom": "#b04fd8",
            "shade": "#7a55c8", "radiant": "#ffd870", "gear": "#b4b8c8", "normal": "#d8c4a0"}
TYPE_GLYPH = {"flame": "flame", "tide": "drop", "grove": "leaf", "spark": "bolt", "frost": "snow", "gale": "swirl", "stone": "mountain", "venom": "fang", "shade": "moon", "radiant": "sun", "gear": "cog", "normal": "ring"}
LEG_GLYPH = {"auralith": "sun", "hush": "moon", "tumbledown": "mountain", "ostinato": "bolt", "oomphalo": "swirl", "nivalune": "snow", "kilnagog": "flame", "eldervine": "leaf", "horologon": "clock", "scorvane": "sting", "drakon": "flame", "nerox": "swirl", "vorthrax": "bolt", "amaterasu": "sun", "cheroxa": "sting", "eclydrax": "moon"}
sys.path.insert(0, os.path.dirname(__file__))
PAL = {"auralith": ("#ffd24a", "#a855f7", "#fff6c2"), "hush": ("#6d4fb3", "#ff5fa8", "#e0d4ff"), "tumbledown": ("#8a8478", "#6fae4a", "#ffe9a0"), "ostinato": ("#d9b24a", "#7fd8ff", "#e6fbff"),
       "oomphalo": ("#3d8fc6", "#e8c9a0", "#9ff3ff"), "nivalune": ("#9fe3ff", "#d28bff", "#6fffd0"), "kilnagog": ("#ff6a1f", "#8a4a3a", "#ffe08a"), "eldervine": ("#4faa3f", "#ff7fb0", "#c8ff9a"),
       "horologon": ("#d9a441", "#4a6a9f", "#7fe8ff"), "scorvane": ("#7dff5a", "#b34cff", "#eaffc2"),
       "drakon": ("#c4162c", "#ff9a1a", "#ffd0a0"), "nerox": ("#1d3a52", "#4ff0ff", "#d8ffff"), "vorthrax": ("#3a2a52", "#c070ff", "#f0d8ff"), "amaterasu": ("#f2b94a", "#8f4bff", "#fff6d8"), "cheroxa": ("#4a5a2a", "#7dff2a", "#eaffc2"), "eclydrax": ("#161a33", "#19e6ff", "#c8a0ff")}
LEG_TYPE = {"auralith": "radiant", "hush": "shade", "tumbledown": "stone", "ostinato": "spark", "oomphalo": "tide", "nivalune": "frost", "kilnagog": "flame", "eldervine": "grove", "horologon": "gear", "scorvane": "venom"}

def sparkle(layer, t, cols, pts):
    for i, (x, y) in enumerate(pts):
        ph = (t / FR + i * 0.37) % 1.0; k = abs(math.sin(ph * math.pi))
        if k > 0.35: star(layer, x, y, 2.2 + 3.0 * k, cols, int(255 * k))

# ------------------------------------------------------------------------------------------------------------------ item painters
# Each takes t in [0, FR) (0 for static items) and returns a finished 64x64 RGBA frame.
def orb(body, band, glow_c, ring=None, halo=False, sealed=False, eventful=False):
    def f(t):
        L = Layer(); tt = t / FR * 2 * math.pi
        if halo or eventful:
            g = Layer(); sphere(g, 32, 32, 22, glow_c); glow(g, glow_c, 7, 0.5 + 0.3 * math.sin(tt)); L.over(g)
        sphere(L, 32, 32, 22, body, rim=glow_c)
        if sealed:                                              # translucent crystal with a small creature-light inside
            c2 = Layer(); sphere(c2, 32, 33, 12 + 1.5 * math.sin(tt), lit(glow_c, .25), rim=(255, 255, 255)); glow(c2, glow_c, 5, .9); L.over(c2)
        else:
            m = mask_ellipse(32, 32, 22, 22); bandm = Image.new("L", (W, W), 0); ImageDraw.Draw(bandm).rectangle([0, 28 * SS, W, 36 * SS], fill=255)
            fill_grad(L, ImageChops.multiply(m, bandm), lit(band, .1), sh(band, .55), 28, 36)
            sphere(L, 32, 32, 6.5, lit(band, .15), rim=(255, 255, 255)); sphere(L, 32, 32, 3.2, glow_c if eventful else (255, 255, 255), rim=(255, 255, 255))
        # specular
        sp = Layer(); d = ImageDraw.Draw(sp.im); d.ellipse([20 * SS, 14 * SS, 30 * SS, 20 * SS], fill=(255, 255, 255, 200)); sp.im = sp.im.filter(ImageFilter.GaussianBlur(SS)); L.over(sp)
        if ring: 
            d2 = ImageDraw.Draw(L.im); a0 = tt
            for i in range(6):
                a = a0 + i * math.pi / 3; x, y = 32 + 26 * math.cos(a), 32 + 8 * math.sin(a)
                if math.sin(a) > -0.2: star(L, x, y, 2.6, ring)
        sparkle(L, t, (255, 255, 255), [(10, 12), (54, 18), (14, 52), (52, 50)] if (halo or eventful or sealed) else [])
        return finish(L, dark(body, .8))
    return f

def summoning_orb(sp):
    c1, c2, cg = (hx(x) for x in PAL[sp])
    def f(t):
        L = Layer(); tt = t / FR * 2 * math.pi
        g = Layer(); sphere(g, 32, 32, 22, c1); glow(g, c2, 7, .55 + .25 * math.sin(tt)); L.over(g)
        sphere(L, 32, 32, 22, c1, rim=c2)
        ov = Layer(); yy, xx = np.mgrid[0:W, 0:W].astype(np.float32)
        ang = np.arctan2(yy / SS - 32, xx / SS - 32) + tt; dist = np.hypot(yy / SS - 32, xx / SS - 32)
        sw = (0.5 + 0.5 * np.sin(ang * 2 + dist * 0.35))[..., None] * (np.clip(dist / 22, 0, 1) ** 1.6)[..., None]
        arr = np.array(c2, np.float32)[None, None, :] * np.ones((W, W, 1), np.float32)
        rgba = np.dstack([arr, (sw[..., 0] * 140 * (dist <= 22 * 1)).astype(np.float32)]).astype(np.uint8); ov.im = Image.fromarray(rgba, "RGBA"); L.over(ov)
        gx, gy = 32 + 3 * math.sin(tt), 32 + 3 * math.cos(tt)
        gl = Layer(); glyph(gl, LEG_GLYPH[sp], gx, gy, 10, lit(cg, .35), w=2.2, t=tt); glow(gl, cg, 3, .8); L.over(gl)
        sp2 = Layer(); ImageDraw.Draw(sp2.im).ellipse([18 * SS, 13 * SS, 29 * SS, 20 * SS], fill=(255, 255, 255, 190)); sp2.im = sp2.im.filter(ImageFilter.GaussianBlur(SS)); L.over(sp2)
        sparkle(L, t, cg, [(9, 14), (55, 16), (12, 52), (53, 50)])
        return finish(L, dark(c1, .8))
    return f

def sigil(sp):
    c1, c2, cg = (hx(x) for x in PAL[sp])
    def f(t):
        L = Layer(); tt = t / FR * 2 * math.pi
        sphere(L, 32, 32, 24, (46, 42, 58), rim=c1, light=(-.3, -.4), ambient=.55, gloss=.35)
        d = ImageDraw.Draw(L.im)
        d.ellipse([10 * SS, 10 * SS, 54 * SS, 54 * SS], outline=tuple(c1) + (255,), width=int(2.2 * SS))
        d.ellipse([14 * SS, 14 * SS, 50 * SS, 50 * SS], outline=tuple(sh(c1, .55)) + (255,), width=int(1.2 * SS))
        for i in range(12):                                   # runes ticks
            a = i * math.pi / 6 + tt * 0.25; x0, y0 = 32 + 20.5 * math.cos(a), 32 + 20.5 * math.sin(a); x1, y1 = 32 + 23 * math.cos(a), 32 + 23 * math.sin(a)
            d.line([(x0 * SS, y0 * SS), (x1 * SS, y1 * SS)], fill=tuple(c2) + (255,), width=int(1.6 * SS))
        gl = Layer(); glyph(gl, LEG_GLYPH[sp], 32, 32, 12, lit(cg, .2), w=2.4, t=tt * .5); glow(gl, cg, 4, .5 + .4 * (0.5 + .5 * math.sin(tt))); L.over(gl)
        return finish(L, (10, 8, 20))
    return f

def vial(liquid, glass=(190, 225, 240), level=.7, cork=(150, 105, 60), shape="round", symbol=None, sym_col=(255, 255, 255), fancy=False, bubbles=True, glow_c=None):
    def f(t):
        L = Layer(); tt = t / FR
        if glow_c: g = Layer(); fill_flat(g, mask_ellipse(32, 38, 17, 17), glow_c); glow(g, glow_c, 6, .7); L.over(g)
        if shape == "round": body = mask_ellipse(32, 40, 17, 17); neck = mask_round(25, 12, 39, 28, 2); top = 14
        elif shape == "tall": body = mask_round(21, 24, 43, 58, 8); neck = mask_round(26, 10, 38, 28, 2); top = 12
        else: body = mask_round(17, 26, 47, 58, 6); neck = mask_round(24, 12, 40, 30, 2); top = 14
        shell = ImageChops.lighter(body, neck)
        fill_grad(L, shell, glass, sh(glass, .72), 10, 58)
        # liquid
        y_top = 58 - (58 - 24) * level if shape != "round" else 57 - 34 * level
        liq = Image.new("L", (W, W), 0); ImageDraw.Draw(liq).rectangle([0, int(y_top * SS), W, W], fill=255); liqm = ImageChops.multiply(liq, shell)
        if shape == "round": liqm = ImageChops.multiply(liqm, ImageChops.lighter(body, neck))
        fill_grad(L, liqm, lit(liquid, .22), dark(liquid, .35), y_top, 58)
        wob = math.sin(tt * 2 * math.pi) * 0.6
        surf = Image.new("L", (W, W), 0); ImageDraw.Draw(surf).ellipse([ (26 + wob) * SS, (y_top - 1.4) * SS, (38 + wob) * SS, (y_top + 1.4) * SS], fill=255); fill_flat(L, ImageChops.multiply(surf, shell), lit(liquid, .55))
        if bubbles:
            for i in range(3):
                ph = (tt + i / 3) % 1.0; bx = 28 + i * 4 + 1.5 * math.sin(ph * 6.28); by = 54 - ph * (54 - y_top - 2)
                if by > y_top + 1: ImageDraw.Draw(L.im).ellipse([(bx - 1.3) * SS, (by - 1.3) * SS, (bx + 1.3) * SS, (by + 1.3) * SS], fill=(255, 255, 255, 170))
        # glass highlights + rim
        hl = Layer(); d = ImageDraw.Draw(hl.im); d.rounded_rectangle([23 * SS, 32 * SS, 26 * SS, 52 * SS], 2 * SS, fill=(255, 255, 255, 150)); d.rounded_rectangle([27 * SS, 13 * SS, 29 * SS, 26 * SS], SS, fill=(255, 255, 255, 120)); L.over(hl)
        # cork + lip
        c = Layer(); fill_grad(c, mask_round(24, top - 5, 40, top + 1, 2), lit(cork, .15), sh(cork, .65), top - 5, top + 1); L.over(c)
        lip = Layer(); fill_grad(lip, mask_round(23, top, 41, top + 3, 1), (230, 240, 250), (150, 170, 190), top, top + 3); L.over(lip)
        if fancy:
            ImageDraw.Draw(L.im).rounded_rectangle([25 * SS, 20 * SS, 39 * SS, 24 * SS], SS, fill=(255, 215, 90, 255))
        if symbol:
            gl = Layer(); glyph(gl, symbol, 32, 43 if shape == "round" else 43, 7.5, sym_col, w=1.8, t=tt * 6.28 * .25); L.over(gl)
        if fancy: sparkle(L, t, (255, 255, 255), [(12, 14), (52, 20), (50, 52)])
        return finish(L, dark(liquid, .75))
    return f

def gem(col, facets=6, glyph_kind=None, tall=False, swirl=False, glow_c=None, shine=True):
    def f(t):
        L = Layer(); tt = t / FR * 2 * math.pi
        cx, cy = 32, 32
        if tall: pts = [(32, 4), (46, 20), (42, 54), (32, 60), (22, 54), (18, 20)]
        else: pts = [(32, 6), (52, 18), (52, 44), (32, 58), (12, 44), (12, 18)]
        if glow_c: g = Layer(); fill_flat(g, mask_poly(pts), glow_c); glow(g, glow_c, 7, .75); L.over(g)
        # facets as triangles from the centre
        for i in range(len(pts)):
            a, b = pts[i], pts[(i + 1) % len(pts)]
            ang = math.atan2((a[1] + b[1]) / 2 - cy, (a[0] + b[0]) / 2 - cx)
            k = 0.55 + 0.7 * (0.5 + 0.5 * math.cos(ang + 2.4))
            m = mask_poly([a, b, (cx, cy)]); fill_grad(L, m, sh(lit(col, .15), k), sh(col, k * .75), 4, 60)
        top = mask_poly([pts[0], pts[1], (cx, cy), pts[5]]) if not tall else mask_poly([pts[0], pts[1], (cx, cy), pts[5]])
        fill_flat(L, top, (255, 255, 255), 45)
        if swirl:
            sw = Layer(); glyph(sw, "swirl", cx, cy + 1, 13, lit(col, .6), w=1.7, t=tt); L.over(sw)
        if glyph_kind:
            gl = Layer(); glyph(gl, glyph_kind, cx, cy + 1, 10.5, (255, 255, 255), w=2, t=tt * .4); glow(gl, lit(col, .4), 3, .8); L.over(gl)
        if shine: sparkle(L, t, (255, 255, 255), [(18, 16), (47, 40)])
        return finish(L, dark(col, .85))
    return f

def crystal_cluster(col, hot):
    def f(t):
        L = Layer(); tt = t / FR * 2 * math.pi
        g = Layer(); fill_flat(g, mask_poly([(32, 4), (44, 30), (40, 58), (24, 58), (20, 30)]), hot); glow(g, hot, 8, .8 + .15 * math.sin(tt)); L.over(g)
        for pts, k in (([(14, 58), (10, 34), (18, 24), (26, 40), (24, 58)], .75), ([(40, 58), (38, 36), (48, 22), (56, 36), (52, 58)], .8), ([(22, 58), (20, 26), (32, 4), (44, 26), (42, 58)], 1.0)):
            m = mask_poly(pts); fill_grad(L, m, sh(lit(col, .35), k), sh(col, k * .6), 4, 58)
            mid = mask_poly([pts[2], pts[3], pts[4]]) if False else None
            xs = [p[0] for p in pts]; cxm = sum(xs) / len(xs)
            shade_m = mask_poly([(cxm, pts[2][1]), pts[3], pts[4], pts[4]]); fill_flat(L, ImageChops.multiply(shade_m, m), (0, 0, 0), 55)
        sparkle(L, t, (255, 245, 200), [(30, 14), (46, 30), (18, 40)])
        return finish(L, dark(col, .8))
    return f

def ingot(base, sparkle_c):
    def f(t):
        L = Layer()
        top = [(14, 22), (46, 22), (54, 30), (22, 30)]; front = [(22, 30), (54, 30), (54, 42), (22, 42)]; left = [(14, 22), (22, 30), (22, 42), (14, 34)]
        fill_grad(L, mask_poly(left), sh(base, .7), sh(base, .45), 22, 42); fill_grad(L, mask_poly(front), lit(base, .05), sh(base, .6), 30, 42); fill_grad(L, mask_poly(top), lit(base, .55), lit(base, .2), 22, 30)
        ImageDraw.Draw(L.im).polygon([(24 * SS, 32 * SS), (34 * SS, 32 * SS), (30 * SS, 36 * SS), (24 * SS, 36 * SS)], fill=(255, 255, 255, 110))
        sparkle(L, t, sparkle_c, [(48, 20), (20, 40)]); return finish(L, dark(base, .85))
    return f

def chunk(base, vein):
    def f(t):
        L = Layer()
        pts = [(10, 44), (14, 26), (26, 14), (42, 12), (54, 26), (52, 46), (38, 54), (20, 54)]
        fill_grad(L, mask_poly(pts), (120, 118, 126), (52, 50, 62), 12, 54)
        for tri, k in (([(26, 14), (42, 12), (38, 30)], .9), ([(14, 26), (26, 14), (24, 34)], .75)):
            fill_flat(L, mask_poly(tri), (255, 255, 255), 40)
        d = ImageDraw.Draw(L.im)
        for (x0, y0, x1, y1) in ((22, 44, 30, 28), (34, 48, 44, 30), (28, 20, 36, 34)):
            d.line([(x0 * SS, y0 * SS), (x1 * SS, y1 * SS)], fill=tuple(base) + (255,), width=3 * SS)
        gl = Layer(); gl.im = L.im.copy(); L.over(Image.new("RGBA", (W, W), (0, 0, 0, 0)))
        v = Layer(); dd = ImageDraw.Draw(v.im)
        for (x0, y0, x1, y1) in ((22, 44, 30, 28), (34, 48, 44, 30), (28, 20, 36, 34)): dd.line([(x0 * SS, y0 * SS), (x1 * SS, y1 * SS)], fill=tuple(vein) + (255,), width=2 * SS)
        glow(v, vein, 2, .8); L.over(v); sparkle(L, t, vein, [(46, 16), (16, 46)]); return finish(L, (14, 10, 20))
    return f

def scale_item(core, edge):
    def f(t):
        L = Layer(); tt = t / FR * 2 * math.pi
        pts = [(32, 4), (54, 22), (48, 50), (32, 60), (16, 50), (10, 22)]
        fill_grad(L, mask_poly(pts), (70, 66, 80), (24, 22, 34), 4, 60)
        for i, (p, q) in enumerate(((pts[0], pts[1]), (pts[1], pts[2]), (pts[5], pts[0]))): fill_flat(L, mask_poly([p, q, (32, 34)]), (255, 255, 255), 25 + i * 6)
        v = Layer(); d = ImageDraw.Draw(v.im); w = int(2 * SS)
        for seg in (((32, 20), (28, 34), (34, 46)), ((28, 34), (18, 36)), ((34, 46), (42, 52)), ((32, 20), (40, 14))): d.line([(x * SS, y * SS) for x, y in seg], fill=tuple(core) + (255,), width=w)
        glow(v, core, 3, .6 + .3 * math.sin(tt)); L.over(v); return finish(L, (10, 8, 14))
    return f

def heart_item(col, vein):
    def f(t):
        L = Layer(); tt = t / FR * 2 * math.pi; k = 1 + .05 * math.sin(tt * 2)
        g = Layer(); glyph(g, "heart", 32, 33, 22 * k, col); glow(g, vein, 6, .6); L.over(g)
        sh2 = Layer(); glyph(sh2, "heart", 32, 33, 22 * k, col)
        a = Image.new("L", (W, W), 0); ImageDraw.Draw(a).ellipse([8 * SS, 28 * SS, 56 * SS, 60 * SS], fill=70); L.over(Image.composite(Image.new("RGBA", (W, W), (0, 0, 0, 255)), Image.new("RGBA", (W, W), (0, 0, 0, 0)), ImageChops.multiply(a, L.im.getchannel("A"))))
        d = ImageDraw.Draw(L.im)
        for seg in (((22, 24), (28, 32), (26, 42)), ((40, 22), (36, 32), (40, 42))): d.line([(x * SS, y * SS) for x, y in seg], fill=tuple(vein) + (255,), width=2 * SS)
        ImageDraw.Draw(L.im).ellipse([16 * SS, 16 * SS, 26 * SS, 22 * SS], fill=(255, 255, 255, 160)); return finish(L, dark(col, .8))
    return f

def cosmic(t_unused=None):
    def f(t):
        L = Layer(); tt = t / FR * 2 * math.pi
        g = Layer(); sphere(g, 32, 32, 20, (60, 30, 110)); glow(g, (120, 80, 255), 7, .6); L.over(g)
        sphere(L, 32, 32, 20, (30, 18, 62), rim=(140, 100, 255), ambient=.5)
        rng = np.random.default_rng(3)
        for i in range(14):
            x, y = 32 + rng.uniform(-17, 17), 32 + rng.uniform(-17, 17)
            if math.hypot(x - 32, y - 32) < 18: ImageDraw.Draw(L.im).ellipse([(x - .9) * SS, (y - .9) * SS, (x + .9) * SS, (y + .9) * SS], fill=(255, 255, 255, 220))
        ring = Layer(); d = ImageDraw.Draw(ring.im); tilt = .32
        pts = [(32 + 28 * math.cos(a), 32 + 28 * tilt * math.sin(a) + 5 * math.sin(a)) for a in np.linspace(0, 2 * math.pi, 80)]
        d.line([(x * SS, y * SS) for x, y in pts], fill=(200, 160, 255, 255), width=int(2.4 * SS)); glow(ring, (170, 120, 255), 2, .8); L.over(ring)
        ox, oy = 32 + 28 * math.cos(tt), 32 + 28 * tilt * math.sin(tt) + 5 * math.sin(tt); star(L, ox, oy, 4, (255, 255, 255))
        return finish(L, (10, 6, 24))
    return f

def mega_core(t_unused=None):
    def f(t):
        L = Layer(); tt = t / FR * 2 * math.pi
        cols = [(255, 120, 200), (200, 120, 255), (120, 200, 255), (120, 255, 220)]
        pts = [(32, 4), (52, 30), (32, 60), (12, 30)]
        g = Layer(); fill_flat(g, mask_poly(pts), (220, 150, 255)); glow(g, (255, 160, 240), 7, .7); L.over(g)
        facets = [([(32, 4), (52, 30), (32, 30)], 0), ([(32, 30), (52, 30), (32, 60)], 1), ([(32, 30), (32, 60), (12, 30)], 2), ([(32, 4), (32, 30), (12, 30)], 3)]
        for poly, i in facets: fill_grad(L, mask_poly(poly), lit(cols[i], .25), sh(cols[i], .7), 4, 60)
        ring = Layer(); d = ImageDraw.Draw(ring.im)
        pts2 = [(32 + 29 * math.cos(a), 32 + 8 * math.sin(a)) for a in np.linspace(0, 2 * math.pi, 80)]
        d.line([(x * SS, y * SS) for x, y in pts2], fill=(255, 232, 160, 255), width=int(2.2 * SS)); glow(ring, (255, 220, 120), 2, .8); L.over(ring)
        star(L, 32 + 29 * math.cos(tt), 32 + 8 * math.sin(tt), 4.5, (255, 255, 255)); sparkle(L, t, (255, 255, 255), [(24, 18), (40, 44)])
        return finish(L, (40, 16, 70))
    return f

def feather(col):
    def f(t):
        L = Layer(); tt = t / FR * 2 * math.pi
        g = Layer(); fill_flat(g, mask_poly([(48, 6), (56, 20), (20, 58), (10, 50)]), (255, 230, 150)); glow(g, (255, 220, 130), 6, .6 + .2 * math.sin(tt)); L.over(g)
        body = [(50, 6), (58, 22), (50, 40), (30, 54), (12, 58), (14, 44), (24, 24), (38, 10)]
        fill_grad(L, mask_poly(body), (255, 255, 250), col, 6, 58, x_tilt=.5)
        d = ImageDraw.Draw(L.im); d.line([(52 * SS, 8 * SS), (10 * SS, 60 * SS)], fill=(255, 205, 100, 255), width=int(2.2 * SS))
        for i in range(7):
            x0, y0 = 50 - i * 5.2, 10 + i * 6.8; d.line([(x0 * SS, y0 * SS), ((x0 + 9) * SS, (y0 + 4) * SS)], fill=(255, 240, 200, 200), width=int(1.1 * SS))
            d.line([(x0 * SS, y0 * SS), ((x0 - 8) * SS, (y0 - 3) * SS)], fill=(255, 240, 200, 200), width=int(1.1 * SS))
        sparkle(L, t, (255, 255, 255), [(54, 38), (14, 22)]); return finish(L, (120, 80, 30))
    return f

def berry():
    def f(t):
        L = Layer()
        for (x, y, r, c) in ((22, 40, 11, (220, 40, 80)), (42, 40, 11, (200, 30, 90)), (32, 26, 11, (240, 60, 100))): sphere(L, x, y, r, c, rim=(255, 150, 180))
        for (x, y) in ((22, 40), (42, 40), (32, 26)):
            d = ImageDraw.Draw(L.im); d.ellipse([(x - 4) * SS, (y - 8) * SS, (x - 1) * SS, (y - 5) * SS], fill=(255, 255, 255, 190))
        d = ImageDraw.Draw(L.im)
        for (x, y) in ((22, 29), (42, 29), (32, 15)):
            d.polygon([(x * SS, y * SS), ((x - 6) * SS, (y - 3) * SS), ((x - 3) * SS, (y + 2) * SS)], fill=(80, 190, 70, 255)); d.polygon([(x * SS, y * SS), ((x + 6) * SS, (y - 3) * SS), ((x + 3) * SS, (y + 2) * SS)], fill=(60, 160, 60, 255))
        d.line([(32 * SS, 15 * SS), (36 * SS, 5 * SS)], fill=(90, 150, 60, 255), width=3 * SS); return finish(L, (60, 10, 30))
    return f

def kit():
    def f(t):
        L = Layer()
        fill_grad(L, mask_round(8, 20, 56, 54, 7), (240, 90, 90), (170, 40, 60), 20, 54)
        fill_grad(L, mask_round(22, 10, 42, 22, 4), (200, 200, 210), (110, 110, 130), 10, 22)
        ImageDraw.Draw(L.im).rounded_rectangle([26 * SS, 13 * SS, 38 * SS, 18 * SS], 2 * SS, fill=(40, 30, 50, 255))
        g = Layer(); glyph(g, "cross", 32, 38, 11, (255, 255, 255), w=2); L.over(g)
        ImageDraw.Draw(L.im).rounded_rectangle([11 * SS, 23 * SS, 50 * SS, 27 * SS], 2 * SS, fill=(255, 255, 255, 70)); return finish(L, (70, 20, 40))
    return f

def cookie(col, heart_col, gold=False):
    def f(t):
        L = Layer()
        if gold: g = Layer(); sphere(g, 32, 32, 22, col); glow(g, (255, 220, 120), 6, .6); L.over(g)
        gl = Layer(); glyph(gl, "heart", 32, 33, 24, col)
        # shading: darker rim via blur composite
        hl = Layer(); glyph(hl, "heart", 29, 30, 20, lit(col, .25)); L.over(gl); L.over(hl)
        for (x, y) in ((22, 26), (40, 28), (30, 40), (34, 22), (26, 34)): ImageDraw.Draw(L.im).ellipse([(x - 2) * SS, (y - 2) * SS, (x + 2) * SS, (y + 2) * SS], fill=tuple(heart_col) + (255,))
        if gold: sparkle(L, t, (255, 255, 255), [(12, 14), (52, 20), (50, 52)])
        return finish(L, dark(col, .7))
    return f

def exp_crystal():
    return gem((90, 230, 120), glyph_kind="dots", glow_c=(120, 255, 150))

def scanner():
    def f(t):
        L = Layer(); tt = t / FR * 2 * math.pi
        fill_grad(L, mask_round(18, 8, 46, 58, 6), (90, 100, 125), (40, 44, 62), 8, 58)
        fill_grad(L, mask_round(22, 12, 42, 36, 3), (20, 40, 50), (8, 22, 30), 12, 36)
        d = ImageDraw.Draw(L.im); pts = [(24 + i * 3.2, 25 - 6 * math.sin(i * .9 + tt)) for i in range(6)]
        d.line([(x * SS, y * SS) for x, y in pts], fill=(120, 255, 220, 255), width=int(1.6 * SS))
        for i, c in enumerate(((255, 90, 90), (255, 220, 90), (90, 220, 120))): d.ellipse([(24 + i * 6) * SS, 42 * SS, (28 + i * 6) * SS, 46 * SS], fill=c + (255,))
        d.rounded_rectangle([24 * SS, 50 * SS, 40 * SS, 53 * SS], SS, fill=(30, 34, 48, 255))
        g = Layer(); d2 = ImageDraw.Draw(g.im); d2.line([(32 * SS, 8 * SS), (32 * SS, 2 * SS)], fill=(150, 255, 240, 255), width=2 * SS); star(g, 32, 3, 4, (180, 255, 240)); glow(g, (120, 255, 220), 3, .8); L.over(g)
        return finish(L, (10, 14, 26))
    return f

def journal():
    def f(t):
        L = Layer()
        fill_grad(L, mask_round(12, 6, 52, 58, 4), (40, 120, 120), (18, 62, 74), 6, 58)
        d = ImageDraw.Draw(L.im); d.rounded_rectangle([12 * SS, 6 * SS, 18 * SS, 58 * SS], 2 * SS, fill=(14, 50, 60, 255))
        d.rounded_rectangle([46 * SS, 8 * SS, 51 * SS, 56 * SS], SS, fill=(235, 228, 205, 255))
        g = Layer(); glyph(g, "ring", 33, 28, 10, (255, 220, 120), w=1.8); glow(g, (255, 210, 100), 2, .6); L.over(g)
        for y in (42, 46, 50): d.line([(22 * SS, y * SS), (42 * SS, y * SS)], fill=(120, 200, 190, 255), width=int(1.4 * SS))
        return finish(L, (8, 30, 38))
    return f

def pot_set():
    pass

# ------------------------------------------------------------------------------------------------------------------ catalogue
ITEMS = {}
# orbs
ITEMS["basic_orb"] = orb((70, 74, 90), hx("#e8c040"), (255, 230, 120))
ITEMS["improved_orb"] = orb((60, 110, 210), hx("#f2f2f2"), (160, 210, 255))
ITEMS["advanced_orb"] = orb((130, 60, 190), hx("#ffd460"), (220, 160, 255))
ITEMS["rare_orb"] = orb((200, 50, 70), hx("#ffe9a0"), (255, 160, 150), ring=(255, 230, 170))
ITEMS["legendary_orb"] = orb((250, 195, 60), hx("#ffffff"), (255, 240, 170), ring=(255, 255, 255), halo=True)
ITEMS["event_orb"] = orb((40, 190, 170), hx("#ff7ac8"), (255, 150, 220), ring=(255, 255, 255), eventful=True)
ITEMS["sealed_orb"] = orb((90, 150, 190), hx("#ffffff"), (170, 255, 230), sealed=True)
for sp in PAL:
    ITEMS[f"{sp}_summoning_orb"] = summoning_orb(sp); ITEMS[f"{sp}_sigil"] = sigil(sp)
# evolution stones + essences
for ty, ch in TYPE_COL.items():
    ITEMS[f"{ty}_stone"] = gem(hx(ch), glyph_kind=TYPE_GLYPH[ty])
    if ty not in ("gale", "normal"): ITEMS[f"{ty}_essence"] = vial(hx(ch), level=.75, shape="tall", symbol=TYPE_GLYPH[ty], sym_col=(255, 255, 255), glow_c=sh(hx(ch), .8), fancy=False)
# healing
ITEMS["healing_berry"] = berry()
ITEMS["minor_healing_potion"] = vial((255, 90, 120), level=.55, symbol="cross")
ITEMS["greater_healing_potion"] = vial((255, 70, 150), level=.8, symbol="cross", shape="tall")
ITEMS["supreme_healing_potion"] = vial((255, 190, 70), level=.9, symbol="cross", shape="square", glow_c=(255, 210, 100))
ITEMS["mythling_recovery_kit"] = kit()
ITEMS["ancient_healing_elixir"] = vial((190, 120, 255), level=.9, symbol="heart", sym_col=(255, 255, 255), fancy=True, glow_c=(200, 140, 255))
# cures
ITEMS["burn_cure"] = vial((255, 140, 60), level=.7, symbol="flame", sym_col=(255, 255, 220))
ITEMS["freeze_cure"] = vial((130, 220, 255), level=.7, symbol="snow", sym_col=(255, 255, 255))
ITEMS["poison_cure"] = vial((110, 220, 90), level=.7, symbol="fang", sym_col=(255, 255, 255))
ITEMS["paralysis_cure"] = vial((255, 230, 80), level=.7, symbol="bolt", sym_col=(120, 90, 0))
ITEMS["confusion_cure"] = vial((170, 110, 230), level=.7, symbol="swirl", sym_col=(255, 255, 255))
ITEMS["full_status_remedy"] = vial((255, 255, 255), level=.85, symbol="cross", sym_col=(255, 110, 110), shape="square", fancy=True, glow_c=(255, 255, 220))
# boosts
ITEMS["attack_boost"] = vial((240, 70, 60), level=.75, symbol="sword", shape="tall")
ITEMS["defense_boost"] = vial((70, 130, 240), level=.75, symbol="shield", shape="tall")
ITEMS["speed_boost"] = vial((70, 220, 170), level=.75, symbol="chevrons", shape="tall")
ITEMS["resistance_elixir"] = vial((250, 190, 60), level=.8, symbol="shield", shape="square", fancy=True)
ITEMS["critical_focus"] = vial((255, 80, 140), level=.8, symbol="target", shape="square", fancy=True)
ITEMS["energy_recovery"] = vial((90, 220, 255), level=.85, symbol="bolt", sym_col=(255, 255, 255), glow_c=(120, 230, 255))
# materials
ITEMS["raw_mythlite"] = chunk(hx("#2ad1c0"), hx("#7dfff0"))
ITEMS["mythlite_ingot"] = ingot(hx("#2fd0c2"), (200, 255, 250))
ITEMS["rare_evolution_stone"] = gem((230, 90, 200), swirl=True, glow_c=(255, 140, 230))
ITEMS["ancient_transformation_fragment"] = gem((200, 150, 80), glyph_kind="clock", tall=True, glow_c=(255, 210, 120))
ITEMS["titan_fragment"] = scale_item(hx("#ff6a2a"), None)
ITEMS["dragon_heart"] = heart_item((190, 30, 50), (255, 120, 60))
ITEMS["cosmic_core"] = cosmic()
ITEMS["legendary_essence"] = vial((255, 215, 90), level=.85, symbol="flame", sym_col=(255, 255, 255), fancy=True, glow_c=(255, 220, 110))
ITEMS["mega_core"] = mega_core()
ITEMS["max_crystal"] = crystal_cluster((255, 110, 60), (255, 160, 60))
# utility
ITEMS["bond_treat"] = cookie((235, 150, 90), (160, 80, 50))
ITEMS["gourmet_bond_treat"] = cookie((255, 205, 80), (200, 120, 30), gold=True)
ITEMS["breeding_treat"] = cookie((255, 170, 210), (230, 70, 130))
ITEMS["feast_bond_treat"] = cookie((255, 120, 190), (200, 40, 110), gold=True)
ITEMS["mythic_bond_treat"] = cookie((140, 255, 220), (60, 180, 255), gold=True)
ITEMS["experience_crystal"] = exp_crystal()
ITEMS["mythling_scanner"] = scanner()
ITEMS["revive_feather"] = feather((255, 225, 160))
ITEMS["listeners_journal"] = journal()

for _m in ("drakon", "nerox", "vorthrax", "amaterasu", "cheroxa", "eclydrax"): ITEMS[_m + "_relic"] = summoning_orb(_m)

ANIMATED = {"orbs": 0}

def save(name, fn):
    path = os.path.join(OUT, name + ".png"); meta = path + ".mcmeta"
    animated = os.path.exists(meta)
    if animated:
        strip = Image.new("RGBA", (N, N * FR))
        for t in range(FR): strip.paste(fn(t), (0, t * N))
        strip.save(path)
    else:
        fn(0).save(path)
        if os.path.exists(meta): os.remove(meta)

def main(only=None):
    existing = {f[:-4] for f in os.listdir(OUT) if f.endswith(".png")}
    missing = existing - set(ITEMS); extra = set(ITEMS) - existing
    print("not covered:", sorted(missing), "| new:", sorted(extra))
    for name, fn in ITEMS.items():
        if only and name not in only: continue
        save(name, fn)
    print("wrote", len(ITEMS), "icons at", N, "px")

if __name__ == "__main__": main(sys.argv[1:] or None)
