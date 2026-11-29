package dev.mythlings.client;

import dev.mythlings.net.PartyStatePayload;
import net.minecraft.client.Minecraft;

import java.util.List;

/** Client copy of "who is out right now", pushed by the server. Opens/refreshes the party screen. UNCOMPILED. */
public final class ClientParty {
    private ClientParty() {}
    private static List<PartyStatePayload.Entry> out = List.of();

    public static List<PartyStatePayload.Entry> out() { return out; }
    public static void clear() { out = List.of(); }

    public static void receive(PartyStatePayload p) {
        out = p.out();
        Minecraft mc = Minecraft.getInstance();
        if (p.open() && !(mc.gui.screen() instanceof PartyScreen)) mc.gui.setScreen(new PartyScreen());
        else if (mc.gui.screen() instanceof PartyScreen s) s.refresh();
    }
}
