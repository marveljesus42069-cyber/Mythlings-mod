package dev.mythlings.net;

import dev.mythlings.Mythlings;
import dev.mythlings.core.FxEvent;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Server -> client: one phase of an attack visual (charge-up, release or accent). Sent only to players near the attacker. */
public record FxPayload(String encoded) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<FxPayload> TYPE = new CustomPacketPayload.Type<>(Mythlings.id("attack_fx"));
    public static final StreamCodec<RegistryFriendlyByteBuf, FxPayload> CODEC =
            ByteBufCodecs.STRING_UTF8.map(FxPayload::new, FxPayload::encoded).cast();

    public static FxPayload of(FxEvent e) { return new FxPayload(e.encode()); }
    /** Null when the packet is malformed. */
    public FxEvent event() { return FxEvent.decode(encoded); }

    @Override public CustomPacketPayload.Type<? extends CustomPacketPayload> type() { return TYPE; }
}
