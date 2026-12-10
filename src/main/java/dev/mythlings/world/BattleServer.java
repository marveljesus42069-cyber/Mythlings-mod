package dev.mythlings.world;

import dev.mythlings.core.*;
import dev.mythlings.core.TeamBattle.Event;
import dev.mythlings.core.TeamBattle.Outcome;
import dev.mythlings.entity.MythlingEntity;
import dev.mythlings.item.OrbItem;
import dev.mythlings.item.SealedOrbItem;
import dev.mythlings.net.BattleActionPayload;
import dev.mythlings.net.BattleStatePayload;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.phys.Vec3;

import java.util.*;

/**
 * Turn-based fights: the player's team (one or TWO Mythlings out) against a WILD Mythling. During a fight the player can pick a move for each
 * Mythling, switch a Mythling for one from their Sealed Orbs, throw an orb to CATCH the wild one, or run. Fights against vanilla mobs and
 * wild-vs-wild fights stay real-time. The rules live in the tested core/TeamBattle; this class runs the schedule (one event every EVENT_TICKS),
 * syncs real HP, swaps the real entities when switching, takes the thrown orb out of the inventory and applies the result.
 * UNCOMPILED against Minecraft 26.2.
 */
public final class BattleServer {
    private BattleServer() {}
    static final int EVENT_TICKS = 34, MAX_DIST = 40, AFTER_FLEE_TICKS = 300;
    private static final String BENCH_TAG = "BattleRef";

    private static final class Battle {
        ServerPlayer player; final MythlingEntity[] allies = new MythlingEntity[TeamBattle.SLOTS]; MythlingEntity foe; TeamBattle tb;
        final int[] choice = {TeamBattle.NONE, TeamBattle.NONE};
        int turnSlot = 0, caughtTier = 0;
        final ArrayDeque<Event> queue = new ArrayDeque<>();
        int wait = 0; boolean awaiting = false; boolean over = false; String lastText = "";
    }
    private static final Map<UUID, Battle> BY_PLAYER = new HashMap<>();
    private static final Map<UUID, Long> COOLDOWN = new HashMap<>();   // wild foe uuid -> game time until which it will not start a new battle

    public static void register() {
        PayloadTypeRegistry.clientboundPlay().register(BattleStatePayload.TYPE, BattleStatePayload.CODEC);
        PayloadTypeRegistry.serverboundPlay().register(BattleActionPayload.TYPE, BattleActionPayload.CODEC);
        ServerPlayNetworking.registerGlobalReceiver(BattleActionPayload.TYPE, (payload, ctx) -> choose(ctx.player(), payload.choice()));
        ServerTickEvents.END_SERVER_TICK.register(server -> tickAll(server));
        // Battles only start when YOU choose: sneak + attack a wild Mythling while one of yours is out.
        net.fabricmc.fabric.api.event.player.AttackEntityCallback.EVENT.register((player, level, hand, entity, hit) -> {
            if (level.isClientSide() || !player.isShiftKeyDown() || !(entity instanceof MythlingEntity foe) || foe.isOwned()) return net.minecraft.world.InteractionResult.PASS;
            if (player instanceof ServerPlayer sp && level instanceof ServerLevel sl) challenge(sp, sl, foe);
            return net.minecraft.world.InteractionResult.FAIL;
        });
    }

    /** Player-started battle: the first free Mythling of yours that is out fights the wild one. */
    public static void challenge(ServerPlayer p, ServerLevel level, MythlingEntity foe) {
        if (BY_PLAYER.containsKey(p.getUUID()) || inBattle(foe)) return;
        Long until = COOLDOWN.get(foe.getUUID());
        if (until != null && level.getGameTime() < until) { p.sendOverlayMessage(net.minecraft.network.chat.Component.literal("It does not want to fight right now.")); return; }
        if (foe.isVehicle() || foe.isCapturing() || foe.distanceTo(p) > MAX_DIST) return;
        MythlingEntity mine = null;
        for (MythlingEntity o : dev.mythlings.party.PartyServer.out(level.getServer(), p.getUUID()))
            if (mine == null && o.isAlive() && !inBattle(o) && !o.isVehicle() && !o.isCapturing() && o.distanceTo(foe) < MAX_DIST) mine = o;
        if (mine == null) { p.sendOverlayMessage(net.minecraft.network.chat.Component.literal("Send out a Mythling first, then sneak + attack a wild one to challenge it.")); return; }
        start(p, mine, foe);
    }

