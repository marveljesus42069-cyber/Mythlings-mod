package dev.mythlings.world;

import dev.mythlings.Mythlings;
import dev.mythlings.entity.MythlingEntity;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntitySpawnReason;

/** CI-only (enabled with -Dmythlings.smoke=true): once a player is in, line up some Mythlings in front of them so a headless client can render them. */
public final class SmokeHook {
    private SmokeHook() {}
    private static boolean done;
    private static int ticks;

    public static void init() {
        if (System.getProperty("mythlings.smoke") == null) return;
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            if (done || server.getPlayerList().getPlayers().isEmpty()) return;
            if (++ticks < 100) return;                                    // let the client finish joining
            done = true;
            ServerPlayer p = server.getPlayerList().getPlayers().get(0);
            ServerLevel level = (ServerLevel) p.level();
            String[] ids = {"mittens", "drakon", "eclydrax", "vorthrax", "amaterasu", "nerox", "cheroxa", "blackhole"};
            int i = 0;
            for (String id : ids) {
                var type = Mythlings.SPECIES_TYPES.get(id);
                if (type == null) { System.out.println("[SMOKE] missing species " + id); continue; }
                MythlingEntity m = type.create(level, EntitySpawnReason.EVENT);
                if (m == null) { System.out.println("[SMOKE] could not create " + id); continue; }
                double x = p.getX() + (i - ids.length / 2.0) * 7.0, z = p.getZ() + 14 + (i % 2) * 6;
                m.snapTo(x, p.getY() + 1, z, 180f, 0f);
                m.setNoAi(true);
                level.addFreshEntity(m);
                i++;
            }
            System.out.println("[SMOKE] spawned " + i + " mythlings; inventory has " + p.getInventory().getContainerSize() + " slots");
        });
    }
}
