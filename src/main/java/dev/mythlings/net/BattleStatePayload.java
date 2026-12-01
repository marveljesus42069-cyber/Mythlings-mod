package dev.mythlings.net;

import dev.mythlings.Mythlings;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Server -> client: the turn-based battle screen state, packed by core/TeamView.encode(). UNCOMPILED. */
public record BattleStatePayload(String data) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<BattleStatePayload> TYPE = new CustomPacketPayload.Type<>(Mythlings.id("battle_state"));
    public static final StreamCodec<RegistryFriendlyByteBuf, BattleStatePayload> CODEC = StreamCodec.composite(
            ByteBufCodecs.STRING_UTF8, BattleStatePayload::data, BattleStatePayload::new);
    @Override public CustomPacketPayload.Type<? extends CustomPacketPayload> type() { return TYPE; }
}
