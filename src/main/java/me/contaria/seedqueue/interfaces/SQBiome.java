package me.contaria.seedqueue.interfaces;

import net.minecraft.block.BlockState;
import net.minecraft.world.gen.feature.BigTreeFeature;

import java.util.Random;

public interface SQBiome {
    BlockState seedQueue$getTopBlock();

    void seedQueue$setTopBlock(BlockState state);

    BlockState seedQueue$getBaseBlock();

    void seedQueue$setBaseBlock(BlockState state);

    BigTreeFeature seedQueue$getBigTreeFeature();

    int seedQueue$getOrCreateBigTreeMaxHeight(Random random, int heightLimit);

    void seedQueue$updateBigTreeMaxHeight(int maxHeight);
}
