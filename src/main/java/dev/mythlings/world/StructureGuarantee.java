package dev.mythlings.world;

import dev.mythlings.Mythlings;
import dev.mythlings.core.StructurePlanner;
import dev.mythlings.core.StructurePlanner.Pos;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.storage.LevelResource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

/**
 * Guarantees at least {@link StructurePlanner#MIN_PER_TYPE} of every Mythlings structure per world, on top of the natural random_spread ones.
 * <ol>
 *   <li>First start of a world: a background thread asks {@link StructurePlanner} for 6 spots per type (land only, near the spawn ring) and
 *       saves them to {@code <world>/mythlings_structures.properties} (key {@code type.i = x,z,placed}).</li>
 *   <li>Every second, for each unplaced spot with a player within {@link #NEAR} blocks, the type's template ({@code data/mythlings/structure/<type>.nbt})
 *       is pasted on the surface and the spot is marked placed.</li>
 * </ol>
 * UNCOMPILED: written against the 1.21-era StructureTemplate API; check signatures when the project is first built.
 */
public final class StructureGuarantee {
    private StructureGuarantee() {}
    private static final Logger LOG = LoggerFactory.getLogger("mythlings/structures");
    public static final String FILE = "mythlings_structures.properties";
    static final int NEAR = 140, PASS_EVERY = 40, SEA = 63;
    public static final List<String> TYPES = List.of("hushwood_temple", "lullabloom_sanctuary", "monolith", "mossbell_ruins", "shrine_cairn", "shrine_choir",
            "shrine_clockwork", "shrine_dawnspire", "shrine_forge", "shrine_greenheart", "shrine_henge", "shrine_moonless", "shrine_spiral", "shrine_stinger",
            "tinker_lab", "wyrm_ribcage",
            "wishing_well", "trainer_camp", "lookout_tower", "crystal_grotto", "scrap_workshop",
            // session 10: landmarks with named NPCs (core/Characters)
            "archive_ruins", "battle_arena", "hermit_hut", "ranger_station", "fossil_quarry", "star_observatory", "fishers_pier", "poacher_camp",
            "nursery_garden", "memorial_grove", "caravan_camp", "prospector_dig", "wanderers_inn");

    public record Found(String type, int x, int z) {}
    /** Nearest planned spot whose type starts with {@code prefix} (server thread only). Used by GUIDE characters. */
    public static java.util.Optional<Found> nearest(String prefix, double x, double z) {
        Spot best = null; double bd = Double.MAX_VALUE;
        for (Spot s : spots) {
            if (!s.type().startsWith(prefix)) continue;
            double d = Math.hypot(s.x() - x, s.z() - z);
            if (d < bd) { bd = d; best = s; }
        }
        return best == null ? java.util.Optional.empty() : java.util.Optional.of(new Found(best.type(), best.x(), best.z()));
    }

    private record Spot(String type, int x, int z, boolean placed) {}
    private static final List<Spot> spots = new ArrayList<>();     // server thread only
    private static volatile Thread planner;
    private static volatile boolean stopping;

    public static void register() {
        ServerLifecycleEvents.SERVER_STARTED.register(StructureGuarantee::onStart);
        ServerLifecycleEvents.SERVER_STOPPING.register(s -> { stopping = true; save(s); });
        ServerTickEvents.END_SERVER_TICK.register(s -> { if (s.getTickCount() % PASS_EVERY == 0) pass(s); });
    }

    private static Path file(MinecraftServer s) { return s.getWorldPath(LevelResource.ROOT).resolve(FILE); }

