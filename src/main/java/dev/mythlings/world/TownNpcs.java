package dev.mythlings.world;

import dev.mythlings.Mythlings;
import dev.mythlings.core.CaughtLog;
import dev.mythlings.core.Quests;
import dev.mythlings.core.TownLore;
import dev.mythlings.entity.MythlingEntity;
import dev.mythlings.item.ModItems;
import dev.mythlings.party.PartyServer;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;

import java.util.List;
import java.util.Set;

/**
 * The town people. The datapack's town structure places ordinary villagers (no AI, invulnerable) carrying one of four tags; right-clicking one
 * runs the matching role here instead of opening a trade screen:
 *   mythlings_healer      Heal Center nurse: heals every Mythling you have out AND every Sealed Orb in your inventory, and cures them.
 *   mythlings_lorekeeper  tells the next unheard tale from TownLore (every tale once before any repeats).
 *   mythlings_questmaster hands in finished quests (reward items) and lists the next ones (Quests; progress comes from the Caught log).
 *   mythlings_townsfolk   shares a rumour.
 * UNCOMPILED against Minecraft 26.2 until CI builds it; all rules live in the tested core classes.
 */
public final class TownNpcs {
    private TownNpcs() {}
    public static final String HEALER = "mythlings_healer", LOREKEEPER = "mythlings_lorekeeper", QUESTMASTER = "mythlings_questmaster", FOLK = "mythlings_townsfolk", MARKET = "mythlings_market", TRAINER = "mythlings_trainer";
    private static final String HEARD = "mythlings_tale/";
    private static final float FULL = 100000f;   // same sentinel as the Revive Feather: SealedOrbItem clamps to the real max HP on release

