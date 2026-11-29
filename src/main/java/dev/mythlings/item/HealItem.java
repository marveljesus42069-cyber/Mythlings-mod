package dev.mythlings.item;

import dev.mythlings.entity.MythlingEntity;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/**
 * Healing items. Right-click YOUR OWN Mythling. Restores flat + fraction * max HP. Refused (and not used up) when the
 * Mythling is already at full health, fainted/dead, or belongs to someone else. One item is consumed per use
 * (server side only, so no client-side duplication).
 */
public class HealItem extends Item {
    private final float flat, fraction;
    public HealItem(float flat, float fraction, Properties props) { super(props); this.flat = flat; this.fraction = fraction; }

    @Override
    public InteractionResult interactLivingEntity(ItemStack stack, Player player, LivingEntity target, InteractionHand hand) {
        if (!(target instanceof MythlingEntity m)) return InteractionResult.PASS;
        if (player.level().isClientSide()) return InteractionResult.SUCCESS;
        if (!player.getUUID().equals(m.getOwnerUuid())) { say(player, "That is not your Mythling."); return InteractionResult.FAIL; }
        if (!m.isAlive()) return InteractionResult.FAIL;
        if (m.getHealth() >= m.getMaxHealth()) { say(player, m.getTypeName().getString() + " is already at full health."); return InteractionResult.FAIL; }
        float before = m.getHealth();
        m.heal(flat + fraction * m.getMaxHealth());
        int gained = Math.round(m.getHealth() - before);
        m.playSound(SoundEvents.AMETHYST_BLOCK_CHIME, 0.9f, 1.2f);
        if (!player.hasInfiniteMaterials()) stack.shrink(1);
        say(player, m.getTypeName().getString() + " recovered " + gained + " HP.");
        return InteractionResult.SUCCESS;
    }

    private static void say(Player p, String msg) { p.sendOverlayMessage(Component.literal(msg)); }
}
