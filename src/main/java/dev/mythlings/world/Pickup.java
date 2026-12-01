package dev.mythlings.world;

import dev.mythlings.core.PickupRules;
import dev.mythlings.entity.MythlingEntity;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.phys.Vec3;

/**
 * Putting a carried Mythling down. Picking up is the Mythling's own right-click (MythlingEntity.mobInteract -> tryPickUp, rules in PickupRules).
 * With an empty hand: right-click the top of a block, or sneak + right-click anything, or sneak + right-click the air. UNCOMPILED.
 */
public final class Pickup {
    private Pickup() {}

    public static void register() {
        UseBlockCallback.EVENT.register((player, level, hand, hit) -> {
            if (hand != InteractionHand.MAIN_HAND || !player.getMainHandItem().isEmpty()) return InteractionResult.PASS;
            MythlingEntity m = MythlingEntity.carriedBy(player);
            if (m == null) return InteractionResult.PASS;
            if (hit.getDirection() != Direction.UP && !player.isShiftKeyDown()) return InteractionResult.PASS;   // side clicks keep opening doors and chests
            if (!level.isClientSide()) m.putDown(Vec3.atBottomCenterOf(hit.getBlockPos().relative(hit.getDirection())));
            return InteractionResult.SUCCESS;
        });
        UseItemCallback.EVENT.register((player, level, hand) -> {
            if (hand != InteractionHand.MAIN_HAND || !player.getMainHandItem().isEmpty() || !player.isShiftKeyDown()) return InteractionResult.PASS;
            MythlingEntity m = MythlingEntity.carriedBy(player);
            if (m == null) return InteractionResult.PASS;
            if (!level.isClientSide()) {
                Vec3 look = player.getLookAngle();
                m.putDown(player.position().add(look.x * PickupRules.PUT_DOWN_DISTANCE, 0.05, look.z * PickupRules.PUT_DOWN_DISTANCE));
            }
            return InteractionResult.SUCCESS;
        });
    }
}
