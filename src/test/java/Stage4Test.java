import dev.mythlings.core.*;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.*;
import java.nio.file.*;
import java.util.*;

/** Run from the repo root. Dependency-free (tiny JSON reader below) so it runs without Gradle. */
public class Stage4Test {
    static final Set<String> SPACE_DRAGONS = Set.of("cosmic_dragon", "alien_dragon", "ruinmaw", "cragtyrant", "hollowstar");
    static void check(boolean ok, String m) { if (!ok) throw new AssertionError(m); System.out.println("ok  " + m); }
    static final Path RES = Paths.get("src/main/resources/assets/mythlings");

    public static void main(String[] a) throws Exception {
        // ---- stage 3 completion: incoming damage / faint / shiny ----
        double plain = DamageCalc.incoming(10, 50, false);
        check(Math.abs(plain - 10) < 1e-9, "defense 50 is neutral for outside attackers");
        check(DamageCalc.incoming(10, 100, false) < plain && DamageCalc.incoming(10, 25, false) > plain, "defense scales incoming damage");
        check(DamageCalc.incoming(10, 50, true) < plain, "shiny takes slightly less");
        check(DamageCalc.incoming(0, 50, false) == 0, "zero damage stays zero");
        check(DamageCalc.incoming(0.1, 500, true) >= 0.5, "tiny hits floor at 0.5");
        check(DamageCalc.faints(5, 5) && DamageCalc.faints(5, 9) && !DamageCalc.faints(5, 4.9), "faint threshold");
        check(Shiny.roll(0.0) && !Shiny.roll(0.5) && !Shiny.roll(1.0 / Shiny.ODDS), "shiny roll bounds");
        int hits = 0; Random r = new Random(7); for (int i = 0; i < 200_000; i++) if (Shiny.roll(r.nextDouble())) hits++;
        check(hits > 200_000.0 / Shiny.ODDS * 0.8 && hits < 200_000.0 / Shiny.ODDS * 1.2, "shiny rate ~1/" + Shiny.ODDS + " (" + hits + " of 200000)");

        // ---- roster integrity ----
        Collection<Species> all = Species.all();
        check(all.size() == 1271, "1271 creatures (+5 Mythics; +3 titan-scale Epics; 29 handwritten + 496 + 480 + 152 generated + Blackhole + Solarith + Lunarith + 24 bog + 16 bog mounts + 60 wild2), got " + all.size());
        Set<String> names = new HashSet<>();
        String[] banned = {"fang", "paw", "horn", "wing", "claw"};
        int maxTitanClass = 0, maxOrdinaryTotal = 0, minLegendaryTotal = Integer.MAX_VALUE; int legendaries = 0;
        for (Species s : all) {
            check(names.add(s.displayName()), "unique name " + s.displayName());
            for (String b : banned) check(!s.displayName().toLowerCase().endsWith(b), "no formulaic suffix '" + b + "' on " + s.displayName());
            check(!s.abilities().isEmpty() && !s.abilities().contains(null), "abilities resolve: " + s.id());
            check(s.width() > 0 && s.height() > 0 && s.blurb() != null && s.blurb().length() > 10, "size + blurb: " + s.id());
            int total = s.hp() + s.attack() + s.defense() + s.speed();
            if (s.mythic()) continue;
            if (s.legendary()) { legendaries++; minLegendaryTotal = Math.min(minLegendaryTotal, total); }
            else if (java.util.Set.of("ruinmaw", "cragtyrant", "hollowstar").contains(s.id())) { maxTitanClass = Math.max(maxTitanClass, total); }   // Titan-class Epics may rival the weakest legendaries
            else maxOrdinaryTotal = Math.max(maxOrdinaryTotal, total);
        }
        check(legendaries == 15, "15 legendaries (10 Choir + Biscuit + Mittens + Blackhole + Auralith's Solarith and Lunarith)");
        check(maxTitanClass > maxOrdinaryTotal && maxTitanClass < 530, "Titan-class Epics (Ruinmaw, Cragtyrant, Hollowstar) are the strongest non-legendaries but stay below the top legendaries (" + maxTitanClass + ")");
        check(minLegendaryTotal > maxOrdinaryTotal, "every legendary out-stats every ordinary (" + minLegendaryTotal + " > " + maxOrdinaryTotal + ")");
        // every Mythling has exactly 4 damaging attacks (support moves are extra)
        int withSupport = 0; EnumMap<Temperament, Integer> tc = new EnumMap<>(Temperament.class);
        for (Species s : all) {
            long attacks = s.abilities().stream().filter(x -> x.kind() == AbilityKind.MELEE || x.kind() == AbilityKind.RANGED || x.kind() == AbilityKind.AREA).count();
            check(attacks == 4, s.id() + " has exactly 4 attacks (" + attacks + ")");
            long sup = s.abilities().size() - attacks; check(sup <= 2, s.id() + " has at most 2 support moves"); if (sup > 0) withSupport++;
            check(s.abilities().stream().map(Ability::kind).distinct().count() >= 3, s.id() + " mixes at least 3 move kinds");
            tc.merge(s.temperament(), 1, Integer::sum);
        }
        for (Temperament t : Temperament.values()) check(tc.getOrDefault(t, 0) >= 20, "temperament " + t + " is common enough (" + tc.get(t) + ")");
        check(!Temperament.NEUTRAL.hostile && Temperament.NEUTRAL.triggerRange == 0, "neutral never starts fights");
        System.out.println("temperaments " + tc + ", " + withSupport + " species also have a support move");
        // Auralith buff + knockback
        var au = Species.byId("auralith");
        check(au.hp() == 150 && au.attack() == 125 && au.defense() == 115, "auralith buffed");
        check(au.knockbackResistance() == 0.9, "auralith knockback resistance 0.9");
        for (Species s : all) { if (s != au) check(s.knockbackResistance() < au.knockbackResistance(), s.id() + " resists knockback less than auralith"); check(s.knockbackResistance() >= 0 && s.knockbackResistance() <= 1, s.id() + " knockback in range"); }
        // distinct kits
        Set<List<String>> kits = new HashSet<>();
        for (Species s : all) check(kits.add(s.abilityIds()), "unique ability kit: " + s.id());
        // legendary kits: a big ranged-or-area attack, a defensive/heal option
        for (Species s : all) if (s.legendary()) {
            boolean big = s.abilities().stream().anyMatch(x -> (x.kind() == AbilityKind.RANGED || x.kind() == AbilityKind.AREA) && x.power() >= 75);
            boolean sustain = s.abilities().stream().anyMatch(x -> x.kind() == AbilityKind.HEAL || x.kind() == AbilityKind.SELF_GUARD);
            check(big && sustain, "legendary kit has big attack + sustain: " + s.id());
        }
        // body plans: a mix of movement styles
        EnumSet<MoveStyle> styles = EnumSet.noneOf(MoveStyle.class); for (Species s : all) styles.add(s.moveStyle());
        check(styles.size() == MoveStyle.values().length, "all move styles used");
        // new species show type advantage in AI choice
        var snow = Species.byId("frostnoggin");
        var pick = AbilityPicker.pick(snow.abilities(), k -> 0, 8, 1.0, MythType.GROVE);
        check(pick.isPresent() && pick.get().id().equals("snowball_toss"), "frostnoggin snipes grove at range");
        var rush = AbilityPicker.pick(snow.abilities(), k -> 0, 1.5, 1.0, MythType.GROVE);
        check(rush.isPresent() && rush.get().kind() != AbilityKind.RANGED && rush.get().type() == MythType.FROST, "frostnoggin uses a close-range FROST move up close (" + rush.map(Ability::id).orElse("none") + ")");

        // ---- assets: model spec + both textures for every species ----
        Set<Integer> hashes = new HashSet<>(); int maxOrdParts = 0, minLegParts = Integer.MAX_VALUE;
        for (Species s : all) {
            Path spec = RES.resolve("mythling_models/" + s.id() + ".json");
            check(Files.exists(spec), "model spec exists: " + s.id());
            Map<String, Object> o = (Map<String, Object>) Mini.parse(Files.readString(spec));
            List<Object> parts = (List<Object>) o.get("parts"); int tw = ((Number) o.get("texW")).intValue(), th = ((Number) o.get("texH")).intValue();
            Set<String> seen = new HashSet<>();
            for (Object e : parts) {
                Map<String, Object> p = (Map<String, Object>) e; String nm = (String) p.get("name");
                if (p.get("parent") != null) check(seen.contains((String) p.get("parent")), s.id() + ": parent before child " + nm);
                seen.add(nm);
                List<Object> uv = (List<Object>) p.get("uv"), box = (List<Object>) p.get("box");
                int w = ((Number) box.get(3)).intValue(), h = ((Number) box.get(4)).intValue(), d = ((Number) box.get(5)).intValue();
                check(((Number) uv.get(0)).intValue() + 2 * (w + d) <= tw && ((Number) uv.get(1)).intValue() + d + h <= th, s.id() + ": UV fits " + nm);
            }
            if (s.legendary()) minLegParts = Math.min(minLegParts, parts.size()); else if (!SPACE_DRAGONS.contains(s.id())) maxOrdParts = Math.max(maxOrdParts, parts.size());   // space dragons are deliberately elaborate regular species
            BufferedImage n = ImageIO.read(RES.resolve("textures/entity/" + s.id() + ".png").toFile());
            BufferedImage sh = ImageIO.read(RES.resolve("textures/entity/" + s.id() + "_shiny.png").toFile());
            check(n.getWidth() == tw && n.getHeight() == th && sh.getWidth() == tw && sh.getHeight() == th, s.id() + ": texture size matches spec");
            int opaque = 0, diff = 0;
            for (int y = 0; y < th; y++) for (int x = 0; x < tw; x++) {
                int pn = n.getRGB(x, y), ps = sh.getRGB(x, y);
                if ((pn >>> 24) != 0) { opaque++; if (pn != ps) diff++; }
            }
            check(opaque > 0 && diff > opaque * 0.5, s.id() + ": shiny clearly differs (" + diff + "/" + opaque + ")");
            check(hashes.add(Arrays.hashCode(n.getRGB(0, 0, tw, th, null, 0, tw))), s.id() + ": texture unique");
        }
        check(minLegParts >= 40 && minLegParts > maxOrdParts, "legendary models are far more detailed (" + minLegParts + " vs " + maxOrdParts + " parts)");
        System.out.println("STAGE4 PASSED");
    }

