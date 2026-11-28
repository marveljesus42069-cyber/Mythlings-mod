package dev.mythlings.entity;

import dev.mythlings.core.CatchCalc;
import dev.mythlings.core.OrbTier;
import dev.mythlings.item.ModItems;
import dev.mythlings.item.OrbItem;
import dev.mythlings.item.SealedOrbItem;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;

public class OrbProjectile extends ThrowableItemProjectile {
    public OrbProjectile(EntityType<? extends OrbProjectile> type, Level level) { super(type, level); }

    public OrbProjectile(ServerLevel level, LivingEntity thrower, ItemStack stack) {
        super(dev.mythlings.Mythlings.ORB_PROJECTILE, thrower, level, stack);
    }

    @Override
    protected Item getDefaultItem() { return ModItems.ORBS.get(OrbTier.BASIC); }

    private int captureHold;   // >0: this orb is sitting on a Mythling during the capture animation

    /** Called by the Mythling when its capture animation starts: the orb stops where it hit and stays until the outcome. */
    public void holdForCapture(int ticks) {
        captureHold = ticks; setNoGravity(true); setDeltaMovement(0, 0, 0);
    }

    @Override
    public void tick() {
        if (captureHold > 0) {            // no physics, no further hits; the Mythling discards us when the outcome lands
            if (--captureHold <= 0) discard();
            return;
        }
        super.tick();
    }

    @Override
    protected void onHitEntity(EntityHitResult hit) {
        super.onHitEntity(hit);
        if (!(level() instanceof ServerLevel server)) return;
        if (!(hit.getEntity() instanceof MythlingEntity m) || m.getOwnerUuid() != null || m.isCapturing()) return;

        OrbTier tier = getItem().getItem() instanceof OrbItem o ? o.tier : OrbTier.BASIC;
        double hpFrac = m.getHealth() / m.getMaxHealth();
        double bonus = m.isShiny() ? 0.8 : 1.0; // shinies slip away a bit more
        double chance = CatchCalc.chance(m.species().rarity(), tier, hpFrac, bonus, m.mythLevel());

        // The outcome is decided now but only revealed by the animation: absorb, shake 1-3 times, then settle or break out.
        boolean success = random.nextDouble() < chance;
        m.beginCapture(tier, success, getOwner() instanceof Player p ? p : null, this);
        server.playSound(null, m.blockPosition(), SoundEvents.ENDER_EYE_LAUNCH, SoundSource.NEUTRAL, 0.6f, 1.2f);
    }

    @Override
    protected void onHit(HitResult result) {
        super.onHit(result);
        if (captureHold > 0) return;      // keep the orb for the capture animation
        if (!level().isClientSide()) discard();
    }
}
