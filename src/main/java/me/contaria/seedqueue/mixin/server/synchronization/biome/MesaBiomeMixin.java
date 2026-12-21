package me.contaria.seedqueue.mixin.server.synchronization.biome;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import me.contaria.seedqueue.interfaces.SQMinecraftServer;
import net.minecraft.block.BlockState;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.noise.PerlinNoiseGenerator;
import net.minecraft.world.World;
import net.minecraft.world.biome.MesaBiome;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/*
 MesaBiome#seed lags behind by one seed for the heightCutoffNoise and heightNoise calculations.
 Simply using a threaded seed would mean seed 0 would be used every time.
 So instead we use a collection of GlobalStateInstances that hold this state and pass it on between MinecraftServers.
 */
@Mixin(MesaBiome.class)
public abstract class MesaBiomeMixin {
    @Unique
    private final ThreadLocal<BlockState[]> threadedLayerBlocks = new ThreadLocal<>();
    @Unique
    private final ThreadLocal<PerlinNoiseGenerator> threadedHeightCutoffNoise = new ThreadLocal<>();
    @Unique
    private final ThreadLocal<PerlinNoiseGenerator> threadedHeightNoise = new ThreadLocal<>();
    @Unique
    private final ThreadLocal<PerlinNoiseGenerator> threadedLayerNoise = new ThreadLocal<>();

    @ModifyExpressionValue(
            method = "method_6420",
            at = @At(
                    value = "FIELD",
                    target = "Lnet/minecraft/world/biome/MesaBiome;seed:J",
                    opcode = Opcodes.GETFIELD
            )
    )
    private long getSeedFromGlobalState(long seed, World world) {
        if (world instanceof ServerWorld) {
            return ((SQMinecraftServer) ((ServerWorld) world).getServer()).seedQueue$getMesaBiomeSeedOrElse((MesaBiome) (Object) this, seed);
        }
        return seed;
    }

    @WrapOperation(
            method = "method_6420",
            at = @At(
                    value = "FIELD",
                    target = "Lnet/minecraft/world/biome/MesaBiome;seed:J",
                    opcode = Opcodes.PUTFIELD
            )
    )
    private void setSeedInGlobalState(MesaBiome biome, long seed, Operation<Void> original, World world) {
        if (world instanceof ServerWorld) {
            if (((SQMinecraftServer) ((ServerWorld) world).getServer()).seedQueue$setMesaBiomeSeed((MesaBiome) (Object) this, seed)) {
                return;
            }
        }
        original.call(biome, seed);
    }

    @Redirect(
            method = "method_6420",
            at = @At(
                    value = "FIELD",
                    target = "Lnet/minecraft/world/biome/MesaBiome;heightCutoffNoise:Lnet/minecraft/util/math/noise/PerlinNoiseGenerator;",
                    opcode = Opcodes.PUTFIELD
            )
    )
    private void setThreadedHeightCutoffNoise(MesaBiome biome, PerlinNoiseGenerator heightCutoffNoise) {
        this.threadedHeightCutoffNoise.set(heightCutoffNoise);
    }

    @Redirect(
            method = "method_6420",
            at = @At(
                    value = "FIELD",
                    target = "Lnet/minecraft/world/biome/MesaBiome;heightNoise:Lnet/minecraft/util/math/noise/PerlinNoiseGenerator;",
                    opcode = Opcodes.PUTFIELD
            )
    )
    private void setThreadedHeightNoise(MesaBiome biome, PerlinNoiseGenerator heightNoise) {
        this.threadedHeightNoise.set(heightNoise);
    }

    @WrapOperation(
            method = "initLayerBlocks",
            at = @At(
                    value = "FIELD",
                    target = "Lnet/minecraft/world/biome/MesaBiome;layerBlocks:[Lnet/minecraft/block/BlockState;",
                    opcode = Opcodes.PUTFIELD
            )
    )
    private void setThreadedLayerBlocks(MesaBiome biome, BlockState[] layerBlocks, Operation<Void> original) {
        this.threadedLayerBlocks.set(layerBlocks);
    }

    @Redirect(
            method = "initLayerBlocks",
            at = @At(
                    value = "FIELD",
                    target = "Lnet/minecraft/world/biome/MesaBiome;layerNoise:Lnet/minecraft/util/math/noise/PerlinNoiseGenerator;",
                    opcode = Opcodes.PUTFIELD
            )
    )
    private void setThreadedLayerNoise(MesaBiome biome, PerlinNoiseGenerator layerNoise) {
        this.threadedLayerNoise.set(layerNoise);
    }

    @Redirect(
            method = "method_6420",
            at = @At(
                    value = "FIELD",
                    target = "Lnet/minecraft/world/biome/MesaBiome;heightCutoffNoise:Lnet/minecraft/util/math/noise/PerlinNoiseGenerator;",
                    opcode = Opcodes.GETFIELD
            )
    )
    private PerlinNoiseGenerator getThreadedHeightCutoffNoise(MesaBiome biome) {
        return this.threadedHeightCutoffNoise.get();
    }

    @Redirect(
            method = "method_6420",
            at = @At(
                    value = "FIELD",
                    target = "Lnet/minecraft/world/biome/MesaBiome;heightNoise:Lnet/minecraft/util/math/noise/PerlinNoiseGenerator;",
                    opcode = Opcodes.GETFIELD
            )
    )
    private PerlinNoiseGenerator getThreadedHeightNoise(MesaBiome biome) {
        return this.threadedHeightNoise.get();
    }

    @Redirect(
            method = {
                    "method_6420",
                    "initLayerBlocks",
                    "calculateLayerBlockState"
            },
            at = @At(
                    value = "FIELD",
                    target = "Lnet/minecraft/world/biome/MesaBiome;layerBlocks:[Lnet/minecraft/block/BlockState;",
                    opcode = Opcodes.GETFIELD
            )
    )
    private BlockState[] getThreadedLayerBlocks(MesaBiome biome) {
        return this.threadedLayerBlocks.get();
    }

    @Redirect(
            method = "calculateLayerBlockState",
            at = @At(
                    value = "FIELD",
                    target = "Lnet/minecraft/world/biome/MesaBiome;layerNoise:Lnet/minecraft/util/math/noise/PerlinNoiseGenerator;",
                    opcode = Opcodes.GETFIELD
            )
    )
    private PerlinNoiseGenerator getThreadedLayerNoise(MesaBiome biome) {
        return this.threadedLayerNoise.get();
    }
}
