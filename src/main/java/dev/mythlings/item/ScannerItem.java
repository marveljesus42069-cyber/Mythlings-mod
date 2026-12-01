package dev.mythlings.item;

import dev.mythlings.core.Levels;
import dev.mythlings.entity.MythlingEntity;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** Right-click any Mythling to read its stats in chat. Reusable, changes nothing, works on wild, yours and other players' Mythlings. */
public class ScannerItem extends Item {
    public ScannerItem(Properties props) { super(props); }

    @Override
    public InteractionResult interactLivingEntity(ItemStack stack, Player player, LivingEntity target, InteractionHand hand) {
        if (!(target instanceof MythlingEntity m)) return InteractionResult.PASS;
        if (player.level().isClientSide()) return InteractionResult.SUCCESS;
        boolean mine = player.getUUID().equals(m.getOwnerUuid());
        var sp = m.species();
        String who = mine ? "yours" : m.isOwned() ? "owned by another trainer" : "wild";
        player.sendSystemMessage(Component.literal("== " + sp.displayName() + (m.isShiny() ? " (Shiny)" : "") + " Lv." + m.mythLevel() + " (" + who + ") =="));
        player.sendSystemMessage(Component.literal(sp.type().name() + " type, " + sp.rarity().name().toLowerCase() + " | HP " + Math.round(m.getHealth()) + "/" + Math.round(m.getMaxHealth())
                + " | Atk " + m.statAttack() + " | Def " + m.statDefense()));
        if (!m.ivs().isLegacy()) {
            var iv = m.ivs();
            player.sendSystemMessage(Component.literal("IVs: " + iv.grade() + " (" + iv.percent() + "%) | HP " + iv.get(0) + " Atk " + iv.get(1) + " Def " + iv.get(2) + " Spd " + iv.get(3) + (iv.perfect() ? "  ** PERFECT 1/1024 **" : "")));
        }
        player.sendSystemMessage(Component.literal(dev.mythlings.core.LoreText.fieldNote(sp)));
        if (mine) {
            player.sendSystemMessage(Component.literal("Bond: " + m.bond().levelName() + " (" + m.bond().points() + "/" + dev.mythlings.core.Bond.MAX + ")"
                    + (m.mythLevel() < Levels.MAX ? " | XP " + m.xp() + "/" + Levels.xpToNext(m.mythLevel()) : " | MAX level")));
        }
        return InteractionResult.SUCCESS;
    }
}
