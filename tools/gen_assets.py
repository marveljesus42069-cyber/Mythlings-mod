#!/usr/bin/env python3
"""
Generates, for every species: model spec JSON, normal + shiny textures, and lang entries.
Run from the repo root:  python3 tools/gen_assets.py
The JSON is what dev.mythlings.client.ModelSpec loads at runtime, so UVs here always match the game.

Authoring coords (px): x sideways, y UP from ground, z FORWARD. Parents must be listed before children.
"""
import colorsys, json, os, random, re, sys
from PIL import Image

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
RES = os.path.join(ROOT, "src/main/resources/assets/mythlings")
PREVIEW = os.path.join(ROOT, "tools/preview")

# ---------------------------------------------------------------- DSL
def part(name, x, y, z, w, h, d, col, parent=None, role=None, feat=(), rot=(0, 0, 0), phase=0.0, off=None):
    box = list(off) if off else [-w / 2, 0, -d / 2]
    return dict(name=name, parent=parent, role=role, at=[x, y, z], box=box + [w, h, d], rot=list(rot),
                col=col, feat=list(feat), phase=phase)

def limb(name, x, topy, z, w, h, d, col, **kw):
    return part(name, x, topy, z, w, h, d, col, off=(-w / 2, -h, -d / 2), **kw)

def hexrgb(h): h = h.lstrip('#'); return tuple(int(h[i:i + 2], 16) for i in (0, 2, 4))

SPECIES = {}
def species(sid, tex, shift, palette, parts, shiny_override=None):
    SPECIES[sid] = dict(tex=tex, shift=shift, palette=palette, parts=parts, shiny_override=shiny_override or {})

