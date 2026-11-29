package dev.mythlings.item;

import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;

/**
 * Revive Feather: hold it in one hand and a Sealed Orb (a fainted or hurt Mythling) in the other, then use it. The orb's stored health is set
 * to full (SealedOrbItem clamps it to the real max HP when released). Not consumed when the orb is already healthy. UNCOMPILED.
 */
public class ReviveItem extends Item {
    public ReviveItem(Properties props) { super(props); }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack self = player.getItemInHand(hand);
        ItemStack orb = player.getItemInHand(hand == InteractionHand.MAIN_HAND ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND);
        if (orb.getItem() != ModItems.SEALED_ORB) { if (!level.isClientSide()) say(player, "Hold a Sealed Orb in your other hand."); return InteractionResult.FAIL; }
        if (level.isClientSide()) return InteractionResult.SUCCESS;
        CustomData data = orb.get(DataComponents.CUSTOM_DATA);
        if (data == null) return InteractionResult.FAIL;
        CompoundTag tag = data.copyTag();
        if (tag.getFloatOr("Health", 0f) >= FULL) { say(player, "That Mythling is already at full health."); return InteractionResult.FAIL; }
        tag.putFloat("Health", FULL);
        orb.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
        if (!player.hasInfiniteMaterials()) self.shrink(1);
        say(player, "The orb glows warm. Its Mythling is fully restored.");
        return InteractionResult.SUCCESS;
    }
    /** Larger than any max HP; SealedOrbItem.useOn clamps with Math.min(getMaxHealth, stored). */
    static final float FULL = 100000f;
    private static void say(Player p, String m) { p.sendOverlayMessage(Component.literal(m)); }
}
