# FrameSaver 2.1.0 (Minecraft Java 26.2, Fabric)

Client-side only. Fabric Loader 0.19.5 or newer. Fabric API is not needed.

| Setting in config/framesaver.json | Default | What it does |
|---|---|---|
| backgroundFps | 15 | FPS cap while the window is not focused |
| itemDistance | 24 | Draw distance for dropped items |
| experienceOrbDistance | 24 | Draw distance for XP orbs |
| itemFrameDistance | 48 | Draw distance for item frames (and maps in them) |
| armorStandDistance | 48 | Draw distance for armor stands |
| paintingDistance | 64 | Draw distance for paintings |
| blockEntityDistance | 48 | Draw distance for chests, signs, banners, heads, shulker boxes, pots |
| mobDistance | 80 | Draw distance for normal mobs, so that a high render distance does not add more of them |
| maxNewParticlesPerTick | 400 | Particle burst limit |
| maxDropsDrawn | 256 | Most dropped items and XP orbs drawn at once |
| targetFps | 60 | Below 80% of this, the draw distances above shrink step by step (down to 40%) until the FPS recovers |
| hideBehindWalls | true | Skip mobs, decorations, chests and signs completely behind solid blocks |

Set a number to 0, or `hideBehindWalls` to false, to turn a feature off. Edits apply while the game runs.
Named or glowing entities are always drawn. The wall check skips players and mobs from other mods.

## High render distance
FrameSaver only removes the extra mobs and objects. The far terrain itself still costs FPS, so use it with
Sodium (faster terrain) and Distant Horizons (simplified far terrain). Keep Simulation Distance low (5 to 8).

## Build
Push this folder to a GitHub repository. The workflow in `.github/workflows/build.yml`
builds the jar (download the `framesaver-jar` artifact from the Actions run) and then
tests it in a real game. Locally: Java 25 and Gradle 9.8.2, then `gradle build`.
