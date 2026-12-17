package com.holybuckets.farming.config;

import com.google.gson.GsonBuilder;
import com.google.gson.JsonParser;
import com.holybuckets.farming.LoggerProject;
import com.holybuckets.farming.config.json.CropBiomeMatrixJsonConfig;
import com.holybuckets.farming.config.model.CropBiomeMatrix;
import com.holybuckets.farming.fluid.FreshwaterFluid;
import com.holybuckets.foundation.HBUtil;
import com.holybuckets.foundation.modelInterface.IStringSerializable;
import net.minecraft.core.Holder;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import javax.annotation.Nullable;
import java.io.File;
import java.util.*;
import java.util.HashSet;

public class ModConfig {

    private static final String CLASS_ID = "002";
    private static ModConfig INSTANCE;

    public static final int DEFAULT_STEM_RESET_AGE = 4;
    public static final int MAX_STEM_AGE = 7;

    private CropBiomeMatrix cropBiomeMatrix = CropBiomeMatrix.EMPTY;
    private Set<Item> plantSeeds = new HashSet<>();
    private Set<Block> alternateFreshwaterBlocks = new HashSet<>();
    private Set<Biome> alternateRiverBiomes = new HashSet<>();
    private Set<Biome> freshwaterFreezesBiomes = new HashSet<>();
    private Set<Item> ignoreNeedsSkylight = new HashSet<>();
    private int stemPlantResetAge = DEFAULT_STEM_RESET_AGE;

    private ModConfig() {}

    public static ModConfig init(FreshwaterFarmingConfig config) {
        INSTANCE = new ModConfig();
        INSTANCE.load(config);
        return INSTANCE;
    }

    public static void clear() {
        INSTANCE = null;
    }

    public static ModConfig getInstance() {
        return INSTANCE;
    }

    public CropBiomeMatrix getCropBiomeMatrix() {
        return cropBiomeMatrix;
    }

    public Map<Item, Float> getGrowthModifier(Holder<Biome> biome) {
        return cropBiomeMatrix.getModifiers(biome);
    }

    public float getGrowthModifier(Holder<Biome> biome, Item seed) {
        return cropBiomeMatrix.getModifier(biome, seed);
    }

    public int getStemPlantResetAge() {
        return stemPlantResetAge;
    }

    public boolean ignoresSkylight(Item seed) {
        return ignoreNeedsSkylight.contains(seed);
    }

    public Set<Item> getSeeds() { return plantSeeds; }

    public boolean hasAlternateFreshwater() {
        return !alternateFreshwaterBlocks.isEmpty();
    }

    public boolean isAlternateFreshwater(Block block) {
        return alternateFreshwaterBlocks.contains(block);
    }

    public boolean isFreshwaterSource(BlockState state) {
        return alternateFreshwaterBlocks.contains(state.getBlock()) || FreshwaterFluid.isFreshwater(state.getFluidState());
    }

    public boolean hasRiverBiomes() {
        return !alternateRiverBiomes.isEmpty();
    }

    public boolean isRiverBiome(Holder<Biome> biome) {
        return alternateRiverBiomes.contains(biome.value());
    }

    public boolean freshwaterFreezesIn(Biome biome) {
        return freshwaterFreezesBiomes.contains(biome);
    }



    public void load(FreshwaterFarmingConfig c)
    {
        alternateFreshwaterBlocks = loadBlocks(c.alternateFreshWaterTypes, "alternateFreshWaterTypes");
        LoggerProject.logInfo(CLASS_ID + "007", "Treating " + alternateFreshwaterBlocks.size() + " alternate block type(s) as freshwater");

        alternateRiverBiomes = loadBiomes(c.alternateRiverBiomes, "alternateRiverBiomes");
        LoggerProject.logInfo(CLASS_ID + "009", "Treating water in " + alternateRiverBiomes.size() + " biome(s) as freshwater");

        freshwaterFreezesBiomes = loadBiomes(c.freshwaterFreezesBiomes, "freshwaterFreezesBiomes");
        LoggerProject.logInfo(CLASS_ID + "012", "Freshwater freezes in " + freshwaterFreezesBiomes.size() + " biome(s)");

        ignoreNeedsSkylight = loadItems(c.ignoreNeedsSkylight, "ignoreNeedsSkylight");
        LoggerProject.logInfo(CLASS_ID + "011", ignoreNeedsSkylight.size() + " seed type(s) grow without skylight");

        stemPlantResetAge = Math.max(0, Math.min(MAX_STEM_AGE, c.stemPlantResetAge));

        cropBiomeMatrix = loadCropBiomeMatrix(c.cropBiomeMatrixConfig);
        LoggerProject.logInfo(CLASS_ID + "001", "Loaded crop growth modifiers for " + cropBiomeMatrix.size() + " biome(s)");

        for(Map<Item,?> itemModMap : cropBiomeMatrix.getModifiers().values() ) {
            plantSeeds.addAll(itemModMap.keySet());
        }

    }

