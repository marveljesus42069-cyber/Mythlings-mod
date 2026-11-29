"""Custom configured/placed features (vanilla blocks only - a datapack cannot add blocks) + the global feature ordering.
Biome feature lists must be consistent subsequences of ONE global order per generation step, or the game crashes with
'Feature order cycle found'. validate.py enforces that using ORDER below."""

def st(name, **props):
    if "[" in name:                                   # "minecraft:sweet_berry_bush[age=3]"
        name, rest = name[:-1].split("[", 1)
        props = {**dict(p.split("=") for p in rest.split(",")), **props}
    d = {"Name": name if ":" in name else "minecraft:" + name}
    if props: d["Properties"] = {k: str(v).lower() if isinstance(v, bool) else str(v) for k, v in props.items()}
    return d
def provider(blocks):
    if isinstance(blocks, str): return {"type": "minecraft:simple_state_provider", "state": st(blocks)}
    return {"type": "minecraft:weighted_state_provider", "entries": [{"data": st(b), "weight": w} for b, w in blocks]}
AIR = {"type": "minecraft:block_predicate_filter", "predicate": {"type": "minecraft:matching_blocks", "blocks": "minecraft:air"}}

def patch(blocks, tries, spread=6):
    return {"type": "minecraft:random_patch", "config": {"tries": tries, "xz_spread": spread, "y_spread": 3,
            "feature": {"feature": {"type": "minecraft:simple_block", "config": {"to_place": provider(blocks)}}, "placement": [AIR]}}}

def tree(trunk, leaves, kind="blob", h=(4, 2, 1), radius=2):
    base_h, ra, rb = h
    if kind == "fancy":
        return {"type": "minecraft:tree", "config": {"dirt_provider": provider("dirt"), "trunk_provider": provider(trunk), "foliage_provider": provider(leaves),
                "trunk_placer": {"type": "minecraft:fancy_trunk_placer", "base_height": base_h, "height_rand_a": ra, "height_rand_b": rb},
                "foliage_placer": {"type": "minecraft:fancy_foliage_placer", "radius": radius, "offset": 4, "height": 4},
                "minimum_size": {"type": "minecraft:two_layers_feature_size", "limit": 0, "lower_size": 0, "upper_size": 0, "min_clipped_height": 4},
                "ignore_vines": True, "decorators": []}}
    return {"type": "minecraft:tree", "config": {"dirt_provider": provider("dirt"), "trunk_provider": provider(trunk), "foliage_provider": provider(leaves),
            "trunk_placer": {"type": "minecraft:straight_trunk_placer", "base_height": base_h, "height_rand_a": ra, "height_rand_b": rb},
            "foliage_placer": {"type": "minecraft:blob_foliage_placer", "radius": radius, "offset": 0, "height": 3},
            "minimum_size": {"type": "minecraft:two_layers_feature_size", "limit": 1, "lower_size": 0, "upper_size": 1},
            "ignore_vines": True, "decorators": []}}

def rock(block): return {"type": "minecraft:forest_rock", "config": {"state": st(block)}}
def ore(block, size, target="minecraft:stone_ore_replaceables", discard=0.0):
    return {"type": "minecraft:ore", "config": {"size": size, "discard_chance_on_air_exposure": discard,
            "targets": [{"target": {"predicate_type": "minecraft:tag_match", "tag": target}, "state": st(block)}]}}

# ---- placement helpers ----
def biome(): return {"type": "minecraft:biome"}
def surf(): return [{"type": "minecraft:in_square"}, {"type": "minecraft:heightmap", "heightmap": "WORLD_SURFACE_WG"}, biome()]
def p_patch(rarity=None, count=None): return ([{"type": "minecraft:rarity_filter", "chance": rarity}] if rarity else []) + ([{"type": "minecraft:count", "count": count}] if count else []) + surf()
def p_tree(count, sapling):
    return [{"type": "minecraft:count", "count": count}, {"type": "minecraft:in_square"}, {"type": "minecraft:surface_water_depth_filter", "max_water_depth": 0},
            {"type": "minecraft:heightmap", "heightmap": "OCEAN_FLOOR"},
            {"type": "minecraft:block_predicate_filter", "predicate": {"type": "minecraft:would_survive", "state": st(sapling, stage=0)}}, biome()]
def p_rock(rarity): return [{"type": "minecraft:rarity_filter", "chance": rarity}] + surf()
def p_ore(count, lo, hi): return [{"type": "minecraft:count", "count": count}, {"type": "minecraft:in_square"},
    {"type": "minecraft:height_range", "height": {"type": "minecraft:uniform", "min_inclusive": {"absolute": lo}, "max_inclusive": {"absolute": hi}}}, biome()]

