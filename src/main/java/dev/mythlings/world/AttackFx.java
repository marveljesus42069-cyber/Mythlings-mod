package dev.mythlings.world;

import dev.mythlings.core.*;
import dev.mythlings.entity.MythlingEntity;
import dev.mythlings.net.FxPayload;
import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

/**
 * Server side of the custom attack visuals. The server only decides WHAT happened (style, element, where, from what kind of body);
 * every client then builds the identical particles locally from that one small packet (see core/FxPlanner), so multiplayer is in sync
 * and a big attack costs one packet, not hundreds. Players further than {@link #RADIUS} blocks are not sent anything.
 */
public final class AttackFx {
    private AttackFx() {}
    public static final double RADIUS = 72.0;

    /** Wind-up: starts when the ability starts and lasts until the impact tick. */
    public static void charge(MythlingEntity m, Ability a, AnimStyle style, LivingEntity target) {
        if (!(m.level() instanceof ServerLevel level)) return;
        Vec3 o = switch (style) { case SPIT, BEAM, DECREE -> mouth(m); default -> chest(m); };
        Vec3 t = target != null && target.isAlive() ? center(target) : o.add(m.getLookAngle().multiply(1, 0, 1).scale(3));
        send(level, new FxEvent(FxEvent.CHARGE, style.ordinal(), a.kind().ordinal(), a.type().ordinal(), flags(m), m.species().id(), m.getBbHeight(),
                a.power() / 100f, (float) a.range(), (float) a.radius(), style.impactTick(), m.getRandom().nextInt(), o.x, o.y, o.z, t.x, t.y, t.z));
    }

    /** The attack lands. {@code target} may be null for a swing at air. */
    public static void release(MythlingEntity m, Ability a, AnimStyle style, LivingEntity target, boolean miss) {
        if (!(m.level() instanceof ServerLevel level)) return;
        Vec3 o, t;
        switch (a.kind()) {
            case RANGED -> { o = mouth(m); t = target != null ? center(target) : o.add(m.getLookAngle().scale(a.range())); }
            case MELEE -> { o = chest(m); t = target != null && !miss ? center(target) : o.add(m.getLookAngle().multiply(1, 0, 1).normalize().scale(Math.min(2.8, a.range()))); }
            case AREA -> { o = m.position().add(0, 0.05, 0); t = o; }
            default -> { o = chest(m); t = o; }
        }
        int f = flags(m) | (miss ? FxEvent.MISS : 0);
        send(level, new FxEvent(FxEvent.RELEASE, style.ordinal(), a.kind().ordinal(), a.type().ordinal(), f, m.species().id(), m.getBbHeight(),
                a.power() / 100f, (float) a.range(), (float) a.radius(), 0, m.getRandom().nextInt(), o.x, o.y, o.z, t.x, t.y, t.z));
    }

    /** A bonus burst on the victim for critical or type-effective hits. */
    public static void accent(MythlingEntity m, Ability a, LivingEntity target, boolean crit, boolean superEffective) {
        if (!(m.level() instanceof ServerLevel level) || (!crit && !superEffective)) return;
        Vec3 t = center(target);
        int f = flags(m) | (crit ? FxEvent.CRIT : 0) | (superEffective ? FxEvent.SUPER : 0);
        AnimStyle style = AbilityAnims.of(a);
        send(level, new FxEvent(FxEvent.ACCENT, style.ordinal(), a.kind().ordinal(), a.type().ordinal(), f, m.species().id(), target.getBbHeight(),
                a.power() / 100f, (float) a.range(), (float) a.radius(), 0, m.getRandom().nextInt(), t.x, t.y, t.z, t.x, t.y, t.z));
    }

    /** A non-attack effect (evolution, capture, level-up, forms...) at the Mythling's feet; one small packet, built by every client. */
    public static void cosmetic(int phase, MythlingEntity m) {
        if (!(m.level() instanceof ServerLevel level)) return;
        Vec3 p = m.position();
        send(level, new FxEvent(phase, AnimStyle.LUNGE.ordinal(), 0, m.species().type().ordinal(), flags(m), m.species().id(), m.getBbHeight(), 1f, 0f, 0f, 0, m.getRandom().nextInt(), p.x, p.y, p.z, p.x, p.y, p.z));
    }
    /** Same, at an arbitrary spot for a given element (used for bond hearts on NPCs). */
    public static void cosmeticAt(ServerLevel level, int phase, Vec3 p, MythType type, float height) {
        send(level, new FxEvent(phase, AnimStyle.LUNGE.ordinal(), 0, type.ordinal(), 0, "", height, 1f, 0f, 0f, 0, level.getRandom().nextInt(), p.x, p.y, p.z, p.x, p.y, p.z));
    }

    private static int flags(MythlingEntity m) {
        int f = 0;
        if (m.isShiny()) f |= FxEvent.SHINY;
        if (m.species().legendary()) f |= FxEvent.LEGENDARY;
        Form form = m.activeForm();
        if (form != null) f |= form.kind() == FormKind.MEGA ? FxEvent.MEGA : FxEvent.MAX;
        return f;
    }
    private static Vec3 chest(MythlingEntity m) { return m.position().add(0, m.getBbHeight() * 0.55, 0); }
    private static Vec3 mouth(MythlingEntity m) { return m.getEyePosition().add(m.getLookAngle().scale(m.getBbWidth() * 0.45)).add(0, -0.1, 0); }
    private static Vec3 center(LivingEntity e) { return e.position().add(0, e.getBbHeight() * 0.5, 0); }

    private static void send(ServerLevel level, FxEvent ev) {
        FxPayload payload = FxPayload.of(ev);
        for (ServerPlayer p : PlayerLookup.around(level, new Vec3(ev.ox(), ev.oy(), ev.oz()), RADIUS)) ServerPlayNetworking.send(p, payload);
    }
}
