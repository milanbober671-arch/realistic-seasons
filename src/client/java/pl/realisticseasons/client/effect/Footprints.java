package pl.realisticseasons.client.effect;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.SnowBlock;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.math.BlockPos;
import pl.realisticseasons.client.ClientConfig;
import pl.realisticseasons.registry.ModParticles;
import pl.realisticseasons.registry.ModSounds;

/** Leaves alternating prints behind every player walking on snow. */
public final class Footprints {
	private record Step(double x, double z, boolean left) {
	}

	private static final Map<UUID, Step> LAST = new HashMap<>();

	private Footprints() {
	}

	public static void reset() {
		LAST.clear();
	}

	public static void tick(MinecraftClient client) {
		if (!ClientConfig.get().footprints) {
			return;
		}
		for (PlayerEntity player : client.world.getPlayers()) {
			if (!player.isOnGround() || player.isSpectator() || player.squaredDistanceTo(client.player) > 1024) {
				continue;
			}
			Step last = LAST.get(player.getUuid());
			if (last == null) {
				LAST.put(player.getUuid(), new Step(player.getX(), player.getZ(), false));
				continue;
			}
			double dx = player.getX() - last.x();
			double dz = player.getZ() - last.z();
			double moved = dx * dx + dz * dz;
			if (moved < 0.45) {
				continue;
			}
			double length = Math.sqrt(moved);
			boolean left = !last.left();
			LAST.put(player.getUuid(), new Step(player.getX(), player.getZ(), left));
			if (length > 4) {
				continue; // teleported
			}
			BlockPos pos = BlockPos.ofFloored(player.getX(), player.getY() + 0.01, player.getZ());
			BlockState at = client.world.getBlockState(pos);
			double surface;
			if (at.isOf(Blocks.SNOW)) {
				surface = pos.getY() + at.get(SnowBlock.LAYERS) / 8.0;
			} else if (client.world.getBlockState(pos.down()).isOf(Blocks.SNOW_BLOCK)) {
				surface = player.getY();
			} else {
				continue;
			}
			double side = left ? 0.14 : -0.14;
			double x = player.getX() - dz / length * side;
			double z = player.getZ() + dx / length * side;
			float yaw = (float) Math.atan2(dx, dz);
			// The particle reads its heading from the velocity argument.
			client.world.addParticleClient(ModParticles.FOOTPRINT, x, surface + 0.012, z, yaw, 0, 0);
			client.world.playSoundClient(x, surface, z, ModSounds.SNOW_CRUNCH, SoundCategory.PLAYERS, 0.35f,
					0.85f + client.world.getRandom().nextFloat() * 0.3f, false);
		}
	}
}
