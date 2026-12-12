package dev.mythlings.client;

import net.minecraft.client.Minecraft;
import dev.mythlings.core.BattleMoves;
import dev.mythlings.core.OrbTier;
import dev.mythlings.core.TeamBattle;
import dev.mythlings.core.TeamView;
import dev.mythlings.net.BattleActionPayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Random;

/**
 * Turn-based battle screen, fully drawn: an arena with the wild Mythling's card on top and your Mythlings' cards below, smoothly draining
 * gradient HP bars, status chips, a message box, type-coloured move cards (5 regular moves + a gold ULTRA that charges for a few rounds),
 * and type-themed particle bursts (fire embers, ice shards, lightning, leaves, wind streaks...) on every hit and heal. Ultras add a screen
 * flash and shake. Choices are stock Buttons (reliable input); everything else is drawn with GuiGraphicsExtractor.
 */
public class BattleScreen extends Screen {
    private static final int MAIN = 0, SWITCH = 1, CATCH = 2;
    private int closeIn = -1, mode = MAIN, lastTurnKey = -1;

    private static final class Spark { float x, y, vx, vy, g; int life, max, color, size; boolean line; }
    private final List<Spark> sparks = new ArrayList<>();
    private final Random rnd = new Random();
    private final float[] shown = new float[3];          // displayed HP fraction: [0] foe, [1..2] your field slots
    private final int[] lastHp = {-1, -1, -1};
    private int flash = 0, shake = 0, age = 0;
    private int px, py, pw;                              // panel
    private int foeY, mineY, mineH = 34;
    private String lastMessage = "";

    private static net.minecraft.client.CameraType savedCamera;      // the player's own camera, restored when the battle screen goes away
    @Override public void removed() {
        BattleCamera.stop();
        if (savedCamera != null) { Minecraft.getInstance().options.setCameraType(savedCamera); savedCamera = null; }
        super.removed();
    }

    public BattleScreen() { super(Component.literal("Battle")); }

    /** ARGB colour of a type. */
    static int color(String type) {
        return switch (type) {
            case "FLAME" -> 0xFFFF7A2A; case "TIDE" -> 0xFF3AA0FF; case "GROVE" -> 0xFF4CD964; case "SPARK" -> 0xFFFFE23A; case "FROST" -> 0xFF9FE8FF;
            case "GALE" -> 0xFFB8E8D8; case "STONE" -> 0xFFB09A78; case "VENOM" -> 0xFFB04CFF; case "SHADE" -> 0xFF7A5AA8; case "RADIANT" -> 0xFFFFD86A;
            case "GEAR" -> 0xFF9AA8B8; default -> 0xFFD0D0D8;
        };
    }
    private static int rgb(int argb) { return argb & 0xFFFFFF; }
    private static int fade(int argb, int alpha) { return (Math.max(0, Math.min(255, alpha)) << 24) | (argb & 0xFFFFFF); }
    private static String pretty(String s) { return s.charAt(0) + s.substring(1).toLowerCase(Locale.ROOT); }

    // ------------------------------------------------------------------------------------------------------------------ state changes
    public void refresh() {
        TeamView v = ClientBattle.view();
        int key = v == null ? -1 : v.round() * 4 + v.turnSlot();
        if (v == null || v.phase() != TeamView.CHOOSE || key != lastTurnKey) mode = MAIN;   // a new question always starts at the move list
        lastTurnKey = key;
        if (v != null) react(v);
        rebuildWidgets();
    }

