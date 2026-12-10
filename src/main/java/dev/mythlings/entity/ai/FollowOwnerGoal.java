package dev.mythlings.entity.ai;

import dev.mythlings.entity.MythlingEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.player.Player;

import java.util.EnumSet;

public class FollowOwnerGoal extends Goal {
    private final MythlingEntity m; private Player owner;
    public FollowOwnerGoal(MythlingEntity m) { this.m = m; setFlags(EnumSet.of(Flag.MOVE)); }

    @Override
    public boolean canUse() {
        if (m.isStaying() || m.isVehicle() || !m.isOwned() || m.getTarget() != null || !(m.level() instanceof ServerLevel level)) return false;
        owner = level.getPlayerByUUID(m.getOwnerUuid());
        return owner != null && m.distanceTo(owner) > 6.0;
    }
    @Override public boolean canContinueToUse() { return owner != null && m.getTarget() == null && m.distanceTo(owner) > 3.0; }
    @Override
    public void tick() {
        double d = m.distanceTo(owner);
        if (d > 20.0) {   // too far behind: pop up a little behind the owner (not on top of them)
            double a = Math.toRadians(owner.getYRot());
            m.teleportTo(owner.getX() + Math.sin(a) * 1.8, owner.getY(), owner.getZ() - Math.cos(a) * 1.8);
        } else {          // QoL: keep up with a sprinting owner and hurry when far behind
            double speed = owner.isSprinting() ? 1.9 : d > 12.0 ? 1.5 : 1.15;
            m.getNavigation().moveTo(owner, speed);
        }
    }
    @Override public void stop() { m.getNavigation().stop(); owner = null; }
}
