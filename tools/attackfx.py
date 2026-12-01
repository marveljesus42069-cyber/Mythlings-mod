#!/usr/bin/env python3
"""
Draws the sprites for the custom attack-particle system (Python + Pillow + numpy).  Run from the repo root:  python3 tools/attackfx.py

Writes, under src/main/resources/assets/mythlings:
  textures/particle/fx_<kind>_0..5.png   eight animation frames per kind, 64x64, WHITE/GREY on transparent so the game can tint them per element
  particles/fx_<kind>.json               the particle definitions (one sprite list per kind)
  tools/preview/attackfx_sheet.png       a contact sheet of every frame (for a quick look)
The list of kinds comes from FxPlanner.KINDS in the Java source so the two can never drift.
"""
import json, math, os, re, sys
import numpy as np
from PIL import Image

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
A = os.path.join(ROOT, "src/main/resources/assets/mythlings")
FRAMES, OUT, SS = 8, 64, 128

def kinds_from_java():
    src = open(os.path.join(ROOT, "src/main/java/dev/mythlings/core/FxPlanner.java")).read()
    m = re.search(r"KINDS = \{(.*?)\};", src, re.S)
    return re.findall(r'"(\w+)"', m.group(1))

Y, X = np.mgrid[0:SS, 0:SS]
X = (X + 0.5) / SS * 2 - 1
Y = (Y + 0.5) / SS * 2 - 1
R = np.hypot(X, Y)
TH = np.arctan2(Y, X)

def sm(e0, e1, x):
    t = np.clip((x - e0) / (e1 - e0), 0, 1); return t * t * (3 - 2 * t)
def rot(a):
    c, s = math.cos(a), math.sin(a); return X * c + Y * s, -X * s + Y * c
def blob(cx, cy, rad): return np.exp(-(((X - cx) ** 2 + (Y - cy) ** 2) / (rad * rad)))
def seg_dist(ax, ay, bx, by):
    dx, dy = bx - ax, by - ay; l2 = dx * dx + dy * dy + 1e-9
    t = np.clip(((X - ax) * dx + (Y - ay) * dy) / l2, 0, 1)
    return np.hypot(X - (ax + t * dx), Y - (ay + t * dy))

def f_glow(i):
    p = 0.5 + 0.06 * math.sin(i / FRAMES * math.tau)
    a = np.exp(-(R / p) ** 2 * 2.2) * (1 - sm(0.85, 1.0, R)); l = 0.78 + 0.22 * np.exp(-(R / 0.25) ** 2)
    return a, l
def f_star(i):
    xr, yr = rot(i * 0.12)
    a = np.exp(-np.abs(xr * yr) * 55) * np.exp(-R * 1.5)
    x2, y2 = rot(math.pi / 4 + i * 0.12); a = np.maximum(a, 0.6 * np.exp(-np.abs(x2 * y2) * 90) * np.exp(-R * 2.6))
    a = np.maximum(a, np.exp(-(R / 0.18) ** 2) * 1.2); a = np.clip(a, 0, 1) * (1 - sm(0.9, 1.0, R))
    return a, 0.8 + 0.2 * np.exp(-(R / 0.3) ** 2)
def f_spark(i):
    xr, yr = rot(i * 0.5)
    a = np.clip(np.exp(-np.abs(xr * yr) * 160) * np.exp(-R * 2.2) + np.exp(-(R / 0.14) ** 2), 0, 1) * (1 - sm(0.9, 1.0, R))
    return a, 0.85 + 0.15 * np.exp(-(R / 0.2) ** 2)
def f_ember(i):
    t = np.clip((Y + 0.85) / 1.7, 0, 1)                           # 0 at the tip .. 1 at the base
    sway = 0.2 * np.sin(t * 5.5 + i * 1.05) * (1 - t) ** 0.8
    w = 0.5 * np.clip(t, 0, 1) ** 0.6 * (1 - 0.3 * np.clip(t, 0, 1) ** 6) + 0.03
    a = sm(1, 0.7, np.abs(X - sway) / w) * ((Y > -0.85) & (Y < 0.85)) * sm(0.9, 0.7, np.hypot(X * 0.7, np.maximum(Y - 0.45, 0)) / 0.5 * 0.9 + 0.0)
    inner = sm(1, 0.3, np.abs(X - sway * 0.6) / (w * 0.5)) * (t > 0.25)
    return a, np.clip(0.5 + 0.5 * inner + 0.1 * t, 0, 1)
