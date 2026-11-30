import dev.mythlings.core.*;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.nio.file.*;
import java.util.*;

/** Materials (Mythlite), level/caught visuals, capture + swim/fly animations. Run from the repo root. */
public class Stage6Test {
    static void check(boolean ok, String m) { if (!ok) throw new AssertionError(m); System.out.println("ok  " + m); }
    static final Path RES = Paths.get("src/main/resources/assets/mythlings"), DATA = Paths.get("src/main/resources/data/mythlings");

    public static void main(String[] a) throws Exception {
        String lang = Files.readString(RES.resolve("lang/en_us.json"));

        // ---- materials: every one has texture (animated), model, item definition, name ----
        for (Materials m : Materials.all()) {
            String kind = m.block ? "block" : "item";
            Path tex = RES.resolve("textures/" + kind + "/" + m.id + ".png");
            check(Files.exists(tex), m.id + ": texture");
            BufferedImage im = ImageIO.read(tex.toFile());
            check(im.getWidth() % 16 == 0 && im.getHeight() % im.getWidth() == 0 && im.getHeight() / im.getWidth() >= 4, m.id + ": animated strip of " + im.getHeight() / im.getWidth() + " frames");
            check(Files.exists(Paths.get(tex + ".mcmeta")) && Files.readString(Paths.get(tex + ".mcmeta")).contains("animation"), m.id + ": animation metadata");
            // frames must actually differ, otherwise it is not animated
            int diffs = 0; int frames = im.getHeight() / 16;
            for (int f = 1; f < frames; f++) for (int y = 0; y < 16; y++) for (int x = 0; x < 16; x++) if (im.getRGB(x, y) != im.getRGB(x, f * 16 + y)) diffs++;
            check(diffs > 20, m.id + ": frames differ (" + diffs + " changed pixels)");
            check(Files.exists(RES.resolve("items/" + m.id + ".json")), m.id + ": item definition");
            check(lang.contains((m.block ? "block.mythlings." : "item.mythlings.") + m.id), m.id + ": named in lang");
            if (m.block) {
                check(Files.exists(RES.resolve("blockstates/" + m.id + ".json")) && Files.exists(RES.resolve("models/block/" + m.id + ".json")), m.id + ": blockstate + model");
                check(Files.exists(DATA.resolve("loot_table/blocks/" + m.id + ".json")), m.id + ": loot table");
            } else check(Files.exists(RES.resolve("models/item/" + m.id + ".json")), m.id + ": item model");
        }
        String pick = Files.readString(Paths.get("src/main/resources/data/minecraft/tags/block/mineable/pickaxe.json"));
        String tier = Files.readString(Paths.get("src/main/resources/data/minecraft/tags/block/needs_iron_tool.json"));
        for (Materials m : Materials.all()) if (m.block) check(pick.contains("mythlings:" + m.id) && tier.contains("mythlings:" + m.id), m.id + ": needs an iron pickaxe");

        // ---- every existing item icon is animated too ----
        for (String n : new String[]{"basic_orb", "improved_orb", "advanced_orb", "rare_orb", "legendary_orb", "event_orb", "sealed_orb", "mega_core", "max_crystal"}) {
            BufferedImage im = ImageIO.read(RES.resolve("textures/item/" + n + ".png").toFile());
            check(im.getHeight() >= 64 && Files.exists(RES.resolve("textures/item/" + n + ".png.mcmeta")), n + ": animated icon");
        }

        // ---- recipes: Mythlite gates the transformation items; nothing is gated by level ----
        for (String r : new String[]{"mega_core", "max_crystal"}) {
            String s = Files.readString(DATA.resolve("recipe/" + r + ".json"));
            check(s.contains("mythlings:mythlite"), r + " needs Mythlite");
        }
        for (String r : new String[]{"mythlite_ingot_from_smelting", "mythlite_ingot_from_blasting", "mythlite_ingot_from_ore_smelting", "mythlite_ingot_from_ore_blasting",
                "mythlite_block", "mythlite_ingot_from_block", "raw_mythlite_block", "raw_mythlite_from_block"})
            check(Files.exists(DATA.resolve("recipe/" + r + ".json")), "recipe " + r);
        check(Arrays.stream(Form.class.getRecordComponents()).noneMatch(c -> c.getName().toLowerCase().contains("level")), "forms carry no level requirement (materials are the gate)");
        check(Files.exists(DATA.resolve("worldgen/placed_feature/ore_mythlite.json")) && Files.exists(DATA.resolve("worldgen/configured_feature/ore_mythlite.json"))
                && Files.exists(DATA.resolve("worldgen/placed_feature/ore_mythlite_buried.json")) && Files.exists(DATA.resolve("worldgen/configured_feature/ore_mythlite_buried.json")), "ore worldgen features exist");

        // ---- level badge ----
        check(LevelBadge.tier(1).name().equals("Fresh") && LevelBadge.tier(160).name().equals("Mythic"), "tiers span Fresh..Mythic");
        int prevMin = 0; for (var t : LevelBadge.TIERS) { check(t.minLevel() > prevMin, "tier " + t.name() + " starts higher"); prevMin = t.minLevel(); }
        Set<Integer> cols = new HashSet<>(); for (var t : LevelBadge.TIERS) cols.add(t.rgb());
        check(cols.size() == LevelBadge.TIERS.length, "every tier has its own colour");
        check(LevelBadge.pips(1).equals("◆◇◇◇◇◇◇◇") && LevelBadge.pips(160).equals("◆".repeat(8)), "pips: level 1 shows one, level 160 shows all eight");
        int last = 0; for (int l = 1; l <= 160; l++) { int f = LevelBadge.filledPips(l); check(f >= last && f - last <= 1, "pips never jump at " + l); last = f; if (l > 2 && l < 158) l += 3; }
        check(LevelBadge.label(500).equals("Lv.160") && LevelBadge.caughtGlyph(true) != LevelBadge.caughtGlyph(false), "label clamps, caught glyph differs from not-caught");

        // ---- caught log ----
        List<String> tags = List.of("mythlings_starter_orbs", CaughtLog.tagFor("pipkin"), CaughtLog.tagFor("auralith"), "mythlings_caught/not_a_species", "foo");
        check(CaughtLog.speciesFrom(tags).equals(new TreeSet<>(List.of("pipkin", "auralith"))), "caught tags decode, junk and unknown species ignored");
        check(CaughtLog.progress(List.of("pipkin")).equals("1/" + Species.all().size()), "progress text");

        // ---- capture timing ----
        for (double r = 0; r < 1; r += 0.05) {
            var f = CaptureSeq.plan(false, r); check(f.shakes() >= 1 && f.shakes() <= 3 && !f.success(), "failed capture breaks out after 1-3 shakes");
            check(CaptureSeq.decode(f.encode()).equals(f), "capture code round-trips");
        }
        var win = CaptureSeq.plan(true, 0.3);
        check(win.shakes() == 3 && win.success() && CaptureSeq.decode(win.encode()).equals(win), "success always shakes 3 times");
        for (int i = 0; i < 3; i++) check(win.clickTick(i) < win.outcomeTick() && (i == 0 || win.clickTick(i) > win.clickTick(i - 1)), "click " + i + " ordered before outcome");
        check(win.total() > win.outcomeTick(), "outcome lands before the sequence ends");
        Set<Integer> shakeCounts = new HashSet<>(); for (double r : new double[]{0, 0.4, 0.8}) shakeCounts.add(CaptureSeq.plan(false, r).shakes());
        check(shakeCounts.size() == 3, "failures can break out after 1, 2 or 3 shakes");

        // ---- capture pose ----
        double[] zero = new AnimPose().asArray();
        check(Arrays.equals(AnimCurves.capture(win, 0).asArray(), zero), "capture starts neutral");
        var mid = AnimCurves.capture(win, CaptureSeq.ABSORB + 5);
        check(mid.sxz < -0.9 && mid.sy < -0.9, "shrunk almost to nothing inside the orb");
        double prev = 0; boolean mono = true;
        for (int t = 0; t <= CaptureSeq.ABSORB; t++) { double v = AnimCurves.capture(win, t).sy; if (v > prev + 1e-9) mono = false; prev = v; }
        check(mono, "absorb shrinks smoothly (monotonic)");
        var fail = CaptureSeq.plan(false, 0.1);
        double end = fail.total();
        double[] fin = AnimCurves.capture(fail, end).asArray(); fin[1] = fin[11] = 0;   // a whole turn of yaw looks identical to none
        check(maxAbs(fin) < 1e-6, "break-out ends neutral (no pop)");
        double before = AnimCurves.capture(fail, fail.outcomeTick() - 0.01).sy, after = AnimCurves.capture(fail, fail.outcomeTick() + 3).sy;
        check(before < -0.9 && after > before + 0.1, "break-out grows back from tiny");
        double worst = 0; double[] p0 = AnimCurves.capture(fail, 0).asArray();
        for (double t = 0.25; t <= end; t += 0.25) { double[] c = AnimCurves.capture(fail, t).asArray(); for (int i = 0; i < c.length; i++) if (i != 1 && i != 11) worst = Math.max(worst, Math.abs(c[i] - p0[i])); p0 = c; }
        check(worst < 0.5, "capture pose is continuous (largest quarter-tick step " + String.format("%.3f", worst) + ")");

        // ---- swim / fly ----
        AnimPose sw = AnimCurves.swim(10, 1.0), sw0 = AnimCurves.swim(10, 0.0);
        check(sw.pitch > sw0.pitch && sw0.pitch > 0.1, "swimmers lean into a horizontal posture, more when moving");
        double minTail = 9, maxTail = -9; for (int t = 0; t < 200; t++) { double v = AnimCurves.swim(t, 1).tail; minTail = Math.min(minTail, v); maxTail = Math.max(maxTail, v); }
        check(minTail < -0.4 && maxTail > 0.4, "swimming sways the tail side to side");
        double minDy = 9, maxDy = -9; for (int t = 0; t < 200; t++) { double v = AnimCurves.fly(t, 0).dy; minDy = Math.min(minDy, v); maxDy = Math.max(maxDy, v); }
        check(maxDy - minDy > 2, "hovering bobs up and down");
        check(AnimCurves.fly(5, 1).pitch > AnimCurves.fly(5, 0).pitch, "flying leans forward when moving");
        System.out.println("STAGE6 PASSED");
    }
    static double maxAbs(double[] a) { double m = 0; for (double v : a) m = Math.max(m, Math.abs(v)); return m; }
}
