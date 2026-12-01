package dev.mythlings.client;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.mythlings.Mythlings;
import dev.mythlings.core.Form;
import dev.mythlings.core.LevelBadge;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import dev.mythlings.core.Species;
import dev.mythlings.entity.MythlingEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * One renderer class; each species instantiates it with its own bodies. The base body and every Mega/MAX body live in ONE
 * model; the active variant (synced from the entity) decides which group is drawn and which texture (normal or shiny) is used.
 */
public class MythlingRenderer extends MobRenderer<MythlingEntity, MythlingRenderState, MythlingModel> {
    private final Map<String, Identifier> normal = new HashMap<>(), shiny = new HashMap<>();
    private final float sizeUp;

    public MythlingRenderer(EntityRendererProvider.Context ctx, Species s) {
        super(ctx, new MythlingModel(variantsOf(s), s.moveStyle(), s.legendary()), Math.max(0.25f, s.width() * 0.45f));
        this.sizeUp = Species.sizeUp(s.id());
        for (String id : variantsOf(s).keySet()) {
            normal.put(id, Mythlings.id("textures/entity/" + id + ".png"));
            shiny.put(id, Mythlings.id("textures/entity/" + id + "_shiny.png"));
        }
    }

    private static Map<String, ModelSpec> variantsOf(Species s) {
        Map<String, ModelSpec> v = new LinkedHashMap<>();
        v.put(s.id(), ModelSpec.load(s.id()));
        for (Form f : Form.forSpecies(s.id())) v.put(f.id(), ModelSpec.load(f.id()));
        return v;
    }

    @Override public MythlingRenderState createRenderState() { return new MythlingRenderState(); }

    @Override
    public void extractRenderState(MythlingEntity e, MythlingRenderState state, float partialTick) {
        super.extractRenderState(e, state, partialTick);
        state.shiny = e.isShiny();
        state.variant = e.variantId();
        state.animStyle = e.animStyle();
        state.animT = e.animProgress(partialTick);
        state.hurt = e.hurtDuration > 0 ? Math.max(0f, e.hurtTime - partialTick) / (float) e.hurtDuration : 0f;
        state.vy = (float) e.getDeltaMovement().y;
        state.inWater = e.isInWater();
        state.airborne = !e.onGround() && !state.inWater;
        state.capture = e.captureSeq();
        state.captureT = e.captureTime(partialTick);
        state.ridden = e.isBeingRidden();
        state.ridePhase = state.ridden ? e.ridePhase() : dev.mythlings.core.RidePhase.GROUND;
        state.rideT = e.rideProgress(partialTick);
        state.rideSprint = state.ridden && e.rideSprinting();
        state.carry = e.carryStyle().ordinal();   // 0 none, 1 shoulder, 2 arms
    }

    // ---- Visual-only nameplate: caught marker, name, tier-coloured level and level pips ----
    @Override
    protected boolean shouldShowName(MythlingEntity e, double distanceToCameraSq) {
        return distanceToCameraSq < 24 * 24 && !e.isInvisible() && e.captureSeq() == null;
    }

    @Override
    protected Component getNameTag(MythlingEntity e) {
        boolean caught = ClientCaught.has(e.species().id());
        LevelBadge.Tier tier = LevelBadge.tier(e.mythLevel());
        Style tierStyle = Style.EMPTY.withColor(tier.rgb());
        MutableComponent c = Component.empty();
        c.append(Component.literal(String.valueOf(LevelBadge.caughtGlyph(caught)))
                .withStyle(Style.EMPTY.withColor(caught ? LevelBadge.CAUGHT_RGB : LevelBadge.NOT_CAUGHT_RGB)));
        c.append(Component.literal(" ")).append(e.baseName());
        if (e.isShiny()) c.append(Component.literal(" \u2726").withStyle(Style.EMPTY.withColor(0xFFE066)));
        c.append(Component.literal("  " + LevelBadge.label(e.mythLevel())).withStyle(tierStyle));
        c.append(Component.literal(" " + LevelBadge.pips(e.mythLevel())).withStyle(tierStyle));
        c.append(Component.literal("  " + dev.mythlings.core.HealthBar.bar(e.getHealth(), e.getMaxHealth()))
                .withStyle(Style.EMPTY.withColor(dev.mythlings.core.HealthBar.rgb(e.getHealth(), e.getMaxHealth()))));
        return c;
    }

    /** Form models are authored at final world size, so cancel the entity SCALE (which only exists for hitbox and reach). */
    @Override
    protected void scale(MythlingRenderState state, PoseStack poseStack) {
        // Carried by a player: sit lower than the default passenger point (the top of the head). Local frame: +z forward, -x to the player's right. Tune in game.
        if (state.carry == 1) poseStack.translate(-0.42f, -0.62f, 0.02f);       // shoulder
        else if (state.carry == 2) poseStack.translate(0.0f, -1.05f, 0.55f);    // held in the arms
        if (state.scale != 0f && state.scale != 1f) { float inv = 1f / state.scale; poseStack.scale(inv, inv, inv); }
        if (sizeUp != 1f) poseStack.scale(sizeUp, sizeUp, sizeUp);          // models are authored small; every Mythling is at least 2 blocks tall (Species.sizeUp)
    }

    @Override
    public Identifier getTextureLocation(MythlingRenderState state) {
        return (state.shiny ? shiny : normal).get(state.variant);
    }
}
