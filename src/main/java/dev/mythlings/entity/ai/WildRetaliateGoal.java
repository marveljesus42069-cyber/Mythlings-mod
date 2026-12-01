package dev.mythlings.entity.ai;

import dev.mythlings.entity.MythlingEntity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;

import java.util.EnumSet;

/** Fights back against whatever last hurt it (wild only; owned Mythlings never turn on their owner). */
public class WildRetaliateGoal extends Goal {
    private final MythlingEntity m;
    public WildRetaliateGoal(MythlingEntity m) { this.m = m; setFlags(EnumSet.of(Flag.TARGET)); }

    @Override
    public boolean canUse() {
        if (m.isInBattle() || m.isVehicle() || m.isOwned()) return false;
        LivingEntity a = m.getLastHurtByMob();
        if (a == null || !a.isAlive() || m.tickCount - m.getLastHurtByMobTimestamp() > 100) return false;
        m.setTarget(a);
        return true;
    }
    @Override public boolean canContinueToUse() { LivingEntity t = m.getTarget(); return t != null && t.isAlive(); }
}
