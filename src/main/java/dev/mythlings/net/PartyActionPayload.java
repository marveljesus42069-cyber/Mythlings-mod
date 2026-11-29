package dev.mythlings.net;

import dev.mythlings.Mythlings;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Client -> server: a click in the party screen. UNCOMPILED. action: REFRESH, SEND_OUT (a = inventory slot), RECALL (a = Mythling uuid), SET_MOVE (a = uuid, b = move id or "" for Auto), CALL (a = uuid: teleport it to you), MOUNT (a = uuid: call it and climb on), RECALL_ALL. */
public record PartyActionPayload(int action, String a, String b) implements CustomPacketPayload {
    public static final int REFRESH = 0, SEND_OUT = 1, RECALL = 2, SET_MOVE = 3, CALL = 4, MOUNT = 5, RECALL_ALL = 6;
    public static final CustomPacketPayload.Type<PartyActionPayload> TYPE = new CustomPacketPayload.Type<>(Mythlings.id("party_action"));
    public static final StreamCodec<RegistryFriendlyByteBuf, PartyActionPayload> CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, PartyActionPayload::action,
            ByteBufCodecs.STRING_UTF8, PartyActionPayload::a,
            ByteBufCodecs.STRING_UTF8, PartyActionPayload::b,
            PartyActionPayload::new);

    @Override public CustomPacketPayload.Type<? extends CustomPacketPayload> type() { return TYPE; }
}
