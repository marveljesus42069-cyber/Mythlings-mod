package dev.mythlings.block;

import dev.mythlings.world.TownNpcs;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** A craftable Heal Center: right-click to heal the Mythlings you have out and every Sealed Orb you carry, exactly like the town nurse. */
public class HealCenterBlock extends Block {
    private static final Map<UUID, Long> LAST = new HashMap<>();
    private static final int COOLDOWN = 60;                    // 3 seconds, so it cannot be spammed into a particle storm

    public HealCenterBlock(Properties props) { super(props); }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (level.isClientSide()) return InteractionResult.SUCCESS;
        if (player instanceof ServerPlayer sp) {
            long now = level.getGameTime();
            Long last = LAST.get(sp.getUUID());
            if (last != null && now - last < COOLDOWN) { sp.sendOverlayMessage(Component.literal("The Heal Center is still humming...")); return InteractionResult.SUCCESS; }
            LAST.put(sp.getUUID(), now);
            TownNpcs.healAt(sp, Vec3.atCenterOf(pos).add(0, 0.6, 0), "Heal Center");
        }
        return InteractionResult.SUCCESS;
    }
}