    public static boolean inBattle(MythlingEntity m) {
        for (Battle b : BY_PLAYER.values()) { if (b.foe == m) return true; for (MythlingEntity a : b.allies) if (a == m) return true; }
        return false;
    }

    /**
     * Called when a Mythling is about to attack {@code target}. Returns true when the real-time attack must NOT happen (a turn-based
     * battle is running or just started, or one just ended). False for everything that stays real-time.
     */
    public static boolean intercept(MythlingEntity attacker, LivingEntity target) {
        if (!(target instanceof MythlingEntity other) || !(attacker.level() instanceof ServerLevel level)) return false;
        if (attacker.isOwned() == other.isOwned()) return false;            // wild vs wild and owned vs owned: not part of this system
        MythlingEntity mine = attacker.isOwned() ? attacker : other, foe = attacker.isOwned() ? other : attacker;
        return true;   // no automatic battles: walking up to a wild Mythling does nothing until you sneak + attack it
    }

    private static boolean freeToJoin(MythlingEntity o, MythlingEntity foe, ServerPlayer p) {
        return o.isAlive() && !o.isRemoved() && !inBattle(o) && !o.isVehicle() && !o.isCapturing() && o.level() == foe.level()
                && o.distanceTo(foe) < MAX_DIST && o.distanceTo(p) < MAX_DIST;
    }

    private static void start(ServerPlayer p, MythlingEntity mine, MythlingEntity foe) {
        Battle b = new Battle();
        b.player = p; b.foe = foe; b.allies[0] = mine;
        // a second Mythling that is out joins: 2-vs-1
        for (MythlingEntity o : dev.mythlings.party.PartyServer.out(p.level().getServer(), p.getUUID()))
            if (o != mine && b.allies[1] == null && freeToJoin(o, foe, p)) b.allies[1] = o;
        List<TurnBattle.Fighter> field = new ArrayList<>();
        for (MythlingEntity a : b.allies) if (a != null) field.add(fighter(a));
        b.tb = new TeamBattle(field, buildBench(p), fighter(foe), new Random(), (tier, f, r) -> rollCatch(b, tier, f, r));
        b.tb.weather = dev.mythlings.core.BattleField.of(foe.level().isRaining(), foe.level().isThundering());
        BY_PLAYER.put(p.getUUID(), b);
        for (MythlingEntity m : b.allies) if (m != null) { m.setInBattle(true); m.setTarget(null); m.getNavigation().stop(); }
        foe.setInBattle(true); foe.setTarget(null); foe.getNavigation().stop();
        face(b);
        b.lastText = "A wild " + foe.species().displayName() + " (Lv " + foe.mythLevel() + ") wants to fight!" + (b.allies[1] != null ? " Two against one!" : "");
        askNext(b);
    }

    private static TurnBattle.Fighter fighter(MythlingEntity m) {
        return new TurnBattle.Fighter(m.species().displayName(), m.species().type(), m.mythLevel(), m.getHealth(), m.getMaxHealth(),
                m.statAttack(), m.statDefense(), m.statSpeed(), m.isShiny(), m.abilities());
    }

