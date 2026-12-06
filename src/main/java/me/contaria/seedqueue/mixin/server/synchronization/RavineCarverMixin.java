package me.contaria.seedqueue.mixin.server.synchronization;

import net.minecraft.world.gen.carver.RavineCarver;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Debug;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Debug(export = true)
@Mixin(value = RavineCarver.class, priority = 1500)
public abstract class RavineCarverMixin {
    @Unique
    private final ThreadLocal<float[]> threadedHeightToHorizontalStretchFactor = ThreadLocal.withInitial(() -> new float[1024]);

    @Redirect(
            method = {
                    "carveRavine",
                    "isPositionExcluded"
            },
            at = @At(
                    value = "FIELD",
                    target = "Lnet/minecraft/world/gen/carver/RavineCarver;heightToHorizontalStretchFactor:[F",
                    opcode = Opcodes.GETFIELD
            )
    )
    private float[] getThreadedHeightToHorizontalStretchFactor(RavineCarver carver) {
        return this.threadedHeightToHorizontalStretchFactor.get();
    }
}
