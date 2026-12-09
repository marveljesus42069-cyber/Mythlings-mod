package dev.mythlings.entity;

import dev.mythlings.core.Mounts;
import dev.mythlings.core.Mounts.Kind;
import dev.mythlings.core.Mounts.RideAbility;
import dev.mythlings.core.RidePhase;
import dev.mythlings.core.Species;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Input;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.EnumSet;

/**
 * Server-side riding for one Mythling: movement, stamina, flight phases and abilities. The server is authoritative (the rider's keys come
 * from {@code ServerPlayer.getLastClientInput()} and the mount is moved here), so bond gates, stamina and speed cannot be cheated and
 * every client just sees an ordinary entity moving. All rules live in {@link Mounts}/{@link RidePhase} (pure Java, unit tested); this class
 * only turns them into movement. Not compiled against Minecraft yet.
 */
public final class RideController {
    private final MythlingEntity m;
    private Mounts.Stamina stamina;
    private RidePhase phase = RidePhase.GROUND;
    private int phaseTicks, airTicks, bondTick, hint, notFullTicks;
    private boolean jumpHeld, sprinting;
    private double hoverBoost;

    public RideController(MythlingEntity m) { this.m = m; }

    public RidePhase phase() { return phase; }
    public Mounts.Stamina stamina() { return stamina; }

    public void reset() {
        phase = RidePhase.GROUND; phaseTicks = 0; airTicks = 0; sprinting = false; jumpHeld = false; hoverBoost = 0;
        if (stamina != null) stamina.restore();
        m.setRideData(RidePhase.pack(RidePhase.GROUND, false, 0));
    }