# ---------------------------------------------------------------- STARTERS
species("pipkin", 64, 95, dict(body="#7ccf6a", belly="#d8f2a8", leaf="#3f9e4a", eye="#1c2a1a", accent="#5fb85a"), [
    part("body", 0, 2, 0, 6, 5, 6, "body", feat=("eyes", "belly")),
    limb("legL", -1.5, 2, 0, 2, 2, 2, "leaf", role="legA"),
    limb("legR", 1.5, 2, 0, 2, 2, 2, "leaf", role="legB"),
    part("stem", 0, 7, 0, 1, 2, 1, "leaf", parent="body", role="sway"),
    part("leafL", 0, 9, 0, 5, 1, 2, "accent", parent="stem", role="sway", rot=(0, 0, 12), off=(-5, 0, -1)),
    part("leafR", 0, 9, 0, 5, 1, 2, "accent", parent="stem", role="sway", rot=(0, 0, -12), off=(0, 0, -1), phase=1.5),
])
species("snorbo", 64, 140, dict(body="#5aa9d6", belly="#d9f0f7", fin="#3f7fb0", snorkel="#f2c14e", eye="#14243a", accent="#7cc4e8"), [
    part("body", 0, 2, 0, 10, 6, 12, "body", feat=("eyes", "belly", "spots")),
    part("tube", 2.5, 8, 3, 2, 3, 2, "snorkel", parent="body"),
    part("mouthpiece", 2.5, 10, 3, 2, 2, 5, "snorkel", parent="tube", off=(-1, 0, -1)),
    part("flipL", -5, 4, 1, 3, 1, 4, "fin", role="legA", off=(-3, -0.5, -2)),
    part("flipR", 5, 4, 1, 3, 1, 4, "fin", role="legB", off=(0, -0.5, -2)),
    part("tailfin", 0, 3, -6, 6, 3, 1, "fin", role="tail", off=(-3, 0, -1)),
])
species("fizzwhat", 64, 200, dict(body="#f3d24a", accent="#8a5cf0", glow="#fff6b0", eye="#2a1f4a"), [
    part("body", 0, 1, 0, 6, 5, 6, "body", feat=("eyes", "spots")),
    part("antL", -1.5, 6, 0, 1, 2, 1, "accent", parent="body", role="sway"),
    part("antR", 1.5, 6, 0, 1, 2, 1, "accent", parent="body", role="sway", phase=2.0),
    part("tipL", -1.5, 8, 0, 1, 1, 1, "glow", parent="antL"),
    part("tipR", 1.5, 8, 0, 1, 1, 1, "glow", parent="antR"),
    part("spikeL", -4, 2, 0, 2, 2, 1, "glow", parent="body", off=(-1, 0, -0.5)),
    part("spikeR", 4, 2, 0, 2, 2, 1, "glow", parent="body", off=(-1, 0, -0.5)),
    limb("footL", -1.5, 1, 0, 2, 1, 2, "accent", role="legA"),
    limb("footR", 1.5, 1, 0, 2, 1, 2, "accent", role="legB"),
])
species("kettlebum", 64, 160, dict(body="#b9724a", lid="#8f5a3a", metal="#6b6f78", eye="#2a1810", accent="#7d4a2c"), [
    part("body", 0, 3, 0, 10, 8, 10, "body", feat=("eyes", "mouth", "bands")),
    part("lid", 0, 11, 0, 6, 1, 6, "lid", parent="body"),
    part("knob", 0, 12, 0, 2, 2, 2, "metal", parent="lid"),
    part("spout", 0, 6, 5, 2, 2, 4, "metal", parent="body", off=(-1, 0, 0)),
    part("handle", 0, 4, -6.5, 2, 6, 3, "metal", parent="body"),
    limb("legL", -3, 3, 0, 3, 3, 3, "metal", role="legA"),
    limb("legR", 3, 3, 0, 3, 3, 3, "metal", role="legB"),
])
species("murgle", 64, 130, dict(body="#8a5fb0", belly="#d6c25a", spike="#4a2d6e", accent="#3dd6a0", eye="#1a0f26"), [
    part("body", 0, 3, 0, 6, 5, 10, "body", feat=("belly", "spots")),
    part("head", 0, 4, 5, 5, 5, 5, "body", parent="body", role="head", feat=("eyes", "mouth"), off=(-2.5, 0, -1)),
    limb("legFL", -3, 3, 3, 2, 3, 2, "spike", role="legA"),
    limb("legFR", 3, 3, 3, 2, 3, 2, "spike", role="legB"),
    limb("legBL", -3, 3, -3, 2, 3, 2, "spike", role="legB"),
    limb("legBR", 3, 3, -3, 2, 3, 2, "spike", role="legA"),
    part("tail1", 0, 4, -5, 3, 3, 5, "body", parent="body", role="wave", off=(-1.5, 0, -5)),
    part("tail2", 0, 4, -10, 2, 2, 4, "accent", parent="tail1", role="wave", phase=0.8, off=(-1, 0, -4)),
    part("spk1", 0, 8, 2, 2, 2, 2, "spike", parent="body"),
    part("spk2", 0, 8, 0, 2, 2, 2, "spike", parent="body"),
    part("spk3", 0, 8, -2, 2, 2, 2, "spike", parent="body"),
])
# ---------------------------------------------------------------- STAGE 4 ORDINARY
species("dozzle", 64, 210, dict(body="#cfc3e8", belly="#efe9fa", cap="#5a62c8", tassel="#f2d65a", accent="#a79bd0", eye="#2a2440"), [
    part("body", 0, 1, 0, 11, 5, 11, "body", feat=("sleepy", "spots")),
    limb("footFL", -3, 1, 3, 2, 1, 2, "accent", role="legA"), limb("footFR", 3, 1, 3, 2, 1, 2, "accent", role="legB"),
    limb("footBL", -3, 1, -3, 2, 1, 2, "accent", role="legB"), limb("footBR", 3, 1, -3, 2, 1, 2, "accent", role="legA"),
    part("brim", 0, 6, 0, 9, 1, 9, "cap", parent="body"),
    part("cap", 0, 7, -1, 6, 2, 6, "cap", parent="brim", feat=("stripes",)),
    limb("tassel", 0, 8, -4, 1, 3, 1, "tassel", parent="cap", role="sway"),
    part("pom", 0, 3, -4, 2, 2, 2, "tassel", parent="tassel"),
])
species("sprocklet", 64, 150, dict(body="#c98b3c", plate="#e8cf7a", gear="#8e5a2a", key="#d9d9e0", eye="#1a1208", accent="#a8702a"), [
    part("body", 0, 2, 0, 5, 5, 5, "body", feat=("cyclops", "bands")),
    part("keystem", 0, 4, -3, 1, 1, 2, "key", parent="body", off=(-0.5, 0, -2)),
    part("keybow", 0, 4.5, -5, 5, 5, 1, "key", parent="keystem", role="roll", off=(-2.5, -2.5, -0.5)),
    limb("springL", -1.5, 2, 0, 1, 2, 1, "key", role="legA"), limb("springR", 1.5, 2, 0, 1, 2, 1, "key", role="legB"),
    part("cog", 0, 7, 0, 3, 1, 3, "gear", parent="body", role="spin"),
])
species("gloomp", 64, 60, dict(body="#3a2f5c", belly="#5a4a8a", accent="#7b5fd1", eyeball="#f5f0ff", eye="#1a0f33"), [
    part("body", 0, 0, 0, 13, 3, 13, "body", feat=("spots",)),
    part("lobeA", -6, 0, 3, 4, 2, 4, "belly"), part("lobeB", 6, 0, -4, 4, 2, 4, "belly"), part("lobeC", 2, 0, 6, 4, 2, 4, "belly"),
    part("stalkL", -3, 3, 3, 1, 2, 1, "accent", parent="body", role="sway"),
    part("stalkR", 3, 3, 3, 1, 2, 1, "accent", parent="body", role="sway", phase=2.0),
    part("eyeL", -3, 5, 3, 3, 3, 3, "eyeball", parent="stalkL", feat=("eyes",)),
    part("eyeR", 3, 5, 3, 3, 3, 3, "eyeball", parent="stalkR", feat=("eyes",)),
])
species("cragnash", 64, 30, dict(shell="#8a8f99", belly="#6c7077", accent="#d9a05b", pincer="#c9533d", eye="#10131a"), [
    part("shell", 0, 3, 0, 16, 7, 12, "shell", feat=("eyes", "spots")),
    part("ridge", 0, 10, -1, 10, 2, 6, "belly", parent="shell"),
    part("armL", -7, 6, 4, 3, 3, 5, "pincer", role="legA", off=(-1.5, -1.5, 0)),
    part("armR", 7, 6, 4, 3, 3, 5, "pincer", role="legB", off=(-1.5, -1.5, 0)),
    part("tineLa", -7, 6, 9, 2, 4, 4, "pincer", parent="armL", off=(-3, -2, 0)),
    part("tineLb", -7, 6, 9, 2, 4, 4, "pincer", parent="armL", off=(1, -2, 0)),
    part("tineRa", 7, 6, 9, 2, 4, 4, "pincer", parent="armR", off=(-3, -2, 0)),
    part("tineRb", 7, 6, 9, 2, 4, 4, "pincer", parent="armR", off=(1, -2, 0)),
    limb("legFL", -6, 3, 1, 2, 3, 2, "belly", role="legA"), limb("legFR", 6, 3, 1, 2, 3, 2, "belly", role="legB"),
    limb("legBL", -6, 3, -4, 2, 3, 2, "belly", role="legB"), limb("legBR", 6, 3, -4, 2, 3, 2, "belly", role="legA"),
])
species("flickerwick", 64, 190, dict(wax="#f1e9d2", drip="#d8c9a0", flame="#ff9b2f", flamecore="#ffe36a", glow="#fff0a0", wick="#3a2a20", eye="#2a1a10"), [
    part("skirt", 0, 2, 0, 8, 3, 8, "drip"),
    part("body", 0, 3, 0, 5, 8, 5, "wax", feat=("eyes", "mouth")),
    part("dripA", 3.5, 6, 1, 2, 4, 2, "drip", parent="body"), part("dripB", -3.5, 5, -1, 2, 5, 2, "drip", parent="body"),
    limb("armL", -3.5, 9, 0, 1, 3, 1, "wax", role="legA"), limb("armR", 3.5, 9, 0, 1, 3, 1, "wax", role="legB"),
    part("wick", 0, 11, 0, 1, 2, 1, "wick", parent="body"),
    part("flame", 0, 12, 0, 4, 4, 4, "flame", parent="wick", role="sway", feat=("glow",)),
    part("flamecore", 0, 13, 0, 2, 3, 2, "flamecore", parent="flame", role="sway", phase=1.2),
])
species("pudgeon", 64, 170, dict(body="#cfd8e8", belly="#f4f1ea", wing="#8fa3c7", beak="#f2a83b", leg="#d98c3c", eye="#1c2230"), [
    part("body", 0, 3, 0, 8, 8, 8, "body", feat=("eyes", "belly")),
    part("beak", 0, 6, 4, 2, 2, 2, "beak", parent="body"),
    part("wingL", -4, 8, 0, 3, 2, 3, "wing", parent="body", role="wingL", off=(-3, -1, -1.5)),
    part("wingR", 4, 8, 0, 3, 2, 3, "wing", parent="body", role="wingR", off=(0, -1, -1.5)),
    limb("legL", -1.5, 3, 0, 1, 3, 1, "leg", role="legA"), limb("legR", 1.5, 3, 0, 1, 3, 1, "leg", role="legB"),
    part("tuft", 0, 6, -4, 3, 3, 2, "wing", parent="body", role="tail"),
    part("crest", 0, 11, 0, 2, 2, 3, "wing", parent="body"),
])
species("frostnoggin", 64, 330, dict(ice="#b8e3f2", deep="#6fb4d6", accent="#ffffff", icicle="#e8f8ff", cheek="#f28aa0", twig="#7a5a3a", eye="#10202c"), [
    part("head", 0, 3, 0, 10, 8, 10, "ice", feat=("eyes", "cheeks", "spots")),
    limb("footL", -2, 3, 0, 3, 3, 3, "deep", role="legA"), limb("footR", 2, 3, 0, 3, 3, 3, "deep", role="legB"),
    part("icicleA", 0, 11, 0, 2, 3, 2, "icicle", parent="head"),
    part("icicleB", -3, 11, -2, 2, 2, 2, "icicle", parent="head"),
    part("icicleC", 3, 11, 2, 2, 2, 2, "icicle", parent="head"),
    part("twigL", -5, 7, 0, 4, 1, 1, "twig", parent="head", role="sway", rot=(0, 0, 25), off=(-4, -0.5, -0.5)),
    part("twigR", 5, 7, 0, 4, 1, 1, "twig", parent="head", role="sway", rot=(0, 0, -25), off=(0, -0.5, -0.5), phase=2.0),
])
species("tidlepod", 64, 300, dict(pod="#8fd6c8", spot="#f6ff9a", tendril="#52b0a8", tip="#fff59a", eye="#103030"), [
    part("body", 0, 7, 0, 8, 8, 8, "pod", feat=("eyes", "spots")),
    part("capleaf", 0, 15, 0, 4, 1, 4, "tendril", parent="body"),
    limb("tenA", -2.5, 7, -2.5, 1, 6, 1, "tendril", parent="body", role="wave", phase=0.0),
    limb("tenB", 2.5, 7, -2.5, 1, 6, 1, "tendril", parent="body", role="wave", phase=1.0),
    limb("tenC", -2.5, 7, 2.5, 1, 6, 1, "tendril", parent="body", role="wave", phase=2.0),
    limb("tenD", 2.5, 7, 2.5, 1, 6, 1, "tendril", parent="body", role="wave", phase=3.0),
    part("tipA", -2.5, 2, -2.5, 1, 2, 1, "tip", parent="tenA", off=(-0.5, -2, -0.5)),
    part("tipB", 2.5, 2, -2.5, 1, 2, 1, "tip", parent="tenB", off=(-0.5, -2, -0.5)),
    part("tipC", -2.5, 2, 2.5, 1, 2, 1, "tip", parent="tenC", off=(-0.5, -2, -0.5)),
    part("tipD", 2.5, 2, 2.5, 1, 2, 1, "tip", parent="tenD", off=(-0.5, -2, -0.5)),
    part("finL", -5, 9, 0, 2, 3, 4, "tendril", parent="body", role="wingL", off=(-2, 0, -2)),
    part("finR", 5, 9, 0, 2, 3, 4, "tendril", parent="body", role="wingR", off=(0, 0, -2)),
])
species("mossbucket", 64, 100, dict(wood="#a9774b", band="#6f6f78", moss="#5fae4f", fern="#3f8f3a", eye="#201408", accent="#6f6f78"), [
    part("body", 0, 2, 0, 10, 7, 10, "wood", feat=("eyes", "bands")),
    part("mossmat", 0, 9, 0, 11, 1, 11, "moss", parent="body", feat=("spots",)),
    part("frondA", 0, 10, 0, 1, 4, 1, "fern", parent="mossmat", role="sway"),
    part("bladeA", 0, 13, 0, 6, 1, 1, "moss", parent="frondA", off=(-3, 0, -0.5)),
    part("frondB", -3, 10, 2, 1, 3, 1, "fern", parent="mossmat", role="sway", rot=(0, 0, 15), phase=1.5),
    part("frondC", 3, 10, -2, 1, 3, 1, "fern", parent="mossmat", role="sway", rot=(0, 0, -15), phase=3.0),
    part("handle", 0, 10, 0, 10, 1, 1, "band", parent="mossmat", off=(-5, 0, -0.5)),
    limb("footL", -3, 2, 0, 3, 2, 3, "wood", role="legA"), limb("footR", 3, 2, 0, 3, 2, 3, "wood", role="legB"),
])
species("zingaree", 64, 280, dict(body="#2d9be0", belly="#bfe9ff", bolt="#ffe94a", fin="#1d5fa8", eye="#081828"), [
    part("seg1", 0, 1, 3, 5, 4, 5, "body", feat=("eyes",), off=(-2.5, 0, -2.5)),
    part("crest", 0, 5, 3, 1, 2, 3, "fin", parent="seg1"),
    part("seg2", 0, 1, 0, 4, 4, 4, "body", parent="seg1", role="wave", phase=0.8, off=(-2, 0, -4), feat=("stripes",)),
    part("seg3", 0, 1, -4, 3, 3, 4, "belly", parent="seg2", role="wave", phase=1.6, off=(-1.5, 0, -4), feat=("stripes",)),
    part("tip", 0, 1, -8, 1, 2, 4, "bolt", parent="seg3", role="wave", phase=2.4, off=(-0.5, 0, -4)),
])
species("hexapuff", 64, 250, dict(puff="#9ec84a", spore="#6b3fa0", leg="#4a7a2a", belly="#d8e88a", eye="#1a2208"), [
    part("body", 0, 3, 0, 10, 8, 10, "puff", feat=("eyes", "spots")),
    part("crown", 0, 11, 0, 6, 2, 6, "puff", parent="body"),
    part("sacA", -3, 11, 2, 2, 2, 2, "spore", parent="crown"), part("sacB", 3, 11, -2, 2, 2, 2, "spore", parent="crown"),
    limb("legL1", -5, 3, 3, 1, 3, 1, "leg", rot=(0, 0, 20), role="legA"), limb("legR1", 5, 3, 3, 1, 3, 1, "leg", rot=(0, 0, -20), role="legB"),
    limb("legL2", -5, 3, 0, 1, 3, 1, "leg", rot=(0, 0, 20), role="legB"), limb("legR2", 5, 3, 0, 1, 3, 1, "leg", rot=(0, 0, -20), role="legA"),
    limb("legL3", -5, 3, -3, 1, 3, 1, "leg", rot=(0, 0, 20), role="legA"), limb("legR3", 5, 3, -3, 1, 3, 1, "leg", rot=(0, 0, -20), role="legB"),
])
species("lumbershrug", 128, 60, dict(bark="#7a5a3a", moss="#5fae4f", belly="#9a7a52", leaf="#3f9e4a", eye="#1a1208", accent="#5f8a3a"), [
    limb("legL", -4, 8, 0, 5, 8, 5, "bark", role="legA"), limb("legR", 4, 8, 0, 5, 8, 5, "bark", role="legB"),
    part("torso", 0, 8, 0, 12, 10, 9, "bark", feat=("spots", "belly")),
    part("shawl", 0, 18, 0, 14, 2, 10, "moss", parent="torso", feat=("spots",)),
    limb("armL", -8, 18, 0, 3, 12, 3, "bark", role="legB"), limb("armR", 8, 18, 0, 3, 12, 3, "bark", role="legA"),
    part("handL", -8, 3, 0, 4, 3, 4, "belly", parent="armL"), part("handR", 8, 3, 0, 4, 3, 4, "belly", parent="armR"),
    part("head", 0, 19, 2, 6, 6, 6, "bark", role="head", feat=("eyes", "mouth")),
    part("mane", 0, 19, -1.5, 8, 7, 2, "leaf", parent="head", off=(-4, 0, -2)),
    part("antL", -2, 25, 2, 1, 4, 1, "bark", parent="head", rot=(0, 0, 20), role="sway"),
    part("antR", 2, 25, 2, 1, 4, 1, "bark", parent="head", rot=(0, 0, -20), role="sway", phase=2.0),
])