    /** Compares the new view to the previous one and fires particles where HP changed. */
    private void react(TeamView v) {
        int[] now = new int[3];
        now[0] = v.foe().hp();
        for (int i = 0; i < 2; i++) now[i + 1] = i < v.field().size() ? v.field().get(i).hp() : -1;
        String myType = v.field().isEmpty() ? "NORMAL" : v.field().get(Math.min(v.turnSlot(), v.field().size() - 1)).type();
        boolean ultra = BattleMoves.isUltraText(v.message()) && !v.message().equals(lastMessage);
        for (int i = 0; i < 3; i++) {
            if (lastHp[i] >= 0 && now[i] >= 0 && now[i] != lastHp[i]) {
                int[] c = center(i, v);
                if (now[i] < lastHp[i]) {
                    int dmg = lastHp[i] - now[i]; int max = i == 0 ? v.foe().maxHp() : v.field().get(i - 1).maxHp();
                    String t = i == 0 ? myType : v.foe().type();
                    int n = 18 + Math.min(60, (int) (160.0 * dmg / Math.max(1, max)));
                    burst(t, c[0], c[1], ultra ? n * 3 : n, ultra);
                } else heal(c[0], c[1]);
            }
            lastHp[i] = now[i];
        }
        if (ultra) { flash = 16; shake = 14; }
        if (v.message() != null && !v.message().isEmpty() && !v.message().equals(lastMessage)) { log.add(v.message()); while (log.size() > 40) log.remove(0); }
        lastMessage = v.message();
    }
    private final java.util.List<String> log = new java.util.ArrayList<>();
    /** Battle log: the last lines of what happened, drawn in the left margin when there is room. */
    private void drawLog(GuiGraphicsExtractor g) {
        int w = Math.min(170, (this.width - 330) / 2);
        if (w < 90) return;
        int n = Math.min(log.size(), 12), y0 = 8;
        g.fill(4, y0 - 3, 4 + w, y0 + 11 * 12 + 4, 0x90000008);
        g.text(this.font, "BATTLE LOG", 8, y0, 0xFFFFD866);
        for (int i = 0; i < n; i++) {
            String t = log.get(log.size() - n + i);
            while (this.font.width(t) > w - 8 && t.length() > 4) t = t.substring(0, t.length() - 4) + "..";
            g.text(this.font, t, 8, y0 + 11 + i * 11, i == n - 1 ? 0xFFFFFFFF : 0xFF9A9AB4);
        }
    }

    private int[] center(int slot, TeamView v) {
        if (slot == 0) return new int[]{px + pw - 60, foeY + 20};
        return new int[]{px + 60, mineY + (slot - 1) * mineH + 16};
    }

    private void add(float x, float y, float vx, float vy, int life, int color, int size, boolean line, float g) {
        if (sparks.size() > 900) return;
        Spark s = new Spark(); s.x = x; s.y = y; s.vx = vx; s.vy = vy; s.life = s.max = life; s.color = color; s.size = size; s.line = line; s.g = g; sparks.add(s);
    }

    private void heal(float x, float y) {
        for (int i = 0; i < 24; i++) add(x + (rnd.nextFloat() - .5f) * 80, y + 10 + rnd.nextFloat() * 10, 0, -0.5f - rnd.nextFloat(), 30 + rnd.nextInt(20), i % 2 == 0 ? 0xFF6CFF9A : 0xFFE8FFF0, 2, false, 0);
    }

    /** Type-themed burst around (x, y). */
    private void burst(String type, float x, float y, int n, boolean big) {
        int col = color(type), alt = 0xFFFFFFFF;
        for (int i = 0; i < n; i++) {
            float a = rnd.nextFloat() * 6.2832f, sp = 0.6f + rnd.nextFloat() * (big ? 4.2f : 2.6f);
            float vx = (float) Math.cos(a) * sp, vy = (float) Math.sin(a) * sp; int life = 18 + rnd.nextInt(big ? 34 : 22), c = rnd.nextInt(4) == 0 ? alt : col, size = 1 + rnd.nextInt(big ? 3 : 2);
            switch (type) {
                case "FLAME" -> add(x + rnd.nextInt(41) - 20, y + 12, vx * .4f, -Math.abs(vy) * 1.1f - .3f, life + 10, rnd.nextInt(3) == 0 ? 0xFFFFD84A : col, size + 1, false, -0.02f);
                case "FROST" -> add(x + rnd.nextInt(61) - 30, y - 24, vx * .3f, Math.abs(vy) * 1.2f + .5f, life + 8, rnd.nextInt(3) == 0 ? 0xFFFFFFFF : col, size + 1, true, 0.05f);
                case "SPARK" -> add(x, y, vx * 1.8f, vy * 1.8f, 8 + rnd.nextInt(8), rnd.nextInt(2) == 0 ? 0xFFFFFFFF : col, 1, true, 0);
                case "GROVE" -> add(x + rnd.nextInt(81) - 40, y - 26, (float) Math.sin(i) * .6f, 0.4f + rnd.nextFloat() * .8f, life + 24, rnd.nextInt(3) == 0 ? 0xFFB6FF6A : col, 2, false, 0.01f);
                case "GALE" -> add(x - 50, y + rnd.nextInt(41) - 20, 2.5f + rnd.nextFloat() * 2.5f, (rnd.nextFloat() - .5f) * .4f, life, rnd.nextInt(3) == 0 ? 0xFFFFFFFF : col, 3, true, 0);
                case "TIDE" -> add(x + rnd.nextInt(61) - 30, y + 14, vx * .5f, -Math.abs(vy) - .6f, life + 6, rnd.nextInt(3) == 0 ? 0xFFFFFFFF : col, size, false, 0.06f);
                case "STONE" -> add(x + rnd.nextInt(41) - 20, y - 6, vx * .8f, vy * .6f - .8f, life + 8, c, size + 1, false, 0.12f);
                case "VENOM" -> add(x + rnd.nextInt(41) - 20, y + 8, vx * .3f, -Math.abs(vy) * .5f - .1f, life + 22, rnd.nextInt(3) == 0 ? 0xFF6CFF4A : col, size + 1, false, -0.01f);
                case "SHADE" -> add(x, y, vx * .9f, vy * .9f, life + 14, rnd.nextInt(3) == 0 ? 0xFFE2D0FF : col, size + 1, false, 0);
                case "RADIANT" -> add(x, y, vx * 1.2f, vy * 1.2f, life + 8, rnd.nextInt(2) == 0 ? 0xFFFFFFFF : col, size, true, 0);
                case "GEAR" -> add(x, y, vx, vy, life, c, size + 1, false, 0.07f);
                default -> add(x, y, vx, vy, life, c, size, false, 0.03f);
            }
        }
        if (big) for (int i = 0; i < 32; i++) {                                           // an Ultra also throws a shock ring
            float a = i / 32f * 6.2832f; add(x, y, (float) Math.cos(a) * 4.5f, (float) Math.sin(a) * 4.5f, 22, 0xFFFFFFFF, 2, true, 0);
        }
    }

