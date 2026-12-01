package dev.mythlings.item;

import dev.mythlings.core.Wings;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.phys.Vec3;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Server side of the Mythlite Wings: forward boost up to 50 blocks/second while gliding, the 50 b/s particle trail from both wings, and
 * no wall-crash damage for the wearer (at that speed it would always be fatal). UNCOMPILED against Minecraft; check on first build.
 */
public final class WingsServer {
    private static final Map<UUID, Vec3> LAST = new HashMap<>();

    private WingsServer() {}

    public static void register() {
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            for (ServerPlayer p : server.getPlayerList().getPlayers()) tick(p);
        });
        ServerLivingEntityEvents.ALLOW_DAMAGE.register((e, src, amt) -> !(src.is(DamageTypes.FLY_INTO_WALL) && e.getItemBySlot(EquipmentSlot.CHEST).is(MythliteGear.WINGS)));
    }

    private static void tick(ServerPlayer p) {
        if (!p.isFallFlying() || !p.getItemBySlot(EquipmentSlot.CHEST).is(MythliteGear.WINGS)) { LAST.remove(p.getUUID()); return; }

        // ---- Boost along the look direction (same mechanism as a firework rocket: set the motion and sync it to the client) ----
        Vec3 v = p.getDeltaMovement();
        double next = Wings.nextSpeed(v.length(), p.getLastClientInput().forward());
        if (p.getLastClientInput().forward()) {
            Vec3 look = p.getLookAngle();
            Vec3 nv = v.add(look.scale(Wings.ACCEL * 1.6)).add(look.scale(next).subtract(v).scale(0.15));
            double len = nv.length();
            if (len > next && len > 1e-6) nv = nv.scale(next / len);
            p.setDeltaMovement(nv);
            p.hurtMarked = true;
        } else if (v.length() > Wings.TOP) {
            p.setDeltaMovement(v.scale(Wings.TOP / v.length()));
            p.hurtMarked = true;
        }

        // ---- Trail: at 50 blocks/second, glowing streams from both wings along the whole path travelled this tick ----
        Vec3 now = p.position(), from = LAST.put(p.getUUID(), now);
        if (from == null || !(p.level() instanceof ServerLevel sl)) return;
        Vec3 d = now.subtract(from);
        double len = d.length();
        if (!Wings.trailActive(len) || len > 20) return;   // (len > 20: a teleport, not flight)
        Vec3 dir = d.scale(1.0 / len);
        Vec3 side = new Vec3(-dir.z, 0, dir.x);
        side = side.lengthSqr() < 1e-6 ? new Vec3(1, 0, 0) : side.normalize();
        int n = Wings.trailPoints(len);
        for (int i = 0; i < n; i++) {
            Vec3 at = from.add(d.scale((i + 0.5) / n)).add(0, p.getBbHeight() * 0.7, 0);
            for (int s = -1; s <= 1; s += 2) {
                Vec3 w = at.add(side.scale(0.55 * s)).subtract(dir.scale(0.3));
                sl.sendParticles(ParticleTypes.END_ROD, w.x, w.y, w.z, 1, 0.04, 0.04, 0.04, 0.0);
                sl.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, w.x, w.y, w.z, 1, 0.08, 0.08, 0.08, 0.0);
            }
            if (i % 2 == 0) sl.sendParticles(ParticleTypes.CLOUD, at.x, at.y - 0.3, at.z, 1, 0.15, 0.15, 0.15, 0.005);
        }
    }
}
