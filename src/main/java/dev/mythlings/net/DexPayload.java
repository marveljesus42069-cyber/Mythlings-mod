package dev.mythlings.net;

import dev.mythlings.Mythlings;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

import java.util.List;

/** Server -> client: species the player has caught and which of those they own as shiny, for the journal screen. UNCOMPILED. */
public record DexPayload(boolean open, List<String> caught, List<String> shiny) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<DexPayload> TYPE = new CustomPacketPayload.Type<>(Mythlings.id("dex"));
    public static final StreamCodec<RegistryFriendlyByteBuf, DexPayload> CODEC = StreamCodec.composite(
            ByteBufCodecs.BOOL, DexPayload::open,
            ByteBufCodecs.STRING_UTF8.apply(ByteBufCodecs.list()), DexPayload::caught,
            ByteBufCodecs.STRING_UTF8.apply(ByteBufCodecs.list()), DexPayload::shiny,
            DexPayload::new);
    @Override public CustomPacketPayload.Type<? extends CustomPacketPayload> type() { return TYPE; }
}