def f_drop(i):
    circ = np.hypot(X, (Y - 0.28) * 1.0) < 0.52
    tipw = np.clip((0.28 - Y) / 1.1, 0, 1); cone = (np.abs(X) < 0.52 * (1 - tipw) ** 1.2) & (Y < 0.28) & (Y > -0.85)
    body = circ | cone; edge = sm(0, 0.12, 0.52 - np.hypot(X, Y - 0.28)) if True else 1
    a = np.clip(body * 1.0, 0, 1)
    hi = blob(-0.2, 0.2 + 0.02 * math.sin(i), 0.12)
    return a, np.clip(0.55 + 0.25 * (Y + 0.85) / 1.7 + 0.5 * hi, 0, 1)
def f_bubble(i):
    ring = np.exp(-((R - 0.72) / 0.09) ** 2); fill = 0.22 * (R < 0.72)
    hi = blob(-0.3 + 0.02 * math.sin(i), -0.32, 0.13)
    return np.clip(ring + fill + hi * 0.9, 0, 1), 0.7 + 0.3 * np.clip(ring + hi, 0, 1)
def f_leaf(i):
    xr, yr = rot(i * 0.5 + 0.3); e = (xr / 0.85) ** 2 + (yr / 0.42) ** 2
    a = sm(1, 0.8, e) * 1.0; a = a * (1 - 0.35 * (np.abs(xr) > 0.8))
    rib = np.exp(-(yr / 0.05) ** 2) * (np.abs(xr) < 0.8)
    return a, 0.85 - 0.3 * rib + 0.1 * np.sin(xr * 6)
def f_wisp(i):
    a = np.zeros_like(R)
    for k in range(7):
        t = k / 6; cx = -0.7 + 1.4 * t; cy = 0.35 * math.sin(t * 5 + i * 1.0) * (0.4 + t)
        a += blob(cx, cy, 0.22 - 0.1 * t) * (1 - 0.7 * t)
    return np.clip(a * 0.9, 0, 1), 0.65 + 0.35 * np.clip(a, 0, 1)
def f_cog(i):
    xr, yr = rot(i * (math.tau / 8 / FRAMES)); ang = np.arctan2(yr, xr); r = np.hypot(xr, yr)
    tooth = 0.72 + 0.2 * (np.sin(ang * 8) > 0); body = (r < tooth) & (r > 0.24)
    shade = 0.75 + 0.25 * np.clip(-(X * 0.6 + Y * 0.8), -1, 1) * (r / 0.8)
    rim = np.exp(-((r - 0.5) / 0.04) ** 2) * 0.3
    return (body * 1.0), np.clip(shade - rim, 0.35, 1)
def f_arc(i):
    rng = np.random.default_rng(1000 + i); pts = [(-0.95, 0.0)]
    for k in range(1, 6): pts.append((-0.95 + 1.9 * k / 6, rng.uniform(-0.45, 0.45)))
    pts.append((0.95, 0.0)); d = np.full_like(R, 9)
    for (ax, ay), (bx, by) in zip(pts, pts[1:]): d = np.minimum(d, seg_dist(ax, ay, bx, by))
    a = np.clip(np.exp(-(d / 0.07) ** 2) + 0.35 * np.exp(-(d / 0.2) ** 2), 0, 1)
    return a, 0.7 + 0.3 * np.exp(-(d / 0.06) ** 2)
def f_ring(i):
    gap = 0.5 + 0.5 * np.cos(TH * 6 + i * 0.9)
    a = np.exp(-((R - 0.82) / (0.06 + 0.02 * math.sin(i))) ** 2) * (0.65 + 0.35 * gap) + 0.25 * np.exp(-((R - 0.82) / 0.2) ** 2)
    return np.clip(a, 0, 1), 0.75 + 0.25 * gap
