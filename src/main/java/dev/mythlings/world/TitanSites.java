package dev.mythlings.world;

import com.mojang.brigadier.context.CommandContext;
import dev.mythlings.Mythlings;
import dev.mythlings.core.TitanPlanner;
import dev.mythlings.core.TitanPlanner.Saved;
import dev.mythlings.core.TitanPlanner.Site;
import dev.mythlings.core.TitanPlanner.Status;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.core.QuartPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.storage.LevelResource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Properties;

/**
 * The world's one Titan site: finds it, remembers it, and shapes the mountain crown (the eyrie) the Titan will live on.
 * All decisions are made by {@link TitanPlanner} (pure Java, tested). This class only connects it to Minecraft:
 * <ol>
 *   <li><b>Find</b> (once per world, background thread): scans the overworld generator (surface height + biome tag `mythlings:titan_range`)
 *       for the massif nearest to the seed's target point, within 100,000 blocks. No chunks are loaded and the server is not blocked.</li>
 *   <li><b>Save</b>: the result goes to {@code <world>/mythlings_titan.properties}. If that file exists the scan never runs again, so a second
 *       Titan can not be created. ({@code status=NONE} is saved too when the world has no suitable mountains.)</li>
 *   <li><b>Shape</b>: when a chunk inside the footprint is loaded, the summit is flattened into a crown, blended into the mountain, the sky above
 *       is cleared for a flying giant, and the eyrie is built. One chunk per pass, each chunk exactly once (recorded in the file).</li>
 * </ol>
 * The Titan creature itself is a later step; {@link #markActive}/{@link #markDefeated} are the hooks it will use.
 */
public final class TitanSites {
    private TitanSites() {}
    private static final Logger LOG = LoggerFactory.getLogger("mythlings");
    private static final String FILE = "mythlings_titan.properties";
    private static final int PASS_EVERY = 20;               // ticks between shaping passes
    private static final int CHUNKS_PER_PASS = 2;
    /** setBlock flags: 2 = send to clients, 16 = no neighbour shape updates, 32 = no item drops when replacing plants/snow. */
    private static final int FLAGS = 2 | 16 | 32;

    private static final List<Saved> sites = new ArrayList<>();      // server thread only: 3 to 5 Titans per world
    private static volatile Thread scan;
    private static volatile boolean stopping;
    private static final Map<String, BlockState> STATES = new HashMap<>();
    private static final String MARKER = "mythlings_titans.properties";   // written once the whole set has been planned

    public static Optional<Saved> current() { return sites.isEmpty() ? Optional.empty() : Optional.of(sites.get(0)); }
    public static List<Saved> all() { return List.copyOf(sites); }

    public static void register() {
        ServerLifecycleEvents.SERVER_STARTED.register(TitanSites::onStart);
        ServerLifecycleEvents.SERVER_STOPPING.register(server -> { stopping = true; save(server); });
        ServerTickEvents.END_SERVER_TICK.register(server -> { if (server.getTickCount() % PASS_EVERY == 0) pass(server); });
        CommandRegistrationCallback.EVENT.register((dispatcher, registries, env) ->
                dispatcher.register(Commands.literal("mythlings").then(Commands.literal("titan").executes(TitanSites::commandLocate))));
    }

    // ------------------------------------------------------------------ find + save
    private static Path file(MinecraftServer server, int i) {
        return server.getWorldPath(LevelResource.ROOT).resolve(i == 0 ? FILE : "mythlings_titan_" + i + ".properties");
    }

    private static void onStart(MinecraftServer server) {
        stopping = false; sites.clear();
        ServerLevel level = server.overworld();
        for (int i = 0; i < TitanPlanner.MAX_TITANS; i++) {
            Path f = file(server, i);
            if (!Files.exists(f)) break;
            Properties p = new Properties();
            try (Reader r = Files.newBufferedReader(f)) { p.load(r); } catch (IOException e) { LOG.warn("Could not read {}: {}", f, e.toString()); }
            Optional<Saved> s = Saved.fromProperties(p);
            if (s.isEmpty()) { LOG.warn("{} is unreadable; ignoring it.", f); break; }
            if (s.get().status() != Status.NONE) sites.add(s.get());
            else if (i == 0) { /* old "no site" marker: fall through to a fresh scan for the whole set */ break; }
        }
        boolean complete = Files.exists(server.getWorldPath(LevelResource.ROOT).resolve(MARKER));
        LOG.info("Titans loaded: {} site(s), plan complete={}", sites.size(), complete);
        if (!complete) startScan(server, level);        // new world, or an old one-Titan world that gets its extra Titans now
    }

