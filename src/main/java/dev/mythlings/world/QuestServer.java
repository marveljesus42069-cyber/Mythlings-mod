package dev.mythlings.world;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import dev.mythlings.Mythlings;
import dev.mythlings.core.*;
import dev.mythlings.entity.MythlingEntity;
import dev.mythlings.net.DexPayload;
import dev.mythlings.net.KeyActionPayload;
import dev.mythlings.net.QuestLogPayload;
import dev.mythlings.party.PartyServer;
import dev.mythlings.party.Whistle;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.Commands;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.*;

/**
 * Server side of: the quest log (town quests + daily quests + trainer challenge), the journal screen data, the town market and the trainer.
 * All rules are in the tested core classes (Quests, DailyQuests, Trainer, Market, TownTier, Dex); this class reads/writes player tags and
 * talks to the game. UNCOMPILED against Minecraft 26.2.
 */
public final class QuestServer {
    private QuestServer() {}
    private static final Map<UUID, Long> MARKET_VISIT = new HashMap<>();
    private static final long VISIT_TICKS = 1200;

    public static void register() {
        PayloadTypeRegistry.clientboundPlay().register(QuestLogPayload.TYPE, QuestLogPayload.CODEC);
        PayloadTypeRegistry.clientboundPlay().register(DexPayload.TYPE, DexPayload.CODEC);
        PayloadTypeRegistry.serverboundPlay().register(KeyActionPayload.TYPE, KeyActionPayload.CODEC);
        ServerPlayNetworking.registerGlobalReceiver(KeyActionPayload.TYPE, (payload, ctx) -> handle(ctx.player(), payload));
        CommandRegistrationCallback.EVENT.register((dispatcher, registries, env) -> {
            dispatcher.register(Commands.literal("quests").executes(c -> { if (c.getSource().getEntity() instanceof ServerPlayer p) sendLog(p, true); return 1; }));
            dispatcher.register(Commands.literal("market")
                    .executes(c -> { if (c.getSource().getEntity() instanceof ServerPlayer p) marketList(p); return 1; })
                    .then(Commands.literal("buy").then(Commands.argument("offer", StringArgumentType.word())
                            .executes(c -> buyCommand(c.getSource().getEntity(), StringArgumentType.getString(c, "offer"), 1))
                            .then(Commands.argument("times", IntegerArgumentType.integer(1, 64))
                                    .executes(c -> buyCommand(c.getSource().getEntity(), StringArgumentType.getString(c, "offer"), IntegerArgumentType.getInteger(c, "times")))))));
        });
        // A wild Mythling dying to a player (or to a Mythling owned by a player) counts as a won fight for daily quests and the trainer's challenge.
        ServerLivingEntityEvents.AFTER_DEATH.register((entity, source) -> {
            if (!(entity instanceof MythlingEntity dead) || dead.isOwned() || !(entity.level() instanceof ServerLevel sl)) return;
            Entity killer = source.getEntity();
            ServerPlayer winner = null;
            if (killer instanceof ServerPlayer sp) winner = sp;
            else if (killer instanceof MythlingEntity k && k.getOwnerUuid() != null) winner = sl.getServer().getPlayerList().getPlayer(k.getOwnerUuid());
            if (winner == null) return;
            record(winner, DailyQuests.Event.DEFEAT_WILD, "", 1);
            trainerWin(winner, dead.species().rarity());
        });
    }

    private static void handle(ServerPlayer p, KeyActionPayload a) {
        switch (a.action()) {
            case KeyActionPayload.OPEN_PARTY -> PartyServer.sendState(p, true);
            case KeyActionPayload.OPEN_QUESTS -> sendLog(p, true);
            case KeyActionPayload.WHISTLE -> Whistle.blow(p, a.arg() == 1);
            case KeyActionPayload.OPEN_DEX -> sendDex(p, true);
            case KeyActionPayload.CLAIM_DAILY -> { claimDaily(p, a.arg()); sendLog(p, false); }
            case KeyActionPayload.RIDE_MOVE -> { if (p.getVehicle() instanceof MythlingEntity m) m.rideCast(p, a.arg()); }
            default -> { }
        }
    }

