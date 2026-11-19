package com.holybuckets.farming.client;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.holybuckets.farming.core.CropAlmanac;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.Util;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class OverlayCropPage {

    private static final float ICON_SCALE = 1.5f;
    private static final float TEXT_SCALE = 0.8f;
    private static final int LINE_GAP = 1;
    private static final int ICON_NAME_GAP = 2;
    private static final int SECTION_GAP = 2;
    private static final int NAME_COLOR = 0xFFFFFF;
    private static final int FAVORABLE_COLOR = 0x55FF55;
    private static final int CURRENT_COLOR = 0xFFAA00;
    private static final int UNFAVORABLE_COLOR = 0xFF5555;

    private record Line(Component text, int color) {
    }

    private final ItemStack seed;
    private final ResourceLocation seedId;
    private final List<ResourceLocation> favorable;
    private final List<ResourceLocation> unfavorable;

    public OverlayCropPage(ItemStack seed, ResourceLocation seedId, List<ResourceLocation> favorable, List<ResourceLocation> unfavorable) {
        this.seed = seed;
        this.seedId = seedId;
        this.favorable = List.copyOf(favorable);
        this.unfavorable = List.copyOf(unfavorable);
    }

    public static OverlayCropPage fromJson(JsonObject page) {
        ResourceLocation seedId = new ResourceLocation(page.get(CropAlmanac.KEY_SEED).getAsString());
        return new OverlayCropPage(new ItemStack(BuiltInRegistries.ITEM.get(seedId)), seedId,
            biomeIds(page.getAsJsonArray(CropAlmanac.KEY_FAVORABLE)),
            biomeIds(page.getAsJsonArray(CropAlmanac.KEY_POOR)));
    }

    public ResourceLocation getSeedId() {
        return seedId;
    }

    public int getHeight(Font font, @Nullable ResourceLocation currentBiome, @Nullable Float currentModifier) {
        return measureHeight(font, buildLines(currentBiome, currentModifier).size());
    }

    public void draw(GuiGraphics g, Font font, int edgeX, int y, boolean right,
                     @Nullable ResourceLocation currentBiome, @Nullable Float currentModifier) {
        List<Line> lines = buildLines(currentBiome, currentModifier);
        int iconSize = Math.round(16 * ICON_SCALE);

        int iconX = right ? edgeX - iconSize : edgeX;
        PoseStack pose = g.pose();
        pose.pushPose();
        pose.translate(iconX, y, 0.0F);
        pose.scale(ICON_SCALE, ICON_SCALE, 1.0F);
        g.renderItem(seed, 0, 0);
        pose.popPose();

        float lineY = y + iconSize + ICON_NAME_GAP;
        drawScaled(g, font, seed.getHoverName(), NAME_COLOR, edgeX, lineY, right);
        lineY += lineStep(font) + SECTION_GAP;

        for (Line line : lines) {
            drawScaled(g, font, line.text(), line.color(), edgeX, lineY, right);
            lineY += lineStep(font);
        }
    }

    private List<Line> buildLines(@Nullable ResourceLocation currentBiome, @Nullable Float currentModifier) {
        List<Line> lines = new ArrayList<>();
        addPicks(lines, favorable, currentBiome, FAVORABLE_COLOR);
        if (currentBiome != null) {
            MutableComponent text = biomeName(currentBiome).copy();
            if (currentModifier != null) text.append(" (" + formatModifier(currentModifier) + ")");
            lines.add(new Line(text, CURRENT_COLOR));
        }
        addPicks(lines, unfavorable, currentBiome, UNFAVORABLE_COLOR);
        return lines;
    }

    private static void addPicks(List<Line> lines, List<ResourceLocation> picks, @Nullable ResourceLocation exclude, int color) {
        int added = 0;
        for (ResourceLocation biome : picks) {
            if (added >= CropAlmanac.BIOMES_PER_LIST) return;
            if (biome.equals(exclude)) continue;
            lines.add(new Line(biomeName(biome), color));
            added++;
        }
    }

    private static int measureHeight(Font font, int lineCount) {
        int iconSize = Math.round(16 * ICON_SCALE);
        return iconSize + ICON_NAME_GAP + SECTION_GAP + (int) Math.ceil((lineCount + 1) * lineStep(font));
    }

    private static float lineStep(Font font) {
        return (font.lineHeight + LINE_GAP) * TEXT_SCALE;
    }

    private static void drawScaled(GuiGraphics g, Font font, Component text, int color, float anchorX, float y, boolean right) {
        PoseStack pose = g.pose();
        pose.pushPose();
        pose.translate(anchorX, y, 200.0F);
        pose.scale(TEXT_SCALE, TEXT_SCALE, 1.0F);
        int x = right ? -font.width(text) : 0;
        g.drawString(font, text, x, 0, color, true);
        pose.popPose();
    }

    private static String formatModifier(float modifier) {
        String text = String.format(Locale.ROOT, "%.2f", modifier);
        if (text.contains(".")) text = text.replaceAll("0+$", "").replaceAll("\\.$", "");
        return text;
    }

    private static List<ResourceLocation> biomeIds(JsonArray biomes) {
        List<ResourceLocation> ids = new ArrayList<>();
        if (biomes == null) return ids;
        for (int i = 0; i < biomes.size(); i++) {
            ids.add(new ResourceLocation(biomes.get(i).getAsString()));
        }
        return ids;
    }

    private static Component biomeName(ResourceLocation id) {
        String key = Util.makeDescriptionId("biome", id);
        if (I18n.exists(key)) return Component.translatable(key);
        StringBuilder name = new StringBuilder();
        for (String part : id.getPath().replace('/', '_').split("_")) {
            if (part.isEmpty()) continue;
            if (name.length() > 0) name.append(' ');
            name.append(Character.toUpperCase(part.charAt(0))).append(part.substring(1));
        }
        return Component.literal(name.toString());
    }

}