    // ---------- bench = Sealed Orbs in the inventory ----------
    private static List<TurnBattle.Fighter> buildBench(ServerPlayer p) {
        List<TurnBattle.Fighter> bench = new ArrayList<>();
        var inv = p.getInventory();
        for (int i = 0; i < inv.getContainerSize() && bench.size() < TeamBattle.MAX_BENCH; i++) {
            ItemStack st = inv.getItem(i);
            if (!(st.getItem() instanceof SealedOrbItem) || SealedOrbItem.isOut(st)) continue;
            CustomData d = st.get(DataComponents.CUSTOM_DATA);
            if (d == null) continue;
            CompoundTag tag = d.copyTag();
            Species s = Species.byId(tag.getStringOr("Species", ""));
            if (s == null) continue;
            int level = tag.getIntOr("Level", Levels.LEGACY_LEVEL);
            double max = Levels.scaled(s.hp(), level), hp = Math.min(max, tag.getFloatOr("Health", (float) max));
            if (hp <= 1.01) continue;                                  // fainted Mythlings (1 HP) cannot be sent in
            bench.add(TurnBattle.Fighter.of(s, level, tag.getBooleanOr("Shiny", false), hp / max));
            tag.putInt(BENCH_TAG, bench.size() - 1);
            st.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
        }
        return bench;
    }

    /** Marks a sealed orb as bench member {@code ref} for the running battle. */
    public static void tagBench(ItemStack stack, int ref) {
        CustomData d = stack.get(DataComponents.CUSTOM_DATA);
        CompoundTag tag = d == null ? new CompoundTag() : d.copyTag();
        tag.putInt(BENCH_TAG, ref);
        stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
    }

    private static ItemStack benchStack(ServerPlayer p, int ref) {
        var inv = p.getInventory();
        for (int i = 0; i < inv.getContainerSize(); i++) {
            ItemStack st = inv.getItem(i);
            if (!(st.getItem() instanceof SealedOrbItem) || SealedOrbItem.isOut(st)) continue;
            CustomData d = st.get(DataComponents.CUSTOM_DATA);
            if (d != null && d.copyTag().getIntOr(BENCH_TAG, -1) == ref) return st;
        }
        return ItemStack.EMPTY;
    }

    /** Removes the battle tags again, so orbs never keep battle data (stacking, saving). */
    private static void untag(ServerPlayer p) {
        var inv = p.getInventory();
        for (int i = 0; i < inv.getContainerSize(); i++) {
            ItemStack st = inv.getItem(i);
            if (!(st.getItem() instanceof SealedOrbItem) || SealedOrbItem.isOut(st)) continue;
            CustomData d = st.get(DataComponents.CUSTOM_DATA);
            if (d == null) continue;
            CompoundTag tag = d.copyTag();
            if (tag.contains(BENCH_TAG)) { tag.remove(BENCH_TAG); st.set(DataComponents.CUSTOM_DATA, CustomData.of(tag)); }
        }
    }

    // ---------- orbs for catching ----------
    private static int[] orbCounts(ServerPlayer p) {
        int[] c = new int[OrbTier.values().length];
        var inv = p.getInventory();
        for (int i = 0; i < inv.getContainerSize(); i++) { ItemStack st = inv.getItem(i); if (st.getItem() instanceof OrbItem o) c[o.tier.ordinal()] += st.getCount(); }
        return c;
    }

    private static boolean takeOrb(ServerPlayer p, int tier) {
        var inv = p.getInventory();
        for (int i = 0; i < inv.getContainerSize(); i++) { ItemStack st = inv.getItem(i); if (st.getItem() instanceof OrbItem o && o.tier.ordinal() == tier && !st.isEmpty()) { st.shrink(1); return true; } }
        return false;
    }

    /** Shakes 0..3 (3 = caught) with the same odds as a thrown orb: the chance of 3 is exactly CatchCalc.chance. */
    private static int rollCatch(Battle b, int tierIdx, TurnBattle.Fighter f, Random r) {
        OrbTier[] ts = OrbTier.values();
        OrbTier tier = ts[Math.max(0, Math.min(ts.length - 1, tierIdx))];
        double chance = CatchCalc.chance(b.foe.species().rarity(), tier, f.hp / f.maxHp, b.foe.isShiny() ? 0.8 : 1.0, b.foe.mythLevel());
        double per = Math.pow(chance, 1.0 / 3.0);
        int shakes = 0;
        while (shakes < 3 && r.nextDouble() < per) shakes++;
        return shakes;
    }