# ---------------------------------------------------------------- LEGENDARIES (see legendaries.py)
import legendaries
legendaries.build(part, limb, species)
import legendaries2
legendaries2.build(part, limb, species)
import dragons
dragons.build(part, limb, species)
import dragons2
dragons2.build(part, limb, species)
import blackhole
blackhole.build(part, limb, species)
import forms
forms.build(part, limb, species)
import roster
roster.build(part, limb, species)

# ---------------------------------------------------------------- texture painting
FACE_SHADE = dict(top=1.12, bottom=0.68, front=1.0, back=0.80, right=0.90, left=0.90)

def shift_color(rgb, deg):
    r, g, b = [c / 255 for c in rgb]; h, l, s = colorsys.rgb_to_hls(r, g, b)
    h = (h + deg / 360.0) % 1.0; s = min(1.0, s * 1.08)
    return tuple(int(round(c * 255)) for c in colorsys.hls_to_rgb(h, l, s))

def scale(rgb, f): return tuple(max(0, min(255, int(round(c * f)))) for c in rgb)
def lum(rgb): return (0.299 * rgb[0] + 0.587 * rgb[1] + 0.114 * rgb[2]) / 255

def face_rects(u, v, w, h, d):
    return dict(top=(u + d, v, w, d), bottom=(u + d + w, v, w, d), right=(u, v + d, d, h),
                front=(u + d, v + d, w, h), left=(u + d + w, v + d, d, h), back=(u + 2 * d + w, v + d, w, h))

