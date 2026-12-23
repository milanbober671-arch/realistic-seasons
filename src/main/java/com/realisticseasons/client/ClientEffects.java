package com.realisticseasons.client;

import com.realisticseasons.Season;
import com.realisticseasons.SeasonConfig;
import com.realisticseasons.SeasonState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ColorParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;

public final class ClientEffects {
    private static final int[] LEAF_COLORS = {0xFFD9731A, 0xFFD8B322, 0xFFB83A20, 0xFF8A5A2B};

    private ClientEffects() {}

    static void tick(Minecraft client) {
        ClientLevel level = client.level;
        LocalPlayer player = client.player;
        if (level == null || player == null || level.dimension() != Level.OVERWORLD) {
            Atmosphere.blizzard = 0;
            return;
        }
        if (client.isPaused()) return;

        Season season = SeasonState.season();
        BlockPos head = BlockPos.containing(player.getEyePosition());
        boolean outdoors = level.getHeight(Heightmap.Types.MOTION_BLOCKING, head.getX(), head.getZ()) <= head.getY();
        boolean blizzard = season == Season.WINTER && level.getThunderLevel(1) > 0.2F && level.getRainLevel(1) > 0.2F;

        float goal = blizzard ? (outdoors ? 1.0F : 0.25F) : 0.0F;
        Atmosphere.blizzard += (goal - Atmosphere.blizzard) * 0.05F;

        RandomSource random = level.getRandom();
        if (blizzard && outdoors) {
            for (int i = 0; i < 12; i++) {
                level.addParticle(ParticleTypes.SNOWFLAKE,
                        player.getX() + random.nextInt(24) - 8, player.getY() + random.nextDouble() * 6,
                        player.getZ() + random.nextInt(20) - 10,
                        -0.35, -0.04, 0.05);
            }
        }
        if (season == Season.AUTUMN) fallingLeaves(level, head, random);
        if (season == Season.SUMMER && SeasonConfig.is("heatEffect") && isHot(level, outdoors)) {
            heat(level, player, random);
        }
    }

    static boolean isHot(ClientLevel level, boolean outdoors) {
        long time = Math.floorMod(level.getDayTime(), Season.DAY_TICKS);
        return outdoors && time > 3000 && time < 10000 && level.getRainLevel(1) < 0.1F;
    }

    private static void fallingLeaves(ClientLevel level, BlockPos center, RandomSource random) {
        for (int i = 0; i < 60; i++) {
            BlockPos pos = center.offset(random.nextInt(33) - 16, random.nextInt(17) - 4, random.nextInt(33) - 16);
            BlockState state = level.getBlockState(pos);
            if (state.is(BlockTags.LEAVES) && level.getBlockState(pos.below()).isAir() && random.nextInt(4) == 0) {
                level.addParticle(
                        ColorParticleOption.create(ParticleTypes.TINTED_LEAVES,
                                LEAF_COLORS[random.nextInt(LEAF_COLORS.length)]),
                        pos.getX() + random.nextDouble(), pos.getY() - 0.05, pos.getZ() + random.nextDouble(),
                        0, 0, 0);
            }
        }
    }

    /** Faint rising wisps above the ground; vanilla-safe stand-in for heat haze. */
    private static void heat(ClientLevel level, LocalPlayer player, RandomSource random) {
        if (random.nextInt(3) != 0) return;
        int x = player.getBlockX() + random.nextInt(33) - 16;
        int z = player.getBlockZ() + random.nextInt(33) - 16;
        if (player.distanceToSqr(x, player.getY(), z) < 36) return;
        int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING, x, z);
        level.addParticle(ParticleTypes.WHITE_SMOKE, x + random.nextDouble(), y + 0.1, z + random.nextDouble(),
                0, 0.02, 0);
    }
}
