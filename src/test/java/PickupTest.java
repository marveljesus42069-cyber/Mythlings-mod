import dev.mythlings.core.*;
import java.util.*;
public class PickupTest {
    static void check(boolean ok, String m) { if (!ok) throw new AssertionError(m); }
    public static void main(String[] a) {
        int small = 0, medium = 0, big = 0, mount = 0, titan = 0;
        for (Species s : Species.all()) {
            switch (PickupRules.size(s, 1.0)) { case SMALL -> small++; case MEDIUM -> medium++; case BIG -> big++; case MOUNT -> mount++; case TITAN -> titan++; }
        }
        // every Mythling stands at least 2 blocks tall now, so none is carried by hand; they travel in their orbs instead
        check(small == 0 && medium == 0, "no Mythling is small enough to carry by hand: " + small + "/" + medium);
        for (Species s : Species.all()) check(s.height() >= Species.MIN_HEIGHT - 1e-4, "at least 2 blocks tall: " + s.id() + " " + s.height());
        check(Species.sizeUp("pipkin") > 3f && Species.sizeUp("ruinmaw") == 1f, "small species are scaled up, big ones are left alone");
        System.out.println("sizes small=" + small + " medium=" + medium + " big=" + big + " mount=" + mount + " titan=" + titan);
        for (String g : List.of("ruinmaw", "cragtyrant", "hollowstar")) {
            Species s = Species.byId(g);
            check(PickupRules.size(s, 1.0) == PickupRules.Size.TITAN || PickupRules.size(s, 1.0) == PickupRules.Size.MOUNT, g + " can never be picked up");
            check(PickupRules.check(s, 1.0, true, true, false, false, 1000, false, 0.0) != PickupRules.Result.OK, g + " never OK even when owned");
        }
        for (Species s : Species.all()) if (s.legendary()) check(PickupRules.check(s, 1.0, true, true, false, false, 1000, false, 0) != PickupRules.Result.OK, s.id() + " legendary never");
        check(PickupRules.check(Species.byId("pipkin"), 1, true, true, false, false, 1000, false, 1) == PickupRules.Result.TOO_BIG, "a real Mythling is too big to carry by hand now");
        // the carry rules themselves still hold for a small creature (synthetic, not part of the roster)
        Species pip = new Species("pipkin", "Pipkin", MythType.NORMAL, Rarity.COMMON, 20, 20, 20, 20, 0.5f, 0.6f, Temperament.PEACEFUL, MoveStyle.WALK, List.of("tackle"), "synthetic small creature");
        check(PickupRules.size(pip, 1.0) == PickupRules.Size.SMALL && PickupRules.carry(PickupRules.Size.SMALL) == PickupRules.Carry.SHOULDER, "pipkin on shoulder");
        check(PickupRules.size(pip, 4.0) != PickupRules.Size.SMALL, "a huge form is no longer small");
        check(PickupRules.check(pip, 1, true, true, false, false, 0, false, 1) == PickupRules.Result.OK, "owner always ok");
        check(PickupRules.check(pip, 1, true, false, false, false, 0, false, 0) == PickupRules.Result.NOT_YOURS, "other trainer's is not yours");
        check(PickupRules.check(pip, 1, true, true, true, false, 0, false, 0) == PickupRules.Result.BUSY, "busy");
        check(PickupRules.check(pip, 1, true, true, false, true, 0, false, 0) == PickupRules.Result.ALREADY_CARRYING, "one at a time");
        // wild: pipkin is PEACEFUL (60) so ok; fine if hurt recently
        check(PickupRules.check(pip, 1, false, false, false, false, 0, false, 0.99) == PickupRules.Result.OK, "peaceful wild ok");
        check(PickupRules.check(pip, 1, false, false, false, false, 0, true, 0.0) == PickupRules.Result.STARTLED, "hurt wild startled");
        check(PickupRules.friendliness(Temperament.AGGRESSIVE, 0, false) == 0 && PickupRules.friendliness(Temperament.AGGRESSIVE, 1000, false) == 50, "bond lifts friendliness to the sure line");
        // middle band is a chance
        int f = PickupRules.friendliness(Temperament.SHY, 60, false); // 20 + 15 = 35
        check(f == 35, "shy+bond " + f);
        Species shy = new Species("shyx", "Shyx", MythType.NORMAL, Rarity.COMMON, 20, 20, 20, 20, 0.5f, 0.6f, Temperament.SHY, MoveStyle.WALK, List.of("tackle"), "synthetic small shy creature");
        check(PickupRules.check(shy, 1, false, false, false, false, 60, false, 0.1) == PickupRules.Result.OK, "low roll ok in middle band");
        check(PickupRules.check(shy, 1, false, false, false, false, 60, false, 0.95) == PickupRules.Result.STARTLED, "high roll startled in middle band");
        check(PickupRules.startleAttacks(Temperament.AGGRESSIVE) && !PickupRules.startleAttacks(Temperament.PEACEFUL), "only hostile ones fight back");
        System.out.println("PickupTest passed");
    }
}