    /** Minimal JSON reader: objects, arrays, strings, numbers, true/false/null. */
    static final class Mini {
        private final String t; private int i;
        private Mini(String t) { this.t = t; }
        static Object parse(String t) { Mini m = new Mini(t); return m.val(); }
        private void ws() { while (i < t.length() && Character.isWhitespace(t.charAt(i))) i++; }
        private Object val() {
            ws(); char c = t.charAt(i);
            if (c == '{') { i++; Map<String, Object> m = new LinkedHashMap<>(); ws();
                if (t.charAt(i) == '}') { i++; return m; }
                while (true) { ws(); String k = str(); ws(); i++; m.put(k, val()); ws(); if (t.charAt(i++) == '}') return m; } }
            if (c == '[') { i++; List<Object> l = new ArrayList<>(); ws();
                if (t.charAt(i) == ']') { i++; return l; }
                while (true) { l.add(val()); ws(); if (t.charAt(i++) == ']') return l; } }
            if (c == '"') return str();
            if (t.startsWith("null", i)) { i += 4; return null; }
            if (t.startsWith("true", i)) { i += 4; return true; }
            if (t.startsWith("false", i)) { i += 5; return false; }
            int s = i; while (i < t.length() && "+-0123456789.eE".indexOf(t.charAt(i)) >= 0) i++;
            return Double.parseDouble(t.substring(s, i));
        }
        private String str() { StringBuilder b = new StringBuilder(); i++;
            while (t.charAt(i) != '"') { char c = t.charAt(i++); if (c == '\\') { char n = t.charAt(i++); b.append(n == 'n' ? '\n' : n); } else b.append(c); }
            i++; return b.toString(); }
    }
}
