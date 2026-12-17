package com.holybuckets.farming.client;

import com.holybuckets.farming.fluid.FreshwaterFluid;
import com.mojang.blaze3d.shaders.FogShape;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.FogRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.material.FogType;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.client.event.RenderBlockScreenEffectEvent;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.common.MinecraftForge;

public class FreshwaterView {

    public static void init() {
        MinecraftForge.EVENT_BUS.addListener(FreshwaterView::onFogColor);
        MinecraftForge.EVENT_BUS.addListener(FreshwaterView::onRenderFog);
        MinecraftForge.EVENT_BUS.addListener(FreshwaterView::onScreenOverlay);
    }

    private static void onFogColor(ViewportEvent.ComputeFogColor event) {
        if (!hasClearView(event.getCamera())) return;

        ClientLevel level = (ClientLevel) event.getCamera().getEntity().level();
        Vec3 sky = level.getSkyColor(event.getCamera().getPosition(), (float) event.getPartialTick());
        event.setRed((float) sky.x);
        event.setGreen((float) sky.y);
        event.setBlue((float) sky.z);
    }

    private static void onRenderFog(ViewportEvent.RenderFog event) {
        if (!hasClearView(event.getCamera())) return;

        float distance = event.getRenderer().getRenderDistance();
        boolean sky = event.getMode() == FogRenderer.FogMode.FOG_SKY;
        event.setNearPlaneDistance(sky ? 0f : distance - Mth.clamp(distance / 10f, 4f, 64f));
        event.setFarPlaneDistance(distance);
        event.setFogShape(FogShape.CYLINDER);
        event.setCanceled(true);
    }

    private static void onScreenOverlay(RenderBlockScreenEffectEvent event) {
        if (event.getOverlayType() != RenderBlockScreenEffectEvent.OverlayType.WATER) return;

        Player player = event.getPlayer();
        BlockPos eyes = BlockPos.containing(player.getEyePosition());
        if (FreshwaterFluid.isFreshwater(player.level().getFluidState(eyes))) event.setCanceled(true);
    }

    private static boolean hasClearView(Camera camera) {
        if (camera.getFluidInCamera() != FogType.WATER) return false;
        if (!FreshwaterFluid.isFreshwater(camera.getEntity().level().getFluidState(camera.getBlockPosition()))) return false;

        return !(camera.getEntity() instanceof LivingEntity entity)
            || !entity.hasEffect(MobEffects.BLINDNESS) && !entity.hasEffect(MobEffects.DARKNESS);
    }

}
