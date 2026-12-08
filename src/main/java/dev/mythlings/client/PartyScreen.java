package dev.mythlings.client;

import dev.mythlings.core.Ability;
import dev.mythlings.core.PartyRules;
import dev.mythlings.core.Species;
import dev.mythlings.item.SealedOrbItem;
import dev.mythlings.net.PartyActionPayload;
import dev.mythlings.net.PartyStatePayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import dev.mythlings.core.Mounts;
import dev.mythlings.core.Rarity;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * The party screen (/party). Top: the (max 2) Mythlings that are out, each with HP, a Recall button and one button per move (plus Auto).
 * Bottom: every Sealed Orb in your bag with a Send out button (greyed when 2 are already out). Built only from stock widgets
 * (Button, StringWidget) so it does not override any render method. UNCOMPILED against Minecraft 26.2.
 */
public class PartyScreen extends Screen {
    private static final int ORBS_PER_PAGE = 6;
    private static final String[] SORTS = {"Slot", "Level", "Name", "Health", "Rarity"};
    private static int sort = 0;          // remembered between openings
    private int page = 0;

    public PartyScreen() { super(Component.literal("Your Mythlings")); }

    public void refresh() { rebuildWidgets(); }

    private record Orb(int slot, String species, int level, boolean shiny, float hp) {}

