package me.contaria.seedqueue.interfaces;

import me.contaria.seedqueue.SeedQueueEntry;
import net.minecraft.world.biome.MesaBiome;
import net.minecraft.world.gen.feature.BigTreeFeature;

public interface SQMinecraftServer {
    SeedQueueEntry seedQueue$getEntry();

    boolean seedQueue$inQueue();

    void seedQueue$setEntry(SeedQueueEntry entry);

    void seedQueue$tryPausingServer();

    boolean seedQueue$shouldPause();

    boolean seedQueue$isPaused();

    boolean seedQueue$isScheduledToPause();

    void seedQueue$schedulePause();

    void seedQueue$unpause();

    int seedQueue$getBigTreeFeatureMaxHeightOrElse(BigTreeFeature feature, int orElse);

    void seedQueue$setBigTreeFeatureMaxHeight(BigTreeFeature feature, int maxHeight);

    long seedQueue$getMesaBiomeSeedOrElse(MesaBiome biome, long orElse);

    boolean seedQueue$setMesaBiomeSeed(MesaBiome biome, long seed);

    void seedQueue$loadGlobalState();
}
