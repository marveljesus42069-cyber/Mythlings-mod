package dev.framesaver.test;

import dev.framesaver.Config;
import dev.framesaver.Stats;
import org.spongepowered.asm.mixin.MixinEnvironment;

import net.minecraft.core.BlockPos;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;

public class FrameSaverTest implements FabricClientGameTest {
	@Override
	public void runTest(ClientGameTestContext context) {
		MixinEnvironment.getCurrentEnvironment().audit();
		// The test machine is slow, so automatic changes would make the results random
		context.runOnClient(client -> Config.get().targetFps = 0);

		try (TestSingleplayerContext world = context.worldBuilder().create()) {
			world.getConnection().waitForChunksRender();
			BlockPos start = context.computeOnClient(client -> client.player.blockPosition());

			// Both are further than 48 blocks, but close enough that vanilla still draws them
			BlockPos chest = start.offset(56, 1, 2);
			run(world, "summon minecraft:armor_stand %d %d %d {NoGravity:1b}", start.getX() + 56, start.getY() + 2, start.getZ());
			run(world, "setblock %d %d %d minecraft:chest", chest.getX(), chest.getY(), chest.getZ());
			context.getInput().lookAt(chest);
			context.waitTicks(60);

			run(world, "particle minecraft:flame %d %d %d 1 1 1 0.01 2000 force", start.getX() + 3, start.getY() + 1, start.getZ());
			context.waitTicks(20);

			// A mob farm and storage room behind a wall, well inside the draw distances
			int x = start.getX();
			int y = start.getY();
			int z = start.getZ();
			run(world, "fill %d %d %d %d %d %d minecraft:stone", x - 16, y, z - 14, x + 16, y + 10, z - 14);
			run(world, "fill %d %d %d %d %d %d minecraft:chest", x - 8, y, z - 30, x + 8, y, z - 26);
			for (int i = 0; i < 200; i++) {
				run(world, "summon minecraft:cow %d %d %d {NoAI:1b,Silent:1b}", x - 8 + i % 17, y + 1, z - 25 + i / 17 % 8);
			}
			context.getInput().lookAt(new BlockPos(x, y + 1, z - 14));
			context.waitTicks(100);

			// Same scene with everything off, then on. Repeated so that warm-up does not favour one side.
			double off = 0;
			double on = 0;
			for (int round = 0; round < 3; round++) {
				off += measure(context, false);
				on += measure(context, true);
			}
			context.takeScreenshot("framesaver-wall");
			System.out.printf("[FrameSaver test] average frame, farm behind wall: off %.2f ms, on %.2f ms%n", off / 3, on / 3);

			context.runOnClient(client -> {
				String result = "farEntities=" + Stats.culledEntities + " farBlockEntities=" + Stats.culledBlockEntities
						+ " particles=" + Stats.droppedParticles
						+ " hiddenEntities=" + Stats.hiddenEntities + " hiddenBlockEntities=" + Stats.hiddenBlockEntities;
				System.out.println("[FrameSaver test] " + result);
				if (Stats.culledEntities == 0 || Stats.culledBlockEntities == 0 || Stats.droppedParticles == 0
						|| Stats.hiddenEntities == 0 || Stats.hiddenBlockEntities == 0) {
					throw new AssertionError("An optimization did nothing: " + result);
				}
			});

			// A clear view: nothing may be hidden once the wall is gone
			run(world, "fill %d %d %d %d %d %d minecraft:air", x - 16, y, z - 14, x + 16, y + 10, z - 14);
			context.waitTicks(40);
			context.takeScreenshot("framesaver-wall-removed");

			long[] hidden = hiddenCounts(context);
			context.waitTicks(40);
			long[] stillHidden = hiddenCounts(context);
			if (hidden[0] != stillHidden[0] || hidden[1] != stillHidden[1]) {
				throw new AssertionError("Things in plain sight were hidden");
			}

			// With the wall gone the cows are only skipped by the mob distance
			long before = context.computeOnClient(client -> Stats.culledEntities);
			context.runOnClient(client -> Config.get().mobDistance = 10);
			context.waitTicks(20);
			long after = context.computeOnClient(client -> Stats.culledEntities);
			if (after <= before) throw new AssertionError("The mob distance did nothing");
		}
	}

	private static long[] hiddenCounts(ClientGameTestContext context) {
		return context.computeOnClient(client -> new long[] {Stats.hiddenEntities, Stats.hiddenBlockEntities});
	}

	private static double measure(ClientGameTestContext context, boolean enabled) {
		context.runOnClient(client -> Config.get().hideBehindWalls = enabled);
		context.waitTicks(20);
		context.runOnClient(client -> {
			Stats.frames = 0;
			Stats.frameNanos = 0;
		});
		context.waitTicks(60);
		return context.computeOnClient(client -> Stats.frameNanos / 1e6 / Math.max(1, Stats.frames));
	}

	private static void run(TestSingleplayerContext world, String command, Object... args) {
		world.getServer().runCommand(command.formatted(args));
	}
}
