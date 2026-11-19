package com.holybuckets.farming.client;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.holybuckets.farming.Constants;
import com.holybuckets.farming.LoggerProject;
import com.holybuckets.farming.core.CropAlmanac;
import com.holybuckets.farming.item.FarmersAlmanacItem;
import com.holybuckets.foundation.client.ClientEventRegistrar;
import com.holybuckets.foundation.client.overlay.ClientOverlayManager;
import com.holybuckets.foundation.client.overlay.OverlayPosition;
import com.holybuckets.foundation.client.overlay.OverlayPriority;
import com.holybuckets.foundation.event.custom.SimpleMessageEvent;
import net.blay09.mods.balm.api.event.client.DisconnectedFromServerEvent;
import net.blay09.mods.balm.api.event.client.GuiDrawEvent;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.ResourceLocation;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

/**
 * Collects almanac pages sent by the server and shows the selected crop on the HUD while the almanac is held.
 */
public class AlmanacClient {

    private static final String CLASS_ID = "004";
    private static final int MARGIN = 2;
    private static final OverlayPriority PRIORITY = OverlayPriority.SECONDARY;

    private static final List<OverlayCropPage> PENDING_PAGES = new ArrayList<>();
    private static List<OverlayCropPage> pages = List.of();
    private static int pageIndex = -1;
    private static ResourceLocation currentBiome = null;
    private static Map<ResourceLocation, Float> currentModifiers = Map.of();

    public static void init(ClientEventRegistrar registrar) {
        registrar.registerOnSimpleMessage(CropAlmanac.MSG_PAGE, AlmanacClient::onPageMessage);
        registrar.registerOnSimpleMessage(CropAlmanac.MSG_CYCLE, AlmanacClient::onCycleMessage);
        registrar.registerOnSimpleMessage(CropAlmanac.MSG_CURRENT, AlmanacClient::onCurrentMessage);
        registrar.registerOnDisconnectedFromServer(AlmanacClient::onDisconnected);
        ClientOverlayManager.register(Constants.MOD_ID, PRIORITY, AlmanacClient::drawOverlay, AlmanacClient::isOverlayVisible);
    }

    private static void onPageMessage(SimpleMessageEvent event) {
        try {
            JsonObject page = JsonParser.parseString(event.getContent()).getAsJsonObject();
            OverlayCropPage built = OverlayCropPage.fromJson(page);
            Minecraft.getInstance().execute(() -> PENDING_PAGES.add(built));
        } catch (RuntimeException e) {
            LoggerProject.logError(CLASS_ID + "001", "Could not read almanac page: " + event.getContent());
        }
    }

    private static void onCycleMessage(SimpleMessageEvent event) {
        Minecraft.getInstance().execute(() -> {
            List<OverlayCropPage> next = List.copyOf(PENDING_PAGES);
            PENDING_PAGES.clear();
            pageIndex = nextIndex(next);
            pages = next;
        });
    }

    private static void onCurrentMessage(SimpleMessageEvent event) {
        try {
            JsonObject current = JsonParser.parseString(event.getContent()).getAsJsonObject();
            String biome = current.get(CropAlmanac.KEY_BIOME).getAsString();
            ResourceLocation biomeId = biome.isEmpty() ? null : new ResourceLocation(biome);
            Map<ResourceLocation, Float> modifiers = new HashMap<>();
            for (Entry<String, JsonElement> entry : current.getAsJsonObject(CropAlmanac.KEY_MODIFIERS).entrySet()) {
                modifiers.put(new ResourceLocation(entry.getKey()), entry.getValue().getAsFloat());
            }
            Minecraft.getInstance().execute(() -> {
                currentBiome = biomeId;
                currentModifiers = modifiers;
            });
        } catch (RuntimeException e) {
            LoggerProject.logError(CLASS_ID + "002", "Could not read almanac current biome: " + event.getContent());
        }
    }

    private static int nextIndex(List<OverlayCropPage> next) {
        if (next.isEmpty()) return -1;
        if (pageIndex < 0 || pageIndex >= pages.size()) return 0;
        ResourceLocation current = pages.get(pageIndex).getSeedId();
        for (int i = 0; i < next.size(); i++) {
            if (next.get(i).getSeedId().equals(current)) return (i + 1) % next.size();
        }
        return 0;
    }

    private static void onDisconnected(DisconnectedFromServerEvent event) {
        Minecraft.getInstance().execute(() -> {
            PENDING_PAGES.clear();
            pages = List.of();
            pageIndex = -1;
            currentBiome = null;
            currentModifiers = Map.of();
        });
    }

    private static boolean isOverlayVisible() {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null || mc.level == null) return false;
        return pageIndex >= 0 && pageIndex < pages.size() && isHoldingAlmanac(player);
    }

    private static void drawOverlay(GuiDrawEvent.Post event, OverlayPosition position) {
        if (!isOverlayVisible()) return;
        Minecraft mc = Minecraft.getInstance();
        OverlayCropPage page = pages.get(pageIndex);
        int edgeX = position.edgeX(mc.getWindow().getGuiScaledWidth(), MARGIN);
        Float modifier = currentModifiers.get(page.getSeedId());
        int y = position.topY(mc.getWindow().getGuiScaledHeight(), page.getHeight(mc.font, currentBiome, modifier), MARGIN);
        page.draw(event.getGuiGraphics(), mc.font, edgeX, y, position.isRight(), currentBiome, modifier);
    }

    private static boolean isHoldingAlmanac(LocalPlayer player) {
        return player.getMainHandItem().getItem() instanceof FarmersAlmanacItem
            || player.getOffhandItem().getItem() instanceof FarmersAlmanacItem;
    }

}
