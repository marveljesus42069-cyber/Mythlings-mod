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
	/** Separate time budgets, so that a crowd of mobs cannot use up the time meant for chests. */
	public static final WallCheck ENTITIES = new WallCheck(700_000L);
	public static final WallCheck BLOCK_ENTITIES = new WallCheck(500_000L);

	private static final double MIN_DISTANCE = 8;
	private static final double MAX_DISTANCE = 64;
	private static final long HIDDEN_RECHECK = 100_000_000L;
	private static final long VISIBLE_RECHECK = 250_000_000L;
	private static final long MAX_AGE = 500_000_000L;
	private static final long WINDOW = 10_000_000L;

	private record Result(boolean hidden, long time) {
	}

	private final Map<Object, Result> cache = new WeakHashMap<>();
	private final long budget;
	private static final BlockPos.MutableBlockPos CURSOR = new BlockPos.MutableBlockPos();
	private long windowStart;
	private long spent;

	private WallCheck(long budget) {
		this.budget = budget;
	}

	public boolean hidden(Object key, AABB box) {
		ClientLevel level = Minecraft.getInstance().level;
		if (level == null) return false;

		Vec3 eye = Minecraft.getInstance().gameRenderer.mainCamera().position();
		double distance = eye.distanceToSqr(box.getCenter());
		if (distance < MIN_DISTANCE * MIN_DISTANCE || distance > MAX_DISTANCE * MAX_DISTANCE) return false;

		long now = System.nanoTime();
		Result last = cache.get(key);
		if (last != null && now - last.time < (last.hidden ? HIDDEN_RECHECK : VISIBLE_RECHECK)) return last.hidden;

		if (now - windowStart > WINDOW) {
			windowStart = now;
			spent = 0;
		}
		// Refreshing a recent answer may only use half of the time, so that new things always get their turn
		boolean recent = last != null && now - last.time < MAX_AGE;
		if (spent > (recent ? budget / 2 : budget)) return recent && last.hidden;

		boolean hidden = !Occlusion.visible(eye.x, eye.y, eye.z,
				box.minX - 0.1, box.minY - 0.1, box.minZ - 0.1, box.maxX + 0.1, box.maxY + 0.1, box.maxZ + 0.1,
				(x, y, z) -> level.getBlockState(CURSOR.set(x, y, z)).isSolidRender());
		spent += System.nanoTime() - now;
		cache.put(key, new Result(hidden, now));
		return hidden;
	}
}
