package dev.mythlings.world;

import dev.mythlings.Mythlings;
import dev.mythlings.core.LegendarySites;
import dev.mythlings.entity.MythlingEntity;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureStart;

/**
 * Legendary shrines. The datapack builds a shrine with one ALTAR block at the exact centre column. When a player stands inside the shrine
 * and walks within the site's wake radius of an unspent altar, the legendary wakes: the altar becomes its "spent" block (so the
 * world itself remembers - no extra save data) and the Mythling appears with lightning, a roar and an omen message.
 * Re-placing the altar block re-arms the shrine on purpose: legendaries can be hunted again by those who invest in it.
 * If the datapack is not installed no shrine exists and this does nothing.
 */
public final class LegendaryEncounters {
    private LegendaryEncounters() {}
    private static final int CHECK_EVERY = 20;

    public static void register() {
        ServerTickEvents.END_LEVEL_TICK.register(level -> {
            if (level.getGameTime() % CHECK_EVERY != 0) return;
            for (ServerPlayer p : level.players()) if (!p.isSpectator()) tryWake(level, p);
        });
    }

    private static void tryWake(ServerLevel level, ServerPlayer player) {
        BlockPos pp = player.blockPosition();
        for (LegendarySites.Site site : LegendarySites.all()) {
            ResourceKey<Structure> key = ResourceKey.create(Registries.STRUCTURE, Mythlings.id(site.structure()));
            StructureStart start = level.structureManager().getStructureWithPieceAt(pp, h -> h.is(key));
            if (start == null || !start.isValid()) continue;
            BoundingBox box = start.getBoundingBox();
            int cx = (box.minX() + box.maxX()) / 2, cz = (box.minZ() + box.maxZ()) / 2;
            if (Math.hypot(player.getX() - (cx + 0.5), player.getZ() - (cz + 0.5)) > site.wakeRadius()) continue;
            Block altar = BuiltInRegistries.BLOCK.getValue(Identifier.parse(site.altar()));
            Block spent = BuiltInRegistries.BLOCK.getValue(Identifier.parse(site.spent()));
            for (int y = box.minY(); y <= box.maxY(); y++) {
                BlockPos ap = new BlockPos(cx, y, cz);
                if (!level.getBlockState(ap).is(altar)) continue;
                wake(level, player, site, ap, spent);
                return;
            }
        }
    }

    private static void wake(ServerLevel level, ServerPlayer player, LegendarySites.Site site, BlockPos altar, Block spent) {
        EntityType<MythlingEntity> type = Mythlings.SPECIES_TYPES.get(site.species());
        if (type == null) return;
        MythlingEntity m = type.create(level, EntitySpawnReason.EVENT);
        if (m == null) return;
        level.setBlockAndUpdate(altar, spent.defaultBlockState());
        m.snapTo(altar.getX() + 0.5, altar.getY() + 1.0, altar.getZ() + 0.5, level.getRandom().nextFloat() * 360f, 0f);
        m.finalizeSpawn(level, level.getCurrentDifficultyAt(altar), EntitySpawnReason.EVENT, null);   // rolls level 90-120 + shiny
        m.setPersistenceRequired();
        level.addFreshEntity(m);
        var boltType = BuiltInRegistries.ENTITY_TYPE.getValue(Identifier.withDefaultNamespace("lightning_bolt"));
        if (boltType.create(level, EntitySpawnReason.EVENT) instanceof LightningBolt bolt) { bolt.snapTo(altar.getX() + 0.5, altar.getY(), altar.getZ() + 0.5); bolt.setVisualOnly(true); level.addFreshEntity(bolt); }
        level.playSound(null, altar, SoundEvents.ENDER_DRAGON_GROWL, SoundSource.HOSTILE, 3.0f, 0.7f);
        for (ServerPlayer p : level.players()) if (p.distanceToSqr(player) < 96 * 96)
            p.sendSystemMessage(Component.literal(site.omen()).withStyle(net.minecraft.ChatFormatting.GOLD, net.minecraft.ChatFormatting.ITALIC));
    }
}
