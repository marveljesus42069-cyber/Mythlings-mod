package dev.mythlings.party;

import com.mojang.brigadier.context.CommandContext;
import dev.mythlings.core.PartyRules;
import dev.mythlings.entity.MythlingEntity;
import dev.mythlings.item.SealedOrbItem;
import dev.mythlings.net.PartyActionPayload;
import dev.mythlings.net.PartyStatePayload;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Server side of the party screen: at most {@link PartyRules#MAX_OUT} of a player's Mythlings out at once, send out from a Sealed Orb,
 * recall into a Sealed Orb, and pick a move by clicking. All rules live in PartyRules (tested); this class only talks to the game.
 * UNCOMPILED against Minecraft 26.2: written against the same API calls the rest of the mod already uses.
 */
public final class PartyServer {
    private PartyServer() {}

    public static void register() {
        PayloadTypeRegistry.serverboundPlay().register(PartyActionPayload.TYPE, PartyActionPayload.CODEC);
        PayloadTypeRegistry.clientboundPlay().register(PartyStatePayload.TYPE, PartyStatePayload.CODEC);
        ServerPlayNetworking.registerGlobalReceiver(PartyActionPayload.TYPE, (payload, ctx) -> handle(ctx.player(), payload));
        CommandRegistrationCallback.EVENT.register((dispatcher, registries, env) ->
                dispatcher.register(Commands.literal("party").executes(PartyServer::openCommand)
                        .then(Commands.literal("call").executes(c -> quick(c, 0)))       // /party call : everything you have out runs to you
                        .then(Commands.literal("ride").executes(c -> quick(c, 1)))       // /party ride : call your first rideable Mythling and climb on
                        .then(Commands.literal("recall").executes(c -> quick(c, 2)))));  // /party recall : put everything back in its orb
    }

    private static int openCommand(CommandContext<CommandSourceStack> c) {
        if (c.getSource().getEntity() instanceof ServerPlayer p) sendState(p, true);
        return 1;
    }

    private static int quick(CommandContext<CommandSourceStack> c, int mode) {
        if (!(c.getSource().getEntity() instanceof ServerPlayer p)) return 0;
        List<MythlingEntity> mine = out(p.level().getServer(), p.getUUID());
        if (mine.isEmpty()) { p.sendOverlayMessage(Component.literal("You have no Mythlings out. Open /party to send one out.")); return 0; }
        switch (mode) {
            case 0 -> mine.forEach(m -> m.callTo(p));
            case 1 -> {
                for (MythlingEntity m : mine) if (m.mountResult(p) == dev.mythlings.core.Mounts.Result.OK) { m.callAndMount(p); return 1; }
                p.sendOverlayMessage(Component.literal("None of your Mythlings out can carry you right now (check level and bond)."));
            }
            default -> mine.forEach(m -> m.recallToOrb((ServerLevel) m.level(), p));
        }
        sendState(p, false);
        return 1;
    }

    /** Every loaded Mythling this player currently has out, in every dimension. */
    public static List<MythlingEntity> out(MinecraftServer server, UUID owner) {
        List<MythlingEntity> list = new ArrayList<>();
        for (ServerLevel l : server.getAllLevels())
            list.addAll(l.getEntities(net.minecraft.world.level.entity.EntityTypeTest.forClass(MythlingEntity.class),
                    m -> owner.equals(m.getOwnerUuid())));
        return list;
    }

    public static int countOut(MinecraftServer server, UUID owner) { return out(server, owner).size(); }

    public static void sendState(ServerPlayer p, boolean open) {
        List<PartyStatePayload.Entry> entries = new ArrayList<>();
        for (MythlingEntity m : out(p.level().getServer(), p.getUUID()))
            entries.add(new PartyStatePayload.Entry(m.getUUID().toString(), m.species().id(), m.mythLevel(),
                    m.getHealth(), m.getMaxHealth(), m.preferredMove() == null ? "" : m.preferredMove(), m.bond().level(), m.isShiny(),
                    m.mountResult(p) == dev.mythlings.core.Mounts.Result.OK));
        ServerPlayNetworking.send(p, new PartyStatePayload(open, entries));
    }

    private static MythlingEntity find(MinecraftServer server, UUID owner, String uuid) {
        UUID id;
        try { id = UUID.fromString(uuid); } catch (IllegalArgumentException e) { return null; }
        for (ServerLevel l : server.getAllLevels()) {
            Entity e = l.getEntity(id);
            if (e instanceof MythlingEntity m && owner.equals(m.getOwnerUuid())) return m;   // never touch someone else's Mythling
        }
        return null;
    }

    private static void handle(ServerPlayer p, PartyActionPayload a) {
        MinecraftServer server = p.level().getServer();
        switch (a.action()) {
            case PartyActionPayload.SEND_OUT -> {
                int slot;
                try { slot = Integer.parseInt(a.a()); } catch (NumberFormatException e) { return; }
                if (slot < 0 || slot >= p.getInventory().getContainerSize()) return;
                ItemStack stack = p.getInventory().getItem(slot);
                if (!(stack.getItem() instanceof SealedOrbItem)) return;
                if (!PartyRules.canSendOut(countOut(server, p.getUUID()))) { p.sendOverlayMessage(Component.literal(PartyRules.fullMessage())); break; }
                Vec3 look = p.position().add(p.getLookAngle().multiply(1.5, 0, 1.5));
                SealedOrbItem.release((ServerLevel) p.level(), p, stack, look);
            }
            case PartyActionPayload.RECALL -> {
                MythlingEntity m = find(server, p.getUUID(), a.a());
                if (m != null) m.recallToOrb((ServerLevel) m.level(), p);
            }
            case PartyActionPayload.SET_MOVE -> {
                MythlingEntity m = find(server, p.getUUID(), a.a());
                if (m != null) m.setPreferredMove(PartyRules.validMove(m.abilities(), a.b()));
            }
            case PartyActionPayload.CALL -> {
                MythlingEntity m = find(server, p.getUUID(), a.a());
                if (m != null) m.callTo(p);
            }
            case PartyActionPayload.MOUNT -> {
                MythlingEntity m = find(server, p.getUUID(), a.a());
                if (m != null) m.callAndMount(p);
            }
            case PartyActionPayload.RECALL_ALL -> {
                for (MythlingEntity m : out(server, p.getUUID())) m.recallToOrb((ServerLevel) m.level(), p);
            }
            default -> { }
        }
        sendState(p, false);
    }
}
