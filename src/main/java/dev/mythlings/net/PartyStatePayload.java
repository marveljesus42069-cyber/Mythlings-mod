package dev.mythlings.net;

import dev.mythlings.Mythlings;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

import java.util.List;

/** Server -> client: which of the player's Mythlings are out right now (max PartyRules.MAX_OUT), and whether to open the screen. UNCOMPILED. */
public record PartyStatePayload(boolean open, List<Entry> out) implements CustomPacketPayload {
    public record Entry(String uuid, String species, int level, float hp, float maxHp, String move, int bond, boolean shiny, boolean canRide) {}

    public static final CustomPacketPayload.Type<PartyStatePayload> TYPE = new CustomPacketPayload.Type<>(Mythlings.id("party_state"));
    private static final StreamCodec<RegistryFriendlyByteBuf, Entry> ENTRY = StreamCodec.composite(
            ByteBufCodecs.STRING_UTF8, Entry::uuid,
            ByteBufCodecs.STRING_UTF8, Entry::species,
            ByteBufCodecs.VAR_INT, Entry::level,
            ByteBufCodecs.FLOAT, Entry::hp,
            ByteBufCodecs.FLOAT, Entry::maxHp,
            ByteBufCodecs.STRING_UTF8, Entry::move,
            ByteBufCodecs.VAR_INT, Entry::bond,
            ByteBufCodecs.BOOL, Entry::shiny,
            ByteBufCodecs.BOOL, Entry::canRide,
            Entry::new);
    public static final StreamCodec<RegistryFriendlyByteBuf, PartyStatePayload> CODEC = StreamCodec.composite(
            ByteBufCodecs.BOOL, PartyStatePayload::open,
            ENTRY.apply(ByteBufCodecs.list()), PartyStatePayload::out,
            PartyStatePayload::new);

    @Override public CustomPacketPayload.Type<? extends CustomPacketPayload> type() { return TYPE; }
}
