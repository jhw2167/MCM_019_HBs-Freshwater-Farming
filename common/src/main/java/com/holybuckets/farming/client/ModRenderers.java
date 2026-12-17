package com.holybuckets.farming.client;

import com.holybuckets.farming.block.ModBlocks;
import net.blay09.mods.balm.api.client.rendering.BalmRenderers;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;

public class ModRenderers {

    //public static ModelLayerLocation someModel;

    public static void clientInitialize(BalmRenderers renderers) {
        //waystoneModel = renderers.registerModel(new ResourceLocation(Waystones.MOD_ID, "waystone"), () -> WaystoneModel.createLayer(CubeDeformation.NONE));
        //renderers.setBlockRenderType(() -> ModBlocks.stoneBrickBlockEntity, RenderType.cutout());
        renderers.registerBlockColorHandler((state, level, pos, tintIndex) -> FreshwaterClient.TINT, () -> new Block[] { ModBlocks.freshwaterCauldron });
        renderers.registerItemColorHandler((stack, tintIndex) -> FreshwaterClient.TINT, () -> new ItemLike[] { ModBlocks.freshwaterCauldron });
    }

}
