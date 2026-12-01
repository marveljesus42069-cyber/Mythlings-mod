package dev.mythlings.client;

import dev.mythlings.net.QuestLogPayload;
import net.minecraft.client.Minecraft;

import java.util.List;

/** Client copy of the quest log rows pushed by the server; opens or refreshes the screen. UNCOMPILED. */
public final class ClientQuestLog {
    private ClientQuestLog() {}
    private static List<String> rows = List.of();
    public static List<String> rows() { return rows; }
    public static void clear() { rows = List.of(); }

    public static void receive(QuestLogPayload p) {
        rows = p.rows();
        Minecraft mc = Minecraft.getInstance();
        if (p.open() && !(mc.gui.screen() instanceof QuestLogScreen)) mc.gui.setScreen(new QuestLogScreen());
        else if (mc.gui.screen() instanceof QuestLogScreen s) s.refresh();
    }
}
