package dev.mythlings.entity.ai;

import dev.mythlings.entity.MythlingEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.player.Player;

import java.util.EnumSet;

/** Owned Mythlings attack whatever hurt their owner or whatever their owner attacked. */
public class OwnerAssistGoal extends Goal {
    private final MythlingEntity m;
    public OwnerAssistGoal(MythlingEntity m) { this.m = m; setFlags(EnumSet.of(Flag.TARGET)); }

    @Override
    public boolean canUse() {
        if (m.isVehicle() || !m.isOwned() || !(m.level() instanceof ServerLevel level)) return false;
        Player owner = level.getPlayerByUUID(m.getOwnerUuid());
        if (owner == null) return false;
        LivingEntity t = null;
        if (owner.tickCount - owner.getLastHurtByMobTimestamp() < 100) t = owner.getLastHurtByMob();
        if (t == null && owner.tickCount - owner.getLastHurtMobTimestamp() < 100) t = owner.getLastHurtMob();
        if (t == null || t == m || !t.isAlive() || t == owner) return false;
        if (t instanceof MythlingEntity o && m.getOwnerUuid().equals(o.getOwnerUuid())) return false;
        m.setTarget(t);
        return true;
    }
    @Override public boolean canContinueToUse() { LivingEntity t = m.getTarget(); return t != null && t.isAlive() && m.distanceTo(t) < 30; }
}
