#!/usr/bin/env python3
"""Session 11: writes 100 new structures + the Citadel castle (templates, pools, structures, structure sets, biome tags), the castle loot tables (into the MOD's
resources, because they hand out Mythlings items), and the one-time upgrade of the 35 older structures (bonus loot pool in the chest tables, ~15% more frequent).
Safe to re-run (the upgrades are marker-guarded). Usage: python3 tools/datapack/gen_structures3.py [extra_pack_dir ...]"""
import json, os, sys
HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, HERE)
import nbt, grid
import structures3 as S3, castle as C

ROOT = os.path.dirname(os.path.dirname(HERE))
PACK = os.path.join(ROOT, "datapack", "mythlings_worldgen")
MODLOOT = os.path.join(ROOT, "src", "main", "resources", "data", "mythlings", "loot_table", "chests")
OUT = [PACK] + sys.argv[1:]
def rd(pack, *p): return os.path.join(pack, "data", "mythlings", *p)
def w(path, obj):
    os.makedirs(os.path.dirname(path), exist_ok=True); json.dump(obj, open(path, "w"), indent=1)
grid.DATA_VERSION = nbt.loads(open(rd(PACK, "structure", "mythling_town.nbt"), "rb").read())["DataVersion"]

TAGS = {
    "cold": ["minecraft:snowy_plains", "minecraft:snowy_taiga", "minecraft:snowy_slopes", "minecraft:grove", "minecraft:ice_spikes", "minecraft:frozen_river", "minecraft:snowy_beach", "minecraft:frozen_peaks"],
    "castle_lands": ["minecraft:plains", "minecraft:sunflower_plains", "minecraft:meadow", "minecraft:forest", "minecraft:birch_forest", "minecraft:flower_forest", "minecraft:taiga", "minecraft:savanna"],
}

def item(name, weight, lo=1, hi=1):
    e = {"type": "minecraft:item", "name": name, "weight": weight}
    if hi > 1 or lo > 1: e["functions"] = [{"function": "minecraft:set_count", "count": {"type": "minecraft:uniform", "min": lo, "max": hi}}]
    return e
def table(*pools):
    return {"type": "minecraft:chest", "pools": [{"rolls": {"type": "minecraft:uniform", "min": lo, "max": hi}, "entries": ents} for (lo, hi, ents) in pools]}
M = lambda n: "mythlings:" + n
CASTLE_LOOT = {   # good, never game-breaking: no Relics, Mega Cores or MAX Crystals; Mythlite and essence are a few per chest at most
    "hall": table((3, 5, [item("minecraft:gold_ingot", 12, 2, 6), item("minecraft:emerald", 10, 2, 5), item("minecraft:iron_ingot", 12, 3, 8), item("minecraft:golden_apple", 4),
                         item("minecraft:experience_bottle", 8, 2, 6), item("minecraft:ender_pearl", 5, 1, 3), item("minecraft:diamond", 4, 1, 2), item(M("sealed_orb"), 6, 1, 3),
                         item(M("raw_mythlite"), 4, 1, 2), item("minecraft:cooked_beef", 8, 4, 10), item("minecraft:name_tag", 3)])),
    "armory": table((2, 4, [item("minecraft:iron_sword", 8), item("minecraft:iron_chestplate", 6), item("minecraft:iron_helmet", 6), item("minecraft:iron_leggings", 6), item("minecraft:iron_boots", 6),
                          item("minecraft:bow", 6), item("minecraft:arrow", 10, 8, 24), item("minecraft:shield", 5), item("minecraft:diamond_sword", 2), item("minecraft:diamond_chestplate", 1),
                          item("minecraft:diamond_helmet", 1), item("minecraft:crossbow", 3), item("minecraft:iron_axe", 5)])),
    "library": table((3, 5, [item("minecraft:book", 12, 2, 5), item("minecraft:paper", 10, 4, 12), item("minecraft:lapis_lazuli", 10, 3, 9), item("minecraft:experience_bottle", 10, 2, 6),
                           item("minecraft:name_tag", 5), item(M("rare_evolution_stone"), 3), item("minecraft:ender_pearl", 4, 1, 2), item("minecraft:glass_bottle", 6, 2, 5)])),
    "stable": table((3, 6, [item("minecraft:hay_block", 10, 2, 6), item("minecraft:carrot", 10, 4, 12), item("minecraft:golden_carrot", 8, 2, 6), item("minecraft:bread", 10, 4, 10),
                          item("minecraft:apple", 8, 3, 8), item("minecraft:saddle", 4), item("minecraft:lead", 6, 1, 3), item("minecraft:iron_horse_armor", 3), item("minecraft:golden_horse_armor", 2),
                          item("minecraft:diamond_horse_armor", 1), item("minecraft:name_tag", 3)])),
    "treasury": table((4, 6, [item("minecraft:gold_ingot", 14, 4, 12), item("minecraft:emerald", 12, 3, 8), item("minecraft:diamond", 8, 1, 4), item(M("mythlite_ingot"), 6, 1, 3),
                             item(M("raw_mythlite"), 8, 2, 5), item(M("legendary_essence"), 2), item(M("rare_evolution_stone"), 4), item(M("sealed_orb"), 8, 2, 5), item("minecraft:golden_apple", 5, 1, 2),
                             item("minecraft:enchanted_golden_apple", 1), item("minecraft:netherite_scrap", 1), item("minecraft:experience_bottle", 10, 3, 8)])),
    "dungeon": table((3, 5, [item("minecraft:bone", 12, 2, 8), item("minecraft:rotten_flesh", 10, 3, 9), item("minecraft:iron_ingot", 8, 2, 5), item("minecraft:gold_nugget", 8, 3, 9), item("minecraft:string", 8, 2, 6),
                            item("minecraft:arrow", 8, 4, 14), item("minecraft:diamond", 2), item(M("raw_mythlite"), 3, 1, 2), item("minecraft:experience_bottle", 6, 1, 3), item("minecraft:ender_pearl", 3)])),
    "tower": table((2, 4, [item("minecraft:arrow", 12, 8, 24), item("minecraft:spyglass", 3), item("minecraft:ender_pearl", 5, 1, 2), item("minecraft:golden_apple", 3), item("minecraft:emerald", 8, 1, 4),
                          item("minecraft:iron_ingot", 10, 2, 6), item("minecraft:iron_helmet", 4), item("minecraft:bow", 4), item(M("sealed_orb"), 5, 1, 2), item("minecraft:cooked_porkchop", 8, 3, 8)])),
}
BONUS = (1, 2, [item("minecraft:emerald", 10, 1, 4), item("minecraft:golden_apple", 3), item("minecraft:ender_pearl", 4, 1, 2), item("minecraft:experience_bottle", 8, 1, 3), item("minecraft:diamond", 2),
                item("minecraft:lapis_lazuli", 8, 2, 6), item("minecraft:name_tag", 4), item("minecraft:iron_ingot", 8, 2, 5)])

