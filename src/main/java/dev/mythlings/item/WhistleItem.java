package dev.mythlings.item;

import dev.mythlings.party.Whistle;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;

/** Mount Whistle: right-click to call your mount to you, sneak + right-click to call it and climb on. UNCOMPILED. */
public class WhistleItem extends Item {
    public WhistleItem(Properties props) { super(props); }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (!level.isClientSide() && player instanceof ServerPlayer sp) Whistle.blow(sp, player.isShiftKeyDown());
        return InteractionResult.SUCCESS;
    }
}