    public static void register() {
        UseEntityCallback.EVENT.register((player, level, hand, entity, hit) -> {
            if (hand != InteractionHand.MAIN_HAND || !"villager".equals(BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()).getPath())) return InteractionResult.PASS;
            Set<String> tags = entity.entityTags();
            String role = tags.contains(HEALER) ? HEALER : tags.contains(LOREKEEPER) ? LOREKEEPER : tags.contains(QUESTMASTER) ? QUESTMASTER
                    : tags.contains(MARKET) ? MARKET : tags.contains(TRAINER) ? TRAINER : tags.contains(FOLK) ? FOLK : null;
            if (role == null) return InteractionResult.PASS;
            // Without editing the town's structure files, a third of the tagged townsfolk work the market stalls and another third are trainers
            // (stable per villager). A datapack that tags villagers mythlings_market / mythlings_trainer gets those roles directly.
            if (role == FOLK) { int k = Math.floorMod(entity.getUUID().hashCode(), 3); if (k == 0) role = MARKET; else if (k == 1) role = TRAINER; }
            if (level.isClientSide() || !(player instanceof ServerPlayer sp)) return InteractionResult.SUCCESS;   // swallow the click so no trade screen opens
            switch (role) {
                case HEALER -> heal(sp, entity);
                case LOREKEEPER -> lore(sp, entity);
                case QUESTMASTER -> quests(sp);
                case MARKET -> QuestServer.marketTalk(sp, sp.getMainHandItem());
                case TRAINER -> QuestServer.trainerTalk(sp);
                default -> sp.sendSystemMessage(Component.literal("<Townsperson> ").withStyle(ChatFormatting.GRAY).append(Component.literal(TownLore.rumour(level.getRandom().nextInt(10_000))).withStyle(ChatFormatting.WHITE)));
            }
            return InteractionResult.SUCCESS;
        });
    }

    // ------------------------------------------------------------------ Heal Center
    private static void heal(ServerPlayer p, net.minecraft.world.entity.Entity nurse) {
        int healed = 0;
        for (MythlingEntity m : PartyServer.out(p.level().getServer(), p.getUUID())) {
            boolean hurt = m.getHealth() < m.getMaxHealth() || !m.getActiveEffects().isEmpty() || m.isOnFire();
            m.heal(m.getMaxHealth());
            m.removeAllEffects();
            m.clearFire();
            m.setTicksFrozen(0);
            if (hurt) healed++;
        }
        var inv = p.getInventory();
        for (int i = 0; i < inv.getContainerSize(); i++) {
            ItemStack s = inv.getItem(i);
            if (s.getItem() != ModItems.SEALED_ORB) continue;
            CustomData data = s.get(DataComponents.CUSTOM_DATA);
            if (data == null) continue;
            CompoundTag tag = data.copyTag();
            if (tag.getFloatOr("Health", 0f) >= FULL) continue;
            tag.putFloat("Health", FULL);
            s.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
            healed++;
        }
        p.heal(p.getMaxHealth());
        if (nurse.level() instanceof ServerLevel sl) AttackFx.cosmeticAt(sl, dev.mythlings.core.FxEvent.REVIVE, nurse.position(), dev.mythlings.core.MythType.RADIANT, 1.8f);
        nurse.playSound(SoundEvents.AMETHYST_BLOCK_CHIME, 1.0f, 1.3f);
        p.sendSystemMessage(Component.literal("<Nurse> ").withStyle(ChatFormatting.LIGHT_PURPLE).append(Component.literal(healed == 0
                ? "Everyone looks perfectly well. Come back whenever you need us."
                : "All done. " + healed + " of your partners " + (healed == 1 ? "is" : "are") + " good as new. Take care of each other!").withStyle(ChatFormatting.WHITE)));
    }

    // ------------------------------------------------------------------ Lorekeeper
    private static void lore(ServerPlayer p, net.minecraft.world.entity.Entity keeper) {
        List<TownLore.Tale> tales = TownLore.tales();
        TownLore.Tale tale = null;
        for (TownLore.Tale t : tales) if (!p.entityTags().contains(HEARD + t.id())) { tale = t; break; }
        if (tale == null) {   // heard them all: begin again
            for (TownLore.Tale t : tales) p.removeTag(HEARD + t.id());
            tale = tales.get(0);
            p.sendSystemMessage(Component.literal("<Lorekeeper> You have heard everything I know. Let me begin again; stories change in the telling.").withStyle(ChatFormatting.GRAY));
        }
        p.addTag(HEARD + tale.id());
        int heard = 0;
        for (TownLore.Tale t : tales) if (p.entityTags().contains(HEARD + t.id())) heard++;
        p.sendSystemMessage(Component.literal("--- " + tale.title() + " ---").withStyle(ChatFormatting.GOLD));
        for (String page : tale.pages()) p.sendSystemMessage(Component.literal(page).withStyle(ChatFormatting.WHITE));
        p.sendSystemMessage(Component.literal("(Tale " + heard + " of " + tales.size() + ". Speak to me again for another.)").withStyle(ChatFormatting.DARK_GRAY));
        keeper.playSound(SoundEvents.BOOK_PAGE_TURN, 1.0f, 1.0f);
    }

    // ------------------------------------------------------------------ Quest Master
    private static void quests(ServerPlayer p) {
        Set<String> caught = CaughtLog.speciesFrom(p.entityTags());
        Set<String> claimed = Quests.claimedFrom(p.entityTags());
        int paid = 0;
        for (Quests.Quest q : Quests.offers(caught, claimed, 6)) {
            if (!Quests.done(q, caught)) continue;
            Item item = BuiltInRegistries.ITEM.getValue(Mythlings.id(q.reward()));
            ItemStack stack = new ItemStack(item, q.count());
            if (!p.getInventory().add(stack)) p.drop(stack, false);
            p.addTag(Quests.claimTag(q.id()));
            p.sendSystemMessage(Component.literal("Quest complete: " + q.title() + "  (+" + q.count() + " " + stack.getHoverName().getString() + ")").withStyle(ChatFormatting.GREEN));
            paid++;
        }
        claimed = Quests.claimedFrom(p.entityTags());
        List<Quests.Quest> open = Quests.offers(caught, claimed, 3);
        p.sendSystemMessage(Component.literal("--- Quest Board ---  (" + claimed.size() + "/" + Quests.all().size() + " done)").withStyle(ChatFormatting.GOLD));
        int tier = dev.mythlings.core.TownTier.tier(claimed.size());
        p.sendSystemMessage(Component.literal("Town: " + dev.mythlings.core.TownTier.name(tier) + (dev.mythlings.core.TownTier.toNext(claimed.size()) > 0 ? " (" + dev.mythlings.core.TownTier.toNext(claimed.size()) + " more quests to grow)" : "")
                + (dev.mythlings.core.TownTier.hasMarket(tier) ? "  Market open." : "") + (dev.mythlings.core.TownTier.hasTrainer(tier) ? "  Trainer open." : "")).withStyle(ChatFormatting.DARK_AQUA));
        if (open.isEmpty()) { p.sendSystemMessage(Component.literal("You have finished everything I can offer. The whole world thanks you.").withStyle(ChatFormatting.WHITE)); return; }
        for (Quests.Quest q : open) {
            int have = Math.min(q.n(), Quests.progress(q, caught));
            p.sendSystemMessage(Component.literal(q.title() + " [" + have + "/" + q.n() + "]").withStyle(ChatFormatting.YELLOW)
                    .append(Component.literal("  " + q.text()).withStyle(ChatFormatting.GRAY)));
        }
        if (paid == 0) p.sendSystemMessage(Component.literal("Catch Mythlings to fill these in, then come back to claim the rewards.").withStyle(ChatFormatting.DARK_GRAY));
    }
}
