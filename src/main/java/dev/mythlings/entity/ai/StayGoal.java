package dev.mythlings.entity.ai;

import dev.mythlings.entity.MythlingEntity;
import net.minecraft.world.entity.ai.goal.Goal;

import java.util.EnumSet;

/** QoL: a Mythling told to stay holds still (it still defends itself) until told to follow again or called with the whistle. */
public class StayGoal extends Goal {
    private final MythlingEntity m;
    public StayGoal(MythlingEntity m) { this.m = m; setFlags(EnumSet.of(Flag.MOVE, Flag.JUMP)); }
    @Override public boolean canUse() { return m.isStaying() && m.isOwned() && !m.isVehicle() && m.getTarget() == null; }
    @Override public boolean canContinueToUse() { return canUse(); }
    @Override public void start() { m.getNavigation().stop(); }
}
