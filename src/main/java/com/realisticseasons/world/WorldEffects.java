package com.realisticseasons.world;

import com.realisticseasons.Season;
import com.realisticseasons.SeasonConfig;
import com.realisticseasons.SeasonData;
import com.realisticseasons.SeasonState;
import com.realisticseasons.block.FallenLeavesBlock;
import com.realisticseasons.block.ModBlocks;
import com.realisticseasons.util.Noise;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ColorParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;

/**
 * Changes the world gradually: a few random columns around each player per tick,
 * with a global cap, and only in chunks that are already loaded.
 */
public final class WorldEffects {
    private static final int RADIUS = 48;
    private static final int PER_PLAYER = 40;
    private static final int MAX_PER_TICK = 240;
    private static final Block[] FLOWERS = {
            Blocks.DANDELION, Blocks.POPPY, Blocks.CORNFLOWER, Blocks.OXEYE_DAISY, Blocks.AZURE_BLUET
    };

    private WorldEffects() {}

    public static void tick(ServerLevel level) {
        SeasonData data = SeasonData.get(level.getServer());
        Season season = SeasonState.season();
        updateSnowDepth(level, data, season);

        var players = level.players();
        if (players.isEmpty()) return;
        int samples = Math.min(PER_PLAYER, MAX_PER_TICK / players.size());
        RandomSource random = level.getRandom();

        for (ServerPlayer player : players) {
            if (player.isSpectator()) continue;
            for (int i = 0; i < samples; i++) {
                int x = player.getBlockX() + random.nextInt(RADIUS * 2 + 1) - RADIUS;
                int z = player.getBlockZ() + random.nextInt(RADIUS * 2 + 1) - RADIUS;
                if (!level.hasChunk(x >> 4, z >> 4)) continue;
                column(level, data, season, x, z, random);
            }
        }
    }

    private static void updateSnowDepth(ServerLevel level, SeasonData data, Season season) {
        float depth = data.snowDepth();
        if (season == Season.WINTER) {
            // Starts with a thin cover, grows while it snows.
            if (depth < 1.0F) depth += 1.0F / 3000.0F;
            if (level.isRaining()) depth += level.isThundering() ? 1.0F / 2400.0F : 1.0F / 6000.0F;
        } else {
            depth -= season == Season.SPRING ? 1.0F / 6000.0F : 1.0F / 1000.0F;
        }
        data.setSnowDepth(depth);
    }

