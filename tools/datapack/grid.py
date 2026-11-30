"""Block grid -> vanilla structure template (.nbt). Origin is the min corner; air is NOT written (so a structure never carves terrain)."""
import math, random
from nbt import L, Int, Long, Byte, Float, Double, dumps

DATA_VERSION = 4671   # PLACEHOLDER (1.21.11). tools/set_versions.py rewrites this from the real 26.2 version.json.

class Grid:
    def __init__(self, w, h, d, seed=0):
        self.w, self.h, self.d = w, h, d
        self.cells = {}          # (x,y,z) -> state string like 'minecraft:stone' or 'minecraft:oak_stairs[facing=north]'
        self.nbt = {}            # (x,y,z) -> block entity compound
        self.rng = random.Random(seed)
        self.entities = []       # structure-template entities: {"pos": [x,y,z] doubles, "blockPos": ints, "nbt": entity compound}
    def set(self, x, y, z, b, nbt=None):
        if 0 <= x < self.w and 0 <= y < self.h and 0 <= z < self.d:
            if b is None or b == "air": self.cells.pop((x, y, z), None); return
            self.cells[(x, y, z)] = b if ":" in b else "minecraft:" + b
            if nbt: self.nbt[(x, y, z)] = nbt
    def get(self, x, y, z): return self.cells.get((x, y, z))
    def fill(self, x1, y1, z1, x2, y2, z2, b):
        for x in range(min(x1, x2), max(x1, x2) + 1):
            for y in range(min(y1, y2), max(y1, y2) + 1):
                for z in range(min(z1, z2), max(z1, z2) + 1): self.set(x, y, z, b)
    def shell(self, x1, y1, z1, x2, y2, z2, b):
        for x in range(x1, x2 + 1):
            for y in range(y1, y2 + 1):
                for z in range(z1, z2 + 1):
                    if x in (x1, x2) or y in (y1, y2) or z in (z1, z2): self.set(x, y, z, b)
    def disc(self, cx, cz, r, y, b, hollow=False, inner=0):
        for x in range(self.w):
            for z in range(self.d):
                dd = math.hypot(x - cx, z - cz)
                if dd <= r + 0.3 and (not hollow or dd >= inner): self.set(x, y, z, b)
    def ring(self, cx, cz, r, y, b, thick=0.9):
        for x in range(self.w):
            for z in range(self.d):
                if abs(math.hypot(x - cx, z - cz) - r) <= thick / 2 + 0.25: self.set(x, y, z, b)
    def pillar(self, x, z, y1, y2, b): self.fill(x, y1, z, x, y2, z, b)
    def scatter(self, region, blocks, chance):
        """Replace some existing cells in region=(x1,y1,z1,x2,y2,z2) using weighted blocks [(b,w)...] - for ruin decay / moss."""
        x1, y1, z1, x2, y2, z2 = region
        for (x, y, z), cur in list(self.cells.items()):
            if x1 <= x <= x2 and y1 <= y <= y2 and z1 <= z <= z2 and self.rng.random() < chance:
                tot = sum(w for _, w in blocks); r = self.rng.random() * tot
                for b, w in blocks:
                    r -= w
                    if r <= 0: self.cells[(x, y, z)] = b if ":" in b else "minecraft:" + b; break
    def erode(self, region, chance):
        x1, y1, z1, x2, y2, z2 = region
        for (x, y, z) in list(self.cells):
            if x1 <= x <= x2 and y1 <= y <= y2 and z1 <= z <= z2 and self.rng.random() < chance: del self.cells[(x, y, z)]
    def chest(self, x, y, z, loot, facing="north"):
        self.set(x, y, z, f"minecraft:chest[facing={facing}]",
                 {"id": "minecraft:chest", "LootTable": loot, "LootTableSeed": Long(0)})

    def npc(self, x, y, z, role, name, profession, yaw=0.0):
        """A no-AI, invulnerable villager the mod turns into a town NPC (tag = role). Stands on block (x, y-1, z)."""
        nbt = {"id": "minecraft:villager", "Tags": L(8, [role]), "NoAI": Byte(1), "Invulnerable": Byte(1), "PersistenceRequired": Byte(1),
               "Silent": Byte(1), "CustomName": name, "CustomNameVisible": Byte(1),
               "VillagerData": {"type": "minecraft:plains", "profession": profession, "level": Int(5)}, "Rotation": L(5, [Float(yaw), Float(0.0)])}
        self.entities.append({"pos": L(6, [Double(x + 0.5), Double(y), Double(z + 0.5)]), "blockPos": L(3, [Int(x), Int(y), Int(z)]), "nbt": nbt})
    def to_nbt(self):
        pal, idx, blocks = [], {}, []
        for (x, y, z), st in sorted(self.cells.items(), key=lambda kv: (kv[0][1], kv[0][2], kv[0][0])):
            if st not in idx:
                idx[st] = len(pal)
                if "[" in st:
                    name, props = st[:-1].split("[", 1)
                    pal.append({"Name": name, "Properties": {k: v for k, v in (p.split("=") for p in props.split(","))}})
                else: pal.append({"Name": st})
            e = {"pos": L(3, [Int(x), Int(y), Int(z)]), "state": Int(idx[st])}
            if (x, y, z) in self.nbt: e["nbt"] = self.nbt[(x, y, z)]
            blocks.append(e)
        return {"size": L(3, [Int(self.w), Int(self.h), Int(self.d)]), "palette": L(10, pal),
                "blocks": L(10, blocks), "entities": L(10, self.entities), "DataVersion": Int(DATA_VERSION)}
    def save(self, path):
        with open(path, "wb") as f: f.write(dumps(self.to_nbt()))
