package dev.mythlings.world;

import dev.mythlings.Mythlings;
import dev.mythlings.core.Habitat;
import dev.mythlings.core.SpawnDirector;
import dev.mythlings.entity.MythlingEntity;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.Heightmap;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Keeps wild Mythlings around every player (overworld surface and water). Decisions come from {@link SpawnDirector} and {@link Habitat}
 * (pure Java, tested); this class only picks positions and asks the same spawn-placement rules the vanilla spawner would use.
 */
public final class MythlingSpawner {
    private MythlingSpawner() {}

    private static final Map<String, TagKey<Biome>> TAGS = new java.util.HashMap<>();
    private static TagKey<Biome> tag(String path) { return TAGS.computeIfAbsent(path, p -> TagKey.create(Registries.BIOME, Mythlings.id(p))); }

    public static void register() {
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            if (server.getTickCount() % SpawnDirector.INTERVAL != 0) return;
            for (ServerPlayer p : server.getPlayerList().getPlayers()) {
                if (p.isSpectator() || !(p.level() instanceof ServerLevel level)) continue;
                if (level.dimension() != net.minecraft.world.level.Level.OVERWORLD) continue;
                try { cycle(level, p); } catch (RuntimeException e) { org.slf4j.LoggerFactory.getLogger("mythlings").warn("spawner cycle failed", e); }
            }
        });
    }

    private static void cycle(ServerLevel level, ServerPlayer p) {
        int nearby = level.getEntitiesOfClass(MythlingEntity.class, p.getBoundingBox().inflate(SpawnDirector.CAP_RADIUS), m -> !m.isOwned()).size();
        int spawned = 0;
        var rnd = level.getRandom();
        java.util.Random jr = new java.util.Random(rnd.nextLong());
        for (int attempt = 0; attempt < SpawnDirector.ATTEMPTS && SpawnDirector.wantsMore(nearby) && spawned < SpawnDirector.MAX_PER_CYCLE; attempt++) {
            double ang = rnd.nextDouble() * Math.PI * 2, dist = SpawnDirector.MIN_DIST + rnd.nextDouble() * (SpawnDirector.MAX_DIST - SpawnDirector.MIN_DIST);
            int x = (int) Math.floor(p.getX() + Math.cos(ang) * dist), z = (int) Math.floor(p.getZ() + Math.sin(ang) * dist);
            if (!level.hasChunkAt(new BlockPos(x, 64, z))) continue;
            int top = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
            BlockPos pos = new BlockPos(x, top, z);
            boolean water = level.getFluidState(pos.below()).is(FluidTags.WATER);
            if (water) pos = new BlockPos(x, level.getHeight(Heightmap.Types.OCEAN_FLOOR, x, z), z);
            var biome = level.getBiome(pos);
            long clock = level.getOverworldClockTime();
            boolean sky = level.canSeeSky(pos);
            int sea = level.getSeaLevel();
            List<Habitat.Rule> cands = new ArrayList<>();
            for (Habitat.Rule r : Habitat.allRules()) {
                if (!SpawnDirector.spawnerHandles(r)) continue;
                if ((r.band() == Habitat.Band.WATER) != water) continue;
                boolean inTag = false;
                for (String t : r.tags()) if (biome.is(tag(t))) { inTag = true; break; }
                if (!inTag || (r.customOnly() && !biome.is(tag(Habitat.CUSTOM_BIOMES_TAG)))) continue;
                if (!Habitat.fits(r, clock, sky, water, pos.getY(), sea)) continue;
                cands.add(r);
            }
            var pick = SpawnDirector.pick(cands, jr);
            if (pick.isEmpty()) continue;
            EntityType<?> type = Mythlings.SPECIES_TYPES.get(pick.get().species().id());
            if (type == null) continue;
            int n = SpawnDirector.groupSize(pick.get(), nearby, jr);
            for (int i = 0; i < n; i++) {
                BlockPos at = i == 0 ? pos : pos.offset(rnd.nextInt(5) - 2, 0, rnd.nextInt(5) - 2);
                if (type.spawn(level, at, EntitySpawnReason.NATURAL) != null) { nearby++; spawned++; }
            }
        }
    }
}
