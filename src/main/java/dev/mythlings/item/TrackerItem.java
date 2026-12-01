package dev.mythlings.item;

import dev.mythlings.entity.MythlingEntity;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;

/**
 * Mythling Tracker: right-click to ping the nearest wild Mythling within 64 blocks (name, rarity, distance, compass direction,
 * above / below). Sneak + right-click only looks for rare or better. Reusable, 2 second cooldown. UNCOMPILED.
 */
public class TrackerItem extends Item {
    public static final int RANGE = 64, COOLDOWN_TICKS = 40;
    private static final String[] DIRS = {"east", "south-east", "south", "south-west", "west", "north-west", "north", "north-east"};

    public TrackerItem(Properties props) { super(props); }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (level.isClientSide() || !(player instanceof ServerPlayer sp)) return InteractionResult.SUCCESS;
        boolean rareOnly = player.isShiftKeyDown();
        MythlingEntity best = null; double bestD = Double.MAX_VALUE;
        for (MythlingEntity m : level.getEntitiesOfClass(MythlingEntity.class, player.getBoundingBox().inflate(RANGE), e -> e.isAlive() && !e.isOwned())) {
            if (rareOnly && m.species().rarity().ordinal() < dev.mythlings.core.Rarity.RARE.ordinal()) continue;
            double d = m.distanceToSqr(player);
            if (d < bestD) { bestD = d; best = m; }
        }
        player.getCooldowns().addCooldown(player.getItemInHand(hand), COOLDOWN_TICKS);
        if (best == null) {
            sp.sendOverlayMessage(Component.literal(rareOnly ? "No rare Mythlings within " + RANGE + " blocks." : "No wild Mythlings within " + RANGE + " blocks."));
            return InteractionResult.SUCCESS;
        }
        double dx = best.getX() - player.getX(), dz = best.getZ() - player.getZ(), dy = best.getY() - player.getY();
        int idx = (int) Math.round(Math.atan2(dz, dx) / (Math.PI / 4)); idx = ((idx % 8) + 8) % 8;
        String vertical = dy > 6 ? ", above you" : dy < -6 ? ", below you" : "";
        sp.sendOverlayMessage(Component.literal(best.species().displayName() + (best.isShiny() ? " (Shiny)" : "") + " [" + best.species().rarity().name().toLowerCase()
                + "]: " + Math.round(Math.sqrt(bestD)) + " blocks " + DIRS[idx] + vertical));
        return InteractionResult.SUCCESS;
    }
}
