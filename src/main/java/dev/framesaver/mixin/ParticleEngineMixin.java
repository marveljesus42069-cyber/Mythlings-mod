package dev.framesaver.mixin;

import dev.framesaver.Config;
import dev.framesaver.Stats;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleEngine;

/** Limits how many particles can appear in one tick, which smooths out lag spikes. */
@Mixin(ParticleEngine.class)
public class ParticleEngineMixin {
	@Unique
	private int framesaver$added;

	@Inject(method = "tick", at = @At("HEAD"))
	private void framesaver$resetCount(CallbackInfo ci) {
		framesaver$added = 0;
	}

	@Inject(method = "add", at = @At("HEAD"), cancellable = true)
	private void framesaver$limit(Particle particle, CallbackInfo ci) {
		int max = Config.get().maxNewParticlesPerTick;
		if (max > 0 && ++framesaver$added > max) {
			Stats.droppedParticles++;
			ci.cancel();
		}
	}
}