    // ------------------------------------------------------------------ tags
    private static List<String> tags(ServerPlayer p) { return new ArrayList<>(p.entityTags()); }
    private static void replaceTag(ServerPlayer p, String prefix, String tag) {
        for (String t : tags(p)) if (t.startsWith(prefix)) p.removeTag(t);
        p.addTag(tag);
    }
    private static long today(ServerPlayer p) { return DailyQuests.dayOf(((ServerLevel) p.level()).getOverworldClockTime()); }
    private static Item itemOf(String id) { return BuiltInRegistries.ITEM.getValue(id.contains(":") ? Identifier.parse(id) : Mythlings.id(id)); }
    private static void give(ServerPlayer p, ItemStack s) { if (!p.getInventory().add(s)) p.drop(s, false); }

    public static int claimedTownQuests(ServerPlayer p) { return Quests.claimedFrom(p.entityTags()).size(); }
    public static int townTier(ServerPlayer p) { return TownTier.tier(claimedTownQuests(p)); }

    // ------------------------------------------------------------------ daily quests
    /** Counts an event towards today's daily quests. Cheap when nothing matches (no tag is written). */
    public static void record(ServerPlayer p, DailyQuests.Event e, String filter, int amount) {
        long day = today(p);
        List<DailyQuests.Def> list = DailyQuests.forDay(day, p.getUUID());
        if (list.stream().noneMatch(d -> d.event() == e)) return;
        DailyQuests.State st = DailyQuests.State.parse(tags(p), day);
        String before = st.toTag();
        List<Integer> done = DailyQuests.record(st, list, e, filter, amount);
        if (st.toTag().equals(before)) return;
        replaceTag(p, DailyQuests.TAG_PREFIX, st.toTag());
        for (int i : done) {
            p.sendOverlayMessage(Component.literal("Daily quest complete: " + list.get(i).title() + "! Open your Quest Log to claim it."));
            p.playSound(net.minecraft.sounds.SoundEvents.PLAYER_LEVELUP, 0.6f, 1.6f);
        }
    }

    public static void onCatch(ServerPlayer p, Species s) {
        record(p, DailyQuests.Event.CATCH_ANY, "", 1);
        record(p, DailyQuests.Event.CATCH_TYPE, s.type().name(), 1);
    }

    public static void claimDaily(ServerPlayer p, int index) {
        long day = today(p);
        List<DailyQuests.Def> list = DailyQuests.forDay(day, p.getUUID());
        DailyQuests.State st = DailyQuests.State.parse(tags(p), day);
        DailyQuests.Def d = DailyQuests.claim(st, list, index);
        if (d == null) { p.sendOverlayMessage(Component.literal("That quest is not ready to claim.")); return; }
        replaceTag(p, DailyQuests.TAG_PREFIX, st.toTag());
        ItemStack stack = new ItemStack(itemOf(d.reward()), d.count());
        give(p, stack);
        p.sendSystemMessage(Component.literal("Daily quest claimed: " + d.title() + "  (+" + d.count() + " " + stack.getHoverName().getString() + ")").withStyle(ChatFormatting.GREEN));
        p.playSound(net.minecraft.sounds.SoundEvents.AMETHYST_BLOCK_CHIME, 1.0f, 1.5f);
    }

    // ------------------------------------------------------------------ trainer
    public static void trainerWin(ServerPlayer p, Rarity defeated) {
        Trainer.State st = Trainer.State.parse(tags(p));
        if (st.active().isEmpty() || st.complete()) return;
        Trainer.State next = st.win(defeated);
        if (next.equals(st)) return;
        replaceTag(p, Trainer.TAG_PREFIX, next.toTag());
        Trainer.Challenge c = Trainer.byId(next.active());
        p.sendOverlayMessage(Component.literal(next.complete() ? "Challenge complete: " + c.title() + "! Return to the trainer." : "Challenge " + c.title() + ": " + next.wins() + "/" + c.wins()));
    }

