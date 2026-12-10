package dev.mythlings.item;

import dev.mythlings.core.CaughtLog;
import dev.mythlings.core.Rarity;
import dev.mythlings.core.Species;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;

import java.util.Set;

/** Listener's Journal: right-click to open the journal screen (sneak: chat summary). Old doc: read your collection progress (caught species, by rarity, and the ten Choir notes). UNCOMPILED. */
public class JournalItem extends Item {
    public JournalItem(Properties props) { super(props); }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (level.isClientSide()) return InteractionResult.SUCCESS;
        if (player instanceof net.minecraft.server.level.ServerPlayer sp) dev.mythlings.world.QuestServer.sendDex(sp, true);   // the journal screen (silhouettes, shinies, habitat hints, progress)
        if (!player.isShiftKeyDown()) return InteractionResult.SUCCESS;   // sneak + right-click still prints the old chat summary
        Set<String> caught = CaughtLog.speciesFrom(player.entityTags());
        player.sendSystemMessage(Component.literal("== Listener's Journal: " + CaughtLog.progress(caught) + " species heard =="));
        StringBuilder sb = new StringBuilder();
        for (Rarity r : Rarity.values()) {
            int have = 0, all = 0;
            for (Species s : Species.all()) if (s.rarity() == r) { all++; if (caught.contains(s.id())) have++; }
            if (sb.length() > 0) sb.append(" | ");
            sb.append(r.name().charAt(0)).append(r.name().substring(1).toLowerCase()).append(' ').append(have).append('/').append(all);
        }
        player.sendSystemMessage(Component.literal(sb.toString()));
        player.sendSystemMessage(Component.literal("The Choir: " + Species.all().stream().filter(s -> s.rarity() == Rarity.LEGENDARY && caught.contains(s.id())
                && dev.mythlings.core.LegendarySummons.all().stream().anyMatch(l -> l.species().equals(s.id()))).count() + "/10 notes heard."));
        player.sendSystemMessage(Component.literal("Tips: stick + sneak = stay/follow. Den block + staying Mythling = goods. Breeding Treat x2 on same-species Mythlings = egg."));
        return InteractionResult.SUCCESS;
    }
}
