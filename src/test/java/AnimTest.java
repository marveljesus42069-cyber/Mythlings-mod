import dev.mythlings.core.*;
import java.util.*;

/** Animation system checks. Pure Java: run from the repo root like the other tests. */
public class AnimTest {
    static void check(boolean ok, String m) { if (!ok) throw new AssertionError(m); System.out.println("ok  " + m); }

    static double diff(double[] a, double[] b, boolean wrapAware) {
        double d = 0;
        for (int i = 0; i < a.length; i++) {
            double x = a[i] - b[i];
            if (wrapAware && AnimPose.isWrapping(i)) { x = x % AnimCurves.TAU; if (x > Math.PI) x -= AnimCurves.TAU; if (x < -Math.PI) x += AnimCurves.TAU; }
            d = Math.max(d, Math.abs(x));
        }
        return d;
    }

    /** Pixel distances (dy, forward) are divided by 8 so they are comparable with radians. */
    static double[] norm(double[] a) { double[] b = a.clone(); b[3] /= 8; b[4] /= 8; return b; }

    public static void main(String[] args) {
        // ---- every ability has an explicit animation ----
        for (Ability a : Ability.all()) check(AbilityAnims.has(a.id()), "ability has an animation: " + a.id());

        // ---- legendary exclusives are only used by legendary-species / legendary-form abilities ----
        Set<String> legendAbilities = new HashSet<>();
        for (Species s : Species.all()) if (s.legendary()) for (String id : s.abilityIds()) legendAbilities.add(id);
        for (Ability a : Ability.all()) {
            AnimStyle st = AbilityAnims.of(a);
            if (st.legendaryOnly) check(legendAbilities.contains(a.id()), "legendary-only style " + st + " only on legendary ability " + a.id());
        }
        // each legendary shows at least two exclusive styles; ordinary species show none
        for (Species s : Species.all()) {
            long ex = s.abilities().stream().map(AbilityAnims::of).filter(x -> x.legendaryOnly).distinct().count();
            if (s.legendary()) check(ex >= 2, s.id() + " has >=2 legendary-exclusive animations (" + ex + ")");
            else check(ex == 0, s.id() + " uses no legendary-exclusive animation");
        }
        for (Form f : Form.all()) for (Ability a : f.abilities(Species.byId(f.baseId())))
            if (!legendAbilities.contains(FormMoves.baseId(a.id()))) check(!AbilityAnims.of(a).legendaryOnly, f.id() + " ability " + a.id() + " is not legendary-only");

        // ---- curves: neutral at both ends, continuous, strong enough to see ----
        AnimPose zero = new AnimPose();
        for (AnimStyle s : AnimStyle.values()) {
            double[] n = zero.asArray();
            check(diff(AnimCurves.attack(s, 0).asArray(), n, true) < 1e-9, s + " starts neutral");
            check(diff(AnimCurves.attack(s, 1).asArray(), n, true) < 1e-9, s + " ends neutral (no pop when it finishes)");
            check(s.windup + s.rise + s.hold < 1.0, s + " phases fit inside the animation");
            check(s.impactTick() >= 1 && s.impactTick() < s.ticks, s + " impact tick inside duration (" + s.impactTick() + "/" + s.ticks + ")");
            double maxStep = 0, peak = 0; double[] prev = n;
            int N = 400;
            for (int i = 1; i <= N; i++) {
                double[] cur = AnimCurves.attack(s, i / (double) N).asArray();
                // per-tick step: sampling interval is ticks/N ticks long -> scale to per tick
                maxStep = Math.max(maxStep, diff(norm(cur), norm(prev), true) * N / s.ticks);
                for (int k = 0; k < cur.length; k++) peak = Math.max(peak, Math.abs(cur[k]) / (k == 3 || k == 4 ? 8.0 : AnimPose.isWrapping(k) ? 4.0 : 1.0));
                prev = cur;
            }
            check(maxStep < 1.6, s + " is smooth: biggest change per tick " + String.format("%.2f", maxStep) + " < 1.6");
            check(peak > 0.15, s + " is clearly visible (peak " + String.format("%.2f", peak) + ")");
        }

        // ---- styles really differ from each other (not one animation with different names) ----
        AnimStyle[] all = AnimStyle.values();
        for (int i = 0; i < all.length; i++) for (int j = i + 1; j < all.length; j++) {
            double d = 0;
            for (int k = 1; k < 20; k++) {
                double t = k / 20.0;
                d += diff(AnimCurves.attack(all[i], t).asArray(), AnimCurves.attack(all[j], t).asArray(), true);
            }
            check(d > 0.5, all[i] + " and " + all[j] + " look different (" + String.format("%.2f", d) + ")");
        }
        // impact frame: the whole pose (ignoring the continuous spin channel) changes sharply around the impact for strike styles
        for (AnimStyle s : all) if (!s.holdStyle) {
            double[] a = norm(AnimCurves.attack(s, s.windup - 0.04).asArray()), b = norm(AnimCurves.attack(s, s.windup + s.rise).asArray());
            a[11] = b[11] = 0;
            check(diff(a, b, true) > 0.08, s + " visibly changes pose at the impact frame");
        }

        // ---- breadth: ordinary roster uses many distinct styles ----
        Set<AnimStyle> used = new HashSet<>();
        for (Species s : Species.all()) for (Ability a : s.abilities()) used.add(AbilityAnims.of(a));
        check(used.size() >= 14, "at least 14 of " + all.length + " styles in use (" + used.size() + ")");
        // species kits have distinct animation signatures (list of styles in kit order)
        Map<List<AnimStyle>, String> sig = new HashMap<>();
        for (Species s : Species.all()) {
            List<AnimStyle> l = s.abilities().stream().map(AbilityAnims::of).toList();
            String prev = sig.put(l, s.id());
            check(prev == null, "unique animation signature: " + s.id() + (prev != null ? " clashes with " + prev : ""));
        }

        // ---- idle personalities ----
        Set<AnimCurves.Personality> ps = new HashSet<>();
        double ordBreath = 0, legBreath = 0; int on = 0, ln = 0;
        for (Species s : Species.all()) {
            var p = AnimCurves.Personality.of(s.id(), s.legendary());
            check(ps.add(p), "unique idle personality: " + s.id());
            check(p.equals(AnimCurves.Personality.of(s.id(), s.legendary())), "personality is deterministic: " + s.id());
            if (s.legendary()) { legBreath += p.breathRate(); ln++; } else { ordBreath += p.breathRate(); on++; }
            // idle stays subtle
            for (int age = 0; age < 600; age += 3) {
                AnimPose ip = AnimCurves.idle(p, age);
                check(Math.abs(ip.sy) < 0.06 && Math.abs(ip.headYaw) < 1.0 && Math.abs(ip.roll) < 0.2 && Math.abs(ip.dy) < 0.5 && Math.abs(ip.tail) < 0.5,
                        "idle subtle for " + s.id() + " @" + age);
                if (age > 0) break;   // one sample is enough for the message spam; full sweep below
            }
            for (int age = 0; age < 2000; age++) {
                AnimPose ip = AnimCurves.idle(p, age);
                if (Math.abs(ip.sy) > 0.06 || Math.abs(ip.headYaw) > 1.0 || Math.abs(ip.roll) > 0.2) throw new AssertionError("idle out of range " + s.id() + " @" + age);
            }
        }
        check(legBreath / ln < ordBreath / on, "legendaries breathe slower (more majestic) than ordinary species");

        // ---- idle never jumps between frames ----
        for (Species s : Species.all()) {
            var p = AnimCurves.Personality.of(s.id(), s.legendary());
            double[] prev = AnimCurves.idle(p, 0).asArray(); double worst = 0;
            for (int age = 1; age < 1500; age++) { double[] cur = AnimCurves.idle(p, age).asArray(); worst = Math.max(worst, diff(cur, prev, false)); prev = cur; }
            check(worst < 0.2, "idle is smooth for " + s.id() + " (" + String.format("%.3f", worst) + ")");
        }

        // ---- hurt + locomotion ----
        check(diff(AnimCurves.hurt(0).asArray(), zero.asArray(), false) < 1e-9, "no flinch at rest");
        check(AnimCurves.hurt(1).forward < 0 && AnimCurves.hurt(1).head < 0, "hit makes it recoil backward and throw its head back");
        check(AnimCurves.locomotion(1.0, false, 0, MoveStyle.WALK).pitch > 0.1, "running leans forward");
        check(AnimCurves.locomotion(0.0, false, 0, MoveStyle.WALK).pitch == 0, "standing does not lean");
        check(AnimCurves.locomotion(1.0, false, 0, MoveStyle.HOP).pitch == 0, "hoppers do not run-lean");
        check(AnimCurves.locomotion(0, true, 0.4, MoveStyle.WALK).sy > 0 && AnimCurves.locomotion(0, true, 0.4, MoveStyle.WALK).tuck > 0, "jump stretches and tucks legs");
        check(AnimCurves.locomotion(0, true, -0.4, MoveStyle.WALK).tuck < 0, "falling reaches legs down");

        // ---- pivot maths ----
        double[] pv = {0, 12, 0};
        double[] id = AnimCurves.originFor(pv, 0, 0, 0, 1, 1, 1, new double[]{1, 2, 3});
        check(Math.abs(id[0] - 1) < 1e-9 && Math.abs(id[1] - 2) < 1e-9 && Math.abs(id[2] - 3) < 1e-9, "no rotation/scale: origin is just the offset");
        double[] sq = AnimCurves.originFor(pv, 0, 0, 0, 1, 0.5, 1, new double[]{0, 0, 0});
        check(Math.abs(sq[1] - 6) < 1e-9, "squashing 50% about the body centre moves the origin so the centre stays put");
        // a point at the pivot must not move under any rotation/scale
        double[] o = AnimCurves.originFor(pv, 0.7, -0.4, 0.3, 1.1, 0.8, 1.1, new double[]{0, 0, 0});
        // forward-transform the pivot with the same order and verify it lands on itself
        double x = pv[0] * 1.1, y = pv[1] * 0.8, z = pv[2] * 1.1;
        double c = Math.cos(0.7), s2 = Math.sin(0.7); double y1 = y * c - z * s2, z1 = y * s2 + z * c; y = y1; z = z1;
        c = Math.cos(-0.4); s2 = Math.sin(-0.4); double x2 = x * c + z * s2, z2 = -x * s2 + z * c; x = x2; z = z2;
        c = Math.cos(0.3); s2 = Math.sin(0.3); double x3 = x * c - y * s2, y3 = x * s2 + y * c; x = x3; y = y3;
        check(Math.abs(o[0] + x - pv[0]) < 1e-9 && Math.abs(o[1] + y - pv[1]) < 1e-9 && Math.abs(o[2] + z - pv[2]) < 1e-9,
                "the body-centre pivot stays fixed under pitch+yaw+roll+scale");
        System.out.println("ALL ANIMATION CHECKS PASSED");
    }
}
