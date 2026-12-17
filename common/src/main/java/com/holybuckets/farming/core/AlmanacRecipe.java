package com.holybuckets.farming.core;

import com.holybuckets.farming.Constants;
import com.holybuckets.farming.LoggerProject;
import com.holybuckets.farming.item.ModItems;
import com.holybuckets.foundation.event.EventRegistrar;
import com.holybuckets.foundation.event.custom.PlayerCraftedEvent;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.BushBlock;

public class AlmanacRecipe {

    private static final String CLASS_ID = "005";
    public static final ResourceLocation ID = new ResourceLocation(Constants.MOD_ID, "farmers_almanac");
    public static final TagKey<Item> ALMANAC_PLANTS = TagKey.create(Registries.ITEM, new ResourceLocation(Constants.MOD_ID, "almanac_plants"));
    private static final int BOOKS_REQUIRED = 8;

    public static void init(EventRegistrar reg) {
        reg.registerOnPlayerCrafted(() -> ModItems.farmersAlmanac, AlmanacRecipe::onPlayerCrafted);
    }

    private static void onPlayerCrafted(PlayerCraftedEvent event) {
        int countBooks = 0;
        ItemStack lastEntry = ItemStack.EMPTY;
        for (ItemStack stack : event.getCraftSlots().getItems()) {
            if (stack.isEmpty()) continue;
            if (stack.is(Items.BOOK)) countBooks++;
            else lastEntry = stack;
        }
        if (countBooks == BOOKS_REQUIRED && isPlantOrSeed(lastEntry)) return;

        LoggerProject.logDebug(CLASS_ID + "001", "Blocked almanac craft, last entry was not a plant or seed: " + lastEntry.getItem());
        event.getCraftedItem().setCount(0);
    }

    private static boolean isPlantOrSeed(ItemStack stack) {
        if (stack.isEmpty()) return false;
        if (stack.is(ALMANAC_PLANTS) || CropGrowthManager.getSeeds().contains(stack.getItem())) return true;
        return stack.getItem() instanceof BlockItem blockItem && blockItem.getBlock() instanceof BushBlock;
    }

}
