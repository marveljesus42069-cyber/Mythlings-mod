#!/usr/bin/env python3
"""Writes the 13 session-10 structures (templates, pools, structures, structure sets, biome tags) into datapack/mythlings_worldgen.
Does NOT touch anything else (gen_datapack.py must not be re-run). Safe to re-run. Usage: python3 tools/datapack/gen_structures2.py [extra_pack_dir ...]"""
import json, os, sys
HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, HERE)
import nbt, grid
import structures2 as S2

ROOT = os.path.dirname(os.path.dirname(HERE))
PACK = os.path.join(ROOT, "datapack", "mythlings_worldgen")
OUT = [PACK] + sys.argv[1:]

def rd(pack, *p): return os.path.join(pack, "data", "mythlings", *p)
def w(path, obj):
    os.makedirs(os.path.dirname(path), exist_ok=True); json.dump(obj, open(path, "w"), indent=1)

grid.DATA_VERSION = nbt.loads(open(rd(PACK, "structure", "mythling_town.nbt"), "rb").read())["DataVersion"]   # same version as the existing templates

TAGS = {  # new has_structure biome tags (vanilla + Mythlings biomes)
    "forestish": ["minecraft:forest", "minecraft:flower_forest", "minecraft:birch_forest", "minecraft:old_growth_birch_forest", "minecraft:taiga", "minecraft:old_growth_pine_taiga", "minecraft:dark_forest", "minecraft:meadow", "minecraft:cherry_grove", "mythlings:mossbell_hollow", "mythlings:lullabloom_meadow"],
    "wilds": ["minecraft:plains", "minecraft:sunflower_plains", "minecraft:savanna", "minecraft:forest", "minecraft:taiga", "minecraft:meadow", "minecraft:snowy_plains", "minecraft:birch_forest", "mythlings:plushfold_downs"],
    "arid": ["minecraft:desert", "minecraft:badlands", "minecraft:eroded_badlands", "minecraft:wooded_badlands", "minecraft:savanna_plateau", "minecraft:windswept_savanna", "mythlings:emberlee_barrens"],
    "peaks": ["minecraft:windswept_hills", "minecraft:windswept_forest", "minecraft:stony_peaks", "minecraft:jagged_peaks", "minecraft:frozen_peaks", "minecraft:meadow", "mythlings:cragwhistle_peaks", "mythlings:stormcrown_plateau", "mythlings:rimeglass_reach", "mythlings:tinkerwaste"],
    "coast": ["minecraft:beach", "minecraft:snowy_beach", "minecraft:stony_shore", "minecraft:river", "mythlings:saltmurmur_shoals"],
    "quiet": ["minecraft:swamp", "minecraft:mangrove_swamp", "minecraft:dark_forest", "minecraft:taiga", "minecraft:old_growth_spruce_taiga", "minecraft:snowy_taiga", "mythlings:hushwood", "mythlings:glimmerfen"],
}
PLACE = {  # id -> (biome tag, spacing, separation, salt)
    "archive_ruins": ("ruins", 30, 13, 1401), "battle_arena": ("wilds", 34, 15, 1402), "hermit_hut": ("quiet", 26, 11, 1403), "ranger_station": ("forestish", 24, 10, 1404),
    "fossil_quarry": ("arid", 26, 11, 1405), "star_observatory": ("peaks", 30, 13, 1406), "fishers_pier": ("coast", 22, 9, 1407), "poacher_camp": ("forestish", 30, 13, 1408),
    "nursery_garden": ("sanctuary", 28, 12, 1409), "memorial_grove": ("quiet", 30, 13, 1410), "caravan_camp": ("wilds", 26, 11, 1411), "prospector_dig": ("peaks", 26, 11, 1412),
    "wanderers_inn": ("wilds", 22, 9, 1413),
}

for pack in OUT:
    for t, mem in TAGS.items(): w(os.path.join(pack, "data", "mythlings", "tags", "worldgen", "biome", "has_structure", t + ".json"), {"replace": False, "values": sorted(mem)})
    for sid, build in S2.BUILDERS.items():
        tag, spread, sep, salt = PLACE[sid]
        os.makedirs(rd(pack, "structure"), exist_ok=True); gg = build()
        for k, v in list(gg.cells.items()):   # FLIPSTAIRS: these builders used `facing` as the low side; Minecraft means the full-block side
            if "_stairs[facing=" in v:
                for a, b in (("north", "south"), ("south", "north"), ("east", "west"), ("west", "east")):
                    if "facing=" + a + "," in v or v.endswith("facing=" + a + "]"): gg.cells[k] = v.replace("facing=" + a, "facing=@" + b, 1); break
                gg.cells[k] = gg.cells[k].replace("@", "")
        gg.save(rd(pack, "structure", sid + ".nbt"))
        w(rd(pack, "worldgen", "template_pool", sid + ".json"), {"fallback": "minecraft:empty", "elements": [
            {"weight": 1, "element": {"element_type": "minecraft:single_pool_element", "location": "mythlings:" + sid, "processors": "minecraft:empty", "projection": "rigid"}}]})
        w(rd(pack, "worldgen", "structure", sid + ".json"), {"type": "minecraft:jigsaw", "biomes": "#mythlings:has_structure/" + tag, "step": "surface_structures", "spawn_overrides": {},
            "terrain_adaptation": "beard_thin", "start_pool": "mythlings:" + sid, "size": 1, "start_height": {"absolute": -S2.FOUND},
            "project_start_to_heightmap": "WORLD_SURFACE_WG", "max_distance_from_center": 30, "use_expansion_hack": False})
        w(rd(pack, "worldgen", "structure_set", sid + ".json"), {"structures": [{"structure": "mythlings:" + sid, "weight": 1}],
            "placement": {"type": "minecraft:random_spread", "spacing": spread, "separation": sep, "salt": salt}})
    mc = os.path.join(pack, "pack.mcmeta")
    if os.path.exists(mc):
        m = json.load(open(mc)); m["pack"]["description"] = "Mythlings world generation: 17 biomes, 35 structures (town, shrines, arena, archive, inn, caravan and more), the Titan range. Needs a NEW world."
        json.dump(m, open(mc, "w"), indent=2)
print("wrote", len(S2.BUILDERS), "structures to", ", ".join(OUT))
