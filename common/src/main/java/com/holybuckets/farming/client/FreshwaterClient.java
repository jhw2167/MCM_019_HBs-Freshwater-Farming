package com.holybuckets.farming.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.InventoryMenu;

import java.util.function.Function;

public class FreshwaterClient {

    /** Point these at hbs_farming:block/freshwater_* once custom textures exist. */
    public static final ResourceLocation STILL_TEXTURE = new ResourceLocation("minecraft", "block/water_still");
    public static final ResourceLocation FLOWING_TEXTURE = new ResourceLocation("minecraft", "block/water_flow");
    public static final ResourceLocation OVERLAY_TEXTURE = new ResourceLocation("minecraft", "block/water_overlay");

    public static final int NO_TINT = 0xFFFFFFFF;

    public static TextureAtlasSprite[] getSprites() {
        Function<ResourceLocation, TextureAtlasSprite> atlas = Minecraft.getInstance().getTextureAtlas(InventoryMenu.BLOCK_ATLAS);
        return new TextureAtlasSprite[] { atlas.apply(STILL_TEXTURE), atlas.apply(FLOWING_TEXTURE), atlas.apply(OVERLAY_TEXTURE) };
    }

}
