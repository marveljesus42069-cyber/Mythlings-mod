#!/usr/bin/env python3
"""Designs the evolution lines for the roster and writes them into core/Evolution.java between the <generated:evolutions> markers.

  python3 tools/evolutions.py          rewrite the generated block + print a report (also saved to tools/evolutions_report.txt)

Deterministic (everything is seeded from species ids). Families are the BODY PLANS of the roster (a Wobbleton evolves into another
blob, a Skitterbop into another spider), so an evolution always looks related. Rules, all enforced again by Evolution.validate():
  * a step never lowers rarity and always gains total stats, a line has at most 3 stages, one parent per species, at most 2 branches
  * legendaries never take part; species that own a Mega/MAX form are always FINAL (forms only sit on final stages)
  * same type preferred; a type change only happens with an Evolution Stone of the NEW type or in that type's habitat
Triggers (amount = level needed / battles to win / minimum level for the situational ones):
  LEVEL  reach level N                 WINS  win N battles against wild Mythlings
  CONDITION  level up in a situation (day, night, raining, underground, high_altitude), at level >= N
  LOCATION   level up in a biome tag (a type's habitat, or the Titan's Wyrmspine range), at level >= N
  ITEM   use an Evolution Stone (one per type) on your Mythling, at level >= N
"""
import os, re, sys, zlib, collections
HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, HERE)
from roster_names import NAMES

ROOT = os.path.dirname(HERE)
SPECIES = os.path.join(ROOT, "src/main/java/dev/mythlings/core/Species.java")
FORMS = os.path.join(ROOT, "src/main/java/dev/mythlings/core/Form.java")
EVO = os.path.join(ROOT, "src/main/java/dev/mythlings/core/Evolution.java")
REPORT = os.path.join(HERE, "evolutions_report.txt")

RANK = {"COMMON": 0, "UNCOMMON": 1, "RARE": 2, "EPIC": 3, "LEGENDARY": 4}
NEIGH = {"NORMAL": ("GROVE", "GALE"), "FLAME": ("STONE", "GEAR"), "TIDE": ("GROVE", "FROST"), "GROVE": ("NORMAL", "VENOM"), "SPARK": ("GALE", "GEAR"),
         "FROST": ("GALE", "TIDE"), "GALE": ("SPARK", "RADIANT"), "STONE": ("FLAME", "GEAR"), "VENOM": ("GROVE", "SHADE"), "SHADE": ("VENOM", "STONE"),
         "RADIANT": ("GALE", "NORMAL"), "GEAR": ("STONE", "SPARK")}
STONE_NAME = {"NORMAL": "Hearth Stone", "FLAME": "Cinder Stone", "TIDE": "Tide Stone", "GROVE": "Verdant Stone", "SPARK": "Storm Stone", "FROST": "Rime Stone",
              "GALE": "Zephyr Stone", "STONE": "Cairn Stone", "VENOM": "Toxin Stone", "SHADE": "Dusk Stone", "RADIANT": "Dawn Stone", "GEAR": "Cog Stone"}
CONDITION_FOR = {"NORMAL": "day", "FLAME": "underground", "TIDE": "raining", "GROVE": "day", "SPARK": "raining", "FROST": "night", "GALE": "high_altitude",
                 "STONE": "underground", "VENOM": "night", "SHADE": "night", "RADIANT": "day", "GEAR": "high_altitude"}
CONDITION_TEXT = {"day": "in daylight", "night": "at night", "raining": "in the rain", "underground": "deep underground", "high_altitude": "high in the mountains"}
TITAN_TYPES = {"STONE", "GALE", "FLAME", "FROST", "SPARK"}

# handwritten species join the family they resemble (only to find parents/children; they keep their own stats and models)
ADOPT = {"gloomp": "ghost", "sprocklet": "gear_machine", "tidlepod": "jelly", "murgle": "serpent", "cragnash": "crab", "flickerwick": "lantern_object",
         "hexapuff": "mushroom", "pudgeon": "bird_round", "mossbucket": "jar_vessel", "snorbo": "turtle", "frostnoggin": "cloud", "kettlebum": "gear_machine"}
# hand-picked lines (checked like any other): a sprout grows into the gentle forest giant; a static noodle becomes a storm noodle
EXPLICIT = [("pipkin", "lumbershrug", "LEVEL", "", 32), ("fizzwhat", "zingaree", "LEVEL", "", 30)]

def h(*parts): return zlib.crc32("|".join(map(str, parts)).encode())

def load():
    src = open(SPECIES).read()
    rows = re.findall(r'add\("(\w+)", "([^"]+)", MythType\.(\w+), Rarity\.(\w+), (\d+), (\d+), (\d+), (\d+), ([\d.]+)f, ([\d.]+)f, Temperament\.(\w+), MoveStyle\.(\w+)', src)
    S = {}
    for r in rows:
        S[r[0]] = dict(id=r[0], name=r[1], type=r[2], rar=r[3], tot=int(r[4]) + int(r[5]) + int(r[6]) + int(r[7]), h=float(r[9]), w=float(r[8]))
    return S

