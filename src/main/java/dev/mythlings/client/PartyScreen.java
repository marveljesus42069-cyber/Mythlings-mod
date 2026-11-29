package dev.mythlings.client;

import dev.mythlings.core.Ability;
import dev.mythlings.core.PartyRules;
import dev.mythlings.core.Species;
import dev.mythlings.item.SealedOrbItem;
import dev.mythlings.net.PartyActionPayload;
import dev.mythlings.net.PartyStatePayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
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
import java.util.List;

/**
 * The party screen (/party). Top: the (max 2) Mythlings that are out, each with HP, a Recall button and one button per move (plus Auto).
 * Bottom: every Sealed Orb in your bag with a Send out button (greyed when 2 are already out). Built only from stock widgets
 * (Button, StringWidget) so it does not override any render method. UNCOMPILED against Minecraft 26.2.
 */
public class PartyScreen extends Screen {
    private static final int ORBS_PER_PAGE = 6;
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
            if (!(st.getItem() instanceof SealedOrbItem)) continue;
            CustomData data = st.get(DataComponents.CUSTOM_DATA);
            if (data == null) continue;
            CompoundTag t = data.copyTag();
            list.add(new Orb(i, t.getStringOr("Species", ""), t.getIntOr("Level", 1), t.getBooleanOr("Shiny", false), t.getFloatOr("Health", 0f)));
        }
        return list;
    }

    private void label(int x, int y, int w, String text) { addRenderableWidget(new StringWidget(x, y, w, 12, Component.literal(text), this.font)); }

    private void send(int action, String a, String b) { ClientPlayNetworking.send(new PartyActionPayload(action, a, b)); }

    @Override
    protected void init() {
        int cx = this.width / 2, left = Math.max(10, cx - 150), w = 300, y = 12;
        label(left, y, w, "Your Mythlings  -  out: " + ClientParty.out().size() + "/" + PartyRules.MAX_OUT); y += 16;

        // ---- the ones that are out ----
        for (PartyStatePayload.Entry e : ClientParty.out()) {
            Species sp = Species.byId(e.species());
            if (sp == null) continue;
            label(left, y, 190, sp.displayName() + "  Lv." + e.level() + "   HP " + Math.round(e.hp()) + "/" + Math.round(e.maxHp()));
            addRenderableWidget(Button.builder(Component.literal("Recall"), b -> send(PartyActionPayload.RECALL, e.uuid(), "")).bounds(left + 200, y - 3, 100, 16).build());
            y += 18;
            List<Ability> moves = sp.abilities();
            int bx = left, bw = w / Math.max(1, moves.size() + 1);
            String cur = e.move();
            addRenderableWidget(Button.builder(Component.literal((cur.isEmpty() ? "> " : "") + "Auto"), b -> send(PartyActionPayload.SET_MOVE, e.uuid(), "")).bounds(bx, y, bw - 2, 16).build());
            bx += bw;
            for (Ability m : moves) {
                if (m == null) continue;
                addRenderableWidget(Button.builder(Component.literal((m.id().equals(cur) ? "> " : "") + m.name()), bb -> send(PartyActionPayload.SET_MOVE, e.uuid(), m.id()))
                        .bounds(bx, y, bw - 2, 16).build());
                bx += bw;
            }
            y += 24;
        }
        if (ClientParty.out().isEmpty()) { label(left, y, w, "Nothing out. Send one out from your orbs below."); y += 20; }

        // ---- orbs in the bag ----
        y += 4;
        List<Orb> orbs = orbs();
        label(left, y, w, "Sealed Orbs in your bag (" + orbs.size() + ")"); y += 16;
        int pages = Math.max(1, (orbs.size() + ORBS_PER_PAGE - 1) / ORBS_PER_PAGE);
        page = Math.max(0, Math.min(page, pages - 1));
        boolean full = !PartyRules.canSendOut(ClientParty.out().size());
        for (int i = page * ORBS_PER_PAGE; i < Math.min(orbs.size(), (page + 1) * ORBS_PER_PAGE); i++) {
            Orb o = orbs.get(i);
            Species sp = Species.byId(o.species());
            String name = sp == null ? o.species() : sp.displayName();
            label(left, y, 190, name + (o.shiny() ? " *" : "") + "  Lv." + o.level());
            Button go = Button.builder(Component.literal("Send out"), b -> send(PartyActionPayload.SEND_OUT, Integer.toString(o.slot()), "")).bounds(left + 200, y - 3, 100, 16).build();
            go.active = !full;
            addRenderableWidget(go);
            y += 18;
        }
        if (pages > 1) {
            Button prev = Button.builder(Component.literal("<"), b -> { page--; rebuildWidgets(); }).bounds(left, y + 2, 40, 16).build();
            Button next = Button.builder(Component.literal(">"), b -> { page++; rebuildWidgets(); }).bounds(left + w - 40, y + 2, 40, 16).build();
            prev.active = page > 0; next.active = page < pages - 1;
            addRenderableWidget(prev); addRenderableWidget(next);
            label(cx - 30, y + 5, 60, (page + 1) + " / " + pages);
        }
    }
}