# id -> (step, configured, placement)   steps: 2 local_modifications, 6 underground_ores, 9 vegetal_decoration
FEATURES = {
 # Lullabloom Meadow
 "blossom_tree":    (9, tree("cherry_log", [("cherry_leaves", 5), ("oak_leaves", 1)], "blob", (4, 2, 1), 3), p_tree(1, "cherry_sapling")),
 "lullabloom_flowers": (9, patch([("pink_tulip", 3), ("oxeye_daisy", 2), ("azure_bluet", 2), ("cornflower", 1), ("pink_petals", 3)], 72), p_patch(count=2)),
 "dandy_clover":    (9, patch([("short_grass", 6), ("dandelion", 1), ("fern", 1)], 40), p_patch(count=3)),
 "clover_puff_patch": (9, patch([("short_grass", 8), ("white_tulip", 1), ("oxeye_daisy", 2)], 48), p_patch(count=2)),
 # Mossbell Hollow
 "mossbell_oak":    (9, tree("oak_log", [("azalea_leaves", 3), ("flowering_azalea_leaves", 1)], "fancy", (3, 11, 0), 2), p_tree(3, "oak_sapling")),
 "moss_carpet_patch": (9, patch([("moss_carpet", 1)], 96, 7), p_patch(count=2)),
 "mossbell_mushrooms": (9, patch([("brown_mushroom", 1), ("red_mushroom", 1)], 28), p_patch(rarity=3)),
 "mossy_boulder":   (2, rock("mossy_cobblestone"), p_rock(3)),
 # Hushwood
 "hush_oak":        (9, tree("dark_oak_log", "dark_oak_leaves", "fancy", (5, 12, 0), 2), p_tree(4, "dark_oak_sapling")),
 "night_blooms":    (9, patch([("blue_orchid", 2), ("lily_of_the_valley", 3), ("fern", 4)], 40), p_patch(count=2)),
 # Glimmerfen
 "lantern_mangrove": (9, tree("mangrove_log", [("moss_block", 5), ("shroomlight", 1)], "blob", (5, 2, 1), 2), p_tree(3, "mangrove_propagule")),
 "glimmer_lilies":  (9, patch([("lily_pad", 1)], 48, 7), p_patch(count=2)),
 "froglight_boulder": (2, rock("ochre_froglight"), p_rock(9)),
 # Nettlewild Basin
 "nettle_jungle":   (9, tree("jungle_log", "jungle_leaves", "fancy", (6, 12, 0), 2), p_tree(5, "jungle_sapling")),
 "nettle_bloom":    (9, patch([("sweet_berry_bush[age=3]", 3), ("fern", 4), ("red_mushroom", 1)], 48), p_patch(count=2)),
 "toadstool_boulder": (2, rock("mud"), p_rock(4)),
 # Tinkerwaste
 "scrap_pylon":     (9, tree("exposed_cut_copper", [("copper_grate", 3), ("iron_bars", 1)], "blob", (6, 3, 2), 1), p_tree(1, "oak_sapling")),
 "rust_weeds":      (9, patch([("dead_bush", 5), ("short_grass", 2)], 24), p_patch(count=2)),
 "scrap_rock":      (2, rock("raw_copper_block"), p_rock(5)),
 # Emberlee Barrens
 "cinder_tree":     (9, tree("crimson_stem", "nether_wart_block", "fancy", (4, 9, 0), 2), p_tree(1, "oak_sapling")),
 "slag_rock":       (2, rock("blackstone"), p_rock(3)),
 "magma_pocket":    (6, ore("magma_block", 33, discard=0.0), p_ore(6, 0, 48)),
 # Rimeglass Reach
 "glass_pine":      (9, tree("packed_ice", "blue_ice", "blob", (6, 3, 2), 2), p_tree(2, "spruce_sapling")),
 "rime_boulder":    (2, rock("packed_ice"), p_rock(4)),
 "rime_ice_vein":   (6, ore("packed_ice", 28), p_ore(8, -16, 80)),
 # Stormcrown Plateau
 "conductor_tree":  (9, tree("warped_stem", "warped_wart_block", "fancy", (5, 8, 0), 2), p_tree(1, "oak_sapling")),
 "storm_rock":      (2, rock("copper_block"), p_rock(8)),
 "storm_allium":    (9, patch([("allium", 3), ("short_grass", 4)], 32), p_patch(count=2)),
 # Cragwhistle Peaks
 "crag_pine":       (9, tree("spruce_log", "spruce_leaves", "blob", (7, 4, 3), 2), p_tree(1, "spruce_sapling")),
 "crag_boulder":    (2, rock("stone"), p_rock(2)),
 # Saltmurmur Shoals
 "driftwood_pile":  (2, rock("stripped_oak_wood"), p_rock(6)),
 "sea_oats":        (9, patch([("short_grass", 5), ("dead_bush", 1)], 32), p_patch(count=2)),
 # Dawnspire Isles
 "dawn_tree":       (9, tree("birch_log", "oak_leaves", "blob", (5, 3, 1), 3), p_tree(2, "birch_sapling")),
 "dawn_blooms":     (9, patch([("dandelion", 4), ("oxeye_daisy", 2), ("allium", 1)], 48), p_patch(count=2)),
 # Wyrmspine Range / Foothills (the Titan's mountains)
 "wyrm_boulder":    (2, rock("smooth_basalt"), p_rock(3)),
 "wyrm_bone_spur":  (2, rock("bone_block"), p_rock(14)),
 "wyrm_basalt_vein": (6, ore("smooth_basalt", 40), p_ore(12, 40, 256)),
 "wyrm_ember_vein": (6, ore("magma_block", 18, discard=0.5), p_ore(3, 40, 200)),
 "foothill_heather": (9, patch([("fern", 4), ("short_grass", 5), ("allium", 1), ("sweet_berry_bush[age=2]", 1)], 36), p_patch(count=2)),
 # Sunken Choir
 "calcite_choir":   (6, ore("calcite", 40), p_ore(14, -48, 40)),
}
ORE_STEP = ["minecraft:ore_dirt", "minecraft:ore_gravel", "minecraft:ore_granite_upper", "minecraft:ore_diorite_upper", "minecraft:ore_andesite_upper",
            "minecraft:ore_tuff", "minecraft:ore_coal_upper", "minecraft:ore_coal_lower", "minecraft:ore_iron_upper", "minecraft:ore_iron_middle",
            "minecraft:ore_gold", "minecraft:ore_redstone", "minecraft:ore_diamond", "minecraft:ore_lapis", "minecraft:ore_copper", "minecraft:ore_emerald"]

