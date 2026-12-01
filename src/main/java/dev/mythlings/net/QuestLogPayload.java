package dev.mythlings.net;

import dev.mythlings.Mythlings;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

import java.util.List;

/**
 * Server -> client: the quest log as plain text rows, split on '|' by the screen. Rows:
 * H|header text, D|index|title|text|have|need|claimed(0/1)|reward, T|title|text|have|need|ready(0/1), C|title|text|have|need|state. UNCOMPILED.
 */
public record QuestLogPayload(boolean open, List<String> rows) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<QuestLogPayload> TYPE = new CustomPacketPayload.Type<>(Mythlings.id("quest_log"));
    public static final StreamCodec<RegistryFriendlyByteBuf, QuestLogPayload> CODEC = StreamCodec.composite(
            ByteBufCodecs.BOOL, QuestLogPayload::open,
            ByteBufCodecs.STRING_UTF8.apply(ByteBufCodecs.list()), QuestLogPayload::rows,
            QuestLogPayload::new);
    @Override public CustomPacketPayload.Type<? extends CustomPacketPayload> type() { return TYPE; }
}
