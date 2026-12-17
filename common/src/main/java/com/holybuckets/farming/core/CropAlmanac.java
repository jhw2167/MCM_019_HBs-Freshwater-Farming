package com.holybuckets.farming.core;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.holybuckets.farming.config.ModConfig;
import com.holybuckets.farming.config.model.CropBiomeMatrix;
import com.holybuckets.farming.item.FarmersAlmanacItem;
import com.holybuckets.foundation.HBUtil;
import com.holybuckets.foundation.event.EventRegistrar;
import com.holybuckets.foundation.event.custom.ServerTickEvent;
import com.holybuckets.foundation.event.custom.TickType;
import com.holybuckets.foundation.networking.SimpleStringMessage;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.biome.Biome;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public class CropAlmanac {

    public static final String MSG_PAGE = "hbs_farming.almanac_page";
    public static final String MSG_CYCLE = "hbs_farming.almanac_cycle";
    public static final String MSG_CURRENT = "hbs_farming.almanac_current";

    public static final String KEY_SEED = "seed";
    public static final String KEY_FAVORABLE = "favorable";
    public static final String KEY_POOR = "poor";
    public static final String KEY_BIOME = "biome";
    public static final String KEY_MODIFIERS = "modifiers";

    public static final int BIOMES_PER_LIST = 3;

    private static final Map<UUID, String> LAST_CURRENT = new HashMap<>();

    public static void init(EventRegistrar registrar) {
        registrar.registerOnServerTick(TickType.ON_20_TICKS, CropAlmanac::onEvery20Ticks);
        registrar.registerOnPlayerLogout(event -> LAST_CURRENT.remove(event.getPlayer().getUUID()));
        registrar.registerOnServerStopped(event -> LAST_CURRENT.clear());
    }

    public static void open(ServerPlayer player) {
        ModConfig config = ModConfig.getInstance();
        if (config == null) return;
        CropBiomeMatrix matrix = config.getCropBiomeMatrix();
        Set<Item> seeds = inventorySeeds(player);

        for (Item seed : seeds) {
            SimpleStringMessage.createAndFire(player, MSG_PAGE, buildPage(seed, matrix).toString());
        }
        SimpleStringMessage.createAndFire(player, MSG_CYCLE, String.valueOf(seeds.size()));
        sendCurrent(player, matrix, true);
    }

    private static void onEvery20Ticks(ServerTickEvent event) {
        ModConfig config = ModConfig.getInstance();
        if (config == null) return;
        CropBiomeMatrix matrix = config.getCropBiomeMatrix();

        for (ServerPlayer player : HBUtil.PlayerUtil.getAllPlayers()) {
            if (isHoldingAlmanac(player)) sendCurrent(player, matrix, false);
            else LAST_CURRENT.remove(player.getUUID());
        }
    }

    private static boolean isHoldingAlmanac(ServerPlayer player) {
        return player.getMainHandItem().getItem() instanceof FarmersAlmanacItem
            || player.getOffhandItem().getItem() instanceof FarmersAlmanacItem;
    }

    private static void sendCurrent(ServerPlayer player, CropBiomeMatrix matrix, boolean force) {
        String content = buildCurrent(player, matrix).toString();
        if (!force && content.equals(LAST_CURRENT.get(player.getUUID()))) return;
        LAST_CURRENT.put(player.getUUID(), content);
        SimpleStringMessage.createAndFire(player, MSG_CURRENT, content);
    }

    private static JsonObject buildCurrent(ServerPlayer player, CropBiomeMatrix matrix) {
        Holder<Biome> biome = HBUtil.LevelUtil.getBiomeAtBlock(player.serverLevel(), player.blockPosition());
        JsonObject modifiers = new JsonObject();
        for (Item seed : inventorySeeds(player)) {
            modifiers.addProperty(seedId(seed), matrix.getModifier(biome, seed));
        }

        ResourceLocation biomeId = HBUtil.LevelUtil.toBiomeResourceLocation(biome);
        JsonObject current = new JsonObject();
        current.addProperty(KEY_BIOME, biomeId == null ? "" : biomeId.toString());
        current.add(KEY_MODIFIERS, modifiers);
        return current;
    }

    private static Set<Item> inventorySeeds(ServerPlayer player) {
        Set<Item> managed = CropGrowthManager.getSeeds();
        Set<Item> found = new HashSet<>();
        for (ItemStack stack : HBUtil.ItemUtil.parseInventory(player.getInventory()).keySet()) {
            if (managed.contains(stack.getItem())) found.add(stack.getItem());
        }
        return found;
    }

    private static String seedId(Item seed) {
        return BuiltInRegistries.ITEM.getKey(seed).toString();
    }

    private static JsonObject buildPage(Item seed, CropBiomeMatrix matrix) {
        Map<Biome, Float> modifiers = matrix.getModifiers(seed);

        JsonObject page = new JsonObject();
        page.addProperty(KEY_SEED, seedId(seed));
        page.add(KEY_FAVORABLE, randomPick(modifiers, 0));
        page.add(KEY_POOR, randomPick(modifiers, 1));
        return page;
    }

    private static JsonArray randomPick(Map<Biome, Float> biomes, int favOrPoor) {
        List<Biome> candidates = new ArrayList<>();
        biomes.forEach((biome, modifier) -> {
            if ((favOrPoor == 0 && modifier > 1f) || (favOrPoor == 1 && modifier < 1f)) candidates.add(biome);
        });
        Collections.shuffle(candidates);

        JsonArray picked = new JsonArray();
        for (Biome biome : candidates) {
            if (picked.size() >= BIOMES_PER_LIST) break;
            ResourceLocation id = HBUtil.LevelUtil.getBiomeName(biome);
            if (id != null) picked.add(id.toString());
        }
        return picked;
    }

}
