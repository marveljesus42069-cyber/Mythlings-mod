package dev.mythlings.world;

import dev.mythlings.Mythlings;
import dev.mythlings.core.Breeding;
import dev.mythlings.entity.MythlingEntity;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.player.Player;

import java.util.Random;

public final class BreedingServer {
    private BreedingServer() {}
    private static final Random RNG = new Random();

    /** Called after one Mythling is given a Breeding Treat: if a second one of the same species is already in the mood nearby, an egg hatches. */
    public static boolean tryHatch(ServerLevel level, Player player, MythlingEntity a) {
        var list = level.getEntitiesOfClass(MythlingEntity.class, a.getBoundingBox().inflate(Breeding.RANGE),
                e -> e != a && e.isAlive() && e.isInLove() && player.getUUID().equals(e.getOwnerUuid()) && e.species().id().equals(a.species().id()));
        if (list.isEmpty()) return false;
        MythlingEntity b = list.get(0);
        var type = Mythlings.SPECIES_TYPES.get(a.species().id());
        if (type == null) return false;
        MythlingEntity c = type.create(level, EntitySpawnReason.SPAWN_ITEM_USE);
        if (c == null) return false;
        c.snapTo((a.getX() + b.getX()) / 2, a.getY(), (a.getZ() + b.getZ()) / 2, a.getYRot(), 0f);
        c.setOwnerUuid(player.getUUID());
        c.setShiny(Breeding.childShiny(a.isShiny(), b.isShiny(), RNG));
        c.setIvs(Breeding.cross(a.ivs(), b.ivs(), RNG));
        c.restoreProgress(1, 0);
        level.addFreshEntity(c);
        a.afterBreeding(); b.afterBreeding();
        c.playSound(SoundEvents.TURTLE_EGG_HATCH, 1.0f, 1.0f);
        AttackFx.cosmetic(dev.mythlings.core.FxEvent.HEART, c);
        player.sendOverlayMessage(Component.literal("An egg hatched! A new " + c.species().displayName() + (c.isShiny() ? " (shiny!)" : "") + " joins you. IV grade: " + c.ivs().grade() + "."));
        return true;
    }
}
