package dev.mythlings.item;

import dev.mythlings.core.OrbTier;
import dev.mythlings.entity.OrbProjectile;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class OrbItem extends Item {
    public final OrbTier tier;
    public OrbItem(OrbTier tier, Properties props) { super(props); this.tier = tier; }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.SNOWBALL_THROW, SoundSource.PLAYERS, 0.5f, 0.6f);
        if (level instanceof ServerLevel server) {
            Projectile.spawnProjectileFromRotation(OrbProjectile::new, server, stack, player, 0.0f, 1.0f, 1.0f);
        }
        stack.consume(1, player);
        return InteractionResult.SUCCESS;
    }
}
