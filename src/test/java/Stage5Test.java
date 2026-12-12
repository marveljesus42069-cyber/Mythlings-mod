import dev.mythlings.core.*;
import java.util.*;

/** Pure-logic tests for Mega/MAX forms. Asset checks for forms live in Stage5AssetTest. */
public class Stage5Test {
    static void check(boolean ok, String m) { if (!ok) throw new AssertionError(m); System.out.println("ok  " + m); }

    public static void main(String[] a) {
        // not every Mythling has a form
        int withForm = 0;
        for (Species s : Species.all()) if (!Form.forSpecies(s.id()).isEmpty()) withForm++;
        check(withForm > 0 && withForm < Species.all().size() / 2, "only some species have forms (" + withForm + " of " + Species.all().size() + ")");
        check(Form.all().stream().filter(f -> f.kind() == FormKind.MEGA).count() == 15, "15 mega forms");
        check(Form.all().stream().filter(f -> f.kind() == FormKind.MAX).count() == 14, "14 MAX forms");
        Set<String> perKind = new HashSet<>();
        for (Form f : Form.all()) {
            Species base = Species.byId(f.baseId());
            check(base != null, f.id() + ": base species exists");
            check(perKind.add(f.baseId() + "/" + f.kind()), f.id() + ": one form per kind per species");
            check(f.id().startsWith(f.kind() == FormKind.MEGA ? "mega_" : "max_"), f.id() + ": id prefix matches kind");
            check(!base.legendary() || base.id().equals("auralith") || base.id().equals("solarith") || base.id().equals("lunarith") || base.mythic(), f.id() + ": ordinary species, the Auralith line or a Mythic");
            check(f.hp(base) > base.hp() && f.attack(base) > base.attack() && f.defense(base) > base.defense(), f.id() + ": stronger than base");
            check(f.scale() > 1.2f, f.id() + ": visibly larger hitbox");
            check(f.extraAbilityIds().size() >= 2 && f.abilities(base).stream().noneMatch(Objects::isNull), f.id() + ": exclusive abilities resolve");
            check(new HashSet<>(base.abilityIds()).stream().noneMatch(f.extraAbilityIds()::contains), f.id() + ": abilities are new, not base ones");
            check(f.abilities(base).size() == base.abilities().size() + f.extraAbilityIds().size(), f.id() + ": keeps base kit too");
            check(f.blurb().length() > 15, f.id() + ": has a blurb");
        }
        // MAX is the bigger, tankier, slower transformation; Mega the more refined one
        double megaHp = Form.all().stream().filter(f -> f.kind() == FormKind.MEGA).mapToDouble(Form::hpMult).average().orElse(0);
        double maxHp = Form.all().stream().filter(f -> f.kind() == FormKind.MAX).mapToDouble(Form::hpMult).average().orElse(0);
        check(maxHp > megaHp + 0.5, "MAX has far more HP than Mega");
        check(Form.all().stream().filter(f -> f.kind() == FormKind.MAX).allMatch(f -> f.spdMult() < 1.0), "MAX is slower");
        check(FormKind.MAX.durationTicks < FormKind.MEGA.durationTicks, "MAX is shorter than Mega");
        check(Form.find("kettlebum", FormKind.MEGA).isPresent() && Form.find("kettlebum", FormKind.MAX).isEmpty(), "kettlebum has Mega but no MAX");
        check(Form.find("auralith", FormKind.MEGA).isPresent() && Form.find("auralith", FormKind.MAX).isPresent(), "Auralith has Mega and MAX");
        for (String b : new String[]{"auralith", "solarith", "lunarith"}) check(Form.find(b, FormKind.MEGA).isPresent() && Form.find(b, FormKind.MAX).isPresent(), b + " has both Mega and MAX");

        // timer behaviour
        Form mega = Form.byId("mega_kettlebum"); FormTimer t = new FormTimer();
        check(t.check(true) == FormResult.OK && t.check(false) == FormResult.NO_FORM, "check: ok / no form");
        t.start(mega);
        check(t.active() && t.remaining() == FormKind.MEGA.durationTicks && t.check(true) == FormResult.ALREADY_ACTIVE, "start sets active");
        boolean ended = false; int ticks = 0;
        while (!ended) { ended = t.tick(); ticks++; if (ticks > 100000) throw new AssertionError("never ends"); }
        check(ticks == FormKind.MEGA.durationTicks && !t.active(), "mega lasts exactly " + FormKind.MEGA.durationTicks + " ticks");
        check(t.cooldown() == FormKind.MEGA.cooldownTicks && t.check(true) == FormResult.COOLDOWN, "cooldown starts after form ends");
        for (int i = 0; i < FormKind.MEGA.cooldownTicks; i++) t.tick();
        check(t.cooldown() == 0 && t.check(true) == FormResult.OK, "cooldown expires");
        // manual end (faint / recall) also starts cooldown, double end is harmless
        t.start(Form.byId("max_snorbo")); t.end(); t.end();
        check(t.cooldown() == FormKind.MAX.cooldownTicks, "ending early still costs the cooldown");
        // save/load
        FormTimer u = new FormTimer(); u.load("max_dozzle", 500, 0);
        check(u.active() && u.kind() == FormKind.MAX && u.remaining() == 500, "load restores active form");
        u.load("nonsense", 500, 70);
        check(!u.active() && u.cooldown() == 70, "load ignores unknown forms but keeps cooldown");
        System.out.println("STAGE5 PASSED");
    }
}
