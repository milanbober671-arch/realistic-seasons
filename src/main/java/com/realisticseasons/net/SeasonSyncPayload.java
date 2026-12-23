package com.realisticseasons.net;

import com.realisticseasons.RealisticSeasons;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record SeasonSyncPayload(int season, int day) implements CustomPacketPayload {
    public static final Type<SeasonSyncPayload> TYPE = new Type<>(RealisticSeasons.id("sync"));

    public static final StreamCodec<RegistryFriendlyByteBuf, SeasonSyncPayload> CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, SeasonSyncPayload::season,
            ByteBufCodecs.VAR_INT, SeasonSyncPayload::day,
            SeasonSyncPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
