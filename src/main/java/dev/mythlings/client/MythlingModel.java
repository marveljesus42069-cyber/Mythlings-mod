package dev.mythlings.client;

import dev.mythlings.core.AnimCurves;
import dev.mythlings.core.RidePhase;
import dev.mythlings.core.AnimPose;
import dev.mythlings.core.MoveStyle;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * One model class, many bodies: geometry comes from the species' ModelSpec; motion comes from part roles, the species'
 * MoveStyle and a pure-Java animation layer (core/AnimCurves) that supplies idle personality, locomotion lean/jump,
 * hit reactions and the per-ability attack animations. All of that layers on top of the base gait.
 *
 * Roles: head, legA/legB (opposite phase), wingL/wingR (flap), tail (sway), wave (travelling wiggle, phase),
 *        spin (continuous yaw), roll (continuous roll, like a wheel), orbit (slow counter-yaw),
 *        sway (idle roll), bob (vertical drift, phase).
 * The whole body is posed (pitch/roll/squash/leap) about its own centre, not the model origin, via AnimCurves.originFor.
 */
public class MythlingModel extends EntityModel<MythlingRenderState> {
    private record Anim(ModelPart part, ModelSpec.Part spec, float bx, float by, float bz, float rx, float ry, float rz) {}

    private final MoveStyle style;
    private final boolean legendary;
    private final AnimCurves.Personality personality;
    private final List<Anim> anims = new ArrayList<>();
    private final ModelPart rootPart;
    private final Map<String, ModelPart> groups = new LinkedHashMap<>();   // variant id -> group; only the active one is visible
    private final Map<String, Double> pivotY = new LinkedHashMap<>();      // variant id -> body-centre height in model space

    /** variants: species id first, then each of its forms. */
    public MythlingModel(Map<String, ModelSpec> variants, MoveStyle style, boolean legendary) {
        super(ModelSpec.toLayer(variants).bakeRoot());
        this.style = style; this.legendary = legendary; this.rootPart = this.root;
        this.personality = AnimCurves.Personality.of(variants.keySet().iterator().next(), legendary);
        for (Map.Entry<String, ModelSpec> ve : variants.entrySet()) {
            groups.put(ve.getKey(), rootPart.getChild("v_" + ve.getKey()));
            double top = 4;
            for (ModelSpec.Part p : ve.getValue().parts) top = Math.max(top, p.at[1] + p.box[1] + p.box[4]);
            pivotY.put(ve.getKey(), 24.0 - Math.min(top, 60) * 0.5);
            for (ModelSpec.Part p : ve.getValue().parts) {
                if (p.role == null) continue;
                ModelPart part = find(rootPart, ve.getKey() + "/" + p.name);
                if (part == null) continue;
                anims.add(new Anim(part, p, part.x, part.y, part.z, part.xRot, part.yRot, part.zRot));
            }
        }
    }

    private static ModelPart find(ModelPart from, String name) {
        if (from.hasChild(name)) return from.getChild(name);
        for (ModelPart c : from.getAllParts()) { if (c != from && c.hasChild(name)) return c.getChild(name); }
        return null;
    }

