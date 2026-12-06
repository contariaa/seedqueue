package me.contaria.seedqueue.mixin.server.synchronization.block.falling_block;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import me.contaria.seedqueue.interfaces.SQMinecraftServer;
import me.contaria.seedqueue.synchronization.ThreadedFallingBlock;
import net.minecraft.block.FallingBlock;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.world.World;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(FallingBlock.class)
public abstract class FallingBlockMixin {

    @ModifyExpressionValue(
            method = "scheduledTick",
            at = @At(
                    value = "FIELD",
                    target = "Lnet/minecraft/block/FallingBlock;instantFall:Z",
                    opcode = Opcodes.GETSTATIC
            )
    )
    private boolean getThreadedInstantFall(boolean instantFall, World world) {
        if (world instanceof ServerWorld && ((SQMinecraftServer) ((ServerWorld) world).getServer()).seedQueue$inQueue()) {
            return ThreadedFallingBlock.instantFall.get();
        }
        return instantFall;
    }
}