    // ---------- view / flow ----------
    private static void face(Battle b) {
        MythlingEntity first = null;
        for (MythlingEntity a : b.allies) if (a != null && a.isAlive()) { a.getLookControl().setLookAt(b.foe, 60f, 60f); if (first == null) first = a; }
        if (first != null) b.foe.getLookControl().setLookAt(first, 60f, 60f);
    }

    private static void send(Battle b, int phase, String outcome) {
        TurnBattle.Fighter turn = b.turnSlot >= 0 && b.turnSlot < TeamBattle.SLOTS ? b.tb.field[b.turnSlot] : null;
        List<TeamView.Side> field = new ArrayList<>(), bench = new ArrayList<>();
        for (TurnBattle.Fighter f : b.tb.field) field.add(TeamView.side(f));
        for (TurnBattle.Fighter f : b.tb.bench) bench.add(TeamView.side(f));
        TeamView v = new TeamView(phase, b.tb.round(), b.turnSlot, field, TeamView.side(b.tb.foe), phase == TeamView.CHOOSE ? TeamView.moves(turn) : List.of(),
                bench, orbCounts(b.player), b.lastText, outcome);
        ServerPlayNetworking.send(b.player, new BattleStatePayload(v.encode()));
    }

    /** Asks for the next choice (the first Mythling on the field that has none yet), or plays the round when everyone has chosen. */
    private static void askNext(Battle b) {
        for (int s = 0; s < TeamBattle.SLOTS; s++) if (b.tb.slotActive(s) && b.choice[s] == TeamBattle.NONE) {
            b.turnSlot = s; b.awaiting = true; send(b, TeamView.CHOOSE, ""); return;
        }
        b.awaiting = false;
        List<Event> ev = b.tb.playRound(b.choice.clone());
        Arrays.fill(b.choice, TeamBattle.NONE);
        if (ev.isEmpty()) { b.lastText = "That combination is not allowed."; askNext(b); return; }
        b.queue.addAll(ev); b.wait = 0;
    }

    private static void choose(ServerPlayer p, int choice) {
        Battle b = BY_PLAYER.get(p.getUUID());
        if (b == null || !b.awaiting || b.over) return;
        int slot = b.turnSlot;
        if (!b.tb.valid(slot, choice)) { b.lastText = "Pick a move that is ready."; send(b, TeamView.CHOOSE, ""); return; }
        if (TeamBattle.isCatch(choice)) {
            int tier = TeamBattle.CATCH_BASE - choice;
            int[] have = orbCounts(p);
            if (tier < 0 || tier >= have.length || have[tier] <= 0) { b.lastText = "You have none of that orb."; send(b, TeamView.CHOOSE, ""); return; }
            for (int s = 0; s < TeamBattle.SLOTS; s++) if (s != slot && TeamBattle.isCatch(b.choice[s])) { b.lastText = "Only one orb per turn."; send(b, TeamView.CHOOSE, ""); return; }
        }
        if (TeamBattle.isSwitch(choice)) for (int s = 0; s < TeamBattle.SLOTS; s++) if (s != slot && b.choice[s] == choice) { b.lastText = "Another Mythling is already going in."; send(b, TeamView.CHOOSE, ""); return; }
        b.choice[slot] = choice;
        askNext(b);
    }

    private static void tickAll(net.minecraft.server.MinecraftServer server) {
        if (BY_PLAYER.isEmpty() && COOLDOWN.isEmpty()) return;
        for (Battle b : new ArrayList<>(BY_PLAYER.values())) {
            if (!valid(b)) { abort(b); continue; }
            face(b);
            if (b.wait > 0) { b.wait--; continue; }
            Event e = b.queue.poll();
            if (e != null) { play(b, e); b.wait = EVENT_TICKS; continue; }
            if (b.awaiting || b.over) continue;
            if (b.tb.outcome() == Outcome.ONGOING) { Arrays.fill(b.choice, TeamBattle.NONE); askNext(b); }
            else finish(b);
        }
        if (server.getTickCount() % 1200 == 0 && !COOLDOWN.isEmpty()) { long now = server.overworld().getGameTime(); COOLDOWN.values().removeIf(t -> t < now); }
    }

