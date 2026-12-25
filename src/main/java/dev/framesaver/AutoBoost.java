package dev.framesaver;

/** Shortens draw distances step by step while the FPS is too low, and restores them afterwards. */
public final class AutoBoost {
	static final float MIN_SCALE = 0.4F;
	private static final long STEP_TIME = 500_000_000L;
	/** Longer frames are loading pauses, not normal rendering. */
	private static final long PAUSE = 250_000_000L;

	private float scale = 1;
	private long lastFrame;
	private long time;
	private int frames;

	public float scale() {
		return scale;
	}

	public void frame(long now, int targetFps, boolean active) {
		long length = now - lastFrame;
		lastFrame = now;

		if (targetFps <= 0 || !active) {
			// In the background the FPS is low on purpose
			if (targetFps <= 0) scale = 1;
			time = 0;
			frames = 0;
			return;
		}

		if (length <= 0 || length > PAUSE) return;
		time += length;
		frames++;
		if (time < STEP_TIME) return;

		double fps = frames * 1e9 / time;
		// Drops quickly, recovers slowly, and holds in between so that it does not flip back and forth
		if (fps < targetFps * 0.8) scale = Math.max(MIN_SCALE, scale - 0.1F);
		else if (fps > targetFps * 0.95) scale = Math.min(1, scale + 0.02F);
		time = 0;
		frames = 0;
	}
}