    private static void startScan(MinecraftServer server, ServerLevel level) {
        final long seed = level.getSeed();
        final ChunkGenerator gen = level.getChunkSource().getGenerator();
        final RandomState random = level.getChunkSource().randomState();
        final TagKey<Biome> range = TagKey.create(Registries.BIOME, Mythlings.id("titan_range"));
        final List<Site> existing = new ArrayList<>(); for (Saved s : sites) existing.add(s.site());
        TitanPlanner.Terrain terrain = new TitanPlanner.Terrain() {
            @Override public int surface(int x, int z) { return gen.getBaseHeight(x, z, Heightmap.Types.WORLD_SURFACE_WG, level, random) - 1; }
            @Override public boolean isRange(int x, int y, int z) {
                return gen.getBiomeSource().getNoiseBiome(QuartPos.fromBlock(x), QuartPos.fromBlock(y), QuartPos.fromBlock(z), random.sampler()).is(range);
            }
        };
        Thread t = new Thread(() -> {
            long t0 = System.currentTimeMillis();
            List<Site> found;
            try { found = TitanPlanner.findAll(seed, terrain, () -> stopping, existing); }
            catch (RuntimeException e) { LOG.error("Titan scan failed", e); return; }
            if (stopping) return;
            server.execute(() -> {
                for (int i = existing.size(); i < found.size(); i++) sites.add(Saved.planned(seed, found.get(i)));
                save(server);
                try { Files.writeString(server.getWorldPath(LevelResource.ROOT).resolve(MARKER), "titans=" + sites.size() + "\n"); }
                catch (IOException e) { LOG.warn("Could not write {}: {}", MARKER, e.toString()); }
                LOG.info("Titan sites chosen in {} ms: {} Titan(s) (wanted {}, limit {} blocks from the origin)",
                        System.currentTimeMillis() - t0, sites.size(), TitanPlanner.titanCount(seed), TitanPlanner.MAX_RADIUS);
                for (Saved s : sites) LOG.info("  Titan eyrie x={} z={} crown y={}", s.x(), s.z(), s.y0());
                if (sites.size() < TitanPlanner.MIN_TITANS) LOG.warn("Titan: only {} suitable mountain range(s) found; fewer than the minimum of {}.", sites.size(), TitanPlanner.MIN_TITANS);
            });
        }, "mythlings-titan-scan");
        t.setDaemon(true);
        scan = t;
        t.start();
        LOG.info("Titan: scanning for the Titans' mountain ranges in the background (nothing is loaded; the server keeps running).");
    }

    private static void save(MinecraftServer server) {
        for (int i = 0; i < sites.size(); i++) {
            Path f = file(server, i);
            try (Writer w = Files.newBufferedWriter(f)) { sites.get(i).toProperties().store(w, "Mythlings Titan site " + i + ". Do not delete: it prevents a duplicate Titan."); }
            catch (IOException e) { LOG.warn("Could not write {}: {}", f, e.toString()); }
        }
    }

    /** Hooks for the Titan creature step (index = which Titan). */
    public static void markActive(MinecraftServer server, int i) { if (i < sites.size()) { sites.set(i, sites.get(i).withStatus(Status.ACTIVE)); save(server); } }
    public static void markDefeated(MinecraftServer server, int i) { if (i < sites.size()) { sites.set(i, sites.get(i).withStatus(Status.DEFEATED)); save(server); } }

    // ------------------------------------------------------------------ shape
    private static void pass(MinecraftServer server) {
        for (int i = 0; i < sites.size(); i++) passOne(server, sites.get(i));
    }

