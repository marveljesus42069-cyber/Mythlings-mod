package dev.mythlings.item;

import dev.mythlings.Mythlings;
import dev.mythlings.core.Levels;
import dev.mythlings.core.OrbTier;
import dev.mythlings.core.Species;
import dev.mythlings.entity.MythlingEntity;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.phys.Vec3;

/** A filled orb. All Mythling data lives on the stack, so it is saved with the inventory and works in multiplayer. */
public class SealedOrbItem extends Item {
    public SealedOrbItem(Properties props) { super(props); }

    public static ItemStack seal(MythlingEntity m, OrbTier tier) { m.endForm(); return seal(m, tier, m.getHealth()); }

    public static ItemStack seal(MythlingEntity m, OrbTier tier, float health) {
        m.endForm();   // a sealed Mythling is always stored in its base form
        ItemStack stack = new ItemStack(ModItems.SEALED_ORB);
        CompoundTag tag = new CompoundTag();
        tag.putString("Species", m.species().id());
        tag.putBoolean("Shiny", m.isShiny());
        tag.putFloat("Health", health);
        tag.putInt("Level", m.mythLevel());
        tag.putInt("Xp", m.xp());
        tag.putString("Orb", tier.itemId);
        stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
        Species s = m.species();
        stack.set(DataComponents.CUSTOM_NAME, Component.literal("Orb: " + s.displayName() + " Lv." + m.mythLevel() + (m.isShiny() ? " *" : "")));
        return stack;
    }

    @Override
    public InteractionResult useOn(UseOnContext ctx) {
        if (!(ctx.getLevel() instanceof ServerLevel level) || ctx.getPlayer() == null) return InteractionResult.SUCCESS;
        release(level, ctx.getPlayer(), ctx.getItemInHand(), ctx.getClickLocation());
        return InteractionResult.SUCCESS;
    }

    /** Sends the Mythling in this orb out at {@code p}. Refuses (with a message) if the player already has PartyRules.MAX_OUT out. Server only. */
    public static boolean release(ServerLevel level, net.minecraft.world.entity.player.Player player, ItemStack stack, Vec3 p) {
        CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        if (data == null) return false;
        CompoundTag tag = data.copyTag();
        var type = Mythlings.SPECIES_TYPES.get(tag.getStringOr("Species", ""));
        if (type == null) return false;
        if (!dev.mythlings.core.PartyRules.canSendOut(dev.mythlings.party.PartyServer.countOut(level.getServer(), player.getUUID()))) {
            player.sendOverlayMessage(Component.literal(dev.mythlings.core.PartyRules.fullMessage()));
            return false;
        }
        MythlingEntity m = type.create(level, EntitySpawnReason.SPAWN_ITEM_USE);
        if (m == null) return false;
        m.snapTo(p.x, p.y, p.z, player.getYRot(), 0f);
        m.setOwnerUuid(player.getUUID());
        m.setShiny(tag.getBooleanOr("Shiny", false));
        m.restoreProgress(tag.getIntOr("Level", Levels.LEGACY_LEVEL), tag.getIntOr("Xp", 0));
        m.setHealth(Math.min(m.getMaxHealth(), tag.getFloatOr("Health", m.getMaxHealth())));
        level.addFreshEntity(m);
        stack.shrink(1);
        return true;
    }
}
