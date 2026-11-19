package com.holybuckets.farming.config.model;

import net.minecraft.core.Holder;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.biome.Biome;

import java.util.HashMap;
import java.util.Map;

//All stats for Crop growth against every biome
public class CropBiomeMatrix {

    public static final float DEFAULT_MODIFIER = 1f;
    public static final CropBiomeMatrix EMPTY = new CropBiomeMatrix(Map.of());

    private final Map<Biome, Map<Item, Float>> modifiers;

    public CropBiomeMatrix(Map<Biome, Map<Item, Float>> modifiers)
    {
        Map<Biome, Map<Item, Float>> sealed = new HashMap<>();
        modifiers.forEach((biome, seeds) -> sealed.put(biome, Map.copyOf(seeds)));
        this.modifiers = Map.copyOf(sealed);
    }

    public float getModifier(Holder<Biome> biome, Item seed) {
        return getModifier(biome.value(), seed);
    }

    public float getModifier(Biome biome, Item seed) {
        Map<Item, Float> seeds = modifiers.get(biome);
        if (seeds == null) return DEFAULT_MODIFIER;
        return seeds.getOrDefault(seed, DEFAULT_MODIFIER);
    }

    public Map<Biome, Float> getModifiers(Item seeds) {
        Map<Biome, Float> result = new HashMap<>();
        for(Map.Entry<Biome, Map<Item, Float>> entry : modifiers.entrySet()) {
            if(entry.getValue().containsKey(seeds)) {
                result.put(entry.getKey(), entry.getValue().get(seeds));
            }
        }
        return result;
    }


    public boolean canGrow(Holder<Biome> biome, Item seed) {
        return getModifier(biome, seed) > 0f;
    }

    public Map<Biome, Map<Item, Float>> getModifiers() {
        return modifiers;
    }

    public Map<Item, Float> getModifiers(Holder<Biome> biome) {
        return getModifiers(biome.value());
    }

    public Map<Item, Float> getModifiers(Biome biome) {
        return modifiers.getOrDefault(biome, Map.of());
    }


    public int size() {
        return modifiers.size();
    }

}
