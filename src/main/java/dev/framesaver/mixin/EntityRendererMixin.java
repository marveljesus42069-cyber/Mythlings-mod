package dev.framesaver.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import dev.framesaver.Config;
import dev.framesaver.FrameState;
import dev.framesaver.Stats;
import dev.framesaver.WallCheck;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.Leashable;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.entity.decoration.painting.Painting;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.FishingHook;

/** Skips far away decorations and drops, and anything completely behind solid blocks except players. */
@Mixin(EntityRenderer.class)
public class EntityRendererMixin {
	@ModifyReturnValue(method = "shouldRender", at = @At("RETURN"))
	private boolean framesaver$cullFar(boolean original, Entity entity) {
		if (!original || entity.hasCustomName() || entity.isCurrentlyGlowing()) return original;

		Config config = Config.get();
		if (tooFar(config, entity)) {
			Stats.culledEntities++;
			return false;
		}

		if (config.hideBehindWalls && canHide(entity) && WallCheck.ENTITIES.hidden(entity, entity.getBoundingBox().inflate(0.5))) {
			Stats.hiddenEntities++;
			return false;
		}

		if ((entity instanceof ItemEntity || entity instanceof ExperienceOrb) && !FrameState.roomForDrop()) {
			Stats.droppedItems++;
			return false;
		}

		return true;
	}

	@Unique
	private static boolean tooFar(Config config, Entity entity) {
		Entity camera = Minecraft.getInstance().getCameraEntity();
		if (camera == null) return false;

		int distance;
		if (entity instanceof ItemEntity) distance = config.itemDistance;
		else if (entity instanceof ExperienceOrb) distance = config.experienceOrbDistance;
		else if (entity instanceof ItemFrame) distance = config.itemFrameDistance;
		else if (entity instanceof ArmorStand) distance = config.armorStandDistance;
		else if (entity instanceof Painting) distance = config.paintingDistance;
		else {
			// The game draws mobs up to 2.5 times further away at high render distances. This undoes that.
			// Not tied to the auto boost, because mobs must not vanish at fighting distance.
			double limit = config.mobDistance;
			return limit > 0 && isOrdinaryMob(entity) && camera.distanceToSqr(entity) > limit * limit;
		}

		return FrameState.tooFar(camera.distanceToSqr(entity), distance);
	}

	@Unique
	private static boolean isOrdinaryMob(Entity entity) {
		// Players, bosses and other large mobs, and mobs from other mods stay visible
		return entity instanceof LivingEntity && !(entity instanceof Player)
				&& entity.getBoundingBox().getSize() <= 2.5
				&& entity.getClass().getName().startsWith("net.minecraft.");
	}

	@Unique
	private static boolean canHide(Entity entity) {
		// Modded mobs can have models much larger than their box, so only the game's own are checked
		if (!entity.getClass().getName().startsWith("net.minecraft.")) return false;
		// Players keep their name tags, bobbers have a line, large or zero sized entities draw outside their box
		double size = entity.getBoundingBox().getSize();
		if (entity instanceof Player || entity instanceof FishingHook || size < 0.01 || size > 4) return false;
		return !(entity instanceof Leashable leashable && leashable.isLeashed());
	}
}
