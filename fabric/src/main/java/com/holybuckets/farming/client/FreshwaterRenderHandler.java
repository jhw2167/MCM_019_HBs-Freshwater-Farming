package com.holybuckets.farming.client;

import net.fabricmc.fabric.api.client.render.fluid.v1.SimpleFluidRenderHandler;

public class FreshwaterRenderHandler extends SimpleFluidRenderHandler {

    public FreshwaterRenderHandler() {
        super(FreshwaterClient.STILL_TEXTURE, FreshwaterClient.FLOWING_TEXTURE, FreshwaterClient.OVERLAY_TEXTURE, FreshwaterClient.TINT);
    }

}