def place(pack, sid, build, tag, spacing, sep, salt, size=1, maxd=30, adapt="beard_thin"):
    os.makedirs(rd(pack, "structure"), exist_ok=True); build.save(rd(pack, "structure", sid + ".nbt"))
    w(rd(pack, "worldgen", "template_pool", sid + ".json"), {"fallback": "minecraft:empty", "elements": [
        {"weight": 1, "element": {"element_type": "minecraft:single_pool_element", "location": "mythlings:" + sid, "processors": "minecraft:empty", "projection": "rigid"}}]})
    w(rd(pack, "worldgen", "structure", sid + ".json"), {"type": "minecraft:jigsaw", "biomes": "#mythlings:has_structure/" + tag, "step": "surface_structures", "spawn_overrides": {},
        "terrain_adaptation": adapt, "start_pool": "mythlings:" + sid, "size": 1, "start_height": {"absolute": -(C.Y if sid == "mythling_citadel" else S3.FOUND)},
        "project_start_to_heightmap": "WORLD_SURFACE_WG", "max_distance_from_center": maxd, "use_expansion_hack": False})
    w(rd(pack, "worldgen", "structure_set", sid + ".json"), {"structures": [{"structure": "mythlings:" + sid, "weight": 1}],
        "placement": {"type": "minecraft:random_spread", "spacing": spacing, "separation": sep, "salt": salt}})

small = S3.build_all(); cg = C.castle()
for name, t in CASTLE_LOOT.items(): w(os.path.join(MODLOOT, "castle_" + name + ".json"), t)
for pack in OUT:
    for t, mem in TAGS.items(): w(os.path.join(pack, "data", "mythlings", "tags", "worldgen", "biome", "has_structure", t + ".json"), {"replace": False, "values": sorted(mem)})
    for sid, (g, tag, sp, se, salt) in small.items(): place(pack, sid, g, tag, sp, se, salt)
    place(pack, "mythling_citadel", cg, "castle_lands", 72, 30, 2999, maxd=80, adapt="beard_box")
    marker = os.path.join(pack, ".upgraded35")
    if not os.path.exists(marker):
        for f in os.listdir(rd(pack, "loot_table", "chests")):                                     # bonus pool on the ordinary chests (vaults keep their own tables)
            if f.startswith("vault_") or not f.endswith(".json"): continue
            p = rd(pack, "loot_table", "chests", f); j = json.load(open(p))
            j["pools"].append({"rolls": {"type": "minecraft:uniform", "min": BONUS[0], "max": BONUS[1]}, "entries": BONUS[2]}); w(p, j)
        new_ids = set(small) | {"mythling_citadel"}
        for f in os.listdir(rd(pack, "worldgen", "structure_set")):                                # the 35 older structures: ~15% more frequent
            if f[:-5] in new_ids: continue
            p = rd(pack, "worldgen", "structure_set", f); j = json.load(open(p)); pl = j["placement"]
            if pl.get("type") == "minecraft:random_spread":
                pl["spacing"] = max(8, int(pl["spacing"] * 0.85)); pl["separation"] = max(4, min(int(pl["separation"] * 0.85), pl["spacing"] - 2)); w(p, j)
        open(marker, "w").write("done\n")
    mc = os.path.join(pack, "pack.mcmeta")
    if os.path.exists(mc):
        m = json.load(open(mc)); m["pack"]["description"] = "Mythlings world generation: 17 biomes, 136 structures (town, shrines, arena, 100 ruins, towers and camps, and the Citadel castle), the Titan range. Needs a NEW world."
        json.dump(m, open(mc, "w"), indent=2)
print("wrote", len(small), "small structures + the Citadel to", ", ".join(OUT))
