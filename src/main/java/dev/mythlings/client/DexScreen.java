package dev.mythlings.client;

import dev.mythlings.core.Dex;
import dev.mythlings.core.MythType;
import dev.mythlings.core.Rarity;
import dev.mythlings.core.Species;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * Journal screen. Overview: overall percentage and one button per type with its percentage and shiny count. Type page: every species of the type,
 * unseen ones as a dark silhouette block with "???" and a habitat hint, caught ones with name, rarity and a gold star when you own the shiny.
 * Real sprite silhouettes need a render override (GUI draw API could not be checked offline), so the silhouette here is a coloured block glyph.
 * Built from stock widgets only. Rules/data: core.Dex (DexTest). UNCOMPILED against Minecraft 26.2.
 */
public class DexScreen extends Screen {
    private static final int PER_PAGE = 8;
    private MythType type;   // null = overview
    private int page;
    private boolean hall, guide, missingOnly;   // Mythic Hall page

    public DexScreen() { super(Component.literal("Listener's Journal")); }
    public void refresh() { rebuildWidgets(); }

    private void label(int x, int y, int w, Component text) { addRenderableWidget(new StringWidget(x, y, w, 12, text, this.font)); }
    private static String cap(String s) { return s.charAt(0) + s.substring(1).toLowerCase(); }
    private static ChatFormatting rarityColour(Rarity r) {
        return switch (r) { case COMMON -> ChatFormatting.GRAY; case UNCOMMON -> ChatFormatting.GREEN; case RARE -> ChatFormatting.AQUA; case EPIC -> ChatFormatting.LIGHT_PURPLE; case LEGENDARY -> ChatFormatting.GOLD; case MYTHIC -> ChatFormatting.RED; };
    }

