package dev.framesaver.mixin;

import dev.framesaver.FrameState;
import dev.framesaver.Stats;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.client.Minecraft;

/** Tells the mod when a frame starts, and times it for the benchmark. */
@Mixin(Minecraft.class)
public class MinecraftMixin {
	@Unique
	private long framesaver$start;

	@Inject(method = "renderFrame", at = @At("HEAD"))
	private void framesaver$begin(CallbackInfo ci) {
		FrameState.begin();
		framesaver$start = System.nanoTime();
	}

	@Inject(method = "renderFrame", at = @At("RETURN"))
	private void framesaver$end(CallbackInfo ci) {
		Stats.frameNanos += System.nanoTime() - framesaver$start;
		Stats.frames++;
	}
}