def M(i): return "mythlings:" + i
# Global order per step. Anything not listed here is rejected by validate.py.
ORDER = {
 2: ["mythlings:mossy_boulder", "mythlings:froglight_boulder", "mythlings:toadstool_boulder", "mythlings:scrap_rock", "mythlings:slag_rock",
     "mythlings:rime_boulder", "mythlings:storm_rock", "mythlings:crag_boulder", "mythlings:driftwood_pile",
     "mythlings:wyrm_boulder", "mythlings:wyrm_bone_spur"],
 4: ["minecraft:ice_spike"],
 6: ORE_STEP + [M("magma_pocket"), M("rime_ice_vein"), M("calcite_choir"), M("wyrm_basalt_vein"), M("wyrm_ember_vein")],
 7: ["minecraft:amethyst_geode", "minecraft:large_dripstone", "minecraft:pointed_dripstone", "minecraft:glow_lichen", "minecraft:lush_caves_vegetation",
     "minecraft:cave_vines", "minecraft:spore_blossom"],
 8: ["minecraft:spring_water", "minecraft:spring_lava"],
 9: ["mythlings:blossom_tree", "mythlings:mossbell_oak", "mythlings:hush_oak", "mythlings:lantern_mangrove", "mythlings:nettle_jungle",
     "mythlings:scrap_pylon", "mythlings:cinder_tree", "mythlings:glass_pine", "mythlings:conductor_tree", "mythlings:crag_pine", "mythlings:dawn_tree",
     "minecraft:trees_plains", "minecraft:trees_jungle",
     "mythlings:lullabloom_flowers", "mythlings:dandy_clover", "mythlings:clover_puff_patch", "mythlings:moss_carpet_patch", "mythlings:mossbell_mushrooms",
     "mythlings:night_blooms", "mythlings:glimmer_lilies", "mythlings:nettle_bloom", "mythlings:rust_weeds", "mythlings:storm_allium", "mythlings:sea_oats",
     "mythlings:dawn_blooms", "mythlings:foothill_heather", "minecraft:flower_plain", "minecraft:forest_flowers", "minecraft:patch_grass_plain", "minecraft:patch_grass_forest",
     "minecraft:patch_grass_jungle", "minecraft:brown_mushroom_normal", "minecraft:red_mushroom_normal", "minecraft:brown_mushroom_swamp",
     "minecraft:red_mushroom_swamp", "minecraft:patch_waterlily", "minecraft:patch_dead_bush", "minecraft:patch_sugar_cane"],
 10: ["minecraft:freeze_top_layer"],
}
STEP_OF = {f: s for s, fs in ORDER.items() for f in fs}
