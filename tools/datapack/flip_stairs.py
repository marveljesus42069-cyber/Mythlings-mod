#!/usr/bin/env python3
"""One-time fix: the first 35 templates were authored with stairs `facing` meaning the LOW side. Minecraft's `facing` is the side with the full-block back
(the direction you ascend). Flips north<->south and east<->west on every stairs palette entry of the given template files. Marker file prevents a second run."""
import gzip, io, os, struct, sys
from nbt import L, Int, Byte, Long, Float, Double, dumps
HERE = os.path.dirname(os.path.abspath(__file__))

def loads_typed(data):
    r = io.BytesIO(gzip.decompress(data))
    def rs(): n, = struct.unpack(">H", r.read(2)); return r.read(n).decode("utf-8")
    def rp(t):
        if t == 1: return Byte(struct.unpack(">b", r.read(1))[0])
        if t == 3: return Int(struct.unpack(">i", r.read(4))[0])
        if t == 4: return Long(struct.unpack(">q", r.read(8))[0])
        if t == 5: return Float(struct.unpack(">f", r.read(4))[0])
        if t == 6: return Double(struct.unpack(">d", r.read(8))[0])
        if t == 8: return rs()
        if t == 9:
            et, n = struct.unpack(">bi", r.read(5)); return L(et, [rp(et) for _ in range(n)])
        if t == 10:
            d = {}
            while True:
                tt, = struct.unpack(">b", r.read(1))
                if tt == 0: return d
                k = rs(); d[k] = rp(tt)
        raise ValueError("unsupported tag %d" % t)
    assert r.read(1) == b"\x0a"; rs(); return rp(10)

FLIP = {"north": "south", "south": "north", "east": "west", "west": "east"}
def flip_file(path):
    raw = open(path, "rb").read(); d = loads_typed(raw)
    assert gzip.decompress(dumps(d)) == gzip.decompress(raw), "round-trip mismatch " + path
    n = 0
    for e in d["palette"]:
        if e["Name"].endswith("_stairs") and "facing" in e.get("Properties", {}): e["Properties"]["facing"] = FLIP[e["Properties"]["facing"]]; n += 1
    open(path, "wb").write(dumps(d)); return n

if __name__ == "__main__":
    marker = os.path.join(HERE, ".stairs_flipped")
    if os.path.exists(marker): sys.exit("already flipped")
    sd = os.path.join(HERE, "..", "..", "datapack", "mythlings_worldgen", "data", "mythlings", "structure")
    tot = 0
    for f in sorted(os.listdir(sd)):
        if f.endswith(".nbt"): tot += flip_file(os.path.join(sd, f))
    open(marker, "w").write("done\n"); print("flipped", tot, "stair palette entries in", len(os.listdir(sd)), "templates")