    /** Called every server tick while the owner rides. */
    public void tick(ServerPlayer p) {
        Species s = m.species();
        Mounts.Profile pr = Mounts.of(s);
        if (pr == null) return;
        int bl = m.bond().level();
        int staminaMax = Mounts.staminaFor(pr, bl);
        if (stamina == null || stamina.max() != staminaMax) stamina = new Mounts.Stamina(staminaMax);
        p.resetFallDistance();   // QoL: a rider never takes fall damage, and none is left over when they hop off
        EnumSet<RideAbility> ab = Mounts.abilities(s, bl);

        Input in = p.getLastClientInput();
        double fwd = (in.forward() ? 1 : 0) - (in.backward() ? 1 : 0);
        double str = (in.left() ? 1 : 0) - (in.right() ? 1 : 0);
        boolean jump = in.jump(), jumpEdge = jump && !jumpHeld;
        jumpHeld = jump;
        boolean sprintUnlocked = ab.contains(RideAbility.SPRINT) || ab.contains(RideAbility.SURGE) || ab.contains(RideAbility.SOAR) || ab.contains(RideAbility.SKIM);

        // ---- Turning: heavy mounts turn slowly, and only when the rider is steering (or flying) ----
        boolean flying = phase.airborne();
        if (fwd != 0 || str != 0 || flying) m.setYRot(Mounts.turnToward(m.getYRot(), p.getYRot(), Mounts.turnRate(pr, s)));
        m.setYBodyRot(m.getYRot());
        m.setYHeadRot(Mounts.turnToward(m.getYHeadRot(), p.getYRot(), 25f));
        m.setXRot(0f);

        // ---- Phase (takeoff / flight / glide / landing) ----
        boolean standingOnWater = pr.kind() == Kind.WATER && waterBelow();
        boolean groundNow = m.onGround() || standingOnWater || (pr.flies() && m.isInWater());   // a flyer that drops into water counts as landed, so it can take off again
        boolean glideWanted = pr.flies() && ab.contains(RideAbility.GLIDE) && !jump && fwd > 0 && !in.sprint();
        RidePhase next = RidePhase.next(phase, pr.flies(), groundNow, jump, glideWanted, stamina.any(), phaseTicks);
        if (next != phase) { enter(next); phase = next; phaseTicks = 0; } else phaseTicks++;
        flying = phase.airborne();

        Vec3 cur = m.getDeltaMovement();
        double yawRad = Math.toRadians(m.getYRot());
        double fx = -Math.sin(yawRad), fz = Math.cos(yawRad), lx = Math.cos(yawRad), lz = Math.sin(yawRad);
        double dx = fx * fwd + lx * str * 0.6, dz = fz * fwd + lz * str * 0.6;
        double len = Math.sqrt(dx * dx + dz * dz);
        if (len > 1) { dx /= len; dz /= len; }

        boolean wantSprint = in.sprint() && fwd > 0 && sprintUnlocked && stamina.any();
        sprinting = wantSprint;
        double speed = Math.min(Mounts.speedCap(m.species(), pr.kind()), m.getAttributeValue(Attributes.MOVEMENT_SPEED) * 1.5 * Mounts.speedFactor(pr, bl, wantSprint, sprintUnlocked, stamina.any()));
        if (m.isInWater() && pr.kind() != Kind.WATER) speed *= 0.6;
        if (flying && !stamina.any()) speed *= 0.6;           // out of stamina: only a slow glide to the ground
        double accel = flying || pr.kind() == Kind.HOVER ? 0.20 : (groundNow ? 0.45 : 0.14);   // snappier than before
        double nvx = cur.x + (dx * speed - cur.x) * accel, nvz = cur.z + (dz * speed - cur.z) * accel;

        double vy = cur.y;
        int drain = wantSprint ? 2 : 0;
        boolean stomped = false;
        switch (phase) {
            case TAKEOFF -> { vy = Math.min(0.45, cur.y + 0.06); drain = 3; nvx *= 0.4; nvz *= 0.4; }
            case FLIGHT, GLIDE -> {
                boolean gliding = phase == RidePhase.GLIDE;
                double target = Mounts.Flight.settle(Mounts.Flight.vertical(p.getXRot(), fwd, jump, false, gliding || !stamina.any()), jump, fwd);
                vy = cur.y + (target - cur.y) * 0.2;
                drain = Mounts.Flight.drain(wantSprint && ab.contains(RideAbility.SOAR), gliding, target > 0.05);
                m.resetFallDistance();
                if (phase == RidePhase.FLIGHT && phaseTicks % 16 == 5) m.playSound(SoundEvents.ENDER_DRAGON_FLAP, 0.7f, 1.15f - (float) Math.min(0.3, m.getBbHeight() * 0.05));   // one wing beat
            }
            default -> {
                switch (pr.kind()) {
                    case HOVER -> {
                        double base = groundBelow(6.0);
                        hoverBoost = jump ? Math.min(2.4, hoverBoost + 0.08) : Math.max(0, hoverBoost - 0.08);
                        if (!Double.isNaN(base)) vy = clamp((base + 1.6 + hoverBoost - m.getY()) * 0.15, -0.3, 0.3);
                        else vy = cur.y * 0.8;
                        m.resetFallDistance();
                    }
                    case WATER -> {
                        if (m.isInWater()) vy = Math.min(0.16, cur.y + 0.08);          // rises to the surface and stands on it
                        else if (standingOnWater) vy = 0;
                        else vy = (cur.y - 0.08) * 0.98;
                        if (standingOnWater) m.resetFallDistance();
                        if (jumpEdge && (groundNow || m.isInWater())) vy = 0.42;
                    }
                    default -> {   // GROUND (also a flying mount that is walking)
                        if (m.isInWater()) vy = jump ? 0.1 : Math.max(cur.y - 0.01, -0.05);
                        else if (m.onGround()) {
                            vy = -0.02;
                            if (m.horizontalCollision && fwd > 0 && !jump && !pr.flies()) vy = 0.42;   // QoL auto-hop: climbs one-block steps without a jump key
                            if (jumpEdge && !pr.flies()) {
                                boolean leap = ab.contains(RideAbility.LEAP) && stamina.current() >= 25;
                                vy = leap ? 0.5 + pr.leapPower() * 0.25 : 0.42;
                                if (leap) { nvx += fx * 0.35; nvz += fz * 0.35; drain = 25; m.playSound(SoundEvents.HORSE_JUMP, 0.8f, 0.8f); }
                            }
                        } else vy = (cur.y - 0.08) * 0.98;
                    }
                }
            }
        }
        if (!m.onGround() && !standingOnWater) airTicks++;
        else {
            if (airTicks >= 8 && ab.contains(RideAbility.STOMP) && !pr.flies() && m.fallDistance > 1.5) stomped = true;
            airTicks = 0;
        }

        m.setDeltaMovement(nvx, vy, nvz);
        m.move(MoverType.SELF, m.getDeltaMovement());
        if (m.horizontalCollision) m.setDeltaMovement(m.getDeltaMovement().multiply(0.5, 1, 0.5));
        if (stomped) m.rideStomp();

        stamina.tick(drain, groundNow, fwd == 0 && str == 0);
        // Stamina bar (action bar text; see StaminaBar) and daily-quest ride time.
        double sf = stamina.fraction();
        if (sf < 0.999) notFullTicks = 0; else notFullTicks++;
        if (m.tickCount % 4 == 0 && dev.mythlings.core.StaminaBar.show(sf, phase.airborne(), notFullTicks))
            p.sendOverlayMessage(Component.literal(dev.mythlings.core.StaminaBar.bar(sf) + "  " + dev.mythlings.core.StaminaBar.label(sf, pr.flies()))
                    .withStyle(net.minecraft.network.chat.Style.EMPTY.withColor(dev.mythlings.core.StaminaBar.rgb(sf))));
        if (m.tickCount % 2 == 0 && m.getDeltaMovement().horizontalDistanceSqr() > 0.01) {   // saddle trail (chosen at the Mount Stable)
            for (String tg : m.entityTags()) if (tg.startsWith(dev.mythlings.core.SaddleStyles.PREFIX)) {
                var part = switch (tg.substring(dev.mythlings.core.SaddleStyles.PREFIX.length())) {
                    case "ember" -> net.minecraft.core.particles.ParticleTypes.FLAME; case "tide" -> net.minecraft.core.particles.ParticleTypes.DRIPPING_WATER;
                    case "shade" -> net.minecraft.core.particles.ParticleTypes.PORTAL; case "dawn" -> net.minecraft.core.particles.ParticleTypes.END_ROD;
                    case "spark" -> net.minecraft.core.particles.ParticleTypes.ELECTRIC_SPARK; default -> net.minecraft.core.particles.ParticleTypes.SNOWFLAKE; };
                ((net.minecraft.server.level.ServerLevel) m.level()).sendParticles(part, m.getX(), m.getY() + 0.3, m.getZ(), 3, m.getBbWidth() * 0.3, 0.1, m.getBbWidth() * 0.3, 0.02);
            }
        }
        if (m.tickCount % 4 == 2 && m.species().mythic())
            p.sendOverlayMessage(Component.literal(m.moveHud()).withStyle(net.minecraft.network.chat.Style.EMPTY.withColor(0xFFD866)));
        if (m.tickCount % 20 == 0) dev.mythlings.world.QuestServer.record(p, dev.mythlings.core.DailyQuests.Event.RIDE_SECONDS, "", 1);
        m.setRideData(RidePhase.pack(phase, sprinting, bl));

        // ---- Bond grows slowly while riding (capped like all passive bond: Devoted and Soulbound still need Bond Treats) ----
        if (++bondTick >= 400) { bondTick = 0; m.bond().addPassive(); }

        // ---- Stamina readout (colour-coded bar, percent, and a SPRINT / EXHAUSTED tag) ----
        if (++hint >= 5) {
            hint = 0;
            if (stamina.fraction() < 1.0 || phase.airborne() || sprinting) {
                int filled = (int) Math.round(stamina.fraction() * 20);
                ChatFormatting col = stamina.fraction() > 0.5 ? ChatFormatting.GREEN : stamina.fraction() > 0.25 ? ChatFormatting.YELLOW : ChatFormatting.RED;
                Component bar = Component.literal("Stamina ").withStyle(ChatFormatting.GRAY)
                        .append(Component.literal("|".repeat(filled)).withStyle(col))
                        .append(Component.literal("|".repeat(20 - filled)).withStyle(ChatFormatting.DARK_GRAY))
                        .append(Component.literal(" " + Math.round(stamina.fraction() * 100) + "%").withStyle(col))
                        .append(Component.literal(!stamina.any() ? "  EXHAUSTED" : sprinting ? "  SPRINT" : "").withStyle(!stamina.any() ? ChatFormatting.RED : ChatFormatting.AQUA));
                p.sendOverlayMessage(bar);
            }
        }
    }

