package dev.mythlings.world;

import dev.mythlings.Mythlings;
import dev.mythlings.core.SummonScript;
import net.fabricmc.fabric.api.particle.v1.FabricParticleTypes;
import net.minecraft.core.Registry;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.BuiltInRegistries;

import java.util.LinkedHashMap;
import java.util.Map;

/** The legendaries' own particles: one animated "mote" and one expanding "ring" per legendary (textures + JSON from tools/summoning.py). */
public final class ModParticles {
    private ModParticles() {}
    public static final Map<String, SimpleParticleType> MOTES = new LinkedHashMap<>(), RINGS = new LinkedHashMap<>();

    public static void register() {
        for (String sp : SummonScript.species()) {
            MOTES.put(sp, Registry.register(BuiltInRegistries.PARTICLE_TYPE, Mythlings.id(sp + "_mote"), FabricParticleTypes.simple()));
            RINGS.put(sp, Registry.register(BuiltInRegistries.PARTICLE_TYPE, Mythlings.id(sp + "_ring"), FabricParticleTypes.simple()));
        }
    }
}