    @Override public boolean isPauseScreen() { return false; }
    @Override public void extractBackground(GuiGraphicsExtractor g, int mx, int my, float partial) { }   // no blur or darkening of the world
    @Override public boolean shouldCloseOnEsc() { return false; }   // Esc must not abandon a fight; Run does

    // ------------------------------------------------------------------------------------------------------------------ widgets
    private Button button(Component text, int x, int y, int w, int h, boolean active, Runnable r) {
        Button b = Button.builder(text, bb -> r.run()).bounds(x, y, w, h).build();
        b.active = active; addRenderableWidget(b); return b;
    }
    private static Component tint(String text, int argb) { return Component.literal(text).withStyle(s -> s.withColor(rgb(argb))); }

    @Override
    protected void init() {
        TeamView v = ClientBattle.view();
        if (v == null) { onClose(); return; }
        pw = Math.min(this.width / 3 + 30, 270); px = this.width - pw - 8; py = Math.max(18, this.height / 2 - 120);   // the panel hugs the right edge so the fight in the middle stays visible
        if (savedCamera == null) { var o = Minecraft.getInstance().options; savedCamera = o.getCameraType(); o.setCameraType(net.minecraft.client.CameraType.THIRD_PERSON_BACK); BattleCamera.start(); }   // a director camera frames both fighters; the third-person view is the fallback
        foeY = py; mineY = py + 70; int fields = Math.max(1, v.field().size());
        int y = mineY + fields * mineH + 30;                       // message box sits above this
        boolean choose = v.phase() == TeamView.CHOOSE;
        int bw = (pw - 4) / 2;
        if (mode == SWITCH) {
            List<TeamView.Side> bench = v.bench();
            for (int k = 0; k < bench.size() && k < TeamBattle.MAX_BENCH; k++) {
                TeamView.Side s = bench.get(k); int idx = k;
                button(tint(s.name() + "  Lv " + s.level() + "   " + s.hp() + "/" + s.maxHp(), color(s.type())), px + (k % 2) * (bw + 4), y + (k / 2) * 24, bw, 22, choose && s.alive(), () -> pick(TeamBattle.switchChoice(idx)));
            }
            button(Component.literal("Back"), px, y + 74, pw, 20, true, () -> { mode = MAIN; rebuildWidgets(); });
        } else if (mode == CATCH) {
            int n = 0; OrbTier[] tiers = OrbTier.values();
            for (int t = 0; t < tiers.length && t < v.orbs().length; t++) {
                if (v.orbs()[t] <= 0) continue; int tier = t;
                button(Component.literal(pretty(tiers[t].name()) + " Orb  x" + v.orbs()[t]), px + (n % 2) * (bw + 4), y + (n / 2) * 24, bw, 22, choose, () -> pick(TeamBattle.catchChoice(tier)));
                n++;
            }
            button(Component.literal("Back"), px, y + 74, pw, 20, true, () -> { mode = MAIN; rebuildWidgets(); });
        } else {
            List<TeamView.Move> moves = v.moves();
            int regular = Math.min(moves.size(), 5), row = 0;
            for (int i = 0; i < regular; i++) {
                TeamView.Move m = moves.get(i); int idx = i;
                String cd = m.cooldownLeft() > 0 ? "  (" + m.cooldownLeft() + ")" : "";
                String lab = (i + 1) + ". " + m.name() + (m.power() > 0 ? "  " + m.power() : "") + cd;
                button(tint(lab, m.ready() ? color(m.type()) : 0xFF777777), px + (i % 2) * (bw + 4), y + (i / 2) * 24, bw, 22, choose && m.ready(), () -> pick(idx));
            }
            row = (regular + 1) / 2;
            if (moves.size() > 5) {                                                           // the ULTRA
                TeamView.Move u = moves.get(5); int idx = 5;
                String lab = u.ready() ? "★ ULTRA: " + u.name() + "  " + u.power() + " ★" : "★ ULTRA charging... " + u.cooldownLeft();
                button(tint(lab, u.ready() ? 0xFFFFD84A : 0xFF8A7A3A), px, y + row * 24, pw, 22, choose && u.ready(), () -> pick(idx));
                row++;
            }
            int ay = y + row * 24 + 2, tw = (pw - 8) / 3;
            boolean stuck = choose && !moves.isEmpty() && moves.stream().noneMatch(TeamView.Move::ready);
            boolean hasBench = v.bench().stream().anyMatch(TeamView.Side::alive);
            boolean hasOrbs = false; for (int c : v.orbs()) if (c > 0) hasOrbs = true;
            button(Component.literal(stuck ? "Struggle" : "Run"), px, ay, tw, 20, choose, () -> pick(stuck ? 0 : TeamBattle.RUN));
            button(Component.literal("Switch"), px + tw + 4, ay, tw, 20, choose && hasBench, () -> { mode = SWITCH; rebuildWidgets(); });
            button(Component.literal("Catch"), px + 2 * (tw + 4), ay, tw, 20, choose && hasOrbs, () -> { mode = CATCH; rebuildWidgets(); });
            if (stuck) button(Component.literal("Run"), px, ay + 22, pw, 20, true, () -> pick(TeamBattle.RUN));
        }
        if (v.phase() == TeamView.END) closeIn = 50;       // read the result for ~2.5 s, then close
    }

