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
        if ((m.tickCount + m.getId()) % 10 != 0) return false;   // optimisation: scan for foes twice a second instead of every tick
        if (m.isInBattle() || m.isVehicle() || !m.isOwned() || !(m.level() instanceof ServerLevel level)) return false;
        Player owner = level.getPlayerByUUID(m.getOwnerUuid());
        if (owner == null) return false;
        LivingEntity t = null;
        if (owner.tickCount - owner.getLastHurtByMobTimestamp() < 100) t = owner.getLastHurtByMob();
        if (t == null && owner.tickCount - owner.getLastHurtMobTimestamp() < 100) t = owner.getLastHurtMob();
        // Target priority: also consider hostile mobs near the owner that are targeting the owner or this Mythling, and pick by FightTactics.
        java.util.Map<String, LivingEntity> byId = new java.util.HashMap<>(); java.util.List<dev.mythlings.core.FightTactics.Foe> foes = new java.util.ArrayList<>();
        java.util.List<LivingEntity> cands = new java.util.ArrayList<>(level.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, owner.getBoundingBox().inflate(14),
                e -> e != m && e.isAlive() && (e.getTarget() == owner || e.getTarget() == m)));
        if (t != null) cands.add(t);
        for (LivingEntity c : cands) {
            if (c == m || c == owner || !c.isAlive()) continue;
            if (c instanceof MythlingEntity o && m.getOwnerUuid().equals(o.getOwnerUuid())) continue;
            String id = c.getUUID().toString(); if (byId.putIfAbsent(id, c) != null) continue;
            boolean tOwner = c instanceof net.minecraft.world.entity.Mob mob && mob.getTarget() == owner, tMe = c instanceof net.minecraft.world.entity.Mob mob2 && mob2.getTarget() == m;
            foes.add(new dev.mythlings.core.FightTactics.Foe(id, m.distanceTo(c), c.getHealth() / c.getMaxHealth(), tOwner, tMe, c instanceof net.minecraft.world.entity.monster.RangedAttackMob, Math.min(10.0, c.getMaxHealth() / 4.0)));
        }
        var best = dev.mythlings.core.FightTactics.pickTarget(foes);
        if (best.isPresent()) t = byId.get(best.get().id());
        if (t == null || t == m || !t.isAlive() || t == owner) return false;
        if (t instanceof MythlingEntity o && m.getOwnerUuid().equals(o.getOwnerUuid())) return false;
        m.setTarget(t);
        return true;
    }
    @Override public boolean canContinueToUse() { LivingEntity t = m.getTarget(); return t != null && t.isAlive() && m.distanceTo(t) < 30; }
}
