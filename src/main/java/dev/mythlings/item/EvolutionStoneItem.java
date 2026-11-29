package dev.mythlings.item;

import dev.mythlings.Mythlings;
import dev.mythlings.entity.MythlingEntity;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/**
 * Evolution Stone (one per type). Right-click YOUR OWN Mythling. It only works if that species has an evolution whose trigger is
 * exactly this stone (and the level requirement is met); otherwise nothing happens and the stone is kept.
 */
public class EvolutionStoneItem extends Item {
    private final String itemId;
    public EvolutionStoneItem(String path, Properties props) { super(props); this.itemId = Mythlings.id(path).toString(); }

    @Override
    public InteractionResult interactLivingEntity(ItemStack stack, Player player, LivingEntity target, InteractionHand hand) {
        if (!(target instanceof MythlingEntity m)) return InteractionResult.PASS;
        if (player.level().isClientSide()) return InteractionResult.SUCCESS;
        if (!player.getUUID().equals(m.getOwnerUuid())) { say(player, "That is not your Mythling."); return InteractionResult.FAIL; }
        if (m.useStone(itemId)) { if (!player.hasInfiniteMaterials()) stack.shrink(1); return InteractionResult.SUCCESS; }
        say(player, m.species().displayName() + " does not react to this stone right now.");
        return InteractionResult.FAIL;
    }

    private static void say(Player p, String msg) { p.sendOverlayMessage(Component.literal(msg)); }
}
