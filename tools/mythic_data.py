#!/usr/bin/env python3
"""Writes the data side of the four Mythics: relic item definitions/models, recipes, lang entries. Safe to re-run. Run from the repo root."""
import json, os
R = "src/main/resources"; A = f"{R}/assets/mythlings"; D = f"{R}/data/mythlings"
GATE = {"drakon": "minecraft:dragon_head", "nerox": "minecraft:conduit", "vorthrax": "minecraft:nether_star", "amaterasu": "minecraft:totem_of_undying", "cheroxa": "minecraft:spider_eye", "eclydrax": "minecraft:end_crystal"}
NAMES = {"drakon": "Drakon", "nerox": "Nerox", "vorthrax": "Vorthrax", "amaterasu": "Amaterasu", "cheroxa": "Cheroxa", "eclydrax": "Eclydrax"}
def w(p, o):
    os.makedirs(os.path.dirname(p), exist_ok=True); json.dump(o, open(p, "w"), indent=2)
lp = f"{A}/lang/en_us.json"; lang = json.load(open(lp))
for sid, n in NAMES.items():
    rid = sid + "_relic"
    w(f"{A}/items/{rid}.json", {"model": {"type": "minecraft:model", "model": f"mythlings:item/{rid}"}})
    w(f"{A}/models/item/{rid}.json", {"parent": "minecraft:item/generated", "textures": {"layer0": f"mythlings:item/{rid}"}})
    w(f"{D}/recipe/{rid}.json", {"type": "minecraft:crafting_shaped", "category": "misc", "pattern": ["MEM", "EXE", "MEM"],
       "key": {"M": "mythlings:mythlite_ingot", "E": "mythlings:legendary_essence", "X": GATE[sid]}, "result": {"id": f"mythlings:{rid}", "count": 1}})
    lang[f"entity.mythlings.{sid}"] = n
    lang[f"item.mythlings.{rid}"] = f"{n} Relic"
json.dump(lang, open(lp, "w"), indent=2, ensure_ascii=False)
