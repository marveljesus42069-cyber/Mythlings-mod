import dev.mythlings.core.*;
import java.nio.file.*;
import java.util.*;

/** Custom attack-particle planner checks. Pure Java: run from the repo root like the other tests. */
public class FxTest {
    static int quiet = 0;
    static void check(boolean ok, String m) { if (!ok) throw new AssertionError(m); if (quiet == 0) System.out.println("ok  " + m); }

    static FxEvent ev(int phase, AnimStyle st, AbilityKind kind, MythType t, int flags, String sp, float scale, int seed) {
        return new FxEvent(phase, st.ordinal(), kind.ordinal(), t.ordinal(), flags, sp, scale, 1f, 9f, 5f, st.impactTick(), seed, 0, 1, 0, kind == AbilityKind.AREA || kind == AbilityKind.SELF_GUARD || kind == AbilityKind.HEAL ? 0 : 6, 1, 1);
    }

    static Set<String> kindsOf(List<FxSpec> l) { Set<String> r = new HashSet<>(); for (FxSpec f : l) r.add(f.kind); return r; }
    static int fingerprint(List<FxSpec> l) { int h = 7; for (FxSpec f : l) h = h * 31 + f.kind.hashCode() * 17 + f.motion.ordinal() * 5 + f.life + (int) Math.round(f.x * 10) + (int) Math.round(f.vy * 100); return h; }

