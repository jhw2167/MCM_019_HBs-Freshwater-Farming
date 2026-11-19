package com.holybuckets.farming.mixin;

import com.holybuckets.farming.FreshwaterFarmingMain;
import com.holybuckets.farming.core.CropGrowthManager;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(CropBlock.class)
public class MixinCropBlock {

    @Inject(method = "randomTick", at = @At("HEAD"), cancellable = true)
    private void hbs_farming$onRandomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random, CallbackInfo ci) {
        CropGrowthManager manager = FreshwaterFarmingMain.cropGrowth();
        if (manager == null) return;

        if (!manager.onCropRandomTick((CropBlock) (Object) this, state, level, pos, random)) {
            ci.cancel();
        }
    }

}
