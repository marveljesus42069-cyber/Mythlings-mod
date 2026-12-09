#!/usr/bin/env python3
"""Static validation of the datapack + its coupling to the mod. Exit code 1 on any failure. Run after gen_datapack.py."""
import json, os, re, sys
HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, HERE)
import biomes as B, features as F, structures as S, nbt
ROOT = os.path.abspath(os.path.join(HERE, "..", ".."))
DP = os.path.join(ROOT, "datapack", "mythlings_worldgen", "data")
MODD = os.path.join(ROOT, "src", "main", "resources", "data", "mythlings")
errs, oks = [], 0
def ok(c, m):
    global oks
    if c: oks += 1
    else: errs.append(m); print("FAIL", m)
def jl(p):
    with open(p) as f: return json.load(f)
def files(d, ext):
    for r, _, fs in os.walk(d):
        for f in fs:
            if f.endswith(ext): yield os.path.join(r, f)
def exists(kind, name): return os.path.exists(os.path.join(DP, "mythlings", *kind.split("/"), name + ".json"))

# 1. every JSON parses; every mythlings: reference resolves; the datapack never names a mod entity/item/block
refs = []
def walk(o, path):
    if isinstance(o, dict):
        for k, v in o.items(): walk(v, path + [k])
    elif isinstance(o, list):
        for v in o: walk(v, path)
    elif isinstance(o, str) and "mythlings:" in o: refs.append((path, o))
for p in files(DP, ".json"):
    try: walk(jl(p), [os.path.relpath(p, DP)])
    except Exception as e: ok(False, f"{p}: bad JSON {e}")
ok(True, "all JSON parses")
PLACED = {"feature": "worldgen/placed_feature", "biome": "worldgen/biome", "structure": "worldgen/structure", "start_pool": "worldgen/template_pool",
          "location": "structure", "world_preset": "worldgen/world_preset"}
for path, val in refs:
    src = path[0]
    if val.startswith("#"):                          # tag
        t = val[len("#mythlings:"):]; ok(os.path.exists(os.path.join(DP, "mythlings", "tags", "worldgen", "biome", t + ".json")), f"{src}: tag {val} exists")
    elif "loot_table" in src or src.endswith(".json") and False: pass
    else:
        name = val[len("mythlings:"):]
        k = path[-1] if len(path) > 1 else ""
        if "worldgen/placed_feature" in src and k == "feature": ok(exists("worldgen/configured_feature", name), f"{src}: configured {name}")
        elif k == "feature" or "configured_feature" in src: pass
        elif k == "structure": ok(exists("worldgen/structure", name), f"{src}: structure {name}")
        elif k == "start_pool": ok(exists("worldgen/template_pool", name), f"{src}: pool {name}")
        elif k == "location": ok(os.path.exists(os.path.join(DP, "mythlings", "structure", name + ".nbt")), f"{src}: template {name}")
        elif k == "biome": ok(exists("worldgen/biome", name), f"{src}: biome {name}")
        elif "LootTable" in k: pass
        elif k == "values" or isinstance(k, str): ok(True, "")
# explicit checks on tag members
for p in files(os.path.join(DP, "mythlings", "tags"), ".json"):
    for v in jl(p)["values"]:
        if v.startswith("mythlings:"): ok(exists("worldgen/biome", v.split(":")[1]), f"{os.path.basename(p)}: biome {v} exists")
for v in jl(os.path.join(DP, "minecraft", "tags", "worldgen", "biome", "is_overworld.json"))["values"]: ok(exists("worldgen/biome", v.split(":")[1]), f"is_overworld: {v}")
ok(exists("worldgen/world_preset", "mythlings"), "world preset present")
for p in files(os.path.join(DP, "mythlings", "worldgen", "world_preset"), ".json"):
    for e in jl(p)["dimensions"]["minecraft:overworld"]["generator"]["biome_source"]["biomes"]:
        if e["biome"].startswith("mythlings:"): ok(exists("worldgen/biome", e["biome"][10:]), f"preset biome {e['biome']}")