def f_streak(i):
    a = np.exp(-(Y / 0.2) ** 2) * np.clip(1 - np.abs(X), 0, 1) ** 1.1 * sm(-1, -0.6, X) * (0.85 + 0.15 * math.sin(i))
    a = np.maximum(a, np.exp(-(Y / 0.08) ** 2) * (np.abs(X) < 0.95) * 0.95)
    return np.clip(a, 0, 1), 0.8 + 0.2 * np.exp(-(X / 0.5) ** 2)
def f_chunk(i):
    rng = np.random.default_rng(7); rad = 0.55 + 0.2 * np.array([rng.random() for _ in range(9)])
    xr, yr = rot(i * 0.52); ang = (np.arctan2(yr, xr) + math.pi) / math.tau * 9; k = np.floor(ang).astype(int) % 9; fr = ang - np.floor(ang)
    r_edge = rad[k] * (1 - fr) + rad[(k + 1) % 9] * fr; a = sm(1.0, 0.9, np.hypot(xr, yr) / r_edge)
    shade = 0.55 + 0.4 * np.clip(-(xr * 0.7 + yr * 0.7) + 0.3, 0, 1) + 0.1 * (blob(0.2, -0.1, 0.25) - blob(-0.25, 0.2, 0.2))
    return a, np.clip(shade, 0.3, 1)
def f_flake(i):
    xr, yr = rot(i * 0.1); ang = np.arctan2(yr, xr); r = np.hypot(xr, yr)
    d = np.abs(np.sin(ang * 3)) * r  # distance to nearest of 6 spokes
    arm = np.exp(-(d / 0.07) ** 2) * (r < 0.85)
    branch = np.exp(-(np.abs(np.sin((ang * 3) - 0.0)) * r - 0.0) ** 2) * 0
    b2 = np.exp(-((np.abs(np.sin(ang * 3 + (0.9 if True else 0))) * r) / 0.06) ** 2) * ((r > 0.35) & (r < 0.65))
    a = np.clip(arm + 0.7 * b2 * 0 + np.exp(-(r / 0.16) ** 2), 0, 1)
    br = np.exp(-(((np.abs(((ang * 3 / math.pi) % 1) - 0.5) * r * 2.2) - (0.55 - r) * 0.9) / 0.08) ** 2) * ((r > 0.3) & (r < 0.6)); a = np.clip(a + br * 0.8, 0, 1)
    return a, 0.8 + 0.2 * np.exp(-(r / 0.4) ** 2)
def f_shard(i):
    xr, yr = rot(0.5 + i * 0.05); body = (np.abs(xr) / 0.38 + np.abs(yr) / 0.9) < 1
    a = body * 1.0; facet = np.where(xr > 0, 0.95, 0.6) * (0.85 + 0.15 * np.sin(yr * 8 + i)); edge = np.exp(-(((np.abs(xr) / 0.38 + np.abs(yr) / 0.9) - 1) / 0.06) ** 2)
    return a, np.clip(facet + 0.2 * edge * 0 + 0.1 * np.exp(-((xr - 0.1) / 0.06) ** 2), 0.3, 1)
def f_rune(i):
    pulse = 0.78 + 0.22 * math.sin(i / FRAMES * math.tau)
    ring = np.exp(-((R - 0.78) / 0.06) ** 2); bar = np.exp(-(X / 0.06) ** 2) * (np.abs(Y) < 0.5)
    d1 = seg_dist(-0.4, -0.35, 0.0, 0.1); d2 = seg_dist(0.4, -0.35, 0.0, 0.1); d3 = seg_dist(-0.38, 0.4, 0.38, 0.4)
    gl = np.exp(-(np.minimum(np.minimum(d1, d2), d3) / 0.06) ** 2); dot = np.exp(-(((X) ** 2 + (Y - 0.62) ** 2) / 0.012))
    a = np.clip(ring + bar + gl + dot, 0, 1) * pulse
    return a, 0.8 + 0.2 * (ring + bar)
