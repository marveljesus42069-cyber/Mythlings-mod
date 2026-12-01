package dev.mythlings.world;

import dev.mythlings.Mythlings;
import dev.mythlings.core.Characters;
import dev.mythlings.core.Compass;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;

import java.util.Set;

/**
 * The named people of the new structures (core/Characters). A villager tagged {@code mythlings_npc:<id>} tells its next unheard story
 * each time you talk to it; GUIDE characters first point you at the nearest guaranteed structure of their speciality. Finishing all of
 * a character's stories gives a one-time gift, and hearing stories anywhere unlocks the global Milestones. All progress is player tags.
 * UNCOMPILED against 26.2 until the first build; the rules and every line of text live in the tested core classes.
 */
public final class CharacterNpcs {
    private CharacterNpcs() {}

    public static void register() {
        UseEntityCallback.EVENT.register((player, level, hand, entity, hit) -> {
            if (hand != InteractionHand.MAIN_HAND || !"villager".equals(BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()).getPath())) return InteractionResult.PASS;
            Characters.Character c = null;
            for (String t : entity.entityTags()) if (t.startsWith(Characters.TAG_PREFIX)) { c = Characters.byId(t.substring(Characters.TAG_PREFIX.length())); break; }
            if (c == null) return InteractionResult.PASS;
            if (level.isClientSide() || !(player instanceof ServerPlayer sp)) return InteractionResult.SUCCESS;   // swallow the click: no trade screen
            talk(sp, entity, c);
            return InteractionResult.SUCCESS;
        });
    }

    private static void say(ServerPlayer p, Characters.Character c, String line) {
        p.sendSystemMessage(Component.literal("<" + c.name() + "> ").withStyle(ChatFormatting.GOLD).append(Component.literal(line).withStyle(ChatFormatting.WHITE)));
    }

    private static void talk(ServerPlayer p, Entity npc, Characters.Character c) {
        Set<String> tags = p.entityTags();
        Characters.Story next = null;
        for (Characters.Story s : c.stories()) if (!tags.contains(Characters.heardTag(s))) { next = s; break; }
        say(p, c, next == null ? c.doneLine() : c.greetings().get(Math.floorMod(p.getRandom().nextInt(), c.greetings().size())));
        if (c.kind() == Characters.Kind.GUIDE) guide(p, c);
        if (next == null) return;

        p.addTag(Characters.heardTag(next));
        int mine = 0; for (Characters.Story s : c.stories()) if (p.entityTags().contains(Characters.heardTag(s))) mine++;
        p.sendSystemMessage(Component.literal("--- " + next.title() + " ---").withStyle(ChatFormatting.GOLD));
        for (String page : next.pages()) p.sendSystemMessage(Component.literal(page).withStyle(ChatFormatting.WHITE));
        p.sendSystemMessage(Component.literal("(" + c.name() + ": story " + mine + " of " + c.stories().size() + ". Lore collected: " + totalHeard(p) + "/" + Characters.totalStories() + ")").withStyle(ChatFormatting.DARK_GRAY));
        npc.playSound(SoundEvents.BOOK_PAGE_TURN, 1.0f, 1.0f);

        if (mine == c.stories().size() && !p.entityTags().contains(Characters.giftTag(c.id()))) {
            p.addTag(Characters.giftTag(c.id()));
            say(p, c, c.gift().line());
            give(p, c.gift().item(), c.gift().count());
        }
        for (Characters.Milestone m : Characters.milestones()) {
            if (totalHeard(p) >= m.stories() && !p.entityTags().contains(Characters.milestoneTag(m.stories()))) {
                p.addTag(Characters.milestoneTag(m.stories()));
                p.sendSystemMessage(Component.literal("Lore title earned: " + m.title() + "  (" + m.stories() + " stories heard)").withStyle(ChatFormatting.AQUA));
                give(p, m.item(), m.count());
                npc.playSound(SoundEvents.PLAYER_LEVELUP, 0.8f, 1.2f);
            }
        }
    }

    private static int totalHeard(ServerPlayer p) {
        int n = 0;
        for (Characters.Character c : Characters.all()) for (Characters.Story s : c.stories()) if (p.entityTags().contains(Characters.heardTag(s))) n++;
        return n;
    }

    private static void give(ServerPlayer p, String itemId, int count) {
        var item = BuiltInRegistries.ITEM.getValue(Mythlings.id(itemId));
        ItemStack stack = new ItemStack(item, count);
        if (!p.getInventory().add(stack)) p.drop(stack, false);
        p.sendSystemMessage(Component.literal("Received: " + count + " x " + stack.getHoverName().getString()).withStyle(ChatFormatting.GREEN));
    }

    private static void guide(ServerPlayer p, Characters.Character c) {
        var found = StructureGuarantee.nearest(c.guidePrefix(), p.getX(), p.getZ());
        if (found.isEmpty()) { say(p, c, "I have no marks on my map for that yet. Wander a little and ask me again."); return; }
        double dx = found.get().x() - p.getX(), dz = found.get().z() - p.getZ();
        say(p, c, c.guideLine().replace("{what}", Characters.prettyStructure(found.get().type())).replace("{far}", Compass.far(Math.hypot(dx, dz))).replace("{dir}", Compass.dir(dx, dz)));
    }
}
