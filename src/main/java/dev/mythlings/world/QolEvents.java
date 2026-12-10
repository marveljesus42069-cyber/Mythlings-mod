package dev.mythlings.world;

import dev.mythlings.entity.MythlingEntity;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

/** Quality-of-life rules that need no item or entity of their own. */
public final class QolEvents {
    private QolEvents() {}
    public static void register() {
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            for (ServerPlayer p : server.getPlayerList().getPlayers()) {
                // A good night's sleep fully heals every Mythling of yours within 64 blocks.
                if (p.isSleeping() && p.getSleepTimer() == 100) {
                    int n = 0;
                    for (MythlingEntity m : p.level().getEntitiesOfClass(MythlingEntity.class, p.getBoundingBox().inflate(64.0),
                            e -> e.isAlive() && p.getUUID().equals(e.getOwnerUuid()))) {
                        if (m.getHealth() < m.getMaxHealth()) { m.setHealth(m.getMaxHealth()); n++; }
                    }
                    if (n > 0) p.sendOverlayMessage(Component.literal("Your Mythlings slept well and are fully rested."));
                }
            }
        });
    }
}
