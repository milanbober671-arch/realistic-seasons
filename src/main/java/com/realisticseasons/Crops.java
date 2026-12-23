package com.realisticseasons;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CocoaBlock;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.PitcherCropBlock;
import net.minecraft.world.level.block.StemBlock;
import net.minecraft.world.level.block.SugarCaneBlock;
import net.minecraft.world.level.block.SweetBerryBushBlock;
import net.minecraft.world.level.block.state.BlockState;

public final class Crops {
    private Crops() {}

    public static boolean isCrop(BlockState state) {
        Block block = state.getBlock();
        return block instanceof CropBlock || block instanceof StemBlock || block instanceof PitcherCropBlock
                || block instanceof SweetBerryBushBlock || block instanceof CocoaBlock
                || block instanceof SugarCaneBlock;
    }

    /** Chance of one extra growth tick. */
    public static float bonus(Season season) {
        return switch (season) {
            case SPRING -> 0.75F;
            case SUMMER -> 0.40F;
            default -> 0.0F;
        };
    }
}
