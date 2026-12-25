package dev.framesaver;

/** Counts what was skipped, so the automated test can check that each optimization works. */
public final class Stats {
	public static long culledEntities;
	public static long culledBlockEntities;
	public static long droppedParticles;
	public static long droppedItems;
	public static long frames;
	public static long frameNanos;
	public static long hiddenEntities;
	public static long hiddenBlockEntities;

	private Stats() {
	}
}
