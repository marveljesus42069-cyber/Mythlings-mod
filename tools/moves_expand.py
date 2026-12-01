#!/usr/bin/env python3
"""Generates core/MoveBook.java: ~1750 extra, plainly named moves (12 types x 5 kinds) so the game has 2000+ moves in total.
Deterministic and idempotent: `python3 tools/moves_expand.py` rewrites the file. Run from repo root. Does not touch Ability.java's generated blocks."""
import re, random, hashlib
ROOT = "src/main/java/dev/mythlings/core/"
ADJ = {
"NORMAL": "Plain Sturdy Honest Steady Brisk Hearty Staunch Nimble Common Mighty Rugged Simple Sound Stout Direct Robust Valiant Earnest Dogged Spirited Vigorous Resolute Bold Trusty Hardy Keen Forceful Reliable Gritty Tenacious".split(),
"FLAME": "Cinder Ember Blaze Scorch Magma Pyre Inferno Ashen Molten Kindled Smoldering Searing Blazing Charred Volcanic Flare Torch Brimstone Furnace Phoenix Slag Crimson Fervent Sunfire Wildfire Scalding Burning Roaring Incandescent Lava".split(),
"TIDE": "Brine Tidal Coral Riptide Torrent Marine Abyssal Foam Surf Kelp Pearl Drift Current Reef Deluge Lagoon Cascade Spindrift Undertow Briny Oceanic Aquatic Harbor Swell Mist Estuary Monsoon Fathom Siren Gulf".split(),
"GROVE": "Thorn Bramble Verdant Sylvan Briar Mossy Bloom Canopy Root Sap Fern Leafy Wild Ivy Willow Petal Seed Timber Overgrown Meadow Bark Nettle Clover Pollen Grove Oak Thicket Vine Cedar Blossom".split(),
"SPARK": "Volt Static Arc Surge Galvanic Ionic Thunder Crackling Livewire Dynamo Charged Shock Lightning Plasma Electric Storm Flux Magnetic Coil Tesla Amp Circuit Fulminant Sparking Zapping Kinetic Ohm Voltaic Capacitor Fusion".split(),
"FROST": "Glacial Rime Frigid Icy Sleet Hoary Polar Boreal Snowy Arctic Frozen Crystal Tundra Blizzard Flurry Chill Winter Permafrost Hailing Shiver Floe Icicle Frosted Cryo Wintry Subzero Snowdrift Berg Alpine Sheer".split(),
"GALE": "Gale Zephyr Cyclone Squall Breezy Tempestuous Windswept Soaring Aerial Billowing Twisting Skyborn Cirrus Gusting Drifting Whirling Typhoon Updraft Tailwind Feathered Swift Cloudy Stratus Jet Talon Slipstream Vortex Airy Sirocco Mistral".split(),
"STONE": "Granite Boulder Basalt Gravel Quartz Slate Flint Obsidian Cobble Rocky Bedrock Crag Cairn Marble Rubble Jagged Ironstone Sandstone Mineral Tectonic Seismic Fossil Monolith Dolmen Cliff Scree Ridge Geode Talus Limestone".split(),
"VENOM": "Toxic Noxious Virulent Venomous Caustic Acrid Putrid Blighted Plague Septic Miasma Fetid Corrosive Bile Tainted Foul Rotting Spore Sludge Pestilent Festering Poisonous Malign Lethal Cobra Adder Viper Contagion Fumes Wretched".split(),
"SHADE": "Umbral Gloom Dusk Twilight Eclipse Phantom Spectral Midnight Night Shadowed Nocturne Wraith Hollow Murk Obscure Veiled Sable Ghostly Haunting Dim Penumbral Lurking Raven Cloaked Specter Gloaming Nether Dread Moonless Crepuscular".split(),
"RADIANT": "Solar Lustrous Gleaming Halo Aurora Dawn Radiant Luminous Gilded Shining Prismatic Celestial Beaming Brilliant Sunlit Zenith Seraph Glorious Dazzling Golden Starlit Sacred Auric Heavenly Candescent Glimmer Lucent Shimmering Daybreak Vesper".split(),
"GEAR": "Cog Piston Rivet Sprocket Alloy Chrome Turbine Forged Steel Iron Clockwork Gearwork Hydraulic Torque Brass Welded Pneumatic Titanium Anvil Flywheel Ratchet Gantry Mechanized Cast Lathe Crankshaft Servo Mainspring Girder Bearing".split(),
}
MELEE = [("Jab",34),("Nip",36),("Swipe",40),("Slash",46),("Lash",50),("Strike",55),("Hook",60),("Smash",68),("Crush",76),("Cleave",86),("Rend",95),("Breaker",105),("Reaver",114)]
RANGED = [("Dart",34),("Pellet",36),("Shot",40),("Bolt",46),("Spray",50),("Lance",58),("Javelin",64),("Volley",72),("Beam",82),("Cannon",92),("Barrage",102),("Railshot",112)]
AREA = [("Pulse",44),("Ring",50),("Wave",58),("Burst",66),("Surge",76),("Nova",86),("Quake",94),("Storm",100),("Tempest",106),("Cataclysm",112)]
GUARD = ["Ward","Guard","Barrier","Bulwark","Aegis","Mantle","Veil","Bastion","Plating","Shell","Rampart","Palisade","Screen","Shroud"]
HEAL = ["Mend","Salve","Balm","Tonic","Respite","Renewal","Recovery","Restoration","Rejuvenation","Remedy","Succor","Revival"]
EFFECT = {"NORMAL":["minecraft:weakness","minecraft:slowness"],"FLAME":["minecraft:slowness","minecraft:weakness"],"TIDE":["minecraft:slowness","minecraft:nausea"],
 "GROVE":["minecraft:slowness","minecraft:weakness"],"SPARK":["minecraft:slowness"],"FROST":["minecraft:slowness"],"GALE":["minecraft:slowness","minecraft:nausea"],
 "STONE":["minecraft:slowness","minecraft:weakness"],"VENOM":["minecraft:poison","minecraft:weakness"],"SHADE":["minecraft:blindness","minecraft:darkness","minecraft:weakness"],
 "RADIANT":["minecraft:glowing","minecraft:blindness"],"GEAR":["minecraft:weakness","minecraft:slowness"]}