    private CropBiomeMatrix loadCropBiomeMatrix(String configPath)
    {
        File configFile = new File(configPath);
        File defaultConfigFile = new File(CropBiomeMatrixJsonConfig.DEF_CONFIG_FILE_PATH);
        String json = HBUtil.FileIO.loadJsonConfigs(configFile, defaultConfigFile, defaultJsonConfig());

        List<CropBiomeMatrixJsonConfig> entries;
        try {
            entries = CropBiomeMatrixJsonConfig.parse(JsonParser.parseString(json).getAsJsonObject());
        } catch (RuntimeException e) {
            String msg = String.format(
                "Failed to parse crop biome matrix JSON: %s. Using default config instead.", e.getMessage()
            );
            LoggerProject.logError(CLASS_ID + "002", msg);
            entries = CropBiomeMatrixJsonConfig.buildDefaultConfig();
        }

        Map<Biome, Map<Item, Float>> modifiers = new HashMap<>();
        int skipped = 0;

        for (CropBiomeMatrixJsonConfig entry : entries)
        {
            List<Biome> biomes = toBiomes(entry.getBiomeId());
            if (biomes.isEmpty()) {
                LoggerProject.logWarning(CLASS_ID + "003", "Unknown biome '" + entry.getBiomeId() + "' in crop biome matrix; skipping");
                skipped++;
                continue;
            }

            Map<Item, Float> seeds = new HashMap<>();
            for (Map.Entry<String, Float> modifier : entry.getModifiers().entrySet()) {
                Item seed = toItem(modifier.getKey());
                if (seed == null || modifier.getValue() == null || modifier.getValue() < 0f) {
                    String badSeed = String.format(
                        "Invalid seed entry '%s': %s under biome '%s'; skipping",
                        modifier.getKey(), modifier.getValue(), entry.getBiomeId()
                    );
                    LoggerProject.logWarning(CLASS_ID + "004", badSeed);
                    skipped++;
                    continue;
                }
                seeds.put(seed, modifier.getValue());
            }
            biomes.forEach(biome -> modifiers.put(biome, seeds));
        }

        LoggerProject.logInfo(CLASS_ID + "005", "Resolved crop biome matrix, skipped " + skipped + " invalid entrie(s)");
        return new CropBiomeMatrix(modifiers);
    }

    private static Set<Biome> loadBiomes(Collection<String> names, String configName)
    {
        Set<Biome> biomes = new HashSet<>();
        if (names == null) return biomes;

        for (String name : names) {
            List<Biome> found = toBiomes(name);
            if (found.isEmpty()) LoggerProject.logWarning(CLASS_ID + "008", "Unknown biome '" + name + "' in " + configName + "; skipping");
            biomes.addAll(found);
        }
        return biomes;
    }

    private static Set<Item> loadItems(Collection<String> names, String configName)
    {
        Set<Item> items = new HashSet<>();
        if (names == null) return items;

        for (String name : names) {
            Item item = toItem(name);
            if (item == null) LoggerProject.logWarning(CLASS_ID + "010", "Unknown item '" + name + "' in " + configName + "; skipping");
            else items.add(item);
        }
        return items;
    }

    private static Set<Block> loadBlocks(Collection<String> names, String configName)
    {
        Set<Block> blocks = new HashSet<>();
        if (names == null) return blocks;

        for (String name : names) {
            Block block = toBlock(name);
            if (block == null) LoggerProject.logWarning(CLASS_ID + "006", "Unknown block '" + name + "' in " + configName + "; skipping");
            else blocks.add(block);
        }
        return blocks;
    }

    private static List<Biome> toBiomes(@Nullable String name) {
        if (name == null || name.isBlank()) return List.of();
        return HBUtil.LevelUtil.getBiomesFromNamesOrTag(List.of(name.trim()));
    }

    @Nullable
    private static Item toItem(@Nullable String name) {
        if (name == null || name.isBlank()) return null;
        return HBUtil.ItemUtil.itemNameToItem(name.trim());
    }

    @Nullable
    private static Block toBlock(@Nullable String name) {
        if (name == null || name.isBlank()) return null;
        Block block = HBUtil.BlockUtil.blockNameToBlock(name.trim());
        return block == Blocks.AIR ? null : block;
    }

    private static IStringSerializable defaultJsonConfig() {
        return new IStringSerializable() {
            @Override
            public String serialize() {
                return new GsonBuilder().setPrettyPrinting().create()
                    .toJson(CropBiomeMatrixJsonConfig.toJsonObject(CropBiomeMatrixJsonConfig.buildDefaultConfig()));
            }

            @Override
            public void deserialize(String jsonString) {}
        };
    }

}
