package dev.mythlings.item;

import dev.mythlings.core.Boosts;
import dev.mythlings.entity.MythlingEntity;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** Temporary battle boost (2 minutes). Right-click YOUR OWN Mythling. kind == null means Energy Recovery (resets ability cooldowns). */
public class BoostItem extends Item {
    private final Boosts.Kind kind;
    private final String label;
    public BoostItem(Boosts.Kind kind, String label, Properties props) { super(props); this.kind = kind; this.label = label; }

    @Override
    public InteractionResult interactLivingEntity(ItemStack stack, Player player, LivingEntity target, InteractionHand hand) {
        if (!(target instanceof MythlingEntity m)) return InteractionResult.PASS;
        if (player.level().isClientSide()) return InteractionResult.SUCCESS;
        if (!player.getUUID().equals(m.getOwnerUuid())) { say(player, "That is not your Mythling."); return InteractionResult.FAIL; }
        if (!m.isAlive()) return InteractionResult.FAIL;
        if (kind == null) {
            if (!m.hasCooldowns()) { say(player, m.getTypeName().getString() + " has no abilities recharging."); return InteractionResult.FAIL; }
            m.clearCooldowns();
            say(player, m.getTypeName().getString() + "'s abilities are ready!");
        } else {
            if (!m.boosts().apply(kind)) { say(player, m.getTypeName().getString() + " already has " + label + "."); return InteractionResult.FAIL; }
            say(player, m.getTypeName().getString() + ": " + label + " for 2 minutes!");
        }
        m.playSound(SoundEvents.BEACON_POWER_SELECT, 0.8f, 1.6f);
        if (!player.hasInfiniteMaterials()) stack.shrink(1);
        return InteractionResult.SUCCESS;
    }

    private static void say(Player p, String msg) { p.sendOverlayMessage(Component.literal(msg)); }
}