    private static void column(ServerLevel level, SeasonData data, Season season, int x, int z, RandomSource random) {
        BlockPos pos = new BlockPos(x, level.getHeight(Heightmap.Types.MOTION_BLOCKING, x, z), z);
        BlockPos below = pos.below();
        Biome biome = level.getBiome(pos).value();

        if (season == Season.WINTER) {
            if (biome.getPrecipitationAt(pos, level.getSeaLevel()) != Biome.Precipitation.SNOW) return;
            if (SeasonConfig.is("iceFreezing")) freeze(level, below, random);
            if (SeasonConfig.is("snowAccumulation")) snow(level, data, pos, random);
            return;
        }

        // Thaw, but never in places that are naturally snowy.
        if (biome.getPrecipitationAt(pos, level.getSeaLevel()) != Biome.Precipitation.SNOW) {
            thaw(level, pos, season, random);
        }

        if (season == Season.AUTUMN) {
            if (SeasonConfig.is("leafFall")) {
                dropLeaves(level, x, z, random);
                blow(level, new BlockPos(x, level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z), z), random);
            }
        } else {
            BlockPos ground = new BlockPos(x, level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z), z);
            if (level.getBlockState(ground).is(ModBlocks.FALLEN_LEAVES) && random.nextInt(4) == 0) {
                level.removeBlock(ground, false);
            }
            if (season == Season.SPRING && SeasonConfig.is("springFlowers") && random.nextInt(60) == 0) {
                flower(level, pos, random);
            }
        }
    }

    private static void snow(ServerLevel level, SeasonData data, BlockPos pos, RandomSource random) {
        BlockPos at = level.getBlockState(pos.below()).is(Blocks.SNOW) ? pos.below() : pos;
        BlockState state = level.getBlockState(at);
        if (level.getBrightness(LightLayer.BLOCK, at) >= 10) return;

        int target = Noise.snowTarget(at.getX(), at.getZ(), data.snowDepth());
        if (target == 0) return;

        if (state.is(Blocks.SNOW)) {
            int layers = state.getValue(SnowLayerBlock.LAYERS);
            // While it is not snowing only a thin cover settles.
            int limit = level.isRaining() ? target : Math.min(target, 2);
            if (layers < limit) {
                level.setBlockAndUpdate(at, state.setValue(SnowLayerBlock.LAYERS, layers + 1));
            }
        } else if ((state.isAir() || state.is(ModBlocks.FALLEN_LEAVES))
                && (level.isRaining() || random.nextInt(4) == 0)) {
            BlockState fresh = Blocks.SNOW.defaultBlockState();
            if (fresh.canSurvive(level, at)) level.setBlockAndUpdate(at, fresh);
        }
    }

    private static void freeze(ServerLevel level, BlockPos pos, RandomSource random) {
        BlockState state = level.getBlockState(pos);
        if (!state.is(Blocks.WATER) || !state.getFluidState().isSource()) return;
        if (!level.getBlockState(pos.above()).isAir() || level.getBrightness(LightLayer.BLOCK, pos.above()) >= 10) return;

        boolean edge = false;
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            if (!level.getBlockState(pos.relative(direction)).is(Blocks.WATER)) edge = true;
        }
        // Ice creeps in from the shores first.
        if (edge || random.nextInt(3) == 0) level.setBlockAndUpdate(pos, Blocks.ICE.defaultBlockState());
    }

    private static void thaw(ServerLevel level, BlockPos pos, Season season, RandomSource random) {
        if (season == Season.SPRING && random.nextFloat() > 0.25F + 0.75F * SeasonState.progress()) return;

        BlockPos at = level.getBlockState(pos.below()).is(Blocks.SNOW) ? pos.below() : pos;
        BlockState state = level.getBlockState(at);
        if (state.is(Blocks.SNOW)) {
            int layers = state.getValue(SnowLayerBlock.LAYERS);
            if (layers > 1) level.setBlockAndUpdate(at, state.setValue(SnowLayerBlock.LAYERS, layers - 1));
            else level.removeBlock(at, false);
            return;
        }
        // Only surface ice with water underneath, so ice roads on land stay.
        BlockPos ice = pos.below();
        if (level.getBlockState(ice).is(Blocks.ICE) && level.getBlockState(ice.below()).is(Blocks.WATER)) {
            level.setBlockAndUpdate(ice, Blocks.WATER.defaultBlockState());
        }
    }

    private static void flower(ServerLevel level, BlockPos pos, RandomSource random) {
        if (!level.getBlockState(pos).isAir() || !level.getBlockState(pos.below()).is(Blocks.GRASS_BLOCK)) return;
        int nearby = 0;
        for (BlockPos other : BlockPos.betweenClosed(pos.offset(-3, -1, -3), pos.offset(3, 1, 3))) {
            if (level.getBlockState(other).is(BlockTags.SMALL_FLOWERS) && ++nearby >= 3) return;
        }
        level.setBlockAndUpdate(pos, FLOWERS[random.nextInt(FLOWERS.length)].defaultBlockState());
    }

    private static void dropLeaves(ServerLevel level, int x, int z, RandomSource random) {
        if (random.nextInt(4) != 0) return;
        int top = level.getHeight(Heightmap.Types.MOTION_BLOCKING, x, z);
        if (!level.getBlockState(new BlockPos(x, top - 1, z)).is(BlockTags.LEAVES)) return;

        int gx = x + random.nextInt(5) - 2;
        int gz = z + random.nextInt(5) - 2;
        if (!level.hasChunk(gx >> 4, gz >> 4)) return;
        BlockPos ground = new BlockPos(gx, level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, gx, gz), gz);
        BlockState state = level.getBlockState(ground);

        if (state.is(ModBlocks.FALLEN_LEAVES)) {
            int layers = state.getValue(FallenLeavesBlock.LAYERS);
            if (layers < 4 && random.nextInt(3) == 0) {
                level.setBlockAndUpdate(ground, state.setValue(FallenLeavesBlock.LAYERS, layers + 1));
            }
        } else if (state.isAir()) {
            BlockState fresh = ModBlocks.FALLEN_LEAVES.defaultBlockState();
            if (fresh.canSurvive(level, ground)) level.setBlockAndUpdate(ground, fresh);
        }
    }

    private static void blow(ServerLevel level, BlockPos pos, RandomSource random) {
        BlockPos at = level.getBlockState(pos).is(ModBlocks.FALLEN_LEAVES) ? pos : pos.below();
        BlockState state = level.getBlockState(at);
        if (!state.is(ModBlocks.FALLEN_LEAVES) || random.nextInt(level.isRaining() ? 5 : 12) != 0) return;

        // The wind keeps one direction for a whole day.
        Direction wind = Direction.from2DDataValue((int) Math.floorMod(level.getDayTime() / Season.DAY_TICKS, 4L));
        BlockPos target = at.relative(wind);
        if (!level.hasChunk(target.getX() >> 4, target.getZ() >> 4)) return;
        if (level.getBlockState(target).isAir() && level.getBlockState(target.below()).isAir()) target = target.below();
        if (!level.getBlockState(target).isAir() || !state.canSurvive(level, target)) return;

        level.removeBlock(at, false);
        level.setBlockAndUpdate(target, state);
        level.sendParticles(ColorParticleOption.create(ParticleTypes.TINTED_LEAVES, 0xFFC8701E),
                at.getX() + 0.5, at.getY() + 0.3, at.getZ() + 0.5, 3, 0.3, 0.1, 0.3, 0.02);
    }
}
