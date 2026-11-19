package com.holybuckets.farming.mixin;

import com.holybuckets.farming.fluid.FreshwaterFluid;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.biome.Biome;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Mixin to add freezing properties for freshwater.
 */
@Mixin(Biome.class)
public abstract class MixinBiome {

    @Inject(method = "shouldFreeze(Lnet/minecraft/world/level/LevelReader;Lnet/minecraft/core/BlockPos;Z)Z", at = @At("HEAD"), cancellable = true)
    private void onShouldFreeze(LevelReader level, BlockPos pos, boolean mustBeAtEdge, CallbackInfoReturnable<Boolean> cir) {
        if (!FreshwaterFluid.isFreshwater(level.getFluidState(pos))) return;
        cir.setReturnValue(FreshwaterFluid.shouldFreeze((Biome) (Object) this, level, pos, mustBeAtEdge));
    }

}
