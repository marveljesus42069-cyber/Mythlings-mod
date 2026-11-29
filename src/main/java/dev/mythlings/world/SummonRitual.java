package dev.mythlings.world;

import dev.mythlings.Mythlings;
import dev.mythlings.core.*;
import dev.mythlings.entity.MythlingEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LightBlock;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;

/**
 * One running summoning. Server-side only; replays {@link SummonScript} tick by tick: custom particles, a ramping light block above the altar
 * and the sound score, then spawns the legendary at the burst. Not saved: if the world closes mid-ritual it completes at once
 * (see LegendaryEncounters), and if the altar is destroyed or nobody is near, the orb is returned.
 */
final class SummonRitual {
    final ServerLevel level; final String species; final BlockPos altar; final BlockPos lightPos;
    int tick = 0; private int lonely = 0; private boolean spawned = false, lightPlaced = false;
    private final String altarBlock;

    SummonRitual(ServerLevel level, String species, BlockPos altar) {
        this.level = level; this.species = species; this.altar = altar;
        this.lightPos = altar.above(2);
        this.altarBlock = LegendarySites.forSpecies(species).orElseThrow().altar();
    }

    /** @return true when finished (success or abort) and the ritual should be removed */
    boolean tick() {
        BlockState at = level.getBlockState(altar);
        if (!spawned && !at.is(BuiltInRegistries.BLOCK.getValue(Identifier.parse(altarBlock)))) { abort(); return true; }
        if (!spawned) {
            lonely = level.getNearestPlayer(altar.getX() + .5, altar.getY(), altar.getZ() + .5, 96, false) == null ? lonely + 1 : 0;
            if (lonely > 100) { abort(); return true; }
        }
        for (SummonScript.Cue c : SummonScript.cues(species)) if (c.tick() == tick) playCue(c);
        for (SummonScript.Emit e : SummonScript.frame(species, tick)) emit(e);
        light();
        if (!spawned && tick == SummonScript.SPAWN_AT) { spawn(); spawned = true; }
        tick++;
        if (tick >= SummonScript.TOTAL) { clearLight(); return true; }
        return false;
    }

    /** Finish immediately (server stopping): the legendary appears so the orb is not wasted. */
    void finishNow() { if (!spawned) { spawn(); spawned = true; } clearLight(); }

    private void emit(SummonScript.Emit e) {
        double x = altar.getX() + 0.5 + e.x(), y = altar.getY() + 1.0 + e.y(), z = altar.getZ() + 0.5 + e.z();
        switch (e.kind()) {
            case MOTE -> level.sendParticles((ParticleOptions) ModParticles.MOTES.get(species), x, y, z, 0, e.vx(), e.vy(), e.vz(), 1.0);   // count 0 = velocity mode
            case RING -> { for (int i = 0; i < e.count(); i++) level.sendParticles((ParticleOptions) ModParticles.RINGS.get(species), x, y + i * 0.25, z, 0, 0, 0, 0, 1.0); }
            case ACCENT -> {
                var pt = BuiltInRegistries.PARTICLE_TYPE.getValue(Identifier.parse(SummonScript.accent(species)));
                if (pt instanceof ParticleOptions po) level.sendParticles(po, x, y, z, e.count(), 0.3, 0.3, 0.3, 0.02);
            }
        }
    }

    private void playCue(SummonScript.Cue c) {
        SoundEvent se = BuiltInRegistries.SOUND_EVENT.getValue(Identifier.parse(c.sound()));
        if (se != null) level.playSound(null, altar, se, SoundSource.HOSTILE, c.volume() * 2f, c.pitch());
    }

    private void light() {
        int lv = SummonScript.lightLevel(species, tick);
        if (lv <= 0) { clearLight(); return; }
        BlockState cur = level.getBlockState(lightPos);
        if (!lightPlaced && !cur.isAir()) return;                       // never overwrite real blocks
        level.setBlock(lightPos, Blocks.LIGHT.defaultBlockState().setValue(LightBlock.LEVEL, lv), 3);
        lightPlaced = true;
    }
    private void clearLight() {
        if (lightPlaced && level.getBlockState(lightPos).is(Blocks.LIGHT)) level.setBlock(lightPos, Blocks.AIR.defaultBlockState(), 3);
        lightPlaced = false;
    }

    private void spawn() {
        EntityType<MythlingEntity> type = Mythlings.SPECIES_TYPES.get(species);
        if (type == null) return;
        MythlingEntity m = type.create(level, EntitySpawnReason.EVENT);
        if (m == null) return;
        m.snapTo(altar.getX() + 0.5, altar.getY() + 1.0, altar.getZ() + 0.5, level.getRandom().nextFloat() * 360f, 0f);
        m.finalizeSpawn(level, level.getCurrentDifficultyAt(altar), EntitySpawnReason.EVENT, null);   // level 90-120, shiny roll
        m.setPersistenceRequired();
        level.addFreshEntity(m);
        var boltType = net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getValue(net.minecraft.resources.Identifier.withDefaultNamespace("lightning_bolt"));
        if (boltType.create(level, EntitySpawnReason.EVENT) instanceof LightningBolt bolt) { bolt.snapTo(altar.getX() + 0.5, altar.getY(), altar.getZ() + 0.5); bolt.setVisualOnly(true); level.addFreshEntity(bolt); }
        String omen = LegendarySites.forSpecies(species).orElseThrow().omen();
        for (ServerPlayer p : level.players())
            if (p.distanceToSqr(altar.getX(), altar.getY(), altar.getZ()) < 96 * 96)
                p.sendSystemMessage(Component.literal(omen).withStyle(net.minecraft.ChatFormatting.GOLD, net.minecraft.ChatFormatting.ITALIC));
    }

    private void abort() {
        clearLight();
        String orb = LegendarySummons.forSpecies(species).orElseThrow().orbId();
        var item = BuiltInRegistries.ITEM.getValue(Mythlings.id(orb));
        var drop = new net.minecraft.world.entity.item.ItemEntity(level, altar.getX() + .5, altar.getY() + 1.2, altar.getZ() + .5, new ItemStack(item));
        level.addFreshEntity(drop);
        for (ServerPlayer p : level.players()) if (p.distanceToSqr(altar.getX(), altar.getY(), altar.getZ()) < 48 * 48)
            p.sendSystemMessage(Component.translatable("message.mythlings.summon.refund"), true);
    }
}
