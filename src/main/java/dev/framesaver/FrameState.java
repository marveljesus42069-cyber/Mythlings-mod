package dev.framesaver;

import net.minecraft.client.Minecraft;

/** Per-frame bookkeeping. Everything here runs on the render thread. */
public final class FrameState {
	private static final AutoBoost BOOST = new AutoBoost();
	private static int dropsDrawn;

	private FrameState() {
	}

	public static void begin() {
		dropsDrawn = 0;
		Config.reloadIfChanged();
		Minecraft client = Minecraft.getInstance();
		// The target never exceeds the player's own FPS limit, which could otherwise not be reached
		int target = Math.min(Config.get().targetFps, client.options.framerateLimit().get());
		BOOST.frame(System.nanoTime(), target, client.isWindowActive() && client.level != null);
	}

	public static boolean tooFar(double distanceSqr, int limit) {
		if (limit <= 0) return false;
		double scaled = limit * BOOST.scale();
		return distanceSqr > scaled * scaled;
	}

	/** Counts one dropped item or XP orb, and says whether there is still room for it in this frame. */
	public static boolean roomForDrop() {
		int max = Config.get().maxDropsDrawn;
		return max <= 0 || ++dropsDrawn <= max;
	}
}
