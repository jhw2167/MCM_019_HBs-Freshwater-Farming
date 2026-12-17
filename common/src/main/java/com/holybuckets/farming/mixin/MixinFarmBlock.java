package com.holybuckets.farming.mixin;

import com.holybuckets.farming.config.ModConfig;
import com.holybuckets.farming.fluid.FreshwaterFluid;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.FarmBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(FarmBlock.class)
public abstract class MixinFarmBlock {

    @Inject(method = "isNearWater", at = @At("RETURN"), cancellable = true)
    private static void onIsNearWater(LevelReader level, BlockPos pos, CallbackInfoReturnable<Boolean> cir) {
        ModConfig config = ModConfig.getInstance();
        if (config == null) return;
        if (cir.getReturnValue() && config.isRiverBiome(level.getBiome(pos))) return;
        cir.setReturnValue(isNearFreshwater(level, pos, config));
    }

    @Redirect(method = "randomTick", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/server/level/ServerLevel;isRainingAt(Lnet/minecraft/core/BlockPos;)Z"))
    private boolean onIsRainingAt(ServerLevel level, BlockPos pos) {
        ModConfig config = ModConfig.getInstance();
        if (config != null && !config.isRiverBiome(level.getBiome(pos))) return false;
        return level.isRainingAt(pos);
    }

    @Unique
    private static boolean isNearFreshwater(LevelReader level, BlockPos pos, ModConfig config) {
        for (BlockPos checked : BlockPos.betweenClosed(pos.offset(-4, 0, -4), pos.offset(4, 1, 4))) {
            if (FreshwaterFluid.isFreshwater(level.getFluidState(checked))) return true;
        }
        if (!config.hasAlternateFreshwater()) return false;

        for (BlockPos checked : BlockPos.betweenClosed(pos.offset(-3, 0, -3), pos.offset(3, 1, 3))) {
            if (config.isAlternateFreshwater(level.getBlockState(checked).getBlock())) return true;
        }
        return false;
    }

}