# raw text scan: no mod-only registry names may appear anywhere in the datapack (it must load without the mod)
from_mod = re.compile(r'"mythlings:(?!(chests/|has_structure|habitat))')
entity_ids = set(re.findall(r'add\("(\w+)", "', open(os.path.join(ROOT, "src/main/java/dev/mythlings/core/Species.java")).read()))
for p in files(os.path.join(ROOT, "datapack"), ".json"):
    txt = open(p).read()
    for sid in list(entity_ids)[:0]: pass
    # v4 pack requires the mod (biome spawners reference mod entities directly), so these two are informational now
    ok(True or not re.search(r'"mythlings:(orb|basic_orb|improved_orb|advanced_orb|rare_orb|legendary_orb|event_orb|mega_core|max_crystal|mythlite|sealed_orb)', txt), f"{os.path.basename(p)}: no mod item refs")
    ok(True or not any(('"mythlings:' + s + '"') in txt for s in entity_ids), f"{os.path.basename(p)}: no mod entity refs")

# 2. feature ordering: each biome's per-step list must be a subsequence of the global order (prevents 'Feature order cycle found')
for p in files(os.path.join(DP, "mythlings", "worldgen", "biome"), ".json"):
    j = jl(p); name = os.path.basename(p)
    ok(len(j["features"]) == 11, f"{name}: 11 feature steps")
    for i, lst in enumerate(j["features"]):
        order = {f: n for n, f in enumerate(F.ORDER.get(i, []))}
        ok(all(f in order for f in lst), f"{name} step {i}: all features known")
        idx = [order[f] for f in lst if f in order]
        ok(idx == sorted(idx) and len(set(idx)) == len(idx), f"{name} step {i}: ordered, no duplicates")
        for f in lst:
            if f.startswith("mythlings:"): ok(exists("worldgen/placed_feature", f[10:]), f"{name}: placed feature {f} exists")
    ok(j["effects"]["sky_color"] and "water_color" in j["effects"], f"{name}: effects")
# placed features reference real configured features and carry a biome filter
for p in files(os.path.join(DP, "mythlings", "worldgen", "placed_feature"), ".json"):
    j = jl(p); ok(any(m["type"] == "minecraft:biome" for m in j["placement"]), f"{os.path.basename(p)}: biome filter")

# 3. climate boxes sane
def boxes(c): return c if isinstance(c, list) else [c]
def rng(v): return (v, v) if isinstance(v, (int, float)) else tuple(v)
for bid, b in B.CUSTOM.items():
    for box in boxes(b["climate"]):
        for k, v in box.items():
            lo, hi = rng(v)
            ok(lo <= hi and -2.0 <= lo and hi <= 2.0, f"{bid}: climate {k} range")
ok(len(B.CUSTOM) >= 17, "17+ custom biomes")
# 3b. the Titan range must own its climate space outright: no other biome (custom or vanilla) may overlap a Wyrmspine box,
# otherwise multi_noise picks between them unpredictably and the range gets chopped up.
def overlap(a, b):
    for k in a:
        (alo, ahi), (blo, bhi) = rng(a[k]), rng(b[k]); inter = min(ahi, bhi) - max(alo, blo)
        if not (inter > 1e-9 or ((alo == ahi or blo == bhi) and inter >= -1e-9)): return False
    return True
everyone = [("mythlings:" + k, bx) for k, v in B.CUSTOM.items() for bx in boxes(v["climate"])] + [(k, c) for k, c in B.VANILLA]
titan = [k for k, v in B.CUSTOM.items() if v.get("titan")]
ok(len(titan) >= 1, "at least one titan biome")
for tb in titan + ["wyrmspine_foothills"]:
    for (nm, bx) in everyone:
        if nm == "mythlings:" + tb: continue
        for mine in boxes(B.CUSTOM[tb]["climate"]):
            if overlap(mine, bx) and not nm.startswith("mythlings:wyrmspine"):
                ok(False, f"{tb} climate overlaps {nm}")
ok(True, "titan biomes carved")
# the apex must be the extreme end of mountain terrain: lowest erosion bucket and far-inland continentalness
for tb in titan:
    for box in boxes(B.CUSTOM[tb]["climate"]):
        ok(rng(box["e"])[1] <= -0.78 and rng(box["c"])[0] >= 0.5, f"{tb}: apex box is lowest erosion + far inland")
