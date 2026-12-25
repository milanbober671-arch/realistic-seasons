package pl.realisticseasons.network;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import pl.realisticseasons.RealisticSeasons;

public record PlayerClimatePayload(float ambient, float body, int weather, int climate, float soilMoisture)
		implements CustomPayload {
	public static final CustomPayload.Id<PlayerClimatePayload> ID = new CustomPayload.Id<>(RealisticSeasons.id("player_climate"));
	public static final PacketCodec<RegistryByteBuf, PlayerClimatePayload> CODEC =
			CustomPayload.codecOf(PlayerClimatePayload::write, PlayerClimatePayload::read);

	private void write(RegistryByteBuf buf) {
		buf.writeFloat(ambient);
		buf.writeFloat(body);
		buf.writeVarInt(weather);
		buf.writeVarInt(climate);
		buf.writeFloat(soilMoisture);
	}

	private static PlayerClimatePayload read(RegistryByteBuf buf) {
		return new PlayerClimatePayload(buf.readFloat(), buf.readFloat(), buf.readVarInt(), buf.readVarInt(), buf.readFloat());
	}

	@Override
	public CustomPayload.Id<PlayerClimatePayload> getId() {
		return ID;
	}
}
