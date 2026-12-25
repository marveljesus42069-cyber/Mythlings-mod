package dev.framesaver.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import dev.framesaver.Config;
import dev.framesaver.FrameState;
import dev.framesaver.Stats;
import dev.framesaver.WallCheck;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.entity.BannerBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.entity.DecoratedPotBlockEntity;
import net.minecraft.world.level.block.entity.EnderChestBlockEntity;
import net.minecraft.world.level.block.entity.ShulkerBoxBlockEntity;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.entity.SkullBlockEntity;
import net.minecraft.world.phys.AABB;

/** Shorter draw distance and wall check for common storage and decoration blocks. Beacons and portals are left alone. */
@Mixin(BlockEntityRenderDispatcher.class)
public class BlockEntityRenderDispatcherMixin {
	@Inject(method = "tryExtractRenderState", at = @At("HEAD"), cancellable = true)
	private void framesaver$cullFar(CallbackInfoReturnable<Object> cir, @Local(argsOnly = true) BlockEntity blockEntity) {
		Config config = Config.get();
		Entity camera = Minecraft.getInstance().getCameraEntity();
		if (camera == null) return;

		if (!(blockEntity instanceof ChestBlockEntity || blockEntity instanceof EnderChestBlockEntity
				|| blockEntity instanceof ShulkerBoxBlockEntity || blockEntity instanceof SignBlockEntity
				|| blockEntity instanceof BannerBlockEntity || blockEntity instanceof SkullBlockEntity
				|| blockEntity instanceof DecoratedPotBlockEntity)) return;

		if (FrameState.tooFar(blockEntity.getBlockPos().distToCenterSqr(camera.position()), config.blockEntityDistance)) {
			Stats.culledBlockEntities++;
			cir.setReturnValue(null);
			return;
		}

		if (!config.hideBehindWalls) return;

		AABB box = new AABB(blockEntity.getBlockPos());
		// Banners are two blocks tall, upwards when standing and downwards on a wall
		if (blockEntity instanceof BannerBlockEntity) box = box.expandTowards(0, 1, 0).expandTowards(0, -1, 0);

		if (WallCheck.BLOCK_ENTITIES.hidden(blockEntity, box)) {
			Stats.hiddenBlockEntities++;
			cir.setReturnValue(null);
		}
	}
}
