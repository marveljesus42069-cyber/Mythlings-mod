package dev.framesaver.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.mojang.blaze3d.platform.FramerateLimitTracker;
import dev.framesaver.Config;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import net.minecraft.client.Minecraft;

/** Lowers the frame rate while the game window is not focused. */
@Mixin(FramerateLimitTracker.class)
public class FramerateLimitTrackerMixin {
	@ModifyReturnValue(method = "getFramerateLimit", at = @At("RETURN"))
	private int framesaver$capBackground(int original) {
		int cap = Config.get().backgroundFps;
		if (cap <= 0 || Minecraft.getInstance().isWindowActive()) return original;
		return Math.min(original, cap);
	}
}