    private static void onStart(MinecraftServer server) {
        stopping = false; spots.clear();
        Path f = file(server);
        if (Files.exists(f)) {
            Properties p = new Properties();
            try (Reader r = Files.newBufferedReader(f)) { p.load(r); } catch (IOException e) { LOG.warn("Could not read {}: {}", f, e.toString()); return; }
            for (String k : p.stringPropertyNames()) {
                String[] v = p.getProperty(k).split(",");
                int dot = k.lastIndexOf('.');
                if (dot < 0 || v.length < 3) continue;
                try { spots.add(new Spot(k.substring(0, dot), Integer.parseInt(v[0].trim()), Integer.parseInt(v[1].trim()), Boolean.parseBoolean(v[2].trim()))); }
                catch (NumberFormatException e) { LOG.warn("Bad entry {}", k); }
            }
            LOG.info("Structure guarantee: {} planned spots loaded ({} placed)", spots.size(), spots.stream().filter(Spot::placed).count());
            Set<String> have = new HashSet<>(); for (Spot sp : spots) have.add(sp.type());
            List<String> missing = new ArrayList<>(TYPES); missing.removeAll(have);
            if (!missing.isEmpty()) startPlan(server, missing);     // worlds made before a structure existed get its guaranteed spots on the next start
            return;
        }
        startPlan(server, TYPES);
    }

    private static void startPlan(MinecraftServer server, List<String> types) {
        ServerLevel level = server.overworld();
        final long seed = level.getSeed();
        final ChunkGenerator gen = level.getChunkSource().getGenerator();
        final RandomState random = level.getChunkSource().randomState();
        StructurePlanner.Placeable land = (x, z) -> gen.getBaseHeight(x, z, Heightmap.Types.WORLD_SURFACE_WG, level, random) > SEA + 1;
        Thread t = new Thread(() -> {
            List<Spot> out = new ArrayList<>();
            try { for (String type : types) for (Pos p : StructurePlanner.plan(seed, type, List.of(), StructurePlanner.MIN_PER_TYPE, land)) { if (stopping) return; out.add(new Spot(type, p.x(), p.z(), false)); } }
            catch (RuntimeException e) { LOG.error("Structure planning failed", e); return; }
            server.execute(() -> { spots.addAll(out); save(server); LOG.info("Structure guarantee planned {} spots for {} types", out.size(), types.size()); });
        }, "mythlings-structure-plan");
        t.setDaemon(true); planner = t; t.start();
    }

    private static void pass(MinecraftServer server) {
        if (spots.isEmpty()) return;
        ServerLevel level = server.overworld();
        for (int i = 0; i < spots.size(); i++) {
            Spot s = spots.get(i);
            if (s.placed()) continue;
            boolean near = false;
            for (ServerPlayer p : level.players()) if (Math.hypot(p.getX() - s.x(), p.getZ() - s.z()) < NEAR) { near = true; break; }
            if (!near) continue;
            if (place(server, level, s)) { spots.set(i, new Spot(s.type(), s.x(), s.z(), true)); save(server); }
            return;                                          // at most one structure per pass
        }
    }

    private static boolean place(MinecraftServer server, ServerLevel level, Spot s) {
        var opt = server.getStructureManager().get(Mythlings.id(s.type()));
        if (opt.isEmpty()) { LOG.warn("No template for {}", s.type()); return true; }     // nothing to retry
        var template = opt.get();
        var size = template.getSize();
        int y = level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, s.x(), s.z());
        BlockPos origin = new BlockPos(s.x() - size.getX() / 2, y - 3, s.z() - size.getZ() / 2);   // same -3 start height as the jigsaw pools
        boolean ok = template.placeInWorld(level, origin, origin, new StructurePlaceSettings().setRotation(Rotation.NONE), level.getRandom(), 2);
        LOG.info("Guaranteed {} placed at x={} z={} ok={}", s.type(), s.x(), s.z(), ok);
        return ok;
    }

    private static void save(MinecraftServer server) {
        if (spots.isEmpty()) return;
        Properties p = new Properties(); Map<String, Integer> n = new HashMap<>();
        for (Spot s : spots) p.setProperty(s.type() + "." + n.merge(s.type(), 1, Integer::sum), s.x() + "," + s.z() + "," + s.placed());
        try (Writer w = Files.newBufferedWriter(file(server))) { p.store(w, "Mythlings guaranteed structures"); } catch (IOException e) { LOG.warn("Could not save {}: {}", FILE, e.toString()); }
    }
}
