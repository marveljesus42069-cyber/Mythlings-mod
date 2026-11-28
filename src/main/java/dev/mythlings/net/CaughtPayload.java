package dev.mythlings.net;

import dev.mythlings.Mythlings;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

import java.util.List;

/** Server -> client: the species this player has caught (drives the visual-only caught marker above Mythlings). */
public record CaughtPayload(List<String> species) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<CaughtPayload> TYPE = new CustomPacketPayload.Type<>(Mythlings.id("caught"));
    public static final StreamCodec<RegistryFriendlyByteBuf, CaughtPayload> CODEC =
            ByteBufCodecs.STRING_UTF8.apply(ByteBufCodecs.list()).map(CaughtPayload::new, CaughtPayload::species).cast();

    @Override public CustomPacketPayload.Type<? extends CustomPacketPayload> type() { return TYPE; }
}
