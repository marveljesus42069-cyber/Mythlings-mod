package dev.framesaver;

/** Decides whether a box can be seen past solid blocks. Plain Java, so it can be tested on its own. */
public final class Occlusion {
	public interface Solid {
		boolean at(int x, int y, int z);
	}

	private Occlusion() {
	}

	/** True if a straight line reaches any sample point of the box. Sample points are at most 0.5 apart. */
	public static boolean visible(double eyeX, double eyeY, double eyeZ,
			double minX, double minY, double minZ, double maxX, double maxY, double maxZ, Solid solid) {
		// Things in plain sight are settled with a single line
		if (clear(eyeX, eyeY, eyeZ, (minX + maxX) / 2, (minY + maxY) / 2, (minZ + maxZ) / 2, solid)) return true;

		int stepsX = steps(maxX - minX);
		int stepsY = steps(maxY - minY);
		int stepsZ = steps(maxZ - minZ);

		for (int i = 0; i <= stepsX; i++) {
			for (int j = 0; j <= stepsY; j++) {
				for (int k = 0; k <= stepsZ; k++) {
					// Only the surface of the box can be the first thing seen
					if (i > 0 && i < stepsX && j > 0 && j < stepsY && k > 0 && k < stepsZ) continue;

					if (clear(eyeX, eyeY, eyeZ,
							minX + (maxX - minX) * i / stepsX,
							minY + (maxY - minY) * j / stepsY,
							minZ + (maxZ - minZ) * k / stepsZ, solid)) {
						return true;
					}
				}
			}
		}

		return false;
	}

	private static int steps(double size) {
		return Math.max(1, (int) Math.ceil(size * 2));
	}

	/** Walks every block cell the line passes through. The cell holding the eye is ignored. */
	static boolean clear(double x0, double y0, double z0, double x1, double y1, double z1, Solid solid) {
		int x = floor(x0), y = floor(y0), z = floor(z0);
		double dx = x1 - x0, dy = y1 - y0, dz = z1 - z0;
		int stepX = dx > 0 ? 1 : -1, stepY = dy > 0 ? 1 : -1, stepZ = dz > 0 ? 1 : -1;
		// Position along the line (0 to 1) of the next cell border on each axis
		double nextX = dx == 0 ? Double.MAX_VALUE : (dx > 0 ? x + 1 - x0 : x0 - x) / Math.abs(dx);
		double nextY = dy == 0 ? Double.MAX_VALUE : (dy > 0 ? y + 1 - y0 : y0 - y) / Math.abs(dy);
		double nextZ = dz == 0 ? Double.MAX_VALUE : (dz > 0 ? z + 1 - z0 : z0 - z) / Math.abs(dz);

		while (Math.min(nextX, Math.min(nextY, nextZ)) < 1) {
			if (nextX <= nextY && nextX <= nextZ) {
				x += stepX;
				nextX += 1 / Math.abs(dx);
			} else if (nextY <= nextZ) {
				y += stepY;
				nextY += 1 / Math.abs(dy);
			} else {
				z += stepZ;
				nextZ += 1 / Math.abs(dz);
			}

			if (solid.at(x, y, z)) return false;
		}

		return true;
	}

	private static int floor(double value) {
		return (int) Math.floor(value);
	}
}