    @Override
    public void setupAnim(MythlingRenderState s) {
        float age = s.ageInTicks, pos = s.walkAnimationPos, spd = Math.min(1f, s.walkAnimationSpeed * 2f);
        boolean moving = spd > 0.02f;
        for (Map.Entry<String, ModelPart> g : groups.entrySet()) g.getValue().visible = g.getKey().equals(s.variant);

        // ---- Layered pose: idle personality + locomotion + hit reaction + ability animation ----
        AnimPose pose;
        if (s.capture != null && s.captureT >= 0f) {
            pose = AnimCurves.capture(s.capture, s.captureT);          // being absorbed into / breaking out of an orb
        } else {
            pose = AnimCurves.idle(personality, age);
            pose.add(AnimCurves.locomotion(spd, s.airborne, s.vy, style));
            if (s.inWater) pose.add(AnimCurves.swim(age, spd));        // swimming posture in any water
            else if (style == MoveStyle.FLOAT) pose.add(AnimCurves.fly(age, spd));   // hovering species bob, bank and keep wings beating
            if (s.hurt > 0f) pose.add(AnimCurves.hurt(s.hurt));
            if (s.animStyle != null) pose.add(AnimCurves.attack(s.animStyle, s.animT));
            if (s.ridden) pose.add(AnimCurves.ride(s.ridePhase, s.rideSprint, s.rideT, s.vy, spd, age));   // takeoff, flight, glide, landing, sprint lean
        }
        // A legendary Mythling now and then rears up and roars when it stands idle: head back, jaw wide, wings flared, chest swelling.
        float roar = 0;
        if (legendary && s.animStyle == null && !s.ridden && !moving && !s.airborne && s.hurt <= 0f && s.capture == null) {
            float c = (age + personality.phase() * 60f) % 520f;
            if (c < 64f) roar = (float) Math.sin(Math.PI * c / 64f);
        }
        if (roar > 0) { pose.pitch -= 0.12 * roar; pose.sy += 0.035 * roar; pose.flare += 0.5 * roar; pose.dy -= 1.0 * roar; }
        float lunge = s.animStyle != null ? (float) Math.sin(Math.PI * Math.min(1f, Math.max(0f, s.animT))) : 0f;   // 0 -> 1 -> 0 over an attack
        float attackBoost = s.animStyle != null ? 1f : 0f;
        boolean flapping = s.ridden && (s.ridePhase == RidePhase.TAKEOFF || s.ridePhase == RidePhase.FLIGHT || s.ridePhase == RidePhase.LANDING);
        boolean gliding = s.ridden && s.ridePhase == RidePhase.GLIDE;
        float flapRate = gliding ? 0.04f : (flapping || moving || attackBoost > 0) ? (flapping ? 1.1f : 0.9f) : 0.15f;   // gliding holds the wings out; flight beats them hard

        // ---- Whole-body gait (as before) ----
        float rootY = 0, rootRoll = 0;
        float stride = switch (style) { case WALK -> 0.7f; case SCUTTLE -> 1.6f; case WADDLE -> 0.5f; case HOP -> 0.9f; case FLOAT -> 0f; };
        if (s.ridden) stride *= s.rideSprint ? 1.9f : 1.2f;   // a sprinting mount's legs really pump
        switch (style) {
            case HOP -> rootY = -Math.abs((float) Math.sin(pos * 0.9f)) * 3.5f * spd;
            case WADDLE -> rootRoll = (float) Math.sin(pos * 0.5f) * 0.12f * spd;
            case SCUTTLE -> rootY = (float) Math.sin(pos * 3.2f) * 0.3f * spd;
            case WALK -> { rootY = -Math.abs((float) Math.sin(pos * stride)) * 1.4f * spd; rootRoll = (float) Math.sin(pos * stride) * 0.025f * spd; }   // weight shifts with every step
            case FLOAT -> rootY = (float) Math.sin(age * 0.08f) * 1.2f;
            default -> { }
        }

        // Pose the whole body about its centre.
        double[] pivot = {0, pivotY.getOrDefault(s.variant, 12.0), 0};
        double sxz = 1 + pose.sxz, sy = 1 + pose.sy;
        float xr = (float) pose.pitch, yr = (float) pose.yaw, zr = (float) (pose.roll + rootRoll);
        double[] o = AnimCurves.originFor(pivot, xr, yr, zr, sxz, sy, sxz, new double[]{0, rootY + pose.dy, -pose.forward});
        rootPart.x = (float) o[0]; rootPart.y = (float) o[1]; rootPart.z = (float) o[2];
        rootPart.xRot = xr; rootPart.yRot = yr; rootPart.zRot = zr;
        rootPart.xScale = (float) sxz; rootPart.yScale = (float) sy; rootPart.zScale = (float) sxz;

        for (Anim a : anims) {
            ModelPart m = a.part;
            m.x = a.bx; m.y = a.by; m.z = a.bz; m.xRot = a.rx; m.yRot = a.ry; m.zRot = a.rz;
            float ph = a.spec.phase;
            switch (a.spec.role) {
                case "head" -> {
                    float calm = 1f - spd;     // an idle Mythling slowly scans its surroundings and nods; walking steadies the head
                    m.yRot = a.ry + (float) Math.toRadians(s.yRot) * 0.8f + (float) pose.headYaw + (float) Math.sin(age * 0.021f + ph) * 0.22f * calm;
                    m.xRot = a.rx + (float) Math.toRadians(s.xRot) * 0.8f + (float) pose.head + (float) Math.sin(age * 0.033f + ph * 2f) * 0.06f * calm - (float) Math.abs(Math.sin(pos * stride)) * 0.05f * spd - 0.45f * roar;
                }
                case "legA" -> m.xRot = a.rx + (float) Math.cos(pos * stride) * 1.2f * spd + (float) pose.tuck - 0.15f * lunge;
                case "legB" -> m.xRot = a.rx - (float) Math.cos(pos * stride) * 1.2f * spd + (float) pose.tuck + 0.15f * lunge;   // front/back legs brace against the strike
                case "wingL" -> m.zRot = a.rz + (float) Math.sin(age * flapRate + ph) * (gliding ? 0.05f : legendary ? 0.45f : 0.7f) + (float) pose.flare;
                case "wingR" -> m.zRot = a.rz - (float) Math.sin(age * flapRate + ph) * (gliding ? 0.05f : legendary ? 0.45f : 0.7f) - (float) pose.flare;
                case "tail" -> {
                    m.yRot = a.ry + (float) Math.sin(age * 0.15f + ph) * 0.3f + (float) pose.tail;
                    if (s.animStyle == dev.mythlings.core.AnimStyle.WHIP) {   // a scorpion-style strike: the tail coils back, then snaps forward over the head
                        float t = Math.min(1f, Math.max(0f, s.animT));
                        m.xRot = a.rx + (t < 0.35f ? -0.07f * (t / 0.35f) : 0.13f * (float) Math.sin(Math.PI * (t - 0.35f) / 0.65f));
                    }
                }
                case "wave" -> m.yRot = a.ry + (float) Math.sin(age * (moving ? 0.55f : 0.12f) - ph) * (moving ? 0.5f : 0.2f) + (float) pose.tail * 0.5f;
                case "spin" -> m.yRot = a.ry + age * 0.08f + ph + (float) pose.spin;
                case "roll" -> m.zRot = a.rz + age * 0.05f + ph + (float) pose.spin;
                case "kneeA" -> m.xRot = a.rx - Math.max(0f, -(float) Math.sin(pos * stride)) * 1.0f * spd - 0.12f * spd;   // lower legs fold up while the leg swings forward
                case "kneeB" -> m.xRot = a.rx - Math.max(0f, (float) Math.sin(pos * stride)) * 1.0f * spd - 0.12f * spd;
                case "jaw" -> m.xRot = a.rx + 0.04f * (float) Math.sin(age * 0.05f + ph) + (s.animStyle != null ? 0.65f * (float) Math.sin(Math.min(1f, s.animT) * Math.PI) : 0f) + (float) Math.max(0, pose.head) * 0.5f + 0.75f * roar;
                case "tail2" -> {
                    m.yRot = a.ry + (float) Math.sin(age * (moving ? 0.3f : 0.1f) - ph) * (moving ? 0.35f : 0.16f) + (float) Math.cos(pos * stride - ph) * 0.18f * spd + (float) pose.tail * 0.6f + (float) Math.sin(age * 0.6f - ph) * 0.18f * roar;
                    float snap = (float) Math.pow(Math.max(0, Math.sin(age * 0.045f + ph * 0.3f)), 12);   // now and then the whole tail whips
                    m.yRot += snap * 0.35f * (1f - spd) * (ph % 2 < 1 ? 1 : -1);
                    m.xRot = a.rx + (float) Math.cos(age * 0.09f - ph * 1.3f) * 0.07f - (float) pose.tail * 0.1f;
                }
                case "neck" -> {
                    m.yRot = a.ry + (float) Math.toRadians(s.yRot) * 0.25f + (float) pose.headYaw * 0.4f + (float) Math.sin(age * 0.035f + ph) * 0.04f;
                    m.xRot = a.rx + (float) Math.toRadians(s.xRot) * 0.2f + (float) pose.head * 0.4f + (float) Math.sin(age * 0.05f + ph) * 0.03f + (float) Math.sin(pos * stride * 2f) * 0.05f * spd - 0.28f * roar + 0.4f * lunge;   // the neck rears for a roar, strikes forward on an attack
                }
                case "wingTipL" -> m.zRot = a.rz + (float) Math.sin(age * flapRate + ph - 0.9f) * (gliding ? 0.05f : 0.55f) + (float) pose.flare * 0.6f;
                case "wingTipR" -> m.zRot = a.rz - (float) Math.sin(age * flapRate + ph - 0.9f) * (gliding ? 0.05f : 0.55f) - (float) pose.flare * 0.6f;
                case "flame" -> { m.zRot = a.rz + (float) Math.sin(age * 0.4f + ph * 3f) * 0.25f; m.xRot = a.rx + (float) Math.cos(age * 0.33f + ph * 2f) * 0.15f; }
                case "pulse" -> { float k = 1f + 0.18f * (float) Math.sin(age * 0.16f + ph); m.xScale = k; m.yScale = k; m.zScale = k; }
                case "breathe" -> { m.yScale = 1f + 0.035f * (float) Math.sin(age * 0.09f + ph); m.xScale = 1f + 0.02f * (float) Math.sin(age * 0.09f + ph); }
                case "blink" -> { float c = (age * 0.0125f + ph * 0.37f) % 1f; float k = c > 0.94f ? 0.08f : 1f; m.yScale = k; }   // a quick blink every few seconds
                case "orbit" -> m.yRot = a.ry - age * 0.03f + ph - (float) pose.spin * 0.5f;
                case "sway" -> m.zRot = a.rz + (float) Math.sin(age * 0.1f + ph) * 0.12f;
                case "bob" -> m.y = a.by + (float) Math.sin(age * 0.07f + ph) * 1.5f;
                default -> { }
            }
        }
    }
}
