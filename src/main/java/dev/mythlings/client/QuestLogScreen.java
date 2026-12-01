package dev.mythlings.client;

import dev.mythlings.net.KeyActionPayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/**
 * The quest log screen: daily quests with Claim buttons, the next town quests with progress, and the trainer's challenge. Built only from stock
 * widgets (like PartyScreen) so it overrides no render method. Rows come from QuestServer.sendLog. UNCOMPILED against Minecraft 26.2.
 */
public class QuestLogScreen extends Screen {
    public QuestLogScreen() { super(Component.literal("Quest Log")); }
    public void refresh() { rebuildWidgets(); }

    private void label(int x, int y, int w, Component text) { addRenderableWidget(new StringWidget(x, y, w, 12, text, this.font)); }
    private static String bar(int have, int need) {
        int n = need <= 0 ? 0 : Math.min(10, Math.round(10f * have / need));
        return "[" + "|".repeat(n) + "-".repeat(10 - n) + "] " + have + "/" + need;
    }

    @Override
    protected void init() {
        int cx = this.width / 2, w = 340, left = Math.max(10, cx - w / 2), y = 10;
        label(left, y, w, Component.literal("Quest Log").withStyle(ChatFormatting.BOLD));
        y += 14;
        boolean wroteDaily = false, wroteTown = false, wroteTrainer = false;
        for (String row : ClientQuestLog.rows()) {
            String[] f = row.split("\\|", -1);
            switch (f[0]) {
                case "H" -> { label(left, y, w, Component.literal(f[1]).withStyle(ChatFormatting.DARK_AQUA)); y += 16; }
                case "D" -> {   // D|index|title|text|have|need|claimed|reward
                    if (!wroteDaily) { label(left, y, w, Component.literal("Daily quests (new ones at dawn)").withStyle(ChatFormatting.GOLD)); y += 14; wroteDaily = true; }
                    int idx = Integer.parseInt(f[1]), have = Integer.parseInt(f[4]), need = Integer.parseInt(f[5]);
                    boolean claimed = f[6].equals("1");
                    label(left, y, w - 100, Component.literal(f[2]).withStyle(claimed ? ChatFormatting.DARK_GRAY : ChatFormatting.YELLOW)
                            .append(Component.literal("  " + f[3]).withStyle(ChatFormatting.GRAY)));
                    y += 12;
                    label(left, y + 3, w - 100, Component.literal(bar(have, need) + "   Reward: " + f[7]).withStyle(claimed ? ChatFormatting.DARK_GRAY : ChatFormatting.GREEN));
                    Button claim = Button.builder(Component.literal(claimed ? "Claimed" : "Claim"), b -> ClientPlayNetworking.send(new KeyActionPayload(KeyActionPayload.CLAIM_DAILY, idx)))
                            .bounds(left + w - 90, y - 2, 90, 16).build();
                    claim.active = !claimed && have >= need;
                    addRenderableWidget(claim);
                    y += 22;
                }
                case "T" -> {   // T|title|text|have|need|ready
                    if (!wroteTown) { y += 4; label(left, y, w, Component.literal("Town quests (hand in at the Quest Master)").withStyle(ChatFormatting.GOLD)); y += 14; wroteTown = true; }
                    boolean ready = f[5].equals("1");
                    label(left, y, w, Component.literal(f[1] + "  " + bar(Integer.parseInt(f[3]), Integer.parseInt(f[4]))).withStyle(ready ? ChatFormatting.GREEN : ChatFormatting.YELLOW)
                            .append(Component.literal(ready ? "   READY to hand in" : "").withStyle(ChatFormatting.GREEN)));
                    y += 12;
                    label(left + 8, y, w - 8, Component.literal(f[2]).withStyle(ChatFormatting.GRAY));
                    y += 14;
                }
                case "C" -> {   // C|title|text|have|need|state
                    if (!wroteTrainer) { y += 4; label(left, y, w, Component.literal("Trainer's challenge").withStyle(ChatFormatting.GOLD)); y += 14; wroteTrainer = true; }
                    boolean ready = f[5].equals("ready");
                    label(left, y, w, Component.literal(f[1] + (f[5].equals("available") ? "" : "  " + bar(Integer.parseInt(f[3]), Integer.parseInt(f[4])))).withStyle(ready ? ChatFormatting.GREEN : ChatFormatting.YELLOW));
                    y += 12;
                    label(left + 8, y, w - 8, Component.literal(f[2] + (ready ? " Return to the trainer for your reward." : "")).withStyle(ChatFormatting.GRAY));
                    y += 14;
                }
                default -> { }
            }
        }
        if (ClientQuestLog.rows().isEmpty()) label(left, y, w, Component.literal("Loading...").withStyle(ChatFormatting.GRAY));
        addRenderableWidget(Button.builder(Component.literal("Close"), b -> onClose()).bounds(cx - 40, Math.min(this.height - 24, y + 8), 80, 16).build());
    }
}
