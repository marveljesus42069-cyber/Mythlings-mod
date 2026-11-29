package dev.mythlings.item;

import dev.mythlings.entity.MythlingEntity;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;

/**
 * Status cures. Mythling battle statuses are the vanilla effects its attackers apply (poison, slowness, weakness, nausea,
 * blindness, darkness, mining fatigue) plus burning and freezing. Right-click YOUR OWN Mythling. If it has nothing this
 * item can cure, the item is not used up.
 */
public class CureItem extends Item {
    private final String[] effects;
    private final boolean fire, freeze, everything;
    public CureItem(String[] effects, boolean fire, boolean freeze, boolean everything, Properties props) {
        super(props); this.effects = effects; this.fire = fire; this.freeze = freeze; this.everything = everything;
    }

    @Override
    public InteractionResult interactLivingEntity(ItemStack stack, Player player, LivingEntity target, InteractionHand hand) {
        if (!(target instanceof MythlingEntity m)) return InteractionResult.PASS;
        if (player.level().isClientSide()) return InteractionResult.SUCCESS;
        if (!player.getUUID().equals(m.getOwnerUuid())) { say(player, "That is not your Mythling."); return InteractionResult.FAIL; }
        if (!m.isAlive()) return InteractionResult.FAIL;
        boolean cured = false;
        for (String id : effects) {
            var h = BuiltInRegistries.MOB_EFFECT.get(Identifier.parse(id));
            if (h.isPresent() && m.removeEffect(h.get())) cured = true;
        }
        if (everything) {
            for (MobEffectInstance inst : new ArrayList<>(m.getActiveEffects()))
                if (inst.getEffect().value().getCategory() == MobEffectCategory.HARMFUL && m.removeEffect(inst.getEffect())) cured = true;
        }
        if (fire && m.isOnFire()) { m.clearFire(); cured = true; }
        if (freeze && m.getTicksFrozen() > 0) { m.setTicksFrozen(0); cured = true; }
        if (!cured) { say(player, m.getTypeName().getString() + " has nothing this can cure."); return InteractionResult.FAIL; }
        m.playSound(SoundEvents.AMETHYST_BLOCK_CHIME, 0.9f, 1.5f);
        if (!player.hasInfiniteMaterials()) stack.shrink(1);
        say(player, m.getTypeName().getString() + " feels better.");
        return InteractionResult.SUCCESS;
    }

    private static void say(Player p, String msg) { p.sendOverlayMessage(Component.literal(msg)); }
}
