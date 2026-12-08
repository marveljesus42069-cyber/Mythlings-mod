package dev.mythlings.item;

import dev.mythlings.Mythlings;
import dev.mythlings.core.MythicRelics;
import dev.mythlings.core.Species;
import dev.mythlings.entity.MythlingEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;

/** A Mythic Relic: right-click the ground to wake the Mythic. The relic is consumed; a wild, boss-level Mythic appears in a flash of lightning. */
public class MythicRelicItem extends Item {
    public final String species;
    public MythicRelicItem(String species, Properties props) { super(props); this.species = species; }

    @Override
    public InteractionResult useOn(UseOnContext ctx) {
        if (!(ctx.getLevel() instanceof ServerLevel level) || !(ctx.getPlayer() instanceof ServerPlayer player)) return InteractionResult.SUCCESS;
        EntityType<MythlingEntity> type = Mythlings.SPECIES_TYPES.get(species);
        if (type == null) return InteractionResult.FAIL;
        BlockPos at = ctx.getClickedPos().relative(ctx.getClickedFace());
        MythlingEntity m = type.create(level, EntitySpawnReason.EVENT);
        if (m == null) return InteractionResult.FAIL;
        m.snapTo(at.getX() + 0.5, at.getY(), at.getZ() + 0.5, level.getRandom().nextFloat() * 360f, 0f);
        m.finalizeSpawn(level, level.getCurrentDifficultyAt(at), EntitySpawnReason.EVENT, null);
        m.setPersistenceRequired();
        level.addFreshEntity(m);
        var boltType = net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getValue(net.minecraft.resources.Identifier.withDefaultNamespace("lightning_bolt"));
        if (boltType.create(level, EntitySpawnReason.EVENT) instanceof LightningBolt bolt) { bolt.snapTo(at.getX() + 0.5, at.getY(), at.getZ() + 0.5); bolt.setVisualOnly(true); level.addFreshEntity(bolt); }
        String omen = MythicRelics.forSpecies(species).map(MythicRelics.Relic::omen).orElse("");
        for (ServerPlayer p : level.players())
            if (p.distanceToSqr(at.getX(), at.getY(), at.getZ()) < 96 * 96)
                p.sendSystemMessage(Component.literal(omen).withStyle(net.minecraft.ChatFormatting.RED, net.minecraft.ChatFormatting.ITALIC));
        if (!player.isCreative()) ctx.getItemInHand().shrink(1);
        return InteractionResult.SUCCESS;
    }
}
