package me.contaria.seedqueue.mixin.server.synchronization.biome.feature;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import me.contaria.seedqueue.interfaces.SQMinecraftServer;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.gen.feature.BigTreeFeature;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Random;

/*
 BigTreeFeature#maxHeight only ever decreases over the course of a session, which has a direct effect on RSG runs.
 Simply using a threaded BigTreeFeature would reroll maxHeight for every seed instead.
 So instead we use a collection of GlobalStateInstances that hold this state and pass it on between MinecraftServers.
 */
@Mixin(BigTreeFeature.class)
public abstract class BigTreeFeatureMixin {
    @Shadow
    int maxHeight;
    @Shadow
    private World world;

    @Inject(
            method = "generate",
            at = @At("HEAD")
    )
    private void getMaxHeightFromGlobalState(World world, Random random, BlockPos blockPos, CallbackInfoReturnable<Boolean> cir) {
        if (world instanceof ServerWorld) {
            this.maxHeight = ((SQMinecraftServer) ((ServerWorld) world).getServer()).seedQueue$getBigTreeFeatureMaxHeightOrElse((BigTreeFeature) (Object) this, this.maxHeight);
        }
    }

    @WrapOperation(
            method = {
                    "generate",
                    "canGenerate"
            },
            at = @At(
                    value = "FIELD",
                    target = "Lnet/minecraft/world/gen/feature/BigTreeFeature;maxHeight:I",
                    opcode = Opcodes.PUTFIELD
            )
    )
    private void setMaxHeightInGlobalState(BigTreeFeature feature, int maxHeight, Operation<Void> original) {
        original.call(feature, maxHeight);

        if (this.world instanceof ServerWorld) {
            ((SQMinecraftServer) ((ServerWorld) this.world).getServer()).seedQueue$setBigTreeFeatureMaxHeight(feature, maxHeight);
        }
    }
}
