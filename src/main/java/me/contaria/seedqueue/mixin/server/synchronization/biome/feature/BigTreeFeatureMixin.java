package me.contaria.seedqueue.mixin.server.synchronization.biome.feature;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import me.contaria.seedqueue.interfaces.SQBigTreeFeature;
import me.contaria.seedqueue.interfaces.SQBiome;
import net.minecraft.world.gen.feature.BigTreeFeature;
import org.jetbrains.annotations.Nullable;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Random;

@Mixin(BigTreeFeature.class)
public abstract class BigTreeFeatureMixin implements SQBigTreeFeature {
    @Unique
    @Nullable
    private SQBiome parent;

    @WrapOperation(
            method = "generate",
            at = @At(
                    value = "INVOKE",
                    target = "Ljava/util/Random;nextInt(I)I"
            )
    )
    private int getOrCreateBigTreeMaxHeight(Random random, int bound, Operation<Integer> original) {
        if (this.parent != null) {
            // redirect the random call to avoid changing the initial random seed
            // "- 5" cancels out the "5 +" in front of the wrapped expression
            return this.parent.seedQueue$getOrCreateBigTreeMaxHeight(random, bound) - 5;
        }
        return original.call(random, bound);
    }

    @Inject(
            method = "canGenerate",
            at = @At(
                    value = "FIELD",
                    target = "Lnet/minecraft/world/gen/feature/BigTreeFeature;maxHeight:I",
                    opcode = Opcodes.PUTFIELD
            )
    )
    private void updateBigTreeMaxHeight(CallbackInfoReturnable<Boolean> cir, @Local int newMaxHeight) {
        if (this.parent != null) {
            this.parent.seedQueue$updateBigTreeMaxHeight(newMaxHeight);
        }
    }

    @Override
    public void seedQueue$setParentBiome(SQBiome biome) {
        this.parent = biome;
    }
}
