package me.contaria.seedqueue.mixin.server.synchronization.biome.feature;

import me.contaria.seedqueue.interfaces.SQBigTreeFeature;
import me.contaria.seedqueue.interfaces.SQBiome;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.gen.feature.BigTreeFeature;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.Random;

@Mixin(Biome.class)
public abstract class BiomeMixin implements SQBiome {
    @Unique
    private volatile int globalBigTreeFeatureMaxHeight;
    @Unique
    private final ThreadLocal<BigTreeFeature> threadedBigTreeFeature = ThreadLocal.withInitial(() -> {
        BigTreeFeature bigTreeFeature = new BigTreeFeature(false);
        ((SQBigTreeFeature) bigTreeFeature).seedQueue$setParentBiome(this);
        return bigTreeFeature;
    });

    @Redirect(
            method = "method_3822",
            at = @At(
                    value = "FIELD",
                    target = "Lnet/minecraft/world/biome/Biome;field_4631:Lnet/minecraft/world/gen/feature/BigTreeFeature;",
                    opcode = Opcodes.GETFIELD
            )
    )
    private BigTreeFeature createBigTreeFeature(Biome biome) {
        return this.seedQueue$getBigTreeFeature();
    }

    @Override
    public BigTreeFeature seedQueue$getBigTreeFeature() {
        return this.threadedBigTreeFeature.get();
    }

    @Override
    public int seedQueue$getOrCreateBigTreeMaxHeight(Random random, int heightLimit) {
        if (this.globalBigTreeFeatureMaxHeight != 0) {
            return this.globalBigTreeFeatureMaxHeight;
        }

        synchronized (this) {
            if (this.globalBigTreeFeatureMaxHeight == 0) {
                // see BigTreeFeature#generate
                this.globalBigTreeFeatureMaxHeight = 5 + random.nextInt(heightLimit);
            }
            return this.globalBigTreeFeatureMaxHeight;
        }
    }

    @Override
    public void seedQueue$updateBigTreeMaxHeight(int maxHeight) {
        if (this.globalBigTreeFeatureMaxHeight <= maxHeight) {
            return;
        }

        synchronized (this) {
            this.globalBigTreeFeatureMaxHeight = Math.min(this.globalBigTreeFeatureMaxHeight, maxHeight);
        }
    }
}
