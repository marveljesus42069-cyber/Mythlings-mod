package dev.mythlings.world;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.levelgen.Heightmap;

import java.util.HashSet;
import java.util.Set;

/**
 * Mythic shrines: rare stone altars on the surface that hold a Mythic Relic in a chest. Placed lazily near players in already-loaded chunks;
 * a chunk gets a shrine only when its position hash says so (about 1 in 600), so the layout is the same on every run and an already-built
 * altar (gilded blackstone centre) is never rebuilt or refilled.
 */
public final class MythicShrines {
    private MythicShrines() {}
    private static final Set<Long> DONE = new HashSet<>();
    private static final String[] SPECIES = dev.mythlings.core.ShrineRule.SPECIES;

    public static int shrineFor(int cx, int cz) { return dev.mythlings.core.ShrineRule.shrineFor(cx, cz); }

    public static void register() {
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            if (server.getTickCount() % 100 != 0) return;
            for (ServerPlayer p : server.getPlayerList().getPlayers()) {
                if (!(p.level() instanceof ServerLevel level) || level != server.overworld()) continue;
                int pcx = p.blockPosition().getX() >> 4, pcz = p.blockPosition().getZ() >> 4;
                for (int dx = -5; dx <= 5; dx++) for (int dz = -5; dz <= 5; dz++) {
                    int cx = pcx + dx, cz = pcz + dz;
                    int which = shrineFor(cx, cz);
                    if (which < 0 || !level.hasChunk(cx, cz)) continue;
                    if (!DONE.add(((long) cx << 32) ^ (cz & 0xFFFFFFFFL))) continue;
                    build(level, cx * 16 + 8, cz * 16 + 8, SPECIES[which]);
                }
            }
        });
    }

    private static void build(ServerLevel level, int x, int z, String species) {
        int y = level.getHeight(Heightmap.Types.WORLD_SURFACE, x, z);
        BlockPos c = new BlockPos(x, y, z);
        if (!level.getFluidState(c.below()).isEmpty() || !level.getFluidState(c).isEmpty()) return;      // not in water
        if (level.getBlockState(c.below()).is(Blocks.GILDED_BLACKSTONE)) return;                      // already built
        for (int dx = -3; dx <= 3; dx++) for (int dz = -3; dz <= 3; dz++) {
            for (int dy = 1; dy <= 6; dy++) level.setBlock(c.offset(dx, dy - 1, dz), Blocks.AIR.defaultBlockState(), 2 | 16 | 32);
            boolean edge = Math.abs(dx) == 3 || Math.abs(dz) == 3;
            level.setBlock(c.offset(dx, -1, dz), (edge ? Blocks.CHISELED_STONE_BRICKS : Blocks.POLISHED_BLACKSTONE_BRICKS).defaultBlockState(), 2 | 16 | 32);
        }
        for (int dx = -3; dx <= 3; dx += 6) for (int dz = -3; dz <= 3; dz += 6) for (int dy = 0; dy < 4; dy++)
            level.setBlock(c.offset(dx, dy, dz), (dy == 3 ? Blocks.SOUL_LANTERN : Blocks.POLISHED_BLACKSTONE_BRICK_WALL).defaultBlockState(), 2 | 16 | 32);
        level.setBlock(c.below(), Blocks.GILDED_BLACKSTONE.defaultBlockState(), 2 | 16 | 32);
        level.setBlock(c, Blocks.CHEST.defaultBlockState(), 2 | 16 | 32);
        if (level.getBlockEntity(c) instanceof ChestBlockEntity chest) {
            var item = BuiltInRegistries.ITEM.getValue(Identifier.fromNamespaceAndPath("mythlings", species + "_relic"));
            chest.setItem(13, new ItemStack(item));
            chest.setItem(11, new ItemStack(net.minecraft.world.item.Items.DIAMOND, 8));
            chest.setItem(15, new ItemStack(net.minecraft.world.item.Items.ENCHANTED_GOLDEN_APPLE, 1));
            chest.setChanged();
        }
        buildOutpost(level, c.offset(14, 0, 0));
        // Guardians: three wild Mythlings of the Mythic's own type stand watch (a trial before the relic).
        var mythic = dev.mythlings.core.Species.byId(species);
        if (mythic != null) {
            java.util.List<dev.mythlings.core.Species> pool = new java.util.ArrayList<>();
            for (var cand : dev.mythlings.core.Species.all()) if (cand.type() == mythic.type() && !cand.legendary()) pool.add(cand);
            for (int i = 0; i < 3 && !pool.isEmpty(); i++) {
                var sp = pool.get(level.getRandom().nextInt(pool.size()));
                var type = dev.mythlings.Mythlings.SPECIES_TYPES.get(sp.id());
                var m = type == null ? null : type.create(level, net.minecraft.world.entity.EntitySpawnReason.EVENT);
                if (m == null) continue;
                m.setPos(c.getX() + 0.5 + (i - 1) * 2.0, c.getY() + 1, c.getZ() + 3.5);
                level.addFreshEntity(m);
            }
        }
    }

    private static final int F = 2 | 16 | 32;
    /** A small outpost beside each shrine: a Mount Stable (fenced hay pen + stable hand) and a Relic Forge (anvil, smithing table, blast furnace + smith). */
    private static void buildOutpost(ServerLevel level, BlockPos o) {
        int y = level.getHeight(Heightmap.Types.WORLD_SURFACE, o.getX(), o.getZ());
        BlockPos c = new BlockPos(o.getX(), y, o.getZ());
        if (!level.getFluidState(c.below()).isEmpty()) return;
        for (int dx = -6; dx <= 6; dx++) for (int dz = -4; dz <= 4; dz++) {
            for (int dy = 0; dy <= 4; dy++) level.setBlock(c.offset(dx, dy, dz), Blocks.AIR.defaultBlockState(), F);
            level.setBlock(c.offset(dx, -1, dz), Blocks.PACKED_MUD.defaultBlockState(), F);
        }
        // stable pen on the west half: oak fence ring with hay inside
        for (int dx = -6; dx <= -1; dx++) for (int dz = -3; dz <= 3; dz++) {
            boolean edge = dx == -6 || dx == -1 || dz == -3 || dz == 3;
            if (edge && !(dx == -1 && dz == 0)) level.setBlock(c.offset(dx, 0, dz), Blocks.OAK_FENCE.defaultBlockState(), F);
            else if (!edge && (dx + dz) % 2 == 0) level.setBlock(c.offset(dx, 0, dz), Blocks.HAY_BLOCK.defaultBlockState(), F);
        }
        // forge on the east half
        level.setBlock(c.offset(3, 0, -2), Blocks.ANVIL.defaultBlockState(), F);
        level.setBlock(c.offset(4, 0, -2), Blocks.SMITHING_TABLE.defaultBlockState(), F);
        level.setBlock(c.offset(5, 0, -2), Blocks.BLAST_FURNACE.defaultBlockState(), F);
        level.setBlock(c.offset(5, 0, 2), Blocks.LAVA_CAULDRON.defaultBlockState(), F);
        // Battle arena south of the outpost: sand floor ringed by blackstone walls with torches, open on the north side
        for (int dx = -6; dx <= 6; dx++) for (int dz = 7; dz <= 19; dz++) {
            BlockPos q = new BlockPos(c.getX() + dx, c.getY(), c.getZ() + dz);
            for (int dy = 0; dy <= 3; dy++) level.setBlock(q.above(dy), Blocks.AIR.defaultBlockState(), F);
            level.setBlock(q.below(), (Math.abs(dx) + dz) % 2 == 0 ? Blocks.SMOOTH_SANDSTONE.defaultBlockState() : Blocks.SAND.defaultBlockState(), F);
            boolean ring = Math.abs(dx) == 6 || dz == 19 || (dz == 7 && Math.abs(dx) > 1);
            if (ring) { level.setBlock(q, Blocks.POLISHED_BLACKSTONE_BRICK_WALL.defaultBlockState(), F); if ((dx + dz) % 4 == 0) level.setBlock(q.above(), Blocks.SOUL_TORCH.defaultBlockState(), F); }
        }
        npc(level, c.offset(4, 0, 0), dev.mythlings.world.TownNpcs.FORGE);
        npc(level, c.offset(1, 0, 0), dev.mythlings.world.TownNpcs.STABLER);
    }
    private static void npc(ServerLevel level, BlockPos at, String tag) {
        var type = BuiltInRegistries.ENTITY_TYPE.getValue(Identifier.withDefaultNamespace("villager"));
        var e = type == null ? null : type.create(level, net.minecraft.world.entity.EntitySpawnReason.EVENT);
        if (e == null) return;
        e.setPos(at.getX() + 0.5, at.getY(), at.getZ() + 0.5);
        e.addTag(tag); e.setInvulnerable(true);
        if (e instanceof net.minecraft.world.entity.Mob mob) { mob.setNoAi(true); mob.setPersistenceRequired(); }
        level.addFreshEntity(e);
    }
}