    private static void passOne(MinecraftServer server, Saved saved) {
        if (saved.status() == Status.NONE) return;
        Site site = saved.site();
        List<long[]> all = TitanPlanner.footprintChunks(site);
        if (saved.done().size() >= all.size()) return;
        ServerLevel level = server.overworld();
        boolean near = false;                                  // do nothing unless a player is anywhere near (the polling is cheap, the shaping is not)
        for (ServerPlayer p : level.players()) if (Math.hypot(p.getX() - site.x(), p.getZ() - site.z()) < TitanPlanner.FOOTPRINT + 200) { near = true; break; }
        if (!near) return;
        int shaped = 0;
        for (long[] c : all) {
            if (shaped >= CHUNKS_PER_PASS) break;
            if (saved.done().contains(c[0])) continue;
            LevelChunk chunk = level.getChunkSource().getChunkNow((int) c[1], (int) c[2]);   // only chunks that are already fully loaded
            if (chunk == null) continue;
            shapeChunk(level, chunk, site);
            saved.done().add(c[0]);
            shaped++;
        }
        if (shaped > 0) {
            save(server);
            if (saved.done().size() >= all.size()) LOG.info("Titan eyrie complete at x={} z={} y={}", site.x(), site.z(), site.y0());
        }
    }

    private static BlockState state(String id) {
        return STATES.computeIfAbsent(id, k -> BuiltInRegistries.BLOCK.getValue(Identifier.parse(k)).defaultBlockState());
    }

    private static void shapeChunk(ServerLevel level, LevelChunk chunk, Site s) {
        ChunkPos cp = chunk.getPos();
        BlockState air = Blocks.AIR.defaultBlockState();
        int maxY = level.getMaxY();
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int lx = 0; lx < 16; lx++) for (int lz = 0; lz < 16; lz++) {
            int wx = cp.getMinBlockX() + lx, wz = cp.getMinBlockZ() + lz;
            int dx = wx - s.x(), dz = wz - s.z();
            double d = Math.hypot(dx, dz);
            if (d >= TitanPlanner.FOOTPRINT) continue;
            int natural = chunk.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, lx, lz) - 1;   // top solid block
            int target = TitanPlanner.surfaceTarget(d, s.y0(), natural);
            boolean sky = TitanPlanner.clearsSky(d);
            int clearTop = Math.min(maxY - 1, sky ? s.y0() + TitanPlanner.CLEARANCE : Math.max(natural, target) + 24);

            if (target > natural) for (int y = natural + 1; y <= target; y++) {                      // raise: fill up to the crown
                pos.set(wx, y, wz);
                level.setBlock(pos, state(TitanPlanner.filler(dx, dz, target - y)), FLAGS);
            }
            for (int y = target + 1; y <= clearTop; y++) {                                          // lower / clear: everything above the new surface
                pos.set(wx, y, wz);
                if (!level.getBlockState(pos).isAir()) level.setBlock(pos, air, FLAGS);
            }
            if (d <= TitanPlanner.PLATEAU_R) {
                pos.set(wx, s.y0(), wz);
                level.setBlock(pos, state(TitanPlanner.floor(dx, dz)), FLAGS);
                final int fwx = wx, fwz = wz;
                TitanPlanner.decor(dx, dz, (dy, id) -> {
                    BlockPos.MutableBlockPos q = new BlockPos.MutableBlockPos(fwx, s.y0() + dy, fwz);
                    if (q.getY() < maxY) level.setBlock(q, state(id), FLAGS);
                });
            } else if (target != natural) {                                                         // blend zone that was reshaped: scorched rock on top
                pos.set(wx, target, wz);
                level.setBlock(pos, state(TitanPlanner.floor(dx, dz)), FLAGS);
            }
        }
    }

    // ------------------------------------------------------------------ /mythlings titan  (creative mode only: a locator for testing)
    private static int commandLocate(CommandContext<CommandSourceStack> ctx) {
        CommandSourceStack src = ctx.getSource();
        ServerPlayer p = src.getPlayer();
        if (p == null || !p.isCreative()) { src.sendFailure(Component.literal("The Titans' mountains only reveal themselves to creative-mode players.")); return 0; }
        if (sites.isEmpty()) { src.sendSuccess(() -> Component.literal("Titans: still scanning for mountain ranges, or this world has none. Try again in a moment."), false); return 1; }
        for (int i = 0; i < sites.size(); i++) {
            final Saved s = sites.get(i); final int n = i + 1;
            src.sendSuccess(() -> Component.literal("Titan " + n + " eyrie at x=" + s.x() + " z=" + s.z() + " (crown y=" + s.y0() + ", " + s.status().name().toLowerCase() + ", "
                    + s.done().size() + "/" + TitanPlanner.footprintChunks(s.site()).size() + " chunks shaped)"), false);
        }
        return 1;
    }
}
