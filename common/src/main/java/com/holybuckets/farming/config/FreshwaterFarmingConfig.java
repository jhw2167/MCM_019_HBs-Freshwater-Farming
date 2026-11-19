package com.holybuckets.farming.config;

import com.holybuckets.farming.Constants;
import com.holybuckets.farming.config.json.CropBiomeMatrixJsonConfig;
import net.blay09.mods.balm.api.config.reflection.Comment;
import net.blay09.mods.balm.api.config.reflection.Config;
import net.blay09.mods.balm.api.config.reflection.NestedType;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Config(Constants.MOD_ID)
public class FreshwaterFarmingConfig {

    @Comment("Standard expected number of minutes for a crop to grow from seeds to fully mature. This expected value is modified by the JSON config which will speed or slow this expectation. A day in Minecraft is 20 minutes.")
    public int standardGrowthTimeMins = 120;

    @Comment("Where the crop biome matrix json can be found. This file sets a growth speed modifier for each seed in each biome")
    public String cropBiomeMatrixConfig = CropBiomeMatrixJsonConfig.DEF_CONFIG_FILE_PATH;

    @Comment("The stage that a melon or pumpkin plant stem is reset to after the block itself is harvested. Max of 7, which is vanilla. This mod sets it down to 4")
    public int stemPlantResetAge = 4;

    @Comment("Block names the game also treats as freshwater. Used for modded compat.")
    @NestedType(String.class)
    public List<String> alternateFreshWaterTypes = new ArrayList<>();

    @Comment("Biomes where normal water can be used to hydrate soil. Biome tags are accepted with a leading #")
    @NestedType(String.class)
    public List<String> alternateRiverBiomes = new ArrayList<>(List.of("#minecraft:is_river"));

    @Comment("Biomes where freshwater source blocks freeze into ice. Freshwater freezes like vanilla water does in these biomes. Biome tags are accepted with a leading #")
    @NestedType(String.class)
    public List<String> freshwaterFreezesBiomes = new ArrayList<>(List.of(
        "minecraft:frozen_river", "minecraft:frozen_ocean", "minecraft:deep_frozen_ocean",
        "minecraft:snowy_plains", "minecraft:ice_spikes", "minecraft:snowy_taiga", "minecraft:snowy_beach",
        "minecraft:snowy_slopes", "minecraft:grove", "minecraft:frozen_peaks", "minecraft:jagged_peaks"));

    @Comment("Seed items whose plants grow without access to the sky, like nether wart. Every other managed plant needs open sky above it to grow")
    @NestedType(String.class)
    public Set<String> ignoreNeedsSkylight = new HashSet<>(Set.of("minecraft:nether_wart"));

}
