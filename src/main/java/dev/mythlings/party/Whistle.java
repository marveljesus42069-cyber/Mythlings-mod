package dev.mythlings.party;

import dev.mythlings.core.Mounts;
import dev.mythlings.entity.MythlingEntity;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * The Mount Whistle: calls the nearest rideable Mythling you have out to you (sneak: and climb on). Used by the item and by the whistle hotkey.
 * A short per-player cooldown stops spam. UNCOMPILED against Minecraft 26.2.
 */
public final class Whistle {
    private Whistle() {}
    private static final Map<UUID, Long> LAST = new HashMap<>();
    public static final int COOLDOWN_TICKS = 40;

    public static void blow(ServerPlayer p, boolean climbOn) {
        long now = p.level().getGameTime();
        Long last = LAST.get(p.getUUID());
        if (last != null && now - last < COOLDOWN_TICKS) return;
        LAST.put(p.getUUID(), now);
        p.playSound(SoundEvents.AMETHYST_BLOCK_CHIME, 1.0f, 1.9f);
        List<MythlingEntity> mounts = new ArrayList<>();
        for (MythlingEntity m : PartyServer.out(p.level().getServer(), p.getUUID())) if (Mounts.rideable(m.species())) mounts.add(m);
        if (mounts.isEmpty()) {
            p.sendOverlayMessage(Component.literal("No mount is out. Send a rideable Mythling out from your party first."));
            return;
        }
        // prefer one that can actually carry you right now, then the nearest in this dimension
        mounts.sort((a, b) -> {
            int ra = a.mountResult(p) == Mounts.Result.OK ? 0 : 1, rb = b.mountResult(p) == Mounts.Result.OK ? 0 : 1;
            if (ra != rb) return Integer.compare(ra, rb);
            double da = a.level() == p.level() ? a.distanceToSqr(p) : Double.MAX_VALUE, db = b.level() == p.level() ? b.distanceToSqr(p) : Double.MAX_VALUE;
            return Double.compare(da, db);
        });
        MythlingEntity m = mounts.get(0);
        if (climbOn) m.callAndMount(p); else m.callTo(p);
    }

    public static void forget(UUID id) { LAST.remove(id); }
}