    private void pick(int choice) {
        TeamView v = ClientBattle.view();
        if (v == null || v.phase() != TeamView.CHOOSE) return;
        ClientPlayNetworking.send(new BattleActionPayload(choice));
        ClientBattle.receiveLocalWait();                    // grey everything out until the server answers
        mode = MAIN;
        rebuildWidgets();
    }

    // ------------------------------------------------------------------------------------------------------------------ ticking
    @Override
    public void tick() {
        super.tick();
        age++;
        TeamView v = ClientBattle.view();
        if (v != null) {                                                                           // smooth HP drain
            float[] target = new float[3];
            target[0] = frac(v.foe().hp(), v.foe().maxHp());
            for (int i = 0; i < 2; i++) target[i + 1] = i < v.field().size() ? frac(v.field().get(i).hp(), v.field().get(i).maxHp()) : 0;
            for (int i = 0; i < 3; i++) { if (age < 3) shown[i] = target[i]; else shown[i] += (target[i] - shown[i]) * 0.16f; }
        }
        BattleCamera.tick();
        if (flash > 0) flash--; if (shake > 0) shake--;
        for (int i = sparks.size() - 1; i >= 0; i--) {
            Spark s = sparks.get(i); s.x += s.vx; s.y += s.vy; s.vy += s.g; s.vx *= 0.985f;
            if (--s.life <= 0) sparks.remove(i);
        }
        if (v != null && v.phase() == TeamView.END) { if (closeIn < 0) closeIn = 50; if (--closeIn <= 0) { ClientBattle.clear(); onClose(); } }
    }
    private static float frac(int hp, int max) { return max <= 0 ? 0 : Math.max(0, Math.min(1, hp / (float) max)); }