def f_plate(i):
    hexd = np.maximum.reduce([np.abs(X * math.cos(k * math.pi / 3) + Y * math.sin(k * math.pi / 3)) for k in range(3)])
    inside = hexd < 0.78; inner = hexd < 0.56; bevel = np.where(inside & ~inner, np.where(X + Y < 0, 1.0, 0.45), 0.72)
    grad = 0.75 + 0.25 * np.clip(-(X * 0.5 + Y * 0.7), -1, 1); rivet = np.max([blob(math.cos(k * math.pi / 3 + 0.52) * 0.62, math.sin(k * math.pi / 3 + 0.52) * 0.62, 0.06) for k in range(6)], axis=0)
    groove = np.exp(-((hexd - 0.4) / 0.03) ** 2) * 0.25
    return inside * 1.0, np.clip(bevel * grad - groove + rivet * 0.4 + 0.04 * math.sin(i), 0.25, 1)
def f_swirl(i):
    rr = np.maximum(R, 1e-3); arms = np.cos(2 * (TH - 3.2 * np.log(rr + 0.15) - i * math.tau / FRAMES / 2 * 1.0))
    a = np.clip((0.55 + 0.45 * arms) * np.exp(-(R / 0.8) ** 2 * 1.6), 0, 1) * (1 - sm(0.9, 1.0, R)); a = np.clip(a + np.exp(-(R / 0.14) ** 2), 0, 1)
    return a, 0.55 + 0.45 * np.exp(-(R / 0.4) ** 2)
def f_flare(i):
    L = 0.75 + 0.2 * math.sin(i / FRAMES * math.tau * 2); a = np.exp(-(R / 0.2) ** 2)
    for k in range(8):
        xr, yr = rot(k * math.pi / 8 + 0.2); a = np.maximum(a, np.exp(-(yr / (0.05 if k % 2 == 0 else 0.03)) ** 2) * np.clip(1 - np.abs(xr) / (L if k % 2 == 0 else L * 0.6), 0, 1))
    return np.clip(a, 0, 1), 0.85 + 0.15 * np.exp(-(R / 0.3) ** 2)

def f_galaxy(i):
    rr = np.maximum(R, 1e-3); ph = 3.0 * np.log(rr + 0.1) + i * math.tau / FRAMES / 2
    arms = np.maximum(np.cos(2 * (TH - ph)), 0) ** 3
    a = np.clip((0.15 + 0.85 * arms) * np.exp(-(R / 0.78) ** 2 * 1.4) + np.exp(-(R / 0.16) ** 2) * 1.3, 0, 1) * (1 - sm(0.92, 1.0, R))
    rng = np.random.default_rng(31); st = np.zeros_like(R)
    for _ in range(26):
        ang = rng.uniform(0, math.tau); rad = rng.uniform(0.1, 0.85) ; st = np.maximum(st, blob(math.cos(ang) * rad, math.sin(ang) * rad, 0.035) * (0.5 + 0.5 * math.sin(i + ang * 3)))
    return np.clip(a + st * 0.9, 0, 1), 0.6 + 0.4 * np.clip(np.exp(-(R / 0.35) ** 2) + st, 0, 1)
def f_nebula(i):
    rng = np.random.default_rng(5); a = np.zeros_like(R)
    for k in range(9):
        ang = rng.uniform(0, math.tau) + i * 0.05 * (1 if k % 2 else -1); rad = rng.uniform(0.0, 0.5)
        a += blob(math.cos(ang) * rad, math.sin(ang) * rad, rng.uniform(0.22, 0.38)) * rng.uniform(0.35, 0.7)
    a *= (1 - sm(0.8, 1.0, R)); return np.clip(a, 0, 1) * 0.85, 0.55 + 0.35 * np.clip(a, 0, 1)
def f_void(i):
    ring = np.exp(-((R - 0.62 - 0.03 * math.sin(i)) / 0.1) ** 2) * (0.7 + 0.3 * np.cos(TH * 3 + i * 0.8))
    halo = 0.35 * np.exp(-((R - 0.62) / 0.3) ** 2); hole = sm(0.38, 0.5, R)
    return np.clip((ring + halo) * hole, 0, 1) * (1 - sm(0.9, 1.0, R)), 0.65 + 0.35 * np.clip(ring, 0, 1)
