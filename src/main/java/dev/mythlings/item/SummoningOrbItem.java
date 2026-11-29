package dev.mythlings.item;

import dev.mythlings.core.LegendarySites;
import dev.mythlings.core.LegendarySummons;
import dev.mythlings.core.Species;
import dev.mythlings.world.LegendaryEncounters;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;

/** A Legendary Summoning Orb. Right-click the altar of its legendary (inside that shrine) to start the summoning ritual. */
public class SummoningOrbItem extends Item {
    public final String species;
    public SummoningOrbItem(String species, Properties props) { super(props); this.species = species; }

    @Override
    public InteractionResult useOn(UseOnContext ctx) {
        if (!(ctx.getLevel() instanceof ServerLevel level) || !(ctx.getPlayer() instanceof ServerPlayer player)) return InteractionResult.SUCCESS;
        var site = LegendarySites.forSpecies(species).orElse(null);
        if (site == null) return InteractionResult.FAIL;
        String name = Species.byId(species).displayName();
        var result = LegendaryEncounters.tryStart(level, player, species, ctx.getClickedPos());
        switch (result) {
            case STARTED -> { if (!player.isCreative()) ctx.getItemInHand().shrink(1); }
            case WRONG_ALTAR -> player.sendSystemMessage(Component.translatable("message.mythlings.summon.wrong_altar"), true);
            case NO_ALTAR -> player.sendSystemMessage(Component.translatable("message.mythlings.summon.no_altar", name), true);
            case ALREADY_AWAKE -> player.sendSystemMessage(Component.translatable("message.mythlings.summon.awake", name), true);
            case BUSY -> player.sendSystemMessage(Component.translatable("message.mythlings.summon.busy"), true);
        }
        return result == LegendaryEncounters.Start.STARTED ? InteractionResult.SUCCESS : InteractionResult.FAIL;
    }
}
