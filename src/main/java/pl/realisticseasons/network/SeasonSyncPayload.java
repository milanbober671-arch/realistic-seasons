package pl.realisticseasons.network;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import pl.realisticseasons.RealisticSeasons;

public record SeasonSyncPayload(int season, int day, int length, long ticksRemaining, float progress, long totalDay,
		int weather, float wind, float windAngle, int[] lengths) implements CustomPayload {
	public static final CustomPayload.Id<SeasonSyncPayload> ID = new CustomPayload.Id<>(RealisticSeasons.id("season"));
	public static final PacketCodec<RegistryByteBuf, SeasonSyncPayload> CODEC =
			CustomPayload.codecOf(SeasonSyncPayload::write, SeasonSyncPayload::read);

	private void write(RegistryByteBuf buf) {
		buf.writeVarInt(season);
		buf.writeVarInt(day);
		buf.writeVarInt(length);
		buf.writeVarLong(ticksRemaining);
		buf.writeFloat(progress);
		buf.writeVarLong(totalDay);
		buf.writeVarInt(weather);
		buf.writeFloat(wind);
		buf.writeFloat(windAngle);
		buf.writeIntArray(lengths);
	}

	private static SeasonSyncPayload read(RegistryByteBuf buf) {
		return new SeasonSyncPayload(buf.readVarInt(), buf.readVarInt(), buf.readVarInt(), buf.readVarLong(),
				buf.readFloat(), buf.readVarLong(), buf.readVarInt(), buf.readFloat(), buf.readFloat(), buf.readIntArray());
	}

	@Override
	public CustomPayload.Id<SeasonSyncPayload> getId() {
		return ID;
	}
}
