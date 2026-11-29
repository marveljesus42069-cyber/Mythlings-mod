package dev.mythlings.item;

import dev.mythlings.core.Levels;
import dev.mythlings.entity.MythlingEntity;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** Gives YOUR OWN Mythling XP: a fixed share of what its current level needs (at least minXp), so late levels still take many crystals. */
public class ExperienceCrystalItem extends Item {
    private final double share; private final int minXp;
    public ExperienceCrystalItem(double share, int minXp, Properties props) { super(props); this.share = share; this.minXp = minXp; }

    @Override
    public InteractionResult interactLivingEntity(ItemStack stack, Player player, LivingEntity target, InteractionHand hand) {
        if (!(target instanceof MythlingEntity m)) return InteractionResult.PASS;
        if (player.level().isClientSide()) return InteractionResult.SUCCESS;
        if (!player.getUUID().equals(m.getOwnerUuid())) { say(player, "That is not your Mythling."); return InteractionResult.FAIL; }
        if (!m.isAlive()) return InteractionResult.FAIL;
        if (m.mythLevel() >= Levels.MAX) { say(player, m.getTypeName().getString() + " is at the maximum level."); return InteractionResult.FAIL; }
        long gain = Math.max(minXp, Math.round(Levels.xpToNext(m.mythLevel()) * share));
        m.grantXp(gain);
        m.playSound(SoundEvents.EXPERIENCE_ORB_PICKUP, 0.9f, 0.8f);
        if (!player.hasInfiniteMaterials()) stack.shrink(1);
        say(player, m.getTypeName().getString() + " absorbed " + gain + " XP.");
        return InteractionResult.SUCCESS;
    }

    private static void say(Player p, String msg) { p.sendOverlayMessage(Component.literal(msg)); }
}