    private static boolean valid(Battle b) {
        if (b.player.hasDisconnected() || !b.player.isAlive() || !b.foe.isAlive() || b.foe.isRemoved() || b.foe.distanceTo(b.player) >= MAX_DIST + 8) return false;
        for (int s = 0; s < TeamBattle.SLOTS; s++) {
            MythlingEntity a = b.allies[s];
            if (a == null) continue;
            if (!a.isAlive() || a.isRemoved() || a.level() != b.foe.level() || a.distanceTo(b.player) >= MAX_DIST + 8) return false;
        }
        return b.allies[0] != null || b.allies[1] != null;
    }

    // ---------- playing one event ----------
    private static void play(Battle b, Event e) {
        ServerLevel level = (ServerLevel) b.foe.level();
        String sp = e.special();
        if (sp.startsWith("switch:")) {
            String[] q = sp.split(":");
            doSwitch(b, Integer.parseInt(q[1]), Integer.parseInt(q[2]), level);
        } else if (sp.startsWith("faint:")) {
            int slot = Integer.parseInt(sp.substring(6));
            MythlingEntity m = b.allies[slot];
            if (m != null && m.isAlive()) { m.setHealth(1.0f); m.setInBattle(false); m.battleFaint(); }   // faints into a Sealed Orb with 1 HP
            b.allies[slot] = null;
        } else if (sp.startsWith("catch:")) {
            String[] q = sp.split(":");
            int tier = Integer.parseInt(q[1]), shakes = Integer.parseInt(q[2]);
            takeOrb(b.player, tier);
            level.playSound(null, b.foe.blockPosition(), SoundEvents.SNOWBALL_THROW, SoundSource.PLAYERS, 0.6f, 0.7f);
            if (b.foe instanceof dev.mythlings.entity.MythlingEntity fm) AttackFx.cosmetic(dev.mythlings.core.FxEvent.CAPTURE_START, fm);
            if (shakes >= 3) b.caughtTier = tier;
            else level.playSound(null, b.foe.blockPosition(), SoundEvents.ITEM_BREAK.value(), SoundSource.NEUTRAL, 0.8f, 0.8f);
        }
        if (e.moveId() != null) {
            Ability a = Ability.byId(e.moveId());
            MythlingEntity actor = e.actor() == 0 ? (e.slot() >= 0 ? b.allies[e.slot()] : null) : b.foe;
            MythlingEntity target = e.actor() == 0 ? b.foe : (e.target() >= 0 ? b.allies[e.target()] : firstAlly(b));
            if (a != null && actor != null && target != null) actor.showMove(a, target, !e.hit());
        }
        try { b.player.lookAt(net.minecraft.commands.arguments.EntityAnchorArgument.Anchor.EYES, b.foe.getEyePosition()); } catch (RuntimeException ignored) { }
        syncHp(b, e);
        b.lastText = e.text();
        send(b, TeamView.ANIMATING, "");
    }

    private static MythlingEntity firstAlly(Battle b) { for (MythlingEntity a : b.allies) if (a != null && a.isAlive()) return a; return null; }

    private static void syncHp(Battle b, Event e) {
        double[] hp = {e.hpA(), e.hpB()};
        for (int s = 0; s < TeamBattle.SLOTS; s++) { MythlingEntity m = b.allies[s]; if (m != null && m.isAlive()) m.setHealth((float) Math.max(1.0, hp[s])); }   // a faint is applied by its own event
        if (b.foe.isAlive()) b.foe.setHealth((float) Math.max(1.0, e.hpFoe()));
    }

