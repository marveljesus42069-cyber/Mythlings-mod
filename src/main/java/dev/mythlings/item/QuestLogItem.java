package dev.mythlings.item;

import dev.mythlings.world.QuestServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;

/** Quest Log: right-click to open your active quests, daily quests and the trainer's challenge. UNCOMPILED. */
public class QuestLogItem extends Item {
    public QuestLogItem(Properties props) { super(props); }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (!level.isClientSide() && player instanceof ServerPlayer sp) QuestServer.sendLog(sp, true);
        return InteractionResult.SUCCESS;
    }
}
