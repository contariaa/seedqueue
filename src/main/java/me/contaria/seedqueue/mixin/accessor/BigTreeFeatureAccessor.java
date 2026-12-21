package me.contaria.seedqueue.mixin.accessor;

import net.minecraft.world.gen.feature.BigTreeFeature;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(BigTreeFeature.class)
public interface BigTreeFeatureAccessor {
    @Accessor("maxHeight")
    void seedQueue$setMaxHeight(int maxHeight);
}
