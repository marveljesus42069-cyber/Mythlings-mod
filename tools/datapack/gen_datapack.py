#!/usr/bin/env python3
"""Generates the Mythlings world-generation datapack (../../datapack/mythlings_worldgen) and the mod-side habitat tags.
Run from anywhere:  python3 tools/datapack/gen_datapack.py   (then validate.py)   Output is deterministic."""
import json, os, shutil, sys
HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, HERE)
import biomes as B, features as F, structures as S
from nbt import dumps

ROOT = os.path.abspath(os.path.join(HERE, "..", ".."))
PACK = os.path.join(ROOT, "datapack", "mythlings_worldgen")
DATA = os.path.join(PACK, "data")
MOD_DATA = os.path.join(ROOT, "src", "main", "resources", "data", "mythlings")
PACK_FORMAT = 94      # PLACEHOLDER (1.21.11). tools/set_versions.py rewrites it from the 26.2 jar's version.json.

def w(path, obj):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "w", newline="\n") as f: json.dump(obj, f, indent=1, sort_keys=False); f.write("\n")
def rd(*p): return os.path.join(DATA, "mythlings", *p)

STANDARD_ORES = [o for o in F.ORE_STEP if o != "minecraft:ore_emerald"]
CARVERS = ["minecraft:cave", "minecraft:cave_extra_underground", "minecraft:canyon"]
MONSTERS = [{"type": e, "weight": wt, "minCount": a, "maxCount": b} for e, wt, a, b in
            (("minecraft:spider", 100, 4, 4), ("minecraft:zombie", 95, 4, 4), ("minecraft:skeleton", 100, 4, 4), ("minecraft:creeper", 100, 4, 4), ("minecraft:enderman", 10, 1, 4))]

def biome_json(bid, b):
    steps = [[] for _ in range(11)]
    add = lambda f: steps[F.STEP_OF[f]].append(f)
    if not b.get("cave"):
        steps[6] += STANDARD_ORES
    else:
        steps[6] += STANDARD_ORES
    for v in b["veg"]: add(v) if v != "minecraft:ore_emerald" else steps[6].append(v)
    for c in b["custom"] + ([b["boulder"]] if b.get("boulder") else []) + b.get("underground", []):
        add("mythlings:" + c)
    if b.get("snow"): steps[10].append("minecraft:freeze_top_layer")
    steps[8] += ["minecraft:spring_water", "minecraft:spring_lava"]
    for i, lst in enumerate(steps):                       # one global order per step -> no feature-cycle crash
        order = {f: n for n, f in enumerate(F.ORDER.get(i, []))}
        for f in lst: assert f in order, (bid, i, f)
        steps[i] = sorted(dict.fromkeys(lst), key=lambda f: order[f])
    spawners = {k: [] for k in ("monster", "creature", "ambient", "axolotls", "underground_water_creature", "water_creature", "water_ambient", "misc")}
    for cat, ent, wt, a, c in b["mobs"]: spawners[cat].append({"type": ent, "weight": wt, "minCount": a, "maxCount": c})
    if not b.get("cave") or bid == "sunken_choir": spawners["monster"] = MONSTERS
    eff = {"sky_color": B.rgb(b["sky"]), "fog_color": B.rgb(b["fog"]), "water_color": B.rgb(b["water"]), "water_fog_color": B.rgb(b["water_fog"]),
           "grass_color": B.rgb(b["grass"]), "foliage_color": B.rgb(b["foliage"])}
    if b.get("particle"): eff["particle"] = {"options": {"type": b["particle"][0]}, "probability": b["particle"][1]}
    if b.get("cave"): eff["mood_sound"] = {"sound": "minecraft:ambient.cave", "tick_delay": 6000, "block_search_extent": 8, "offset": 2.0}
    j = {"has_precipitation": b.get("precip", True), "temperature": b["t"], "downfall": b["rain"], "effects": eff,
         "carvers": CARVERS, "features": steps, "spawners": spawners, "spawn_costs": {}, "creature_spawn_probability": 0.35}
    if b.get("snow"): j["temperature"] = -0.4; j["has_precipitation"] = True
    return j

