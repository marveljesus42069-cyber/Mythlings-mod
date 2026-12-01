package dev.mythlings.client;

import dev.mythlings.net.DexPayload;
import net.minecraft.client.Minecraft;

import java.util.HashSet;
import java.util.Set;

/** Client copy of the journal data (caught and shiny species); opens or refreshes the journal screen. UNCOMPILED. */
public final class ClientDex {
    private ClientDex() {}
    private static Set<String> caught = new HashSet<>(), shiny = new HashSet<>();
    public static Set<String> caught() { return caught; }
    public static Set<String> shiny() { return shiny; }
    public static void clear() { caught = new HashSet<>(); shiny = new HashSet<>(); }

    public static void receive(DexPayload p) {
        caught = new HashSet<>(p.caught()); shiny = new HashSet<>(p.shiny());
        Minecraft mc = Minecraft.getInstance();
        if (p.open() && !(mc.gui.screen() instanceof DexScreen)) mc.gui.setScreen(new DexScreen());
        else if (mc.gui.screen() instanceof DexScreen s) s.refresh();
    }
}
