package com.realisticseasons.net;

import com.realisticseasons.RealisticSeasons;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/**
 * Everything the client needs for colours and the HUD. Sent once a second and on every change.
 *
 * @param ticksLeft     world time until the next season
 * @param realTicksLeft server ticks until the next season, assuming 20 TPS and no sleeping
 * @param advancing     false while the advance_time game rule is off
 */
public record SeasonSyncPayload(int season, int day, int length, long ticksLeft, long realTicksLeft,
                                boolean advancing, int temperature, int weather) implements CustomPacketPayload {
    /** New id, so a 1.0.0 client or server never tries to read the longer packet. */
    public static final Type<SeasonSyncPayload> TYPE = new Type<>(RealisticSeasons.id("sync_v2"));

    public static final StreamCodec<RegistryFriendlyByteBuf, SeasonSyncPayload> CODEC = StreamCodec.of(
            (buf, p) -> {
                buf.writeVarInt(p.season);
                buf.writeVarInt(p.day);
                buf.writeVarInt(p.length);
                buf.writeVarLong(p.ticksLeft);
                buf.writeVarLong(p.realTicksLeft);
                buf.writeBoolean(p.advancing);
                buf.writeInt(p.temperature);
                buf.writeVarInt(p.weather);
            },
            buf -> new SeasonSyncPayload(buf.readVarInt(), buf.readVarInt(), buf.readVarInt(), buf.readVarLong(),
                    buf.readVarLong(), buf.readBoolean(), buf.readInt(), buf.readVarInt()));

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
