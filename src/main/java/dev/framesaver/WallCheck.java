package dev.framesaver;

import java.util.Map;
import java.util.WeakHashMap;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Cached and time limited wall checks, so that checking never costs more than it saves. */
public final class WallCheck {
	private static final double MIN_DISTANCE = 8;
	private static final double MAX_DISTANCE = 64;
	private static final long HIDDEN_RECHECK = 100_000_000L;
	private static final long VISIBLE_RECHECK = 250_000_000L;
	private static final long MAX_AGE = 500_000_000L;
	private static final long WINDOW = 10_000_000L;
	private static final long BUDGET_PER_WINDOW = 1_000_000L;

	private record Result(boolean hidden, long time) {
	}

	private static final Map<Object, Result> CACHE = new WeakHashMap<>();
	private static final BlockPos.MutableBlockPos CURSOR = new BlockPos.MutableBlockPos();
	private static long windowStart;
	private static long spent;

	private WallCheck() {
	}

	public static boolean hidden(Object key, AABB box) {
		ClientLevel level = Minecraft.getInstance().level;
		if (level == null) return false;

		Vec3 eye = Minecraft.getInstance().gameRenderer.mainCamera().position();
		double distance = eye.distanceToSqr(box.getCenter());
		if (distance < MIN_DISTANCE * MIN_DISTANCE || distance > MAX_DISTANCE * MAX_DISTANCE) return false;

		long now = System.nanoTime();
		Result last = CACHE.get(key);
		if (last != null && now - last.time < (last.hidden ? HIDDEN_RECHECK : VISIBLE_RECHECK)) return last.hidden;

		if (now - windowStart > WINDOW) {
			windowStart = now;
			spent = 0;
		}
		// Out of time: keep a recent answer to avoid flicker, otherwise draw it
		if (spent > BUDGET_PER_WINDOW) return last != null && last.hidden && now - last.time < MAX_AGE;

		boolean hidden = !Occlusion.visible(eye.x, eye.y, eye.z,
				box.minX - 0.1, box.minY - 0.1, box.minZ - 0.1, box.maxX + 0.1, box.maxY + 0.1, box.maxZ + 0.1,
				(x, y, z) -> level.getBlockState(CURSOR.set(x, y, z)).isSolidRender());
		spent += System.nanoTime() - now;
		CACHE.put(key, new Result(hidden, now));
		return hidden;
	}
}
