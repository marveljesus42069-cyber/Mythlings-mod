package dev.mythlings.client;

import dev.mythlings.core.GiantFx;
import dev.mythlings.entity.MythlingEntity;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;

/**
 * Screen shake near walking giants (GiantFx decides the strength). Done with plain player rotation nudges that are undone on the next tick, so it needs
 * no camera API: each footfall gives a short thump. UNCOMPILED. Disabled while a screen is open.
 */
public final class GiantShake {
    private GiantShake() {}
    private static float lastPitch, lastYaw;

    public static void register() {
        ClientTickEvents.END_CLIENT_TICK.register(GiantShake::tick);
    }

    private static void tick(Minecraft mc) {
        var p = mc.player;
        if (p == null || mc.level == null) { lastPitch = lastYaw = 0; return; }
        p.setXRot(p.getXRot() - lastPitch); p.setYRot(p.getYRot() - lastYaw);   // undo last tick's nudge
        lastPitch = lastYaw = 0;
        if (mc.gui.screen() != null) return;
        double best = 0; double phase = 0;
        for (MythlingEntity m : mc.level.getEntitiesOfClass(MythlingEntity.class, p.getBoundingBox().inflate(GiantFx.MAX_RANGE))) {
            double scale = m.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.SCALE);
            if (!GiantFx.isGiant(m.species(), scale)) continue;
            double speed = Math.hypot(m.getX() - m.xo, m.getZ() - m.zo);
            int period = GiantFx.stepTicks(m.species(), scale);
            double ph = (m.tickCount % period) / (double) period;
            double s = GiantFx.shake(m.species(), scale, Math.sqrt(m.distanceToSqr(p)), speed, ph);
            if (s > best) { best = s; phase = ph; }
        }
        if (best <= 0) return;
        float sign = ((p.tickCount / 2) % 2 == 0) ? 1f : -1f;
        lastPitch = (float) (best * 1.0);
        lastYaw = (float) (best * 0.5 * sign);
        p.setXRot(p.getXRot() + lastPitch); p.setYRot(p.getYRot() + lastYaw);
    }
}
