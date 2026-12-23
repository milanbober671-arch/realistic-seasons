package com.realisticseasons.mixin;

import com.realisticseasons.Crops;
import com.realisticseasons.Season;
import com.realisticseasons.SeasonConfig;
import com.realisticseasons.SeasonState;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BlockBehaviour.BlockStateBase.class)
public abstract class BlockStateRandomTickMixin {
    @Unique
    private static boolean rs$bonusRunning;

    @Inject(method = "randomTick", at = @At("HEAD"), cancellable = true)
    private void rs$noWinterGrowth(ServerLevel level, BlockPos pos, RandomSource random, CallbackInfo ci) {
        if (SeasonState.season() == Season.WINTER && SeasonConfig.is("cropEffects")
                && level.dimension() == Level.OVERWORLD
                && Crops.isCrop((BlockState) (Object) this)) {
            ci.cancel();
        }
    }

    @Inject(method = "randomTick", at = @At("TAIL"))
    private void rs$fasterGrowth(ServerLevel level, BlockPos pos, RandomSource random, CallbackInfo ci) {
        BlockState self = (BlockState) (Object) this;
        if (rs$bonusRunning || !SeasonConfig.is("cropEffects") || level.dimension() != Level.OVERWORLD
                || !Crops.isCrop(self) || random.nextFloat() >= Crops.bonus(SeasonState.season())) {
            return;
        }
        BlockState now = level.getBlockState(pos);
        if (now.getBlock() != self.getBlock() || !now.isRandomlyTicking()) return;
        rs$bonusRunning = true;
        try {
            now.randomTick(level, pos, random);
        } finally {
            rs$bonusRunning = false;
        }
    }
}
