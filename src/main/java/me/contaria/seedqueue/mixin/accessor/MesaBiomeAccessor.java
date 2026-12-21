package me.contaria.seedqueue.mixin.accessor;

import net.minecraft.world.biome.MesaBiome;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(MesaBiome.class)
public interface MesaBiomeAccessor {
    @Accessor("seed")
    void seedQueue$setSeed(long seed);
}
