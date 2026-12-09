package dev.mythlings.item;

import dev.mythlings.core.Wings;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.phys.Vec3;
import net.minecraft.core.particles.DustColorTransitionOptions;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Items;
import net.fabricmc.fabric.api.event.player.UseItemCallback;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Server side of the Mythlite Wings: forward boost up to 50 blocks/second, plus right-click Overdrive (100 blocks/second for 5 s, 60 s recharge) while gliding, the 50 b/s particle trail from both wings, and
 * no wall-crash damage for the wearer (at that speed it would always be fatal). UNCOMPILED against Minecraft; check on first build.
 */
public final class WingsServer {
    private static final Map<UUID, Vec3> LAST = new HashMap<>();

    /** Player -> server tick the current overdrive started / the tick it may be used again. */
    private static final Map<UUID, Long> START = new HashMap<>();
    private static final java.util.Set<UUID> CHARGED = new java.util.HashSet<>();

    private WingsServer() {}

    public static void register() {
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            for (ServerPlayer p : server.getPlayerList().getPlayers()) tick(p);
        });
        UseItemCallback.EVENT.register((player, level, hand) -> {
            if (!(player instanceof ServerPlayer sp) || !(level instanceof ServerLevel)) return InteractionResult.PASS;
            if (!sp.getItemBySlot(EquipmentSlot.CHEST).is(MythliteGear.WINGS) || sp.getItemInHand(hand).is(Items.FIREWORK_ROCKET)) return InteractionResult.PASS;
            if (!sp.isFallFlying()) return InteractionResult.PASS;
            long now = sp.level().getGameTime(); Long st = START.get(sp.getUUID());
            int left = st == null ? 0 : Wings.cooldownLeft((int) (now - st));
            if (left > 0) { sp.sendOverlayMessage(Component.literal("Overdrive recharging: " + (left + 19) / 20 + "s")); return InteractionResult.FAIL; }
            boolean over = st == null || Wings.overcharged((int) (now - st));
            if (over && st != null) CHARGED.add(sp.getUUID()); else CHARGED.remove(sp.getUUID());
            START.put(sp.getUUID(), now);
            ServerLevel sl = (ServerLevel) sp.level();
            sl.playSound(null, sp.getX(), sp.getY(), sp.getZ(), SoundEvents.WARDEN_SONIC_BOOM, SoundSource.PLAYERS, 1.2f, 1.4f);
            sl.playSound(null, sp.getX(), sp.getY(), sp.getZ(), SoundEvents.FIREWORK_ROCKET_LAUNCH, SoundSource.PLAYERS, 1.5f, 0.7f);
            sl.sendParticles(ParticleTypes.SONIC_BOOM, sp.getX(), sp.getY() + 1, sp.getZ(), 1, 0, 0, 0, 0);
            sl.sendParticles(net.minecraft.core.particles.ColorParticleOption.create(ParticleTypes.FLASH, 0xFFFFFFFF), sp.getX(), sp.getY() + 1, sp.getZ(), 1, 0, 0, 0, 0);
            sp.sendOverlayMessage(Component.literal(CHARGED.contains(sp.getUUID()) ? "OVERCHARGED OVERDRIVE (7.5s)" : "OVERDRIVE").withStyle(net.minecraft.ChatFormatting.AQUA, net.minecraft.ChatFormatting.BOLD));
            return InteractionResult.SUCCESS;
        });
        ServerLivingEntityEvents.ALLOW_DAMAGE.register((e, src, amt) -> !(src.is(DamageTypes.FLY_INTO_WALL) && e.getItemBySlot(EquipmentSlot.CHEST).is(MythliteGear.WINGS)));
    }

    /** True when the chunks 3 chunks ahead (along the horizontal look direction) are already loaded. */
    private static boolean chunksAhead(ServerPlayer p) {
        if (!(p.level() instanceof ServerLevel sl)) return true;
        Vec3 look = p.getLookAngle();
        for (int d : new int[]{16, 32, 48}) {
            int cx = (int) Math.floor(p.getX() + look.x * d) >> 4, cz = (int) Math.floor(p.getZ() + look.z * d) >> 4;
            if (!sl.hasChunk(cx, cz)) return false;
        }
        return true;
    }

    private static void tick(ServerPlayer p) {
        if (!p.isFallFlying() || !p.getItemBySlot(EquipmentSlot.CHEST).is(MythliteGear.WINGS)) { LAST.remove(p.getUUID()); return; }

        // ---- Overdrive: 100 blocks/second straight along the look direction for 5 seconds ----
        Long st = START.get(p.getUUID());
        int into = st == null ? -1 : (int) (p.level().getGameTime() - st);
        boolean chg = CHARGED.contains(p.getUUID());
        boolean ahead = chunksAhead(p);
        double od = Wings.safeSpeed(Wings.overdriveSpeed(into, chg), ahead);
        if (od > 0 && p.level() instanceof ServerLevel osl) {
            Vec3 look = p.getLookAngle();
            p.setDeltaMovement(look.scale(od)); p.hurtMarked = true; p.fallDistance = 0;
            jets(osl, p, look, od, into);
            if (into % 4 == 0) p.sendOverlayMessage(Component.literal("OVERDRIVE " + Wings.meter(into) + " " + (Wings.duration(chg) - into + 19) / 20 + "s").withStyle(net.minecraft.ChatFormatting.AQUA));
            LAST.put(p.getUUID(), p.position());
            return;
        }
        if (into > Wings.OVERDRIVE_TICKS && into < Wings.OVERDRIVE_COOLDOWN_TICKS && into % 10 == 0)
            p.sendOverlayMessage(Component.literal("Overdrive " + Wings.meter(into)).withStyle(net.minecraft.ChatFormatting.DARK_AQUA));
        if (into == Wings.OVERDRIVE_TICKS) p.sendOverlayMessage(Component.literal("Overdrive spent. Recharging...").withStyle(net.minecraft.ChatFormatting.GRAY));
        if (into == Wings.OVERDRIVE_COOLDOWN_TICKS) {
            p.sendOverlayMessage(Component.literal("Overdrive READY").withStyle(net.minecraft.ChatFormatting.GREEN, net.minecraft.ChatFormatting.BOLD));
            p.level().playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.PLAYERS, 1f, 1.8f);
        }

        // ---- Boost along the look direction (same mechanism as a firework rocket: set the motion and sync it to the client) ----
        Vec3 v = p.getDeltaMovement();
        double next = Wings.safeSpeed(Wings.nextSpeed(v.length(), p.getLastClientInput().forward()), ahead);
        if (p.getLastClientInput().forward()) {
            Vec3 look = p.getLookAngle();
            Vec3 nv = v.add(look.scale(Wings.ACCEL * 1.6)).add(look.scale(next).subtract(v).scale(0.15));
            double len = nv.length();
            if (len > next && len > 1e-6) nv = nv.scale(next / len);
            p.setDeltaMovement(nv);
            p.hurtMarked = true;
        } else if (v.length() > Wings.safeSpeed(Wings.TOP, ahead)) {
            p.setDeltaMovement(v.scale(Wings.safeSpeed(Wings.TOP, ahead) / v.length()));
            p.hurtMarked = true;
        }

        // ---- Trail: at 50 blocks/second, glowing streams from both wings along the whole path travelled this tick ----
        Vec3 now = p.position(), from = LAST.put(p.getUUID(), now);
        if (from == null || !(p.level() instanceof ServerLevel sl)) return;
        Vec3 d = now.subtract(from);
        double len = d.length();
        if (!Wings.trailActive(len) || len > 20) return;   // (len > 20: a teleport, not flight)
        Vec3 dir = d.scale(1.0 / len);
        Vec3 side = new Vec3(-dir.z, 0, dir.x);
        side = side.lengthSqr() < 1e-6 ? new Vec3(1, 0, 0) : side.normalize();
        int n = Math.min(Wings.trailPoints(len), 10);
        for (int i = 0; i < n; i++) {
            Vec3 at = from.add(d.scale((i + 0.5) / n)).add(0, p.getBbHeight() * 0.7, 0);
            for (int s = -1; s <= 1; s += 2) {
                Vec3 w = at.add(side.scale(0.55 * s)).subtract(dir.scale(0.3));
                sl.sendParticles(ParticleTypes.END_ROD, w.x, w.y, w.z, 1, 0.04, 0.04, 0.04, 0.0);
                sl.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, w.x, w.y, w.z, 1, 0.08, 0.08, 0.08, 0.0);
            }
            if (i % 2 == 0) sl.sendParticles(ParticleTypes.CLOUD, at.x, at.y - 0.3, at.z, 1, 0.15, 0.15, 0.15, 0.005);
        }
    }

    private static final DustColorTransitionOptions JET = new DustColorTransitionOptions(0x4FF0FF, 0xB04BFF, 1.6f);
    private static final DustParticleOptions CORE = new DustParticleOptions(0xFFFFFF, 1.2f);

    /** Twin jet boosters at the wing roots (hot white core, cyan to violet exhaust, flame and sparks) plus speed lines and a shock ring around the wearer. */
    private static void jets(ServerLevel sl, ServerPlayer p, Vec3 look, double speed, int into) {
        Vec3 side = new Vec3(-look.z, 0, look.x);
        side = side.lengthSqr() < 1e-6 ? new Vec3(1, 0, 0) : side.normalize();
        Vec3 back = look.scale(-1);
        Vec3 base = p.position().add(0, p.getBbHeight() * 0.65, 0);
        for (int s = -1; s <= 1; s += 2) {
            Vec3 nozzle = base.add(side.scale(0.5 * s)).add(back.scale(0.5));
            for (int i = 0; i < 6; i++) {
                Vec3 at = nozzle.add(back.scale(i * 0.55));
                sl.sendParticles(JET, at.x, at.y, at.z, 1, 0.07, 0.07, 0.07, 0);
                if (i < 3) sl.sendParticles(CORE, at.x, at.y, at.z, 1, 0.02, 0.02, 0.02, 0);
                if (i % 2 == 0) sl.sendParticles(p.isShiftKeyDown() ? ParticleTypes.SOUL_FIRE_FLAME : ParticleTypes.FLAME, at.x, at.y, at.z, 1, 0.05, 0.05, 0.05, 0.02);
            }
            sl.sendParticles(ParticleTypes.ELECTRIC_SPARK, nozzle.x, nozzle.y, nozzle.z, 2, 0.2, 0.2, 0.2, 0.3);
            sl.sendParticles(ParticleTypes.LARGE_SMOKE, nozzle.x + back.x * 3, nozzle.y + back.y * 3, nozzle.z + back.z * 3, 1, 0.1, 0.1, 0.1, 0.01);
        }
        for (int i = 0; i < 6; i++) {                                         // speed lines streaking past: a loose ring ahead of and around the wearer
            double a = (into * 0.7 + i * Math.PI / 3), r = 1.6 + (i % 2) * 0.8;
            Vec3 up = side.cross(look);
            Vec3 at = base.add(look.scale(2.5 + i * 0.8)).add(side.scale(Math.cos(a) * r)).add(up.scale(Math.sin(a) * r));
            sl.sendParticles(ParticleTypes.END_ROD, at.x, at.y, at.z, 0, back.x, back.y, back.z, 0.9);
        }
        if (into % 5 == 0) sl.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.FIREWORK_ROCKET_BLAST, SoundSource.PLAYERS, 0.8f, 0.6f);
        if (into % 10 == 0) sl.sendParticles(ParticleTypes.SONIC_BOOM, base.x + look.x * 2, base.y + look.y * 2, base.z + look.z * 2, 1, 0, 0, 0, 0);
    }
}