def f_scale(i):
    d = np.abs(X) * 0.9 + np.abs(Y + 0.1) * 0.7; body = (d < 0.7) & (Y < 0.55)
    row = np.cos((Y * 7.0)) * 0.12; ridge = np.exp(-(X / 0.05) ** 2) * (np.abs(Y) < 0.5)
    rim = np.exp(-((d - 0.62) / 0.05) ** 2) * body
    return body * 1.0, np.clip(0.55 + 0.25 * np.clip(-(X * 0.5 + Y * 0.6), -1, 1) + row + 0.35 * ridge + 0.3 * rim + 0.05 * math.sin(i), 0.25, 1)
def f_crack(i):
    rng = np.random.default_rng(200); pts = [(-0.95, 0.0)]
    for k in range(1, 7): pts.append((-0.95 + 1.9 * k / 7, rng.uniform(-0.22, 0.22)))
    pts.append((0.95, 0.0)); d = np.full_like(R, 9)
    for (ax, ay), (bx, by) in zip(pts, pts[1:]): d = np.minimum(d, seg_dist(ax, ay, bx, by))
    br = np.minimum(seg_dist(-0.1, pts[3][1], 0.3, 0.45), seg_dist(0.2, pts[5][1], 0.5, -0.4))
    pulse = 0.8 + 0.2 * math.sin(i / FRAMES * math.tau)
    a = np.clip(np.exp(-(d / 0.045) ** 2) + 0.6 * np.exp(-(br / 0.04) ** 2) * 1.0 + 0.3 * np.exp(-(d / 0.16) ** 2), 0, 1) * pulse
    return a, 0.7 + 0.3 * np.exp(-(d / 0.05) ** 2)
def f_orb(i):
    core = np.exp(-(R / 0.38) ** 2 * 1.6); rim = np.exp(-((R - 0.62) / 0.07) ** 2) * (0.6 + 0.4 * np.cos(TH * 4 - i * 1.0))
    sh = blob(-0.18, -0.2, 0.16); a = np.clip(core + rim + 0.25 * np.exp(-(R / 0.8) ** 2) , 0, 1) * (1 - sm(0.9, 1.0, R))
    return a, np.clip(0.6 + 0.3 * core + 0.5 * sh, 0, 1)

# ---------------------------------------------------------------- new kinds (v2): directional sprites point along +X
def f_bolt(i):
    rng = np.random.default_rng(300 + i); n = 9; pts = [(-0.95, 0.0)]
    for k in range(1, n): pts.append((-0.95 + 1.9 * k / n, rng.uniform(-0.3, 0.3) * math.sin(math.pi * k / n) + 0.0))
    pts.append((0.95, 0.0)); d = np.full_like(R, 9)
    for (ax, ay), (bx, by) in zip(pts, pts[1:]): d = np.minimum(d, seg_dist(ax, ay, bx, by))
    mx, my = pts[4]; fork = np.minimum(seg_dist(mx, my, mx + 0.32, my + 0.42 * (1 if i % 2 else -1)), seg_dist(pts[6][0], pts[6][1], pts[6][0] + 0.25, pts[6][1] - 0.35 * (1 if i % 2 else -1)))
    core = np.exp(-(d / 0.035) ** 2); halo = 0.5 * np.exp(-(d / 0.16) ** 2); fk = 0.7 * np.exp(-(fork / 0.03) ** 2)
    return np.clip(core + halo + fk, 0, 1), 0.65 + 0.35 * np.clip(core + fk, 0, 1)
def f_slash(i):                                   # a crescent blade of light, bulging toward +X (the direction of travel)
    d1 = np.hypot(X + 0.2, Y) - 1.1; d2 = np.hypot(X + 0.78 + 0.03 * math.sin(i), Y) - 1.1
    body = sm(0.04, -0.04, d1) * sm(-0.04, 0.04, d2)
    edge = np.exp(-(d1 / 0.05) ** 2) * (d2 > 0)
    a = np.clip(body * (0.65 + 0.35 * (X + 1) / 2) + 0.7 * edge, 0, 1)
    return a, np.clip(0.6 + 0.4 * edge + 0.2 * (X > 0.5), 0, 1)