def climate_json(c):
    def rng(v): return v if isinstance(v, (int, float)) else list(v)
    return {"temperature": rng(c["t"]), "humidity": rng(c["h"]), "continentalness": rng(c["c"]), "erosion": rng(c["e"]),
            "weirdness": rng(c["w"]), "depth": rng(c["d"]), "offset": 0.0}

def main():
    if os.path.isdir(PACK): shutil.rmtree(PACK)
    for d in [os.path.join(MOD_DATA, "tags", "worldgen", "biome", "habitat")]:
        if os.path.isdir(d): shutil.rmtree(d)
    w(os.path.join(PACK, "pack.mcmeta"), {"pack": {"pack_format": PACK_FORMAT, "description": "Mythlings world generation: 17 biomes, 22 structures (incl. the Mythling town), legendary shrines, the Titan range. Needs a NEW world."}})

    # ---- features ----
    for fid, (step, conf, place) in F.FEATURES.items():
        w(rd("worldgen", "configured_feature", fid + ".json"), conf)
        w(rd("worldgen", "placed_feature", fid + ".json"), {"feature": "mythlings:" + fid, "placement": place})

    # ---- biomes ----
    for bid, b in B.CUSTOM.items(): w(rd("worldgen", "biome", bid + ".json"), biome_json(bid, b))

    # ---- structures ----
    # biome tag per structure (datapack-only tags, never read by the mod)
    SET_BIOMES = {  # structure id -> (biome ids tagged, spread, separation, salt)
        "mossbell_ruins": ("ruins", 22, 10, 1101), "tinker_lab": ("tinker", 26, 12, 1102), "lullabloom_sanctuary": ("sanctuary", 24, 11, 1103),
        "hushwood_temple": ("temple", 28, 12, 1104), "monolith": ("monolith", 18, 8, 1105), "wyrm_ribcage": ("ribcage", 14, 5, 1106),
        "wishing_well": ("sanctuary", 20, 9, 1201), "trainer_camp": ("ruins", 24, 10, 1202), "lookout_tower": ("monolith", 22, 10, 1203),
        "crystal_grotto": ("temple", 26, 11, 1204), "scrap_workshop": ("tinker", 26, 12, 1205),
        "mythling_town": ("town", 18, 8, 1301),
        "shrine_dawnspire": ("shrine_dawnspire", 14, 6, 2101), "shrine_moonless": ("moonless", 30, 14, 2102), "shrine_cairn": ("cairn", 30, 14, 2103),
        "shrine_choir": ("choir", 30, 14, 2104), "shrine_spiral": ("spiral", 30, 14, 2105), "shrine_henge": ("henge", 30, 14, 2106), "shrine_forge": ("forge", 30, 14, 2107),
        "shrine_greenheart": ("greenheart", 30, 14, 2108), "shrine_clockwork": ("clockwork", 30, 14, 2109), "shrine_stinger": ("stinger", 30, 14, 2110),
    }
    extra_tag_members = {   # legendary shrines: which custom biomes (+ a few vanilla) may host them
        "moonless": ["hushwood"], "cairn": ["cragwhistle_peaks", "plushfold_downs"], "choir": ["stormcrown_plateau"], "forge": ["emberlee_barrens"],
        "henge": ["rimeglass_reach"], "shrine_dawnspire": ["dawnspire_isles"],
        "greenheart": ["mossbell_hollow", "glimmerfen"], "clockwork": ["tinkerwaste"], "stinger": ["nettlewild_basin"],
        "spiral": [],   # underwater: vanilla deep oceans
    }
    tags = {}
    for bid, b in B.CUSTOM.items():
        for s in b.get("sets", []): tags.setdefault(s, []).append("mythlings:" + bid)
    for t, mem in extra_tag_members.items(): tags.setdefault(t, []).extend("mythlings:" + m for m in mem)
    tags["town"] = ["minecraft:plains", "minecraft:sunflower_plains", "minecraft:meadow", "minecraft:forest", "minecraft:flower_forest", "minecraft:birch_forest", "minecraft:taiga",
                    "minecraft:savanna", "minecraft:snowy_plains", "minecraft:cherry_grove", "mythlings:lullabloom_meadow", "mythlings:plushfold_downs"]
    tags["spiral"] = ["minecraft:deep_ocean", "minecraft:deep_cold_ocean", "minecraft:deep_lukewarm_ocean", "minecraft:deep_frozen_ocean"]
    for t, mem in tags.items():
        w(rd("tags", "worldgen", "biome", "has_structure", t + ".json"), {"replace": False, "values": sorted(dict.fromkeys(mem))})

    for sid, build in S.BUILDERS.items():
        g = build(); os.makedirs(rd("structure"), exist_ok=True); g.save(rd("structure", sid + ".nbt"))
        tag, spread, sep, salt = SET_BIOMES[sid]
        ocean = sid == "shrine_spiral"
        w(rd("worldgen", "template_pool", sid + ".json"), {"fallback": "minecraft:empty", "elements": [
            {"weight": 1, "element": {"element_type": "minecraft:single_pool_element", "location": "mythlings:" + sid, "processors": "minecraft:empty", "projection": "rigid"}}]})
        w(rd("worldgen", "structure", sid + ".json"), {
            "type": "minecraft:jigsaw", "biomes": "#mythlings:has_structure/" + tag, "step": "surface_structures", "spawn_overrides": {},
            "terrain_adaptation": "beard_thin", "start_pool": "mythlings:" + sid, "size": 1, "start_height": {"absolute": -S.FOUND},
            "project_start_to_heightmap": "OCEAN_FLOOR_WG" if ocean else "WORLD_SURFACE_WG", "max_distance_from_center": 30,
            "use_expansion_hack": False})
        w(rd("worldgen", "structure_set", sid + ".json"), {"structures": [{"structure": "mythlings:" + sid, "weight": 1}],
            "placement": {"type": "minecraft:random_spread", "spacing": spread, "separation": sep, "salt": salt}})

    # ---- loot (vanilla items only: the mod adds orbs to these tables through a loot event, so the datapack never names mod items) ----
    def pool(rolls, entries): return {"rolls": {"type": "minecraft:uniform", "min": rolls[0], "max": rolls[1]}, "entries": [
        {"type": "minecraft:item", "name": n, "weight": wt, "functions": [{"function": "minecraft:set_count", "count": {"type": "minecraft:uniform", "min": a, "max": c}}]} for n, wt, a, c in entries]}
    loot = {
     "ruins": [pool((3, 6), [("minecraft:gold_nugget", 10, 2, 8), ("minecraft:iron_nugget", 10, 3, 9), ("minecraft:amethyst_shard", 6, 1, 4), ("minecraft:book", 5, 1, 2), ("minecraft:glow_berries", 8, 2, 6), ("minecraft:ender_pearl", 2, 1, 1), ("minecraft:diamond", 1, 1, 1)])],
     "lab": [pool((3, 7), [("minecraft:redstone", 10, 3, 9), ("minecraft:copper_ingot", 9, 2, 8), ("minecraft:iron_ingot", 8, 1, 4), ("minecraft:glass_bottle", 6, 1, 3), ("minecraft:experience_bottle", 3, 1, 2), ("minecraft:echo_shard", 1, 1, 1), ("minecraft:name_tag", 3, 1, 1), ("minecraft:diamond", 2, 1, 1)])],
     "sanctuary": [pool((3, 6), [("minecraft:sweet_berries", 10, 3, 8), ("minecraft:honey_bottle", 6, 1, 2), ("minecraft:cookie", 8, 2, 8), ("minecraft:golden_carrot", 4, 1, 3), ("minecraft:pink_petals", 6, 2, 6), ("minecraft:golden_apple", 1, 1, 1)])],
     "wyrm": [pool((4, 8), [("minecraft:bone_block", 10, 2, 8), ("minecraft:blaze_powder", 8, 2, 6), ("minecraft:obsidian", 7, 2, 6), ("minecraft:gold_ingot", 8, 2, 6), ("minecraft:diamond", 4, 1, 3), ("minecraft:echo_shard", 3, 1, 2), ("minecraft:netherite_scrap", 2, 1, 2), ("minecraft:dragon_breath", 2, 1, 1), ("minecraft:enchanted_golden_apple", 1, 1, 1)])],
     "temple": [pool((4, 8), [("minecraft:gold_ingot", 9, 1, 4), ("minecraft:amethyst_shard", 7, 2, 6), ("minecraft:echo_shard", 3, 1, 2), ("minecraft:emerald", 5, 1, 4), ("minecraft:ender_pearl", 4, 1, 2), ("minecraft:experience_bottle", 4, 1, 3), ("minecraft:diamond", 3, 1, 2), ("minecraft:enchanted_golden_apple", 1, 1, 1)])],
    }
    for sid, sp in S.VAULTS.items():   # one vault table per shrine: vanilla loot here, the mod adds the next legendary's sigil
        loot["vault_" + sp] = [pool((2, 4), [("minecraft:diamond", 6, 1, 3), ("minecraft:echo_shard", 4, 1, 2), ("minecraft:gold_ingot", 8, 3, 8), ("minecraft:experience_bottle", 6, 2, 5), ("minecraft:amethyst_shard", 8, 4, 10), ("minecraft:enchanted_golden_apple", 1, 1, 1)])]
    for k, pools in loot.items(): w(rd("loot_table", "chests", k + ".json"), {"type": "minecraft:chest", "pools": pools})

    # ---- tags: overworld + Mythling habitats ----
    cust = ["mythlings:" + b for b in B.CUSTOM]
    w(os.path.join(DATA, "minecraft", "tags", "worldgen", "biome", "is_overworld.json"), {"replace": False, "values": cust})
    w(os.path.join(DATA, "minecraft", "tags", "worldgen", "world_preset", "normal.json"), {"replace": False, "values": ["mythlings:mythlings"]})
    habitat_custom = {t: [] for t in B.VANILLA_HABITATS}
    for bid, b in B.CUSTOM.items():
        for h in b["habitat"]: habitat_custom[h].append("mythlings:" + bid)
    for h, mem in habitat_custom.items():
        w(rd("tags", "worldgen", "biome", "habitat", h + ".json"), {"replace": False, "values": mem})
        w(os.path.join(MOD_DATA, "tags", "worldgen", "biome", "habitat", h + ".json"), {"replace": False, "values": ["minecraft:" + v for v in B.VANILLA_HABITATS[h]]})
    w(rd("tags", "worldgen", "biome", "habitat", "mythlings_biomes.json"), {"replace": False, "values": cust})
    # titan_range: where the mod may put the Titan's eyrie. Datapack adds the Wyrmspine apex, the mod adds vanilla peaks (so the mod works alone).
    w(rd("tags", "worldgen", "biome", "titan_range.json"), {"replace": False, "values": ["mythlings:" + b for b, d in B.CUSTOM.items() if d.get("titan")]})
    w(os.path.join(MOD_DATA, "tags", "worldgen", "biome", "titan_range.json"), {"replace": False, "values": ["minecraft:jagged_peaks", "minecraft:stony_peaks", "minecraft:frozen_peaks"]})
    w(os.path.join(MOD_DATA, "tags", "worldgen", "biome", "habitat", "mythlings_biomes.json"), {"replace": False, "values": []})

    # ---- world preset: vanilla terrain noise, Mythlings biome layout ----
    entries = []
    for bid, b in B.CUSTOM.items():                       # a biome may own several climate boxes (the Wyrmspine apex has one per weirdness sign)
        for box in (b["climate"] if isinstance(b["climate"], list) else [b["climate"]]):
            entries.append({"biome": "mythlings:" + bid, "parameters": climate_json(box)})
    entries += [{"biome": bid, "parameters": climate_json(c)} for bid, c in B.VANILLA]
    w(rd("worldgen", "world_preset", "mythlings.json"), {"dimensions": {
        "minecraft:overworld": {"type": "minecraft:overworld", "generator": {"type": "minecraft:noise", "settings": "minecraft:overworld",
                                "biome_source": {"type": "minecraft:multi_noise", "biomes": entries}}},
        "minecraft:the_nether": {"type": "minecraft:the_nether", "generator": {"type": "minecraft:noise", "settings": "minecraft:nether",
                                "biome_source": {"type": "minecraft:multi_noise", "preset": "minecraft:nether"}}},
        "minecraft:the_end": {"type": "minecraft:the_end", "generator": {"type": "minecraft:noise", "settings": "minecraft:end",
                                "biome_source": {"type": "minecraft:the_end"}}}}})
    print("datapack written:", PACK)

if __name__ == "__main__": main()
