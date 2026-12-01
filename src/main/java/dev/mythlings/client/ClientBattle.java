package dev.mythlings.client;

import dev.mythlings.core.TeamView;
import dev.mythlings.net.BattleStatePayload;
import net.minecraft.client.Minecraft;

/** Client copy of the current turn-based battle, pushed by the server. Opens/refreshes the battle screen. UNCOMPILED. */
public final class ClientBattle {
    private ClientBattle() {}
    private static TeamView view;

    public static TeamView view() { return view; }
    public static void clear() { view = null; }
    /** After the player picks, show the buttons as waiting until the server's next packet arrives. */
    public static void receiveLocalWait() {
        if (view != null) view = new TeamView(TeamView.ANIMATING, view.round(), view.turnSlot(), view.field(), view.foe(), view.moves(), view.bench(), view.orbs(), view.message(), view.outcome());
    }

    public static void receive(BattleStatePayload p) {
        TeamView v;
        try { v = TeamView.decode(p.data()); } catch (RuntimeException e) { return; }   // a malformed packet must never crash the client
        view = v;
        Minecraft mc = Minecraft.getInstance();
        if (mc.gui.screen() instanceof BattleScreen s) s.refresh();
        else if (v.phase() != TeamView.END) mc.gui.setScreen(new BattleScreen());
    }
}