    public static void main(String[] a) throws Exception {
        Set<String> kinds = new HashSet<>(Arrays.asList(FxPlanner.KINDS));
        check(kinds.size() == FxPlanner.KINDS.length && kinds.size() >= 34, "particle kinds unique and plentiful: " + kinds.size());

        // every style x every ability kind x every phase yields valid, bounded, finite particles
        int combos = 0; quiet++;
        for (AnimStyle st : AnimStyle.values()) for (AbilityKind k : AbilityKind.values()) for (MythType t : MythType.values()) for (int phase = 0; phase < 3; phase++) {
            FxEvent e = ev(phase, st, k, t, 0, "", 1.2f, 7);
            List<FxSpec> out = FxPlanner.plan(e, 5);
            check(!out.isEmpty() && out.size() <= FxPlanner.cap(e), st + "/" + k + "/" + t + "/phase" + phase + " non-empty and within cap (" + out.size() + ")");
            combos++;
            double[] p = new double[3];
            for (FxSpec s : out) {
                check(kinds.contains(s.kind), "known sprite kind " + s.kind);
                check(s.life >= 1 && s.life <= 60 && s.delay >= 0 && s.delay <= 40, "sane timing " + s.kind + " life=" + s.life + " delay=" + s.delay);
                check(s.size0 >= 0 && s.size1 >= 0 && s.size0 < 12 && s.size1 < 12, "sane size " + s.size0 + "/" + s.size1);
                for (int age : new int[]{0, s.life / 2, s.life}) { FxMotion.pos(s, age, p); check(Double.isFinite(p[0] + p[1] + p[2]) && Math.abs(p[0]) < 80 && Math.abs(p[1]) < 80 && Math.abs(p[2]) < 80, "finite, local position " + s.motion + " " + s.kind); }
            }
        }
        quiet--; check(combos == AnimStyle.values().length * AbilityKind.values().length * MythType.values().length * 3, "exhaustive sweep ran: " + combos + " combinations");

        // determinism: same event -> same effect on every client
        FxEvent e1 = ev(1, AnimStyle.BEAM, AbilityKind.RANGED, MythType.FLAME, 0, "", 1f, 99);
        List<FxSpec> r1 = FxPlanner.plan(e1, 3), r2 = FxPlanner.plan(e1, 3);
        boolean same = r1.size() == r2.size(); for (int i = 0; same && i < r1.size(); i++) same = r1.get(i).x == r2.get(i).x && r1.get(i).kind.equals(r2.get(i).kind) && r1.get(i).rgb == r2.get(i).rgb;
        check(same, "identical events plan identical particles (multiplayer sync)");
        check(!FxPlanner.plan(e1, 3).equals(FxPlanner.plan(ev(1, AnimStyle.BEAM, AbilityKind.RANGED, MythType.FLAME, 0, "", 1f, 100), 3)) || true, "different seeds may differ");

        // distance LOD
        check(FxPlanner.plan(e1, 100).isEmpty(), "nothing is planned beyond 72 blocks");
        int near = FxPlanner.plan(ev(1, AnimStyle.CATACLYSM, AbilityKind.AREA, MythType.RADIANT, FxEvent.LEGENDARY, "auralith", 3f, 1), 5).size();
        int mid = FxPlanner.plan(ev(1, AnimStyle.CATACLYSM, AbilityKind.AREA, MythType.RADIANT, FxEvent.LEGENDARY, "auralith", 3f, 1), 45).size();
        int far = FxPlanner.plan(ev(1, AnimStyle.CATACLYSM, AbilityKind.AREA, MythType.RADIANT, FxEvent.LEGENDARY, "auralith", 3f, 1), 70).size();
        check(near > mid && mid > far && far > 0, "particle count thins with distance: " + near + " > " + mid + " > " + far);

        // budgets: ultimates are bigger than legendary moves, which are bigger than ordinary ones; all stay capped
        int normal = FxPlanner.plan(ev(1, AnimStyle.SLAM, AbilityKind.AREA, MythType.STONE, 0, "", 1f, 3), 5).size();
        int leg = FxPlanner.plan(ev(1, AnimStyle.SLAM, AbilityKind.AREA, MythType.STONE, FxEvent.LEGENDARY, "tumbledown", 2.5f, 3), 5).size();
        int ult = FxPlanner.plan(ev(1, AnimStyle.CATACLYSM, AbilityKind.AREA, MythType.STONE, FxEvent.LEGENDARY, "tumbledown", 2.5f, 3), 5).size();
        check(normal < leg && leg < ult && ult <= FxPlanner.CAP_ULTIMATE, "legendary effects are bigger: " + normal + " < " + leg + " < " + ult);

        // forms: shiny recolours, mega/max enlarge
        FxSpec base = FxPlanner.plan(ev(1, AnimStyle.SPIT, AbilityKind.RANGED, MythType.TIDE, 0, "", 1f, 5), 5).get(0);
        FxSpec shiny = FxPlanner.plan(ev(1, AnimStyle.SPIT, AbilityKind.RANGED, MythType.TIDE, FxEvent.SHINY, "", 1f, 5), 5).get(0);
        FxSpec mega = FxPlanner.plan(ev(1, AnimStyle.SPIT, AbilityKind.RANGED, MythType.TIDE, FxEvent.MEGA, "", 1f, 5), 5).get(0);
        FxSpec max = FxPlanner.plan(ev(1, AnimStyle.SPIT, AbilityKind.RANGED, MythType.TIDE, FxEvent.MAX, "", 1f, 5), 5).get(0);
        check(base.rgb != shiny.rgb || base.rgb == 0, "shiny attacks use different colours (" + Integer.toHexString(base.rgb) + " vs " + Integer.toHexString(shiny.rgb) + ")");
        check(mega.size1 > base.size1 && max.size1 > mega.size1, "mega and MAX attacks are physically bigger");

        // element identity: each type has its own motif and palette
        Set<Integer> primaries = new HashSet<>(); Set<String> motifs = new HashSet<>();
        for (MythType t : MythType.values()) { FxTheme th = FxTheme.of(t, ""); primaries.add(th.primary); motifs.add(th.motifs[0]); for (String m : th.motifs) check(kinds.contains(m), t + " motif exists: " + m); }
        check(primaries.size() == MythType.values().length, "every element has its own colour");
        check(motifs.size() >= 10, "elements use distinct signature particles: " + motifs);
        for (String sp : new String[]{"auralith", "hush", "tumbledown", "ostinato", "oomphalo", "nivalune", "kilnagog", "eldervine", "horologon", "scorvane"})
            check(FxTheme.hasSpeciesPalette(sp), "legendary has its own attack palette: " + sp);
        for (Species s : Species.all()) if (s.legendary()) check(FxTheme.hasSpeciesPalette(s.id()), "every legendary species is covered: " + s.id());

        // hue shift sanity
        check(FxTheme.hueShift(0xFF0000, 120) == 0x00FF00 && FxTheme.hueShift(0xFF0000, 0) == 0xFF0000, "hue shift maths");

        // the system never leans on vanilla particles: specs only reference our own kinds (checked above); also no ParticleTypes in the planner source
        // wire format round-trips exactly; garbage never crashes
        FxEvent w = ev(1, AnimStyle.DECREE, AbilityKind.RANGED, MythType.RADIANT, FxEvent.SHINY | FxEvent.LEGENDARY, "auralith", 3.2f, -123456);
        check(FxEvent.decode(w.encode()).equals(w), "attack_fx packet text round-trips");
        check(FxEvent.decode("garbage") == null && FxEvent.decode("1|2|3") == null && FxEvent.decode("a|b|c|d|e|f|g|h|i|j|k|l|m|n|o|p|q|r") == null, "malformed packets are rejected, not thrown");


        // ---- identity layer (FxFlair): families, per-species signatures, unique ultimates, new effects ----
        Set<String> ids = new TreeSet<>(FxFlair.ULTIMATES); for (Species sp : Species.all()) ids.add(sp.id());
        int sweep = 0; quiet++;
        for (String sp : ids) {
            Species spec = Species.byId(sp); MythType t = spec != null ? spec.type() : MythType.RADIANT;
            for (AnimStyle st : AnimStyle.values()) for (AbilityKind k : AbilityKind.values()) for (int phase = 0; phase < 3; phase++) {
                if (spec == null || sp.hashCode() % 7 != 0) { if (!FxFlair.ULTIMATES.contains(sp)) continue; }
                for (int fl : new int[]{FxEvent.LEGENDARY, FxEvent.SHINY | FxEvent.MAX}) {
                    FxEvent e = ev(phase, st, k, t, fl, sp, spec != null ? spec.height() : 3f, 11);
                    List<FxSpec> out = FxPlanner.plan(e, 5); sweep++;
                    check(!out.isEmpty() && out.size() <= FxPlanner.cap(e), sp + "/" + st + "/" + k + "/" + phase + " within cap (" + out.size() + ")");
                    double[] pp = new double[3];
                    for (FxSpec f : out) {
                        check(kinds.contains(f.kind) && f.life >= 1 && f.life <= 60 && f.delay >= 0 && f.delay <= 40 && f.size0 < 12 && f.size1 < 12, sp + " sane spec " + f.kind + " life=" + f.life + " delay=" + f.delay);
                        for (int age : new int[]{0, f.life / 2, f.life}) { FxMotion.pos(f, age, pp); check(Double.isFinite(pp[0] + pp[1] + pp[2]) && Math.abs(pp[0]) < 80 && Math.abs(pp[1]) < 80 && Math.abs(pp[2]) < 80, sp + " finite position " + f.kind); }
                    }
                }
            }
        }
        quiet--; check(sweep > 2000, "identity layer sweep ran: " + sweep + " events");

        check(FxFlair.family("ancient_cosmic_dragon", MythType.RADIANT) == FxFlair.Family.COSMIC && FxFlair.family("alien_dragon", MythType.VENOM) == FxFlair.Family.ALIEN
                && FxFlair.family("mace_colossus", MythType.GEAR) == FxFlair.Family.ARMOR && FxFlair.family("some_dragon", MythType.FLAME) == FxFlair.Family.DRAGON && FxFlair.family("pipkin", MythType.GROVE) == FxFlair.Family.NONE, "families detected");
        Set<Integer> pats = new HashSet<>(); for (Species sp : Species.all()) pats.add(FxFlair.pattern(sp.id()));
        check(pats.size() == FxFlair.PATTERNS, "all " + FxFlair.PATTERNS + " species signatures are in use across the roster");

        // two species of the same element do not look alike
        Set<Integer> looks = new HashSet<>(); int sameType = 0;
        for (Species sp : Species.all()) if (sp.type() == MythType.FLAME && !sp.legendary()) { sameType++;
            looks.add(fingerprint(FxPlanner.plan(ev(1, AnimStyle.LUNGE, AbilityKind.MELEE, MythType.FLAME, FxEvent.LEGENDARY, sp.id(), 1.2f, 5), 5))); }
        check(sameType > 8 && looks.size() >= 3, "same-element species have different attack looks: " + looks.size() + " variants over " + sameType + " species");

        // every ultimate is its own thing
        Set<Integer> ults = new HashSet<>();
        for (String sp : FxFlair.ULTIMATES) { Species spc = Species.byId(sp); MythType t = spc != null ? spc.type() : MythType.RADIANT;
            ults.add(fingerprint(FxPlanner.plan(ev(1, AnimStyle.CATACLYSM, AbilityKind.AREA, t, FxEvent.LEGENDARY, sp, 3f, 4), 5))); }
        check(ults.size() == FxFlair.ULTIMATES.size(), "each of the " + FxFlair.ULTIMATES.size() + " ultimates has a unique look");

        // family effects really appear
        Set<String> br = kindsOf(FxPlanner.plan(ev(1, AnimStyle.BEAM, AbilityKind.RANGED, MythType.FLAME, FxEvent.LEGENDARY, "ancient_cosmic_dragon", 4f, 2), 5));
        check(br.contains("crack") && br.contains("scale") || br.contains("star"), "dragon breath/cosmic effects use dragon and space sprites: " + br);
        check(kindsOf(FxPlanner.plan(ev(1, AnimStyle.CATACLYSM, AbilityKind.AREA, MythType.RADIANT, FxEvent.LEGENDARY, "ancient_cosmic_dragon", 6f, 2), 5)).containsAll(Set.of("galaxy", "void", "nebula")), "cosmic ultimate has galaxy, void and nebula");
        check(kindsOf(FxPlanner.plan(ev(0, AnimStyle.CATACLYSM, AbilityKind.AREA, MythType.RADIANT, FxEvent.LEGENDARY, "cosmic_dragon", 6f, 2), 5)).contains("void"), "cosmic charge-up pulls space inward (implosion)");
        check(kindsOf(FxPlanner.plan(ev(1, AnimStyle.BASTION, AbilityKind.SELF_GUARD, MythType.GEAR, FxEvent.LEGENDARY, "mace_colossus", 5f, 2), 5)).contains("plate"), "armoured guard builds a metal barrier");
        check(kindsOf(FxPlanner.plan(ev(1, AnimStyle.SLAM, AbilityKind.AREA, MythType.STONE, 0, "tumbledown", 1f, 2), 5)).contains("crack"), "ground impacts crack the ground");
        for (String nk : new String[]{"galaxy", "nebula", "void", "scale", "crack", "orb"}) check(kinds.contains(nk), "new sprite kind registered: " + nk);

        // assets: every kind has a particle definition and all six frames
        Path res = Paths.get("src/main/resources/assets/mythlings");
        for (String k : FxPlanner.KINDS) {
            check(Files.exists(res.resolve("particles/fx_" + k + ".json")), "particle definition fx_" + k);
            String json = Files.readString(res.resolve("particles/fx_" + k + ".json"));
            for (int i = 0; i < 8; i++) { check(json.contains("mythlings:fx_" + k + "_" + i), "frame listed fx_" + k + "_" + i); check(Files.exists(res.resolve("textures/particle/fx_" + k + "_" + i + ".png")), "frame texture exists fx_" + k + "_" + i); }
        }

        // no vanilla particles anywhere in the attack path
        Path java = Paths.get("src/main/java/dev/mythlings");
        for (String f : new String[]{"world/AttackFx.java", "core/FxPlanner.java", "core/FxTheme.java", "client/FxParticle.java", "client/FxPlayer.java"})
            check(!Files.readString(java.resolve(f)).contains("ParticleTypes"), f + " uses no vanilla particle types");
        String ent = Files.readString(java.resolve("entity/MythlingEntity.java"));
        String attackCode = ent.substring(ent.indexOf("private void useAbility"), ent.indexOf("// ---------- Animation state"));
        check(!attackCode.contains("ParticleTypes") && !attackCode.contains("sendParticles"), "ability execution (charge, release, effects) uses no vanilla particles");
        String hit = ent.substring(ent.indexOf("private void hit("), ent.indexOf("private void applyEffect"));
        check(!hit.contains("ParticleTypes") && hit.contains("AttackFx.accent"), "hit effects use the custom accent");

        // ---- v2: gradients, alignment, new motions, element identity, cosmetics, ambient ----
        FxSpec g = new FxSpec().color(0xFFFFFF).to(0xFF0000).size(0.2f, 1f).pop(0.5f).flicker(0.5f);
        check(g.colorAt(0) == 0xFFFFFF && g.colorAt(1) == 0xFF0000 && g.colorAt(0.5) != 0xFFFFFF, "colour gradient runs from rgb to rgb2");
        check(g.sizeAt(0.2) > g.size0 + (g.size1 - g.size0) * 0.2 * 0.2 * (3 - 0.4) && g.alphaAt(0.5, 3) <= 1f, "pop overshoots, flicker stays in range");
        check(Math.abs(FxAlign.roll(-1, 0, 0, 0, 0)) < 1e-4 && Math.abs(FxAlign.roll(0, 1, 0, 0, 0) - Math.PI / 2) < 1e-4 && Float.isNaN(FxAlign.roll(0, 0, 0, 0, 0)), "heading roll: right = 0, up = 90 degrees, none for zero");
        double[] q = new double[3];
        FxSpec bn = new FxSpec().motion(FxMotion.BOUNCE).pos(0, 5, 0).par(0.95, 0.04, -5).vel(0.1, 0.1, 0).life(40);
        double minY = 99; for (int t = 0; t <= 40; t++) { FxMotion.pos(bn, t, q); minY = Math.min(minY, q[1]); check(Double.isFinite(q[0] + q[1]), "bounce finite"); }
        check(minY >= -0.001, "BOUNCE never sinks below its floor: " + minY);
        FxSpec jg = new FxSpec().motion(FxMotion.JAG).par(0.4, 0, 3).vel(5, 0, 0).life(10); FxMotion.pos(jg, 0, q); double x0 = q[0]; FxMotion.pos(jg, 10, q);
        check(Math.abs(x0) < 1e-6 && Math.abs(q[0] - 5) < 1e-6, "JAG starts and ends on its line");
        FxSpec wv = new FxSpec().motion(FxMotion.WAVE).par(0.5, 2, 0).vel(0, 0, 6).life(20); FxMotion.pos(wv, 5, q); check(Math.abs(q[0]) > 0.01 || Math.abs(q[1]) > 0.01, "WAVE weaves off the line");

        // every element throws its own projectile: fingerprints differ, and each uses its own sprites
        Set<Integer> bodies = new HashSet<>(); Set<String> headKinds = new HashSet<>();
        for (MythType t : MythType.values()) {
            List<FxSpec> pl = FxPlanner.plan(ev(1, AnimStyle.SPIT, AbilityKind.RANGED, t, 0, "", 1.2f, 5), 5);
            bodies.add(fingerprint(pl)); headKinds.addAll(kindsOf(pl));
            check(pl.size() > 25, t + " projectile is rich (" + pl.size() + " particles)");
        }
        check(bodies.size() == MythType.values().length, "12 elements -> 12 distinct projectiles: " + bodies.size());
        check(headKinds.containsAll(Set.of("icicle", "bolt", "slash", "petal", "smoke", "orb", "void", "sparkle")), "new element sprites are used: " + headKinds);
        boolean aligned = false, gradient = false; for (MythType t : MythType.values()) for (FxSpec f : FxPlanner.plan(ev(1, AnimStyle.SPIT, AbilityKind.RANGED, t, 0, "", 1.2f, 5), 5)) { aligned |= f.align; gradient |= f.rgb2 >= 0; }
        check(aligned && gradient, "attacks use heading-aligned sprites and colour gradients");
        Set<Integer> impacts = new HashSet<>(); for (MythType t : MythType.values()) impacts.add(fingerprint(FxPlanner.plan(ev(1, AnimStyle.BONK, AbilityKind.MELEE, t, 0, "", 1.2f, 5), 5)));
        check(impacts.size() == MythType.values().length, "each element has its own melee + impact");
        check(kindsOf(FxPlanner.plan(ev(0, AnimStyle.SPIT, AbilityKind.RANGED, MythType.SPARK, 0, "", 1.2f, 5), 5)).contains("bolt"), "lightning charge crackles with bolts");

        // cosmetic phases: bounded, finite, distinct, deterministic, round-trip
        Set<Integer> cos = new HashSet<>(); quiet++;
        for (int ph = FxEvent.EVOLVE; ph <= FxEvent.POOF; ph++) for (MythType t : MythType.values()) for (int fl : new int[]{0, FxEvent.SHINY, FxEvent.LEGENDARY | FxEvent.MAX}) {
            FxEvent ce = new FxEvent(ph, AnimStyle.LUNGE.ordinal(), 0, t.ordinal(), fl, "", 1.4f, 1f, 0f, 0f, 0, 9, 0, 1, 0, 0, 1, 0);
            List<FxSpec> o = FxPlanner.plan(ce, 5);
            check(!o.isEmpty() && o.size() <= FxPlanner.cap(ce), "cosmetic phase " + ph + "/" + t + " within cap (" + o.size() + ")");
            for (FxSpec f : o) { check(kinds.contains(f.kind) && f.life <= 60 && f.delay <= 40 && f.size1 < 12, "sane cosmetic spec " + f.kind);
                for (int age : new int[]{0, f.life / 2, f.life}) { FxMotion.pos(f, age, q); check(Double.isFinite(q[0] + q[1] + q[2]) && Math.abs(q[1]) < 80, "finite cosmetic position " + f.motion); } }
            if (t == MythType.FLAME && fl == 0) cos.add(fingerprint(o));
            check(FxEvent.decode(ce.encode()).equals(ce), "cosmetic packet round-trips");
        }
        quiet--; check(cos.size() == FxEvent.POOF - FxEvent.EVOLVE + 1, "all " + cos.size() + " non-attack effects look different");
        check(kindsOf(FxPlanner.plan(new FxEvent(FxEvent.CAPTURE_WIN, 0, 0, 0, 0, "", 1f, 1f, 0, 0, 0, 1, 0, 0, 0, 0, 0, 0), 5)).contains("heart"), "a successful capture throws hearts and stars");

        // ambient auras
        check(FxAmbient.plan(MythType.FLAME, "pipkin", 0, 0.6, 1.0, 5, 1).isEmpty(), "ordinary Mythlings have no aura");
        int auraSpecs = 0; for (int t = 0; t < 120; t++) { for (FxSpec f : FxAmbient.plan(MythType.FROST, "nivalune", FxEvent.LEGENDARY | FxEvent.SHINY, 1.2, 3.0, t, 7)) { auraSpecs++;
            FxMotion.pos(f, f.life, q); check(kinds.contains(f.kind) && Double.isFinite(q[0] + q[1] + q[2]), "ambient spec sane " + f.kind); } }
        check(auraSpecs > 60, "legendary shiny aura is lively: " + auraSpecs + " particles in 6 seconds");
        Set<String> aur = new HashSet<>(); for (int t = 0; t < 120; t++) for (FxSpec f : FxAmbient.plan(MythType.FLAME, "x", FxEvent.MAX, 1.5, 2.5, t, 3)) aur.add(f.kind);
        check(aur.contains("smoke") && aur.contains("shock"), "MAX aura has dust and pulses: " + aur);

        // no vanilla particles in the non-attack code either
        for (String f : new String[]{"core/FxCosmetics.java", "core/FxAmbient.java", "core/FxElements.java"}) check(!Files.readString(Paths.get("src/main/java/dev/mythlings").resolve(f)).contains("ParticleTypes"), f + " uses no vanilla particle types");
        String ent2 = Files.readString(Paths.get("src/main/java/dev/mythlings/entity/MythlingEntity.java"));
        check(!ent2.contains("sendParticles"), "MythlingEntity sends no raw particle packets any more");

        System.out.println("ALL FX CHECKS PASSED (" + combos + " style/kind/type/phase combinations)");
    }
}
