package dev.mythlings.item;

import dev.mythlings.entity.MythlingEntity;
import dev.mythlings.world.BreedingServer;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** Give one to two of your Mythlings of the same species (within 10 blocks of each other) and an egg hatches into a level 1 child with mixed stats. */
public class BreedingTreatItem extends Item {
    public BreedingTreatItem(Properties props) { super(props); }

    @Override
    public InteractionResult interactLivingEntity(ItemStack stack, Player player, LivingEntity target, InteractionHand hand) {
        if (!(target instanceof MythlingEntity m)) return InteractionResult.PASS;
        if (player.level().isClientSide()) return InteractionResult.SUCCESS;
        if (!player.getUUID().equals(m.getOwnerUuid())) { player.sendOverlayMessage(Component.literal("That is not your Mythling.")); return InteractionResult.FAIL; }
        String why = m.breedBlockedReason();
        if (why != null) { player.sendOverlayMessage(Component.literal(m.species().displayName() + ": " + why)); return InteractionResult.FAIL; }
        if (m.isInLove()) { player.sendOverlayMessage(Component.literal(m.species().displayName() + " is already waiting for a partner.")); return InteractionResult.FAIL; }
        m.setInLove();
        m.playSound(SoundEvents.AMETHYST_BLOCK_CHIME, 0.7f, 1.5f);
        if (!player.hasInfiniteMaterials()) stack.shrink(1);
        if (player.level() instanceof ServerLevel sl && !BreedingServer.tryHatch(sl, player, m))
            player.sendOverlayMessage(Component.literal(m.species().displayName() + " is in the mood. Give a Breeding Treat to another " + m.species().displayName() + " of yours within 30 seconds."));
        return InteractionResult.SUCCESS;
    }
}
