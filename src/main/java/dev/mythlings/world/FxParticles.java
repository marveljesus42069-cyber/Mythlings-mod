package dev.mythlings.world;

import dev.mythlings.Mythlings;
import dev.mythlings.core.FxPlanner;
import net.fabricmc.fabric.api.particle.v1.FabricParticleTypes;
import net.minecraft.core.Registry;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.BuiltInRegistries;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * The attack-effect particle types: one per sprite kind ("fx_glow", "fx_ember", ...). They exist so the client gets each kind's animated
 * sprite sheet; the actual particles are described by core/FxSpec and created by client/FxPlayer.
 */
public final class FxParticles {
    private FxParticles() {}
    public static final Map<String, SimpleParticleType> KINDS = new LinkedHashMap<>();

    public static void register() {
        for (String kind : FxPlanner.KINDS)
            KINDS.put(kind, Registry.register(BuiltInRegistries.PARTICLE_TYPE, Mythlings.id("fx_" + kind), FabricParticleTypes.simple()));
    }
}
