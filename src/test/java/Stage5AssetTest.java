import dev.mythlings.core.*;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.nio.file.*;
import java.util.*;

/** Asset checks for forms + items. Run from the repo root. */
public class Stage5AssetTest {
    static void check(boolean ok, String m) { if (!ok) throw new AssertionError(m); System.out.println("ok  " + m); }
    static final Path RES = Paths.get("src/main/resources/assets/mythlings");

    static int parts(String id) throws Exception {
        String t = Files.readString(RES.resolve("mythling_models/" + id + ".json")); int n = 0, i = 0;
        while ((i = t.indexOf("\"name\"", i)) >= 0) { n++; i += 6; } return n;
    }
    static int tex(String id) throws Exception {
        String t = Files.readString(RES.resolve("mythling_models/" + id + ".json"));
        int i = t.indexOf("\"texW\""); return Integer.parseInt(t.substring(i + 7, t.indexOf(',', i)).trim());
    }

    public static void main(String[] a) throws Exception {
        Set<Integer> hashes = new HashSet<>();
        for (Form f : Form.all()) {
            Species base = Species.byId(f.baseId());
            check(Files.exists(RES.resolve("mythling_models/" + f.id() + ".json")), f.id() + ": model exists");
            check(tex(f.id()) == tex(base.id()), f.id() + ": shares texture size with " + base.id() + " (needed for the merged model)");
            check(parts(f.id()) >= (base.legendary() ? parts(base.id()) : parts(base.id()) * 2), f.id() + ": far more detailed than base (" + parts(f.id()) + " vs " + parts(base.id()) + " parts)");
            BufferedImage n = ImageIO.read(RES.resolve("textures/entity/" + f.id() + ".png").toFile());
            BufferedImage sh = ImageIO.read(RES.resolve("textures/entity/" + f.id() + "_shiny.png").toFile());
            BufferedImage bn = ImageIO.read(RES.resolve("textures/entity/" + base.id() + ".png").toFile());
            int w = n.getWidth(), h = n.getHeight(), opaque = 0, diff = 0, vsBase = 0;
            for (int y = 0; y < h; y++) for (int x = 0; x < w; x++) {
                int p = n.getRGB(x, y);
                if ((p >>> 24) != 0) { opaque++; if (p != sh.getRGB(x, y)) diff++; if (p != bn.getRGB(x, y)) vsBase++; }
            }
            check(diff > opaque * 0.5, f.id() + ": shiny form clearly differs (" + diff + "/" + opaque + ")");
            check(vsBase > opaque * 0.5, f.id() + ": form texture is not the base texture");
            check(hashes.add(Arrays.hashCode(n.getRGB(0, 0, w, h, null, 0, w))), f.id() + ": texture unique");
        }
        for (String item : new String[]{"mega_core", "max_crystal"}) {
            check(Files.exists(RES.resolve("textures/item/" + item + ".png")), item + ": icon");
            check(Files.exists(RES.resolve("items/" + item + ".json")) && Files.exists(RES.resolve("models/item/" + item + ".json")), item + ": item + model json");
            String recipe = Files.readString(Paths.get("src/main/resources/data/mythlings/recipe/" + item + ".json"));
            check(recipe.contains("\"mythlings:" + item + "\""), item + ": recipe makes it");
            check(recipe.contains("minecraft:nether_star") || recipe.contains("minecraft:heavy_core"), item + ": recipe needs a rare ingredient");
            check(recipe.contains("mythlings:mythlite_ingot") || recipe.contains("mythlings:mythlite_block"), item + ": recipe needs Mythlite (the late-game gate, not a level requirement)");
            check(Files.readString(RES.resolve("lang/en_us.json")).contains("item.mythlings." + item), item + ": named in lang");
        }
        check(Files.readString(RES.resolve("lang/en_us.json")).contains("form.mythlings.max_lumbershrug"), "form names in lang");
        System.out.println("STAGE5 ASSETS PASSED");
    }
}
