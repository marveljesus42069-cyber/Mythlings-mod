package dev.mythlings.client;

import com.google.gson.Gson;
import com.google.gson.annotations.SerializedName;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.*;

/**
 * Model description loaded from assets/mythlings/mythling_models/<species>.json.
 * The same JSON drives texture generation (tools/gen_assets.py), so UVs always match.
 *
 * Authoring coordinates (pixels): x sideways, y UP from the ground, z FORWARD.
 * They are converted to Minecraft model space here (y down from 24, front is -z).
 */
public final class ModelSpec {
    public static final class Part {
        public String name; public String parent; public String role;
        public float[] at = {0, 0, 0};      // pivot in authoring coords (absolute)
        public float[] box = {0, 0, 0, 1, 1, 1}; // ox, oy, oz, w, h, d relative to pivot
        public float[] rot = {0, 0, 0};     // degrees
        public int[] uv = {0, 0};
        @SerializedName("phase") public float phase = 0f;
    }
    public int texW = 64, texH = 64;
    public List<Part> parts = new ArrayList<>();

    private static final Gson GSON = new Gson();
    private static final Map<String, ModelSpec> CACHE = new HashMap<>();

    public static synchronized ModelSpec load(String species) {
        return CACHE.computeIfAbsent(species, id -> {
            String path = "/assets/mythlings/mythling_models/" + id + ".json";
            try (var in = ModelSpec.class.getResourceAsStream(path)) {
                if (in == null) throw new IllegalStateException("Missing model spec " + path);
                try (Reader r = new InputStreamReader(in, StandardCharsets.UTF_8)) { return GSON.fromJson(r, ModelSpec.class); }
            } catch (java.io.IOException e) { throw new IllegalStateException(e); }
        });
    }

    /**
     * Builds ONE layer holding every variant (base body + each form body) as sibling groups named "v_<id>".
     * Part names are prefixed "<id>/" so they stay unique. Parts must list parents before children (the generator guarantees it)
     * and all variants of a species share one texture size (the generator guarantees that too).
     */
    public static LayerDefinition toLayer(Map<String, ModelSpec> variants) {
        MeshDefinition mesh = new MeshDefinition();
        int tw = 0, th = 0;
        for (Map.Entry<String, ModelSpec> ve : variants.entrySet()) {
            String vid = ve.getKey(); ModelSpec spec = ve.getValue();
            tw = Math.max(tw, spec.texW); th = Math.max(th, spec.texH);
            PartDefinition group = mesh.getRoot().addOrReplaceChild("v_" + vid, CubeListBuilder.create(), PartPose.ZERO);
            Map<String, PartDefinition> defs = new HashMap<>();
            Map<String, Part> specs = new HashMap<>();
            for (Part p : spec.parts) {
                PartDefinition parent = p.parent == null ? group : defs.get(p.parent);
                Part pp = p.parent == null ? null : specs.get(p.parent);
                float dx = p.at[0] - (pp == null ? 0 : pp.at[0]);
                float dy = pp == null ? 24f - p.at[1] : pp.at[1] - p.at[1];
                float dz = -(p.at[2] - (pp == null ? 0 : pp.at[2]));
                CubeListBuilder cubes = CubeListBuilder.create().texOffs(p.uv[0], p.uv[1]).addBox(
                        p.box[0], -(p.box[1] + p.box[4]), -(p.box[2] + p.box[5]), p.box[3], p.box[4], p.box[5]);
                PartPose pose = PartPose.offsetAndRotation(dx, dy, dz,
                        (float) Math.toRadians(p.rot[0]), (float) Math.toRadians(p.rot[1]), (float) Math.toRadians(p.rot[2]));
                defs.put(p.name, parent.addOrReplaceChild(vid + "/" + p.name, cubes, pose));
                specs.put(p.name, p);
            }
        }
        return LayerDefinition.create(mesh, tw, th);
    }
}