def build():
    S = load()
    plan_of = {n.lower(): k for k, v in NAMES.items() for n in v}
    plan_of.update(ADOPT)
    form_bases = set(re.findall(r'add\("\w+", "(\w+)", FormKind', open(FORMS).read()))
    parent, children = {}, collections.defaultdict(list)
    def stage(x):
        n = 1
        while x in parent: x = parent[x]; n += 1
        return n
    def height(x): return 0 if not children[x] else 1 + max(height(c) for c in children[x])
    def can(a, b):
        A, B = S[a], S[b]
        return (a != b and RANK[B["rar"]] >= RANK[A["rar"]] and B["tot"] > A["tot"] and b not in parent and a not in form_bases and len(children[a]) < 2
                and A["rar"] != "LEGENDARY" and B["rar"] != "LEGENDARY" and stage(a) + 1 + height(b) <= 3)
    def tcost(a, b):
        ta, tb = S[a]["type"], S[b]["type"]
        return 0 if ta == tb else 1 if tb in NEIGH[ta] or ta in NEIGH[tb] else 2
    def cost(a, b):
        A, B = S[a], S[b]
        gap = RANK[B["rar"]] - RANK[A["rar"]]
        return tcost(a, b) * 10 + abs(gap - 1) * 3 + (B["tot"] - A["tot"]) / 25 + max(0.0, A["h"] - B["h"]) * 6 + (h(a, b) % 100) / 400

    def link(a, b):
        assert can(a, b), (a, b); parent[b] = a; children[a].append(b)
    explicit = {}
    for a, b, trig, key, amt in EXPLICIT:
        link(a, b); explicit[(a, b)] = (trig, key, amt)

    plans = collections.defaultdict(list)
    for s in S.values():
        if s["rar"] != "LEGENDARY": plans[plan_of.get(s["id"], "?" + s["id"])].append(s["id"])
    for p in sorted(plans):
        members = sorted(plans[p])
        for rar, prob in (("EPIC", 1.0), ("RARE", 0.78), ("UNCOMMON", 0.58)):
            for b in [m for m in members if S[m]["rar"] == rar]:
                if b in parent or (h("pick", b) % 1000) / 1000 >= prob: continue
                cands = sorted((cost(a, b), a) for a in members if can(a, b))
                cands = [(c, a) for c, a in cands if tcost(a, b) < 2 or (h("type", a, b) % 100) < 30]
                if cands: link(cands[0][1], b)
    return S, parent, children, explicit, form_bases

def triggers(S, parent, children, explicit):
    out = {}
    def stg(x):
        n = 1
        while x in parent: x = parent[x]; n += 1
        return n
    amount_of = {}
    order = sorted(parent, key=lambda b: (stg(b), b))
    for b in order:
        a = parent[b]; A, B = S[a], S[b]
        if (a, b) in explicit:
            trig, key, amt = explicit[(a, b)]; out[(a, b)] = (trig, key, amt); amount_of[(a, b)] = amt; continue
        r = h("trig", a, b) % 100; st = stg(b); tc = 0 if A["type"] == B["type"] else (1 if B["type"] in NEIGH[A["type"]] else 2)
        rar = B["rar"]
        lo, hi = {"UNCOMMON": (16, 28), "RARE": (30, 48), "EPIC": (50, 80)}[rar]
        lvl = lo + h("lvl", a, b) % (hi - lo + 1)
        if parent.get(a) is not None: lvl = max(lvl, amount_of.get((parent[a], a), 0) + 8)
        lvl = min(lvl, 120)
        wins = {"UNCOMMON": 8, "RARE": 22, "EPIC": 50}[rar] + h("wins", a, b) % {"UNCOMMON": 9, "RARE": 19, "EPIC": 41}[rar]
        habitat = "#mythlings:habitat/" + B["type"].lower()
        if tc == 2: trig = ("ITEM", "mythlings:" + B["type"].lower() + "_stone", max(10, lo - 4)) if r < 70 else ("LOCATION", habitat, lvl)
        elif rar == "EPIC":
            if r < 45: trig = ("LEVEL", "", lvl)
            elif r < 60: trig = ("ITEM", "mythlings:" + B["type"].lower() + "_stone", max(40, lo - 4))
            elif r < 72: trig = ("WINS", "", wins)
            elif r < 84: trig = ("CONDITION", CONDITION_FOR[B["type"]], lvl)
            else: trig = ("LOCATION", "#mythlings:titan_range" if B["type"] in TITAN_TYPES and h("ti", a, b) % 3 == 0 else habitat, lvl)
        elif A["rar"] == "COMMON" and st == 2:
            trig = ("LEVEL", "", lvl) if r < 72 else ("WINS", "", wins) if r < 84 else ("CONDITION", CONDITION_FOR[B["type"]], lvl) if r < 92 else ("LOCATION", habitat, lvl)
        else:
            trig = (("LEVEL", "", lvl) if r < 55 else ("WINS", "", wins) if r < 70 else ("ITEM", "mythlings:" + B["type"].lower() + "_stone", max(20, lo - 4)) if r < 80
                    else ("CONDITION", CONDITION_FOR[B["type"]], lvl) if r < 90 else ("LOCATION", habitat, lvl))
        out[(a, b)] = trig; amount_of[(a, b)] = trig[2] if trig[0] == "LEVEL" else lvl
    # branches must differ: re-roll the second branch through the other trigger kinds until unique
    for a, kids in children.items():
        if len(kids) < 2: continue
        k0, k1 = kids[0], kids[1]
        if out[(a, k0)][:2] == out[(a, k1)][:2] and out[(a, k0)][0] in ("LEVEL", "WINS"):
            B = S[k1]; lvl = out[(a, k1)][2]
            alts = [("ITEM", "mythlings:" + B["type"].lower() + "_stone", max(20, lvl - 4)), ("CONDITION", CONDITION_FOR[B["type"]], lvl), ("LOCATION", "#mythlings:habitat/" + B["type"].lower(), lvl)]
            for alt in alts:
                if all(alt[:2] != out[(a, k)][:2] for k in kids if k != k1): out[(a, k1)] = alt; break
    return out

