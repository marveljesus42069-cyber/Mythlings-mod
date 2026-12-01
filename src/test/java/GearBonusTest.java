import dev.mythlings.core.GearBonus;
import java.nio.file.*;

/** Mythlite gear numbers + asset completeness. Run from the repo root. */
public class GearBonusTest {
    static void check(boolean ok, String m) { if (!ok) throw new AssertionError(m); System.out.println("ok  " + m); }
    static boolean near(float a, float b) { return Math.abs(a - b) < 1e-5f; }
    static final String[] ITEMS = {"mythlite_helmet", "mythlite_chestplate", "mythlite_leggings", "mythlite_boots", "mythlite_sword",
            "mythlite_pickaxe", "mythlite_axe", "mythlite_shovel", "mythlite_hoe", "mythlite_wings", "mythling_tracker"};

    public static void main(String[] a) throws Exception {
        check(near(GearBonus.takenMult(0), 1f), "no armor: full damage");
        check(near(GearBonus.takenMult(4), 0.80f), "full set: exactly 20% less damage from Mythlings");
        check(near(GearBonus.takenMult(2), 0.90f), "two pieces: 10% less");
        check(near(GearBonus.takenMult(9), 0.80f) && near(GearBonus.takenMult(-3), 1f), "piece count is clamped");
        check(near(GearBonus.dealtMult(true), 1.2f) && near(GearBonus.dealtMult(false), 1f), "Mythlite weapon: +20% vs Mythlings");

        Path res = Paths.get("src/main/resources"), as = res.resolve("assets/mythlings"), da = res.resolve("data/mythlings");
        String lang = Files.readString(as.resolve("lang/en_us.json"));
        for (String i : ITEMS) {
            check(Files.exists(as.resolve("textures/item/" + i + ".png")), i + ": icon");
            check(Files.exists(as.resolve("items/" + i + ".json")) && Files.exists(as.resolve("models/item/" + i + ".json")), i + ": item + model json");
            check(Files.exists(da.resolve("recipe/" + i + ".json")), i + ": recipe");
            check(lang.contains("\"item.mythlings." + i + "\""), i + ": named in lang");
            check(Files.readString(da.resolve("recipe/" + i + ".json")).contains("mythlings:mythlite_ingot"), i + ": needs Mythlite");
        }
        check(Files.exists(as.resolve("equipment/mythlite_wings.json")) && Files.exists(as.resolve("textures/entity/equipment/wings/mythlite_wings.png")), "wings equipment asset + worn texture");
        check(Files.readString(da.resolve("recipe/mythlite_wings.json")).contains("smithing_transform") && Files.readString(da.resolve("recipe/mythlite_wings.json")).contains("mythlite_chestplate") && Files.readString(da.resolve("recipe/mythlite_wings.json")).contains("minecraft:elytra"), "wings: smithing table, chestplate + elytra");
        check(Files.readString(as.resolve("equipment/mythlite_wings.json")).contains("humanoid\"") && Files.readString(as.resolve("equipment/mythlite_wings.json")).contains("wings"), "wings asset renders armor + wings");
        check(Files.exists(as.resolve("equipment/mythlite.json")), "armor equipment asset");
        check(Files.exists(as.resolve("textures/entity/equipment/humanoid/mythlite.png")), "armor layer 1 texture");
        check(Files.exists(as.resolve("textures/entity/equipment/humanoid_leggings/mythlite.png")), "armor layer 2 texture");
        check(Files.exists(da.resolve("tags/item/repairs_mythlite_gear.json")), "repair tag");
        System.out.println("GEAR PASSED");
    }
}
