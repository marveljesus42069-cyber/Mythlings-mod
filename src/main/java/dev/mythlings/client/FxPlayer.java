package dev.mythlings.client;

import dev.mythlings.core.FxEvent;
import dev.mythlings.core.FxPlanner;
import dev.mythlings.core.FxSpec;
import dev.mythlings.world.FxParticles;
import net.minecraft.client.Minecraft;
import net.minecraft.core.particles.SimpleParticleType;

import java.util.ArrayList;
import java.util.List;

/**
 * Client side of the attack visuals: expands each received {@link FxEvent} into particles (via the pure-Java planner), schedules them
 * by their delay, and enforces the performance limits: distance-based thinning (in the planner), a cap on queued and live particles,
 * and a cap on how many are spawned per tick. Filler (decoration) particles are always the first to go.
 */
public final class FxPlayer {
    private FxPlayer() {}
    /** At most this many attack events are expanded per client tick; extras (charge-ups and accents first) are dropped so a brawl of many Mythlings cannot stall the game. */
    public static final int EVENTS_PER_TICK = 10, EVENTS_PER_TICK_HARD = 16;
    private static int eventsThisTick = 0;
    public static final int MAX_LIVE = 2600, SOFT_LIVE = 1700, MAX_QUEUE = 4500, SOFT_QUEUE = 2300, SPAWN_PER_TICK = 240;
    /** Handed to FxParticle.Provider for the particle about to be created (client thread only). */
    static volatile FxSpec next;

    private record Pending(long due, FxSpec spec) {}
    private static final List<Pending> QUEUE = new ArrayList<>();
    private static long now = 0;

    public static void play(FxEvent e) {
        if (e == null) return;
        eventsThisTick++;
        if (eventsThisTick > EVENTS_PER_TICK_HARD || (eventsThisTick > EVENTS_PER_TICK && e.phase() != FxEvent.RELEASE)) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) return;
        double d = Math.sqrt(mc.player.distanceToSqr(e.ox(), e.oy(), e.oz()));
        for (FxSpec s : FxPlanner.plan(e, d)) {
            if (QUEUE.size() >= MAX_QUEUE || (s.filler && QUEUE.size() >= SOFT_QUEUE)) continue;
            QUEUE.add(new Pending(now + s.delay, s));
        }
    }

    /** Idle aura of a special Mythling (legendary / shiny / form): a few particles per tick at its feet, built locally on this client. */
    public static void ambient(dev.mythlings.entity.MythlingEntity m) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null || m.isInvisible()) return;
        double d2 = mc.player.distanceToSqr(m);
        if (d2 > 32 * 32 || (d2 > 16 * 16 && (m.tickCount & 1) == 1)) return;   // optimisation: fewer ambient particles when far away
        int flags = (m.isShiny() ? dev.mythlings.core.FxEvent.SHINY : 0) | (m.species().legendary() ? dev.mythlings.core.FxEvent.LEGENDARY : 0);
        dev.mythlings.core.Form form = m.activeForm();
        if (form != null) flags |= form.kind() == dev.mythlings.core.FormKind.MEGA ? dev.mythlings.core.FxEvent.MEGA : dev.mythlings.core.FxEvent.MAX;
        for (FxSpec s : dev.mythlings.core.FxAmbient.plan(m.species().type(), m.species().id(), flags, m.getBbWidth(), m.getBbHeight(), m.tickCount, m.getId())) {
            if (FxParticle.alive >= SOFT_LIVE) return;
            s.x += m.getX(); s.y += m.getY(); s.z += m.getZ();
            spawn(mc, s);
        }
    }

    public static void tick() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) { QUEUE.clear(); FxParticle.alive = 0; return; }
        if (mc.isPaused()) return;
        now++; eventsThisTick = 0;
        int spawned = 0;
        for (int i = 0; i < QUEUE.size() && spawned < SPAWN_PER_TICK; ) {
            Pending p = QUEUE.get(i);
            if (p.due > now) { i++; continue; }
            QUEUE.remove(i);                                   // due: spawn it (or drop it if we are over budget)
            if (FxParticle.alive >= MAX_LIVE || (p.spec.filler && FxParticle.alive >= SOFT_LIVE)) continue;
            spawn(mc, p.spec); spawned++;
        }
        QUEUE.removeIf(p -> p.due < now - 40);                 // stale (e.g. we were over budget for a long time)
    }

    private static void spawn(Minecraft mc, FxSpec s) {
        SimpleParticleType type = FxParticles.KINDS.get(s.kind);
        if (type == null) return;
        next = s;
        try { mc.level.addParticle(type, s.x, s.y, s.z, 0, 0, 0); } finally { next = null; }
    }

    public static void reset() { QUEUE.clear(); FxParticle.alive = 0; now = 0; }
}
