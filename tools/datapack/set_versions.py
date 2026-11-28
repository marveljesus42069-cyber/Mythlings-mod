#!/usr/bin/env python3
"""Reads the REAL Minecraft 26.2 version.json from the client jar and stamps the datapack with it (pack format + structure DataVersion).
Usage:  python3 tools/datapack/set_versions.py path/to/26.2.jar     then:  python3 tools/datapack/gen_datapack.py && python3 tools/datapack/validate.py
(Loom caches the jar under ~/.gradle/caches/fabric-loom/; the jar contains version.json at its root.)"""
import json, re, sys, zipfile, os
HERE = os.path.dirname(os.path.abspath(__file__))
j = json.loads(zipfile.ZipFile(sys.argv[1]).read("version.json"))
print("version.json:", {k: j.get(k) for k in ("id", "world_version", "pack_version", "data_pack_version")})
pv = j.get("pack_version"); dp = (pv.get("data") if isinstance(pv, dict) else None) or j.get("data_pack_version") or pv
wv = j["world_version"]
def sub(path, pat, rep):
    s = open(path).read(); n = re.sub(pat, rep, s, count=1); open(path, "w").write(n)
sub(os.path.join(HERE, "grid.py"), r"DATA_VERSION = \d+", f"DATA_VERSION = {wv}")
if isinstance(dp, int) or (isinstance(dp, str) and dp.isdigit()): sub(os.path.join(HERE, "gen_datapack.py"), r"PACK_FORMAT = \d+", f"PACK_FORMAT = {dp}")
else: print("!! could not read a simple data pack format from version.json (", dp, "): edit PACK_FORMAT / pack.mcmeta by hand (newer versions use min_format/max_format)")
print("stamped DataVersion", wv, "- now rerun gen_datapack.py + validate.py")