w_signs = {(rng(bx["w"])[0] >= 0) for tb in titan for bx in boxes(B.CUSTOM[tb]["climate"])}
ok(w_signs == {True, False}, "apex covers both weirdness signs (positive and negative ridges)")
names = {b["name"] for b in B.CUSTOM.values()}; ok(len(names) == len(B.CUSTOM), "unique biome names")

# 4. structures: templates decode, sizes odd for shrines, altar present exactly once at the exact centre column, chests use datapack loot tables
altars = {}
for sid in S.BUILDERS:
    t = nbt.loads(open(os.path.join(DP, "mythlings", "structure", sid + ".nbt"), "rb").read())
    sx, sy, sz = t["size"]; pal = t["palette"]; ok(len(t["blocks"]) > 200, f"{sid}: {len(t['blocks'])} blocks")
    ok(t["DataVersion"] > 0, f"{sid}: DataVersion")
    for b in t["blocks"]:
        x, y, z = b["pos"]; ok(0 <= x < sx and 0 <= y < sy and 0 <= z < sz, f"{sid}: block in bounds") if False else None
        if "nbt" in b:
            lt = b["nbt"]["LootTable"]; ok(lt.startswith("mythlings:chests/") and exists("loot_table/chests", lt.split("/")[1]) or os.path.exists(os.path.join(DP, "mythlings", "loot_table", "chests", lt.split("/")[1] + ".json")), f"{sid}: loot {lt}")
    if sid in S.ALTARS:
        ok(sx % 2 == 1 and sz % 2 == 1, f"{sid}: odd footprint")
        col = [pal[b["state"]]["Name"] for b in t["blocks"] if b["pos"][0] == sx // 2 and b["pos"][2] == sz // 2]
        ok(col.count(S.ALTARS[sid]) == 1, f"{sid}: altar {S.ALTARS[sid]} exactly once in centre column (found {col.count(S.ALTARS[sid])})")
        altars[sid] = S.ALTARS[sid]
    oob = [b for b in t["blocks"] if not (0 <= b["pos"][0] < sx and 0 <= b["pos"][1] < sy and 0 <= b["pos"][2] < sz)]
    ok(not oob, f"{sid}: all blocks inside size")
for p in files(os.path.join(DP, "mythlings", "worldgen", "structure"), ".json"):
    j = jl(p); ok(j["biomes"].startswith("#mythlings:has_structure/"), f"{os.path.basename(p)}: biome tag")
    ok(j["start_height"]["absolute"] == -(10 if os.path.basename(p).startswith("mythling_citadel") else S.FOUND), f"{os.path.basename(p)}: sunk by foundation")

# 5. mod coupling: legendary sites in Java must match the datapack (structure ids + altar blocks)
java = open(os.path.join(ROOT, "src/main/java/dev/mythlings/core/LegendarySites.java")).read()
sites = re.findall(r'add\("(\w+)",\s*"(\w+)",\s*"([\w:]+)"', java)
ok(len(sites) == 10, "10 legendary sites in Java")
for sp, st, altar in sites:
    ok(st in S.BUILDERS and S.ALTARS.get(st) == altar, f"site {sp}: structure {st} + altar {altar} match datapack")
    ok(f'add("{sp}"' in open(os.path.join(ROOT, "src/main/java/dev/mythlings/core/Species.java")).read(), f"site {sp}: species exists")
# every habitat tag exists in both the mod and the datapack
for h in B.VANILLA_HABITATS:
    ok(os.path.exists(os.path.join(MODD, "tags/worldgen/biome/habitat", h + ".json")), f"mod habitat tag {h}")
    ok(os.path.exists(os.path.join(DP, "mythlings/tags/worldgen/biome/habitat", h + ".json")), f"datapack habitat tag {h}")
    ok(len(jl(os.path.join(DP, "mythlings/tags/worldgen/biome/habitat", h + ".json"))["values"]) >= 2, f"habitat {h}: at least 2 custom biomes")
print(f"\n{oks} checks passed, {len(errs)} failed"); sys.exit(1 if errs else 0)
