package dev.mythlings.world;

import dev.mythlings.Mythlings;
import dev.mythlings.core.Levels;
import dev.mythlings.core.Species;
import dev.mythlings.entity.MythlingEntity;
import net.minecraft.network.chat.Component;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.item.ItemStack;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * How Biscuit (the very good dog legendary) is met: hold a bone and offer it to an ordinary Mythling.
 * The bone is taken, the Mythling sniffs it politely, and Biscuit bounds in from nowhere, thrilled.
 * One Biscuit at a time near the player, and a short cooldown per player so the world is not flooded with gods.
 */
public final class BiscuitRite {
    private BiscuitRite() {}

    public static final int COOLDOWN_TICKS = 6000;          // five minutes per player
    private static final Map<UUID, Long> LAST = new HashMap<>();

    /** An ordinary Mythling: not a legendary, not a Mythic, and not Mittens herself. */
    public static boolean ordinary(Species s) { return dev.mythlings.world.MittensRite.ordinary(s); }

    /** Returns true when the rite happened (the caller then consumes the interaction). Server side only. */
    public static boolean tryFeed(ServerPlayer player, MythlingEntity fed, ItemStack bone) {
        if (!ordinary(fed.species()) || !(fed.level() instanceof ServerLevel level)) return false;
        long now = level.getGameTime();
        Long last = LAST.get(player.getUUID());
        if (last != null && now - last < COOLDOWN_TICKS) {
            long secs = (COOLDOWN_TICKS - (now - last)) / 20;
            player.sendOverlayMessage(Component.literal("Biscuit is still busy fetching (" + secs + " s)."));
            return true;
        }
        if (UniqueLegends.taken(level.getServer(), "biscuit")) { player.sendOverlayMessage(Component.literal("There is only one Biscuit in this world, and he is already out there being a very good boy.")); return true; }
        if (!level.getEntitiesOfClass(MythlingEntity.class, player.getBoundingBox().inflate(64), m -> m.species().id().equals("biscuit") && !m.isOwned()).isEmpty()) {
            player.sendOverlayMessage(Component.literal("Biscuit is already here, and he saw the bone first."));
            return true;
        }
        var type = Mythlings.SPECIES_TYPES.get("biscuit");
        MythlingEntity m = type == null ? null : (MythlingEntity) type.create(level, EntitySpawnReason.EVENT);
        if (m == null) return false;
        double rad = Math.toRadians(player.getYRot());
        m.snapTo(player.getX() - Math.sin(rad) * 3.0, player.getY(), player.getZ() + Math.cos(rad) * 3.0, player.getYRot() + 180f, 0f);
        m.setShiny(level.getRandom().nextInt(25) == 0);
        m.restoreProgress(Levels.wildLevel(Species.byId("biscuit").rarity(), level.getRandom().nextDouble()), 0);
        m.setHealth(m.getMaxHealth());
        level.addFreshEntity(m);
        if (!player.hasInfiniteMaterials()) bone.shrink(1);
        UniqueLegends.mark(level.getServer(), "biscuit");
        LAST.put(player.getUUID(), now);
        level.sendParticles(ParticleTypes.END_ROD, m.getX(), m.getY() + 1.0, m.getZ(), 60, 0.6, 0.9, 0.6, 0.05);
        level.sendParticles(ParticleTypes.TOTEM_OF_UNDYING, m.getX(), m.getY() + 0.8, m.getZ(), 40, 0.5, 0.7, 0.5, 0.3);
        level.playSound(null, m.blockPosition(), SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.NEUTRAL, 1.5f, 1.3f);
        level.playSound(null, m.blockPosition(), SoundEvents.PLAYER_LEVELUP, SoundSource.NEUTRAL, 1.2f, 1.2f);
        player.sendSystemMessage(Component.literal("The " + fed.species().displayName() + " sniffs the bone politely. Then the ground shakes: something large and golden is galloping this way. Biscuit has arrived, and he is SO happy to meet everybody."));
        return true;
    }
}
