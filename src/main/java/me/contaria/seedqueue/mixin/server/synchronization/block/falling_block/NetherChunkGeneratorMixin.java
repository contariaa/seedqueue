package me.contaria.seedqueue.mixin.server.synchronization.block.falling_block;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import me.contaria.seedqueue.interfaces.SQMinecraftServer;
import me.contaria.seedqueue.synchronization.ThreadedFallingBlock;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.world.World;
import net.minecraft.world.chunk.NetherChunkGenerator;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(NetherChunkGenerator.class)
public abstract class NetherChunkGeneratorMixin {
    @Shadow
    @Final
    private World world;

    @WrapOperation(
            method = "decorateChunk",
            at = @At(
                    value = "FIELD",
                    target = "Lnet/minecraft/block/FallingBlock;instantFall:Z",
                    opcode = Opcodes.PUTSTATIC
            )
    )
    private void setThreadedInstantFall(boolean instantFall, Operation<Void> original) {
        if (this.world instanceof ServerWorld && ((SQMinecraftServer) ((ServerWorld) this.world).getServer()).seedQueue$inQueue()) {
            ThreadedFallingBlock.instantFall.set(instantFall);
        } else {
            original.call(instantFall);
        }
    }
}
