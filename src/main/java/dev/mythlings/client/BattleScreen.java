package dev.mythlings.client;

import dev.mythlings.core.OrbTier;
import dev.mythlings.core.TeamBattle;
import dev.mythlings.core.TeamView;
import dev.mythlings.net.BattleActionPayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.List;
import java.util.Locale;

/**
 * Turn-based battle screen: the wild Mythling, your one or two Mythlings with HP bars (text), the last thing that happened, and the choices
 * for the Mythling whose turn it is: its moves, Run, Switch (pick a Mythling from your orbs) and Catch (pick an orb to throw).
 * Buttons are only enabled on the CHOOSE phase. Built only from stock widgets (Button, StringWidget), like PartyScreen. UNCOMPILED against 26.2.
 */
public class BattleScreen extends Screen {
    private static final int MAIN = 0, SWITCH = 1, CATCH = 2;
    private int closeIn = -1, mode = MAIN, lastTurnKey = -1;

    public BattleScreen() { super(Component.literal("Battle")); }

    public void refresh() {
        TeamView v = ClientBattle.view();
        int key = v == null ? -1 : v.round() * 4 + v.turnSlot();
        if (v == null || v.phase() != TeamView.CHOOSE || key != lastTurnKey) mode = MAIN;   // a new question always starts at the move list
        lastTurnKey = key;
        rebuildWidgets();
    }
    @Override public boolean isPauseScreen() { return false; }
    @Override public boolean shouldCloseOnEsc() { return false; }   // Esc must not abandon a fight; Run does

    private static String bar(int hp, int max) {
        int cells = 20, fill = max <= 0 ? 0 : (int) Math.round(cells * (double) hp / max);
        return "[" + "|".repeat(Math.max(0, fill)) + ".".repeat(Math.max(0, cells - fill)) + "] " + hp + "/" + max;
    }
    private static String pretty(String s) { return s.charAt(0) + s.substring(1).toLowerCase(Locale.ROOT); }
    private void label(int x, int y, int w, String text) { addRenderableWidget(new StringWidget(x, y, w, 12, Component.literal(text), this.font)); }
    private Button button(String text, int x, int y, int w, boolean active, Runnable r) {
        Button b = Button.builder(Component.literal(text), bb -> r.run()).bounds(x, y, w, 20).build();
        b.active = active; addRenderableWidget(b); return b;
    }

    @Override
    protected void init() {
        TeamView v = ClientBattle.view();
        if (v == null) { onClose(); return; }
        int w = Math.min(this.width - 20, 300), left = (this.width - w) / 2, y = Math.max(4, this.height / 2 - 112);
        TeamView.Side foe = v.foe();
        label(left, y, w, "Wild  " + foe.name() + "  Lv " + foe.level() + "  (" + pretty(foe.type()) + ")" + (foe.status().isEmpty() ? "" : "  " + foe.status()));
        label(left, y + 12, w, bar(foe.hp(), foe.maxHp()));
        y += 30;
        for (int i = 0; i < v.field().size(); i++) {
            TeamView.Side s = v.field().get(i);
            if (s.empty()) continue;
            boolean turn = v.phase() == TeamView.CHOOSE && i == v.turnSlot();
            label(left, y, w, (turn ? "> " : "   ") + s.name() + "  Lv " + s.level() + "  (" + pretty(s.type()) + ")" + (s.hp() <= 0 ? "  FAINTED" : "") + (s.status().isEmpty() ? "" : "  " + s.status()));
            label(left, y + 12, w, "   " + bar(s.hp(), s.maxHp()));
            y += 26;
        }
        label(left, y + 2, w, v.message());
        y += 20;
        boolean choose = v.phase() == TeamView.CHOOSE;
        int bw = (w - 4) / 2;
        if (mode == SWITCH) {
            List<TeamView.Side> bench = v.bench();
            for (int k = 0; k < bench.size() && k < TeamBattle.MAX_BENCH; k++) {
                TeamView.Side s = bench.get(k); int idx = k;
                button(s.name() + " Lv " + s.level() + "  " + s.hp() + "/" + s.maxHp(), left + (k % 2) * (bw + 4), y + (k / 2) * 22, bw, choose && s.alive(), () -> pick(TeamBattle.switchChoice(idx)));
            }
            if (bench.isEmpty()) label(left, y, w, "No other Mythlings in your orbs.");
            button("Back", left, y + 70, w, true, () -> { mode = MAIN; rebuildWidgets(); });
        } else if (mode == CATCH) {
            int n = 0;
            OrbTier[] tiers = OrbTier.values();
            for (int t = 0; t < tiers.length && t < v.orbs().length; t++) {
                if (v.orbs()[t] <= 0) continue; int tier = t;
                button(pretty(tiers[t].name()) + " Orb  x" + v.orbs()[t], left + (n % 2) * (bw + 4), y + (n / 2) * 22, bw, choose, () -> pick(TeamBattle.catchChoice(tier)));
                n++;
            }
            if (n == 0) label(left, y, w, "You have no orbs to throw.");
            button("Back", left, y + 70, w, true, () -> { mode = MAIN; rebuildWidgets(); });
        } else {
            List<TeamView.Move> moves = v.moves();
            for (int i = 0; i < moves.size() && i < 6; i++) {
                TeamView.Move m = moves.get(i); int idx = i;
                String cd = m.cooldownLeft() > 0 ? "  (" + m.cooldownLeft() + ")" : "";
                button((i + 1) + ". " + m.name() + "  " + pretty(m.type()) + (m.power() > 0 ? " " + m.power() : "") + cd, left + (i % 2) * (bw + 4), y + (i / 2) * 22, bw, choose && m.ready(), () -> pick(idx));
            }
            int rows = (Math.min(moves.size(), 6) + 1) / 2;
            int ay = y + Math.max(1, rows) * 22 + 2, tw = (w - 8) / 3;
            boolean stuck = choose && !moves.isEmpty() && moves.stream().noneMatch(TeamView.Move::ready);
            boolean hasBench = v.bench().stream().anyMatch(TeamView.Side::alive);
            boolean hasOrbs = false; for (int c : v.orbs()) if (c > 0) hasOrbs = true;
            button(stuck ? "Struggle" : "Run", left, ay, tw, choose, () -> pick(stuck ? 0 : TeamBattle.RUN));
            button("Switch", left + tw + 4, ay, tw, choose && hasBench, () -> { mode = SWITCH; rebuildWidgets(); });
            button("Catch", left + 2 * (tw + 4), ay, tw, choose && hasOrbs, () -> { mode = CATCH; rebuildWidgets(); });
            if (stuck) button("Run", left, ay + 22, w, true, () -> pick(TeamBattle.RUN));
        }
        if (v.phase() == TeamView.END) closeIn = 50;       // read the result for ~2.5 s, then close
    }

    private void pick(int choice) {
        TeamView v = ClientBattle.view();
        if (v == null || v.phase() != TeamView.CHOOSE) return;
        ClientPlayNetworking.send(new BattleActionPayload(choice));
        // grey everything out until the server answers (the next question or the animating phase)
        ClientBattle.receiveLocalWait();
        mode = MAIN;
        rebuildWidgets();
    }

    @Override
    public void tick() {
        super.tick();
        TeamView v = ClientBattle.view();
        if (v != null && v.phase() == TeamView.END) { if (closeIn < 0) closeIn = 50; if (--closeIn <= 0) { ClientBattle.clear(); onClose(); } }
    }
}
