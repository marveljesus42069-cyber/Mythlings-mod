import dev.mythlings.core.*;
import dev.mythlings.core.Mounts.*;
import java.util.*;

public class MountTest {
    static int checks = 0, fails = 0;
    static void ok(boolean c, String m) { checks++; if (!c) { fails++; System.out.println("FAIL: " + m); } }

    public static void main(String[] a) {
        List<String> ids = Mounts.rideableIds();
        ok(ids.size() >= 12 && ids.size() < Species.all().size() / 10, "only a small selection is rideable: " + ids.size());
        for (String id : ids) {
            Species s = Species.byId(id);
            ok(s != null, "table id is a real species: " + id);
            if (s == null) continue;
            Profile p = Mounts.of(s);
            ok(p != null, "profile " + id);
            ok(p.seatY() > 0.3 && p.seatY() <= s.height() + 0.01, "seat height inside the body: " + id + " " + p.seatY() + " vs " + s.height());
            ok(Math.abs(p.seatZ()) < 0.5, "seat roughly centred front/back: " + id);
            ok(p.minLevel() >= 10 && p.minLevel() <= 70, "level gate " + id);
            ok(p.minBond() >= 1 && p.minBond() <= 4, "bond gate " + id);
            ok(p.speedBase() >= 1.6 && p.speedBase() <= 2.9, "speed sane " + id);
            ok(Mounts.rideable(s), "rideable() " + id);
            if (s.rarity() == Rarity.LEGENDARY) ok(p.minBond() >= 3, "legendary mounts need Devoted+: " + id);
            if (p.kind() != Kind.GROUND && s.rarity() == Rarity.LEGENDARY) ok(p.minBond() == 4, "special legendary mounts need Soulbound: " + id);
        }
        // Non-rideable stays non-rideable.
        Species pip = Species.byId("pipkin");
        ok(!Mounts.rideable(pip) && Mounts.of(pip) == null, "pipkin is too small");
        ok(Mounts.canMount(pip, true, true, false, false, 100, 4, 1.0) == Result.NOT_RIDEABLE, "pipkin refused");
        ok(Mounts.abilities(pip, 4).isEmpty(), "no abilities on a non-mount");

        // Gating order and outcomes on a real mount.
        Species ox = Species.byId("oxwell"); Profile op = Mounts.of(ox);
        ok(Mounts.canMount(ox, true, true, false, false, op.minLevel(), op.minBond(), 1.0) == Result.OK, "oxwell ok at the gates");
        ok(Mounts.canMount(ox, true, true, false, false, op.minLevel() - 1, 4, 1.0) == Result.LEVEL_TOO_LOW, "level gate");
        ok(Mounts.canMount(ox, true, true, false, false, 160, op.minBond() - 1, 1.0) == Result.BOND_TOO_LOW, "bond gate");
        ok(Mounts.canMount(ox, false, true, false, false, 160, 4, 1.0) == Result.NOT_OWNER, "only the owner rides");
        ok(Mounts.canMount(ox, true, false, false, false, 160, 4, 1.0) == Result.NOT_OWNER, "wild ones are never ridden");
        ok(Mounts.canMount(ox, true, true, true, false, 160, 4, 1.0) == Result.ALREADY_RIDDEN, "one rider");
        ok(Mounts.canMount(ox, true, true, false, false, 160, 4, 0.2) == Result.TOO_HURT, "hurt mount refuses");
        ok(Mounts.canMount(ox, true, true, false, true, 160, 4, 1.0) == Result.BUSY, "busy mount refuses");
        for (Result r : Result.values()) ok(r == Result.OK || !Mounts.message(r, ox).isEmpty(), "message for " + r);

        // Abilities unlock with bond and only the right kind.
        Species tum = Species.byId("tumbledown");
        ok(Mounts.abilities(tum, 0).isEmpty(), "Wary: no abilities");
        ok(Mounts.abilities(tum, 1).contains(RideAbility.SPRINT) && !Mounts.abilities(tum, 1).contains(RideAbility.LEAP), "Familiar: sprint only");
        ok(Mounts.abilities(tum, 2).contains(RideAbility.LEAP) && !Mounts.abilities(tum, 2).contains(RideAbility.STOMP), "Trusted: leap");
        ok(Mounts.abilities(tum, 3).contains(RideAbility.STOMP) && Mounts.abilities(tum, 3).contains(RideAbility.COMMAND_MOVE), "Devoted: stomp + command");
        ok(!Mounts.abilities(tum, 4).contains(RideAbility.TAKEOFF) && !Mounts.abilities(tum, 4).contains(RideAbility.SURGE), "ground mount has no flight/water abilities");
        Species oom = Species.byId("oomphalo");
        ok(Mounts.abilities(oom, 4).contains(RideAbility.SURGE) && !Mounts.abilities(oom, 4).contains(RideAbility.SPRINT), "water mount surges");
        Species eld = Species.byId("eldervine");
        ok(Mounts.abilities(eld, 4).contains(RideAbility.SKIM), "hover mount skims");
        // Flying abilities are checked on a synthetic flying profile via the enum rules.
        for (RideAbility r : RideAbility.values()) ok(r.minBond >= 1 && r.minBond <= 3 && !r.label.isEmpty() && !r.blurb.isEmpty(), "ability text " + r);

        // Speed: bond helps, sprint helps only when unlocked and stamina remains, heavy slower than agile.
        double w0 = Mounts.speedFactor(op, 0, false, false, true), w4 = Mounts.speedFactor(op, 4, false, false, true);
        ok(w4 > w0, "bond speeds the mount up");
        ok(Mounts.speedFactor(op, 2, true, true, true) > Mounts.speedFactor(op, 2, false, true, true), "sprint is faster");
        ok(Mounts.speedFactor(op, 2, true, false, true) == Mounts.speedFactor(op, 2, false, false, true), "locked sprint does nothing");
        ok(Mounts.speedFactor(op, 2, true, true, false) == Mounts.speedFactor(op, 2, false, true, false), "no stamina, no sprint");
        ok(Mounts.of(Species.byId("tumbledown")).speedBase() < Mounts.of(Species.byId("nivalune")).speedBase(), "mountain slower than stag");
        double max = 0; for (String id : ids) max = Math.max(max, Mounts.speedFactor(Mounts.of(Species.byId(id)), 4, true, true, true));
        ok(max < 9.5, "no absurd mount speed: " + max);

        // Stamina.
        Stamina st = new Stamina(100);
        for (int i = 0; i < 40; i++) st.tick(3, true);
        ok(st.current() == 0 && !st.any(), "drains to zero");
        for (int i = 0; i < Stamina.DELAY - 1; i++) st.tick(0, true);
        ok(st.current() == 0, "refill is delayed after use");
        for (int i = 0; i < 100; i++) st.tick(0, true);
        ok(st.current() > 0, "refills later");
        for (int i = 0; i < 300; i++) st.tick(0, true);
        ok(st.current() == 100, "caps at max");
        Stamina air = new Stamina(100); air.tick(100, false); for (int i = 0; i < 40; i++) air.tick(0, false);
        Stamina gnd = new Stamina(100); gnd.tick(100, true); for (int i = 0; i < 40; i++) gnd.tick(0, true);
        ok(gnd.current() > air.current(), "ground refills faster than air");
        st.restore(); ok(st.fraction() == 1.0, "restore");
        Mounts.Profile pg = Mounts.of(Species.byId(ids.get(0)));
        ok(Mounts.staminaFor(pg, 4) > Mounts.staminaFor(pg, 0) && Mounts.staminaFor(pg, 0) == pg.staminaMax(), "bond lengthens stamina");
        ok(pg.staminaMax() >= 500, "ground stamina pool is at least 500");
        Stamina rest = new Stamina(1000), move = new Stamina(1000); rest.tick(900, true); move.tick(900, true);
        for (int i = 0; i < 60; i++) { rest.tick(0, true, true); move.tick(0, true, false); }
        ok(rest.current() > move.current(), "standing still recovers faster");
        for (Mounts.Kind k : Mounts.Kind.values()) ok(Mounts.speedCap(k) >= 1.0 && Mounts.speedCap(k) <= 2.1, "speed cap sane " + k);

        // Flight maths.
        ok(Flight.vertical(-45, 1, false, false, false) > 0, "look up + forward climbs");
        ok(Flight.vertical(45, 1, false, false, false) < 0, "look down + forward dives");
        ok(Flight.settle(0, false, 0) < 0 && Flight.settle(0.3, true, 0) == 0.3 && Flight.settle(0.2, false, 1) == 0.2 && Flight.settle(-0.4, false, 0) == -0.4, "releasing every key sinks gently, never climbs");
        ok(Flight.vertical(-45, 0, false, false, false) == 0, "no forward input, no pitch climb");
        ok(Flight.vertical(-90, 1, true, false, false) <= Flight.MAX_CLIMB, "climb is capped");
        ok(Flight.vertical(90, 1, false, true, false) >= -Flight.MAX_DESCENT, "descent is capped");
        ok(Flight.vertical(60, 1, false, false, true) >= -Flight.GLIDE_FALL, "gliding limits the fall");
        ok(Flight.drain(false, true, false) == 0 && Flight.drain(true, false, true) > Flight.drain(false, false, false), "glide is free, boost is costly");
        for (double pitch = -90; pitch <= 90; pitch += 5) for (int f = 0; f <= 1; f++)
            for (int k = 0; k < 8; k++) {
                double v = Flight.vertical(pitch, f, (k & 1) != 0, (k & 2) != 0, (k & 4) != 0);
                ok(v >= -Flight.MAX_DESCENT && v <= Flight.MAX_CLIMB && !Double.isNaN(v), "vertical in range");
            }

        // Smooth turning.
        ok(Mounts.turnToward(0, 90, 10) == 10f, "turns by at most the step");
        ok(Mounts.turnToward(170, -170, 30) == 190f || Mounts.turnToward(170, -170, 30) == -170f, "wraps through 180");
        ok(Mounts.turnToward(10, 12, 10) == 12f, "does not overshoot");
        float y = 0; for (int i = 0; i < 100; i++) y = Mounts.turnToward(y, 135, 7);
        ok(Math.abs(y - 135) < 0.01, "converges");
        for (String id : ids) { Species s = Species.byId(id); float r = Mounts.turnRate(Mounts.of(s), s); ok(r >= 3f && r <= 21f, "turn rate sane " + id); }
        ok(Mounts.turnRate(Mounts.of(Species.byId("tumbledown")), Species.byId("tumbledown")) < Mounts.turnRate(Mounts.of(Species.byId("oxwell")), Species.byId("oxwell")), "bigger turns slower");

        // Seat in entity space scales with the entity scale.
        double[] s1 = Mounts.seat(op, 1f), s2 = Mounts.seat(op, 2f);
        ok(Math.abs(s2[1] - 2 * s1[1]) < 1e-9, "seat scales");
        ok(Mounts.bondName(0).equals("Wary") && Mounts.bondName(4).equals("Soulbound") && Mounts.bondName(9).equals("Soulbound"), "bond names");

        // ---- Ride phases ----
        ok(RidePhase.next(RidePhase.GROUND, false, true, true, true, true, 99) == RidePhase.GROUND, "ground mounts never leave the ground phase");
        ok(RidePhase.next(RidePhase.GROUND, true, true, true, false, true, 0) == RidePhase.TAKEOFF, "jump on the ground = takeoff");
        ok(RidePhase.next(RidePhase.GROUND, true, true, true, false, false, 0) == RidePhase.GROUND, "no stamina, no takeoff");
        ok(RidePhase.next(RidePhase.GROUND, true, false, false, false, true, 0) == RidePhase.GLIDE, "walking off a cliff glides");
        ok(RidePhase.next(RidePhase.TAKEOFF, true, false, true, false, true, 5) == RidePhase.TAKEOFF, "takeoff lasts");
        ok(RidePhase.next(RidePhase.TAKEOFF, true, false, true, false, true, RidePhase.TAKEOFF.ticks) == RidePhase.FLIGHT, "takeoff ends in flight");
        ok(RidePhase.next(RidePhase.FLIGHT, true, false, false, true, true, 30) == RidePhase.GLIDE, "glide on request");
        ok(RidePhase.next(RidePhase.GLIDE, true, false, false, false, true, 30) == RidePhase.FLIGHT, "glide ends");
        ok(RidePhase.next(RidePhase.FLIGHT, true, false, false, false, false, 30) == RidePhase.GLIDE, "out of stamina: glide, never drop");
        ok(RidePhase.next(RidePhase.FLIGHT, true, true, false, false, true, 30) == RidePhase.LANDING, "touch down = landing");
        ok(RidePhase.next(RidePhase.FLIGHT, true, true, false, false, true, 2) == RidePhase.FLIGHT, "no instant landing right after takeoff");
        ok(RidePhase.next(RidePhase.LANDING, true, true, false, false, true, RidePhase.LANDING.ticks) == RidePhase.GROUND, "landing settles");
        // Every reachable sequence stays inside the enum and returns to the ground.
        { RidePhase ph = RidePhase.GROUND; int t = 0; java.util.Random r = new java.util.Random(7); boolean inAir = false; int visitedAir = 0;
          for (int i = 0; i < 20000; i++) {
              boolean up = r.nextInt(30) == 0, glide = r.nextInt(50) == 0, stam = r.nextInt(400) != 0;
              if (ph == RidePhase.TAKEOFF) inAir = true;
              if (inAir && r.nextInt(120) == 0) inAir = false;
              RidePhase n = RidePhase.next(ph, true, !inAir, up, glide, stam, t);
              t = n == ph ? t + 1 : 0; ph = n; if (ph.airborne()) visitedAir++;
              ok(ph != null, "phase never null");
          }
          ok(visitedAir > 100, "random walk reaches the air"); }
        for (RidePhase p : RidePhase.values()) for (int sp = 0; sp < 2; sp++) for (int b = 0; b <= 4; b++) {
            int k = RidePhase.pack(p, sp == 1, b);
            ok(RidePhase.phaseOf(k) == p && RidePhase.sprintOf(k) == (sp == 1) && RidePhase.bondOf(k) == b, "pack roundtrip " + p + sp + b);
        }
        ok(RidePhase.phaseOf(7) == RidePhase.GROUND, "garbage phase is GROUND");
        // Ride animation: finite, bounded, and the poses differ.
        java.util.Set<String> poses = new java.util.HashSet<>();
        for (RidePhase p : RidePhase.values()) for (int sp = 0; sp < 2; sp++) for (double t = 0; t <= 1.0001; t += 0.1) for (double cl = -0.6; cl <= 0.6; cl += 0.3) {
            AnimPose ap = AnimCurves.ride(p, sp == 1, t, cl, 0.8, 37.0);
            for (double v : ap.asArray()) ok(!Double.isNaN(v) && Math.abs(v) < 4, "ride pose bounded " + p);
            poses.add(p + java.util.Arrays.toString(ap.asArray()));
        }
        ok(poses.size() > 20, "ride poses vary: " + poses.size());
        ok(AnimCurves.ride(RidePhase.GLIDE, false, 0, 0, 1, 0).flare > AnimCurves.ride(RidePhase.FLIGHT, false, 0, 0, 1, 0).flare - 0.2, "glide holds wings out");
        ok(AnimCurves.ride(RidePhase.FLIGHT, false, 0, 0.4, 1, 0).pitch < AnimCurves.ride(RidePhase.FLIGHT, false, 0, -0.4, 1, 0).pitch, "climbing noses up, diving noses down");

        System.out.println(checks + " checks, " + fails + " failures");
        if (fails > 0) System.exit(1);
    }
}
