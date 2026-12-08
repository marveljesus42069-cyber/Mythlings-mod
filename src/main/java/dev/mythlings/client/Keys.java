package dev.mythlings.client;

import com.mojang.blaze3d.platform.InputConstants;
import dev.mythlings.Mythlings;
import dev.mythlings.net.KeyActionPayload;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.KeyMapping;

/**
 * Hotkeys: G party screen, J quest log, H whistle (sneak + H also climbs on), K journal. All rebindable in Controls. They only send a
 * KeyActionPayload; the server does the work. UNCOMPILED: the KeyMapping constructor / Category / KeyMappingHelper signatures are the part of this
 * file most likely to need a one-line fix on 26.2 (if it will not compile, comment out Keys.register() in MythlingsClient: nothing else depends on it).
 */
public final class Keys {
    private Keys() {}
    private static KeyMapping party, quests, whistle, journal;
    private static final KeyMapping[] moves = new KeyMapping[6];

    public static void register() {
        KeyMapping.Category cat = KeyMapping.Category.register(Mythlings.id("main"));
        party = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.mythlings.party", InputConstants.Type.KEYSYM, InputConstants.KEY_G, cat));
        quests = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.mythlings.quests", InputConstants.Type.KEYSYM, InputConstants.KEY_J, cat));
        whistle = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.mythlings.whistle", InputConstants.Type.KEYSYM, InputConstants.KEY_H, cat));
        journal = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.mythlings.journal", InputConstants.Type.KEYSYM, InputConstants.KEY_K, cat));
        int[] mk = {InputConstants.KEY_Z, InputConstants.KEY_X, InputConstants.KEY_C, InputConstants.KEY_V, InputConstants.KEY_B, InputConstants.KEY_N};   // moves 1-5 and the Ultra, cast while riding
        for (int i = 0; i < 6; i++) moves[i] = KeyMappingHelper.registerKeyMapping(new KeyMapping(i < 5 ? "key.mythlings.move" + (i + 1) : "key.mythlings.ultra", InputConstants.Type.KEYSYM, mk[i], cat));
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            if (mc.player == null) return;
            for (int i = 0; i < 6; i++) while (moves[i].consumeClick()) ClientPlayNetworking.send(new KeyActionPayload(KeyActionPayload.RIDE_MOVE, i));
            while (party.consumeClick()) ClientPlayNetworking.send(new KeyActionPayload(KeyActionPayload.OPEN_PARTY, 0));
            while (quests.consumeClick()) ClientPlayNetworking.send(new KeyActionPayload(KeyActionPayload.OPEN_QUESTS, 0));
            while (journal.consumeClick()) ClientPlayNetworking.send(new KeyActionPayload(KeyActionPayload.OPEN_DEX, 0));
            while (whistle.consumeClick()) ClientPlayNetworking.send(new KeyActionPayload(KeyActionPayload.WHISTLE, mc.player.isShiftKeyDown() ? 1 : 0));
        });
    }
}
