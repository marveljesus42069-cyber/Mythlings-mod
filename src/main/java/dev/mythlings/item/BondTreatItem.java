package dev.mythlings.item;

import dev.mythlings.entity.MythlingEntity;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** Feeds YOUR OWN Mythling to raise its bond. Refused (item kept) during the treat cooldown or at max bond. */
public class BondTreatItem extends Item {
    private final int gain, cooldown; private final float healFrac;
    public BondTreatItem(int gain, Properties props) { this(gain, dev.mythlings.core.Bond.TREAT_COOLDOWN, 0f, props); }
    /** Better treats also shorten the wait and heal part of the Mythling's health. */
    public BondTreatItem(int gain, int cooldown, float healFrac, Properties props) { super(props); this.gain = gain; this.cooldown = cooldown; this.healFrac = healFrac; }

    @Override
    public InteractionResult interactLivingEntity(ItemStack stack, Player player, LivingEntity target, InteractionHand hand) {
        if (!(target instanceof MythlingEntity m)) return InteractionResult.PASS;
        if (player.level().isClientSide()) return InteractionResult.SUCCESS;
        if (!player.getUUID().equals(m.getOwnerUuid())) { say(player, "That is not your Mythling."); return InteractionResult.FAIL; }
        if (!m.isAlive()) return InteractionResult.FAIL;
        int before = m.bond().level();
        if (!m.bond().feed(gain, cooldown)) {
            say(player, m.bond().points() >= dev.mythlings.core.Bond.MAX ? m.getTypeName().getString() + " is Soulbound already." : m.getTypeName().getString() + " is full for now. Try again in a little while.");
            return InteractionResult.FAIL;
        }
        if (healFrac > 0) m.heal(m.getMaxHealth() * healFrac);
        m.playSound(SoundEvents.AMETHYST_BLOCK_CHIME, 0.7f, 1.9f);
        if (m.level() instanceof net.minecraft.server.level.ServerLevel sl)
            dev.mythlings.world.AttackFx.cosmetic(dev.mythlings.core.FxEvent.HEART, m);
        if (!player.hasInfiniteMaterials()) stack.shrink(1);
        if (player instanceof net.minecraft.server.level.ServerPlayer sp) dev.mythlings.world.QuestServer.record(sp, dev.mythlings.core.DailyQuests.Event.FEED_TREAT, "", 1);
        String up = m.bond().level() > before ? " Bond is now " + m.bond().levelName() + "!" : "";
        say(player, m.getTypeName().getString() + " loved it. Bond " + m.bond().points() + "/" + dev.mythlings.core.Bond.MAX + "." + up);
        return InteractionResult.SUCCESS;
    }

    private static void say(Player p, String msg) { p.sendOverlayMessage(Component.literal(msg)); }
}
