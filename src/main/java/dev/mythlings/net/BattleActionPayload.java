package dev.mythlings.net;

import dev.mythlings.Mythlings;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Client -> server: the player's pick in a turn-based battle. choice = move index 0..3, or -1 to run. UNCOMPILED. */
public record BattleActionPayload(int choice) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<BattleActionPayload> TYPE = new CustomPacketPayload.Type<>(Mythlings.id("battle_action"));
    public static final StreamCodec<RegistryFriendlyByteBuf, BattleActionPayload> CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, BattleActionPayload::choice, BattleActionPayload::new);
    @Override public CustomPacketPayload.Type<? extends CustomPacketPayload> type() { return TYPE; }
}
