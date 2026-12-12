import dev.mythlings.core.*;
import java.nio.file.*;

public class MythicTest {
    static void check(boolean ok, String m) { if (!ok) throw new AssertionError(m); }
    public static void main(String[] a) throws Exception {
        int maxLeg = 0, n = 0;
        for (Species s : Species.all()) if (s.rarity() == Rarity.LEGENDARY) maxLeg = Math.max(maxLeg, s.hp() + s.attack() + s.defense() + s.speed());
        for (String id : new String[]{"drakon", "nerox", "vorthrax", "amaterasu", "cheroxa", "eclydrax"}) {
            Species s = Species.byId(id); n++;
            check(s != null && s.mythic() && s.legendary(), id + " is a mythic");
            check(s.hp() + s.attack() + s.defense() + s.speed() > maxLeg, id + " out-stats every legendary");
            check(s.abilityIds().size() == 6, id + " has 5 moves and an ultra");
            check(MythicRelics.forSpecies(id).isPresent(), id + " has a relic");
            check(Rarity.MYTHIC.baseCatchRate < Rarity.LEGENDARY.baseCatchRate, "mythics are hardest to catch");
            check(Files.exists(Paths.get("src/main/resources/assets/mythlings/mythling_models/" + id + ".json")), id + " model");
            check(Files.exists(Paths.get("src/main/resources/assets/mythlings/textures/entity/" + id + ".png")), id + " texture");
            check(Files.exists(Paths.get("src/main/resources/assets/mythlings/textures/item/" + id + "_relic.png")), id + " relic icon");
            check(Files.exists(Paths.get("src/main/resources/data/mythlings/recipe/" + id + "_relic.json")), id + " recipe");
        }
        check(n == 6, "six mythics");
        System.out.println("MYTHIC PASSED");
    }
}