    public static void trainerTalk(ServerPlayer p) {
        int tier = townTier(p);
        String who = "<Trainer> ";
        if (!TownTier.hasTrainer(tier)) {
            say(p, who, "The trainer's hall is not open yet. Help the town grow first (" + (TownTier.NEEDED[2] - claimedTownQuests(p)) + " more quests).");
            return;
        }
        Trainer.State st = Trainer.State.parse(tags(p));
        if (st.complete()) {
            Trainer.Challenge c = Trainer.byId(st.active());
            ItemStack stack = new ItemStack(itemOf(c.reward()), c.count());
            give(p, stack);
            replaceTag(p, Trainer.TAG_PREFIX, st.claim().toTag());
            say(p, who, "Well fought! " + c.title() + " is yours. (+" + c.count() + " " + stack.getHoverName().getString() + ")");
            return;
        }
        if (!st.active().isEmpty()) {
            Trainer.Challenge c = Trainer.byId(st.active());
            say(p, who, c.title() + ": " + c.text() + " (" + st.wins() + "/" + c.wins() + ")");
            return;
        }
        List<Trainer.Challenge> offered = Trainer.offered(tier, st.claimed());
        if (offered.isEmpty()) { say(p, who, "You have beaten every challenge I have. The roads are yours."); return; }
        Trainer.Challenge c = offered.get(0);
        replaceTag(p, Trainer.TAG_PREFIX, st.start(c.id()).toTag());
        say(p, who, "New challenge: " + c.title() + ". " + c.text() + " Reward: " + c.count() + " x " + c.reward().replace('_', ' ') + ".");
    }

    // ------------------------------------------------------------------ market
    public static void visitMarket(ServerPlayer p) { MARKET_VISIT.put(p.getUUID(), p.level().getGameTime()); }

    public static void marketTalk(ServerPlayer p, ItemStack held) {
        int tier = townTier(p);
        if (!TownTier.hasMarket(tier)) { say(p, "<Trader> ", "The market stalls are not open yet. Help the town grow first (" + (TownTier.NEEDED[1] - claimedTownQuests(p)) + " more quests)."); return; }
        visitMarket(p);
        if (!held.isEmpty()) {
            Identifier held_id = BuiltInRegistries.ITEM.getKey(held.getItem());
            for (Market.Offer o : Market.available(tier)) {
                if (!Identifier.parse(o.give().contains(":") ? o.give() : "mythlings:" + o.give()).equals(held_id)) continue;
                buy(p, o, p.isShiftKeyDown() ? 64 : 1);
                return;
            }
        }
        marketList(p);
    }

    public static void marketList(ServerPlayer p) {
        int tier = townTier(p);
        if (!TownTier.hasMarket(tier)) { p.sendSystemMessage(Component.literal("The market is not open yet.").withStyle(ChatFormatting.GRAY)); return; }
        p.sendSystemMessage(Component.literal("--- Market (" + TownTier.name(tier) + ") ---").withStyle(ChatFormatting.GOLD));
        for (Market.Offer o : Market.available(tier))
            p.sendSystemMessage(Component.literal(o.id() + ": ").withStyle(ChatFormatting.YELLOW).append(Component.literal(o.line().replace('_', ' ')).withStyle(ChatFormatting.WHITE)));
        p.sendSystemMessage(Component.literal("Hold an item up to a trader to sell it, or type /market buy <name> [times] within a minute of visiting one.").withStyle(ChatFormatting.DARK_GRAY));
    }

    private static int buyCommand(Entity e, String id, int times) {
        if (!(e instanceof ServerPlayer p)) return 0;
        Long v = MARKET_VISIT.get(p.getUUID());
        if (v == null || p.level().getGameTime() - v > VISIT_TICKS) { p.sendSystemMessage(Component.literal("Speak to a market trader first.").withStyle(ChatFormatting.GRAY)); return 0; }
        Market.Offer o = Market.byId(id);
        if (o == null || o.minTier() > townTier(p)) { p.sendSystemMessage(Component.literal("The market has no such offer.").withStyle(ChatFormatting.GRAY)); return 0; }
        return buy(p, o, times) ? 1 : 0;
    }

