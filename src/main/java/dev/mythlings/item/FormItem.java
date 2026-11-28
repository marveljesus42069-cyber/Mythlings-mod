package dev.mythlings.item;

import dev.mythlings.core.FormKind;
import dev.mythlings.core.FormResult;
import dev.mythlings.entity.MythlingEntity;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/**
 * Mega Core / MAX Crystal. Right-click YOUR OWN Mythling with it. One item is consumed per transformation,
 * which (together with the very expensive recipes) is what keeps forms rare. Species without that form refuse it
 * and the item is not used up.
 */
public class FormItem extends Item {
    private final FormKind kind;
    public FormItem(FormKind kind, Properties props) { super(props); this.kind = kind; }

    @Override
    public InteractionResult interactLivingEntity(ItemStack stack, Player player, LivingEntity target, InteractionHand hand) {
        if (!(target instanceof MythlingEntity m)) return InteractionResult.PASS;
        if (player.level().isClientSide()) return InteractionResult.SUCCESS;
        if (!player.getUUID().equals(m.getOwnerUuid())) { say(player, "That is not your Mythling."); return InteractionResult.FAIL; }
        FormResult r = m.tryTransform(kind);
        switch (r) {
            case OK -> { if (!player.hasInfiniteMaterials()) stack.shrink(1); say(player, m.getTypeName().getString() + " transformed!"); return InteractionResult.SUCCESS; }
            case NO_FORM -> say(player, m.species().displayName() + " has no " + kind.label + " form.");
            case ALREADY_ACTIVE -> say(player, "Already transformed.");
            case COOLDOWN -> say(player, "Still recovering from its last transformation (" + (m.formTimer().cooldown() / 20) + "s).");
        }
        return InteractionResult.FAIL;
    }

    private static void say(Player p, String msg) { p.displayClientMessage(Component.literal(msg), true); }
}
