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
        if (m.isVehicle() || !m.isOwned() || m.getTarget() != null || !(m.level() instanceof ServerLevel level)) return false;
        owner = level.getPlayerByUUID(m.getOwnerUuid());
        return owner != null && m.distanceTo(owner) > 6.0;
    }
    @Override public boolean canContinueToUse() { return owner != null && m.getTarget() == null && m.distanceTo(owner) > 3.0; }
    @Override
    public void tick() {
        if (m.distanceTo(owner) > 24.0) m.teleportTo(owner.getX(), owner.getY(), owner.getZ());
        else m.getNavigation().moveTo(owner, 1.1);
    }
    @Override public void stop() { m.getNavigation().stop(); owner = null; }
}