def paint_species(sid, spec, shiny):
    tex = spec["tex"]
    pal = {k: hexrgb(v) for k, v in spec["palette"].items()}
    if shiny:
        keep = {"eye", "white"}
        for k in list(pal):
            if k not in keep: pal[k] = shift_color(pal[k], spec["shift"])
        for k, v in spec["shiny_override"].items(): pal[k] = hexrgb(v)
    img = Image.new("RGBA", (tex, tex), (0, 0, 0, 0)); px = img.load()
    rng = random.Random(sid + ("S" if shiny else "N"))
    legendary = spec.get("legendary", False)
    for p in spec["parts"]:
        u, v = p["uv"]; w, h, d = p["box"][3:6]
        base = pal[p["col"]]
        faces = face_rects(u, v, w, h, d)
        prng = random.Random(sid + p["name"])  # noise identical for normal and shiny so shapes line up
        for fname, (x0, y0, fw, fh) in faces.items():
            for yy in range(fh):
                for xx in range(fw):
                    n = 1.0 + (prng.random() - 0.5) * 0.12
                    f = FACE_SHADE[fname] * n
                    if legendary and fname not in ("top", "bottom"): f *= 1.12 - 0.30 * (yy / max(1, fh - 1))
                    if xx in (0, fw - 1) or yy in (0, fh - 1): f *= 0.88
                    px[x0 + xx, y0 + yy] = scale(base, f) + (255,)
        feats = p["feat"]
        fx, fy, fw, fh = faces["front"]
        def put(x, y, key, face="front", mul=1.0):
            x0, y0, w0, h0 = faces[face]
            if 0 <= x < w0 and 0 <= y < h0: px[x0 + x, y0 + y] = scale(pal[key], mul) + (255,)
        for ft in feats:
            if ft == "eyes":
                eyec = pal["eye"]; big = fw >= 8; ey = max(1, int(fh * 0.35))
                ex1 = max(1, fw // 4) if not big else fw // 4
                ex2 = fw - 1 - ex1 if not big else fw - fw // 4 - 2
                for ex in (ex1, ex2):
                    for dy in range(2 if big else 1):
                        for dx in range(2 if big else 1): put(ex + dx, ey + dy, "eye")
                    if big and lum(eyec) < 0.7: px[fx + ex, fy + ey] = (255, 255, 255, 255)
            elif ft == "sleepy":
                ey = max(1, int(fh * 0.4))
                for ex in (fw // 4, fw - fw // 4 - 2):
                    put(ex, ey, "eye"); put(ex + 1, ey, "eye"); put(ex, ey + 1, "eye", mul=1.0) if fh > 5 else None
            elif ft == "cyclops":
                cx, cy = fw // 2, max(1, fh // 2 - 1)
                for dy in range(-1, 2):
                    for dx in range(-1, 2): px[fx + cx + dx, fy + cy + dy] = (245, 245, 235, 255)
                put(cx, cy, "eye")
            elif ft == "belly":
                for yy in range(int(fh * 0.5), fh - 1):
                    for xx in range(1, fw - 1): put(xx, yy, "belly", mul=1.0 + (prng.random() - 0.5) * 0.08)
                bx, by, bw, bh = faces["bottom"]
                for yy in range(bh):
                    for xx in range(bw): px[bx + xx, by + yy] = scale(pal["belly"], 0.75) + (255,)
            elif ft == "mouth":
                my = int(fh * 0.72); cx = fw // 2
                for dx in range(-1, 1 + (1 if fw % 2 else 0)): put(cx + dx, my, "eye")
            elif ft == "cheeks":
                ey = max(1, int(fh * 0.35)) + 2
                put(1, ey, "cheek"); put(fw - 2, ey, "cheek"); put(2, ey, "cheek"); put(fw - 3, ey, "cheek")
            elif ft == "spots":
                key = next(k for k in ("accent", "spot", "spore", "belly", "trim", "moss") if k in pal)
                for fname, (x0, y0, w0, h0) in faces.items():
                    for yy in range(h0):
                        for xx in range(w0):
                            if prng.random() < 0.07: px[x0 + xx, y0 + yy] = scale(pal[key], FACE_SHADE[fname]) + (255,)
            elif ft == "stripes":
                key = next(k for k in ("accent", "trim", "bolt", "belly", "cap") if k in pal)
                for fname in ("front", "back", "left", "right"):
                    x0, y0, w0, h0 = faces[fname]
                    for yy in range(h0):
                        if yy % 4 in (1, 2):
                            for xx in range(w0): px[x0 + xx, y0 + yy] = scale(pal[key], FACE_SHADE[fname]) + (255,)
            elif ft == "bands":
                key = "band" if "band" in pal else "accent"
                for fname in ("front", "back", "left", "right"):
                    x0, y0, w0, h0 = faces[fname]
                    for yy in list(range(1, 3)) + list(range(max(3, h0 - 3), h0 - 1)):
                        if yy < h0:
                            for xx in range(w0): px[x0 + xx, y0 + yy] = scale(pal[key], FACE_SHADE[fname]) + (255,)
            elif ft == "glow":
                for fname, (x0, y0, w0, h0) in faces.items():
                    for yy in range(h0):
                        for xx in range(w0):
                            if prng.random() < 0.12: px[x0 + xx, y0 + yy] = scale(pal["glow"], 1.0) + (255,)
            elif ft == "glowface":
                x0, y0, w0, h0 = faces["front"]
                for fname, (a, b, c, e) in faces.items():
                    for yy in range(e):
                        for xx in range(c):
                            edge = xx in (0, c - 1) or yy in (0, e - 1)
                            px[a + xx, b + yy] = scale(pal["glow"], (0.7 if edge else 1.0) * (1 + (prng.random() - 0.5) * 0.1)) + (255,)
            elif ft == "core":
                for fname in ("front", "back", "left", "right"):
                    x0, y0, w0, h0 = faces[fname]
                    cx, cy = w0 // 2, h0 // 2; r = max(1, min(w0, h0) // 4)
                    for yy in range(h0):
                        for xx in range(w0):
                            if abs(xx - cx) <= r and abs(yy - cy) <= r and not (fname == "front" and "eyes" in feats and yy < h0 * 0.45):
                                px[x0 + xx, y0 + yy] = scale(pal["glow"], 1.0 - 0.08 * (abs(xx - cx) + abs(yy - cy))) + (255,)
            elif ft == "veins":
                for fname in ("front", "back", "left", "right", "top"):
                    x0, y0, w0, h0 = faces[fname]
                    if w0 < 3 or h0 < 3: continue
                    for _ in range(max(1, (w0 + h0) // 8)):
                        vx, vy = prng.randrange(w0), prng.randrange(h0)
                        for _s in range(w0 + h0):
                            px[x0 + vx, y0 + vy] = scale(pal["glow"], 0.85 + prng.random() * 0.3) + (255,)
                            if prng.random() < 0.5: vx += prng.choice((-1, 1))
                            else: vy += prng.choice((-1, 1))
                            vx = max(0, min(w0 - 1, vx)); vy = max(0, min(h0 - 1, vy))
            elif ft == "runes":
                for fname in ("front", "back"):
                    x0, y0, w0, h0 = faces[fname]
                    if w0 < 5 or h0 < 7: continue
                    gx, gy = w0 // 2 - 1, h0 // 2 - 2
                    for yy in range(5):
                        for xx in range(3):
                            if prng.random() < 0.55 or xx == 1: px[x0 + gx + xx, y0 + gy + yy] = scale(pal["glow"], 1.0) + (255,)
            elif ft == "eyespot":
                for fname in ("front", "back"):
                    x0, y0, w0, h0 = faces[fname]
                    cx, cy = w0 * 0.6, h0 * 0.45; r = min(w0, h0) / 3
                    for yy in range(h0):
                        for xx in range(w0):
                            dd = ((xx - cx) ** 2 + (yy - cy) ** 2) ** 0.5
                            if dd <= r * 0.35: px[x0 + xx, y0 + yy] = scale(pal["cloak"] if "cloak" in pal else pal["eye"], 1.0) + (255,)
                            elif dd <= r * 0.7: px[x0 + xx, y0 + yy] = scale(pal["spot2"], 1.0) + (255,)
                            elif dd <= r: px[x0 + xx, y0 + yy] = scale(pal["glow"], 0.95) + (255,)
        if shiny:
            dens = 0.09 if legendary else 0.03
            for fname, (x0, y0, w0, h0) in faces.items():
                for yy in range(h0):
                    for xx in range(w0):
                        if rng.random() < dens:
                            px[x0 + xx, y0 + yy] = (255, 250, 220, 255) if rng.random() < 0.6 else (255, 255, 255, 255)
    return img

def pack(parts, tex):
    items = sorted(range(len(parts)), key=lambda i: (-(parts[i]["box"][5] + parts[i]["box"][4]), -parts[i]["box"][3]))
    x = y = row = 0
    for i in items:
        w, h, d = parts[i]["box"][3:6]; tw, th = 2 * (w + d), d + h
        if x + tw > tex: x, y, row = 0, y + row, 0
        if y + th > tex or tw > tex: raise SystemExit(f"texture overflow for part {parts[i]['name']}")
        parts[i]["uv"] = [x, y]; x += tw; row = max(row, th)
    return y + row

# ---------------------------------------------------------------- validation + preview
def read_species_java():
    s = open(os.path.join(ROOT, "src/main/java/dev/mythlings/core/Species.java")).read()
    out = {}
    for m in re.finditer(r'add\("(\w+)",\s*"([^"]+)",\s*MythType\.\w+,\s*Rarity\.(\w+),\s*\d+,\s*\d+,\s*\d+,\s*\d+,\s*([\d.]+)f,\s*([\d.]+)f', s):
        out[m.group(1)] = (m.group(2), float(m.group(4)), float(m.group(5)), m.group(3) == "LEGENDARY")
    return out

def read_forms_java():
    s = open(os.path.join(ROOT, "src/main/java/dev/mythlings/core/Form.java")).read()
    out = {}
    for m in re.finditer(r'add\("(\w+)",\s*"(\w+)",\s*FormKind\.(\w+),\s*"([^"]+)",\s*([\d.]+)f', s):
        out[m.group(1)] = (m.group(4), m.group(2), m.group(3), float(m.group(5)))
    return out

def preview(sid, spec):
    parts = spec["parts"]; S = 6
    def bounds(axis):
        xs, ys = [], []
        for p in parts:
            ox, oy, oz, w, h, d = p["box"]; ax, ay, az = p["at"]
            hx = (ax + ox, ax + ox + w) if axis == "front" else (az + oz, az + oz + d)
            xs += hx; ys += [ay + oy, ay + oy + h]
        return min(xs), max(xs), min(ys), max(ys)
    sheets = []
    for axis in ("front", "side"):
        x0, x1, y0, y1 = bounds(axis); W = int((x1 - x0 + 6) * S); Hh = int((y1 - y0 + 6) * S)
        im = Image.new("RGBA", (W, Hh), (236, 236, 240, 255)); px = im.load()
        order = sorted(parts, key=lambda p: p["at"][2] if axis == "front" else -p["at"][0])
        for p in order:
            ox, oy, oz, w, h, d = p["box"]; ax, ay, az = p["at"]
            a0, a1 = (ax + ox, ax + ox + w) if axis == "front" else (az + oz, az + oz + d)
            b0, b1 = ay + oy, ay + oy + h
            col = hexrgb(spec["palette"][p["col"]])
            for X in range(int((a0 - x0 + 3) * S), int((a1 - x0 + 3) * S)):
                for Y in range(int((y1 - b1 + 3) * S), int((y1 - b0 + 3) * S)):
                    if 0 <= X < W and 0 <= Y < Hh:
                        edge = X in (int((a0 - x0 + 3) * S), int((a1 - x0 + 3) * S) - 1) or Y in (int((y1 - b1 + 3) * S), int((y1 - b0 + 3) * S) - 1)
                        px[X, Y] = scale(col, 0.6 if edge else 1.0) + (255,)
        sheets.append(im)
    Wt = sum(i.width for i in sheets) + 10; Ht = max(i.height for i in sheets)
    out = Image.new("RGBA", (Wt, Ht), (236, 236, 240, 255)); xo = 0
    for i in sheets: out.paste(i, (xo, Ht - i.height)); xo += i.width + 10
    return out

def item_textures():
    """16x16 inventory icons for the transformation items."""
    from PIL import ImageDraw
    out = {}
    # Mega Core: faceted prism with an orbiting ring
    im = Image.new("RGBA", (16, 16), (0, 0, 0, 0)); px = im.load()
    cols = [(255, 120, 200), (200, 120, 255), (120, 200, 255), (120, 255, 220)]
    for y in range(2, 15):
        half = (y - 2) if y <= 8 else (14 - y)
        for x in range(8 - half, 8 + half):
            t = (x - (8 - half)) / max(1, 2 * half - 1)
            base = cols[min(3, int(t * 4))]; sh = 1.15 - 0.5 * abs(y - 6) / 7
            px[x, y] = tuple(min(255, int(c * sh)) for c in base) + (255,)
    for y in range(2, 15):
        half = (y - 2) if y <= 8 else (14 - y)
        for x in (8 - half - 1, 8 + half):
            if 0 <= x < 16 and half > 0: px[x, y] = (60, 30, 90, 255)
    px[8, 1] = (60, 30, 90, 255)
    for x, y in ((1, 8), (2, 9), (3, 10), (4, 10), (11, 10), (12, 10), (13, 9), (14, 8), (13, 7), (12, 6), (3, 6), (2, 7)):
        px[x, y] = (255, 230, 150, 255)
    for x, y in ((6, 5), (7, 4), (9, 7), (5, 7)): px[x, y] = (255, 255, 255, 255)
    out["mega_core"] = im
    # MAX Crystal: tall jagged crystal in a fiery glow
    im = Image.new("RGBA", (16, 16), (0, 0, 0, 0)); px = im.load()
    for y in range(1, 15):
        w = 1 + (y if y < 7 else 14 - y) // 2
        for x in range(8 - w, 8 + w):
            t = y / 14.0
            c = (int(255 - 60 * t), int(80 + 120 * (1 - t)), int(40 + 30 * t))
            if x >= 8: c = tuple(int(v * 0.8) for v in c)
            px[x, y] = c + (255,)
    for x, y in ((3, 10), (2, 11), (4, 12), (12, 9), (13, 10), (11, 12)): px[x, y] = (255, 160, 60, 255)
    for x, y in ((7, 3), (7, 4), (6, 6), (8, 8)): px[x, y] = (255, 240, 200, 255)
    for y in range(1, 15):
        w = 1 + (y if y < 7 else 14 - y) // 2
        for x in (8 - w - 1, 8 + w):
            if 0 <= x < 16: px[x, y] = (70, 20, 10, 255)
    out["max_crystal"] = im
    return out

def write_items(lang):
    os.makedirs(f"{RES}/textures/item", exist_ok=True); os.makedirs(f"{RES}/items", exist_ok=True); os.makedirs(f"{RES}/models/item", exist_ok=True)
    rdir = os.path.join(ROOT, "src/main/resources/data/mythlings/recipe"); os.makedirs(rdir, exist_ok=True)
    for name, im in item_textures().items():
        im.save(f"{RES}/textures/item/{name}.png")
        json.dump({"model": {"type": "minecraft:model", "model": f"mythlings:item/{name}"}}, open(f"{RES}/items/{name}.json", "w"))
        json.dump({"parent": "minecraft:item/generated", "textures": {"layer0": f"mythlings:item/{name}"}}, open(f"{RES}/models/item/{name}.json", "w"))
    # Recipes for mega_core / max_crystal now live in tools/materials.py (they are gated by Mythlite). Run that script AFTER this one.
    lang["item.mythlings.mega_core"] = "Mega Core"; lang["item.mythlings.max_crystal"] = "MAX Crystal"

def main():
    java = read_species_java(); fjava = read_forms_java()
    problems = []
    os.makedirs(f"{RES}/mythling_models", exist_ok=True); os.makedirs(f"{RES}/textures/entity", exist_ok=True); os.makedirs(PREVIEW, exist_ok=True)
    # All variants of one species share ONE model layer, so their texture sizes must match.
    for fid, (_, base, _, _) in fjava.items():
        if fid in SPECIES and base in SPECIES:
            size = max(SPECIES[fid]["tex"], SPECIES[base]["tex"]); SPECIES[fid]["tex"] = SPECIES[base]["tex"] = size
    for sid, spec in SPECIES.items():
        if sid in java: want_h = java[sid][2]; spec["legendary"] = java[sid][3]
        elif sid in fjava:
            _, base, _, scale = fjava[sid]
            if base not in java: problems.append(f"{sid}: base {base} missing"); continue
            want_h = java[base][2] * scale; spec["legendary"] = True   # forms get the rich painting treatment
        else: problems.append(f"{sid}: not in Species.java or Form.java"); continue
        names = [p["name"] for p in spec["parts"]]
        if len(set(names)) != len(names): problems.append(f"{sid}: duplicate part names")
        seen = set()
        for p in spec["parts"]:
            if p["parent"] and p["parent"] not in seen: problems.append(f"{sid}: {p['name']} parent {p['parent']} not defined earlier")
            seen.add(p["name"])
            if any(not float(n).is_integer() for n in p["box"][3:]): problems.append(f"{sid}:{p['name']} non-integer size")
            if p["col"] not in spec["palette"]: problems.append(f"{sid}:{p['name']} unknown colour {p['col']}")
        top = max(p["at"][1] + p["box"][1] + p["box"][4] for p in spec["parts"])
        want = want_h * 16; tol = max(3.0, want * 0.15)
        if abs(top - want) > tol: problems.append(f"{sid}: model height {top}px vs hitbox {want:.1f}px (tol {tol:.1f})")
        used = pack(spec["parts"], spec["tex"])
        for shiny in (False, True):
            paint_species(sid, spec, shiny).save(f"{RES}/textures/entity/{sid}{'_shiny' if shiny else ''}.png")
        out = dict(texW=spec["tex"], texH=spec["tex"], parts=[dict(name=p["name"], parent=p["parent"], role=p["role"], at=p["at"],
                   box=[float(b) if i < 3 else int(b) for i, b in enumerate(p["box"])], rot=p["rot"], uv=p["uv"], phase=p["phase"]) for p in spec["parts"]])
        json.dump(out, open(f"{RES}/mythling_models/{sid}.json", "w"), indent=1)
        preview(sid, spec).save(f"{PREVIEW}/{sid}.png")
        print(f"{sid:16s} parts={len(spec['parts']):2d} tex={spec['tex']} used_rows={used}px top={top:.0f}px (target {want:.0f})")
    missing = [s for s in list(java) + list(fjava) if s not in SPECIES]
    if missing: problems.append(f"entries without a model: {missing}")
    langp = f"{RES}/lang/en_us.json"; lang = json.load(open(langp))
    for sid, (name, _, _, _) in java.items(): lang.setdefault(f"entity.mythlings.{sid}", name)
    for fid, (name, _, _, _) in fjava.items(): lang[f"form.mythlings.{fid}"] = name
    write_items(lang)
    json.dump(lang, open(langp, "w"), indent=2); open(langp, "a").write("\n")
    if problems:
        print("\nPROBLEMS:"); [print(" -", p) for p in problems]; sys.exit(1)
    print(f"\nOK: {len(java)} species + {len(fjava)} forms, {len(SPECIES) * 2} textures, 2 items")

if __name__ == "__main__": main()
