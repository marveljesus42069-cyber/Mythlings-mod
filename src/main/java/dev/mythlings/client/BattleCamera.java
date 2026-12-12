package dev.mythlings.client;

import dev.mythlings.core.TeamView;
import dev.mythlings.entity.MythlingEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/**
 * A director's camera for turn-based battles: a client-only marker entity becomes the camera and glides to a side-on shot that frames the foe
 * and your fighters together, slightly raised, looking at the midpoint. The shot widens when they are far apart and drifts a little for life.
 * Everything is restored when the battle screen goes away.
 */
public final class BattleCamera {
    private BattleCamera() {}
    private static Entity cam;
    private static Vec3 pos, look;
    private static int age;

    public static boolean active() { return cam != null; }

    public static void start() {
        Minecraft mc = Minecraft.getInstance();
        if (cam != null || mc.level == null || mc.player == null) return;
        EntityType<?> mt = net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getValue(net.minecraft.resources.Identifier.withDefaultNamespace("marker"));
        Entity e = mt == null ? null : mt.create(mc.level, EntitySpawnReason.LOAD);
        if (e == null) return;
        cam = e; age = 0; pos = null; look = null;
        e.snapTo(mc.player.getX(), mc.player.getY(), mc.player.getZ(), mc.player.getYRot(), mc.player.getXRot());
        mc.setCameraEntity(e);
    }

    public static void stop() {
        Minecraft mc = Minecraft.getInstance();
        if (cam != null && mc.player != null) mc.setCameraEntity(mc.player);
        cam = null; pos = null; look = null;
    }

    private static MythlingEntity find(Minecraft mc, String name, MythlingEntity not) {
        MythlingEntity best = null; double bd = 1e9;
        List<MythlingEntity> l = mc.level.getEntitiesOfClass(MythlingEntity.class, mc.player.getBoundingBox().inflate(40));
        for (MythlingEntity m : l) {
            if (m == not || !m.species().displayName().equals(name)) continue;
            double d = m.distanceToSqr(mc.player);
            if (d < bd) { bd = d; best = m; }
        }
        return best;
    }

    /** Called every client tick while the battle screen is open. */
    public static void tick() {
        Minecraft mc = Minecraft.getInstance();
        TeamView v = ClientBattle.view();
        if (cam == null || v == null || mc.level == null || mc.player == null) return;
        age++;
        MythlingEntity foe = find(mc, v.foe().name(), null);
        Vec3 a = null; int n = 0; double ax = 0, ay = 0, az = 0;
        for (TeamView.Side s : v.field()) {
            if (s.empty()) continue;
            MythlingEntity m = find(mc, s.name(), foe);
            if (m != null) { ax += m.getX(); ay += m.getY(); az += m.getZ(); n++; }
        }
        if (n > 0) a = new Vec3(ax / n, ay / n, az / n);
        Vec3 f = foe == null ? null : foe.position();
        if (f == null && a == null) return;                                   // nothing to frame: keep the last shot
        if (f == null) f = a.add(mc.player.getLookAngle().scale(6));
        if (a == null) a = mc.player.position();
        Vec3 mid = f.add(a).scale(0.5).add(0, 1.0 + 0.4 * (foe == null ? 1 : foe.getBbHeight()), 0);
        Vec3 axis = f.subtract(a); double sep = axis.horizontalDistance();
        Vec3 side = sep < 0.01 ? new Vec3(1, 0, 0) : new Vec3(-axis.z, 0, axis.x).normalize();
        if (side.dot(mc.player.position().subtract(mid)) < 0) side = side.scale(-1);          // shoot from the player's side of the fight
        double size = Math.max(foe == null ? 1 : foe.getBbHeight(), 1.5);
        double dist = 5.0 + sep * 0.9 + size * 1.6;
        double sway = Math.sin(age * 0.02) * 0.12;                                           // a slow handheld drift
        Vec3 want = mid.add(side.scale(dist)).add(axis.normalize().scale(sep < 0.01 ? 0 : -dist * (0.25 + sway))).add(0, 1.6 + size * 0.6 + sep * 0.12, 0);
        want = clear(mc, mid, want);
        pos = pos == null ? want : pos.lerp(want, 0.12);
        look = look == null ? mid : look.lerp(mid, 0.2);
        Vec3 d = look.subtract(pos);
        float yaw = (float) (Math.toDegrees(Math.atan2(-d.x, d.z)));
        float pitch = (float) (-Math.toDegrees(Math.atan2(d.y, d.horizontalDistance())));
        cam.xo = cam.getX(); cam.yo = cam.getY(); cam.zo = cam.getZ(); cam.xRotO = cam.getXRot(); cam.yRotO = cam.getYRot();
        cam.snapTo(pos.x, pos.y - cam.getEyeHeight(), pos.z, yaw, pitch);
    }

    /** Pull the camera in along the line to the target if a block is in the way, so it never films the inside of a wall. */
    private static Vec3 clear(Minecraft mc, Vec3 from, Vec3 to) {
        var hit = mc.level.clip(new net.minecraft.world.level.ClipContext(from, to, net.minecraft.world.level.ClipContext.Block.VISUAL,
                net.minecraft.world.level.ClipContext.Fluid.NONE, mc.player));
        if (hit.getType() == net.minecraft.world.phys.HitResult.Type.MISS) return to;
        return from.lerp(hit.getLocation(), 0.9);
    }
}
