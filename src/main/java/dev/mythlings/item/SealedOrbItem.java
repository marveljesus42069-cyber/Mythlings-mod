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

    /** The orb is KEPT while its Mythling is out: it records the Mythling's UUID and shows "(out)"; using it again calls the Mythling back in. */
    public static final String OUT_KEY = "OutUuid";
    public static boolean isOut(ItemStack stack) {
        CustomData d = stack.get(DataComponents.CUSTOM_DATA);
        return d != null && !d.copyTag().getStringOr(OUT_KEY, "").isEmpty();
    }
    private static void markOut(ItemStack stack, MythlingEntity m) {
        CustomData d = stack.get(DataComponents.CUSTOM_DATA); if (d == null) return;
        CompoundTag tag = d.copyTag(); tag.putString(OUT_KEY, m.getUUID().toString());
        stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
        stack.set(DataComponents.CUSTOM_NAME, Component.literal("Orb: " + m.species().displayName() + " Lv." + m.mythLevel() + (m.isShiny() ? " *" : "") + " (out)"));
    }
    /** Writes the Mythling's CURRENT state back into the orb it came from (clearing the out marker). */
    public static void refill(ItemStack stack, MythlingEntity m, float health) {
        ItemStack fresh = seal(m, dev.mythlings.core.OrbTier.BASIC, health);
        stack.set(DataComponents.CUSTOM_DATA, fresh.get(DataComponents.CUSTOM_DATA));
        stack.set(DataComponents.CUSTOM_NAME, fresh.get(DataComponents.CUSTOM_NAME));
    }
    /** Finds the player's orb that this Mythling came out of and refills it in place. False if the player no longer has it (then the caller hands out a fresh orb). */
    public static boolean refillOutOrb(net.minecraft.world.entity.player.Player p, MythlingEntity m, float health) {
        if (p == null) return false;
        String id = m.getUUID().toString();
        for (int i = 0; i < p.getInventory().getContainerSize(); i++) {
            ItemStack st = p.getInventory().getItem(i);
            if (!(st.getItem() instanceof SealedOrbItem)) continue;
            CustomData d = st.get(DataComponents.CUSTOM_DATA);
            if (d != null && id.equals(d.copyTag().getStringOr(OUT_KEY, ""))) { refill(st, m, health); return true; }
        }
        return false;
    }

    /** Right-click in the air: call the Mythling back in if it is out, otherwise send it out in front of you. */
    @Override
    public InteractionResult use(net.minecraft.world.level.Level level, net.minecraft.world.entity.player.Player player, net.minecraft.world.InteractionHand hand) {
        if (!(level instanceof ServerLevel sl)) return InteractionResult.SUCCESS;
        ItemStack stack = player.getItemInHand(hand);
        if (!recallIfOut(sl, player, stack)) release(sl, player, stack, player.position().add(player.getLookAngle().multiply(1.5, 0, 1.5)));
        return InteractionResult.SUCCESS;
    }
    /** If this orb's Mythling is out and still alive nearby/loaded, put it back in. True if the orb was out (even when the Mythling is gone: then the marker is just cleared). */
    private static boolean recallIfOut(ServerLevel level, net.minecraft.world.entity.player.Player player, ItemStack stack) {
        CustomData d = stack.get(DataComponents.CUSTOM_DATA); if (d == null) return false;
        String id = d.copyTag().getStringOr(OUT_KEY, ""); if (id.isEmpty()) return false;
        net.minecraft.world.entity.Entity e = null;
        try { e = level.getEntity(java.util.UUID.fromString(id)); } catch (IllegalArgumentException ex) { /* bad marker */ }
        if (e instanceof MythlingEntity m && m.isAlive()) m.recallToOrb(level, player);
        else { CompoundTag t = d.copyTag(); t.remove(OUT_KEY); stack.set(DataComponents.CUSTOM_DATA, CustomData.of(t)); player.sendOverlayMessage(Component.literal("That Mythling is not here any more; the orb is ready to send out again.")); }
        return true;
    }

    public static ItemStack seal(MythlingEntity m, OrbTier tier) { m.endForm(); return seal(m, tier, m.getHealth()); }

    public static ItemStack seal(MythlingEntity m, OrbTier tier, float health) {
        m.endForm();   // a sealed Mythling is always stored in its base form
        ItemStack stack = new ItemStack(ModItems.SEALED_ORB);
        CompoundTag tag = new CompoundTag();
        tag.putString("Species", m.species().id());
        tag.putBoolean("Shiny", m.isShiny());
        if (!m.ivs().isLegacy()) tag.putString("Ivs", m.ivs().save());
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
        if (!recallIfOut(level, ctx.getPlayer(), ctx.getItemInHand())) release(level, ctx.getPlayer(), ctx.getItemInHand(), ctx.getClickLocation());
        return InteractionResult.SUCCESS;
    }

    /** Sends the Mythling in this orb out at {@code p}. Refuses (with a message) if the player already has PartyRules.MAX_OUT out. Server only. */
    public static boolean release(ServerLevel level, net.minecraft.world.entity.player.Player player, ItemStack stack, Vec3 p) {
        CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        if (data == null) return false;
        CompoundTag tag = data.copyTag();
        if (!tag.getStringOr(OUT_KEY, "").isEmpty()) return false;   // already out
        var type = Mythlings.SPECIES_TYPES.get(tag.getStringOr("Species", ""));
        if (type == null) return false;
        if (!dev.mythlings.core.PartyRules.canSendOut(dev.mythlings.party.PartyServer.countOut(level.getServer(), player.getUUID()))) {
            player.sendOverlayMessage(Component.literal(dev.mythlings.core.PartyRules.fullMessage()));
            return false;
        }
        MythlingEntity m = spawnFrom(level, player, stack, p);
        if (m == null) return false;
        markOut(stack, m);                      // keep the orb: it stays in your inventory while the Mythling is out
        return true;
    }

    /** Builds and adds the Mythling stored in this orb at {@code p} (no party-size check, the stack is NOT consumed). Used by release() and by battle switching. */
    public static MythlingEntity spawnFrom(ServerLevel level, net.minecraft.world.entity.player.Player player, ItemStack stack, Vec3 p) {
        CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        if (data == null) return null;
        CompoundTag tag = data.copyTag();
        var type = Mythlings.SPECIES_TYPES.get(tag.getStringOr("Species", ""));
        if (type == null) return null;
        MythlingEntity m = type.create(level, EntitySpawnReason.SPAWN_ITEM_USE);
        if (m == null) return null;
        m.snapTo(p.x, p.y, p.z, player.getYRot(), 0f);
        m.setOwnerUuid(player.getUUID());
        m.setShiny(tag.getBooleanOr("Shiny", false));
        m.setIvs(dev.mythlings.core.Ivs.load(tag.getStringOr("Ivs", "")));
        m.restoreProgress(tag.getIntOr("Level", Levels.LEGACY_LEVEL), tag.getIntOr("Xp", 0));
        m.setHealth(Math.min(m.getMaxHealth(), tag.getFloatOr("Health", m.getMaxHealth())));
        level.addFreshEntity(m);
        return m;
    }
}