GUARD_FX = {"NORMAL":"resistance","FLAME":"resistance","TIDE":"resistance","GROVE":"resistance","SPARK":"speed","FROST":"resistance","GALE":"speed","STONE":"resistance","VENOM":"resistance","SHADE":"speed","RADIANT":"resistance","GEAR":"resistance"}
BANNED = ["Pew","Giggle","Burp","Hiccup","Sneeze","Noodle","Potato","Nap","Cuddle","Bonk","Pop"]
PER_TYPE = {"MELEE":40,"RANGED":40,"AREA":30,"SELF_GUARD":18,"HEAL":18}

src = open(ROOT+"Ability.java").read()
used_ids = set(re.findall(r'(?:add\(new Ability\(|melee\(|ranged\()"([a-z0-9_]+)"', src))
used_names = set(re.findall(r'(?:add\(new Ability\(|melee\(|ranged\()"[a-z0-9_]+",\s*"([^"]+)"', src))
rows = []; names = set(used_names); ids = set(used_ids)

def h(s): return int(hashlib.md5(s.encode()).hexdigest(), 16)
def anim(kind, power, key):
    r = h(key) % 100
    if kind == "MELEE": return "SLAM" if power >= 80 else ["LUNGE","BONK","WHIP","CHARGE","SPIN"][r % 5]
    if kind == "RANGED": return "BEAM" if power >= 75 else "SPIT"
    if kind == "AREA": return ["BURST","FLARE","SPIN"][r % 3]
    return "CURL" if kind == "SELF_GUARD" else "MEND"