    // ------------------------------------------------------------------------------------------------------------------ drawing
    private void hpBar(GuiGraphicsExtractor g, int x, int y, int w, float f, int hp, int max) {
        g.fill(x - 1, y - 1, x + w + 1, y + 7, 0xFF0A0A12);
        g.fill(x, y, x + w, y + 6, 0xFF2A2A38);
        int fw = Math.round(w * Math.max(0, Math.min(1, f)));
        int top = f > .5f ? 0xFF7CFFB0 : f > .2f ? 0xFFFFE27A : 0xFFFF8A8A, bot = f > .5f ? 0xFF1FB86A : f > .2f ? 0xFFD9A81C : 0xFFC42B2B;
        if (fw > 0) g.fillGradient(x, y, x + fw, y + 6, top, bot);
        g.text(this.font, hp + "/" + max, x + w - this.font.width(hp + "/" + max), y + 8, 0xFFB8B8C8);
    }

    private void card(GuiGraphicsExtractor g, int x, int y, int w, int h, TeamView.Side s, float shownFrac, boolean active, boolean foe) {
        int col = color(s.type());
        g.fillGradient(x, y, x + w, y + h, active ? 0xE0303050 : 0xD0181828, active ? 0xE0181830 : 0xD00C0C18);
        g.fill(x, y, x + 3, y + h, col);                                                           // type accent
        g.fill(x, y, x + w, y + 1, fade(col, 120)); g.fill(x, y + h - 1, x + w, y + h, 0xFF05050C);
        if (active) g.fill(x + 3, y, x + w, y + 1, fade(0xFFFFFFFF, 170));
        String name = (foe ? "WILD  " : "") + s.name();
        g.text(this.font, name, x + 8, y + 4, s.hp() <= 0 ? 0xFF777788 : 0xFFFFFFFF);
        String lv = "Lv " + s.level() + "  " + pretty(s.type());
        g.text(this.font, lv, x + w - 6 - this.font.width(lv), y + 4, col);
        hpBar(g, x + 8, y + 16, w - 16, shownFrac, s.hp(), s.maxHp());
        if (!s.status().isEmpty()) {
            int cx = x + 8 + this.font.width(name) + 8;
            for (String st : s.status().split(" ")) {
                int tw = this.font.width(st) + 6; g.fill(cx, y + 3, cx + tw, y + 13, 0xFF5A2A60); g.text(this.font, st, cx + 3, y + 4, 0xFFFFD0FF); cx += tw + 3;
            }
        }
        if (s.hp() <= 0) g.text(this.font, "FAINTED", x + 8, y + h - 11, 0xFFFF6A6A);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mx, int my, float partial) {
        TeamView v = ClientBattle.view();
        // The world stays visible so you can watch the attacks: only thin cinema bars, no dark backdrop.
        g.fill(0, 0, this.width, 14, 0xB0000008); g.fill(0, this.height - 14, this.width, this.height, 0xB0000008);
        int ox = shake > 0 ? rnd.nextInt(5) - 2 : 0, oy = shake > 0 ? rnd.nextInt(5) - 2 : 0;
        g.pose().pushMatrix(); g.pose().translate(ox, oy);
        if (v != null) {
            card(g, px, foeY, pw, 40, v.foe(), shown[0], false, true);
            g.centeredText(this.font, "- ROUND " + (v.round() + 1) + " -", px + pw / 2, foeY + 46, 0xFF8A8AA8);
            for (int i = 0; i < v.field().size(); i++) {
                TeamView.Side s = v.field().get(i);
                if (s.empty()) continue;
                card(g, px, mineY + i * mineH, pw, mineH - 2, s, shown[i + 1], v.phase() == TeamView.CHOOSE && i == v.turnSlot(), false);
            }
            int my0 = mineY + Math.max(1, v.field().size()) * mineH;
            g.fill(px, my0, px + pw, my0 + 22, 0xD0000008); g.fill(px, my0, px + pw, my0 + 1, 0xFF3A3A58);
            g.text(this.font, v.message(), px + 6, my0 + 7, 0xFFFFFFFF);
        }
        drawLog(g);
        super.extractRenderState(g, mx, my, partial);                                              // the buttons
        for (Spark s : sparks) {                                                                    // particles on top
            int a = (int) (255f * s.life / s.max), x = (int) s.x, y = (int) s.y;
            if (s.line) g.fill(x, y, x + s.size + 2, y + 1, fade(s.color, a)); else g.fill(x, y, x + s.size, y + s.size, fade(s.color, a));
        }
        g.pose().popMatrix();
        if (flash > 0) g.fill(0, 0, this.width, this.height, fade(0xFFFFFFFF, flash * 14));        // ULTRA flash
    }
}
