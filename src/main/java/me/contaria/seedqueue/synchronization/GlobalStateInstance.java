package me.contaria.seedqueue.synchronization;

import me.contaria.seedqueue.mixin.accessor.BigTreeFeatureAccessor;
import me.contaria.seedqueue.mixin.accessor.MesaBiomeAccessor;
import net.minecraft.world.biome.MesaBiome;
import net.minecraft.world.gen.feature.BigTreeFeature;

import java.util.IdentityHashMap;
import java.util.Queue;

public class GlobalStateInstance {
    private final Queue<GlobalStateInstance> pool;
    private final IdentityHashMap<BigTreeFeature, Integer> bigTreeFeatureMaxHeightMap;
    private final IdentityHashMap<MesaBiome, Long> mesaBiomeSeedMap;

    public GlobalStateInstance(Queue<GlobalStateInstance> pool) {
        this.pool = pool;
        this.bigTreeFeatureMaxHeightMap = new IdentityHashMap<>();
        this.mesaBiomeSeedMap = new IdentityHashMap<>();
    }

    public int getBigTreeFeatureMaxHeight(BigTreeFeature feature) {
        return this.bigTreeFeatureMaxHeightMap.getOrDefault(feature, 0);
    }

    public void setBigTreeFeatureMaxHeight(BigTreeFeature feature, int maxHeight) {
        this.bigTreeFeatureMaxHeightMap.put(feature, maxHeight);
    }

    public long getMesaBiomeSeed(MesaBiome biome) {
        return this.mesaBiomeSeedMap.getOrDefault(biome, 0L);
    }

    public void setMesaBiomeSeed(MesaBiome biome, long seed) {
        this.mesaBiomeSeedMap.put(biome, seed);
    }

    public void release() {
        // re-adds the GlobalStateInstance back into its parent pool
        // we have to save the parent pool in the instance rather than just adding to SeedQueue#unusedGlobalStateInstances
        // because technically some MinecraftServers reset during one SeedQueue session can finish running when another session has already been started
        this.pool.add(this);
    }

    public void load() {
        this.bigTreeFeatureMaxHeightMap.forEach((feature, maxHeight) -> ((BigTreeFeatureAccessor) feature).seedQueue$setMaxHeight(maxHeight));
        this.mesaBiomeSeedMap.forEach((biome, seed) -> ((MesaBiomeAccessor) biome).seedQueue$setSeed(seed));
    }
}