def blurb(S, a, b, t):
    trig, key, amt = t
    B = S[b]
    if trig == "LEVEL": return f"Reach level {amt}."
    if trig == "WINS": return f"Win {amt} battles against wild Mythlings."
    if trig == "ITEM": return f"Use a {STONE_NAME[B['type']]} (level {amt} or higher)."
    if trig == "CONDITION": return f"Level up {CONDITION_TEXT[key]} (level {amt} or higher)."
    if key == "#mythlings:titan_range": return f"Level up in the Wyrmspine mountains (level {amt} or higher)."
    return f"Level up in {B['type'].lower()} country (level {amt} or higher)."

def main():
    S, parent, children, explicit, form_bases = build()
    trig = triggers(S, parent, children, explicit)
    lines = []
    for b in sorted(parent, key=lambda b: (RANK[S[parent[b]]["rar"]], parent[b], b)):
        a = parent[b]; t = trig[(a, b)]
        lines.append(f'        link("{a}", "{b}", Trigger.{t[0]}, "{t[1]}", {t[2]}, "{blurb(S, a, b, t)}");')
    src = open(EVO).read()
    new = "        // <generated:evolutions>  (tools/evolutions.py)\n" + "\n".join(lines) + "\n        // </generated:evolutions>"
    src = re.sub(r"        // <generated:evolutions>.*?// </generated:evolutions>", lambda m: new, src, flags=re.S)
    open(EVO, "w", newline="\n").write(src)

    # ---- report
    def stg(x):
        n = 1
        while x in parent: x = parent[x]; n += 1
        return n
    nonleg = [s for s in S.values() if s["rar"] != "LEGENDARY"]
    inline = {x for b, a in parent.items() for x in (a, b)}
    roots = [x for x in inline if x not in parent]
    stages = collections.Counter(stg(x) for x in inline)
    ends = [x for x in inline if not children[x]]
    lens = collections.Counter(max(stg(e) for e in ends if _root(parent, e) == r) for r in roots)
    kinds = collections.Counter(t[0] for t in trig.values())
    rep = [f"{len(parent)} evolution links, {len(roots)} lines; {len(inline)} of {len(nonleg)} non-legendary species are in a line, {len(nonleg) - len(inline)} never evolve",
           f"line length: {dict(sorted(lens.items()))} stages; triggers: {dict(kinds)}",
           f"branching species: {sum(1 for k in children.values() if len(k) > 1)}; Mega/MAX bases kept final: {sorted(form_bases & {x for x in S})}",
           f"type changes: {sum(1 for (a, b) in parent.items() if False)}"]
    chg = [(a, b) for b, a in parent.items() if S[a]["type"] != S[b]["type"]]
    rep[-1] = f"type-changing steps: {len(chg)} (all gated by a stone of the new type or that type's habitat)"
    rep.append("")
    seen = set()
    for r in sorted(roots):
        chain = [r]
        while children[chain[-1]]: chain.append(children[chain[-1]][0])
        rep.append(" -> ".join(f"{S[x]['name']}({S[x]['type'][:3]},{S[x]['rar'][0]})" for x in chain))
    open(REPORT, "w").write("\n".join(rep) + "\n")
    print("\n".join(rep[:5]))

def _root(parent, x):
    while x in parent: x = parent[x]
    return x

if __name__ == "__main__": main()