def add(t, kind, adj, noun, power):
    name = f"{adj} {noun}"
    if name in names or any(b in name for b in BANNED): return False
    i = re.sub(r"[^a-z0-9]+", "_", name.lower()).strip("_")
    if i in ids: return False
    names.add(name); ids.add(i)
    key = t + i
    if kind == "MELEE":   cd = int(18 + power*0.30); rng = round(2.2 + power/70.0, 1); rad = 0.0
    elif kind == "RANGED": cd = int(24 + power*0.45); rng = float(7 + int(power/12)); rad = 0.0
    elif kind == "AREA":  cd = int(105 + power*0.95); rng = 0.0; rad = round(3.0 + power/28.0, 1)
    elif kind == "SELF_GUARD": cd = 220 + (h(key) % 9)*10; rng = 0.0; rad = 0.0
    else: cd = 300 + (h(key) % 12)*10; rng = 0.0; rad = 0.0
    eff, ticks = "", 0
    if kind in ("MELEE","RANGED","AREA") and h(key+"e") % 100 < 45:
        eff = EFFECT[t][h(key+"f") % len(EFFECT[t])]; ticks = 30 + (power//20)*10
    if kind == "SELF_GUARD": eff = "minecraft:" + GUARD_FX[t]; ticks = 100 + (h(key) % 7)*10
    if kind == "HEAL": power = 20 + (h(key) % 13)
    if kind == "SELF_GUARD": power = 0
    rows.append((i, name, t, kind, power, cd, rng, rad, eff, ticks, anim(kind, power, key)))
    return True

for t, adjs in ADJ.items():
    rnd = random.Random(h("moves"+t))
    for kind, nouns in (("MELEE",MELEE),("RANGED",RANGED),("AREA",AREA),("SELF_GUARD",[(g,0) for g in GUARD]),("HEAL",[(g,0) for g in HEAL])):
        combos = [(a, n, p) for a in adjs for (n, p) in nouns]; rnd.shuffle(combos)
        got = 0
        for a, n, p in combos:
            if got >= PER_TYPE[kind]: break
            jitter = (h(t+a+n) % 7) - 3          # -3..+3
            if add(t, kind, a, n, max(0, p + jitter) if kind not in ("SELF_GUARD","HEAL") else 0): got += 1
        assert got == PER_TYPE[kind], (t, kind, got)

rows.sort(key=lambda r: (r[2], r[3], r[4], r[0]))
CH = 250
out = ["package dev.mythlings.core;", "", "import java.util.*;", "",
"/** GENERATED by tools/moves_expand.py (do not edit by hand). %d extra moves so the game has %d in total. Each row: id|name|TYPE|KIND|power|cooldown|range|radius|effect|effectTicks|ANIM. */" % (len(rows), len(rows)+len(used_ids)),
"public final class MoveBook {", "    private MoveBook() {}",
"    private static final Map<MythType, List<Ability>> BY_TYPE = new EnumMap<>(MythType.class);",
"    private static final List<Ability> ALL = new ArrayList<>();", "    private static boolean done;",
"    public static List<Ability> all() { return Collections.unmodifiableList(ALL); }",
"    public static List<Ability> forType(MythType t) { return BY_TYPE.getOrDefault(t, List.of()); }",
"    public static boolean isBookMove(String id) { for (Ability a : ALL) if (a.id().equals(id)) return true; return false; }",
"    static synchronized void registerAll() {", "        if (done) return; done = true;"]
nchunks = (len(rows)+CH-1)//CH
for c in range(nchunks): out.append(f"        load(D{c});")
out += ["    }",
"    private static void load(String[] rows) {",
"        for (String r : rows) {", "            String[] p = r.split(\"\\\\|\", -1);",
"            Ability a = new Ability(p[0], p[1], MythType.valueOf(p[2]), AbilityKind.valueOf(p[3]), Integer.parseInt(p[4]), Integer.parseInt(p[5]),",
"                    Double.parseDouble(p[6]), Double.parseDouble(p[7]), p[8].isEmpty() ? null : p[8], Integer.parseInt(p[9]));",
"            Ability.register(a); AbilityAnims.register(AnimStyle.valueOf(p[10]), a.id());",
"            ALL.add(a); BY_TYPE.computeIfAbsent(a.type(), k -> new ArrayList<>()).add(a);",
"        }", "    }"]
for c in range(nchunks):
    out.append(f"    private static final String[] D{c} = {{")
    for r in rows[c*CH:(c+1)*CH]:
        out.append('        "' + "|".join(str(x) for x in r) + '",')
    out.append("    };")
out.append("}")
open(ROOT+"MoveBook.java","w").write("\n".join(out)+"\n")
print("moves generated:", len(rows), "existing:", len(used_ids), "total:", len(rows)+len(used_ids))
