package dev.mythlings.entity.ai;

import dev.mythlings.entity.MythlingEntity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

import java.util.EnumSet;

/** Moves according to the species' combat style (rush or keep distance, with strafing) and fires abilities. */
public class AbilityAttackGoal extends Goal {
    private final MythlingEntity m;
    private int strafeTimer; private float side = 1f;

    public AbilityAttackGoal(MythlingEntity m) { this.m = m; setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK)); }

    @Override public boolean canUse() { LivingEntity t = m.getTarget(); return !m.isInBattle() && !m.isVehicle() && t != null && t.isAlive(); }
    /** Owned fighters never chase further than this from their owner, so the fight stays in view. */
    static final double LEASH = 14.0, MAX_SPEED = 0.42;
    @Override public boolean canContinueToUse() { return canUse(); }
    @Override public void stop() { m.getNavigation().stop(); }

    @Override
    public void tick() {
        LivingEntity t = m.getTarget();
        if (t == null) return;
        m.getLookControl().setLookAt(t, 30f, 30f);
        Player owner = m.isOwned() && m.level() instanceof net.minecraft.server.level.ServerLevel sl ? sl.getPlayerByUUID(m.getOwnerUuid()) : null;
        if (owner != null && (m.distanceTo(owner) > LEASH || t.distanceTo(owner) > LEASH + 6.0)) {
            m.setTarget(null);                       // too far from the owner: break off and come back instead of running away
            m.getNavigation().moveTo(owner, 1.0);
            return;
        }
        if (owner != null) {                         // very low HP: fall back to the owner (heal/guard moves are still picked by tryAbility)
            var st = dev.mythlings.core.FightTactics.stance(m.getHealth() / m.getMaxHealth(), false, false, m.distanceTo(owner), m.distanceTo(t) < 3.0);
            if (st == dev.mythlings.core.FightTactics.Stance.RETREAT) {
                m.getNavigation().moveTo(owner, 1.1);
                m.tryAbility(t);
                return;
            }
        }
        double d = m.distanceTo(t), hold = Math.min(m.preferredDistance(), 7.0);
        if (--strafeTimer <= 0) { strafeTimer = 30 + m.getRandom().nextInt(30); side = m.getRandom().nextBoolean() ? 1f : -1f; }
        if (d > hold + 1.0) {
            m.getNavigation().moveTo(t, 1.0);
        } else {
            m.getNavigation().stop();
            m.getMoveControl().strafe(d < hold - 2.0 ? -0.4f : 0f, side * 0.3f);
        }
        Vec3 v = m.getDeltaMovement(); double h = Math.hypot(v.x, v.z);   // hard cap on sideways speed (dashes are short bursts, so allow them)
        if (h > MAX_SPEED && !m.isPendingDash()) m.setDeltaMovement(v.x * MAX_SPEED / h, v.y, v.z * MAX_SPEED / h);
        m.tryAbility(t);
    }
}
