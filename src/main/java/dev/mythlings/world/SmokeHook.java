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
            // exercise the features added recently: the fish rite and a turn-based battle
            try {
                dev.mythlings.core.Species ord = null;
                for (dev.mythlings.core.Species sp : dev.mythlings.core.Species.all()) if (MittensRite.ordinary(sp) && sp.rarity() == dev.mythlings.core.Rarity.COMMON) { ord = sp; break; }
                MythlingEntity foe = Mythlings.SPECIES_TYPES.get(ord.id()).create(level, EntitySpawnReason.EVENT);
                foe.snapTo(p.getX() + 3, p.getY() + 1, p.getZ() + 3, 0f, 0f);
                level.addFreshEntity(foe);
                var fish = new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.COD, 3);
                boolean ok = MittensRite.tryFeed(p, foe, fish);
                System.out.println("[SMOKE] fish rite ran=" + ok + " fish left=" + fish.getCount());
                dev.mythlings.world.BattleServer.challenge(p, level, foe);
                System.out.println("[SMOKE] battle challenge returned for " + ord.id());
            } catch (Throwable t) { System.out.println("[SMOKE] FEATURE TEST FAILED"); t.printStackTrace(System.out); }
            System.out.println("[SMOKE] spawned " + i + " mythlings; inventory has " + p.getInventory().getContainerSize() + " slots");
        });
    }
}