    @Override
    protected void init() {
        int cx = this.width / 2, w = 340, left = Math.max(10, cx - w / 2), y = 10;
        var caught = ClientDex.caught();
        var shiny = ClientDex.shiny();
        label(left, y, w, Component.literal("Listener's Journal").withStyle(ChatFormatting.BOLD).append(
                Component.literal("   " + caught.size() + "/" + Species.all().size() + " (" + Dex.overallPercent(caught) + "%)   shinies: " + shiny.size()).withStyle(ChatFormatting.GRAY)));
        y += 18;
        if (guide) {
            String[] g = {
                "Bond: feed Bond Treats to your own Mythling. Trusted unlocks breeding, Devoted unlocks riding moves, Soulbound is the top.",
                "Stay: sneak + right-click your Mythling with a stick. Repeat to make it follow. The whistle (H) also calls it back.",
                "Den: craft a Mythling Den (8 planks around a hay bale). A Mythling told to stay within 3 blocks of it gathers goods of its type.",
                "Battles: with a Mythling out, sneak + attack a wild one to challenge it. Nothing starts by itself.",
                "Breeding: give a Breeding Treat to two same-species Mythlings of yours (Trusted bond, healthy, within 10 blocks). An egg hatches.",
                "Children mix both parents' stats, can mutate upward, and are more often shiny if a parent is. Legendaries and Mythics do not breed.",
                "Sleeping in a bed heals every Mythling of yours nearby. Owned Mythlings ignore fall damage.",
                "Better treats: Feast (+180 bond, half heal) and Mythic (+450 bond, full heal, 20 s wait).",
                "Mythics are woken with Relics at shrines. Mega Cores and MAX Crystals drop from Mythic fights."};
            for (String line : g) { label(left, y, w, Component.literal(line).withStyle(ChatFormatting.GRAY)); y += 14; }
            addRenderableWidget(Button.builder(Component.literal("Back"), b -> { guide = false; rebuildWidgets(); }).bounds(cx - 40, y + 6, 80, 16).build());
            return;
        }
        if (hall) {
            String[][] lore = {
                {"drakon", "Wyrm of the ember sky. Its wings fan the air into firestorms; mounted, it is the fastest flier alive."},
                {"nerox", "Tide leviathan of the deep trenches. Crushes ships and armour alike; carries riders through any ocean."},
                {"vorthrax", "Colossal shade-beast of the void. Too vast to ride, it ends the stoutest fortress in a breath."},
                {"amaterasu", "Nine-tailed dawn goddess. Her light mends allies and her eclipse flare scorches the sky."},
                {"eclydrax", "Void dragon, alien machine, cosmic serpent. Four eyes, a skull that sweeps back like a blade, and a tail that cuts the sky open at the end of it."},
                {"cheroxa", "Six legs, two heads, three eyes. The second head grew out of the first and has opinions. It glows in the dark and so does everything it bites."}};
            for (String[] l : lore) {
                Species sp = Species.byId(l[0]); if (sp == null) continue;
                boolean got = caught.contains(sp.id());
                label(left, y, w, Component.literal(sp.displayName() + "  " + cap(sp.type().name()) + "  HP " + sp.hp() + "  ATK " + sp.attack() + "  DEF " + sp.defense() + "  SPD " + sp.speed()
                        + (got ? "  \u2713 caught" : "")).withStyle(ChatFormatting.GOLD));
                label(left, y + 12, w, Component.literal(l[1]).withStyle(ChatFormatting.GRAY));
                label(left, y + 24, w, Component.literal("Forms: Mega (mega_core)  MAX (max_crystal)   Relic: " + l[0] + "_relic").withStyle(ChatFormatting.DARK_AQUA));
                y += 42;
            }
            addRenderableWidget(Button.builder(Component.literal("Back"), b -> { hall = false; rebuildWidgets(); }).bounds(cx - 40, y + 6, 80, 16).build());
            return;
        }
        if (type == null) {
            addRenderableWidget(Button.builder(Component.literal("\u2726 Mythic Hall"), b -> { hall = true; rebuildWidgets(); }).bounds(left, y, w, 16).build());
            y += 18;
            addRenderableWidget(Button.builder(Component.literal("Care Guide: bond, stay, dens, breeding"), b -> { guide = true; rebuildWidgets(); }).bounds(left, y, w, 16).build());
            y += 18;
            for (Dex.TypeProgress tp : Dex.byType(caught, shiny)) {
                MythType t = tp.type();
                addRenderableWidget(Button.builder(Component.literal(cap(t.name()) + "   " + tp.caught() + "/" + tp.total() + "  " + tp.percent() + "%  " + Dex.bar(tp.percent(), 10)
                        + (tp.shinies() > 0 ? "  ✦" + tp.shinies() : "")), b -> { type = t; page = 0; rebuildWidgets(); }).bounds(left, y, w, 16).build());
                y += 18;
            }
            addRenderableWidget(Button.builder(Component.literal("Close"), b -> onClose()).bounds(cx - 40, y + 6, 80, 16).build());
            return;
        }
        List<Species> list = new ArrayList<>();
        for (Species s : Species.all()) if (s.type() == type && !(missingOnly && caught.contains(s.id()))) list.add(s);
        int pages = Math.max(1, (list.size() + PER_PAGE - 1) / PER_PAGE);
        page = Math.max(0, Math.min(page, pages - 1));
        long c = list.stream().filter(s -> caught.contains(s.id())).count();
        label(left, y, w, Component.literal(cap(type.name()) + "  " + c + "/" + list.size() + "  " + Dex.bar((int) (100 * c / Math.max(1, list.size())), 20)).withStyle(ChatFormatting.GOLD));
        y += 16;
        for (int i = page * PER_PAGE; i < Math.min(list.size(), (page + 1) * PER_PAGE); i++) {
            Dex.Entry e = Dex.entry(list.get(i), caught, shiny);
            Species s = list.get(i);
            if (e.silhouette()) {
                label(left, y, w, Component.literal("███  ??? ").withStyle(ChatFormatting.DARK_GRAY).append(Component.literal(e.hint()).withStyle(ChatFormatting.GRAY)));
            } else {
                label(left, y, w, Component.literal("✓ " + e.name()).withStyle(rarityColour(s.rarity()))
                        .append(Component.literal(e.shiny() ? " ✦ shiny caught" : "").withStyle(ChatFormatting.YELLOW))
                        .append(Component.literal("   " + cap(s.rarity().name()) + "   " + e.hint()).withStyle(ChatFormatting.GRAY)));
            }
            y += 14;
        }
        Button prev = Button.builder(Component.literal("<"), b -> { page--; rebuildWidgets(); }).bounds(left, y + 4, 40, 16).build();
        Button next = Button.builder(Component.literal(">"), b -> { page++; rebuildWidgets(); }).bounds(left + w - 40, y + 4, 40, 16).build();
        prev.active = page > 0; next.active = page < pages - 1;
        addRenderableWidget(prev); addRenderableWidget(next);
        label(cx - 30, y + 7, 60, Component.literal((page + 1) + " / " + pages));
        addRenderableWidget(Button.builder(Component.literal(missingOnly ? "Showing: missing only" : "Showing: all"), b -> { missingOnly = !missingOnly; page = 0; rebuildWidgets(); }).bounds(left, y + 26, 140, 16).build());
        addRenderableWidget(Button.builder(Component.literal("Back"), b -> { type = null; rebuildWidgets(); }).bounds(cx - 40, y + 26, 80, 16).build());
    }
}
