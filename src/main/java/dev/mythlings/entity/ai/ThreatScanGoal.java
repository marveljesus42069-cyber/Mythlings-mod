package dev.mythlings.entity.ai;

import dev.mythlings.core.Temperament;
import dev.mythlings.entity.MythlingEntity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.player.Player;

import java.util.Comparator;
import java.util.EnumSet;

/** Wild territorial/aggressive Mythlings pick fights: players, and (aggressive only) owned Mythlings. */
public class ThreatScanGoal extends Goal {
    private final MythlingEntity m;
    public ThreatScanGoal(MythlingEntity m) { this.m = m; setFlags(EnumSet.of(Flag.TARGET)); }

    private double range() {
        double r = m.species().temperament().triggerRange;
        return m.species().legendary() ? r * 2.5 : r;
    }

    @Override
    public boolean canUse() {
        if (m.isInBattle() || m.isVehicle() || m.isOwned() || m.getTarget() != null || m.getRandom().nextInt(10) != 0) return false;
        LivingEntity found = find();
        if (found == null) return false;
        m.setTarget(found);
        return true;
    }

    private LivingEntity find() {
        double r = range();
        Player p = m.level().getNearestPlayer(m, r);
        if (p != null && !p.isCreative() && !p.isSpectator()) return p;
        if (m.species().temperament() == Temperament.AGGRESSIVE) {
            return m.level().getEntitiesOfClass(MythlingEntity.class, m.getBoundingBox().inflate(r),
                            e -> e != m && e.isOwned() && e.isAlive())
                    .stream().min(Comparator.comparingDouble(m::distanceToSqr)).orElse(null);
        }
        return null;
    }

    @Override public boolean canContinueToUse() {
        LivingEntity t = m.getTarget();
        return t != null && t.isAlive() && m.distanceTo(t) < range() * 2.5 + 8;
    }
    @Override public void stop() { m.setTarget(null); }
}