    private static boolean buy(ServerPlayer p, Market.Offer o, int times) {
        Item giveItem = itemOf(o.give());
        int have = 0;
        var inv = p.getInventory();
        for (int i = 0; i < inv.getContainerSize(); i++) { ItemStack s = inv.getItem(i); if (s.getItem() == giveItem) have += s.getCount(); }
        int t = Math.min(times, Market.times(o, have));
        if (t <= 0) { say(p, "<Trader> ", "I need " + o.giveCount() + " x " + o.give().replace("minecraft:", "").replace('_', ' ') + " for that."); return false; }
        int remove = t * o.giveCount();
        for (int i = 0; i < inv.getContainerSize() && remove > 0; i++) {
            ItemStack s = inv.getItem(i);
            if (s.getItem() != giveItem) continue;
            int take = Math.min(remove, s.getCount()); s.shrink(take); remove -= take;
        }
        ItemStack out = new ItemStack(itemOf(o.get()), o.getCount() * t);
        give(p, out);
        say(p, "<Trader> ", "Deal! " + out.getCount() + " x " + out.getHoverName().getString() + " for " + (t * o.giveCount()) + " x " + o.give().replace("minecraft:", "").replace('_', ' ') + ".");
        p.playSound(net.minecraft.sounds.SoundEvents.AMETHYST_BLOCK_CHIME, 1.0f, 1.2f);
        return true;
    }

    private static void say(ServerPlayer p, String who, String msg) {
        p.sendSystemMessage(Component.literal(who).withStyle(ChatFormatting.AQUA).append(Component.literal(msg).withStyle(ChatFormatting.WHITE)));
    }

    // ------------------------------------------------------------------ quest log rows
    public static void sendLog(ServerPlayer p, boolean open) {
        List<String> rows = new ArrayList<>();
        Set<String> caught = CaughtLog.speciesFrom(p.entityTags()), claimed = Quests.claimedFrom(p.entityTags());
        int tier = TownTier.tier(claimed.size());
        String next = TownTier.toNext(claimed.size()) > 0 ? "  (" + TownTier.toNext(claimed.size()) + " more quests to " + TownTier.name(tier + 1) + ")" : "  (top tier)";
        rows.add("H|Town: " + TownTier.name(tier) + next + "   Quests done: " + claimed.size() + "/" + Quests.all().size());
        long day = today(p);
        List<DailyQuests.Def> daily = DailyQuests.forDay(day, p.getUUID());
        DailyQuests.State st = DailyQuests.State.parse(tags(p), day);
        for (int i = 0; i < daily.size(); i++) {
            DailyQuests.Def d = daily.get(i);
            rows.add("D|" + i + "|" + d.title() + "|" + d.text() + "|" + st.progress[i] + "|" + d.n() + "|" + (st.claimed[i] ? 1 : 0) + "|" + d.count() + " x " + d.reward().replace('_', ' '));
        }
        for (Quests.Quest q : Quests.offers(caught, claimed, 6))
            rows.add("T|" + q.title() + "|" + q.text() + "|" + Math.min(q.n(), Quests.progress(q, caught)) + "|" + q.n() + "|" + (Quests.done(q, caught) ? 1 : 0));
        if (TownTier.hasTrainer(tier)) {
            Trainer.State ts = Trainer.State.parse(tags(p));
            Trainer.Challenge c = Trainer.byId(ts.active());
            if (c != null) rows.add("C|" + c.title() + "|" + c.text() + "|" + ts.wins() + "|" + c.wins() + "|" + (ts.complete() ? "ready" : "active"));
            else if (!Trainer.offered(tier, ts.claimed()).isEmpty()) rows.add("C|Trainer's challenge|Speak to the trainer in town for a new challenge.|0|1|available");
        }
        ServerPlayNetworking.send(p, new QuestLogPayload(open, rows));
    }

    public static void sendDex(ServerPlayer p, boolean open) {
        ServerPlayNetworking.send(p, new DexPayload(open, List.copyOf(CaughtLog.speciesFrom(p.entityTags())), List.copyOf(Dex.shiniesFrom(p.entityTags()))));
    }
}
