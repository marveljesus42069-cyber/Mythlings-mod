package dev.mythlings.entity.ai;

import dev.mythlings.entity.MythlingEntity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;

import java.util.EnumSet;

/** Moves according to the species' combat style (rush or keep distance, with strafing) and fires abilities. */
public class AbilityAttackGoal extends Goal {
    private final MythlingEntity m;
    private int strafeTimer; private float side = 1f;

    public AbilityAttackGoal(MythlingEntity m) { this.m = m; setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK)); }

    @Override public boolean canUse() { LivingEntity t = m.getTarget(); return !m.isVehicle() && t != null && t.isAlive(); }
    @Override public boolean canContinueToUse() { return canUse(); }
    @Override public void stop() { m.getNavigation().stop(); }

    @Override
    public void tick() {
        LivingEntity t = m.getTarget();
        if (t == null) return;
        m.getLookControl().setLookAt(t, 30f, 30f);
        double d = m.distanceTo(t), hold = m.preferredDistance();
        if (--strafeTimer <= 0) { strafeTimer = 30 + m.getRandom().nextInt(30); side = m.getRandom().nextBoolean() ? 1f : -1f; }
        if (d > hold + 1.0) {
            m.getNavigation().moveTo(t, 1.15);
        } else {
            m.getNavigation().stop();
            m.getMoveControl().strafe(d < hold - 2.0 ? -0.6f : 0f, side * 0.5f);
        }
        m.tryAbility(t);
    }
}