    private void enter(RidePhase to) {
        if (to == RidePhase.TAKEOFF) m.playSound(SoundEvents.ENDER_DRAGON_FLAP, 1.2f, 0.9f);
        if (to == RidePhase.LANDING) {
            m.playSound(SoundEvents.GENERIC_BIG_FALL, 0.9f, 0.8f);
            dev.mythlings.world.AttackFx.cosmetic(dev.mythlings.core.FxEvent.POOF, m);
        }
    }

    private boolean waterBelow() {
        BlockPos below = BlockPos.containing(m.getX(), m.getY() - 0.05, m.getZ());
        return m.level().getFluidState(below).is(FluidTags.WATER) && !m.isInWater();
    }

    /** Y of the surface below the mount within {@code max} blocks, or NaN when there is none (over a void). */
    private double groundBelow(double max) {
        Vec3 a = m.position().add(0, 0.5, 0);
        var hit = m.level().clip(new ClipContext(a, a.add(0, -max, 0), ClipContext.Block.COLLIDER, ClipContext.Fluid.ANY, m));
        return hit.getType() == HitResult.Type.MISS ? Double.NaN : hit.getLocation().y;
    }

    private static double clamp(double v, double lo, double hi) { return Math.max(lo, Math.min(hi, v)); }

    /** Left-clicking a mob while riding (Devoted bond or better) makes the Mythling use its chosen move on it instead of punching. */
    public static void register() {
        AttackEntityCallback.EVENT.register((player, level, hand, target, hit) -> {
            if (level.isClientSide() || !(player.getVehicle() instanceof MythlingEntity mount) || !(target instanceof LivingEntity victim)) return InteractionResult.PASS;
            return mount.rideCommand(player, victim) ? InteractionResult.SUCCESS : InteractionResult.PASS;
        });
    }
}