def f_smoke(i):
    rng = np.random.default_rng(40); a = np.zeros_like(R)
    for k in range(12):
        ang = rng.uniform(0, math.tau) + i * 0.04 * (1 if k % 2 else -1); rad = rng.uniform(0.0, 0.5)
        a += blob(math.cos(ang) * rad, math.sin(ang) * rad, rng.uniform(0.2, 0.34)) * rng.uniform(0.3, 0.6)
    a = np.clip(a * (1 - sm(0.7, 1.0, R)), 0, 1) * 0.85; return a, 0.35 + 0.35 * np.clip(a, 0, 1)
def f_heart(i):
    x = X * 1.25; y = -(Y - 0.05) * 1.35; v = (x * x + y * y - 1) ** 3 - x * x * y ** 3
    a = sm(0.08, -0.02, v); hi = blob(-0.28, -0.3 - 0.02 * math.sin(i), 0.14)
    return a, np.clip(0.72 + 0.3 * hi - 0.15 * sm(0.1, 0.9, R), 0, 1)
def f_sparkle(i):                                 # twinkling four-point glint that breathes over the 8 frames
    t = 0.55 + 0.45 * math.sin(i / FRAMES * math.tau); xr, yr = rot(math.pi / 4 * (i % 2))
    long = np.exp(-(np.abs(Y) / (0.035 + 0.01 * t)) ** 2) * np.clip(1 - np.abs(X) / (0.4 + 0.55 * t), 0, 1) ** 1.4
    long2 = np.exp(-(np.abs(X) / (0.035 + 0.01 * t)) ** 2) * np.clip(1 - np.abs(Y) / (0.4 + 0.55 * t), 0, 1) ** 1.4
    dg = 0.45 * np.exp(-(np.abs(xr * yr) * 90)) * np.exp(-R * 3.0) * t
    a = np.clip(long + long2 + dg + np.exp(-(R / 0.13) ** 2) * 1.2, 0, 1); return a, 0.85 + 0.15 * np.exp(-(R / 0.2) ** 2)
def f_petal(i):
    xr, yr = rot(i * 0.4 + 0.5); e = (xr / 0.8 + 0.12) ** 2 + (yr / (0.5 - 0.18 * np.clip(xr, -1, 1) ** 2)) ** 2
    a = sm(1, 0.82, e) * sm(0.95, 0.7, np.abs(yr) / np.maximum(0.55 - 0.3 * (xr + 0.6) ** 2, 0.05) + 0.0 * xr) * 1.0
    vein = np.exp(-(yr / 0.03) ** 2) * (np.abs(xr) < 0.6); return np.clip(a, 0, 1), np.clip(0.9 - 0.25 * vein + 0.1 * xr, 0.4, 1)
def f_icicle(i):                                  # a long faceted spear, tip toward +X
    body = (np.abs(Y) / 0.2 + np.maximum(X - 0.15, 0) / 0.8 * 0 + 0) < 1; tip = np.clip((0.95 - X) / 1.1, 0, 1); w = 0.22 * np.clip(tip, 0, 1) ** 0.8
    a = sm(1.0, 0.8, np.abs(Y) / np.maximum(w, 0.02)) * (X > -0.9) * (X < 0.95) * sm(-0.95, -0.7, X)
    facet = np.where(Y > 0, 1.0, 0.62); core = np.exp(-(Y / 0.05) ** 2) * 0.35; shine = np.exp(-(((X - 0.1 + 0.1 * math.sin(i)) / 0.12) ** 2) - (Y / 0.08) ** 2) * 0.5
    return np.clip(a, 0, 1), np.clip(0.55 * facet + core + shine, 0.3, 1)
def f_claw(i):                                    # three parallel claw rakes
    a = np.zeros_like(R)
    for k, off in enumerate((-0.42, 0.0, 0.42)):
        yy = Y - off + 0.28 * (X ** 2) * (1 if i % 2 == 0 else 1); lenx = 0.95 - 0.15 * abs(off)
        a = np.maximum(a, np.exp(-(yy / (0.07 * np.clip(1 - (X + 1) / 2 * 0.55, 0.3, 1))) ** 2) * (np.abs(X) < lenx) * sm(-lenx, -lenx + 0.5, X) * (0.7 + 0.3 * math.sin(i + k)))
    return np.clip(a, 0, 1), 0.8 + 0.2 * np.clip(a, 0, 1)