    /** Swaps the real entities: the Mythling on the field goes back into a tagged Sealed Orb, the bench member's orb is opened in its place. */
    private static void doSwitch(Battle b, int slot, int benchIdx, ServerLevel level) {
        MythlingEntity old = b.allies[slot];
        ItemStack orb = benchStack(b.player, benchIdx);
        if (orb.isEmpty()) return;
        Vec3 at = old != null ? old.position() : b.player.position().add(b.player.getLookAngle().multiply(1.5, 0, 1.5));
        MythlingEntity fresh = SealedOrbItem.spawnFrom(level, b.player, orb, at);
        if (fresh == null) return;
        orb.shrink(1);
        if (old != null && old.isAlive()) {
            old.setInBattle(false);
            ItemStack sealed = old.sealForBattle(benchIdx);          // tagged with the bench index it now occupies
            if (!b.player.getInventory().add(sealed)) b.player.drop(sealed, false);
            if (old instanceof dev.mythlings.entity.MythlingEntity om) AttackFx.cosmetic(dev.mythlings.core.FxEvent.POOF, om);
            old.discard();
        }
        fresh.setInBattle(true); fresh.setTarget(null); fresh.getNavigation().stop();
        fresh.sentOutEffect(level);
        b.allies[slot] = fresh;
    }

    // ---------- end of the fight ----------
    private static void finish(Battle b) {
        b.over = true;
        Outcome o = b.tb.outcome();
        MythlingEntity lead = null;
        for (MythlingEntity a : b.allies) if (a != null && a.isAlive() && lead == null) lead = a;
        String leadName = lead != null ? lead.species().displayName() : "Your team";
        b.lastText = switch (o) {
            case WIN -> leadName + " won the battle!";
            case LOSE -> "Your Mythlings fainted...";
            case CAUGHT -> b.foe.species().displayName() + " is yours!";
            default -> "You got away.";
        };
        send(b, TeamView.END, o.name());
        BY_PLAYER.remove(b.player.getUUID());
        untag(b.player);
        ServerLevel level = (ServerLevel) b.foe.level();
        for (MythlingEntity a : b.allies) if (a != null) { a.setInBattle(false); a.setTarget(null); }
        b.foe.setInBattle(false); b.foe.setTarget(null);
        switch (o) {
            case WIN -> {
                for (MythlingEntity a : b.allies) if (a != null && a.isAlive() && a != lead) a.battleShareXp(b.foe);   // the partner earns XP too
                if (lead != null) lead.battleWon(b.foe);                                                                // XP + win count, then the wild one goes down
            }
            case CAUGHT -> b.foe.completeCatch(level, OrbTier.values()[Math.max(0, Math.min(OrbTier.values().length - 1, b.caughtTier))], b.player);
            default -> COOLDOWN.put(b.foe.getUUID(), level.getGameTime() + AFTER_FLEE_TICKS);
        }
    }

    /** The player left, someone despawned, or they got too far apart: end without a result and give everyone their real HP back. */
    private static void abort(Battle b) {
        BY_PLAYER.remove(b.player.getUUID());
        for (int s = 0; s < TeamBattle.SLOTS; s++) {
            MythlingEntity m = b.allies[s];
            if (m == null) continue;
            m.setInBattle(false);
            if (m.isAlive() && b.tb.field[s] != null) m.setHealth((float) Math.max(1.0, b.tb.field[s].hp));
        }
        b.foe.setInBattle(false);
        if (b.foe.isAlive()) { b.foe.setHealth((float) Math.max(1.0, b.tb.foe.hp)); COOLDOWN.put(b.foe.getUUID(), b.foe.level().getGameTime() + AFTER_FLEE_TICKS); }
        if (!b.player.hasDisconnected()) {
            untag(b.player);
            b.lastText = "The battle was interrupted.";
            TeamView v = new TeamView(TeamView.END, b.tb.round(), 0, List.of(), TeamView.side(b.tb.foe), List.of(), List.of(), new int[0], b.lastText, "FLED");
            ServerPlayNetworking.send(b.player, new BattleStatePayload(v.encode()));
        }
    }
}
