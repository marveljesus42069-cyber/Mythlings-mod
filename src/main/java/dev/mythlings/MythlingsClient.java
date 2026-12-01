package dev.mythlings;

import dev.mythlings.client.MythlingRenderer;
import dev.mythlings.client.ClientCaught;
import dev.mythlings.core.Species;
import dev.mythlings.net.CaughtPayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;

public class MythlingsClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        // Every species has its own model spec + texture pair (normal and shiny).
        for (Species s : Species.all()) {
            EntityRendererRegistry.register(Mythlings.SPECIES_TYPES.get(s.id()), ctx -> new MythlingRenderer(ctx, s));
        }
        ClientPlayNetworking.registerGlobalReceiver(CaughtPayload.TYPE, (payload, ctx) -> ClientCaught.set(payload.species()));
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> ClientCaught.clear());
        // the legendaries' own particles (mote + expanding ring); textures are animated 4-frame sprites
        for (var e : dev.mythlings.world.ModParticles.MOTES.entrySet())
            net.fabricmc.fabric.api.client.particle.v1.ParticleProviderRegistry.getInstance().register(e.getValue(), sprites -> new dev.mythlings.client.MythParticle.Provider(sprites, false));
        for (var e : dev.mythlings.world.ModParticles.RINGS.entrySet())
            net.fabricmc.fabric.api.client.particle.v1.ParticleProviderRegistry.getInstance().register(e.getValue(), sprites -> new dev.mythlings.client.MythParticle.Provider(sprites, true));
        // custom attack particles: one sprite sheet per kind, driven by FxPlayer from the attack_fx packets
        for (var e : dev.mythlings.world.FxParticles.KINDS.entrySet())
            net.fabricmc.fabric.api.client.particle.v1.ParticleProviderRegistry.getInstance().register(e.getValue(), sprites -> new dev.mythlings.client.FxParticle.Provider(sprites));
        ClientPlayNetworking.registerGlobalReceiver(dev.mythlings.net.FxPayload.TYPE, (payload, ctx) -> dev.mythlings.client.FxPlayer.play(payload.event()));
        net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents.END_CLIENT_TICK.register(client -> dev.mythlings.client.FxPlayer.tick());
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> dev.mythlings.client.FxPlayer.reset());
        ClientPlayNetworking.registerGlobalReceiver(dev.mythlings.net.PartyStatePayload.TYPE, (payload, ctx) -> dev.mythlings.client.ClientParty.receive(payload));
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> dev.mythlings.client.ClientParty.clear());
        ClientPlayNetworking.registerGlobalReceiver(dev.mythlings.net.BattleStatePayload.TYPE, (payload, ctx) -> dev.mythlings.client.ClientBattle.receive(payload));
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> dev.mythlings.client.ClientBattle.clear());
        EntityRendererRegistry.register(Mythlings.ORB_PROJECTILE, ThrownItemRenderer::new);
        // quest log, journal screen, hotkeys, giant screen shake
        ClientPlayNetworking.registerGlobalReceiver(dev.mythlings.net.QuestLogPayload.TYPE, (payload, ctx) -> dev.mythlings.client.ClientQuestLog.receive(payload));
        ClientPlayNetworking.registerGlobalReceiver(dev.mythlings.net.DexPayload.TYPE, (payload, ctx) -> dev.mythlings.client.ClientDex.receive(payload));
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> { dev.mythlings.client.ClientQuestLog.clear(); dev.mythlings.client.ClientDex.clear(); });
        dev.mythlings.client.Keys.register();          // if this does not compile on 26.2, comment this one line out (see Keys.java)
        dev.mythlings.client.GiantShake.register();
    }
}