    private List<Orb> orbs() {
        List<Orb> list = new ArrayList<>();
        var player = Minecraft.getInstance().player;
        if (player == null) return list;
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack st = player.getInventory().getItem(i);
            if (!(st.getItem() instanceof SealedOrbItem) || SealedOrbItem.isOut(st)) continue;
            CustomData data = st.get(DataComponents.CUSTOM_DATA);
            if (data == null) continue;
            CompoundTag t = data.copyTag();
            list.add(new Orb(i, t.getStringOr("Species", ""), t.getIntOr("Level", 1), t.getBooleanOr("Shiny", false), t.getFloatOr("Health", 0f)));
        }
        return list;
    }

    private void label(int x, int y, int w, String text) { label(x, y, w, Component.literal(text)); }
    private void label(int x, int y, int w, Component text) { addRenderableWidget(new StringWidget(x, y, w, 12, text, this.font)); }

    private void send(int action, String a, String b) { ClientPlayNetworking.send(new PartyActionPayload(action, a, b)); }

    private static ChatFormatting rarityColour(Rarity r) {
        return switch (r) { case COMMON -> ChatFormatting.GRAY; case UNCOMMON -> ChatFormatting.GREEN; case RARE -> ChatFormatting.AQUA;
                            case EPIC -> ChatFormatting.LIGHT_PURPLE; case LEGENDARY -> ChatFormatting.GOLD; case MYTHIC -> ChatFormatting.RED; };
    }

    private static ChatFormatting hpColour(double f) { return f > 0.5 ? ChatFormatting.GREEN : f > 0.25 ? ChatFormatting.YELLOW : ChatFormatting.RED; }

    /** A 10-segment health bar, coloured by how healthy it is. */
    private static Component hpBar(double f) {
        int n = (int) Math.round(Math.max(0, Math.min(1, f)) * 10);
        return Component.literal("[").withStyle(ChatFormatting.DARK_GRAY)
                .append(Component.literal("|".repeat(n)).withStyle(hpColour(f)))
                .append(Component.literal("|".repeat(10 - n)).withStyle(ChatFormatting.DARK_GRAY))
                .append(Component.literal("] " + Math.round(f * 100) + "%").withStyle(hpColour(f)));
    }

    private Component nameTag(Species sp, int level, boolean shiny) {
        Component n = Component.literal(sp.displayName()).withStyle(rarityColour(sp.rarity()));
        if (shiny) n = Component.literal("* ").withStyle(ChatFormatting.YELLOW).append(n);
        return n.copy().append(Component.literal("  Lv." + level + "  " + cap(sp.type().name())).withStyle(ChatFormatting.GRAY));
    }

    private static String cap(String s) { return s.charAt(0) + s.substring(1).toLowerCase(); }

    @Override
    protected void init() {
        int cx = this.width / 2, w = 340, left = Math.max(10, cx - w / 2), y = 10;
        label(left, y, 200, Component.literal("Your Mythlings").withStyle(ChatFormatting.BOLD).append(
                Component.literal("   out: " + ClientParty.out().size() + "/" + PartyRules.MAX_OUT).withStyle(ChatFormatting.GRAY)));
        if (!ClientParty.out().isEmpty())
            addRenderableWidget(Button.builder(Component.literal("Recall all"), b -> send(PartyActionPayload.RECALL_ALL, "", "")).bounds(left + w - 90, y - 3, 90, 16).build());
        y += 18;

        // ---- the ones that are out ----
        for (PartyStatePayload.Entry e : ClientParty.out()) {
            Species sp = Species.byId(e.species());
            if (sp == null) continue;
            label(left, y, w, nameTag(sp, e.level(), e.shiny()));
            y += 13;
            double f = e.maxHp() <= 0 ? 0 : e.hp() / e.maxHp();
            label(left, y + 3, 200, hpBar(f).copy().append(Component.literal("   " + Math.round(e.hp()) + "/" + Math.round(e.maxHp()) + "   Bond: " + Mounts.bondName(e.bond())).withStyle(ChatFormatting.GRAY)));
            int bw = 52, bx = left + w - 3 * (bw + 2);
            addRenderableWidget(Button.builder(Component.literal("Call"), b -> send(PartyActionPayload.CALL, e.uuid(), "")).bounds(bx, y, bw, 16).build());
            Button ride = Button.builder(Component.literal("Ride"), b -> { send(PartyActionPayload.MOUNT, e.uuid(), ""); onClose(); }).bounds(bx + bw + 2, y, bw, 16).build();
            ride.active = e.canRide();
            addRenderableWidget(ride);
            addRenderableWidget(Button.builder(Component.literal("Recall"), b -> send(PartyActionPayload.RECALL, e.uuid(), "")).bounds(bx + 2 * (bw + 2), y, bw, 16).build());
            y += 20;
            List<Ability> moves = dev.mythlings.core.Learnset.moves(sp, e.level());
            int mx = left, mw = w / Math.max(1, moves.size() + 1);
            String cur = e.move();
            addRenderableWidget(Button.builder(Component.literal((cur.isEmpty() ? "> " : "") + "Auto"), b -> send(PartyActionPayload.SET_MOVE, e.uuid(), "")).bounds(mx, y, mw - 2, 16).build());
            mx += mw;
            for (Ability m : moves) {
                if (m == null) continue;
                addRenderableWidget(Button.builder(Component.literal((m.id().equals(cur) ? "> " : "") + m.name()), bb -> send(PartyActionPayload.SET_MOVE, e.uuid(), m.id()))
                        .bounds(mx, y, mw - 2, 16).build());
                mx += mw;
            }
            y += 26;
        }
        if (ClientParty.out().isEmpty()) { label(left, y, w, Component.literal("Nothing out. Send one out from your orbs below.").withStyle(ChatFormatting.GRAY)); y += 20; }

        // ---- orbs in the bag ----
        y += 2;
        List<Orb> orbs = orbs();
        Comparator<Orb> cmp = switch (sort) {
            case 1 -> Comparator.comparingInt(Orb::level).reversed();
            case 2 -> Comparator.comparing(o -> { Species s = Species.byId(o.species()); return s == null ? o.species() : s.displayName(); });
            case 3 -> Comparator.comparingDouble(Orb::hp);
            case 4 -> Comparator.comparingInt((Orb o) -> { Species s = Species.byId(o.species()); return s == null ? 0 : s.rarity().ordinal(); }).reversed();
            default -> Comparator.comparingInt(Orb::slot);
        };
        orbs.sort(cmp);
        label(left, y + 2, 220, Component.literal("Sealed Orbs in your bag (" + orbs.size() + ")").withStyle(ChatFormatting.BOLD));
        addRenderableWidget(Button.builder(Component.literal("Sort: " + SORTS[sort]), b -> { sort = (sort + 1) % SORTS.length; page = 0; rebuildWidgets(); }).bounds(left + w - 110, y - 2, 110, 16).build());
        y += 18;
        int pages = Math.max(1, (orbs.size() + ORBS_PER_PAGE - 1) / ORBS_PER_PAGE);
        page = Math.max(0, Math.min(page, pages - 1));
        boolean full = !PartyRules.canSendOut(ClientParty.out().size());
        for (int i = page * ORBS_PER_PAGE; i < Math.min(orbs.size(), (page + 1) * ORBS_PER_PAGE); i++) {
            Orb o = orbs.get(i);
            Species sp = Species.byId(o.species());
            Component name = sp == null ? Component.literal(o.species()) : nameTag(sp, o.level(), o.shiny());
            label(left, y + 3, w - 110, name);
            Button go = Button.builder(Component.literal("Send out"), b -> send(PartyActionPayload.SEND_OUT, Integer.toString(o.slot()), "")).bounds(left + w - 100, y, 100, 16).build();
            go.active = !full;
            addRenderableWidget(go);
            y += 19;
        }
        if (orbs.isEmpty()) { label(left, y, w, Component.literal("No Sealed Orbs. Catch something!").withStyle(ChatFormatting.GRAY)); y += 14; }
        if (pages > 1) {
            Button prev = Button.builder(Component.literal("<"), b -> { page--; rebuildWidgets(); }).bounds(left, y + 2, 40, 16).build();
            Button next = Button.builder(Component.literal(">"), b -> { page++; rebuildWidgets(); }).bounds(left + w - 40, y + 2, 40, 16).build();
            prev.active = page > 0; next.active = page < pages - 1;
            addRenderableWidget(prev); addRenderableWidget(next);
            label(cx - 30, y + 5, 60, (page + 1) + " / " + pages);
        }
    }
}