def f_shock(i):                                   # a thick, ragged shockwave ring (dust and energy), brighter on the rim
    rag = 0.04 * np.sin(TH * 9 + i * 0.7) + 0.03 * np.sin(TH * 17 - i * 1.1)
    rim = np.exp(-((R - 0.78 - rag) / 0.07) ** 2); body = np.exp(-((R - 0.7 - rag) / 0.22) ** 2) * 0.55
    return np.clip(rim + body, 0, 1) * (1 - sm(0.92, 1.0, R)), 0.6 + 0.4 * np.clip(rim, 0, 1)

BLOOM = {"star", "spark", "arc", "bolt", "sparkle", "flare", "rune", "streak", "slash", "icicle"}
DRAW = {k[2:]: v for k, v in globals().items() if k.startswith("f_")}

def render(kind, i):
    a, l = DRAW[kind](i)
    a = np.clip(a, 0, 1); l = np.clip(l, 0, 1)
    if kind in BLOOM:                                          # faint soft halo so bright cores read well against any sky
        halo = np.zeros_like(a)
        for sh in (3, 6, 10): halo += np.roll(np.roll(a, sh, 0), 0, 1) * 0 + np.roll(a, sh, 1) * 0
        from PIL import ImageFilter
        blur = np.asarray(Image.fromarray((a * 255).astype(np.uint8)).filter(ImageFilter.GaussianBlur(SS / 28))).astype(np.float32) / 255.0
        a = np.clip(np.maximum(a, blur * 0.55), 0, 1); l = np.where(a > 0, np.maximum(l, 0.55), l)
    img = np.zeros((SS, SS, 4), dtype=np.float32); img[..., 0] = img[..., 1] = img[..., 2] = l * 255; img[..., 3] = a * 255
    # premultiply before resampling so edges do not halo
    pm = img.copy(); pm[..., :3] *= (pm[..., 3:4] / 255.0)
    out = Image.fromarray(pm.astype(np.uint8), "RGBA").resize((OUT, OUT), Image.LANCZOS); arr = np.asarray(out).astype(np.float32)
    al = arr[..., 3:4]; arr[..., :3] = np.where(al > 0, arr[..., :3] * 255.0 / np.maximum(al, 1), 0)
    return Image.fromarray(np.clip(arr, 0, 255).astype(np.uint8), "RGBA")

def main():
    kinds = kinds_from_java(); missing = [k for k in kinds if k not in DRAW]
    if missing: sys.exit(f"no sprite drawing for kinds: {missing}")
    extra = [k for k in DRAW if k not in kinds]
    if extra: sys.exit(f"drawings without a kind in FxPlanner.KINDS: {extra}")
    os.makedirs(f"{A}/textures/particle", exist_ok=True); os.makedirs(f"{A}/particles", exist_ok=True); os.makedirs(os.path.join(ROOT, "tools/preview"), exist_ok=True)
    sheet = Image.new("RGBA", (FRAMES * (OUT + 2), len(kinds) * (OUT + 2)), (40, 40, 56, 255))
    for r, kind in enumerate(kinds):
        names = []
        for i in range(FRAMES):
            im = render(kind, i); im.save(f"{A}/textures/particle/fx_{kind}_{i}.png"); names.append(f"mythlings:fx_{kind}_{i}")
            sheet.alpha_composite(im, (i * (OUT + 2), r * (OUT + 2)))
        json.dump({"textures": names}, open(f"{A}/particles/fx_{kind}.json", "w"), indent=2)
    sheet.resize((sheet.width * 3, sheet.height * 3), Image.NEAREST).save(os.path.join(ROOT, "tools/preview/attackfx_sheet.png"))
    print(f"OK: {len(kinds)} kinds x {FRAMES} frames = {len(kinds) * FRAMES} sprites, {len(kinds)} particle definitions")

if __name__ == "__main__": main()
