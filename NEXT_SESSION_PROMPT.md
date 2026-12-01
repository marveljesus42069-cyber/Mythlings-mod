> Session 7: see README "Session 7" (catch/switch/2-vs-1, Learnset, real move names). FIRST: `./gradlew build` and fix signatures in world/BattleServer, client/BattleScreen, MythlingEntity hooks; then in-game test a 2-vs-1, a switch, a catch.

# Prompt for the next session (Mythlings, Fabric, MC 26.2)

> Session 4 update: see README "Session 4". Still open: build, wiring of StructurePlanner/SpawnScaling/FightTactics, items, species, lore, all in-game QA.

Context: /mnt/user-data/uploads has the mod (mythlings-mod, step 2c) and the newer worldgen datapack (v4, already copied into mythlings-mod/datapack/mythlings_worldgen). READ README.md and LORE.md first. Pure-Java core tests run with: `java -m jdk.compiler/com.sun.tools.javac.Main -proc:none -d /tmp/out src/main/java/dev/mythlings/core/*.java src/test/java/*.java` then `java -cp /tmp/out <Test>` (NamingTest is new). The Minecraft-facing code has NEVER been compiled. Work needs network access for Gradle/Loom (check network settings first).

## Already done last session
- gradle.properties: loader_version=0.19.5 (confirm Fabric API + Loom versions match at fabricmc.net/develop; if "0.19.5" meant something else, fix).
- Fight AI: owned Mythlings leash to 14 blocks from owner, hold distance capped at 7, gentler strafe, horizontal speed cap (not during dashes). Untested in game.
- Nameplate health bar (core/HealthBar.java, renderer appends it) and personal names for cosmic_dragon / alien_dragon (core/DragonNames.java, set via setCustomName in finalizeSpawn). Untested in game.
- TitanPlanner now has titanCount(seed) 3..5, target(seed,i,n), findAll(...) (tested on synthetic terrain). NOT yet wired into world/TitanSites.java.
- Datapack replaced with v4. tools/datapack/validate.py reports 20 stale failures (biomes now have no mod entity refs); update the validator, do not revert the pack.
- LORE.md draft 1.

## Also done in the second pass (all 19 pure-Java suites pass; nothing compiled against Minecraft)
- #2 Spawning: core/Habitat now has Realm (OVERWORLD/NETHER/END) and Band.REALM (no sky/day needed). 42 Nether + 47 End species chosen by id hash (never epic/legendary); tags habitat/nether and habitat/end (mod + datapack). Remaining: check MythlingSpawns placement in Nether/End in game, add dedicated Nether/End models if wanted, and fix DUPLICATE SPAWNS: v4 biome JSONs already list 209 Mythlings in `spawners`, while MythlingSpawns also adds them through BiomeModifications. Pick one source.
- #3 Item audit (static): all 85 item definitions have models and lang; no broken references. Recipe-less items are loot-only by design (sigils, essences, titan_fragment, rare_evolution_stone, ancient_transformation_fragment, cosmic_core, dragon_heart); event_orb and sealed_orb have no obtain path yet. No new items added. Still wanted: saddle, Listener's Journal, revive item, a Titan-drop path for titan_fragment.
- #8 Particles: new world/MythFx.java maps every vanilla particle in MythlingEntity, BondTreatItem and RideController to the mod's fx_* sprites. Generic spawns use FxParticle's untinted fallback; add per-type tint if they look wrong. A dedicated heart sprite does not exist (glow is used).
- validate.py: the 'no mod entity/item refs' checks are now informational because the v4 pack needs the mod.

## Third pass (done, still uncompiled)
- Duplicate spawners removed from v4 biome JSONs. TitanSites now handles 3-5 sites. Roster grown to 1005 species (generated names are plain stem+ending combos: review for ugly ones, e.g. 'Dribbzy'). The 480 new species have no hand-tuned moves/evolution review, no lore text, and the mount table was regenerated automatically.
- Datapack `gen_datapack.py` must not be re-run (v4 is hand-fixed).
- Still not done: hard structure guarantee, Titan creature, items expansion, riding/dragon polish, compile + in-game QA.

## Tasks, in order
1. **Build**: add Gradle wrapper (9.5.1), run `./gradlew build`, fix every signature error (likeliest listed in README), then `runClient`/`runServer` smoke test. Keep fixing until it launches and a Mythling spawns and renders.
2. **Spawning audit + fix** incl. Nether and End species: check world/MythlingSpawns.java and core/Habitat.java against SpawnCoverageTest; every one of the 525 species must have a reachable habitat in Overworld, Nether or End; add Nether/End species and rules (biome tags minecraft:is_nether/is_end); log a coverage report.
3. **Item system audit + expansion**: existing classes are BondTreatItem, BoostItem, CureItem, EvolutionStoneItem, ExperienceCrystalItem, FormItem, HealItem, OrbItem, ScannerItem, SealedOrbItem, SummoningOrbItem (ModItems has 14 registrations). Check each (recipes, lang, models, tests, loot) BEFORE adding new ones. Then add: saddle/riding gear, Listener's Journal, revive item, stat/move items as sensible.
4. **Fights**: verify the leash/speed fix in game (nobody should sprint out of sight). Keep optional move choice (sneak+right-click) and add a clean in-fight chooser (keybind/radial) for the owner; make AI smarter (target priority, retreat when low HP, use heal/guard moves, avoid friendly fire, group tactics). Verify health bar and dragon names in game; consider a real bar texture instead of glyphs.
5. **World gen**: wire TitanPlanner.findAll into TitanSites (persist a LIST of sites, migrate the old single-site save, per-site chunk shaping and Titan spawn; 3-5 titans/world). Guarantee AT LEAST 6 of every structure type per world: random_spread can't guarantee that, so add a seed-planned guarantee like the Titans (scan, place missing ones near spawn-ring targets) plus tighter spacing, and a test. Scale spawn levels with progression (distance from spawn, player average level, days). Add ~480 new species: extend tools/roster*.py (all generated: models, textures, moves, lang, habitats), then rerun generators and tests (Stage4Test species count assertion currently 525).
6. **Space dragons finish**: Mega/MAX forms, rider pose, ancient_cosmic_dragon, custom sounds, make sure names/health bar show for each.
7. **Riding polish**: rider pose, saddle, ride HUD, dismount placement, tune SEAT_SINK, water/hover mounts in game.
8. **Vanilla particles**: replace remaining ParticleTypes use (evolution, capture, form change, ambient glow in MythlingEntity, BondTreatItem hearts, legendary END_ROD at ~line 200) with the custom FX pipeline.
9. **Final QC**: all 19 Java suites, datapack validator, `./gradlew build`, a 10-minute in-game soak test, update README.
10. **Lore**: expand LORE.md into in-game content: scanner flavour text per species, legendary vault books, Titan lectern text.

Be honest in README about what was compiled vs seen in game.
