package dev.mythlings.net;

import dev.mythlings.core.CaughtLog;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.level.ServerPlayer;

import java.util.List;
import java.util.Set;

/** Server side of the caught marker: persisted as player tags (see CaughtLog), mirrored to the owning client. */
public final class CaughtData {
    private CaughtData() {}

    public static Set<String> get(ServerPlayer p) { return CaughtLog.speciesFrom(p.entityTags()); }

    /** Records a catch; syncs only when it is new. */
    public static void markCaught(ServerPlayer p, String speciesId) {
        if (p.addTag(CaughtLog.tagFor(speciesId))) sync(p);
    }

    public static void sync(ServerPlayer p) { ServerPlayNetworking.send(p, new CaughtPayload(List.copyOf(get(p)))); }

    /** Respawning builds a fresh player object: carry the caught tags over. */
    public static void copy(ServerPlayer from, ServerPlayer to) {
        for (String t : from.entityTags()) if (t.startsWith(CaughtLog.PREFIX)) to.addTag(t);
    }
}
