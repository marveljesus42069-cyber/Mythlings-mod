import dev.mythlings.core.*;
import dev.mythlings.core.SummonScript.*;
import java.nio.file.*;
import java.util.*;

/** Legendary summoning: recipes, the sigil chain, essences, and the ritual script. Pure Java: run from the repo root like the other tests. */
public class SummonTest {
    static void check(boolean ok, String m) { if (!ok) throw new AssertionError(m); System.out.println("ok  " + m); }

    public static void main(String[] args) throws Exception {
        List<Species> legends = new ArrayList<>();
        for (Species s : Species.all()) if (s.legendary() && !s.mythic() && !s.id().equals("blackhole") && !s.id().equals("mittens") && !s.id().equals("biscuit") && Evolution.previous(s.id()).isEmpty()) legends.add(s);   // the Blackhole is outside the Choir
        check(legends.size() == 10, "10 legendaries");

        // every legendary has exactly one altar, one recipe, one ritual style
        Set<String> types = new HashSet<>(), orbs = new HashSet<>(), sigils = new HashSet<>(), patterns = new HashSet<>(), altars = new HashSet<>(), structs = new HashSet<>();
        for (Species s : legends) {
            var site = LegendarySites.forSpecies(s.id());
            var rec = LegendarySummons.forSpecies(s.id());
            check(site.isPresent() && rec.isPresent() && SummonScript.has(s.id()), s.id() + ": altar + recipe + ritual exist");
            check(altars.add(site.get().altar()) && structs.add(site.get().structure()), s.id() + ": own altar block and own shrine structure");
            check(types.add(s.type().name()), s.id() + ": legendary types are all different (" + s.type() + ")");
            var r = rec.get();
            check(orbs.add(r.orbId()) && sigils.add(r.sigilId()), s.id() + ": own orb and own sigil");
            check(r.orbId().equals(s.id() + "_summoning_orb") && r.sigilId().equals(s.id() + "_sigil"), s.id() + ": item ids follow the naming rule");
            check(r.essenceId().equals(s.type().name().toLowerCase() + "_essence") && r.type() == s.type(), s.id() + ": essence matches the legendary's type");
            check(r.gate().startsWith("minecraft:") && r.gateCount() == 2 && r.mythlite() == 4, s.id() + ": recipe fills the 3x3 (M G M / E S E / M G M)");
            check(patterns.add(SummonScript.pattern(s.id()).name()), s.id() + ": its own ritual geometry " + SummonScript.pattern(s.id()));
            check(LegendarySummons.hasEssence(s.type()), s.id() + ": type has an essence");
            check(s.rarity() == Rarity.LEGENDARY && Habitat.ruleFor(s).isEmpty(), s.id() + ": never spawns naturally");
        }
        Set<String> gates = new HashSet<>(); for (var r : LegendarySummons.all()) gates.add(r.gate());
        check(gates.size() >= 9, "gate items are mostly different (" + gates.size() + ")");

        // the chain: every sigil is findable. Under another altar, and in at least one ordinary structure table where listed
        Set<String> seen = new HashSet<>(); String cur = "auralith";
        for (int i = 0; i < 10; i++) { check(seen.add(cur), "chain visits " + cur + " once"); cur = LegendarySummons.nextInChain(cur); }
        check(cur.equals("auralith") && seen.size() == 10, "chain is one cycle of 10");
        check(new HashSet<>(LegendarySummons.CHAIN).equals(new HashSet<>(sigils.stream().map(x -> x.replace("_sigil", "")).toList())), "chain covers every legendary");
        Set<String> inTables = new HashSet<>(); LegendarySummons.SIGIL_TABLES.values().forEach(inTables::addAll);
        check(inTables.size() == 10, "every sigil also turns up in an ordinary structure table (" + inTables.size() + ")");
        for (String t : LegendarySummons.SIGIL_TABLES.keySet()) check(t.startsWith("chests/"), "table path " + t);
        check(LegendarySummons.vaultTable("hush").equals("chests/vault_hush"), "vault table naming");

        // essence rules
        check(LegendarySummons.essenceChance(Rarity.EPIC) > LegendarySummons.essenceChance(Rarity.RARE) && LegendarySummons.essenceChance(Rarity.COMMON) == 0
            && LegendarySummons.essenceChance(Rarity.LEGENDARY) == 0, "only powerful wild Mythlings drop essence");
        check(LegendarySummons.REWARD_ESSENCE_MIN >= 1 && LegendarySummons.REWARD_ESSENCE_MAX >= LegendarySummons.REWARD_ESSENCE_MIN, "defeat rewards are sane");

        // ---------------- ritual script ----------------
        check(SummonScript.phase(0) == Phase.GATHER && SummonScript.phase(60) == Phase.RISE && SummonScript.phase(SummonScript.SPAWN_AT) == Phase.BURST
            && SummonScript.phase(SummonScript.TOTAL - 1) == Phase.AFTERGLOW, "phases in order");
        check(SummonScript.SPAWN_AT < SummonScript.TOTAL && SummonScript.IMPLODE_AT < SummonScript.SPAWN_AT, "implosion before the appearance");
        Set<Integer> prints = new HashSet<>();
        for (String sp : SummonScript.species()) {
            int totalEmits = 0, maxPerTick = 0, rings = 0, ringsBeforeBurst = 0, moteTicks = 0;
            double maxR = 0, maxY = 0, minY = 0; int fp = 1;
            for (int t = 0; t < SummonScript.TOTAL; t++) {
                List<Emit> f = SummonScript.frame(sp, t);
                check(f.equals(SummonScript.frame(sp, t)) || false, "") ;
                maxPerTick = Math.max(maxPerTick, f.size()); totalEmits += f.size();
                boolean anyMote = false;
                for (Emit e : f) {
                    if (e.kind() == Kind.RING) { rings++; if (t < SummonScript.SPAWN_AT && !sp.equals("tumbledown")) ringsBeforeBurst++; }
                    if (e.kind() == Kind.MOTE) anyMote = true;
                    check(Double.isFinite(e.x() + e.y() + e.z() + e.vx() + e.vy() + e.vz()) && e.count() >= 1, "");
                    maxR = Math.max(maxR, Math.hypot(e.x(), e.z())); maxY = Math.max(maxY, e.y()); minY = Math.min(minY, e.y());
                    if (t == 40 || t == 90) fp = fp * 31 + Arrays.hashCode(new double[]{Math.round(e.x() * 10), Math.round(e.y() * 10), Math.round(e.z() * 10)});
                }
                if (anyMote) moteTicks++;
            }
            check(maxPerTick <= SummonScript.MAX_EMITS_PER_TICK && maxPerTick >= 3, sp + ": particle budget per tick (" + maxPerTick + " max)");
            check(totalEmits < 4000, sp + ": whole ritual stays cheap (" + totalEmits + " emits)");
            check(maxR <= 10 && maxY <= 12 && minY >= -0.5, sp + ": stays inside the shrine (r=" + String.format("%.1f", maxR) + ", y " + String.format("%.1f", maxY) + ")");
            check(rings >= 3 && ringsBeforeBurst == 0, sp + ": shockwave rings only at the burst" + (sp.equals("tumbledown") ? " (+ ground tremors)" : ""));
            check(moteTicks > SummonScript.TOTAL * 0.8, sp + ": particles on nearly every tick");
            check(prints.add(fp), sp + ": its choreography differs from every other legendary");
            // sound score
            var cues = SummonScript.cues(sp); int last = -1;
            for (var c : cues) { check(c.tick() >= last && c.tick() < SummonScript.TOTAL && c.sound().startsWith("minecraft:") && c.volume() > 0 && c.pitch() >= 0.5f && c.pitch() <= 2.0f, ""); last = c.tick(); }
            check(cues.stream().anyMatch(c -> c.tick() == SummonScript.SPAWN_AT), sp + ": a sound lands on the appearance");
            check(cues.stream().map(Cue::sound).distinct().count() >= 5, sp + ": own sound score (" + cues.stream().map(Cue::sound).distinct().count() + " sounds)");
            // light
            int prev = 0; boolean rising = true;
            for (int t = 0; t < SummonScript.SPAWN_AT; t++) { int l = SummonScript.lightLevel(sp, t); if (l < prev) rising = false; prev = l; check(l >= 1 && l <= 15, ""); }
            check(rising && SummonScript.lightLevel(sp, SummonScript.SPAWN_AT) >= SummonScript.lightLevel(sp, SummonScript.TOTAL - 1) && SummonScript.lightLevel(sp, SummonScript.TOTAL) == 0, sp + ": light ramps up, peaks, then goes out");
        }
        check(SummonScript.lightLevel("hush", SummonScript.SPAWN_AT) < SummonScript.lightLevel("auralith", SummonScript.SPAWN_AT), "Hush's altar stays dim, Auralith's blazes");
        check(SummonScript.accent("kilnagog").contains("flame") && SummonScript.accent("nivalune").contains("snow"), "accent particles suit the legendary");

        // ---------------- asset coupling (skipped on a stripped checkout) ----------------
        Path items = Paths.get("src/main/resources/assets/mythlings/items");
        if (Files.isDirectory(items)) {
            Path lang = Paths.get("src/main/resources/assets/mythlings/lang/en_us.json");
            String l = Files.readString(lang);
            for (var r : LegendarySummons.all()) {
                for (String id : new String[]{r.orbId(), r.sigilId(), r.essenceId()}) {
                    check(Files.exists(items.resolve(id + ".json")), id + ": item definition");
                    check(Files.exists(Paths.get("src/main/resources/assets/mythlings/textures/item/" + id + ".png")), id + ": texture");
                    check(l.contains("\"item.mythlings." + id + "\""), id + ": named in lang");
                }
                check(Files.exists(Paths.get("src/main/resources/data/mythlings/recipe/" + r.orbId() + ".json")), r.orbId() + ": has a recipe");
                for (String k : new String[]{"mote", "ring"}) {
                    check(Files.exists(Paths.get("src/main/resources/assets/mythlings/particles/" + r.species() + "_" + k + ".json")), r.species() + "_" + k + ": particle definition");
                    for (int f = 0; f < 4; f++) check(Files.exists(Paths.get("src/main/resources/assets/mythlings/textures/particle/" + r.species() + "_" + k + "_" + f + ".png")), r.species() + "_" + k + "_" + f + ": frame");
                }
            }
        }
        System.out.println("\nSUMMON PASSED");
    }
}
