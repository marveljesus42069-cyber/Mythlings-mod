package dev.mythlings.net;

import dev.mythlings.Mythlings;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Client -> server: a hotkey or a button in the quest log. OPEN_PARTY, OPEN_QUESTS, WHISTLE (arg 1 = also climb on), OPEN_DEX, CLAIM_DAILY (arg = quest index). UNCOMPILED. */
public record KeyActionPayload(int action, int arg) implements CustomPacketPayload {
    public static final int OPEN_PARTY = 0, OPEN_QUESTS = 1, WHISTLE = 2, OPEN_DEX = 3, CLAIM_DAILY = 4, RIDE_MOVE = 5;   // RIDE_MOVE: arg 0..4 = regular move, 5 = Ultra, cast from the saddle
    public static final CustomPacketPayload.Type<KeyActionPayload> TYPE = new CustomPacketPayload.Type<>(Mythlings.id("key_action"));
    public static final StreamCodec<RegistryFriendlyByteBuf, KeyActionPayload> CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, KeyActionPayload::action,
            ByteBufCodecs.VAR_INT, KeyActionPayload::arg,
            KeyActionPayload::new);
    @Override public CustomPacketPayload.Type<? extends CustomPacketPayload> type() { return TYPE; }
}
