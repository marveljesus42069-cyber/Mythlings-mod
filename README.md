# Mega + MAX forms for Auralith, Solarith, Lunarith (NEW, NOT compiled; Form.java NOT yet wired)
- 6 new form bodies, authored at final size, each with a normal AND shiny texture (shiny uses each base's own shiny palette): `mega_auralith`, `max_auralith`, `mega_solarith`, `max_solarith`, `mega_lunarith`, `max_lunarith`. Lang entries `form.mythlings.<id>` added.
- Mega (103 parts, ~6.3 blocks, scale 1.4): crown of rays, spinning halo, 3 flapping light wings per side, sun nimbus, sun discs, ground sun-wheel. MAX (123 parts, ~8.1 blocks, scale 1.8): dark armour with a hot core (palette swap), 7-ray crown, gyroscope ring, orbiting flame shards, bigger sigil. Both fit the shared 256 texture (MAX is 254/256 rows: do not add parts).
- `Evolution.canTransform` now also allows `LEGENDARY_SPLITS` (Auralith splits but still keeps its own forms); Solarith/Lunarith are final already.
- **Still to do:** register them in `core/Form.java` (not in the zip I had). The six lines are in `tools/auralith_forms_form_java.txt` (id, base, kind, name, scale; the "..." is the rest of your existing Form args: stats multipliers + the 2 exclusive abilities). Send me Form.java (and where the form abilities live) and I will finish it. Until then the models exist but nothing triggers them.
- Source: `tools/forms_auralith.py` (standalone, idempotent).

# Bog roster - 24 swamp Mythlings + 16 medium bog MOUNTS (NEW, NOT compiled against Minecraft)
- **16 medium rideable bog mounts** (seat 1.0-1.3 blocks, between the small ground mounts and the legendaries): Mirestag, Peatox, Fenstrider, Bogback, Muckhide, Gloomwolf, Reedbuck, Fenbison*, Bogsnapper*, Sporeboar, Wispmare*, Mossmoose*, Gasbull, Quagmule, Salamount, Dredgemare (* = Epic, the rest Rare; gates come from rarity as for other mounts). All GROUND mounts, rows added to `MountSeats.java` (same format/sort as `tools/mounts.py`, which will reproduce them). Species are in `roster14()`. Species count is now 1200.
- 24 new species (all UNCOMMON/RARE, 0.6-1.4 blocks tall): Peatlump, Mirewick, Leechette, Newtle, Herondell, Snapweed, Cattailor, Murkfin, Lilypadre, Dartfly, Skipmud, Sporecap, Mistmoor, Quagmirk, Bulrusher, Gaspuff, Mirehound, Cranberrow, Muckmaw, Weepwillow, Boggle, Sallowander, Lanternfin, Marshmare. 
- Each has its own hand-built model (6-12 parts), normal + shiny texture, 4 attacks + 1 support move (all moves already exist), lang entry. They use the normal habitat rules, so they spawn by type in the existing wet/forest/shade biomes (Glimmerfen, Mossbell Hollow etc.); no datapack change.
- Source: `tools/roster_bog.py` (standalone, idempotent, reuses gen_assets.py's DSL/painter). `roster13()` sits AFTER the generated markers in Species.java so a regenerate will not wipe it (keep the `roster13();` call too).
- No evolution links, no Mega/forms. Four-legged ones stay under 0.95 blocks so `tools/mounts.py` is unaffected.
- Checked: ids/names unique, no banned suffixes, kit shape (4 attacks, <=2 support, >=3 kinds, unique kit), stat totals far below legendaries, model heights drive the hitbox. Stage4Test count updated to 1184. Java was not compiled here.

# Step 6 - shinies without specks, Auralith's split evolution, 5 new structures (NEW)
- Shinies: removed the random white/cream sparkle pixels from tools/gen_assets.py; all 1169 shiny textures repainted (normal textures byte-identical).
- Auralith now evolves (the only legendary that does): Cinder Stone at level 80 -> red **Solarith** (Flame), Rime Stone at level 80 -> blue **Lunarith** (Frost). Same body as Auralith, own palettes + shinies, 5-move kits, own attack colours (FxTheme). Rule exception: `Evolution.LEGENDARY_SPLITS`. Species count is now 1160.
- Structures 16 -> 21 (datapack + StructureGuarantee.TYPES, still >= 6 of each per world): wishing_well, trainer_camp, lookout_tower, crystal_grotto, scrap_workshop. They reuse existing biome tags and loot tables. Datapack needs a NEW world.
- Tests: all 25 pass (counts updated for the 2 new species / 13 legendaries).

# Step 5 - party screen, max 2 out, more mounts (NEW, NOT compiled against Minecraft)
- `/party` opens a screen: the Mythlings that are out (max 2, `PartyRules.MAX_OUT`) with Recall + one button per move (and Auto), and every Sealed Orb in your bag with Send out.
- The 2-out limit is enforced in `SealedOrbItem.release` (used by right-clicking an orb AND by the screen), counted by `PartyServer.countOut`.
- New: core/PartyRules (tested by PartyRulesTest), net/PartyActionPayload + PartyStatePayload, party/PartyServer, client/PartyScreen + ClientParty; MythlingEntity.setPreferredMove + recallToOrb.
- Mounts: tools/mounts.py rule relaxed (h >= 0.95, seat >= 0.5): 36 -> 45 rideable species. MountSeats.java regenerated, MountTest passes.
- Everything under net/, party/, client/PartyScreen is UNCOMPILED: first `gradlew build` may need small API fixes for 26.2.

# Step 3 (this session) - NOT compiled against Minecraft, NOT run in game
- Loader pinned to 0.19.5 (gradle.properties). Fight leash + speed cap, nameplate health bar, personal names for the two space dragons.
- **Roster is now 1005 species** (525 + 480 new, `tools/roster_names2.py`, appended after the old ones so nothing old changed). Regenerated: Species/Ability blocks, 2032 textures + models, lang, evolutions (214 links), mount seats (`MountTest` 28,151 checks). All 19 pure-Java suites pass.
- **Nether and End species** (85 + 90) via `Habitat.Realm`; tags `habitat/nether`, `habitat/end`.
- **Up to 3-5 Titans per world**: `TitanPlanner.findAll` + multi-site `TitanSites` (old one-Titan worlds get their extra Titans on next start). The Titan creature itself still does not exist (only eyries are shaped).
- Datapack = v4 with the duplicate Mythling spawners removed (spawning is driven only by `Habitat` through `MythlingSpawns`). Do NOT re-run `tools/datapack/gen_datapack.py`: it would overwrite v4.
- Vanilla particles replaced by `world/MythFx`.
- Structures: spacing is 14-30 chunks, so far more than 6 of each appear inside the Titan search radius if their biome exists; there is no hard per-world guarantee.

# Overhaul step 2c - Alien Dragon (NEW)
- **Alien Dragon** (`alien_dragon`, RARE, VENOM, regular species) is the second FLYING mount (Devoted bond + level 25). 97-part model (`tools/dragons2.py`): hammer-crescent head with four eyes, S-curved wiggling neck, two pairs of ribbed sail-wings, spore-pod crest, jaw tendrils, long tentacle tail with a glowing bulb, orbiting spores. Normal + shiny textures.
- Moves: `plasma_orb` (projectile), `xeno_pulse` (area), `phase_lunge` (long unusual-movement lunge), `tendril_lash`, `bio_shell`, `spore_mend`.
- **Passive "Xeno Hide"**: immune to poison and wither (checked every 10 ticks in `MythlingEntity`).
- Tests: 18 suites + datapack validator pass (species count 525). Not compiled against Minecraft.

# Overhaul step 2b - flying mount finished (NEW)
- **Cosmic Dragon** (`cosmic_dragon`, EPIC, RADIANT, not legendary) is the first FLYING mount: 123-part model (4 clawed legs, armour plates, 3-part neck, swept horns, 5-segment tail with star blade, shoulder/forearm/membrane wings that flap with a phase lag, orbiting stars), normal + shiny textures, 6 moves (`cosmic_bolt`, `starburst`, `comet_rush`, `gust_flap`, `star_ward`, `astral_mend`) that use the existing attack-FX theme reserved for it. Source `tools/dragons.py`; seat regenerated by `tools/mounts.py` (back of the body, clear of the dorsal spines).
- Needs Devoted bond + level 40. Natural spawn comes from the normal RADIANT habitat rules (epic = datapack biomes only).
- Flight fixes in `RideController`: releasing all keys now sinks gently (`Flight.settle`) instead of hovering until stamina dies; a flyer that lands in water counts as landed and can take off again; wing-beat sound during flight.
- Tests: 18 suites pass (Stage4Test count 523->524, space dragons exempt from the "ordinary models are simpler" check); datapack validator 1576/1576. NOT compiled against Minecraft; wing/rider pose and seat height are unseen in game.
- Still missing: `ancient_cosmic_dragon` and `alien_dragon` (not built), custom rider pose, Mega/MAX forms for the dragon.

# Overhaul step 2 - rideable Mythlings (STARTED, NOT FINISHED)

**What exists now**
- **16 rideable species** (not every Mythling): 9 ordinary quadrupeds (clodhop, dashmo, gallivant, grumbleton, haulgrim, lopelot, oxwell, skaddle, whiplashwren), 5 ground legendaries (tumbledown, nivalune, kilnagog, horologon, scorvane), **oomphalo** (water mount: stands on water, surges) and **eldervine** (hover mount: skims above ground and water). Chosen by `tools/mounts.py` from the real model data (four legs spread front-to-back, body at least 12 px long, at least 1.2 blocks tall); the seat sits on top of the real body part. Re-run `python3 tools/mounts.py` after adding species: it regenerates `core/MountSeats.java`. `ancient_cosmic_dragon`, `cosmic_dragon`, `alien_dragon` are reserved as FLYING mounts and appear in the table automatically once those species + models exist.
- **Bond and level gates** (`core/Mounts.java`): right-click with an empty hand (not sneaking), owner only. Common/uncommon need bond Familiar + level 10-15, rare/epic Trusted + 25-40, ground legendaries Devoted + level 70, oomphalo/eldervine (and any flying mount) Soulbound/Devoted+. Riding grows bond slowly but only up to the passive cap (Trusted); Devoted and Soulbound still need Bond Treats.
- **Abilities unlock with bond**: Sprint (Familiar), Leap + Glide + Surge + Skim (Trusted), Stomp + Soar + Rider command (Devoted). Stomp = the Mythling's own area move on a heavy landing (uses the custom attack FX). Rider command = left-click a mob and the Mythling uses its chosen move on it.
- **Stamina** (sprint/leap/flight drain it, ground refills it faster than air), **flight phases** (takeoff -> flight -> glide -> landing; running out of stamina forces a glide, never a drop), smooth turning (big mounts turn slower), full-block step height, slow-falling safety if the rider leaves while airborne.
- **Server-authoritative movement** (`entity/RideController.java`): the rider's keys come from `ServerPlayer.getLastClientInput()`, the mount is moved on the server, so stamina, speed and bond gates cannot be cheated and every client just sees a normal entity. Phase/sprint/bond are synced as ONE int plus a start tick.
- **Client animation**: `AnimCurves.ride` adds takeoff crouch + spring, climb/dive lean with tucked legs, held-out glide wings, landing flare and a sprint lean; wings beat hard in flight and freeze open in a glide; legs pump faster when sprinting.
- **Verified**: `MountTest` (28,024 checks: table ids are real species, seats inside bodies, gates, abilities per bond, speeds, stamina, flight maths, turning, phase machine random walk, pose bounds, pack/unpack) and all 17 older suites pass. Every Java file parses.
- **NOT verified**: nothing here was compiled against Minecraft or run in game. Likeliest fixes on first build: `ServerPlayer.getLastClientInput()` / `Input` accessors, `isControlledByLocalInstance`, `getPassengerAttachmentPoint` (and whether +z is forward there), `getControllingPassenger` return type, `AttackEntityCallback` return type, `Attributes.STEP_HEIGHT`, `removePassenger`. Seat heights come from the model but `SEAT_SINK` in `MythlingEntity` is a guess to tune by eye.

**Not done yet (honest list)**
- No existing species is a FLYING mount: flying logic is built and tested, but the planned dragons do not exist yet. Hush/Auralith were checked and are upright figures, not rideable.
- Rider uses the vanilla seated pose (no custom rider pose); no custom ride sounds; no saddle item; no ride HUD beyond the action-bar stamina text; dismount uses vanilla placement.
- Water and hover mounts were only reasoned out, never run.
- Sections 1 (non-attack effects), 3 (spawning audit), 4 (items), 5-7 (two legendaries, two space dragons, loot) and 8 of the overhaul brief are NOT started.

# Optional manual move choice (NEW)
Mythlings still fight fully automatically. As an OPTION, the owner can **sneak + right-click their Mythling with an empty hand** to cycle its preferred move: Auto -> move 1 -> ... -> Auto (shown on the action bar, saved with the Mythling). A chosen move is used whenever it is off cooldown and the target is in reach; otherwise the Mythling falls back to its normal automatic pick, so it never idles. Logic: `core/MoveChoice.java`, tested by `MoveChoiceTest` (18,536 checks incl. "no choice = old behaviour"). Not compiled against Minecraft (`mobInteract` signature may need a small fix on first build). Rider-controlled move selection will be added with the mounts in Section 2.

# Overhaul step 1 - attack particle rework (NEW)
Builds on the existing custom attack-FX pipeline (server sends ONE small `attack_fx` packet, every client expands it identically with `core/FxPlanner`).
- **New identity layer `core/FxFlair.java`**: every species now has its own attack look. 8 signature patterns (spiral, crown of rays, cross, pillars, satellites, comet shower, petal bloom, ring lattice) chosen from the species id, so same-element species differ (test: 8 distinct looks across 45 FLAME species).
- **Families** change the particle vocabulary and add effects: DRAGON (cone of animated fire/energy breath, scale strands, huge ground impact), COSMIC (galaxies, nebulae, space-distortion implosions and rebound), ALIEN (orbs, wisps, spiral tendrils), ARMOR (hemisphere of metallic plates with glowing seams, defensive shockwave).
- **Hand-made ultimate for each of the 10 legendaries** (sun rays, black-hole implosion, quake, sound-wave rings, water spiral, aurora curtains, eruption, vine bloom, clock face with sweeping hand, crystal spikes) plus ready-made ultimates for the planned `ancient_cosmic_dragon`, `cosmic_dragon`, `alien_dragon`, `mace_colossus` (palettes included). These ids are RESERVED: use them when those species are added.
- **6 new original sprite sheets** (36 frames): galaxy, nebula, void, scale, crack, orb. `python3 tools/attackfx.py` regenerates all 25 kinds.
- **Ground cracks** race outward on area/heavy hits; **charge-ups** now include absorption/implosion for cosmic and dragon families.
- **Performance**: central clamp on size/life/delay, per-event caps (150/260/400), distance thinning to 0 at 72 blocks, live/queue caps, and NEW a limit of 10 (hard 16) attack events expanded per client tick (charge/accent dropped first).
- **Verified**: `FxTest` (now ~54,000 generated events across all species x styles x kinds x phases: bounded, finite, deterministic, unique ultimates, no vanilla particles in attack code) and the 15 other pure-Java suites all pass. **NOT verified**: nothing here was compiled against Minecraft or seen in game (the client classes `FxParticle`/`FxPlayer` change is tiny: a fixed start rotation and the event limiter). Sprite sheets were checked visually only as images.
- **Still vanilla**: non-attack effects in `MythlingEntity` (evolution, capture, form changes, ambient glow) and `BondTreatItem` hearts still use vanilla particles; the request covers attacks only, but say so if you want those converted too.

# Part 7 - Legendary summoning altars + 3 new legendaries (NEW)

**Legendaries no longer wake by walking up to a shrine.** You craft a Summoning Orb and use it on that legendary's own altar.
- **10 legendaries, 10 altars** (each its own structure, blocks and altar block). New: **Eldervine** (GROVE, vine-wyrm with a living flower crown, `shrine_greenheart` in Mossbell Hollow / Glimmerfen),
  **Horologon** (GEAR, clockwork sentinel with a working clock face, giant cogs and pendulum, `shrine_clockwork` in Tinkerwaste), **Scorvane** (VENOM, crystal scorpion with an arcing tail, `shrine_stinger` in Nettlewild Basin).
  Each has 6 moves (4 attacks + guard + heal), hand-built 72-102 part models, normal + shiny textures, and a shrine in the datapack.
- **Orb recipe** (`M G M / E S E / M G M`): 4 Mythlite Ingots, 2 rare vanilla items (per legendary, e.g. echo shards, heart of the sea, netherite scrap), 2 **Essence** of its type, 1 **Sigil**.
  - **Sigils** (10): a vault chest is buried under every altar holding the *next* legendary's sigil (the altars form a chain), plus a small chance in ordinary ruins/labs/sanctuaries/temples/wyrm ribcages.
  - **Essence** (10 types): dropped by powerful wild Mythlings (Epic 35%, Rare 8%) and by defeated legendaries. Data lives in `core/LegendarySummons.java`.
- **Ritual** (`core/SummonScript.java`, replayed by `world/SummonRitual.java`): 170 ticks, each legendary with its own geometry, own animated particles (a mote and an expanding ring, 20 new particle types, 80 frames), ramping light block, vanilla sound score, implosion, shockwaves, lightning, omen message.
  Orb is returned if the altar is destroyed or nobody is near; if the server stops mid-ritual the legendary appears immediately.
- **Boss fight:** wild legendaries get a boss health bar (colour by type, name + level). Defeating one drops 2-4 Essence, 5-12 Mythlite and a 25% chance of a sigil. Capture with the existing Legendary Orb still works (captured ones have no bar).
- Regenerate: `python3 tools/gen_assets.py && python3 tools/materials.py && python3 tools/summoning.py && python3 tools/datapack/gen_datapack.py`.
- **Verified:** all Java tests incl. new `SummonTest` (about 350 checks) and the datapack validator (1576 checks) pass. **NOT verified:** the Minecraft-facing code (`SummoningOrbItem`, `SummonRitual`, `LegendaryEncounters`, `ModParticles`, `MythParticle`, boss bar and loot in `MythlingEntity`/`ModLoot`) was never compiled or run; expect signature fixes on first build (likeliest: `SingleQuadParticle`/`getLayer`, `ParticleFactoryRegistry`, `ServerBossEvent`, `dropCustomDeathLoot`). Shrine layouts and sound choices have not been seen in-game. Custom `.ogg` sounds were not made (vanilla sounds are used).
- **Still not done from the big request:** lock-on targeting, rideable Mythlings, the Titan Dragon creature, particle/attack effects for non-legendary Mythlings, Mega/Max/Shiny effect variants.

---

# Mythlings (Fabric, Minecraft 26.2) - steps 1 to 4, step 6 (world) added, step 5 in progress

## Part 5 - world generation, spawning, legendary shrines (NEW)
- **Datapack** `datapack/mythlings_worldgen/` (own README): 15 biomes, 35 custom features, 12 structures incl. 7 legendary shrines, loot tables, world preset. Source: `tools/datapack/`.
- **Mod side** (`dev.mythlings.world`): `MythlingSpawns` (natural spawns + placement rules per species), `LegendaryEncounters` (wake a legendary at its shrine altar), `ModLoot` (orbs in datapack chests).
  Pure-Java rules in `core/Habitat.java` + `core/LegendarySites.java`, tested by `HabitatTest` (598 checks). Habitat tags ship in the mod (vanilla biomes) and in the datapack (custom biomes) and merge.
- Validate the datapack: `python3 tools/datapack/validate.py` (references, feature order, NBT templates, altar centring, mod/datapack coupling).
- Run all Java tests without a JDK install: `java -m jdk.compiler/com.sun.tools.javac.Main -d /tmp/out src/main/java/dev/mythlings/core/*.java src/test/java/*.java` then the `java -cp /tmp/out <Test>` list below (add `HabitatTest`).
- **Not compiled / not run in-game**: the three new `world/*` classes use Fabric/Minecraft APIs from memory (likeliest fixes: `key.identifier()` in `ModLoot`, `StructureManager.getStructureWithPieceAt`, `SpawnPlacements.register`). Datapack JSON/NBT formats are my best knowledge of 1.21.x and must be stamped with `set_versions.py`.
- **Still not done:** 98 of 115 transformation forms (Colossal, Primal, Ascended not started; 6/40 Mega, 5/30 MAX), evolution lines, GUI screens, per-species sounds.

---

Build: JDK 25, then `./gradlew build` (add the Gradle wrapper with `gradle wrapper --gradle-version 9.5.1`, or copy it from
fabric-example-mod branch 26.2). Run: `./gradlew runClient`.

**Status: the Minecraft-facing code (entities, items, blocks, networking, projectile, renderer, model) has NOT been compiled yet** - it was written
without access to the 26.2 mappings. Expect a first round of small signature fixes on the first `./gradlew build`; the files most
likely to need them are `client/MythlingModel.java`, `client/MythlingRenderer.java` (new `shouldShowName` / `getNameTag` overrides), `entity/MythlingEntity.java`,
`block/ModBlocks.java` (`DropExperienceBlock`, `useBlockDescriptionPrefix`), `net/CaughtPayload.java` + the `PayloadTypeRegistry` / `ServerPlayerEvents.COPY_FROM` / `FabricItemGroup` calls in `Mythlings.java`.
The plain-Java core (`dev.mythlings.core`) is compiled and unit tested.

## Tests (no Gradle needed, run from the repo root)
    mkdir -p /tmp/out && javac -d /tmp/out src/main/java/dev/mythlings/core/*.java src/test/java/*.java
    java -cp /tmp/out FxTest && java -cp /tmp/out CoreTest && java -cp /tmp/out CombatTest && java -cp /tmp/out Stage4Test \
      && java -cp /tmp/out Stage5Test && java -cp /tmp/out Stage5AssetTest && java -cp /tmp/out AnimTest && java -cp /tmp/out EvolutionTest && java -cp /tmp/out LevelTest && java -cp /tmp/out Stage6Test
Stage4Test also checks every species has a model spec + normal and shiny texture, valid part order, UVs inside the texture,
shiny textures that really differ, unique names/kits, and that legendaries out-stat and out-detail ordinary species.

## Try it in game (creative)
- `/summon mythlings:pipkin` (any species id). Shiny forced: `/summon mythlings:hush ~ ~ ~ {Shiny:1b}`.
- 10 basic orbs arrive on first join. Throw with right-click; success gives a Sealed Orb; right-click a block to release it.
- Orb recipes: basic, improved, advanced, rare. Legendary and Event orbs have no recipe on purpose.

## Step 3 (battles) - finished
- Real-time abilities (melee, ranged, area, self-guard, heal) with cooldowns, type chart, defence stat, temperaments, owner assist.
- NEW: outside attackers (players, arrows, vanilla mobs) are scaled by the species' defence stat; Mythling-vs-Mythling hits already
  include it and are not double counted. Shinies take 5% less and deal 10% more.
- NEW: an owned Mythling that would die **faints**: it returns to its owner as a Sealed Orb with 1 HP (dropped at its feet if the owner
  is offline). Owned Mythlings regenerate out of combat. Owners and their other Mythlings can no longer hurt it.

## Step 4b (the 520 roster, temperaments, 4 attacks) - done
- **496 new creatures** from 38 distinct body plans (`tools/roster_plans.py`: blob, jelly, ghost, spider, crab, snail, wheel, book, lantern,
  totem, crystal cluster, gear machine, ...). Each plan drives different animation roles (gait legs, wing flaps, wave tails, orbiting orbs,
  spinning cogs, rolling wheels), so they *move* differently as well as look different. Proportions, ornaments (ears, antennae, crests,
  prongs, spines, halos, tails) and palettes are seeded from the name, so re-running changes nothing. Every one has a normal and shiny texture.
  These are generated, composed from a hand-built parts kit: legendaries remain the hand-sculpted showpieces.
- **Every Mythling has exactly 4 attacks** (melee / ranged / area, always at least 3 different kinds). About 40% also carry one extra
  support move (heal or guard) on top. 156 new moves across all 12 types (`tools/roster_abilities.py`) plus 14 legendary signature moves.
  No two species share the same set of attacks, or the same animation signature.
- **Temperament mix**: new `NEUTRAL` (never approaches or starts fights, hits back if hurt). Roster: ~96 peaceful, 66 shy, 104 curious,
  121 neutral, 84 territorial, 49 aggressive. Rarer species lean territorial/aggressive.
- **Auralith buffed**: 150 HP / 125 ATK / 115 DEF / 95 SPD (was 120/110/95/90) and **0.9 knockback resistance**, the highest in the game.
  Knockback resistance is now an entity attribute for everyone, derived from defence, size and rarity (`Species.knockbackResistance()`).
- Regenerate: `python3 tools/roster.py && python3 tools/gen_assets.py && python3 tools/materials.py` (rewrites the `<generated:...>`
  blocks in Species/Ability/AbilityAnims, models and textures). Not done yet: evolution lines for the new species, natural spawning (step 6).

## Step 4 (creatures + shinies) - done
- 520 creatures: 24 handwritten (6 starters, 11 ordinary, 7 legendaries) plus **496 generated** by `tools/roster.py`. Each is its own EntityType
  with its own model JSON, texture and shiny texture.
- Legendaries (model parts, 256px textures, all with glow/vein/rune detail, ambient particles and unique shiny palettes):
  **Auralith** (216 parts, redesigned and ~40% bigger at 2.4 x 4.5 blocks: sunburst crown and swept horns, flame mane, sun-core breastplate, twin spinning halos, two-tier wings of light, floating sun-orb, ground sigil, orbiting shards), **Hush** (87: stepped moth wings
  with eyespots, crescent moon behind the hood, ribbons, motes), **Tumbledown** (73: layered strata mountain, crystals, boulder tail,
  two swinging lanterns), **Ostinato** (53: five counter-rotating rings, bells, tuning-fork spire, orbiting notes),
  **Oomphalo** (43: whale-snail with spiral shell, anglerfish lights, 8 tentacles, fins and fluke), **Nivalune** (65: aurora stag,
  branching ice antlers, trailing aurora ribbons, orbiting snowflakes), **Kilnagog** (49: walking furnace, glowing door, chimneys with
  flames, tongs, bellows, spinning cog). Ordinary creatures use 5-12 parts.
- Shiny: 1 in 512 on every spawn except releasing an orb (keeps its stored flag). Separate texture per creature, sparkle particles,
  +10% damage / -5% damage taken. Legendary shinies get fully different palettes (e.g. Kilnagog burns blue, Nivalune's aurora turns sunset).
- `tools/gen_assets.py` + `tools/legendaries.py` regenerate every model JSON, texture and lang entry (Python + Pillow) and validate them
  against `Species.java`. `tools/preview/*.png` are flat front/side silhouettes (they ignore rotation, so halos/antlers look flatter than in game).

## Step 4 finish: animations and attack animations - done
Every creature now animates in layers (all maths is plain Java in `core/AnimCurves.java`, unit tested by `AnimTest`; the model only applies it):
- **Attack animations: 16 styles, one per kind of move.** Melee: Lunge, Bonk (head slam), Whip (body twist + tail lash), Charge (crouch, then a real
  physical dash), Spin. Ranged: Spit (cheeks puff, head jerks), Beam (stand tall, brace, hold the shot), Burst (inflate, shudder, pop). Area:
  Slam (rear up, crash, squash), Flare (wings/arms spread). Defence/heal: Curl (hunker down), Mend (rise and sway).
  Every ability is mapped to a style in `core/AbilityAnims.java`; the test fails if one is missing.
- **Legendary-exclusive animations (4):** Decree (rises to full height, rings spin up), Cataclysm (leaps high, lands like a falling sky),
  Bastion (slow majestic guard), Reverie (floats upward in a slow turn). Ordinary species can never use them; each legendary shows at least two.
  Legendary moves also play a low charge-up sound and gather a ring of light before they land.
- **Telegraphed hits.** The effect now lands on the animation's impact frame, not instantly, so players can read a wind-up and dodge. Melee that
  is dodged hits air. Ranged re-checks line of sight at the impact frame. Fainting cancels a wind-up.
- **Idle personality:** each species gets a fixed fingerprint (breath rate, glance timing, tail twitch / body tilt / weight shift / shudder).
  Legendaries breathe slower and larger.
- **Locomotion:** running lean, jump stretch with tucked legs, fall with legs reaching down. **Hit reaction:** recoil, head thrown back, flinch.
- **Whole-body posing is done about the body centre**, not the model origin (otherwise pitching would swing the feet), via `AnimCurves.originFor`.
- Wings flare, tails lash, rings spin faster and legs tuck according to the part roles already in every model JSON, so all 24 creatures and all
  11 Mega/MAX forms pick the animations up with no model changes. Shiny forms are unaffected (same models, different textures).

Wiring: `MythlingEntity` syncs only the style and its start tick (clients derive progress from the game clock, no per-tick traffic).
`MythlingRenderState` carries style/progress/hurt/vertical speed; `MythlingModel.setupAnim` layers them.

Still unverified in-engine (not compiled): the new `rootPart.xScale/yScale/zScale` and `LivingEntity.hurtTime/hurtDuration` accesses are the likeliest
26.2 signature mismatches, next to the ones already listed below. Not done: swimming/flying movement poses (needs flight/water navigation first),
and species-specific sounds.

## Level system (1 to 160) - done
- `core/Levels.java` (pure Java, `LevelTest`). **Level 50 = the stats in `Species.java`** (x1.0), so old balance and old saves (no level, load as 50)
  are unchanged. Level 1 is ~x0.51, level 160 is x2.1 on HP, attack and defence. Speed scales gently (x0.85 to x1.33).
- XP per level = 30 + 4L + 0.02L^2: level 1 needs 34, level 159 needs 1172; ~83,000 XP in total to reach 160. At 160 XP stops.
- **Earning XP:** an owned Mythling that finishes off a wild Mythling gets XP from the foe's level and rarity (Legendary x5, shiny x1.5), scaled
  by the level gap (beating stronger foes pays more, farming weak ones pays little). Vanilla mobs give a small capped amount. Knocking out
  another player's Mythling gives nothing. Level-ups heal by the extra max health, play a sound and particles and show a message to the owner.
- **Wild levels by rarity:** Common 2-22, Uncommon 8-38, Rare 20-58, Epic 35-80, Legendary 90-120 (so a Legendary is a real fight even for a
  level-100 team). Higher-level wild Mythlings are harder to catch (x1.0 at level 1 down to x0.6 at 160).
- **Saved everywhere:** entity data, Sealed Orbs (level and XP survive capture/release) and evolution (the evolved species keeps level and XP).
  Level is synced to clients; names read "Name Lv.N".
- **Level evolutions:** `Trigger.LEVEL` (level 2 to 160). When a Mythling levels up past an evolution's level it evolves on the spot.
- Level display is now a nameplate (see Level visual below). Not done yet: a level GUI screen, XP candy items, level requirements for Mega/MAX forms, and
  level caps for obedience. Say if you want any of these.

## Evolution system (data + rules) - done, no lines added yet
- `core/Evolution.java`: evolution links as data. Triggers: LEVEL, ITEM, LOCATION, CONDITION, WINS.
  A species with no outgoing link is **final**, which includes creatures that never evolve. Add lines in the static block of that file.
- Rules checked by `EvolutionTest` (and re-checked on the real roster): max 3 stages, no cycles, one parent each, max 3 branches with different
  triggers, every step gains total stats and never lowers rarity, Legendaries never evolve, every link has a description.
- **Forms only on final species.** The validator rejects a Mega/MAX/etc. on a creature that still evolves, and `tryTransform` refuses it at
  runtime. Not every final species or Legendary has a form: a form exists only if it is listed in `Form.java`.
- `MythlingEntity.evolve(link)` (server) swaps in the evolved species keeping owner, shiny, health fraction and name. Nothing calls it yet:
  the item/location/wins triggers and the evolution info screen come with the first real evolution lines.
- Currently all 24 creatures are one-stage and final, so nothing in the game changes yet.

## Step 5 (transformations) - Mega and MAX started
- **Not every Mythling has a form.** Forms are data (`core/Form.java`): 6 Mega + 5 MAX so far, each belonging to one species.
  Mega: Kettlebum (steam locomotive), Murgle (frilled basilisk), Cragnash (fortress crab), Flickerwick (candelabra), Hexapuff
  (spore-queen mushroom), Pudgeon (storm bird). MAX: Mossbucket (tree-in-a-barrel), Snorbo (armoured sea behemoth), Dozzle
  (pillow mountain), Frostnoggin (glacier colossus), Lumbershrug (elder treant). Target is 40 Mega / 30 MAX; this is the first batch.
- **Forms change how it looks.** Every form is its own model (16-30 parts, authored at final size) with its own texture **and its own
  shiny texture**, plus its own spawn-in effects and aura (Mega = light spiral, MAX = shockwave ring + roar + type-coloured aura).
  Base body and form bodies live in one model; the synced variant decides which is drawn.
- **Stats/abilities:** Mega = +15-20% HP, ~+35% attack, 5 min; MAX = ~1.9x HP, +40% attack, slower, 90 s. Each form adds 2 exclusive
  abilities on top of the base kit. 10 minute cooldown after either ends. Fainting or being sealed ends the form.
- **Items (craftable but very hard to get; one is used up per transformation; right-click your own Mythling):**
  - Mega Core: 4 echo shards + 4 netherite ingots + 1 nether star (`ENE / NSN / ENE`).
  - MAX Crystal: 4 breeze rods + 4 diamond blocks + 1 heavy core (`BDB / DHD / BDB`) - the heavy core only comes from ominous vaults.
  - Using one on a species with no such form does nothing and the item is not consumed. Recipes are plain JSON in
    `data/mythlings/recipe/` and can be changed; durations/cooldowns are in `core/FormKind.java`.
- **Bug fixed along the way:** `shiny` was not synced to clients, so shiny textures would never have shown. Shiny and the active form
  are now synced entity data.
- Shiny forms keep the same body with a fully different palette. Transforming never loses shiny status.

## Mythlite and materials - done (Stage 6)
- **Mythlite** is a new overworld ore (teal-violet crystal in stone). Everything is animated (8-frame strips + `.mcmeta`).
  Blocks: Mythlite Ore, Deepslate Mythlite Ore (iron pickaxe or better, Fortune / Silk Touch work, glow faintly, drop XP), Block of Raw Mythlite,
  Block of Mythlite. Items: Raw Mythlite, Mythlite Ingot. Smelt/blast raw or ore into ingots; 9 ingots <-> block, 9 raw <-> raw block.
- **Generation:** two ore features (`data/mythlings/worldgen/...`): a regular vein (3 per chunk, y -64..32, peak near -16) and a rarer deep buried vein
  (y -64..-8). They are registered from the **mod** (Fabric `BiomeModifications`, all overworld biomes), so the mod works without the datapack.
  The future datapack's biomes only need to be in the `#minecraft:is_overworld` tag to get ore. Only newly generated chunks get ore.
- **Transformation items need Mythlite, not a level:** Mega Core = 4 Mythlite Ingots + 4 Echo Shards + Nether Star. MAX Crystal = 2 Blocks of Mythlite +
  2 Mythlite Ingots + 4 Breeze Rods + Heavy Core. Forms have **no level requirement** (`Form` has no level field; Stage6Test enforces it); the materials are the gate.
- A **Mythlings creative tab** lists the orbs, form items and all materials.
- Generated by `tools/materials.py` (run it **after** `tools/gen_assets.py`; it also owns the Mega Core / MAX Crystal recipes). Pure-Java list: `core/Materials.java`.

## Level visual + caught marker (visual only) - done
- Every Mythling in 24 blocks shows a nameplate: `<caught marker> Name [star if shiny]  Lv.N <8 pips>`.
  The level text and pips are tier-coloured (Fresh, Rising, Seasoned, Veteran, Elite, Champion, Mythic; 1 pip per 20 levels). Logic: `core/LevelBadge.java`.
- The marker is a gold filled circle if **you** have caught that species, a grey empty ring if not. It does nothing else: no stat, spawn or catch effect.
- Catches are stored as player tags `mythlings_caught/<species>` (`core/CaughtLog.java`), copied on respawn, and synced to that player's client only
  (`net/CaughtPayload`). Existing worlds start with nothing caught.

## Animations added in Stage 6
- **Capture sequence** (`core/CaptureSeq.java`): the Mythling spins and shrinks into the orb, the orb shakes 1-3 times with a rising click each shake, then it
  either settles (always 3 shakes, "Gotcha!") or breaks out (after 1, 2 or 3 shakes; 3 = "So close!") with a pop. The outcome is rolled when the orb hits and
  only revealed at the end. The Mythling is untouchable and frozen meanwhile; the orb stays on it. Clients play it from the game clock (2 synced ints).
- **Transformation animation (MORPH)** plays when a Mega/MAX starts and ends; **EVOLVE** plays on the evolved Mythling. Both telegraph with gathering particles.
- **Swimming pose** in water (horizontal lean, tail sway, paddling legs, surface bob) and **flying/hovering pose** for floating species (bob, bank, lean, wing beat).
- **Every item and block icon is animated**: Mythlite materials pulse/sweep, orbs and the form items shimmer (legendary, event, Mega Core and MAX Crystal faster).
- Animation checks: `AnimTest` (now 18 styles) and `Stage6Test` (capture pose is neutral at the ends, continuous, shrinks to a speck inside the orb).
- Still not done: GUI/screen animations (no screens exist), a wobbling orb sprite while it shakes (the shake is shown by sound and the creature), true swimming/flying
  *navigation* (the poses play, but species still path on land), species-specific sounds.

## Not done yet (honest list)
- Step 5 remainder: 34 more Mega, 25 more MAX, plus Colossal (20), Primal (15) and Ascended (15); legendary forms; evolution.
- Forms are triggered by item only: no transformation GUI/keybind yet, and no HUD timer. Form state is not shown in any screen.
- `renderer.scale()` override (cancels the entity scale so form models draw at their authored size) and `interactLivingEntity`
  are the likeliest signature mismatches on first compile.
- Natural spawning: species spawn only via `/summon` and released orbs. Spawn rules/biomes belong to step 6 (datapack + a small
  spawn-placement hook in the mod).
- Evolution: `Species` has no evolution data yet, so no evolution lines or stage-specific models.
- Flying/swimming: FLOAT species hover visually but walk on the ground (no flight/water navigation yet).
- Per-species hurt/attack/idle sounds (they currently use vanilla sound events).
- Models are cube-based and hand-authored in code; they are distinct but have not been looked at in-engine.
- Worldgen datapack (step 6), GUI screens beyond the planned ones.

## Part 6: Titan range terrain + evolution lines

**Terrain (datapack + `world/TitanSites`)**
- New biomes `wyrmspine_range` (the apex of the world's mountain terrain: lowest erosion, far inland, both ridge signs) and `wyrmspine_foothills`. Their climate boxes overlap no other biome (checked by `tools/datapack/validate.py`), so the range is never chopped up. 17 custom biomes, 13 structures now.
- New structure `wyrm_ribcage` (fossil dragon ribcage with `chests/wyrm` loot) in both Wyrmspine biomes. New features: wyrm boulders, bone spurs, basalt/ember veins, foothill heather.
- Tag `mythlings:titan_range`: datapack lists the apex biome, the mod lists vanilla peaks so the mod also works without the datapack.
- **One Titan site per world**: `TitanPlanner` (pure Java, `TitanTest`) picks a seed-hashed target 12,000-60,000 blocks out and scans (background thread) for the nearest real massif (summit >= y185, high ground on rings at 192/384 blocks), never beyond 95,000 blocks of the origin. Saved in `<world>/mythlings_titan.properties` (never rescanned; `status` PLANNED/ACTIVE/DEFEATED/NONE). Delete the file to rescan.
- The summit is shaped into a crown (radius 56 plateau, 44-block blend, 100 blocks of cleared sky) with an eyrie: nest, bone wall, six curved claw pillars, tusks, gold hoard. Applied once per chunk when it loads near a player.
- Creative-mode locator: `/mythlings titan`.
- NOT done yet: the Titan Dragon creature itself (entity, model, boss bar, riding). `TitanSites.markActive/markDefeated` are the hooks.

**Evolution (`tools/evolutions.py` -> `core/Evolution.java`)**: 214 links, 134 lines (91 two-stage, 43 three-stage), 348 of 513 non-legendary species evolve or are evolved into. Families are body plans; Mega/MAX bases stay final. Triggers all work: LEVEL, WINS (wild Mythlings beaten), CONDITION (day/night/rain/underground/high altitude), LOCATION (a type's habitat or the Wyrmspine range), ITEM (12 craftable Evolution Stones, right-click your Mythling). See `tools/evolutions_report.txt`.

**Verification status**: all pure-Java tests pass (`javac` + the 12 test classes) and the datapack validator passes (1475 checks). The Minecraft-facing Java (`TitanSites`, the `MythlingEntity` trigger code, `EvolutionStoneItem`) could NOT be compiled here (no Gradle/Minecraft access) and nothing has been run in game. Expect a few API-name fixes on first build; biome climate boxes and the Titan site thresholds (`TitanPlanner` constants) need an in-game look.


## Custom attack particles (overhaul step 1)

Mythling attacks no longer use vanilla particles. The server sends ONE small `attack_fx` packet per phase of an attack (charge-up, release,
accent) to players within 72 blocks; every client expands it into particles locally, so it is multiplayer-synchronised and cheap.

- `core/FxPlanner` (pure Java) turns an event into particles: every one of the 18 animation styles has its own wind-up and release, plus
  per-element signatures (stone debris, fire pillars, water crowns, tornadoes, ice spikes, lightning forks, sun rays, implosions, toxic clouds,
  petal spirals, spinning cogs). Projectiles get glow cores, corkscrew fragments and following trails; beams get an outer layer, an animated core
  and helical strands; area attacks get layered ground shockwaves; guards build rotating metallic plates and a defensive pulse; heals spiral upward.
- Legendary-only styles (ultimates), legendary species, Mega and MAX add extra layers and bigger particle budgets; Shiny hue-shifts the colours.
  Legendaries throw attacks in their own palette (`core/FxTheme`).
- Performance: hard caps per effect (150 / 260 / 400), distance thinning (full under 28 blocks, nothing past 72), filler particles dropped first,
  queue and live-particle caps and a per-tick spawn cap in `client/FxPlayer`.
- 19 particle kinds (glow, star, spark, ember, drop, bubble, leaf, wisp, cog, arc, ring, streak, chunk, flake, shard, rune, plate, swirl, flare),
  each with 6 animation frames drawn by `tools/attackfx.py` (white sprites, tinted per element at runtime). Preview: `tools/preview/attackfx_sheet.png`.
- Checks: `FxTest` (every style x ability kind x element x phase stays bounded and finite, determinism, distance thinning, form scaling, wire
  format, asset completeness, and that the attack code contains no vanilla particles).
- Not changed yet: ambient idle auras, evolution/capture bursts and the summoning ritual still use their existing particles (they are not attacks).

## Session 4 (offline: no network, so NOT built)
- Gradle could not run (no network; `gradle wrapper` also failed offline), so tasks 1 (build/smoke test) and all in-game QA remain open. Minecraft-facing code is still never compiled.
- All 22 pure-Java suites pass; `tools/datapack/validate.py` passes (1580 checks).
- New pure-Java core, tested, NOT yet wired into Minecraft code:
  - `core/StructurePlanner` (+StructurePlannerTest): seed-planned guarantee of >= 6 per structure type; `plan(seed,type,found,6,placeable)` returns the positions to add. Wiring: a server-side scan of existing structures, then place the missing ones (like TitanSites).
  - `core/SpawnScaling` (+SpawnScalingTest): wild level from distance, nearby players' average level, world age and rarity. Wiring: call from MythlingSpawns/finalizeSpawn.
  - `core/FightTactics` (+FightTacticsTest): target priority, retreat/heal/guard stance, friendly-fire check, group commit. Wiring: use in the fight goal.
- Wired (uncompiled): `MythlingEntity.finalizeSpawn` caps non-legendary wild levels with `SpawnScaling` (distance from origin + world day). Player-average term not wired yet (passes 0).
- `core/LoreText` (+LoreTextTest, passes for all 1005 species): scanner field note = species blurb + type/temperament/rarity lore lines. Wired into `ScannerItem` (uncompiled). Legendary vault books and Titan lectern text are still not written.
- `core/LoreBooks` (+LoreBooksTest): 10 legendary vault fragments + 2 Titan lectern books, page-length validated. Text only; loot-table / lectern wiring still to do (needs the 26.2 written-book component format, check in game).
- Datapack structure spacing tightened by hand in all 16 structure_set JSONs (shrines 30/14 -> 20/9, others about 20% denser), also in the standalone pack. gen_datapack.py still must not be re-run. This only raises counts; the >= 6 guarantee still needs StructurePlanner wired in. Needs a NEW world.
- Wired (uncompiled): `AbilityAttackGoal` uses `FightTactics.stance` so owned Mythlings at <=20% HP fall back toward the owner (still fire usable moves). Target priority, friendly-fire check and group commit are not wired yet.
- Wired (uncompiled): `world/StructureGuarantee` (registered in Mythlings.java). New world: plans 6 land spots per structure type (16 types) with `StructurePlanner`, saves them to `mythlings_structures.properties`, and pastes the type's template (`data/mythlings/structure/<type>.nbt`, from the datapack) when a player comes within 140 blocks. These are IN ADDITION to the natural random_spread ones. Needs the worldgen datapack enabled. Placement uses the 1.21-era `StructureTemplate.placeInWorld` signature (check on first build); no biome check (land only), so a shrine may land in a biome that does not suit it.
- Wired (uncompiled): `OwnerAssistGoal` now also considers mobs near the owner that target the owner or the Mythling and picks with `FightTactics.pickTarget` (owner's attackers first). Friendly-fire check and group `commit` still not wired.
- Wired (uncompiled): `MythlingEntity.tryAbility` skips AREA/RANGED moves for owned, unridden Mythlings when the owner or a sibling Mythling would be hit (`FightTactics.friendlyFireRisk`); it then tries again next tick (a melee/auto pick may follow). Group `commit` is still not wired. Note: `pick` is now an explicit `Optional<Ability>`.
- New items (uncompiled): `revive_feather` (ReviveItem: use with a Sealed Orb in the other hand, sets its stored health to full; recipe feather+healing berry+glowstone dust+mythlite ingot) and `listeners_journal` (JournalItem: right-click shows caught species by rarity and the Choir count from the CaughtLog player tags; recipe book+mythlite ingot+ink sac). Models, item defs, lang, recipes and 16x16 textures added. Saddle NOT added: riding is empty-hand by design and changing that touches the ride code; decide first whether a saddle should be required.

## Session 4b: roster 1158 + the Blackhole
- **Roster grew to 1158 species** (+152 generated, `tools/roster_names3.py`, 4 per body plan, appended after the first two rosters; old species verified unchanged, old textures pixel-identical). Regenerated with `roster.py`, `gen_assets.py`, `mounts.py`, `materials.py`, `summoning.py` (`evolutions.py` was run too; it reported 214+ links and no errors). The new 152 have no hand-tuned review.
- **Blackhole** (`blackhole`, LEGENDARY, SHADE, floating, 140/135/110/70, 4.1 blocks tall): hand-built model (`tools/blackhole.py`: lightless core in nested shells, 3 orbiting accretion rings of 42 slabs, polar jets, lit forward rim), normal + shiny textures, FX theme, 4 new moves (Gravity Well, Singularity, Spaghettify, Event Horizon, using the legendary-only DECREE/CATACLYSM animations) + Veil Mend. It is NOT part of the Choir: no shrine, sigil or summoning orb. For now it is obtained only with `/mythlings summon blackhole` (or an orb/egg you add later); a proper ritual is open. Tests adjusted: 11 legendaries, Habitat/Summon tests exempt it from the shrine/chain rules.
- All 22+ Java suites pass and the datapack validator passes (1580). Still NOT compiled against Minecraft or seen in game; the Blackhole's ring orbit and shell sway are untested visually in game.
